package com.omnipath.app.clinical_tools

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

// Bedside tab (iteration #16): emergency quick-reference only. The ABG/VBG interpreter and the
// fluid planner moved to Calculators, where they are searchable calculator cards; the old
// procedure notes were removed. What remains is what is actually reached for at the bedside:
// ABCDE, vital-sign ranges, escalation triggers and a handover structure. All reference values
// are marked needs-review: confirm against your local observation chart and escalation policy.
// No drug doses are stated here — doses live on the drug pages and in the Dosing tab.

private class QuickRef(
    val title: String,
    val subtitle: String,
    val rows: List<Pair<String, String>>,
    val topics: List<String>
)

private val BEDSIDE_QUICK_REFS = listOf(
    QuickRef(
        "ABCDE assessment",
        "Work through in order; treat each life-threatening problem before moving on, then reassess.",
        listOf(
            "A — Airway" to "Patent? Voice, stridor, obstruction, vomit/blood. Open, suction, adjuncts and call for airway help early if threatened.",
            "B — Breathing" to "Rate, SpO₂, chest movement, trachea, percussion, auscultation. Oxygen to target saturation; ventilate if inadequate.",
            "C — Circulation" to "Pulse, BP, capillary refill, temperature of peripheries, bleeding. IV/IO access, bloods, ECG monitoring, treat shock cause.",
            "D — Disability" to "AVPU/GCS, pupils, glucose, temperature. Treat hypoglycaemia; consider reversible causes (drugs, seizures, sepsis).",
            "E — Exposure" to "Full exposure with dignity: rash, bleeding, abdomen, legs, lines/drains, environment. Keep warm; review charts and history."
        ),
        listOf("Sepsis", "Hypovolaemic shock", "Anaphylaxis")
    ),
    QuickRef(
        "Adult vital-sign ranges",
        "Typical resting ranges. A single value matters less than the trend and the patient.",
        listOf(
            "Respiratory rate" to "12–20 /min",
            "SpO₂ (air)" to "94–98% (88–92% if a clinician set that target)",
            "Heart rate" to "60–100 /min",
            "Systolic BP" to "100–140 mmHg (interpret with baseline and perfusion)",
            "Temperature" to "36.1–38.0 °C",
            "Capillary refill" to "< 2 seconds",
            "Blood glucose" to "4–7 mmol/L fasting; treat < 4 mmol/L as hypoglycaemia",
            "Consciousness" to "Alert; new confusion/agitation is a red flag"
        ),
        listOf("Sepsis", "Heart failure", "Chronic obstructive pulmonary disease")
    ),
    QuickRef(
        "Paediatric vital-sign ranges",
        "Approximate ranges by age; use your local paediatric observation chart for scoring.",
        listOf(
            "Infant (<1 y)" to "HR 100–160 · RR 30–60 · systolic BP 70–90",
            "Toddler (1–2 y)" to "HR 90–150 · RR 24–40 · systolic BP 80–95",
            "Pre-school (2–5 y)" to "HR 80–140 · RR 22–34 · systolic BP 80–100",
            "School age (6–12 y)" to "HR 70–120 · RR 18–30 · systolic BP 90–110",
            "Adolescent (>12 y)" to "HR 60–100 · RR 12–20 · systolic BP 100–120",
            "Any age" to "SpO₂ 94–98% on air · capillary refill < 2 s · glucose ≥ 4 mmol/L"
        ),
        listOf("Bronchiolitis", "Croup", "Acute gastroenteritis with dehydration")
    ),
    QuickRef(
        "Escalate now — red flags",
        "Any one of these warrants urgent senior / critical-care review, whatever the score says.",
        listOf(
            "Airway" to "Stridor, drooling, inability to speak, falling GCS with airway risk",
            "Breathing" to "SpO₂ < 92% despite oxygen, RR ≥ 30 or ≤ 8, silent chest, exhaustion",
            "Circulation" to "Systolic BP < 90 mmHg, HR > 130 or < 40, chest pain with instability, uncontrolled bleeding",
            "Disability" to "GCS drop ≥ 2, new focal neurology, prolonged seizure, glucose < 4 mmol/L not correcting",
            "Other" to "Anuria, severe pain out of proportion, rapidly spreading rash/purpura, clinician or family concern"
        ),
        listOf("Sepsis", "Myocardial infarction", "Focal cerebral ischemia")
    ),
    QuickRef(
        "Sepsis — first hour",
        "Suspect sepsis with infection plus organ dysfunction; do not wait for a score to act.",
        listOf(
            "Recognise" to "Infection suspected + raised early-warning score, lactate, confusion, oliguria or mottling",
            "Measure" to "Lactate, blood cultures before antibiotics if no delay, urine output, full observations",
            "Treat" to "Oxygen to target, IV antibiotics and fluids per local sepsis policy and the drug pages — doses are not stated here",
            "Reassess" to "Repeat lactate and observations; escalate if not improving or if source control is needed"
        ),
        listOf("Sepsis", "Acute kidney injury", "Community-acquired bacterial pneumonia")
    ),
    QuickRef(
        "SBAR handover",
        "Structure every escalation and referral the same way.",
        listOf(
            "S — Situation" to "Who you are, where, patient, and the immediate problem in one sentence",
            "B — Background" to "Admission reason, relevant history, treatment so far",
            "A — Assessment" to "Current ABCDE, observations and trend, what you think is happening",
            "R — Recommendation" to "Exactly what you need: review now, advice, transfer, or a specific decision"
        ),
        listOf("Sepsis", "Heart failure")
    )
)

internal fun MainActivity.fillBedsideTool(body: LinearLayout) {
    body.addView(TextView(this).apply {
        text = "Bedside"
        textSize = ts(TypeScale.SP_ITEM_LG)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        setPadding(0, 0, 0, dp(6))
    })
    body.addView(TextView(this).apply {
        text = "Emergency quick-reference: ABCDE, vital-sign ranges, red flags and handover. " +
            "The ABG/VBG interpreter and fluid planner are now in Calculators. " +
            "Reference values are needs-review — confirm against your local observation chart and escalation policy."
        textSize = ts(TypeScale.SP_BODY_SM)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        setPadding(0, 0, 0, dp(12))
    })

    BEDSIDE_QUICK_REFS.forEach { ref -> addQuickRefCard(body, ref) }

    body.addView(TextView(this).apply {
        text = "Needs-review reference only. This tab states no drug doses; check the drug page, the Dosing tab and local policy before prescribing."
        textSize = ts(TypeScale.SP_LABEL)
        setTextColor(dottedColor())
        setLineSpacing(0f, 1.25f)
        setPadding(dp(4), dp(2), dp(4), dp(12))
    })
}

private fun MainActivity.addQuickRefCard(parent: LinearLayout, ref: QuickRef) {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(cardBg(), lineColor(), 16)
        elevation = dp(1).toFloat()
        setPadding(dp(15), dp(13), dp(15), dp(14))
    }
    val headRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
    headRow.addView(TextView(this).apply {
        text = ref.title
        textSize = ts(TypeScale.SP_UI)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(primary())
    }, LinearLayout.LayoutParams(0, -2, 1f))
    headRow.addView(TextView(this).apply {
        text = "needs-review"
        textSize = ts(TypeScale.SP_CAPTION)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(dottedColor())
        background = roundedBtn(surfaceSoft(), blend(lineColor(), dottedColor(), 0.45f), 99)
        setPadding(dp(9), dp(3), dp(9), dp(3))
    })
    card.addView(headRow)
    card.addView(TextView(this).apply {
        text = ref.subtitle
        textSize = ts(TypeScale.SP_LABEL)
        setTextColor(muted())
        setLineSpacing(0f, 1.22f)
        setPadding(0, dp(4), 0, dp(8))
    })
    ref.rows.forEach { (label, value) ->
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(TextView(this).apply {
            text = label
            textSize = ts(TypeScale.SP_BODY_SM)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(primary())
            setLineSpacing(0f, 1.22f)
            setPadding(0, dp(5), dp(10), dp(5))
        }, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(TextView(this).apply {
            text = value
            textSize = ts(TypeScale.SP_BODY_SM)
            setTextColor(fg())
            setLineSpacing(0f, 1.25f)
            setPadding(0, dp(5), 0, dp(5))
            setTextIsSelectable(true)
        }, LinearLayout.LayoutParams(0, -2, 1.6f))
        card.addView(row)
    }
    addRelatedTopicChips(card, ref.topics)
    parent.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })
}
