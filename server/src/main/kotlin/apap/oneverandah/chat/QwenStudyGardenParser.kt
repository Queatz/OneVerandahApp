package apap.oneverandah.chat

import apap.oneverandah.api.StudyGarden
import apap.oneverandah.api.StudyGardenBridge
import apap.oneverandah.api.StudyGardenFeature
import apap.oneverandah.api.StudyGardenFeatureKind
import apap.oneverandah.api.StudyGardenLayout
import apap.oneverandah.api.StudyGardenPalette
import apap.oneverandah.api.StudyGardenPath
import apap.oneverandah.api.StudyGardenPoint
import apap.oneverandah.api.StudyGardenPond
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

internal object QwenStudyGardenParser {
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false; isLenient = true }

    fun parseThemes(content: String): List<String> {
        val root = parseRoot(content)
        val items = when (root) {
            is JsonArray -> root
            is JsonObject -> root.array("themes") ?: root.array("gardens") ?: root.array("items")
            else -> null
        } ?: throw IllegalArgumentException("Garden theme response did not contain a theme list.")
        return items.mapNotNull { item ->
            when (item) {
                is JsonPrimitive -> item.contentOrNull?.trim()?.takeIf(String::isNotEmpty)
                is JsonObject -> item.string("theme") ?: item.string("name")
                else -> null
            }
        }
    }

    fun parsePhraseEmojis(content: String, garden: StudyGarden): Map<String, List<String>> {
        val root = parseRoot(content)
        val result = linkedMapOf<String, List<String>>()
        if (root is JsonObject) {
            val keyed = root.obj("emojis") ?: root.obj("phrases")
            keyed?.forEach { (id, value) ->
                stringList(value).takeIf { it.isNotEmpty() }?.let { result[id] = it }
            }
        }
        val entries = when (root) {
            is JsonArray -> root
            is JsonObject -> root.array("tholoi") ?: root.array("phrases") ?: root.array("emojis") ?: root.array("items")
            else -> null
        }
        entries?.forEachIndexed { index, item ->
            val id = (item as? JsonObject)?.let { it.string("tholosId") ?: it.string("id") }
            val tholos = id?.let { targetId -> garden.tholoi.firstOrNull { it.id == targetId } }
                ?: garden.tholoi.getOrNull(index)
            if (tholos != null) {
                val emojis = if (item is JsonObject) {
                    stringList(item["emojis"] ?: item["emojiTriplet"] ?: item["emojiTriple"])
                        .ifEmpty {
                            listOfNotNull(item.string("emoji1"), item.string("emoji2"), item.string("emoji3"))
                        }
                } else {
                    stringList(item)
                }
                if (emojis.isNotEmpty() && tholos.id !in result) result[tholos.id] = emojis
            }
        }
        return result
    }

    fun parseLayout(content: String): StudyGardenLayout {
        val root = parseRoot(content) as? JsonObject
            ?: throw IllegalArgumentException("Garden layout response must be a JSON object.")
        val spawn = root.point("spawn") ?: StudyGardenPoint(0.5f, 0.5f)
        val ponds = root.array("ponds").orEmpty().mapIndexedNotNull { index, item ->
            val objectValue = item as? JsonObject ?: return@mapIndexedNotNull null
            val center = objectValue.point("center")
            val x = center?.x ?: objectValue.float("x") ?: return@mapIndexedNotNull null
            val y = center?.y ?: objectValue.float("y") ?: return@mapIndexedNotNull null
            val radius = objectValue.float("radius") ?: return@mapIndexedNotNull null
            StudyGardenPond(objectValue.string("id") ?: "pond-$index", x, y, radius)
        }
        val bridges = root.array("bridges").orEmpty().mapIndexedNotNull { index, item ->
            val objectValue = item as? JsonObject ?: return@mapIndexedNotNull null
            val from = objectValue.point("from") ?: objectValue.point("start") ?: return@mapIndexedNotNull null
            val to = objectValue.point("to") ?: objectValue.point("end") ?: return@mapIndexedNotNull null
            StudyGardenBridge(
                id = objectValue.string("id") ?: "bridge-$index",
                from = from,
                to = to,
                width = objectValue.float("width") ?: 0.035f,
            )
        }
        val paths = root.array("paths").orEmpty().mapIndexedNotNull { index, item ->
            val objectValue = item as? JsonObject ?: return@mapIndexedNotNull null
            val points = objectValue.array("points").orEmpty().mapNotNull(::point)
            if (points.size < 2) return@mapIndexedNotNull null
            StudyGardenPath(
                id = objectValue.string("id") ?: "path-$index",
                points = points,
                width = objectValue.float("width") ?: 0.025f,
            )
        }
        val features = root.array("features").orEmpty().mapIndexedNotNull { index, item ->
            val objectValue = item as? JsonObject ?: return@mapIndexedNotNull null
            val x = objectValue.float("x") ?: return@mapIndexedNotNull null
            val y = objectValue.float("y") ?: return@mapIndexedNotNull null
            val emoji = objectValue.string("emoji") ?: return@mapIndexedNotNull null
            val kindName = objectValue.string("kind")?.uppercase()
            val kind = kindName?.let { name -> StudyGardenFeatureKind.entries.firstOrNull { it.name == name } }
                ?: inferFeatureKind(emoji)
            StudyGardenFeature(
                id = objectValue.string("id") ?: "feature-$index",
                kind = kind,
                emoji = emoji,
                x = x,
                y = y,
                scale = objectValue.float("scale") ?: 1f,
            )
        }
        val paletteObject = root.obj("palette")
        val palette = StudyGardenPalette(
            ground = paletteObject?.string("ground") ?: StudyGardenPalette().ground,
            path = paletteObject?.string("path") ?: StudyGardenPalette().path,
            water = paletteObject?.string("water") ?: StudyGardenPalette().water,
            accent = paletteObject?.string("accent") ?: StudyGardenPalette().accent,
            fog = paletteObject?.string("fog") ?: StudyGardenPalette().fog,
        )
        return StudyGardenLayout(
            spawn = spawn,
            ponds = ponds,
            bridges = bridges,
            paths = paths,
            features = features,
            palette = palette,
        )
    }

    private fun parseRoot(content: String): JsonElement =
        json.parseToJsonElement(extractJson(stripJsonFences(content)))

    private fun extractJson(content: String): String {
        val start = content.indexOfFirst { it == '{' || it == '[' }
        if (start < 0) throw IllegalArgumentException("Garden response did not contain JSON.")
        var depth = 0
        var quoted = false
        var escaped = false
        for (index in start until content.length) {
            val char = content[index]
            if (quoted) {
                if (escaped) escaped = false else if (char == '\\') escaped = true else if (char == '"') quoted = false
            } else {
                when (char) {
                    '"' -> quoted = true
                    '{', '[' -> depth += 1
                    '}', ']' -> {
                        depth -= 1
                        if (depth == 0) return content.substring(start, index + 1)
                    }
                }
            }
        }
        throw IllegalArgumentException("Garden response contained incomplete JSON.")
    }

    private fun point(element: JsonElement?): StudyGardenPoint? = when (element) {
        is JsonArray -> {
            val x = element.getOrNull(0)?.floatValue()
            val y = element.getOrNull(1)?.floatValue()
            if (x != null && y != null) StudyGardenPoint(x, y) else null
        }
        is JsonObject -> {
            val x = element.float("x")
            val y = element.float("y")
            if (x != null && y != null) StudyGardenPoint(x, y) else null
        }
        else -> null
    }

    private fun JsonObject.point(key: String): StudyGardenPoint? = point(this[key])
    private fun JsonObject.string(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull
    private fun JsonObject.float(key: String): Float? = this[key]?.floatValue()
    private fun JsonObject.array(key: String): JsonArray? = this[key] as? JsonArray
    private fun JsonObject.obj(key: String): JsonObject? = this[key] as? JsonObject
    private fun JsonElement.floatValue(): Float? = (this as? JsonPrimitive)?.contentOrNull?.toFloatOrNull()

    private fun stringList(element: JsonElement?): List<String> = when (element) {
        is JsonArray -> element.mapNotNull { (it as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf(String::isNotEmpty) }
        is JsonPrimitive -> element.contentOrNull?.trim()?.takeIf(String::isNotEmpty)?.let(::listOf).orEmpty()
        else -> emptyList()
    }

    private fun inferFeatureKind(emoji: String): StudyGardenFeatureKind = when (emoji) {
        "🌳", "🌲", "🌴", "🎋" -> StudyGardenFeatureKind.TREE
        "🌸", "🌼", "🌷", "🌺", "🪷" -> StudyGardenFeatureKind.FLOWER
        "🪴", "🌿", "🍃", "🌱" -> StudyGardenFeatureKind.PLANT
        "🐇", "🐈", "🦌", "🐸", "🐟", "🦆" -> StudyGardenFeatureKind.ANIMAL
        "🦋", "🐝", "🐞", "🪲" -> StudyGardenFeatureKind.BUG
        "🪑", "🪵" -> StudyGardenFeatureKind.BENCH
        "🪨", "🗿" -> StudyGardenFeatureKind.ROCK
        "🏮", "🕯️" -> StudyGardenFeatureKind.LANTERN
        else -> StudyGardenFeatureKind.STATUE
    }
}