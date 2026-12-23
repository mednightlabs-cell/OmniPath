package com.omnipath.app.clinical_tools

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import java.util.Locale
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sqrt

// v43 pure clinical-tool arithmetic. No Android imports, no database access.
// These functions calculate only from user-entered values and always name the method used.

internal enum class ToolError(val label: String) {
    MISSING_VALUE("missing value"),
    NON_POSITIVE_WEIGHT("weight must be greater than zero"),
    NON_POSITIVE_AGE("age must be greater than zero"),
    NON_POSITIVE_CREATININE("creatinine must be greater than zero"),
    NON_POSITIVE_INTERVAL("time interval must be greater than zero"),
    NON_POSITIVE_CONCENTRATION("concentration must be greater than zero"),
    INVALID_PH("pH must be a plausible blood-gas value"),
    INVALID_PCO2("pCO₂ must be greater than zero"),
    INVALID_BICARBONATE("bicarbonate must be greater than zero")
}

internal sealed class ToolResult {
    data class Ok(val headline: String, val detail: String, val formula: String) : ToolResult()
    data class Error(val error: ToolError, val field: String) : ToolResult()
}

internal fun fmt1(x: Double): String = String.format(Locale.US, "%.1f", x)
internal fun fmt0(x: Double): String = String.format(Locale.US, "%.0f", x)
internal fun fmt2(x: Double): String = String.format(Locale.US, "%.2f", x)

private fun badPositive(value: Double, field: String, error: ToolError): ToolResult.Error? =
    if (!value.isFinite() || value <= 0.0) ToolResult.Error(error, field) else null

// ── eGFR: CKD-EPI 2021 race-free ─────────────────────────────────────────────

internal fun egfrCkdEpi2021(ageYears: Double, scrMgDl: Double, female: Boolean): ToolResult {
    badPositive(ageYears, "Age", ToolError.NON_POSITIVE_AGE)?.let { return it }
    badPositive(scrMgDl, "Serum creatinine", ToolError.NON_POSITIVE_CREATININE)?.let { return it }
    val kappa = if (female) 0.7 else 0.9
    val alpha = if (female) -0.241 else -0.302
    val ratio = scrMgDl / kappa
    val egfr = 142.0 *
        minOf(ratio, 1.0).pow(alpha) *
        maxOf(ratio, 1.0).pow(-1.200) *
        0.9938.pow(ageYears) *
        if (female) 1.012 else 1.0
    val band = when {
        egfr >= 90.0 -> "G1 range if kidney-damage markers are present; otherwise normal/high filtration."
        egfr >= 60.0 -> "G2 mildly decreased range."
        egfr >= 45.0 -> "G3a mildly to moderately decreased range."
        egfr >= 30.0 -> "G3b moderately to severely decreased range."
        egfr >= 15.0 -> "G4 severely decreased range."
        else -> "G5 kidney-failure range."
    }
    return ToolResult.Ok(
        "eGFR ${fmt0(egfr)} mL/min/1.73 m²",
        "$band CKD-EPI 2021 race-free equation. Not valid in rapidly changing creatinine, pregnancy, extremes of muscle mass, or children.",
        "CKD-EPI 2021: 142 × min(Scr/κ,1)^α × max(Scr/κ,1)^−1.200 × 0.9938^age × 1.012 if female. κ 0.7 female / 0.9 male; α −0.241 female / −0.302 male."
    )
}

// ── QTc: Bazett and Fridericia shown together ────────────────────────────────

internal data class QtcValues(val rrSeconds: Double, val bazettMs: Double, val fridericiaMs: Double)

internal fun qtcBazettFridericia(qtMs: Double, heartRateBpm: Double): ToolResult {
    badPositive(qtMs, "QT interval", ToolError.MISSING_VALUE)?.let { return it }
    badPositive(heartRateBpm, "Heart rate", ToolError.MISSING_VALUE)?.let { return it }
    val rr = 60.0 / heartRateBpm
    val bazett = qtMs / sqrt(rr)
    val frid = qtMs / rr.pow(1.0 / 3.0)
    val note = when {
        frid >= 500.0 -> "QTc is markedly prolonged by Fridericia (≥500 ms): review drugs, potassium, magnesium, calcium and clinical context."
        frid >= 470.0 -> "QTc is prolonged by Fridericia in many adult reference ranges; interpret with sex, QRS width and clinical context."
        else -> "QTc is not prolonged by the usual Fridericia adult threshold, but thresholds vary by age, sex and QRS duration."
    }
    return ToolResult.Ok(
        "QTc Bazett ${fmt0(bazett)} ms · Fridericia ${fmt0(frid)} ms",
        "$note Bazett over-corrects at high heart rates and under-corrects at low heart rates, so Fridericia is shown alongside it.",
        "RR = 60 ÷ heart rate. Bazett QTc = QT ÷ √RR. Fridericia QTc = QT ÷ RR^(1/3)."
    )
}

// ── Cockcroft-Gault with explicit weight choice ──────────────────────────────

internal enum class CgSex(val factor: Double, val label: String) { MALE(1.0, "male"), FEMALE(0.85, "female") }
internal enum class CgWeightChoice(val label: String) { ACTUAL("actual body weight"), IDEAL("ideal body weight"), ADJUSTED("adjusted body weight") }

internal fun cockcroftGault(
    ageYears: Double,
    weightKg: Double,
    sex: CgSex,
    scrMgDl: Double,
    choice: CgWeightChoice
): ToolResult {
    badPositive(ageYears, "Age", ToolError.NON_POSITIVE_AGE)?.let { return it }
    badPositive(weightKg, "Weight", ToolError.NON_POSITIVE_WEIGHT)?.let { return it }
    badPositive(scrMgDl, "Serum creatinine", ToolError.NON_POSITIVE_CREATININE)?.let { return it }
    val crcl = (140.0 - ageYears) * weightKg * sex.factor / (72.0 * scrMgDl)
    val band = when {
        crcl >= 90.0 -> "normal/high range"
        crcl >= 60.0 -> "mildly reduced range"
        crcl >= 30.0 -> "moderately reduced range"
        crcl >= 15.0 -> "severely reduced range"
        else -> "kidney-failure range"
    }
    return ToolResult.Ok(
        "CrCl ${fmt0(crcl)} mL/min",
        "Cockcroft-Gault using ${choice.label}: $band. The selected weight is stated because drug-dose decisions can change materially in obesity, oedema or cachexia. Not valid when creatinine is unstable.",
        "CrCl = (140 − age) × selected weight (kg) ÷ (72 × serum creatinine mg/dL), × 0.85 if female."
    )
}

// ── Sodium correction and ceilings ───────────────────────────────────────────

internal enum class SodiumRisk(val label: String, val ceiling: Double) {
    STANDARD("standard risk", 8.0),
    HIGH("high risk of osmotic demyelination", 6.0)
}

internal fun sodiumCorrectionPlan(currentNa: Double, targetNa24h: Double, weightKg: Double, female: Boolean, risk: SodiumRisk): ToolResult {
    badPositive(weightKg, "Weight", ToolError.NON_POSITIVE_WEIGHT)?.let { return it }
    if (!currentNa.isFinite() || !targetNa24h.isFinite()) return ToolResult.Error(ToolError.MISSING_VALUE, "Sodium")
    val requestedRise = targetNa24h - currentNa
    if (requestedRise <= 0.0) {
        return ToolResult.Ok(
            "No upward correction calculated",
            "The target sodium is not higher than the current sodium. Use the tool for planned upward correction only.",
            "Requested rise = target sodium − current sodium."
        )
    }
    val safeRise = minOf(requestedRise, risk.ceiling)
    val tbw = weightKg * if (female) 0.5 else 0.6
    val sodiumDeficit = tbw * safeRise
    val capped = requestedRise > risk.ceiling
    return ToolResult.Ok(
        "Ceiling ${fmt1(safeRise)} mmol/L in 24 h",
        "Estimated sodium deficit to that ceiling: ${fmt0(sodiumDeficit)} mmol. " +
            if (capped) "Requested rise ${fmt1(requestedRise)} mmol/L exceeds the ${risk.label} ceiling (${fmt1(risk.ceiling)} mmol/L/24 h), so the ceiling is shown as the answer." else "Requested rise is within the selected ${risk.label} ceiling. " +
            "Correct slowly and monitor sodium frequently; over-correction risks osmotic demyelination.",
        "Total body water ≈ weight × 0.6 male or × 0.5 female. Deficit = TBW × planned Na rise. Maximum planned rise = ${fmt1(risk.ceiling)} mmol/L in 24 h for ${risk.label}."
    )
}

// ── Infusion unit conversion with reverse check ──────────────────────────────

internal enum class InfusionUnit(val label: String) {
    MCG_KG_MIN("mcg/kg/min"),
    MCG_KG_HOUR("mcg/kg/hour"),
    MG_HOUR("mg/hour"),
    UNITS_HOUR("units/hour")
}

internal fun infusionPumpRate(
    dose: Double,
    unit: InfusionUnit,
    weightKg: Double?,
    concentrationAmount: Double,
    concentrationVolumeMl: Double
): ToolResult {
    badPositive(dose, "Dose", ToolError.MISSING_VALUE)?.let { return it }
    badPositive(concentrationAmount, "Concentration amount", ToolError.NON_POSITIVE_CONCENTRATION)?.let { return it }
    badPositive(concentrationVolumeMl, "Concentration volume", ToolError.NON_POSITIVE_CONCENTRATION)?.let { return it }
    if ((unit == InfusionUnit.MCG_KG_MIN || unit == InfusionUnit.MCG_KG_HOUR) && (weightKg == null || weightKg <= 0.0)) {
        return ToolResult.Error(ToolError.NON_POSITIVE_WEIGHT, "Weight")
    }
    val dosePerHour = when (unit) {
        InfusionUnit.MCG_KG_MIN -> dose * weightKg!! * 60.0
        InfusionUnit.MCG_KG_HOUR -> dose * weightKg!!
        InfusionUnit.MG_HOUR -> dose
        InfusionUnit.UNITS_HOUR -> dose
    }
    val concPerMl = concentrationAmount / concentrationVolumeMl
    val mlPerHour = dosePerHour / concPerMl
    val reverseDose = mlPerHour * concPerMl
    val reverse = when (unit) {
        InfusionUnit.MCG_KG_MIN -> reverseDose / weightKg!! / 60.0
        InfusionUnit.MCG_KG_HOUR -> reverseDose / weightKg!!
        InfusionUnit.MG_HOUR -> reverseDose
        InfusionUnit.UNITS_HOUR -> reverseDose
    }
    return ToolResult.Ok(
        "${fmt1(mlPerHour)} mL/hour",
        "Input dose ${fmt2(dose)} ${unit.label}. Reverse check: ${fmt1(mlPerHour)} mL/hour gives ${fmt2(reverse)} ${unit.label} at the entered concentration.",
        "Rate = required amount per hour ÷ concentration per mL. Concentration per mL = amount in bag/syringe ÷ volume."
    )
}

// ── ABG/VBG interpretation ──────────────────────────────────────────────────

internal fun interpretBloodGas(
    ph: Double,
    pco2: Double,
    hco3: Double,
    sodium: Double? = null,
    chloride: Double? = null,
    albumin: Double? = null,
    venous: Boolean = false
): ToolResult {
    if (!ph.isFinite() || ph < 6.8 || ph > 7.8) return ToolResult.Error(ToolError.INVALID_PH, "pH")
    badPositive(pco2, "pCO₂", ToolError.INVALID_PCO2)?.let { return it }
    badPositive(hco3, "Bicarbonate", ToolError.INVALID_BICARBONATE)?.let { return it }

    val primary = when {
        ph < 7.35 && hco3 < 22.0 -> "primary metabolic acidosis"
        ph < 7.35 && pco2 > 45.0 -> "primary respiratory acidosis"
        ph > 7.45 && hco3 > 26.0 -> "primary metabolic alkalosis"
        ph > 7.45 && pco2 < 35.0 -> "primary respiratory alkalosis"
        else -> "mixed or compensated disorder"
    }
    val compensation = when (primary) {
        "primary metabolic acidosis" -> {
            val expected = 1.5 * hco3 + 8.0
            "Winter expected pCO₂ ${fmt1(expected)} ±2 mmHg; entered ${fmt1(pco2)} mmHg."
        }
        "primary metabolic alkalosis" -> {
            val expected = 40.0 + 0.7 * (hco3 - 24.0)
            "Expected pCO₂ about ${fmt1(expected)} ±5 mmHg; entered ${fmt1(pco2)} mmHg."
        }
        "primary respiratory acidosis" -> "Check acute versus chronic compensation using bicarbonate change and clinical timing."
        "primary respiratory alkalosis" -> "Check acute versus chronic compensation using bicarbonate change and clinical timing."
        else -> "The values do not fit one single uncomplicated primary disorder."
    }
    val agText = if (sodium != null && chloride != null) {
        val ag = sodium - chloride - hco3
        val corrected = if (albumin != null) ag + 2.5 * (4.0 - albumin) else ag
        val gapLabel = if (corrected > 12.0) "raised" else "not raised by the usual adult threshold"
        " Anion gap ${fmt1(ag)} mmol/L" + (if (albumin != null) ", albumin-corrected ${fmt1(corrected)} mmol/L" else "") + " ($gapLabel)."
    } else ""
    return ToolResult.Ok(
        (if (venous) "VBG: " else "ABG: ") + primary.replaceFirstChar { it.uppercase() },
        "$compensation$agText Interpret alongside oxygenation, lactate, renal function, toxins and clinical context.",
        "pH defines acid/alkalaemia. Primary process uses pCO₂ and bicarbonate direction. Winter: expected pCO₂ = 1.5 × HCO₃ + 8 ±2. Anion gap = Na − Cl − HCO₃; albumin correction adds 2.5 × (4 − albumin g/dL)."
    )
}

// ── Fluids ──────────────────────────────────────────────────────────────────

internal data class FluidPlan(val maintenanceMlDay: Double, val maintenanceMlHour: Double, val deficitMl: Double, val replaceMlHour: Double)

internal fun planFluids(weightKg: Double, deficitPercent: Double, replaceHours: Double, ongoingLossMlHour: Double): ToolResult {
    badPositive(weightKg, "Weight", ToolError.NON_POSITIVE_WEIGHT)?.let { return it }
    badPositive(replaceHours, "Replacement time", ToolError.NON_POSITIVE_INTERVAL)?.let { return it }
    if (!deficitPercent.isFinite() || deficitPercent < 0.0) return ToolResult.Error(ToolError.MISSING_VALUE, "Deficit percent")
    if (!ongoingLossMlHour.isFinite() || ongoingLossMlHour < 0.0) return ToolResult.Error(ToolError.MISSING_VALUE, "Ongoing losses")

    val daily = when {
        weightKg <= 10.0 -> 100.0 * weightKg
        weightKg <= 20.0 -> 1000.0 + 50.0 * (weightKg - 10.0)
        else -> 1500.0 + 20.0 * (weightKg - 20.0)
    }
    val hourly = when {
        weightKg <= 10.0 -> 4.0 * weightKg
        weightKg <= 20.0 -> 40.0 + 2.0 * (weightKg - 10.0)
        else -> 60.0 + (weightKg - 20.0)
    }
    val deficit = weightKg * deficitPercent / 100.0 * 1000.0
    val replace = deficit / replaceHours
    val total = hourly + replace + ongoingLossMlHour
    return ToolResult.Ok(
        "${fmt0(total)} mL/hour initial plan",
        "Maintenance ${fmt0(hourly)} mL/hour (${fmt0(daily)} mL/day) + deficit replacement ${fmt0(replace)} mL/hour over ${fmt1(replaceHours)} h + ongoing losses ${fmt0(ongoingLossMlHour)} mL/hour. Reassess fluid status, urine output, sodium and glucose frequently.",
        "Maintenance: 100/50/20 mL/kg/day and 4-2-1 mL/kg/hour. Deficit = weight × dehydration % × 1000 mL, divided over the chosen replacement interval."
    )
}
