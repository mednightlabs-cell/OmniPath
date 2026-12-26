package com.omnipath.app.clinical_tools

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sqrt

// Base calculator library (v26-v27 definitions), split out of ClinicalCalculators.kt in the
// v61 Phase 1 remainder (pure move, names and content unchanged).

internal val baseCalcDefs: List<CalcDef> = listOf(
    // ───────── Body & nutrition ─────────
    CalcDef(
        "Body & nutrition", "Body mass index (BMI)", "Weight status",
        listOf(CIn("Weight", U_KG), CIn("Height", U_CM)),
        "BMI = weight (kg) ÷ height (m)²"
    ) { v ->
        val bmi = v[0] / (v[1] / 100).pow(2)
        val cat = when {
            bmi < 16 -> "Severe thinness"
            bmi < 18.5 -> "Underweight"
            bmi < 25 -> "Normal weight"
            bmi < 30 -> "Overweight"
            bmi < 35 -> "Obesity class I"
            bmi < 40 -> "Obesity class II"
            else -> "Obesity class III"
        }
        CalcResult("BMI ${r(bmi)} kg/m²", "$cat (WHO: <18.5 under, 18.5–24.9 normal, 25–29.9 over, ≥30 obese). Asian-Pacific cut-offs are lower (overweight ≥23, obese ≥27.5). BMI does not show fat distribution.")
    },
    CalcDef(
        "Body & nutrition", "Body surface area (BSA)", "Dosing and cardiac index normalisation",
        listOf(CIn("Weight", U_KG), CIn("Height", U_CM)),
        "Mosteller: √(height cm × weight kg ÷ 3600). DuBois: 0.007184 × W^0.425 × H^0.725. Haycock: 0.024265 × W^0.5378 × H^0.3964."
    ) { v ->
        val w = v[0]
        val h = v[1]
        val most = sqrt(h * w / 3600.0)
        val dubois = 0.007184 * w.pow(0.425) * h.pow(0.725)
        val hay = 0.024265 * w.pow(0.5378) * h.pow(0.3964)
        CalcResult("BSA ${r(most, 2)} m² (Mosteller)", "DuBois ${r(dubois, 2)} m²; Haycock ${r(hay, 2)} m². Typical adult 1.6–1.9 m². Used for chemotherapy dosing, cardiac index and burn calculations.")
    },
    CalcDef(
        "Body & nutrition", "Ideal and adjusted body weight", "Dosing weight (Devine)",
        listOf(CSel("Sex", listOf("Male" to 50.0, "Female" to 45.5)), CIn("Height", U_CM), CIn("Actual weight (optional)", U_KG, optional = true)),
        "IBW = 50 kg (male) or 45.5 kg (female) + 2.3 kg per inch over 5 feet. Adjusted weight = IBW + 0.4 × (actual − IBW)."
    ) { v ->
        val inches = v[1] / 2.54
        val ibw = v[0] + 2.3 * maxOf(0.0, inches - 60)
        if (v[2].isNaN()) CalcResult("IBW ${r(ibw)} kg", "Enter the actual weight to also get adjusted body weight and percent of ideal.")
        else {
            val adj = ibw + 0.4 * (v[2] - ibw)
            val pct = v[2] / ibw * 100
            CalcResult("IBW ${r(ibw)} kg", "Adjusted body weight ${r(adj)} kg; actual is ${r(pct, 0)}% of ideal. Use adjusted weight for many drugs when actual weight is >120–130% of IBW.")
        }
    },

    // ───────── Renal & fluids ─────────
    CalcDef(
        "Renal & fluids", "Cockcroft-Gault creatinine clearance", "Estimate CrCl for drug dosing",
        listOf(CIn("Age", U_YEARS), CIn("Weight", U_KG), CSel("Sex", listOf("Male" to 1.0, "Female" to 0.85)), CIn("Serum creatinine", U_CREAT)),
        "CrCl (mL/min) = (140 − age) × weight (kg) ÷ (72 × creatinine mg/dL), × 0.85 if female."
    ) { v ->
        val crcl = (140 - v[0]) * v[1] / (72 * v[3]) * v[2]
        val text = when {
            crcl >= 90 -> "Normal or high (≥90 mL/min)."
            crcl >= 60 -> "Mildly reduced (60–89)."
            crcl >= 30 -> "Moderately reduced (30–59): adjust renally cleared drugs."
            crcl >= 15 -> "Severely reduced (15–29): adjust or avoid many drugs."
            else -> "Kidney failure range (<15)."
        }
        CalcResult("CrCl ${r(crcl, 0)} mL/min (${r(crcl / 60, 2)} mL/s)", "$text Use ideal or adjusted weight in obesity; not valid when creatinine is unstable.")
    },
    CalcDef(
        "Renal & fluids", "Creatinine clearance (timed urine)", "Measured clearance from a urine collection",
        listOf(CIn("Urine creatinine", U_CREAT), CIn("Urine volume collected", U_VOL), CIn("Serum creatinine", U_CREAT), CIn("Collection time", U_HOURS)),
        "CrCl (mL/min) = urine creatinine × urine volume (mL) ÷ (serum creatinine × collection time in minutes)."
    ) { v ->
        val crcl = v[0] * v[1] / (v[2] * v[3] * 60)
        CalcResult("CrCl ${r(crcl, 0)} mL/min", "Normal adult about 90–130 mL/min (lower with age). Overestimates GFR by about 10–20% because creatinine is also secreted; check the collection was complete (about 15–25 mg/kg/day creatinine excretion).")
    },
    CalcDef(
        "Renal & fluids", "Fractional excretion of sodium (FENa)", "Pre-renal versus intrinsic AKI",
        listOf(CIn("Urine sodium", U_MMOL), CIn("Plasma sodium", U_MMOL), CIn("Urine creatinine", U_CREAT), CIn("Plasma creatinine", U_CREAT)),
        "FENa (%) = (urine Na × plasma creatinine) ÷ (plasma Na × urine creatinine) × 100"
    ) { v ->
        val fe = v[0] * v[3] / (v[1] * v[2]) * 100
        val text = when {
            fe < 1 -> "<1%: suggests pre-renal azotaemia (also contrast, rhabdomyolysis, early obstruction)."
            fe <= 2 -> "1–2%: indeterminate."
            else -> ">2%: suggests intrinsic renal injury (acute tubular necrosis)."
        }
        CalcResult("FENa ${r(fe, 2)}%", "$text Unreliable on diuretics (use FEUrea) or in chronic kidney disease.")
    },
    CalcDef(
        "Renal & fluids", "Fractional excretion of urea (FEUrea)", "Pre-renal versus intrinsic AKI on diuretics",
        listOf(CIn("Urine urea", U_UREA), CIn("Plasma urea", U_UREA), CIn("Urine creatinine", U_CREAT), CIn("Plasma creatinine", U_CREAT)),
        "FEUrea (%) = (urine urea × plasma creatinine) ÷ (plasma urea × urine creatinine) × 100"
    ) { v ->
        val fe = v[0] * v[3] / (v[1] * v[2]) * 100
        val text = if (fe < 35) "<35%: suggests pre-renal cause." else if (fe > 50) ">50%: suggests intrinsic renal injury." else "35–50%: indeterminate."
        CalcResult("FEUrea ${r(fe, 1)}%", text)
    },
    CalcDef(
        "Renal & fluids", "Holliday-Segar maintenance fluids", "Maintenance fluid volume by weight",
        listOf(CIn("Weight", U_KG)),
        "Hourly (4-2-1): 4 mL/kg for the first 10 kg + 2 mL/kg for the next 10 kg + 1 mL/kg above 20 kg. Daily (100-50-20): 100 mL/kg (first 10 kg) + 50 mL/kg (next 10) + 20 mL/kg above 20 kg."
    ) { v ->
        val w = v[0]
        val hourly = if (w <= 10) 4 * w else if (w <= 20) 40 + 2 * (w - 10) else 60 + (w - 20)
        val daily = if (w <= 10) 100 * w else if (w <= 20) 1000 + 50 * (w - 10) else 1500 + 20 * (w - 20)
        CalcResult("${r(hourly)} mL/h (${r(daily, 0)} mL/day)", "Maintenance only: adjust for losses, fever, renal or cardiac disease and the clinical state. Adults usually cap near 100 mL/h. Use isotonic fluid with dextrose per paediatric guidance.")
    },
    CalcDef(
        "Renal & fluids", "Parkland burn formula", "Fluid resuscitation in burns",
        listOf(CIn("Weight", U_KG), CIn("Total body surface area burned (2nd–3rd degree)", U_ONLY_PCT)),
        "Total fluid in 24 h = 4 mL × weight (kg) × %TBSA. Half in the first 8 h from the time of injury, half in the next 16 h."
    ) { v ->
        val total = 4 * v[0] * v[1]
        CalcResult("${r(total, 0)} mL in 24 h", "First 8 h: ${r(total / 2, 0)} mL (${r(total / 16, 0)} mL/h). Next 16 h: ${r(total / 2, 0)} mL (${r(total / 32, 0)} mL/h). Use lactated Ringer's, titrate to urine output about 0.5 mL/kg/h (adults). Applies to burns >20% TBSA; add maintenance fluid in children.")
    },

    // ───────── Acid-base & electrolytes ─────────
    CalcDef(
        "Acid-base & electrolytes", "Anion gap (with albumin correction)", "Metabolic acidosis classification",
        listOf(CIn("Sodium", U_MMOL), CIn("Chloride", U_MMOL), CIn("Bicarbonate", U_MMOL), CIn("Albumin (optional)", U_ALB, optional = true)),
        "Anion gap = Na − (Cl + HCO₃). Albumin-corrected AG = AG + 2.5 × (4.0 − albumin g/dL)."
    ) { v ->
        val ag = v[0] - v[1] - v[2]
        val text = if (ag > 12) "High anion-gap metabolic acidosis (>12): consider lactate, ketones, uraemia, toxic alcohols, salicylates (MUDPILES)." else if (ag < 6) "Low gap (<6): consider hypoalbuminaemia, paraproteins or lab error." else "Normal range (about 8–12). A normal gap does not exclude acidosis (non-gap)."
        if (v[3].isNaN()) CalcResult("Anion gap ${r(ag)} mmol/L", text)
        else {
            val corr = ag + 2.5 * (4.0 - v[3])
            CalcResult("Anion gap ${r(ag)} mmol/L (corrected ${r(corr)})", "$text Albumin-corrected gap ${r(corr)} mmol/L: ${if (corr > 12) "elevated." else "within normal range."}")
        }
    },
    CalcDef(
        "Acid-base & electrolytes", "Winter's formula and delta ratio", "Compensation and mixed disorders in metabolic acidosis",
        listOf(CIn("Bicarbonate", U_MMOL), CIn("Measured PaCO₂ (optional)", U_PRESS, optional = true), CIn("Anion gap (optional)", U_MMOL, optional = true)),
        "Expected PaCO₂ = 1.5 × HCO₃ + 8 (±2 mmHg). Delta ratio = (anion gap − 12) ÷ (24 − HCO₃)."
    ) { v ->
        val exp = 1.5 * v[0] + 8
        val sb = StringBuilder("Expected PaCO₂ ${r(exp - 2)}–${r(exp + 2)} mmHg (${r((exp - 2) / 7.50062, 1)}–${r((exp + 2) / 7.50062, 1)} kPa).")
        if (!v[1].isNaN()) {
            sb.append(if (v[1] > exp + 2) " Measured PaCO₂ is higher: additional respiratory acidosis (inadequate compensation)." else if (v[1] < exp - 2) " Measured PaCO₂ is lower: additional respiratory alkalosis." else " Measured PaCO₂ is within the expected range: appropriate compensation.")
        }
        if (!v[2].isNaN() && v[0] < 24) {
            val d = (v[2] - 12) / (24 - v[0])
            sb.append("\nDelta ratio ${r(d, 2)}: ").append(
                when {
                    d < 0.4 -> "non-anion-gap acidosis."
                    d < 1 -> "mixed high- and normal-gap acidosis."
                    d <= 2 -> "pure high anion-gap acidosis."
                    else -> "high-gap acidosis with a concurrent metabolic alkalosis or pre-existing high bicarbonate."
                }
            )
        }
        CalcResult("Expected PaCO₂ ${r(exp)} mmHg", sb.toString())
    },
    CalcDef(
        "Acid-base & electrolytes", "Corrected calcium", "Calcium adjusted for albumin",
        listOf(CIn("Total calcium", U_CA), CIn("Albumin", U_ALB)),
        "Corrected Ca (mg/dL) = total Ca + 0.8 × (4.0 − albumin g/dL)  [mmol/L: + 0.02 × (40 − albumin g/L)]"
    ) { v ->
        val corr = v[0] + 0.8 * (4.0 - v[1])
        val text = if (corr < 8.5) "Below normal (hypocalcaemia)." else if (corr > 10.5) "Above normal (hypercalcaemia)." else "Within the usual range (8.5–10.5 mg/dL; 2.12–2.62 mmol/L)."
        CalcResult("Corrected Ca ${r(corr, 2)} mg/dL (${r(corr / 4.008, 2)} mmol/L)", "$text Unreliable in critical illness, acid-base disorders and extremes of albumin; measure ionised calcium.")
    },
    CalcDef(
        "Acid-base & electrolytes", "Corrected sodium (hyperglycaemia)", "Sodium adjusted for glucose",
        listOf(CIn("Measured sodium", U_MMOL), CIn("Glucose", U_GLU), CSel("Correction factor", listOf("1.6 mmol/L per 100 mg/dL (Katz)" to 1.6, "2.4 mmol/L per 100 mg/dL (Hillier)" to 2.4))),
        "Corrected Na = measured Na + factor × (glucose mg/dL − 100) ÷ 100"
    ) { v ->
        val corr = v[0] + v[2] * (v[1] - 100) / 100
        val text = if (corr < 135) "Hyponatraemia persists after correction." else if (corr > 145) "Hypernatraemia after correction: significant free water deficit." else "Normal after correction."
        CalcResult("Corrected Na ${r(corr)} mmol/L", "$text Hyperglycaemia draws water out of cells and dilutes sodium; the 2.4 factor is better at glucose >400 mg/dL.")
    },
    CalcDef(
        "Acid-base & electrolytes", "Serum osmolality and osmolar gap", "Toxic alcohols and unmeasured osmoles",
        listOf(CIn("Sodium", U_MMOL), CIn("Glucose", U_GLU), CIn("BUN / urea", U_BUN), CIn("Ethanol (optional)", U_ETOH, optional = true), CIn("Measured osmolality (optional)", U_ONLY_MOSM, optional = true)),
        "Calculated osmolality = 2 × Na + glucose ÷ 18 + BUN ÷ 2.8 (+ ethanol ÷ 3.7). Osmolar gap = measured − calculated (mg/dL units)."
    ) { v ->
        val etoh = if (v[3].isNaN()) 0.0 else v[3]
        val calc = 2 * v[0] + v[1] / 18 + v[2] / 2.8 + etoh / 3.7
        if (v[4].isNaN()) CalcResult("Calculated ${r(calc, 0)} mOsm/kg", "Normal serum osmolality is about 275–295 mOsm/kg. Enter a measured value to get the osmolar gap.")
        else {
            val gap = v[4] - calc
            val text = if (gap > 10) "Elevated gap (>10): consider methanol, ethylene glycol, isopropanol, ketoacidosis, lactic acidosis, mannitol." else "Normal gap (≤10)."
            CalcResult("Osmolar gap ${r(gap, 0)} (calculated ${r(calc, 0)} mOsm/kg)", text)
        }
    },
    CalcDef(
        "Acid-base & electrolytes", "Free water deficit", "Hypernatraemia replacement volume",
        listOf(
            CIn("Weight", U_KG), CIn("Serum sodium", U_MMOL), CIn("Target sodium (optional, default 140)", U_MMOL, optional = true),
            CSel("Total body water fraction", listOf("Adult male 0.6" to 0.6, "Adult female 0.5" to 0.5, "Elderly male 0.5" to 0.5, "Elderly female 0.45" to 0.45, "Child 0.6" to 0.6))
        ),
        "Free water deficit (L) = TBW × (serum Na ÷ target Na − 1), TBW = weight × fraction."
    ) { v ->
        val target = if (v[2].isNaN()) 140.0 else v[2]
        val deficit = v[0] * v[3] * (v[1] / target - 1)
        if (deficit <= 0) CalcResult("No free water deficit", "Serum sodium is at or below the target (${r(target, 0)} mmol/L).")
        else CalcResult("Deficit ${r(deficit, 1)} L", "Replace over 48–72 h with enteral water or hypotonic fluid, plus ongoing losses. Lower sodium by no more than 10–12 mmol/L per 24 h (about 0.5 mmol/L/h) in chronic hypernatraemia; check sodium every 4–6 h.")
    },
    CalcDef(
        "Acid-base & electrolytes", "Sodium change per litre (Adrogué-Madias)", "Predict sodium response to an infusate",
        listOf(
            CIn("Weight", U_KG), CSel("Total body water fraction", listOf("Adult male 0.6" to 0.6, "Adult female 0.5" to 0.5, "Elderly male 0.5" to 0.5, "Elderly female 0.45" to 0.45, "Child 0.6" to 0.6)),
            CIn("Serum sodium", U_MMOL),
            CSel("Infusate (Na⁺ + K⁺ per litre)", listOf("3% sodium chloride (513)" to 513.0, "0.9% sodium chloride (154)" to 154.0, "Lactated Ringer's (130)" to 130.0, "0.45% sodium chloride (77)" to 77.0, "5% dextrose in water (0)" to 0.0))
        ),
        "Change in serum Na per litre infused = (infusate Na⁺ + K⁺ − serum Na) ÷ (total body water + 1)"
    ) { v ->
        val tbw = v[0] * v[1]
        val d = (v[3] - v[2]) / (tbw + 1)
        CalcResult("${if (d >= 0) "+" else ""}${r(d, 1)} mmol/L per litre", "Correct chronic hyponatraemia by no more than 8–10 mmol/L in 24 h (osmotic demyelination risk); recheck sodium every 2–4 h. Estimate ignores ongoing losses.")
    },

    // ───────── Cardiovascular ─────────
    CalcDef(
        "Cardiovascular", "Mean arterial pressure and pulse pressure", "Perfusion pressure",
        listOf(CIn("Systolic BP", U_PRESS), CIn("Diastolic BP", U_PRESS)),
        "MAP = diastolic + (systolic − diastolic) ÷ 3. Pulse pressure = systolic − diastolic."
    ) { v ->
        val map = v[1] + (v[0] - v[1]) / 3
        val pp = v[0] - v[1]
        val text = if (map < 60) "MAP <60: organ hypoperfusion likely." else if (map < 65) "MAP 60–64: below the usual target (≥65) in shock." else if (map <= 100) "MAP within the usual range (65–100)." else "MAP >100: elevated."
        CalcResult("MAP ${r(map, 0)} mmHg (${r(map / 7.50062, 1)} kPa)", "$text Pulse pressure ${r(pp, 0)} mmHg (<25% of systolic suggests low stroke volume; >60 suggests stiff arteries or aortic regurgitation).")
    },
    CalcDef(
        "Cardiovascular", "Corrected QT interval (QTc)", "QT correction for heart rate",
        listOf(CIn("QT interval", U_MS), CIn("Heart rate", U_ONLY_BPM), CSel("Sex (upper limit)", listOf("Male: 450 ms" to 450.0, "Female: 460 ms" to 460.0))),
        "RR = 60 ÷ HR (s). Bazett = QT ÷ √RR. Fridericia = QT ÷ ∛RR. Framingham = QT + 154 × (1 − RR). Hodges = QT + 1.75 × (HR − 60)."
    ) { v ->
        val rr = 60 / v[1]
        val baz = v[0] / sqrt(rr)
        val fri = v[0] / rr.pow(1.0 / 3.0)
        val fra = v[0] + 154 * (1 - rr)
        val hod = v[0] + 1.75 * (v[1] - 60)
        val text = when {
            fri > 500 -> "QTc >500 ms: high risk of torsades de pointes; review QT-prolonging drugs, correct K⁺, Mg²⁺, Ca²⁺."
            fri > v[2] -> "Prolonged (above ${r(v[2], 0)} ms)."
            fri < 340 -> "Short QTc (<340 ms): consider short QT syndrome."
            else -> "Within the normal range."
        }
        CalcResult("QTc ${r(fri, 0)} ms (Fridericia)", "$text Bazett ${r(baz, 0)}; Framingham ${r(fra, 0)}; Hodges ${r(hod, 0)} ms. Bazett over-corrects at high heart rates; Fridericia is preferred above about 100 bpm.")
    },
    CalcDef(
        "Cardiovascular", "Shock index", "Haemodynamic instability",
        listOf(CIn("Heart rate", U_ONLY_BPM), CIn("Systolic BP", U_PRESS)),
        "Shock index = heart rate ÷ systolic blood pressure"
    ) { v ->
        val si = v[0] / v[1]
        val text = if (si >= 1.0) "≥1.0: suggests shock; higher mortality and need for transfusion in trauma." else if (si > 0.9) "0.9–1.0: abnormal; reassess closely." else if (si >= 0.5) "Normal (0.5–0.7 healthy adults; up to 0.9 acceptable)." else "<0.5: low; check for bradycardia or hypertension."
        CalcResult("Shock index ${r(si, 2)}", "$text In obstetrics >0.9 predicts need for intervention in haemorrhage.")
    },
    CalcDef(
        "Cardiovascular", "Cardiac output and index", "Haemodynamic output",
        listOf(CIn("Heart rate", U_ONLY_BPM), CIn("Stroke volume", U_VOL), CIn("Body surface area (optional)", U_ONLY_M2, optional = true)),
        "CO (L/min) = heart rate × stroke volume (mL) ÷ 1000. Cardiac index = CO ÷ BSA."
    ) { v ->
        val co = v[0] * v[1] / 1000
        if (v[2].isNaN()) CalcResult("CO ${r(co, 1)} L/min", "Normal about 4–8 L/min. Enter BSA to get the cardiac index.")
        else {
            val ci = co / v[2]
            val text = if (ci < 2.2) "CI <2.2: low output; consider cardiogenic shock if hypoperfused." else if (ci > 4.0) "CI >4.0: high output." else "CI within the usual range (2.5–4.0)."
            CalcResult("CO ${r(co, 1)} L/min; CI ${r(ci, 2)} L/min/m²", text)
        }
    },
    CalcDef(
        "Cardiovascular", "Ankle-brachial index (ABI)", "Peripheral arterial disease screening",
        listOf(CIn("Highest ankle systolic pressure", U_PRESS), CIn("Highest brachial systolic pressure", U_PRESS)),
        "ABI = higher ankle systolic pressure (dorsalis pedis or posterior tibial) ÷ higher brachial systolic pressure"
    ) { v ->
        val abi = v[0] / v[1]
        val text = when {
            abi > 1.4 -> "Non-compressible vessels (>1.4): calcification; use toe-brachial index."
            abi >= 1.0 -> "Normal (1.0–1.4)."
            abi >= 0.91 -> "Borderline (0.91–0.99)."
            abi >= 0.41 -> "Mild to moderate peripheral artery disease (0.41–0.90)."
            else -> "Severe PAD (≤0.40): critical limb ischaemia risk; urgent vascular review."
        }
        CalcResult("ABI ${r(abi, 2)}", text)
    },

    // ───────── Respiratory & oxygen ─────────
    CalcDef(
        "Respiratory & oxygen", "Alveolar-arterial (A–a) gradient", "Cause of hypoxaemia",
        listOf(CIn("FiO₂", U_PCT), CIn("PaO₂", U_PRESS), CIn("PaCO₂", U_PRESS), CIn("Barometric pressure (optional, default 760 mmHg)", U_PRESS, optional = true), CIn("Age (optional)", U_YEARS, optional = true)),
        "PAO₂ = FiO₂ × (Patm − 47) − PaCO₂ ÷ 0.8. A–a gradient = PAO₂ − PaO₂. Expected gradient ≈ age ÷ 4 + 4."
    ) { v ->
        val patm = if (v[3].isNaN()) 760.0 else v[3]
        val pao2 = v[0] / 100 * (patm - 47) - v[2] / 0.8
        val aa = pao2 - v[1]
        val sb = StringBuilder("PAO₂ ${r(pao2, 0)} mmHg. ")
        if (!v[4].isNaN()) {
            val exp = v[4] / 4 + 4
            sb.append(if (aa > exp) "Elevated for age (expected ≤${r(exp, 0)}): V/Q mismatch, shunt or diffusion limitation (PE, pneumonia, ARDS, oedema)." else "Normal for age (expected ≤${r(exp, 0)}).")
        } else sb.append("Normal is about 5–15 mmHg in young adults and rises with age (age ÷ 4 + 4).")
        sb.append(" A normal gradient with hypoxaemia suggests hypoventilation or low inspired oxygen.")
        CalcResult("A–a gradient ${r(aa, 0)} mmHg", sb.toString())
    },
    CalcDef(
        "Respiratory & oxygen", "PaO₂/FiO₂ ratio", "Oxygenation impairment (Berlin ARDS)",
        listOf(CIn("PaO₂", U_PRESS), CIn("FiO₂", U_PCT)),
        "P/F ratio = PaO₂ (mmHg) ÷ FiO₂ (as a fraction)"
    ) { v ->
        val pf = v[0] / (v[1] / 100)
        val text = when {
            pf <= 100 -> "≤100: severe ARDS range (with bilateral opacities, PEEP ≥5)."
            pf <= 200 -> "101–200: moderate ARDS range."
            pf <= 300 -> "201–300: mild ARDS range."
            else -> ">300: no ARDS by oxygenation criteria."
        }
        CalcResult("P/F ${r(pf, 0)} mmHg (${r(pf / 7.50062, 1)} kPa)", text)
    },
    CalcDef(
        "Respiratory & oxygen", "ROX index", "High-flow nasal oxygen failure prediction",
        listOf(CIn("SpO₂", U_PCT), CIn("FiO₂", U_PCT), CIn("Respiratory rate", U_ONLY_MIN)),
        "ROX = (SpO₂ ÷ FiO₂ as fraction) ÷ respiratory rate"
    ) { v ->
        val rox = (v[0] / (v[1] / 100)) / v[2]
        val text = if (rox >= 4.88) "≥4.88: low risk of high-flow failure (at 2, 6 or 12 h)." else if (rox < 2.85) "<2.85: high risk of failure; prepare for escalation (NIV or intubation)." else "Intermediate: reassess at 2, 6 and 12 hours (thresholds <2.85, <3.47, <3.85 at 2, 6, 12 h indicate high risk)."
        CalcResult("ROX ${r(rox, 2)}", "$text Derived in pneumonia patients on high-flow nasal cannula; combine with clinical assessment.")
    },
    CalcDef(
        "Respiratory & oxygen", "Oxygen content and delivery", "Arterial oxygen content (CaO₂) and delivery (DO₂)",
        listOf(CIn("Haemoglobin", U_HB), CIn("SaO₂", U_PCT), CIn("PaO₂", U_PRESS), CIn("Cardiac output (optional)", U_ONLY_LMIN, optional = true)),
        "CaO₂ (mL/dL) = 1.34 × Hb (g/dL) × SaO₂ + 0.003 × PaO₂ (mmHg). DO₂ (mL/min) = CO (L/min) × CaO₂ × 10."
    ) { v ->
        val cao2 = 1.34 * v[0] * (v[1] / 100) + 0.003 * v[2]
        val dt = if (v[3].isNaN()) "Enter cardiac output to get oxygen delivery." else "DO₂ ${r(v[3] * cao2 * 10, 0)} mL/min (normal about 900–1100 mL/min, index 500–600 mL/min/m²)."
        CalcResult("CaO₂ ${r(cao2, 1)} mL/dL", "Normal about 16–22 mL/dL. $dt")
    },

    // ───────── Liver & GI ─────────
    CalcDef(
        "Liver & GI", "Maddrey discriminant function", "Severity of alcoholic hepatitis",
        listOf(CIn("Prothrombin time (patient)", U_ONLY_SEC), CIn("Prothrombin time (control)", U_ONLY_SEC), CIn("Total bilirubin", U_BILI)),
        "DF = 4.6 × (PT patient − PT control, seconds) + bilirubin (mg/dL)"
    ) { v ->
        val df = 4.6 * (v[0] - v[1]) + v[2]
        val text = if (df >= 32) "≥32: severe alcoholic hepatitis; high short-term mortality; consider corticosteroids if no contraindication (check infection, GI bleed, renal)." else "<32: non-severe; supportive care and abstinence."
        CalcResult("DF ${r(df, 1)}", text)
    },
    CalcDef(
        "Liver & GI", "FIB-4 index", "Advanced liver fibrosis screening",
        listOf(CIn("Age", U_YEARS), CIn("AST", U_ENZ), CIn("ALT", U_ENZ), CIn("Platelets", U_CELLS)),
        "FIB-4 = age × AST ÷ (platelets (×10⁹/L) × √ALT)"
    ) { v ->
        val f = v[0] * v[1] / (v[3] * sqrt(v[2]))
        val low = if (v[0] >= 65) 2.0 else 1.3
        val text = if (f < low) "Low risk of advanced fibrosis (<${fmtVal(low)}): reassess in 1–3 years." else if (f > 2.67) "High risk (>2.67): refer for elastography and hepatology." else "Indeterminate: further testing (elastography or ELF)."
        CalcResult("FIB-4 ${r(f, 2)}", "$text Validated for viral hepatitis and NAFLD; lower cut-off (<2.0) for age ≥65.")
    },
    CalcDef(
        "Liver & GI", "APRI", "AST-to-platelet ratio index",
        listOf(CIn("AST", U_ENZ), CIn("AST upper limit of normal (optional, default 40 U/L)", U_ENZ, optional = true), CIn("Platelets", U_CELLS)),
        "APRI = (AST ÷ AST upper limit of normal) ÷ platelets (×10⁹/L) × 100"
    ) { v ->
        val uln = if (v[1].isNaN()) 40.0 else v[1]
        val a = (v[0] / uln) / v[2] * 100
        val text = if (a > 2) "APRI >2: cirrhosis likely." else if (a > 1) "APRI >1.0: significant fibrosis possible." else if (a < 0.5) "APRI <0.5: significant fibrosis unlikely." else "APRI 0.5–1.0: indeterminate."
        CalcResult("APRI ${r(a, 2)}", text)
    },
    CalcDef(
        "Liver & GI", "NAFLD fibrosis score", "Advanced fibrosis in fatty liver disease",
        listOf(
            CIn("Age", U_YEARS), CIn("BMI", U_ONLY_BMI), CSel("Impaired fasting glucose or diabetes", listOf("No" to 0.0, "Yes" to 1.0)),
            CIn("AST", U_ENZ), CIn("ALT", U_ENZ), CIn("Platelets", U_CELLS), CIn("Albumin", U_ALB)
        ),
        "NFS = −1.675 + 0.037 × age + 0.094 × BMI + 1.13 × (IFG/diabetes) + 0.99 × AST/ALT − 0.013 × platelets (×10⁹/L) − 0.66 × albumin (g/dL)"
    ) { v ->
        val s = -1.675 + 0.037 * v[0] + 0.094 * v[1] + 1.13 * v[2] + 0.99 * (v[3] / v[4]) - 0.013 * v[5] - 0.66 * v[6]
        val text = if (s < -1.455) "Low probability of advanced fibrosis (< −1.455)." else if (s > 0.675) "High probability of advanced fibrosis (> 0.675): elastography and hepatology review." else "Indeterminate (−1.455 to 0.675): further testing."
        CalcResult("NFS ${r(s, 2)}", text)
    },

    // ───────── Metabolic & lipids ─────────
    CalcDef(
        "Metabolic & lipids", "LDL cholesterol (Friedewald) and non-HDL", "Calculated LDL",
        listOf(CIn("Total cholesterol", U_CHOL), CIn("HDL cholesterol", U_CHOL), CIn("Triglycerides", U_TG)),
        "LDL = total cholesterol − HDL − triglycerides ÷ 5 (mg/dL; ÷ 2.2 in mmol/L). Non-HDL = total − HDL."
    ) { v ->
        val nonHdl = v[0] - v[1]
        if (v[2] > 400) CalcResult("Not valid (TG >400 mg/dL)", "Friedewald is inaccurate when triglycerides exceed 400 mg/dL (4.5 mmol/L): measure LDL directly. Non-HDL ${r(nonHdl, 0)} mg/dL (${r(nonHdl / 38.67, 2)} mmol/L).")
        else {
            val ldl = v[0] - v[1] - v[2] / 5
            val text = when {
                ldl >= 190 -> "Very high (≥190 mg/dL): consider familial hypercholesterolaemia."
                ldl >= 160 -> "High (160–189 mg/dL)."
                ldl >= 130 -> "Borderline high (130–159 mg/dL)."
                ldl >= 100 -> "Near optimal (100–129 mg/dL)."
                else -> "Optimal (<100 mg/dL); targets are lower for people at high cardiovascular risk."
            }
            CalcResult("LDL ${r(ldl, 0)} mg/dL (${r(ldl / 38.67, 2)} mmol/L)", "$text Non-HDL ${r(nonHdl, 0)} mg/dL (${r(nonHdl / 38.67, 2)} mmol/L).")
        }
    },
    CalcDef(
        "Metabolic & lipids", "HOMA-IR and HOMA-%B", "Insulin resistance and beta-cell function",
        listOf(CIn("Fasting glucose", U_GLU), CIn("Fasting insulin", U_INS)),
        "HOMA-IR = glucose (mmol/L) × insulin (µIU/mL) ÷ 22.5. HOMA-%B = 20 × insulin ÷ (glucose mmol/L − 3.5)."
    ) { v ->
        val g = v[0] / 18.016
        val ir = g * v[1] / 22.5
        val beta = if (g > 3.5) 20 * v[1] / (g - 3.5) else Double.NaN
        val text = if (ir >= 2.9) "≥2.9: significant insulin resistance." else if (ir >= 1.9) "1.9–2.9: early insulin resistance." else if (ir < 1.0) "<1.0: insulin sensitive (optimal)." else "1.0–1.9: within the usual range."
        CalcResult("HOMA-IR ${r(ir, 2)}", "$text ${if (beta.isNaN()) "" else "HOMA-%B ${r(beta, 0)}% (about 100% is normal)."} Cut-offs vary by population and assay.")
    },

    // ───────── Haematology ─────────
    CalcDef(
        "Haematology", "Absolute neutrophil count (ANC)", "Neutropenia severity",
        listOf(CIn("White cell count", U_CELLS), CIn("Neutrophils (segmented)", U_ONLY_PCT), CIn("Bands (optional)", U_ONLY_PCT, optional = true)),
        "ANC = WBC × (neutrophil % + band %) ÷ 100"
    ) { v ->
        val bands = if (v[2].isNaN()) 0.0 else v[2]
        val anc = v[0] * (v[1] + bands) / 100
        val text = when {
            anc < 0.1 -> "<0.1 ×10⁹/L: profound neutropenia."
            anc < 0.5 -> "<0.5: severe neutropenia; high infection risk, febrile neutropenia is an emergency."
            anc < 1.0 -> "0.5–0.99: moderate neutropenia."
            anc < 1.5 -> "1.0–1.49: mild neutropenia."
            else -> "≥1.5: normal."
        }
        CalcResult("ANC ${r(anc, 2)} ×10⁹/L (${r(anc * 1000, 0)}/µL)", text)
    },
    CalcDef(
        "Haematology", "Mentzer index", "Thalassaemia trait versus iron deficiency",
        listOf(CIn("Mean corpuscular volume", U_ONLY_FL), CIn("Red blood cell count", U_ONLY_RBC)),
        "Mentzer index = MCV (fL) ÷ RBC count (×10¹²/L)"
    ) { v ->
        val m = v[0] / v[1]
        val text = if (m < 13) "<13: favours thalassaemia trait (consider haemoglobin electrophoresis)." else if (m > 13) ">13: favours iron deficiency anaemia (check ferritin)." else "At the cut-off: use ferritin and electrophoresis."
        CalcResult("Mentzer ${r(m, 1)}", "$text Not valid in mixed disorders or chronic disease.")
    },
    CalcDef(
        "Haematology", "Transferrin saturation", "Iron status",
        listOf(CIn("Serum iron", U_IRON), CIn("Total iron-binding capacity", U_IRON)),
        "TSAT (%) = serum iron ÷ TIBC × 100"
    ) { v ->
        val t = v[0] / v[1] * 100
        val text = if (t < 20) "<20%: iron deficiency likely (in heart failure and CKD, TSAT <20% with ferritin <100 or 100–299 qualifies)." else if (t > 45) ">45%: raised; consider iron overload (haemochromatosis) with ferritin and genetic testing." else "20–45%: normal range."
        CalcResult("TSAT ${r(t, 1)}%", text)
    },
    CalcDef(
        "Haematology", "Iron deficit (Ganzoni)", "Total iron dose needed for repletion",
        listOf(CIn("Weight", U_KG), CIn("Current haemoglobin", U_HB), CIn("Target haemoglobin", U_HB), CSel("Iron stores", listOf("500 mg (adults ≥35 kg)" to 500.0, "15 mg/kg (<35 kg)" to -1.0))),
        "Iron deficit (mg) = weight (kg) × (target Hb − current Hb, g/dL) × 2.4 + iron stores"
    ) { v ->
        val stores = if (v[3] < 0) 15 * v[0] else v[3]
        val d = v[0] * (v[2] - v[1]) * 2.4 + stores
        if (v[2] <= v[1]) CalcResult("No deficit", "Target haemoglobin is not above the current value.")
        else CalcResult("${r(d, 0)} mg", "Total elemental iron to replace. Check the product's maximum single dose and number of infusions; confirm iron deficiency first and recheck Hb and ferritin after 4–8 weeks.")
    },

    // ───────── Drugs & dosing ─────────
    CalcDef(
        "Drugs & dosing", "Corticosteroid equivalence", "Convert between systemic steroids",
        listOf(CIn("Dose", U_ONLY_MG), CSel("From", STEROIDS.map { it.first to it.second }), CSel("To", STEROIDS.map { it.first to it.second }, 2)),
        "Equivalent dose = dose × (potency of target drug ÷ potency of source drug), where equipotent doses are hydrocortisone 20, cortisone 25, prednisone/prednisolone 5, methylprednisolone/triamcinolone 4, dexamethasone 0.75, betamethasone 0.6 mg."
    ) { v ->
        val eq = v[0] * v[2] / v[1]
        val all = STEROIDS.joinToString("; ") { "${it.first} ${fmtVal(v[0] / v[1] * it.second)} mg" }
        CalcResult("${fmtVal(eq)} mg", "Approximate anti-inflammatory equivalents of the entered dose: $all. Mineralocorticoid effect, duration and routes differ.")
    },

    // ───────── Unit converters ─────────
    converter("Glucose", "mg/dL ⇄ mmol/L", U_GLU, "Fasting normal about 70–99 mg/dL (3.9–5.5 mmol/L); diabetes if ≥126 mg/dL (7.0 mmol/L)."),
    converter("Creatinine", "mg/dL ⇄ µmol/L", U_CREAT, "Typical adult range about 0.6–1.2 mg/dL (53–106 µmol/L), varying with sex and muscle mass."),
    converter("Urea / BUN", "BUN mg/dL ⇄ urea mmol/L ⇄ urea mg/dL", U_BUN, "BUN of 1 mg/dL = 0.357 mmol/L urea; urea (mg/dL) = BUN × 2.14."),
    converter("Cholesterol", "mg/dL ⇄ mmol/L", U_CHOL, "Same factor for total, LDL and HDL cholesterol."),
    converter("Triglycerides", "mg/dL ⇄ mmol/L", U_TG, "Fasting triglycerides <150 mg/dL (1.7 mmol/L) are normal."),
    converter("Bilirubin", "mg/dL ⇄ µmol/L", U_BILI, "Adult normal total bilirubin about 0.3–1.2 mg/dL (5–21 µmol/L)."),
    converter("Calcium", "mg/dL ⇄ mmol/L ⇄ mEq/L", U_CA, "Total calcium normal about 8.5–10.5 mg/dL (2.12–2.62 mmol/L)."),
    converter("Haemoglobin", "g/dL ⇄ g/L ⇄ mmol/L", U_HB, "Adult anaemia: <13 g/dL men, <12 g/dL women (WHO)."),
    converter("Uric acid", "mg/dL ⇄ µmol/L", U_URIC, "Hyperuricaemia is generally >6.8 mg/dL (405 µmol/L); gout targets <6 mg/dL (360 µmol/L)."),
    converter("Lactate", "mmol/L ⇄ mg/dL", U_LACT, "Lactate >2 mmol/L (18 mg/dL) is raised; >4 mmol/L is a marker of severe hypoperfusion."),
    converter("Temperature", "°C ⇄ °F", U_TEMP, "Normal oral temperature about 36.5–37.5 °C (97.7–99.5 °F); fever ≥38.0 °C (100.4 °F).", false),
    converter("Weight", "kg ⇄ lb ⇄ g", U_KG, "1 kg = 2.2046 lb."),
    converter("Height", "cm ⇄ m ⇄ in ⇄ ft", U_CM, "1 in = 2.54 cm; 1 ft = 30.48 cm."),
    converter("Pressure", "mmHg ⇄ kPa ⇄ cmH₂O", U_PRESS, "1 kPa = 7.5 mmHg; 1 cmH₂O = 0.7356 mmHg.")
)

/** All calculators: the original set plus the v28 extension. */
// ═══════════ v43 corrected calculators ═══════════

