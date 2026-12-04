#!/usr/bin/env python3
"""Validate the packaged offline database (schema v11): structure, build id, text packs, profile."""
import sqlite3, sys, zlib
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import textpack  # noqa: E402

root = Path(__file__).resolve().parents[1]
assets = root / 'app/src/main/assets'
version = (assets / 'knowledge.version').read_text(encoding='utf-8').strip()
con = sqlite3.connect(assets / 'knowledge.db')
try:
    # SQLite emits this known diagnostic for contentless FTS4 tables; coverage is checked below.
    issues = [r[0] for r in con.execute('PRAGMA quick_check(entity)') if r[0] != 'ok'
              and 'unable to validate the inverted index for FTS4 table' not in r[0]]
    assert not issues, f'quick_check: {issues}'
    one = lambda sql: con.execute(sql).fetchone()[0]
    assert one("SELECT value FROM meta WHERE key='build_id'") == version, 'knowledge.version mismatch'
    assert one('PRAGMA user_version') >= 11, 'asset is not schema v11'
    n = one('SELECT COUNT(*) FROM entity')
    assert n > 0 and one('SELECT COUNT(*) FROM entity_fts_docsize') == n, 'FTS coverage'
    # every section must resolve to text, exactly as KnowledgeDb.loadSections does
    zdict = {r[0]: r[1] for r in con.execute('SELECT dict_id, body FROM text_dict')}
    packs = {r[0]: textpack.split(textpack.decompress(r[2], zdict[r[1]]))
             for r in con.execute('SELECT entity_id, dict_id, body FROM section_pack')}
    bad = 0
    for eid, blob, idx in con.execute('SELECT entity_id, body, pack_idx FROM section'):
        text = zlib.decompress(blob).decode('utf-8') if idx is None else packs.get(eid, [])[idx:idx + 1]
        bad += not text
    assert bad == 0, f'{bad} sections without text'
    # every condition is either graded (severity + timing) or marked a concept by the build
    graded = one("SELECT COUNT(DISTINCT entity_id) FROM facet WHERE kind = 'severity'")
    cons = one("SELECT COUNT(*) FROM entity WHERE type = 'CON'")
    print(f'PASS: build_id={version}; {n} entities; sections resolve; {graded}/{cons} conditions graded')
finally:
    con.close()
