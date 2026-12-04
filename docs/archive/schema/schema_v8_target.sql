-- Omni Path schema v8 target (migration design, not destructive in-place SQL).
-- Build this beside the v7 asset, validate it, then dual-read through compatibility views.
PRAGMA foreign_keys = ON;

CREATE TABLE content_pack (
  pack_id TEXT PRIMARY KEY,
  schema_version INTEGER NOT NULL,
  content_hash TEXT NOT NULL UNIQUE,
  built_at TEXT NOT NULL,
  status TEXT NOT NULL CHECK (status IN ('staging','active','retired'))
) WITHOUT ROWID;

CREATE TABLE entity (
  entity_id TEXT PRIMARY KEY,
  entity_type TEXT NOT NULL CHECK (entity_type IN ('ORG','CON','DRG','CLS')),
  canonical_name TEXT NOT NULL,
  name_norm TEXT NOT NULL,
  legacy_id TEXT,
  current_pack_id TEXT NOT NULL REFERENCES content_pack(pack_id)
);
CREATE INDEX entity_by_type_name ON entity(entity_type, name_norm, entity_id);

CREATE TABLE entity_alias (
  entity_id TEXT NOT NULL REFERENCES entity(entity_id) ON DELETE CASCADE,
  alias_norm TEXT NOT NULL,
  alias_text TEXT NOT NULL,
  kind TEXT NOT NULL,
  PRIMARY KEY (entity_id, alias_norm, kind)
) WITHOUT ROWID;
CREATE INDEX alias_by_norm ON entity_alias(alias_norm, entity_id);

CREATE TABLE external_identity (
  entity_id TEXT NOT NULL REFERENCES entity(entity_id) ON DELETE CASCADE,
  scheme TEXT NOT NULL,
  code TEXT NOT NULL,
  PRIMARY KEY (scheme, code)
) WITHOUT ROWID;

CREATE TABLE entity_redirect (
  old_id TEXT PRIMARY KEY,
  new_id TEXT NOT NULL REFERENCES entity(entity_id),
  reason TEXT NOT NULL,
  approved_by TEXT,
  approved_at TEXT
) WITHOUT ROWID;

CREATE TABLE source (
  source_id TEXT PRIMARY KEY,
  publisher TEXT NOT NULL,
  title TEXT NOT NULL,
  edition TEXT,
  retrieved_at TEXT,
  licence TEXT,
  content_hash TEXT NOT NULL
) WITHOUT ROWID;

CREATE TABLE assertion (
  assertion_id TEXT PRIMARY KEY,
  subject_id TEXT NOT NULL REFERENCES entity(entity_id),
  predicate TEXT NOT NULL,
  object_entity_id TEXT REFERENCES entity(entity_id),
  object_text TEXT,
  population TEXT NOT NULL DEFAULT 'any',
  review_status TEXT NOT NULL CHECK (review_status IN ('auto','unreviewed','reviewed','disputed')),
  source_id TEXT NOT NULL REFERENCES source(source_id),
  locator TEXT,
  raw_text TEXT NOT NULL,
  CHECK (object_entity_id IS NOT NULL OR object_text IS NOT NULL)
) WITHOUT ROWID;
CREATE INDEX assertion_subject ON assertion(subject_id, predicate, review_status);

CREATE TABLE term (
  term_id TEXT PRIMARY KEY,
  kind TEXT NOT NULL,
  label TEXT NOT NULL,
  parent_id TEXT REFERENCES term(term_id),
  UNIQUE (kind, label)
) WITHOUT ROWID;
CREATE TABLE term_alias (
  term_id TEXT NOT NULL REFERENCES term(term_id) ON DELETE CASCADE,
  alias_norm TEXT NOT NULL,
  PRIMARY KEY (term_id, alias_norm)
) WITHOUT ROWID;

CREATE TABLE condition_feature (
  condition_id TEXT NOT NULL REFERENCES entity(entity_id) ON DELETE CASCADE,
  term_id TEXT NOT NULL REFERENCES term(term_id),
  population TEXT NOT NULL,
  weight TEXT NOT NULL CHECK (weight IN ('cardinal','common','occasional','red_flag')),
  assertion_id TEXT NOT NULL REFERENCES assertion(assertion_id),
  PRIMARY KEY (condition_id, term_id, population)
) WITHOUT ROWID;
CREATE INDEX condition_feature_by_term ON condition_feature(term_id, condition_id);

CREATE TABLE therapy (
  therapy_id TEXT PRIMARY KEY,
  condition_id TEXT NOT NULL REFERENCES entity(entity_id),
  agent_id TEXT NOT NULL REFERENCES entity(entity_id),
  line TEXT NOT NULL CHECK (line IN ('first','second','adjunct','alternative','unspecified')),
  population TEXT NOT NULL,
  assertion_id TEXT NOT NULL REFERENCES assertion(assertion_id),
  UNIQUE (condition_id, agent_id, line, population, assertion_id)
) WITHOUT ROWID;
CREATE INDEX therapy_by_agent ON therapy(agent_id, condition_id);

CREATE TABLE dose (
  dose_id TEXT PRIMARY KEY,
  drug_id TEXT NOT NULL REFERENCES entity(entity_id),
  condition_id TEXT REFERENCES entity(entity_id),
  formulation TEXT,
  route TEXT,
  population TEXT NOT NULL,
  age_min_months INTEGER,
  age_max_months INTEGER,
  dose_min REAL,
  dose_max REAL,
  dose_unit TEXT,
  frequency_text TEXT,
  max_single REAL,
  max_daily REAL,
  max_unit TEXT,
  duration_text TEXT,
  raw_text TEXT NOT NULL,
  assertion_id TEXT NOT NULL REFERENCES assertion(assertion_id),
  CHECK (age_min_months IS NULL OR age_max_months IS NULL OR age_min_months <= age_max_months),
  CHECK (dose_min IS NULL OR dose_max IS NULL OR dose_min <= dose_max)
) WITHOUT ROWID;
CREATE INDEX dose_by_drug_population ON dose(drug_id, population);

CREATE TABLE interaction (
  interaction_id TEXT PRIMARY KEY,
  drug_a TEXT NOT NULL REFERENCES entity(entity_id),
  drug_b TEXT NOT NULL REFERENCES entity(entity_id),
  severity TEXT CHECK (severity IN ('severe','moderate','mild','unspecified')),
  effect TEXT,
  management TEXT,
  assertion_id TEXT NOT NULL REFERENCES assertion(assertion_id),
  CHECK (drug_a < drug_b),
  UNIQUE (drug_a, drug_b, assertion_id)
) WITHOUT ROWID;

CREATE TABLE content_blob (
  blob_hash TEXT PRIMARY KEY,
  encoding TEXT NOT NULL CHECK (encoding IN ('zlib-utf8','utf8')),
  body BLOB NOT NULL
) WITHOUT ROWID;

CREATE TABLE section (
  section_id TEXT PRIMARY KEY,
  entity_id TEXT NOT NULL REFERENCES entity(entity_id) ON DELETE CASCADE,
  perspective TEXT NOT NULL,
  ord INTEGER NOT NULL,
  heading TEXT NOT NULL,
  blob_hash TEXT NOT NULL REFERENCES content_blob(blob_hash),
  source_id TEXT REFERENCES source(source_id),
  UNIQUE (entity_id, perspective, ord)
) WITHOUT ROWID;

-- Generated and user paths are separate owners. A user path survives pack replacement.
CREATE TABLE care_path (
  path_id TEXT PRIMARY KEY,
  owner_kind TEXT NOT NULL CHECK (owner_kind IN ('pack','user')),
  owner_id TEXT NOT NULL,
  condition_id TEXT NOT NULL REFERENCES entity(entity_id),
  base_pack_id TEXT REFERENCES content_pack(pack_id),
  generation INTEGER NOT NULL DEFAULT 1,
  UNIQUE (owner_kind, owner_id, condition_id)
) WITHOUT ROWID;

CREATE TABLE path_node (
  node_id TEXT PRIMARY KEY,
  path_id TEXT NOT NULL REFERENCES care_path(path_id) ON DELETE CASCADE,
  parent_id TEXT REFERENCES path_node(node_id) ON DELETE CASCADE,
  kind TEXT NOT NULL CHECK (kind IN ('phase','step','note')),
  sort_key REAL NOT NULL,
  title TEXT NOT NULL,
  detail TEXT NOT NULL DEFAULT '',
  ref_entity_id TEXT REFERENCES entity(entity_id),
  review_status TEXT NOT NULL CHECK (review_status IN ('draft','confirmed','hidden'))
) WITHOUT ROWID;
CREATE INDEX path_node_order ON path_node(path_id, parent_id, sort_key, node_id);

CREATE TABLE path_node_finding (
  node_id TEXT NOT NULL REFERENCES path_node(node_id) ON DELETE CASCADE,
  ord INTEGER NOT NULL,
  text TEXT NOT NULL,
  ref_entity_id TEXT REFERENCES entity(entity_id),
  PRIMARY KEY (node_id, ord)
) WITHOUT ROWID;
CREATE TABLE path_node_dose (
  node_id TEXT NOT NULL REFERENCES path_node(node_id) ON DELETE CASCADE,
  ord INTEGER NOT NULL,
  dose_id TEXT REFERENCES dose(dose_id),
  dose_text TEXT NOT NULL,
  PRIMARY KEY (node_id, ord)
) WITHOUT ROWID;
CREATE TABLE path_node_source (
  node_id TEXT NOT NULL REFERENCES path_node(node_id) ON DELETE CASCADE,
  ord INTEGER NOT NULL,
  source_id TEXT NOT NULL REFERENCES source(source_id),
  locator TEXT,
  quote TEXT,
  PRIMARY KEY (node_id, ord)
) WITHOUT ROWID;
CREATE TABLE path_node_attr (
  node_id TEXT NOT NULL REFERENCES path_node(node_id) ON DELETE CASCADE,
  key TEXT NOT NULL,
  value TEXT NOT NULL,
  PRIMARY KEY (node_id, key)
) WITHOUT ROWID;

CREATE TABLE schema_migration (
  migration_id TEXT PRIMARY KEY,
  applied_at TEXT NOT NULL,
  checksum TEXT NOT NULL
) WITHOUT ROWID;
