package com.pathogenguide.app

import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

// Bedside tab (v43). Part 2a carries the reference content that used to live in the Procedures tab;
// the interactive bedside tools (acid-base interpreter, fluid planner, paediatric pack) land in Part 2b.
// The four procedure texts below are reproduced WORD FOR WORD from the v42 Procedures tab. Do not edit
// them here: they are existing clinical reference text, not new content.

private class ProcedureNote(val head: String, val sub: String, val details: String)

private val PROCEDURE_NOTES = listOf(
    ProcedureNote(
        "Vascular access", "Peripheral IV / IO preparation",
        "Confirm indication, patient identity, allergies, site and equipment. Use aseptic non-touch technique. Select an appropriate device and site, secure and label access, document attempts and reassess for infiltration, extravasation or infection. Intraosseous access is for emergency use when indicated and requires training and local protocol."
    ),
    ProcedureNote(
        "Lumbar puncture", "Pre-procedure safety",
        "Confirm indication and consent; assess contraindications including cardiorespiratory instability, local infection and features requiring neuroimaging before LP. Review bleeding risk/anticoagulants. Record baseline neurology, use aseptic technique, collect correctly labelled tubes and monitor after the procedure. Follow age-specific and local protocols."
    ),
    ProcedureNote(
        "Pleural aspiration / chest drain", "Preparation and monitoring",
        "Confirm side and indication with imaging/ultrasound where appropriate, consent, coagulation/anticoagulant review and monitoring. Use trained operators, sterile technique and local procedural guidance. Reassess symptoms, observations and imaging as indicated; recognise bleeding, organ injury, infection and re-expansion pulmonary oedema."
    ),
    ProcedureNote(
        "Blood transfusion", "Bedside safety",
        "Verify prescription, consent, patient identity, compatibility documentation and product details with the required independent check. Record baseline observations, monitor according to policy and stop transfusion immediately if a reaction is suspected; maintain IV access and follow the transfusion reaction protocol."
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
        text = "Reference notes you can open at the bedside. Interactive bedside calculators are added in the next update."
        textSize = ts(TypeScale.SP_BODY_SM)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        setPadding(0, 0, 0, dp(12))
    })

    val shell = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(cardBg(), lineColor(), 16)
        elevation = dp(1).toFloat()
        setPadding(dp(15), dp(12), dp(15), dp(13))
    }
    val head = TextView(this).apply {
        text = "Procedure notes  ▸"
        textSize = ts(TypeScale.SP_UI)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(primary())
        minHeight = dp(40)
        gravity = Gravity.CENTER_VERTICAL
        isClickable = true
    }
    val sub = TextView(this).apply {
        text = "Vascular access · lumbar puncture · pleural aspiration and chest drain · blood transfusion"
        textSize = ts(TypeScale.SP_CAPTION)
        setTextColor(muted())
        setLineSpacing(0f, 1.22f)
    }
    val panel = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        visibility = View.GONE
        setPadding(0, dp(8), 0, 0)
    }
    PROCEDURE_NOTES.forEach { note ->
        panel.addView(TextView(this).apply {
            text = note.head
            textSize = ts(TypeScale.SP_BODY_MD)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(fg())
            setPadding(0, dp(10), 0, 0)
        })
        panel.addView(TextView(this).apply {
            text = note.sub
            textSize = ts(TypeScale.SP_LABEL)
            setTextColor(primary())
            setPadding(0, dp(3), 0, dp(6))
        })
        panel.addView(TextView(this).apply {
            text = note.details
            textSize = ts(TypeScale.SP_BODY_SM)
            setTextColor(fg())
            setLineSpacing(0f, 1.28f)
            setTextIsSelectable(true)
        })
    }
    head.setOnClickListener {
        val open = panel.visibility != View.VISIBLE
        panel.visibility = if (open) View.VISIBLE else View.GONE
        head.text = "Procedure notes  " + if (open) "▾" else "▸"
    }
    shell.addView(head)
    shell.addView(sub)
    shell.addView(panel)
    body.addView(shell, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })

    body.addView(TextView(this).apply {
        text = "These notes are preparation and safety reminders only. Follow your local procedural protocol and supervision requirements."
        textSize = ts(TypeScale.SP_CAPTION)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
    })
}
