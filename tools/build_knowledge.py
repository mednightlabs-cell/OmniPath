#!/usr/bin/env python3
"""Build the intermediate v7 knowledge database (data-build/knowledge.db; tools/build_v11.py then packages the asset) — the offline knowledge graph (organisms, conditions, drugs, classes)
plus the timed care paths of every condition (schema v7).

Inputs (data-src/): organisms.json, json/<System>.json x17 (adult + paediatric
records, tagged "population": "adult" | "paediatric"), pharma.json (unified drug
records).  Output: knowledge.db + build_report.json

One command, one artifact: after the auto-linker has marked up the section text, tools/carepath.py
derives each condition's care-path tree IN MEMORY (etiology -> pathogenesis -> diagnosis ->
treatment categories with dose rows -> complications ordered by onset -> follow-up) and the trees
are compiled straight into the path_* tables here. There are no intermediate JSON files to
regenerate or keep in sync: edit any source file, rerun this build, and every care path updates.
"""
import json, os, re, sys, glob, sqlite3, collections, subprocess, time, hashlib, zlib
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
from kb_common import *
import carepath
import facet_normalize as fnorm
import build_cache

# v61 Phase 5: incremental builds. Unless --force is given, the build is
# skipped when the fingerprint of every input (data-src/ + the builder code
# below) matches the manifest recorded by the last successful build and all
# outputs still exist. Any input change rebuilds from scratch.
FORCE = '--force' in sys.argv
_argv = [a for a in sys.argv[1:] if a != '--force']
SRC = _argv[0] if len(_argv) > 0 else os.path.join(HERE, '..', 'data-src')
OUT = _argv[1] if len(_argv) > 1 else os.path.join(HERE, '..', 'data-build')   # intermediate v7 database; tools/build_v11.py packages it
CACHE_MANIFEST = os.path.join(OUT, '.build-cache.json')
CACHE_INPUTS = [SRC] + [os.path.join(HERE, f) for f in
                        ('build_knowledge.py', 'build_cache.py', 'kb_common.py',
                         'carepath.py', 'facet_normalize.py',
                         # imported by load_v60_part_b; SRC dir above already
                         # covers data-src/v60, timeline and expansion data
                         'specialty_tags.py')]
os.makedirs(OUT, exist_ok=True)
REPORT = {'repairs': {}, 'counts': {}, 'matches': [], 'warnings': []}

def load_json(path):
    # Context manager so the file is always closed (ResourceWarning fix,
    # v61 sections 1-7 task 9): bare json.load(open(...)) leaked the handle
    # until GC. Behaviour identical: utf-8 JSON, same exceptions.
    with open(path, encoding='utf-8') as f:
        return json.load(f)

ADULT_FILES = [('Cardio', 'cardio', 'Cardiovascular'), ('CNS', 'nervous', 'Nervous system'), ('Endo', 'endocrine', 'Endocrine'),
               ('Female', 'female', 'Female reproductive'), ('General', 'general', 'General pathology'), ('GIT', 'gi', 'Gastrointestinal'),
               ('Heme', 'haem', 'Haematology'), ('Immune', 'immune', 'Immunology'), ('Male', 'male', 'Male reproductive'),
               ('MSK', 'msk', 'Musculoskeletal'), ('Renal', 'renal', 'Renal & urinary'), ('Respa', 'resp', 'Respiratory'), ('Skin', 'skin', 'Skin'),
               ('GeneralPaediatrics', 'paed-general', 'General paediatrics'), ('Infectious', 'infectious', 'Infectious diseases'), ('Nutrition', 'nutrition', 'Nutrition & metabolism'), ('Rheum', 'rheum', 'Rheumatology'),
               ('Psychiatry', 'psychiatry', 'Psychiatry'), ('ENT', 'ent', 'Ear, nose & throat'), ('Eye', 'eye', 'Eye'), ('Dental', 'dental', 'Dental'), ('Emergency', 'emergency', 'Emergency, toxicology & trauma')]

# Order of the old Combined paediatrics.json system blocks
# (Cardio, CNS, ENDO, NUT, GEN, INF, GIT, HEME, RESPA, RHEUM). The paediatric
# pass must read the merged system files in this order: multi-system condition
# groups keep the exact record order the old file had, and perspective keys
# ('paeds' vs 'paeds-<system>') plus derived path timings depend on that order.
PAEDS_FILES = [('Cardio', 'cardio', 'Cardiovascular'), ('CNS', 'nervous', 'Nervous system'), ('Endo', 'endocrine', 'Endocrine'),
               ('Nutrition', 'nutrition', 'Nutrition & metabolism'), ('GeneralPaediatrics', 'paed-general', 'General paediatrics'),
               ('Infectious', 'infectious', 'Infectious diseases'), ('GIT', 'gi', 'Gastrointestinal'),
               ('Heme', 'haem', 'Haematology'), ('Respa', 'resp', 'Respiratory'), ('Rheum', 'rheum', 'Rheumatology'),
               # Expansion steps add paediatric records to the remaining system files;
               # appended after the original order so existing grouping is unchanged.
               ('Female', 'female', 'Female reproductive'), ('General', 'general', 'General pathology'),
               ('Male', 'male', 'Male reproductive'), ('MSK', 'msk', 'Musculoskeletal'),
               ('Renal', 'renal', 'Renal & urinary'), ('Skin', 'skin', 'Skin'),
               ('Psychiatry', 'psychiatry', 'Psychiatry'), ('ENT', 'ent', 'Ear, nose & throat'),
               ('Eye', 'eye', 'Eye'), ('Dental', 'dental', 'Dental'),
               ('Emergency', 'emergency', 'Emergency, toxicology & trauma'), ('Immune', 'immune', 'Immunology')]
PAEDS_SYS = {'Cardio': ('cardio', 'Cardiovascular'), 'CNS': ('nervous', 'Nervous system'), 'ENDO': ('endocrine', 'Endocrine'),
             'GEN': ('paed-general', 'General paediatrics'), 'GIT': ('gi', 'Gastrointestinal'), 'HEME': ('haem', 'Haematology'),
             'INF': ('infectious', 'Infectious diseases'), 'NUT': ('nutrition', 'Nutrition & metabolism'), 'RESPA': ('resp', 'Respiratory'),
             'RHEUM': ('rheum', 'Rheumatology')}
SYSTEMS = collections.OrderedDict()
for _, sid, nm in ADULT_FILES: SYSTEMS[sid] = nm
for sid, nm in PAEDS_SYS.values(): SYSTEMS.setdefault(sid, nm)
SYSTEMS['infectious'] = 'Infectious diseases'
TYPE_LABEL = {'bacteriology': 'Bacterium', 'virology': 'Virus', 'mycology': 'Fungus', 'parasitology': 'Parasite'}

ENT = collections.OrderedDict()      # id -> dict
EDGES = {}                           # (src, rel, dst) -> {how, note}
RECORD_ID_MAP = collections.defaultdict(set)  # source record id -> {entity ids} (v60 cross-link retargets; see load_v60_part_b)
# Paediatric split (v60.3): adult twin id -> paediatric twin id, and the reverse.
# Populated by the paediatric pass (base shared entities) and load_v60_part_b
# (shared part-b files). The loader-only split: source JSONs are untouched.
TWIN_MAP = {}                        # 'CON:<slug>' -> 'CON:<slug>-paediatric'
PAED_TWIN_OF = {}                    # 'CON:<slug>-paediatric' -> 'CON:<slug>'

def entity_age(e):
    """'adult' / 'paediatric' / 'mixed' for one entity, from its kind='age'
    facets when derived, else from its perspective prefixes. Post-split every
    CON entity is single-age; 'mixed' only occurs for pre-split input or for
    entities with no age (ORG/DRG/CLS), which default to the adult twin when
    a twin decision is needed."""
    ages = {v for k, v in e.get('facets', []) if k == 'age'}
    if ages == {'Paediatric'}: return 'paediatric'
    if ages == {'Adult'}: return 'adult'
    persps = e.get('persp', {})
    has_p = any(p.startswith('paeds') for p in persps)
    has_a = any(p.startswith('adult') for p in persps)
    if has_p and not has_a: return 'paediatric'
    if has_a and not has_p: return 'adult'
    return 'mixed'
INV = {'CAUSES': 'CAUSED_BY', 'CAUSED_BY': 'CAUSES', 'TREATS': 'TREATED_BY', 'TREATED_BY': 'TREATS',
       'ACTIVE_AGAINST': 'TREATED_WITH', 'TREATED_WITH': 'ACTIVE_AGAINST', 'MEMBER_OF': 'HAS_MEMBER', 'HAS_MEMBER': 'MEMBER_OF',
       'INTERACTS_WITH': 'INTERACTS_WITH', 'MENTIONS': 'MENTIONED_IN', 'MENTIONED_IN': 'MENTIONS'}
RANK = {'structured': 3, 'indication': 2, 'mention': 1}
# Auto-linker overlap priority (same order as the ambiguous-alias rule in
# build_linker): when a V60 condition alias is the longest match at a span
# start, a drug/class alias at the same start keeps its link instead. The
# care path derives dosing from DRG/CLS refs, so a new condition alias must
# not shadow a drug alias (v60 Phase 1: 'levonorgestrel' inside
# 'levonorgestrel intrauterine system' kept its DRG link; the condition
# reading is still reachable by search). The preference applies ONLY to v60
# aliases: old-vs-old overlaps keep longest-wins.
LINK_PRIO = {'DRG': 0, 'ORG': 1, 'CON': 2, 'CLS': 3}

def new_entity(eid, typ, name, subtitle='', system='', summary=''):
    e = ENT.setdefault(eid, {'id': eid, 'type': typ, 'name': name, 'subtitle': subtitle, 'system': system, 'summary': summary,
                             'persp': collections.OrderedDict(), 'sections': [], 'aliases': [], 'facets': [], 'systems': []})
    return e

def add_alias(eid, text, kind='name', cs=False):
    if text and len(text.strip()) >= 2: ENT[eid]['aliases'].append((text.strip(), kind, cs))

def add_edge(src, rel, dst, how='mention', note=''):
    if src == dst: return
    for s, r, d in ((src, rel, dst), (dst, INV[rel], src)):
        cur = EDGES.get((s, r, d))
        if cur is None or RANK[how] > RANK[cur['how']]: EDGES[(s, r, d)] = {'how': how, 'note': note}

def add_section(eid, persp, heading, body):
    body = (body or '').strip()
    if body: ENT[eid]['sections'].append([persp, heading, body])

# ───────────────────────── organisms ─────────────────────────
def leaf_strings(value):
    """Every non-blank scalar inside a JSON value, in document order (the profile text used for deep search)."""
    if isinstance(value, dict): return [t for v in value.values() for t in leaf_strings(v)]
    if isinstance(value, list): return [t for v in value for t in leaf_strings(v)]
    return [] if value is None or not str(value).strip() else [str(value)]

def load_organisms():
    d = load_json(os.path.join(SRC, 'organisms.json'))
    skip = {'id', 'name', 'category', 'pathogenType', 'specialty', 'facets', 'facetLabels', 'tags'}
    for o in d['organisms']:
        eid = 'ORG:' + o['id']
        sub = TYPE_LABEL.get(o.get('pathogenType'), pretty(o.get('pathogenType', '')))
        e = new_entity(eid, 'ORG', o['name'], sub, 'infectious', '')
        e['category'] = o.get('category', ''); e['legacy_id'] = o['id']
        e['persp']['main'] = 'Overview'
        summ = ''
        for k, v in o.items():
            if k in skip: continue
            t = flat(v)
            if k == 'description' and t: summ = t
            add_section(eid, 'main', pretty(k), t)
        e['summary'] = first_sentence(summ or flat(o.get('pathogenesis')) or flat(o.get('morphology')), 200)
        # Everything the organism screens used to derive from organisms.json at runtime is now precomputed:
        # filter facets (+ pathogen type and category), the full profile for cards/details, and a deep-text index.
        for kind, values in (o.get('facets') or {}).items():
            e['facets'].extend((kind, v) for v in values if isinstance(v, str) and v.strip())
        for kind in ('pathogenType', 'category'):
            if o.get(kind): e['facets'].append((kind, o[kind]))
        # v48 hierarchy facets alongside the raw codes (which the app filters
        # on): discipline label, category display label and category parent
        # group, plus resistance/replication index facets derived from the
        # sections this record already carries (tools/facet_normalize.py).
        if o.get('pathogenType'):
            e['facets'].append(('organism_type', fnorm.ORGANISM_TYPE_LABEL.get(o['pathogenType'], pretty(o['pathogenType']))))
        if o.get('category'):
            e['facets'].append(('category_label', fnorm.CATEGORY_LABEL.get(o['category'], pretty(o['category']))))
            e['facets'].append(('category_group', fnorm.category_group(o.get('pathogenType', ''), o['category'])))
        e['facets'].extend(fnorm.organism_derived_facets(o))
        e['doc'] = o
        e['deep_text'] = norm(' '.join(leaf_strings(o)))
        e['facet_tags'] = o.get('facetLabels', {})
        add_alias(eid, o['name'], 'name')
        add_alias(eid, strip_paren(o['name']), 'name')
        for p in parens(o['name']):
            if re.fullmatch(r'[A-Z][A-Za-z0-9\-/]{1,9}', p.strip()) and sum(c.isupper() or c.isdigit() for c in p) >= 2: add_alias(eid, p, 'abbr', cs=True)
            elif len(p.split()) >= 2 and len(p.strip()) >= 10: add_alias(eid, p, 'synonym')
        m = re.match(r'^([A-Z][a-z]+)\s+([a-z]{3,})\b', strip_paren(o['name']))
        if m: add_alias(eid, f'{m.group(1)[0]}. {m.group(2)}', 'abbr', cs=True)
    REPORT['counts']['organisms'] = len(d['organisms'])

# ───────────────────────── conditions ─────────────────────────
def key_set(name):
    ks = {mnorm(strip_paren(name)), mnorm(name)}
    for p in parens(name):
        if len(mnorm(p)) >= 2: ks.add(mnorm(p))
    ks.discard('')
    return ks

def core_tokens(name): return set(mnorm(strip_paren(name)).split())

def dose_unit(k):
    k = k.rstrip(':'); parts = k.split('Per')
    return '/'.join([parts[0]] + [p.lower() for p in parts[1:]]).replace('M2', 'm²')

def fmt_val(v):
    if isinstance(v, dict): return ', '.join(f'{pretty(a).lower()} {b}' for a, b in v.items())
    return str(v)

def dose_row(row):
    rng = row.get('weightRange') or row.get('ageRange') or ''
    d = row.get('dose') or {}
    parts = []
    if isinstance(d, dict):
        for k, v in d.items():
            if k in ('interval', 'quickCalculation', 'description') or v in (None, ''): continue
            parts.append(f'{fmt_val(v)} {dose_unit(k)}')
        if d.get('interval'): parts.append(str(d['interval']))
        if d.get('description'): parts.append('(' + str(d['description']) + ')')
    elif d: parts.append(str(d))
    if row.get('maxDose'): parts.append('max ' + str(row['maxDose']))
    if row.get('reference'): parts.append('— ' + str(row['reference']))
    s = ' '.join(parts)
    return f'{rng}: {s}' if rng and rng != 'any' else (s if rng == 'any' else s)

def paeds_pharm_text(treat):
    """Returns (text, drugs[(name,line,indication)])."""
    lines, drugs = [], []
    for ph in treat.get('pharmacological') or []:
        if not isinstance(ph, dict) or not ph.get('drug'): continue
        line = ph.get('lineOfTreatment') or ph.get('lineOfreatment') or ph.get('lineOf treatment') or ''
        drugs.append((ph['drug'], line, ph.get('indication', '')))
        lines.append('• ' + ph['drug'] + (f' ({line})' if line else ''))
        if ph.get('indication'): lines.append('  Indication: ' + ph['indication'])
        for f in ph.get('formulations') or []:
            fn = f.get('Formula') or f.get('name') or ''
            rt = ', '.join(f.get('routes') or [])
            head = ' · '.join(x for x in (fn, rt) if x)
            if head: lines.append('  ' + head)
            for key, lab in (('dosingByWeight', 'By weight'), ('dosingByAge', 'By age')):
                for row in f.get(key) or []:
                    t = dose_row(row)
                    if t: lines.append(f'    {lab} — {t}')
            for row in f.get('dosingForRenalImpairment') or []:
                lines.append('    Renal impairment — ' + (flat(row) if not isinstance(row, str) else row).replace('\n', '; '))
            if f.get('note'): lines.append('    Note: ' + str(f['note']))
            if f.get('monitoringParameters'): lines.append('    Monitor: ' + '; '.join(map(str, f['monitoringParameters'])))
            if f.get('contraindications'): lines.append('    Contraindications: ' + '; '.join(map(str, f['contraindications'])))
    return '\n'.join(lines), drugs

# ───────────────────────── v60 specialty entries (Phase 1) ─────────────────────────
# data-src/v60/part-b/*.json: one file per new condition, blocks in stored
# order. Wired here at the v7 stage (not v11-only): the v11 compat gate
# requires entity/section/facet/link/path_step view counts to equal the v7
# counts, so a v60 entity must exist in both stages. The loader creates the
# entity, its sections (one per block, in stored order) and its perspectives;
# tools/carepath.py derives its care-path steps from those sections, and
# tools/specialty_tags.import_v60_blocks() stores attrs.blocks at v11.
# The 34 must-write scoped-blocks are NOT wired here: their type
# 'specialty-scoped' is unregistered and their scope vocabulary is a Phase 3
# registry decision (see the Phase 1 report).
V60_BLOCK_HEADINGS = {'definition': 'Definition', 'aetiology': 'Aetiology',
                      'pathophysiology': 'Pathophysiology',
                      'clinical-features': 'Clinical features',
                      'investigations': 'Investigations',
                      'investigation-detail': 'Investigation detail',
                      'treatment': 'Treatment', 'dosing': 'Dosing',
                      'procedure': 'Procedure', 'monitoring': 'Monitoring',
                      'staging': 'Staging', 'red-flags': 'Red flags',
                      'follow-up': 'Follow-up', 'cross-ref': 'Cross-reference',
                      'specialty-scoped': 'Specialty view',
                      'assessment': 'Assessment'}
# Acronym tokens that actually occur in part-b slugs (verified 2026-12-16):
# ivf, icsi, hrt, mdt, cfs, me, dna, fit, bia, alcl, pcos, adhd, heeadsss,
# ttts, copd, pots. Nothing else is upper-cased: a token not in this map is
# a word, not an acronym.
V60_ACRONYMS = {'ivf': 'IVF', 'icsi': 'ICSI', 'hrt': 'HRT', 'mdt': 'MDT',
                'cfs': 'CFS', 'me': 'ME', 'dna': 'DNA', 'fit': 'FIT',
                'bia': 'BIA', 'alcl': 'ALCL', 'pcos': 'PCOS', 'adhd': 'ADHD',
                'heeadsss': 'HEEADSSS', 'ttts': 'TTTS', 'copd': 'COPD',
                'pots': 'PoTS'}
V60_SMALL_WORDS = {'and', 'in', 'of', 'for', 'at', 'by', 'on', 'to', 'the',
                   'with', 'from', 'vs', 'or', 'a', 'an', 'per'}

def v60_derive_name(eid):
    """Display name from a part-b slug: title-case each token, small words
    lower-case mid-title, acronym tokens from V60_ACRONYMS. 'me-cfs' renders
    ME/CFS, 'bia-alcl' renders BIA-ALCL. Verified: no duplicate derived
    names within part-b, and the only old-catalogue name collision is
    CON:premature-ovarian-insufficiency (folded into the old entity,
    see load_v60_part_b)."""
    toks = eid[4:].split('-')
    out = []
    for i, t in enumerate(toks):
        if t in V60_ACRONYMS: out.append(V60_ACRONYMS[t])
        elif t.isdigit(): out.append(t)
        elif i > 0 and t in V60_SMALL_WORDS: out.append(t)
        else: out.append(t[:1].upper() + t[1:])
    return ' '.join(out).replace(' ME CFS ', ' ME/CFS ').replace(' BIA ALCL', ' BIA-ALCL')

def _add_paeds_sections(e, rs, twin):
    """Abbreviation aliases, RECORD_ID_MAP, and the per-record paediatric
    perspectives + sections for one paediatric name-group landing on `e`.
    `twin` True when `e` is a paediatric twin: its `systems` facet is inherited
    from the adult twin (D4) and is NOT extended from its own records' systems;
    its own records' systems still live on via the paeds-<system> perspectives.
    Paediatric-only entities (twin False) keep the old behaviour: `systems`
    accumulates from their own records."""
    r0 = rs[0]
    for p in parens(r0['name']):
        p = p.strip()
        if re.fullmatch(r'[A-Z][A-Za-z0-9\-/]{1,9}', p) and sum(c.isupper() or c.isdigit() for c in p) >= 2: add_alias(e['id'], p, 'abbr', cs=True)
    # v60 cross-link retargets (see adult pass): record id -> entity.
    for r in rs:
        if r.get('id'): RECORD_ID_MAP[r['id']].add(e['id'])
    for i, r in enumerate(rs):
        pk = 'paeds' if i == 0 else f'paeds-{r["_sid"]}'
        while pk in e['persp']: pk += 'x'
        e['persp'][pk] = 'Paediatric' if len(rs) == 1 else f'Paediatric · {r["_sname"]}'
        if not twin and r['_sid'] not in e['systems']: e['systems'].append(r['_sid'])
        eid = e['id']
        et = r.get('etiology')
        add_section(eid, pk, 'Aetiology', flat(et) if isinstance(et, list) else et)
        add_section(eid, pk, 'Pathogenesis', r.get('pathogenesis'))
        add_section(eid, pk, 'Clinical features', r.get('clinicalFeatures'))
        dg = r.get('diagnosis')
        add_section(eid, pk, 'Diagnosis', dg.get('detailed') if isinstance(dg, dict) else dg)
        if isinstance(dg, dict):
            # Authored diagnosis keywords are filter tags; flat() drops
            # them from the section text, so index them as facets.
            for kw in dg.get('keywords') or []:
                if isinstance(kw, str) and kw.strip(): e['facets'].append(('diagnosis', kw.strip()))
        tr = r.get('treatment') if isinstance(r.get('treatment'), dict) else {}
        add_section(eid, pk, 'Non-pharmacological treatment', flat(tr.get('nonPharmacological') or []))
        txt, drugs = paeds_pharm_text(tr)
        add_section(eid, pk, 'Pharmacological treatment', txt)
        e.setdefault('paeds_drugs', []).extend((pk, d) for d in drugs)
        add_section(eid, pk, 'Management', r.get('management') or tr.get('management'))
        add_section(eid, pk, 'Prognosis', r.get('prognosis'))
        for kind, vals in (r.get('filters') or {}).items():
            for v in vals or []: e['facets'].append((kind, v))
        if not e['summary']: e['summary'] = first_sentence(r.get('pathogenesis'))

def _retarget_link(target, linker_age):
    """Resolve a v60 cross-link target to the right twin, from the linking
    context (`linker_age` 'adult' / 'paediatric'). Returns the entity id, or
    None when the target is genuinely ambiguous or unknown.
    - CON: id of a split entity: the paediatric linker resolves to the
      paediatric twin; the adult linker keeps the bare (adult twin) id.
    - Record id mapping to one entity: that entity (the record's own twin).
    - Record id mapping to exactly a twin pair: the twin matching the linker.
    - Record id mapping to two entities of different diseases (the 31
      cross-disease id reuses, e.g. Cardio1 -> ASD + VSD): ambiguous, None.
    - Unknown id: None."""
    if target in ENT:
        if linker_age == 'paediatric' and target in TWIN_MAP:
            return TWIN_MAP[target]
        return target
    if target in RECORD_ID_MAP:
        ids = RECORD_ID_MAP[target]
        if len(ids) == 1:
            return next(iter(ids))
        if len(ids) == 2:
            adult = next((i for i in ids if i in TWIN_MAP), None)
            if adult is not None and ids == {adult, TWIN_MAP[adult]}:
                return TWIN_MAP[adult] if linker_age == 'paediatric' else adult
        return None
    return None

def load_v60_part_b():
    """Create the part-b entities (the one folded id collision, POI,
    folds into its existing entity; any other collision is reported
    in id_collisions and skipped, never folded). Called from load_conditions() after the
    paediatric pass and BEFORE the age/system_label facet derivation, so
    v60 entities get age facets + system_label from the same code.
    Cross-links resolve in a second pass, after every part-b entity exists:
    CON: ids directly, source record ids via RECORD_ID_MAP. Source files are
    never rewritten; resolutions are recorded in REPORT['v60']."""
    import specialty_tags as st
    pdir = os.path.join(SRC, 'v60', 'part-b')
    rep = {'files': 0, 'wired': 0, 'id_collisions': [], 'blocks': 0,
           'cross_links': {'total': 0, 'resolved_con': 0, 'resolved_record': 0,
                           'unresolved': [], 'record_id_retargets': []},
           'validation_problems': []}
    REPORT['v60'] = rep
    if not os.path.isdir(pdir):
        rep['validation_problems'].append(f'part-b directory missing: {pdir}')
        return
    # New k_system per v60 subspecialty, from the taxonomy (single source of
    # truth; a live subspecialty with part-b primaries carries systems:
    # [own id]). An empty systems list is deliberate for facet-only live
    # branches (paediatric-neurology, child-psychiatry,
    # cardiothoracic-surgery, clinical-genetics, 2026-12-28): no primary
    # CON carries their id as system_code yet, so registering an empty
    # k_system would fail specialty_systems_uncovered. Respect the empty
    # list; the part-b loop below still registers a system a wired file
    # actually uses.
    tax = load_json(os.path.join(SRC, 'specialty_taxonomy.json'))
    for spec in tax['specialties']:
        for sub in spec['subspecialties']:
            for sid in sub.get('systems') or []:
                SYSTEMS.setdefault(sid, sub['label'])
    files = sorted(glob.glob(os.path.join(pdir, '*.json')))
    rep['files'] = len(files)
    docs = []
    for p in files:
        d = load_json(p)
        docs.append(d)
        probs = st.validate_blocks({d['id']: d.get('blocks', [])})
        if probs: rep['validation_problems'].extend(probs)
        if d['id'] in ENT and d['id'] != 'CON:premature-ovarian-insufficiency':
            # Any other id collision is reported, never folded (Soi Fon
            # PR #41 re-QA condition, seq 1963): the draft is NOT merged
            # into the existing entity and NOT renamed here — that is a
            # duplicate-matching decision for Soi Fon / Ahmed. The build
            # continues with the rest; cross-links from the colliding
            # draft stay unwired (no _v60 flag on the existing entity).
            rep['id_collisions'].append({'id': d['id'],
                                         'existing_name': ENT[d['id']]['name'],
                                         'part_b_name': v60_derive_name(d['id']),
                                         'subspecialty': d.get('subspecialty'),
                                         'age_group': d.get('age_group')})
            continue
        if d['id'] in ENT:
            # POI fold (Ahmed's decision via Yamamoto, 2026-12-31; Soi Fon
            # duplicate matching seq 1381): the one id collision folds into
            # the existing entity — old id, system and links kept, CON
            # blocks as base (sections + care-path sidecar + cross-links
            # below), V45-only detail (pathogenesis, morphology, prognosis,
            # differentials, bone) already on the entity as its sections,
            # V45 two-FSH wording dropped in Female.json for FSH >25 IU/L.
            # Everything needs-review; no new entity is created.
            e = ENT[d['id']]
            e['_v60'] = True
            e['_v60_blocks'] = []
            for b in d.get('blocks', []):
                heading = V60_BLOCK_HEADINGS[b['type']]
                body = (b.get('body') or '').strip()
                e['_v60_blocks'].append({'heading': heading, 'body': body,
                                         'sources': list(b.get('sources') or [])})
                add_section(d['id'], 'adult', heading, body)
                rep['blocks'] += 1
            rep.setdefault('folded', []).append(
                {'id': d['id'], 'existing_name': e['name'],
                 'subspecialty': d.get('subspecialty'),
                 'blocks': len(d.get('blocks', []))})
            rep['wired'] += 1
            continue
        name = v60_derive_name(d['id'])
        sub = d.get('subspecialty')
        assert sub, f"{d['id']}: no subspecialty"
        age = d.get('age_group')
        if age == 'adult': twin_ids = [(d['id'], [('adult', 'Adult')])]
        elif age == 'paediatric': twin_ids = [(d['id'], [('paeds', 'Paediatric')])]
        elif age == 'shared':
            # Paediatric split: the file id stays the adult twin; the paediatric
            # twin is generated in the loader from the single `shared` file (no
            # second file — spec §2.1 item 5). Both twins carry the same blocks,
            # re-homed per perspective; one counterpart link each way is added
            # systematically after the part-b pass (see load_conditions).
            twin_id = d['id'] + '-paediatric'
            if twin_id in ENT: raise ValueError(f"{d['id']}: twin id {twin_id} collides with an existing entity")
            twin_ids = [(d['id'], [('adult', 'Adult')]),
                        (twin_id, [('paeds', 'Paediatric')])]
            TWIN_MAP[d['id']] = twin_id
            PAED_TWIN_OF[twin_id] = d['id']
        else: raise ValueError(f"{d['id']}: unknown age_group {age!r}")
        for eid, persps in twin_ids:
            e = new_entity(eid, 'CON', name, '', sub, '')
            e['systems'] = [sub]
            e['_v60'] = True
            e['_keys'] = key_set(name)
            e['_core'] = core_tokens(name)
            for pk, lab in persps: e['persp'][pk] = lab
            # Sidecar for carepath provenance: (heading, body, sources) per block,
            # in stored order. Shared entries carry the same blocks under both
            # perspectives; the sidecar is keyed by heading, not perspective.
            e['_v60_blocks'] = []
            def_body = ''
            for b in d.get('blocks', []):
                heading = V60_BLOCK_HEADINGS[b['type']]
                body = (b.get('body') or '').strip()
                if b['type'] == 'definition': def_body = body
                e['_v60_blocks'].append({'heading': heading, 'body': body,
                                         'sources': list(b.get('sources') or [])})
                for pk, _lab in persps:
                    add_section(eid, pk, heading, body)
                rep['blocks'] += 1
            if not e['summary']: e['summary'] = first_sentence(def_body)
            add_alias(eid, name, 'name'); add_alias(eid, strip_paren(name), 'name')
        rep['entities_created'] = rep.get('entities_created', 0) + len(twin_ids)
        rep['wired'] += 1
    # A wired part-b entry whose primary branch is still to-build (haematuria:
    # primary paediatric-nephrology, second paediatric-emergency) carries
    # that branch id as its system, but the taxonomy loop above only
    # registers systems for LIVE subspecialties — so no k_system row would
    # exist for it in v7, while build_v11's import_base auto-creates one,
    # and the app-query gate then fails on the v7/v10 system-list mismatch
    # (KnowledgeDb systemList: SELECT id, name FROM system ORDER BY ord).
    # Register the system here, from the files that actually use it (wired
    # entries only — a colliding draft must not create an empty system),
    # labelled from the taxonomy's missing entry when there is one.
    missing_labels = {m['id']: m.get('label')
                      for m in tax.get('missing_subspecialties', [])}
    for d in docs:
        sub = d.get('subspecialty')
        if sub and sub not in SYSTEMS and ENT.get(d['id'], {}).get('_v60'):
            SYSTEMS.setdefault(sub, missing_labels.get(sub)
                               or sub.replace('-', ' ').title())
    # Second pass: cross-links, after every part-b entity exists.
    # CON: ids directly, source record ids via RECORD_ID_MAP. Source files are
    # never rewritten; resolutions are recorded in REPORT['v60']. A shared
    # doc links from BOTH twins; each link retargets to the twin matching the
    # linking twin's age (_retarget_link).
    rep['cross_links']['twin_retargets'] = []
    for d in docs:
        eid = d['id']
        if eid not in ENT or not ENT[eid].get('_v60'): continue
        linkers = [(eid, 'adult')]
        if d.get('age_group') == 'shared':
            linkers.append((eid + '-paediatric', 'paediatric'))
        for src, linker_age in linkers:
            for target in d.get('cross_links') or []:
                rep['cross_links']['total'] += 1
                resolved = _retarget_link(target, linker_age)
                if resolved is None:
                    rep['cross_links']['unresolved'].append(
                        {'source': src, 'target': target,
                         'reason': 'ambiguous record id' if target in RECORD_ID_MAP else 'unknown id'})
                    continue
                add_edge(src, 'MENTIONS', resolved, 'structured', 'v60 cross-link')
                if target in ENT: rep['cross_links']['resolved_con'] += 1
                else:
                    rep['cross_links']['resolved_record'] += 1
                    rep['cross_links']['record_id_retargets'].append(
                        {'source': src, 'record_id': target, 'entity_id': resolved,
                         'entity_name': ENT[resolved]['name']})
                if resolved != target:
                    rep['cross_links']['twin_retargets'].append(
                        {'source': src, 'target': target, 'resolved': resolved})
    # Fetal-family fold cross-links: scoped-fold files name the host entity
    # directly (CON: id) and carry cross_links; wire them as MENTIONS edges
    # the same way part-b cross-links are wired, after every entity exists.
    # Counted separately so the part-b cross-link totals stay comparable.
    fdir = os.path.join(SRC, 'v60', 'fetal-family-folds')
    fold_links = {'total': 0, 'resolved_con': 0, 'resolved_record': 0,
                  'unresolved': [], 'twin_retargets': []}
    rep['fold_cross_links'] = fold_links
    if os.path.isdir(fdir):
        for p in sorted(glob.glob(os.path.join(fdir, '*.json'))):
            fdoc = load_json(p)
            feid = fdoc.get('entity_id')
            if not feid or feid not in ENT:
                continue
            # A split host links from both twins, each retargeted by linker age.
            linkers = [(feid, entity_age(ENT[feid]))]
            if feid in TWIN_MAP: linkers.append((TWIN_MAP[feid], 'paediatric'))
            for src, linker_age in linkers:
                for target in fdoc.get('cross_links') or []:
                    fold_links['total'] += 1
                    resolved = _retarget_link(target, linker_age)
                    if resolved is None:
                        fold_links['unresolved'].append(
                            {'source': src, 'target': target,
                             'reason': 'ambiguous record id'
                             if target in RECORD_ID_MAP else 'unknown id'})
                        continue
                    add_edge(src, 'MENTIONS', resolved, 'structured',
                             'v60 fold cross-link')
                    if target in ENT: fold_links['resolved_con'] += 1
                    else: fold_links['resolved_record'] += 1
                    if resolved != target:
                        fold_links['twin_retargets'].append(
                            {'source': src, 'target': target, 'resolved': resolved})

def load_conditions():
    # System files hold both populations; the adult pass reads only adult records.
    # Paediatric records are read by the paediatric pass below, from the same files.
    adult = []
    for fname, sid, sname in ADULT_FILES:
        p = os.path.join(SRC, 'json', fname + '.json')
        for r in load_json(p):
            if r.get('population', 'adult') != 'adult': continue
            r['_sid'] = sid; r['_sname'] = sname; adult.append(r)
    # drop exact duplicate records (same file, same content)
    seen, uniq, dropped = set(), [], 0
    for r in adult:
        k = (r['_sid'], json.dumps({a: b for a, b in r.items() if a != 'id'}, sort_keys=True))
        if k in seen: dropped += 1; continue
        seen.add(k); uniq.append(r)
    REPORT['repairs']['adult_exact_duplicates_dropped'] = dropped
    groups = collections.OrderedDict()
    for r in uniq: groups.setdefault(mnorm(strip_paren(r['name'])), []).append(r)
    cond_by_key = {}
    used = set()
    for gk, rs in groups.items():
        base = 'CON:' + slug(strip_paren(rs[0]['name']))
        eid, n = base, 2
        while eid in used: eid = f'{base}-{n}'; n += 1
        used.add(eid)
        e = new_entity(eid, 'CON', rs[0]['name'], '', rs[0]['_sid'], '')
        e['systems'] = []
        for i, r in enumerate(rs):
            pk = 'adult' if i == 0 else f'adult-{r["_sid"]}'
            lab = 'Adult' if len(rs) == 1 else f'Adult · {r["_sname"]}'
            if i == 0 and len(rs) > 1: lab = f'Adult · {r["_sname"]}'
            e['persp'][pk] = lab
            if r['_sid'] not in e['systems']: e['systems'].append(r['_sid'])
            et = r.get('etiology')
            add_section(eid, pk, 'Aetiology', flat(et) if isinstance(et, list) else et)
            add_section(eid, pk, 'Pathogenesis', r.get('pathogenesis'))
            add_section(eid, pk, 'Morphology', r.get('morphology'))
            add_section(eid, pk, 'Clinical features', r.get('clinicalFeatures'))
            add_section(eid, pk, 'Diagnosis', r.get('diagnosis'))
            add_section(eid, pk, 'Treatment', r.get('treatment'))
            add_section(eid, pk, 'Management', r.get('management'))
            add_section(eid, pk, 'Prognosis', r.get('prognosis'))
            add_section(eid, pk, 'Notes', r.get('notes'))
            add_section(eid, pk, 'High-yield note', r.get('highYieldNote'))
            for kind, vals in (r.get('filters') or {}).items():
                for v in vals or []: e['facets'].append((kind, v))
            if not e['summary']: e['summary'] = first_sentence(r.get('pathogenesis'))
            if rs[0] is r or True: e.setdefault('adult_names', []).append(r['name'])
        e['_keys'] = set().union(*[key_set(r['name']) for r in rs])
        e['_core'] = core_tokens(rs[0]['name'])
        add_alias(eid, rs[0]['name'], 'name'); add_alias(eid, strip_paren(rs[0]['name']), 'name')
        for r in rs:
            for p in parens(r['name']):
                p = p.strip()
                if re.fullmatch(r'[A-Z][A-Za-z0-9\-/]{1,9}', p) and sum(c.isupper() or c.isdigit() for c in p) >= 2: add_alias(eid, p, 'abbr', cs=True)
                elif len(p.split()) >= 2 and len(p) >= 10: add_alias(eid, p, 'synonym')
        # v60 cross-link retargets: every source record id -> its entity.
        # A set, not a single id: the same record id can occur in both
        # populations; a retarget resolves only when the set has one entity.
        for r in rs:
            if r.get('id'): RECORD_ID_MAP[r['id']].add(eid)
    REPORT['counts']['adult_records'] = len(uniq)
    # ── paediatrics: same system files, tagged population="paediatric".
    # Clean JSON source — no repair step. A record without id/name fails loudly.
    # Read in PAEDS_FILES order (the old file's system-block order), NOT
    # ADULT_FILES order: group order decides perspective keys and path timings.
    recs = []
    for fname, sid, sname in PAEDS_FILES:
        p = os.path.join(SRC, 'json', fname + '.json')
        for r in load_json(p):
            if r.get('population', 'adult') != 'paediatric': continue
            r['_sid'] = sid; r['_sname'] = sname; recs.append(r)
    for r in recs:
        assert r.get('id') and r.get('name'), 'paediatric record without id/name'
    REPORT['repairs']['paediatrics_json'] = {'records': len(recs), 'note': 'clean JSON source; no repair step'}
    adult_ents = [e for e in ENT.values() if e['type'] == 'CON']
    by_key = collections.defaultdict(list)
    for e in adult_ents:
        for k in e['_keys']: by_key[k].append(e)
    pgroups = collections.OrderedDict()
    for r in recs:
        # _sid/_sname come from the system file the record lives in.
        pgroups.setdefault(mnorm(strip_paren(r['name'])), []).append(r)
    # ── Paediatric split (v60.3): the paediatric pass never merges. ──────────
    # Two phases so twin ids are reserved before any paediatric-only bare id is
    # assigned: phase 1 matches every group; phase 2 creates twins first, then
    # paediatric-only entities. A paediatric name-group whose slug ends in
    # '-paediatric' would otherwise be able to steal a twin id.
    assert not any(eid.startswith('CON:') and eid.endswith('-paediatric') for eid in ENT), \
        'split guard: a pre-existing CON id ends in -paediatric'
    outcomes = []  # (group key, records, adult target or None, how, near)
    matched = 0
    for gk, rs in pgroups.items():
        r0 = rs[0]
        cands = collections.Counter()
        for k in key_set(r0['name']):
            if len(k) < 4: continue
            for e in by_key.get(k, []): cands[e['id']] += 2
        tgt, how, near = None, '', None
        if cands:
            # Highest score wins; ties go to the smallest id so the build does not depend on set iteration order.
            tgt = ENT[min(cands, key=lambda cid: (-cands[cid], cid))]; how = 'name/abbreviation'
            tied = sorted(cid for cid, score in cands.items() if score == cands[tgt['id']])
            if len(tied) > 1:
                REPORT.setdefault('paediatric_ambiguous_matches', []).append({'paediatric': r0['id'] + ' ' + r0['name'], 'candidates': tied, 'chosen': tgt['id']})
        else:
            ct = core_tokens(r0['name'])
            best, bs = None, 0
            for e in adult_ents:
                u = ct | e['_core']
                if not u or len(ct) < 2 or len(e['_core']) < 2: continue
                j = len(ct & e['_core']) / len(u)
                if j > bs: best, bs = e, j
            if best is not None and bs >= 0.75: tgt, how = best, f'token-overlap {bs:.2f}'
            elif best is not None and bs >= 0.5:
                near = (best, bs)
                REPORT.setdefault('paediatric_near_matches_not_merged', []).append({'paediatric': r0['id'] + ' ' + r0['name'], 'adult': best['name'], 'overlap': round(bs, 2)})
        if tgt is not None:
            matched += 1
            REPORT['matches'].append({'paediatric': [r['id'] + ' ' + r['name'] for r in rs], 'adult': tgt['name'], 'by': how})
        outcomes.append((gk, rs, tgt, how, near))
    # Phase 2a — twins first. Every matched group lands on the paediatric twin
    # of its adult target. Several groups may share one target (Addison Disease
    # 2 groups, Juvenile Idiopathic Arthritis 4, Morphea 2); they all land on
    # the SAME twin — split by population within the group, never by system
    # (spec §2.1 item 2, Appendix A). The twin inherits the adult entity's
    # `system` column and `systems` facet (D4); its name is the adult name, so
    # the twin pair shares one name and the auto-linker can resolve it.
    for gk, rs, tgt, how, near in outcomes:
        if tgt is None: continue
        twin_id = tgt['id'] + '-paediatric'
        e = ENT.get(twin_id)
        if e is None:
            # Phase 2a runs before any paediatric-only entity is created, so
            # no bare id can have stolen this twin id; the while-loop in
            # phase 2b suffixes any paediatric-only id that would collide.
            e = new_entity(twin_id, 'CON', tgt['name'], '', tgt['system'], '')
            e['systems'] = list(tgt['systems'])
            add_alias(twin_id, tgt['name'], 'name'); add_alias(twin_id, strip_paren(tgt['name']), 'name')
            TWIN_MAP[tgt['id']] = twin_id
            PAED_TWIN_OF[twin_id] = tgt['id']
        for r in rs:
            if mnorm(strip_paren(r['name'])) != mnorm(strip_paren(tgt['name'])): add_alias(twin_id, r['name'], 'synonym'); add_alias(twin_id, strip_paren(r['name']), 'synonym')
        _add_paeds_sections(e, rs, twin=True)
    # Phase 2b — paediatric-only entities (bare ids, own system), unchanged.
    for gk, rs, tgt, how, near in outcomes:
        if tgt is not None: continue
        r0 = rs[0]
        base = 'CON:' + slug(strip_paren(r0['name'])); eid, n = base, 2
        while eid in ENT: eid = f'{base}-{n}'; n += 1
        e = new_entity(eid, 'CON', r0['name'], '', r0['_sid'], '')
        e['systems'] = []
        add_alias(eid, r0['name'], 'name'); add_alias(eid, strip_paren(r0['name']), 'name')
        if near is not None and near[1] >= 0.66: add_edge(eid, 'MENTIONS', near[0]['id'], 'mention', 'adult/paediatric counterpart (not merged)')
        _add_paeds_sections(e, rs, twin=False)
    REPORT['counts']['paediatric_twins_base'] = len(TWIN_MAP)
    # v60 part-b entries: after both old passes (RECORD_ID_MAP complete),
    # before age/system_label derivation so v60 entities get those facets.
    load_v60_part_b()
    # Systematic bidirectional twin counterpart links (§2.3): every twin pair,
    # both directions. add_edge stores the inverse automatically, so one call
    # per pair suffices; the assertion below verifies symmetry.
    for adult_id, paed_id in TWIN_MAP.items():
        add_edge(adult_id, 'MENTIONS', paed_id, 'mention', 'paediatric twin counterpart')
    REPORT['counts']['twin_pairs'] = len(TWIN_MAP)
    if len(set(TWIN_MAP.values())) != len(TWIN_MAP):
        raise ValueError('split guard: duplicate paediatric twin ids')
    for adult_id, paed_id in TWIN_MAP.items():
        if (adult_id, 'MENTIONS', paed_id) not in EDGES or (paed_id, 'MENTIONED_IN', adult_id) not in EDGES:
            raise ValueError(f'split guard: counterpart link missing for {adult_id} <-> {paed_id}')
    for e in ENT.values():
        if e['type'] != 'CON': continue
        if any(k.startswith('adult') for k in e['persp']):
            e['facets'].append(('age', 'Adult')); e['facets'].append(('population', 'Adult'))
        if any(k.startswith('paeds') for k in e['persp']):
            e['facets'].append(('age', 'Paediatric')); e['facets'].append(('population', 'Paediatric'))
        for sid in e['systems']:
            if sid in SYSTEMS: e['facets'].append(('system_label', SYSTEMS[sid]))
    # Build assertion (§2.6 item 4): exactly one kind='age' facet per entity.
    bad_age = [e['id'] for e in ENT.values() if e['type'] == 'CON'
               and sum(1 for k, v in e['facets'] if k == 'age') != 1]
    if bad_age:
        raise ValueError(f"split guard: {len(bad_age)} entities without exactly one age facet: {bad_age[:10]}")
    REPORT['counts']['entities'] = sum(1 for e in ENT.values() if e['type'] == 'CON')
    # v48: the four free-form filter kinds carry case/punctuation variants of
    # the same tag ('Supportive Care' vs 'Supportive care'); canonicalise each
    # variant to the most frequent spelling so one concept is one filter
    # option. Source records are untouched.
    canon_report = {}
    for kind in ('etiology', 'clinical', 'diagnosis', 'treatment'):
        counter = collections.Counter(v for e in ENT.values() if e['type'] == 'CON'
                                      for k, v in e['facets'] if k == kind)
        mapping = fnorm.canonical_map(counter)
        changed = sum(1 for v, c in mapping.items() if v != c)
        if changed:
            canon_report[kind] = {'values_before': len(counter),
                                  'values_after': len(set(mapping.values())),
                                  'variants_merged': changed}
            for e in ENT.values():
                if e['type'] == 'CON':
                    e['facets'] = [(k, mapping.get(v, v) if k == kind else v) for k, v in e['facets']]
    REPORT['repairs']['condition_facet_canonicalisation'] = canon_report
    REPORT['counts']['paediatric_records'] = len(recs)
    REPORT['counts']['paediatric_matched_to_adult'] = matched

# ───────────────────────── drugs ─────────────────────────
def drug_formulations(d):
    """Structured formulations of one drug record: [{form, route, strengths:
    [{amount, unit, per_amount, per_unit, label}], review_status, source}].

    Written by the formulations backfill / curation pass into pharma.json
    (strengths only where stated verbatim in source data, never invented;
    empty list = not yet curated). A record that predates the backfill falls
    back to the distinct form/route pairs of its dosing[] rows, strengths
    unknown, so the section/facets below never silently disappear.
    Malformed curated data fails the build rather than shipping."""
    forms = d.get('formulations')
    if forms is None:
        seen, forms = set(), []
        for x in d['dosing']:
            key = ((x.get('formulation') or '').strip(), (x.get('route') or '').strip())
            if key[0] and key not in seen:
                seen.add(key)
                forms.append({'form': key[0], 'route': key[1], 'strengths': [],
                              'review_status': 'needs-review', 'source': 'derived:dosing[]'})
        return forms
    for f in forms:
        ok = (isinstance(f, dict) and isinstance(f.get('form'), str) and f['form'].strip()
              and isinstance(f.get('route', ''), str) and isinstance(f.get('strengths'), list)
              and all(isinstance(s, dict) and isinstance(s.get('amount'), (int, float))
                      and isinstance(s.get('unit'), str) and s['unit']
                      and isinstance(s.get('label'), str) and s['label']
                      and (s.get('per_amount') is None or isinstance(s['per_amount'], (int, float)))
                      and (s.get('per_unit') is None or isinstance(s['per_unit'], str))
                      for s in f['strengths']))
        if not ok:
            raise ValueError(f"malformed formulations entry for {d['generic_name']}: {f!r}")
    return forms

def load_drugs():
    # Unified drug records, converted once from Combined pharma.sql to pharma.json.
    # Clean JSON source — no recovery step. Order is the file order: it decides
    # drug entity ids (DRG:slug, -2 on collision), so it must not change silently.
    plist = []
    for _pf in ['pharma.json', 'pharma_2.json', 'pharma_3.json', 'pharma_4.json']:
        _pp = os.path.join(SRC, _pf)
        if os.path.exists(_pp):
            plist.extend(load_json(_pp)['drugs'])
    assert len({d['generic_name'] for d in plist}) == len(plist), 'duplicate generic_name in pharma.json'
    for d in plist:
        # JSON has no tuples: restore the (column, text, sure) triples the old
        # recovery produced, so downstream code sees exactly the old structures.
        d['pk'] = [tuple(x) for x in d['pk']]
    drugs = {d['generic_name']: d for d in plist}
    order = [d['generic_name'] for d in plist]
    REPORT['repairs']['pharma_json'] = {'records': len(order), 'note': 'clean JSON source; no recovery step'}
    used = set()
    cls_ids = {}
    formulation_counts = {'entries': 0, 'strengths': 0, 'drugs_with_strengths': 0}
    # v48: one canonical spelling per class slug (records disagree on case /
    # hyphenation); IDs were already slug-based and do not change.
    cls_canon = fnorm.canonical_by_slug(
        [d['class'] for d in plist] + [d['subclass'] for d in plist if d['subclass']])
    REPORT['repairs']['drug_class_canonicalisation'] = {
        'class_names': len({d['class'] for d in plist}),
        'subclass_names': len({d['subclass'] for d in plist if d['subclass']}),
        'canonical_classes': len(cls_canon)}
    def cls(name, parent=None):
        if not name: return None
        key = slug(name)
        if key in cls_ids: return cls_ids[key]
        cid = 'CLS:' + key
        name = cls_canon.get(key, name)
        e = new_entity(cid, 'CLS', name, 'Drug class', '', '')
        add_alias(cid, name, 'name'); add_alias(cid, strip_paren(name), 'name')
        for p in parens(name):
            if re.fullmatch(r'[A-Z][A-Za-z0-9\-/]{2,9}', p.strip()): add_alias(cid, p.strip(), 'abbr', cs=True)
        cls_ids[key] = cid
        return cid
    for g in order:
        d = drugs[g]
        base = 'DRG:' + slug(strip_paren(g)); eid, n = base, 2
        while eid in used: eid = f'{base}-{n}'; n += 1
        used.add(eid); d['_id'] = eid
    for g in order:
        d = drugs[g]; eid = d['_id']
        canon_class = cls_canon.get(slug(d['class']), d['class']) if d['class'] else ''
        canon_sub = cls_canon.get(slug(d['subclass']), d['subclass']) if d['subclass'] else ''
        sub = ' — '.join(x for x in (canon_class, canon_sub) if x and slug(x) != slug(canon_class) or x == canon_class)
        e = new_entity(eid, 'DRG', g, sub, '', first_sentence(d['notes'] or d['moa'], 200))
        e['persp']['main'] = 'Overview'
        e['source_note'] = 'Source data: BNF / BNFC / NICE extracts as supplied.'
        add_alias(eid, g, 'name'); add_alias(eid, strip_paren(g), 'name')
        for br in re.split(r'\s*[,;/]\s*', d['brands'] or ''):
            br = br.strip()
            if len(br) >= 5 and not re.search(r'\d', br): add_alias(eid, br, 'brand')
        c1 = cls(d['class']); c2 = cls(d['subclass']) if d['subclass'] else None
        if c1: add_edge(eid, 'MEMBER_OF', c1, 'structured')
        if c2: add_edge(eid, 'MEMBER_OF', c2, 'structured')
        if c1 and c2: add_edge(c2, 'MEMBER_OF', c1, 'structured')
        # v48 hierarchy facets: the class/subclass of every drug as filterable
        # facets (name + entity id), not only as MEMBER_OF edges, so class
        # filtering does not need a graph walk. A subclass identical to its
        # class is not a hierarchy level and is omitted.
        if canon_class:
            e['facets'].append(('drug_class', canon_class))
            if c1: e['facets'].append(('drug_class_id', c1))
        if canon_sub and slug(canon_sub) != slug(canon_class):
            e['facets'].append(('drug_subclass', canon_sub))
            if c2: e['facets'].append(('drug_subclass_id', c2))
        # sections
        ov = []
        if d['class']: ov.append('Class: ' + canon_class + (f' — {canon_sub}' if canon_sub and slug(canon_sub) != slug(canon_class) else ''))
        if d['brands']: ov.append('Brand names: ' + d['brands'])
        if d['notes']: ov.append(d['notes'])
        add_section(eid, 'main', 'Overview', '\n'.join(ov))
        mech = []
        if d['moa']: mech.append(d['moa'])
        for t in d['targets']: mech.append(f'• Target ({t["type"]}): {t["name"]}' if t.get('name') else f'• Target: {t["type"]}')
        add_section(eid, 'main', 'Mechanism of action', '\n'.join(mech))
        add_section(eid, 'main', 'Indications', '\n'.join(f'• {i["condition"]}' + (f' ({i["population"]})' if i.get('population') else '') + (f' — {i["source"]}' if i.get('source') else '') for i in d['indications']))
        dl = []
        for x in d['dosing']:
            head = x['population'] or ''
            if x['formulation']: head += f' · {x["formulation"]}' + (f' ({x["route"]})' if x.get('route') else '')
            dl.append(f'• {head}: ' + ' · '.join(x['parts']) + (f' — {x["source"]}' if x.get('source') else ''))
        add_section(eid, 'main', 'Dosing (reference)', '\n'.join(dl))
        # Structured formulations (form + route + stated strengths) for the
        # calculator dropdowns: one line per form/route, strengths as their
        # display labels, or an explicit "not stated" — never an invented
        # strength. The same data is exposed as formulation/strength facets
        # below for structured lookup without parsing this text.
        forms = drug_formulations(d)
        fl = []
        for f in forms:
            head = f['form'] + (f' ({f["route"]})' if f.get('route') else '')
            labels = [s['label'] for s in f['strengths']]
            fl.append(f'• {head} — strengths: ' + (', '.join(labels) if labels else 'not stated in source data')
                      + (' [needs review]' if f.get('review_status') == 'needs-review' else ''))
        add_section(eid, 'main', 'Formulations', '\n'.join(fl))
        add_section(eid, 'main', 'Pharmacokinetics', '\n'.join(f'• {pretty(c)}: {t}' if sure else f'• {t}' for c, t, sure in d['pk']))
        add_section(eid, 'main', 'Adverse effects', '\n'.join(f'• {a["severity"]}: {a["effect"]}' + (f' ({a["mechanism"]})' if a.get('mechanism') else '') for a in d['adverse']))
        add_section(eid, 'main', 'Contraindications', '\n'.join('• ' + c for c in d['contra']))
        add_section(eid, 'main', 'Interactions', '\n'.join(f'• {x["drug"]} [{x["severity"]}]: {x["mechanism"] or ""}' + (f' — {x["consequence"]}' if x.get('consequence') else '') for x in d['interactions']))
        add_section(eid, 'main', 'Monitoring', '\n'.join('• ' + m for m in d['monitoring']))
        pl = []
        for p in d['pregnancy']:
            if p.get('pregnancy_category') or p.get('pregnancy_notes'): pl.append(f'• Pregnancy {("(" + p["pregnancy_category"] + ")") if p.get("pregnancy_category") else ""}: {p.get("pregnancy_notes") or ""}'.replace('  ', ' '))
            if p.get('lactation_category') or p.get('lactation_notes'): pl.append(f'• Breastfeeding {("(" + p["lactation_category"] + ")") if p.get("lactation_category") else ""}: {p.get("lactation_notes") or ""}'.replace('  ', ' '))
        add_section(eid, 'main', 'Pregnancy & breastfeeding', '\n'.join(pl))
        e['drug_raw'] = d
        # Formulation/strength attributes: generic facets (the filter UI only
        # offers its fixed drug kinds, so these do not pollute it), readable
        # by the dose calculator as structured dropdown values.
        for f in forms:
            e['facets'].append(('formulation', f['form']))
            for s in f['strengths']:
                e['facets'].append(('strength', s['label']))
        formulation_counts['entries'] += len(forms)
        formulation_counts['strengths'] += sum(len(f['strengths']) for f in forms)
        formulation_counts['drugs_with_strengths'] += bool(any(f['strengths'] for f in forms))
        for x in d['dosing']:
            for lab in fnorm.route_labels(x.get('formulation'), x.get('route')):
                e['facets'].append(('route', lab))
            for lab in fnorm.populations_in(x.get('population')):
                e['facets'].append(('population', lab))
        # Indication populations are a different statement from dosing
        # populations, so they get their own facet kind rather than silently
        # widening 'population' (49 drugs have no dosing rows at all).
        for ind in d['indications']:
            for lab in fnorm.populations_in(ind.get('population')):
                e['facets'].append(('indication_population', lab))
        for t in d['targets']:
            if t.get('type'): e['facets'].append(('target', t['type'].strip()))
        for p in d['pregnancy']:
            m = re.match(r'^([A-DX])\b', (p.get('pregnancy_category') or '').strip())
            if m: e['facets'].append(('pregnancy', 'Category ' + m.group(1)))
    REPORT['counts']['drugs'] = len(order)
    REPORT['counts']['drug_formulations'] = formulation_counts
    REPORT['counts']['drug_classes'] = len(cls_ids)



def load_search_aliases():
    """Curated common-name search aliases (data-src/search_aliases.json).
    kind='search': indexed for search but excluded from the auto-linker and
    structured resolution, so common words cannot create prose links/edges."""
    path = os.path.join(SRC, 'search_aliases.json')
    if not os.path.exists(path): return
    for row in load_json(path):
        if row['target'] in ENT: add_alias(row['target'], row['alias'], 'search')
        else: REPORT['warnings'].append(f"search alias target missing: {row}")

# ───────────────────────── auto-linker ─────────────────────────
TOK = re.compile(r'[A-Za-z0-9]+')
GAP = re.compile(r'^(?:[ \-–/]{1,2}|\.\s?)$')
STOP_SINGLE = {'iron', 'zinc', 'calcium', 'sodium', 'potassium', 'magnesium', 'water', 'oxygen', 'glucose', 'salt', 'copper', 'chloride',
               'lithium', 'carbon', 'nitrogen', 'vitamin', 'vitamins', 'folate', 'fluid', 'fluids', 'blood', 'protein', 'sugar', 'cream', 'other', 'enzyme', 'enzymes', 'receptor', 'hormone', 'hormones', 'antibody', 'antibodies', 'toxin', 'toxins', 'inhaled', 'topical', 'vaccine', 'vaccines', 'steroid', 'steroids', 'anticoagulant', 'analgesic', 'ensure', 'unknown', 'electrolyte', 'electrolytes', 'lipid', 'lipids', 'iodine', 'minerals', 'mineral', 'antidote', 'antidotes', 'central', 'bacterial', 'breast', 'replacement therapy', 'nutritional support', 'hormone replacement'}
LINKER = {'index': None, 'dropped': []}

def build_linker():
    amap = collections.defaultdict(set)
    for e in ENT.values():
        for text, kind, cs in e['aliases']:
            if kind == 'search': continue  # search-only: never auto-link prose
            toks = TOK.findall(text)
            if not toks: continue
            joined = ' '.join(toks)
            if (not cs and len(joined) < 5) or (cs and len(''.join(toks)) < 3): continue
            if e['type'] == 'CLS' and (norm(text).startswith('other') or len(toks) == 1 and toks[0].lower() in STOP_SINGLE): continue
            if not cs and (joined.lower() in STOP_SINGLE or (len(toks) == 1 and toks[0].lower() in STOP_SINGLE)): continue
            if e['type'] == 'DRG' and 'vaccine' in (e.get('drug_raw', {}).get('class') or '').lower() and kind == 'name' and 'vaccine' not in joined.lower(): continue
            key = (tuple(t if cs else t.lower() for t in toks), cs)
            amap[key].add(e['id'])
            if not cs and e['type'] in ('CLS', 'CON', 'ORG') and len(toks[-1]) >= 5 and not toks[-1].lower().endswith('s'):
                amap[(tuple(t.lower() for t in toks[:-1]) + (toks[-1].lower() + 's',), False)].add(e['id'])
    index = collections.defaultdict(list)
    LINKER['twin_alias'] = {}
    for (toks, cs), ids in amap.items():
        if len(ids) > 1:
            # Twin-shared alias: the two twins carry the same name (and the
            # same strip_paren / plural forms). Keep the alias — dropping it
            # would unlink all 1,122 twin pairs from prose. The adult twin id
            # goes in the index; link_text swaps in the paediatric twin when
            # the linking section is paediatric (LINKER['twin_alias']).
            if len(ids) == 2:
                adult = next((i for i in ids if i in TWIN_MAP), None)
                if adult is not None and ids == {adult, TWIN_MAP[adult]}:
                    LINKER['twin_alias'][(toks, cs)] = TWIN_MAP[adult]
                    index[toks[0].lower() if not cs else toks[0].lower()].append((toks, cs, adult))
                    continue
            pick = None
            for t in ('DRG', 'ORG', 'CON', 'CLS'):       # different types: drug > organism > condition > class
                of = [i for i in ids if i.startswith(t + ':')]
                if of: pick = of if len(of) == 1 else None; break
            if pick: ids = set(pick)
            else:
                LINKER['dropped'].append((' '.join(toks), sorted(ids))); continue
        index[toks[0].lower() if not cs else toks[0].lower()].append((toks, cs, next(iter(ids))))
    for k in index: index[k].sort(key=lambda x: -len(x[0]))
    LINKER['index'] = index
    # exact-phrase lookup used for structured resolution (facet tags, drug names)
    exact = collections.defaultdict(set)
    for (toks, cs), ids in amap.items():
        for i in ids: exact[' '.join(t.lower() for t in toks)].add(i)
    LINKER['exact'] = exact

def link_text(text, self_id=None, allow=None, src_age=None):
    toks = [(m.group(), m.start(), m.end()) for m in TOK.finditer(text)]
    out, last, hits, seen, i = [], 0, [], set(), 0
    index = LINKER['index']
    while i < len(toks):
        cands = index.get(toks[i][0].lower())
        hit = None
        if cands:
            matches = []
            for tokens, cs, eid in cands:
                n = len(tokens)
                if i + n > len(toks): continue
                seg = [t[0] for t in toks[i:i + n]]
                if (tuple(seg) if cs else tuple(x.lower() for x in seg)) != tokens: continue
                if any(not GAP.match(text[toks[i + k][2]:toks[i + k + 1][1]]) for k in range(n - 1)): continue
                if allow is not None and eid.split(':')[0] not in allow: continue
                matches.append((n, eid, tokens, cs))
            if matches:
                # Longest match wins — EXCEPT when the longest match is a
                # v60 condition alias shadowing a drug/class alias at the
                # same span: then the drug/class keeps its link (LINK_PRIO),
                # so the care path keeps its dose child (v60 Phase 1:
                # 'levonorgestrel' inside 'levonorgestrel intrauterine
                # system'). Old-vs-old overlaps keep longest-wins (baseline
                # behaviour): a uniform type preference would re-link
                # organism names inside condition names across the old
                # catalogue (77 path trees changed in the first attempt).
                longest = max(matches, key=lambda m: m[0])
                if ENT.get(longest[1], {}).get('_v60'):
                    drugs = [m for m in matches
                             if m[1].split(':')[0] in ('DRG', 'CLS')]
                    if drugs:
                        hit = min(drugs, key=lambda m: (LINK_PRIO[m[1].split(':')[0]], -m[0]))
                    else:
                        hit = longest
                else:
                    hit = longest
        if hit:
            n, eid, tokens, cs = hit
            # Twin-shared alias: the index holds the adult twin; a paediatric
            # source links to the paediatric twin instead. Non-twin aliases
            # are untouched (the alias must be shared by the pair, not merely
            # carried by the adult twin).
            if src_age == 'paediatric' and (tokens, cs) in LINKER.get('twin_alias', {}):
                eid = LINKER['twin_alias'][(tokens, cs)]
            if eid != self_id and eid not in seen:
                st, en = toks[i][1], toks[i + n - 1][2]
                out.append(text[last:st]); out.append(f'\u27e6{eid}|{text[st:en]}\u27e7'); last = en
                seen.add(eid); hits.append(eid)
            i += n
        else: i += 1
    out.append(text[last:])
    return ''.join(out), hits

def edge_for(src, heading, dst):
    st, dt, h = src.split(':')[0], dst.split(':')[0], heading.lower()
    if st == 'CON':
        if dt in ('DRG', 'CLS') and any(x in h for x in ('treatment', 'management', 'pharmacolog')): return 'TREATED_BY'
        if dt == 'ORG' and h == 'aetiology': return 'CAUSED_BY'
    elif st == 'ORG':
        if dt in ('DRG', 'CLS') and any(x in h for x in ('treatment', 'management', 'guideline')): return 'TREATED_WITH'
        if dt == 'CON' and any(x in h for x in ('clinical spectrum', 'clinical outcomes')): return 'CAUSES'
    elif st == 'DRG':
        if dt == 'CON' and h == 'indications': return 'TREATS'
        if dt == 'ORG' and h in ('overview', 'indications', 'mechanism of action'): return 'ACTIVE_AGAINST'
        if dt == 'DRG' and h == 'interactions': return 'INTERACTS_WITH'
    return 'MENTIONS'

def class_sections():
    for e in ENT.values():
        if e['type'] != 'CLS': continue
        parents = sorted(d for (sr, r, d) in EDGES if sr == e['id'] and r == 'MEMBER_OF')
        kids = [d for (sr, r, d) in EDGES if sr == e['id'] and r == 'HAS_MEMBER']
        ndrug = sum(1 for k in kids if k.startswith('DRG:'))
        e['persp']['main'] = 'Overview'
        txt = ('Drug class' if not parents else 'Drug class within ' + ', '.join(ENT[p]['name'] for p in parents)) + (f' · {ndrug} drug{"s" if ndrug != 1 else ""} listed.' if ndrug else '.')
        e['sections'].append(['main', 'Overview', txt])
        e['summary'] = txt

def link_everything():
    class_sections()
    n_links = 0
    for e in ENT.values():
        # Twin-aware linking: a paediatric source links a twin-shared alias to
        # the paediatric twin; an adult source (or an ageless ORG/DRG/CLS
        # source, src_age None) links it to the adult twin (the index default).
        age = entity_age(e)
        src_age = age if age in ('adult', 'paediatric') else None
        for sec in e['sections']:
            persp, heading, body = sec
            allow = None
            if e['type'] == 'ORG' and not any(x in heading.lower() for x in ('treat', 'manage', 'guideline', 'prevent', 'resist', 'therap', 'prophyla', 'clinical', 'pathogenesis', 'epidemiology', 'special')):
                allow = {'CON', 'ORG'}          # lab/culture/morphology text: don't turn reagents (mannitol, nitrate...) into drug links
            marked, hits = link_text(body, e['id'], allow, src_age)
            sec[2] = marked; n_links += len(hits)
            for dst in hits:
                rel = edge_for(e['id'], heading, dst)
                add_edge(e['id'], rel, dst, 'indication' if rel == 'TREATS' else 'mention', heading)
    REPORT['counts']['inline_links'] = n_links

def structured_edges():
    # paediatric structured drug lists -> TREATED_BY
    ex = LINKER['exact']; n = 0
    for e in ENT.values():
        for pk, (dname, line, ind) in e.get('paeds_drugs', []):
            _, hits = link_text(dname)
            for dst in hits:
                if dst.startswith(('DRG:', 'CLS:')):
                    add_edge(e['id'], 'TREATED_BY', dst, 'structured', (line + ('; ' if line and ind else '') + ind)[:160]); n += 1
    # organism facet tag 'conditions' -> CAUSES
    cons = collections.defaultdict(set)
    for e in ENT.values():
        if e['type'] == 'CON':
            for t, k, cs in e['aliases']:
                if not cs and k != 'search': cons[norm(t)].add(e['id'])
    m = 0
    for e in ENT.values():
        if e['type'] != 'ORG': continue
        for lab in (e.get('facet_tags') or {}).get('conditions', []) or []:
            ids = cons.get(norm(lab), set())
            if len(ids) == 1:
                add_edge(e['id'], 'CAUSES', next(iter(ids)), 'structured', 'syndrome tag: ' + lab); m += 1
            elif len(ids) == 2:
                # Twin-shared alias: the organism causes the condition in both
                # populations, so the edge goes to both twins.
                adult = next((i for i in ids if i in TWIN_MAP), None)
                if adult is not None and ids == {adult, TWIN_MAP[adult]}:
                    for dst in sorted(ids):
                        add_edge(e['id'], 'CAUSES', dst, 'structured', 'syndrome tag: ' + lab); m += 1
    REPORT['counts']['structured_paeds_drug_edges'] = n
    REPORT['counts']['structured_organism_condition_edges'] = m

# ───────────────────────── write database ─────────────────────────
# v5 (docs/schema_v5_additions.sql): sequenced care paths (tree shape). v6 (docs/schema_v6_additions.sql)
# gives the tree its CONTENT: a time-ordered path per condition covering etiology -> pathogenesis
# (causative organisms) -> diagnosis (gold standard first, findings) -> treatment categories
# (antibiotics, steroids, ...) with per-drug dose/duration -> complications ordered by onset with
# their management. v7 (docs/schema_v7_additions.sql) adds path_attr, a generic per-step
# key/value extension table, so future information lands in the database with no schema change.
# The trees are derived in memory by tools/carepath.py during THIS build — no intermediate files.
SCHEMA_VERSION = '7'
# Canonical direction of every relation pair. Only this direction is stored in `edge`;
# the `link` view derives the inverse rows, so the app queries `link` and sees both directions.
CANONICAL_RELS = ('CAUSES', 'TREATS', 'ACTIVE_AGAINST', 'MEMBER_OF', 'MENTIONS')
SYMMETRIC_RELS = tuple(r for r, i in INV.items() if r == i)

SCHEMA = """
CREATE TABLE meta(key TEXT PRIMARY KEY, value TEXT) WITHOUT ROWID;
CREATE TABLE system(id TEXT PRIMARY KEY, name TEXT, ord INTEGER) WITHOUT ROWID;
CREATE TABLE entity(id TEXT PRIMARY KEY, type TEXT NOT NULL, name TEXT NOT NULL, subtitle TEXT, system TEXT, summary TEXT,
                    name_norm TEXT, tags TEXT, legacy_id TEXT);
CREATE TABLE perspective(entity_id TEXT, key TEXT, label TEXT, ord INTEGER, PRIMARY KEY(entity_id, key)) WITHOUT ROWID;
-- Large text bodies: a rowid table keeps them out of the B-tree that the primary-key index walks (WITHOUT ROWID was larger).
CREATE TABLE section(entity_id TEXT, perspective TEXT, ord INTEGER, heading TEXT, body BLOB, PRIMARY KEY(entity_id, perspective, ord));  -- body: zlib-compressed UTF-8
CREATE TABLE alias(alias TEXT, alias_norm TEXT, entity_id TEXT, kind TEXT);
CREATE TABLE edge(src TEXT, rel TEXT, dst TEXT, how TEXT, note TEXT, PRIMARY KEY(src, rel, dst)) WITHOUT ROWID;
CREATE TABLE rel_inverse(rel TEXT PRIMARY KEY, inverse TEXT NOT NULL) WITHOUT ROWID;
CREATE TABLE facet(entity_id TEXT, kind TEXT, value TEXT, PRIMARY KEY(entity_id, kind, value)) WITHOUT ROWID;
CREATE INDEX idx_entity_type ON entity(type, name_norm);
CREATE INDEX idx_entity_system ON entity(system);
CREATE INDEX idx_alias_norm ON alias(alias_norm, entity_id);
CREATE INDEX idx_edge_dst ON edge(dst, rel);
CREATE INDEX idx_facet_kv ON facet(kind, value, entity_id);
CREATE VIEW link AS
    SELECT src, rel, dst, how, note FROM edge
    UNION ALL
    SELECT e.dst, i.inverse, e.src, e.how, e.note FROM edge e JOIN rel_inverse i ON i.rel = e.rel;
-- One searchable string per entity (name + aliases); docid = entity.rowid. Prefix queries use MATCH 'tok*'. Contentless: only MATCH/docid are used.
CREATE VIRTUAL TABLE entity_fts USING fts4(terms, tokenize=unicode61, content="");
-- Organism profiles (zlib-compressed JSON) replace assets/organisms.json; organism_fts is the deep profile-text index (docid = entity.rowid).
CREATE TABLE organism_doc(entity_id TEXT PRIMARY KEY, doc BLOB NOT NULL) WITHOUT ROWID;
CREATE VIRTUAL TABLE organism_fts USING fts4(profile, tokenize=unicode61, content="");

CREATE TABLE path_step(
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    entity_id TEXT NOT NULL,
    parent_id INTEGER,
    kind TEXT NOT NULL DEFAULT 'step' CHECK(kind IN ('phase','step','note')),
    title TEXT NOT NULL,
    detail TEXT NOT NULL DEFAULT '',
    ref_entity_id TEXT,
    ref_relation TEXT NOT NULL DEFAULT 'manual',
    timing_label TEXT NOT NULL DEFAULT '',
    timing_sort REAL NOT NULL DEFAULT 0,
    line TEXT NOT NULL DEFAULT '',
    review_status INTEGER NOT NULL DEFAULT 0 CHECK(review_status IN (0,1,2)),
    updated_at INTEGER NOT NULL DEFAULT 0,
    -- v6 (docs/schema_v6_additions.sql): the content of the tree. All columns are optional/defaults
    -- so v5 writers keep working; values are data, not schema (new domain/category = no migration).
    domain TEXT NOT NULL DEFAULT '',
    category TEXT NOT NULL DEFAULT '',
    population TEXT NOT NULL DEFAULT 'any',
    onset_min REAL,
    onset_max REAL,
    time_unit TEXT NOT NULL DEFAULT '' CHECK(time_unit IN ('', 'hour', 'day', 'week', 'month', 'admission', 'followup')),
    severity TEXT NOT NULL DEFAULT '' CHECK(severity IN ('', 'mild', 'severe', 'life_threatening'))
);
CREATE INDEX idx_path_step_entity ON path_step(entity_id, timing_sort);
CREATE INDEX idx_path_step_parent ON path_step(parent_id);
CREATE INDEX idx_path_step_entity_time ON path_step(entity_id, domain, onset_min, timing_sort);
CREATE TABLE path_step_finding(
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    step_id INTEGER NOT NULL REFERENCES path_step(id) ON DELETE CASCADE,
    ord INTEGER NOT NULL DEFAULT 0,
    text TEXT NOT NULL,
    ref_entity_id TEXT,
    UNIQUE(step_id, ord)
);
CREATE INDEX idx_path_finding_step ON path_step_finding(step_id);
CREATE TABLE path_step_dose(
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    step_id INTEGER NOT NULL REFERENCES path_step(id) ON DELETE CASCADE,
    agent_ref TEXT,
    population TEXT NOT NULL DEFAULT 'any' CHECK(population IN ('any','adult','child','neonate','pregnancy')),
    route TEXT,
    dose_text TEXT NOT NULL,
    dose_min REAL, dose_max REAL, dose_unit TEXT,
    frequency_text TEXT,
    duration_text TEXT,
    max_single REAL, max_daily REAL, max_unit TEXT,
    source_tag TEXT,
    ord INTEGER NOT NULL DEFAULT 0,
    UNIQUE(step_id, ord)
);
CREATE INDEX idx_path_dose_step ON path_step_dose(step_id);
CREATE INDEX idx_path_dose_agent ON path_step_dose(agent_ref);
CREATE TABLE path_link(
    src_step_id INTEGER NOT NULL REFERENCES path_step(id) ON DELETE CASCADE,
    rel TEXT NOT NULL CHECK(rel IN ('MANAGED_BY','CONFIRMED_BY','CAUSES','FOLLOWS','ALTERNATIVE_TO','REFINES')),
    dst_step_id INTEGER NOT NULL REFERENCES path_step(id) ON DELETE CASCADE,
    note TEXT,
    PRIMARY KEY(src_step_id, rel, dst_step_id)
) WITHOUT ROWID;
CREATE INDEX idx_path_link_dst ON path_link(dst_step_id, rel);
CREATE TABLE path_source(
    step_id INTEGER NOT NULL REFERENCES path_step(id) ON DELETE CASCADE,
    source TEXT NOT NULL,
    locator TEXT,
    quote TEXT,
    ord INTEGER NOT NULL DEFAULT 0,
    PRIMARY KEY(step_id, ord)
) WITHOUT ROWID;
-- v7 (docs/schema_v7_additions.sql): generic per-step attributes. Future information (evidence
-- level, accuracy figures, local protocol codes, ...) is written here under a new key — the
-- schema, the readers and the UI absorb it with no migration.
CREATE TABLE path_attr(
    step_id INTEGER NOT NULL REFERENCES path_step(id) ON DELETE CASCADE,
    key TEXT NOT NULL,
    value TEXT NOT NULL,
    PRIMARY KEY(step_id, key)
) WITHOUT ROWID;
CREATE INDEX idx_path_attr_key ON path_attr(key, value);
CREATE TABLE path_pack(
    id TEXT PRIMARY KEY,
    version INTEGER NOT NULL,
    content_hash TEXT NOT NULL,
    built TEXT NOT NULL
) WITHOUT ROWID;
CREATE TABLE path_meta(key TEXT PRIMARY KEY, value TEXT) WITHOUT ROWID;
"""

def stored_edges():
    """EDGES reduced to one row per relation pair (see CANONICAL_RELS); the inverse is derived by the `link` view."""
    for (s, r, d), a in EDGES.items():
        if r in SYMMETRIC_RELS:
            if s < d: yield s, r, d, a
        elif r in CANONICAL_RELS:
            yield s, r, d, a

# ─────────────────── care paths (schema v6 content + v7 attrs) ───────────────────
# carepath.derive_all() produces the trees in memory during main(); write_paths() compiles them
# into the path_* tables. Every derived row is review_status = 0 (a review draft): the derivation
# is faithful to the bundled text and quotes it verbatim, but it is not a clinically reviewed
# guideline, and the app shows the draft badge until a reviewer promotes it.
PATH_PACK_ID = 'paths-v3'
PATH_PACK_VERSION = 3

def write_paths(db, trees):
    """Compile in-memory care-path trees into path_step + child tables (schema v6/v7).

    Phases sort 0/1000/2000/..., siblings +10 each. The structured onset_min/onset_max/time_unit
    columns carry the real time axis; complication siblings are additionally placed on a 0-1000
    hour scale so the shipped order already follows onset. Returns the row counts.
    """
    c = collections.Counter()
    # Deterministic row timestamp: local midnight of the build day (same-day rebuilds are
    # byte-identical, which the reproducibility check relies on; wall-clock would not be).
    build_epoch = int(time.mktime(time.strptime(time.strftime('%Y-%m-%d'), '%Y-%m-%d')))
    def ins_step(entity_id, parent_id, kind, title, detail, ref, rel, tlabel, tsort, line, review,
                 dom, cat, pop, t, sev):
        cur = db.execute(
            'INSERT INTO path_step(entity_id, parent_id, kind, title, detail, ref_entity_id, ref_relation, '
            'timing_label, timing_sort, line, review_status, updated_at, domain, category, population, '
            'onset_min, onset_max, time_unit, severity) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)',
            (entity_id, parent_id, kind, title, detail or '', ref, rel, tlabel or '', tsort, line or '', review,
             build_epoch, dom or '', cat or '', pop or 'any', t.get('onset_min'), t.get('onset_max'),
             t.get('unit', '') or '', sev or ''))
        c['phases' if kind == 'phase' else 'steps'] += 1
        return cur.lastrowid
    def ins_attrs(step_id, step):
        """Generic v7 attributes of one node; the per-step summary (key 'summary') ships first so
        every row of the tree carries a one-line plain-language line for the Compare tab."""
        s = (step.get('summary') or '').strip()
        if s:
            db.execute('INSERT INTO path_attr(step_id, key, value) VALUES (?,?,?)', (step_id, 'summary', s))
            c['attrs'] += 1; c['summaries'] += 1
        for ak, av in (step.get('attrs') or {}).items():
            db.execute('INSERT INTO path_attr(step_id, key, value) VALUES (?,?,?)', (step_id, ak, str(av)))
            c['attrs'] += 1
    def ins_children(step_id, step, base_sort):
        for oi, d in enumerate(step.get('doses') or []):
            db.execute(
                'INSERT INTO path_step_dose(step_id, agent_ref, population, route, dose_text, dose_min, dose_max, '
                'dose_unit, frequency_text, duration_text, max_single, max_daily, max_unit, source_tag, ord) '
                'VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)',
                (step_id, d.get('agent_ref'), d.get('population', 'any'), d.get('route'), d.get('dose_text', ''),
                 d.get('dose_min'), d.get('dose_max'), d.get('dose_unit'), d.get('frequency_text'),
                 d.get('duration_text'), d.get('max_single'), d.get('max_daily'), d.get('max_unit'),
                 d.get('source_tag'), oi))
            c['doses'] += 1
        for oi, pv in enumerate(step.get('provenance') or []):
            db.execute('INSERT INTO path_source(step_id, source, locator, quote, ord) VALUES (?,?,?,?,?)',
                       (step_id, pv.get('source', ''), pv.get('locator'), pv.get('quote'), oi))
            c['sources'] += 1
        ins_attrs(step_id, step)
        for oi, f in enumerate(step.get('findings') or []):
            db.execute('INSERT INTO path_step_finding(step_id, ord, text, ref_entity_id) VALUES (?,?,?,?)',
                       (step_id, oi, f.get('text', ''), f.get('ref_entity_id')))
            c['findings'] += 1
        kids = step.get('steps') or []
        # Nested children keep the time axis: each child lands inside its parent's 10-wide sort
        # window (parent +0.5 .. +9.5), so ORDER BY timing_sort walks the tree in derivation order
        # at every depth; deep ties still fall back to the insertion id, which is also the
        # derivation order. Sibling steps are +10 apart, so subtrees never overlap.
        span = 9.0 / max(len(kids), 1)
        for ci, ch in enumerate(kids):
            ch_sort = base_sort + 0.5 + ci * span
            cid = ins_step(step.get('entity_id') or ch.get('entity_id'), step_id, ch.get('kind', 'step'),
                           ch.get('title', ''), ch.get('detail', ''),
                           (ch.get('ref_entity') or [None])[0], 'mentions', (ch.get('timing') or {}).get('label', ''), ch_sort,
                           ch.get('line', ''), 0, ch.get('domain', ''), ch.get('category', ''),
                           ch.get('population', 'any'), ch.get('timing') or {}, ch.get('severity', ''))
            ins_children(cid, ch, ch_sort)
            c['child_steps'] += 1
    # Pack metadata: content hash covers the derived trees (deterministic JSON of ids + counts),
    # so the app can show which care-path content generation it is reading.
    h = hashlib.sha256()
    for eid, phases in trees.items():
        h.update(eid.encode())
        h.update(json.dumps(carepath.count_nodes(phases), sort_keys=True, default=str).encode())
    pack_hash = h.hexdigest()[:32]
    for eid, phases in trees.items():
        for pi, ph in enumerate(phases):
            t = ph.get('timing') or {}
            tsort = float(pi) * 1000.0
            pid = ins_step(eid, None, ph.get('kind', 'phase'), ph.get('title', ''), '',
                           None, 'manual', t.get('label', ''), tsort, '', 0,
                           '', '', 'any', t, '')
            ins_attrs(pid, ph)
            for si, st in enumerate(ph.get('steps') or []):
                t2 = st.get('timing') or {}
                sst = tsort + 10.0 * (si + 1)
                if st.get('domain') == 'complication':
                    sst += min((t2.get('onset_min') or 0) * carepath.UNIT_HOURS.get(t2.get('unit', 'hour'), 1.0) / 168.0, 0.999)
                sid = ins_step(eid, pid, st.get('kind', 'step'), st.get('title', ''), st.get('detail', ''),
                               (st.get('ref_entity') or [None])[0], 'mentions', t2.get('label', ''), sst,
                               st.get('line', ''), 0, st.get('domain', ''), st.get('category', ''),
                               st.get('population', 'any'), t2, st.get('severity', ''))
                st['entity_id'] = eid
                ins_children(sid, st, sst)
    db.execute('INSERT OR REPLACE INTO path_pack VALUES (?,?,?,?)',
               (PATH_PACK_ID, PATH_PACK_VERSION, pack_hash, time.strftime('%Y-%m-%d')))
    return dict(c)

def write_db(path, trees):
    if os.path.exists(path): os.remove(path)
    db = sqlite3.connect(path); db.executescript(SCHEMA)
    for e in ENT.values():
        tags = ' · '.join(sorted({v for k, v in e['facets'] if k == 'age'}))
        db.execute('INSERT INTO entity VALUES (?,?,?,?,?,?,?,?,?)', (e['id'], e['type'], e['name'], e['subtitle'], e['system'], e['summary'], norm(e['name']), tags, e.get('legacy_id')))
        for i, (k, lab) in enumerate(e['persp'].items()): db.execute('INSERT INTO perspective VALUES (?,?,?,?)', (e['id'], k, lab, i))
        counters = collections.Counter()
        for persp, heading, body in e['sections']:
            db.execute('INSERT INTO section VALUES (?,?,?,?,?)', (e['id'], persp, counters[persp], heading, zlib.compress(body.encode('utf-8'), 9))); counters[persp] += 1
        seen = set()
        for text, kind, cs in e['aliases']:
            k = (norm(text), kind)
            if k in seen or not norm(text): continue
            seen.add(k); db.execute('INSERT INTO alias VALUES (?,?,?,?)', (text, norm(text), e['id'], kind))
        db.executemany('INSERT OR IGNORE INTO facet VALUES (?,?,?)', [(e['id'], k, v) for k, v in sorted(set(e['facets']))])
        db.executemany('INSERT OR IGNORE INTO facet VALUES (?,?,?)', [(e['id'], 'system', sid) for sid in e['systems']])
        terms = ' '.join(sorted({norm(t) for t in [e['name']] + [t for t, _, _ in e['aliases']] if norm(t)}))
        db.execute('INSERT INTO entity_fts(docid, terms) VALUES ((SELECT rowid FROM entity WHERE id = ?), ?)', (e['id'], terms))
        if 'doc' in e:
            db.execute('INSERT INTO organism_doc VALUES (?,?)', (e['id'], zlib.compress(json.dumps(e['doc'], ensure_ascii=False, separators=(',', ':')).encode('utf-8'), 9)))
            db.execute('INSERT INTO organism_fts(docid, profile) VALUES ((SELECT rowid FROM entity WHERE id = ?), ?)', (e['id'], e['deep_text']))
    db.executemany('INSERT INTO edge VALUES (?,?,?,?,?)', [(s_, r_, d_, a['how'], a['note']) for s_, r_, d_, a in stored_edges()])
    db.executemany('INSERT INTO rel_inverse VALUES (?,?)', sorted(INV.items()))
    for i, (sid, nm) in enumerate(SYSTEMS.items()): db.execute('INSERT INTO system VALUES (?,?,?)', (sid, nm, i))
    # Care paths derived in memory (tools/carepath.py) compiled straight into the path_* tables.
    REPORT['counts']['paths'] = write_paths(db, trees)
    # Fingerprint every logical table consumed by the app, not just entity text.
    # Deterministic row ordering + JSON encoding avoids delimiter ambiguity.
    h = hashlib.sha256()
    h.update(f'schema:{SCHEMA_VERSION}\n'.encode())
    for table, order in [
        ('entity', 'id'), ('perspective', 'entity_id, key'),
        ('section', 'entity_id, perspective, ord'), ('alias', 'entity_id, alias_norm, kind'),
        ('facet', 'entity_id, kind, value'), ('edge', 'src, rel, dst'),
        ('rel_inverse', 'rel'), ('system', 'id'), ('organism_doc', 'entity_id'),
        ('path_step', 'id'), ('path_step_finding', 'id'), ('path_step_dose', 'id'),
        ('path_link', 'src_step_id, rel, dst_step_id'), ('path_source', 'step_id, ord'),
        ('path_attr', 'step_id, key'), ('path_pack', 'id')]:
        for row in db.execute(f'SELECT * FROM {table} ORDER BY {order}'):
            h.update(json.dumps(row, ensure_ascii=False, separators=(',', ':'), default=lambda x: x.hex() if isinstance(x, bytes) else str(x)).encode('utf-8'))
            h.update(b'\n')
    vocab_path = os.path.join(os.path.dirname(path), 'vocabularies.json')
    if os.path.exists(vocab_path):
        with open(vocab_path, 'rb') as vf: h.update(vf.read())
    build_id = 's' + str(SCHEMA_VERSION) + '-' + h.hexdigest()[:24]
    meta = {'build_id': build_id, 'schema': SCHEMA_VERSION, 'built': time.strftime('%Y-%m-%d'),
            'disclaimer': 'Educational reference compiled from supplied datasets (BNF/BNFC/NICE extracts, pathology notes). Verify doses and decisions against current official guidance before clinical use.'}
    for k, v in meta.items(): db.execute('INSERT INTO meta VALUES (?,?)', (k, v))
    db.commit()
    db.execute('INSERT INTO entity_fts(entity_fts) VALUES (\'optimize\')')
    db.execute('INSERT INTO organism_fts(organism_fts) VALUES (\'optimize\')')
    db.execute('ANALYZE'); db.execute(f'PRAGMA user_version = {int(SCHEMA_VERSION)}')
    db.commit(); db.execute('VACUUM'); db.close()
    return build_id

# ───────────────────────── validation ─────────────────────────
def validate(path):
    db = sqlite3.connect(path); q = lambda s: db.execute(s).fetchall()
    rep = {}
    rep['dangling_edges'] = q("SELECT COUNT(*) FROM link WHERE src NOT IN (SELECT id FROM entity) OR dst NOT IN (SELECT id FROM entity)")[0][0]
    # Every derived row must have its inverse in the view (the view is built from one stored direction, so this proves the pairing).
    rep['edges_missing_inverse'] = q("SELECT COUNT(*) FROM link a WHERE NOT EXISTS "
                                     "(SELECT 1 FROM link b JOIN rel_inverse i ON i.rel = a.rel WHERE b.src = a.dst AND b.dst = a.src AND b.rel = i.inverse)")[0][0]
    rep['link_rows'] = q("SELECT COUNT(*) FROM link")[0][0]
    rep['stored_edge_rows'] = q("SELECT COUNT(*) FROM edge")[0][0]
    rep['link_rows_expected'] = len(EDGES)
    ids = {r[0] for r in q("SELECT id FROM entity")}
    bad = 0
    for (blob,) in q("SELECT body FROM section"):
        body = zlib.decompress(blob).decode('utf-8')
        for m in re.finditer('\u27e6([^|\u27e7]+)\\|', body):
            if m.group(1) not in ids: bad += 1
    rep['dangling_inline_links'] = bad
    rep['orphans_no_edges'] = {t: n for t, n in q("SELECT e.type, COUNT(*) FROM entity e WHERE NOT EXISTS (SELECT 1 FROM link WHERE src=e.id) GROUP BY e.type")}
    rep['entities_without_sections'] = q("SELECT COUNT(*) FROM entity e WHERE NOT EXISTS (SELECT 1 FROM section WHERE entity_id=e.id)")[0][0]
    rep['edges_by_rel_how'] = {f'{r}/{h}': n for r, h, n in q("SELECT rel, how, COUNT(*) FROM link GROUP BY rel, how ORDER BY 3 DESC")}
    rep['entities_by_type'] = {t: n for t, n in q("SELECT type, COUNT(*) FROM entity GROUP BY type")}
    rep['fts_rows_without_entity'] = q("SELECT COUNT(*) FROM entity_fts_docsize WHERE docid NOT IN (SELECT rowid FROM entity)")[0][0]
    rep['organisms_without_doc'] = q("SELECT COUNT(*) FROM entity WHERE type='ORG' AND id NOT IN (SELECT entity_id FROM organism_doc)")[0][0]
    rep['organisms_without_deep_text'] = q("SELECT COUNT(*) FROM entity WHERE type='ORG' AND rowid NOT IN (SELECT docid FROM organism_fts_docsize)")[0][0]
    rep['entities_without_fts_row'] = q("SELECT COUNT(*) FROM entity WHERE rowid NOT IN (SELECT docid FROM entity_fts_docsize)")[0][0]
    # Care-path integrity: the shipped trees must reference real entities, form a closed tree and
    # carry their provenance; any gap here fails the build like a scan would.
    rep['path_step_rows'] = q("SELECT COUNT(*) FROM path_step")[0][0]
    rep['path_conditions'] = q("SELECT COUNT(DISTINCT entity_id) FROM path_step WHERE entity_id LIKE 'CON:%'")[0][0]
    rep['path_steps_unknown_entity'] = q("SELECT COUNT(*) FROM path_step WHERE entity_id NOT IN (SELECT id FROM entity)")[0][0]
    rep['path_steps_bad_ref'] = q("SELECT COUNT(*) FROM path_step WHERE ref_entity_id IS NOT NULL AND ref_entity_id NOT IN (SELECT id FROM entity)")[0][0]
    rep['path_steps_orphan_parent'] = q("SELECT COUNT(*) FROM path_step s WHERE s.parent_id IS NOT NULL AND s.parent_id NOT IN (SELECT id FROM path_step)")[0][0]
    rep['path_steps_missing_provenance'] = q("SELECT COUNT(*) FROM path_step WHERE kind != 'phase' AND NOT EXISTS (SELECT 1 FROM path_source WHERE step_id = path_step.id)")[0][0]
    rep['path_steps_missing_summary'] = q("SELECT COUNT(*) FROM path_step WHERE NOT EXISTS (SELECT 1 FROM path_attr WHERE step_id = path_step.id AND key = 'summary')")[0][0]
    rep['path_child_rows'] = {t: n for t, n in q("SELECT 'finding', COUNT(*) FROM path_step_finding UNION ALL "
                                                  "SELECT 'dose', COUNT(*) FROM path_step_dose UNION ALL "
                                                  "SELECT 'source', COUNT(*) FROM path_source UNION ALL "
                                                  "SELECT 'attr', COUNT(*) FROM path_attr")}
    rep['path_pack'] = q("SELECT id, version, content_hash FROM path_pack")[0] if q("SELECT COUNT(*) FROM path_pack")[0][0] else None
    rep['path_domain_coverage'] = {d: n for d, n in q("SELECT domain, COUNT(*) FROM path_step WHERE kind != 'phase' GROUP BY domain ORDER BY 2 DESC")}
    # The app's hot paths must stay index-driven; a plan that scans a whole table fails the build.
    plans = {
        'link_by_src_rel': "SELECT dst FROM link WHERE src = 'CON:hypertension' AND rel = 'CAUSED_BY'",
        'link_by_dst': "SELECT src FROM link WHERE dst = 'CLS:corticosteroid' AND rel = 'MEMBER_OF'",
        'fts_prefix': "SELECT e.id FROM entity_fts f JOIN entity e ON e.rowid = f.docid WHERE entity_fts MATCH 'amox*'",
        'browse_by_type': "SELECT id FROM entity WHERE type = 'DRG' ORDER BY name_norm LIMIT 60",
        'facet_filter': "SELECT entity_id FROM facet WHERE kind = 'route' AND value = 'oral'",
        'organism_doc': "SELECT doc FROM organism_doc WHERE entity_id = 'ORG:BACT053'",
        'organism_deep': "SELECT e.id FROM organism_fts f JOIN entity e ON e.rowid = f.docid WHERE organism_fts MATCH 'fever*'",
    }
    rep['scans'] = {k: [r[3] for r in q('EXPLAIN QUERY PLAN ' + sql) if r[3].startswith('SCAN') and 'VIRTUAL' not in r[3]] for k, sql in plans.items()}
    rep['scans'] = {k: v for k, v in rep['scans'].items() if v}
    rep['db_bytes'] = os.path.getsize(path)
    db.close()
    return rep

if __name__ == '__main__':
    _fp = build_cache.fingerprint(CACHE_INPUTS)
    _outputs = [os.path.join(OUT, 'knowledge.db'), os.path.join(OUT, 'knowledge.version'),
                os.path.join(HERE, '..', 'docs', 'build_report.json')]
    if not FORCE and build_cache.cache_hit(CACHE_MANIFEST, _fp, _outputs):
        with open(_outputs[1], encoding='utf-8') as _vf: _cached_id = _vf.read().strip()
        print(json.dumps({'cached': True, 'build_id': _cached_id,
                          'note': 'inputs unchanged since last successful build; '
                                  'pass --force to rebuild from scratch'}))
        sys.exit(0)
    load_organisms(); load_conditions(); load_drugs(); load_search_aliases()
    build_linker(); structured_edges(); link_everything()
    # Care paths derive in memory from the SAME marked-up entity graph the sections were built
    # from, then compile into the database in write_db — one artifact, no intermediate files.
    trees = carepath.derive_all(ENT, REPORT)
    REPORT['counts']['ambiguous_aliases_dropped'] = len(LINKER['dropped'])
    REPORT['ambiguous_alias_sample'] = LINKER['dropped'][:40]
    dbp = os.path.join(OUT, 'knowledge.db')
    REPORT['build_id'] = write_db(dbp, trees)
    with open(os.path.join(OUT, 'knowledge.version'), 'w', encoding='utf-8') as _vf: _vf.write(REPORT['build_id'])
    REPORT['validation'] = validate(dbp)
    rp = os.path.join(HERE, '..', 'docs'); os.makedirs(rp, exist_ok=True)
    with open(os.path.join(rp, 'build_report.json'), 'w', encoding='utf-8') as _rf:
        json.dump(REPORT, _rf, indent=1, ensure_ascii=False)
    build_cache.record(CACHE_MANIFEST, _fp, _outputs, {'build_id': REPORT['build_id']})
    print(json.dumps({'build_id': REPORT['build_id'], 'counts': REPORT['counts'], 'validation': REPORT['validation']}, indent=1)[:3500])
