package apap.oneverandah.api

import kotlinx.serialization.Serializable
import kotlin.math.max
import kotlin.math.sqrt

const val STUDY_GARDEN_PHRASES_PER_GARDEN = 6
const val STUDY_GARDEN_EMOJI_COUNT = 3
const val STUDY_GARDEN_GRID_SIZE = 48
const val STUDY_GARDEN_MAP_SIZE = 1000

@Serializable
data class StudyGardenWorld(
    val gardens: List<StudyGarden> = emptyList(),
    val musicUrl: String? = null,
)

@Serializable
data class StudyGarden(
    val index: Int,
    val theme: String,
    val tholoi: List<StudyGardenTholos>,
    val layout: StudyGardenLayout? = null,
)

@Serializable
data class StudyGardenTholos(
    val id: String,
    val phrase: String,
    val x: Float,
    val y: Float,
    val emojis: List<String> = emptyList(),
)

@Serializable
data class StudyGardenLayout(
    val spawn: StudyGardenPoint = StudyGardenPoint(0.5f, 0.5f),
    val ponds: List<StudyGardenPond> = emptyList(),
    val bridges: List<StudyGardenBridge> = emptyList(),
    val paths: List<StudyGardenPath> = emptyList(),
    val features: List<StudyGardenFeature> = emptyList(),
    val palette: StudyGardenPalette = StudyGardenPalette(),
)

@Serializable
data class StudyGardenPoint(val x: Float, val y: Float)

@Serializable
data class StudyGardenPond(
    val id: String,
    val x: Float,
    val y: Float,
    val radius: Float,
)

@Serializable
data class StudyGardenBridge(
    val id: String,
    val from: StudyGardenPoint,
    val to: StudyGardenPoint,
    val width: Float = 0.035f,
)

@Serializable
data class StudyGardenPath(
    val id: String,
    val points: List<StudyGardenPoint>,
    val width: Float = 0.025f,
)

@Serializable
enum class StudyGardenFeatureKind {
    FLOWER,
    TREE,
    PLANT,
    ANIMAL,
    BUG,
    BENCH,
    ROCK,
    STATUE,
    LANTERN,
}

@Serializable
data class StudyGardenFeature(
    val id: String,
    val kind: StudyGardenFeatureKind,
    val emoji: String,
    val x: Float,
    val y: Float,
    val scale: Float = 1f,
)

@Serializable
data class StudyGardenPalette(
    val ground: String = "#263b37",
    val path: String = "#788477",
    val water: String = "#476d73",
    val accent: String = "#c5b88a",
    val fog: String = "#a9b5b0",
)

fun StudyGarden.hasPhraseEmojis(): Boolean =
    tholoi.isNotEmpty() && tholoi.all { it.emojis.size == STUDY_GARDEN_EMOJI_COUNT }

fun StudyGarden.isPlayable(): Boolean = hasPhraseEmojis() && layout != null

fun studyGardenIsWalkable(layout: StudyGardenLayout, x: Float, y: Float): Boolean {
    if (x !in 0f..1f || y !in 0f..1f) return false
    val insidePond = layout.ponds.any { pond ->
        val dx = x - pond.x
        val dy = y - pond.y
        dx * dx + dy * dy <= pond.radius * pond.radius
    }
    if (!insidePond) return true
    return layout.bridges.any { bridge ->
        distanceToSegment(x, y, bridge.from, bridge.to) <= max(bridge.width, 0f) / 2f
    }
}

fun studyPracticeExamples(session: StudySessionResponse): List<StudyExampleSentence> {
    val examples = session.sentences.flatMap { sentence ->
        sentence.tokens.flatMap { it.exampleSentences }
    } + session.practiceSentences
    val seen = linkedSetOf<String>()
    return examples.mapNotNull { example ->
        val text = example.text.trim()
        val translation = example.translation.trim()
        if (text.isEmpty() && translation.isEmpty()) return@mapNotNull null
        val meaning = translation.ifEmpty { text }
        val key = "${meaning.lowercase()}|${text.lowercase()}"
        if (seen.add(key)) example.copy(text = text, translation = meaning) else null
    }
}

fun studyPracticePhrases(session: StudySessionResponse): List<String> =
    studyPracticeExamples(session).map { it.text }.filter(String::isNotBlank)

fun mergeStudyGardenWorlds(
    existing: StudyGardenWorld?,
    incoming: StudyGardenWorld,
): StudyGardenWorld {
    if (existing == null) return incoming
    val existingByIndex = existing.gardens.associateBy { it.index }
    val incomingByIndex = incoming.gardens.associateBy { it.index }
    val gardens = (existing.gardens.map { old ->
        val new = incomingByIndex[old.index] ?: return@map old
        mergeGarden(old, new)
    } + incoming.gardens.filter { it.index !in existingByIndex })
        .distinctBy { it.index }
        .sortedBy { it.index }
    return StudyGardenWorld(
        gardens = gardens,
        musicUrl = existing.musicUrl?.takeIf(String::isNotBlank) ?: incoming.musicUrl,
    )
}

private fun mergeGarden(existing: StudyGarden, incoming: StudyGarden): StudyGarden {
    val incomingTholoi = incoming.tholoi.associateBy { it.id }
    val tholoi = (existing.tholoi.map { old ->
        val new = incomingTholoi[old.id] ?: return@map old
        old.copy(emojis = old.emojis.ifEmpty { new.emojis })
    } + incoming.tholoi.filter { new -> existing.tholoi.none { it.id == new.id } })
    return existing.copy(
        theme = existing.theme.ifBlank { incoming.theme },
        tholoi = tholoi,
        layout = existing.layout ?: incoming.layout,
    )
}

private fun distanceToSegment(x: Float, y: Float, from: StudyGardenPoint, to: StudyGardenPoint): Float {
    val dx = to.x - from.x
    val dy = to.y - from.y
    val lengthSquared = dx * dx + dy * dy
    if (lengthSquared <= 0f) return distance(x, y, from.x, from.y)
    val projection = (((x - from.x) * dx + (y - from.y) * dy) / lengthSquared).coerceIn(0f, 1f)
    return distance(x, y, from.x + projection * dx, from.y + projection * dy)
}

private fun distance(x1: Float, y1: Float, x2: Float, y2: Float): Float {
    val dx = x1 - x2
    val dy = y1 - y2
    return sqrt(dx * dx + dy * dy)
}