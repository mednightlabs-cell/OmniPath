#!/usr/bin/env python3
"""v61 Step 2: offline candidate worklist for human clinical review.

Reads the built DB (dose_validation + path_node_dose) and emits deterministic
candidate flags to prioritise human review batches (design §8 Step 2):
parsed/incomplete candidate, cap presence, population, per-kg, needs-review
marker / source tag.

Hard rules (R-D5): flags are a worklist only. This tool opens the DB
read-only, never writes, and never changes a stored category — every row
stays at its stored category (currently all 'unverified') until a named
human reviewer verifies it. A parsed candidate is NOT 'parsed' category and
must never be presented as verification. Output is deterministic: fixed
sort order, no wall-clock timestamps.
"""
import argparse
import json
import re
import sqlite3
import sys

CAP_RX = re.compile(r"\b(maximum|max\.?|not exceeding|do not exceed)\b", re.I)
PER_KG_RX = re.compile(r"/\s*kg\b|per\s+kg\b", re.I)
POP_RANK = {"neonate": 0, "child": 1, "pregnancy": 2, "adult": 3, "any": 4}


def candidate_flags(row):
    """Deterministic candidate flags for one dose row (dict-like)."""
    text = row["dose_text"] or ""
    flags = []
    mirror_complete = (
        row["dose_min"] is not None
        and bool((row["dose_unit"] or "").strip())
        and bool((row["route"] or "").strip())
    )
    flags.append("parsed_candidate" if mirror_complete else "incomplete_candidate")
    if row["max_single"] is not None or row["max_daily"] is not None or CAP_RX.search(text):
        flags.append("cap_present")
    if PER_KG_RX.search(text):
        flags.append("per_kg")
    if "{{" in text or "}}" in text:
        flags.append("needs_review_marker")
    if "needs-review" in (row["source_tag"] or "").lower():
        flags.append("needs_review_source_tag")
    if not (row["route"] or "").strip():
        flags.append("route_missing")
    if row["dose_min"] is None or not (row["dose_unit"] or "").strip():
        flags.append("amount_or_unit_missing")
    return flags


def priority_tier(population, flags):
    """Review order aid only (design §8 Step 3 risk order); not a status."""
    pop = (population or "any").lower()
    if pop in ("neonate", "child") and "per_kg" in flags:
        return 1  # weight-based paediatric/neonatal first
    if pop in ("neonate", "child", "pregnancy"):
        return 2
    if "per_kg" in flags:
        return 3
    if "parsed_candidate" in flags:
        return 4
    return 5


def build_worklist(conn):
    """Return (rows, summary). Read-only; stored categories untouched."""
    conn.row_factory = sqlite3.Row
    rows = []
    for r in conn.execute(
        "SELECT d.dose_key, v.condition_id, d.agent_ref, d.population, d.route,"
        " d.dose_text, d.dose_min, d.dose_max, d.dose_unit, d.max_single,"
        " d.max_daily, d.max_unit, d.source_tag, v.category AS stored_category"
        " FROM path_node_dose d"
        " JOIN dose_validation v ON v.dose_key = d.dose_key"
    ):
        flags = candidate_flags(r)
        rows.append({
            "dose_key": r["dose_key"],
            "condition_id": r["condition_id"],
            "agent_ref": r["agent_ref"],
            "population": r["population"],
            "route": r["route"],
            "stored_category": r["stored_category"],
            "candidate_flags": flags,
            "priority_tier": priority_tier(r["population"], flags),
            "source_tag": r["source_tag"],
        })
    rows.sort(key=lambda x: (
        x["priority_tier"],
        POP_RANK.get((x["population"] or "any").lower(), 5),
        x["dose_key"] or "",
    ))
    summary = {
        "total": len(rows),
        "stored_category": {},
        "candidate_flags": {},
        "population": {},
        "priority_tier": {},
        "source_tag": {},
        "promotions": 0,
    }
    for x in rows:
        for key, val in (
            ("stored_category", x["stored_category"]),
            ("population", x["population"]),
            ("priority_tier", str(x["priority_tier"])),
            ("source_tag", x["source_tag"] or ""),
        ):
            summary[key][val] = summary[key].get(val, 0) + 1
        for flag in x["candidate_flags"]:
            summary["candidate_flags"][flag] = summary["candidate_flags"].get(flag, 0) + 1
    for key in ("stored_category", "candidate_flags", "population",
                "priority_tier", "source_tag"):
        summary[key] = dict(sorted(summary[key].items()))
    return rows, summary


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--db", default="app/src/main/assets/knowledge.db",
                    help="built DB with dose_validation + path_node_dose")
    ap.add_argument("--out", help="write worklist rows as JSONL here")
    args = ap.parse_args(argv)
    conn = sqlite3.connect(f"file:{args.db}?mode=ro", uri=True)
    try:
        rows, summary = build_worklist(conn)
    finally:
        conn.close()
    if args.out:
        with open(args.out, "w", encoding="utf-8") as fh:
            for row in rows:
                fh.write(json.dumps(row, ensure_ascii=False, sort_keys=True) + "\n")
    json.dump(summary, sys.stdout, ensure_ascii=False, indent=2, sort_keys=True)
    sys.stdout.write("\n")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
