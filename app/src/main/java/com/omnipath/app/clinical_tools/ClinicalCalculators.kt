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
    val compute: (List<Double>) -> CalcResult
) : ClinicalToolDef {
    override val toolGroup: String get() = category
    override val toolName: String get() = name
    override val toolPurpose: String get() = purpose
}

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
                panel.show(res.headline, res.detail, "Reference support only; confirm against your local protocol.", def.formula)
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

