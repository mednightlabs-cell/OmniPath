package com.omnipath.app.clinical_tools

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

// Neurology, nephrology & urology, surgery and obstetrics score definitions, split out of ClinicalScoreLibrary.kt in the v61 Phase 1 remainder (pure move, names and content unchanged).

// ═══════════ Library extension B: neurology, nephrology & urology, surgery, obstetrics ═══════════

// Library extension B: neurology, nephrology & urology, surgery, obstetrics (10 each).

private fun ipss(title: String): ScoreInput = pk(
    title, "0 · Not at all" to 0, "1 · Less than 1 in 5 times" to 1, "2 · Less than half the time" to 2,
    "3 · About half the time" to 3, "4 · More than half the time" to 4, "5 · Almost always" to 5
)

internal val scoresNeuroRenal: List<ScoreDef> = listOf(
    // ───────── Neurology ─────────
    classify(
        G_NEURO, "Modified Rankin Scale", "Functional outcome after stroke", "Level of disability",
        listOf(
            Triple("0 · No symptoms", 0, "No symptoms at all. Good outcome."),
            Triple("1 · No significant disability", 1, "Able to carry out all usual activities despite some symptoms. Good outcome."),
            Triple("2 · Slight disability", 2, "Unable to do all previous activities but looks after own affairs without help. Good outcome (independent)."),
            Triple("3 · Moderate disability", 3, "Needs some help but walks without assistance. Dependent."),
            Triple("4 · Moderately severe disability", 4, "Unable to walk or attend to bodily needs without assistance. Dependent."),
            Triple("5 · Severe disability", 5, "Bedridden, incontinent, needs constant nursing care."),
            Triple("6 · Dead", 6, "Death.")
        ),
        "mRS 0–2 is usually defined as a favourable functional outcome in stroke trials."
    ),
    classify(
        G_NEURO, "Hunt and Hess grade", "Clinical severity of subarachnoid haemorrhage", "Clinical findings",
        listOf(
            Triple("Grade 1 · Asymptomatic or mild headache", 1, "Slight nuchal rigidity possible. Good-grade SAH; early aneurysm securing."),
            Triple("Grade 2 · Moderate to severe headache", 2, "Nuchal rigidity, no deficit apart from cranial nerve palsy. Good grade."),
            Triple("Grade 3 · Drowsy, confused, mild focal deficit", 3, "Good-to-intermediate grade; early treatment."),
            Triple("Grade 4 · Stupor, moderate-severe hemiparesis", 4, "Poor grade; higher mortality, neurocritical care."),
            Triple("Grade 5 · Deep coma, decerebrate", 5, "Poor grade; very high mortality.")
        ),
        "Higher grades are associated with worse outcome and more delayed cerebral ischaemia."
    ),
    classify(
        G_NEURO, "WFNS SAH grade", "Subarachnoid haemorrhage grading by GCS and motor deficit", "GCS and focal deficit",
        listOf(
            Triple("Grade I · GCS 15", 1, "Good grade."),
            Triple("Grade II · GCS 13–14, no deficit", 2, "Good grade."),
            Triple("Grade III · GCS 13–14, with focal deficit", 3, "Intermediate."),
            Triple("Grade IV · GCS 7–12", 4, "Poor grade."),
            Triple("Grade V · GCS 3–6", 5, "Poor grade; very high mortality.")
        ),
        "Grades I–III are generally considered good grade."
    ),
    classify(
        G_NEURO, "Modified Fisher scale", "CT appearance of SAH and vasospasm risk", "CT findings",
        listOf(
            Triple("Grade 0 · No SAH or IVH", 0, "Symptomatic vasospasm risk about 0%."),
            Triple("Grade 1 · Minimal or thin SAH, no bilateral IVH", 1, "Vasospasm risk about 24%."),
            Triple("Grade 2 · Minimal or thin SAH with bilateral IVH", 2, "Vasospasm risk about 33%."),
            Triple("Grade 3 · Thick SAH, no bilateral IVH", 3, "Vasospasm risk about 33%."),
            Triple("Grade 4 · Thick SAH with bilateral IVH", 4, "Vasospasm risk about 40%.")
        ),
        "Thick SAH means a clot ≥1 mm thick. Use with nimodipine and monitoring protocols."
    ),
    rule(
        G_NEURO, "ICH score", "30-day mortality after intracerebral haemorrhage",
        listOf(
            pk("Glasgow Coma Scale", "13–15" to 0, "5–12" to 1, "3–4" to 2),
            pk("ICH volume", "<30 mL" to 0, "≥30 mL" to 1),
            ck("Intraventricular haemorrhage"), ck("Infratentorial origin"), ck("Age ≥80 years")
        ),
        "Avoid using the score alone to limit care early (self-fulfilling prophecy).",
        "Score = GCS points (0–2) + volume (0–1) + IVH (1) + infratentorial (1) + age ≥80 (1)."
    ) { v ->
        val t = v.sum()
        val m = listOf(0, 13, 26, 72, 97, 100, 100)[t.toInt().coerceIn(0, 6)]
        ScoreOutcome("ICH score ${fmtScore(t)} / 6", "Estimated 30-day mortality about $m% (original cohort; contemporary outcomes are better).")
    },
    rule(
        G_NEURO, "Ottawa SAH rule", "Rule-out of subarachnoid haemorrhage in acute headache",
        listOf(
            ck("Age ≥40 years"), ck("Neck pain or stiffness"), ck("Witnessed loss of consciousness"), ck("Onset during exertion"),
            ck("Thunderclap headache (instantly peaking)"), ck("Limited neck flexion on examination")
        ),
        "For alert adults with new severe non-traumatic headache peaking within one hour. Not for recurrent headaches, neuro deficits or known aneurysm.",
        "Any criterion present = investigate for SAH."
    ) { v ->
        val n = v.sum()
        if (n >= 1) ScoreOutcome("Investigate for SAH", "At least one criterion present: CT head (within 6 h is highly sensitive) ± lumbar puncture or CT angiography per local pathway.")
        else ScoreOutcome("Rule negative", "No criteria present: SAH ruled out by this rule (sensitivity about 100%, specificity about 15%).")
    },
    rule(
        G_NEURO, "MMSE", "Mini-Mental State Examination",
        listOf(Num("Total score (0–30)")),
        "Education, language and age affect results. Use MoCA for milder impairment.",
        "Total of the 30-point MMSE (orientation 10, registration 3, attention 5, recall 3, language 9)."
    ) { v ->
        val t = v[0]
        if (t < 0 || t > 30) ScoreOutcome("Enter 0–30", "The MMSE total ranges from 0 to 30.")
        else {
            val text = when {
                t >= 24 -> "No cognitive impairment (24–30), adjusting for education."
                t >= 19 -> "Mild cognitive impairment (19–23)."
                t >= 10 -> "Moderate impairment (10–18)."
                else -> "Severe impairment (<10)."
            }
            ScoreOutcome("MMSE ${fmtScore(t)} / 30", text)
        }
    },
    rule(
        G_NEURO, "MoCA", "Montreal Cognitive Assessment",
        listOf(Num("Raw total (0–30)"), ck("12 years of education or less (+1)")),
        "More sensitive than MMSE for mild cognitive impairment. Use the official forms and training.",
        "Adjusted score = raw total + 1 if ≤12 years of education (maximum 30)."
    ) { v ->
        val t = minOf(30.0, v[0] + v[1])
        if (v[0] < 0 || v[0] > 30) ScoreOutcome("Enter 0–30", "The MoCA total ranges from 0 to 30.")
        else {
            val text = when {
                t >= 26 -> "Normal (≥26)."
                t >= 18 -> "Mild cognitive impairment (18–25)."
                t >= 10 -> "Moderate impairment (10–17)."
                else -> "Severe impairment (<10)."
            }
            ScoreOutcome("MoCA ${fmtScore(t)} / 30", text)
        }
    },
    classify(
        G_NEURO, "Hoehn and Yahr stage", "Parkinson's disease progression", "Clinical stage",
        listOf(
            Triple("Stage 1 · Unilateral", 1, "Unilateral involvement only; minimal or no functional impairment."),
            Triple("Stage 2 · Bilateral, no balance impairment", 2, "Bilateral or midline involvement without impaired balance."),
            Triple("Stage 3 · Postural instability", 3, "Mild to moderate bilateral disease; physically independent."),
            Triple("Stage 4 · Severe disability", 4, "Still able to walk or stand unassisted."),
            Triple("Stage 5 · Wheelchair or bedridden", 5, "Needs help unless aided.")
        ),
        "Stages 1–2 early disease; 3 mid-stage; 4–5 advanced."
    ),
    additive(
        G_NEURO, "Hachinski ischaemic score", "Vascular versus degenerative dementia",
        listOf(
            ck("Abrupt onset (2 points)", 2.0), ck("Stepwise deterioration"), ck("Fluctuating course (2 points)", 2.0), ck("Nocturnal confusion"),
            ck("Relative preservation of personality"), ck("Depression"), ck("Somatic complaints"), ck("Emotional incontinence"),
            ck("History of hypertension"), ck("History of strokes (2 points)", 2.0), ck("Evidence of associated atherosclerosis"),
            ck("Focal neurological symptoms (2 points)", 2.0), ck("Focal neurological signs (2 points)", 2.0)
        ),
        "Supports, not replaces, imaging and clinical diagnosis.", 18.0,
        interpret = bands(7.0 to "≥7: vascular (multi-infarct) dementia likely.", 5.0 to "5–6: mixed or indeterminate.", -1000.0 to "≤4: primary degenerative (Alzheimer-type) dementia more likely.")
    ),

    // ───────── Nephrology & urology ─────────
    rule(
        G_RENAL, "KDIGO CKD risk", "CKD prognosis heat map (GFR and albuminuria category)",
        listOf(
            pk("GFR category (mL/min/1.73 m²)", "G1 · ≥90" to 1, "G2 · 60–89" to 2, "G3a · 45–59" to 3, "G3b · 30–44" to 4, "G4 · 15–29" to 5, "G5 · <15" to 6, def = 0),
            pk("Albuminuria category (ACR)", "A1 · <30 mg/g (<3 mg/mmol)" to 1, "A2 · 30–300 mg/g (3–30 mg/mmol)" to 2, "A3 · >300 mg/g (>30 mg/mmol)" to 3, def = 0)
        ),
        "G1–G2 with A1 is not CKD without other markers of kidney damage. Persistence >3 months is required.",
        "Risk is read from the KDIGO 2012 heat map using the GFR (G) and albuminuria (A) categories."
    ) { v ->
        val g = v[0].toInt()
        val a = v[1].toInt()
        val level = when {
            g >= 5 -> 3
            g == 4 -> if (a == 1) 2 else 3
            g == 3 -> if (a == 1) 1 else if (a == 2) 2 else 3
            else -> if (a == 1) 0 else if (a == 2) 1 else 2
        }
        val names = listOf("Low risk", "Moderately increased risk", "High risk", "Very high risk")
        val advice = listOf("Monitor once a year if CKD is present.", "Monitor at least once a year.", "Monitor about twice a year; review medicines and BP targets.", "Monitor three or more times a year; nephrology input; manage cardiovascular risk.")
        ScoreOutcome(names[level], advice[level])
    },
    rule(
        G_RENAL, "Mehran score", "Contrast-induced nephropathy risk after PCI",
        listOf(
            ck("Hypotension (SBP <80 mmHg for ≥1 h requiring inotropes)", 5.0), ck("Intra-aortic balloon pump", 5.0), ck("Congestive heart failure (NYHA III–IV or pulmonary oedema)", 5.0),
            ck("Age >75 years", 4.0), ck("Anaemia (Hct <39% men, <36% women)", 3.0), ck("Diabetes mellitus", 3.0),
            Num("Contrast volume (mL)"),
            pk("Baseline eGFR (mL/min/1.73 m²)", ">60" to 0, "40–60" to 2, "20–<40" to 4, "<20" to 6)
        ),
        "Reduce risk with hydration, minimal contrast volume and avoiding nephrotoxins.",
        "Score = sum of clinical points + 1 point per 100 mL of contrast + eGFR points."
    ) { v ->
        val t = v.take(6).sum() + floor(v[6] / 100.0) + v[7]
        val (cin, dial) = when {
            t >= 16 -> "57.3%" to "12.6%"
            t >= 11 -> "26.1%" to "1.1%"
            t >= 6 -> "14.0%" to "0.1%"
            else -> "7.5%" to "0.04%"
        }
        ScoreOutcome("Mehran ${fmtScore(t)}", "Risk of contrast nephropathy about $cin; risk of dialysis about $dial (derivation cohort).")
    },
    classify(
        G_RENAL, "RIFLE classification", "Acute kidney injury severity and outcome", "Category",
        listOf(
            Triple("No AKI · Criteria not met", 0, "No AKI by RIFLE."),
            Triple("Risk · Creatinine ×1.5 or UO <0.5 mL/kg/h for 6 h", 1, "Creatinine ×1.5 or GFR fall >25%, or urine output <0.5 mL/kg/h for 6 h."),
            Triple("Injury · Creatinine ×2 or UO <0.5 mL/kg/h for 12 h", 2, "Creatinine ×2 or GFR fall >50%, or urine output <0.5 mL/kg/h for 12 h."),
            Triple("Failure · Creatinine ×3 or UO <0.3 mL/kg/h for 24 h", 3, "Creatinine ×3, or ≥4 mg/dL with acute rise ≥0.5, or anuria for 12 h."),
            Triple("Loss · Persistent AKI >4 weeks", 4, "Complete loss of kidney function for more than 4 weeks."),
            Triple("ESKD · Kidney failure >3 months", 5, "End-stage kidney disease for more than 3 months.")
        ),
        "KDIGO staging is now preferred; RIFLE is still used in research and ICU settings."
    ),
    classify(
        G_RENAL, "AKIN staging", "Acute kidney injury network stage", "Stage",
        listOf(
            Triple("No AKI · Criteria not met", 0, "No AKI by AKIN criteria."),
            Triple("Stage 1 · Creatinine ≥0.3 mg/dL rise or ×1.5–2", 1, "Or urine output <0.5 mL/kg/h for >6 h."),
            Triple("Stage 2 · Creatinine ×2–3", 2, "Or urine output <0.5 mL/kg/h for >12 h."),
            Triple("Stage 3 · Creatinine >×3, ≥4 mg/dL or dialysis", 3, "Or urine output <0.3 mL/kg/h for 24 h or anuria for 12 h.")
        ),
        "Applies within 48 hours of the first rise; exclude obstruction and volume depletion first."
    ),
    additive(
        G_RENAL, "STONE score", "Probability of ureteral stone in renal colic",
        listOf(
            pk("Sex", "Female" to 0, "Male" to 2),
            pk("Timing: pain to presentation", ">24 hours" to 0, "6–24 hours" to 1, "<6 hours" to 3),
            pk("Origin (race)", "Black" to 0, "Non-Black" to 3),
            pk("Nausea", "None" to 0, "Nausea only" to 1, "Vomiting" to 2),
            pk("Erythrocytes in urine", "Absent" to 0, "Present" to 3)
        ),
        "Includes race as in the validated derivation; interpret with caution. Low score does not exclude other causes (e.g. aortic or gynaecological).", 13.0,
        interpret = bands(10.0 to "High (10–13): about 89% probability of stone; about 2% chance of an alternative serious diagnosis.", 6.0 to "Moderate (6–9): about 51% probability; consider imaging (ultrasound or low-dose CT).", -1000.0 to "Low (0–5): about 9% probability; stone unlikely, consider alternatives.")
    ),
    additive(
        G_RENAL, "IPSS", "International Prostate Symptom Score",
        listOf(
            ipss("Incomplete emptying"), ipss("Frequency (urinate again within 2 h)"), ipss("Intermittency"), ipss("Urgency"),
            ipss("Weak stream"), ipss("Straining"),
            pk("Nocturia (times per night)", "0 · None" to 0, "1 · Once" to 1, "2 · Twice" to 2, "3 · 3 times" to 3, "4 · 4 times" to 4, "5 · 5 or more" to 5)
        ),
        "Add the quality-of-life question; consider PSA, urinalysis and examination.", 35.0,
        interpret = bands(20.0 to "Severe symptoms (20–35): urology review; consider medical or surgical therapy.", 8.0 to "Moderate symptoms (8–19): consider alpha-blocker or 5-alpha-reductase inhibitor.", -1000.0 to "Mild symptoms (0–7): watchful waiting and lifestyle advice.")
    ),
    classify(
        G_RENAL, "Gleason Grade Group", "Prostate cancer histologic grade", "Gleason score",
        listOf(
            Triple("Grade Group 1 · Gleason ≤6", 1, "Low-grade; favourable, active surveillance often suitable."),
            Triple("Grade Group 2 · Gleason 3+4=7", 2, "Favourable intermediate risk."),
            Triple("Grade Group 3 · Gleason 4+3=7", 3, "Unfavourable intermediate risk."),
            Triple("Grade Group 4 · Gleason 8", 4, "High risk."),
            Triple("Grade Group 5 · Gleason 9–10", 5, "Highest-grade; high risk.")
        ),
        "Combine with PSA, clinical stage and imaging for risk group and treatment."
    ),
    rule(
        G_RENAL, "D'Amico risk classification", "Prostate cancer recurrence risk group",
        listOf(
            pk("PSA (ng/mL)", "≤10" to 0, ">10 to 20" to 1, ">20" to 2),
            pk("Gleason score", "≤6" to 0, "7" to 1, "≥8" to 2),
            pk("Clinical T stage", "T1–T2a" to 0, "T2b" to 1, "T2c or higher" to 2)
        ),
        "Guides treatment with imaging and patient factors; newer systems (NCCN, EAU) add subdivisions.",
        "Risk group = the highest category reached on PSA, Gleason score or T stage."
    ) { v ->
        when ((v.maxOrNull() ?: 0.0).toInt()) {
            0 -> ScoreOutcome("Low risk", "PSA ≤10, Gleason ≤6 and T1–T2a: active surveillance or definitive therapy.")
            1 -> ScoreOutcome("Intermediate risk", "Definitive therapy (surgery or radiotherapy, ± short-term ADT with radiotherapy).")
            else -> ScoreOutcome("High risk", "Definitive multimodal therapy (radiotherapy plus long-term ADT, or surgery in selected patients); staging imaging.")
        }
    },
    classify(
        G_RENAL, "Lupus nephritis class (ISN/RPS)", "Histologic class of lupus nephritis", "Biopsy class",
        listOf(
            Triple("Class I · Minimal mesangial", 1, "Usually no specific immunosuppression for kidney disease."),
            Triple("Class II · Mesangial proliferative", 2, "Mild; treat per extra-renal activity and proteinuria."),
            Triple("Class III · Focal (<50% glomeruli)", 3, "Proliferative: induction immunosuppression (e.g. mycophenolate or cyclophosphamide with steroids)."),
            Triple("Class IV · Diffuse (≥50% glomeruli)", 4, "Proliferative: induction immunosuppression; most severe form."),
            Triple("Class V · Membranous", 5, "Nephrotic-range proteinuria; treatment depends on proteinuria and mixed (V + III/IV) features."),
            Triple("Class VI · Advanced sclerosing", 6, "≥90% globally sclerosed glomeruli; supportive care and renal replacement planning.")
        ),
        "Activity and chronicity indices and clinical features guide therapy."
    ),
    rule(
        G_RENAL, "Nephrotic syndrome criteria", "Diagnostic features",
        listOf(
            ck("Proteinuria >3.5 g/24 h (or UPCR >3.5 g/g; child >40 mg/m²/h)"), ck("Serum albumin <30 g/L (<3.0 g/dL)"),
            ck("Oedema"), ck("Hyperlipidaemia or lipiduria")
        ),
        "Look for the cause (minimal change, FSGS, membranous, diabetes, amyloid, lupus) and complications (thrombosis, infection).",
        "Nephrotic syndrome = heavy proteinuria and hypoalbuminaemia, usually with oedema and hyperlipidaemia."
    ) { v ->
        val core = v[0] == 1.0 && v[1] == 1.0
        if (core) ScoreOutcome("Nephrotic syndrome criteria met", "Heavy proteinuria and low albumin present. Check cause, consider biopsy, treat oedema, assess thrombosis and infection risk.")
        else ScoreOutcome("Criteria not met", "Both heavy proteinuria and hypoalbuminaemia are required for nephrotic syndrome.")
    }
)

internal val scoresSurgery: List<ScoreDef> = listOf(
    // ───────── Surgery ─────────
    classify(
        G_SURG, "ASA physical status", "Pre-anaesthesia fitness classification", "Class",
        listOf(
            Triple("ASA I · Healthy patient", 1, "Normal healthy patient, non-smoker, minimal alcohol."),
            Triple("ASA II · Mild systemic disease", 2, "No substantive functional limitation (e.g. smoker, well-controlled diabetes or hypertension, obesity BMI 30–40)."),
            Triple("ASA III · Severe systemic disease", 3, "Substantive functional limitations (e.g. poorly controlled diabetes, COPD, BMI ≥40, active hepatitis)."),
            Triple("ASA IV · Constant threat to life", 4, "Severe systemic disease that is a constant threat to life (e.g. recent MI, ongoing sepsis)."),
            Triple("ASA V · Moribund", 5, "Not expected to survive without the operation."),
            Triple("ASA VI · Brain-dead donor", 6, "Declared brain-dead patient for organ donation.")
        ),
        "Add 'E' for emergency surgery. The class is a subjective assessment."
    ),
    ScoreDef(
        G_SURG, "Caprini VTE risk score", "Venous thromboembolism risk in surgical patients",
        listOf(
            ck("Age 41–60 years"), ck("Minor surgery planned"), ck("BMI >25 kg/m²"), ck("Swollen legs (current)"), ck("Varicose veins"),
            ck("Pregnancy or postpartum (<1 month)"), ck("Oral contraceptives or hormone replacement"), ck("Sepsis (<1 month)"), ck("Serious lung disease incl. pneumonia (<1 month)"),
            ck("Abnormal pulmonary function (COPD)"), ck("Acute MI (<1 month)"), ck("Congestive heart failure (<1 month)"), ck("History of inflammatory bowel disease"), ck("Medical patient at bed rest"),
            ck("Age 61–74 years (2)", 2.0), ck("Arthroscopic surgery (2)", 2.0), ck("Major open surgery >45 min (2)", 2.0), ck("Laparoscopic surgery >45 min (2)", 2.0),
            ck("Malignancy, present or previous (2)", 2.0), ck("Confined to bed >72 h (2)", 2.0), ck("Immobilising plaster cast (2)", 2.0), ck("Central venous access (2)", 2.0),
            ck("Age ≥75 years (3)", 3.0), ck("History of DVT or PE (3)", 3.0), ck("Family history of VTE (3)", 3.0), ck("Factor V Leiden (3)", 3.0), ck("Prothrombin 20210A (3)", 3.0),
            ck("Lupus anticoagulant or anticardiolipin antibodies (3)", 3.0), ck("Elevated homocysteine (3)", 3.0), ck("Heparin-induced thrombocytopenia (3)", 3.0), ck("Other thrombophilia (3)", 3.0),
            ck("Elective major lower-limb arthroplasty (5)", 5.0), ck("Hip, pelvis or leg fracture (<1 month) (5)", 5.0), ck("Stroke (<1 month) (5)", 5.0),
            ck("Multiple trauma (<1 month) (5)", 5.0), ck("Acute spinal cord injury (<1 month) (5)", 5.0)
        ),
        "Always weigh bleeding risk; follow local VTE prophylaxis policy and dosing.",
        "Score = sum of points (1, 2, 3 or 5 per risk factor)."
    ) { v ->
        val t = v.sum()
        val text = when {
            t >= 5 -> "High risk (≥5): VTE risk about 6% or higher; pharmacological plus mechanical prophylaxis unless contraindicated."
            t >= 3 -> "Moderate risk (3–4): VTE risk about 3%; pharmacological or mechanical prophylaxis."
            t >= 1 -> "Low risk (1–2): VTE risk about 1.5%; early ambulation and consider mechanical prophylaxis."
            else -> "Very low risk (0): early ambulation."
        }
        ScoreOutcome("Caprini ${fmtScore(t)}", text)
    },
    additive(
        G_SURG, "LRINEC score", "Laboratory risk indicator for necrotising fasciitis",
        listOf(
            pk("C-reactive protein", "<150 mg/L" to 0, "≥150 mg/L" to 4),
            pk("White cell count (×10³/µL)", "<15" to 0, "15–25" to 1, ">25" to 2),
            pk("Haemoglobin", ">13.5 g/dL" to 0, "11–13.5 g/dL" to 1, "<11 g/dL" to 2),
            pk("Sodium", "≥135 mmol/L" to 0, "<135 mmol/L" to 2),
            pk("Creatinine", "≤1.6 mg/dL (≤141 µmol/L)" to 0, ">1.6 mg/dL (>141 µmol/L)" to 2),
            pk("Glucose", "≤180 mg/dL (≤10 mmol/L)" to 0, ">180 mg/dL (>10 mmol/L)" to 1)
        ),
        "A low score does not exclude necrotising infection. Suspect clinically (pain out of proportion, rapid spread) and explore surgically.", 13.0,
        interpret = bands(8.0 to "High risk (≥8): more than 75% probability of necrotising soft-tissue infection. Urgent surgical review.", 6.0 to "Intermediate (6–7): 50–75% probability.", -1000.0 to "Low risk (≤5): less than 50% probability, but not exclusionary.")
    ),
    additive(
        G_SURG, "Surgical Apgar score", "Intra-operative risk of major complications",
        listOf(
            pk("Estimated blood loss", "≤100 mL" to 3, "101–600 mL" to 2, "601–1000 mL" to 1, ">1000 mL" to 0, def = 0),
            pk("Lowest mean arterial pressure", "≥70 mmHg" to 3, "55–69 mmHg" to 2, "40–54 mmHg" to 1, "<40 mmHg" to 0, def = 0),
            pk("Lowest heart rate", "≤55/min" to 4, "56–65/min" to 3, "66–75/min" to 2, "76–85/min" to 1, ">85/min" to 0, def = 0)
        ),
        "Calculated at the end of surgery to guide post-operative level of care.", 10.0,
        interpret = bands(7.0 to "Lower risk (7–10).", 5.0 to "Intermediate risk (5–6): consider higher monitoring.", -1000.0 to "High risk (0–4): major complications are common; consider HDU or ICU.")
    ),
    additive(
        G_SURG, "ARISCAT", "Post-operative pulmonary complication risk",
        listOf(
            pk("Age", "≤50 years" to 0, "51–80 years" to 3, ">80 years" to 16),
            pk("Pre-operative SpO₂", "≥96%" to 0, "91–95%" to 8, "≤90%" to 24),
            ck("Respiratory infection in the last month", 17.0), ck("Pre-operative anaemia (Hb ≤10 g/dL)", 11.0),
            pk("Surgical incision", "Peripheral" to 0, "Upper abdominal" to 15, "Intrathoracic" to 24),
            pk("Duration of surgery", "<2 hours" to 0, "2–3 hours" to 16, ">3 hours" to 23),
            ck("Emergency procedure", 8.0)
        ),
        "Use to plan optimisation and post-operative respiratory care.", 123.0,
        interpret = bands(45.0 to "High risk (≥45): pulmonary complications about 42%.", 26.0 to "Intermediate risk (26–44): about 13%.", -1000.0 to "Low risk (<26): about 1.6%.")
    ),
    rule(
        G_SURG, "Mannheim Peritonitis Index", "Mortality in peritonitis",
        listOf(
            ck("Age >50 years", 5.0), ck("Female sex", 5.0), ck("Organ failure", 7.0), ck("Malignancy", 4.0),
            ck("Pre-operative duration of peritonitis >24 hours", 4.0), ck("Origin of sepsis not colonic", 4.0), ck("Diffuse generalised peritonitis", 6.0),
            pk("Exudate", "Clear" to 0, "Cloudy or purulent" to 6, "Faecal" to 12)
        ),
        "Developed in laparotomy for peritonitis; use with clinical severity.",
        "Score = sum of points (maximum 47)."
    ) { v ->
        val t = v.sum()
        val text = when {
            t > 29 -> "Score >29: mortality about 59%."
            t >= 21 -> "Score 21–29: mortality about 23%."
            else -> "Score <21: mortality about 2%."
        }
        ScoreOutcome("MPI ${fmtScore(t)} / 47", text)
    },
    additive(
        G_SURG, "Boey score", "Mortality risk in perforated peptic ulcer",
        listOf(ck("Shock on admission (SBP <100 mmHg)"), ck("Severe concomitant illness (ASA III–V)"), ck("Perforation present for >24 hours")),
        "Use with early resuscitation and surgical decision-making.", 3.0
    ) { t ->
        val m = listOf("about 0–10%", "about 10%", "about 45%", "about 85–100%")[t.toInt().coerceIn(0, 3)]
        "Estimated mortality $m (original series)."
    },
    classify(
        G_SURG, "Clavien-Dindo classification", "Grade of surgical complications", "Highest-grade complication",
        listOf(
            Triple("Grade I · No intervention needed", 1, "Deviation from normal course without need for pharmacological, surgical, endoscopic or radiological intervention (antiemetics, analgesics, physio allowed)."),
            Triple("Grade II · Drug treatment", 2, "Requires pharmacological treatment other than allowed drugs, including transfusion or parenteral nutrition."),
            Triple("Grade III · Intervention needed", 3, "Requires surgical, endoscopic or radiological intervention (IIIa without general anaesthesia, IIIb with)."),
            Triple("Grade IV · Life-threatening", 4, "Life-threatening complication needing intensive care (IVa single organ, IVb multi-organ)."),
            Triple("Grade V · Death", 5, "Death of the patient.")
        ),
        "Record the highest grade within a defined follow-up (usually 30 or 90 days)."
    ),
    classify(
        G_SURG, "Clinical Frailty Scale", "Frailty assessment before surgery or admission", "Baseline function two weeks ago",
        listOf(
            Triple("1 · Very fit", 1, "Robust, active, energetic; among the fittest for their age."),
            Triple("2 · Well", 2, "No active disease symptoms but less fit than category 1."),
            Triple("3 · Managing well", 3, "Medical problems well controlled; not regularly active beyond walking."),
            Triple("4 · Living with very mild frailty", 4, "Not dependent but symptoms limit activities (slowed up)."),
            Triple("5 · Living with mild frailty", 5, "Needs help with higher-order instrumental activities (finances, transport)."),
            Triple("6 · Living with moderate frailty", 6, "Needs help with all outside activities and with housekeeping; some bathing/dressing help."),
            Triple("7 · Living with severe frailty", 7, "Completely dependent for personal care; stable and not at high risk of dying."),
            Triple("8 · Living with very severe frailty", 8, "Completely dependent, approaching end of life."),
            Triple("9 · Terminally ill", 9, "Life expectancy <6 months.")
        ),
        "A score of 5 or more indicates frailty; consider comprehensive geriatric assessment and goals-of-care discussion."
    ),
    additive(
        G_SURG, "Padua prediction score", "VTE risk in medical inpatients",
        listOf(
            ck("Active cancer (3)", 3.0), ck("Previous VTE (3)", 3.0), ck("Reduced mobility ≥3 days (3)", 3.0), ck("Known thrombophilia (3)", 3.0),
            ck("Recent (≤1 month) trauma or surgery (2)", 2.0), ck("Age ≥70 years"), ck("Heart or respiratory failure"), ck("Acute MI or ischaemic stroke"),
            ck("Acute infection or rheumatological disorder"), ck("Obesity (BMI ≥30)"), ck("Ongoing hormonal treatment")
        ),
        "Weigh bleeding risk (e.g. active bleeding, severe thrombocytopenia) before prophylaxis.", 20.0,
        interpret = bands(4.0 to "High risk (≥4): VTE risk about 11% without prophylaxis. Pharmacological prophylaxis unless contraindicated.", -1000.0 to "Low risk (<4): about 0.3%. Early mobilisation.")
    )
)

internal val scoresObstetrics: List<ScoreDef> = listOf(
    // ───────── Obstetrics ─────────
    additive(
        G_OB, "Biophysical profile (BPP)", "Fetal well-being assessment",
        listOf(
            ck("Fetal breathing movements: ≥1 episode of ≥30 s in 30 min (2)", 2.0), ck("Gross body movements: ≥3 limb/trunk movements in 30 min (2)", 2.0),
            ck("Fetal tone: ≥1 episode of extension and flexion (2)", 2.0), ck("Reactive non-stress test (2)", 2.0), ck("Amniotic fluid: single deepest pocket ≥2 cm (2)", 2.0)
        ),
        "Tick each component that is normal. Oligohydramnios makes the test abnormal despite a total of 8.", 10.0,
        interpret = bands(8.0 to "Normal (8–10): low risk of fetal asphyxia; repeat per risk.", 6.0 to "Equivocal (6): repeat within 24 hours, or deliver if mature.", -1000.0 to "Abnormal (≤4): high risk; consider delivery or urgent obstetric review.")
    ),
    additive(
        G_OB, "PUQE-24", "Nausea and vomiting of pregnancy severity",
        listOf(
            pk("Hours of nausea in the last 24 h", "Not at all" to 1, "1 hour or less" to 2, "2–3 hours" to 3, "4–6 hours" to 4, "More than 6 hours" to 5, def = 0),
            pk("Episodes of vomiting in the last 24 h", "None" to 1, "1–2" to 2, "3–4" to 3, "5–6" to 4, "7 or more" to 5, def = 0),
            pk("Episodes of retching in the last 24 h", "None" to 1, "1–2" to 2, "3–4" to 3, "5–6" to 4, "7 or more" to 5, def = 0)
        ),
        "Assess hydration, ketones, electrolytes and weight; exclude other causes.", 15.0,
        interpret = bands(13.0 to "Severe (13–15): consider admission, IV fluids, antiemetics and thiamine.", 7.0 to "Moderate (7–12): outpatient antiemetic therapy; review hydration.", -1000.0 to "Mild (≤6): dietary advice and first-line treatment.")
    ),
    rule(
        G_OB, "EPDS", "Edinburgh Postnatal Depression Scale",
        listOf(Num("Total score (0–30, sum of 10 items)"), ck("Item 10 (thoughts of self-harm) scored above 0")),
        "A screening tool, not a diagnosis. Any self-harm thoughts need same-day risk assessment.",
        "Total of the ten items, each scored 0–3."
    ) { v ->
        val t = v[0]
        if (t < 0 || t > 30) ScoreOutcome("Enter 0–30", "The EPDS total ranges from 0 to 30.")
        else {
            val base = if (t >= 13) "Probable depression (≥13)." else if (t >= 10) "Possible depression (10–12): repeat and review." else "Depression less likely (<10)."
            val extra = if (v[1] == 1.0) " Self-harm thoughts reported: urgent assessment of risk and support today." else ""
            ScoreOutcome("EPDS ${fmtScore(t)} / 30", base + extra)
        }
    },
    rule(
        G_OB, "HELLP – Tennessee criteria", "Haemolysis, elevated liver enzymes, low platelets",
        listOf(ck("Platelets ≤100,000/µL"), ck("AST ≥70 IU/L"), ck("LDH ≥600 IU/L")),
        "Also confirm microangiopathic haemolysis. Delivery planning is obstetric and gestation-dependent.",
        "Complete HELLP = all three criteria; partial = one or two."
    ) { v ->
        val n = v.sum()
        when {
            n == 3.0 -> ScoreOutcome("Complete HELLP syndrome", "All three criteria met: urgent obstetric and anaesthetic review; magnesium sulfate, BP control, plan delivery.")
            n >= 1 -> ScoreOutcome("Partial HELLP", "Some criteria met: monitor closely with repeat bloods; high risk of progression.")
            else -> ScoreOutcome("Criteria not met", "No Tennessee criteria present.")
        }
    },
    rule(
        G_OB, "HELLP – Mississippi classification", "Severity class of HELLP by platelet nadir",
        listOf(
            pk("Platelet count", "≤50,000/µL" to 0, ">50,000 to 100,000/µL" to 1, ">100,000 to 150,000/µL" to 2, ">150,000/µL" to 3, def = 3),
            pk("AST or ALT", "<40 IU/L" to 0, "40–69 IU/L" to 1, "≥70 IU/L" to 2),
            ck("LDH ≥600 IU/L")
        ),
        "Class 1 carries the highest risk of maternal morbidity.",
        "Class 1: platelets ≤50k, AST/ALT ≥70, LDH ≥600. Class 2: >50–100k, AST/ALT ≥70, LDH ≥600. Class 3: >100–150k, AST/ALT ≥40, LDH ≥600."
    ) { v ->
        val plt = v[0].toInt()
        val ast = v[1].toInt()
        val ldh = v[2] == 1.0
        val cls = when {
            !ldh -> 0
            plt == 0 && ast == 2 -> 1
            plt == 1 && ast == 2 -> 2
            plt == 2 && ast >= 1 -> 3
            else -> 0
        }
        if (cls == 0) ScoreOutcome("Mississippi criteria not met", "Does not meet a Mississippi class; consider other classifications and clinical context.")
        else ScoreOutcome("Mississippi class $cls", if (cls == 1) "Most severe: delivery planning and intensive monitoring." else "Class $cls: close monitoring; plan delivery by gestation and clinical course.")
    },
    rule(
        G_OB, "Pre-eclampsia aspirin prophylaxis", "Eligibility for low-dose aspirin (USPSTF-style risk factors)",
        listOf(
            ck("High risk: history of pre-eclampsia"), ck("High risk: multifetal gestation"), ck("High risk: chronic hypertension"),
            ck("High risk: type 1 or type 2 diabetes"), ck("High risk: renal disease"), ck("High risk: autoimmune disease (SLE, antiphospholipid syndrome)"),
            ck("Moderate risk: nulliparity"), ck("Moderate risk: BMI >30 kg/m²"), ck("Moderate risk: family history of pre-eclampsia"),
            ck("Moderate risk: age ≥35 years"), ck("Moderate risk: personal history factors (low birth weight, adverse outcome, interval >10 years)"),
            ck("Moderate risk: in-vitro fertilisation"), ck("Moderate risk: social risk factors (e.g. low income)")
        ),
        "Follow your national guideline (dose, start time, contraindications such as bleeding risk).",
        "Recommend if any one high-risk factor, or two or more moderate-risk factors."
    ) { v ->
        val high = v.take(6).sum()
        val moderate = v.drop(6).sum()
        when {
            high >= 1 -> ScoreOutcome("Aspirin recommended", "High-risk factor present: low-dose aspirin (e.g. 75–150 mg daily) from 12 weeks, ideally before 16, until delivery.")
            moderate >= 2 -> ScoreOutcome("Aspirin recommended", "Two or more moderate-risk factors: low-dose aspirin as above.")
            moderate == 1.0 -> ScoreOutcome("Consider aspirin", "One moderate-risk factor: discuss with the woman and review other risk factors.")
            else -> ScoreOutcome("Not indicated by these factors", "No listed risk factors selected.")
        }
    },
    rule(
        G_OB, "Gestational diabetes: 75 g OGTT", "Diagnosis by IADPSG / WHO 2013 thresholds",
        listOf(ck("Fasting plasma glucose ≥92 mg/dL (5.1 mmol/L)"), ck("1-hour glucose ≥180 mg/dL (10.0 mmol/L)"), ck("2-hour glucose ≥153 mg/dL (8.5 mmol/L)")),
        "Do not use for pre-existing diabetes diagnosis; thresholds differ in some national guidelines.",
        "Gestational diabetes if one or more values meet or exceed the thresholds."
    ) { v ->
        if (v.sum() >= 1) ScoreOutcome("Gestational diabetes", "At least one threshold met: diet and glucose monitoring; add insulin or metformin if targets are not met; plan post-partum glucose testing.")
        else ScoreOutcome("Normal OGTT", "No threshold met on the 75 g OGTT.")
    },
    classify(
        G_OB, "IOM gestational weight gain", "Recommended total weight gain by pre-pregnancy BMI (singleton)", "Pre-pregnancy BMI",
        listOf(
            Triple("Underweight · BMI <18.5", 0, "Recommended total gain 12.5–18 kg (28–40 lb); about 0.44–0.58 kg per week in the 2nd and 3rd trimesters."),
            Triple("Normal · BMI 18.5–24.9", 1, "Recommended total gain 11.5–16 kg (25–35 lb); about 0.35–0.50 kg per week."),
            Triple("Overweight · BMI 25–29.9", 2, "Recommended total gain 7–11.5 kg (15–25 lb); about 0.23–0.33 kg per week."),
            Triple("Obese · BMI ≥30", 3, "Recommended total gain 5–9 kg (11–20 lb); about 0.17–0.27 kg per week.")
        ),
        "Twin pregnancies and some national guidelines differ. Weight gain is one part of antenatal care."
    ),
    additive(
        G_OB, "omqSOFA", "Obstetric quick SOFA for maternal sepsis",
        listOf(ck("Systolic BP ≤90 mmHg"), ck("Respiratory rate ≥25/min"), ck("Altered mentation (not alert)")),
        "Prompt for evaluation, not a diagnosis. Physiology changes in pregnancy; use local maternal early-warning charts.", 3.0
    ) { t ->
        if (t >= 2) "Score ≥2: high risk of maternal sepsis or death. Start the maternal sepsis pathway: lactate, cultures, fluids and early antibiotics."
        else "Score <2: continue observation and reassess; does not exclude sepsis."
    },
    classify(
        G_OB, "NICHD fetal heart rate category", "Three-tier electronic fetal monitoring interpretation", "Tracing",
        listOf(
            Triple("Category I · Normal", 1, "Baseline 110–160, moderate variability, no late or variable decelerations: predictive of normal acid-base status. Routine care."),
            Triple("Category II · Indeterminate", 2, "Neither I nor III. Evaluate, continued surveillance, consider intrauterine resuscitation (position, fluids, stop oxytocin)."),
            Triple("Category III · Abnormal", 3, "Absent variability with recurrent late or variable decelerations or bradycardia, or sinusoidal pattern. Prompt intervention and expedited delivery if not corrected.")
        ),
        "Interpret in clinical context (gestation, stage of labour, maternal condition)."
    )
)

internal val scoresSurgeryOb: List<ScoreDef> = scoresSurgery + scoresObstetrics

