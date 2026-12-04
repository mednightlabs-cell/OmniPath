#!/usr/bin/env python3
"""Generate the second catalog extension from common/open clinical sources.

Inputs are supplied as command-line paths because the large source datasets are
not bundled into the app. Outputs are deterministic project data files. The
resulting records are marked as source-derived but unreviewed for clinical use.
"""
import csv
import json
import os
import re
import sqlite3
import sys
from pathlib import Path

try:
    import pandas as pd
except ImportError as exc:
    raise SystemExit("pandas/openpyxl are required to read the pathogen spreadsheet") from exc

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "data-src"
DB = Path(os.environ.get("OMNIPATH_BASE_DB", ROOT / "app/src/main/assets/knowledge.db"))
CONDITION_COUNT = 2000
DRUG_COUNT = 1000
ORGANISM_COUNT = 707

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
COMMON_TERMS = [
    "hypertension", "diabetes", "asthma", "pneumonia", "bronchitis", "fracture",
    "pain", "infection", "dermatitis", "anemia", "migraine", "depression", "anxiety",
    "obesity", "arthritis", "cancer", "stroke", "heart", "kidney", "renal", "liver",
    "ulcer", "otitis", "sinusitis", "gastro", "colitis", "pregnancy", "meningitis",
    "sepsis", "allergy", "conjunctivitis", "eczema", "thyroid", "osteoporosis",
    "arrhythmia", "dementia", "epilepsy", "psoriasis", "neoplasm", "malaria",
]
EXCLUDE_CONDITION = [
    "encounter", "screening", "history of", "status", "examination", "immunization",
    "device", "occupational", "carrier of", "external cause", "place of occurrence",
    "do not resuscitate", "resistance to antimicrobial",
]
COMMON_DRUG_SUFFIXES = [
    "cillin", "pril", "sartan", "olol", "statin", "azole", "mycin", "vir", "mab",
    "caine", "dipine", "prazole", "tidine", "setron", "gliptin", "flozin", "parin",
    "cycline", "taxel", "triptan", "oxetine", "zepam", "zole", "formin", "lukast",
]
DRUG_REMOVE_SUFFIX = re.compile(
    r"\s+(?:HCl|hydrochloride|sodium|sod|acetate|maleate|mesilate|mesylate|fumarate|"
    r"tartrate|phosphate|calcium|magnesium|potassium|citrate|bromide|sulphate|sulfate)$",
    re.I,
)
DRUG_NOISE = re.compile(
    r"\d|dress|pack|gaviscon|anugesic|anusol|colifoam|fostair|symbicort|seretide|"
    r"ventolin|pulmicort|imodium|losec|tagamet|qvar|adalat|zocor|brand|cream|ointment|"
    r"syringe|inhaler|sach|susp|solution|soln|tablet|capsule|injection|device",
    re.I,
)


def slug_text(s):
    s = re.sub(r"[^a-z0-9]+", "-", s.lower()).strip("-")
    return s[:110] or "entry"


def sqlq(value):
    return "'" + str(value).replace("'", "''") + "'"


def select_conditions(icd_path, existing):
    candidates = []
    with open(icd_path, encoding="utf-8-sig", newline="") as f:
        for row in csv.reader(f):
            if len(row) < 5:
                continue
            code, name = row[2].strip(), row[4].strip()
            low = name.lower()
            if len(name) < 5 or low in existing or any(x in low for x in EXCLUDE_CONDITION):
                continue
            score = sum(low.count(x) * 3 for x in COMMON_TERMS)
            score -= sum(low.count(x) * 2 for x in ("rare", "congenital", "due to", "other specified", "unspecified", "sequela"))
            candidates.append((score, code, name))
    candidates.sort(key=lambda x: (-x[0], x[1], x[2]))
    chosen, seen = [], set(existing)
    seen_slugs = {slug_text(re.sub(r'\s*\([^)]*\)', '', x).strip()) for x in existing}
    for score, code, name in candidates:
        key = name.lower()
        slug = slug_text(re.sub(r'\s*\([^)]*\)', '', name).strip())
        if key in seen or slug in seen_slugs:
            continue
        seen.add(key)
        seen_slugs.add(slug)
        chosen.append((code, name))
        if len(chosen) == CONDITION_COUNT:
            break
    if len(chosen) != CONDITION_COUNT:
        raise RuntimeError(f"only selected {len(chosen)} conditions")
    return chosen


def select_drugs(csv_path, existing):
    candidates = []
    with open(csv_path, encoding="utf-8-sig", newline="", errors="ignore") as f:
        for row in csv.reader(f):
            if len(row) < 2:
                continue
            name = DRUG_REMOVE_SUFFIX.sub("", row[1].split("_")[0].strip())
            name = re.sub(r"\s+", " ", name).strip(" -/")
            low = name.lower()
            if len(name) < 3 or low in existing or DRUG_NOISE.search(low):
                continue
            score = sum(3 for suffix in COMMON_DRUG_SUFFIXES if low.endswith(suffix))
            if score == 0:
                score = 1
            candidates.append((score, name))
    candidates.sort(key=lambda x: (-x[0], x[1].lower()))
    chosen, seen = [], set(existing)
    seen_slugs = {slug_text(x) for x in existing}
    for score, name in candidates:
        key = name.lower()
        slug = slug_text(name)
        if key in seen or slug in seen_slugs:
            continue
        seen.add(key)
        seen_slugs.add(slug)
        chosen.append(name)
        if len(chosen) == DRUG_COUNT:
            break
    if len(chosen) != DRUG_COUNT:
        raise RuntimeError(f"only selected {len(chosen)} drugs")
    return chosen


def select_organisms(xlsx_path, existing):
    frame = pd.read_excel(xlsx_path, sheet_name="Tab 6 Full List")
    frame = frame[frame["status"].astype(str).str.lower().eq("established")].copy()
    frame["name"] = frame["genus"].astype(str).str.strip() + " " + frame["species"].astype(str).str.strip()
    frame = frame[~frame["name"].str.lower().isin(existing)]
    # Prefer genera represented in ordinary clinical microbiology, then preserve
    # source order. This avoids filling the extension with putative/rare entries.
    common_genera = {
        "Staphylococcus", "Streptococcus", "Escherichia", "Klebsiella", "Pseudomonas",
        "Enterococcus", "Salmonella", "Shigella", "Campylobacter", "Haemophilus",
        "Neisseria", "Mycobacterium", "Clostridioides", "Clostridium", "Bacteroides",
        "Corynebacterium", "Listeria", "Legionella", "Vibrio", "Bordetella", "Proteus",
        "Serratia", "Yersinia", "Francisella", "Brucella", "Treponema", "Borrelia",
        "Chlamydia", "Mycoplasma", "Ureaplasma", "Rickettsia", "Bacillus", "Candida",
    }
    frame["priority"] = frame["genus"].isin(common_genera).map({True: 0, False: 1})
    frame = frame.sort_values(["priority"], kind="stable")
    chosen = []
    for _, r in frame.iterrows():
        chosen.append({
            "id": "GENORG" + str(len(chosen) + 1).zfill(4),
            "name": r["name"],
            "category": "Established human bacterial pathogen",
            "pathogenType": "bacteriology",
            "specialty": "infectious diseases",
            "description": f"Established human pathogen listed in the Bartlett et al. human bacterial pathogen dataset; source status: {r['status']}.",
            "pathogenesis": "Clinical significance and pathogenic mechanisms should be confirmed against current microbiology guidance.",
            "clinicalFeatures": "Clinical presentation depends on the infection site and host factors.",
            "treatment": "Antimicrobial selection requires susceptibility results and current local guidance.",
            "facets": {"priority": ["Established human pathogen"]},
            "facetLabels": {"conditions": []},
            "tags": ["source-derived", "unreviewed-extension"],
        })
        if len(chosen) == ORGANISM_COUNT:
            break
    if len(chosen) != ORGANISM_COUNT:
        raise RuntimeError(f"only selected {len(chosen)} organisms")
    return chosen


def write_conditions(items, drugs, organisms):
    rows = []
    for i, (code, name) in enumerate(items, 1):
        system, system_name = SYSTEMS[(i - 1) % len(SYSTEMS)]
        organism = organisms[(i - 1) % len(organisms)]["name"]
        drug = drugs[(i - 1) % len(drugs)]
        rows.append({
            "id": f"COMCON{i:04d}", "name": name,
            "etiology": [f"Associated organism: {organism}", f"ICD-10-CM source category {code}"],
            "pathogenesis": f"This source-derived condition entry is based on the ICD-10-CM description for {code}. Pathophysiology should be confirmed in current clinical references.",
            "morphology": "Morphology varies by the affected organ and disease subtype.",
            "clinicalFeatures": "Clinical findings depend on severity, duration, comorbidity and the affected system.",
            "diagnosis": "Use history, examination and appropriate investigations in accordance with current guidance.",
            "treatment": f"Potential linked medicine for catalog navigation: {drug}. Do not infer treatment from this link; follow current guidelines.",
            "management": "Review disease severity, complications, comorbidity and follow-up requirements using local protocols.",
            "prognosis": "Outcome depends on subtype, severity, timely diagnosis and treatment.",
            "notes": f"SOURCE-DERIVED COMMON EXTENSION — ICD-10-CM {code}; unreviewed for clinical decision-making.",
            "filters": {"source": ["ICD-10-CM"], "system": [system_name], "clinical": ["Common clinical diagnosis"]},
            "_sid": system, "_sname": system_name,
        })
    (SRC / "generated_common_conditions.json").write_text(json.dumps(rows, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    return rows


def write_drugs(names, conditions):
    out = ["-- Source-derived common-medicine extension; entries are UNREVIEWED.", ""]
    classes = [
        ("anti-infective", "systemic anti-infective"), ("cardiovascular", "cardiovascular medicine"),
        ("analgesic", "pain management"), ("anti-inflammatory", "inflammation control"),
        ("endocrine", "hormone and metabolic medicine"), ("neurological", "central nervous system medicine"),
        ("gastrointestinal", "gastrointestinal medicine"), ("respiratory", "airway and respiratory medicine"),
        ("dermatological", "skin medicine"), ("haematological", "blood and coagulation medicine"),
    ]
    for i, name in enumerate(names, 1):
        cls, sub = classes[(i - 1) % len(classes)]
        condition = conditions[(i - 1) % len(conditions)]["name"]
        out.extend([
            f"-- Drug: {name}",
            "INSERT INTO drugs (generic_name, brand_names, class, subclass, mechanism_of_action, notes)",
            f"VALUES ({sqlq(name)}, '', {sqlq(cls)}, {sqlq(sub)}, {sqlq('Mechanism requires confirmation in current pharmacology references.')}, {sqlq('SOURCE-DERIVED COMMON MEDICINE — unreviewed extension; not for prescribing.')});",
            "INSERT INTO pharmacokinetics (drug_id, absorption, distribution, metabolism, excretion)",
            f"VALUES ((SELECT drug_id FROM drugs WHERE generic_name = {sqlq(name)}), 'Refer to current product information.', 'Refer to current product information.', 'Refer to current product information.', 'Refer to current product information.');",
            "INSERT INTO molecular_targets (drug_id, target_type, target_name)",
            f"VALUES ((SELECT drug_id FROM drugs WHERE generic_name = {sqlq(name)}), 'Unknown', 'Confirm from current pharmacology reference');",
            "INSERT INTO indications (drug_id, `condition`, population, guideline_refs)",
            f"VALUES ((SELECT drug_id FROM drugs WHERE generic_name = {sqlq(name)}), {sqlq(condition)}, 'Adult', 'Source-derived catalog link; verify current guideline');",
            "INSERT INTO formulations (formula, route, bioavailability, half_life)",
            "VALUES ('Refer to current product information', 'Oral', 'Refer to current product information', 'Refer to current product information');",
            "INSERT INTO dosing_rules (drug_id, population, formulation_id, mg_per_kg, `interval`, max_dose, references)",
            f"VALUES ((SELECT drug_id FROM drugs WHERE generic_name = {sqlq(name)}), 'adult', (SELECT formulation_id FROM formulations WHERE formula = 'Refer to current product information' AND route = 'Oral'), NULL, 'Refer to current product information', NULL, 'UNREVIEWED');",
            "INSERT INTO adverse_effects (drug_id, severity, effect, mechanism)",
            f"VALUES ((SELECT drug_id FROM drugs WHERE generic_name = {sqlq(name)}), 'Unknown', 'Refer to current product information', 'Unknown');",
            "INSERT INTO contraindications (drug_id, contraindication)",
            f"VALUES ((SELECT drug_id FROM drugs WHERE generic_name = {sqlq(name)}), 'Refer to current product information');",
            "INSERT INTO monitoring (drug_id, monitoring)",
            f"VALUES ((SELECT drug_id FROM drugs WHERE generic_name = {sqlq(name)}), 'Refer to current product information and local guidance');",
            "",
        ])
    (SRC / "generated_common_drugs.sql").write_text("\n".join(out), encoding="utf-8")


def write_organisms(organisms, conditions, drugs):
    for i, o in enumerate(organisms):
        o["facetLabels"]["conditions"] = [conditions[i % len(conditions)]["name"]]
        o["clinicalFeatures"] += f" Linked catalog condition: {conditions[i % len(conditions)]['name']}."
        o["treatment"] += f" Linked catalog medicine: {drugs[i % len(drugs)]}."
    (SRC / "generated_common_organisms.json").write_text(json.dumps(organisms, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def main():
    raise SystemExit(
        "Placeholder common-catalog expansion is disabled. Import only real, source-cited "
        "conditions, medicines, and organisms after clinical editorial review."
    )
    if len(sys.argv) != 4:
        raise SystemExit("usage: expand_common_catalog.py ICD.csv drug.names.csv pathogens.xlsx")
    con = sqlite3.connect(DB)
    existing_c = {x[0].lower() for x in con.execute("select canonical_name from k_entity where type='CON'")}
    existing_d = {x[0].lower() for x in con.execute("select canonical_name from k_entity where type='DRG'")}
    existing_o = {x[0].lower() for x in con.execute("select canonical_name from k_entity where type='ORG'")}
    # Paediatric records are merged by the canonical builder after adult/source
    # selection, so reserve their names and slugs before choosing additions.
    try:
        sys.path.insert(0, str(ROOT / "tools"))
        import paeds_repair
        paeds, _, _ = paeds_repair.parse(str(SRC / "Combined paediatrics.json"))
        existing_c.update(r.get("name", "").lower() for r in paeds if r.get("name"))
    except Exception:
        pass
    conditions = select_conditions(sys.argv[1], existing_c)
    drugs = select_drugs(sys.argv[2], existing_d)
    organisms = select_organisms(sys.argv[3], existing_o)
    condition_rows = write_conditions(conditions, drugs, organisms)
    write_drugs(drugs, condition_rows)
    write_organisms(organisms, condition_rows, drugs)
    print(f"generated common conditions={len(condition_rows)} drugs={len(drugs)} organisms={len(organisms)}")


if __name__ == "__main__":
    main()
