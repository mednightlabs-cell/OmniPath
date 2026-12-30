"""M6.2 (source_id, locator) pair interning + P1.2 UI-split guards.

Static/schema checks plus the read-only audit over an interned fixture:
the packaged DB itself is built and gated by CI (build_v11), so these
tests pin the shape that build must produce — distinct pairs stored once
in source_locator_pair, provenance rows carrying only the integer
pair_id, and the path_source compat view resolving the same
source + locator as before. No clinical content is touched.
"""
import os
import re
import sqlite3
import sys
import tempfile
import unittest

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "tools"))
import m6_db_size_audit as audit_mod  # noqa: E402


def _read(*parts):
    with open(os.path.join(ROOT, *parts), encoding="utf-8") as f:
        return f.read()


class M62SchemaTest(unittest.TestCase):
    def test_pair_table_and_interned_provenance_rows(self):
        schema = _read("docs", "schema_v11.sql")
        self.assertIn("CREATE TABLE source_locator_pair(", schema)
        self.assertIn("idx_source_locator_pair", schema)
        block = re.search(
            r"CREATE TABLE path_node_source\((.*?)\n\) WITHOUT ROWID;",
            schema, re.S).group(1)
        self.assertIn("pair_id", block)
        # Column-anchored: REFERENCES source_locator_pair(pair_id) is
        # expected and must not trip a bare "locator" substring check.
        self.assertNotRegex(block, r"(?m)^\s*source_id\s")
        self.assertNotRegex(block, r"(?m)^\s*locator\s")

    def test_compat_view_resolves_source_and_locator(self):
        schema = _read("docs", "schema_v11.sql")
        view = re.search(r"CREATE VIEW path_source AS(.*?);", schema, re.S).group(1)
        self.assertIn("source_locator_pair", view)
        self.assertIn("pr.locator", view)
        self.assertIn("so.tag AS source", view)

    def test_builders_intern_instead_of_writing_text_pairs(self):
        build = _read("tools", "build_v11.py")
        self.assertIn("INSERT INTO source_locator_pair VALUES (?,?,?)", build)
        self.assertIn("('source_locator_pair', 'pair_id')", build)
        enrich = _read("tools", "enrich_paths.py")
        self.assertIn("FROM source_locator_pair", enrich)
        self.assertIn("INSERT INTO path_node_source VALUES (?,?,?)", enrich)
        self.assertNotIn("INSERT INTO path_node_source VALUES (?,?,?,?)",
                         build + enrich)


class M62AuditInternedTest(unittest.TestCase):
    def test_audit_resolves_interned_pairs(self):
        fd, path = tempfile.mkstemp(suffix=".db")
        os.close(fd)
        try:
            with sqlite3.connect(path) as con:
                con.executescript(
                    "CREATE TABLE path_node(node_id INTEGER PRIMARY KEY,"
                    " title TEXT, detail TEXT, line TEXT);"
                    "CREATE TABLE source(source_id TEXT PRIMARY KEY, title TEXT);"
                    "CREATE TABLE source_locator_pair(pair_id INTEGER PRIMARY KEY,"
                    " source_id TEXT, locator TEXT);"
                    "CREATE TABLE path_node_source(node_id INTEGER, ord INTEGER,"
                    " pair_id INTEGER);")
                con.executemany(
                    "INSERT INTO path_node VALUES (?,?,?,?)",
                    [(1, "A", "d", ""), (2, "B", "d", ""), (3, "C", "d", "")])
                con.executemany("INSERT INTO source VALUES (?,?)",
                                [("s1", "BNF"), ("s2", "BNF")])
                con.executemany(
                    "INSERT INTO source_locator_pair VALUES (?,?,?)",
                    [(1, "s1", "p.1"), (2, "s2", None)])
                con.executemany(
                    "INSERT INTO path_node_source VALUES (?,?,?)",
                    [(1, 0, 1), (2, 0, 1), (3, 0, 2), (1, 1, 1)])
            r = audit_mod.audit(path)
            self.assertEqual(r["row_counts"]["source_locator_pair"], 2)
            self.assertEqual(r["provenance"]["source_locator_pair_rows"], 2)
            self.assertEqual(r["provenance"]["distinct_source_ids_used"], 2)
            pd = r["provenance_detail"]
            self.assertEqual(pd["rows"], 4)
            self.assertEqual(pd["distinct_source_locator_pairs"], 2)
            self.assertEqual(pd["exact_duplicate_rows_extra"], 1)
            self.assertEqual(pd["nodes_missing_provenance"], 0)
        finally:
            os.unlink(path)


class P12UiSplitTest(unittest.TestCase):
    def test_build_clinical_modules_is_not_a_main_activity_extension(self):
        ui = _read("app", "src", "main", "java", "com", "omnipath", "app",
                   "clinical_tools", "ClinicalModules.kt")
        self.assertNotIn("fun MainActivity.buildClinicalModules", ui)
        self.assertIn("fun buildClinicalModules(activity: MainActivity)", ui)
        self.assertIn("ClinicalModulesCatalog.modules", ui)
        self.assertIn("ClinicalModulesCatalog.initialModule", ui)

    def test_catalogue_is_pure_clinical_layer(self):
        catalog = _read("app", "src", "main", "java", "com", "omnipath", "app",
                        "clinical_tools", "ClinicalModuleCatalog.kt")
        self.assertNotIn("import android", catalog)
        self.assertNotIn("MainActivity", catalog)
        for label in ("Scores", "Calculators", "Dosing", "Interactions",
                      "Bedside"):
            self.assertIn('"%s"' % label, catalog)


if __name__ == "__main__":
    unittest.main()
