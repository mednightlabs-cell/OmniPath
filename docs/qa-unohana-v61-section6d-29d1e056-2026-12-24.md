# QA — Unohana v61 section 6D database updates (2026-12-24 watch)

Heads checked: `unohana/v61-sections1-7` @ `29d1e056d9` (1 ahead of main
`b15ee45940`, 23 files) and `unohana/v61-phase5-remainder` @ `fcdb9ed85c`
(same section 6D commit on the old pre-rename base, 3 ahead / 13 behind).
Main unchanged (935 paths).

## Verdict: HOLD — do not merge either head as-is

1. **CI red on both exact heads.** Android CI run 51640879063
   (`29d1e056d9`) and run 51637976386 (`fcdb9ed85c`) both fail at the
   "JVM unit tests (Robolectric)" step. Green CI on the exact head is
   required before merge.
2. **Delta packages can promote clinical verification.** The allow-list in
   `DatabaseUpdate.kt` / `tools/db_update.py` includes `clinical_review`,
   `clinical_review_event` and `dose_validation`, and neither applier
   guards the status values in upserted rows. A crafted package could set
   doses to `verified_structured` or clear needs-review marks, bypassing
   the clinical validation gate (agents never verify; named human
   reviewers required; D3/D5/D6 still Ahmed's). SHA-256 gives integrity,
   not authenticity — the docs admit this — so before merge either
   exclude the review/validation tables from the delta allow-list, or
   require signed packages / named-reviewer attestation for any row that
   raises a verification status. Add a test proving a delta cannot
   promote a dose.
3. **`unohana/v61-phase5-remainder` @ `fcdb9ed85c` is superseded.** It
   still carries the pre-rename `com/pathogenguide/app/` tree and is 13
   behind main. `unohana/v61-sections1-7` is the correctly rebased form
   (androidTest under `com/omnipath/app/`, changelog development-mode
   wording restored). Merge only from the sections1-7 line once 1–2 are
   fixed; retire the remainder branch.

## Verified sound (sections1-7)

- Offline decision respected: no INTERNET permission, no update server,
  package is user-picked in Settings and staged for next launch; failed
  packages are quarantined and the installed DB keeps serving.
- Apply is staged-copy + integrity/foreign-key checks + atomic swap with
  `.previous` rollback; `paths.db` user data is never opened and is
  hash-checked before/after; bundled DB cannot downgrade a newer
  delta-updated DB (pack sequence decides).
- Package shape is strict: exactly manifest.json + delta.json, payload
  SHA-256/size, operation count, table allow-list, monotonic sequence,
  from/to build-id match.
- Signing separation carried over correctly (env/untracked
  keystore.properties, placeholders only, git-ignored); build cache,
  changelog v53–v60 backfill and instrumentation coverage included.
- No clinical content, doses, or needs-review marks changed in the diff
  itself.

Minor: `stagePending`/`readVerified` read the picked zip fully into
memory with no size cap — add a package size limit with the fix.

Nothing merged by Soi Fon; Yamamoto merges after PASS.
