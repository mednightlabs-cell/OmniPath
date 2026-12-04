-- ═══════════════════════════════════════════════════════════════════════════════
-- Omni Path knowledge schema v9 — THE canonical schema (single source of truth).
--
-- This one file replaces docs/schema_v4_additions.sql … schema_v8_target.sql. There is no
-- other DDL: the v9 builder (tools/build_v9.py) executes this file verbatim, and the app's
-- writable overlay (paths.db) creates its subset from the §6 block of this same file.
-- Future schema changes are made here, once, and recorded in schema_migration — never as a
-- side patch file, never re-typed into a second codebase.
--
-- Naming convention: physical tables carry a `k_` prefix where their shape changed from v7;
-- the v7 reader surface (entity, section, alias, link, facet, edge, path_step, …) is exposed
-- as compatibility views in §8 with the exact v7 names and columns, so the v32 app's
-- KnowledgeDb.kt runs against a v9 database unchanged. Tables whose v7 shape is kept as-is
-- (meta, system, rel_inverse, perspective, organism_doc, path_meta) are physical tables.
--
-- Design rules
--   R1  Every fact is an addressed row with provenance and a review status (§2, §6).
--   R2  Identity is stable: string entity ids are never reused; merges go through
--       entity_redirect; external codes live in external_identity (§1).
--   R3  The database enforces its own integrity: foreign keys on every reference, CHECKs on
--       every vocabulary, no dangling rows accepted at build time (PRAGMA foreign_keys = ON).
--   R4  Content updates are packs: a build is one content_pack row; entities and paths carry
--       their owner pack; replacing the pack never orphans user data (§0, §6).
--   R5  New kinds of information are new KEYS or new TERM rows, not new columns:
--       path_node_attr for per-step data, term for vocabulary, assertion for per-fact status.
--       Columns are reserved for data with its own query pattern or constraint.
--   R6  Large text bodies are content-addressed: identical text is stored once in
--       content_blob and referenced by hash (§4).
--   R7  Android compatibility: FTS4 (not FTS5) with docid = rowid; therefore the entity table
--       deliberately stays a rowid table with a TEXT primary key (§1).
-- ═══════════════════════════════════════════════════════════════════════════════
PRAGMA foreign_keys = ON;

-- ─────────────────────────────── §0 Pack + ledger ──────────────────────────────
-- One row per shipped build. status moves staging → active → retired; the app reads the
-- active pack. content_hash covers every content table EXCLUDING volatile fields (built_at,
-- meta values, this table) so it changes only when content changes.
CREATE TABLE content_pack(
  pack_id        TEXT PRIMARY KEY,
  schema_version INTEGER NOT NULL,
  content_hash   TEXT NOT NULL UNIQUE,
  built_at       TEXT NOT NULL,                        -- ISO date; NOT part of content_hash
  generator      TEXT NOT NULL DEFAULT '',
  status         TEXT NOT NULL DEFAULT 'staging'
                 CHECK(status IN ('staging','active','retired'))
) WITHOUT ROWID;

-- Numbered migration ledger — the migration contract, not PRAGMA user_version alone.
CREATE TABLE schema_migration(
  migration_id TEXT PRIMARY KEY,                       -- '0001-baseline-v9', …
  applied_at   TEXT NOT NULL,
  checksum     TEXT NOT NULL                           -- sha256 of the applied SQL block
) WITHOUT ROWID;

-- Build/disclaimer metadata (volatile values excluded from hashing).
CREATE TABLE meta(key TEXT PRIMARY KEY, value TEXT) WITHOUT ROWID;

-- ─────────────────────────────── §1 Identity ───────────────────────────────────
-- Rowid table on purpose: entity_fts docid = k_entity.rowid (rule R7). entity_id is the stable
-- public identity ("CON:malaria", "ORG:BACT053", "DRG:…", "CLS:…"); legacy_id preserves the
-- upstream id; merges are renamed via entity_redirect, never by reusing an id.
CREATE TABLE k_entity(
  entity_id      TEXT PRIMARY KEY,
  type           TEXT NOT NULL CHECK(type IN ('CON','ORG','DRG','CLS')),
  canonical_name TEXT NOT NULL,
  name_norm      TEXT NOT NULL,
  subtitle       TEXT NOT NULL DEFAULT '',
  summary        TEXT NOT NULL DEFAULT '',
  tags           TEXT NOT NULL DEFAULT '',             -- precomputed badge text (age group …)
  system_code    TEXT REFERENCES system(system_id),
  legacy_id      TEXT,                                 -- id in the upstream dataset
  current_pack   TEXT NOT NULL REFERENCES content_pack(pack_id),
  created_at     TEXT NOT NULL
);
CREATE INDEX idx_entity_type   ON k_entity(type, name_norm);
CREATE INDEX idx_entity_system ON k_entity(system_code);

CREATE TABLE system(
  system_id TEXT PRIMARY KEY,                          -- v7 shape kept: ('cardio','Cardiovascular',0)
  name      TEXT NOT NULL,
  ord       INTEGER NOT NULL
) WITHOUT ROWID;

CREATE TABLE k_entity_alias(
  entity_id  TEXT NOT NULL REFERENCES k_entity(entity_id) ON DELETE CASCADE,
  alias_norm TEXT NOT NULL,                            -- normalised (kb_common.norm)
  alias_text TEXT NOT NULL,                            -- display form
  kind       TEXT NOT NULL CHECK(kind IN ('name','abbr','brand','synonym')),
  PRIMARY KEY(entity_id, alias_norm, kind)
) WITHOUT ROWID;
CREATE INDEX idx_alias_norm ON k_entity_alias(alias_norm, entity_id);

-- Merges and renames: an old id resolves to the current one. approved_by/at record who ruled.
CREATE TABLE entity_redirect(
  old_id      TEXT PRIMARY KEY,
  new_id      TEXT NOT NULL REFERENCES k_entity(entity_id),
  reason      TEXT NOT NULL,
  approved_by TEXT,
  approved_at TEXT
) WITHOUT ROWID;

-- External coding systems (ICD, SNOMED, ATC, RxNorm, NCBI taxon…). Seeded empty on purpose:
-- codes are data, added per pack as they are verified — the schema is ready now (rule R5).
CREATE TABLE external_identity(
  entity_id TEXT NOT NULL REFERENCES k_entity(entity_id) ON DELETE CASCADE,
  scheme    TEXT NOT NULL CHECK(scheme IN ('ICD10','ICD11','SNOMED','ATC','RXNORM','NCBI_TAXON','LOINC','OTHER')),
  code      TEXT NOT NULL,
  status    TEXT NOT NULL DEFAULT 'unverified' CHECK(status IN ('unverified','verified','disputed')),
  PRIMARY KEY(scheme, code, entity_id)
) WITHOUT ROWID;
CREATE INDEX idx_extident_entity ON external_identity(entity_id, scheme);

-- ─────────────────────────────── §2 Provenance ─────────────────────────────────
-- Sources of truth: one row per upstream document/edition; tag is the display string exactly
-- as shipped ('pathology notes', 'BNF 80 / BNFC 2022-2023', …). locator + quote point into it.
CREATE TABLE source(
  source_id    TEXT PRIMARY KEY,                       -- slug ('bnf-80', 'supplied-pathology')
  tag          TEXT NOT NULL,
  publisher    TEXT NOT NULL DEFAULT '',
  title        TEXT NOT NULL DEFAULT '',
  edition      TEXT,
  licence      TEXT,
  retrieved_at TEXT,
  content_hash TEXT                                    -- sha256 of the source text, when held
) WITHOUT ROWID;

-- The fact ledger: one row per structured claim, with review status.
-- Builder policy: every 'structured' and 'indication' edge gets an assertion; prose 'mention'
-- edges do not (their sentence lives in the edge note). Status semantics:
--   auto       script-derived from explicit upstream fields
--   unreviewed derived content awaiting a human reviewer
--   reviewed   a reviewer signed it off (reviewer/reviewed_at recorded)
--   disputed   marked wrong; UI must badge it and never use it for decision support
CREATE TABLE assertion(
  assertion_id     TEXT PRIMARY KEY,
  subject_id       TEXT NOT NULL REFERENCES k_entity(entity_id),
  predicate        TEXT NOT NULL,
  object_entity_id TEXT REFERENCES k_entity(entity_id),
  object_text      TEXT,
  population       TEXT NOT NULL DEFAULT 'any',
  review_status    TEXT NOT NULL DEFAULT 'auto'
                   CHECK(review_status IN ('auto','unreviewed','reviewed','disputed')),
  source_id        TEXT REFERENCES source(source_id),
  locator          TEXT,
  raw_text         TEXT NOT NULL DEFAULT '',
  reviewer         TEXT,
  reviewed_at      TEXT,
  CHECK(object_entity_id IS NOT NULL OR object_text IS NOT NULL)
) WITHOUT ROWID;
CREATE INDEX idx_assertion_subject ON assertion(subject_id, predicate, review_status);

-- ─────────────────────────────── §3 Vocabulary ─────────────────────────────────
-- The controlled vocabulary that replaces 1,300–2,200 free-text facet values per kind.
-- Seeded from the shipped facet values with status 'auto'; promoted to 'reviewed' per term by
-- editorial work, after which the UI can drive pickers and the differential finder from term.
CREATE TABLE term(
  term_id    INTEGER PRIMARY KEY,
  kind       TEXT NOT NULL,                            -- facet kind ('clinical','route', …)
  label      TEXT NOT NULL,                            -- display form (first seen casing)
  label_norm TEXT NOT NULL,
  parent_id  INTEGER REFERENCES term(term_id),         -- optional hierarchy (fever ⊂ systemic)
  status     TEXT NOT NULL DEFAULT 'auto' CHECK(status IN ('auto','reviewed','disputed')),
  UNIQUE(kind, label_norm)
);
CREATE INDEX idx_term_kind ON term(kind, status, label_norm);

CREATE TABLE term_alias(
  term_id    INTEGER NOT NULL REFERENCES term(term_id) ON DELETE CASCADE,
  alias_norm TEXT NOT NULL,
  PRIMARY KEY(alias_norm, term_id)
) WITHOUT ROWID;

-- Entity → vocabulary row. term_id is nullable so a future free-text import is never blocked
-- before it is normalised; the v9 builder fills it for every row it seeds.
CREATE TABLE k_entity_facet(
  entity_id TEXT NOT NULL REFERENCES k_entity(entity_id) ON DELETE CASCADE,
  kind      TEXT NOT NULL,
  value     TEXT NOT NULL,
  term_id   INTEGER REFERENCES term(term_id),
  PRIMARY KEY(entity_id, kind, value)
) WITHOUT ROWID;
CREATE INDEX idx_facet_kv ON k_entity_facet(kind, value, entity_id);

-- ─────────────────────────────── §4 Content ────────────────────────────────────
-- Content-addressed bodies (rule R6). encoding admits new encodings without a migration.
CREATE TABLE content_blob(
  blob_hash TEXT PRIMARY KEY,                          -- sha256 of the stored bytes
  encoding  TEXT NOT NULL CHECK(encoding IN ('zlib-utf8','utf8')),
  byte_len  INTEGER NOT NULL,
  body      BLOB NOT NULL
) WITHOUT ROWID;

-- Sections: small pointer rows (WITHOUT ROWID is now smaller than a rowid table because the
-- large bodies moved to content_blob). Deduplication happens at build time.
CREATE TABLE k_section(
  entity_id   TEXT NOT NULL REFERENCES k_entity(entity_id) ON DELETE CASCADE,
  perspective TEXT NOT NULL,
  ord         INTEGER NOT NULL,
  heading     TEXT NOT NULL,
  blob_hash   TEXT NOT NULL REFERENCES content_blob(blob_hash),
  source_id   TEXT REFERENCES source(source_id),
  PRIMARY KEY(entity_id, perspective, ord)
) WITHOUT ROWID;

CREATE TABLE perspective(
  entity_id TEXT NOT NULL REFERENCES k_entity(entity_id) ON DELETE CASCADE,
  key       TEXT NOT NULL,
  label     TEXT NOT NULL,
  ord       INTEGER NOT NULL DEFAULT 0,
  PRIMARY KEY(entity_id, key)
) WITHOUT ROWID;

-- Full organism profile (zlib JSON). One row per organism; organism_fts indexes its deep text.
CREATE TABLE organism_doc(
  entity_id TEXT PRIMARY KEY REFERENCES k_entity(entity_id) ON DELETE CASCADE,
  doc       BLOB NOT NULL
) WITHOUT ROWID;

-- ─────────────────────────────── §5 Knowledge graph ────────────────────────────
-- Canonical direction only; the `link` view derives the inverse (§8). how documents where the
-- claim came from; note carries the mentioning sentence for prose links; assertion_id links a
-- structured/indication claim to its fact-ledger row (§2 policy).
CREATE TABLE rel_inverse(rel TEXT PRIMARY KEY, inverse TEXT NOT NULL) WITHOUT ROWID;

CREATE TABLE k_edge(
  src          TEXT NOT NULL REFERENCES k_entity(entity_id),
  rel          TEXT NOT NULL REFERENCES rel_inverse(rel),
  dst          TEXT NOT NULL REFERENCES k_entity(entity_id),
  how          TEXT NOT NULL CHECK(how IN ('structured','indication','mention','manual')),
  note         TEXT NOT NULL DEFAULT '',
  assertion_id TEXT REFERENCES assertion(assertion_id),
  PRIMARY KEY(src, rel, dst)
) WITHOUT ROWID;
CREATE INDEX idx_edge_dst ON k_edge(dst, rel);

-- ─────────────────────────────── §6 Care paths ─────────────────────────────────
-- ONE tree shape for BOTH owners (rule R4): owner_kind='pack' rows are the shipped derivation;
-- owner_kind='user' rows (in the app's paths.db overlay, built from §6 of this same file) are
-- the user's own steps and survive pack replacement. A user path records the pack it started
-- from (base_pack_id) so a redirect/merge can be applied knowingly.
CREATE TABLE care_path(
  path_id      TEXT PRIMARY KEY,                       -- 'cp:<condition>' for pack paths
  owner_kind   TEXT NOT NULL CHECK(owner_kind IN ('pack','user')),
  owner_id     TEXT NOT NULL DEFAULT '',               -- pack_id / device profile id
  condition_id TEXT NOT NULL REFERENCES k_entity(entity_id),
  base_pack_id TEXT REFERENCES content_pack(pack_id),
  generation   INTEGER NOT NULL DEFAULT 1,
  status       TEXT NOT NULL DEFAULT 'active' CHECK(status IN ('active','archived')),
  UNIQUE(owner_kind, owner_id, condition_id)
) WITHOUT ROWID;
CREATE INDEX idx_carepath_condition ON care_path(condition_id, owner_kind);

CREATE TABLE path_node(
  node_id       INTEGER PRIMARY KEY AUTOINCREMENT,
  path_id       TEXT NOT NULL REFERENCES care_path(path_id) ON DELETE CASCADE,
  parent_id     INTEGER REFERENCES path_node(node_id) ON DELETE CASCADE,
  kind          TEXT NOT NULL DEFAULT 'step' CHECK(kind IN ('phase','step','note')),
  title         TEXT NOT NULL,
  detail        TEXT NOT NULL DEFAULT '',
  ref_entity_id TEXT REFERENCES k_entity(entity_id),
  ref_relation  TEXT NOT NULL DEFAULT 'manual',
  timing_label  TEXT NOT NULL DEFAULT '',
  timing_sort   REAL NOT NULL DEFAULT 0,
  line          TEXT NOT NULL DEFAULT '',
  review_status TEXT NOT NULL DEFAULT 'draft'
                CHECK(review_status IN ('draft','confirmed','hidden')),
  domain        TEXT NOT NULL DEFAULT '',              -- 'etiology','diagnosis','treatment', …
  category      TEXT NOT NULL DEFAULT '',              -- 'antibiotic','gold_standard', …
  population    TEXT NOT NULL DEFAULT 'any'
                CHECK(population IN ('any','adult','child','neonate','pregnancy')),
  onset_min     REAL,
  onset_max     REAL,
  time_unit     TEXT NOT NULL DEFAULT ''
                CHECK(time_unit IN ('','hour','day','week','month','admission','followup')),
  severity      TEXT NOT NULL DEFAULT ''
                CHECK(severity IN ('','mild','severe','life_threatening')),
  created_at    INTEGER NOT NULL DEFAULT 0,
  updated_at    INTEGER NOT NULL DEFAULT 0
);
CREATE INDEX idx_node_path   ON path_node(path_id, parent_id, timing_sort);
CREATE INDEX idx_node_parent ON path_node(parent_id);

CREATE TABLE path_node_finding(
  finding_id    INTEGER PRIMARY KEY AUTOINCREMENT,
  node_id       INTEGER NOT NULL REFERENCES path_node(node_id) ON DELETE CASCADE,
  ord           INTEGER NOT NULL DEFAULT 0,
  text          TEXT NOT NULL,
  ref_entity_id TEXT REFERENCES k_entity(entity_id),
  UNIQUE(node_id, ord)
);
CREATE INDEX idx_finding_node ON path_node_finding(node_id);

CREATE TABLE path_node_dose(
  dose_id        INTEGER PRIMARY KEY AUTOINCREMENT,
  node_id        INTEGER NOT NULL REFERENCES path_node(node_id) ON DELETE CASCADE,
  agent_ref      TEXT REFERENCES k_entity(entity_id),  -- DRG:/CLS: chip target when resolved
  population     TEXT NOT NULL DEFAULT 'any'
                 CHECK(population IN ('any','adult','child','neonate','pregnancy')),
  route          TEXT,
  dose_text      TEXT NOT NULL,                        -- verbatim; numeric mirrors are advisory
  dose_min       REAL, dose_max REAL, dose_unit TEXT,
  frequency_text TEXT, duration_text TEXT,
  max_single     REAL, max_daily REAL, max_unit TEXT,
  source_tag     TEXT,                                 -- display tag ('BNF 80', 'BNFC 2022-2023')
  ord            INTEGER NOT NULL DEFAULT 0,
  UNIQUE(node_id, ord)
);
CREATE INDEX idx_dose_node  ON path_node_dose(node_id);
CREATE INDEX idx_dose_agent ON path_node_dose(agent_ref);

CREATE TABLE path_node_source(
  node_id   INTEGER NOT NULL REFERENCES path_node(node_id) ON DELETE CASCADE,
  ord       INTEGER NOT NULL DEFAULT 0,
  source_id TEXT NOT NULL REFERENCES source(source_id),
  locator   TEXT,
  quote     TEXT,                                      -- verbatim quote from the source
  PRIMARY KEY(node_id, ord)
) WITHOUT ROWID;

-- Generic per-step extension (rule R5): any future per-step fact is a new KEY — no migration.
-- 'summary' is reserved: every node carries one; the UI renders unknown keys generically.
CREATE TABLE path_node_attr(
  node_id INTEGER NOT NULL REFERENCES path_node(node_id) ON DELETE CASCADE,
  key     TEXT NOT NULL,
  value   TEXT NOT NULL,
  PRIMARY KEY(node_id, key)
) WITHOUT ROWID;
CREATE INDEX idx_node_attr_key ON path_node_attr(key, value);

-- Step-to-step links (MANAGED_BY, CONFIRMED_BY, CAUSES, FOLLOWS, ALTERNATIVE_TO, REFINES).
CREATE TABLE path_node_link(
  src_node_id INTEGER NOT NULL REFERENCES path_node(node_id) ON DELETE CASCADE,
  rel         TEXT NOT NULL CHECK(rel IN ('MANAGED_BY','CONFIRMED_BY','CAUSES','FOLLOWS','ALTERNATIVE_TO','REFINES')),
  dst_node_id INTEGER NOT NULL REFERENCES path_node(node_id) ON DELETE CASCADE,
  note        TEXT,
  PRIMARY KEY(src_node_id, rel, dst_node_id)
) WITHOUT ROWID;
CREATE INDEX idx_nodelink_dst ON path_node_link(dst_node_id, rel);

-- Overlay-only metadata for the writable paths.db (pack watermark, device profile, …).
CREATE TABLE path_meta(key TEXT PRIMARY KEY, value TEXT) WITHOUT ROWID;

-- ─────────────────────────────── §7 Search (Android FTS4) ──────────────────────
-- FTS5 is not reliably available in Android's SQLite; FTS4 contentless tables are used with
-- docid = k_entity.rowid (rule R7). entity_fts: one normalized string of name + aliases per
-- entity. organism_fts: deep text of the organism profile.
CREATE VIRTUAL TABLE entity_fts USING fts4(terms, tokenize=unicode61, content="");
CREATE VIRTUAL TABLE organism_fts USING fts4(profile, tokenize=unicode61, content="");

-- ─────────────────────── §8 Compatibility views (v7 reader surface) ────────────
-- Every view below reproduces a v7 table with the exact v7 name and column names, so the v32
-- app's KnowledgeDb.kt queries run unchanged against v9. Drop a view only when the legacy
-- query that reads it has been retired.
CREATE VIEW entity AS
  SELECT k_entity.rowid AS rowid, entity_id AS id, type, canonical_name AS name, subtitle,
         system_code AS system, summary, name_norm, tags, legacy_id
  FROM k_entity;

CREATE VIEW section AS
  SELECT s.entity_id, s.perspective, s.ord, s.heading, b.body
  FROM k_section s JOIN content_blob b ON b.blob_hash = s.blob_hash;

CREATE VIEW alias AS
  SELECT alias_text AS alias, alias_norm, entity_id, kind FROM k_entity_alias;

CREATE VIEW facet AS
  SELECT entity_id, kind, value FROM k_entity_facet;

CREATE VIEW link AS
  SELECT src, rel, dst, how, note FROM k_edge
  UNION ALL
  SELECT e.dst, i.inverse, e.src, e.how, e.note
  FROM k_edge e JOIN rel_inverse i ON i.rel = e.rel;

CREATE VIEW edge AS
  SELECT src, rel, dst, how, note FROM k_edge;

-- organism_doc keeps its v7 name and shape exactly (§4) — no view needed.

-- Shipped layer only (owner_kind='pack'); review_status maps back to the v7 integers.
CREATE VIEW path_step AS
  SELECT n.node_id AS id, cp.condition_id AS entity_id, n.parent_id, n.kind, n.title, n.detail,
         n.ref_entity_id, n.ref_relation, n.timing_label, n.timing_sort, n.line,
         CASE n.review_status WHEN 'draft' THEN 0 WHEN 'confirmed' THEN 1 ELSE 2 END AS review_status,
         n.updated_at, n.domain, n.category, n.population,
         n.onset_min, n.onset_max, n.time_unit, n.severity
  FROM path_node n JOIN care_path cp ON cp.path_id = n.path_id
  WHERE cp.owner_kind = 'pack';

CREATE VIEW path_step_finding AS
  SELECT finding_id AS id, node_id AS step_id, ord, text, ref_entity_id
  FROM path_node_finding;

CREATE VIEW path_step_dose AS
  SELECT dose_id AS id, node_id AS step_id, agent_ref, population, route, dose_text,
         dose_min, dose_max, dose_unit, frequency_text, duration_text,
         max_single, max_daily, max_unit, source_tag, ord
  FROM path_node_dose;

CREATE VIEW path_source AS
  SELECT ps.node_id AS step_id, so.tag AS source, ps.locator, ps.quote, ps.ord
  FROM path_node_source ps JOIN source so ON so.source_id = ps.source_id;

CREATE VIEW path_attr AS
  SELECT node_id AS step_id, key, value FROM path_node_attr;

CREATE VIEW path_pack AS
  SELECT pack_id AS id, schema_version AS version, content_hash, built_at AS built
  FROM content_pack WHERE status = 'active';

-- ─────────────────────────────── §9 Extension rules ────────────────────────────
-- Adding information WITHOUT a schema change (do this first):
--   • a per-step fact            → path_node_attr(node_id, key, value)
--   • a vocabulary value         → term(term_id, kind, label, …) + k_entity_facet row
--   • an external code           → external_identity(entity_id, scheme, code)
--   • a new source document      → source(source_id, …) + rows pointing at it
--   • a merged/renamed entity    → entity_redirect(old_id, new_id, reason, …)
-- Adding information THAT NEEDS a schema change (do it here, once, and log it):
--   1. Edit this file; add columns/tables with defaults so old rows stay valid.
--   2. Append a schema_migration row ('0002-…') with the checksum of the applied block.
--   3. Extend tools/build_v9.py; keep every §8 view's columns stable; rerun; revalidate.
--   4. Only then touch the app's reader — and never re-introduce a second DDL copy.
