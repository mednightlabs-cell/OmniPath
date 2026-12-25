# Controlled database updates (v61 section 6D)

OmniPath's clinical database can now be updated incrementally, without
re-shipping the full database and without touching user data.

## Pieces

| Piece | Role |
|---|---|
| `tools/build_v11.py --seq N` | Builds a full schema-v11 database with a monotonic content-pack sequence `N`. Sequence must increase across full packs and delta packages. |
| `tools/db_update.py create OLD.db NEW.db update.zip` | Diffs two v11 builds into a deterministic delta package (`manifest.json` + `delta.json`). |
| `tools/db_update.py verify/check/apply/rollback` | Publisher/reference verification and apply path. |
| `DatabaseUpdate.kt` | Android verifier/applier: version check, integrity verification, staged apply, atomic swap, rollback, Settings import. |
| Settings → Database updates | Shows installed build/schema/sequence, the last update's changed-clinical-information summary, and imports a package. |

## Package contract

The manifest pins:

- exact `from_build_id` and `to_build_id`;
- `from_seq` / `to_seq` (target must be newer);
- `schema_version` (a schema change requires a full database/app update,
  never a delta);
- payload SHA-256 and size;
- operation count;
- `clinical_changes`: every changed clinical entity identified by id, name,
  type, added/removed flag and the tables that changed — so the user can see
  *what clinical information changed*, not just that bytes changed.

The delta contains row upserts/deletes only for the allow-listed content
tables (`build_v11.DELTA_TABLES` minus the clinical gate tables
`clinical_review`, `clinical_review_event` and `dose_validation`, mirrored in
`DatabaseUpdate.kt`): a delta can never promote a dose or review to verified —
gate tables change only via a full signed database/app release. Packages and
payloads are capped at 64 MiB. User-data
stores are never in the package and never opened by the updater:
bookmarks/history/recents live in SharedPreferences and care-path edits in
`paths.db`. Apply optionally hash-checks user-data files before/after and
rolls back if they changed.

## Apply and rollback

1. Verify package shape, manifest, payload SHA-256/size, operation count and
   table allow-list.
2. Version-check against the installed database identity
   (`up_to_date` / `update_available` / `incompatible`).
3. Copy the installed database to a staging file and apply all operations in
   one transaction, appending `k_change_log` rows and the new `content_pack`.
4. Run `integrity_check` and `foreign_key_check` on the staged database and
   confirm its identity matches the manifest.
5. Atomically swap it into place, retaining the previous database as
   `knowledge.db.previous`.
6. Rollback swaps `.previous` back (reversibly). If the installed database
   fails to open at launch and a previous database exists, the app rolls
   back automatically instead of bricking offline use.

A package imported in Settings is staged in private storage and applied on
next launch, before the database is opened. A failed package is quarantined
(`failed-database-update.zip`), the error is shown in Settings, and the
installed database keeps serving offline.

A bundled database never downgrades a newer delta-updated database: pack
sequence decides. Legacy sequence-1 builds still replace each other on app
update; after the first delta (sequence ≥ 2), full packs must be built with
a higher `--seq` to replace it.

## Trust boundary

SHA-256 gives integrity, not authenticity. Packages must arrive through a
trusted channel: the signed app release, or a file the user deliberately
imports. This branch deliberately does **not** invent an update server,
endpoint, signing key or `INTERNET` permission — the app currently declares
no network permission and works fully offline, including after an update.
Adding network delivery later requires a product decision on the manifest
host and signing/pinning, then reuses this package contract unchanged.

## Publishing a delta

```bash
python3 tools/build_knowledge.py
python3 tools/build_v11.py --seq 2 --out /tmp/knowledge-seq2.db
python3 tools/db_update.py create /path/to/installed-seq1.db /tmp/knowledge-seq2.db update-seq2.zip
python3 tools/db_update.py verify update-seq2.zip
python3 tools/db_update.py check /path/to/installed-seq1.db update-seq2.zip
```
