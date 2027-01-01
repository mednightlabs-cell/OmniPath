package com.omnipath.app.data

/**
 * Typo-tolerant search fallback (v61, Yamamoto handoff): bounded fuzzy
 * matching over name/alias tokens, used ONLY when the exact prefix/alias
 * search in [KnowledgeDb.browse] returned nothing, so plain search results
 * are never flooded or reordered by near matches. Everything here is pure
 * and needs-review only; no clinical content is involved.
 *
 * Bounds, so a miss stays cheap and look-alike names do not cross-match:
 *  - words shorter than 4 chars never fuzzy-match (exact token only);
 *  - 4-6 char words allow edit distance 1, 7+ char words distance 2
 *    (Damerau: an adjacent transposition such as "pnuemonia" costs 1);
 *  - candidate tokens are prefiltered by length difference, so the scan
 *    never runs the distance matrix over the whole vocabulary;
 *  - at most [MAX_FUZZY_WORDS] query words and [MAX_FUZZY_RESULTS] ids;
 *  - every query word must match a token of the same entity, and at
 *    least one word must be inexact (an all-exact query is the exact
 *    search's job, not the fallback's).
 */

internal const val MAX_FUZZY_WORDS = 4
internal const val MAX_FUZZY_RESULTS = 50

/** Edit-distance budget for one query word, by its length. 0 = exact only. */
internal fun typoThreshold(wordLength: Int): Int = when {
    wordLength < 4 -> 0
    wordLength <= 6 -> 1
    else -> 2
}

/**
 * Damerau-Levenshtein (optimal string alignment) distance between [a] and
 * [b], or null when it exceeds [max]. Rows bail out as soon as every cell
 * is over budget, keeping the bounded scan cheap.
 */
internal fun boundedEditDistance(a: String, b: String, max: Int): Int? {
    if (kotlin.math.abs(a.length - b.length) > max) return null
    if (a == b) return 0
    var prevPrev: IntArray? = null
    var prev = IntArray(b.length + 1) { it }
    for (i in 1..a.length) {
        val cur = IntArray(b.length + 1)
        cur[0] = i
        var rowMin = cur[0]
        for (j in 1..b.length) {
            val cost = if (a[i - 1] == b[j - 1]) 0 else 1
            var best = minOf(prev[j] + 1, cur[j - 1] + 1, prev[j - 1] + cost)
            // Adjacent transposition ("pnuemonia" -> "pneumonia") costs 1.
            if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
                best = minOf(best, prevPrev!![j - 2] + 1)
            }
            cur[j] = best
            if (best < rowMin) rowMin = best
        }
        if (rowMin > max) return null
        prevPrev = prev
        prev = cur
    }
    return prev[b.length].takeIf { it <= max }
}

/** Token -> entity ids, built from (entityId, normalised name/alias) pairs. */
internal fun buildSearchTokenIndex(
    pairs: Iterable<Pair<String, String>>
): Map<String, Set<String>> {
    val index = HashMap<String, MutableSet<String>>()
    for ((entityId, normalised) in pairs) {
        for (token in normalised.split(' ')) {
            if (token.isNotEmpty()) index.getOrPut(token) { LinkedHashSet() }.add(entityId)
        }
    }
    return index
}

/**
 * Entity ids whose name/alias tokens fuzzy-match every word in [words]
 * (already normalised), best (lowest total distance) first. Empty when
 * the query is out of bounds or nothing is within budget.
 */
internal fun fuzzySearchIds(
    words: List<String>,
    tokenIndex: Map<String, Set<String>>,
    cap: Int = MAX_FUZZY_RESULTS
): List<String> {
    if (words.isEmpty() || words.size > MAX_FUZZY_WORDS) return emptyList()
    // A single word that is already a name/alias token is an exact query,
    // never a typo: "prednisone" must not fuzzy-surface prednisolone
    // (distance 2) if filters happened to hide the exact hit.
    if (words.size == 1 && words[0] in tokenIndex) return emptyList()
    // Per word: entity id -> best distance for that word.
    var combined: Map<String, Pair<Int, Int>>? = null // id -> (total, worst)
    for (word in words) {
        val threshold = typoThreshold(word.length)
        val perWord = HashMap<String, Int>()
        if (threshold == 0) {
            tokenIndex[word]?.forEach { perWord[it] = 0 }
        } else {
            for ((token, ids) in tokenIndex) {
                if (kotlin.math.abs(token.length - word.length) > threshold) continue
                val distance = boundedEditDistance(word, token, threshold) ?: continue
                for (id in ids) {
                    val known = perWord[id]
                    if (known == null || distance < known) perWord[id] = distance
                }
            }
        }
        if (perWord.isEmpty()) return emptyList()
        combined = if (combined == null) {
            perWord.mapValues { (_, d) -> d to d }
        } else {
            val next = HashMap<String, Pair<Int, Int>>()
            for ((id, d) in perWord) {
                val before = combined[id] ?: continue
                next[id] = (before.first + d) to maxOf(before.second, d)
            }
            if (next.isEmpty()) return emptyList()
            next
        }
    }
    return combined.orEmpty().entries
        .filter { it.value.first > 0 } // all-exact is not a typo fallback
        .sortedWith(compareBy({ it.value.first }, { it.value.second }, { it.key }))
        .take(cap)
        .map { it.key }
}

/**
 * Typo-fallback ids for the contextual counts ([KnowledgeDb.facetCounts] /
 * [KnowledgeDb.classCounts]), mirroring [KnowledgeDb.count]: the counts
 * route through the fuzzy spec only when the exact search they describe
 * found nothing, so under a typo query they describe the same fuzzy
 * result set browse() shows instead of reading zero (which hid filter
 * kinds). Deep (organism-profile) search never falls back, exactly as
 * in browse()/count(). [exactCount] is the exact count of the counts'
 * own relaxed spec (same-kind filter / classId already removed).
 */
internal fun typoCountsFallbackIds(
    words: List<String>,
    exactCount: Int,
    deep: Boolean,
    tokenIndex: Map<String, Set<String>>
): List<String> =
    if (deep || exactCount > 0) emptyList()
    else fuzzySearchIds(words, tokenIndex)
