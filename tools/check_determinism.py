#!/usr/bin/env python3
"""Builds knowledge.db under several PYTHONHASHSEEDs and fails if the logical content differs between runs."""
import hashlib, os, sqlite3, subprocess, sys, tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
TABLES = {'entity': 'id', 'section': 'entity_id, perspective, ord', 'edge': 'src, rel, dst', 'facet': 'entity_id, kind, value',
          'alias': 'entity_id, alias_norm, kind', 'entity_fts_docsize': 'docid', 'organism_fts_docsize': 'docid', 'organism_doc': 'entity_id',
          # schema v6/v7 care-path tables (derived in memory by tools/carepath.py, compiled by write_paths)
          'path_step': 'id', 'path_step_finding': 'id', 'path_step_dose': 'id',
          'path_link': 'src_step_id, rel, dst_step_id', 'path_source': 'step_id, ord',
          'path_attr': 'step_id, key', 'path_pack': 'id', 'path_meta': 'key'}

def content_hash(db_path):
    db, h = sqlite3.connect(db_path), hashlib.sha256()
    for table, order in TABLES.items():
        for row in db.execute(f'SELECT * FROM {table} ORDER BY {order}'): h.update(repr(row).encode())
    return h.hexdigest()

def main(seeds=('1', '2', '3')):
    hashes = {}
    for seed in seeds:
        with tempfile.TemporaryDirectory() as out:
            env = dict(os.environ, PYTHONHASHSEED=seed)
            subprocess.run([sys.executable, os.path.join(HERE, 'build_knowledge.py'), os.path.join(HERE, '..', 'data-src'), out],
                           env=env, check=True, stdout=subprocess.DEVNULL)
            hashes[seed] = content_hash(os.path.join(out, 'knowledge.db'))
    print(hashes)
    if len(set(hashes.values())) != 1:
        sys.exit('NOT reproducible: the build depends on hash seed / iteration order')
    print('reproducible')

if __name__ == '__main__':
    main()
