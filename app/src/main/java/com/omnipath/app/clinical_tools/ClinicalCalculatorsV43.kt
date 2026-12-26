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

// v43 corrected calculators, split out of ClinicalCalculators.kt in the v61 Phase 1
// remainder (pure move, names and content unchanged).

internal val V43_REPLACED_CALCS = setOf(
    "Cockcroft-Gault creatinine clearance",
    "CKD-EPI eGFR (2021)",
    "Corrected QT interval (QTc)",
    "Sodium correction / deficit"
)

internal val v43CalcDefs: List<CalcDef> = listOf(
    // ABG/VBG and fluid planning moved here from the Bedside tab (iteration #16): they are
    // calculators, so they belong with search, category chips and the other calculators.
    CalcDef(
        "Acid-base & electrolytes", "ABG / VBG interpreter", "Primary disorder, expected compensation and anion gap",
        listOf(
            CSel("Sample", listOf("ABG" to 0.0, "VBG" to 1.0)),
            CIn("pH", listOf(u("pH units"))),
            CIn("pCO₂", U_ONLY_MMHG),
            CIn("HCO₃", U_ONLY_MMOLL),
            CIn("Sodium (optional)", U_ONLY_MMOLL, optional = true),
            CIn("Chloride (optional)", U_ONLY_MMOLL, optional = true),
            CIn("Albumin (optional)", U_ALB, optional = true)
        ),
        "pH defines acid/alkalaemia. Winter: expected pCO₂ = 1.5 × HCO₃ + 8 ±2 in metabolic acidosis. Anion gap = Na − Cl − HCO₃; albumin correction adds 2.5 × (4 − albumin g/dL)."
    ) { v ->
        fun opt(x: Double): Double? = if (x.isNaN()) null else x
        when (val r = interpretBloodGas(v[1], v[2], v[3], opt(v[4]), opt(v[5]), opt(v[6]), v[0] == 1.0)) {
            is ToolResult.Ok -> CalcResult(r.headline, r.detail + " Interpret with the patient, oxygenation, lactate and trend.")
            is ToolResult.Error -> CalcResult("Check ${r.field}", r.error.label)
        }
    },
    CalcDef(
        "Renal & fluids", "Fluid / electrolyte planner", "Maintenance + deficit replacement + ongoing losses",
        listOf(
            CIn("Weight", U_KG),
            CIn("Deficit (optional)", U_ONLY_PCT, optional = true),
            CIn("Replace deficit over", U_HOURS),
            CIn("Ongoing losses (optional)", listOf(u("mL/hour")), optional = true)
        ),
        "Maintenance: 100/50/20 mL/kg/day and 4-2-1 mL/kg/hour. Deficit = weight × dehydration % × 1000 mL, divided over the chosen replacement interval."
    ) { v ->
        fun opt0(x: Double): Double = if (x.isNaN()) 0.0 else x
        when (val r = planFluids(v[0], opt0(v[1]), v[2], opt0(v[3]))) {
            is ToolResult.Ok -> CalcResult(r.headline, r.detail + " Check sodium/glucose, cardiac/renal status, shock and local paediatric or adult fluid guidance.")
            is ToolResult.Error -> CalcResult("Check ${r.field}", r.error.label)
        }
    },
    CalcDef(
        "Renal & fluids", "CKD-EPI eGFR (2021)", "Race-free estimated GFR",
        listOf(
            CIn("Age", U_YEARS),
            CSel("Sex", listOf("Male" to 0.0, "Female" to 1.0)),
            CIn("Serum creatinine", U_CREAT)
        ),
        "CKD-EPI 2021 race-free equation. κ 0.7 female / 0.9 male; α −0.241 female / −0.302 male."
    ) { v ->
        when (val r = egfrCkdEpi2021(v[0], v[2], v[1] == 1.0)) {
            is ToolResult.Ok -> CalcResult(r.headline, r.detail)
            is ToolResult.Error -> CalcResult("Check ${r.field}", r.error.label)
        }
    },
    CalcDef(
        "Renal & fluids", "Cockcroft-Gault creatinine clearance", "Estimate CrCl for drug dosing",
        listOf(
            CIn("Age", U_YEARS),
            CIn("Selected weight", U_KG),
            CSel("Sex", listOf("Male" to 0.0, "Female" to 1.0)),
            CSel("Weight choice", listOf("Actual body weight" to 0.0, "Ideal body weight" to 1.0, "Adjusted body weight" to 2.0)),
            CIn("Serum creatinine", U_CREAT)
        ),
        "CrCl = (140 − age) × selected weight ÷ (72 × creatinine), ×0.85 if female. The selected weight choice is stated in the result."
    ) { v ->
        val sex = if (v[2] == 1.0) CgSex.FEMALE else CgSex.MALE
        val choice = when (v[3].toInt()) {
            1 -> CgWeightChoice.IDEAL
            2 -> CgWeightChoice.ADJUSTED
            else -> CgWeightChoice.ACTUAL
        }
        when (val r = cockcroftGault(v[0], v[1], sex, v[4], choice)) {
            is ToolResult.Ok -> CalcResult(r.headline, r.detail)
            is ToolResult.Error -> CalcResult("Check ${r.field}", r.error.label)
        }
    },
    CalcDef(
        "Cardiovascular", "Corrected QT interval (QTc)", "QT correction with Bazett and Fridericia",
        listOf(CIn("QT interval", U_MS), CIn("Heart rate", U_ONLY_BPM)),
        "RR = 60 ÷ heart rate. Bazett QTc = QT ÷ √RR. Fridericia QTc = QT ÷ RR^(1/3)."
    ) { v ->
        when (val r = qtcBazettFridericia(v[0], v[1])) {
            is ToolResult.Ok -> CalcResult(r.headline, r.detail)
            is ToolResult.Error -> CalcResult("Check ${r.field}", r.error.label)
        }
    },
    CalcDef(
        "Renal & fluids", "Sodium correction / deficit", "Planned sodium rise with correction-rate ceiling",
        listOf(
            CIn("Current sodium", U_ONLY_MMOLL),
            CIn("Target sodium in 24 h", U_ONLY_MMOLL),
            CIn("Weight", U_KG),
            CSel("Sex", listOf("Male" to 0.0, "Female" to 1.0)),
            CSel("Risk", listOf("Standard risk: max 8 mmol/L/24 h" to 0.0, "High ODS risk: max 6 mmol/L/24 h" to 1.0))
        ),
        "TBW ≈ weight ×0.6 male or ×0.5 female. Deficit = TBW × planned rise. Planned rise is capped at 8 mmol/L/24 h, or 6 mmol/L/24 h for high-risk patients."
    ) { v ->
        val risk = if (v[4] == 1.0) SodiumRisk.HIGH else SodiumRisk.STANDARD
        when (val r = sodiumCorrectionPlan(v[0], v[1], v[2], v[3] == 1.0, risk)) {
            is ToolResult.Ok -> CalcResult(r.headline, r.detail)
            is ToolResult.Error -> CalcResult("Check ${r.field}", r.error.label)
        }
    }
)

