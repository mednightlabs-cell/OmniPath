#!/usr/bin/env python3
"""Clinical validation gate check over the packaged database (v61 D1 step 1).

Fails if any condition/drug/dose lacks its review row, dose_keys duplicate or
dangle, or a verified row lost provenance (hash/checklist/guideline date).
Verified coverage is reported with denominators, never as a bare percentage.
Guideline-stale verified rows (next_review_due before --as-of) are flagged in
the report first and demoted on the next content pack (decision D4); they do
not fail this check.
"""
import argparse
import sqlite3
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import clinical_gate  # noqa: E402

ap = argparse.ArgumentParser()
ap.add_argument('--db', default=str(Path(__file__).resolve().parents[1]
                                    / 'app/src/main/assets/knowledge.db'))
ap.add_argument('--as-of', default=None,
                help='ISO date for the guideline-stale flag (D4)')
args = ap.parse_args()

con = sqlite3.connect(f'file:{args.db}?mode=ro', uri=True)
tables = {r[0] for r in con.execute(
    "SELECT name FROM sqlite_master WHERE type = 'table'")}
missing = {'clinical_review', 'clinical_review_event', 'dose_validation'} - tables
if missing:
    print(f'FAIL: clinical gate tables missing: {sorted(missing)}')
    sys.exit(1)

problems, counts = clinical_gate.validate_clinical_gate(con)
for name in ('conditions_without_review_rows', 'drugs_without_review_row',
             'doses_without_validation_row', 'validation_rows_without_dose',
             'duplicate_dose_keys', 'verified_hash_mismatch',
             'verified_checklist_incomplete',
             'verified_without_guideline_published_at'):
    print(f"  {'FAIL' if counts[name] else 'ok  '} {name} — {counts[name]}")

stale = 0
if args.as_of:
    stale = con.execute(
        "SELECT (SELECT COUNT(*) FROM clinical_review WHERE status = 'verified' "
        "AND next_review_due IS NOT NULL AND next_review_due < ?) "
        "+ (SELECT COUNT(*) FROM dose_validation "
        "WHERE category = 'verified_structured' "
        "AND next_review_due IS NOT NULL AND next_review_due < ?)",
        (args.as_of, args.as_of)).fetchone()[0]
    print(f'  flag guideline_stale verified rows (demote next pack, D4) — {stale}')

review_total = sum(counts['review_by_status'].values())
dose_total = sum(counts['dose_by_category'].values())
print(f"  coverage review rows {counts['review_by_status']} of {review_total}; "
      f"dose categories {counts['dose_by_category']} of {dose_total}")
con.close()
if problems:
    print(f"FAIL: clinical gate: {'; '.join(problems)}")
    sys.exit(1)
print('PASS: clinical validation gate')
