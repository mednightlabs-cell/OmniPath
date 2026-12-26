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
 * Layout (v61 Phase 1 remainder, 2026-12-24): split by system group into
 * ClinicalScoreLibrary.kt (emergency/cardiology/respiratory/GI),
 * ClinicalScoreLibraryNeuroSurgeryOb.kt, ClinicalScoreLibraryPaedIdTrauma.kt and
 * ClinicalScoreLibraryExtra.kt. The split is a pure move: every property keeps its exact
 * name and content, so the registry in ClinicalScoreCards.kt compiles unchanged. New scores
 * belong inside the matching system-group file — never a new letter file.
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

