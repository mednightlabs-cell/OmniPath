package com.omnipath.app.data

import com.omnipath.app.core.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

/**
 * v56 problem 10: Explore used to offer two overlapping fields — the curated
 * "Emergencies" entry (this map) and the "Emergency, toxicology & trauma" body
 * system (system id [EMERGENCY_SYSTEM_ID] in the database, 173 conditions).
 * They are now ONE field, [EMERGENCY_FIELD_LABEL], whose contents are the union
 * of both: every curated emergency plus every condition filed under the system,
 * deduplicated by entity id, so nothing from either field is lost or doubled.
 * Inside the field the old curated body-system drilldown remains, and the system
 * conditions form their own subsystem chip (id [EMERGENCY_SYSTEM_ID]).
 */
internal const val EMERGENCY_SYSTEM_ID = "emergency"
internal const val EMERGENCY_FIELD_LABEL = "Emergency & Toxicology & Trauma"

/**
 * Emergency map is an index into the Conditions database, not a separate emergency article list.
 * Each entry is a real condition entity ID, so tapping a system displays the ordinary condition cards
 * and opens the ordinary condition detail screen. Age filtering is applied from the database facet.
 */
internal fun emergencySystemIds(age: String): LinkedHashMap<String, Set<String>> {
    val pediatric = age == "Paediatric"
    val map = linkedMapOf(
        "cardio" to setOf("CON:myocardial-infarction", "CON:aortic-dissection", "CON:heart-failure", "CON:pericardial-effusion-cardiac-tamponade", "CON:supraventricular-tachycardia", "CON:ventricular-tachycardia", "CON:complete-heart-block", "CON:sudden-cardiac-death"),
        "resp" to setOf("CON:asthma", "CON:status-asthmaticus", "CON:pneumothorax", "CON:pulmonary-embolism", "CON:bronchiolitis", "CON:croup"),
        "nervous" to setOf("CON:status-epilepticus", "CON:acute-bacterial-meningitis", "CON:bacterial-meningitis", "CON:intracranial-hypertension", "CON:neonatal-seizures"),
        "gi" to setOf("CON:gastrointestinal-bleeding", "CON:acute-liver-failure", "CON:acute-appendicitis", "CON:intestinal-malrotation-with-volvulus"),
        "endocrine" to setOf("CON:ketotic-hypoglycemia", "CON:transient-neonatal-hypoglycemia", "CON:addison-disease"),
        "renal" to setOf("CON:acute-kidney-injury"),
        "haem" to setOf("CON:sickle-cell-disease", "CON:sickle-cell-anemia"),
        "female" to setOf("CON:ectopic-pregnancy"),
        "male" to setOf("CON:testicular-torsion"),
        "infectious" to setOf("CON:respiratory-syncytial-virus-bronchiolitis")
    )
    if (pediatric) {
        // Keep the pediatric map focused on emergencies with pediatric/neonatal relevance.
        map["cardio"] = setOf("CON:heart-failure", "CON:supraventricular-tachycardia", "CON:ventricular-tachycardia", "CON:sudden-cardiac-death")
        map["resp"] = setOf("CON:asthma", "CON:status-asthmaticus", "CON:bronchiolitis", "CON:croup")
        map["gi"] = setOf("CON:acute-appendicitis", "CON:intestinal-malrotation-with-volvulus", "CON:gastrointestinal-bleeding")
        map["endocrine"] = setOf("CON:ketotic-hypoglycemia", "CON:transient-neonatal-hypoglycemia", "CON:addison-disease")
        map["female"] = emptySet(); map["male"] = setOf("CON:testicular-torsion")
    }
    return LinkedHashMap(map.filterValues { it.isNotEmpty() })
}

internal fun emergencyConditionIds(age: String, system: String?): Set<String> {
    val map = emergencySystemIds(age)
    return if (system == null) map.values.flatten().toSet() else map[system].orEmpty()
}

/**
 * Entity ids the merged field lists for [age]: [subsystem] null = the whole union
 * (curated emergencies for the age + every [systemIds] condition filed under the
 * emergency system); [EMERGENCY_SYSTEM_ID] = only the system conditions; any other
 * subsystem = only that body system's curated emergencies, as before the merge.
 * Set union deduplicates, so a condition in both fields appears exactly once.
 */
internal fun mergedEmergencyConditionIds(
    age: String,
    systemIds: Set<String>,
    subsystem: String?
): Set<String> = when (subsystem) {
    null -> emergencyConditionIds(age, null) + systemIds
    EMERGENCY_SYSTEM_ID -> systemIds
    else -> emergencyConditionIds(age, subsystem)
}
