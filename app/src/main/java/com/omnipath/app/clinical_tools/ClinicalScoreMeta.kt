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

// ── Topic ↔ tool links (iteration problems 2 and 11) ─────────────────────────
// One shared, data-only mapping between catalogue topics (conditions/drugs) and the existing
// Tools scores/calculators, keyed by the tool's exact display name so both directions use the
// same source of truth:
//   • problem 2 (topic → tool): topicToolsFor(type, name, subtitle) drives the quick-link chips
//     on a condition/drug detail page; tapping one opens that existing score/calculator card.
//   • problem 11 (tool → topic): topicToolLinksForTool(kind, toolName) gives the topic keywords
//     and entity types a Tools screen needs to link back to related catalogue topics (e.g. search
//     or open the matching condition) without duplicating this table in the Tools files.
// Matching is deliberately conservative: whole keyword phrases in the topic name/subtitle only
// (never the summary, which mentions many unrelated conditions). The associations are suggested
// links, needs-review: the UI labels them as such and the tool's own purpose/caution text — not
// this table — governs whether it fits a given patient. No clinical content is defined here.

internal enum class TopicToolKind { SCORE, CALCULATOR }

internal data class TopicToolLink(
    val kind: TopicToolKind,
    /** Exact name of an existing score (clinicalScoreDefs) or calculator (clinicalCalcDefs). */
    val toolName: String,
    /** Whole phrases matched against the topic name/subtitle, e.g. "pulmonary embolism". */
    val topicKeywords: List<String>,
    /** Entity types this link may appear on ("CON", "DRG"). */
    val entityTypes: Set<String>,
    /** Phrases that veto the link even when a keyword matches (e.g. "heat stroke" ≠ stroke). */
    val excludeKeywords: List<String> = emptyList()
)

private fun scoreLink(toolName: String, vararg keywords: String, exclude: List<String> = emptyList()) =
    TopicToolLink(TopicToolKind.SCORE, toolName, keywords.toList(), setOf("CON"), exclude)

private fun calcLink(toolName: String, vararg keywords: String, exclude: List<String> = emptyList()) =
    TopicToolLink(TopicToolKind.CALCULATOR, toolName, keywords.toList(), setOf("CON"), exclude)

private fun drugScoreLink(toolName: String, vararg keywords: String) =
    TopicToolLink(TopicToolKind.SCORE, toolName, keywords.toList(), setOf("DRG"))

private fun drugCalcLink(toolName: String, vararg keywords: String) =
    TopicToolLink(TopicToolKind.CALCULATOR, toolName, keywords.toList(), setOf("DRG"))

internal val topicToolLinks: List<TopicToolLink> = listOf(
    // Respiratory / infection
    scoreLink("CURB-65", "pneumonia"),
    scoreLink("CRB-65", "pneumonia"),
    scoreLink("PSI / PORT score", "pneumonia"),
    scoreLink("IDSA/ATS severe CAP criteria", "pneumonia"),
    scoreLink("Wells – pulmonary embolism", "pulmonary embolism"),
    scoreLink("PERC rule", "pulmonary embolism"),
    scoreLink("Revised Geneva score", "pulmonary embolism"),
    scoreLink("PESI", "pulmonary embolism"),
    scoreLink("sPESI", "pulmonary embolism"),
    scoreLink("YEARS algorithm (pulmonary embolism)", "pulmonary embolism"),
    scoreLink("Wells criteria – DVT", "deep vein thrombosis", "deep venous thrombosis"),
    scoreLink("BODE index", "chronic obstructive pulmonary disease", "copd"),
    scoreLink("GOLD COPD group (A, B, E)", "chronic obstructive pulmonary disease", "copd"),
    scoreLink("mMRC dyspnoea scale", "chronic obstructive pulmonary disease", "copd", "breathlessness", "dyspnoea"),
    scoreLink("STOP-BANG", "sleep apnoea", "sleep apnea"),
    scoreLink("Epworth Sleepiness Scale", "sleep apnoea", "sleep apnea", "hypersomnia", "narcolepsy"),
    scoreLink("Light's criteria", "pleural effusion"),
    calcLink("PaO₂/FiO₂ ratio", "acute respiratory distress syndrome", "ards", "respiratory failure"),
    calcLink("Alveolar-arterial (A–a) gradient", "hypoxaemia", "hypoxemia", "respiratory failure"),
    scoreLink("qSOFA", "sepsis", "septic shock"),
    scoreLink("SOFA", "sepsis", "septic shock"),
    scoreLink("NEWS2", "sepsis", "septic shock"),
    scoreLink("SIRS criteria", "sepsis", "septic shock"),
    scoreLink("Centor / McIsaac", "pharyngitis", "tonsillitis", "sore throat"),
    scoreLink("FeverPAIN", "pharyngitis", "tonsillitis", "sore throat"),
    scoreLink("Modified Duke criteria", "infective endocarditis", "endocarditis"),
    scoreLink("Bacterial Meningitis Score", "meningitis"),
    scoreLink("Eron classification", "cellulitis"),
    scoreLink("ALT-70 (cellulitis)", "cellulitis"),
    scoreLink("LRINEC score", "necrotising fasciitis", "necrotizing fasciitis"),
    scoreLink("MASCC risk index", "febrile neutropenia", "neutropenic sepsis"),
    calcLink("Absolute neutrophil count (ANC)", "febrile neutropenia", "neutropenia", "neutropenic sepsis"),
    scoreLink("C. difficile severity (IDSA/SHEA)", "clostridioides difficile", "clostridium difficile", "c difficile"),
    scoreLink("WHO dengue classification (2009)", "dengue"),
    scoreLink("IWGDF/IDSA diabetic foot infection", "diabetic foot"),
    scoreLink("Westley croup score", "croup", "laryngotracheitis"),
    scoreLink("Kawasaki disease criteria", "kawasaki"),
    // Cardiology
    scoreLink("CHA₂DS₂-VASc", "atrial fibrillation"),
    scoreLink("CHADS₂", "atrial fibrillation"),
    scoreLink("HAS-BLED", "atrial fibrillation"),
    scoreLink("ORBIT bleeding risk score", "atrial fibrillation"),
    scoreLink("HEART score", "chest pain", "acute coronary syndrome", "myocardial infarction", "angina"),
    scoreLink("TIMI (UA/NSTEMI)", "unstable angina", "nstemi", "acute coronary syndrome"),
    scoreLink("TIMI risk score for STEMI", "stemi", "st elevation myocardial infarction"),
    scoreLink("Killip class", "myocardial infarction"),
    scoreLink("NYHA class", "heart failure"),
    scoreLink("H₂FPEF score", "heart failure"),
    scoreLink("CCS angina class", "angina"),
    scoreLink("San Francisco Syncope Rule", "syncope"),
    // Gastroenterology / liver
    scoreLink("BISAP", "pancreatitis"),
    scoreLink("Ranson criteria", "pancreatitis"),
    scoreLink("Glasgow-Imrie (modified Glasgow)", "pancreatitis"),
    scoreLink("Revised Atlanta classification", "pancreatitis"),
    scoreLink("Glasgow-Blatchford", "upper gastrointestinal bleed", "upper gi bleed", "haematemesis", "hematemesis", "melaena", "melena"),
    scoreLink("Rockall score (complete)", "upper gastrointestinal bleed", "upper gi bleed", "haematemesis", "hematemesis", "melaena", "melena"),
    scoreLink("AIMS65", "upper gastrointestinal bleed", "upper gi bleed", "haematemesis", "hematemesis"),
    scoreLink("Oakland score", "lower gastrointestinal bleed", "lower gi bleed"),
    scoreLink("Boey score", "perforated peptic ulcer", "peptic ulcer perforation"),
    scoreLink("Child-Pugh", "cirrhosis", "liver failure", "hepatic failure"),
    scoreLink("MELD-Na", "cirrhosis", "liver failure", "hepatic failure"),
    scoreLink("ALBI grade", "cirrhosis", "hepatocellular carcinoma"),
    scoreLink("West Haven grade", "hepatic encephalopathy"),
    calcLink("Serum-ascites albumin gradient (SAAG)", "ascites"),
    calcLink("Maddrey discriminant function", "alcoholic hepatitis"),
    calcLink("FIB-4 index", "liver fibrosis", "fatty liver", "nafld", "masld", "hepatitis c"),
    scoreLink("Truelove & Witts severity", "ulcerative colitis"),
    scoreLink("Partial Mayo score", "ulcerative colitis"),
    scoreLink("Harvey-Bradshaw index", "crohn"),
    // Neurology / psychiatry
    scoreLink("NIH Stroke Scale", "stroke", "cerebral infarction", "cerebral ischaemia", "cerebral ischemia", exclude = listOf("heat stroke")),
    scoreLink("Modified Rankin Scale", "stroke", exclude = listOf("heat stroke")),
    scoreLink("Cincinnati Prehospital Stroke Scale", "stroke", exclude = listOf("heat stroke")),
    scoreLink("ABCD2", "transient ischaemic attack", "transient ischemic attack", "tia"),
    scoreLink("Hunt and Hess grade", "subarachnoid haemorrhage", "subarachnoid hemorrhage"),
    scoreLink("WFNS SAH grade", "subarachnoid haemorrhage", "subarachnoid hemorrhage"),
    scoreLink("Modified Fisher scale", "subarachnoid haemorrhage", "subarachnoid hemorrhage"),
    scoreLink("Ottawa SAH rule", "subarachnoid haemorrhage", "subarachnoid hemorrhage"),
    scoreLink("ICH score", "intracerebral haemorrhage", "intracerebral hemorrhage", "intracerebral haematoma"),
    scoreLink("Glasgow Coma Scale", "coma", "reduced consciousness", "head injury", "traumatic brain injury"),
    scoreLink("FOUR score", "coma", "reduced consciousness"),
    scoreLink("4AT delirium screen", "delirium"),
    scoreLink("CAM-ICU", "delirium"),
    scoreLink("MMSE", "dementia", "cognitive impairment"),
    scoreLink("MoCA", "dementia", "cognitive impairment", "mild cognitive"),
    scoreLink("Hachinski ischaemic score", "dementia"),
    scoreLink("Hoehn and Yahr stage", "parkinson"),
    scoreLink("PHQ-9 (depression)", "depression", "depressive disorder"),
    scoreLink("GAD-7 (anxiety)", "anxiety", "generalised anxiety", "generalized anxiety"),
    // Renal / urology / metabolic
    scoreLink("KDIGO AKI staging", "acute kidney injury", "acute renal failure"),
    scoreLink("RIFLE classification", "acute kidney injury", "acute renal failure"),
    scoreLink("AKIN staging", "acute kidney injury", "acute renal failure"),
    calcLink("Fractional excretion of sodium (FENa)", "acute kidney injury", "acute renal failure"),
    calcLink("Fractional excretion of urea (FEUrea)", "acute kidney injury", "acute renal failure"),
    calcLink("CKD-EPI eGFR (2021)", "chronic kidney disease", "chronic renal failure"),
    scoreLink("KDIGO CKD risk", "chronic kidney disease", "chronic renal failure"),
    scoreLink("STONE score", "renal colic", "kidney stone", "urolithiasis", "ureteric colic", "ureteral stone"),
    scoreLink("IPSS", "benign prostatic", "prostatic hyperplasia", "prostatic hypertrophy"),
    scoreLink("Gleason Grade Group", "prostate cancer", "prostatic carcinoma"),
    scoreLink("D'Amico risk classification", "prostate cancer", "prostatic carcinoma"),
    scoreLink("Nephrotic syndrome criteria", "nephrotic syndrome"),
    scoreLink("Lupus nephritis class (ISN/RPS)", "lupus nephritis"),
    calcLink("Anion gap (with albumin correction)", "diabetic ketoacidosis", "metabolic acidosis", "ketoacidosis"),
    calcLink("Winter's formula and delta ratio", "metabolic acidosis", "diabetic ketoacidosis"),
    calcLink("Corrected sodium (hyperglycaemia)", "hyperglycaemia", "hyperglycemia", "diabetic ketoacidosis", "hyperosmolar hyperglycaemic"),
    calcLink("Sodium correction / deficit", "hyponatraemia", "hyponatremia"),
    calcLink("Free water deficit", "hypernatraemia", "hypernatremia"),
    calcLink("Corrected calcium", "hypercalcaemia", "hypercalcemia", "hypocalcaemia", "hypocalcemia"),
    calcLink("Body mass index (BMI)", "obesity", "overweight"),
    scoreLink("FINDRISC (diabetes risk)", "prediabetes", "pre-diabetes", "impaired glucose tolerance"),
    scoreLink("Burch-Wartofsky score (thyroid storm)", "thyroid storm", "thyrotoxicosis", "thyroid crisis"),
    calcLink("HbA1c and estimated average glucose", "diabetes mellitus"),
    // Haematology
    calcLink("Mentzer index", "thalassaemia", "thalassemia", "iron deficiency"),
    calcLink("Transferrin saturation", "iron deficiency", "haemochromatosis", "hemochromatosis"),
    calcLink("Iron deficit (Ganzoni)", "iron deficiency"),
    calcLink("Reticulocyte production index (RPI)", "anaemia", "anemia"),
    // Surgery / trauma / obstetrics
    scoreLink("Alvarado score", "appendicitis"),
    scoreLink("Paediatric Appendicitis Score", "appendicitis"),
    scoreLink("Caprini VTE risk score", "venous thromboembolism"),
    scoreLink("Padua prediction score", "venous thromboembolism"),
    scoreLink("Revised Trauma Score", "major trauma", "polytrauma"),
    scoreLink("Injury Severity Score", "major trauma", "polytrauma"),
    scoreLink("Canadian CT head rule", "head injury", "traumatic brain injury"),
    scoreLink("PECARN head injury rule", "head injury", "traumatic brain injury"),
    scoreLink("NEXUS C-spine criteria", "cervical spine injury", "c-spine", "neck injury"),
    scoreLink("Canadian C-spine rule", "cervical spine injury", "c-spine", "neck injury"),
    scoreLink("Ottawa ankle and foot rules", "ankle injury", "ankle sprain", "foot injury"),
    scoreLink("Ottawa knee rule", "knee injury"),
    calcLink("Parkland burn formula", "burn"),
    scoreLink("Baux score (burn mortality)", "burn"),
    scoreLink("Pre-eclampsia severe features", "pre-eclampsia", "preeclampsia", "eclampsia"),
    scoreLink("HELLP – Tennessee criteria", "hellp", "pre-eclampsia", "preeclampsia"),
    scoreLink("HELLP – Mississippi classification", "hellp"),
    scoreLink("Gestational diabetes: 75 g OGTT", "gestational diabetes"),
    scoreLink("PUQE-24", "hyperemesis", "nausea and vomiting of pregnancy"),
    scoreLink("EPDS", "postnatal depression", "postpartum depression", "perinatal depression"),
    scoreLink("PALM-COEIN (abnormal uterine bleeding)", "abnormal uterine bleeding", "menorrhagia", "heavy menstrual bleeding"),
    scoreLink("Bishop score", "induction of labour", "induction of labor"),
    // Drugs: only where the tool is about that drug/class itself (needs-review suggestions).
    drugScoreLink("HAS-BLED", "warfarin", "apixaban", "rivaroxaban", "dabigatran", "edoxaban"),
    drugScoreLink("ORBIT bleeding risk score", "warfarin", "apixaban", "rivaroxaban", "dabigatran", "edoxaban"),
    drugScoreLink("4Ts score (heparin-induced thrombocytopenia)", "heparin", "enoxaparin", "dalteparin", "tinzaparin", "fondaparinux"),
    drugScoreLink("DAPT score", "clopidogrel", "ticagrelor", "prasugrel"),
    drugCalcLink("Corrected QT interval (QTc)", "amiodarone", "sotalol", "quinidine", "procainamide", "erythromycin", "clarithromycin", "haloperidol", "methadone", "ondansetron", "citalopram", "escitalopram"),
    drugCalcLink("Corticosteroid equivalence", "hydrocortisone", "cortisone", "prednisone", "prednisolone", "methylprednisolone", "triamcinolone", "dexamethasone", "betamethasone"),
    drugCalcLink("Cockcroft-Gault creatinine clearance", "gentamicin", "tobramycin", "amikacin", "vancomycin"),
    drugCalcLink("Iron deficit (Ganzoni)", "ferrous", "iron")
)

private fun normalizeTopicText(raw: String): String =
    " " + raw.lowercase().replace(Regex("[^a-z0-9]+"), " ").trim() + " "

private fun topicPhraseMatches(haystack: String, phrase: String): Boolean {
    val needle = normalizeTopicText(phrase)
    if (needle.isBlank()) return false
    // Whole phrase, plus a simple plural of the final word ("burn" → "burns").
    return haystack.contains(needle) ||
        haystack.contains(needle.trimEnd() + "s ") ||
        haystack.contains(needle.trimEnd() + "es ")
}

/**
 * Suggested scores/calculators for one catalogue topic, in mapping order (most specific first),
 * de-duplicated and capped so the detail page stays scannable. Empty for organisms/classes.
 */
internal fun topicToolsFor(entityType: String, name: String, subtitle: String, limit: Int = 8): List<TopicToolLink> {
    if (entityType != "CON" && entityType != "DRG") return emptyList()
    val haystack = normalizeTopicText("$name $subtitle")
    return topicToolLinks
        .filter { entityType in it.entityTypes }
        .filter { link -> link.excludeKeywords.none { topicPhraseMatches(haystack, it) } }
        .filter { link -> link.topicKeywords.any { topicPhraseMatches(haystack, it) } }
        .distinctBy { it.kind to it.toolName }
        .take(limit)
}

/**
 * Reverse lookup for problem 11: the topic keywords/types linked to one Tools score/calculator,
 * so a tool screen can offer "related topics" from this same table instead of a second copy.
 */
internal fun topicToolLinksForTool(kind: TopicToolKind, toolName: String): List<TopicToolLink> =
    topicToolLinks.filter { it.kind == kind && it.toolName == toolName }
