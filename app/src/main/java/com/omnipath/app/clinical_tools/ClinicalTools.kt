package com.omnipath.app.clinical_tools

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import android.graphics.Typeface
import android.widget.LinearLayout
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * This file holds the related-topics link layer (iteration #11): every calculator and score
 * card ends with chips that open the related condition topic in the catalogue, the reverse of the
 * score/calculator chips on condition pages. Topics are named, not hard-coded by entity ID, and
 * resolved against the shipped database at tap time, so a renamed entry degrades to a toast
 * instead of a dead link.
 */
// ── Related topics (iteration #11) ────────────────────────────────────────────────────────

/**
 * Condition topics related to a calculator/score, by name. Specific keyword rules first, then a
 * per-group/category fallback so every tool links somewhere useful; unit converters deliberately
 * link nowhere. Names are verified against the shipped catalogue's condition names.
 */
internal fun relatedTopicsForTool(toolName: String, group: String): List<String> {
    val name = toolName.lowercase(Locale.ROOT)
    if (group == "Unit converters") return emptyList()
    val topics = LinkedHashSet<String>()
    fun rule(vararg keywords: String, related: List<String>) {
        if (keywords.any { name.contains(it) }) topics.addAll(related)
    }
    rule("qsofa", "sofa", "sirs", "news", "mews", related = listOf("Sepsis", "Acute kidney injury"))
    rule("curb", "crb-65", "psi", "port", "cap criteria", related = listOf("Community-acquired bacterial pneumonia", "Sepsis"))
    rule("centor", "feverpain", "mcisaac", related = listOf("Acute rheumatic fever", "Cellulitis"))
    rule("heart score", "timi", "killip", "sgarbossa", "duke treadmill", related = listOf("Myocardial infarction", "Acute coronary syndrome"))
    rule("cha", "has-bled", "orbit", related = listOf("Atrial fibrillation", "Focal cerebral ischemia"))
    rule("abcd2", "rankin", "cincinnati", "hachinski", related = listOf("Focal cerebral ischemia", "Hypertension"))
    rule("hunt and hess", "wfns", "fisher", "ottawa sah", related = listOf("Focal cerebral ischemia", "Hypertension"))
    rule("ich score", related = listOf("Hypertension", "Focal cerebral ischemia"))
    rule("perc", "pesi", "years", "wells", "geneva", related = listOf("Pulmonary embolism", "Deep vein thrombosis"))
    rule("padua", related = listOf("Deep vein thrombosis", "Pulmonary embolism"))
    rule("bisap", "ranson", "glasgow-imrie", "atlanta", related = listOf("Acute pancreatitis"))
    rule("blatchford", "aims65", "oakland", related = listOf("Gastrointestinal bleeding", "Peptic ulcer disease"))
    rule("meld", "child-pugh", "west haven", "albi", "maddrey", related = listOf("Cirrhosis", "Hepatic encephalopathy", "Ascites"))
    rule("fib-4", "apri", "nafld", "saag", related = listOf("Cirrhosis", "Hepatitis", "Ascites"))
    rule("truelove", "harvey-bradshaw", "mayo score", related = listOf("Ulcerative colitis", "Crohn disease"))
    rule("alvarado", "paediatric appendicitis", related = listOf("Acute appendicitis"))
    rule("lrinec", "alt-70", "eron", related = listOf("Necrotising fasciitis", "Cellulitis"))
    rule("mannheim", "boey", related = listOf("Peritonitis", "Bowel obstruction"))
    rule("kdigo", "rifle", "akin", "egfr", "creatinine clearance", "cockcroft", "schwartz", "fena", "feurea",
        related = listOf("Acute kidney injury", "Chronic kidney disease"))
    rule("mehran", related = listOf("Acute kidney injury", "Myocardial infarction"))
    rule("stone score", "bosniak", related = listOf("Urinary tract infections", "Chronic kidney disease"))
    rule("ipss", "gleason", "d'amico", related = listOf("Benign prostatic hyperplasia", "Prostate cancer"))
    rule("lupus nephritis", related = listOf("Systemic lupus erythematosus", "Glomerulonephritis"))
    rule("nephrotic", related = listOf("Nephrotic syndrome", "Glomerulonephritis"))
    rule("pre-eclampsia", "hellp", related = listOf("Pre-eclampsia", "Eclampsia"))
    rule("gestational diabetes", "ogtt", related = listOf("Gestational diabetes mellitus", "Type 2 diabetes mellitus"))
    rule("puqe", related = listOf("Hyperemesis gravidarum"))
    rule("epds", related = listOf("Major depressive disorder"))
    rule("phq", related = listOf("Major depressive disorder"))
    rule("gad-7", related = listOf("Major depressive disorder", "Delirium"))
    rule("apgar", "silverman", "kramer", related = listOf("Neonatal jaundice", "Bronchiolitis"))
    rule("westley", "croup", related = listOf("Croup", "Bronchiolitis"))
    rule("pram", related = listOf("Asthma", "Bronchiolitis"))
    rule("dehydration", "holliday", "fluid", related = listOf("Dehydration", "Acute gastroenteritis with dehydration"))
    rule("kawasaki", related = listOf("Kawasaki disease", "Acute rheumatic fever"))
    rule("duke criteria", related = listOf("Infective endocarditis", "Sepsis"))
    rule("bacterial meningitis", "rochester", related = listOf("Acute bacterial meningitis", "Sepsis"))
    rule("difficile", related = listOf("Acute gastroenteritis with dehydration", "Sepsis"))
    rule("kocher", related = listOf("Cellulitis", "Sepsis"))
    rule("diabetic foot", related = listOf("Type 2 diabetes mellitus", "Cellulitis"))
    rule("dengue", related = listOf("Dengue fever", "Malaria"))
    rule("nexus", "canadian c-spine", "canadian ct head", "pecarn", related = listOf("Traumatic brain injury", "Fracture"))
    rule("haemorrhage class", "trauma score", "injury severity", "abc score", "baux", "parkland",
        related = listOf("Hypovolaemic shock", "Major burns", "Fracture"))
    rule("ottawa ankle", "ottawa knee", related = listOf("Fracture"))
    rule("asia impairment", related = listOf("Traumatic brain injury", "Fracture"))
    rule("4at", "cam-icu", related = listOf("Delirium", "Dementia"))
    rule("mmse", "moca", related = listOf("Dementia", "Delirium"))
    rule("hoehn", related = listOf("Parkinson disease", "Dementia"))
    rule("bode", "gold copd", "mmrc", related = listOf("Chronic obstructive pulmonary disease", "Asthma"))
    rule("stop-bang", "epworth", related = listOf("Obesity", "Hypertension"))
    rule("light's", related = listOf("Pleural effusion", "Heart failure"))
    rule("nyha", "h₂fpef", "h2fpef", related = listOf("Heart failure", "Hypertension"))
    rule("ccs angina", "rcri", "dapt", related = listOf("Myocardial infarction", "Hypertension"))
    rule("shock index", "mean arterial", "cardiac output", "vascular resistance", related = listOf("Hypovolaemic shock", "Heart failure"))
    rule("ankle-brachial", related = listOf("Peripheral arterial disease", "Type 2 diabetes mellitus"))
    rule("qtc", "corrected qt", related = listOf("Long QT syndrome", "Ventricular tachycardia"))
    rule("anion gap", "winter", "henderson", "bicarbonate deficit", "blood gas", "abg",
        related = listOf("Metabolic acidosis", "Diabetic ketoacidosis", "Acute kidney injury"))
    rule("corrected calcium", related = listOf("Acute kidney injury", "Chronic kidney disease"))
    rule("corrected sodium", "sodium correction", "sodium deficit", "free water", "adrogue", "osmolality",
        related = listOf("Hyponatraemia", "Hypernatraemia", "Dehydration"))
    rule("bmi", "body mass", "lean body", "basal metabolic", "ideal and adjusted", "body surface",
        related = listOf("Obesity", "Type 2 diabetes mellitus", "Hypertension"))
    rule("ldl", "cholesterol", "triglyceride", "homa", "hba1c", "findrisc",
        related = listOf("Type 2 diabetes mellitus", "Hypertension", "Myocardial infarction"))
    rule("neutrophil", "mentzer", "transferrin", "iron deficit", "reticulocyte",
        related = listOf("Anaemia", "Sickle cell disease"))
    rule("corticosteroid", related = listOf("Addison disease", "Asthma"))
    rule("drip rate", related = listOf("Dehydration", "Hypovolaemic shock"))
    rule("alveolar", "pao", "rox index", "oxygen content", "oxygenation index", "dead-space", "tidal volume",
        related = listOf("Acute respiratory distress syndrome", "Asthma", "Chronic obstructive pulmonary disease"))
    rule("burch", related = listOf("Thyroid storm", "Hyperthyroidism"))
    rule("4ts", related = listOf("Heparin-induced thrombocytopenia"))
    rule("palm-coein", related = listOf("Abnormal uterine bleeding"))
    rule("charlson", "frailty", "ecog", "asa physical", "surgical apgar", "ariscat",
        related = listOf("Hypertension", "Heart failure", "Chronic obstructive pulmonary disease"))
    rule("syncope", related = listOf("Syncope", "Complete heart block"))
    rule("mallampati", "macocha", "rass", "ramsay", "four score", related = listOf("Acute respiratory distress syndrome", "Sepsis"))
    rule("bristol", related = listOf("Acute gastroenteritis with dehydration", "Inflammatory bowel disease"))
    rule("biophysical", "fetal weight", "gestational weight", "fetal heart", "omqsofa",
        related = listOf("Pre-eclampsia", "Gestational diabetes mellitus"))
    rule("endotracheal", "weight estimate", related = listOf("Croup", "Bronchiolitis", "Asthma"))
    rule("barthel", "tanner", "clavien", related = listOf("Fracture", "Delirium"))
    if (topics.isEmpty()) {
        topics.addAll(
            when (group) {
                "Emergency & critical care" -> listOf("Sepsis", "Hypovolaemic shock")
                "Cardiology", "Cardiovascular" -> listOf("Heart failure", "Myocardial infarction")
                "Respiratory", "Respiratory & oxygen" -> listOf("Asthma", "Chronic obstructive pulmonary disease")
                "Gastroenterology & liver", "Liver & GI" -> listOf("Cirrhosis", "Gastrointestinal bleeding")
                "Neurology" -> listOf("Focal cerebral ischemia", "Epilepsy")
                "Nephrology & urology", "Renal & fluids" -> listOf("Acute kidney injury", "Chronic kidney disease")
                "Surgery" -> listOf("Acute appendicitis", "Peritonitis")
                "Obstetrics", "Obstetrics & paediatrics" -> listOf("Pre-eclampsia", "Postpartum haemorrhage")
                "Paediatrics" -> listOf("Bronchiolitis", "Acute gastroenteritis with dehydration")
                "Infectious disease" -> listOf("Sepsis", "Malaria")
                "Trauma" -> listOf("Fracture", "Hypovolaemic shock")
                "Acid-base & electrolytes" -> listOf("Metabolic acidosis", "Hyponatraemia")
                "Metabolic & lipids" -> listOf("Type 2 diabetes mellitus", "Hypertension")
                "Haematology" -> listOf("Anaemia", "Sickle cell disease")
                "Body & nutrition" -> listOf("Obesity", "Type 2 diabetes mellitus")
                "Drugs & dosing" -> listOf("Acute kidney injury", "Chronic kidney disease")
                "Endocrine & metabolic" -> listOf("Type 2 diabetes mellitus", "Diabetic ketoacidosis")
                "Haematology & oncology" -> listOf("Anaemia", "Sickle cell disease")
                "Psychiatry" -> listOf("Major depressive disorder", "Delirium")
                else -> listOf("Sepsis", "Heart failure")
            }
        )
    }
    return topics.take(4)
}

/** Opens the catalogue topic named [topic] through the existing entity navigation. */
internal fun MainActivity.openRelatedTopic(topic: String) {
    lifecycleScope.launch {
        val row = withContext(Dispatchers.IO) {
            val rows = knowledge()?.browse(KnowledgeDb.BrowseSpec(listOf("CON"), topic), 12, 0).orEmpty()
            // Exact catalogue name only (M8.4): never silently open a fuzzy first hit.
            rows.firstOrNull { it.name.substringBefore(" (").equals(topic, ignoreCase = true) }
                ?: rows.firstOrNull { it.name.equals(topic, ignoreCase = true) }
        }
        if (row == null) toast("Topic not found in the catalogue: $topic") else openEntity(row.id)
    }
}

/** Related topics plus whether they came from the labelled fallback table, not the primary mapping. */
internal data class RelatedTopicChips(val topics: List<String>, val needsReviewFallback: Boolean)

/**
 * M8.4: the shared topicToolLinks table (via topicToolLinksForTool) is primary — hard-coded
 * catalogue topics matching its keywords for this exact tool come first. Only when the primary
 * table yields none do the relatedTopicsForTool suggestions show, labelled needs-review.
 */
internal fun relatedTopicChipsForTool(kind: TopicToolKind?, toolName: String, group: String): RelatedTopicChips {
    val fallback = relatedTopicsForTool(toolName, group)
    if (fallback.isEmpty() || kind == null) return RelatedTopicChips(fallback, fallback.isNotEmpty())
    val keywords = topicToolLinksForTool(kind, toolName).flatMap { it.topicKeywords }
    if (keywords.isEmpty()) return RelatedTopicChips(fallback, true)
    fun norm(raw: String) = " " + raw.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]+"), " ").trim() + " "
    val primary = fallback.filter { topic ->
        val haystack = norm(topic)
        keywords.any { kw -> val needle = norm(kw); haystack.contains(needle) || haystack.contains(needle.trimEnd() + "s ") }
    }
    return if (primary.isNotEmpty()) RelatedTopicChips(primary, false) else RelatedTopicChips(fallback, true)
}

/** "RELATED TOPICS" label plus one chip per related condition; hidden when there are none. */
internal fun MainActivity.addRelatedTopics(
    parent: LinearLayout, toolName: String, group: String, kind: TopicToolKind? = null
) {
    val chips = relatedTopicChipsForTool(kind, toolName, group)
    val topics = chips.topics
    if (topics.isEmpty()) return
    parent.addView(TextView(this).apply {
        text = if (chips.needsReviewFallback) "RELATED TOPICS · NEEDS REVIEW" else "RELATED TOPICS"
        textSize = ts(TypeScale.SP_LABEL)
        setTypeface(typeface, Typeface.BOLD)
        letterSpacing = 0.09f
        setTextColor(primary())
        setPadding(0, dp(14), 0, dp(6))
    })
    parent.addView(chipFlow(topics.map { topic ->
        categoryChip(topic, false) { openRelatedTopic(topic) }
    }))
    if (chips.needsReviewFallback) {
        parent.addView(TextView(this).apply {
            text = "Suggested links (needs review) — check the topic fits this patient."
            textSize = ts(TypeScale.SP_CAPTION)
            setTextColor(muted())
            setPadding(0, dp(6), 0, dp(4))
        })
    }
}

/** Related-topic chips for an explicit topic list (Bedside quick-reference cards). */
internal fun MainActivity.addRelatedTopicChips(parent: LinearLayout, topics: List<String>) {
    if (topics.isEmpty()) return
    parent.addView(TextView(this).apply {
        text = "RELATED TOPICS"
        textSize = ts(TypeScale.SP_LABEL)
        setTypeface(typeface, Typeface.BOLD)
        letterSpacing = 0.09f
        setTextColor(primary())
        setPadding(0, dp(12), 0, dp(6))
    })
    parent.addView(chipFlow(topics.map { topic ->
        categoryChip(topic, false) { openRelatedTopic(topic) }
    }))
}
