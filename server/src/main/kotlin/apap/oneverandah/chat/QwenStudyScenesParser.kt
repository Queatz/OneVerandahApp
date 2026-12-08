package apap.oneverandah.chat

import apap.oneverandah.api.StudyScene
import apap.oneverandah.api.StudySceneBubble
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

internal object QwenStudyScenesParser {
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false; isLenient = true }

    fun parsePlan(content: String): List<StudySceneDesign> {
        val root = parseRoot(content)
        val scenes = when (root) {
            is JsonArray -> root
            is JsonObject -> root.array("scenes") ?: root.array("items")
            else -> null
        } ?: throw IllegalArgumentException("Study Scenes response did not contain a scene list.")
        return scenes.mapIndexedNotNull { index, element ->
            val item = element as? JsonObject ?: return@mapIndexedNotNull null
            val indexes = item.array("sentenceIndexes")
                ?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull?.toIntOrNull() }
                .orEmpty()
            StudySceneDesign(
                id = item.string("id")?.trim()?.takeIf(String::isNotEmpty) ?: "scene-${index + 1}",
                title = item.string("title")?.trim().orEmpty(),
                description = item.string("description")?.trim().orEmpty(),
                sentenceIndexes = indexes,
            )
        }
    }

    fun parseBubbleLayout(content: String, scene: StudyScene): List<StudySceneBubble> {
        val root = parseRoot(content)
        val bubbles = when (root) {
            is JsonArray -> root
            is JsonObject -> root.array("bubbles") ?: root.array("items")
            else -> null
        } ?: throw IllegalArgumentException("Study Scene layout response did not contain a bubble list.")
        return bubbles.mapIndexedNotNull { index, element ->
            val item = element as? JsonObject ?: return@mapIndexedNotNull null
            val sentenceIndex = item.int("sentenceIndex") ?: scene.sentenceIndexes.getOrNull(index)
                ?: return@mapIndexedNotNull null
            val x = item.float("x") ?: return@mapIndexedNotNull null
            val y = item.float("y") ?: return@mapIndexedNotNull null
            val width = item.float("width") ?: return@mapIndexedNotNull null
            val height = item.float("height") ?: return@mapIndexedNotNull null
            StudySceneBubble(
                id = item.string("id")?.trim()?.takeIf(String::isNotEmpty)
                    ?: "${scene.id}-bubble-${index + 1}",
                sentenceIndex = sentenceIndex,
                x = x,
                y = y,
                width = width,
                height = height,
            )
        }
    }

    private fun parseRoot(content: String): JsonElement =
        json.parseToJsonElement(extractJson(stripJsonFences(content)))

    private fun extractJson(content: String): String {
        val start = content.indexOfFirst { it == '{' || it == '[' }
        if (start < 0) throw IllegalArgumentException("Study Scenes response did not contain JSON.")
        var depth = 0
        var quoted = false
        var escaped = false
        for (index in start until content.length) {
            val char = content[index]
            if (quoted) {
                if (escaped) escaped = false
                else if (char == '\\') escaped = true
                else if (char == '"') quoted = false
            } else {
                when (char) {
                    '"' -> quoted = true
                    '{', '[' -> depth++
                    '}', ']' -> {
                        depth--
                        if (depth == 0) return content.substring(start, index + 1)
                    }
                }
            }
        }
        throw IllegalArgumentException("Study Scenes response contained incomplete JSON.")
    }

    private fun JsonObject.string(key: String): String? =
        (this[key] as? JsonPrimitive)?.contentOrNull

    private fun JsonObject.int(key: String): Int? =
        (this[key] as? JsonPrimitive)?.contentOrNull?.toIntOrNull()

    private fun JsonObject.float(key: String): Float? =
        (this[key] as? JsonPrimitive)?.contentOrNull?.toFloatOrNull()

    private fun JsonObject.array(key: String): JsonArray? = this[key] as? JsonArray
}