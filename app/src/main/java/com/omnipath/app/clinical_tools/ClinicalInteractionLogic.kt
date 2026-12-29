package com.omnipath.app.clinical_tools

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import java.util.Locale

// Pure logic for the Interactions tab (v43). No Android or database types here, so every rule
// below is unit-testable on the JVM. Nothing in this file invents clinical content: it only
// decides which text the user already owns is worth showing next to which other drug.

/** Maximum number of drugs the checker compares at once. Pairs grow as n(n-1)/2. */
internal const val MAX_INTERACTION_DRUGS = 5

/** Terms too generic to be a useful name match, even though they pass the length rule. */
private val TERM_STOPLIST = setOf(
    "acid", "agent", "agents", "drug", "drugs", "other", "others", "therapy", "treatment",
    "tablet", "tablets", "solution", "injection", "oral", "intravenous", "combination",
    "preparation", "preparations", "medicine", "medicines", "product", "products"
)

/** A search term shorter than this matches too much prose to be trustworthy. */
private const val MIN_TERM_LENGTH = 4

/** One drug, with everything the checker needs, already read from the database. */
internal data class InteractionDrug(
    val id: String,
    val name: String,
    val aliases: List<String> = emptyList(),
    val classIds: List<String> = emptyList(),
    val classNames: List<String> = emptyList(),
    val interactionText: String = "",
    val contraindicationText: String = "",
    /** Entity ids of DRG entities joined to this one by an INTERACTS_WITH mention edge. */
    val mentionIds: List<String> = emptyList()
)

/** Two drugs that share a class parent: a duplicate-therapy / additive-effect prompt. */
internal data class SharedClass(val classId: String, val className: String)

/** A sentence in one drug's own text that names the other drug, its alias or its class. */
internal data class TextMatch(
    val fromId: String,
    val fromName: String,
    val toId: String,
    val toName: String,
    val heading: String,
    val matchedTerm: String,
    val sentence: String
)

/** Everything found for one ordered pair, in the order the UI renders it. */
internal data class PairFindings(
    val aId: String,
    val aName: String,
    val bId: String,
    val bName: String,
    val sharedClasses: List<SharedClass>,
    val textMatches: List<TextMatch>,
    val mentionLinked: Boolean
) {
    val isEmpty: Boolean get() = sharedClasses.isEmpty() && textMatches.isEmpty() && !mentionLinked
}

/** Measured coverage, read from the built database at runtime. */
internal data class CoverageNumbers(
    val totalDrugs: Int,
    val withClassParent: Int,
    val withInteractionText: Int,
    val withContraindicationText: Int,
    val withMentionLink: Int
)

/**
 * Splits section text into sentence-sized pieces. Bodies mix bullet lines and prose, so lines are
 * split first and sentences second; a fragment shorter than 12 characters is merged back into the
 * previous piece so that "e.g." style breaks do not strand a stub.
 */
internal fun splitClinicalSentences(text: String): List<String> {
    if (text.isBlank()) return emptyList()
    val out = mutableListOf<String>()
    text.split('\n').forEach { rawLine ->
        val line = rawLine.trim().trimStart('•', '-', '–', '*').trim()
        if (line.isEmpty()) return@forEach
        val parts = line.split(Regex("(?<=[.!?])\\s+")).map { it.trim() }.filter { it.isNotEmpty() }
        parts.forEach { part ->
            if (part.length < 12 && out.isNotEmpty()) out[out.size - 1] = out.last() + " " + part
            else out.add(part)
        }
    }
    return out
}

/** The terms that identify [drug] inside somebody else's text: its name, aliases and class names. */
internal fun searchTermsFor(drug: InteractionDrug): List<String> =
    (listOf(drug.name) + drug.aliases + drug.classNames)
        .map { it.trim().lowercase(Locale.ROOT) }
        .filter { it.length >= MIN_TERM_LENGTH && it !in TERM_STOPLIST }
        .distinct()

/**
 * Word-boundary containment. Hyphens and slashes count as boundaries so that "co-amoxiclav"
 * matches inside "co-amoxiclav/clavulanate" but "amox" never matches inside "amoxapine".
 * A trailing plural "s"/"es" is allowed so class names still match prose such as
 * "coumarin anticoagulants".
 */
internal fun containsTerm(haystackLower: String, termLower: String): Boolean {
    if (termLower.isEmpty()) return false
    val pattern = Regex("(?<![a-z0-9])" + Regex.escape(termLower) + "(?:s|es)?(?![a-z0-9])")
    return pattern.containsMatchIn(haystackLower)
}

/** Sentences in [source]'s own Interactions / Contraindications text that name [target]. */
internal fun findTextMatches(source: InteractionDrug, target: InteractionDrug): List<TextMatch> {
    val terms = searchTermsFor(target)
    if (terms.isEmpty()) return emptyList()
    val out = mutableListOf<TextMatch>()
    listOf("Interactions" to source.interactionText, "Contraindications" to source.contraindicationText)
        .forEach { (heading, text) ->
            splitClinicalSentences(text).forEach { sentence ->
                val lower = sentence.lowercase(Locale.ROOT)
                val hit = terms.firstOrNull { containsTerm(lower, it) } ?: return@forEach
                out.add(TextMatch(source.id, source.name, target.id, target.name, heading, hit, sentence))
            }
        }
    return out.distinctBy { it.heading + "|" + it.sentence }
}

/** Class parents the two drugs have in common, in the order of [a]'s class list. */
internal fun sharedClassesOf(a: InteractionDrug, b: InteractionDrug): List<SharedClass> {
    val bIds = b.classIds.toSet()
    return a.classIds.indices
        .filter { a.classIds[it] in bIds }
        .map { SharedClass(a.classIds[it], a.classNames.getOrElse(it) { a.classIds[it] }) }
        .distinctBy { it.classId }
}

/** Everything the UI shows for one pair, both directions of text searched. */
internal fun analysePair(a: InteractionDrug, b: InteractionDrug): PairFindings = PairFindings(
    aId = a.id,
    aName = a.name,
    bId = b.id,
    bName = b.name,
    sharedClasses = sharedClassesOf(a, b),
    textMatches = findTextMatches(a, b) + findTextMatches(b, a),
    mentionLinked = a.mentionIds.contains(b.id) || b.mentionIds.contains(a.id)
)

/** Every unordered pair of the selected drugs, in stable selection order. */
internal fun analyseSelection(drugs: List<InteractionDrug>): List<PairFindings> {
    val out = mutableListOf<PairFindings>()
    for (i in drugs.indices) for (j in i + 1 until drugs.size) out.add(analysePair(drugs[i], drugs[j]))
    return out
}

/** The permanent coverage line. Measured, never rounded up, and it states its own limits. */
internal fun coverageLine(c: CoverageNumbers): String {
    if (c.totalDrugs <= 0) return "Coverage figures are unavailable because the drug list could not be read."
    return "Coverage of ${c.totalDrugs} drugs: class-based checking ${c.withClassParent}, " +
        "interaction text ${c.withInteractionText}, contraindication text ${c.withContraindicationText}, " +
        "mention links ${c.withMentionLink}."
}

/** The fixed limitation note shown under every result set. */
internal const val INTERACTION_LIMITS_NOTE =
    "This checker reads only what is already in the offline database: shared drug classes, each drug's own " +
        "Interactions and Contraindications text, and mention links derived from that text. It carries no " +
        "severity grading, because the data contains none. A pair with no result means no matching text was " +
        "found, not that the combination is safe. Check a current formulary before prescribing."
