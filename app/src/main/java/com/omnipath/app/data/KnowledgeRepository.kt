package com.omnipath.app.data

import org.json.JSONObject

/**
 * Repository interface for database access (v61 continuation item 4).
 *
 * PR #10's stable interfaces (ClinicalInterfaces.kt) cover clinical-tool
 * definitions only; there was no repository interface for DB access on
 * main c4ce93b. This interface mirrors the public read API of
 * [KnowledgeDb] so UI/feature code can depend on the interface instead
 * of the concrete SQLite-backed class.
 *
 * Wired (v61, Yamamoto Goti 13 seq 1423): [KnowledgeDb] implements
 * this interface and the holder ([com.omnipath.app.core.AppData.knowledge],
 * MainActivity.knowledge()/knowledgeOrToast()) is typed as
 * KnowledgeRepository, so UI/feature code depends on the interface
 * instead of the concrete SQLite-backed class. The interface is
 * public (not internal) because its implementor and holders
 * (KnowledgeDb, AppData, PathStore) are public; an internal
 * supertype/parameter type would not compile there. Default argument
 * values live here only (Kotlin forbids them on overrides); callers
 * through the interface keep the same defaults. No behaviour or
 * clinical content change.
 */
interface KnowledgeRepository {
    fun entity(id: String): KnowledgeDb.Entity?
    fun entityNames(ids: Collection<String>): Map<String, String>
    fun formulationSections(ids: Collection<String>): Map<String, List<Pair<String, String>>>
    fun perspectives(id: String): List<KnowledgeDb.Perspective>
    fun sections(id: String, perspective: String): List<KnowledgeDb.Section>
    fun allSections(id: String): List<KnowledgeDb.Section>
    fun entityReferences(id: String): List<String>
    fun profile(id: String): Map<String, String>
    fun organismDoc(entityId: String): JSONObject?
    fun organismDocs(entityIds: List<String>): Map<String, JSONObject>
    fun relationCounts(id: String): Map<String, Int>
    fun related(id: String, rel: String, limit: Int): List<KnowledgeDb.Related>
    fun ageFacetValues(id: String): List<String>
    /** Stored specialty membership of one entity as (specialty ids, subspecialty ids). */
    fun specialtyFacets(id: String): Pair<List<String>, List<String>>
    fun counterpart(id: String): KnowledgeDb.Related?
    fun expandTwins(ids: Set<String>): Set<String>
    fun emergencyIds(age: String, systemIds: Set<String>, subsystem: String?): Set<String>
    val interactionCoverage: KnowledgeDb.InteractionCoverage
    fun classParents(drugId: String): List<KnowledgeDb.NamedRef>
    fun classLabels(drugIds: Collection<String>): Map<String, List<String>>
    fun mentionLinkedDrugs(drugId: String, limit: Int = 200): List<KnowledgeDb.NamedRef>
    fun aliases(id: String, limit: Int = 32): List<String>
    fun browse(spec: KnowledgeDb.BrowseSpec, limit: Int, offset: Int): List<KnowledgeDb.Row>
    fun browseWithCount(spec: KnowledgeDb.BrowseSpec, limit: Int, offset: Int): Pair<List<KnowledgeDb.Row>, Int>
    fun facetCounts(spec: KnowledgeDb.BrowseSpec, kind: String): Map<String, Int>
    fun count(spec: KnowledgeDb.BrowseSpec): Int
    fun systems(): List<Pair<String, String>>
    fun systemEntityIds(system: String): Set<String>
    fun counts(): Map<String, Int>
    fun topClasses(): List<KnowledgeDb.Count>
    fun classCounts(spec: KnowledgeDb.BrowseSpec): Map<String, Int>
    fun organismCategoryParents(): Map<String, String>
    fun systemCounts(type: String): List<KnowledgeDb.Count>
    fun subclasses(classId: String): List<KnowledgeDb.Count>
    fun facetKinds(type: String): List<String>
    fun facetValues(type: String, kind: String): List<KnowledgeDb.Count>
    fun clinicalFeatures(id: String): List<String>
    fun searchDrugs(text: String, limit: Int = 30): List<KnowledgeDb.Row>
    fun pathSteps(entityId: String): List<PathStep>
    fun pathFindings(stepIds: Collection<Long>): Map<Long, List<KnowledgeDb.PathFinding>>
    fun conditionsForDrug(drugId: String, text: String = "", limit: Int = 8): List<KnowledgeDb.Row>
    fun isConditionRelatedToDrug(drugId: String, conditionId: String): Boolean
    fun pathDoses(stepIds: Collection<Long>): Map<Long, List<KnowledgeDb.PathDose>>
    fun pathSources(stepIds: Collection<Long>): Map<Long, List<KnowledgeDb.PathSource>>
    fun pathAttrs(stepIds: Collection<Long>): Map<Long, List<KnowledgeDb.PathAttr>>
    fun pathPack(): Triple<String, Int, String>?
    fun meta(key: String): String
    fun close()
}
