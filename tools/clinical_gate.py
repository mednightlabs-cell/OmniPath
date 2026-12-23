#!/usr/bin/env python3
"""v61 D1 step 1: clinical validation gate backfill (schema §18).

Backfills, with zero promotions:
  * clinical_review: one needs_review row per condition per population_scope
    (adult/paediatric/neonate/pregnancy, Q0-2) and one 'any' row per drug.
  * dose_validation: one unverified row per path_node_dose, keyed by a
    deterministic dose_key also written back to path_node_dose.dose_key.
    Rows missing amount/unit/route are counted as incomplete *candidates*
    in the report; their stored category stays unverified (scripts may flag,
    never promote or reclassify as verified — design R-D5).
  * source_tag -> source_id mapping where the tag matches a source row
    exactly (provenance bookkeeping, not verification); unmapped tags are
    listed in the report.

Nothing here can raise a status: every inserted row is needs_review /
unverified, checklist fields start not_checked, reviewer fields stay NULL.
"""
import hashlib
import json

POPULATION_SCOPES = ('adult', 'paediatric', 'neonate', 'pregnancy')
CHECKLIST = ('renal_adjustment_check', 'hepatic_adjustment_check',
             'formulation_check', 'concentration_check', 'infusion_check',
             'indication_check')


def _hash(parts):
    return hashlib.sha256(json.dumps(
        ['' if p is None else str(p) for p in parts],
        ensure_ascii=False, separators=(',', ':')).encode('utf-8')).hexdigest()


def dose_key(node_key, ord_, condition_id, agent_ref, population, route, dose_text):
    """Deterministic, collision-free dose key.

    The design's entity+population+route+text hash collides on 1,194 existing
    rows (same regimen repeated under one condition), so the deterministic
    node_key + ord are part of the key. A content edit changes the key, so a
    verified row can never silently attach to edited text.
    """
    return 'dose:' + _hash([node_key, ord_, condition_id, agent_ref,
                            population, route, dose_text])[:32]


def entity_content_hash(entity_id, type_, name, summary, attrs):
    return _hash([entity_id, type_, name, summary, attrs])


def dose_content_hash(condition_id, agent_ref, population, route, dose_text,
                      frequency_text, duration_text, source_tag):
    return _hash([condition_id, agent_ref, population, route, dose_text,
                  frequency_text, duration_text, source_tag])


def apply_clinical_gate(d):
    """Insert the backfill rows into the building DB. Returns a report dict."""
    rep = {}
    entities = d.execute(
        "SELECT entity_id, type, canonical_name, summary, attrs FROM k_entity "
        "WHERE type IN ('CON','DRG') ORDER BY entity_id").fetchall()
    n_cond = n_drug = 0
    for entity_id, type_, name, summary, attrs in entities:
        ch = entity_content_hash(entity_id, type_, name, summary, attrs)
        if type_ == 'CON':
            for scope in POPULATION_SCOPES:
                d.execute(
                    'INSERT INTO clinical_review(entity_id, scope, population_scope, '
                    'status, content_hash) VALUES (?,?,?,?,?)',
                    (entity_id, 'condition', scope, 'needs_review', ch))
            n_cond += 1
        else:
            d.execute(
                'INSERT INTO clinical_review(entity_id, scope, population_scope, '
                'status, content_hash) VALUES (?,?,?,?,?)',
                (entity_id, 'drug', 'any', 'needs_review', ch))
            n_drug += 1
    rep['conditions'] = n_cond
    rep['condition_review_rows'] = n_cond * len(POPULATION_SCOPES)
    rep['drugs'] = n_drug
    rep['drug_review_rows'] = n_drug

    source_by_tag = {tag: sid for sid, tag in
                     d.execute('SELECT source_id, tag FROM source')}
    rows = d.execute(
        'SELECT d.dose_id, n.node_key, d.ord, cp.condition_id, d.agent_ref, '
        'd.population, d.route, d.dose_text, d.dose_min, d.dose_unit, '
        'd.frequency_text, d.duration_text, d.source_tag '
        'FROM path_node_dose d '
        'JOIN path_node n ON n.node_id = d.node_id '
        'JOIN care_path cp ON cp.path_id = n.path_id '
        'ORDER BY d.dose_id').fetchall()
    seen, incomplete_candidates, unmapped = {}, 0, {}
    for (dose_id, node_key, ord_, condition_id, agent_ref, population, route,
         dose_text, dose_min, dose_unit, frequency_text, duration_text,
         source_tag) in rows:
        key = dose_key(node_key, ord_, condition_id, agent_ref, population,
                       route, dose_text)
        if key in seen:
            raise SystemExit(f'dose_key collision: {key} (dose_id {dose_id} '
                             f'and {seen[key]})')
        seen[key] = dose_id
        if dose_min is None or dose_unit is None or not (route or '').strip():
            incomplete_candidates += 1
        source_id = source_by_tag.get(source_tag) if source_tag else None
        if source_tag and source_id is None:
            unmapped[source_tag] = unmapped.get(source_tag, 0) + 1
        d.execute('UPDATE path_node_dose SET dose_key = ? WHERE dose_id = ?',
                  (key, dose_id))
        d.execute(
            'INSERT INTO dose_validation(dose_key, agent_ref, condition_id, '
            'category, route, frequency_text, duration_text, population, '
            'source_id, source_tag, content_hash) VALUES (?,?,?,?,?,?,?,?,?,?,?)',
            (key, agent_ref, condition_id, 'unverified', route,
             frequency_text, duration_text, population, source_id, source_tag,
             dose_content_hash(condition_id, agent_ref, population, route,
                               dose_text, frequency_text, duration_text,
                               source_tag)))
    rep['dose_rows'] = len(rows)
    rep['dose_keys_unique'] = len(seen)
    rep['incomplete_candidates'] = incomplete_candidates
    rep['unmapped_source_tags'] = unmapped
    rep['promotions'] = 0
    return rep


def validate_clinical_gate(d):
    """Gate problems (must be empty to ship) + coverage counts."""
    def one(sql):
        return d.execute(sql).fetchone()[0]

    problems = []
    checks = {
        'conditions_without_review_rows': """
            SELECT COUNT(*) FROM k_entity e WHERE e.type = 'CON' AND
            (SELECT COUNT(*) FROM clinical_review r WHERE r.entity_id = e.entity_id
             AND r.scope = 'condition') != 4""",
        'drugs_without_review_row': """
            SELECT COUNT(*) FROM k_entity e WHERE e.type = 'DRG' AND NOT EXISTS
            (SELECT 1 FROM clinical_review r WHERE r.entity_id = e.entity_id
             AND r.scope = 'drug' AND r.population_scope = 'any')""",
        'doses_without_validation_row': """
            SELECT COUNT(*) FROM path_node_dose d WHERE d.dose_key IS NULL OR
            NOT EXISTS (SELECT 1 FROM dose_validation v WHERE v.dose_key = d.dose_key)""",
        'validation_rows_without_dose': """
            SELECT COUNT(*) FROM dose_validation v WHERE NOT EXISTS
            (SELECT 1 FROM path_node_dose d WHERE d.dose_key = v.dose_key)""",
        'duplicate_dose_keys': """
            SELECT COUNT(*) FROM (SELECT dose_key FROM path_node_dose
            WHERE dose_key IS NOT NULL GROUP BY dose_key HAVING COUNT(*) > 1)""",
        # Backfill must never promote: any verified row needs full provenance,
        # which the schema CHECKs enforce; this catches hash drift after edits.
        'verified_hash_mismatch': """
            SELECT (SELECT COUNT(*) FROM clinical_review WHERE status = 'verified'
                    AND reviewed_hash != content_hash)
                 + (SELECT COUNT(*) FROM dose_validation
                    WHERE category = 'verified_structured'
                    AND reviewed_hash != content_hash)""",
        'verified_checklist_incomplete': """
            SELECT (SELECT COUNT(*) FROM clinical_review WHERE status = 'verified' AND
                    (renal_adjustment_check = 'not_checked' OR
                     hepatic_adjustment_check = 'not_checked' OR
                     formulation_check = 'not_checked' OR
                     concentration_check = 'not_checked' OR
                     infusion_check = 'not_checked' OR
                     indication_check = 'not_checked'))
                 + (SELECT COUNT(*) FROM dose_validation
                    WHERE category = 'verified_structured' AND
                    (renal_adjustment_check = 'not_checked' OR
                     hepatic_adjustment_check = 'not_checked' OR
                     formulation_check = 'not_checked' OR
                     concentration_check = 'not_checked' OR
                     infusion_check = 'not_checked' OR
                     indication_check = 'not_checked'))""",
        'verified_without_guideline_published_at': """
            SELECT (SELECT COUNT(*) FROM clinical_review WHERE status = 'verified'
                    AND guideline_published_at IS NULL)
                 + (SELECT COUNT(*) FROM dose_validation
                    WHERE category = 'verified_structured'
                    AND guideline_published_at IS NULL)""",
    }
    counts = {}
    for name, sql in checks.items():
        counts[name] = one(sql)
        if counts[name]:
            problems.append(f'{name}: {counts[name]}')
    counts['review_by_status'] = dict(d.execute(
        'SELECT status, COUNT(*) FROM clinical_review GROUP BY status'))
    counts['review_by_scope'] = dict(d.execute(
        "SELECT scope || '/' || population_scope, COUNT(*) FROM clinical_review "
        'GROUP BY scope, population_scope'))
    counts['dose_by_category'] = dict(d.execute(
        'SELECT category, COUNT(*) FROM dose_validation GROUP BY category'))
    counts['disputed'] = counts['review_by_status'].get('disputed', 0)
    return problems, counts
