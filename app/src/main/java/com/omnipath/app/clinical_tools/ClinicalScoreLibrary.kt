package com.omnipath.app.clinical_tools

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

/**
 * The interactive score library (v27-v29 content, merged into ONE reviewed file in v33).
 *
 * Previously split across ClinicalScoresA.kt / ClinicalScoresB.kt / ClinicalScoresC.kt /
 * ClinicalScoresD.kt — an arbitrary letter-per-patch split where each new release appended a
 * new file. The merge is purely mechanical: every property keeps its exact name, so the
 * registry in ClinicalScoreCards.kt (baseScoreDefs + scoresEmergencyCardio + scoresRespGi +
 * scoresNeuroRenal + scoresSurgeryOb + scoresPaedIdTrauma + scoresExtraD) compiles unchanged.
 *
 * Layout: one section per library extension, in release order. New scores belong INSIDE the
 * matching section of THIS file — never a new letter file.
 *
 * Thresholds follow the published tools; interpretation text is reference support, not a
 * clinical decision. Verify against the original publication and local protocols before use.
 */

// ═══════════ Library extension A: emergency & critical care, cardiology (10 each) — and respiratory, gastroenterology ═══════════
// Library extension A: emergency & critical care, cardiology (10 each) — and respiratory, gastroenterology (below).
// Thresholds follow the published tools; interpretation text is reference support, not a clinical decision.

private fun ess(title: String): ScoreInput = pk(
    title, "0 · Would never doze" to 0, "1 · Slight chance" to 1, "2 · Moderate chance" to 2, "3 · High chance" to 3
)

internal val scoresEmergencyCardio: List<ScoreDef> = listOf(
    // ───────── Emergency & critical care ─────────
    additive(
        G_EMERGENCY, "SIRS criteria", "Systemic inflammatory response",
        listOf(
            ck("Temperature >38 °C or <36 °C"), ck("Heart rate >90/min"),
            ck("Respiratory rate >20/min or PaCO₂ <32 mmHg"), ck("WBC >12,000 or <4,000/µL, or >10% bands")
        ),
        "SIRS is non-specific (also seen in trauma, pancreatitis, burns). It is no longer the Sepsis-3 definition.", 4.0
    ) { t ->
        if (t >= 2) "SIRS positive (≥2). With suspected infection this meets the older sepsis definition; assess for organ dysfunction (SOFA, lactate) and start the sepsis pathway."
        else "SIRS negative (<2). Does not exclude infection."
    },
    additive(
        G_EMERGENCY, "MEWS", "Modified Early Warning Score for ward deterioration",
        listOf(
            pk("Systolic BP (mmHg)", "101–199" to 0, "81–100" to 1, "71–80" to 2, "≥200" to 2, "≤70" to 3),
            pk("Heart rate (/min)", "51–100" to 0, "41–50" to 1, "101–110" to 1, "<40" to 2, "111–129" to 2, "≥130" to 3),
            pk("Respiratory rate (/min)", "9–14" to 0, "15–20" to 1, "<9" to 2, "21–29" to 2, "≥30" to 3),
            pk("Temperature (°C)", "35.0–38.4" to 0, "<35.0" to 2, "≥38.5" to 2),
            pk("Level of consciousness (AVPU)", "Alert" to 0, "Responds to voice" to 1, "Responds to pain" to 2, "Unresponsive" to 3)
        ),
        "Local charts differ slightly; use your hospital's version and escalation policy.", 14.0
    ) { t ->
        when {
            t >= 5 -> "High risk (≥5): urgent senior review; associated with higher ICU admission and mortality."
            t >= 3 -> "Raised (3–4): increase observation frequency and request clinical review."
            else -> "Low (0–2): routine monitoring."
        }
    },
    additive(
        G_EMERGENCY, "FOUR score", "Full Outline of UnResponsiveness (coma scale incl. brainstem)",
        listOf(
            pk("Eye response", "4 · Eyelids open or opened, tracking, or blinking to command" to 4, "3 · Eyelids open but not tracking" to 3, "2 · Eyelids closed but open to loud voice" to 2, "1 · Eyelids closed but open to pain" to 1, "0 · Eyelids remain closed with pain" to 0, def = 0),
            pk("Motor response", "4 · Thumbs-up, fist or peace sign" to 4, "3 · Localising to pain" to 3, "2 · Flexion response to pain" to 2, "1 · Extension response to pain" to 1, "0 · No response, or generalised myoclonus status" to 0, def = 0),
            pk("Brainstem reflexes", "4 · Pupil and corneal reflexes present" to 4, "3 · One pupil wide and fixed" to 3, "2 · Pupil or corneal reflexes absent" to 2, "1 · Pupil and corneal reflexes absent" to 1, "0 · Pupil, corneal and cough reflexes absent" to 0, def = 0),
            pk("Respiration", "4 · Not intubated, regular breathing pattern" to 4, "3 · Not intubated, Cheyne-Stokes" to 3, "2 · Not intubated, irregular breathing" to 2, "1 · Breathes above ventilator rate" to 1, "0 · Breathes at ventilator rate or apnoea" to 0, def = 0)
        ),
        "Useful when verbal response cannot be tested (intubation). A score of 0 needs formal brain-death testing.", 16.0
    ) { t ->
        when {
            t >= 13 -> "Mild impairment (13–16)."
            t >= 8 -> "Moderate impairment (8–12): close neurological monitoring."
            t >= 1 -> "Severe impairment (1–7): poor prognosis group; airway protection and neurocritical care."
            else -> "Score 0: consistent with absent brainstem function; perform formal brain-death evaluation per protocol."
        }
    },
    classify(
        G_EMERGENCY, "RASS", "Richmond Agitation-Sedation Scale", "Observed state",
        listOf(
            Triple("+4 · Combative", 4, "Overtly combative or violent; immediate danger to staff."),
            Triple("+3 · Very agitated", 3, "Pulls or removes tubes or catheters; aggressive."),
            Triple("+2 · Agitated", 2, "Frequent non-purposeful movement, fights ventilator."),
            Triple("+1 · Restless", 1, "Anxious, apprehensive, movements not aggressive."),
            Triple("0 · Alert and calm", 0, "Target for most patients (0 to −2) unless deeper sedation is required."),
            Triple("−1 · Drowsy", -1, "Not fully alert; sustained awakening (>10 s) to voice with eye contact."),
            Triple("−2 · Light sedation", -2, "Briefly awakens (<10 s) to voice with eye contact."),
            Triple("−3 · Moderate sedation", -3, "Movement or eye opening to voice, but no eye contact."),
            Triple("−4 · Deep sedation", -4, "No response to voice; movement or eye opening to physical stimulation."),
            Triple("−5 · Unarousable", -5, "No response to voice or physical stimulation.")
        ),
        "Assess after a minimum of 10 seconds of observation. Target depth depends on the clinical goal."
    ),
    classify(
        G_EMERGENCY, "Ramsay sedation scale", "Level of sedation", "Patient response",
        listOf(
            Triple("1 · Anxious, agitated or restless", 1, "Awake: inadequate sedation."),
            Triple("2 · Cooperative, oriented, tranquil", 2, "Awake: adequate (light) sedation."),
            Triple("3 · Responds to commands only", 3, "Awake: adequate sedation."),
            Triple("4 · Brisk response to light glabellar tap or loud noise", 4, "Asleep: adequate sedation."),
            Triple("5 · Sluggish response to light glabellar tap or loud noise", 5, "Asleep: deep sedation; consider reducing sedatives."),
            Triple("6 · No response", 6, "Asleep: over-sedation; check airway, ventilation and drug doses.")
        ),
        "Subjective; use alongside a validated agitation or delirium tool."
    ),
    rule(
        G_EMERGENCY, "PERC rule", "Pulmonary embolism rule-out criteria (low pretest probability only)",
        listOf(
            ck("Age ≥50 years"), ck("Heart rate ≥100/min"), ck("SaO₂ <95% on room air"), ck("Unilateral leg swelling"),
            ck("Haemoptysis"), ck("Surgery or trauma needing hospitalisation within 4 weeks"), ck("Prior PE or DVT"), ck("Exogenous oestrogen use")
        ),
        "Valid only when clinical gestalt pretest probability for PE is low (<15%). Do not apply to intermediate or high suspicion.",
        "Count of criteria present. All 8 absent (score 0) = PERC negative."
    ) { v ->
        val n = v.sum()
        if (n == 0.0) ScoreOutcome("PERC negative (0 / 8)", "All criteria absent: in low-risk patients PE can be excluded without D-dimer (failure rate about 1%).")
        else ScoreOutcome("PERC positive (${fmtScore(n)} / 8)", "Criteria present: PERC cannot rule out PE. Use Wells or Geneva and D-dimer / imaging per pathway.")
    },
    rule(
        G_EMERGENCY, "San Francisco Syncope Rule", "Short-term serious outcome after syncope (CHESS)",
        listOf(
            ck("C: Congestive heart failure history"), ck("H: Haematocrit <30%"), ck("E: ECG abnormal (new changes or non-sinus rhythm)"),
            ck("S: Shortness of breath"), ck("S: Systolic BP <90 mmHg at triage")
        ),
        "Performance is lower on external validation. Not a replacement for clinical judgement and local syncope pathways.",
        "Any one criterion present = high risk."
    ) { v ->
        val n = v.sum()
        if (n >= 1) ScoreOutcome("High risk (${fmtScore(n)} criteria)", "Higher risk of serious outcome within 7 days: consider admission or monitored observation and further work-up.")
        else ScoreOutcome("Low risk (0 criteria)", "Low short-term risk by this rule (sensitivity about 90%). Arrange follow-up and safety-net advice.")
    },
    rule(
        G_EMERGENCY, "CAM-ICU", "Delirium screen in ICU patients",
        listOf(
            ck("1. Acute onset or fluctuating course of mental status"), ck("2. Inattention (errors on attention test, e.g. letters)"),
            ck("3. Altered level of consciousness (RASS other than 0)"), ck("4. Disorganised thinking (wrong answers or cannot follow commands)")
        ),
        "Needs a RASS of −3 or above. Document the individual features.",
        "Positive = feature 1 AND feature 2 AND (feature 3 OR feature 4)."
    ) { v ->
        val positive = v[0] == 1.0 && v[1] == 1.0 && (v[2] == 1.0 || v[3] == 1.0)
        if (positive) ScoreOutcome("CAM-ICU positive", "Delirium present. Look for causes (sepsis, drugs, hypoxia, metabolic), review sedatives and use non-pharmacological measures.")
        else ScoreOutcome("CAM-ICU negative", "Delirium not detected by this screen. Repeat each shift.")
    },
    additive(
        G_EMERGENCY, "MACOCHA", "Predict difficult intubation in ICU",
        listOf(
            ck("Mallampati class III or IV", 5.0), ck("Obstructive sleep apnoea syndrome", 2.0), ck("Reduced cervical spine mobility"),
            ck("Limited mouth opening <3 cm"), ck("Coma"), ck("Severe hypoxaemia (SpO₂ <80%)"), ck("Non-anaesthetist operator")
        ),
        "Prepare a difficult-airway plan whichever result you get.", 12.0
    ) { t ->
        if (t >= 3) "Score ≥3: difficult intubation predicted. Use the most experienced operator, video laryngoscope, bougie and a failed-airway plan."
        else "Score <3: difficult intubation less likely; keep standard airway precautions."
    },
    classify(
        G_EMERGENCY, "Mallampati class", "Airway visualisation (modified Mallampati)", "Structures visible with mouth open and tongue out, seated",
        listOf(
            Triple("Class I · Soft palate, uvula, fauces and pillars", 1, "Easier laryngoscopy predicted."),
            Triple("Class II · Soft palate, major part of uvula", 2, "Easier laryngoscopy predicted."),
            Triple("Class III · Soft palate and base of uvula", 3, "Increased risk of difficult laryngoscopy."),
            Triple("Class IV · Hard palate only", 4, "High risk of difficult laryngoscopy; plan the airway in advance.")
        ),
        "One predictor only; combine with mouth opening, thyromental distance and neck mobility."
    ),

    // ───────── Cardiology ─────────
    additive(
        G_CARDIO, "CHADS₂", "Stroke risk in non-valvular atrial fibrillation",
        listOf(ck("Congestive heart failure"), ck("Hypertension"), ck("Age ≥75 years"), ck("Diabetes mellitus"), ck("Prior stroke or TIA (2 points)", 2.0)),
        "Superseded by CHA₂DS₂-VASc in most guidelines. Use current AF guidance.", 6.0
    ) { t ->
        val risk = listOf(1.9, 2.8, 4.0, 5.9, 8.5, 12.5, 18.2)[t.toInt().coerceIn(0, 6)]
        val advice = if (t >= 2) "Oral anticoagulation recommended." else if (t >= 1) "Consider anticoagulation." else "Low risk."
        "$advice Adjusted annual stroke risk about ${fmtScore(risk)}% (original cohort)."
    },
    additive(
        G_CARDIO, "TIMI risk score for STEMI", "30-day mortality after ST-elevation MI",
        listOf(
            pk("Age", "<65 years" to 0, "65–74 years" to 2, "≥75 years" to 3),
            ck("Diabetes, hypertension or angina"), ck("Systolic BP <100 mmHg", 3.0), ck("Heart rate >100/min", 2.0),
            ck("Killip class II–IV", 2.0), ck("Weight <67 kg"), ck("Anterior ST elevation or LBBB"), ck("Time to treatment >4 hours")
        ),
        "Derived in the fibrinolytic era. Use with current STEMI reperfusion pathways.", 14.0
    ) { t ->
        val m = listOf(0.8, 1.6, 2.2, 4.4, 7.3, 12.4, 16.1, 23.4, 26.8)
        val risk = if (t > 8) 35.9 else m[t.toInt().coerceIn(0, 8)]
        "Estimated 30-day mortality about ${fmtScore(risk)}% (derivation cohort)."
    },
    classify(
        G_CARDIO, "Killip class", "Heart failure severity in acute MI", "Clinical findings",
        listOf(
            Triple("Class I · No heart failure", 1, "No clinical signs of heart failure. Historical in-hospital mortality about 6%."),
            Triple("Class II · Rales, S3 or raised JVP", 2, "Mild to moderate heart failure. Historical mortality about 17%."),
            Triple("Class III · Frank pulmonary oedema", 3, "Severe heart failure. Historical mortality about 38%."),
            Triple("Class IV · Cardiogenic shock", 4, "Hypotension and hypoperfusion. Historical mortality about 81%; urgent revascularisation and haemodynamic support.")
        ),
        "Mortality figures are from the pre-reperfusion era and are lower today."
    ),
    classify(
        G_CARDIO, "NYHA class", "Functional limitation in heart failure", "Symptoms",
        listOf(
            Triple("Class I · No limitation", 1, "Ordinary activity causes no symptoms."),
            Triple("Class II · Slight limitation", 2, "Comfortable at rest; ordinary activity causes fatigue, palpitations or dyspnoea."),
            Triple("Class III · Marked limitation", 3, "Comfortable at rest; less than ordinary activity causes symptoms."),
            Triple("Class IV · Symptoms at rest", 4, "Unable to carry out any activity without symptoms; symptoms present at rest.")
        ),
        "Subjective and variable between observers; combine with objective measures (LVEF, natriuretic peptides)."
    ),
    classify(
        G_CARDIO, "CCS angina class", "Canadian Cardiovascular Society grading of angina", "Activity that provokes angina",
        listOf(
            Triple("Class I · Strenuous activity only", 1, "Angina only with strenuous, rapid or prolonged exertion."),
            Triple("Class II · Slight limitation", 2, "Angina walking >2 blocks on the level or climbing >1 flight at normal pace."),
            Triple("Class III · Marked limitation", 3, "Angina walking 1–2 blocks on the level or climbing 1 flight."),
            Triple("Class IV · Inability to carry on activity", 4, "Angina with any activity or at rest.")
        ),
        "Class III–IV or progressive symptoms need prompt cardiology assessment."
    ),
    ScoreDef(
        G_CARDIO, "Wells criteria – DVT", "Pretest probability of lower-limb deep vein thrombosis",
        listOf(
            ck("Active cancer (treatment within 6 months or palliative)"), ck("Paralysis, paresis or recent plaster immobilisation of the leg"),
            ck("Bedridden ≥3 days or major surgery within 12 weeks"), ck("Localised tenderness along the deep venous system"),
            ck("Entire leg swollen"), ck("Calf swelling >3 cm greater than the other leg"), ck("Pitting oedema confined to the symptomatic leg"),
            ck("Collateral superficial veins (non-varicose)"), ck("Previously documented DVT"), ck("Alternative diagnosis at least as likely as DVT (−2)", -2.0)
        ),
        "Use one validated version consistently and follow the local D-dimer / ultrasound pathway.",
        "Score = sum of points (+1 for each of the first nine items, −2 if an alternative diagnosis is at least as likely)."
    ) { v ->
        val t = v.sum()
        val three = if (t >= 3) "High (about 75% prevalence)" else if (t >= 1) "Moderate (about 17%)" else "Low (about 3%)"
        val two = if (t >= 2) "DVT likely: compression ultrasound" else "DVT unlikely: D-dimer"
        ScoreOutcome("Wells DVT ${fmtScore(t)}", "Three-tier: $three.\nTwo-tier: $two (≥2 likely).")
    },
    additive(
        G_CARDIO, "Sgarbossa criteria", "Acute MI in left bundle branch block or paced rhythm",
        listOf(
            ck("ST elevation ≥1 mm concordant with the QRS (any lead)", 5.0),
            ck("ST depression ≥1 mm in V1–V3", 3.0),
            ck("ST elevation ≥5 mm discordant with the QRS", 2.0)
        ),
        "The Smith-modified rule (ST/S ratio ≤ −0.25) has better sensitivity. Clinical context overrides.", 10.0
    ) { t ->
        if (t >= 3) "Score ≥3: about 90% specificity for acute MI. Treat as STEMI equivalent per local pathway."
        else "Score <3: does not exclude MI; use serial ECGs, troponin and clinical judgement."
    },
    rule(
        G_CARDIO, "Duke treadmill score", "Prognosis after exercise treadmill testing",
        listOf(Num("Exercise time (minutes, Bruce protocol)"), Num("Maximal ST deviation (mm)"), pk("Exercise angina", "None" to 0, "Non-limiting angina" to 1, "Exercise-limiting angina" to 2)),
        "Applies to Bruce-protocol treadmill tests in patients with suspected CAD.",
        "Duke = exercise time (min) − 5 × ST deviation (mm) − 4 × angina index (0 none, 1 non-limiting, 2 limiting)."
    ) { v ->
        val d = v[0] - 5 * v[1] - 4 * v[2]
        val text = when {
            d >= 5 -> "Low risk (≥ +5): about 99% four-year survival."
            d >= -10 -> "Intermediate risk (−10 to +4): about 95% four-year survival."
            else -> "High risk (≤ −11): about 79% four-year survival; consider angiography."
        }
        ScoreOutcome("Duke treadmill score ${fmtScore(Math.round(d * 10) / 10.0)}", text)
    },
    additive(
        G_CARDIO, "H₂FPEF score", "Probability of heart failure with preserved ejection fraction",
        listOf(
            ck("Obesity: BMI >30 kg/m² (2 points)", 2.0), ck("Hypertension: ≥2 antihypertensive drugs"), ck("Atrial fibrillation (3 points)", 3.0),
            ck("Pulmonary hypertension: PASP >35 mmHg on echo"), ck("Elder: age >60 years"), ck("Filling pressure: E/e′ >9")
        ),
        "A diagnostic probability aid for unexplained dyspnoea with normal LVEF; confirm with echo, natriuretic peptides or exercise testing.", 9.0
    ) { t ->
        val p = listOf(20, 30, 40, 55, 70, 80, 90, 95, 95, 95)[t.toInt().coerceIn(0, 9)]
        val band = if (t >= 6) "High" else if (t >= 2) "Intermediate" else "Low"
        "$band probability. Approximate probability of HFpEF about $p%."
    },
    additive(
        G_CARDIO, "DAPT score", "Benefit versus risk of prolonged dual antiplatelet therapy after PCI",
        listOf(
            pk("Age", "<65 years" to 0, "65–<75 years" to -1, "≥75 years" to -2),
            ck("Cigarette smoking"), ck("Diabetes mellitus"), ck("MI at presentation"), ck("Prior PCI or prior MI"),
            ck("Paclitaxel-eluting stent"), ck("Stent diameter <3 mm"), ck("Heart failure or LVEF <30% (2 points)", 2.0), ck("Vein graft stent (2 points)", 2.0)
        ),
        "For patients who tolerated 12 months of DAPT without bleeding or ischaemic events. Not for those on oral anticoagulation.", 10.0
    ) { t ->
        if (t >= 2) "Score ≥2: favourable benefit-risk for continuing DAPT beyond 12 months (up to 30 months)."
        else "Score <2: unfavourable; bleeding risk likely exceeds benefit of prolonged DAPT."
    }
)

internal val scoresRespGi: List<ScoreDef> = listOf(
    // ───────── Respiratory ─────────
    ScoreDef(
        G_RESP, "Revised Geneva score", "Pretest probability of pulmonary embolism",
        listOf(
            ck("Age >65 years"), ck("Previous DVT or PE", 3.0), ck("Surgery or fracture within 1 month", 2.0), ck("Active malignancy", 2.0),
            ck("Unilateral lower-limb pain", 3.0), ck("Haemoptysis", 2.0),
            pk("Heart rate", "<75/min" to 0, "75–94/min" to 3, "≥95/min" to 5),
            ck("Pain on deep palpation of the lower limb and unilateral oedema", 4.0)
        ),
        "Use with the local D-dimer / CTPA pathway. Pregnancy needs a dedicated pathway.",
        "Score = sum of points (maximum 25)."
    ) { v ->
        val t = v.sum()
        val three = if (t >= 11) "High (about 74%)" else if (t >= 4) "Intermediate (about 29%)" else "Low (about 8%)"
        val two = if (t > 5) "PE likely" else "PE unlikely"
        ScoreOutcome("Revised Geneva ${fmtScore(t)}", "Three-tier: $three (0–3 low, 4–10 intermediate, ≥11 high).\nTwo-tier: $two (>5 likely).")
    },
    rule(
        G_RESP, "PESI", "Pulmonary Embolism Severity Index (30-day mortality)",
        listOf(
            Num("Age (years)"), ck("Male sex", 10.0), ck("Cancer", 30.0), ck("Heart failure", 10.0), ck("Chronic lung disease", 10.0),
            ck("Heart rate ≥110/min", 20.0), ck("Systolic BP <100 mmHg", 30.0), ck("Respiratory rate ≥30/min", 20.0),
            ck("Temperature <36 °C", 20.0), ck("Altered mental status", 60.0), ck("SaO₂ <90%", 20.0)
        ),
        "For confirmed PE. Class I–II are low risk and may be candidates for outpatient care if other factors allow.",
        "PESI = age in years + points for each item present (listed above)."
    ) { v ->
        val t = v.sum()
        val (cls, text) = when {
            t <= 65 -> "I" to "Very low risk: 30-day mortality about 0–1.6%."
            t <= 85 -> "II" to "Low risk: about 1.7–3.5%."
            t <= 105 -> "III" to "Intermediate risk: about 3.2–7.1%."
            t <= 125 -> "IV" to "High risk: about 4.0–11.4%."
            else -> "V" to "Very high risk: about 10.0–24.5%."
        }
        ScoreOutcome("PESI ${fmtScore(t)} (class $cls)", text)
    },
    rule(
        G_RESP, "sPESI", "Simplified PESI for pulmonary embolism",
        listOf(
            ck("Age >80 years"), ck("Cancer"), ck("Chronic cardiopulmonary disease"), ck("Heart rate ≥110/min"), ck("Systolic BP <100 mmHg"), ck("SaO₂ <90%")
        ),
        "Also assess RV strain and troponin for risk stratification.",
        "Score = number of items present; 0 = low risk, ≥1 = higher risk."
    ) { v ->
        val n = v.sum()
        if (n == 0.0) ScoreOutcome("sPESI 0: low risk", "30-day mortality about 1%. Outpatient management may be considered if no other contraindication.")
        else ScoreOutcome("sPESI ${fmtScore(n)}: higher risk", "30-day mortality about 11%. Hospital care; assess RV function and troponin.")
    },
    additive(
        G_RESP, "CRB-65", "Pneumonia severity without blood tests",
        listOf(ck("Confusion"), ck("Respiratory rate ≥30/min"), ck("Systolic BP <90 or diastolic ≤60 mmHg"), ck("Age ≥65 years")),
        "Useful in the community; judgement and social factors still decide admission.", 4.0,
        interpret = bands(3.0 to "High risk (3–4): mortality above 10%; urgent hospital admission.", 1.0 to "Intermediate (1–2): mortality about 1–10%; consider hospital assessment.", -1000.0 to "Low risk (0): mortality below 1%; usually home treatment.")
    ),
    rule(
        G_RESP, "PSI / PORT score", "Pneumonia Severity Index (30-day mortality)",
        listOf(
            Num("Age (years)"), pk("Sex", "Male" to 0, "Female (−10)" to -10),
            ck("Nursing-home resident", 10.0), ck("Neoplastic disease", 30.0), ck("Liver disease", 20.0), ck("Heart failure", 10.0), ck("Cerebrovascular disease", 10.0), ck("Renal disease", 10.0),
            ck("Altered mental status", 20.0), ck("Respiratory rate ≥30/min", 20.0), ck("Systolic BP <90 mmHg", 20.0), ck("Temperature <35 or ≥40 °C", 15.0), ck("Pulse ≥125/min", 10.0),
            ck("Arterial pH <7.35", 30.0), ck("BUN ≥30 mg/dL (urea ≥11 mmol/L)", 20.0), ck("Sodium <130 mmol/L", 20.0), ck("Glucose ≥250 mg/dL (≥14 mmol/L)", 10.0),
            ck("Haematocrit <30%", 10.0), ck("PaO₂ <60 mmHg (SaO₂ <90%)", 10.0), ck("Pleural effusion", 10.0)
        ),
        "Use with clinical judgement, oxygenation and social circumstances.",
        "Total = age (minus 10 if female) + points for each present factor. Class I if age ≤50 with none of the comorbidities or examination findings."
    ) { v ->
        val total = v.sum()
        val classI = v[0] <= 50 && (3..12).all { i -> v[i] == 0.0 }
        val (cls, text) = when {
            classI -> "I" to "Mortality about 0.1%. Outpatient care."
            total <= 70 -> "II" to "Mortality about 0.6%. Outpatient care."
            total <= 90 -> "III" to "Mortality about 0.9–2.8%. Brief observation or admission."
            total <= 130 -> "IV" to "Mortality about 8–9%. Hospital admission."
            else -> "V" to "Mortality about 27–31%. Admit; consider ICU."
        }
        ScoreOutcome(if (classI) "PSI class I" else "PSI ${fmtScore(total)} (class $cls)", text)
    },
    additive(
        G_RESP, "BODE index", "COPD multidimensional prognosis",
        listOf(
            pk("FEV₁ (% predicted)", "≥65" to 0, "50–64" to 1, "36–49" to 2, "≤35" to 3),
            pk("6-minute walk distance", "≥350 m" to 0, "250–349 m" to 1, "150–249 m" to 2, "≤149 m" to 3),
            pk("mMRC dyspnoea", "0–1" to 0, "2" to 1, "3" to 2, "4" to 3),
            pk("Body mass index", ">21 kg/m²" to 0, "≤21 kg/m²" to 1)
        ),
        "Derived in stable COPD; four-year survival figures are from the original cohort.", 10.0,
        interpret = bands(7.0 to "Quartile 4 (7–10): four-year survival about 18%. Consider palliative needs and transplant assessment.", 5.0 to "Quartile 3 (5–6): about 57%.", 3.0 to "Quartile 2 (3–4): about 67%.", -1000.0 to "Quartile 1 (0–2): about 80%.")
    ),
    additive(
        G_RESP, "STOP-BANG", "Obstructive sleep apnoea screening",
        listOf(
            ck("Snoring loudly"), ck("Tired: daytime tiredness or sleepiness"), ck("Observed apnoea during sleep"), ck("High blood pressure (treated or untreated)"),
            ck("BMI >35 kg/m²"), ck("Age >50 years"), ck("Neck circumference >40 cm"), ck("Male sex")
        ),
        "A screening tool; confirm with polysomnography or home sleep testing.", 8.0,
        interpret = bands(5.0 to "High risk (5–8) of moderate-to-severe OSA.", 3.0 to "Intermediate risk (3–4). Consider confirmatory testing, especially with a high score subset (BMI >35, neck >40 cm, male).", -1000.0 to "Low risk (0–2).")
    ),
    additive(
        G_RESP, "Epworth Sleepiness Scale", "Daytime sleepiness",
        listOf(
            ess("Sitting and reading"), ess("Watching TV"), ess("Sitting inactive in a public place"), ess("Passenger in a car for an hour"),
            ess("Lying down to rest in the afternoon"), ess("Sitting and talking to someone"), ess("Sitting quietly after lunch (no alcohol)"), ess("In a car, stopped in traffic")
        ),
        "Subjective; assess driving safety and look for causes (OSA, medications, sleep deprivation).", 24.0,
        interpret = bands(16.0 to "Severe excessive daytime sleepiness (16–24).", 13.0 to "Moderate excessive sleepiness (13–15).", 11.0 to "Mild excessive sleepiness (11–12).", -1000.0 to "Normal range (0–10).")
    ),
    classify(
        G_RESP, "mMRC dyspnoea scale", "Modified Medical Research Council breathlessness", "Breathlessness",
        listOf(
            Triple("Grade 0 · Only with strenuous exercise", 0, "Not troubled by breathlessness except on strenuous exercise."),
            Triple("Grade 1 · Hurrying or slight hill", 1, "Short of breath when hurrying on the level or walking up a slight hill."),
            Triple("Grade 2 · Slower than peers", 2, "Walks slower than people of the same age or stops for breath at own pace. Symptomatic (GOLD)."),
            Triple("Grade 3 · Stops after ~100 m", 3, "Stops for breath after about 100 metres or a few minutes on the level."),
            Triple("Grade 4 · Too breathless to leave the house", 4, "Too breathless to leave the house or when dressing.")
        ),
        "Grade ≥2 indicates significant symptoms in COPD (GOLD groups B/E)."
    ),
    rule(
        G_RESP, "Light's criteria", "Pleural effusion: exudate or transudate",
        listOf(
            ck("Pleural fluid protein / serum protein >0.5"), ck("Pleural fluid LDH / serum LDH >0.6"),
            ck("Pleural fluid LDH >2/3 of the upper limit of normal serum LDH")
        ),
        "Can misclassify transudates in patients on diuretics; check serum-effusion albumin gradient if borderline.",
        "Exudate if any one criterion is met; transudate if none."
    ) { v ->
        if (v.sum() >= 1) ScoreOutcome("Exudate", "Consider infection, malignancy, PE, inflammatory disease; send cytology, culture and pH.")
        else ScoreOutcome("Transudate", "Consider heart failure, cirrhosis, nephrotic syndrome, hypoalbuminaemia.")
    },

    // ───────── Gastroenterology & liver ─────────
    additive(
        G_GI, "Ranson criteria", "Severity and mortality in acute pancreatitis (non-gallstone)",
        listOf(
            ck("At admission: age >55 years"), ck("At admission: WBC >16,000/µL"), ck("At admission: glucose >200 mg/dL (11 mmol/L)"),
            ck("At admission: LDH >350 IU/L"), ck("At admission: AST >250 IU/L"),
            ck("At 48 h: haematocrit fall >10 points"), ck("At 48 h: BUN rise >5 mg/dL"), ck("At 48 h: calcium <8 mg/dL (2 mmol/L)"),
            ck("At 48 h: PaO₂ <60 mmHg"), ck("At 48 h: base deficit >4 mEq/L"), ck("At 48 h: fluid sequestration >6 L")
        ),
        "Thresholds differ for gallstone pancreatitis. Needs 48 hours of data.", 11.0,
        interpret = bands(7.0 to "Score ≥7: very high mortality (near 100% in the original series).", 5.0 to "Score 5–6: mortality about 40%.", 3.0 to "Score 3–4: mortality about 15%.", -1000.0 to "Score 0–2: mortality about 1–3%.")
    ),
    ScoreDef(
        G_GI, "Rockall score (complete)", "Upper GI bleeding: rebleed and mortality risk",
        listOf(
            pk("Age", "<60 years" to 0, "60–79 years" to 1, "≥80 years" to 2),
            pk("Shock", "No shock (SBP ≥100, pulse <100)" to 0, "Tachycardia (pulse ≥100, SBP ≥100)" to 1, "Hypotension (SBP <100)" to 2),
            pk("Comorbidity", "None major" to 0, "Heart failure, ischaemic heart disease, other major" to 2, "Renal failure, liver failure, disseminated malignancy" to 3),
            pk("Endoscopic diagnosis", "Mallory-Weiss tear, no lesion" to 0, "All other diagnoses" to 1, "GI malignancy" to 2),
            pk("Stigmata of recent haemorrhage", "None, or dark spot only" to 0, "Blood, adherent clot, visible or spurting vessel" to 2)
        ),
        "Complete score needs endoscopy; the pre-endoscopy score is the first three items only.",
        "Score = sum of the five items (maximum 11)."
    ) { v ->
        val t = v.sum()
        val text = when {
            t >= 7 -> "High risk (≥7): mortality about 27% or more."
            t >= 5 -> "Raised risk (5–6): mortality about 11–17%."
            t >= 3 -> "Intermediate risk (3–4): mortality about 3–5%."
            else -> "Low risk (0–2): mortality below 1%; early discharge may be considered."
        }
        ScoreOutcome("Rockall ${fmtScore(t)} / 11", text)
    },
    additive(
        G_GI, "AIMS65", "In-hospital mortality in upper GI bleeding",
        listOf(ck("Albumin <3.0 g/dL (30 g/L)"), ck("INR >1.5"), ck("Altered mental status"), ck("Systolic BP ≤90 mmHg"), ck("Age ≥65 years")),
        "Predicts mortality, not need for intervention.", 5.0
    ) { t ->
        val m = listOf(0.3, 1.2, 5.3, 10.3, 16.5, 24.5)[t.toInt().coerceIn(0, 5)]
        "In-hospital mortality about ${fmtScore(m)}%. Score ≥2 suggests higher risk; consider admission and early endoscopy."
    },
    classify(
        G_GI, "West Haven grade", "Hepatic encephalopathy severity", "Clinical findings",
        listOf(
            Triple("Grade 0 · No abnormality", 0, "No encephalopathy detected (covert HE needs psychometric testing)."),
            Triple("Grade 1 · Trivial lack of awareness", 1, "Euphoria or anxiety, shortened attention span, sleep disturbance. Treat precipitants."),
            Triple("Grade 2 · Lethargy, disorientation", 2, "Lethargy, disorientation to time, personality change, asterixis. Overt HE: treat precipitants, lactulose, consider rifaximin."),
            Triple("Grade 3 · Somnolence to semi-stupor", 3, "Responsive to stimuli, confused, gross disorientation. Admit, protect airway risk, treat precipitants."),
            Triple("Grade 4 · Coma", 4, "Unresponsive to pain. ICU-level care; secure the airway.")
        ),
        "Always search for precipitants (infection, GI bleed, electrolytes, sedatives, constipation)."
    ),
    rule(
        G_GI, "Truelove & Witts severity", "Acute severe ulcerative colitis",
        listOf(ck("≥6 bloody stools per day"), ck("Heart rate >90/min"), ck("Temperature >37.8 °C"), ck("Haemoglobin <10.5 g/dL"), ck("ESR >30 mm/h")),
        "Also check CRP and abdominal imaging for toxic megacolon in severe attacks.",
        "Severe = ≥6 bloody stools per day plus at least one of the other four criteria."
    ) { v ->
        val others = v.drop(1).sum()
        when {
            v[0] == 1.0 && others >= 1 -> ScoreOutcome("Severe colitis", "Admit; intravenous corticosteroids, stool cultures including C. difficile, VTE prophylaxis, early gastroenterology and surgical review.")
            others == 0.0 && v[0] == 0.0 -> ScoreOutcome("Not severe (mild on these criteria)", "Outpatient treatment with aminosalicylates is usually appropriate; review if symptoms progress.")
            else -> ScoreOutcome("Moderate (does not meet severe criteria)", "Intensify therapy and review early; monitor for progression.")
        }
    },
    rule(
        G_GI, "Harvey-Bradshaw index", "Crohn's disease activity",
        listOf(
            pk("General well-being (yesterday)", "0 · Very well" to 0, "1 · Slightly below par" to 1, "2 · Poor" to 2, "3 · Very poor" to 3, "4 · Terrible" to 4),
            pk("Abdominal pain", "0 · None" to 0, "1 · Mild" to 1, "2 · Moderate" to 2, "3 · Severe" to 3),
            Num("Liquid or soft stools per day"),
            pk("Abdominal mass", "0 · None" to 0, "1 · Dubious" to 1, "2 · Definite" to 2, "3 · Definite and tender" to 3),
            ck("Arthralgia"), ck("Uveitis"), ck("Erythema nodosum"), ck("Aphthous ulcers"), ck("Pyoderma gangrenosum"), ck("Anal fissure"), ck("New fistula"), ck("Abscess")
        ),
        "Subjective components; combine with CRP, faecal calprotectin and endoscopy.",
        "Index = well-being + pain + stools/day + mass + 1 point per complication."
    ) { v ->
        val t = v.sum()
        val text = when {
            t > 16 -> "Severe disease (>16)."
            t >= 8 -> "Moderate disease (8–16)."
            t >= 5 -> "Mild disease (5–7)."
            else -> "Remission (<5)."
        }
        ScoreOutcome("HBI ${fmtScore(t)}", text)
    },
    additive(
        G_GI, "Partial Mayo score", "Ulcerative colitis activity (no endoscopy)",
        listOf(
            pk("Stool frequency", "0 · Normal" to 0, "1 · 1–2 more than normal" to 1, "2 · 3–4 more than normal" to 2, "3 · ≥5 more than normal" to 3),
            pk("Rectal bleeding", "0 · None" to 0, "1 · Streaks of blood less than half the time" to 1, "2 · Obvious blood most of the time" to 2, "3 · Blood alone passed" to 3),
            pk("Physician global assessment", "0 · Normal" to 0, "1 · Mild" to 1, "2 · Moderate" to 2, "3 · Severe" to 3)
        ),
        "Add endoscopic assessment for the full Mayo score.", 9.0,
        interpret = bands(7.0 to "Severe activity (7–9).", 5.0 to "Moderate activity (5–6).", 2.0 to "Mild activity (2–4).", -1000.0 to "Remission (0–1).")
    ),
    classify(
        G_GI, "Bristol stool scale", "Stool form", "Stool type",
        listOf(
            Triple("Type 1 · Separate hard lumps", 1, "Severe constipation."),
            Triple("Type 2 · Lumpy sausage", 2, "Mild constipation."),
            Triple("Type 3 · Sausage with cracks", 3, "Normal."),
            Triple("Type 4 · Smooth soft sausage", 4, "Normal (ideal)."),
            Triple("Type 5 · Soft blobs, clear edges", 5, "Lacking fibre or tending to diarrhoea."),
            Triple("Type 6 · Fluffy, mushy pieces", 6, "Mild diarrhoea."),
            Triple("Type 7 · Entirely liquid", 7, "Diarrhoea.")
        ),
        "Types 1–2 constipation; 3–4 normal; 6–7 diarrhoea."
    ),
    additive(
        G_GI, "Glasgow-Imrie (modified Glasgow)", "Severity in acute pancreatitis within 48 h",
        listOf(
            ck("Age >55 years"), ck("WBC >15,000/µL"), ck("Glucose >10 mmol/L (180 mg/dL), no diabetes"), ck("Urea >16 mmol/L (BUN >45 mg/dL)"),
            ck("PaO₂ <8 kPa (60 mmHg)"), ck("Calcium <2.0 mmol/L (8 mg/dL)"), ck("Albumin <32 g/L (3.2 g/dL)"), ck("LDH >600 U/L"), ck("AST/ALT >100 U/L")
        ),
        "Use the worst values in the first 48 hours.", 9.0,
        interpret = bands(3.0 to "Score ≥3: severe pancreatitis; consider HDU/ICU and early imaging.", -1000.0 to "Score <3: mild or moderate pancreatitis.")
    ),
    rule(
        G_GI, "Revised Atlanta classification", "Acute pancreatitis severity",
        listOf(ck("Persistent organ failure (>48 hours)"), ck("Transient organ failure (<48 hours)"), ck("Local complication (e.g. necrosis, collection) or exacerbation of a comorbidity")),
        "Organ failure is defined by a modified Marshall score ≥2 in respiratory, renal or cardiovascular systems.",
        "Severe if persistent organ failure; moderately severe if transient organ failure or complications; otherwise mild."
    ) { v ->
        when {
            v[0] == 1.0 -> ScoreOutcome("Severe acute pancreatitis", "Persistent organ failure: ICU care, nutrition support, and multidisciplinary management.")
            v[1] == 1.0 || v[2] == 1.0 -> ScoreOutcome("Moderately severe acute pancreatitis", "Transient organ failure or local/systemic complications: close monitoring; may need intervention for complications.")
            else -> ScoreOutcome("Mild acute pancreatitis", "No organ failure or complications: supportive care; early oral feeding as tolerated.")
        }
    }
)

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

// ═══════════ Library extension C: paediatrics, infectious disease, trauma ═══════════

// Library extension C: paediatrics, infectious disease, trauma (10 each).

internal val scoresPaedIdTrauma: List<ScoreDef> = listOf(
    // ───────── Paediatrics ─────────
    ScoreDef(
        G_PAED, "Paediatric Glasgow Coma Scale", "Consciousness in infants and children",
        listOf(
            pk("Eye opening", "4 · Spontaneous" to 4, "3 · To voice" to 3, "2 · To pain" to 2, "1 · None" to 1, def = 0),
            pk(
                "Verbal response",
                "5 · Smiles, coos, orientated (≥2 y: orientated)" to 5, "4 · Cries but consolable (≥2 y: confused)" to 4,
                "3 · Persistent irritability (≥2 y: inappropriate words)" to 3, "2 · Restless, agitated (≥2 y: incomprehensible sounds)" to 2, "1 · None" to 1, def = 0
            ),
            pk(
                "Motor response", "6 · Spontaneous or obeys commands" to 6, "5 · Localises pain (infant: withdraws to touch)" to 5, "4 · Withdraws from pain" to 4,
                "3 · Abnormal flexion" to 3, "2 · Extension" to 2, "1 · None" to 1, def = 0
            )
        ),
        "Use the verbal scale that matches the child's age (the label gives both). Sedation and intubation limit assessment.",
        "GCS = eye (1–4) + verbal (1–5) + motor (1–6)."
    ) { v ->
        val t = v.sum()
        val text = if (t >= 13) "Mild impairment (13–15)." else if (t >= 9) "Moderate impairment (9–12): close monitoring." else "Severe impairment (≤8): airway protection and urgent senior care."
        ScoreOutcome("Paediatric GCS ${fmtScore(t)}", text)
    },
    additive(
        G_PAED, "Westley croup score", "Severity of croup",
        listOf(
            pk("Stridor", "None" to 0, "When agitated" to 1, "At rest" to 2),
            pk("Retractions", "None" to 0, "Mild" to 1, "Moderate" to 2, "Severe" to 3),
            pk("Air entry", "Normal" to 0, "Decreased" to 1, "Markedly decreased" to 2),
            pk("Cyanosis", "None" to 0, "With agitation" to 4, "At rest" to 5),
            pk("Level of consciousness", "Normal" to 0, "Disoriented" to 5)
        ),
        "Reassess after treatment. Consider alternative diagnoses (epiglottitis, foreign body, tracheitis).", 17.0,
        interpret = bands(12.0 to "Impending respiratory failure (≥12): nebulised adrenaline, oxygen, steroid, urgent senior and airway review.", 6.0 to "Severe (6–11): steroid plus nebulised adrenaline; admit.", 3.0 to "Moderate (3–5): oral dexamethasone; observe; adrenaline if distress.", -1000.0 to "Mild (0–2): single-dose dexamethasone; home with safety-net advice.")
    ),
    additive(
        G_PAED, "Paediatric Appendicitis Score", "Likelihood of appendicitis in children",
        listOf(
            ck("Pain on cough, percussion or hopping (2)", 2.0), ck("Anorexia"), ck("Fever ≥38 °C"), ck("Nausea or vomiting"),
            ck("Tenderness in the right iliac fossa (2)", 2.0), ck("Migration of pain"), ck("Leukocytosis >10,000/µL"), ck("Neutrophilia (>75%)")
        ),
        "Use with examination and ultrasound; repeated review improves accuracy.", 10.0,
        interpret = bands(7.0 to "High likelihood (≥7): surgical review.", 4.0 to "Equivocal (4–6): observation, ultrasound and repeat examination.", -1000.0 to "Low (≤3): appendicitis unlikely; safety-net and review if worsening.")
    ),
    additive(
        G_PAED, "Silverman-Anderson index", "Neonatal respiratory distress",
        listOf(
            pk("Upper chest movement", "0 · Synchronised with abdomen" to 0, "1 · Lag on inspiration" to 1, "2 · See-saw" to 2),
            pk("Lower chest (intercostal retraction)", "0 · None" to 0, "1 · Just visible" to 1, "2 · Marked" to 2),
            pk("Xiphoid retraction", "0 · None" to 0, "1 · Just visible" to 1, "2 · Marked" to 2),
            pk("Nasal flaring", "0 · None" to 0, "1 · Minimal" to 1, "2 · Marked" to 2),
            pk("Expiratory grunt", "0 · None" to 0, "1 · Heard with stethoscope" to 1, "2 · Heard without stethoscope" to 2)
        ),
        "Reassess often; respond to the trend and to SpO₂.", 10.0,
        interpret = bands(7.0 to "Severe distress (≥7): impending respiratory failure; respiratory support.", 4.0 to "Moderate distress (4–6): oxygen and consider CPAP.", 1.0 to "Mild distress (1–3): close observation.", -1000.0 to "No respiratory distress (0).")
    ),
    rule(
        G_PAED, "Rochester criteria", "Low-risk febrile infant (≤60 days)",
        listOf(
            ck("Appears generally well"), ck("Previously healthy (term, no perinatal antibiotics, no chronic illness)"), ck("No focal skin, soft-tissue, bone, joint or ear infection"),
            ck("WBC 5,000–15,000/µL"), ck("Absolute band count ≤1,500/µL"), ck("Urinalysis ≤10 WBC/hpf and no bacteria"), ck("Stool ≤5 WBC/hpf (if diarrhoea)")
        ),
        "Younger infants (<28 days) are generally managed with a full sepsis work-up. Follow your local febrile infant pathway.",
        "Low risk only if all seven criteria are met."
    ) { v ->
        if (v.sum() == 7.0) ScoreOutcome("Low risk", "All criteria met: negative predictive value about 98–99% for serious bacterial infection; close follow-up or observation per local policy.")
        else ScoreOutcome("Not low risk", "At least one criterion is not met: full sepsis evaluation, empiric antibiotics and admission per local pathway.")
    },
    classify(
        G_PAED, "Kramer jaundice zones", "Visual estimate of neonatal bilirubin", "Extent of jaundice",
        listOf(
            Triple("Zone 1 · Head and neck", 1, "Roughly 4–8 mg/dL (70–140 µmol/L)."),
            Triple("Zone 2 · Down to the umbilicus", 2, "Roughly 5–12 mg/dL (85–205 µmol/L)."),
            Triple("Zone 3 · Down to the knees", 3, "Roughly 8–16 mg/dL (135–275 µmol/L)."),
            Triple("Zone 4 · Down to the ankles and wrists", 4, "Roughly 10–18 mg/dL (170–305 µmol/L)."),
            Triple("Zone 5 · Palms and soles", 5, "Above about 15 mg/dL (>255 µmol/L).")
        ),
        "Visual assessment is unreliable. Always measure transcutaneous or serum bilirubin and plot on the age-in-hours nomogram."
    ),
    additive(
        G_PAED, "PRAM score", "Paediatric Respiratory Assessment Measure (asthma)",
        listOf(
            pk("Suprasternal retraction", "Absent" to 0, "Present" to 2), pk("Scalene muscle contraction", "Absent" to 0, "Present" to 2),
            pk("Air entry", "Normal" to 0, "Decreased at the bases" to 1, "Decreased at apex and bases" to 2, "Minimal or absent" to 3),
            pk("Wheezing", "Absent" to 0, "Expiratory only" to 1, "Inspiratory and expiratory" to 2, "Audible without stethoscope or silent chest" to 3),
            pk("Oxygen saturation", "≥95%" to 0, "92–94%" to 1, "<92%" to 2)
        ),
        "Reassess after each treatment step.", 12.0,
        interpret = bands(8.0 to "Severe (8–12): back-to-back bronchodilators, steroid, consider magnesium and ICU review.", 4.0 to "Moderate (4–7): bronchodilator and steroid; reassess.", -1000.0 to "Mild (0–3): bronchodilator; consider discharge if improved.")
    ),
    additive(
        G_PAED, "Clinical Dehydration Scale", "Dehydration in children with gastroenteritis",
        listOf(
            pk("General appearance", "Normal" to 0, "Thirsty, restless or lethargic but irritable when touched" to 1, "Drowsy, limp, cold or sweaty" to 2),
            pk("Eyes", "Normal" to 0, "Slightly sunken" to 1, "Very sunken" to 2),
            pk("Mucous membranes (tongue)", "Moist" to 0, "Sticky" to 1, "Dry" to 2),
            pk("Tears", "Present" to 0, "Decreased" to 1, "Absent" to 2)
        ),
        "Validated for ages 1 month to 5 years. Weigh the child and review fluid losses.", 8.0,
        interpret = bands(5.0 to "Moderate to severe dehydration (5–8): IV or nasogastric rehydration; consider admission.", 1.0 to "Some dehydration (1–4): oral rehydration solution with small frequent volumes.", -1000.0 to "No dehydration (0).")
    ),
    rule(
        G_PAED, "Kawasaki disease criteria", "Diagnostic criteria (AHA)",
        listOf(
            ck("Fever for ≥5 days"), ck("Bilateral non-purulent conjunctival injection"), ck("Oral changes (red cracked lips, strawberry tongue, erythema)"),
            ck("Polymorphous rash"), ck("Cervical lymphadenopathy ≥1.5 cm (usually unilateral)"), ck("Extremity changes (erythema, oedema, periungual desquamation)")
        ),
        "Incomplete forms are common in infants; use laboratory criteria and echocardiography.",
        "Complete Kawasaki = fever ≥5 days plus at least 4 of the 5 principal features."
    ) { v ->
        val fever = v[0] == 1.0
        val features = v.drop(1).sum()
        when {
            fever && features >= 4 -> ScoreOutcome("Complete Kawasaki disease", "Treat promptly: IVIG and aspirin per protocol; echocardiography; cardiology follow-up.")
            fever && features >= 2 -> ScoreOutcome("Possible incomplete Kawasaki", "Check CRP, ESR, albumin, ALT, WBC, platelets, urinalysis and echocardiogram; treat if criteria are met.")
            else -> ScoreOutcome("Criteria not met", "Consider other febrile illnesses; review if fever persists or features evolve.")
        }
    },
    classify(
        G_PAED, "Tanner stage (breast / genital)", "Pubertal development", "Stage",
        listOf(
            Triple("Stage 1 · Prepubertal", 1, "No breast tissue or testicular enlargement."),
            Triple("Stage 2 · Early puberty", 2, "Breast bud, or testicular enlargement and scrotal change. Girls about 8–13 years, boys about 9–14."),
            Triple("Stage 3 · Mid puberty", 3, "Further breast enlargement, or penile lengthening with testicular growth."),
            Triple("Stage 4 · Late puberty", 4, "Areolar mound (girls), or penile broadening and darker scrotum (boys)."),
            Triple("Stage 5 · Adult", 5, "Adult breast contour, or adult genitalia.")
        ),
        "Puberty before 8 years (girls) or 9 years (boys) is precocious; absence by 13 (girls) or 14 (boys) is delayed."
    ),

    // ───────── Infectious disease ─────────
    rule(
        G_ID, "IDSA/ATS severe CAP criteria", "Need for ICU admission in community-acquired pneumonia",
        listOf(
            ck("Major: septic shock requiring vasopressors"), ck("Major: respiratory failure requiring mechanical ventilation"),
            ck("Minor: respiratory rate ≥30/min"), ck("Minor: PaO₂/FiO₂ ≤250"), ck("Minor: multilobar infiltrates"), ck("Minor: confusion or disorientation"),
            ck("Minor: uraemia (BUN ≥20 mg/dL)"), ck("Minor: leukopenia (WBC <4,000/µL)"), ck("Minor: thrombocytopenia (<100,000/µL)"),
            ck("Minor: hypothermia (<36 °C)"), ck("Minor: hypotension needing aggressive fluid resuscitation")
        ),
        "Use with CURB-65 or PSI and clinical judgement.",
        "Severe CAP if at least 1 major criterion or at least 3 minor criteria."
    ) { v ->
        val major = v.take(2).sum()
        val minor = v.drop(2).sum()
        if (major >= 1 || minor >= 3) ScoreOutcome("Severe CAP", "Criteria met (${fmtScore(major)} major, ${fmtScore(minor)} minor): ICU or high-dependency admission; early broad antibiotics per local guideline.")
        else ScoreOutcome("Does not meet severe CAP criteria", "${fmtScore(minor)} minor criteria. Use CURB-65 / PSI and clinical judgement for the care setting.")
    },
    rule(
        G_ID, "Modified Duke criteria", "Infective endocarditis diagnosis",
        listOf(
            ck("Major: typical organisms in two separate blood cultures (or persistently positive)"), ck("Major: evidence of endocardial involvement (echo vegetation, abscess, new regurgitation)"),
            ck("Minor: predisposing heart condition or injection drug use"), ck("Minor: fever ≥38.0 °C"), ck("Minor: vascular phenomena (emboli, mycotic aneurysm, Janeway lesions)"),
            ck("Minor: immunological phenomena (glomerulonephritis, Osler nodes, Roth spots, rheumatoid factor)"), ck("Minor: microbiological evidence not meeting a major criterion")
        ),
        "The 2023 Duke-ISCVID criteria add items (e.g. new imaging and surgical findings). Use cardiology and ID input.",
        "Definite: 2 major, or 1 major + 3 minor, or 5 minor. Possible: 1 major + 1 minor, or 3 minor."
    ) { v ->
        val major = v.take(2).sum()
        val minor = v.drop(2).sum()
        when {
            major >= 2 || (major == 1.0 && minor >= 3) || minor >= 5 -> ScoreOutcome("Definite endocarditis", "Duke criteria met (${fmtScore(major)} major, ${fmtScore(minor)} minor): admit; targeted IV antibiotics and cardiac surgery review.")
            (major == 1.0 && minor >= 1) || minor >= 3 -> ScoreOutcome("Possible endocarditis", "Further imaging (TOE, PET-CT) and repeat cultures; treat empirically if clinically suspected.")
            else -> ScoreOutcome("Endocarditis rejected / unlikely", "Criteria not met; consider alternative diagnoses and repeat if suspicion persists.")
        }
    },
    additive(
        G_ID, "FeverPAIN", "Streptococcal sore throat",
        listOf(ck("Fever in the last 24 h"), ck("Purulence (pharyngeal or tonsillar exudate)"), ck("Attend rapidly (≤3 days)"), ck("Severely inflamed tonsils"), ck("No cough or coryza")),
        "Follow local guidance. Seek urgent review for quinsy, airway concern or systemic illness.", 5.0,
        interpret = bands(4.0 to "4–5: about 62–65% likelihood of streptococcus; immediate antibiotic or short delayed prescription.", 2.0 to "2–3: about 34–40%; consider delayed antibiotic prescription.", -1000.0 to "0–1: about 13–18%; antibiotics not needed.")
    ),
    additive(
        G_ID, "Bacterial Meningitis Score", "Children with CSF pleocytosis (2 months–19 years)",
        listOf(ck("CSF Gram stain positive"), ck("CSF absolute neutrophil count ≥1,000/µL"), ck("CSF protein ≥80 mg/dL"), ck("Peripheral blood ANC ≥10,000/µL"), ck("Seizure at or before presentation")),
        "Not for antibiotic-pretreated children, ill-appearing children, or immunocompromised patients.", 5.0,
        interpret = bands(1.0 to "Score ≥1: not very low risk; treat as bacterial meningitis until proven otherwise.", -1000.0 to "Score 0: very low risk of bacterial meningitis (negative predictive value about 98–99%).")
    ),
    ScoreDef(
        G_ID, "MASCC risk index", "Febrile neutropenia: low-risk patients",
        listOf(
            pk("Burden of illness", "No or mild symptoms (5)" to 5, "Moderate symptoms (3)" to 3, "Severe symptoms (0)" to 0, def = 0),
            ck("No hypotension (SBP >90 mmHg) (5)", 5.0), ck("No COPD (4)", 4.0), ck("Solid tumour, or haematological malignancy with no prior fungal infection (4)", 4.0),
            ck("No dehydration requiring IV fluids (3)", 3.0), ck("Outpatient at onset of fever (3)", 3.0), ck("Age <60 years (2)", 2.0)
        ),
        "Tick each favourable feature that applies. Use with local febrile neutropenia policy; low risk still needs close follow-up.",
        "Score = burden of illness points + points for each favourable feature (maximum 26)."
    ) { v ->
        val t = v.sum()
        val text = if (t >= 21) "Low risk (≥21): outpatient or early-discharge oral antibiotic therapy may be considered." else "High risk (<21): inpatient IV broad-spectrum antibiotics."
        ScoreOutcome("MASCC ${fmtScore(t)} / 26", text)
    },
    rule(
        G_ID, "C. difficile severity (IDSA/SHEA)", "Severity of Clostridioides difficile infection",
        listOf(ck("WBC ≥15,000/µL"), ck("Serum creatinine >1.5 mg/dL (133 µmol/L)"), ck("Hypotension or shock"), ck("Ileus"), ck("Megacolon")),
        "Review local antimicrobial guideline; stop unnecessary antibiotics and review PPI.",
        "Fulminant if hypotension/shock, ileus or megacolon; severe if WBC ≥15,000 or creatinine >1.5 mg/dL; otherwise non-severe."
    ) { v ->
        when {
            v[2] + v[3] + v[4] >= 1 -> ScoreOutcome("Fulminant C. difficile", "Oral vancomycin high dose (± IV metronidazole; rectal vancomycin if ileus), surgical and ICU review.")
            v[0] + v[1] >= 1 -> ScoreOutcome("Severe C. difficile", "Oral vancomycin or fidaxomicin (10 days); monitor closely.")
            else -> ScoreOutcome("Non-severe C. difficile", "Oral vancomycin or fidaxomicin per guideline; review progress at 48–72 hours.")
        }
    },
    additive(
        G_ID, "Kocher criteria", "Septic arthritis of the hip in children",
        listOf(ck("Non-weight-bearing on the affected side"), ck("ESR >40 mm/h"), ck("Fever >38.5 °C"), ck("WBC >12,000/µL")),
        "Validated for hip joint; local prevalence changes predictive values. Consider ultrasound and aspiration when suspicion is high.", 4.0
    ) { t ->
        val p = listOf(0.2, 3.0, 40.0, 93.1, 99.6)[t.toInt().coerceIn(0, 4)]
        "Predicted probability of septic arthritis about ${fmtScore(p)}%. Score ≥2 warrants urgent orthopaedic review."
    },
    classify(
        G_ID, "Eron classification", "Cellulitis severity and setting of care", "Clinical picture",
        listOf(
            Triple("Class I · No systemic toxicity, no comorbidity", 1, "Oral antibiotics, outpatient management."),
            Triple("Class II · Systemic illness or comorbidity", 2, "Comorbidity (diabetes, obesity, venous insufficiency): oral or outpatient IV antibiotics; consider observation."),
            Triple("Class III · Significant toxicity or unstable comorbidity", 3, "Admit for IV antibiotics; limb-threatening infection is possible."),
            Triple("Class IV · Sepsis or life-threatening infection", 4, "Sepsis syndrome, necrotising fasciitis concern: ICU, resuscitation, urgent surgical review.")
        ),
        "Reassess at 48 hours; consider abscess, necrotising infection and deep venous thrombosis if not improving."
    ),
    classify(
        G_ID, "IWGDF/IDSA diabetic foot infection", "Severity of diabetic foot infection", "Findings",
        listOf(
            Triple("Uninfected · No purulence or inflammation", 1, "No antibiotics; manage the ulcer, offloading and vascular status."),
            Triple("Mild · ≥2 inflammation signs, erythema ≤2 cm, skin only", 2, "Oral antibiotics targeted to staphylococci and streptococci; outpatient care."),
            Triple("Moderate · Erythema >2 cm or deeper structures, no SIRS", 3, "Consider osteomyelitis, abscess; imaging, debridement and broader antibiotics."),
            Triple("Severe · Infection with ≥2 SIRS criteria", 4, "Admit, IV broad antibiotics, urgent surgical review and vascular assessment.")
        ),
        "Always check for peripheral arterial disease and osteomyelitis (probe-to-bone, MRI)."
    ),
    rule(
        G_ID, "WHO dengue classification (2009)", "Dengue severity",
        listOf(
            ck("Warning: abdominal pain or tenderness"), ck("Warning: persistent vomiting"), ck("Warning: clinical fluid accumulation"), ck("Warning: mucosal bleeding"),
            ck("Warning: lethargy or restlessness"), ck("Warning: liver enlargement >2 cm"), ck("Warning: rising haematocrit with rapidly falling platelets"),
            ck("Severe: plasma leakage causing shock or respiratory distress"), ck("Severe: severe bleeding"), ck("Severe: severe organ involvement (AST/ALT ≥1000, CNS, heart)")
        ),
        "Look for dengue in travellers with fever. Fluid management is the cornerstone; avoid NSAIDs.",
        "Severe if any severe sign; with warning signs if any warning sign; otherwise without warning signs."
    ) { v ->
        val warning = v.take(7).sum()
        val severe = v.drop(7).sum()
        when {
            severe >= 1 -> ScoreOutcome("Severe dengue", "Emergency care: intravenous fluids, close monitoring, ICU/HDU, and blood products if major bleeding.")
            warning >= 1 -> ScoreOutcome("Dengue with warning signs", "Admit for observation and IV fluids; monitor haematocrit and platelets.")
            else -> ScoreOutcome("Dengue without warning signs", "Oral hydration, paracetamol, daily review with a clear return plan.")
        }
    },

    // ───────── Trauma ─────────
    rule(
        G_TRAUMA, "NEXUS C-spine criteria", "Cervical spine imaging decision",
        listOf(ck("Posterior midline cervical tenderness"), ck("Focal neurological deficit"), ck("Altered level of alertness"), ck("Evidence of intoxication"), ck("Painful distracting injury")),
        "Not for children under 1 year or penetrating trauma; use with clinical judgement.",
        "Low risk only if all five criteria are absent."
    ) { v ->
        if (v.sum() == 0.0) ScoreOutcome("Low risk", "All NEXUS criteria absent: cervical spine imaging is not required (sensitivity about 99%).")
        else ScoreOutcome("Imaging indicated", "At least one NEXUS criterion present: image the cervical spine (CT) and keep immobilised until cleared.")
    },
    rule(
        G_TRAUMA, "Canadian C-spine rule", "Cervical spine imaging in alert, stable trauma patients",
        listOf(
            ck("High risk: age ≥65 years"), ck("High risk: dangerous mechanism (fall ≥1 m or 5 stairs, axial load, high-speed or rollover MVC, ejection, bicycle collision)"),
            ck("High risk: paraesthesias in the extremities"),
            ck("Low risk factor present (simple rear-end MVC, sitting in ED, ambulatory, delayed neck pain onset, no midline tenderness)"),
            ck("Able to actively rotate neck 45° to the left and right")
        ),
        "For alert (GCS 15), stable patients aged ≥16 with neck pain. Not for penetrating injury or known vertebral disease.",
        "Image if any high-risk factor; otherwise image if no low-risk factor is present or if the patient cannot rotate the neck 45° each way."
    ) { v ->
        val high = v[0] + v[1] + v[2] >= 1
        when {
            high -> ScoreOutcome("Radiography indicated", "A high-risk factor is present: image the cervical spine.")
            v[3] == 0.0 -> ScoreOutcome("Radiography indicated", "No low-risk factor allowing safe range-of-motion assessment: image the cervical spine.")
            v[4] == 0.0 -> ScoreOutcome("Radiography indicated", "Unable to rotate the neck 45° both ways: image the cervical spine.")
            else -> ScoreOutcome("No imaging required", "Low risk with full rotation: the cervical spine can be cleared clinically.")
        }
    },
    rule(
        G_TRAUMA, "Canadian CT head rule", "CT in minor head injury (GCS 13–15)",
        listOf(
            ck("High risk: GCS <15 at 2 hours after injury"), ck("High risk: suspected open or depressed skull fracture"), ck("High risk: sign of basal skull fracture"),
            ck("High risk: vomiting ≥2 episodes"), ck("High risk: age ≥65 years"),
            ck("Medium risk: amnesia before impact ≥30 minutes"), ck("Medium risk: dangerous mechanism (pedestrian struck, ejected, fall >1 m or 5 stairs)")
        ),
        "For witnessed loss of consciousness, amnesia or disorientation with GCS 13–15. Not for anticoagulated patients, seizures or age <16.",
        "High risk: any of the first five. Medium risk: either of the last two."
    ) { v ->
        val high = v.take(5).sum()
        val medium = v.drop(5).sum()
        when {
            high >= 1 -> ScoreOutcome("High risk of neurosurgical intervention", "CT head is indicated.")
            medium >= 1 -> ScoreOutcome("Medium risk of brain injury on CT", "CT head is indicated.")
            else -> ScoreOutcome("Low risk", "CT head not required by this rule; give head-injury advice and safety-net.")
        }
    },
    classify(
        G_TRAUMA, "ATLS haemorrhage class", "Estimated blood loss and physiological response", "Findings",
        listOf(
            Triple("Class I · <15% (<750 mL)", 1, "Heart rate normal, BP normal, RR 14–20. Minimal effect; observe."),
            Triple("Class II · 15–30% (750–1500 mL)", 2, "HR 100–120, BP normal, narrowed pulse pressure, RR 20–30. Crystalloid; may need blood."),
            Triple("Class III · 30–40% (1500–2000 mL)", 3, "HR 120–140, low BP, RR 30–40, confusion. Blood products and surgical control."),
            Triple("Class IV · >40% (>2000 mL)", 4, "HR >140, markedly low BP, lethargy. Immediate massive transfusion and haemorrhage control.")
        ),
        "Estimates assume a 70 kg adult; older adults and those on beta-blockers may not mount a tachycardia."
    ),
    additive(
        G_TRAUMA, "Paediatric Trauma Score", "Injury severity in children",
        listOf(
            pk("Size", ">20 kg" to 2, "10–20 kg" to 1, "<10 kg" to -1, def = 0),
            pk("Airway", "Normal" to 2, "Maintainable" to 1, "Unmaintainable (intubated)" to -1, def = 0),
            pk("Systolic BP", ">90 mmHg" to 2, "50–90 mmHg" to 1, "<50 mmHg" to -1, def = 0),
            pk("Central nervous system", "Awake" to 2, "Obtunded or any loss of consciousness" to 1, "Coma or decerebrate" to -1, def = 0),
            pk("Open wound", "None" to 2, "Minor" to 1, "Major or penetrating" to -1, def = 0),
            pk("Skeletal", "None" to 2, "Closed fracture" to 1, "Open or multiple fractures" to -1, def = 0)
        ),
        "Do not delay resuscitation or transfer to calculate the score.", 12.0,
        interpret = bands(9.0 to "Score 9–12: low risk of mortality; manage at an appropriate paediatric facility.", 1.0 to "Score ≤8 (1–8): consider paediatric trauma centre; higher risk of morbidity.", -1000.0 to "Score ≤0: very high mortality risk; trauma-centre care.")
    ),
    rule(
        G_TRAUMA, "Injury Severity Score", "Anatomical severity from AIS regional scores",
        listOf(
            pk("Head and neck (AIS)", "0 · None" to 0, "1 · Minor" to 1, "2 · Moderate" to 2, "3 · Serious" to 3, "4 · Severe" to 4, "5 · Critical" to 5, "6 · Unsurvivable" to 6),
            pk("Face (AIS)", "0 · None" to 0, "1 · Minor" to 1, "2 · Moderate" to 2, "3 · Serious" to 3, "4 · Severe" to 4, "5 · Critical" to 5, "6 · Unsurvivable" to 6),
            pk("Chest (AIS)", "0 · None" to 0, "1 · Minor" to 1, "2 · Moderate" to 2, "3 · Serious" to 3, "4 · Severe" to 4, "5 · Critical" to 5, "6 · Unsurvivable" to 6),
            pk("Abdomen / pelvic contents (AIS)", "0 · None" to 0, "1 · Minor" to 1, "2 · Moderate" to 2, "3 · Serious" to 3, "4 · Severe" to 4, "5 · Critical" to 5, "6 · Unsurvivable" to 6),
            pk("Extremities / pelvic girdle (AIS)", "0 · None" to 0, "1 · Minor" to 1, "2 · Moderate" to 2, "3 · Serious" to 3, "4 · Severe" to 4, "5 · Critical" to 5, "6 · Unsurvivable" to 6),
            pk("External (AIS)", "0 · None" to 0, "1 · Minor" to 1, "2 · Moderate" to 2, "3 · Serious" to 3, "4 · Severe" to 4, "5 · Critical" to 5, "6 · Unsurvivable" to 6)
        ),
        "Needs AIS coding of each injury (worst per region). Calculated after assessment, not at triage.",
        "ISS = sum of the squares of the three highest AIS region scores; any AIS 6 sets ISS to 75."
    ) { v ->
        val iss = if (v.any { it == 6.0 }) 75.0 else v.sortedDescending().take(3).sumOf { it * it }
        val text = when {
            iss >= 75 -> "ISS 75: injury judged unsurvivable by AIS 6."
            iss >= 25 -> "Very severe / critical (≥25): high mortality; trauma-centre care."
            iss > 15 -> "Major trauma (16–24)."
            iss >= 9 -> "Moderate (9–15)."
            else -> "Minor (1–8)."
        }
        ScoreOutcome("ISS ${fmtScore(iss)}", text)
    },
    rule(
        G_TRAUMA, "Ottawa ankle and foot rules", "Radiography after ankle or midfoot injury",
        listOf(
            ck("Pain in the malleolar zone"), ck("Bone tenderness at the posterior edge or tip of the lateral malleolus"), ck("Bone tenderness at the posterior edge or tip of the medial malleolus"),
            ck("Pain in the midfoot zone"), ck("Bone tenderness at the base of the 5th metatarsal"), ck("Bone tenderness at the navicular"),
            ck("Unable to bear weight for four steps (immediately and in the ED)")
        ),
        "Not for age <18 (modified rules), intoxication, multiple injuries or reduced sensation.",
        "Ankle series if malleolar pain plus lateral/medial malleolus tenderness or inability to bear weight. Foot series if midfoot pain plus 5th metatarsal/navicular tenderness or inability to bear weight."
    ) { v ->
        val ankle = v[0] == 1.0 && (v[1] == 1.0 || v[2] == 1.0 || v[6] == 1.0)
        val foot = v[3] == 1.0 && (v[4] == 1.0 || v[5] == 1.0 || v[6] == 1.0)
        when {
            ankle && foot -> ScoreOutcome("Ankle and foot radiographs indicated", "Both rules are positive.")
            ankle -> ScoreOutcome("Ankle radiographs indicated", "The ankle rule is positive.")
            foot -> ScoreOutcome("Foot radiographs indicated", "The midfoot rule is positive.")
            else -> ScoreOutcome("Radiographs not required", "Fracture is unlikely (sensitivity near 100%); give advice and follow-up.")
        }
    },
    rule(
        G_TRAUMA, "Ottawa knee rule", "Radiography after acute knee injury",
        listOf(ck("Age ≥55 years"), ck("Isolated tenderness of the patella"), ck("Tenderness at the head of the fibula"), ck("Unable to flex the knee to 90°"), ck("Unable to bear weight for four steps (immediately and in the ED)")),
        "Not for age <18, isolated skin injury or altered sensorium.",
        "Radiograph if any one criterion is present."
    ) { v ->
        if (v.sum() >= 1) ScoreOutcome("Knee radiograph indicated", "At least one Ottawa knee criterion present.")
        else ScoreOutcome("Radiograph not required", "No criteria present: fracture very unlikely (sensitivity near 100%).")
    },
    rule(
        G_TRAUMA, "ABC score", "Assessment of Blood Consumption: massive transfusion prediction",
        listOf(ck("Penetrating mechanism"), ck("Systolic BP ≤90 mmHg in the ED"), ck("Heart rate ≥120/min in the ED"), ck("Positive FAST")),
        "Use alongside clinical judgement and local massive transfusion protocol triggers.",
        "Score = number of positive items (0–4); ≥2 predicts massive transfusion."
    ) { v ->
        val t = v.sum()
        if (t >= 2) ScoreOutcome("ABC ${fmtScore(t)} / 4", "Score ≥2: massive transfusion likely. Activate the massive transfusion protocol and plan haemorrhage control.")
        else ScoreOutcome("ABC ${fmtScore(t)} / 4", "Score <2: massive transfusion less likely; reassess frequently.")
    },
    classify(
        G_TRAUMA, "ASIA impairment scale", "Spinal cord injury completeness", "Grade",
        listOf(
            Triple("A · Complete", 1, "No sensory or motor function preserved in the sacral segments S4–S5."),
            Triple("B · Sensory incomplete", 2, "Sensory but not motor function preserved below the neurological level, including S4–S5."),
            Triple("C · Motor incomplete", 3, "Motor function preserved below the level; more than half of key muscles below the level have a grade <3."),
            Triple("D · Motor incomplete", 4, "Motor function preserved; at least half of key muscles below the level have a grade ≥3."),
            Triple("E · Normal", 5, "Sensory and motor function normal.")
        ),
        "Complete the full ISNCSCI examination to define the neurological level and grade."
    )
)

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
