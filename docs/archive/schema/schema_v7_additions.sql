-- Omni Path knowledge schema v7 — generic per-step attributes (ADDITIVE; nothing existing changes).
--
-- STATUS: applied in v29. The same DDL lives in three synced places:
--   1. tools/build_knowledge.py SCHEMA (asset built natively in v7; SCHEMA_VERSION = '7')
--   2. app/.../KnowledgeDb.kt V7_PATH_DDL (staged runtime upgrade of older bundled databases)
--   3. app/.../PathStore.kt V7_DDL (writable paths.db copy)
-- Content: tools/carepath.py derives the trees in memory inside the build and write_paths()
-- compiles them into the path_* tables — there are no per-condition source files to keep in sync.
--
-- WHY: schema v6 gave the care-path tree its typed content (path_step content columns,
-- path_step_finding, path_step_dose, path_link, path_source, path_pack). Typed tables are fast
-- and queryable, but every genuinely new *kind* of per-step information would otherwise need a
-- new column, a migration in three codebases and an app release. path_attr absorbs that class of
-- change: it is a plain, indexed key/value extension per step.
PRAGMA foreign_keys = ON;

-- ── Generic per-step attributes ────────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS path_attr(
    step_id INTEGER NOT NULL REFERENCES path_step(id) ON DELETE CASCADE,
    key TEXT NOT NULL,                             -- 'accuracy', 'evidence_level', 'local_protocol', ...
    value TEXT NOT NULL,                           -- 'sensitivity 87% (quoted)', 'BNF: moderate', ...
    PRIMARY KEY(step_id, key)
) WITHOUT ROWID;
CREATE INDEX IF NOT EXISTS idx_path_attr_key ON path_attr(key, value);

-- Shipped in v29: diagnosis steps mined with an explicit performance figure carry key='accuracy'
-- (e.g. "sensitivity 87% (quoted)" — verbatim from the source sentence). Future examples that fit
-- the same table with no migration:
--   evidence_level   — 'OCEBM 4', 'NICE NG51 recommendation'
--   cost_band        — 'high', 'low'
--   local_protocol   — a hospital guideline code once an institution edits content
--   contraindication — a flag key for decision support
--
-- Shipped since v30: EVERY step and phase carries key='summary' — a one-line plain-language
-- summary derived at build time from the same grounded content (tools/carepath.py: dosing rows
-- for treatment steps, the lead sentence of the detail otherwise, the title for chip-only rows).
-- It is the content of the Compare tab's main view (per-step summaries ↔ full tree toggle) and
-- leads every exported path entry. Writers: write_paths() inserts it via ins_attrs(); the build
-- validator fails if any path_step row lacks it (path_steps_missing_summary = 0).
--
-- Reader contract (KnowledgeDb.kt): pathAttrs(stepIds) returns Map<Long, List<PathAttr>>; the UI
-- renders unknown keys generically as "Key: value" details rows (attrKeyDisplay pretty-prints the
-- key; the 'summary' key is consumed as the step's summary line, not a details row), so new keys
-- appear without any UI change. Writers: path_attr takes any (key, value) pair.
--
-- Determinism check (tools/check_determinism.py) hashes path_attr ordered by (step_id, key).
