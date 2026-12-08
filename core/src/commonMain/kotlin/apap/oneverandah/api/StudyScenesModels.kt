package apap.oneverandah.api

import kotlinx.serialization.Serializable

const val STUDY_SCENES_MIN_COUNT = 1
const val STUDY_SCENES_MAX_COUNT = 4

@Serializable
data class StudyScenesWorld(
    val scenes: List<StudyScene> = emptyList(),
)

@Serializable
data class StudyScene(
    val id: String,
    val title: String,
    val description: String,
    val sentenceIndexes: List<Int>,
    val backgroundImageUrl: String? = null,
    val bubbles: List<StudySceneBubble> = emptyList(),
)

@Serializable
data class StudySceneBubble(
    val id: String,
    val sentenceIndex: Int,
    /** Left edge, normalized against the background image width. */
    val x: Float,
    /** Top edge, normalized against the background image height. */
    val y: Float,
    val width: Float,
    val height: Float,
)

/** Merge generated assets without allowing stale snapshots to discard completed work. */
fun mergeStudyScenesWorlds(
    existing: StudyScenesWorld?,
    incoming: StudyScenesWorld,
): StudyScenesWorld {
    if (existing == null) return incoming
    val incomingById = incoming.scenes.associateBy { it.id }
    val scenes = (existing.scenes.map { old ->
        val new = incomingById[old.id] ?: return@map old
        old.copy(
            title = old.title.ifBlank { new.title },
            description = old.description.ifBlank { new.description },
            sentenceIndexes = old.sentenceIndexes.ifEmpty { new.sentenceIndexes },
            backgroundImageUrl = old.backgroundImageUrl?.takeIf(String::isNotBlank)
                ?: new.backgroundImageUrl,
            bubbles = old.bubbles.ifEmpty { new.bubbles },
        )
    } + incoming.scenes.filter { new -> existing.scenes.none { it.id == new.id } })
        .distinctBy { it.id }
    return StudyScenesWorld(scenes = scenes)
}