package com.pathogenguide.app

import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

/**
 * Offline bedside calculators. These calculate arithmetic only; they do not prescribe or replace clinical review.
 * Fills [content] with the quick calculators (BMI, anion gap, corrections and similar).
 */
internal fun MainActivity.fillBasicCalculators(content: LinearLayout) {
    content.addView(TextView(this).apply {
        text = "Quick calculators for common bedside calculations. Enter values with the units shown."
        textSize = ts(12f)
        setTextColor(muted())
        setPadding(0, 0, 0, dp(12))
    })

    fun field(hintText: String): EditText = EditText(this).apply {
        hint = hintText
        isSingleLine = true
        textSize = ts(13f)
        setTextColor(fg())
        setHintTextColor(muted())
        inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or android.text.InputType.TYPE_NUMBER_FLAG_SIGNED
        background = roundedBtn(surfaceSoft(), lineColor(), 10)
        setPadding(dp(12), 0, dp(12), 0)
    }
    fun calculator(title: String, description: String, fields: List<Pair<String, EditText>>, calculate: (List<Double>) -> String) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(cardBg(), lineColor(), 14)
            setPadding(dp(14), dp(13), dp(14), dp(14))
        }
        card.addView(TextView(this).apply {
            text = title
            textSize = ts(15f)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(fg())
        })
        card.addView(TextView(this).apply {
            text = description
            textSize = ts(11f)
            setTextColor(muted())
            setPadding(0, dp(3), 0, dp(9))
        })
        fields.forEach { (label, edit) ->
            card.addView(TextView(this).apply {
                text = label
                textSize = ts(10f)
                setTextColor(muted())
                setPadding(0, dp(4), 0, dp(3))
            })
            card.addView(edit, LinearLayout.LayoutParams(-1, dp(42)))
        }
        val result = TextView(this).apply {
            text = "Enter values, then calculate."
            textSize = ts(12f)
            setTextColor(primary())
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(10), 0, 0)
        }
        card.addView(primaryButton("Calculate") {
            val values = fields.map { it.second.text.toString().trim().toDoubleOrNull() }
            if (values.any { it == null }) {
                result.text = "Enter a valid number in every field."
            } else {
                result.text = try { calculate(values.filterNotNull()) }
                catch (_: IllegalArgumentException) { "Check the entered values and units." }
                catch (_: Exception) { "Unable to calculate. Check the entered values." }
            }
        }.apply { layoutParams = LinearLayout.LayoutParams(-1, dp(40)).apply { topMargin = dp(10) } })
        card.addView(result)
        content.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })
    }

    val weight = field("e.g. 70")
    val height = field("e.g. 1.75")
    calculator("Body mass index (BMI)", "Weight in kg; height in metres.", listOf("Weight (kg)" to weight, "Height (m)" to height)) { v ->
        require(v[0] > 0 && v[1] > 0)
        val bmi = v[0] / (v[1] * v[1])
        String.format(Locale.US, "BMI: %.1f kg/m²", bmi)
    }

    val na = field("e.g. 140")
    val cl = field("e.g. 100")
    val hco3 = field("e.g. 24")
    calculator("Anion gap", "Na − (Cl + HCO₃). Values in mmol/L; albumin correction is not included.", listOf("Sodium (mmol/L)" to na, "Chloride (mmol/L)" to cl, "Bicarbonate (mmol/L)" to hco3)) { v ->
        require(v.all { it >= 0 })
        String.format(Locale.US, "Anion gap: %.1f mmol/L (interpret using your laboratory reference range).", v[0] - v[1] - v[2])
    }

    val calcium = field("e.g. 2.10")
    val albumin = field("e.g. 30")
    calculator("Albumin-corrected calcium", "Calcium in mmol/L; albumin in g/L. Formula: measured Ca + 0.02 × (40 − albumin).", listOf("Measured calcium (mmol/L)" to calcium, "Albumin (g/L)" to albumin)) { v ->
        require(v[0] >= 0 && v[1] > 0)
        String.format(Locale.US, "Estimated corrected calcium: %.2f mmol/L. This estimate may be unreliable in critical illness, renal disease or abnormal protein states; consider ionized calcium.", v[0] + 0.02 * (40.0 - v[1]))
    }

    val sodium = field("e.g. 130")
    val glucose = field("e.g. 300")
    calculator("Corrected sodium in hyperglycaemia", "Sodium and glucose in mg/dL for glucose. Uses +1.6 mmol/L sodium per 100 mg/dL glucose above 100.", listOf("Measured sodium (mmol/L)" to sodium, "Glucose (mg/dL)" to glucose)) { v ->
        require(v[0] >= 0 && v[1] >= 0)
        val corrected = v[0] + 1.6 * ((v[1] - 100.0) / 100.0)
        String.format(Locale.US, "Estimated corrected sodium: %.1f mmol/L. Some protocols use a larger correction at very high glucose; interpret in clinical context.", corrected)
    }

    content.addView(TextView(this).apply {
        text = "Safety: These tools perform arithmetic only. They are not validated prescribing protocols or diagnostic decision rules. Always verify units, reference ranges, patient-specific factors and current local guidance. Do not use a calculated result without clinical review."
        textSize = ts(11f)
        setTextColor(muted())
        setPadding(dp(4), dp(4), dp(4), dp(10))
    })
}
