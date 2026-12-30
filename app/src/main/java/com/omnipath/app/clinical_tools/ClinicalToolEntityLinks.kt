package com.omnipath.app.clinical_tools

import java.util.Locale

/**
 * M8 task 16 (umbrella): the single mapping source for tool ↔ catalogue-entity links.
 *
 * Previously three parallel name-based systems: topicToolLinks (condition/drug page →
 * score/calculator chips), relatedTopicsForTool (score/calculator → related condition
 * chips, keyword rules + group fallback) and per-card topic lists in ClinicalBedside.kt.
 * All three now live here so both directions are reviewed and tested together:
 *   • topic → tool: topicToolsFor / topicToolLinksForTool (exact tool names)
 *   • tool → topic: relatedTopicChipsForTool (primary table first, labelled
 *     needs-review fallback suggestions second)
 *   • bedside card → topic: bedsideRelatedTopics
 * Names, not entity IDs (ID-based mapping is a follow-up): tool-side chips resolve by
 * exact catalogue name or toast (ClinicalTools.openRelatedTopic), never a fuzzy hit.
 * No clinical content or new claims are defined here; associations are suggested
 * links, needs-review, and the tool's own purpose/caution governs patient fit.
 */

/** Groups deliberately exempt from tool → topic links (explicit exemption list, M8.16). */
internal val toolLinkExemptGroups: Set<String> = setOf("Unit converters")

internal fun isToolLinkExempt(group: String): Boolean = group in toolLinkExemptGroups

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

/**
 * Bedside quick-reference related topics, keyed by stable QuickRef id (renaming a card title cannot drop its chips) — part of the same single
 * mapping source (M8 task 16) instead of per-card lists in ClinicalBedside.kt.
 * Suggested links, needs-review; resolved exact-name-or-toast like every tool-side chip.
 */
internal val bedsideRelatedTopics: Map<String, List<String>> = mapOf(
    "abcde-assessment" to listOf("Sepsis", "Hypovolaemic shock", "Anaphylaxis"),
    "adult-vital-sign-ranges" to listOf("Sepsis", "Heart failure", "Chronic obstructive pulmonary disease"),
    "paediatric-vital-sign-ranges" to listOf("Bronchiolitis", "Croup", "Acute gastroenteritis with dehydration"),
    "escalate-now-red-flags" to listOf("Sepsis", "Myocardial infarction", "Focal cerebral ischemia"),
    "sepsis-first-hour" to listOf("Sepsis", "Acute kidney injury", "Community-acquired bacterial pneumonia"),
    "sbar-handover" to listOf("Sepsis", "Heart failure")
)
