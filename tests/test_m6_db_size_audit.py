import os
import sqlite3
import sys
import tempfile
import unittest

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "tools"))
import m6_db_size_audit as audit_mod  # noqa: E402


class M6AuditTest(unittest.TestCase):
    def _db(self):
        fd, path = tempfile.mkstemp(suffix=".db")
        os.close(fd)
        with sqlite3.connect(path) as con:
            con.executescript(
                "CREATE TABLE path_node(node_id INTEGER PRIMARY KEY,"
                " title TEXT, detail TEXT, line TEXT);"
                "CREATE TABLE source(source_id TEXT PRIMARY KEY, title TEXT);"
                "CREATE TABLE path_node_source(node_id INTEGER, ord INTEGER,"
                " source_id TEXT, locator TEXT);")
            con.executemany(
                "INSERT INTO path_node VALUES (?,?,?,?)",
                [(1, "A", "same detail", ""), (2, "B", "same detail", ""),
                 (3, "C", "unique", "")])
            con.executemany("INSERT INTO source VALUES (?,?)",
                            [("s1", "BNF"), ("s2", "BNF")])
            con.executemany(
                "INSERT INTO path_node_source VALUES (?,?,?,?)",
                [(1, 0, "s1", "p.1"), (2, 0, "s1", "p.1"), (3, 0, "s2", None),
                 (1, 1, "s1", "p.1")])  # exact duplicate provenance row
            con.execute("INSERT INTO source VALUES ('s3', 'Orphan')")
        return path

    def test_read_only_and_duplicates(self):
        path = self._db()
        try:
            before = os.path.getmtime(path)
            r = audit_mod.audit(path)
            self.assertEqual(os.path.getmtime(path), before)
            d = r["duplicates"]["path_node.detail"]
            self.assertEqual((d["rows"], d["distinct"], d["duplicate_extra_rows"]),
                             (3, 2, 1))
            self.assertEqual(d["upper_bound_reclaimable_bytes"],
                             len("same detail"))
            self.assertEqual(r["provenance"]["distinct_source_ids_used"], 2)
            pd = r["provenance_detail"]
            self.assertEqual(pd["rows"], 4)
            self.assertEqual(pd["exact_duplicate_rows_extra"], 1)
            self.assertEqual(pd["orphan_source_rows"], 1)
            self.assertEqual(pd["duplicate_normalized_source_titles_extra"], 1)
            self.assertEqual(pd["nodes_missing_provenance"], 0)
            self.assertIn("locator_dictionary_net",
                          pd["interning_estimate_bytes"])
            self.assertEqual(r["row_counts"]["path_node"], 3)
            # Paths containing URI-reserved characters must still open ro.
            weird = path + "?#audit.db"
            os.rename(path, weird)
            path = weird
            self.assertEqual(audit_mod.audit(path)["row_counts"]["path_node"], 3)
        finally:
            os.unlink(path)


if __name__ == "__main__":
    unittest.main()
