# Extending the Omni Path database (schema v11)

`docs/schema_v11.sql` is the only DDL in the repository. Everything below can be done
**without editing it** — growth is rows, never migrations. Read §9 of the schema file
first; this document is the executable form of those tiers, with the exact SQL.

Every recipe keeps the frozen v7 reader surface (§8 compat views) untouched, so the
existing app build keeps working no matter how much you extend the database.

**Layers** (priority decides the winner — schema rule R9):

| layer      | priority | purpose                                            |
|------------|----------|----------------------------------------------------|
| `base`     | 0        | shipped pack content; read-only, never overridden  |
| `editorial`| 10       | human-reviewed corrections and additions           |
| `research` | 20       | provisional evidence awaiting review               |
| `safety`   | 90       | urgent safety corrections; overrides everything    |

A new layer = one `INSERT INTO k_layer` with an unused priority. Nothing else.

---

## T1 — Add or update content (a new condition, drug, organism, link, step …)

New base content belongs in the next **pack build** (`tools/build_v11.py`), which
inserts it exactly like the shipped rows. For anything that must ship **before** the
next full pack, publish it in an overlay pack instead (T2 below with all columns set).

Base example (inside a pack build):

```sql
-- identity first, then base content, then children
INSERT INTO k_identity(entity_id, type_id, first_pack_id, first_seq)
  VALUES ('CON:zz-new-condition', 'CON', :pack_id, :pack_seq);
INSERT INTO k_entity(entity_id, type, canonical_name, name_norm, subtitle, summary,
                     tags, system_code, legacy_id, attrs, current_pack, created_at)
  VALUES ('CON:zz-new-condition', 'CON', 'New Condition', 'new condition', '',
          'One-line summary', '', 'cardio', NULL, '{}', :pack_id, :built);
INSERT INTO k_section(entity_id, perspective, ord, heading, blob_hash)
  VALUES ('CON:zz-new-condition', 'clinical', 0, 'Overview', :blob_hash);
```

Rules: never reuse an id (merges go through `entity_redirect`); every section body is
content-addressed in `content_blob`; every claim gets provenance (`source`,
`assertion`, `path_node_source`).

## T2 — Correct or retire shipped content without touching it (overlay layers)

```sql
-- partial override: NULL columns keep the base value
INSERT INTO o_entity(entity_id, layer_id, pack_seq, summary, attrs, deleted)
  VALUES ('CON:malaria', 'editorial', :pack_seq, 'Reviewed summary …', NULL, 0);

-- retire an entity (tombstone in the winning layer)
INSERT INTO o_entity(entity_id, layer_id, pack_seq, deleted)
  VALUES ('CON:old-name', 'safety', :pack_seq, 1);

-- add a whole NEW entity inside a layer (all payload columns set)
INSERT INTO k_identity(entity_id, type_id) VALUES ('DRG:zz-new-drug', 'DRG');
INSERT INTO o_entity(entity_id, layer_id, pack_seq, canonical_name, subtitle,
                     summary, tags, system_code, attrs, deleted)
  VALUES ('DRG:zz-new-drug', 'editorial', :pack_seq, 'New Drug', '',
          'One-line summary', '', 'cardio', '{}', 0);
```

Readers that must see the merged truth use the resolution views:
`v_entity_resolved`, `v_section_resolved`, `v_facet_resolved`, `v_edge_resolved`,
`v_path_node_resolved`, `v_organism_doc_resolved`. The frozen §8 views deliberately
keep returning base-only rows.

Overlay child rows (`o_section`, `o_facet`, `o_edge`) follow the same pattern; an
overlay-born path step carries its child lists in `o_path_node.extra` JSON until the
next full pack promotes them to typed rows (governance G5).

## T3 — Add a new FIELD to existing entities (no DDL, ever)

```sql
UPDATE k_entity SET attrs = json_set(attrs, '$.max_daily_mg', 4000)
  WHERE entity_id = 'DRG:ibuprofen';
-- or, without touching the base row:
INSERT INTO o_entity(entity_id, layer_id, pack_seq, attrs, deleted)
  VALUES ('DRG:ibuprofen', 'editorial', :pack_seq,
          json_set('{}', '$.max_daily_mg', 4000), 0);

-- register the field so consumers can discover it
INSERT INTO k_field_registry VALUES
  ('k_entity', 'attrs.max_daily_mg', 'integer',
   'Maximum daily dose in mg (adult, oral)', :pack_seq);
```

Reading: `SELECT json_extract(attrs, '$.max_daily_mg') FROM v_entity_resolved WHERE …`.
When a field earns its own query pattern or constraint, promote it to a real column of
`k_entity`/`path_node` (§17 G1) — columns added with DEFAULT never break old rows.

## T4 — Add a new entire ORDER (ordering as data)

```sql
INSERT INTO k_order_system(order_id, name, scope, description)
  VALUES ('triage-order', 'Triage priority order', 'entity', '…');

INSERT INTO k_entity_order(order_id, item_id, layer_id, pack_seq, position, deleted)
  VALUES ('triage-order', 'entity:CON:meningitis',  'editorial', :pack_seq, 0, 0),
         ('triage-order', 'entity:CON:malaria',     'editorial', :pack_seq, 1, 0);

-- merged, ordered read:
SELECT item_id, position FROM v_entity_order_resolved WHERE order_id = 'triage-order';
```

`item_id` is qualified: `entity:<id>`, `node:<node_key>`, `doc:<TYPE>:<id>`. A layer
can re-order or retire items with an override row at the same `(order_id, item_id)`.

## T5 — Add a brand-new domain (lab tests, procedures, vaccines …)

```sql
INSERT INTO k_entity_type VALUES ('LAB', 'Lab tests', 'document', '…');
INSERT INTO k_document(entity_type, doc_id, layer_id, pack_seq, payload, deleted)
  VALUES ('LAB', 'LAB:crp', 'editorial', :pack_seq,
          '{"name":"C-reactive protein","units":"mg/L"}', 0);

SELECT payload FROM v_document_resolved WHERE entity_type = 'LAB';
```

Zero tables were created. When the domain stabilises, promote it to typed §1–§6
tables in a pack build and migrate the payloads (data move, not schema surgery).

## T6 — Ship the update (full, delta or overlay pack)

1. New full pack: run `tools/build_v11.py` → new `content_pack` row (seq = previous+1);
   `k_change_log` stays empty; recipients get the whole file.
2. Delta pack: run the builder with `--prev <previous.db>` after changing base content;
   the diff lands in `k_change_log`. Recipients apply
   `SELECT * FROM k_change_log WHERE seq > :last_seen ORDER BY seq`
   (upsert = replace by PK, delete = remove by PK), then bump `last_seen`.
   Kilobytes instead of a ~29.7 MB re-download.
3. Overlay pack: ship only `o_*` / `k_document` / `k_entity_order` rows + their
   `k_layer`; the base file on device is never replaced.

Builds are deterministic (R10): identical content ⇒ identical `build_id` and
`content_hash`; the builder verifies this and refuses to ship on any gate failure
(see `docs/build_report_v10.json`).

---

## When you MUST edit schema_v11.sql (governance §17)

Only when no tier above can express the change. Then: edit this one file, append a
`schema_migration` row (`0002-…`) with the checksum of the applied block, bump
`meta.schema`, extend the builder, keep every §8 view column-stable, revalidate.
Never re-introduce a second DDL copy in Kotlin or Python — the on-device overlay
(paths.db) is created from §6 of this same file.

---

## M5.2 — Incremental migration standing rule

1. Migrate in small steps: one coherent slice per step, never a big-bang rewrite.
2. Compile and test after each step; a step is not done until its build and tests pass on its exact head.
3. Each step lands as a separate, documented branch/commit before merge, so any step can be reviewed, QA'd and reverted on its own.
4. No merge before QA PASS and green CI on the exact head; merges/pushes route through Yamamoto.
5. If a step fails, stop at that step, report the exact failure, and do not stack further steps on a red base.
