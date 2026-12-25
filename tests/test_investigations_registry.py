import copy
import json
import os
import sys
import unittest

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "tools"))
import validate_investigations as v  # noqa: E402

EMPTY = {"schema_version": 2, "review_status": "needs-review",
         "investigations": []}
SRC = {"title": "Example source", "url": "https://example.org/ref",
       "accessed": "2026-12-25", "locator": "table 1"}
LONG = "Explains this point in a full sentence for reviewers."
GOOD = {
    "schema_version": 2, "review_status": "needs-review",
    "investigations": [{
        "id": "INV:example-test", "name": "Example", "category": "lab",
        "specimen": "serum", "result_type": "quantitative",
        "units": ["mmol/L"],
        "reference_ranges": [{
            "population": "adult", "sex": "any", "age_min_years": 18,
            "age_max_years": None, "low": 1.0, "high": 2.0,
            "unit": "mmol/L", "method_or_lab": "example assay",
            "context": "general adult population",
            "source": dict(SRC), "review_status": "needs-review"}],
        "thresholds": [{
            "kind": "diagnostic",
            "label": "Values at or above this boundary meet the example criterion.",
            "comparator": ">=", "value": 3.0, "unit": "mmol/L",
            "population": "adult", "sex": "any", "age_min_years": 18,
            "age_max_years": None, "context": "general adult population",
            "method_or_lab": "example assay", "source": dict(SRC),
            "review_status": "needs-review"}],
        "categorical_findings": [], "conditions": [],
        "fencing": ["Does not apply to children or pregnancy; those "
                    "populations need their own sourced rows."],
        "interpretation": [LONG], "alarm": [LONG], "follow_up": [LONG],
        "complications": [LONG], "guideline_refs": [dict(SRC)],
        "review_status": "needs-review"}]}


def bad(mutate):
    registry = copy.deepcopy(GOOD)
    mutate(registry["investigations"][0])
    return registry


class InvestigationsRegistryTest(unittest.TestCase):
    def test_empty_registry_valid(self):
        self.assertEqual(v.validate(EMPTY), [])

    def test_shipped_registry_valid_and_empty(self):
        path = os.path.join(ROOT, "data-src", "v61", "investigations",
                            "registry.json")
        with open(path, encoding="utf-8") as fh:
            registry = json.load(fh)
        self.assertEqual(v.validate(registry), [])
        self.assertEqual(registry["investigations"], [])
        self.assertEqual(registry["schema_version"], 2)

    def test_sourced_range_and_threshold_valid(self):
        self.assertEqual(v.validate(copy.deepcopy(GOOD)), [])

    def test_verified_promotion_rejected(self):
        self.assertTrue(v.validate(bad(
            lambda inv: inv.update(review_status="verified"))))

    def test_dose_field_rejected(self):
        self.assertTrue(v.validate(bad(lambda inv: inv.update(dose="x"))))

    # Soi Fon QA HOLD b080aaa condition 1: qualitative schema.
    def test_qualitative_entry_not_forced_numeric(self):
        def mutate(inv):
            inv["result_type"] = "imaging"
            inv["reference_ranges"] = []
            inv["thresholds"] = []
            inv["categorical_findings"] = [{
                "finding": "Example normal finding",
                "interpretation": LONG, "source": dict(SRC),
                "review_status": "needs-review"}]
        self.assertEqual(v.validate(bad(mutate)), [])

    def test_categorical_with_ranges_rejected(self):
        def mutate(inv):
            inv["result_type"] = "qualitative"
            inv["categorical_findings"] = [{
                "finding": "Positive", "interpretation": LONG,
                "source": dict(SRC), "review_status": "needs-review"}]
        self.assertTrue(v.validate(bad(mutate)))

    def test_threshold_comparator_explicit(self):
        self.assertTrue(v.validate(bad(
            lambda inv: inv["thresholds"][0].update(comparator="~"))))
        def between(inv):
            thr = inv["thresholds"][0]
            thr.update(comparator="between", value=2.0, value_high=3.0)
        self.assertEqual(v.validate(bad(between)), [])
        def between_inverted(inv):
            thr = inv["thresholds"][0]
            thr.update(comparator="between", value=3.0, value_high=2.0)
        self.assertTrue(v.validate(bad(between_inverted)))

    # Condition 2: structured-data bugs.
    def test_null_age_min_rejected(self):
        self.assertTrue(v.validate(bad(
            lambda inv: inv["reference_ranges"][0].update(
                age_min_years=None))))
        self.assertTrue(v.validate(bad(
            lambda inv: inv["thresholds"][0].update(age_min_years=None))))

    def test_duplicate_selector_rejected(self):
        def mutate(inv):
            dup = copy.deepcopy(inv["reference_ranges"][0])
            dup["low"] = 0.5
            inv["reference_ranges"].append(dup)
        self.assertTrue(v.validate(bad(mutate)))

    # Soi Fon QA HOLD f9c372e: kind is part of the threshold selector.
    def test_threshold_kinds_share_one_selector(self):
        def mutate(inv):
            base = inv["thresholds"][0]
            equivocal = copy.deepcopy(base)
            equivocal.update(
                kind="equivocal", comparator="between", value=2.0,
                value_high=3.0,
                label="Values in this band are equivocal for the example criterion.")
            alarm = copy.deepcopy(base)
            alarm.update(
                kind="alarm", comparator=">=", value=5.0,
                label="Values at or above this boundary need urgent example review.")
            inv["thresholds"] = [base, equivocal, alarm]
        self.assertEqual(v.validate(bad(mutate)), [])

    def test_same_kind_threshold_duplicate_rejected(self):
        def mutate(inv):
            dup = copy.deepcopy(inv["thresholds"][0])
            dup["value"] = 4.0
            inv["thresholds"].append(dup)
        errors = v.validate(bad(mutate))
        self.assertTrue(any("duplicate selector" in e for e in errors),
                        errors)

    def test_threshold_age_gaps_checked_per_kind(self):
        def gap_same_kind(inv):
            base = inv["thresholds"][0]
            inv["thresholds"] = [
                dict(base, age_min_years=0, age_max_years=5),
                dict(base, age_min_years=6, age_max_years=10)]
        self.assertTrue(v.validate(bad(gap_same_kind)))

        def other_kind_does_not_fill_gap(inv):
            gap_same_kind(inv)
            alarm = copy.deepcopy(inv["thresholds"][0])
            alarm.update(kind="alarm", age_min_years=5, age_max_years=6)
            inv["thresholds"].append(alarm)
        self.assertTrue(v.validate(bad(other_kind_does_not_fill_gap)))

    def test_age_band_gap_rejected_unless_explained(self):
        def gap(inv):
            inv["reference_ranges"] = [
                dict(inv["reference_ranges"][0], age_min_years=0,
                     age_max_years=5),
                dict(inv["reference_ranges"][0], age_min_years=6,
                     age_max_years=10)]
        self.assertTrue(v.validate(bad(gap)))

        def explained(inv):
            gap(inv)
            inv["reference_ranges"][1]["age_gap_rationale"] = LONG
        self.assertEqual(v.validate(bad(explained)), [])

    def test_orphan_tag_and_unverified_rejected(self):
        self.assertTrue(v.validate(bad(
            lambda inv: inv.update(interpretation=[LONG + " [PAMJ]"]))))
        self.assertTrue(v.validate(bad(
            lambda inv: inv.update(alarm=[LONG + " [UNVERIFIED]"]))))

    # Conditions 3-4: fencing + detail-list thinness.
    def test_fencing_required_and_explanatory(self):
        self.assertTrue(v.validate(bad(lambda inv: inv.update(fencing=[]))))
        self.assertTrue(v.validate(bad(
            lambda inv: inv.update(fencing=["Adults only"]))))

    def test_name_only_detail_rejected(self):
        self.assertTrue(v.validate(bad(
            lambda inv: inv.update(interpretation=["Diabetes, CKD, sepsis"]))))

    def test_context_and_method_selector_required(self):
        self.assertTrue(v.validate(bad(
            lambda inv: inv["reference_ranges"][0].update(context=""))))
        self.assertTrue(v.validate(bad(
            lambda inv: inv["thresholds"][0].update(method_or_lab=" "))))

    # Conditions structure (draft, owner confirmation pending).
    def test_conditions_structure(self):
        def mutate(inv):
            inv["conditions"] = [{
                "condition": "Example condition", "findings": [LONG],
                "criteria_variants": [{
                    "name": "Example criteria", "findings": [LONG],
                    "source": dict(SRC), "review_status": "needs-review"}],
                "source": dict(SRC), "review_status": "needs-review"}]
        self.assertEqual(v.validate(bad(mutate)), [])
        def thin(inv):
            mutate(inv)
            inv["conditions"][0]["findings"] = ["Raised"]
        self.assertTrue(v.validate(bad(thin)))

    # Provenance: locator + real date on every source.
    def test_source_locator_and_date_required(self):
        def no_locator(inv):
            del inv["reference_ranges"][0]["source"]["locator"]
        self.assertTrue(v.validate(bad(no_locator)))
        self.assertTrue(v.validate(bad(
            lambda inv: inv["thresholds"][0]["source"].update(
                accessed="2026-02-30"))))

    def test_unknown_keys_rejected(self):
        self.assertTrue(v.validate(bad(lambda inv: inv.update(extra=1))))
        self.assertTrue(v.validate(bad(
            lambda inv: inv["thresholds"][0].update(extra=1))))


if __name__ == "__main__":
    unittest.main()
