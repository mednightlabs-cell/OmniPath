package com.omnipath.app.clinical_tools

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

// Endocrine/metabolic, haematology/oncology and psychiatry score definitions (library extension D), split out of ClinicalScoreLibrary.kt in the v61 Phase 1 remainder (pure move, names and content unchanged).

// ═══════════ Library extension D (v28): 20 additional scores — endocrine & metabolic, haematology & oncology, psychiatry ═══════════

// Library extension D (v28): 20 additional scores across all systems, including three new groups
// (endocrine & metabolic, haematology & oncology, psychiatry). Thresholds are written from the published tools;
// verify against the original publication and local protocols before clinical use.

internal const val G_ENDO = "Endocrine & metabolic"
internal const val G_HAEM = "Haematology & oncology"
internal const val G_PSY = "Psychiatry"

private fun freq(title: String): ScoreInput =
    pk(title, "Not at all" to 0, "Several days" to 1, "More than half the days" to 2, "Nearly every day" to 3)

internal val scoresExtraD: List<ScoreDef> = listOf(
    // ───────── Emergency & critical care ─────────
    additive(
        G_EMERGENCY, "4AT delirium screen", "Rapid screen for delirium and cognitive impairment",
        listOf(
            pk("1 · Alertness", "Normal (fully alert, not agitated)" to 0, "Mild sleepiness for <10 s after waking, then normal" to 0, "Clearly abnormal" to 4),
            pk("2 · AMT4 (age, date of birth, place, current year)", "No mistakes" to 0, "1 mistake" to 1, "2 or more mistakes, or untestable" to 2),
            pk("3 · Attention: months of the year backwards", "7 or more months correct" to 0, "Starts but <7 months, or refuses" to 1, "Untestable (unwell, drowsy or inattentive)" to 2),
            pk("4 · Acute change or fluctuating course (past 2 weeks, still present in last 24 h)", "No" to 0, "Yes" to 4)
        ),
        "A positive screen is not a diagnosis: confirm with clinical assessment and look for the cause (infection, drugs, metabolic, retention, pain).", 12.0,
        interpret = bands(
            4.0 to "Score ≥4: possible delirium (with or without underlying cognitive impairment). Assess for delirium and treat the cause.",
            1.0 to "Score 1–3: possible cognitive impairment. Take a history and consider formal cognitive assessment; delirium is less likely but not excluded.",
            -1000.0 to "Score 0: delirium or severe cognitive impairment unlikely. Rescreen if the clinical picture changes."
        )
    ),

    // ───────── Cardiology ─────────
    additive(
        G_CARDIO, "ORBIT bleeding risk score", "Major bleeding risk in anticoagulated atrial fibrillation",
        listOf(
            ck("Haemoglobin <13 g/dL (men) or <12 g/dL (women), or history of anaemia (2)", 2.0),
            ck("Age ≥75 years"),
            ck("Bleeding history (GI, intracranial or other major bleed) (2)", 2.0),
            ck("Reduced renal function: eGFR <60 mL/min/1.73 m²"),
            ck("Treatment with an antiplatelet agent")
        ),
        "Use to find and correct modifiable risks; it should not by itself withhold anticoagulation. Compare with HAS-BLED in your local pathway.", 7.0,
        interpret = bands(
            4.0 to "High risk (4–7): about 8 major bleeds per 100 patient-years. Review modifiable factors closely.",
            3.0 to "Medium risk (3): about 4–5 major bleeds per 100 patient-years.",
            -1000.0 to "Low risk (0–2): about 2 major bleeds per 100 patient-years."
        )
    ),

    // ───────── Respiratory ─────────
    rule(
        G_RESP, "YEARS algorithm (pulmonary embolism)", "Adjusts the D-dimer threshold to pre-test probability",
        listOf(
            ck("Clinical signs of deep-vein thrombosis"),
            ck("Haemoptysis"),
            ck("Pulmonary embolism is the most likely diagnosis"),
            pk("D-dimer", "Below 500 ng/mL (0.5 mg/L FEU)" to 0, "500–999 ng/mL" to 1, "1000 ng/mL or above" to 2)
        ),
        "Not for haemodynamically unstable patients. Pregnancy needs an adapted pathway. Age-adjusted D-dimer is a separate strategy.",
        "YEARS items = count of the three clinical items. 0 items: PE excluded if D-dimer <1000 ng/mL. ≥1 item: PE excluded only if D-dimer <500 ng/mL. Otherwise image (CTPA)."
    ) { v ->
        val items = (v[0] + v[1] + v[2]).toInt()
        val dd = v[3].toInt()
        val excluded = if (items == 0) dd <= 1 else dd == 0
        val text = if (excluded) {
            "Pulmonary embolism is considered excluded by this algorithm without imaging."
        } else {
            "PE is not excluded: proceed to CT pulmonary angiography (or V/Q where appropriate)."
        }
        ScoreOutcome("YEARS items: $items", text)
    },
    rule(
        G_RESP, "GOLD COPD group (A, B, E)", "Initial assessment grouping for COPD treatment",
        listOf(
            pk("Exacerbations in the past year", "0–1 moderate exacerbations, none requiring admission" to 0, "≥2 moderate exacerbations, or ≥1 leading to hospital admission" to 1),
            pk("Symptom burden", "mMRC 0–1 or CAT <10" to 0, "mMRC ≥2 or CAT ≥10" to 1)
        ),
        "Spirometry (post-bronchodilator FEV₁/FVC <0.70) is required for the diagnosis; the group guides drug choice, not diagnosis.",
        "Group E if exacerbation risk is high. Otherwise group B if symptoms are high (mMRC ≥2 or CAT ≥10), else group A."
    ) { v ->
        when {
            v[0] == 1.0 -> ScoreOutcome("GOLD group E", "High exacerbation risk. Long-acting dual bronchodilator (LABA + LAMA) is the usual start; consider adding an inhaled corticosteroid if blood eosinophils are ≥300 cells/µL.")
            v[1] == 1.0 -> ScoreOutcome("GOLD group B", "More symptoms, lower exacerbation risk. Start a long-acting bronchodilator, usually LABA + LAMA.")
            else -> ScoreOutcome("GOLD group A", "Few symptoms and low exacerbation risk. A bronchodilator (short- or long-acting) is the usual start; review the response.")
        }
    },

    // ───────── Gastroenterology & liver ─────────
    rule(
        G_GI, "ALBI grade", "Liver function grade from albumin and bilirubin only",
        listOf(Num("Total bilirubin (µmol/L)"), Num("Albumin (g/L)")),
        "Validated mainly in hepatocellular carcinoma. Convert units first: bilirubin mg/dL × 17.1 = µmol/L; albumin g/dL × 10 = g/L.",
        "ALBI = 0.66 × log₁₀(bilirubin µmol/L) − 0.085 × albumin (g/L). Grade 1 ≤ −2.60; grade 2 > −2.60 to ≤ −1.39; grade 3 > −1.39."
    ) { v ->
        if (v[0] <= 0.0) {
            ScoreOutcome("Invalid bilirubin", "Bilirubin must be greater than zero.")
        } else {
            val albi = 0.66 * log10(v[0]) - 0.085 * v[1]
            val shown = Math.round(albi * 100) / 100.0
            val text = when {
                albi <= -2.60 -> "Grade 1: best liver function."
                albi <= -1.39 -> "Grade 2: intermediate liver function."
                else -> "Grade 3: poorest liver function; worse prognosis."
            }
            ScoreOutcome("ALBI score ${fmtScore(shown)}", text)
        }
    },
    additive(
        G_GI, "Oakland score", "Safe discharge in acute lower GI bleeding",
        listOf(
            pk("Age", "<40 years" to 0, "40–69 years" to 1, "≥70 years" to 2),
            pk("Sex", "Female" to 0, "Male" to 1),
            pk("Previous admission for lower GI bleeding", "No" to 0, "Yes" to 1),
            pk("Digital rectal examination", "No blood" to 0, "Blood present" to 1),
            pk("Heart rate (beats/min)", "<70" to 0, "70–89" to 1, "90–109" to 2, "≥110" to 3),
            pk("Systolic BP (mmHg)", "≥160" to 0, "130–159" to 2, "120–129" to 3, "90–119" to 4, "50–89" to 5),
            pk("Haemoglobin (g/L)", "≥150" to 0, "130–149" to 4, "110–129" to 8, "90–109" to 13, "70–89" to 17, "36–69" to 22)
        ),
        "Applies to adults with acute lower GI bleeding, not to haemodynamically unstable patients or suspected upper GI bleeding.", 35.0,
        interpret = bands(
            9.0 to "Score >8: not low risk. Admit or arrange inpatient assessment and investigation.",
            -1000.0 to "Score ≤8: about 95% probability of safe discharge. Outpatient investigation can be considered with safety-netting."
        )
    ),

    // ───────── Neurology ─────────
    additive(
        G_NEURO, "Cincinnati Prehospital Stroke Scale", "Rapid recognition of stroke",
        listOf(
            ck("Facial droop (one side of the face moves less)"),
            ck("Arm drift (one arm drifts down or falls when held out)"),
            ck("Abnormal speech (slurred, wrong words or unable to speak)")
        ),
        "A normal result does not exclude stroke (especially posterior circulation). Check glucose and record the last-known-well time.", 3.0,
        interpret = bands(
            1.0 to "At least one abnormal finding: suspected stroke. Activate the emergency stroke pathway and pre-alert the receiving hospital.",
            -1000.0 to "No abnormal finding: stroke is not excluded. Continue to assess if symptoms suggest it."
        )
    ),
    additive(
        G_NEURO, "Barthel Index", "Independence in activities of daily living",
        listOf(
            pk("Feeding", "Independent" to 10, "Needs help (cutting, spreading)" to 5, "Dependent" to 0),
            pk("Bathing", "Independent" to 5, "Dependent" to 0),
            pk("Grooming", "Independent" to 5, "Needs help" to 0),
            pk("Dressing", "Independent" to 10, "Needs help, does about half unaided" to 5, "Dependent" to 0),
            pk("Bowels", "Continent" to 10, "Occasional accident" to 5, "Incontinent" to 0),
            pk("Bladder", "Continent" to 10, "Occasional accident" to 5, "Incontinent" to 0),
            pk("Toilet use", "Independent" to 10, "Needs some help" to 5, "Dependent" to 0),
            pk("Transfers (bed to chair)", "Independent" to 15, "Minor help (verbal or physical)" to 10, "Major help, able to sit" to 5, "Unable" to 0),
            pk("Mobility on level surfaces", "Independent, may use an aid" to 15, "Walks with help of one person" to 10, "Independent in wheelchair" to 5, "Immobile" to 0),
            pk("Stairs", "Independent" to 10, "Needs help" to 5, "Unable" to 0)
        ),
        "Measures what the person does, not what they could do. Score from observation or a reliable informant.", 100.0,
        interpret = bands(
            100.0 to "100: independent in basic activities of daily living.",
            91.0 to "91–99: slight dependency.",
            61.0 to "61–90: moderate dependency.",
            21.0 to "21–60: severe dependency.",
            -1000.0 to "0–20: total dependency."
        )
    ),

    // ───────── Nephrology & urology ─────────
    classify(
        G_RENAL, "Bosniak classification (renal cysts)", "Malignancy risk of cystic renal masses on CT/MRI", "Category",
        listOf(
            Triple("I · Simple cyst", 1, "Benign: thin wall, no septa, calcification or enhancement. No follow-up needed."),
            Triple("II · Minimally complex", 2, "Benign: a few thin septa, fine calcification, or a small non-enhancing high-attenuation cyst. No follow-up needed."),
            Triple("IIF · Minimally complex, follow-up", 3, "Mostly benign but needs imaging follow-up: more septa, minimal thickening, or thicker calcification. Small malignancy risk."),
            Triple("III · Indeterminate", 4, "Thickened, irregular or enhancing walls or septa. About half are malignant: surgery or active surveillance per urology."),
            Triple("IV · Clearly malignant features", 5, "Enhancing soft-tissue component. Most are malignant: urological management, usually surgery.")
        ),
        "Version 2019 refines categories with MRI and CT criteria; confirm which version the radiology report uses."
    ),

    // ───────── Surgery (general) ─────────
    rule(
        G_SURG, "Charlson Comorbidity Index (age-adjusted)", "Comorbidity burden and estimated 10-year survival",
        listOf(
            ck("Myocardial infarction"), ck("Congestive heart failure"), ck("Peripheral vascular disease"), ck("Cerebrovascular disease (stroke or TIA)"),
            ck("Dementia"), ck("Chronic pulmonary disease"), ck("Connective tissue disease"), ck("Peptic ulcer disease"),
            ck("Mild liver disease"), ck("Diabetes without end-organ damage"),
            ck("Hemiplegia (2)", 2.0), ck("Moderate to severe renal disease (2)", 2.0), ck("Diabetes with end-organ damage (2)", 2.0),
            ck("Any tumour without metastasis (2)", 2.0), ck("Leukaemia (2)", 2.0), ck("Lymphoma (2)", 2.0),
            ck("Moderate to severe liver disease (3)", 3.0), ck("Metastatic solid tumour (6)", 6.0), ck("AIDS (6)", 6.0),
            pk("Age", "<50 years" to 0, "50–59 years" to 1, "60–69 years" to 2, "70–79 years" to 3, "80 years or older" to 4)
        ),
        "Count only the more severe item when two overlap (for example mild and severe liver disease, or the two diabetes items). Survival is a population estimate.",
        "Score = sum of comorbidity points + age points. Estimated 10-year survival = 0.983^(e^(0.9 × score)) × 100%."
    ) { v ->
        val score = v.sum()
        val survival = 0.983.pow(exp(0.9 * score)) * 100.0
        val text = "Estimated 10-year survival about ${String.format(java.util.Locale.US, "%.0f", survival)}%. Higher scores mean greater comorbidity burden and mortality risk."
        ScoreOutcome("Charlson index ${fmtScore(score)}", text)
    },

    // ───────── Obstetrics & gynaecology ─────────
    classify(
        G_OB, "PALM-COEIN (abnormal uterine bleeding)", "FIGO classification of causes of abnormal uterine bleeding", "Cause",
        listOf(
            Triple("P · Polyp", 1, "Structural. Endometrial or endocervical polyp on ultrasound or hysteroscopy; polypectomy if symptomatic."),
            Triple("A · Adenomyosis", 2, "Structural. Diagnosed by ultrasound or MRI; hormonal treatment or surgery."),
            Triple("L · Leiomyoma", 3, "Structural. Fibroids, classed by submucosal or other position; treatment depends on size, position and fertility wishes."),
            Triple("M · Malignancy and hyperplasia", 4, "Structural. Endometrial hyperplasia or cancer; needs histology and gynaecological oncology pathway."),
            Triple("C · Coagulopathy", 5, "Non-structural. Screen for bleeding disorders such as von Willebrand disease in heavy menstrual bleeding."),
            Triple("O · Ovulatory dysfunction", 6, "Non-structural. Irregular cycles from PCOS, thyroid disease, hyperprolactinaemia or perimenopause."),
            Triple("E · Endometrial", 7, "Non-structural. Primary endometrial disorder, diagnosed after other causes are excluded."),
            Triple("I · Iatrogenic", 8, "Non-structural. Caused by hormones, anticoagulants, copper IUD or other drugs."),
            Triple("N · Not yet classified", 9, "Cause not identified or rare (for example arteriovenous malformation, caesarean scar defect).")
        ),
        "More than one cause can coexist; investigate according to age, pregnancy status and risk of endometrial pathology."
    ),

    // ───────── Paediatrics ─────────
    rule(
        G_PAED, "PECARN head injury rule", "CT decision rule after minor head trauma in children",
        listOf(
            pk("Age group", "Under 2 years" to 0, "2 years or older" to 1),
            ck("GCS <15 or other signs of altered mental status (agitation, somnolence, slow responses, repetitive questioning)", 10.0),
            ck("Palpable skull fracture (under 2 y) or signs of basilar skull fracture (2 y or older)", 10.0),
            ck("Occipital, parietal or temporal scalp haematoma (under 2 y)"),
            ck("Loss of consciousness for 5 seconds or more"),
            ck("Severe mechanism of injury (fall >0.9 m under 2 y, >1.5 m 2 y or older; high-speed collision; unhelmeted cyclist or pedestrian struck; high-impact object)"),
            ck("Not acting normally per parent (under 2 y)"),
            ck("Vomiting (2 y or older)"),
            ck("Severe headache (2 y or older)")
        ),
        "For GCS 14–15 after blunt head trauma. Tick only the items that apply to the age group chosen. Does not apply to penetrating injury, known brain disease or suspected non-accidental injury.",
        "High risk if either predictor of the first group is present. Intermediate risk if any item of the second group is present. Otherwise very low risk."
    ) { v ->
        val high = v[1] + v[2] >= 10.0
        val intermediate = v.drop(3).sum() > 0.0
        when {
            high -> ScoreOutcome("High risk", "About 4% risk of clinically important brain injury. CT head is recommended.")
            intermediate -> ScoreOutcome("Intermediate risk", "About 1% risk. Choose observation or CT using clinician experience, multiple findings, worsening symptoms, age under 3 months and parental preference.")
            else -> ScoreOutcome("Very low risk", "Risk of clinically important brain injury below 0.05%. CT is not recommended; give head-injury advice.")
        }
    },

    // ───────── Infectious disease ─────────
    additive(
        G_ID, "ALT-70 (cellulitis)", "Separates cellulitis from pseudocellulitis in the lower limb",
        listOf(
            ck("Asymmetry: unilateral leg involvement (3)", 3.0),
            ck("Leukocytosis: white cells >10 ×10⁹/L"),
            ck("Tachycardia: heart rate >90 beats/min"),
            ck("Age 70 years or older (2)", 2.0)
        ),
        "Developed for emergency-department leg lesions; it supports, not replaces, examination and consideration of other diagnoses.", 7.0,
        interpret = bands(
            5.0 to "Score ≥5: cellulitis likely.",
            3.0 to "Score 3–4: intermediate. Consider cellulitis and pseudocellulitis (venous stasis dermatitis, contact dermatitis) and reassess.",
            -1000.0 to "Score ≤2: pseudocellulitis more likely. Look for stasis dermatitis, oedema or other causes."
        )
    ),

    // ───────── Trauma & burns ─────────
    rule(
        G_TRAUMA, "Baux score (burn mortality)", "Mortality estimate after burn injury",
        listOf(Num("Age (years)"), Num("Burn size (% total body surface area)"), ck("Inhalation injury (adds 17 in the revised Baux)", 17.0)),
        "Estimates population mortality only and does not guide individual treatment decisions. Count partial- and full-thickness burns, not simple erythema.",
        "Baux = age + %TBSA. Revised Baux = age + %TBSA + 17 if inhalation injury."
    ) { v ->
        val baux = v[0] + v[1]
        val revised = baux + v[2]
        val text = "Original Baux ${fmtScore(baux)}; revised Baux ${fmtScore(revised)}.\nA revised score near 110 corresponds to about 50% mortality; above about 140 survival is rare in most series."
        ScoreOutcome("Revised Baux ${fmtScore(revised)}", text)
    },

    // ───────── Endocrine & metabolic ─────────
    additive(
        G_ENDO, "Burch-Wartofsky score (thyroid storm)", "Likelihood of thyroid storm in thyrotoxicosis",
        listOf(
            pk("Temperature (°C)", "<37.2" to 0, "37.2–37.7" to 5, "37.8–38.2" to 10, "38.3–38.8" to 15, "38.9–39.4" to 20, "39.5–39.9" to 25, "≥40.0" to 30),
            pk("Central nervous system effects", "Absent" to 0, "Mild (agitation)" to 10, "Moderate (delirium, psychosis, extreme lethargy)" to 20, "Severe (seizure, coma)" to 30),
            pk("Gastrointestinal / hepatic dysfunction", "Absent" to 0, "Moderate (diarrhoea, nausea or vomiting, abdominal pain)" to 10, "Severe (unexplained jaundice)" to 20),
            pk("Heart rate (beats/min)", "<90" to 0, "90–109" to 5, "110–119" to 10, "120–129" to 15, "130–139" to 20, "≥140" to 25),
            pk("Congestive heart failure", "Absent" to 0, "Mild (pedal oedema)" to 5, "Moderate (bibasal crackles)" to 10, "Severe (pulmonary oedema)" to 15),
            ck("Atrial fibrillation present (10)", 10.0),
            ck("Precipitating event present (10)", 10.0)
        ),
        "A score cannot replace clinical judgement. Treat suspected storm as an emergency with endocrine and critical-care input.", 140.0,
        interpret = bands(
            45.0 to "Score ≥45: highly suggestive of thyroid storm. Treat urgently.",
            25.0 to "Score 25–44: suggests impending storm. Close monitoring and early treatment.",
            -1000.0 to "Score <25: thyroid storm unlikely."
        )
    ),
    additive(
        G_ENDO, "FINDRISC (diabetes risk)", "10-year risk of developing type 2 diabetes",
        listOf(
            pk("Age", "<45 years" to 0, "45–54 years" to 2, "55–64 years" to 3, ">64 years" to 4),
            pk("Body mass index", "<25 kg/m²" to 0, "25–30 kg/m²" to 1, ">30 kg/m²" to 3),
            pk("Waist circumference", "Men <94 cm, women <80 cm" to 0, "Men 94–102 cm, women 80–88 cm" to 3, "Men >102 cm, women >88 cm" to 4),
            ck("Physical activity under 30 minutes daily (2)", 2.0),
            ck("Does not eat vegetables, fruit or berries every day"),
            ck("Takes or has taken antihypertensive medication (2)", 2.0),
            ck("Previously found to have high blood glucose (5)", 5.0),
            pk("Family history of diabetes", "None" to 0, "Second-degree relative (grandparent, aunt, uncle, cousin)" to 3, "First-degree relative (parent, sibling, child)" to 5)
        ),
        "For adults without known diabetes. A high score prompts glucose testing and lifestyle support.", 26.0,
        interpret = bands(
            21.0 to "Score >20: very high risk (about 1 in 2 develop diabetes in 10 years). Test glucose and start intensive prevention.",
            15.0 to "Score 15–20: high risk (about 1 in 3). Test glucose and start lifestyle intervention.",
            12.0 to "Score 12–14: moderate risk (about 1 in 6). Lifestyle advice; consider testing.",
            7.0 to "Score 7–11: slightly elevated risk (about 1 in 25). Lifestyle advice.",
            -1000.0 to "Score <7: low risk (about 1 in 100)."
        )
    ),

    // ───────── Haematology & oncology ─────────
    additive(
        G_HAEM, "4Ts score (heparin-induced thrombocytopenia)", "Pre-test probability of HIT",
        listOf(
            pk("Thrombocytopenia", "Fall >50% and nadir ≥20 ×10⁹/L" to 2, "Fall 30–50%, or nadir 10–19 ×10⁹/L" to 1, "Fall <30%, or nadir <10 ×10⁹/L" to 0),
            pk("Timing of platelet fall", "Day 5–10, or ≤1 day with heparin exposure in the past 30 days" to 2, "Unclear, after day 10, or ≤1 day with exposure 30–100 days ago" to 1, "Fall ≤4 days without recent exposure" to 0),
            pk("Thrombosis or other sequelae", "New thrombosis, skin necrosis, or acute reaction after IV heparin" to 2, "Progressive or recurrent thrombosis, non-necrotising skin lesion, or suspected thrombosis" to 1, "None" to 0),
            pk("oTher causes of thrombocytopenia", "None apparent" to 2, "Possible" to 1, "Definite" to 0)
        ),
        "A low score has a high negative predictive value. Intermediate and high scores need an immunoassay and often stopping heparin with a non-heparin anticoagulant.", 8.0,
        interpret = bands(
            6.0 to "High probability (6–8): about 64% have HIT. Stop heparin, start a non-heparin anticoagulant and send an immunoassay.",
            4.0 to "Intermediate probability (4–5): about 14%. Send an immunoassay and consider stopping heparin.",
            -1000.0 to "Low probability (0–3): under 1%. HIT is unlikely; look for another cause."
        )
    ),
    classify(
        G_HAEM, "ECOG performance status", "Functional status in cancer care", "ECOG grade",
        listOf(
            Triple("0 · Fully active", 0, "Able to carry on all pre-disease activity without restriction (Karnofsky about 100)."),
            Triple("1 · Restricted in strenuous activity", 1, "Ambulatory and able to do light or sedentary work (Karnofsky 80–90)."),
            Triple("2 · Ambulatory, cannot work", 2, "Capable of all self-care; up and about for more than half of waking hours (Karnofsky 60–70)."),
            Triple("3 · Limited self-care", 3, "In bed or chair for more than half of waking hours (Karnofsky 40–50)."),
            Triple("4 · Completely disabled", 4, "Cannot carry out any self-care; totally confined to bed or chair (Karnofsky 10–30)."),
            Triple("5 · Dead", 5, "Death.")
        ),
        "Most trials and treatment pathways use ECOG 0–2 as the usual eligibility range; interpret together with the whole clinical picture."
    ),

    // ───────── Psychiatry ─────────
    additive(
        G_PSY, "PHQ-9 (depression)", "Screening and severity of depression over the past 2 weeks",
        listOf(
            freq("1 · Little interest or pleasure in doing things"),
            freq("2 · Feeling down, depressed or hopeless"),
            freq("3 · Trouble falling or staying asleep, or sleeping too much"),
            freq("4 · Feeling tired or having little energy"),
            freq("5 · Poor appetite or overeating"),
            freq("6 · Feeling bad about yourself, or that you are a failure or have let yourself or your family down"),
            freq("7 · Trouble concentrating on things"),
            freq("8 · Moving or speaking slowly, or being fidgety or restless"),
            freq("9 · Thoughts that you would be better off dead, or of hurting yourself")
        ),
        "A screening score is not a diagnosis. Any positive answer to item 9 needs a direct clinical conversation about safety, whatever the total.", 27.0,
        interpret = bands(
            20.0 to "20–27: severe depressive symptoms. Active treatment and specialist input; assess risk.",
            15.0 to "15–19: moderately severe. Active treatment with medication and/or psychotherapy.",
            10.0 to "10–14: moderate. Treatment plan, counselling or medication; follow up.",
            5.0 to "5–9: mild. Watchful waiting and repeat; consider counselling.",
            -1000.0 to "0–4: minimal or no depressive symptoms."
        )
    ),
    additive(
        G_PSY, "GAD-7 (anxiety)", "Screening and severity of generalised anxiety over the past 2 weeks",
        listOf(
            freq("1 · Feeling nervous, anxious or on edge"),
            freq("2 · Not being able to stop or control worrying"),
            freq("3 · Worrying too much about different things"),
            freq("4 · Trouble relaxing"),
            freq("5 · Being so restless that it is hard to sit still"),
            freq("6 · Becoming easily annoyed or irritable"),
            freq("7 · Feeling afraid, as if something awful might happen")
        ),
        "A screening score is not a diagnosis; a score of 10 or more is the usual cut-off for further evaluation.", 21.0,
        interpret = bands(
            15.0 to "15–21: severe anxiety. Active treatment and specialist assessment.",
            10.0 to "10–14: moderate anxiety. Further evaluation and treatment likely to be needed.",
            5.0 to "5–9: mild anxiety. Monitor and consider support.",
            -1000.0 to "0–4: minimal anxiety."
        )
    )
)
