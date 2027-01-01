#!/usr/bin/env python3
"""Specialty tagging for OmniPath v60 (Phase 1) + block registry (Phase 1b).

Phase 1 — tagging
-----------------
Reads data-src/specialty_taxonomy.json (the single source of truth) and the
v7 source database, validates the taxonomy rules, and writes `specialty` /
`subspecialty` facets into a new overlay layer `specialty-v60` (o_facet).
The frozen base is never touched: tagging is reversible and diffable per
release, and a bad tag is removable without rebuilding the catalogue.

Rules (final plan §3, §6 Phase 1; architecture §2.1):
- Every k_system id appears in exactly one sub-specialty's `systems` list,
  except `emergency`, which appears in two by design (Emergency & Trauma
  Surgery + Emergency Medicine). Any other double mapping, or any unmapped
  system, fails the build.
- An entity always carries the specialty/subspecialty of its system, plus
  any extra facets from frozen `entities` lists and `cross_tags`. Membership
  is multi-valued: the 28 obstetrics topics carry both gynaecology (system)
  and obstetrics (frozen list); the 4 postpartum mental-health topics carry
  both psychiatry (system) and obstetrics (cross-tag).
- `age_group` (adult-only / paediatric-only / shared) is DERIVED from the
  `age` facets at build time and never stored by name matching.
- The obstetrics frozen list must match exactly the 28 entities in the
  taxonomy (26 Female + CON:obstetric-acute-kidney-injury +
  CON:ruptured-ectopic-pregnancy). The keyword filter that found them is a
  one-time build rule and must never run at app runtime.

Phase 1b — block registry
-------------------------
Registers the initial dynamic-block types in k_field_registry (schema v11
§16) with their field shapes, and validates any blocks already stored in
k_entity.attrs JSON (`attrs.blocks`). The gates:
- a block whose type is not in the registry fails the build;
- a scoped (view) block whose (type, body) is identical to a core block of
  the same entity fails the build (it is a copy, not a view);
- a block with a bad shape (missing keys, unknown scope, bad review value)
  fails the build.
No blocks exist in the shipped database yet, so the gate is vacuous today;
tests/test_specialty_tags.py proves it fires on synthetic blocks.

Usage:
    python3 tools/specialty_tags.py --check [--db PATH] [--taxonomy PATH]
        Validate the taxonomy + compute tags against the v7 source DB
        (read-only). Prints the per-specialty counts report. Exit non-zero
        on any gate failure.
    python3 tools/specialty_tags.py --apply --db PATH [--taxonomy PATH]
        Apply tagging + block registry to a v11 database file (used by
        tools/build_v11.py; the build calls apply_tagging() directly).

Imported by tools/build_v11.py: apply_tagging(), register_block_types(),
run_specialty_queries(), validate_blocks_in_db(), SPECIALTY_QUERIES.
"""
import argparse
import glob
import json
import os
import sqlite3
import sys

from kb_common import mnorm, strip_paren

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.normpath(os.path.join(HERE, '..'))
TAXONOMY_PATH = os.path.join(ROOT, 'data-src', 'specialty_taxonomy.json')
DEFAULT_V7 = os.path.join(ROOT, 'data-build', 'knowledge.db')

LAYER_ID = 'specialty-v60'
LAYER_PRIORITY = 5
LAYER_NAME = 'Specialty tagging (v60)'
LAYER_DESC = ('Specialty / sub-specialty facets for the v60 specialty-based '
              'Explore, derived from data-src/specialty_taxonomy.json. '
              'Overlay layer: base data untouched, tags removable per release.')
FACET_KINDS = ('specialty', 'subspecialty')
AGE_VALUES = ('Adult', 'Paediatric')
EMERGENCY_DOUBLE_MAPPING = 'emergency'  # the one designed exception

# ── Phase 1b: block types ──────────────────────────────────────────────────────
# field shape: field name -> JSON type ('text', 'integer', 'real', 'boolean',
# 'json', 'date', '[text]' for a list of text). Registered in k_field_registry
# as (table_name='k_entity', field='attrs.blocks.<type>', vtype='json').
BLOCK_TYPES = {
    'definition': {
        'label': 'Definition',
        'fields': {},
        'description': 'What the disease is, in one or two sentences. Core scope only.',
    },
    'aetiology': {
        'label': 'Aetiology',
        'fields': {'risk_factors': '[text]'},
        'description': 'Causes and risk factors. Body prose; risk_factors is the structured list.',
    },
    'pathophysiology': {
        'label': 'Pathophysiology',
        'fields': {},
        'description': 'Mechanism of disease. Core scope only, unless a specialty mechanism differs.',
    },
    'clinical-features': {
        'label': 'Clinical features',
        'fields': {'red_flags': '[text]'},
        'description': 'Actual findings (symptoms and signs as they present), not a list of headings.',
    },
    'investigations': {
        'label': 'Investigations',
        'fields': {'tests': '[text]'},
        'description': 'Investigations with the expected findings and their limits.',
    },
    'investigation-detail': {
        'label': 'Investigation detail',
        'fields': {'thresholds': '[text]'},
        'description': 'Detail on one investigation (grading, cut-offs, interpretation).',
    },
    'treatment': {
        'label': 'Treatment',
        'fields': {'drug_classes': '[text]', 'procedures': '[text]'},
        'description': 'Medical treatment, class first then drugs with dosage details; non-drug pathways named by what they entail.',
    },
    'dosing': {
        'label': 'Dosing',
        'fields': {'weight_based': 'boolean', 'doses': 'json'},
        'description': 'Computable dosing: weight-based flag plus structured dose rows. Never prose-only numbers.',
    },
    'procedure': {
        'label': 'Procedure',
        'fields': {'approach': '[text]', 'prosthesis': '[text]', 'complications': '[text]'},
        'description': 'A surgical or interventional procedure: approach, devices, complications.',
    },
    'monitoring': {
        'label': 'Monitoring',
        'fields': {'parameters': '[text]', 'intervals': '[text]'},
        'description': 'What to monitor and how often (e.g. gestational-age monitoring).',
    },
    'staging': {
        'label': 'Staging',
        'fields': {'system': 'text', 'stage': 'text'},
        'description': 'Disease staging (e.g. oncology TNM, CKD stage). Structured, not prose.',
    },
    'red-flags': {
        'label': 'Red flags',
        'fields': {'flags': '[text]'},
        'description': 'Findings that change management urgently. Structured list.',
    },
    'follow-up': {
        'label': 'Follow-up',
        'fields': {'intervals': '[text]'},
        'description': 'Follow-up plan and review intervals.',
    },
    'cross-ref': {
        'label': 'Cross-reference',
        'fields': {'ref': 'text', 'relation': 'text'},
        'description': 'Pointer to a related entity (e.g. the other half of a split pair). ref is the entity id; body is one line.',
    },
    'specialty-scoped': {
        'label': 'Specialty view',
        'fields': {'subspecialty': 'text'},
        'description': 'Specialty-angle block on an existing catalogue entity (Phase 0b must-write-34). One prose unit as authored and QA\'d: it may cover definition, assessment and management together, so it is NOT split into typed blocks — the multi-aspect prose is the defined shape, and a future update may split it into typed blocks instead. scope is the parent specialty; fields.subspecialty names the branch (the authored scope_specialty, or a to-build branch whose parent is the scope).',
    },
    'assessment': {
        'label': 'Assessment',
        'fields': {'subspecialty': 'text'},
        'description': 'Assessment overview: definition plus assessment approach as one prose unit (folded pathway / duplicate-handling content whose draft definition, aetiology and clinical-features were condensed into this block). scope is the parent specialty; fields.subspecialty names the branch.',
    },
}
BLOCK_SCOPES_CORE = 'core'
BLOCK_REVIEW_VALUES = ('verified', 'needs-review')
# Scope is 'core', a specialty id, an age value ('adult'/'paediatric'), or
# '<specialty>+<age>' (e.g. 'surgery+paediatric').

# ── Specialty queries (run against the BUILT v11 DB, v_facet_resolved) ─────────
# These are the app-query-suite additions for Phase 1: the app reads specialty
# membership through v_facet_resolved (the §12 merged surface), not through the
# frozen `facet` view, which by design exposes base rows only.
SPECIALTY_QUERIES = [
    ('specialty_coverage',
     "SELECT COUNT(DISTINCT entity_id) FROM v_facet_resolved WHERE kind = 'specialty'"),
    ('subspecialty_coverage',
     "SELECT COUNT(DISTINCT entity_id) FROM v_facet_resolved WHERE kind = 'subspecialty'"),
    ('specialty_counts',
     "SELECT value, COUNT(DISTINCT entity_id) FROM v_facet_resolved "
     "WHERE kind = 'specialty' GROUP BY value ORDER BY value"),
    ('subspecialty_counts',
     "SELECT value, COUNT(DISTINCT entity_id) FROM v_facet_resolved "
     "WHERE kind = 'subspecialty' GROUP BY value ORDER BY value"),
    ('obstetrics_subspecialty',
     "SELECT COUNT(DISTINCT entity_id) FROM v_facet_resolved "
     "WHERE kind = 'subspecialty' AND value = 'obstetrics'"),
    ('con_without_specialty',
     "SELECT COUNT(*) FROM k_entity e WHERE e.type = 'CON' AND NOT EXISTS "
     "(SELECT 1 FROM v_facet_resolved f WHERE f.entity_id = e.entity_id "
     "AND f.kind = 'specialty')"),
    ('age_group_totals',
     "SELECT CASE WHEN a.adult = 1 THEN 'adult-only' ELSE 'paediatric-only' END AS grp, COUNT(*) "
     "FROM (SELECT entity_id, MAX(value = 'Adult') AS adult, "
     "MAX(value = 'Paediatric') AS paed FROM k_entity_facet "
     "WHERE kind = 'age' GROUP BY entity_id) a GROUP BY grp ORDER BY grp"),
]


# ─────────────────────────────── taxonomy ────────────────────────────────────
def load_taxonomy(path=TAXONOMY_PATH):
    with open(path, encoding='utf-8') as f:
        return json.load(f)


def v60_part_b_dir(taxonomy_path=TAXONOMY_PATH):
    """data-src/v60/part-b/, located as a sibling of the taxonomy file so a
    relocated data-src still resolves. Missing dir -> None (the v60 helpers
    then report zero, and the build fails loudly elsewhere if it expected
    part-b to exist)."""
    pdir = os.path.join(os.path.dirname(os.path.abspath(taxonomy_path)),
                        'v60', 'part-b')
    return pdir if os.path.isdir(pdir) else None


def v60_subspecialty_ids(subspecialty, taxonomy_path=TAXONOMY_PATH):
    """Part-b ids whose subspecialty is `subspecialty`: the new conditions
    that must carry that subspecialty facet (their system is the
    subspecialty id). Tolerates a missing part-b dir (empty set)
    so taxonomy checks against a pre-v60 tree keep working."""
    pdir = v60_part_b_dir(taxonomy_path)
    if pdir is None:
        return set()
    out = set()
    for p in glob.glob(os.path.join(pdir, '*.json')):
        with open(p, encoding='utf-8') as f:
            doc = json.load(f)
        if doc.get('subspecialty') == subspecialty:
            out.add(doc['id'])
    return out


def v60_obstetrics_ids(taxonomy_path=TAXONOMY_PATH):
    """Part-b ids whose subspecialty is 'obstetrics': the new conditions
    that must carry the obstetrics subspecialty facet (their system is the
    obstetrics subspecialty id). Tolerates a missing part-b dir (empty set)
    so taxonomy checks against a pre-v60 tree keep working."""
    return v60_subspecialty_ids('obstetrics', taxonomy_path)


def _subspecialties(tax):
    for spec in tax['specialties']:
        for sub in spec['subspecialties']:
            yield spec['id'], sub


def validate_taxonomy(tax, systems):
    """Validate the taxonomy rules that need no database. `systems` is the set
    of k_system ids in the shipped DB. Returns a list of problems (empty = ok)."""
    problems = []
    spec_ids = [s['id'] for s in tax['specialties']]
    if len(spec_ids) != len(set(spec_ids)):
        problems.append('duplicate specialty id')
    sub_ids = {}
    for spec_id, sub in _subspecialties(tax):
        if sub['id'] in sub_ids:
            problems.append(f"duplicate sub-specialty id {sub['id']}")
        sub_ids[sub['id']] = spec_id
        if sub.get('status', 'live') not in ('live', 'to-build'):
            problems.append(f"sub-specialty {sub['id']}: bad status {sub.get('status')!r}")
    # system mapping: every system exactly once, except emergency twice
    mapped = {}
    for spec_id, sub in _subspecialties(tax):
        for sys_id in sub.get('systems', []):
            mapped.setdefault(sys_id, []).append(sub['id'])
    # To-build branches also map their own id as a system — but only when
    # the database actually carries that system: a part-b entity whose
    # primary branch is still to-build (haematuria / paediatric-nephrology)
    # carries that system id, and the v7 loader registers it as a k_system.
    # A known, deliberate mapping — not an orphan — so the unmapped-system
    # check must not fire on it. To-build ids with no system row yet stay
    # out of `mapped`, so the mapped-but-absent check below stays silent
    # for them too.
    for m in tax.get('missing_subspecialties', []):
        if m['id'] in systems:
            mapped.setdefault(m['id'], []).append(m['id'])
    for sys_id in sorted(systems):
        if sys_id not in mapped:
            problems.append(f'system {sys_id!r} is unmapped (appears in no sub-specialty)')
    for sys_id, subs in sorted(mapped.items()):
        if sys_id not in systems:
            problems.append(f"system {sys_id!r} mapped to {subs} but not present in the database")
        elif sys_id == EMERGENCY_DOUBLE_MAPPING:
            if len(subs) != 2:
                problems.append(f"system 'emergency' must appear in exactly two sub-specialties, found {len(subs)}: {subs}")
        elif len(subs) != 1:
            problems.append(f"system {sys_id!r} mapped to {len(subs)} sub-specialties {subs} (only 'emergency' may be double-mapped)")
    # missing branches: known specialty, status to-build, unique ids
    seen_missing = set()
    for m in tax.get('missing_subspecialties', []):
        if m['id'] in seen_missing:
            problems.append(f"duplicate missing sub-specialty id {m['id']}")
        seen_missing.add(m['id'])
        if m['id'] in sub_ids:
            problems.append(f"missing sub-specialty {m['id']} is also a live sub-specialty")
        if m['specialty'] not in spec_ids:
            problems.append(f"missing sub-specialty {m['id']}: unknown specialty {m['specialty']!r}")
        if m.get('status') != 'to-build':
            problems.append(f"missing sub-specialty {m['id']}: status must be 'to-build'")
        # staged frozen lists (§4): ids must be unique within the list
        ents = m.get('entities', [])
        if len(set(ents)) != len(ents):
            problems.append(f"missing sub-specialty {m['id']}: staged entities list has duplicate ids")
    # obstetrics frozen list: non-empty, unique ids (the exact 28 is a
    # property of the shipped taxonomy, asserted in the tests and in the
    # apply-time gate, not of every taxonomy shape)
    for spec_id, sub in _subspecialties(tax):
        if sub['id'] == 'obstetrics':
            ents = sub.get('entities', [])
            if not ents:
                problems.append('obstetrics frozen list is empty')
            if len(set(ents)) != len(ents):
                problems.append('obstetrics frozen list has duplicate entity ids')
    # Age+system rule branches (RULE_SYSTEM_TO_SUB, defined below): each must
    # be a live sub-specialty or a to-build entry, so compute_tags can resolve
    # its parent specialty. A branch defined in neither place used to crash
    # compute_tags with KeyError; it is a taxonomy problem instead.
    defined_branches = set(sub_ids) | seen_missing
    for branch in sorted(RULE_SYSTEM_TO_SUB.values()):
        if branch not in defined_branches:
            problems.append(
                f"age+system rule branch {branch!r} is not defined in the "
                "taxonomy (neither a live sub-specialty nor a to-build entry)")
    return problems


# ─────────────────────────────── tagging ─────────────────────────────────────
def derive_age_group(age_values):
    """age_group from the entity's `age` facet values. Never name-matched.
    Post-split every entity is single-age; a two-valued set returns None and
    the caller reports it as a problem (the `shared` group is gone)."""
    has_adult = 'Adult' in age_values
    has_paed = 'Paediatric' in age_values
    if has_adult and has_paed:
        return None
    if has_adult:
        return 'adult-only'
    if has_paed:
        return 'paediatric-only'
    return None


# Age+system rule (§3.1, hybrid): paediatric entity + home system -> branch.
# The rule reads the single `system` column (definition (B): a paediatric twin
# inherits the shared entity's system). Parent specialty comes from the
# taxonomy's missing_subspecialties (child-psychiatry is cross-cutting, not
# paediatrics — do not hard-code the parent).
RULE_SYSTEM_TO_SUB = {'renal': 'paediatric-nephrology',
                      'nervous': 'paediatric-neurology',
                      'emergency': 'paediatric-emergency',
                      'psychiatry': 'child-psychiatry'}
# Appendix B — the 28 frozen exception rows under (B), per branch. The
# coverage gate (§3.4) asserts the staged lists are exactly these ids.
APPENDIX_B_EXCEPTIONS = {
    'paediatric-emergency': {
        'CON:anaphylaxis-paediatric', 'CON:cardiogenic-shock-paediatric',
        'CON:complex-febrile-seizures', 'CON:croup',
        'CON:diabetic-ketoacidosis-paediatric', 'CON:diphtheritic-croup',
        'CON:food-poisoning-paediatric', 'CON:intussusception-paediatric',
        'CON:neonatal-sepsis-paediatric', 'CON:sepsis-paediatric',
        'CON:sepsis-associated-acute-kidney-injury-paediatric',
        'CON:septic-shock-paediatric', 'CON:simple-febrile-seizures',
        'CON:status-epilepticus-paediatric', 'CON:toxic-shock-syndrome-paediatric'},
    'paediatric-neurology': {
        'CON:acute-hydrocephalus-paediatric',
        'CON:cryptococcal-meningitis-paediatric',
        'CON:granulomatous-amoebic-encephalitis-paediatric',
        'CON:japanese-encephalitis-paediatric', 'CON:neonatal-meningitis',
        'CON:primary-amoebic-meningoencephalitis-paediatric',
        'CON:tick-borne-encephalitis-paediatric', 'CON:viral-meningitis'},
    'paediatric-nephrology': set(),
    'child-psychiatry': {
        'CON:attention-deficit-hyperactivity-disorder',
        'CON:autism-spectrum-disorder', 'CON:chronic-tic-disorders',
        'CON:enuresis-paediatric', 'CON:tourette-syndrome'},
}
# Expected branch sizes (entity counts, twin ids where shared) — §3.4.
# paediatric-emergency grows 165 -> 176 when it flips live (2026-12-20):
# 165 existing + 11 new part-b entries (10 primary + haematuria cross-tag).
# paediatric-nephrology 61 -> 62 at its 2026-12-28 live flip (Gotei 13
# seq 1578): haematuria, already in part-b with that primary branch, joins
# the facet count once the branch is live (see apply_tagging); 62 -> 72
# when Branch 3's 10 new part-b entries land (PR #25).
# paediatric-neurology 114 -> 126 when Branch 2's 12 new part-b entries
# land (PR #22, flip 2026-12-31).
# child-psychiatry 62 -> 72 when Branch 4's 10 new part-b entries land
# (PR #26, flip 2026-12-31).
RULE_BRANCH_EXPECTED_SIZES = {'paediatric-emergency': 176,
                              'paediatric-neurology': 126,
                              'paediatric-nephrology': 72,
                              'child-psychiatry': 72}


def compute_tags(tax, db):
    """Compute specialty/subspecialty facets + age groups for every CON.
    `db` is a read connection to the v7 source DB (entity/system/facet).
    Returns (tags, report, problems) where tags maps entity_id ->
    {'specialties': set, 'subspecialties': set, 'age_group': str|None}."""
    problems = []
    systems = {r[0] for r in db.execute('SELECT id FROM system')}
    problems += validate_taxonomy(tax, systems)
    if problems:
        return {}, {}, problems

    # system -> (specialty, subspecialty); emergency maps to two pairs
    sys_map = {}
    for spec_id, sub in _subspecialties(tax):
        for sys_id in sub.get('systems', []):
            sys_map.setdefault(sys_id, []).append((spec_id, sub['id']))
    sub_specialty = {sub['id']: spec_id for spec_id, sub in _subspecialties(tax)}

    # frozen entity lists: obstetrics entities get the extra facet
    entity_extra = {}
    for spec_id, sub in _subspecialties(tax):
        for eid in sub.get('entities', []):
            entity_extra.setdefault(eid, []).append((spec_id, sub['id']))
    # Staged frozen lists (spec §4): the 8 to-build subspecialties carry
    # `entities` lists in the taxonomy but are not live yet, so their ids are
    # staged as facets now and become visible when the branch flips live.
    # validate_taxonomy already rejects a staged id that is also live; the
    # lists themselves are read here, exactly like the live ones above.
    for m in tax.get('missing_subspecialties', []):
        for eid in m.get('entities', []):
            entity_extra.setdefault(eid, []).append((m['specialty'], m['id']))
    for tag in tax.get('cross_tags', []):
        entity_extra.setdefault(tag['entity_id'], []).append(
            (tag['specialty'], tag['subspecialty']))

    # Parent specialty per branch (for the age+system rule below). Live
    # sub-specialties first, then to-build entries: a rule branch that flips
    # live (§6.1 sequencing) keeps its parent instead of KeyErroring here.
    # validate_taxonomy above already fails the build if a rule branch is
    # defined in neither place, so this lookup cannot miss.
    sub_parent = dict(sub_specialty)
    for m in tax.get('missing_subspecialties', []):
        sub_parent.setdefault(m['id'], m['specialty'])

    entities = db.execute(
        "SELECT id, system FROM entity WHERE type = 'CON' ORDER BY id").fetchall()
    entity_ids = {r[0] for r in entities}
    for eid in entity_extra:
        if eid not in entity_ids:
            problems.append(f'taxonomy references unknown entity {eid}')
    for link in tax.get('cross_links', []):
        for eid in link['entities']:
            if eid not in entity_ids:
                problems.append(f"cross-link references unknown entity {eid}")
    if problems:
        return {}, {}, problems

    age_rows = db.execute("SELECT entity_id, value FROM facet WHERE kind = 'age'").fetchall()
    ages = {}
    for eid, value in age_rows:
        ages.setdefault(eid, set()).add(value)

    tags = {}
    for eid, system in entities:
        specialties, subspecialties = set(), set()
        for spec_id, sub_id in sys_map.get(system, []):
            specialties.add(spec_id)
            subspecialties.add(sub_id)
        for spec_id, sub_id in entity_extra.get(eid, []):
            specialties.add(spec_id)
            subspecialties.add(sub_id)
        age_group = derive_age_group(ages.get(eid, set()))
        if age_group is None:
            vals = ages.get(eid, set())
            if 'Adult' in vals and 'Paediatric' in vals:
                problems.append(f'{eid} has both age facets (shared is gone after the split)')
            else:
                problems.append(f'{eid} has no age facet (age_group unknown)')
        if not specialties:
            problems.append(f'{eid} (system {system!r}) has zero specialties')
        if age_group == 'paediatric-only':
            # O3: every paediatric entity carries the Paediatrics specialty
            # facet (twins + paediatric-only alike).
            specialties.add('paediatrics')
            # Age+system rule (§3.1, hybrid): paediatric entity in a home
            # system auto-tags to the paediatric branch. Additive only — it
            # never removes a sys_map facet (triple-tag stands, §3.5).
            branch = RULE_SYSTEM_TO_SUB.get(system)
            if branch is not None:
                specialties.add(sub_parent[branch])
                subspecialties.add(branch)
        tags[eid] = {'specialties': specialties, 'subspecialties': subspecialties,
                     'age_group': age_group}
    if problems:
        return {}, {}, problems

    report = build_counts_report(tags)
    # §3.4 gate data: the rule's expected coverage, derived directly from the
    # entity rows (age facet + system column), independent of the rule
    # application in the tags loop above.
    expected_rule = {sub: set() for sub in RULE_SYSTEM_TO_SUB.values()}
    for eid, system in entities:
        if derive_age_group(ages.get(eid, set())) == 'paediatric-only':
            sub = RULE_SYSTEM_TO_SUB.get(system)
            if sub is not None:
                expected_rule[sub].add(eid)
    report['rule_expected'] = {sub: sorted(ids)
                               for sub, ids in expected_rule.items()}
    return tags, report, []


def build_counts_report(tags):
    """Per-specialty / per-subspecialty / per-age-group counts from computed tags.
    Specialty totals overlap by design (multi-membership) and never sum to the
    CON total; the report says so."""
    from collections import Counter
    spec_counts, sub_counts, age_counts = Counter(), Counter(), Counter()
    for t in tags.values():
        for s in t['specialties']:
            spec_counts[s] += 1
        for s in t['subspecialties']:
            sub_counts[s] += 1
        age_counts[t['age_group']] += 1
    return {
        'con_total': len(tags),
        'specialty_counts': dict(sorted(spec_counts.items())),
        'subspecialty_counts': dict(sorted(sub_counts.items())),
        'age_group_totals': dict(sorted(age_counts.items())),
        'note': ('Specialty totals overlap by design (emergency is counted in '
                 'both Surgery and cross-cutting; obstetrics topics carry two '
                 'subspecialties) and do not sum to the CON total.'),
    }


def _get_or_create_term(d, kind, value):
    norm = value.strip().lower()
    row = d.execute('SELECT term_id FROM term WHERE kind = ? AND label_norm = ?',
                    (kind, norm)).fetchone()
    if row:
        return row[0]
    return d.execute('INSERT INTO term(kind, label, label_norm, parent_id, status) '
                     'VALUES (?,?,?,NULL,?)', (kind, value, norm, 'auto')).lastrowid


def apply_tagging(d, pack_seq, taxonomy_path=TAXONOMY_PATH, v7_path=DEFAULT_V7,
                  fatal=True):
    """Write specialty/subspecialty facets into overlay layer `specialty-v60`
    on a v11 build connection `d`. `v7_path` is the source DB the tags are
    computed from. Returns the counts report. On any gate failure: with
    fatal=True (CLI use) the build stops with SystemExit; with fatal=False
    (tools/build_v11.py) the report carries 'gate_problems' and the build's
    own gates refuse to ship."""

    def fail(msg):
        if fatal:
            sys.exit('specialty_tags: ' + msg)
        return msg

    tax = load_taxonomy(taxonomy_path)
    src = sqlite3.connect(f'file:{v7_path}?mode=ro', uri=True)
    try:
        tags, report, problems = compute_tags(tax, src)
    finally:
        src.close()
    if problems:
        msg = fail('%d gate problem(s):\n  ' % len(problems)
                   + '\n  '.join(problems[:40]))
        if not fatal:
            return {'gate_problems': [msg]}
        return None  # unreachable (fail exits), keeps linters honest
    # obstetrics gate: the frozen list + cross-tags + the v60 obstetrics
    # entries (new conditions whose system is the obstetrics subspecialty)
    # must tag exactly the entities the taxonomy + part-b name. The frozen
    # list itself is never extended: v60 entries are counted separately so
    # the 28 stays the 28.
    frozen = [x for s in tax['specialties'] for sub in s['subspecialties']
              if sub['id'] == 'obstetrics' for x in sub.get('entities', [])]
    cross_n = len([t for t in tax.get('cross_tags', [])
                   if t['subspecialty'] == 'obstetrics'])
    v60_ob = v60_obstetrics_ids(taxonomy_path)
    obstetrics = [e for e, t in tags.items() if 'obstetrics' in t['subspecialties']]
    # Cross-tagged means "obstetrics facet from a cross-tag, not from the
    # frozen list and not from a v60 system" — the v60 obstetrics entries
    # are not frozen, so they must be excluded here or the count is 16.
    cross_tagged = [e for e in obstetrics
                    if e not in set(frozen) and e not in v60_ob]
    v60_tagged = [e for e in obstetrics if e in v60_ob]
    if (len(obstetrics) != len(frozen) + cross_n + len(v60_ob)
            or len(cross_tagged) != cross_n or len(v60_tagged) != len(v60_ob)):
        msg = fail('obstetrics gate failed: %d entities carry the '
                   'obstetrics facet (expected %d = %d frozen + %d cross-tags '
                   '+ %d v60), %d of them cross-tagged (expected %d), '
                   '%d of them v60 (expected %d)'
                   % (len(obstetrics), len(frozen) + cross_n + len(v60_ob),
                      len(frozen), cross_n, len(v60_ob),
                      len(cross_tagged), cross_n, len(v60_tagged), len(v60_ob)))
        if not fatal:
            report['gate_problems'] = [msg]
            return report
    # Hybrid rule coverage gate (§3.4): for each paediatric branch, the set
    # of entities carrying the branch facet must equal the rule-covered ids
    # (derived from the DB in compute_tags) union the frozen exception rows
    # (staged in the taxonomy), with the exact expected sizes, and the staged
    # exception lists must be exactly the 28 Appendix B ids. A rule whose
    # coverage drifts — e.g. system inheritance implemented as (A) instead
    # of (B) — fails loudly here rather than silently losing branches.
    # A branch that flipped live (spec §6.1) carries its frozen exception
    # rows on the live subspecialty entry instead of in missing_subspecialties;
    # the live entry wins. New part-b entries also carry the facet: primary
    # entries via sys_map (their system is the branch id) and second-branch
    # entries via cross_tags — both are part of the expected set, so a live
    # branch's expected size is rule + exceptions + v60 + cross-tagged.
    # A v60 primary counts only once its branch is live (its system is in
    # sys_map): haematuria is already in part-b with primary
    # paediatric-nephrology, still to-build, so it carries no nephrology
    # facet yet and must not inflate that branch's expected set — it joins
    # the nephrology count when that branch flips and its entries land.
    staged = {}
    for m in tax.get('missing_subspecialties', []):
        staged[m['id']] = set(m.get('entities', []))
    for _spec_id, sub in _subspecialties(tax):
        if sub['id'] in RULE_BRANCH_EXPECTED_SIZES:
            staged[sub['id']] = set(sub.get('entities', []))
    live_systems = {sys_id for _spec_id, sub in _subspecialties(tax)
                    for sys_id in sub.get('systems', [])}
    for sub, expected_size in sorted(RULE_BRANCH_EXPECTED_SIZES.items()):
        facet_set = {e for e, t in tags.items() if sub in t['subspecialties']}
        exceptions = staged.get(sub, set())
        v60_ids = (v60_subspecialty_ids(sub, taxonomy_path)
                   if sub in live_systems else set())
        cross_ids = {t['entity_id'] for t in tax.get('cross_tags', [])
                     if t['subspecialty'] == sub}
        expected = (set(report['rule_expected'][sub]) | exceptions
                    | v60_ids | cross_ids)
        if exceptions != APPENDIX_B_EXCEPTIONS[sub]:
            msg = fail('hybrid rule gate failed: staged exceptions for %s '
                       'are not the Appendix B set (%d staged, %d expected; '
                       'extra %s, missing %s)'
                       % (sub, len(exceptions), len(APPENDIX_B_EXCEPTIONS[sub]),
                          sorted(exceptions - APPENDIX_B_EXCEPTIONS[sub])[:10],
                          sorted(APPENDIX_B_EXCEPTIONS[sub] - exceptions)[:10]))
            if not fatal:
                report['gate_problems'] = [msg]
                return report
        if facet_set != expected or len(facet_set) != expected_size:
            msg = fail('hybrid rule gate failed: %s facet set has %d entities '
                       '(expected %d = %d rule-covered + %d exceptions + %d v60 '
                       '+ %d cross-tagged); '
                       'extra %s, missing %s'
                       % (sub, len(facet_set), expected_size,
                          len(report['rule_expected'][sub]), len(exceptions),
                          len(v60_ids), len(cross_ids),
                          sorted(facet_set - expected)[:10],
                          sorted(expected - facet_set)[:10]))
            if not fatal:
                report['gate_problems'] = [msg]
                return report
    # age totals must sum to the CON total (Phase 0 gate, re-run here)
    age = report['age_group_totals']
    if sum(age.values()) != report['con_total']:
        msg = fail('age totals %s do not sum to the CON total %d'
                   % (age, report['con_total']))
        if not fatal:
            report['gate_problems'] = [msg]
            return report

    d.execute('INSERT OR REPLACE INTO k_layer VALUES (?,?,?,?,?)',
              (LAYER_ID, LAYER_PRIORITY, LAYER_NAME, LAYER_DESC, 0))
    # idempotent re-run on the same DB: drop this layer's rows first
    d.execute('DELETE FROM o_facet WHERE layer_id = ?', (LAYER_ID,))
    term_ids = {}
    for kind in FACET_KINDS:
        values = sorted({v for t in tags.values()
                         for v in (t['specialties'] if kind == 'specialty'
                                   else t['subspecialties'])})
        for value in values:
            term_ids[(kind, value)] = _get_or_create_term(d, kind, value)
    rows = 0
    for eid in sorted(tags):
        for kind, values in (('specialty', sorted(tags[eid]['specialties'])),
                             ('subspecialty', sorted(tags[eid]['subspecialties']))):
            for value in values:
                d.execute('INSERT INTO o_facet VALUES (?,?,?,?,?,?,?)',
                          (eid, kind, value, LAYER_ID, pack_seq,
                           term_ids[(kind, value)], 0))
                rows += 1
    report['layer'] = LAYER_ID
    report['layer_priority'] = LAYER_PRIORITY
    report['o_facet_rows'] = rows
    report['obstetrics_entities'] = len(obstetrics)
    report['obstetrics_cross_tagged'] = len(cross_tagged)
    report['obstetrics_v60'] = len(v60_tagged)
    report['gate_problems'] = []
    return report


# ─────────────────────────── Phase 1b: block registry ────────────────────────
def register_block_types(d, pack_seq):
    """Register the initial dynamic-block types in k_field_registry (§16).
    One row per type plus the container row. INSERT OR REPLACE: re-running a
    build must not duplicate registry rows (G4 grows by INSERT only — the
    content is identical on re-run, so replace is a no-op in practice)."""
    d.execute('INSERT OR REPLACE INTO k_field_registry VALUES (?,?,?,?,?)',
              ('k_entity', 'attrs.blocks', 'json',
               'Ordered list of typed content blocks for the condition '
               '(dynamic structure, final plan §4.2). Each block: block_id, '
               'type, scope, body, fields, sources, review, updated. '
               'Fallback chain per block: specialty+age view -> specialty '
               'view -> age perspective -> core.', pack_seq))
    for btype in sorted(BLOCK_TYPES):
        info = BLOCK_TYPES[btype]
        d.execute('INSERT OR REPLACE INTO k_field_registry VALUES (?,?,?,?,?)',
                  ('k_entity', f'attrs.blocks.{btype}', 'json',
                   f"{info['label']} block. Field shape: "
                   f"{json.dumps(info['fields'], ensure_ascii=False)}. "
                   f"{info['description']}", pack_seq))
    return {'block_types_registered': len(BLOCK_TYPES)}


def validate_blocks(blocks_by_entity, registry_types=None):
    """Validate stored blocks: unknown type, bad shape, or a scoped (view)
    block identical to a core block of the same entity all fail.
    `blocks_by_entity` maps entity_id -> list of block dicts (from
    k_entity.attrs JSON 'blocks'). Returns a list of problems (empty = ok)."""
    if registry_types is None:
        registry_types = set(BLOCK_TYPES)
    problems = []
    for eid in sorted(blocks_by_entity):
        blocks = blocks_by_entity[eid]
        if not isinstance(blocks, list):
            problems.append(f'{eid}: attrs.blocks is not a list')
            continue
        seen_ids = set()
        core_bodies = {}
        for i, b in enumerate(blocks):
            where = f'{eid} block #{i}'
            if not isinstance(b, dict):
                problems.append(f'{where}: not an object')
                continue
            for key in ('block_id', 'type', 'scope', 'body'):
                if key not in b:
                    problems.append(f"{where}: missing key {key!r}")
            if b.get('block_id') in seen_ids:
                problems.append(f"{where}: duplicate block_id {b.get('block_id')!r}")
            seen_ids.add(b.get('block_id'))
            btype = b.get('type')
            if btype not in registry_types:
                problems.append(f"{where}: unknown block type {btype!r} "
                                f"(not in the block registry)")
                continue
            scope = b.get('scope', '')
            if not _valid_scope(scope):
                problems.append(f"{where}: bad scope {scope!r}")
            if b.get('review') not in BLOCK_REVIEW_VALUES:
                problems.append(f"{where}: bad review value {b.get('review')!r} "
                                f"(expected one of {BLOCK_REVIEW_VALUES})")
            if 'sources' in b and not isinstance(b['sources'], list):
                problems.append(f"{where}: 'sources' is not a list")
            if 'fields' in b and not isinstance(b['fields'], dict):
                problems.append(f"{where}: 'fields' is not an object")
            # field-shape check: every declared field must have the right JSON type
            shape = BLOCK_TYPES.get(btype, {}).get('fields', {})
            for fname, ftype in shape.items():
                if fname in b.get('fields', {}) and not _field_matches(
                        b['fields'][fname], ftype):
                    problems.append(f"{where}: field {fname!r} does not match "
                                    f"declared shape {ftype!r}")
            if scope == BLOCK_SCOPES_CORE and isinstance(b.get('body'), str):
                core_bodies.setdefault(btype, set()).add(b['body'].strip())
        # identical view block = copy, not a view: fails the build
        for i, b in enumerate(blocks):
            if not isinstance(b, dict) or b.get('scope') == BLOCK_SCOPES_CORE:
                continue
            if (isinstance(b.get('body'), str)
                    and b['body'].strip() in core_bodies.get(b.get('type'), set())):
                problems.append(f"{eid} block #{i} ({b.get('block_id')!r}): "
                                f"scoped block identical to the core "
                                f"{b.get('type')!r} block (a copy, not a view)")
    return problems


def _valid_scope(scope):
    if scope == BLOCK_SCOPES_CORE:
        return True
    if scope in ('adult', 'paediatric'):
        return True
    if '+' in scope:
        spec, age = scope.split('+', 1)
        return _is_specialty(spec) and age in ('adult', 'paediatric')
    return _is_specialty(scope)


def _is_specialty(scope):
    try:
        tax = load_taxonomy()
    except (OSError, ValueError):
        return False
    return scope in {s['id'] for s in tax['specialties']}


_FIELD_TYPE_MAP = {'text': str, 'integer': int, 'real': (int, float),
                   'boolean': bool, 'json': (dict, list, str, int, float, bool),
                   'date': str}


def _field_matches(value, ftype):
    if ftype == '[text]':
        return isinstance(value, list) and all(isinstance(x, str) for x in value)
    want = _FIELD_TYPE_MAP.get(ftype)
    if want is None:
        return True
    if want is bool:
        return isinstance(value, bool)
    if want is int:
        return isinstance(value, int) and not isinstance(value, bool)
    return isinstance(value, want)


def validate_blocks_in_db(d):
    """Scan k_entity.attrs for stored 'blocks' and validate them. No blocks
    exist in the shipped database yet, so this passes vacuously today and
    gates Phase 3 content the moment blocks are authored."""
    blocks_by_entity = {}
    for eid, attrs in d.execute(
            "SELECT entity_id, attrs FROM k_entity WHERE attrs IS NOT NULL "
            "AND attrs != '{}'"):
        try:
            parsed = json.loads(attrs)
        except ValueError:
            continue
        if isinstance(parsed, dict) and 'blocks' in parsed:
            blocks_by_entity[eid] = parsed['blocks']
    problems = validate_blocks(blocks_by_entity)
    return {'entities_with_blocks': len(blocks_by_entity),
            'blocks_checked': sum(len(v) for v in blocks_by_entity.values()
                                  if isinstance(v, list)),
            'problems': problems}


def import_v60_blocks(d, pack_seq, taxonomy_path=TAXONOMY_PATH):
    """Store each wired v60 entity's blocks in k_entity.attrs (final plan
    §4.2: blocks in stored order, rendered by type). Reads the part-b files,
    validates them with validate_blocks (any problem fails the build with
    ValueError), and writes canonical JSON {"blocks": [...]} (sort_keys,
    compact separators, ensure_ascii=False) — deterministic, so the content
    hash is stable across runs. An entity counts as wired only when its
    k_entity.system_code equals the part-b file's subspecialty — except the
    POI fold (old entity, old system 'female'), which Ahmed's fold decision
    (2026-12-31) wires with its CON blocks as base. A part-b id missing
    from k_entity is skipped with a
    reason recorded. Idempotent: re-running a build rewrites identical attrs
    (existing attrs keys are preserved; only 'blocks' is set)."""
    pdir = v60_part_b_dir(taxonomy_path)
    if pdir is None:
        return {'entities_with_blocks': 0, 'blocks_stored': 0, 'skipped': [],
                'problems': ['part-b directory missing']}
    docs = {}
    for p in sorted(glob.glob(os.path.join(pdir, '*.json'))):
        with open(p, encoding='utf-8') as f:
            doc = json.load(f)
        docs[doc['id']] = doc
    problems = validate_blocks({eid: doc.get('blocks', [])
                                for eid, doc in docs.items()})
    if problems:
        raise ValueError('v60 part-b blocks failed validation:\n  '
                         + '\n  '.join(problems[:40]))
    wired, skipped, stored = 0, [], 0
    for eid in sorted(docs):
        doc = docs[eid]
        row = d.execute('SELECT system_code, attrs FROM k_entity '
                        'WHERE entity_id = ?', (eid,)).fetchone()
        if row is None:
            skipped.append({'id': eid, 'reason': 'not in k_entity'})
            continue
        if row[0] != doc.get('subspecialty') and not (
                eid == 'CON:premature-ovarian-insufficiency'
                and row[0] == 'female'):
            skipped.append({'id': eid,
                            'reason': 'k_entity.system_code %r != part-b '
                                      'subspecialty %r (id collision: draft '
                                      'excluded)' % (row[0], doc.get('subspecialty'))})
            continue
        try:
            existing = json.loads(row[1]) if row[1] not in (None, '', '{}') else {}
        except ValueError:
            existing = {}
        if not isinstance(existing, dict):
            existing = {}
        existing['blocks'] = doc.get('blocks', [])
        d.execute('UPDATE k_entity SET attrs = ? WHERE entity_id = ?',
                  (json.dumps(existing, sort_keys=True, separators=(',', ':'),
                              ensure_ascii=False), eid))
        wired += 1
        stored += len(doc.get('blocks', []))
    return {'entities_with_blocks': wired, 'blocks_stored': stored,
            'skipped': skipped, 'problems': []}


# ── Phase 3: scoped blocks on existing catalogue entities ──────────────────
# Sources (all under data-src/v60/): must-write-34/*.scoped-blocks.json,
# duplicate-handling/*.scoped-blocks.json, pathway-fold-11-12/*.assessment.json,
# canonical-pairs-cross-refs.json.
#
# Scope vocabulary (final plan §4.2 rule 2: scope is core or a specialty/age):
# the scoped files carry scope 'specialty' (invalid) plus a branch id. The
# loader normalizes scope to the branch's PARENT specialty and keeps the
# branch in fields.subspecialty, so to-build branches (general-surgery,
# cardiothoracic-surgery) wire now and can promote to scope when they go
# live. The 34 bodies are multi-aspect prose by design (see the
# 'specialty-scoped' registry entry): they are NOT re-drafted into typed
# blocks. Wiring is build-pipeline only (into k_entity.attrs at v11, like
# import_v60_blocks): data-src/json is untouched, source files stay as
# authored. No v7 sections are created for these blocks: the host entities
# already have their own sections, and a second section with the same
# heading would collide; the blocks render from the registry (Phase 2/4).
_V60_SCOPED_DIRS = ('must-write-34', 'duplicate-handling', 'pathway-fold-11-12',
                    'fetal-family-folds')
# duplicate-handling files carry no scope_specialty: branch per host, from
# the duplicate-handling README mapping table (reproductive-endocrinology /
# fetal-medicine / urogynaecology / family-planning as the draft's branch).
_DUPLICATE_HANDLING_BRANCH = {
    'EXP3-ovarian-hyperstimulation-syndrome': 'reproductive-endocrinology',
    'V45-fetal-growth-restriction': 'fetal-medicine',
    'V45-menopause': 'family-planning',
    'V45-oligohydramnios': 'fetal-medicine',
    'V45-pelvic-organ-prolapse': 'urogynaecology',
    'V45-polyhydramnios': 'fetal-medicine',
    'V45-recurrent-miscarriage': 'reproductive-endocrinology',
    'V45-stress-urinary-incontinence': 'urogynaecology',
    'V47-overactive-bladder': 'urogynaecology',
    'V47-urge-urinary-incontinence': 'urogynaecology',
}
# pathway-fold files carry no scope_specialty either: all five fold the
# amenorrhoea / infertility pathways, i.e. reproductive-endocrinology.
_PATHWAY_FOLD_BRANCH = 'reproductive-endocrinology'
# fetal-family fold files name the host entity directly (CON: id, not a
# source record id) and carry no scope_specialty: branch per host. The
# vasomotor fold keeps the same branch as the host's duplicate-handling
# blocks (family-planning, per the duplicate-handling README mapping);
# Soi Fon's host decision 2026-12-17 keeps the host CON:menopause.
_FETAL_FAMILY_FOLD_BRANCH = {
    'CON:menopause': 'family-planning',
}
# must-write-34 scope override (must-write-34 README, QA-confirmed scope,
# superseding the file's worklist bucket): labial adhesions is Paediatric &
# Adolescent Gynaecology primary / Paediatric Surgery secondary;
# general-surgery is the worklist bucket only. PAG has no branch id yet, so
# the block scopes to obstetrics-gynaecology with the live secondary branch
# in fields.subspecialty.
_LABIAL_ADHESIONS_SCOPE = ('obstetrics-gynaecology', 'paediatric-surgery')


def _scoped_parent_specialty(tax, branch):
    """Parent top-level specialty of a branch id (live subspecialty, or a
    to-build branch from missing_subspecialties). None if unknown."""
    for spec in tax['specialties']:
        for sub in spec.get('subspecialties', []):
            if sub['id'] == branch:
                return spec['id']
    for m in tax.get('missing_subspecialties', []):
        if m['id'] == branch:
            return m['specialty']
    return None


def _resolve_record_host(d, src_dir, record_id, source_file, entity_name):
    """Map a source record id to its k_entity CON: id. Verifies the record
    exists in the named source file (or any data-src/json file), its name
    matches the file's entity_name, and the normalized name maps to exactly
    one CON row (drug-class rows may share the name — they are excluded).
    Returns (entity_id, reason-or-None)."""
    files = ([os.path.join(src_dir, 'json', os.path.basename(source_file))]
             if source_file else
             sorted(glob.glob(os.path.join(src_dir, 'json', '*.json'))))
    if record_id.startswith('CON:'):
        # A CON: id is already a k_entity id (fetal-family fold files name
        # the host entity directly, not a source record). Verify it exists
        # and the name matches the file's entity_name when given.
        row = d.execute("SELECT entity_id, canonical_name FROM k_entity "
                        "WHERE entity_id = ? AND type = 'CON'",
                        (record_id,)).fetchone()
        if row is None:
            return None, 'entity %s not in k_entity' % record_id
        if entity_name is not None and (mnorm(strip_paren(row[1] or ''))
                                        != mnorm(strip_paren(entity_name))):
            return None, ('entity %s name %r != file entity_name %r'
                          % (record_id, row[1], entity_name))
        return record_id, None
    found = None
    for jf in files:
        if not os.path.isfile(jf):
            continue
        with open(jf, encoding='utf-8') as f:
            records = json.load(f)
        for r in records:
            if r.get('id') == record_id:
                found = (jf, r)
    if found is None:
        return None, 'record %s not found in %s' % (
            record_id, source_file or 'data-src/json')
    _jf, r = found
    if entity_name is not None and (mnorm(strip_paren(r.get('name') or ''))
                                    != mnorm(strip_paren(entity_name))):
        return None, ('record %s name %r != file entity_name %r'
                      % (record_id, r.get('name'), entity_name))
    key = mnorm(strip_paren(r.get('name') or ''))
    # Conditions only: drug-class rows (e.g. CLS:overactive-bladder) share
    # condition names, so the lookup must not see them.
    rows = d.execute("SELECT entity_id, canonical_name FROM k_entity "
                     "WHERE type = 'CON'").fetchall()
    hits = [eid for eid, cn in rows if mnorm(strip_paren(cn)) == key]
    if len(hits) == 1:
        return hits[0], None
    if len(hits) == 2:
        # Paediatric split: the name maps to a twin pair (adult bare id +
        # '<id>-paediatric'). The scoped block names one source record, and
        # that record's population picks the twin that owns it.
        pair = sorted(hits)
        if pair[1] == pair[0] + '-paediatric':
            pop = (r.get('population') or '').strip().lower()
            if pop == 'paediatric':
                return pair[1], None
            if pop == 'adult':
                return pair[0], None
    return None, ('record %s name %r maps to %d k_entity rows: %s'
                  % (record_id, r.get('name'), len(hits), hits))


def import_v60_scoped_blocks(d, pack_seq, taxonomy_path=TAXONOMY_PATH):
    """Store the Phase 3 scoped blocks on existing catalogue entities in
    k_entity.attrs. Reads the four scoped-block dirs plus the authored
    canonical-pairs cross-refs, normalizes scope (see above), validates the
    normalized blocks with validate_blocks (any problem fails the build with
    ValueError), and appends them to each host's attrs.blocks (existing attrs
    keys preserved; nothing overwritten). A host that cannot be resolved is
    skipped with a reason recorded; the build gate requires zero skips.
    Idempotent: re-running a build rewrites identical attrs."""
    tax = load_taxonomy(taxonomy_path)
    src_dir = os.path.dirname(os.path.abspath(taxonomy_path))
    v60_dir = os.path.join(src_dir, 'v60')
    jobs = []  # (host_entity_id, [normalized blocks], provenance)
    skipped = []
    # 1. scoped-block files: host identified by source record id.
    for sub in _V60_SCOPED_DIRS:
        pdir = os.path.join(v60_dir, sub)
        if not os.path.isdir(pdir):
            return {'entities_with_blocks': 0, 'blocks_stored': 0, 'skipped': [],
                    'problems': ['%s directory missing' % sub]}
        for p in sorted(glob.glob(os.path.join(pdir, '*.json'))):
            with open(p, encoding='utf-8') as f:
                doc = json.load(f)
            rid = doc.get('entity_id')
            if sub == 'must-write-34':
                branch = doc.get('scope_specialty')
            elif sub == 'duplicate-handling':
                branch = _DUPLICATE_HANDLING_BRANCH.get(rid)
            elif sub == 'fetal-family-folds':
                branch = _FETAL_FAMILY_FOLD_BRANCH.get(rid)
            else:
                branch = _PATHWAY_FOLD_BRANCH
            if not branch:
                skipped.append({'id': rid, 'reason': 'no branch for %s' % sub})
                continue
            if rid == 'EXP9-labial-adhesions':
                scope, branch = _LABIAL_ADHESIONS_SCOPE
            else:
                scope = _scoped_parent_specialty(tax, branch)
            if scope is None:
                skipped.append({'id': rid,
                                'reason': 'unknown branch %r' % branch})
                continue
            eid, reason = _resolve_record_host(
                d, src_dir, rid, doc.get('existing_source_file'),
                doc.get('entity_name'))
            if eid is None:
                skipped.append({'id': rid, 'reason': reason})
                continue
            normed = []
            for b in doc.get('blocks', []):
                nb = dict(b)
                nb['scope'] = scope
                fields = dict(b.get('fields') or {})
                fields['subspecialty'] = branch
                nb['fields'] = fields
                normed.append(nb)
            jobs.append((eid, normed, '%s/%s' % (sub, os.path.basename(p))))
    # 2. authored cross-ref blocks (canonical pairs and reciprocal
    # cross-links held from a part-b entry): host identified by CON: id.
    pairs = {'blocks': []}
    for fname in ('canonical-pairs-cross-refs.json',
                  'reciprocal-cross-refs.json'):
        pairs_path = os.path.join(v60_dir, fname)
        if not os.path.isfile(pairs_path):
            return {'entities_with_blocks': 0, 'blocks_stored': 0,
                    'skipped': [], 'problems': [fname + ' missing']}
        with open(pairs_path, encoding='utf-8') as f:
            pairs['blocks'].extend(
                dict(item, _file=fname)
                for item in json.load(f).get('blocks', []))
    for item in pairs.get('blocks', []):
        eid = item['entity_id']
        row = d.execute('SELECT entity_id FROM k_entity WHERE entity_id = ?',
                        (eid,)).fetchone()
        if row is None:
            skipped.append({'id': eid, 'reason': 'not in k_entity'})
            continue
        ref = (item['block'].get('fields') or {}).get('ref')
        if ref is not None and d.execute(
                'SELECT entity_id FROM k_entity WHERE entity_id = ?',
                (ref,)).fetchone() is None:
            skipped.append({'id': eid, 'reason': 'ref %s not in k_entity' % ref})
            continue
        jobs.append((eid, [dict(item['block'])], item.get('_file')))
    # validate the normalized blocks before writing anything
    by_entity = {}
    for eid, blocks, _prov in jobs:
        by_entity.setdefault(eid, []).extend(blocks)
    problems = validate_blocks(by_entity)
    if problems:
        raise ValueError('v60 scoped blocks failed validation:\n  '
                         + '\n  '.join(problems[:40]))
    wired, stored = 0, 0
    for eid in sorted(by_entity):
        blocks = by_entity[eid]
        row = d.execute('SELECT attrs FROM k_entity WHERE entity_id = ?',
                        (eid,)).fetchone()
        if row is None:
            skipped.append({'id': eid, 'reason': 'not in k_entity'})
            continue
        try:
            existing = json.loads(row[0]) if row[0] not in (None, '', '{}') else {}
        except ValueError:
            existing = {}
        if not isinstance(existing, dict):
            existing = {}
        have = existing.get('blocks') or []
        # Replace-in-place by block_id (so a re-import rewrites byte-identical
        # attrs), then append genuinely new blocks.
        new_by_id = {b.get('block_id'): b for b in blocks}
        merged = [new_by_id.get(b.get('block_id'), b)
                  if isinstance(b, dict) else b for b in have]
        present = {b.get('block_id') for b in merged if isinstance(b, dict)}
        merged.extend(b for b in blocks if b.get('block_id') not in present)
        existing['blocks'] = merged
        d.execute('UPDATE k_entity SET attrs = ? WHERE entity_id = ?',
                  (json.dumps(existing, sort_keys=True, separators=(',', ':'),
                              ensure_ascii=False), eid))
        wired += 1
        stored += len(blocks)
    return {'entities_with_blocks': wired, 'blocks_stored': stored,
            'skipped': skipped, 'problems': []}


def run_specialty_queries(d, report, fatal=True):
    """Run the Phase 1 app-query-suite additions against the built v11 DB.
    Returns (results, problems): results maps query name -> rows, problems is
    a list of gate failures (empty = ok). With fatal=True (CLI use) the first
    failure stops with SystemExit; with fatal=False (tools/build_v11.py) the
    problems are returned for the build gates."""
    con_total = report['con_total']
    out = {}
    problems = []
    for name, sql in SPECIALTY_QUERIES:
        out[name] = d.execute(sql).fetchall()
    # gates (values are computed from the same tagging run, not hard-coded)
    if out['specialty_coverage'][0][0] != con_total:
        problems.append('specialty coverage %s != CON total %d'
                        % (out['specialty_coverage'][0][0], con_total))
    if out['con_without_specialty'][0][0] != 0:
        problems.append('%d CON have zero specialties'
                        % out['con_without_specialty'][0][0])
    # The tagging report may lack obstetrics_entities when apply_tagging
    # returned early on a gate failure; report that cleanly instead of
    # crashing on the missing key (the gates in build_v11 refuse to ship).
    expected_ob = report.get('obstetrics_entities')
    if expected_ob is None:
        problems.append('specialty tagging report has no obstetrics_entities '
                        '(tagging gate failed upstream)')
    elif out['obstetrics_subspecialty'][0][0] != expected_ob:
        problems.append('obstetrics subspecialty covers %s entities, expected %s '
                        '(%s frozen + %s cross-tags + %s v60)'
                        % (out['obstetrics_subspecialty'][0][0],
                           expected_ob,
                           expected_ob
                           - report.get('obstetrics_cross_tagged', 0)
                           - report.get('obstetrics_v60', 0),
                           report.get('obstetrics_cross_tagged', 0),
                           report.get('obstetrics_v60', 0)))
    age = dict(out['age_group_totals'])
    expected_age = report['age_group_totals']
    if age != expected_age:
        problems.append('age totals from the built DB %s != tagging report %s'
                        % (age, expected_age))
    if problems and fatal:
        sys.exit('specialty_tags: specialty-query gate failed:\n  '
                 + '\n  '.join(problems))
    return out, problems


# ─────────────────────────────────── CLI ─────────────────────────────────────
def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--check', action='store_true',
                    help='validate taxonomy + compute tags against the v7 DB (read-only)')
    ap.add_argument('--apply', action='store_true',
                    help='apply tagging + block registry to a v11 DB file')
    ap.add_argument('--db', default=None, help='database path (v7 for --check, v11 for --apply)')
    ap.add_argument('--taxonomy', default=TAXONOMY_PATH)
    args = ap.parse_args()
    if args.check:
        db_path = args.db or DEFAULT_V7
        src = sqlite3.connect(f'file:{db_path}?mode=ro', uri=True)
        try:
            tax = load_taxonomy(args.taxonomy)
            tags, report, problems = compute_tags(tax, src)
        finally:
            src.close()
        if problems:
            sys.exit('specialty_tags --check: %d problem(s):\n  ' % len(problems)
                     + '\n  '.join(problems[:40]))
        print(json.dumps(report, indent=1, ensure_ascii=False))
        return
    if args.apply:
        if not args.db:
            sys.exit('--apply needs --db <v11 database>')
        d = sqlite3.connect(args.db)
        d.execute('PRAGMA foreign_keys = ON')
        try:
            report = apply_tagging(d, 1, args.taxonomy)
            reg = register_block_types(d, 1)
            blocks = validate_blocks_in_db(d)
            if blocks['problems']:
                sys.exit('specialty_tags --apply: block gate failed:\n  '
                         + '\n  '.join(blocks['problems'][:40]))
            queries, q_problems = run_specialty_queries(d, report)
            if q_problems:
                sys.exit('specialty_tags --apply: specialty-query gate failed:\n  '
                         + '\n  '.join(q_problems))
            print(json.dumps({'report': report, 'block_registry': reg,
                              'blocks_checked': blocks,
                              'specialty_queries': {k: v for k, v in queries.items()}},
                             indent=1, ensure_ascii=False, default=str))
            d.commit()
        finally:
            d.close()
        return
    ap.print_help()
    return 2


if __name__ == '__main__':
    sys.exit(main())
