package com.omnipath.app.features

/**
 * Human sign-off display gate (Ahmed's decision, Gotei 13 seq 1953).
 *
 * The Krabbe disease record carries a routine-vaccines caution in its stored
 * red-flags text. No named human has signed that caution off, and the
 * needs-review label alone does not hide it, so it must not show in
 * patient-facing views until a named human signs it. This is a temporary
 * display suppression only: the stored warning text stays in the data
 * untouched, and recording a named sign-off owner below restores display.
 * No owner name is invented here — [KRABBE_VACCINE_WARNING_SIGN_OFF_OWNER]
 * stays null until a real named human signs.
 */
internal const val KRABBE_ENTITY_ID = "CON:krabbe-disease"

/** Named human who signed off the Krabbe vaccine warning; null while unsigned. */
internal val KRABBE_VACCINE_WARNING_SIGN_OFF_OWNER: String? = null

internal val krabbeVaccineWarningSignedOff: Boolean
    get() = !KRABBE_VACCINE_WARNING_SIGN_OFF_OWNER.isNullOrBlank()

// The stored caution clause, in its stored forms: a trailing clause after a
// semicolon ("; the source also warns routine vaccines can speed
// progression."), a standalone sentence, or a bare lane/title fragment
// ("Routine vaccines can speed progression"). Only text that ties vaccines
// to progression is removed; the rest of the red-flags text is kept.
private val KRABBE_VACCINE_CLAUSE = Regex(
    "(?i)[;,.]?\\s*[^.;\\n]*\\broutine vaccines?\\b[^.;\\n]*[.;]?"
)
private val KRABBE_VACCINE_CLAUSE_ALT = Regex(
    "(?i)[;,.]?\\s*[^.;\\n]*\\bvaccines?\\b[^.;\\n]*\\b(speed|accelerat\\w*|worsen\\w*)\\b[^.;\\n]*[.;]?"
)

/**
 * Display text for [entityId] with the unsigned Krabbe vaccine warning
 * suppressed. Returns [text] unchanged for every other entity, and for
 * Krabbe itself once [signedOff] is true. The input (stored data) is never
 * mutated; suppression happens only in the returned display string.
 */
internal fun suppressUnsignedKrabbeVaccineWarning(
    entityId: String,
    text: String,
    signedOff: Boolean = krabbeVaccineWarningSignedOff
): String {
    if (entityId != KRABBE_ENTITY_ID || signedOff || text.isBlank()) return text
    var out = KRABBE_VACCINE_CLAUSE.replace(text, "")
    out = KRABBE_VACCINE_CLAUSE_ALT.replace(out, "")
    out = out.replace(Regex("\\s+([.;,])"), "$1")
        .replace(Regex("[ \\t]{2,}"), " ")
        .replace(Regex("\\n{3,}"), "\n\n")
        .trim()
    // A clause removal can leave a dangling separator where the sentence
    // used to continue; close the sentence instead.
    if (out.endsWith(";") || out.endsWith(",")) out = out.dropLast(1).trimEnd() + "."
    // The removed clause may have carried the sentence's closing period.
    if (out.isNotBlank() && text.trimEnd().endsWith(".") &&
        !out.endsWith(".") && !out.endsWith("!") && !out.endsWith("?")
    ) out += "."
    return out
}

/**
 * The same gate applied to a care-path model's shipped content at load time
 * ([loadPathModel]), so every surface built from the model — mind map Red
 * flags lane, full tree, compare and export — is suppressed while unsigned.
 * Local (user-authored) steps are never gated. Stored rows are untouched;
 * only the in-memory display copies change.
 */
internal fun gateKrabbeShippedSteps(
    entityId: String,
    steps: List<com.omnipath.app.data.PathStep>,
    signedOff: Boolean = krabbeVaccineWarningSignedOff
): List<com.omnipath.app.data.PathStep> =
    if (entityId != KRABBE_ENTITY_ID || signedOff) steps
    else steps.map {
        it.copy(
            title = suppressUnsignedKrabbeVaccineWarning(entityId, it.title, signedOff),
            detail = suppressUnsignedKrabbeVaccineWarning(entityId, it.detail, signedOff)
        )
    }

internal fun gateKrabbeFindings(
    entityId: String,
    findings: Map<Long, List<com.omnipath.app.data.KnowledgeDb.PathFinding>>,
    signedOff: Boolean = krabbeVaccineWarningSignedOff
): Map<Long, List<com.omnipath.app.data.KnowledgeDb.PathFinding>> =
    if (entityId != KRABBE_ENTITY_ID || signedOff) findings
    else findings.mapValues { (_, xs) ->
        xs.map { it.copy(text = suppressUnsignedKrabbeVaccineWarning(entityId, it.text, signedOff)) }
    }

internal fun gateKrabbeAttrs(
    entityId: String,
    attrs: Map<Long, List<com.omnipath.app.data.KnowledgeDb.PathAttr>>,
    signedOff: Boolean = krabbeVaccineWarningSignedOff
): Map<Long, List<com.omnipath.app.data.KnowledgeDb.PathAttr>> =
    if (entityId != KRABBE_ENTITY_ID || signedOff) attrs
    else attrs.mapValues { (_, xs) ->
        xs.map { it.copy(value = suppressUnsignedKrabbeVaccineWarning(entityId, it.value, signedOff)) }
    }

/**
 * Provenance source quotes for the care-path model. The Red flags step's
 * verbatim quote is the full stored sentence, so without this it would
 * re-show the unsigned caution in the full-tree/compare full-detail cell
 * and in care-path export even though the step text itself is gated.
 * Source name and locator are kept; only the quote text is suppressed
 * (a quote that was only the caution becomes blank, and renderers omit
 * blank quotes). Stored rows are untouched.
 */
internal fun gateKrabbeSources(
    entityId: String,
    sources: Map<Long, List<com.omnipath.app.data.KnowledgeDb.PathSource>>,
    signedOff: Boolean = krabbeVaccineWarningSignedOff
): Map<Long, List<com.omnipath.app.data.KnowledgeDb.PathSource>> =
    if (entityId != KRABBE_ENTITY_ID || signedOff) sources
    else sources.mapValues { (_, xs) ->
        xs.map {
            it.copy(quote = it.quote?.let { q ->
                suppressUnsignedKrabbeVaccineWarning(entityId, q, signedOff)
            })
        }
    }
