import copy
import json
import os
import sys
import unittest

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "tools"))
import validate_investigations as v  # noqa: E402

EMPTY = {"schema_version": 1, "review_status": "needs-review",
         "investigations": []}
GOOD = {
    "schema_version": 1, "review_status": "needs-review",
    "investigations": [{
        "id": "INV:example-test", "name": "Example", "category": "lab",
        "specimen": "serum", "units": ["mmol/L"],
        "reference_ranges": [{
            "population": "adult", "sex": "any", "age_min_years": 18,
            "age_max_years": None, "low": 1.0, "high": 2.0,
            "unit": "mmol/L",
            "source": {"title": "Example source",
                       "url": "https://example.org/ref",
                       "accessed": "2026-12-25"},
            "review_status": "needs-review"}],
        "interpretation": ["Explains what a raised result may indicate."],
        "alarm": ["Explains which result needs urgent escalation."],
        "follow_up": ["Explains when repeat testing is considered."],
        "complications": ["Explains complications linked to abnormality."],
        "guideline_refs": [{
            "title": "Example guideline",
            "url": "https://example.org/guideline",
            "accessed": "2026-12-25", "locator": "section 1"}],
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

    def test_sourced_range_valid(self):
        self.assertEqual(v.validate(copy.deepcopy(GOOD)), [])

    def test_verified_promotion_rejected(self):
        self.assertTrue(v.validate(bad(
            lambda inv: inv.update(review_status="verified"))))

    def test_unsourced_range_rejected(self):
        self.assertTrue(v.validate(bad(
            lambda inv: inv["reference_ranges"][0].update(source={}))))

    def test_dose_field_rejected(self):
        self.assertTrue(v.validate(bad(lambda inv: inv.update(dose="x"))))

    def test_inverted_range_rejected(self):
        def mutate(inv):
            rng = inv["reference_ranges"][0]
            rng["low"], rng["high"] = 2.0, 1.0
        self.assertTrue(v.validate(bad(mutate)))

    # Soi Fon QA fe44e180 condition 1: detail lists explain, not name;
    # guideline refs carry dated source + locator.
    def test_empty_detail_list_rejected(self):
        for field in ("interpretation", "alarm", "follow_up",
                      "complications", "guideline_refs"):
            self.assertTrue(v.validate(bad(
                lambda inv, f=field: inv.update({f: []}))), field)

    def test_label_only_detail_rejected(self):
        self.assertTrue(v.validate(bad(
            lambda inv: inv.update(interpretation=["Raised"]))))
        self.assertTrue(v.validate(bad(
            lambda inv: inv.update(alarm=[""]))))

    def test_guideline_ref_needs_locator_and_date(self):
        def no_locator(inv):
            del inv["guideline_refs"][0]["locator"]
        self.assertTrue(v.validate(bad(no_locator)))
        self.assertTrue(v.validate(bad(
            lambda inv: inv.update(guideline_refs=["Some guideline"]))))

    # Condition 2: population/sex/age validity, non-empty fields,
    # additionalProperties, one-sided rationale.
    def test_age_band_and_sex_validity(self):
        def inverted_age(inv):
            rng = inv["reference_ranges"][0]
            rng["age_min_years"], rng["age_max_years"] = 65, 18
        self.assertTrue(v.validate(bad(inverted_age)))
        self.assertTrue(v.validate(bad(
            lambda inv: inv["reference_ranges"][0].update(sex="unknown"))))
        self.assertTrue(v.validate(bad(
            lambda inv: inv["reference_ranges"][0].update(population=" "))))
        self.assertTrue(v.validate(bad(
            lambda inv: inv["reference_ranges"][0].update(age_min_years=-1))))

    def test_non_empty_identity_fields_and_units(self):
        for field in ("name", "category", "specimen"):
            self.assertTrue(v.validate(bad(
                lambda inv, f=field: inv.update({f: "  "}))), field)
        self.assertTrue(v.validate(bad(lambda inv: inv.update(units=[]))))
        self.assertTrue(v.validate(bad(
            lambda inv: inv.update(units=["mmol/L", "mmol/L"]))))

    def test_unknown_keys_rejected_every_level(self):
        self.assertTrue(v.validate(bad(lambda inv: inv.update(extra=1))))
        self.assertTrue(v.validate(bad(
            lambda inv: inv["reference_ranges"][0].update(extra=1))))
        self.assertTrue(v.validate(bad(
            lambda inv: inv["reference_ranges"][0]["source"].update(extra=1))))
        registry = copy.deepcopy(GOOD)
        registry["extra"] = 1
        self.assertTrue(v.validate(registry))

    def test_one_sided_range_needs_rationale(self):
        def one_sided(inv):
            inv["reference_ranges"][0]["low"] = None
        self.assertTrue(v.validate(bad(one_sided)))

        def with_rationale(inv):
            rng = inv["reference_ranges"][0]
            rng["low"] = None
            rng["range_rationale"] = "Source states an upper limit only."
        self.assertEqual(v.validate(bad(with_rationale)), [])

        def no_bounds(inv):
            rng = inv["reference_ranges"][0]
            rng["low"] = rng["high"] = None
            rng["range_rationale"] = "No bound stated."
        self.assertTrue(v.validate(bad(no_bounds)))

    def test_source_date_must_be_real(self):
        self.assertTrue(v.validate(bad(
            lambda inv: inv["reference_ranges"][0]["source"].update(
                accessed="2026-02-30"))))


if __name__ == "__main__":
    unittest.main()
