"""M8.4/M8.16: every hard-coded related-topic name must resolve to a catalogue condition.

openRelatedTopic opens an exact name match (or the name before " (") and otherwise
toasts, so a renamed/typo'd topic in the single mapping source
(ClinicalToolEntityLinks.kt: fallback rules, group defaults and bedside topics)
would be a dead chip.
"""
import json
import re
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
TOOLS = ROOT / "app/src/main/java/com/omnipath/app/clinical_tools/ClinicalToolEntityLinks.kt"


def hard_coded_topics():
    src = TOOLS.read_text(encoding="utf-8")
    topics = set()
    for pattern in (r"related = listOf\(([^)]*)\)", r"-> listOf\(([^)]*)\)",
                    r'"[^"]+" to listOf\(([^)]*)\)'):
        for match in re.finditer(pattern, src):
            topics.update(re.findall(r'"([^"]+)"', match.group(1)))
    return topics


def condition_names():
    names = set()
    for path in sorted((ROOT / "data-src/json").glob("*.json")):
        for record in json.loads(path.read_text(encoding="utf-8")):
            if isinstance(record, dict) and record.get("name"):
                names.add(record["name"].lower())
                names.add(record["name"].split(" (")[0].lower())
    return names


class TestRelatedTopicsResolve(unittest.TestCase):
    def test_every_hard_coded_related_topic_resolves(self):
        topics = hard_coded_topics()
        self.assertTrue(topics, "no hard-coded related topics found in ClinicalToolEntityLinks.kt")
        names = condition_names()
        missing = sorted(t for t in topics if t.lower() not in names)
        self.assertEqual(missing, [], f"related topics not in catalogue: {missing}")


if __name__ == "__main__":
    unittest.main()
