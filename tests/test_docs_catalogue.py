"""Guard: catalogue numbers in README/KNOWLEDGE must match build reports.

Added in v61 Phase 5 after README counts drifted from v49 to v60 with no
test failing. If this fails, either the docs are stale or the committed
build reports need regenerating from the current build.
"""
import json
import re
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent


def _num(text):
    return int(text.replace(",", ""))


class TestDocsCatalogue(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.report = json.loads((ROOT / "docs/build_report.json").read_text())["counts"]
        cls.report_v11 = json.loads((ROOT / "docs/build_report_v11.json").read_text())["counts"]
        cls.readme = (ROOT / "README.md").read_text()
        cls.knowledge = (ROOT / "KNOWLEDGE.md").read_text()

    def test_readme_catalogue_line(self):
        m = re.search(
            r"\*\*Current catalogue:\*\* ([\d,]+) conditions · ([\d,]+) drugs · "
            r"([\d,]+) organisms · ([\d,]+) drug classes · ([\d,]+) linked entities\.",
            self.readme,
        )
        self.assertIsNotNone(m, "README catalogue line missing or reformatted")
        conditions, drugs, organisms, classes, total = (_num(g) for g in m.groups())
        self.assertEqual(conditions, self.report["entities"])  # condition count
        self.assertEqual(drugs, self.report["drugs"])
        self.assertEqual(organisms, self.report["organisms"])
        self.assertEqual(classes, self.report["drug_classes"])
        self.assertEqual(total, self.report_v11["entities"])
        self.assertEqual(total, conditions + drugs + organisms + classes)

    def test_knowledge_counts(self):
        for label, expected in [
            ("Conditions (CON)", self.report["entities"]),
            ("Drugs (DRG)", self.report["drugs"]),
            ("Organisms (ORG)", self.report["organisms"]),
            ("Drug classes (CLS)", self.report["drug_classes"]),
            ("**Total linked entities**", self.report_v11["entities"]),
        ]:
            m = re.search(r"\| " + re.escape(label) + r" \| \*{0,2}([\d,]+)\*{0,2} \|", self.knowledge)
            self.assertIsNotNone(m, f"KNOWLEDGE.md row missing: {label}")
            self.assertEqual(_num(m.group(1)), expected, label)


if __name__ == "__main__":
    unittest.main()
