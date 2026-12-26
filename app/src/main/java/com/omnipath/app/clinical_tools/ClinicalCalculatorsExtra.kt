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

// Calculator library extension (v28 definitions), split out of ClinicalCalculators.kt in
// the v61 Phase 1 remainder (pure move, names and content unchanged).

private fun ux(label: String, factor: Double = 1.0, offset: Double = 0.0) = CalcUnit(label, factor, offset)
private fun fx(x: Double, d: Int = 1): String = String.format(Locale.US, "%." + d + "f", x)

private val X_KG = listOf(ux("kg"), ux("lb", 0.45359237), ux("g", 0.001))
private val X_CM = listOf(ux("cm"), ux("m", 100.0), ux("in", 2.54), ux("ft", 30.48))
private val X_CM_MM = listOf(ux("cm"), ux("mm", 0.1))
private val X_CREAT = listOf(ux("mg/dL"), ux("µmol/L", 1 / 88.4))
private val X_MMOL = listOf(ux("mmol/L"), ux("mEq/L"))
private val X_ALB = listOf(ux("g/dL"), ux("g/L", 0.1))
private val X_GLU = listOf(ux("mg/dL"), ux("mmol/L", 18.016))
private val X_TG = listOf(ux("mg/dL"), ux("mmol/L", 88.57))
private val X_MMHG_KPA = listOf(ux("mmHg"), ux("kPa", 7.50062))
private val X_PRESS3 = listOf(ux("mmHg"), ux("kPa", 7.50062), ux("cmH₂O", 0.735559))
private val X_CMH2O = listOf(ux("cmH₂O"), ux("mmHg", 1.35951), ux("kPa", 10.1972))
private val X_PCT = listOf(ux("%"))
private val X_YEARS = listOf(ux("years"), ux("months", 1.0 / 12.0))
private val X_VOL = listOf(ux("mL"), ux("L", 1000.0), ux("dL", 100.0))
private val X_HOURS = listOf(ux("hours"), ux("minutes", 1.0 / 60.0))
private val X_LMIN = listOf(ux("L/min"))
private val X_A1C = listOf(ux("%"), ux("mmol/mol", 0.09148, 2.152))

private val SEX_OPTIONS = listOf("Male" to 0.0, "Female" to 1.0)

internal val extraCalcDefs: List<CalcDef> = listOf(
    // ───────── Body & nutrition ─────────
    CalcDef(
        "Body & nutrition", "Lean body mass (Boer and James)", "Fat-free mass estimate",
        listOf(CSel("Sex", SEX_OPTIONS), CIn("Weight", X_KG), CIn("Height", X_CM)),
        "Boer: male 0.407×W + 0.267×H − 19.2; female 0.252×W + 0.473×H − 48.3. James: male 1.1×W − 128×(W/H)²; female 1.07×W − 148×(W/H)² (W kg, H cm)."
    ) { v ->
        val female = v[0] == 1.0
        val w = v[1]
        val h = v[2]
        val boer = if (female) 0.252 * w + 0.473 * h - 48.3 else 0.407 * w + 0.267 * h - 19.2
        val james = if (female) 1.07 * w - 148 * (w / h).pow(2) else 1.1 * w - 128 * (w / h).pow(2)
        val fat = (1 - boer / w) * 100
        CalcResult("Lean body mass ${fx(boer)} kg (Boer)", "James formula ${fx(james)} kg. Implied body-fat share about ${fx(fat, 0)}% (Boer). Used for dosing lipophobic drugs and for body-composition estimates; less reliable at extremes of BMI.")
    },
    CalcDef(
        "Body & nutrition", "Basal metabolic rate and daily energy (Mifflin-St Jeor)", "Resting energy expenditure and total daily needs",
        listOf(
            CSel("Sex", SEX_OPTIONS), CIn("Weight", X_KG), CIn("Height", X_CM), CIn("Age", X_YEARS),
            CSel("Activity level", listOf("Sedentary (×1.2)" to 1.2, "Light exercise 1–3 days/week (×1.375)" to 1.375, "Moderate exercise 3–5 days/week (×1.55)" to 1.55, "Hard exercise 6–7 days/week (×1.725)" to 1.725, "Very hard exercise or physical job (×1.9)" to 1.9))
        ),
        "BMR = 10×weight (kg) + 6.25×height (cm) − 5×age (years) + 5 (male) or − 161 (female). Daily energy = BMR × activity factor."
    ) { v ->
        val bmr = 10 * v[1] + 6.25 * v[2] - 5 * v[3] + (if (v[0] == 1.0) -161.0 else 5.0)
        val tdee = bmr * v[4]
        CalcResult("BMR ${fx(bmr, 0)} kcal/day", "Estimated daily energy need ${fx(tdee, 0)} kcal/day (${fx(tdee * 4.184, 0)} kJ). Energy needs rise with fever, burns, sepsis and trauma; use a clinical dietitian for critical illness.")
    },

    // ───────── Renal & fluids ─────────
    CalcDef(
        "Renal & fluids", "Bedside Schwartz eGFR (children)", "Kidney function estimate in children",
        listOf(CIn("Height", X_CM), CIn("Serum creatinine", X_CREAT)),
        "eGFR (mL/min/1.73 m²) = 0.413 × height (cm) ÷ serum creatinine (mg/dL)."
    ) { v ->
        val egfr = 0.413 * v[0] / v[1]
        val text = when {
            egfr >= 90 -> "Normal or high (≥90)."
            egfr >= 60 -> "Mildly reduced (60–89)."
            egfr >= 30 -> "Moderately reduced (30–59)."
            egfr >= 15 -> "Severely reduced (15–29)."
            else -> "Kidney failure range (<15)."
        }
        CalcResult("eGFR ${fx(egfr, 0)} mL/min/1.73 m²", "$text Validated for children about 1–17 years with stable chronic kidney disease. Not valid in acute kidney injury; neonates and infants have different reference values.")
    },
    CalcDef(
        "Renal & fluids", "Dehydration fluid deficit (children)", "Fluid deficit and maintenance from percent dehydration",
        listOf(CIn("Weight", X_KG), CIn("Dehydration", X_PCT)),
        "Deficit (mL) = weight (kg) × % dehydration × 10. Maintenance (Holliday-Segar, mL/day): 100/kg for the first 10 kg + 50/kg for the next 10 kg + 20/kg thereafter."
    ) { v ->
        val w = v[0]
        val deficit = w * v[1] * 10
        val maint = when {
            w <= 10 -> 100 * w
            w <= 20 -> 1000 + 50 * (w - 10)
            else -> 1500 + 20 * (w - 20)
        }
        val grade = when {
            v[1] >= 10 -> "Severe (≥10%): shock risk; give a bolus of isotonic fluid first."
            v[1] >= 6 -> "Moderate (6–9%)."
            else -> "Mild (3–5%): oral rehydration is first choice."
        }
        CalcResult("Deficit ${fx(deficit, 0)} mL", "Maintenance ${fx(maint, 0)} mL/day. $grade Replace the deficit over 24 h (longer if hypernatraemic) in addition to maintenance and ongoing losses, and exclude any bolus already given.")
    },

    // ───────── Acid-base & electrolytes ─────────
    CalcDef(
        "Acid-base & electrolytes", "Urine anion gap", "Distinguishes GI bicarbonate loss from renal tubular acidosis",
        listOf(CIn("Urine sodium", X_MMOL), CIn("Urine potassium", X_MMOL), CIn("Urine chloride", X_MMOL)),
        "Urine anion gap = (urine Na⁺ + urine K⁺) − urine Cl⁻ (mmol/L).",
        positiveOnly = true
    ) { v ->
        val uag = v[0] + v[1] - v[2]
        val text = if (uag < 0) "Negative gap: kidneys are excreting ammonium appropriately. Suggests extrarenal bicarbonate loss (for example diarrhoea)." else "Positive gap: impaired ammonium excretion. Suggests renal tubular acidosis or advanced kidney disease."
        CalcResult("Urine anion gap ${fx(uag)} mmol/L", "$text Use in a normal anion-gap metabolic acidosis; unreliable with ketonuria or high urinary sodium from diuretics.")
    },
    CalcDef(
        "Acid-base & electrolytes", "Bicarbonate deficit", "Estimated bicarbonate needed to reach a target",
        listOf(CIn("Weight", X_KG), CIn("Measured bicarbonate", X_MMOL), CIn("Target bicarbonate (blank = 24)", X_MMOL, optional = true)),
        "Bicarbonate deficit (mEq) = 0.5 × weight (kg) × (target − measured HCO₃⁻ in mmol/L)."
    ) { v ->
        val target = if (v[2].isNaN()) 24.0 else v[2]
        val deficit = 0.5 * v[0] * (target - v[1])
        if (deficit <= 0) {
            CalcResult("No deficit", "Measured bicarbonate is at or above the target of ${fx(target, 0)} mmol/L.")
        } else {
            CalcResult("Deficit ${fx(deficit, 0)} mEq", "That is about ${fx(deficit, 0)} mL of 8.4% sodium bicarbonate (1 mEq/mL). Treat the cause first; if giving bicarbonate, correct about half over several hours, then recheck blood gas and potassium. Reserve for severe acidaemia.")
        }
    },
    CalcDef(
        "Acid-base & electrolytes", "Henderson-Hasselbalch pH", "pH from bicarbonate and pCO₂",
        listOf(CIn("Bicarbonate", X_MMOL), CIn("pCO₂", X_MMHG_KPA)),
        "pH = 6.1 + log₁₀( HCO₃⁻ ÷ (0.03 × pCO₂ in mmHg) )."
    ) { v ->
        val ph = 6.1 + log10(v[0] / (0.03 * v[1]))
        val text = when {
            ph < 7.35 -> "Acidaemia (<7.35)."
            ph > 7.45 -> "Alkalaemia (>7.45)."
            else -> "Within the normal range (7.35–7.45)."
        }
        CalcResult("pH ${fx(ph, 2)}", "$text Compare with the measured pH: a large mismatch suggests a sampling or transcription error, or a mixed venous/arterial sample.")
    },
    CalcDef(
        "Acid-base & electrolytes", "Sodium deficit (hyponatraemia)", "Sodium needed to reach a target concentration",
        listOf(
            CSel("Total body water fraction", listOf("Adult man (0.6)" to 0.6, "Adult woman (0.5)" to 0.5, "Older man (0.5)" to 0.5, "Older woman (0.45)" to 0.45, "Child (0.6)" to 0.6)),
            CIn("Weight", X_KG), CIn("Current sodium", X_MMOL), CIn("Target sodium (blank = 135)", X_MMOL, optional = true)
        ),
        "Sodium deficit (mmol) = TBW fraction × weight (kg) × (target Na⁺ − current Na⁺). 3% saline contains 513 mmol/L."
    ) { v ->
        val target = if (v[3].isNaN()) 135.0 else v[3]
        val rise = target - v[2]
        if (rise <= 0) {
            CalcResult("No sodium deficit", "Current sodium is at or above the target.")
        } else {
            val deficit = v[0] * v[1] * rise
            val saline = deficit / 0.513
            val warn = if (rise > 10) " The planned rise is more than 10 mmol/L: correct in stages." else ""
            CalcResult("Deficit ${fx(deficit, 0)} mmol", "Equals about ${fx(saline, 0)} mL of 3% saline. Do not raise sodium by more than 8–10 mmol/L in 24 h (6–8 if high risk of osmotic demyelination), and check sodium every 2–4 h.$warn Treat the cause and assess volume status first.")
        }
    },

    // ───────── Cardiovascular ─────────
    CalcDef(
        "Cardiovascular", "Systemic vascular resistance (SVR)", "Afterload from haemodynamic measurements",
        listOf(CIn("Mean arterial pressure", X_MMHG_KPA), CIn("Central venous pressure", X_PRESS3), CIn("Cardiac output", X_LMIN)),
        "SVR (dyn·s·cm⁻⁵) = 80 × (MAP − CVP) ÷ cardiac output (L/min).",
        positiveOnly = false
    ) { v ->
        if (v[2] <= 0) {
            CalcResult("Invalid cardiac output", "Cardiac output must be greater than zero.")
        } else {
            val svr = 80 * (v[0] - v[1]) / v[2]
            val text = when {
                svr < 800 -> "Low (<800): vasodilated state such as sepsis, anaphylaxis or neurogenic shock."
                svr <= 1200 -> "Normal (800–1200)."
                else -> "High (>1200): vasoconstricted state such as cardiogenic or hypovolaemic shock."
            }
            CalcResult("SVR ${fx(svr, 0)} dyn·s·cm⁻⁵", "$text Divide by body surface area for the index (SVRI, normal about 1970–2390).")
        }
    },

    // ───────── Respiratory & oxygen ─────────
    CalcDef(
        "Respiratory & oxygen", "Predicted body weight and tidal volume", "Lung-protective ventilator settings (ARDSNet)",
        listOf(CSel("Sex", SEX_OPTIONS), CIn("Height", X_CM)),
        "PBW (kg) = 50 (male) or 45.5 (female) + 0.91 × (height cm − 152.4). Tidal volume = PBW × mL/kg."
    ) { v ->
        val pbw = (if (v[0] == 1.0) 45.5 else 50.0) + 0.91 * (v[1] - 152.4)
        CalcResult("PBW ${fx(pbw)} kg", "Tidal volume 4 mL/kg ${fx(pbw * 4, 0)} mL; 6 mL/kg ${fx(pbw * 6, 0)} mL; 8 mL/kg ${fx(pbw * 8, 0)} mL. ARDSNet starts at 6 mL/kg (range 4–8) and keeps plateau pressure at or below 30 cmH₂O. Always use predicted, not actual, body weight.")
    },
    CalcDef(
        "Respiratory & oxygen", "Oxygenation index (OI)", "Severity of hypoxaemic respiratory failure",
        listOf(CIn("FiO₂", X_PCT), CIn("Mean airway pressure", X_CMH2O), CIn("PaO₂", X_MMHG_KPA)),
        "OI = FiO₂ (%) × mean airway pressure (cmH₂O) ÷ PaO₂ (mmHg)."
    ) { v ->
        val oi = v[0] * v[1] / v[2]
        val text = when {
            oi >= 16 -> "Severe (≥16)."
            oi >= 8 -> "Moderate (8–15.9)."
            oi >= 4 -> "Mild (4–7.9)."
            else -> "Below the paediatric ARDS threshold (<4)."
        }
        CalcResult("OI ${fx(oi)}", "$text Bands follow the PALICC paediatric ARDS criteria for invasive ventilation; neonatal thresholds differ. Uses an arterial PaO₂.")
    },
    CalcDef(
        "Respiratory & oxygen", "Dead-space fraction (Bohr-Enghoff)", "Wasted ventilation from arterial and mixed expired CO₂",
        listOf(CIn("Arterial PaCO₂", X_MMHG_KPA), CIn("Mixed expired PECO₂", X_MMHG_KPA)),
        "VD/VT = (PaCO₂ − PECO₂) ÷ PaCO₂."
    ) { v ->
        val vdvt = (v[0] - v[1]) / v[0]
        if (vdvt < 0) {
            CalcResult("Invalid values", "Mixed expired CO₂ cannot exceed arterial CO₂. Check the inputs and units.")
        } else {
            val text = when {
                vdvt > 0.6 -> "Markedly raised (>0.6)."
                vdvt > 0.4 -> "Raised (0.4–0.6)."
                else -> "Within the usual range (about 0.2–0.4)."
            }
            CalcResult("VD/VT ${fx(vdvt, 2)}", "$text High dead space occurs in pulmonary embolism, ARDS, emphysema and low cardiac output. Values are higher on positive-pressure ventilation. Use a true mixed expired sample, not end-tidal CO₂.")
        }
    },

    // ───────── Liver & GI ─────────
    CalcDef(
        "Liver & GI", "Serum-ascites albumin gradient (SAAG)", "Cause of ascites",
        listOf(CIn("Serum albumin", X_ALB), CIn("Ascitic fluid albumin", X_ALB), CIn("Ascitic total protein (optional)", X_ALB, optional = true)),
        "SAAG = serum albumin − ascitic fluid albumin (taken the same day). High gradient ≥ 1.1 g/dL (11 g/L)."
    ) { v ->
        val saag = v[0] - v[1]
        val high = saag >= 1.1
        val base = if (high) "High gradient (≥1.1 g/dL): portal hypertension." else "Low gradient (<1.1 g/dL): not due to portal hypertension (peritoneal carcinomatosis, tuberculosis, pancreatic or nephrotic causes)."
        val extra = if (high && !v[2].isNaN()) {
            if (v[2] < 2.5) " Ascitic protein <2.5 g/dL fits cirrhosis or sinusoidal causes." else " Ascitic protein ≥2.5 g/dL suggests a post-sinusoidal cause such as heart failure or Budd-Chiari syndrome."
        } else ""
        CalcResult("SAAG ${fx(saag, 1)} g/dL", "$base$extra Accuracy is about 97% for portal hypertension; reliability falls with hypoalbuminaemia or recent albumin infusion.")
    },

    // ───────── Metabolic & lipids ─────────
    CalcDef(
        "Metabolic & lipids", "HbA1c and estimated average glucose", "Convert HbA1c units and estimate mean glucose",
        listOf(CIn("HbA1c", X_A1C)),
        "NGSP % = 0.09148 × IFCC (mmol/mol) + 2.152. eAG (mg/dL) = 28.7 × HbA1c% − 46.7; eAG (mmol/L) = eAG mg/dL ÷ 18.016."
    ) { v ->
        val a1c = v[0]
        val ifcc = (a1c - 2.152) / 0.09148
        val eag = 28.7 * a1c - 46.7
        val text = when {
            a1c >= 6.5 -> "In the diabetes range (≥6.5% / 48 mmol/mol)."
            a1c >= 5.7 -> "In the prediabetes range (5.7–6.4% / 39–47 mmol/mol)."
            else -> "Below the prediabetes range (<5.7% / 39 mmol/mol)."
        }
        CalcResult("${fx(a1c)}% = ${fx(ifcc, 0)} mmol/mol", "eAG ${fx(eag, 0)} mg/dL (${fx(eag / 18.016)} mmol/L). $text A common treatment target for many adults is <7% (53 mmol/mol); haemoglobinopathies, anaemia and recent transfusion make HbA1c unreliable.")
    },
    CalcDef(
        "Metabolic & lipids", "Triglyceride-glucose (TyG) index", "Surrogate marker of insulin resistance",
        listOf(CIn("Fasting triglycerides", X_TG), CIn("Fasting glucose", X_GLU)),
        "TyG = ln( triglycerides (mg/dL) × glucose (mg/dL) ÷ 2 )."
    ) { v ->
        val tyg = ln(v[0] * v[1] / 2.0)
        CalcResult("TyG index ${fx(tyg, 2)}", "Higher values indicate greater insulin resistance. No universal cut-off: many studies use about 8.5–8.8 to flag insulin resistance, and higher values track with cardiovascular risk. Use fasting samples.")
    },

    // ───────── Haematology ─────────
    CalcDef(
        "Haematology", "Reticulocyte production index (RPI)", "Marrow response to anaemia",
        listOf(CIn("Reticulocytes", X_PCT), CIn("Haematocrit", X_PCT)),
        "Corrected reticulocytes = retic % × (Hct ÷ 45). RPI = corrected reticulocytes ÷ maturation factor (Hct ≥40: 1.0; 30–39: 1.5; 20–29: 2.0; <20: 2.5)."
    ) { v ->
        val corrected = v[0] * v[1] / 45.0
        val factor = when {
            v[1] >= 40 -> 1.0
            v[1] >= 30 -> 1.5
            v[1] >= 20 -> 2.0
            else -> 2.5
        }
        val rpi = corrected / factor
        val text = if (rpi < 2) "RPI <2: inadequate marrow response (hypoproliferative): iron, B12 or folate deficiency, chronic disease, kidney disease, marrow failure or infiltration." else "RPI ≥2: appropriate marrow response: look for haemolysis or blood loss."
        CalcResult("RPI ${fx(rpi, 1)}", "Corrected reticulocytes ${fx(corrected, 1)}% (maturation factor ${fx(factor, 1)}). $text")
    },

    // ───────── Drugs & dosing ─────────
    CalcDef(
        "Drugs & dosing", "IV drip rate", "Drops per minute and mL per hour for gravity infusion",
        listOf(CIn("Volume", X_VOL), CIn("Time", X_HOURS), CSel("Drop factor", listOf("10 gtt/mL" to 10.0, "15 gtt/mL" to 15.0, "20 gtt/mL" to 20.0, "60 gtt/mL (micro-drip)" to 60.0), 2)),
        "Rate (mL/h) = volume (mL) ÷ time (h). Drops/min = volume (mL) × drop factor (gtt/mL) ÷ time (min)."
    ) { v ->
        val mlh = v[0] / v[1]
        val gttMin = v[0] * v[2] / (v[1] * 60.0)
        CalcResult("${fx(gttMin, 0)} drops/min", "Equals ${fx(mlh, 0)} mL/h. Check the drop factor printed on the giving set. Use a volumetric pump for high-risk drugs and small volumes.")
    },

    // ───────── Obstetrics & paediatrics ─────────
    CalcDef(
        "Obstetrics & paediatrics", "Paediatric weight estimate (APLS)", "Weight from age when it cannot be measured",
        listOf(CIn("Age", X_YEARS)),
        "Under 1 year: 0.5 × age (months) + 4. 1–5 years: 2 × age (years) + 8. 6–12 years: 3 × age (years) + 7. Older formula, 1–10 years: (age + 4) × 2."
    ) { v ->
        val age = v[0]
        val kg = when {
            age < 1 -> age * 12 / 2 + 4
            age <= 5 -> 2 * age + 8
            age <= 12 -> 3 * age + 7
            else -> Double.NaN
        }
        if (kg.isNaN()) {
            CalcResult("Outside the formula range", "The estimate applies up to 12 years. Use a measured weight or a length-based tape.")
        } else {
            val old = if (age in 1.0..10.0) " Older formula gives ${fx((age + 4) * 2)} kg." else ""
            CalcResult("About ${fx(kg)} kg", "APLS estimate for age.$old Estimates are inaccurate in obese or malnourished children: use a measured weight or length-based tape whenever possible.")
        }
    },
    CalcDef(
        "Obstetrics & paediatrics", "Paediatric endotracheal tube size", "Tube size and depth from age",
        listOf(CIn("Age", X_YEARS)),
        "Cuffed internal diameter (mm) = age ÷ 4 + 3.5. Uncuffed = age ÷ 4 + 4. Oral depth at the lip (cm) = age ÷ 2 + 12."
    ) { v ->
        val age = v[0]
        if (age < 1) {
            CalcResult("Use weight-based sizing", "The formula applies from 1 year. Term newborns usually take a 3.0–3.5 mm tube; infants about 3.5–4.0 mm. Have sizes either side available.")
        } else {
            val cuffed = age / 4 + 3.5
            val uncuffed = age / 4 + 4
            val depth = age / 2 + 12
            CalcResult("Cuffed ${fx(cuffed)} mm, uncuffed ${fx(uncuffed)} mm", "Oral depth at the lip about ${fx(depth)} cm (add about 2–3 cm for nasal). Prepare one size above and below, confirm placement with capnography and chest examination, and check the cuff pressure.")
        }
    },
    CalcDef(
        "Obstetrics & paediatrics", "Estimated fetal weight (Hadlock)", "Fetal weight from ultrasound biometry",
        listOf(CIn("Biparietal diameter (BPD)", X_CM_MM), CIn("Head circumference (HC)", X_CM_MM), CIn("Abdominal circumference (AC)", X_CM_MM), CIn("Femur length (FL)", X_CM_MM)),
        "log₁₀(EFW in g) = 1.3596 + 0.0064×HC + 0.0424×AC + 0.174×FL + 0.00061×BPD×AC − 0.00386×AC×FL (all in cm)."
    ) { v ->
        val bpd = v[0]
        val hc = v[1]
        val ac = v[2]
        val fl = v[3]
        val logW = 1.3596 + 0.0064 * hc + 0.0424 * ac + 0.174 * fl + 0.00061 * bpd * ac - 0.00386 * ac * fl
        val g = 10.0.pow(logW)
        val lb = g / 453.592
        CalcResult("EFW ${fx(g, 0)} g", "About ${fx(lb, 1)} lb. Typical error is ±15%. Plot against the gestational age on a customised or population growth chart: below the 10th centile suggests small for gestational age, above the 90th large for gestational age. Ultrasound estimates are less accurate at the extremes of weight.")
    }
)
