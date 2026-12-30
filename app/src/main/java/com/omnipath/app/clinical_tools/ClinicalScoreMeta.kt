package com.omnipath.app.clinical_tools

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

// v43 score metadata layer. The UI appends this to every score's formula drawer.
// Explicit bands are provided for high-use scores whose boundaries are tested below.
// Other scores still get provenance/caution fallback from scoreMetaFor(), so every card has a
// provenance and do-not-use note without rewriting all 155 score constructors in one risky diff.

internal data class ScoreBand(val minInclusive: Double, val label: String, val action: String)

internal data class ScoreMeta(
    val provenance: String,
    val bands: List<ScoreBand>,
    val doNotUseWhen: List<String>
)

internal fun bandForValue(bands: List<ScoreBand>, value: Double): ScoreBand? =
    bands.sortedByDescending { it.minInclusive }.firstOrNull { value >= it.minInclusive }

private val explicitScoreMeta = mapOf(
    "NEWS2" to ScoreMeta(
        "Royal College of Physicians NEWS2 adult early-warning score; predicts clinical deterioration and need for escalation, not a diagnosis.",
        listOf(
            ScoreBand(7.0, "High clinical risk", "Emergency assessment and response by a critical-care competent team."),
            ScoreBand(5.0, "Medium clinical risk", "Urgent clinician review competent in acute illness."),
            ScoreBand(1.0, "Low clinical risk", "Ward-based response and observation frequency per local policy."),
            ScoreBand(0.0, "Routine monitoring", "Minimum observation frequency per local policy.")
        ),
        listOf("Do not use as a diagnosis.", "Do not use Scale 2 oxygen saturations unless a clinician has selected a target of 88–92%.", "Do not ignore clinical concern because the score is low.")
    ),
    "qSOFA" to ScoreMeta(
        "Sepsis-3 bedside prompt associated with poor outcome in suspected infection; not a sepsis definition.",
        listOf(
            ScoreBand(2.0, "Higher risk", "Assess for organ dysfunction, lactate and sepsis pathway escalation."),
            ScoreBand(0.0, "Lower score", "Sepsis is not excluded; repeat observations and assess source/organ dysfunction.")
        ),
        listOf("Do not use to rule out sepsis.", "Do not delay treatment while calculating.")
    ),
    "MEWS" to ScoreMeta(
        "Modified Early Warning Score for ward deterioration; local charts vary.",
        listOf(
            ScoreBand(5.0, "High risk", "Urgent senior review; associated with higher ICU admission and mortality."),
            ScoreBand(3.0, "Raised", "Increase observation frequency and request clinical review."),
            ScoreBand(0.0, "Low", "Routine monitoring per local policy.")
        ),
        listOf("Do not substitute for your hospital's escalation chart.", "Do not use in children or pregnancy unless the local chart permits it.")
    ),
    "PERC rule" to ScoreMeta(
        "Pulmonary Embolism Rule-out Criteria for patients with low pre-test probability of PE.",
        listOf(
            ScoreBand(1.0, "PERC positive", "Cannot rule out PE; use Wells/Geneva and D-dimer or imaging pathway."),
            ScoreBand(0.0, "PERC negative", "In genuinely low-risk patients, PE can be excluded without D-dimer.")
        ),
        listOf("Do not apply when pre-test probability is intermediate or high.", "Do not apply when any criterion is uncertain.")
    ),
    "CURB-65" to ScoreMeta(
        "Community-acquired pneumonia mortality score; predicts mortality, not automatic admission need.",
        listOf(
            ScoreBand(3.0, "High risk", "Urgent senior assessment; consider hospital/critical-care pathway."),
            ScoreBand(2.0, "Moderate risk", "Short-stay admission or supervised outpatient care depending on context."),
            ScoreBand(0.0, "Low risk", "Outpatient care may be appropriate if no other concern.")
        ),
        listOf("Do not use in isolation to decide discharge.", "Use clinical judgement, oxygenation and comorbidity.")
    ),
    "Centor / McIsaac" to ScoreMeta(
        "Clinical prediction score for group A streptococcal pharyngitis probability.",
        listOf(
            ScoreBand(4.0, "High probability", "Consider testing and local antibiotic guidance."),
            ScoreBand(2.0, "Intermediate probability", "Consider rapid test or throat culture depending on local guidance."),
            ScoreBand(0.0, "Low probability", "Supportive care; antibiotics usually not indicated.")
        ),
        listOf("Do not use when suppurative complication or airway concern is present.", "Do not override local antimicrobial guidance.")
    )
)

internal fun scoreMetaFor(scoreName: String, caution: String): ScoreMeta =
    explicitScoreMeta[scoreName] ?: ScoreMeta(
        provenance = "Published clinical score or local-reference tool included in the offline OmniPath score library; verify against the original publication and local policy.",
        bands = emptyList(),
        doNotUseWhen = listOf(caution.ifBlank { "Do not use as the sole basis for diagnosis, discharge or treatment." })
    )

internal fun ScoreMeta.asText(): String {
    val sb = StringBuilder()
    sb.append("Provenance: ").append(provenance)
    if (bands.isNotEmpty()) {
        sb.append("\n\nStructured interpretation bands:")
        bands.sortedByDescending { it.minInclusive }.forEach {
            sb.append("\n• ≥").append(fmtScore(it.minInclusive)).append(": ").append(it.label).append(" — ").append(it.action)
        }
    }
    if (doNotUseWhen.isNotEmpty()) {
        sb.append("\n\nDo not use when:")
        doNotUseWhen.forEach { sb.append("\n• ").append(it) }
    }
    return sb.toString()
}

// Topic ↔ tool mapping moved to ClinicalToolEntityLinks.kt (M8 task 16, single source).
