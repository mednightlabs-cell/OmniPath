-- ═══════════════════════════════════════════════════════════════════════════════
-- Omni Path knowledge schema v11 — THE canonical schema (single source of truth).
--
-- v11 = v10 + a compact physical layout (no new tables for new data, only for packing):
--   * section text is packed per entity (§4 section_pack + text_dict): one zlib stream per
--     entity with a corpus dictionary, ~45% smaller than one zlib blob per section;
--   * path_node_source keeps source + locator only (the verbatim quote duplicated the text
--     of the step and of its source section), interned as (source_id, locator) pairs in
--     source_locator_pair (M6.2) so each distinct pair is stored once and provenance rows
--     carry only the integer pair_id; path summaries are derived by the app;
--   * the `entity` view exposes `attrs` (condition severity/timing profile lives there).
--
-- v10 keeps the entire v9 physical model and the v7 reader surface FROZEN (§0–§8 are
-- carried over verbatim except for three additive, defaulted columns that no legacy
-- reader can see) and adds the layered extensibility superstructure (§10–§17):
--
--   * update channels        (§10 content_pack.seq + k_layer)
--   * typed overlay layers   (§11 o_entity, o_section, o_facet, o_edge,
--                             o_path_node, o_organism_doc)
--   * resolution views       (§12 v_*_resolved — the merged "current truth" surface)
--   * new-domain documents   (§13 k_entity_type + k_document + v_document_resolved)
--   * orders as data         (§14 k_order_system + k_entity_order)
--   * continuous updates     (§15 k_change_log — delta sync without full re-ship)
--   * field registry         (§16 k_field_registry — self-documenting extensions)
--   * governance rules       (§17)
--
-- WHY: the v4→v8 era grew by patch files and hand-copied DDL (three drifted CREATE
-- TABLE copies, runtime ALTER-healing in the app). v10 makes growth mechanical:
--   new conditions / drugs / organisms  → INSERT rows (tiers 1, §9)
--   corrections & new fields            → overlay rows / attrs JSON (tiers 2–3, §9)
--   new orderings ("a new entire order")→ k_order_system + k_entity_order rows
--   a brand-new domain                  → k_entity_type row + k_document rows
--   shipping an update                  → new content_pack + k_change_log delta
-- ...in every case with ZERO schema migration and ZERO risk to the frozen reader
-- surface the app already queries.
--
-- Naming convention: physical tables keep the `k_` prefix where their shape changed
-- from v7; overlay tables use `o_`; resolved (merged) surfaces use `v_`; the v7
-- reader surface (entity, section, alias, link, facet, edge, path_step, …) is
-- exposed as compatibility views in §8 with the exact v7 names and columns, so the
-- v32 app runs unchanged against a v10 database.
--
-- The four table classes (every table in this file is exactly one of these):
--   REGISTRY  append-only, grows by INSERT across packs, never restructured:
--             content_pack, schema_migration, meta, k_entity_type, k_identity,
--             system, source, rel_inverse, term, term_alias, k_layer,
--             k_order_system, k_field_registry
--   CONTENT   pack-versioned knowledge rows: k_entity, k_entity_alias,
--             entity_redirect, external_identity, assertion, k_entity_facet,
--             content_blob, k_section, perspective, organism_doc, k_edge,
--             care_path, path_node + children, FTS shadows
--   OVERLAY   layered overrides/tombstones on top of CONTENT, keyed by layer:
--             o_entity, o_section, o_facet, o_edge, o_path_node, o_organism_doc,
--             k_entity_order, k_document
--   LEDGER    append-only bookkeeping: k_change_log, schema_migration
--
-- Design rules (carried from v9, extended)
--   R1  Every fact is an addressed row with provenance and a review status (§2, §6).
--   R2  Identity is stable: string ids are never reused; merges go through
--       entity_redirect; external codes live in external_identity (§1).
--   R3  The database enforces its own integrity: foreign keys on every reference,
--       CHECKs on every vocabulary, no dangling rows at build time.
--   R4  Content updates are packs (§0); user data in the app's paths.db overlay
--       never references pack rows by surrogate id — it records base_pack_id.
--   R5  New kinds of information are new KEYS or TERM rows, not new columns; columns
--       are reserved for data with its own query pattern or constraint. When a column
--       IS warranted on a base table it is added with a DEFAULT so every legacy view
--       and every old row stays valid (attrs, node_key: v10's only base changes).
--   R6  Large text bodies are content-addressed via content_blob (§4).
--   R7  Android compatibility: FTS5, rowid = k_entity.rowid; k_entity
--       stays a rowid table with a TEXT primary key (§1, §7).
--   R8  The frozen surface never changes shape. Compat views (§8) may be extended
--       with NEW columns at the end only; never renamed, reordered, or dropped.
--   R9  Layer priorities are unique (UNIQUE in k_layer). The winner of an override
--       is the highest-priority layer; within a layer the newest pack wins; a
--       tombstone (deleted=1) in a winning layer retires the base row.
--   R10 Builds are deterministic: ids and hashes derive from content only — never
--       from wall-clock time, line numbers, or iteration order (§0, §17).
-- ═══════════════════════════════════════════════════════════════════════════════
PRAGMA foreign_keys = ON;

-- ─────────────────────────────── §0 Pack + ledger ──────────────────────────────
-- One row per shipped build. seq is the monotonic update channel (delta pulls key
-- off it; UNIQUE so it can be an FK target). pack_kind: 'full' = complete database,
-- 'delta' = change_log rows only, 'overlay' = o_* rows only. status moves
-- staging → active → retired. content_hash covers every content table EXCLUDING
-- volatile fields (built_at, meta values, this table) so it changes only when
-- content changes — two builds of identical content produce the identical hash and
-- therefore the identical build_id (rule R10, replaces the old date+line-number id
-- that forced pointless 29.7 MB device re-copies).
CREATE TABLE content_pack(
  pack_id        TEXT PRIMARY KEY,
  schema_version INTEGER NOT NULL,
  seq            INTEGER NOT NULL UNIQUE,             -- monotonic channel position
  pack_kind      TEXT NOT NULL DEFAULT 'full'
                 CHECK(pack_kind IN ('full','delta','overlay')),
  parent_pack_id TEXT REFERENCES content_pack(pack_id),
  content_hash   TEXT NOT NULL UNIQUE,
  built_at       TEXT NOT NULL,                        -- ISO date; NOT part of content_hash
  generator      TEXT NOT NULL DEFAULT '',
  status         TEXT NOT NULL DEFAULT 'staging'
                 CHECK(status IN ('staging','active','retired'))
) WITHOUT ROWID;

-- Numbered migration ledger — the migration contract, not PRAGMA user_version alone.
CREATE TABLE schema_migration(
  migration_id TEXT PRIMARY KEY,                       -- '0001-baseline-v10', …
  applied_at   TEXT NOT NULL,
  checksum     TEXT NOT NULL                           -- sha256 of the applied SQL block
) WITHOUT ROWID;

-- Build/disclaimer metadata (volatile values excluded from hashing).
CREATE TABLE meta(key TEXT PRIMARY KEY, value TEXT) WITHOUT ROWID;

-- ─────────────────────────────── §1 Identity & registry ────────────────────────
-- k_entity_type is the registry of entity KINDS. v9 hard-coded a CHECK(type IN
-- ('CON','ORG','DRG','CLS')); v10 replaces it with this FK, so a future kind
-- ('LAB', 'PROC', 'VAX'…) is a one-row INSERT plus optional k_document storage —
-- never a migration. storage='entity' → typed rows in k_entity (or o_entity for
-- overlay-born ones); storage='document' → JSON payloads in k_document (§13) until
-- the domain stabilises and earns typed tables.
CREATE TABLE k_entity_type(
  type_id     TEXT PRIMARY KEY,                        -- 'CON','ORG','DRG','CLS',…
  name        TEXT NOT NULL,
  storage     TEXT NOT NULL CHECK(storage IN ('entity','document')),
  description TEXT NOT NULL DEFAULT ''
) WITHOUT ROWID;

-- k_identity is the stable id registry: every entity id ever issued, independent of
-- layers. Base rows (k_entity) and overlay rows (o_*, k_entity_order, k_document)
-- all reference it, so an entity born in an overlay layer can still be referenced
-- by typed child rows before the next full pack bakes it into the base.
CREATE TABLE k_identity(
  entity_id     TEXT PRIMARY KEY,                      -- 'CON:malaria', 'ORG:BACT053', …
  type_id       TEXT NOT NULL REFERENCES k_entity_type(type_id),
  first_pack_id TEXT REFERENCES content_pack(pack_id),
  first_seq     INTEGER NOT NULL DEFAULT 0
) WITHOUT ROWID;

-- Rowid table on purpose: entity_fts rowid = k_entity.rowid (rule R7). This table
-- holds the BASE content of an identity; overlay corrections live in o_entity (§11)
-- and merge in v_entity_resolved (§12). entity_id is the stable public identity;
-- legacy_id preserves the upstream id; merges go through entity_redirect, never by
-- reusing an id. v10 additive change: `attrs` JSON sidecar (§16 rule) — no legacy
-- reader selects it, so the §8 view is untouched.
CREATE TABLE k_entity(
  entity_id      TEXT PRIMARY KEY REFERENCES k_identity(entity_id),
  type           TEXT NOT NULL REFERENCES k_entity_type(type_id),
  canonical_name TEXT NOT NULL,
  name_norm      TEXT NOT NULL,
  subtitle       TEXT NOT NULL DEFAULT '',
  summary        TEXT NOT NULL DEFAULT '',
  tags           TEXT NOT NULL DEFAULT '',             -- precomputed badge text (age group …)
  system_code    TEXT REFERENCES k_system(system_id),
  legacy_id      TEXT,                                 -- id in the upstream dataset
  attrs          TEXT NOT NULL DEFAULT '{}'
                 CHECK(json_valid(attrs)),             -- JSON sidecar for future fields (§16)
  current_pack   TEXT NOT NULL REFERENCES content_pack(pack_id),
  created_at     TEXT NOT NULL
);
CREATE INDEX idx_entity_type   ON k_entity(type, name_norm);
CREATE INDEX idx_entity_system ON k_entity(system_code);

-- v7 exposed this registry as system(id, name, ord); the physical table carries the
-- k_ name and the compat view (§8) restores the exact v7 name and columns.
CREATE TABLE k_system(
  system_id TEXT PRIMARY KEY,                          -- ('cardio','Cardiovascular',0)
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
  new_id      TEXT NOT NULL REFERENCES k_identity(entity_id),
  reason      TEXT NOT NULL,
  approved_by TEXT,
  approved_at TEXT
) WITHOUT ROWID;

-- External coding systems (ICD, SNOMED, ATC, RxNorm, NCBI taxon…). Seeded empty on purpose:
-- codes are data, added per pack as they are verified — the schema is ready now (rule R5).
CREATE TABLE external_identity(
  entity_id TEXT NOT NULL REFERENCES k_identity(entity_id) ON DELETE CASCADE,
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
  subject_id       TEXT NOT NULL REFERENCES k_identity(entity_id),
  predicate        TEXT NOT NULL,
  object_entity_id TEXT REFERENCES k_identity(entity_id),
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
-- before it is normalised; the builder fills it for every row it seeds.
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
-- Base section text is NOT stored here any more (see section_pack); content_blob keeps
-- only bodies born in overlays/deltas, which are addressed by hash.
CREATE TABLE content_blob(
  blob_hash TEXT PRIMARY KEY,                          -- sha256 of the stored bytes
  encoding  TEXT NOT NULL CHECK(encoding IN ('zlib-utf8','utf8')),
  byte_len  INTEGER NOT NULL,
  body      BLOB NOT NULL
);  -- rowid table on purpose: WITHOUT ROWID spills >1 KB blobs to overflow pages (~35% waste)

-- Corpus dictionary for the packed text (zlib preset dictionary; tools/textpack.py).
CREATE TABLE text_dict(
  dict_id INTEGER PRIMARY KEY,
  purpose TEXT NOT NULL,
  body    BLOB NOT NULL
);

-- One zlib stream per entity: that entity's base section texts joined by U+001E in
-- (perspective, ord) order. k_section.pack_idx is the position inside the stream.
CREATE TABLE section_pack(
  entity_id TEXT PRIMARY KEY REFERENCES k_entity(entity_id) ON DELETE CASCADE,
  dict_id   INTEGER NOT NULL REFERENCES text_dict(dict_id),
  body      BLOB NOT NULL
);  -- rowid table on purpose: WITHOUT ROWID spills >1 KB blobs to overflow pages (~35% waste)

-- Sections: small pointer rows. A base row has pack_idx (text in section_pack); an
-- overlay-born row has blob_hash (text in content_blob). Exactly one of the two is set.
CREATE TABLE k_section(
  entity_id   TEXT NOT NULL REFERENCES k_entity(entity_id) ON DELETE CASCADE,
  perspective TEXT NOT NULL,
  ord         INTEGER NOT NULL,
  heading     TEXT NOT NULL,
  blob_hash   TEXT REFERENCES content_blob(blob_hash),
  source_id   TEXT REFERENCES source(source_id),
  pack_idx    INTEGER,
  PRIMARY KEY(entity_id, perspective, ord),
  CHECK((blob_hash IS NULL) <> (pack_idx IS NULL))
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
);  -- rowid table on purpose: WITHOUT ROWID spills >1 KB blobs to overflow pages (~35% waste)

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
--
-- v10 additive change: node_key. A DETERMINISTIC content-derived key (sha1 of
-- path|timing_sort|title, rule R10) that survives rebuilds, unlike the legacy
-- integer node_id which follows AUTOINCREMENT order. Overlay steps (o_path_node)
-- and cross-layer references address nodes by node_key; the legacy id stays for the
-- frozen surface. Nullable + UNIQUE index: NULL is valid for user-created rows in
-- the device paths.db, which is why a UNIQUE INDEX (not a UNIQUE column) is used —
-- SQLite UNIQUE indexes admit multiple NULLs.
CREATE TABLE care_path(
  path_id      TEXT PRIMARY KEY,                       -- 'cp:<condition>' for pack paths
  owner_kind   TEXT NOT NULL CHECK(owner_kind IN ('pack','user')),
  owner_id     TEXT NOT NULL DEFAULT '',               -- pack_id / device profile id
  condition_id TEXT NOT NULL REFERENCES k_identity(entity_id),
  base_pack_id TEXT REFERENCES content_pack(pack_id),
  generation   INTEGER NOT NULL DEFAULT 1,
  status       TEXT NOT NULL DEFAULT 'active' CHECK(status IN ('active','archived')),
  UNIQUE(owner_kind, owner_id, condition_id)
) WITHOUT ROWID;
CREATE INDEX idx_carepath_condition ON care_path(condition_id, owner_kind);

CREATE TABLE path_node(
  node_id       INTEGER PRIMARY KEY AUTOINCREMENT,
  node_key      TEXT,                                  -- deterministic stable key (v10)
  path_id       TEXT NOT NULL REFERENCES care_path(path_id) ON DELETE CASCADE,
  parent_id     INTEGER REFERENCES path_node(node_id) ON DELETE CASCADE,
  kind          TEXT NOT NULL DEFAULT 'step' CHECK(kind IN ('phase','step','note')),
  title         TEXT NOT NULL,
  detail        TEXT NOT NULL DEFAULT '',
  ref_entity_id TEXT REFERENCES k_identity(entity_id),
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
  attrs         TEXT NOT NULL DEFAULT '{}'
                CHECK(json_valid(attrs)),              -- JSON sidecar for future fields (§16)
  created_at    INTEGER NOT NULL DEFAULT 0,
  updated_at    INTEGER NOT NULL DEFAULT 0
);
CREATE UNIQUE INDEX idx_node_key ON path_node(node_key);
CREATE INDEX idx_node_path   ON path_node(path_id, parent_id, timing_sort);
CREATE INDEX idx_node_parent ON path_node(parent_id);

CREATE TABLE path_node_finding(
  finding_id    INTEGER PRIMARY KEY AUTOINCREMENT,
  node_id       INTEGER NOT NULL REFERENCES path_node(node_id) ON DELETE CASCADE,
  ord           INTEGER NOT NULL DEFAULT 0,
  text          TEXT NOT NULL,
  ref_entity_id TEXT REFERENCES k_identity(entity_id),
  UNIQUE(node_id, ord)
);
CREATE INDEX idx_finding_node ON path_node_finding(node_id);

CREATE TABLE path_node_dose(
  dose_id        INTEGER PRIMARY KEY AUTOINCREMENT,
  node_id        INTEGER NOT NULL REFERENCES path_node(node_id) ON DELETE CASCADE,
  agent_ref      TEXT REFERENCES k_identity(entity_id), -- DRG:/CLS: chip target when resolved
  population     TEXT NOT NULL DEFAULT 'any'
                 CHECK(population IN ('any','adult','child','neonate','pregnancy')),
  route          TEXT,
  dose_text      TEXT NOT NULL,                        -- verbatim; numeric mirrors are advisory
  dose_min       REAL, dose_max REAL, dose_unit TEXT,
  frequency_text TEXT, duration_text TEXT,
  max_single     REAL, max_daily REAL, max_unit TEXT,
  source_tag     TEXT,                                 -- display tag ('BNF 80', 'BNFC 2022-2023')
  ord            INTEGER NOT NULL DEFAULT 0,
  dose_key       TEXT,                                 -- v61 D1: stable key into dose_validation (§18)
  UNIQUE(node_id, ord)
);
CREATE INDEX idx_dose_node  ON path_node_dose(node_id);
CREATE INDEX idx_dose_agent ON path_node_dose(agent_ref);
CREATE UNIQUE INDEX idx_dose_key ON path_node_dose(dose_key);

-- M6.2 pair interning: each distinct (source_id, locator) provenance pair is
-- stored once here; path_node_source rows reference it by integer pair_id.
-- Every node stays traceable to the same source + locator through the join
-- (and the path_source compat view below); no provenance is dropped.
CREATE TABLE source_locator_pair(
  pair_id   INTEGER PRIMARY KEY,
  source_id TEXT NOT NULL REFERENCES source(source_id),
  locator   TEXT
);
-- NULL locator is a distinct pair from '' locator, hence the char(0) sentinel
-- (a locator never contains NUL) instead of a plain UNIQUE(source_id, locator),
-- which SQLite would treat as distinct for every NULL row.
CREATE UNIQUE INDEX idx_source_locator_pair
  ON source_locator_pair(source_id, COALESCE(locator, char(0)));

CREATE TABLE path_node_source(
  node_id   INTEGER NOT NULL REFERENCES path_node(node_id) ON DELETE CASCADE,
  ord       INTEGER NOT NULL DEFAULT 0,
  pair_id   INTEGER NOT NULL REFERENCES source_locator_pair(pair_id),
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

-- ─────────────────────────────── §7 Search (Android FTS5) ──────────────────────
-- FTS5 contentless tables are used with rowid = k_entity.rowid (rule R7).
-- tokenize unicode61 remove_diacritics 1 (v40, addendum 5d): remove_diacritics 2 needs
-- SQLite >= 3.27 and is not safe on older Android. entity_fts: one normalized string
-- of name + aliases per entity. organism_fts: deep text of the organism profile.
-- Overlay-born entities are indexed by the next full pack build (§17 governance G6)
-- — never by device triggers.
-- §4/§5 full-text search — FTS5 (v40). Contentless (content=''): the table stores only the
-- inverted index; rowid is k_entity.rowid (rule R7, updated: docid → rowid). unicode61 folds
-- case and diacritics; the trigram-free prefix indexes keep the "amox*" word-prefix match fast,
-- and bm25() gives a real relevance rank as a tiebreaker inside the app's
-- hand-rolled rankExpression() tiers (addendum 5c: rankExpression() is kept).
DROP TABLE IF EXISTS entity_fts;
CREATE VIRTUAL TABLE entity_fts USING fts5(
  terms,
  content='',
  tokenize = "unicode61 remove_diacritics 1",
  prefix = '2 3'
);

DROP TABLE IF EXISTS organism_fts;
CREATE VIRTUAL TABLE organism_fts USING fts5(
  profile,
  content='',
  tokenize = "unicode61 remove_diacritics 1",
  prefix = '2 3'
);

-- ─────────────────────── §8 Compatibility views (v7 reader surface) ────────────
-- Every view below reproduces a v7 table with the exact v7 name and column names, so the v32
-- app's KnowledgeDb.kt queries run unchanged against v10. These views are FROZEN (rule R8):
-- never rename, reorder, or drop a column; new columns may only be appended after agreement.
CREATE VIEW entity AS
  SELECT k_entity.rowid AS rowid, entity_id AS id, type, canonical_name AS name, subtitle,
         system_code AS system, summary, name_norm, tags, legacy_id, attrs
  FROM k_entity;

-- body is NULL for packed base rows: the reader inflates section_pack[pack_idx] (KnowledgeDb.TextPack).
CREATE VIEW section AS
  SELECT s.entity_id, s.perspective, s.ord, s.heading, b.body, s.pack_idx
  FROM k_section s LEFT JOIN content_blob b ON b.blob_hash = s.blob_hash;

CREATE VIEW alias AS
  SELECT alias_text AS alias, alias_norm, entity_id, kind FROM k_entity_alias;

CREATE VIEW system AS
  SELECT system_id AS id, name, ord FROM k_system;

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
         max_single, max_daily, max_unit, source_tag, ord, dose_key
  FROM path_node_dose;

CREATE VIEW path_source AS
  SELECT ps.node_id AS step_id, so.tag AS source, pr.locator, NULL AS quote, ps.ord
  FROM path_node_source ps
  JOIN source_locator_pair pr ON pr.pair_id = ps.pair_id
  JOIN source so ON so.source_id = pr.source_id;

CREATE VIEW path_attr AS
  SELECT node_id AS step_id, key, value FROM path_node_attr;

CREATE VIEW path_link AS
  SELECT src_node_id AS src_step_id, rel, dst_node_id AS dst_step_id, note
  FROM path_node_link;

CREATE VIEW path_pack AS
  SELECT pack_id AS id, schema_version AS version, content_hash, built_at AS built
  FROM content_pack WHERE status = 'active';

-- ─────────────────────────────── §9 Extension tiers ────────────────────────────
-- Growth WITHOUT touching this file, in escalation order:
--   T1  new/updated registry or content rows   → INSERT into the §1–§6 tables
--       (a new condition, drug, organism, edge, term, source, path step…). This is
--       how packs grow the base; nothing else is needed.
--   T2  correction/retirement of shipped rows → o_* overlay row in a non-base
--       layer (§11). Winner = highest layer priority (R9). Compat views (§8) stay
--       frozen; merged readers use the §12 resolution views.
--   T3  a new FIELD on existing entities       → attrs JSON on k_entity/path_node
--       (or attrs on an o_entity override) + one k_field_registry row (§16).
--   T4  a new ORDERING ("a new entire order")  → k_order_system + k_entity_order
--       rows (§14). Position is data; layers can re-order.
--   T5  a brand-new DOMAIN (e.g. lab tests)    → k_entity_type row (storage=
--       'document') + k_document rows (§13); promote to typed tables when stable.
--   T6  shipping the update                    → new content_pack row + k_change_log
--       delta (§15); recipients apply seq-ordered deltas instead of re-downloading
--       the full database.
-- A change that none of T1–T6 can express is the ONLY case that justifies editing
-- this file — then follow §17 governance G1–G7.

-- ─────────────────────────────── §10 Update channels ───────────────────────────
-- content_pack (§0) is the shipping channel; k_layer is the precedence channel.
-- Every overlay row declares the layer it belongs to; the layer's priority decides
-- who wins (R9). 'base' is the shipped pack itself and is read-only by convention
-- (readonly=1): no o_* row may ever use it — base corrections are new pack rows (T1).
CREATE TABLE k_layer(
  layer_id    TEXT PRIMARY KEY,                        -- 'base','editorial','research','safety',…
  priority    INTEGER NOT NULL UNIQUE,                 -- higher wins (rule R9)
  name        TEXT NOT NULL,
  description TEXT NOT NULL DEFAULT '',
  readonly    INTEGER NOT NULL DEFAULT 0 CHECK(readonly IN (0,1))
) WITHOUT ROWID;

-- ─────────────────────────────── §11 Typed overlay tables ──────────────────────
-- One typed overlay table per overridable content domain. Column semantics are
-- uniform and strict:
--   * NULL in an override column  → "keep the base value" (partial override).
--   * deleted = 1                 → tombstone: the winning layer retires the row.
--   * a row whose key has NO base counterpart → an entity/row BORN in this layer
--     (all payload columns populated; base-column COALESCE falls through).
--   * pack_seq records which pack wrote the row; layer_id + priority decide the
--     winner (R9). PRIMARY KEY includes layer_id, so one row per (key, layer).
-- o_path_node additionally carries `extra` JSON: findings/doses/sources/attr lists
-- for overlay-BORN nodes, promoted to typed base child rows by the next full pack
-- (schema-on-read until then — see §17 G5).
CREATE TABLE o_entity(
  entity_id      TEXT NOT NULL REFERENCES k_identity(entity_id),
  layer_id       TEXT NOT NULL REFERENCES k_layer(layer_id),
  pack_seq       INTEGER NOT NULL REFERENCES content_pack(seq),
  canonical_name TEXT,
  subtitle       TEXT,
  summary        TEXT,
  tags           TEXT,
  system_code    TEXT REFERENCES k_system(system_id),
  legacy_id      TEXT,
  attrs          TEXT CHECK(attrs IS NULL OR json_valid(attrs)),
  deleted        INTEGER NOT NULL DEFAULT 0 CHECK(deleted IN (0,1)),
  PRIMARY KEY(entity_id, layer_id)
) WITHOUT ROWID;
CREATE INDEX idx_o_entity_key ON o_entity(entity_id);

CREATE TABLE o_section(
  entity_id   TEXT NOT NULL REFERENCES k_identity(entity_id),
  perspective TEXT NOT NULL,
  ord         INTEGER NOT NULL,
  layer_id    TEXT NOT NULL REFERENCES k_layer(layer_id),
  pack_seq    INTEGER NOT NULL REFERENCES content_pack(seq),
  heading     TEXT,
  blob_hash   TEXT REFERENCES content_blob(blob_hash),
  source_id   TEXT REFERENCES source(source_id),
  deleted     INTEGER NOT NULL DEFAULT 0 CHECK(deleted IN (0,1)),
  PRIMARY KEY(entity_id, perspective, ord, layer_id)
) WITHOUT ROWID;
CREATE INDEX idx_o_section_key ON o_section(entity_id, perspective, ord);

CREATE TABLE o_facet(
  entity_id TEXT NOT NULL REFERENCES k_identity(entity_id),
  kind      TEXT NOT NULL,
  value     TEXT NOT NULL,
  layer_id  TEXT NOT NULL REFERENCES k_layer(layer_id),
  pack_seq  INTEGER NOT NULL REFERENCES content_pack(seq),
  term_id   INTEGER REFERENCES term(term_id),
  deleted   INTEGER NOT NULL DEFAULT 0 CHECK(deleted IN (0,1)),
  PRIMARY KEY(entity_id, kind, value, layer_id)
) WITHOUT ROWID;
CREATE INDEX idx_o_facet_key ON o_facet(entity_id, kind);

CREATE TABLE o_edge(
  src       TEXT NOT NULL REFERENCES k_identity(entity_id),
  rel       TEXT NOT NULL REFERENCES rel_inverse(rel),
  dst       TEXT NOT NULL REFERENCES k_identity(entity_id),
  layer_id  TEXT NOT NULL REFERENCES k_layer(layer_id),
  pack_seq  INTEGER NOT NULL REFERENCES content_pack(seq),
  how       TEXT CHECK(how IS NULL OR how IN ('structured','indication','mention','manual')),
  note      TEXT,
  deleted   INTEGER NOT NULL DEFAULT 0 CHECK(deleted IN (0,1)),
  PRIMARY KEY(src, rel, dst, layer_id)
) WITHOUT ROWID;
CREATE INDEX idx_o_edge_key ON o_edge(src, rel, dst);

CREATE TABLE o_path_node(
  node_key      TEXT NOT NULL,                         -- base node_key, or a layer-born key
  layer_id      TEXT NOT NULL REFERENCES k_layer(layer_id),
  pack_seq      INTEGER NOT NULL REFERENCES content_pack(seq),
  path_id       TEXT NOT NULL REFERENCES care_path(path_id),
  parent_key    TEXT,                                  -- NULL = inherit base parent
  kind          TEXT CHECK(kind IS NULL OR kind IN ('phase','step','note')),
  title         TEXT,
  detail        TEXT,
  ref_entity_id TEXT REFERENCES k_identity(entity_id),
  ref_relation  TEXT,
  timing_label  TEXT,
  timing_sort   REAL,
  line          TEXT,
  review_status TEXT CHECK(review_status IS NULL OR review_status IN ('draft','confirmed','hidden')),
  domain        TEXT,
  category      TEXT,
  population    TEXT CHECK(population IS NULL OR population IN
                ('any','adult','child','neonate','pregnancy')),
  onset_min     REAL, onset_max REAL, time_unit TEXT,
  severity      TEXT CHECK(severity IS NULL OR severity IN ('','mild','severe','life_threatening')),
  attrs         TEXT CHECK(attrs IS NULL OR json_valid(attrs)),
  extra         TEXT CHECK(extra IS NULL OR json_valid(extra)), -- findings/doses/sources lists
  deleted       INTEGER NOT NULL DEFAULT 0 CHECK(deleted IN (0,1)),
  PRIMARY KEY(node_key, layer_id)
) WITHOUT ROWID;
CREATE INDEX idx_o_pathnode_path ON o_path_node(path_id, node_key);

CREATE TABLE o_organism_doc(
  entity_id TEXT NOT NULL REFERENCES k_identity(entity_id),
  layer_id  TEXT NOT NULL REFERENCES k_layer(layer_id),
  pack_seq  INTEGER NOT NULL REFERENCES content_pack(seq),
  doc       BLOB,                                      -- replacement profile (zlib JSON)
  deleted   INTEGER NOT NULL DEFAULT 0 CHECK(deleted IN (0,1)),
  PRIMARY KEY(entity_id, layer_id)
) WITHOUT ROWID;

-- ─────────────────────────────── §12 Resolution views ──────────────────────────
-- The merged "current truth" surface for NEW readers: base rows with the winning
-- overlay row COALESCEd per column, overlay-born rows appended, retired rows hidden.
-- Rule R9 implemented with portable SQL (no window functions — Android-safe):
-- the winner is the overlay row for which no other row on the same key has a
-- strictly higher (priority, pack_seq). Compat views (§8) are deliberately NOT
-- built on these — the frozen surface must never depend on overlay machinery.
CREATE VIEW v_entity_resolved AS
WITH winner AS (
  SELECT o.* FROM o_entity o JOIN k_layer l ON l.layer_id = o.layer_id
  WHERE NOT EXISTS (
    SELECT 1 FROM o_entity o2 JOIN k_layer l2 ON l2.layer_id = o2.layer_id
    WHERE o2.entity_id = o.entity_id
      AND (l2.priority > l.priority
           OR (l2.priority = l.priority AND o2.pack_seq > o.pack_seq)))
)
SELECT e.entity_id, e.type,
       COALESCE(w.canonical_name, e.canonical_name) AS canonical_name,
       COALESCE(w.subtitle, e.subtitle)             AS subtitle,
       COALESCE(w.summary, e.summary)               AS summary,
       COALESCE(w.tags, e.tags)                     AS tags,
       COALESCE(w.system_code, e.system_code)       AS system_code,
       COALESCE(w.legacy_id, e.legacy_id)           AS legacy_id,
       COALESCE(w.attrs, e.attrs)                   AS attrs
FROM k_entity e LEFT JOIN winner w ON w.entity_id = e.entity_id
WHERE w.entity_id IS NULL OR w.deleted = 0
UNION ALL
SELECT w.entity_id, i.type_id, w.canonical_name, w.subtitle, w.summary, w.tags,
       w.system_code, w.legacy_id, w.attrs
FROM winner w JOIN k_identity i ON i.entity_id = w.entity_id
WHERE w.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM k_entity b WHERE b.entity_id = w.entity_id);

CREATE VIEW v_section_resolved AS
WITH winner AS (
  SELECT o.* FROM o_section o JOIN k_layer l ON l.layer_id = o.layer_id
  WHERE NOT EXISTS (
    SELECT 1 FROM o_section o2 JOIN k_layer l2 ON l2.layer_id = o2.layer_id
    WHERE o2.entity_id = o.entity_id AND o2.perspective = o.perspective AND o2.ord = o.ord
      AND (l2.priority > l.priority
           OR (l2.priority = l.priority AND o2.pack_seq > o.pack_seq)))
)
SELECT s.entity_id, s.perspective, s.ord,
       COALESCE(w.heading, s.heading)     AS heading,
       COALESCE(w.blob_hash, s.blob_hash) AS blob_hash,
       COALESCE(w.source_id, s.source_id) AS source_id,
       CASE WHEN w.blob_hash IS NULL THEN s.pack_idx END AS pack_idx
FROM k_section s LEFT JOIN winner w
  ON w.entity_id = s.entity_id AND w.perspective = s.perspective AND w.ord = s.ord
WHERE w.entity_id IS NULL OR w.deleted = 0
UNION ALL
SELECT w.entity_id, w.perspective, w.ord, w.heading, w.blob_hash, w.source_id, NULL
FROM winner w
WHERE w.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM k_section b
                  WHERE b.entity_id = w.entity_id AND b.perspective = w.perspective
                    AND b.ord = w.ord);

CREATE VIEW v_facet_resolved AS
WITH winner AS (
  SELECT o.* FROM o_facet o JOIN k_layer l ON l.layer_id = o.layer_id
  WHERE NOT EXISTS (
    SELECT 1 FROM o_facet o2 JOIN k_layer l2 ON l2.layer_id = o2.layer_id
    WHERE o2.entity_id = o.entity_id AND o2.kind = o.kind AND o2.value = o.value
      AND (l2.priority > l.priority
           OR (l2.priority = l.priority AND o2.pack_seq > o.pack_seq)))
)
SELECT f.entity_id, f.kind, f.value, COALESCE(w.term_id, f.term_id) AS term_id
FROM k_entity_facet f LEFT JOIN winner w
  ON w.entity_id = f.entity_id AND w.kind = f.kind AND w.value = f.value
WHERE w.entity_id IS NULL OR w.deleted = 0
UNION ALL
SELECT w.entity_id, w.kind, w.value, w.term_id
FROM winner w
WHERE w.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM k_entity_facet b
                  WHERE b.entity_id = w.entity_id AND b.kind = w.kind AND b.value = w.value);

CREATE VIEW v_edge_resolved AS
WITH winner AS (
  SELECT o.* FROM o_edge o JOIN k_layer l ON l.layer_id = o.layer_id
  WHERE NOT EXISTS (
    SELECT 1 FROM o_edge o2 JOIN k_layer l2 ON l2.layer_id = o2.layer_id
    WHERE o2.src = o.src AND o2.rel = o.rel AND o2.dst = o.dst
      AND (l2.priority > l.priority
           OR (l2.priority = l.priority AND o2.pack_seq > o.pack_seq)))
)
SELECT e.src, e.rel, e.dst,
       COALESCE(w.how, e.how)  AS how,
       COALESCE(w.note, e.note) AS note
FROM k_edge e LEFT JOIN winner w
  ON w.src = e.src AND w.rel = e.rel AND w.dst = e.dst
WHERE w.src IS NULL OR w.deleted = 0
UNION ALL
SELECT w.src, w.rel, w.dst, w.how, w.note
FROM winner w
WHERE w.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM k_edge b
                  WHERE b.src = w.src AND b.rel = w.rel AND b.dst = w.dst);

CREATE VIEW v_path_node_resolved AS
WITH winner AS (
  SELECT o.* FROM o_path_node o JOIN k_layer l ON l.layer_id = o.layer_id
  WHERE NOT EXISTS (
    SELECT 1 FROM o_path_node o2 JOIN k_layer l2 ON l2.layer_id = o2.layer_id
    WHERE o2.node_key = o.node_key
      AND (l2.priority > l.priority
           OR (l2.priority = l.priority AND o2.pack_seq > o.pack_seq)))
),
base_with_key AS (
  SELECT b.node_key, b.node_id, b.path_id, b.node_id AS legacy_node_id,
         pk.node_key AS parent_key,
         b.kind, b.title, b.detail, b.ref_entity_id, b.ref_relation,
         b.timing_label, b.timing_sort, b.line, b.review_status,
         b.domain, b.category, b.population, b.onset_min, b.onset_max,
         b.time_unit, b.severity, b.attrs
  FROM path_node b LEFT JOIN path_node pk ON pk.node_id = b.parent_id
)
SELECT b.node_key, b.path_id,
       COALESCE(w.parent_key, b.parent_key)  AS parent_key,
       b.legacy_node_id,                     -- NULL for layer-born nodes
       COALESCE(w.kind, b.kind)              AS kind,
       COALESCE(w.title, b.title)            AS title,
       COALESCE(w.detail, b.detail)          AS detail,
       COALESCE(w.ref_entity_id, b.ref_entity_id) AS ref_entity_id,
       COALESCE(w.ref_relation, b.ref_relation)   AS ref_relation,
       COALESCE(w.timing_label, b.timing_label)   AS timing_label,
       COALESCE(w.timing_sort, b.timing_sort)     AS timing_sort,
       COALESCE(w.line, b.line)              AS line,
       COALESCE(w.review_status, b.review_status) AS review_status,
       COALESCE(w.domain, b.domain)          AS domain,
       COALESCE(w.category, b.category)      AS category,
       COALESCE(w.population, b.population)  AS population,
       COALESCE(w.onset_min, b.onset_min)    AS onset_min,
       COALESCE(w.onset_max, b.onset_max)    AS onset_max,
       COALESCE(w.time_unit, b.time_unit)    AS time_unit,
       COALESCE(w.severity, b.severity)      AS severity,
       COALESCE(w.attrs, b.attrs)            AS attrs
FROM base_with_key b LEFT JOIN winner w ON w.node_key = b.node_key
WHERE w.node_key IS NULL OR w.deleted = 0
UNION ALL
SELECT w.node_key, w.path_id, w.parent_key, NULL, w.kind, w.title, w.detail,
       w.ref_entity_id, w.ref_relation, w.timing_label, w.timing_sort, w.line,
       w.review_status, w.domain, w.category, w.population, w.onset_min,
       w.onset_max, w.time_unit, w.severity, w.attrs
FROM winner w
WHERE w.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM path_node b WHERE b.node_key = w.node_key);

CREATE VIEW v_organism_doc_resolved AS
WITH winner AS (
  SELECT o.* FROM o_organism_doc o JOIN k_layer l ON l.layer_id = o.layer_id
  WHERE NOT EXISTS (
    SELECT 1 FROM o_organism_doc o2 JOIN k_layer l2 ON l2.layer_id = o2.layer_id
    WHERE o2.entity_id = o.entity_id
      AND (l2.priority > l.priority
           OR (l2.priority = l.priority AND o2.pack_seq > o.pack_seq)))
)
SELECT d.entity_id, COALESCE(w.doc, d.doc) AS doc
FROM organism_doc d LEFT JOIN winner w ON w.entity_id = d.entity_id
WHERE w.entity_id IS NULL OR w.deleted = 0
UNION ALL
SELECT w.entity_id, w.doc FROM winner w
WHERE w.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM organism_doc b WHERE b.entity_id = w.entity_id);

-- ─────────────────────────────── §13 New domains (documents) ───────────────────
-- Tier-5 landing pad: a brand-new domain starts as typed registry row + JSON
-- documents, with NO new tables and NO migration. When the domain stabilises it is
-- promoted to typed §1–§6 tables by a pack build; k_document rows migrate with it.
CREATE TABLE k_document(
  entity_type TEXT NOT NULL REFERENCES k_entity_type(type_id),
  doc_id      TEXT NOT NULL,                           -- stable id inside the domain
  layer_id    TEXT NOT NULL REFERENCES k_layer(layer_id),
  pack_seq    INTEGER NOT NULL REFERENCES content_pack(seq),
  payload     TEXT NOT NULL CHECK(json_valid(payload)),
  deleted     INTEGER NOT NULL DEFAULT 0 CHECK(deleted IN (0,1)),
  PRIMARY KEY(entity_type, doc_id, layer_id)
) WITHOUT ROWID;
CREATE INDEX idx_document_key ON k_document(entity_type, doc_id);

CREATE VIEW v_document_resolved AS
WITH winner AS (
  SELECT o.* FROM k_document o JOIN k_layer l ON l.layer_id = o.layer_id
  WHERE NOT EXISTS (
    SELECT 1 FROM k_document o2 JOIN k_layer l2 ON l2.layer_id = o2.layer_id
    WHERE o2.entity_type = o.entity_type AND o2.doc_id = o.doc_id
      AND (l2.priority > l.priority
           OR (l2.priority = l.priority AND o2.pack_seq > o.pack_seq)))
)
SELECT w.entity_type, w.doc_id, w.payload
FROM winner w
WHERE w.deleted = 0;

-- ─────────────────────────────── §14 Orders as data ────────────────────────────
-- "A new entire order" is DATA, never DDL: define an order system, then insert its
-- items. item_id is a qualified key: 'entity:CON:malaria', 'node:pn:<key>',
-- 'doc:LAB:<id>'. Layers can re-order or retire items; v_entity_order_resolved
-- serves the merged ordering. The app's built-in orders stay exactly where they
-- are; this table hosts NEW orderings (triage order, IV-hierarchy, …).
CREATE TABLE k_order_system(
  order_id    TEXT PRIMARY KEY,                        -- 'triage-order', 'iv-hierarchy', …
  name        TEXT NOT NULL,
  scope       TEXT NOT NULL DEFAULT 'entity'
              CHECK(scope IN ('entity','path_node','document','facet')),
  description TEXT NOT NULL DEFAULT ''
) WITHOUT ROWID;

CREATE TABLE k_entity_order(
  order_id  TEXT NOT NULL REFERENCES k_order_system(order_id) ON DELETE CASCADE,
  item_id   TEXT NOT NULL,
  layer_id  TEXT NOT NULL REFERENCES k_layer(layer_id),
  pack_seq  INTEGER NOT NULL REFERENCES content_pack(seq),
  position  INTEGER NOT NULL,
  deleted   INTEGER NOT NULL DEFAULT 0 CHECK(deleted IN (0,1)),
  PRIMARY KEY(order_id, item_id, layer_id)
) WITHOUT ROWID;
CREATE INDEX idx_entity_order_pos ON k_entity_order(order_id, position);

CREATE VIEW v_entity_order_resolved AS
WITH winner AS (
  SELECT o.* FROM k_entity_order o JOIN k_layer l ON l.layer_id = o.layer_id
  WHERE NOT EXISTS (
    SELECT 1 FROM k_entity_order o2 JOIN k_layer l2 ON l2.layer_id = o2.layer_id
    WHERE o2.order_id = o.order_id AND o2.item_id = o.item_id
      AND (l2.priority > l.priority
           OR (l2.priority = l.priority AND o2.pack_seq > o.pack_seq)))
)
SELECT order_id, item_id, position
FROM winner
WHERE deleted = 0
ORDER BY order_id, position;

-- ─────────────────────────────── §15 Continuous updates ────────────────────────
-- Append-only delta ledger. A FULL pack ships the database and leaves this table
-- empty (recipients start from the full copy). A DELTA pack records every changed
-- row here: recipients pull WHERE seq > :last_seen and apply in seq order —
-- kilobytes instead of a 29.7 MB re-download. row_key is the PK of the changed row
-- ('|'-joined for composite keys); content_hash lets a recipient verify. op:
-- upsert = insert or replace the row; delete = remove it (tombstones for o_* rows
-- are ordinary upserts with deleted=1; base deletions are true deletes).
CREATE TABLE k_change_log(
  seq          INTEGER PRIMARY KEY AUTOINCREMENT,
  pack_seq     INTEGER NOT NULL,
  table_name   TEXT NOT NULL,
  row_key      TEXT NOT NULL,
  op           TEXT NOT NULL CHECK(op IN ('upsert','delete')),
  content_hash TEXT NOT NULL DEFAULT ''
);
CREATE INDEX idx_change_pack ON k_change_log(pack_seq);
CREATE INDEX idx_change_table ON k_change_log(table_name, row_key);

-- ─────────────────────────────── §16 Field registry ────────────────────────────
-- Self-documenting extensibility: every attrs JSON field and every path_node_attr
-- KEY that any consumer may rely on is registered here (table_name, field). New
-- fields register themselves at write time; readers discover fields instead of
-- guessing. Reserved: 'summary' on path_node_attr (UI contract, v32 app reads it).
CREATE TABLE k_field_registry(
  table_name     TEXT NOT NULL,                        -- 'k_entity','path_node','k_document:LAB',…
  field          TEXT NOT NULL,                        -- 'attrs.acuity','summary','onset_hours',…
  vtype          TEXT NOT NULL CHECK(vtype IN ('text','integer','real','boolean','json','date')),
  description    TEXT NOT NULL DEFAULT '',
  first_pack_seq INTEGER NOT NULL DEFAULT 0,
  PRIMARY KEY(table_name, field)
) WITHOUT ROWID;

-- ─────────────────────────────── §17 Governance ────────────────────────────────
-- G1  This file is the ONLY DDL in the repository. Schema changes are edits here,
--     recorded as a numbered schema_migration row ('0002-…') with the checksum of
--     the applied block, and a schema_version bump in meta — never a side patch
--     file, never a second hand-typed copy in Kotlin or Python.
-- G2  The §8 compat surface is frozen (rule R8). New readers use §12–§14 surfaces.
-- G3  Layer priorities are unique and permanent; retiring a layer is forbidden —
--     tombstone its rows instead (R9).
-- G4  Registry tables grow by INSERT only; never UPDATE/DELETE shipped registry
--     rows (k_identity ids live forever; retire entities via o_entity tombstones).
-- G5  Overlay-born children live in o_path_node.extra JSON until the next full
--     pack promotes them to typed child rows; promotion is a build step, not DDL.
-- G6  FTS shadows index BASE rows only, rebuilt per full pack; delta recipients
--     rebuild FTS for affected entities locally (entity_fts is contentless and
--     cheap to refill per entity).
-- G7  Determinism (R10): no wall-clock, line numbers or iteration order in ids or
--     hashes; built_at lives only in volatile fields excluded from content_hash.
--     Two builds of the same content MUST produce the same build_id, change_log
--     and a byte-stable logical dump — the builder asserts this.

-- ─────────────────────── §18 Clinical validation gate (v61 D1) ────────────────
-- Sidecar review status (design 2026-12-21, D1 approved; Q0 conditions integrated).
-- Default is unverified: the builder backfills every condition/drug at
-- needs_review and every dose at unverified, with zero promotions. Scripts may
-- only demote or flag; only a named human reviewer (never an agent, never the
-- author) may set verified / verified_structured, with full provenance below.
-- Q0-1: guideline_published_at is explicit and required for verified rows.
-- Q0-2: condition verification is separate per population_scope
--       (adult / paediatric / neonate / pregnancy); verifying one scope or the
--       adult twin never verifies another. Drugs carry one 'any' row.
-- Q0-3: renal/hepatic adjustment, formulation, concentration, infusion and
--       indication-specific dosing are checklist fields; a verified row may
--       not leave any of them 'not_checked' (use 'not_applicable' explicitly).
CREATE TABLE clinical_review(
  entity_id        TEXT NOT NULL REFERENCES k_identity(entity_id),
  scope            TEXT NOT NULL CHECK(scope IN ('condition','drug')),
  population_scope TEXT NOT NULL DEFAULT 'any'
                   CHECK(population_scope IN ('any','adult','paediatric','neonate','pregnancy')),
  status           TEXT NOT NULL DEFAULT 'needs_review'
                   CHECK(status IN ('draft','needs_review','in_review',
                                    'verified','disputed','retired')),
  author           TEXT,
  source_id        TEXT REFERENCES source(source_id),
  guideline        TEXT,
  guideline_version TEXT,
  guideline_published_at TEXT,              -- ISO date the guideline was published (Q0-1)
  locator          TEXT,
  reviewer         TEXT,                    -- named human; never an agent/bot name
  reviewed_at      TEXT,
  next_review_due  TEXT,
  content_hash     TEXT NOT NULL DEFAULT '',-- hash of current entity content (demotion check)
  reviewed_hash    TEXT,                    -- content hash the reviewer actually saw
  renal_adjustment_check   TEXT NOT NULL DEFAULT 'not_checked'
                   CHECK(renal_adjustment_check IN ('not_checked','checked','not_applicable')),
  hepatic_adjustment_check TEXT NOT NULL DEFAULT 'not_checked'
                   CHECK(hepatic_adjustment_check IN ('not_checked','checked','not_applicable')),
  formulation_check        TEXT NOT NULL DEFAULT 'not_checked'
                   CHECK(formulation_check IN ('not_checked','checked','not_applicable')),
  concentration_check      TEXT NOT NULL DEFAULT 'not_checked'
                   CHECK(concentration_check IN ('not_checked','checked','not_applicable')),
  infusion_check           TEXT NOT NULL DEFAULT 'not_checked'
                   CHECK(infusion_check IN ('not_checked','checked','not_applicable')),
  indication_check         TEXT NOT NULL DEFAULT 'not_checked'
                   CHECK(indication_check IN ('not_checked','checked','not_applicable')),
  notes            TEXT NOT NULL DEFAULT '',
  PRIMARY KEY(entity_id, population_scope),
  CHECK(scope = 'drug' OR population_scope != 'any'),
  CHECK(status != 'verified' OR (
        source_id IS NOT NULL AND guideline IS NOT NULL
        AND guideline_version IS NOT NULL AND guideline_published_at IS NOT NULL
        AND locator IS NOT NULL AND author IS NOT NULL AND reviewer IS NOT NULL
        AND reviewer != author AND reviewed_at IS NOT NULL
        AND reviewed_hash IS NOT NULL AND reviewed_hash = content_hash
        AND renal_adjustment_check != 'not_checked'
        AND hepatic_adjustment_check != 'not_checked'
        AND formulation_check != 'not_checked'
        AND concentration_check != 'not_checked'
        AND infusion_check != 'not_checked'
        AND indication_check != 'not_checked'
        AND lower(reviewer) NOT IN ('soi fon','yamamoto','aizen','gin','byakuya','unohana')
        AND lower(reviewer) NOT LIKE '%bot%'))
) WITHOUT ROWID;
CREATE INDEX idx_clinical_review_status ON clinical_review(status, scope, population_scope);

-- Append-only transition history. The initial backfill (creation at
-- needs_review/unverified) is recorded once in schema_migration
-- '0002-clinical-validation-gate' plus the build report, not as 66k events;
-- every transition after creation writes one row here. No UPDATE/DELETE.
CREATE TABLE clinical_review_event(
  event_id         TEXT PRIMARY KEY,
  entity_id        TEXT NOT NULL REFERENCES k_identity(entity_id),
  population_scope TEXT NOT NULL DEFAULT 'any'
                   CHECK(population_scope IN ('any','adult','paediatric','neonate','pregnancy')),
  dose_key         TEXT,
  from_status      TEXT,
  to_status        TEXT NOT NULL,
  actor            TEXT NOT NULL,
  actor_role       TEXT NOT NULL CHECK(actor_role IN ('human_reviewer','author','qa','script_demote','script_flag')),
  reason           TEXT NOT NULL,
  at               TEXT NOT NULL,
  source_id        TEXT REFERENCES source(source_id),
  CHECK(actor_role != 'script_demote' OR to_status IN ('needs_review','unverified','incomplete','disputed')),
  CHECK(actor_role != 'script_flag' OR to_status IN ('needs_review','unverified','incomplete','disputed')),
  CHECK(to_status NOT IN ('verified','verified_structured') OR actor_role = 'human_reviewer')
) WITHOUT ROWID;
CREATE INDEX idx_clinical_event_entity ON clinical_review_event(entity_id, population_scope);

-- One row per dose record. dose_key is deterministic (node_key + ord + content
-- hash, tools/clinical_gate.py): the design's entity+population+route+text hash
-- collides on 1,194 existing rows, so node identity is part of the key.
-- Only verified_structured may ever be calculated (Phase 2a already refuses
-- needs-review text; category enforcement in the calculator is the next step).
CREATE TABLE dose_validation(
  dose_key         TEXT PRIMARY KEY,
  agent_ref        TEXT REFERENCES k_identity(entity_id),
  condition_id     TEXT REFERENCES k_identity(entity_id),
  category         TEXT NOT NULL DEFAULT 'unverified'
                   CHECK(category IN ('verified_structured','parsed',
                                      'reference_only','unverified','incomplete')),
  amount_low REAL, amount_high REAL, unit TEXT,
  per_kg INTEGER CHECK(per_kg IN (0,1)), per_m2 INTEGER CHECK(per_m2 IN (0,1)),
  route TEXT, frequency_text TEXT, duration_text TEXT,
  max_single REAL, max_daily REAL, max_unit TEXT,
  population TEXT NOT NULL DEFAULT 'any'
             CHECK(population IN ('any','adult','child','neonate','pregnancy')),
  author           TEXT,
  source_id TEXT REFERENCES source(source_id),
  source_tag TEXT,
  guideline TEXT, guideline_version TEXT, guideline_published_at TEXT, locator TEXT,
  reviewer TEXT, reviewed_at TEXT, next_review_due TEXT,
  content_hash TEXT NOT NULL DEFAULT '',
  reviewed_hash TEXT,
  renal_adjustment_check   TEXT NOT NULL DEFAULT 'not_checked'
                   CHECK(renal_adjustment_check IN ('not_checked','checked','not_applicable')),
  hepatic_adjustment_check TEXT NOT NULL DEFAULT 'not_checked'
                   CHECK(hepatic_adjustment_check IN ('not_checked','checked','not_applicable')),
  formulation_check        TEXT NOT NULL DEFAULT 'not_checked'
                   CHECK(formulation_check IN ('not_checked','checked','not_applicable')),
  concentration_check      TEXT NOT NULL DEFAULT 'not_checked'
                   CHECK(concentration_check IN ('not_checked','checked','not_applicable')),
  infusion_check           TEXT NOT NULL DEFAULT 'not_checked'
                   CHECK(infusion_check IN ('not_checked','checked','not_applicable')),
  indication_check         TEXT NOT NULL DEFAULT 'not_checked'
                   CHECK(indication_check IN ('not_checked','checked','not_applicable')),
  CHECK(category != 'verified_structured' OR (
        amount_low IS NOT NULL AND unit IS NOT NULL AND route IS NOT NULL
        AND source_id IS NOT NULL AND guideline IS NOT NULL
        AND guideline_version IS NOT NULL AND guideline_published_at IS NOT NULL
        AND locator IS NOT NULL AND author IS NOT NULL AND reviewer IS NOT NULL
        AND reviewer != author AND reviewed_at IS NOT NULL
        AND reviewed_hash IS NOT NULL AND reviewed_hash = content_hash
        AND renal_adjustment_check != 'not_checked'
        AND hepatic_adjustment_check != 'not_checked'
        AND formulation_check != 'not_checked'
        AND concentration_check != 'not_checked'
        AND infusion_check != 'not_checked'
        AND indication_check != 'not_checked'
        AND lower(reviewer) NOT IN ('soi fon','yamamoto','aizen','gin','byakuya','unohana')
        AND lower(reviewer) NOT LIKE '%bot%'))
) WITHOUT ROWID;
CREATE INDEX idx_dose_validation_category ON dose_validation(category, population);
CREATE INDEX idx_dose_validation_condition ON dose_validation(condition_id, category);
