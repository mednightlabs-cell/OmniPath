-- Omni Path knowledge schema v4 — ADDITIVE proposal. Existing tables (entity, section, alias, edge, facet,
-- perspective, system, meta, organism_doc, *_fts) stay; nothing here is applied yet.
PRAGMA foreign_keys = ON;

-- ── Identity & provenance ───────────────────────────────────────────────
CREATE TABLE source (
  id TEXT PRIMARY KEY,                 -- 'bnf-80', 'bnfc-2022', 'nice-ng51', 'supplied-pathology'
  name TEXT NOT NULL, edition TEXT, licence TEXT, retrieved_on TEXT
) WITHOUT ROWID;

CREATE TABLE concept_code (            -- external identity: dedup + linking + future interoperability
  entity_id TEXT NOT NULL, scheme TEXT NOT NULL CHECK (scheme IN ('ICD10','ICD11','SNOMED','ATC','RXNORM','NCBI_TAXON')),
  code TEXT NOT NULL, PRIMARY KEY (scheme, code, entity_id)
) WITHOUT ROWID;
CREATE INDEX concept_code_entity ON concept_code(entity_id, scheme);

CREATE TABLE redirect (                -- old ids keep working after a merge (bookmarks, history, hot links)
  old_id TEXT PRIMARY KEY, new_id TEXT NOT NULL, ruling TEXT
) WITHOUT ROWID;

CREATE TABLE review (                  -- one row per reviewable fact-bearing object
  object_kind TEXT NOT NULL CHECK (object_kind IN ('entity','dosing','therapy','interaction','feature')),
  object_id TEXT NOT NULL,
  status TEXT NOT NULL CHECK (status IN ('auto','unreviewed','reviewed','disputed')),
  reviewer TEXT, reviewed_on TEXT, note TEXT,
  PRIMARY KEY (object_kind, object_id)
) WITHOUT ROWID;

-- ── Controlled vocabulary (replaces 1,300–2,200 free-text values per facet kind) ──
CREATE TABLE term (
  id INTEGER PRIMARY KEY, kind TEXT NOT NULL,        -- 'feature','investigation','aetiology','route','target'
  label TEXT NOT NULL, parent_id INTEGER REFERENCES term(id), UNIQUE (kind, label)
);
CREATE TABLE term_alias (alias_norm TEXT NOT NULL, term_id INTEGER NOT NULL REFERENCES term(id), PRIMARY KEY (alias_norm, term_id)) WITHOUT ROWID;

-- ── Conditions: structured facts that drive differential and cross-links ──
CREATE TABLE condition_feature (
  condition_id TEXT NOT NULL, term_id INTEGER NOT NULL REFERENCES term(id),
  population TEXT NOT NULL DEFAULT 'any' CHECK (population IN ('any','adult','child','neonate','pregnancy')),
  weight TEXT NOT NULL DEFAULT 'common' CHECK (weight IN ('cardinal','common','occasional','red_flag')),
  PRIMARY KEY (condition_id, term_id, population)
) WITHOUT ROWID;
CREATE INDEX condition_feature_by_term ON condition_feature(term_id, condition_id);

CREATE TABLE therapy (                 -- condition ↔ drug/class, replacing guessed 'indication' edges
  id INTEGER PRIMARY KEY,
  condition_id TEXT NOT NULL, agent_id TEXT NOT NULL,            -- agent = DRG:* or CLS:*
  line TEXT NOT NULL DEFAULT 'unspecified' CHECK (line IN ('first','second','adjunct','alternative','unspecified')),
  population TEXT NOT NULL DEFAULT 'any' CHECK (population IN ('any','adult','child','neonate','pregnancy')),
  intent TEXT, source_id TEXT REFERENCES source(id),
  UNIQUE (condition_id, agent_id, population, line)
);
CREATE INDEX therapy_by_agent ON therapy(agent_id, condition_id);

-- ── Dosing: numbers for tools, original text for fidelity ──────────────
CREATE TABLE dosing (
  id INTEGER PRIMARY KEY,
  drug_id TEXT NOT NULL, condition_id TEXT,                      -- indication, when the source names one
  population TEXT NOT NULL CHECK (population IN ('adult','child','neonate','pregnancy','any')),
  age_min_months INTEGER, age_max_months INTEGER,
  route TEXT, formulation TEXT,
  dose_min REAL, dose_max REAL, dose_unit TEXT,                  -- 'mg','microgram','mg/kg'
  frequency_per_day_min REAL, frequency_per_day_max REAL, frequency_text TEXT,
  max_single REAL, max_daily REAL, max_unit TEXT, duration_text TEXT,
  raw_text TEXT NOT NULL,                                        -- exactly as supplied; always displayed
  source_id TEXT REFERENCES source(id)
);
CREATE INDEX dosing_by_drug ON dosing(drug_id, population);

CREATE TABLE interaction (
  drug_a TEXT NOT NULL, drug_b TEXT NOT NULL,
  severity TEXT CHECK (severity IN ('severe','moderate','mild','unspecified')),
  effect TEXT, management TEXT, source_id TEXT REFERENCES source(id),
  CHECK (drug_a < drug_b),
  PRIMARY KEY (drug_a, drug_b)
) WITHOUT ROWID;

-- ── Text dedup ──────────────────────────────────────────────────────────
CREATE TABLE shared_text (hash TEXT PRIMARY KEY, body BLOB NOT NULL) WITHOUT ROWID;   -- zlib, stored once
CREATE TABLE section_ref (entity_id TEXT NOT NULL, perspective TEXT NOT NULL, ord INTEGER NOT NULL, text_hash TEXT NOT NULL REFERENCES shared_text(hash),
  PRIMARY KEY (entity_id, perspective, ord)) WITHOUT ROWID;                           -- used instead of section.body for repeated text

-- ── Packs (needed for 50k+ topics and updates) ─────────────────────────
CREATE TABLE pack (id TEXT PRIMARY KEY, version INTEGER NOT NULL, content_hash TEXT NOT NULL, kind TEXT NOT NULL) WITHOUT ROWID;
