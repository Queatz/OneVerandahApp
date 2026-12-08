package apap.oneverandah.chat

import apap.oneverandah.api.STUDY_MESH_PROMPT_VERSION
import apap.oneverandah.api.STUDY_MESH_SCHEMA_VERSION
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

/**
 * Cache coordinates for one mesh AI call. Schema and prompt versions are part of the
 * key so a prompt or payload change invalidates every cached answer.
 */
data class StudyMeshCacheKey(
    val step: String,
    val textLanguageTag: String,
    val languageTag: String,
    val input: String,
) {
    fun fingerprint(): String {
        val material = listOf(
            step,
            textLanguageTag,
            languageTag,
            STUDY_MESH_SCHEMA_VERSION.toString(),
            STUDY_MESH_PROMPT_VERSION.toString(),
            input,
        ).joinToString("") { field -> "${field.length}:$field" }
        val digest = MessageDigest.getInstance("SHA-256").digest(material.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { byte -> "%02x".format(byte) }
    }
}

/**
 * Bounded in-memory cache for mesh AI answers. Callers with the same key share one
 * provider call: the second arrival waits on the first and then reads its result.
 */
class StudyMeshCache(private val maxEntries: Int = DEFAULT_MAX_ENTRIES) {
    private val mutex = Mutex()
    private val entries = object : LinkedHashMap<String, Row>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Row>?): Boolean =
            maxEntries > 0 && size > maxEntries
    }
    private val gates = ConcurrentHashMap<String, Mutex>()

    suspend fun <T : Any> getOrPut(key: StudyMeshCacheKey, load: suspend () -> T): T {
        if (maxEntries <= 0) return load()
        val fingerprint = key.fingerprint()
        val gate = gates.computeIfAbsent(fingerprint) { Mutex() }
        return gate.withLock {
            val cached = mutex.withLock { entries[fingerprint]?.takeIf { it.key == key }?.value }
            if (cached != null) {
                @Suppress("UNCHECKED_CAST")
                return@withLock cached as T
            }
            val value = load()
            mutex.withLock { entries[fingerprint] = Row(key, value) }
            // Only unlocked gates are pruned, so an in-flight call is never duplicated.
            if (gates.size > maxEntries * 4) {
                gates.entries.removeIf { (other, otherGate) -> other != fingerprint && !otherGate.isLocked }
            }
            value
        }
    }

    private data class Row(val key: StudyMeshCacheKey, val value: Any)

    companion object {
        const val DEFAULT_MAX_ENTRIES: Int = 256
    }
}
