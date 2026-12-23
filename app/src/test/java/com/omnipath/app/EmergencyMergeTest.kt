package com.omnipath.app

import com.omnipath.app.core.*
import com.omnipath.app.data.*
import com.omnipath.app.clinical_tools.*
import com.omnipath.app.features.*
import com.omnipath.app.ui.*

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * v56 problem 10: the merged Emergency & Toxicology & Trauma field is the
 * deduplicated union of the curated Emergencies map and every condition filed
 * under the emergency system — nothing from either old field lost or doubled.
 */
class EmergencyMergeTest {

    // Stand-in for KnowledgeDb.systemEntityIds("emergency") (173 ids in the
    // shipped database, none overlapping the curated map at merge time).
    private val systemIds = setOf("CON:anaphylaxis", "CON:burns", "CON:paracetamol-overdose")

    @Test fun mergedFieldIsUnionOfBothOldFields() {
        for (age in listOf("Adult", "Paediatric")) {
            val merged = mergedEmergencyConditionIds(age, systemIds, null)
            assertEquals(emergencyConditionIds(age, null) + systemIds, merged)
            assertTrue(merged.containsAll(emergencyConditionIds(age, null)))
            assertTrue(merged.containsAll(systemIds))
        }
    }

    @Test fun overlapBetweenFieldsAppearsOnce() {
        val curatedAdult = emergencyConditionIds("Adult", null)
        val overlapping = systemIds + curatedAdult.first()
        val merged = mergedEmergencyConditionIds("Adult", overlapping, null)
        assertEquals(curatedAdult + systemIds, merged)
        assertEquals(merged.size, merged.toSet().size)
    }

    @Test fun subsystemDrilldownNarrowsToOneSide() {
        // The system conditions form their own subsystem chip.
        assertEquals(
            systemIds,
            mergedEmergencyConditionIds("Adult", systemIds, EMERGENCY_SYSTEM_ID)
        )
        // Curated body-system drilldown is unchanged from before the merge.
        assertEquals(
            emergencyConditionIds("Adult", "cardio"),
            mergedEmergencyConditionIds("Adult", systemIds, "cardio")
        )
        assertEquals(
            emergencyConditionIds("Paediatric", "resp"),
            mergedEmergencyConditionIds("Paediatric", systemIds, "resp")
        )
    }

    @Test fun mergedFieldLabelAndSystemId() {
        assertEquals("Emergency & Toxicology & Trauma", EMERGENCY_FIELD_LABEL)
        assertEquals("emergency", EMERGENCY_SYSTEM_ID)
    }
}
