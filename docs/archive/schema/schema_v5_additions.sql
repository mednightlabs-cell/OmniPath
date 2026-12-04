-- Omni Path knowledge schema v5 — sequenced care paths (additive, nothing existing changes).
--
-- v5 adds the one structure the product vision was missing: an ordered, timed tree of steps per
-- condition ("disease → pathogen → diagnosis → treatment", including timing). Every condition can
-- now carry phases (kind='phase', parent_id IS NULL) that hold steps (kind='step') and free notes
-- (kind='note'); steps may nest further via parent_id to form sub-trees.
--
-- Two storage layers share this exact shape:
--   1. knowledge.db (this DDL): shipped, curated steps. Filled by future builds of
--      tools/build_knowledge.py; read-only in the app (KnowledgeDb.pathSteps).
--   2. paths.db (app-private, PathStore.kt): draft steps derived at runtime from the live
--      relations (CAUSED_BY / TREATED_BY) plus every user edit. Writable, survives
--      knowledge.db replacement on app updates.
--
-- Column semantics
--   entity_id     owning condition ("CON:…"); other types are allowed but unused by the UI
--   parent_id     NULL = root phase, else id of the parent step (tree)
--   kind          'phase' | 'step' | 'note'
--   title         step text shown in the timeline
--   detail        optional free text under the title
--   ref_entity_id linked entity ("ORG:…", "DRG:…", …) opened by tapping the step chip
--   ref_relation  how the step was derived ('CAUSED_BY', 'TREATED_BY', 'manual', …)
--   timing_label  display label ("0–2 h", "Day 1–3", "Weeks 2–6", "Follow-up")
--   timing_sort   numeric ordering within siblings (phases usually 0, 1000, 2000; steps +10 each)
--   line          therapy line: 'first' | 'second' | 'supportive' | '' = unassigned
--   review_status 0 = draft / derived, 1 = reviewed / confirmed, 2 = hidden
--
-- Runtime migration: KnowledgeDb.open applies this DDL (CREATE IF NOT EXISTS) to the private copy
-- and bumps PRAGMA user_version to 5, so a v3/v4 asset database is upgraded in place on first run.

CREATE TABLE path_step(
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    entity_id TEXT NOT NULL,
    parent_id INTEGER,
    kind TEXT NOT NULL DEFAULT 'step' CHECK(kind IN ('phase','step','note')),
    title TEXT NOT NULL,
    detail TEXT NOT NULL DEFAULT '',
    ref_entity_id TEXT,
    ref_relation TEXT NOT NULL DEFAULT 'manual',
    timing_label TEXT NOT NULL DEFAULT '',
    timing_sort REAL NOT NULL DEFAULT 0,
    line TEXT NOT NULL DEFAULT '',
    review_status INTEGER NOT NULL DEFAULT 0 CHECK(review_status IN (0,1,2)),
    updated_at INTEGER NOT NULL DEFAULT 0
);

CREATE INDEX idx_path_step_entity ON path_step(entity_id, timing_sort);
CREATE INDEX idx_path_step_parent ON path_step(parent_id);

CREATE TABLE path_meta(key TEXT PRIMARY KEY, value TEXT) WITHOUT ROWID;
