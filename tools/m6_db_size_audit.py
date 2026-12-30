#!/usr/bin/env python3
"""M6 read-only database size / duplication audit for OmniPath v61.

Opens the knowledge DB strictly read-only (SQLite URI mode=ro) and reports
where the bytes are and how much exact-duplicate text/provenance exists.
It never writes to the DB, never changes review/needs-review status, and
makes no recommendation to delete provenance: duplicate counts are an
upper-bound sizing signal for a later, separately approved spec.

Usage:
    python3 tools/m6_db_size_audit.py path/to/knowledge.db [--json out.json]
"""
import argparse
import hashlib
import json
import os
import sqlite3
import sys
from collections import Counter
from urllib.parse import quote

KNOWN_TABLES = [
    "k_entity", "k_identity", "k_entity_alias", "source", "assertion",
    "term", "k_entity_facet", "content_blob", "text_dict", "section_pack",
    "k_section", "perspective", "organism_doc", "k_edge", "care_path",
    "path_node", "path_node_finding", "path_node_dose", "source_locator_pair",
    "path_node_source",
    "path_node_attr", "path_node_link", "path_meta", "clinical_review",
    "clinical_review_event", "dose_validation",
]


def _tables(con):
    return {r[0] for r in con.execute(
        "SELECT name FROM sqlite_master WHERE type IN ('table','view')")}


def _pragma(con, name):
    row = con.execute(f"PRAGMA {name}").fetchone()
    return row[0] if row else None


def _dup_stats(values):
    """Exact-duplicate stats for an iterable of strings (streaming hash)."""
    counts = Counter()
    sizes = {}
    total = 0
    total_bytes = 0
    for v in values:
        if v is None:
            continue
        b = v.encode("utf-8") if isinstance(v, str) else bytes(v)
        h = hashlib.sha256(b).hexdigest()
        counts[h] += 1
        sizes[h] = len(b)
        total += 1
        total_bytes += len(b)
    dup_groups = sum(1 for c in counts.values() if c > 1)
    dup_rows = sum(c - 1 for c in counts.values() if c > 1)
    # Upper bound if each distinct value were stored once, before any
    # pointer/index overhead of a dedupe table.
    reclaimable = sum((c - 1) * sizes[h] for h, c in counts.items() if c > 1)
    return {
        "rows": total,
        "distinct": len(counts),
        "duplicate_groups": dup_groups,
        "duplicate_extra_rows": dup_rows,
        "text_bytes": total_bytes,
        "upper_bound_reclaimable_bytes": reclaimable,
    }


def _provenance_detail(con, tables):
    """M6.1 quantification + M6.2 interning estimate (read-only).

    Estimates are text-byte arithmetic only: index/page overhead, record
    headers and btree fill are excluded, so they size the prize for a
    spec decision, they do not promise a file-size delta. Nothing here
    deletes or collapses provenance.
    """
    cols = {r[1] for r in con.execute('PRAGMA table_info("path_node_source")')}
    if "pair_id" in cols:
        # M6.2 interned layout: resolve (source_id, locator) through the pair
        # dictionary so every figure below stays comparable with pre-M6.2 DBs.
        rows = con.execute(
            "SELECT ps.node_id, pr.source_id, pr.locator FROM path_node_source ps "
            "JOIN source_locator_pair pr ON pr.pair_id = ps.pair_id").fetchall()
    elif "node_id" in cols:
        rows = con.execute(
            "SELECT node_id, source_id, locator FROM path_node_source").fetchall()
    else:
        rows = [(None, r[0], r[1]) for r in con.execute(
            "SELECT source_id, locator FROM path_node_source")]
    loc = _dup_stats(r[2] for r in rows if r[2] is not None)
    pair = _dup_stats("%s\x00%s" % (r[1], r[2] or "") for r in rows)
    exact = _dup_stats("%s\x00%s\x00%s" % (r[0], r[1], r[2] or "")
                       for r in rows if r[0] is not None)
    sid_bytes = sum(len(str(r[1]).encode()) for r in rows)
    distinct_sid = len({r[1] for r in rows})
    nodes = {r[0] for r in rows if r[0] is not None}
    per_node = Counter(r[0] for r in rows if r[0] is not None)
    detail = {
        "rows": len(rows),
        "distinct_source_locator_pairs": pair["distinct"],
        "extra_rows_beyond_distinct_pairs": pair["duplicate_extra_rows"],
        "exact_duplicate_rows_extra": exact["duplicate_extra_rows"] if exact["rows"] else None,
        "distinct_locators": loc["distinct"],
        "locator_text_bytes": loc["text_bytes"],
        "distinct_locator_text_bytes": loc["text_bytes"] - loc["upper_bound_reclaimable_bytes"],
        "source_id_text_bytes": sid_bytes,
        "distinct_source_ids_used": distinct_sid,
        "nodes_with_provenance": len(nodes) or None,
        "max_sources_per_node": max(per_node.values()) if per_node else None,
        "interning_estimate_bytes": {
            "locator_dictionary_net": loc["upper_bound_reclaimable_bytes"] - 4 * loc["rows"],
            "integer_source_key_net": sid_bytes - 4 * len(rows),
            "note": ("Net of a 4-byte key per row; excludes index/page "
                     "overhead. Negative means interning loses bytes."),
        },
    }
    if "source" in tables:
        src = con.execute("SELECT source_id, title FROM source").fetchall()
        used = {r[1] for r in rows}
        norm = _dup_stats(" ".join((t or "").lower().split()).rstrip(".")
                          for _, t in src)
        detail["source_rows"] = len(src)
        detail["orphan_source_rows"] = sum(1 for sid, _ in src if sid not in used)
        detail["duplicate_normalized_source_titles_extra"] = norm["duplicate_extra_rows"]
        detail["source_title_text_bytes"] = sum(
            len((t or "").encode()) for _, t in src)
    if "path_node" in tables and nodes:
        total = con.execute("SELECT COUNT(*) FROM path_node").fetchone()[0]
        detail["path_nodes"] = total
        detail["nodes_missing_provenance"] = total - len(nodes)
    return detail


def audit(db_path):
    uri = "file:%s?mode=ro" % quote(os.path.abspath(db_path))
    with sqlite3.connect(uri, uri=True) as con:
        tables = _tables(con)
        report = {
            "db_path": db_path,
            "file_bytes": os.path.getsize(db_path),
            "pragmas": {n: _pragma(con, n) for n in (
                "page_size", "page_count", "freelist_count", "encoding",
                "journal_mode", "auto_vacuum", "user_version")},
            "row_counts": {},
            "dbstat": None,
            "duplicates": {},
        }
        page_size = report["pragmas"]["page_size"] or 0
        report["freelist_bytes"] = page_size * (report["pragmas"]["freelist_count"] or 0)
        for t in KNOWN_TABLES:
            if t in tables:
                report["row_counts"][t] = con.execute(
                    f'SELECT COUNT(*) FROM "{t}"').fetchone()[0]
        try:
            rows = con.execute(
                "SELECT name, SUM(pgsize), COUNT(*) FROM dbstat "
                "GROUP BY name ORDER BY 2 DESC").fetchall()
            report["dbstat"] = [
                {"name": n, "bytes": b, "pages": p} for n, b, p in rows]
        except sqlite3.Error:
            report["dbstat"] = None  # dbstat not compiled in; counts still valid

        def col(table, expr):
            if table not in tables:
                return None
            return _dup_stats(r[0] for r in con.execute(
                f'SELECT {expr} FROM "{table}"'))

        report["duplicates"]["path_node.detail"] = col("path_node", "detail")
        report["duplicates"]["path_node.title"] = col("path_node", "title")
        report["duplicates"]["path_node.line"] = col("path_node", "line")
        report["duplicates"]["assertion.raw_text"] = col("assertion", "raw_text")
        report["duplicates"]["k_section.heading"] = col("k_section", "heading")
        report["duplicates"]["k_entity_facet.value"] = col("k_entity_facet", "value")
        report["duplicates"]["source.title"] = col("source", "title")
        if "path_node_source" in tables:
            pns_cols = {r[1] for r in con.execute(
                'PRAGMA table_info("path_node_source")')}
            if "pair_id" in pns_cols:
                pair_sql = ("SELECT pr.source_id, pr.locator FROM path_node_source ps "
                            "JOIN source_locator_pair pr ON pr.pair_id = ps.pair_id")
            else:
                pair_sql = "SELECT source_id, locator FROM path_node_source"
            report["duplicates"]["path_node_source.locator"] = _dup_stats(
                r[1] for r in con.execute(pair_sql) if r[1] is not None)
            report["duplicates"]["path_node_source.(source_id,locator)"] = _dup_stats(
                "%s\x00%s" % (r[0], r[1] or "") for r in con.execute(pair_sql))
            report["provenance"] = {
                "path_node_source_rows": report["row_counts"].get("path_node_source"),
                "source_locator_pair_rows": report["row_counts"].get(
                    "source_locator_pair"),
                "distinct_source_ids_used": len(
                    {r[0] for r in con.execute(pair_sql)}),
                "source_rows": report["row_counts"].get("source"),
                "note": ("Provenance rows are traceability, not waste. Any "
                         "reduction needs a spec that keeps every node "
                         "traceable to its source + locator."),
            }
            report["provenance_detail"] = _provenance_detail(con, tables)
        return report


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("db")
    ap.add_argument("--json", help="also write the full report as JSON here")
    args = ap.parse_args(argv)
    report = audit(args.db)
    print("file_bytes=%d freelist_bytes=%d" % (
        report["file_bytes"], report["freelist_bytes"]))
    if report["dbstat"]:
        print("\nlargest objects (dbstat):")
        for row in report["dbstat"][:20]:
            print("  %-32s %12d bytes  %d pages" % (
                row["name"], row["bytes"], row["pages"]))
    print("\nduplicates (upper bound, before pointer overhead):")
    for name, s in report["duplicates"].items():
        if s:
            print("  %-38s rows=%d distinct=%d extra=%d reclaimable<=%d bytes" % (
                name, s["rows"], s["distinct"], s["duplicate_extra_rows"],
                s["upper_bound_reclaimable_bytes"]))
    pd = report.get("provenance_detail")
    if pd:
        est = pd["interning_estimate_bytes"]
        print("\nprovenance (M6.1 quantification, read-only):")
        print("  rows=%d distinct_pairs=%d exact_dup_extra=%s orphans=%s" % (
            pd["rows"], pd["distinct_source_locator_pairs"],
            pd["exact_duplicate_rows_extra"], pd.get("orphan_source_rows")))
        print("  locator bytes=%d distinct=%d source_id bytes=%d" % (
            pd["locator_text_bytes"], pd["distinct_locator_text_bytes"],
            pd["source_id_text_bytes"]))
        print("  interning estimate net: locator_dict=%d int_source_key=%d "
              "(excl. index/page overhead)" % (
                  est["locator_dictionary_net"], est["integer_source_key_net"]))
    if args.json:
        with open(args.json, "w", encoding="utf-8") as f:
            json.dump(report, f, indent=1, ensure_ascii=False)
    return 0


if __name__ == "__main__":
    sys.exit(main())
