#!/usr/bin/env python3
"""Unit tests for the v51 AKI-style mind-tree audit rules."""
import os
import sys
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
sys.path.insert(0, os.path.join(ROOT, "tools"))

import audit_v51_tree as audit


class CanonicalTests(unittest.TestCase):
    def test_canonical_order_starts_with_definition(self):
        self.assertEqual(audit.CANONICAL[0], "Definition")
        self.assertEqual(audit.CANONICAL[-1], "Your path")
        self.assertEqual(
            audit.CANONICAL,
            ["Definition", "Causes", "Pathophysiology", "Clinical assessment",
             "Investigations", "Management", "Complications",
             "Recovery & follow-up", "Your path"])


class DefinitionStepTests(unittest.TestCase):
    def test_staging_and_classification_move_to_definition(self):
        self.assertTrue(audit.is_definition_step("FIGO staging"))
        self.assertTrue(audit.is_definition_step("ECG pattern classification"))
        self.assertTrue(audit.is_definition_step("Severity grading of disease"))
        self.assertEqual(audit.definition_lane("FIGO staging"), "Staging")
        self.assertEqual(audit.definition_lane("Disease classification"), "Classification")

    def test_differential_and_plain_criteria_stay_in_investigations(self):
        self.assertFalse(audit.is_definition_step("Differential diagnosis includes subtypes"))
        self.assertFalse(audit.is_definition_step("Jones criteria"))


class InvestigationGroupTests(unittest.TestCase):
    def test_lanes(self):
        self.assertEqual(audit.investigation_group("Biopsy", "gold_standard"), "Gold standard")
        self.assertEqual(audit.investigation_group("Serial lactate"), "Immediate / serial")
        self.assertEqual(audit.investigation_group("Full blood count"), "Laboratory & blood")
        self.assertEqual(audit.investigation_group("Urinalysis"), "Urine")
        self.assertEqual(audit.investigation_group("CT abdomen"), "Imaging")
        self.assertEqual(audit.investigation_group("Jones criteria"), "Criteria and scores")
        self.assertEqual(audit.investigation_group("Differential diagnosis"), "Differentials")
        self.assertEqual(audit.investigation_group("Echocardiography"), "Imaging")
        self.assertEqual(audit.investigation_group("ECG"), "Targeted tests")


class NonMedicalLaneTests(unittest.TestCase):
    def test_named_by_entailment_never_non_medical(self):
        self.assertEqual(
            audit.non_medical_lane("Surgery & procedures", "surgical"), "Surgical")
        self.assertEqual(
            audit.non_medical_lane("Catheter drainage", "interventional"),
            "Procedural / interventional")
        self.assertEqual(
            audit.non_medical_lane("Fluids & electrolytes", "fluid"),
            "Fluids & electrolytes")
        self.assertEqual(
            audit.non_medical_lane("Vaccination & prophylaxis", "vaccine"),
            "Prophylaxis / prevention")
        for title, category in [("General measures", "general"),
                                ("Supportive care", "supportive"),
                                ("Nutrition", "nutrition"), ("", "")]:
            self.assertNotEqual(audit.non_medical_lane(title, category), "Non-medical")


class NegContextTests(unittest.TestCase):
    def test_stop_class_governs_member(self):
        self.assertTrue(audit.neg_governs(
            audit.norm("Stop ACE inhibitor permanently"), "ace inhibitor"))

    def test_subject_first_precipitant(self):
        self.assertTrue(audit.neg_governs(
            audit.norm("SGLT2 inhibitor use can precipitate euglycaemic ketoacidosis"),
            "sglt2 inhibitor"))

    def test_unless_contraindicated_is_not_caution(self):
        self.assertFalse(audit.neg_governs(
            audit.norm("Give Aspirin unless truly contraindicated"), "aspirin"))


class DedupeTests(unittest.TestCase):
    def test_field_labels_and_self_duplicates_dropped(self):
        branches = [
            audit.Branch("Drug", "Oral 500 mg", [
                audit.Branch("Route", "Oral"),
                audit.Branch("Drug", "Oral 500 mg"),
                audit.Branch("Monitor", "Monitor renal function"),
            ]),
            audit.Branch("Drug", "Oral 500 mg"),
        ]
        cleaned = audit.clean_branches("Options", "", branches, "Test condition")
        self.assertEqual([b.label for b in cleaned], ["Drug"])
        self.assertEqual([b.label for b in cleaned[0].subs], ["Monitor"])

    def test_lane_repeating_stage_title_kept_when_it_has_subs(self):
        branches = [audit.Branch("Causes", "", [audit.Branch("Infection", "Stored cause")])]
        cleaned = audit.clean_branches("Causes", "", branches, "Test condition")
        self.assertEqual([b.label for b in cleaned], ["Causes"])

    def test_repeated_lane_merges_subs(self):
        branches = [
            audit.Branch("Penicillin", "", [audit.Branch("Amoxicillin", "Oral")]),
            audit.Branch("Penicillin", "", [audit.Branch("Co-amoxiclav", "Oral")]),
        ]
        cleaned = audit.clean_branches("Management pathway", "", branches, "Test condition")
        self.assertEqual(len(cleaned), 1)
        self.assertEqual([b.label for b in cleaned[0].subs],
                         ["Amoxicillin", "Co-amoxiclav"])


if __name__ == "__main__":
    unittest.main()
