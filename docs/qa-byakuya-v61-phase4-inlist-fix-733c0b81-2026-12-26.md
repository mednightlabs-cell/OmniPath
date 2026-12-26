# QA — byakuya/v61-phase4-inlist-fix @ 733c0b81 (PR #15) — 2026-12-26

## Verdict: HOLD merge — CI not green on exact head (PR event). No merge performed.

## Scope verified
- Exact head `733c0b8111666a352f58b647f0981e8b00cbd715`, base main `c4ce93ba`, 3 ahead / 0 behind, PR #15 open, mergeable.
- 1 file changed, +36/−6: `app/src/main/java/com/omnipath/app/data/KnowledgeDb.kt` only. No clinical/content change, no version bump.

## Code check
- `classId`: recursive CTE seeds the class, expands `CLS:` subclasses over `MEMBER_OF` edges with `UNION` dedup (cycle-safe, matching `classIndex` visited-set closure), then selects `DRG:` members. Equivalent to `classIndex.drugsByClass[classId]`; unknown/empty class yields no rows, as the old `1 = 0` branch did. One bound variable instead of one placeholder per drug.
- `entityIds`: `addIdFilter` chunks into OR-IN groups of at most 500 (`ID_CHUNK`), parenthesised as one clause, preserving surrounding AND semantics; empty set adds no clause, as before.
- Note: chunking caps each IN list but total bound variables still grow with `entityIds` size; if the original failure was SQLite's total variable limit, very large sets can still hit it. Worth confirming which limit M6.3 hit.

## CI on exact head
- Android CI push run `52001677196`: success.
- Android CI pull_request run `52001791305`: failure at JVM unit tests (Robolectric).
- Quick Check pull_request run `52001791307`: failure at Python tests.
- Same head green on push / red on PR matches the flaky pattern seen on main and Unohana's branch; not evidence against the fix, but green-on-exact-head is not proven.

## To close
- Yamamoto (Actions permission) reruns PR-event Android CI + Quick Check on `733c0b81`; merge after both green. QA token cannot rerun workflows.
