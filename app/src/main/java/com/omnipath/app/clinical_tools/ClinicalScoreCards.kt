package com.omnipath.app.clinical_tools

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import java.util.Locale
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

// Interactive scores for the Tools tab. Each card collects the criteria, then shows the score and its interpretation
// in a container below. Interpretation text is reference support only: it never replaces clinical judgement.

internal sealed class ScoreInput
internal class Chk(val label: String, val pts: Double = 1.0) : ScoreInput()
internal class Pick(val title: String, val options: List<Pair<String, Double>>, val defaultIndex: Int? = null) : ScoreInput()
internal class Num(val label: String) : ScoreInput()

internal class ScoreOutcome(val headline: String, val interpretation: String)

internal class ScoreDef(
    val group: String,
    val name: String,
    val purpose: String,
    val inputs: List<ScoreInput>,
    val caution: String,
    val formula: String? = null,
    val compute: (List<Double>) -> ScoreOutcome
) : ClinicalToolDef {
    override val toolGroup: String get() = group
    override val toolName: String get() = name
    override val toolPurpose: String get() = purpose
    override val toolKind: TopicToolKind get() = TopicToolKind.SCORE
}

internal fun fmtScore(v: Double): String =
    if (v == v.toLong().toDouble()) v.toLong().toString() else String.format(Locale.US, "%.1f", v)

internal fun ck(label: String, pts: Double = 1.0): ScoreInput = Chk(label, pts)

internal fun pk(title: String, vararg options: Pair<String, Int>, def: Int? = null): ScoreInput =
    Pick(title, options.map { it.first to it.second.toDouble() }, def)

internal fun additive(
    group: String, name: String, purpose: String, inputs: List<ScoreInput>, caution: String,
    max: Double, formula: String? = null, interpret: (Double) -> String
) = ScoreDef(group, name, purpose, inputs, caution, formula) { v ->
    val total = v.sum()
    ScoreOutcome("Score ${fmtScore(total)} / ${fmtScore(max)}", interpret(total))
}

/** Interpretation by minimum total: list the bands from highest to lowest threshold. */
internal fun bands(vararg b: Pair<Double, String>): (Double) -> String = { t -> (b.firstOrNull { t >= it.first } ?: b.last()).second }

/** Score whose result is not a simple sum: supply the formula text shown to the user. */
internal fun rule(
    group: String, name: String, purpose: String, inputs: List<ScoreInput>, caution: String, formula: String,
    compute: (List<Double>) -> ScoreOutcome
) = ScoreDef(group, name, purpose, inputs, caution, formula, compute)

/** Pure classification: choose a category; each option carries its own interpretation. Labels are "Short · description". */
internal fun classify(
    group: String, name: String, purpose: String, title: String, options: List<Triple<String, Int, String>>, caution: String
): ScoreDef = ScoreDef(
    group, name, purpose, listOf(Pick(title, options.map { it.first to it.second.toDouble() }, 0)), caution,
    "No arithmetic: the result is the category you select."
) { v ->
    val hit = options.firstOrNull { it.second.toDouble() == v[0] } ?: options.first()
    ScoreOutcome("$name: ${hit.first.substringBefore(" · ")}", hit.third)
}

private val scoreFormulaOverrides = mapOf(
    "MELD-Na" to "MELD = 3.78·ln(bilirubin mg/dL) + 11.2·ln(INR) + 9.57·ln(creatinine mg/dL) + 6.43 (each lab floored at 1.0, creatinine capped at 4.0). MELD-Na = MELD + 1.32·(137 − Na) − 0.033·MELD·(137 − Na) when MELD > 11 (Na limited to 125–137).",
    "CKD-EPI eGFR (2021)" to "eGFR = 142 × min(Scr/κ, 1)^α × max(Scr/κ, 1)^−1.200 × 0.9938^age × 1.012 [if female]. κ = 0.7 (female) or 0.9 (male); α = −0.241 (female) or −0.302 (male); Scr in mg/dL.",
    "KDIGO AKI staging" to "Stage = the higher of the creatinine-based stage and the urine-output-based stage (KDIGO 2012).",
    "Revised Trauma Score" to "Triage RTS = coded GCS + coded SBP + coded RR (0–12). Weighted RTS = 0.9368·GCS + 0.7326·SBP + 0.2908·RR (coded values).",
    "Pre-eclampsia severe features" to "Count of severe features; one or more present = severe features."
)

/** Text for the collapsible "Formula" line in the result container. */
internal fun ScoreDef.formulaText(): String {
    val base = formula
        ?: scoreFormulaOverrides[name]
        ?: buildString {
            append("Score = sum of the points of the selected items.")
            inputs.forEach { item ->
                when (item) {
                    is Chk -> append("\n• ").append(item.label).append(if (item.pts >= 0) " (+" else " (").append(fmtScore(item.pts)).append(")")
                    is Pick -> append("\n• ").append(item.title).append(": ").append(item.options.joinToString("; ") { "${it.first} = ${fmtScore(it.second)}" })
                    is Num -> append("\n• ").append(item.label).append(" (number entered)")
                }
            }
        }
    val meta = scoreMetaFor(name, caution)
    return base + "\n\n" + meta.asText()
}


internal const val G_EMERGENCY = "Emergency & critical care"
internal const val G_CARDIO = "Cardiology"
internal const val G_RESP = "Respiratory"
internal const val G_GI = "Gastroenterology & liver"
internal const val G_NEURO = "Neurology"
internal const val G_RENAL = "Nephrology & urology"
internal const val G_SURG = "Surgery"
internal const val G_OB = "Obstetrics"
internal const val G_PAED = "Paediatrics"
internal const val G_ID = "Infectious disease"
internal const val G_TRAUMA = "Trauma"

internal val clinicalScoreGroups = listOf(G_EMERGENCY, G_CARDIO, G_RESP, G_GI, G_NEURO, G_RENAL, G_SURG, G_OB, G_PAED, G_ID, G_TRAUMA, G_ENDO, G_HAEM, G_PSY)

/** Scores that depend on a local chart and therefore stay as reference text only (no calculator). */
private class LocalChartReference(val name: String, val purpose: String, val interpretation: String, val caution: String)

private val localChartReferences = listOf(
    LocalChartReference(
        "Modified Early Obstetric Warning Score", "Maternal physiological deterioration",
        "Any trigger requires review according to local obstetric escalation pathway.",
        "Thresholds vary by institution; do not substitute a generic adult NEWS2."
    ),
    LocalChartReference(
        "PEWS", "Deterioration in children",
        "Follow the locally validated PEWS escalation bands.",
        "No single universal PEWS chart; age and institution-specific charts are essential."
    )
)

private val baseScoreDefs: List<ScoreDef> = listOf(
    // ── Emergency & critical care ──
    ScoreDef(
        G_EMERGENCY, "NEWS2", "Adult physiological deterioration",
        listOf(
            pk("Respiratory rate (breaths/min)", "12–20" to 0, "9–11" to 1, "21–24" to 2, "≤8" to 3, "≥25" to 3),
            pk(
                "SpO₂", "Scale 1 · ≥96%" to 0, "Scale 1 · 94–95%" to 1, "Scale 1 · 92–93%" to 2, "Scale 1 · ≤91%" to 3,
                "Scale 2 · 88–92% (or ≥93% on air)" to 0, "Scale 2 · 86–87%" to 1, "Scale 2 · 84–85%" to 2, "Scale 2 · ≤83%" to 3,
                "Scale 2 · 93–94% on oxygen" to 1, "Scale 2 · 95–96% on oxygen" to 2, "Scale 2 · ≥97% on oxygen" to 3
            ),
            pk("Air or oxygen", "Room air" to 0, "Supplemental oxygen" to 2),
            pk("Systolic BP (mmHg)", "111–219" to 0, "101–110" to 1, "91–100" to 2, "≤90" to 3, "≥220" to 3),
            pk("Pulse (beats/min)", "51–90" to 0, "41–50" to 1, "91–110" to 1, "111–130" to 2, "≤40" to 3, "≥131" to 3),
            pk("Consciousness", "Alert" to 0, "New confusion, or responds to voice / pain / unresponsive" to 3),
            pk("Temperature (°C)", "36.1–38.0" to 0, "35.1–36.0" to 1, "38.1–39.0" to 1, "≥39.1" to 2, "≤35.0" to 3)
        ),
        "Use the correct SpO₂ scale (Scale 2 only for target 88–92% e.g. hypercapnic failure, as decided by a clinician). NEWS2 does not replace clinical concern."
    ) { v ->
        val total = v.sum()
        val singleRed = v.filterIndexed { i, _ -> i != 2 }.any { it == 3.0 }
        val text = when {
            total >= 7 -> "High clinical risk: emergency assessment and response by a critical-care competent team, with continuous monitoring."
            total >= 5 -> "Medium clinical risk: urgent review by a clinician competent in acute illness; consider escalation to critical care."
            singleRed -> "Low-medium risk: a single parameter scored 3. Urgent ward-based clinical review."
            total >= 1 -> "Low clinical risk: ward-based response, frequency of observations per local policy (minimum 4–6 hourly)."
            else -> "Score 0: routine monitoring (minimum 12-hourly)."
        }
        ScoreOutcome("NEWS2 ${fmtScore(total)}", text)
    },
    additive(
        G_EMERGENCY, "qSOFA", "Quick bedside prompt for poor outcome in suspected infection",
        listOf(ck("Respiratory rate ≥22/min"), ck("Altered mentation (GCS <15)"), ck("Systolic BP ≤100 mmHg")),
        "A prompt, not a diagnostic or exclusion tool. A low score does not rule out sepsis.", 3.0
    ) { t ->
        if (t >= 2) "≥2 points: higher risk of death or prolonged ICU stay. Assess for organ dysfunction (e.g. SOFA, lactate) and escalate per sepsis pathway."
        else "<2 points: sepsis is not excluded. Continue clinical assessment and repeat observations."
    },
    additive(
        G_EMERGENCY, "SOFA", "Organ dysfunction severity in critical illness",
        listOf(
            pk("Respiratory: PaO₂/FiO₂", "≥400 mmHg" to 0, "<400" to 1, "<300" to 2, "<200 with respiratory support" to 3, "<100 with respiratory support" to 4),
            pk("Coagulation: platelets (×10³/µL)", "≥150" to 0, "<150" to 1, "<100" to 2, "<50" to 3, "<20" to 4),
            pk("Liver: bilirubin", "<1.2 mg/dL (<20 µmol/L)" to 0, "1.2–1.9 mg/dL (20–32)" to 1, "2.0–5.9 (33–101)" to 2, "6.0–11.9 (102–204)" to 3, "≥12.0 (>204)" to 4),
            pk(
                "Cardiovascular", "MAP ≥70 mmHg" to 0, "MAP <70 mmHg" to 1, "Dopamine ≤5 or dobutamine (any dose)" to 2,
                "Dopamine >5, or adrenaline / noradrenaline ≤0.1 µg/kg/min" to 3, "Dopamine >15, or adrenaline / noradrenaline >0.1 µg/kg/min" to 4
            ),
            pk("CNS: Glasgow Coma Scale", "15" to 0, "13–14" to 1, "10–12" to 2, "6–9" to 3, "<6" to 4),
            pk(
                "Renal: creatinine", "<1.2 mg/dL (<110 µmol/L)" to 0, "1.2–1.9 mg/dL (110–170)" to 1, "2.0–3.4 (171–299)" to 2,
                "3.5–4.9 (300–440) or urine <500 mL/day" to 3, "≥5.0 (>440) or urine <200 mL/day" to 4
            )
        ),
        "Use the worst value in 24 h and compare with the patient's baseline. Not a stand-alone sepsis screening tool.", 24.0
    ) { t ->
        val risk = when {
            t >= 15 -> "mortality in derivation cohorts above about 80%"
            t >= 13 -> "mortality about 50–60%"
            t >= 10 -> "mortality about 40–50%"
            t >= 7 -> "mortality about 15–20%"
            else -> "mortality below about 10%"
        }
        "An acute rise of ≥2 points from baseline indicates organ dysfunction (Sepsis-3). This total: $risk (approximate)."
    },
    ScoreDef(
        G_EMERGENCY, "Glasgow Coma Scale", "Level of consciousness",
        listOf(
            pk("Eye opening", "4 · Spontaneous" to 4, "3 · To voice" to 3, "2 · To pain" to 2, "1 · None" to 1, def = 0),
            pk("Verbal response", "5 · Oriented" to 5, "4 · Confused" to 4, "3 · Inappropriate words" to 3, "2 · Incomprehensible sounds" to 2, "1 · None" to 1, def = 0),
            pk("Motor response", "6 · Obeys commands" to 6, "5 · Localises pain" to 5, "4 · Withdraws" to 4, "3 · Abnormal flexion" to 3, "2 · Extension" to 2, "1 · None" to 1, def = 0)
        ),
        "Intubation, sedation, aphasia and language barriers affect assessment. Document E/V/M, not just the total."
    ) { v ->
        val total = v.sum()
        val text = when {
            total >= 13 -> "Mild impairment (13–15)."
            total >= 9 -> "Moderate impairment (9–12). Close neurological monitoring."
            else -> "Severe impairment (≤8). Consider airway protection and urgent senior assessment."
        }
        ScoreOutcome("GCS ${fmtScore(total)} (E${fmtScore(v[0])} V${fmtScore(v[1])} M${fmtScore(v[2])})", text)
    },

    // ── Cardiology ──
    additive(
        G_CARDIO, "HEART score", "Short-term major cardiac event risk in chest pain",
        listOf(
            pk("History", "Slightly suspicious" to 0, "Moderately suspicious" to 1, "Highly suspicious" to 2),
            pk("ECG", "Normal" to 0, "Non-specific repolarisation disturbance" to 1, "Significant ST deviation" to 2),
            pk("Age", "<45 years" to 0, "45–64 years" to 1, "≥65 years" to 2),
            pk("Risk factors", "None known" to 0, "1–2 risk factors" to 1, "≥3 risk factors or known atherosclerotic disease" to 2),
            pk("Troponin", "At or below normal limit" to 0, "1–3× normal limit" to 1, ">3× normal limit" to 2)
        ),
        "Use with the local chest-pain pathway and serial troponin. It does not replace ECG-based STEMI or occlusion recognition.", 10.0
    ) { t ->
        when {
            t >= 7 -> "High risk (7–10): major adverse cardiac event risk roughly 50–65% at 6 weeks. Early invasive strategy and admission."
            t >= 4 -> "Moderate risk (4–6): risk roughly 12–17%. Observation and further testing."
            else -> "Low risk (0–3): risk roughly 1–2%. Early discharge may be considered with a reliable pathway."
        }
    },
    additive(
        G_CARDIO, "TIMI (UA/NSTEMI)", "Short-term ischaemic risk in unstable angina / NSTEMI",
        listOf(
            ck("Age ≥65 years"), ck("≥3 coronary artery disease risk factors"), ck("Known coronary stenosis ≥50%"),
            ck("Aspirin use in the past 7 days"), ck("≥2 anginal episodes in 24 h"), ck("ST deviation ≥0.5 mm"), ck("Positive cardiac biomarker")
        ),
        "Not a substitute for immediate STEMI recognition or serial assessment.", 7.0
    ) { t ->
        val risk = when {
            t >= 6 -> "about 41%"
            t >= 5 -> "about 26%"
            t >= 4 -> "about 20%"
            t >= 3 -> "about 13%"
            t >= 2 -> "about 8%"
            else -> "about 5%"
        }
        val band = if (t >= 5) "High" else if (t >= 3) "Intermediate" else "Low"
        "$band risk. Death, MI or urgent revascularisation within 14 days: $risk (original derivation)."
    },
    additive(
        G_CARDIO, "CHA₂DS₂-VASc", "Thromboembolic risk in atrial fibrillation",
        listOf(
            ck("Heart failure / LV dysfunction"), ck("Hypertension"), ck("Age ≥75 years (2 points)", 2.0), ck("Diabetes mellitus"),
            ck("Stroke / TIA / thromboembolism (2 points)", 2.0), ck("Vascular disease (MI, PAD, aortic plaque)"),
            ck("Age 65–74 years"), ck("Female sex")
        ),
        "Tick only one age category. Thresholds differ slightly between guidelines; follow current local AF guidance and shared decision-making.", 9.0
    ) { t ->
        "Men: 0 low risk, 1 consider anticoagulation, ≥2 anticoagulation recommended. Women: sex adds 1, so 1 low, 2 consider, ≥3 recommended (ESC convention). Balance against bleeding risk (e.g. HAS-BLED)."
    },
    additive(
        G_CARDIO, "HAS-BLED", "Bleeding risk factors in anticoagulated AF",
        listOf(
            ck("Hypertension (systolic >160 mmHg)"), ck("Abnormal renal function"), ck("Abnormal liver function"), ck("Stroke history"),
            ck("Bleeding history or predisposition"), ck("Labile INR"), ck("Age >65 years"), ck("Drugs predisposing to bleeding (antiplatelets, NSAIDs)"), ck("Alcohol excess")
        ),
        "Use to find and correct modifiable risks. Do not use alone to withhold anticoagulation.", 9.0
    ) { t ->
        when {
            t >= 3 -> "High bleeding risk (≥3): review and correct modifiable factors, closer follow-up."
            t >= 2 -> "Moderate bleeding risk (2): address modifiable factors."
            else -> "Low bleeding risk (0–1)."
        }
    },
    additive(
        G_CARDIO, "RCRI", "Perioperative cardiac risk in non-cardiac surgery",
        listOf(
            ck("High-risk surgery (intraperitoneal, intrathoracic, suprainguinal vascular)"), ck("Ischaemic heart disease"), ck("Heart failure history"),
            ck("Cerebrovascular disease"), ck("Insulin treatment for diabetes"), ck("Creatinine >2 mg/dL (>177 µmol/L)")
        ),
        "Not a substitute for individualised anaesthetic and surgical risk assessment.", 6.0
    ) { t ->
        when {
            t >= 3 -> "High risk (≥3 predictors): cardiac complication risk roughly 11% or more. Specialist perioperative assessment."
            t >= 2 -> "Elevated risk (2 predictors): consider further assessment per perioperative guidelines."
            t >= 1 -> "Low-to-intermediate risk (1 predictor)."
            else -> "Low risk (0 predictors)."
        }
    },

    // ── Respiratory ──
    additive(
        G_RESP, "CURB-65", "Severity and prognosis in community-acquired pneumonia",
        listOf(ck("Confusion"), ck("Urea >7 mmol/L (BUN >19 mg/dL)"), ck("Respiratory rate ≥30/min"), ck("Systolic BP <90 or diastolic ≤60 mmHg"), ck("Age ≥65 years")),
        "Use with clinical judgement and the local CAP pathway; not a stand-alone admission rule.", 5.0
    ) { t ->
        when {
            t >= 3 -> "High risk (3–5): severe pneumonia, urgent hospital assessment. Consider ICU for 4–5."
            t >= 2 -> "Moderate risk (2): consider hospital-supervised treatment."
            else -> "Low risk (0–1): home treatment may be appropriate if no other concern."
        }
    },
    ScoreDef(
        G_RESP, "Wells – pulmonary embolism", "Pretest probability of PE",
        listOf(
            ck("Clinical signs of DVT (leg swelling, pain on palpation)", 3.0), ck("PE is the most likely diagnosis or equally likely", 3.0),
            ck("Heart rate >100/min", 1.5), ck("Immobilisation ≥3 days or surgery in the previous 4 weeks", 1.5),
            ck("Previous PE or DVT", 1.5), ck("Haemoptysis", 1.0), ck("Active malignancy (treatment within 6 months or palliative)", 1.0)
        ),
        "Use one validated version and follow its D-dimer / imaging pathway. Haemodynamic instability and pregnancy need dedicated pathways."
    ) { v ->
        val t = v.sum()
        val three = if (t > 6) "High" else if (t >= 2) "Moderate" else "Low"
        val two = if (t > 4) "PE likely: proceed to imaging" else "PE unlikely: D-dimer can be used to exclude"
        ScoreOutcome("Score ${fmtScore(t)} / 12.5", "Three-tier: $three probability (<2 low, 2–6 moderate, >6 high).\nTwo-tier: $two (≤4 unlikely, >4 likely).")
    },

    // ── Gastroenterology & liver ──
    additive(
        G_GI, "BISAP", "Early severity risk in acute pancreatitis",
        listOf(ck("BUN >25 mg/dL (8.9 mmol/L)"), ck("Impaired mental status"), ck("SIRS present"), ck("Age >60 years"), ck("Pleural effusion")),
        "Not a replacement for the revised Atlanta classification or repeated assessment.", 5.0
    ) { t ->
        val mort = when {
            t >= 5 -> "about 22%"
            t >= 4 -> "about 13%"
            t >= 3 -> "about 5%"
            else -> "below about 2%"
        }
        if (t >= 3) "Higher risk (≥3): in-hospital mortality $mort. Consider higher level of care."
        else "Lower risk (0–2): in-hospital mortality $mort."
    },
    additive(
        G_GI, "Glasgow-Blatchford", "Pre-endoscopy risk in upper GI bleeding",
        listOf(
            pk("Urea / BUN", "<6.5 mmol/L (<18.2 mg/dL)" to 0, "6.5–7.9 (18.2–22.3)" to 2, "8.0–9.9 (22.4–27.9)" to 3, "10.0–24.9 (28–69.9)" to 4, "≥25 (≥70)" to 6),
            pk("Haemoglobin – men", "Not a man, or ≥13.0 g/dL" to 0, "12.0–12.9 g/dL" to 1, "10.0–11.9 g/dL" to 3, "<10.0 g/dL" to 6),
            pk("Haemoglobin – women", "Not a woman, or ≥12.0 g/dL" to 0, "10.0–11.9 g/dL" to 1, "<10.0 g/dL" to 6),
            pk("Systolic BP", "≥110 mmHg" to 0, "100–109" to 1, "90–99" to 2, "<90" to 3),
            ck("Pulse ≥100/min"), ck("Melaena", 1.0), ck("Syncope", 2.0), ck("Hepatic disease", 2.0), ck("Cardiac failure", 2.0)
        ),
        "Thresholds and units matter. Use the validated table; clinical judgement overrides the score.", 23.0
    ) { t ->
        when {
            t == 0.0 -> "Score 0: very low risk. Outpatient management can be considered in suitable patients."
            t <= 1 -> "Score 1: low risk. Outpatient management may be considered per local guidance."
            t >= 7 -> "Higher risk (≥7): greater likelihood of needing transfusion or endoscopic intervention. Admit."
            else -> "Not low risk (≥2): admission and endoscopy per local pathway."
        }
    },
    ScoreDef(
        G_GI, "Child-Pugh", "Severity classification of cirrhosis",
        listOf(
            pk("Bilirubin", "<2 mg/dL (<34 µmol/L)" to 1, "2–3 mg/dL (34–50)" to 2, ">3 mg/dL (>50)" to 3, def = 0),
            pk("Albumin", ">3.5 g/dL (>35 g/L)" to 1, "2.8–3.5 g/dL (28–35)" to 2, "<2.8 g/dL (<28)" to 3, def = 0),
            pk("INR", "<1.7" to 1, "1.7–2.3" to 2, ">2.3" to 3, def = 0),
            pk("Ascites", "None" to 1, "Mild or controlled with diuretics" to 2, "Moderate to severe, refractory" to 3, def = 0),
            pk("Encephalopathy", "None" to 1, "Grade 1–2, or controlled with medication" to 2, "Grade 3–4, refractory" to 3, def = 0)
        ),
        "Ascites and encephalopathy grading vary between observers. Not a substitute for specialist assessment."
    ) { v ->
        val t = v.sum()
        val cls = if (t >= 10) "C" else if (t >= 7) "B" else "A"
        val text = when (cls) {
            "A" -> "Class A (5–6): well-compensated disease. One-year survival roughly 100%."
            "B" -> "Class B (7–9): significant functional compromise. One-year survival roughly 80%."
            else -> "Class C (10–15): decompensated disease. One-year survival roughly 45%."
        }
        ScoreOutcome("Child-Pugh class $cls (${fmtScore(t)} points)", text)
    },
    ScoreDef(
        G_GI, "MELD-Na", "Severity and prognosis in chronic liver disease",
        listOf(Num("Bilirubin (mg/dL)"), Num("INR"), Num("Creatinine (mg/dL)"), Num("Sodium (mmol/L)")),
        "Set creatinine to 4.0 if dialysed twice or more in the past week. Use an approved calculator for transplant decisions."
    ) { v ->
        val bili = max(v[0], 1.0)
        val inr = max(v[1], 1.0)
        val cr = v[2].coerceIn(1.0, 4.0)
        val na = v[3].coerceIn(125.0, 137.0)
        val meld = (3.78 * ln(bili) + 11.2 * ln(inr) + 9.57 * ln(cr) + 6.43).roundToInt().coerceIn(6, 40)
        val meldNa = if (meld > 11) (meld + 1.32 * (137 - na) - 0.033 * meld * (137 - na)).roundToInt().coerceIn(6, 40) else meld
        val mort = when {
            meld >= 40 -> "about 71%"
            meld >= 30 -> "about 53%"
            meld >= 20 -> "about 20%"
            meld >= 10 -> "about 6%"
            else -> "about 2%"
        }
        ScoreOutcome("MELD-Na $meldNa (MELD $meld)", "Approximate 3-month mortality by MELD: $mort. Higher scores indicate greater short-term mortality and priority on transplant lists.")
    },

    // ── Neurology ──
    ScoreDef(
        G_NEURO, "NIH Stroke Scale", "Quantify neurological deficit in acute stroke",
        listOf(
            pk("1a Level of consciousness", "0 Alert" to 0, "1 Arousable to minor stimulation" to 1, "2 Needs repeated stimulation" to 2, "3 Unresponsive or reflex only" to 3),
            pk("1b Questions (month, age)", "0 Both correct" to 0, "1 One correct" to 1, "2 Neither correct" to 2),
            pk("1c Commands (eyes, grip)", "0 Both correct" to 0, "1 One correct" to 1, "2 Neither correct" to 2),
            pk("2 Best gaze", "0 Normal" to 0, "1 Partial gaze palsy" to 1, "2 Forced deviation / total gaze paresis" to 2),
            pk("3 Visual fields", "0 No loss" to 0, "1 Partial hemianopia" to 1, "2 Complete hemianopia" to 2, "3 Bilateral hemianopia / blind" to 3),
            pk("4 Facial palsy", "0 Normal" to 0, "1 Minor" to 1, "2 Partial" to 2, "3 Complete" to 3),
            pk("5a Left arm motor", "0 No drift" to 0, "1 Drift" to 1, "2 Some effort against gravity" to 2, "3 No effort against gravity" to 3, "4 No movement" to 4),
            pk("5b Right arm motor", "0 No drift" to 0, "1 Drift" to 1, "2 Some effort against gravity" to 2, "3 No effort against gravity" to 3, "4 No movement" to 4),
            pk("6a Left leg motor", "0 No drift" to 0, "1 Drift" to 1, "2 Some effort against gravity" to 2, "3 No effort against gravity" to 3, "4 No movement" to 4),
            pk("6b Right leg motor", "0 No drift" to 0, "1 Drift" to 1, "2 Some effort against gravity" to 2, "3 No effort against gravity" to 3, "4 No movement" to 4),
            pk("7 Limb ataxia", "0 Absent" to 0, "1 One limb" to 1, "2 Two limbs" to 2),
            pk("8 Sensory", "0 Normal" to 0, "1 Mild to moderate loss" to 1, "2 Severe or total loss" to 2),
            pk("9 Best language", "0 No aphasia" to 0, "1 Mild to moderate aphasia" to 1, "2 Severe aphasia" to 2, "3 Mute / global aphasia" to 3),
            pk("10 Dysarthria", "0 Normal" to 0, "1 Mild to moderate" to 1, "2 Severe / mute" to 2),
            pk("11 Extinction / inattention", "0 None" to 0, "1 One modality" to 1, "2 Profound / more than one modality" to 2)
        ),
        "Requires trained assessment using the official worksheet. A low score does not exclude a disabling stroke (e.g. posterior circulation)."
    ) { v ->
        val t = v.sum()
        val text = when {
            t >= 21 -> "Severe stroke (21–42)."
            t >= 16 -> "Moderate to severe stroke (16–20)."
            t >= 5 -> "Moderate stroke (5–15)."
            t >= 1 -> "Minor stroke (1–4)."
            else -> "No stroke symptoms measured (0)."
        }
        ScoreOutcome("NIHSS ${fmtScore(t)} / 42", text)
    },
    additive(
        G_NEURO, "ABCD2", "Early stroke risk after suspected TIA",
        listOf(
            ck("Age ≥60 years"), ck("Blood pressure ≥140/90 mmHg at first assessment"),
            pk("Clinical features", "Neither of these" to 0, "Speech disturbance without weakness" to 1, "Unilateral weakness" to 2),
            pk("Symptom duration", "<10 minutes" to 0, "10–59 minutes" to 1, "≥60 minutes" to 2),
            ck("Diabetes")
        ),
        "Every suspected TIA needs urgent specialist assessment; a low score does not make this unnecessary.", 7.0
    ) { t ->
        when {
            t >= 6 -> "High risk (6–7): 2-day stroke risk roughly 8%."
            t >= 4 -> "Moderate risk (4–5): 2-day stroke risk roughly 4%."
            else -> "Lower risk (0–3): 2-day stroke risk roughly 1%."
        }
    },

    // ── Nephrology ──
    ScoreDef(
        G_RENAL, "KDIGO AKI staging", "Stage acute kidney injury",
        listOf(
            pk(
                "Creatinine criterion", "Not met" to 0, "≥0.3 mg/dL rise within 48 h, or 1.5–1.9× baseline" to 1,
                "2.0–2.9× baseline" to 2, "≥3.0× baseline, or ≥4.0 mg/dL, or dialysis started" to 3
            ),
            pk(
                "Urine output criterion", "Not met" to 0, "<0.5 mL/kg/h for 6–12 h" to 1,
                "<0.5 mL/kg/h for ≥12 h" to 2, "<0.3 mL/kg/h for ≥24 h, or anuria ≥12 h" to 3
            )
        ),
        "Needs a baseline creatinine, the time trend and accurate urine-output measurement."
    ) { v ->
        val stage = max(v[0], v[1]).toInt()
        val text = when (stage) {
            0 -> "Neither criterion met. AKI is not diagnosed by these criteria; keep monitoring if at risk."
            1 -> "Stage 1: look for and treat the cause, optimise volume status, review nephrotoxic drugs and doses."
            2 -> "Stage 2: as stage 1 with close monitoring; consider nephrology input."
            else -> "Stage 3: urgent senior and nephrology review; assess for indications for renal replacement therapy."
        }
        ScoreOutcome(if (stage == 0) "No AKI by these criteria" else "KDIGO AKI stage $stage", text)
    },
    ScoreDef(
        G_RENAL, "CKD-EPI eGFR (2021)", "Estimate kidney function",
        listOf(Num("Serum creatinine (mg/dL)"), Num("Age (years)"), pk("Sex", "Male" to 0, "Female" to 1)),
        "Race-free 2021 equation. Not valid in rapidly changing creatinine or for all drug-dosing labels (some use Cockcroft-Gault)."
    ) { v ->
        val female = v[2] == 1.0
        val kappa = if (female) 0.7 else 0.9
        val alpha = if (female) -0.241 else -0.302
        val ratio = v[0] / kappa
        val egfr = 142.0 * min(ratio, 1.0).pow(alpha) * max(ratio, 1.0).pow(-1.200) * 0.9938.pow(v[1]) * (if (female) 1.012 else 1.0)
        val stage = when {
            egfr >= 90 -> "G1 (≥90): normal or high"
            egfr >= 60 -> "G2 (60–89): mildly decreased"
            egfr >= 45 -> "G3a (45–59): mild to moderately decreased"
            egfr >= 30 -> "G3b (30–44): moderately to severely decreased"
            egfr >= 15 -> "G4 (15–29): severely decreased"
            else -> "G5 (<15): kidney failure"
        }
        ScoreOutcome("eGFR ${egfr.roundToInt()} mL/min/1.73 m²", "$stage. CKD staging also needs albuminuria and persistence beyond 3 months.")
    },

    // ── Surgery ──
    additive(
        G_SURG, "Alvarado score", "Support assessment of suspected appendicitis",
        listOf(
            ck("Migration of pain to the right iliac fossa"), ck("Anorexia"), ck("Nausea or vomiting"), ck("Right iliac fossa tenderness (2 points)", 2.0),
            ck("Rebound tenderness"), ck("Temperature ≥37.3 °C"), ck("Leukocytosis >10,000/µL (2 points)", 2.0), ck("Neutrophilia >75%")
        ),
        "An adjunct to examination, labs and imaging. Performance varies; do not use alone to exclude appendicitis.", 10.0
    ) { t ->
        when {
            t >= 9 -> "Very probable appendicitis (9–10): surgical assessment."
            t >= 7 -> "Probable appendicitis (7–8): surgical assessment."
            t >= 5 -> "Possible appendicitis (5–6): observation and/or imaging."
            else -> "Appendicitis unlikely (0–4), but clinical review and safety-netting still apply."
        }
    },

    // ── Obstetrics ──
    ScoreDef(
        G_OB, "Bishop score", "Cervical favourability before induction",
        listOf(
            pk("Dilatation", "Closed" to 0, "1–2 cm" to 1, "3–4 cm" to 2, "≥5 cm" to 3),
            pk("Effacement", "0–30%" to 0, "40–50%" to 1, "60–70%" to 2, "≥80%" to 3),
            pk("Station", "−3" to 0, "−2" to 1, "−1 or 0" to 2, "+1 or +2" to 3),
            pk("Consistency", "Firm" to 0, "Medium" to 1, "Soft" to 2),
            pk("Position", "Posterior" to 0, "Mid" to 1, "Anterior" to 2)
        ),
        "Thresholds and induction pathways vary by guideline and setting."
    ) { v ->
        val t = v.sum()
        val text = when {
            t >= 8 -> "Favourable cervix (≥8): likelihood of vaginal delivery after induction is similar to spontaneous labour."
            t >= 6 -> "Intermediate (6–7): individualise the induction method."
            else -> "Unfavourable cervix (≤5): cervical ripening is usually considered before oxytocin."
        }
        ScoreOutcome("Bishop score ${fmtScore(t)} / 13", text)
    },
    ScoreDef(
        G_OB, "Pre-eclampsia severe features", "Identify maternal severe features",
        listOf(
            ck("Systolic BP ≥160 or diastolic ≥110 mmHg (twice, 4 h apart)"), ck("Platelets <100,000/µL"),
            ck("Liver enzymes ≥2× upper limit, or severe persistent RUQ / epigastric pain"), ck("Creatinine >1.1 mg/dL or doubled"),
            ck("Pulmonary oedema"), ck("New-onset headache unresponsive to medication"), ck("Visual disturbance")
        ),
        "A clinical assessment rather than a single numerical score. Follow the local obstetric pathway."
    ) { v ->
        val n = v.sum()
        if (n >= 1) ScoreOutcome("${fmtScore(n)} severe feature${if (n > 1) "s" else ""} present", "Severe features: urgent obstetric assessment and protocol-led management (BP control, magnesium sulfate consideration, delivery planning).")
        else ScoreOutcome("No severe feature selected", "Hypertension without severe features still needs monitoring and review per the local pathway.")
    },

    // ── Paediatrics ──
    additive(
        G_PAED, "Apgar score", "Newborn condition at 1 and 5 minutes",
        listOf(
            pk("Appearance (colour)", "Pink all over" to 2, "Body pink, extremities blue" to 1, "Blue or pale" to 0, def = 0),
            pk("Pulse", ">100/min" to 2, "<100/min" to 1, "Absent" to 0, def = 0),
            pk("Grimace (reflex irritability)", "Cry, cough or sneeze" to 2, "Grimace" to 1, "No response" to 0, def = 0),
            pk("Activity (muscle tone)", "Active motion" to 2, "Some flexion" to 1, "Limp" to 0, def = 0),
            pk("Respiration", "Strong cry" to 2, "Weak or irregular" to 1, "Absent" to 0, def = 0)
        ),
        "Do not delay resuscitation to score. Record at 1 and 5 minutes and repeat every 5 minutes if <7.", 10.0
    ) { t ->
        when {
            t >= 7 -> "Reassuring (7–10)."
            t >= 4 -> "Moderately abnormal (4–6): stimulation, airway support and reassessment per newborn life support."
            else -> "Low (0–3): immediate resuscitation per newborn life support."
        }
    },

    // ── Infectious disease ──
    additive(
        G_ID, "Centor / McIsaac", "Likelihood of group A streptococcal pharyngitis",
        listOf(
            ck("Tonsillar swelling or exudate"), ck("Tender or swollen anterior cervical nodes"), ck("Temperature >38 °C (history or measured)"), ck("Absence of cough"),
            pk("Age (McIsaac modification)", "15–44 years" to 0, "3–14 years" to 1, "≥45 years" to -1)
        ),
        "Not for children under 3, or for complicated or severe illness. Follow the local testing and antibiotic policy.", 5.0
    ) { t ->
        when {
            t >= 4 -> "High probability (≥4, roughly 50%): rapid test or culture; treat per local policy."
            t >= 2 -> "Intermediate (2–3, roughly 11–35%): rapid antigen test or culture to guide treatment."
            else -> "Low probability (≤1, roughly 1–10%): testing and antibiotics are generally not needed."
        }
    },

    // ── Trauma ──
    ScoreDef(
        G_TRAUMA, "Revised Trauma Score", "Physiological severity in trauma",
        listOf(
            pk("Glasgow Coma Scale", "13–15" to 4, "9–12" to 3, "6–8" to 2, "4–5" to 1, "3" to 0, def = 0),
            pk("Systolic BP", ">89 mmHg" to 4, "76–89" to 3, "50–75" to 2, "1–49" to 1, "0" to 0, def = 0),
            pk("Respiratory rate", "10–29/min" to 4, ">29" to 3, "6–9" to 2, "1–5" to 1, "0" to 0, def = 0)
        ),
        "Do not delay trauma activation or interventions to calculate a score."
    ) { v ->
        val triage = v.sum()
        val weighted = 0.9368 * v[0] + 0.7326 * v[1] + 0.2908 * v[2]
        val text = if (triage < 11) "Triage RTS <11: meets the physiological criterion for trauma-centre care." else "Triage RTS 11–12: lower physiological severity; anatomy and mechanism still matter."
        ScoreOutcome("Triage RTS ${fmtScore(triage)} / 12", "$text\nWeighted RTS ${String.format(Locale.US, "%.2f", weighted)} / 7.84 (higher means better survival odds).")
    }
)

/** All scores: the original set plus the library extensions. */
internal val clinicalScoreDefs: List<ScoreDef> by lazy {
    baseScoreDefs + scoresEmergencyCardio + scoresRespGi + scoresNeuroRenal + scoresSurgeryOb + scoresPaedIdTrauma + scoresExtraD
}

/** Draws one collapsible score card; inputs are built on first open so long lists stay fast. */
internal fun MainActivity.addScoreCard(parent: LinearLayout, def: ScoreDef) = addToolCard(
    parent, def.name, def.purpose,
    inputs = { body, readers, resetters ->
        def.inputs.forEach { input ->
            when (input) {
                    is Chk -> {
                        val box = CheckBox(this).apply {
                            text = input.label
                            textSize = ts(TypeScale.SP_BODY_MD)
                            setTextColor(fg())
                            minHeight = dp(44)
                            setPadding(dp(4), dp(6), dp(4), dp(6))
                            buttonTintList = android.content.res.ColorStateList.valueOf(primary())
                        }
                        body.addView(box)
                        readers.add { if (box.isChecked) input.pts else 0.0 }
                        resetters.add { box.isChecked = false }
                    }
                    is Pick -> {
                        body.addView(sectionLabel(input.title))
                        val defIdx = input.defaultIndex ?: input.options.indexOfFirst { it.second == 0.0 }.let { if (it < 0) 0 else it }
                        val spin: Spinner = spinnerOf(input.options.map { it.first }, defIdx)
                        body.addView(spin, LinearLayout.LayoutParams(-1, dp(50)))
                        readers.add { input.options[spin.selectedItemPosition].second }
                        resetters.add { spin.setSelection(defIdx) }
                    }
                    is Num -> {
                        val field: EditText = numField(input.label)
                        body.addView(field, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(8) })
                        readers.add { field.text.toString().toDoubleOrNull() ?: Double.NaN }
                        resetters.add { field.setText("") }
                    }
            }
        }
        addRelatedTopics(body, def.name, def.group, TopicToolKind.SCORE)
    },
    calculate = { values, panel ->
        val formula = def.formulaText()
        val missing = def.inputs.indices.any { def.inputs[it] is Num && values[it].isNaN() }
        if (missing) {
            panel.show("Enter every value", "All number fields above are needed for this calculation.", "", formula)
        } else {
            val outcome = def.compute(values)
            panel.show(outcome.headline, outcome.interpretation, def.caution, formula)
        }
    }
)

/** Fills the Scores tab: search box, specialty chips, then the score cards and local-chart references. */
internal fun MainActivity.fillScores(body: LinearLayout, group: String?, query: String, reopen: (String?, String) -> Unit) = fillToolList(
    body, "score",
    "${ClinicalScores.definitions.size} scores. Tap one, enter the criteria and press Calculate: the score, interpretation and formula appear in a box below.",
    ClinicalScores,
    group, query, reopen, { cards, def -> addScoreCard(cards, def) },
    footer = { cards, _ -> addLocalChartReferences(cards) }
)

/** Reference cards for scores that are only used through local charts (shown under the full list). */
private fun MainActivity.addLocalChartReferences(cards: LinearLayout) {
    cards.addView(groupLabel("Local chart reference"))
    localChartReferences.forEach { item ->
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(cardBg(), lineColor(), 16)
            elevation = dp(1).toFloat()
            setPadding(dp(15), dp(13), dp(15), dp(14))
        }
        card.addView(TextView(this).apply { text = item.name; textSize = ts(TypeScale.SP_UI); setTypeface(typeface, Typeface.BOLD); setTextColor(fg()) })
        card.addView(TextView(this).apply {
            text = "${item.purpose}\n${item.interpretation}\n${item.caution}"
            textSize = ts(TypeScale.SP_BODY_SM)
            setTextColor(fg())
            setLineSpacing(0f, 1.28f)
            setPadding(0, dp(7), 0, 0)
        })
        cards.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
    }
}
