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

/**
 * Calculator library with switchable units (v26-v28 content, merged into ONE reviewed file in v33).
 *
 * Previously split across ClinicalCalcLib.kt and ClinicalCalcLibExtra.kt ("lib" + a patch file),
 * merged in v33, then split by library section in the v61 Phase 1 remainder (2026-12-24):
 * ClinicalCalculatorsBase.kt (baseCalcDefs), ClinicalCalculatorsV43.kt (v43CalcDefs) and
 * ClinicalCalculatorsExtra.kt (extraCalcDefs). Pure moves: every definition keeps its exact
 * name and content, so clinicalCalcDefs below compiles unchanged.
 * Every input is converted to a canonical unit (named in the formula) before the calculation;
 * results show the formula used and a brief interpretation. Arithmetic only — not prescribing.
 */

// ═══════════ Base library (v26-v27): unit model, categories, UI cards, 40 calculators ═══════════
// Calculator library with switchable units. Every input is converted to a canonical unit (named in the formula)
// before the calculation; results show the formula used and a brief interpretation.

internal class CalcUnit(val label: String, val factor: Double = 1.0, val offset: Double = 0.0)

internal sealed class CalcInput
/** Number with a unit selector. Value is converted with value × factor + offset. */
internal class CIn(val label: String, val units: List<CalcUnit>, val def: Int = 0, val optional: Boolean = false) : CalcInput()
internal class CSel(val label: String, val options: List<Pair<String, Double>>, val def: Int = 0) : CalcInput()

internal class CalcResult(val headline: String, val detail: String)

internal class CalcDef(
    val category: String,
    val name: String,
    val purpose: String,
    val inputs: List<CalcInput>,
    val formula: String,
    val positiveOnly: Boolean = true,
    val context: String = "",
    val compute: (List<Double>) -> CalcResult
) : ClinicalToolDef {
    override val toolGroup: String get() = category
    override val toolName: String get() = name
    override val toolPurpose: String get() = purpose
    override val toolKind: TopicToolKind get() = TopicToolKind.CALCULATOR

    /**
     * Clinical context shown on the card and appended to the result (M8 task 14).
     * Explicit [context] wins; high-use calculators are populated in
     * [calculatorContextOverrides]; anything else falls back to a default derived
     * from purpose + category so no calculator regresses to a blank context.
     * All context text is needs-review until clinically verified.
     */
    val clinicalContext: String
        get() = context.ifBlank {
            calculatorContextOverrides[name]
                ?: "$purpose ($category). Arithmetic only: confirm the inputs, units and result against your local protocol before acting."
        }
}

/**
 * High-use calculator context (renal, acid-base, QTc, fluids), populated first for
 * M8 task 14. Each line restates only what the calculator's existing in-app formula
 * and result detail already say (its source), with no new population or do-not-use
 * claims added; rendered under a needs-review label until clinically verified.
 */
internal val calculatorContextOverrides: Map<String, String> = mapOf(
    // Renal
    "CKD-EPI eGFR (2021)" to "Race-free estimated GFR from age, sex and serum creatinine (CKD-EPI 2021 equation shown in the formula). An estimate, not a measured clearance.",
    "Cockcroft-Gault creatinine clearance" to "Estimates creatinine clearance for drug dosing from age, selected weight, sex and serum creatinine; the weight choice used is stated in the result.",
    "Creatinine clearance (timed urine)" to "Measured clearance from a timed urine collection; the result detail notes it overestimates GFR because creatinine is also secreted, and that collection completeness should be checked.",
    "Bedside Schwartz eGFR (children)" to "Kidney function estimate in children; the result detail states its validated age range and that it is not valid in acute kidney injury.",
    "Fractional excretion of sodium (FENa)" to "Used to distinguish pre-renal from intrinsic acute kidney injury; the result detail notes it is unreliable on diuretics or in chronic kidney disease.",
    "Fractional excretion of urea (FEUrea)" to "Used to distinguish pre-renal from intrinsic acute kidney injury, including when diuretics make FENa unreliable.",
    // Fluids
    "Fluid / electrolyte planner" to "Plans maintenance plus deficit replacement plus ongoing losses; the result detail prompts checking sodium/glucose, cardiac/renal status, shock and local fluid guidance.",
    "Holliday-Segar maintenance fluids" to "Maintenance fluid volume by weight (4-2-1 hourly / 100-50-20 daily); maintenance only, adjusted for losses and the clinical state as the result detail states.",
    "Parkland burn formula" to "Fluid resuscitation estimate in burns from weight and %TBSA burned, split over the first 8 h and next 16 h from the time of injury; titrated as the result detail states.",
    "Dehydration fluid deficit (children)" to "Fluid deficit and maintenance from percent dehydration in children, replaced in addition to maintenance and ongoing losses as the result detail states.",
    "IV drip rate" to "Drops per minute and mL per hour for a gravity infusion; arithmetic for the prescribed volume and time only.",
    // Acid-base & electrolytes
    "ABG / VBG interpreter" to "Primary disorder, expected compensation and anion gap from a blood gas; the result detail prompts interpreting with the patient, oxygenation, lactate and trend.",
    "Anion gap (with albumin correction)" to "Classifies metabolic acidosis by anion gap, with optional albumin correction; a normal gap does not exclude acidosis, as the result detail states.",
    "Winter's formula and delta ratio" to "Expected respiratory compensation and mixed disorders in metabolic acidosis, from bicarbonate with optional PaCO2 and anion gap.",
    "Urine anion gap" to "Distinguishes gastrointestinal bicarbonate loss from renal tubular acidosis in a normal anion-gap metabolic acidosis, with the reliability limits stated in the result detail.",
    "Bicarbonate deficit" to "Estimated bicarbonate needed to reach a target; the result detail prompts treating the cause first and reserving bicarbonate for severe acidaemia.",
    "Henderson-Hasselbalch pH" to "pH calculated from bicarbonate and pCO2; a large mismatch with the measured pH suggests a sampling or transcription error, as the result detail states.",
    "Corrected calcium" to "Calcium adjusted for albumin; the result detail notes it is unreliable in critical illness, acid-base disorders and extremes of albumin, where ionised calcium should be measured.",
    "Corrected sodium (hyperglycaemia)" to "Sodium adjusted for glucose, with the Katz or Hillier correction factor selectable; hyperglycaemia dilutes sodium as the result detail states.",
    "Sodium correction / deficit" to "Planned sodium rise with a correction-rate ceiling (8 mmol/L/24 h, or 6 if high risk) as stated in the formula; the planned rise is capped, not just calculated.",
    "Sodium deficit (hyponatraemia)" to "Sodium needed to reach a target concentration; the result detail states the 24 h correction ceiling and recheck interval.",
    "Sodium change per litre (Adrogué-Madias)" to "Predicts the sodium response to one litre of a chosen infusate; the estimate ignores ongoing losses, as the result detail states.",
    "Free water deficit" to "Hypernatraemia replacement volume from weight, serum sodium and total body water fraction, replaced over the period and rate stated in the result detail.",
    "Serum osmolality and osmolar gap" to "Calculated osmolality and, with a measured value, the osmolar gap used when unmeasured osmoles such as toxic alcohols are considered.",
    // QTc
    "Corrected QT interval (QTc)" to "QT interval corrected for heart rate (Bazett and Fridericia shown); correction formulae differ at high heart rates, so compare both values in the result."
)

internal fun u(label: String, factor: Double = 1.0, offset: Double = 0.0) = CalcUnit(label, factor, offset)
internal fun r(x: Double, d: Int = 1): String = String.format(Locale.US, "%.${d}f", x)

// Unit sets (first entry is the canonical unit)
internal val U_KG = listOf(u("kg"), u("lb", 0.45359237), u("g", 0.001))
internal val U_CM = listOf(u("cm"), u("m", 100.0), u("in", 2.54), u("ft", 30.48))
internal val U_CREAT = listOf(u("mg/dL"), u("µmol/L", 1 / 88.4))
internal val U_GLU = listOf(u("mg/dL"), u("mmol/L", 18.016))
internal val U_BUN = listOf(u("BUN mg/dL"), u("urea mmol/L", 2.801), u("urea mg/dL", 0.4667))
internal val U_UREA = listOf(u("mg/dL"), u("mmol/L", 6.006))
internal val U_MMOL = listOf(u("mmol/L"), u("mEq/L"))
internal val U_CA = listOf(u("mg/dL"), u("mmol/L", 4.008), u("mEq/L", 2.004))
internal val U_ALB = listOf(u("g/dL"), u("g/L", 0.1), u("mg/dL", 0.001))
internal val U_BILI = listOf(u("mg/dL"), u("µmol/L", 1 / 17.104))
internal val U_CHOL = listOf(u("mg/dL"), u("mmol/L", 38.67))
internal val U_TG = listOf(u("mg/dL"), u("mmol/L", 88.57))
internal val U_INS = listOf(u("µIU/mL"), u("mIU/L"), u("pmol/L", 1 / 6.945))
internal val U_HB = listOf(u("g/dL"), u("g/L", 0.1), u("mmol/L", 1.6114))
internal val U_CELLS = listOf(u("×10⁹/L"), u("×10³/µL"), u("/µL", 0.001))
internal val U_ENZ = listOf(u("U/L"), u("IU/L"), u("µkat/L", 60.0))
internal val U_PRESS = listOf(u("mmHg"), u("kPa", 7.50062), u("cmH₂O", 0.735559))
internal val U_TEMP = listOf(u("°C"), u("°F", 5.0 / 9.0, -160.0 / 9.0))
internal val U_VOL = listOf(u("mL"), u("L", 1000.0), u("dL", 100.0))
internal val U_PCT = listOf(u("%"), u("fraction", 100.0))
internal val U_MS = listOf(u("ms"), u("s", 1000.0))
internal val U_IRON = listOf(u("µg/dL"), u("µmol/L", 5.587))
internal val U_HOURS = listOf(u("hours"), u("minutes", 1.0 / 60.0))
internal val U_YEARS = listOf(u("years"), u("months", 1.0 / 12.0))
internal val U_ETOH = listOf(u("mg/dL"), u("mmol/L", 4.6))
internal val U_URIC = listOf(u("mg/dL"), u("µmol/L", 1 / 59.48))
internal val U_LACT = listOf(u("mmol/L"), u("mg/dL", 1 / 9.008))
internal val U_ONLY_BPM = listOf(u("bpm"))
internal val U_ONLY_MIN = listOf(u("breaths/min"))
internal val U_ONLY_SEC = listOf(u("seconds"))
internal val U_ONLY_M2 = listOf(u("m²"))
internal val U_ONLY_LMIN = listOf(u("L/min"))
internal val U_ONLY_PCT = listOf(u("%"))
internal val U_ONLY_FL = listOf(u("fL"))
internal val U_ONLY_RBC = listOf(u("×10¹²/L"))
internal val U_ONLY_BMI = listOf(u("kg/m²"))
internal val U_ONLY_MOSM = listOf(u("mOsm/kg"))
internal val U_ONLY_MGDL = listOf(u("mg/dL"))
internal val U_ONLY_MMHG = listOf(u("mmHg"))
internal val U_ONLY_MMOLL = listOf(u("mmol/L"))
internal val U_ONLY_UL = listOf(u("U/L"))
internal val U_ONLY_MG = listOf(u("mg"))

internal val STEROIDS = listOf(
    "Hydrocortisone" to 20.0, "Cortisone" to 25.0, "Prednisone" to 5.0, "Prednisolone" to 5.0,
    "Methylprednisolone" to 4.0, "Triamcinolone" to 4.0, "Dexamethasone" to 0.75, "Betamethasone" to 0.6
)

internal fun converter(name: String, purpose: String, units: List<CalcUnit>, note: String, positive: Boolean = true) = CalcDef(
    "Unit converters", name, purpose, listOf(CIn("Value", units)),
    "Value in each unit = (canonical value − offset) ÷ factor; conversion factors: " + units.joinToString("; ") { "1 ${it.label} = ${fmtVal(it.factor)} ${units[0].label}" },
    positive
) { v ->
    val parts = units.joinToString("  =  ") { "${fmtVal((v[0] - it.offset) / it.factor)} ${it.label}" }
    CalcResult(parts, note)
}


internal val clinicalCalcDefs: List<CalcDef> by lazy {
    v43CalcDefs + (baseCalcDefs + extraCalcDefs).filterNot { it.name in V43_REPLACED_CALCS }
}

internal val clinicalCalcCategories = listOf(
    "Body & nutrition", "Renal & fluids", "Acid-base & electrolytes", "Cardiovascular", "Respiratory & oxygen",
    "Liver & GI", "Metabolic & lipids", "Haematology", "Drugs & dosing", "Obstetrics & paediatrics", "Unit converters"
)

/** Draws one collapsible calculator card; inputs are built on first open. */
internal fun MainActivity.addCalcCard(parent: LinearLayout, def: CalcDef) = addToolCard(
    parent, def.name, def.purpose,
    inputs = { body, readers, resetters ->
        body.addView(sectionLabel("Clinical context · needs review"))
        body.addView(TextView(this).apply {
            text = def.clinicalContext
            textSize = ts(TypeScale.SP_BODY_SM)
            setTextColor(muted())
            setLineSpacing(0f, 1.25f)
            setPadding(0, 0, 0, dp(4))
        })
        def.inputs.forEach { input ->
            when (input) {
                is CIn -> {
                    val field: EditText = numField(if (input.units.size == 1) "${input.label} (${input.units[0].label})" else input.label)
                    val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
                    row.addView(field, LinearLayout.LayoutParams(0, dp(50), 1.3f))
                    var spin: Spinner? = null
                    if (input.units.size > 1) {
                        val sp = spinnerOf(input.units.map { it.label }, input.def)
                        row.addView(sp, LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginStart = dp(8) })
                        spin = sp
                    }
                    body.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
                    readers.add {
                        val raw = field.text.toString().toDoubleOrNull()
                        if (raw == null) Double.NaN else {
                            val unit = input.units[spin?.selectedItemPosition ?: 0]
                            raw * unit.factor + unit.offset
                        }
                    }
                    resetters.add { field.setText(""); spin?.setSelection(input.def) }
                }
                is CSel -> {
                    body.addView(sectionLabel(input.label))
                    val spin: Spinner = spinnerOf(input.options.map { it.first }, input.def)
                    body.addView(spin, LinearLayout.LayoutParams(-1, dp(50)))
                    readers.add { input.options[spin.selectedItemPosition].second }
                    resetters.add { spin.setSelection(input.def) }
                }
            }
        }
        addRelatedTopics(body, def.name, def.category, TopicToolKind.CALCULATOR)
    },
    calculate = { values, panel ->
        val missing = def.inputs.indices.any { i -> val inp = def.inputs[i]; inp is CIn && !inp.optional && values[i].isNaN() }
        val invalid = def.positiveOnly && def.inputs.indices.any { i -> val inp = def.inputs[i]; inp is CIn && !values[i].isNaN() && values[i] <= 0 }
        when {
            missing -> panel.show("Enter every required value", "Fields marked optional can be left blank.", "", def.formula)
            invalid -> panel.show("Values must be greater than zero", "", "", def.formula)
            else -> {
                val res = def.compute(values)
                panel.show(res.headline, res.detail + "\n\nClinical context (needs review): " + def.clinicalContext, "Reference support only; confirm against your local protocol.", def.formula)
            }
        }
    }
)

/** Fills the Calculators tab: search, category chips and the calculator cards. */
internal fun MainActivity.fillCalculators(body: LinearLayout, category: String?, query: String, reopen: (String?, String) -> Unit) = fillToolList(
    body, "calculator",
    "${ClinicalCalculators.definitions.size} calculators. Choose the unit for each value; the result, a brief interpretation and the formula appear below the button.",
    ClinicalCalculators, category, query, reopen, { cards, def -> addCalcCard(cards, def) }
)

// ═══════════ Extension (v28): 20 additional calculators ═══════════

// Calculator library extension (v28): 20 additional calculators with switchable units. Each input is converted to the
// canonical unit named in the formula before the calculation; every result shows a brief interpretation and the formula.

