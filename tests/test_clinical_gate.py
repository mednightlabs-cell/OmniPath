"""v61 D1 step 1: clinical validation gate schema + backfill rules."""
import os
import sqlite3
import sys
import unittest

ROOT = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
sys.path.insert(0, os.path.join(ROOT, 'tools'))
import clinical_gate  # noqa: E402

CHECKLIST = clinical_gate.CHECKLIST


def fresh_db():
    d = sqlite3.connect(':memory:')
    d.execute('PRAGMA foreign_keys = ON')
    d.executescript(open(os.path.join(ROOT, 'docs', 'schema_v11.sql'),
                         encoding='utf-8').read())
    d.execute('PRAGMA foreign_keys = ON')
    d.execute("INSERT INTO content_pack VALUES ('p1',11,1,'full',NULL,'h',"
              "'2026-12-22','test','active')")
    for tid in ('CON', 'DRG'):
        d.execute('INSERT INTO k_entity_type VALUES (?,?,?,?)',
                  (tid, tid, 'entity', ''))
    d.execute("INSERT INTO source VALUES ('src-x','BNF 80','','BNF','80','','',NULL)")
    return d


def add_entity(d, entity_id, type_):
    d.execute('INSERT INTO k_identity VALUES (?,?,?,?)', (entity_id, type_, 'p1', 1))
    d.execute('INSERT INTO k_entity(entity_id,type,canonical_name,name_norm,'
              'current_pack,created_at) VALUES (?,?,?,?,?,?)',
              (entity_id, type_, entity_id, entity_id.lower(), 'p1', '2026-12-22'))


VERIFIED = dict(author='Dr Author', source_id='src-x', guideline='BNF',
                guideline_version='80', guideline_published_at='2025-09-01',
                locator='section 1', reviewer='Dr Reviewer',
                reviewed_at='2026-12-22')


class ClinicalGateSchemaTest(unittest.TestCase):
    def setUp(self):
        self.d = fresh_db()
        add_entity(self.d, 'CON:demo', 'CON')
        add_entity(self.d, 'DRG:demo', 'DRG')

    def insert_review(self, status='needs_review', scope='adult', **kw):
        cols = dict(entity_id='CON:demo', scope='condition',
                    population_scope=scope, status=status, content_hash='abc')
        cols.update(kw)
        names = ', '.join(cols)
        self.d.execute(f'INSERT INTO clinical_review({names}) '
                       f"VALUES ({', '.join('?' * len(cols))})",
                       tuple(cols.values()))

    def test_condition_scopes_are_separate_rows(self):
        for scope in clinical_gate.POPULATION_SCOPES:
            self.insert_review(scope=scope)
        self.assertEqual(self.d.execute(
            'SELECT COUNT(*) FROM clinical_review').fetchone()[0], 4)
        with self.assertRaises(sqlite3.IntegrityError):  # condition 'any' banned
            self.insert_review(scope='any')

    def test_verified_requires_full_provenance(self):
        with self.assertRaises(sqlite3.IntegrityError):
            self.insert_review(status='verified')
        kw = dict(VERIFIED, reviewed_hash='abc',
                  **{c: 'checked' for c in CHECKLIST})
        self.insert_review(status='verified', **kw)  # complete: accepted

    def test_verified_requires_guideline_published_at_q0_1(self):
        kw = dict(VERIFIED, reviewed_hash='abc',
                  **{c: 'checked' for c in CHECKLIST})
        del kw['guideline_published_at']
        with self.assertRaises(sqlite3.IntegrityError):
            self.insert_review(status='verified', **kw)

    def test_verified_requires_checklist_q0_3(self):
        kw = dict(VERIFIED, reviewed_hash='abc')  # checklist left not_checked
        with self.assertRaises(sqlite3.IntegrityError):
            self.insert_review(status='verified', **kw)

    def test_reviewer_never_author_or_agent(self):
        base = dict(VERIFIED, reviewed_hash='abc',
                    **{c: 'not_applicable' for c in CHECKLIST})
        with self.assertRaises(sqlite3.IntegrityError):
            self.insert_review(status='verified',
                               **dict(base, reviewer='Dr Author'))
        with self.assertRaises(sqlite3.IntegrityError):
            self.insert_review(status='verified',
                               **dict(base, reviewer='Soi Fon'))

    def test_verified_hash_must_match_content(self):
        kw = dict(VERIFIED, reviewed_hash='stale',
                  **{c: 'checked' for c in CHECKLIST})
        with self.assertRaises(sqlite3.IntegrityError):
            self.insert_review(status='verified', **kw)

    def test_dose_validation_verified_structured_rules(self):
        def insert(category, **kw):
            cols = dict(dose_key='dose:x', agent_ref='DRG:demo',
                        condition_id='CON:demo', category=category,
                        population='adult', content_hash='abc')
            cols.update(kw)
            names = ', '.join(cols)
            self.d.execute(f'INSERT INTO dose_validation({names}) '
                           f"VALUES ({', '.join('?' * len(cols))})",
                           tuple(cols.values()))
        insert('unverified')  # default backfill shape
        with self.assertRaises(sqlite3.IntegrityError):
            insert('verified_structured')
        self.d.execute("DELETE FROM dose_validation WHERE dose_key = 'dose:x'")
        insert('verified_structured', amount_low=500, unit='mg', route='oral',
               reviewed_hash='abc', **VERIFIED,
               **{c: 'checked' for c in CHECKLIST})

    def test_script_events_cannot_promote(self):
        with self.assertRaises(sqlite3.IntegrityError):
            self.d.execute(
                'INSERT INTO clinical_review_event VALUES (?,?,?,?,?,?,?,?,?,?,?)',
                ('e1', 'CON:demo', 'adult', None, 'needs_review', 'verified',
                 'script', 'script_flag', 'promote', '2026-12-22', None))
        self.d.execute(
            'INSERT INTO clinical_review_event VALUES (?,?,?,?,?,?,?,?,?,?,?)',
            ('e2', 'CON:demo', 'adult', None, 'verified', 'needs_review',
             'script', 'script_demote', 'content_changed', '2026-12-22', None))


class DoseKeyTest(unittest.TestCase):
    def test_same_regimen_different_node_differs(self):
        a = clinical_gate.dose_key('pn:1', 0, 'CON:x', 'DRG:y', 'adult',
                                   'oral', '500 mg')
        b = clinical_gate.dose_key('pn:2', 0, 'CON:x', 'DRG:y', 'adult',
                                   'oral', '500 mg')
        self.assertNotEqual(a, b)

    def test_deterministic_and_content_sensitive(self):
        a = clinical_gate.dose_key('pn:1', 0, 'CON:x', 'DRG:y', 'adult',
                                   'oral', '500 mg')
        self.assertEqual(a, clinical_gate.dose_key(
            'pn:1', 0, 'CON:x', 'DRG:y', 'adult', 'oral', '500 mg'))
        self.assertNotEqual(a, clinical_gate.dose_key(
            'pn:1', 0, 'CON:x', 'DRG:y', 'adult', 'oral', '250 mg'))


if __name__ == '__main__':
    unittest.main()
