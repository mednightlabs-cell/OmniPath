package com.pathogenguide.app

import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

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
        text = "Interactive bedside interpretation and fluid arithmetic. Results name the method used and do not replace local protocols."
        textSize = ts(TypeScale.SP_BODY_SM)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        setPadding(0, 0, 0, dp(12))
    })

    fillBloodGasTool(body)
    fillFluidPlanner(body)
    fillProcedureNotes(body)
}




private fun MainActivity.addCard(parent: LinearLayout, title: String, build: LinearLayout.() -> Unit) {
    val shell = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(cardBg(), lineColor(), 16)
        setPadding(dp(15), dp(13), dp(15), dp(14))
    }
    shell.addView(TextView(this).apply {
        text = title
        textSize = ts(TypeScale.SP_UI)
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(fg())
        setPadding(0, 0, 0, dp(8))
    })
    shell.build()
    parent.addView(shell, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })
}

private fun MainActivity.fillBloodGasTool(body: LinearLayout) {
    addCard(body, "ABG / VBG interpreter") {
        val venous = spinnerOf(listOf("ABG", "VBG"))
        addView(venous, LinearLayout.LayoutParams(-1, dp(50)))

        val row1 = LinearLayout(this@fillBloodGasTool).apply { orientation = LinearLayout.HORIZONTAL }
        val ph = numField("pH")
        val pco2 = numField("pCO₂ mmHg")
        row1.addView(ph, LinearLayout.LayoutParams(0, dp(50), 1f))
        row1.addView(pco2, LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginStart = dp(6) })
        addView(row1, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) })

        val hco3 = numField("HCO₃ mmol/L")
        addView(hco3, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(7) })

        val row2 = LinearLayout(this@fillBloodGasTool).apply { orientation = LinearLayout.HORIZONTAL }
        val na = numField("Na optional")
        val cl = numField("Cl optional")
        val alb = numField("Albumin optional")
        row2.addView(na, LinearLayout.LayoutParams(0, dp(50), 1f))
        row2.addView(cl, LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginStart = dp(6) })
        row2.addView(alb, LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginStart = dp(6) })
        addView(row2, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) })

        val panel = resultPanel()
        addView(panel.view, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })

        addView(primaryButton("Interpret") {
            val r = interpretBloodGas(
                ph.text.toString().toDoubleOrNull() ?: Double.NaN,
                pco2.text.toString().toDoubleOrNull() ?: Double.NaN,
                hco3.text.toString().toDoubleOrNull() ?: Double.NaN,
                na.text.toString().toDoubleOrNull(),
                cl.text.toString().toDoubleOrNull(),
                alb.text.toString().toDoubleOrNull(),
                venous.selectedItemPosition == 1
            )
            when (r) {
                is ToolResult.Ok -> panel.show(r.headline, r.detail, "Interpret with the patient, oxygenation, lactate and trend.", r.formula)
                is ToolResult.Error -> panel.show("Check ${r.field}", r.error.label)
            }
        }, LinearLayout.LayoutParams(-2, dp(42)).apply { topMargin = dp(10) })
    }
}

private fun MainActivity.fillFluidPlanner(body: LinearLayout) {
    addCard(body, "Fluid / electrolyte planner") {
        val w = numField("Weight kg")
        addView(w, LinearLayout.LayoutParams(-1, dp(50)))

        val row = LinearLayout(this@fillFluidPlanner).apply { orientation = LinearLayout.HORIZONTAL }
        val deficit = numField("Deficit %")
        val hours = numField("Replace over hours")
        row.addView(deficit, LinearLayout.LayoutParams(0, dp(50), 1f))
        row.addView(hours, LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginStart = dp(6) })
        addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) })

        val losses = numField("Ongoing losses mL/hour")
        addView(losses, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(7) })

        val panel = resultPanel()
        addView(panel.view, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })

        addView(primaryButton("Plan") {
            val r = planFluids(
                w.text.toString().toDoubleOrNull() ?: Double.NaN,
                deficit.text.toString().toDoubleOrNull() ?: 0.0,
                hours.text.toString().toDoubleOrNull() ?: Double.NaN,
                losses.text.toString().toDoubleOrNull() ?: 0.0
            )
            when (r) {
                is ToolResult.Ok -> panel.show(r.headline, r.detail, "Check sodium/glucose, cardiac/renal status, shock and local paediatric or adult fluid guidance.", r.formula)
                is ToolResult.Error -> panel.show("Check ${r.field}", r.error.label)
            }
        }, LinearLayout.LayoutParams(-2, dp(42)).apply { topMargin = dp(10) })
    }
}

private fun MainActivity.fillProcedureNotes(body: LinearLayout) {
    val shell = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(cardBg(), lineColor(), 16)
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
}
