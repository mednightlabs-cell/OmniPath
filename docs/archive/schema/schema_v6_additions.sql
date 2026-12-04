-- Omni Path knowledge schema v6 — timed care-path content model (ADDITIVE; nothing existing changes).
--
-- STATUS: applied in v28.4, shipped in v29 (release copy of the design from
-- docs/SCHEMA_V4_PROPOSAL.md lineage). The same DDL lives in three synced places:
--   1. tools/build_knowledge.py SCHEMA (asset built natively in v6 shape; SCHEMA_VERSION = '7')
--   2. app/.../KnowledgeDb.kt V6_PATH_DDL + V6_PATH_COLUMNS (staged runtime upgrade)
--   3. app/.../PathStore.kt V6_DDL + V6_COLUMNS (writable paths.db copy)
-- Content: since v29 tools/carepath.py derives every condition's tree IN MEMORY inside
-- build_knowledge.py and write_paths() compiles it straight into these tables — there are NO
-- data-src/paths/<condition>.json intermediate files (the earlier snapshot-per-condition workflow
-- was removed: derived copies of content that already lives in data-src/ went stale and could not
-- be maintained). Every row ships as review_status = 0 (review draft) with a path_source row
-- quoting the bundled source text verbatim; the app reads child content through
-- KnowledgeDb.pathFindings / pathDoses / pathSources / pathAttrs and renders it in PathScreen.
--
-- Column semantics added to path_step
PRAGMA foreign_keys = ON;

-- ── 1. Enrich path_step (tree shape and v5 columns are untouched) ───────────────────────────
ALTER TABLE path_step ADD COLUMN domain    TEXT NOT NULL DEFAULT '';
ALTER TABLE path_step ADD COLUMN category  TEXT NOT NULL DEFAULT '';
ALTER TABLE path_step ADD COLUMN population TEXT NOT NULL DEFAULT 'any';
ALTER TABLE path_step ADD COLUMN onset_min REAL;
ALTER TABLE path_step ADD COLUMN onset_max REAL;
ALTER TABLE path_step ADD COLUMN time_unit TEXT NOT NULL DEFAULT ''
    CHECK(time_unit IN ('', 'hour', 'day', 'week', 'month', 'admission', 'followup'));
ALTER TABLE path_step ADD COLUMN severity TEXT NOT NULL DEFAULT ''
    CHECK(severity IN ('', 'mild', 'severe', 'life_threatening'));

-- Time-ordered reads within one condition (complications, follow-ups, re-sorting).
CREATE INDEX IF NOT EXISTS idx_path_step_entity_time
    ON path_step(entity_id, domain, onset_min, timing_sort);

-- ── 2. Diagnosis: expected findings, ordered ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS path_step_finding(
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    step_id INTEGER NOT NULL REFERENCES path_step(id) ON DELETE CASCADE,
    ord INTEGER NOT NULL DEFAULT 0,                -- display order of the criteria
    text TEXT NOT NULL,                            -- "Neutrophilic pleocytosis >1000 cells/µL"
    ref_entity_id TEXT,                            -- optional chip (organism, investigation, condition)
    UNIQUE(step_id, ord)
);
CREATE INDEX IF NOT EXISTS idx_path_finding_step ON path_step_finding(step_id);

-- ── 3. Treatment: structured dosing per agent and population ────────────────────────────────
CREATE TABLE IF NOT EXISTS path_step_dose(
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    step_id INTEGER NOT NULL REFERENCES path_step(id) ON DELETE CASCADE,
    agent_ref TEXT,                                -- 'DRG:ceftriaxone' / 'CLS:cephalosporin' (chip)
    population TEXT NOT NULL DEFAULT 'any'
        CHECK(population IN ('any','adult','child','neonate','pregnancy')),
    route TEXT,                                    -- 'IV', 'PO', ...
    dose_text TEXT NOT NULL,                       -- verbatim: "1-2 g every 24 h"
    dose_min REAL, dose_max REAL, dose_unit TEXT,  -- numeric mirror, only where unambiguous
    frequency_text TEXT,                           -- "every 24 h", "in 4 divided doses"
    duration_text TEXT,                            -- "10-14 days", "until culture negative"
    max_single REAL, max_daily REAL, max_unit TEXT,
    source_tag TEXT,                               -- 'BNF 80' / 'BNFC 2022-2023' / 'NICE NG51'
    ord INTEGER NOT NULL DEFAULT 0,
    UNIQUE(step_id, ord)
);
CREATE INDEX IF NOT EXISTS idx_path_dose_step ON path_step_dose(step_id);
CREATE INDEX IF NOT EXISTS idx_path_dose_agent ON path_step_dose(agent_ref);

-- ── 4. Step-to-step relations (complication -> management, diagnosis -> confirmation) ───────
CREATE TABLE IF NOT EXISTS path_link(
    src_step_id INTEGER NOT NULL REFERENCES path_step(id) ON DELETE CASCADE,
    rel TEXT NOT NULL CHECK(rel IN ('MANAGED_BY','CONFIRMED_BY','CAUSES','FOLLOWS','ALTERNATIVE_TO','REFINES')),
    dst_step_id INTEGER NOT NULL REFERENCES path_step(id) ON DELETE CASCADE,
    note TEXT,
    PRIMARY KEY(src_step_id, rel, dst_step_id)
) WITHOUT ROWID;
CREATE INDEX IF NOT EXISTS idx_path_link_dst ON path_link(dst_step_id, rel);

-- ── 5. Provenance: every curated step traces back to a bundled source ───────────────────────
CREATE TABLE IF NOT EXISTS path_source(
    step_id INTEGER NOT NULL REFERENCES path_step(id) ON DELETE CASCADE,
    source TEXT NOT NULL,                          -- 'BNF 80', 'BNFC 2022-2023', 'NICE NG51', 'pathology notes'
    locator TEXT,                                  -- 'CON:acute-bacterial-meningitis [adult] Diagnosis'
    quote TEXT,                                    -- verbatim source text (fidelity rule: never dropped)
    ord INTEGER NOT NULL DEFAULT 0,
    PRIMARY KEY(step_id, ord)
) WITHOUT ROWID;

-- ── 6. Pack metadata (per-content-pack versions, extends the single whole-file build id) ────
CREATE TABLE IF NOT EXISTS path_pack(
    id TEXT PRIMARY KEY,                           -- 'paths-v1'
    version INTEGER NOT NULL,
    content_hash TEXT NOT NULL,                    -- hashes the curated source files, not the DB
    built TEXT NOT NULL
) WITHOUT ROWID;

-- Curated rows written by future builds of build_knowledge.py carry review_status = 1 and are
-- shown read-only in the timeline layer above the user's own steps (existing v5 behaviour of
-- KnowledgeDb.pathSteps / PathStore). Derived drafts stay review_status = 0. Nothing invented:
-- a step without a path_source row is still a draft by definition.
