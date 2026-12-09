#!/usr/bin/env python3
"""Unit tests for the v50 mind-tree audit rules (neg-context + dedupe)."""
import os
import sys
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
sys.path.insert(0, os.path.join(ROOT, "tools"))

import audit_v50_tree as audit


class NegContextTests(unittest.TestCase):
    def test_stop_class_governs_member(self):
        self.assertTrue(audit.neg_governs(
            audit.norm("Stop ACE inhibitor permanently"), "ace inhibitor"))

    def test_review_sglt2_medicines(self):
        self.assertTrue(audit.neg_governs(
            audit.norm("Review SGLT2-inhibitor and other diabetes medicines"),
            "sglt2 inhibitor"))

    def test_subject_first_precipitant(self):
        self.assertTrue(audit.neg_governs(
            audit.norm("SGLT2 inhibitor use can precipitate euglycaemic ketoacidosis"),
            "sglt2 inhibitor"))

    def test_avoid_routine_drug(self):
        self.assertTrue(audit.neg_governs(
            audit.norm("Avoid routine Morphine"), "morphine"))

    def test_unless_contraindicated_is_not_caution(self):
        self.assertFalse(audit.neg_governs(
            audit.norm("Give Aspirin unless truly contraindicated"), "aspirin"))

    def test_do_not_delay_is_not_caution(self):
        self.assertFalse(audit.neg_governs(
            audit.norm("Do not delay Adrenaline for tests"), "adrenaline"))

    def test_unrelated_avoid_object_is_not_caution(self):
        self.assertFalse(audit.neg_governs(
            audit.norm("Avoid irritants, topical corticosteroid preparations"),
            "corticosteroid"))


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


if __name__ == "__main__":
    unittest.main()
