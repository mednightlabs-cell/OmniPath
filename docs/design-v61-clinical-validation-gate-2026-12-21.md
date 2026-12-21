# OmniPath v61 — Clinical Validation Gate Design (Phase 2, audit M1 + M4)

Author: Soi Fon (Critic/QA) · Date: 2026-12-21 · Status: DESIGN — awaiting Yamamoto approval
Track: v61 architectural/clinical-stability milestone. Expansion stopped; branches 2–7 untouched.
Nothing in this design merges without Soi Fon PASS. No doses are introduced or changed here.

## 0. Input gap (stated plainly)

The 20 Dec 2026 comprehensive audit text (M1/M4 wording) is **not in the repo**:
code search on main for `v61`, `audit`, `M1` returns 0 hits, and there is no v61/audit
branch among the 21 branches. This design is built from Yamamoto's handed summary of
M1/M4 plus direct inspection of main. When the audit text is located, §9 checklist item
Q0 requires re-checking this design line-by-line against M1/M4 before implementation.

## 1. Current state (inspected 2026-12-21, main `e962e779`, 912 paths)

Counts from committed `docs/build_report_v11.json`: 8,206 entities, **4,622 conditions**,
46,031 `path_node_dose` rows, 10,004 assertions, 71,270 edges, 3,530 v60 blocks stored
(1 skipped: POI collision), specialty coverage 4,622/4,622.

What exists today:

| Layer | Review/provenance today | Gap |
|---|---|---|
| `k_entity` (CON/DRG/ORG/CLS…) | No review-status column at all; `attrs` JSON sidecar only | No per-condition or per-drug status (M1) |
| `assertion` | `review_status` auto/unreviewed/reviewed/disputed + `source_id`, `reviewer`, `reviewed_at` | Only structured/indication edges get assertions (10,004 vs 71,270 edges); prose, sections, doses have none |
| `source` | slug, tag, publisher, title, edition, licence, retrieved_at, content_hash | Good registry, but doses don't FK to it — `path_node_dose.source_tag` is free text ("BNF 80") |
| `path_node` | draft/confirmed/hidden | All derived nodes are compiled as draft by construction (`tools/carepath.py`); status carries no clinical sign-off meaning |
| `path_node_dose` | verbatim `dose_text`, advisory numeric mirrors, `source_tag` free text | No safety category, no reviewer, no guideline version (M4) |
| v60 part-b blocks | `review: "needs-review"`, `sources: [free text]`, `updated` | No reviewer, no structured guideline+version, no per-condition rollup |
| Legacy `data-src/json/*.json` | 13 prose fields, `{{...}}` markers = needs-review provenance, stripped at display | Marker is invisible in UI; no structured status |
| `verify_release.py` + `build_v11.py` gates | Structural: packs, FTS, care-path coverage, zero-dose rows, redirects, derived share ≤80%, no filler/raw braces/class-only treatment, specialty coverage | **No gate reads review status.** A release can ship 100% unreviewed content with all gates green |
| CI (`android-ci.yml`) | build_knowledge → build_v11 → verify_release → python tests → JVM tests → assemble/lint | Same gap; no clinical-validation step |

**Critical M4 finding:** `ClinicalDoseParser.kt` strips `{{...}}` needs-review markers
(`stripNeedsReview`), classifies the text PARSED/RANGE/NOT_PARSED, and
`calculateStoredDose` then **calculates a patient-specific amount from needs-review text**,
carrying only a warning flag. Today, unverified text silently becomes a calculated
recommendation — exactly what M4 forbids. Fixing this is Phase 2a, before any migration.

## 2. Design principles

1. **Default is unverified.** Every existing and new condition, drug, block and dose
   starts at the lowest status. Promotion is an explicit, recorded human act.
2. **No silent promotion, ever.** No script, parser, merge, rebuild or migration may
   raise a status. Scripts may only lower status (e.g. content changed → back to
   needs-review) or flag candidates for human review.
3. **Status is data, not prose.** Structured fields with CHECK constraints and FKs to
   `source`, replacing free-text tags and `{{...}}` markers as the system of record
   (markers may remain as legacy provenance during migration).
4. **Respect schema v11 rules.** Frozen reader surface (R8) untouched: new tables +
   additive defaulted columns only; new keys/rows over new columns where a query
   pattern doesn't demand a column (R5); deterministic builds (R10) — review
   timestamps come from source data, never wall-clock at build time.
5. **QA PASS ≠ clinical verification.** Soi Fon PASS means the gate rules were followed.
   `verified` means a named human clinical reviewer checked content against a named
   guideline version. The two must never be conflated in UI, reports or release notes.

## 3. Data model

### 3.1 `clinical_review` — one current row per entity (condition or drug)

```sql
CREATE TABLE clinical_review(
  entity_id        TEXT PRIMARY KEY REFERENCES k_identity(entity_id),
  scope            TEXT NOT NULL CHECK(scope IN ('condition','drug')),
  status           TEXT NOT NULL DEFAULT 'needs_review'
                   CHECK(status IN ('draft','needs_review','in_review',
                                    'verified','disputed','retired')),
  source_id        TEXT REFERENCES source(source_id),
  guideline        TEXT,            -- e.g. 'NICE NG51', 'BNFC', 'WHO Dengue'
  guideline_version TEXT,           -- e.g. '2024 update', '2022-2023', '2009'
  locator          TEXT,            -- section/page/URL fragment checked
  reviewer         TEXT,            -- named human; never an agent/bot name
  reviewed_at      TEXT,            -- ISO date from source data
  next_review_due  TEXT,            -- ISO date; guideline currency check
  reviewed_hash    TEXT,            -- content hash of what was reviewed
  notes            TEXT NOT NULL DEFAULT '',
  CHECK(status != 'verified' OR (source_id IS NOT NULL AND guideline IS NOT NULL
        AND guideline_version IS NOT NULL AND reviewer IS NOT NULL
        AND reviewed_at IS NOT NULL AND reviewed_hash IS NOT NULL))
);
```

### 3.2 `clinical_review_event` — append-only history

`(event_id, entity_id, from_status, to_status, actor, actor_role, reason, at, source_id)`
Every transition writes an event. No UPDATE/DELETE in builder or app. This is the audit
trail M1 asks for: who moved what, when, why, against which source.

### 3.3 Block-level status (v60 typed blocks + legacy sections)

Blocks keep their own status in source data (`review` field today), extended to the same
enum plus `reviewer`, `reviewed_at`, `guideline`, `guideline_version` per block.
**Condition rollup rule:** a condition's effective status is the *worst* of its blocks
(draft < needs_review < in_review < verified; disputed overrides all). A condition may
not be `verified` while any core block is below `verified`. Scoped/pathway blocks count
toward their host condition. Twin (paediatric) entities inherit nothing: each twin has
its own `clinical_review` row; verifying the adult twin never verifies the paediatric one.

### 3.4 `dose_validation` — one row per dose record (M4)

Keyed by a stable dose key (hash of entity + population + route + dose_text), not the
autoincrement `dose_id`, so status survives rebuilds (R10).

```sql
CREATE TABLE dose_validation(
  dose_key         TEXT PRIMARY KEY,
  agent_ref        TEXT REFERENCES k_identity(entity_id),
  condition_id     TEXT REFERENCES k_identity(entity_id),
  category         TEXT NOT NULL DEFAULT 'unverified'
                   CHECK(category IN ('verified_structured','parsed',
                                      'reference_only','unverified','incomplete')),
  -- structured regimen, required iff verified_structured:
  amount_low REAL, amount_high REAL, unit TEXT, per_kg INTEGER, per_m2 INTEGER,
  route TEXT, frequency_text TEXT, duration_text TEXT,
  max_single REAL, max_daily REAL, max_unit TEXT,
  population TEXT CHECK(population IN ('any','adult','child','neonate','pregnancy')),
  source_id TEXT REFERENCES source(source_id),
  guideline TEXT, guideline_version TEXT, locator TEXT,
  reviewer TEXT, reviewed_at TEXT, next_review_due TEXT,
  reviewed_hash TEXT,
  CHECK(category != 'verified_structured' OR
        (amount_low IS NOT NULL AND unit IS NOT NULL AND route IS NOT NULL
         AND source_id IS NOT NULL AND guideline_version IS NOT NULL
         AND reviewer IS NOT NULL AND reviewed_at IS NOT NULL))
);
```

`path_node_dose` gains one additive column `dose_key TEXT` (defaulted, R5/R8-safe);
compat view `path_step_dose` appends it at the end only.

## 4. Dosing-safety categories — exact rules (M4)

| Category | Meaning | Calculate? | Display |
|---|---|---|---|
| `verified_structured` | Human reviewer verified structured fields against named guideline+version | **YES — only this category** | Calculated amount + source/guideline/version + reviewer date |
| `parsed` | Parser extracted numbers from stored text; no human verification of the regimen | **NO** | Stored text verbatim, label: "Parsed from stored text — not verified. No calculation." |
| `reference_only` | Trusted reference text (e.g. BNF/BNFC-tagged) shown for reading; regimen not structured/verified | **NO** | Stored text verbatim + source tag, label: "Reference only — check source before prescribing." |
| `unverified` | Default for all existing/new dose text, incl. all `{{...}}` needs-review lines | **NO** | Stored text verbatim, label: "Unverified — needs clinical review." |
| `incomplete` | Missing amount/unit/route/population/max where required, or NOT_PARSED prose | **NO** | Stored text verbatim, label: "Incomplete dosing information." |

Hard rules:

- **R-D1** `calculateStoredDose` (and any successor) must refuse unless category =
  `verified_structured`. Refusal returns stored text + category label, never a number.
  Parser classification (PARSED/RANGE) is *not* a safety category and must never be
  presented as one.
- **R-D2** Phase 2a interim patch, before migration: `needsReview == true` ⇒ no
  calculation. This closes the current strip-and-calculate hole immediately.
- **R-D3** Caps (typed max per dose/day/kg) only apply inside verified_structured
  calculation. A parsed cap never upgrades a dose's category.
- **R-D4** Estimated-weight (age→median weight) results are calculations: verified_
  structured only, and always labelled as estimated-weight.
- **R-D5** Category changes: only a named human reviewer may set verified_structured,
  with source+guideline_version+locator recorded. Scripts may set parsed/incomplete
  as *candidate flags* in a worklist, but the stored category stays `unverified`
  until human review. Any edit to dose_text/structured fields resets category to
  `unverified` automatically (hash mismatch vs `reviewed_hash`).
- **R-D6** No UI path (calculator, care path, export, share) may bypass R-D1. Export/
  share carries the category label with the dose text.

## 5. Status transitions and who may move them

```
draft → needs_review → in_review → verified
              ↑            ↓            ↓ (content edit / guideline superseded)
              └────────────┴── needs_review
any → disputed (anyone may flag; only reviewer + QA PASS clears it)
any → retired (Yamamoto merge decision; redirect required)
```

- Drafter (Aizen/Gin/Byakuya/human author) creates at `draft`/`needs_review` only.
  **Nobody verifies their own draft** — reviewer ≠ author, enforced in CI by actor fields.
- `in_review`: claimed by a named human reviewer.
- `verified`: named human clinical reviewer only, full provenance (§3 CHECKs), and the
  batch still needs Soi Fon QA PASS before merge. Agents never set `verified`.
- `disputed`: anyone (incl. Soi Fon QA) may flag; disputed content is badged in UI,
  excluded from calculation and decision support, and blocks release (§6) until cleared
  by reviewer + QA PASS.
- Content edit after verification: hash mismatch auto-demotes to `needs_review` at
  build; the event log records `reason='content_changed'`. Guideline superseded
  (`next_review_due` passed) demotes to `needs_review` with `reason='guideline_stale'`
  — flagged in build report first, demoted on next content pack (decision D4, §8).

## 6. CI / release gate rules

New step in `android-ci.yml` after `verify_release.py`: `tools/verify_clinical_gate.py`
(also folded into verify_release `--strict`). Merge gates (every PR/push) vs release
gates (tag/release build):

**Merge-blocking (fail CI):**
- G1 New/changed condition, drug, block or dose without a `clinical_review` /
  `dose_validation` row, or entering above `needs_review`/`unverified`.
- G2 `verified`/`verified_structured` row missing any provenance field, reviewer =
  author, or reviewed_hash ≠ current content hash.
- G3 Any calculable path to a non-verified_structured dose (static check on parser/
  calculator entry points + unit tests per category, §7).
- G4 Status raised by a script/migration (diff check: transitions in a change must
  each have a matching `clinical_review_event` with human actor).
- G5 `disputed` item introduced or left unresolved in changed files.
- G6 Ratchet: counts of verified conditions/drugs/doses may not decrease, and
  unverified/incomplete dose counts may not increase, except by recorded demotion
  events (content edit / guideline stale). Prevents silent regression while the
  backlog is worked down.

**Release-blocking (fail release build):**
- R1 Any `disputed` condition/drug/dose in the pack.
- R2 Any dose reachable by the calculator that is not verified_structured (runtime
  category audit over the packaged DB, not just source).
- R3 Release notes must state verified coverage honestly: % conditions verified,
  % drugs verified, % doses verified_structured, needs-review backlog count.
  Claiming clinical verification beyond the numbers fails QA.
- R4 (Phase-in, decision D3) Minimum verified thresholds for high-risk sets
  (paediatric emergency facet, weight-based paediatric doses) before v61 release.

Explicitly **not** a gate: 100% verification before any release — with 4,622 conditions
that would freeze the app. The gate is honesty + no-calculation-without-verification +
ratchet, with thresholds rising per release.

## 7. Tests required with implementation

- Parser/calculator unit tests: one per category proving calculate/refuse behaviour,
  incl. needs-review text (R-D2), parsed-with-cap, PRN, per-kg without weight,
  estimated-weight labelling.
- Builder tests: hash-mismatch demotion, CHECK-constraint rejection of incomplete
  verified rows, rollup worst-block rule, twin independence.
- Gate tests: G1–G6 each with a failing fixture; ratchet fixtures for demotion events.
- Determinism: review data builds identically twice (R10); no wall-clock in output.

## 8. Migration / backfill plan (existing 4,622 conditions + backlog)

- **Step 0 (Phase 2a, immediate):** R-D2 interim patch + tests. No data change.
- **Step 1:** Schema additions (§3) + builder emits `clinical_review` for every CON/DRG
  at `needs_review`, `dose_validation` for all 46,031 dose rows at `unverified`
  (or `incomplete` where amount/unit/route absent). **Zero promotions.** Map free-text
  `source_tag` values to `source` rows where an exact edition match exists; unmapped
  tags stay text and are listed in the build report — mapping a tag is provenance
  bookkeeping, not verification.
- **Step 2:** Offline parser run produces a *candidate worklist* (parsed/incomplete
  flags, cap presence, population) to prioritise human review. Worklist ≠ stored category.
- **Step 3:** Human review in risk order: (a) paediatric-emergency facet (176 entities)
  and weight-based paediatric doses; (b) high-alert drugs (narrow therapeutic index,
  insulin, anticoagulants, opioids, chemotherapy — list to be approved, D5);
  (c) emergency facet; (d) v60 part-b 500 entries (already sourced/needs-review);
  (e) remainder by specialty. Each batch: reviewer verifies → Soi Fon QA PASS →
  Yamamoto merges. Batch size and reviewer capacity set the pace; report coverage
  deltas per batch, never percentages without denominators.
- **Step 4:** Legacy `{{...}}` markers retired per-entity only when its structured
  status is verified; until then marker and status must agree (CI check).
- POI collision (sole skipped block) stays held for Soi's fold/new-ID/replace decision;
  it enters the gate at needs_review like everything else once resolved.

## 9. Soi Fon QA checklist for other v61 tracks

Applied to Aizen (dependency map), Gin (Phase 3), Byakuya (Phase 4), Unohana (Phase 5),
and any implementation of this design. Nothing merges without PASS.

- Q0 Audit text located and design/implementation re-checked against M1/M4 verbatim.
- Q1 No status/category raised without named human reviewer + source + guideline
  version + locator + date; reviewer ≠ author.
- Q2 No calculation path reaches parsed/reference_only/unverified/incomplete doses
  (code + tests + packaged-DB audit).
- Q3 Defaults are needs_review/unverified everywhere, incl. twins, scoped blocks,
  overlay-born entities, imports.
- Q4 Demotion on content edit proven by test; event log complete for every transition.
- Q5 CI gates G1–G6 present, failing fixtures shown red then green; ratchet intact.
- Q6 UI labels per §4 present on every dose surface incl. export/share; no raw
  `{{...}}`, no filler, disputed badged and excluded from decision support.
- Q7 Counts reconciled (conditions/drugs/doses by status) vs previous pack; release
  notes match the numbers; no invented doses anywhere in the diff.
- Q8 Expansion branches 2–7 untouched; work on owner branch only; determinism check
  green; build report warnings not duplicated, no local absolute paths.

## 10. Decisions needing Yamamoto approval

- D1 Schema shape: sidecar tables (§3) vs additive columns on `k_entity`/`path_node_dose`.
  Recommendation: sidecar tables + one `dose_key` column (frozen surface safest).
- D2 Phase 2a interim patch (R-D2) ships before full gate — recommendation: yes, immediate.
- D3 v61 release thresholds (R4): which high-risk sets must be 100% verified_structured
  / verified before release, vs ratchet-only.
- D4 Guideline-stale handling: auto-demote on pack build vs flag-only until reviewer acts.
- D5 High-alert drug list ownership and contents for Step 3(b).
- D6 Who the named human reviewers are (agents cannot verify) and expected batch pace.
- D7 Audit text location (input gap §0) — needed for Q0 before implementation starts.
