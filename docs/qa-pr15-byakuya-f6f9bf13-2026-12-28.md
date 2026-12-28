# QA PR #15 Byakuya in-list fix @ f6f9bf13 — 2026-12-28

**Verdict: PASS — merge cleared for Yamamoto. No merge performed by QA.**

- PR #15 `byakuya/v61-phase4-inlist-fix` @ `f6f9bf1353c5ec3a0216d1859833d753feea7aa6`, base main `4589cb4b`, open, mergeable/clean, 4 ahead / 0 behind.
- One file changed vs main: `KnowledgeDb.kt` +36/−6. No clinical content or dose change.
- File byte-identical to previously code-verified head `733c0b81` (59,923 B, sha256 prefix `68d404881688939f`): recursive CTE closure equivalent to `classIndex.drugsByClass` (UNION dedup cycle-safe, empty/unknown class yields no rows); `entityIds` chunked OR-IN groups ≤500, parenthesised, AND semantics preserved.
- Note carried: total bound variables still grow with `entityIds` set size (chunking caps each IN list, not total placeholders).
- CI exact head all green: Android CI push `52269378341` success, Android CI PR `52269384547` success, Quick Check PR `52269384597` success (DB-build step from PR #19 now on main).
