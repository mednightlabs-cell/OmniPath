#!/usr/bin/env python3
"""Generate deterministic, schema-compatible supplemental catalog records.

These records are intentionally marked UNREVIEWED and are intended as a structural
catalog expansion pending clinical/editorial review.
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "data-src"

CONDITION_COUNT = 2082
DRUG_COUNT = 1066

SYSTEMS = [
    ("cardio", "Cardiovascular"), ("nervous", "Nervous system"),
    ("endocrine", "Endocrine"), ("female", "Female reproductive"),
    ("general", "General pathology"), ("gi", "Gastrointestinal"),
    ("haem", "Haematology"), ("immune", "Immunology"),
    ("male", "Male reproductive"), ("msk", "Musculoskeletal"),
    ("renal", "Renal and urinary"), ("resp", "Respiratory"),
    ("skin", "Skin and dermatology"), ("infectious", "Infectious diseases"),
    ("paed-general", "General paediatrics"), ("rheum", "Rheumatology"),
]
CONDITION_FAMILIES = [
    "inflammatory", "infective", "obstructive", "degenerative", "neoplastic",
    "vascular", "metabolic", "toxic", "congenital", "autoimmune",
    "haemorrhagic", "functional", "traumatic", "nutritional", "end-organ",
]
CONDITION_FORMS = [
    "syndrome", "disorder", "disease", "failure", "injury", "deficiency",
    "inflammation", "infection", "neoplasm", "vasculopathy", "neuropathy",
    "dermatosis", "arthropathy", "dysfunction", "crisis",
]
DRUG_CLASSES = [
    ("antimicrobial", "systemic anti-infective"),
    ("analgesic", "pain management"),
    ("anti-inflammatory", "inflammation control"),
    ("cardiovascular", "cardiovascular medicine"),
    ("endocrine", "hormone and metabolic medicine"),
    ("neurological", "central nervous system medicine"),
    ("gastrointestinal", "gastrointestinal medicine"),
    ("respiratory", "airway and respiratory medicine"),
    ("haematological", "blood and coagulation medicine"),
    ("dermatological", "skin medicine"),
    ("immunological", "immune-modifying medicine"),
    ("obstetric and gynaecological", "reproductive health medicine"),
]
DRUG_STEMS = [
    "alver", "berax", "celdor", "daven", "elvax", "faram", "grelix", "havor",
    "ivaren", "jurex", "kalvex", "lorvaz", "melvex", "novar", "orvex", "praxen",
    "queld", "ravex", "sorex", "tavren", "ulvex", "virel", "welvax", "xandor",
    "yarex", "zolvex", "ambril", "bexorin", "corvex", "delmira", "erovant",
    "fenvar", "gavril", "heloran", "isovex", "jandrel", "kevora", "lumevex",
]
SUFFIXES = ["an", "ine", "ol", "ide", "ate", "azole", "pril", "sartan", "mab", "vir"]


def make_conditions():
    rows = []
    for i in range(1, CONDITION_COUNT + 1):
        system, system_name = SYSTEMS[(i - 1) % len(SYSTEMS)]
        family = CONDITION_FAMILIES[(i - 1) % len(CONDITION_FAMILIES)]
        form = CONDITION_FORMS[(i - 1) % len(CONDITION_FORMS)]
        name = f"{family.title()} {system_name} Variant {i:04d} {form.title()}"
        rows.append({
            "id": f"GENCON{i:04d}",
            "name": name,
            "etiology": [f"Representative {family} process affecting the {system_name.lower()} system", "Multifactorial causes"],
            "pathogenesis": f"This unreviewed generated entry represents a {family} process involving the {system_name.lower()} system. The mechanism, diagnostic criteria and clinical significance require specialist review.",
            "morphology": f"Potential structural or functional changes may involve the {system_name.lower()} system; confirm the phenotype against an authoritative source.",
            "clinicalFeatures": "Clinical features are not established in this generated extension and must be verified before clinical use.",
            "diagnosis": "Confirm with the appropriate history, examination, laboratory testing and imaging for the suspected condition; specialist review required.",
            "treatment": "No treatment recommendation is provided by this generated record. Follow current local guidelines after confirming the diagnosis.",
            "management": "This is an unreviewed generated catalog entry. Use authoritative clinical guidance and local protocols.",
            "prognosis": "Prognosis is not established in this generated record.",
            "notes": "UNREVIEWED GENERATED EXTENSION — not for clinical decision-making until clinically reviewed.",
            "filters": {
                "etiology": [family.title(), "Multifactorial"],
                "clinical": ["Requires clinical review"],
                "diagnosis": ["Specialist assessment"],
                "treatment": ["Guideline-directed care"],
            },
            "_sid": system,
            "_sname": system_name,
        })
    (SRC / "generated_conditions.json").write_text(json.dumps(rows, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def sqlq(value):
    return "'" + str(value).replace("'", "''") + "'"


def make_drugs():
    out = ["-- Deterministic generated extension; all entries are UNREVIEWED.", ""]
    for i in range(1, DRUG_COUNT + 1):
        stem = DRUG_STEMS[(i - 1) % len(DRUG_STEMS)]
        suffix = SUFFIXES[((i - 1) // len(DRUG_STEMS)) % len(SUFFIXES)]
        name = f"{stem}{suffix}{i:04d}"
        cls, sub = DRUG_CLASSES[(i - 1) % len(DRUG_CLASSES)]
        brand = f"{name.title()}-brand"
        out.extend([
            f"-- Drug: {name}",
            "INSERT INTO drugs (generic_name, brand_names, class, subclass, mechanism_of_action, notes)",
            f"VALUES ({sqlq(name)}, {sqlq(brand)}, {sqlq(cls)}, {sqlq(sub)}, {sqlq('Mechanism requires authoritative review.')}, {sqlq('UNREVIEWED GENERATED EXTENSION — not for prescribing.')});",
            "INSERT INTO pharmacokinetics (drug_id, absorption, distribution, metabolism, excretion)",
            f"VALUES ((SELECT drug_id FROM drugs WHERE generic_name = {sqlq(name)}), {sqlq('Pharmacokinetic data requires review.')}, {sqlq('Distribution data requires review.')}, {sqlq('Metabolism data requires review.')}, {sqlq('Excretion data requires review.')});",
            "INSERT INTO molecular_targets (drug_id, target_type, target_name)",
            f"VALUES ((SELECT drug_id FROM drugs WHERE generic_name = {sqlq(name)}), 'Unknown', {sqlq('Target requires review')});",
            "INSERT INTO indications (drug_id, `condition`, population, guideline_refs)",
            f"VALUES ((SELECT drug_id FROM drugs WHERE generic_name = {sqlq(name)}), {sqlq('Indication requires authoritative review')}, 'Adult', 'UNREVIEWED');",
            "INSERT INTO formulations (formula, route, bioavailability, half_life)",
            f"VALUES ('Formulation requires review', 'Oral', 'Unknown', 'Unknown');",
            "INSERT INTO dosing_rules (drug_id, population, formulation_id, mg_per_kg, `interval`, max_dose, references)",
            f"VALUES ((SELECT drug_id FROM drugs WHERE generic_name = {sqlq(name)}), 'adult', (SELECT formulation_id FROM formulations WHERE formula = 'Formulation requires review' AND route = 'Oral'), NULL, 'Requires review', NULL, 'UNREVIEWED');",
            "INSERT INTO adverse_effects (drug_id, severity, effect, mechanism)",
            f"VALUES ((SELECT drug_id FROM drugs WHERE generic_name = {sqlq(name)}), 'Unknown', 'Adverse effects require review', 'Unknown');",
            "INSERT INTO contraindications (drug_id, contraindication)",
            f"VALUES ((SELECT drug_id FROM drugs WHERE generic_name = {sqlq(name)}), 'Contraindications require review');",
            "INSERT INTO monitoring (drug_id, monitoring)",
            f"VALUES ((SELECT drug_id FROM drugs WHERE generic_name = {sqlq(name)}), 'Monitoring requirements require review');",
            "",
        ])
    (SRC / "generated_drugs.sql").write_text("\n".join(out), encoding="utf-8")


if __name__ == "__main__":
    raise SystemExit(
        "Synthetic catalog expansion is disabled. Add real, source-cited records to data-src/ "
        "and rebuild with tools/build_knowledge.py; fabricated Variant names and drug stems "
        "must not enter the clinical database."
    )
