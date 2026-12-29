package com.omnipath.app.clinical_tools

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Offline bedside calculators. These calculate arithmetic only; they do not prescribe or replace clinical review.
 * Fills [content] with the quick calculators (BMI, anion gap, corrections and similar).
 *
 * This file also holds the related-topics link layer (iteration #11): every calculator and score
 * card ends with chips that open the related condition topic in the catalogue, the reverse of the
 * score/calculator chips on condition pages. Topics are named, not hard-coded by entity ID, and
 * resolved against the shipped database at tap time, so a renamed entry degrades to a toast
 * instead of a dead link.
 */
internal fun MainActivity.fillBasicCalculators(content: LinearLayout) {
    content.addView(TextView(this).apply {
        text = "Quick calculators for common bedside calculations. Enter values with the units shown."
        textSize = ts(TypeScale.SP_BODY_SM)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        setPadding(0, 0, 0, dp(14))
    })

    fun field(hintText: String): EditText = EditText(this).apply {
        highlightColor = highlight()
        hint = hintText
        isSingleLine = true
        textSize = ts(TypeScale.SP_BODY_MD)
        setTextColor(fg())
        setHintTextColor(muted())
        inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or android.text.InputType.TYPE_NUMBER_FLAG_SIGNED
        background = roundedBtn(surfaceSoft(), lineColor(), 12)
        setPadding(dp(14), 0, dp(14), 0)
    }
    fun calculator(title: String, description: String, fields: List<Pair<String, EditText>>, calculate: (List<Double>) -> String) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(cardBg(), lineColor(), 16)
            elevation = dp(1).toFloat()
            setPadding(dp(16), dp(15), dp(16), dp(16))
        }
        card.addView(TextView(this).apply {
            text = title
            textSize = ts(TypeScale.SP_UI)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(fg())
        })
        card.addView(TextView(this).apply {
            text = description
            textSize = ts(TypeScale.SP_LABEL)
            setTextColor(muted())
            setLineSpacing(0f, 1.2f)
            setPadding(0, dp(4), 0, dp(11))
        })
        fields.forEach { (label, edit) ->
            card.addView(TextView(this).apply {
                text = label
                textSize = ts(TypeScale.SP_CAPTION)
                setTextColor(muted())
                setPadding(0, dp(6), 0, dp(4))
            })
            card.addView(edit, LinearLayout.LayoutParams(-1, dp(48)))
        }
        val result = TextView(this).apply {
            text = "Enter values, then calculate."
            textSize = ts(TypeScale.SP_BODY_SM)
            setTextColor(primary())
            setTypeface(typeface, Typeface.BOLD)
            setLineSpacing(0f, 1.25f)
            setPadding(0, dp(12), 0, 0)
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
        }.apply { layoutParams = LinearLayout.LayoutParams(-1, dp(46)).apply { topMargin = dp(12) } })
        card.addView(result)
        addRelatedTopics(card, title, "")
        content.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) })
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
        textSize = ts(TypeScale.SP_LABEL)
        setTextColor(muted())
        setLineSpacing(0f, 1.25f)
        setPadding(dp(4), dp(6), dp(4), dp(12))
    })
}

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
