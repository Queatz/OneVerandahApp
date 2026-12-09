package apap.oneverandah.chat

import apap.oneverandah.api.StudyMeshChunk
import apap.oneverandah.api.StudyMeshGlossHints
import apap.oneverandah.api.StudyMeshGlossPattern
import apap.oneverandah.api.StudyMeshGrammarCard
import apap.oneverandah.api.StudyMeshMood
import apap.oneverandah.api.StudyMeshParadigm
import apap.oneverandah.api.StudyMeshParadigmResult
import apap.oneverandah.api.StudyMeshRealization
import apap.oneverandah.api.StudyMeshRole
import apap.oneverandah.api.StudyMeshSeed
import apap.oneverandah.api.StudyMeshSlots
import apap.oneverandah.api.StudyMeshWord
import apap.oneverandah.api.StudyMeshWordSource
import apap.oneverandah.api.studyMeshMoodFromWire
import apap.oneverandah.api.studyMeshTemplateValid
import apap.oneverandah.api.wireName
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

internal object QwenStudyMeshParser {
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false; isLenient = true }

    fun parseExtract(content: String, sentence: String, sentenceIndex: Int): MeshExtractPayload {
        val root = objectRoot(content, "Study Mesh extraction")
        val seedObject = root.obj("seed") ?: root
        val slotsObject = seedObject.obj("slots")
            ?: throw IllegalArgumentException("Study Mesh extraction response did not contain slots.")
        val verb = slotsObject.string("verb")?.trim().orEmpty()
        val words = (root.array("words") ?: root.array("lexicon") ?: JsonArray(emptyList()))
            .mapNotNull { parseWord(it, StudyMeshWordSource.STUDY_TEXT) }
            .distinctBy { it.id }
        val slots = StudyMeshSlots(
            time = slotsObject.string("time")?.trim()?.takeIf(String::isNotEmpty),
            subject = slotsObject.string("subject")?.trim()?.takeIf(String::isNotEmpty),
            verb = verb,
            objectSlot = slotsObject.string("object")?.trim()?.takeIf(String::isNotEmpty),
            modal = slotsObject.string("modal")?.trim()?.takeIf(String::isNotEmpty),
            soft = seedObject.bool("soft") ?: slotsObject.bool("soft") ?: false,
            neg = seedObject.bool("neg") ?: slotsObject.bool("neg") ?: false,
            mood = (seedObject.string("mood") ?: slotsObject.string("mood"))
                ?.let(::studyMeshMoodFromWire) ?: StudyMeshMood.PRESENT,
        )
        val chunks = (seedObject.array("chunks") ?: JsonArray(emptyList()))
            .mapNotNull { parseChunk(it) }
        return MeshExtractPayload(
            seed = StudyMeshSeed(
                id = "mesh-seed-$sentenceIndex",
                raw = sentence,
                reading = seedObject.string("reading")?.trim()?.takeIf(String::isNotEmpty),
                gloss = seedObject.string("gloss")?.trim().orEmpty(),
                sentenceIndex = sentenceIndex,
                slots = slots,
                chunks = chunks,
                embedded = seedObject.bool("embedded") ?: false,
            ),
            words = words,
            realizations = parseRealizations(root.array("realizations")),
            glossHints = parseGlossHints(root.obj("glossHints")),
            inflects = root.bool("inflects") ?: true,
        )
    }

    fun parseWords(content: String, source: StudyMeshWordSource): List<StudyMeshWord> {
        val root = objectRoot(content, "Study Mesh lexicon")
        val words = root.array("words") ?: root.array("lexicon")
            ?: throw IllegalArgumentException("Study Mesh lexicon response did not contain a word list.")
        return words.mapNotNull { parseWord(it, source) }.distinctBy { it.id }
    }

    fun parseParadigm(content: String): StudyMeshParadigmResult {
        val root = objectRoot(content, "Study Mesh paradigm")
        val paradigmObject = root.obj("paradigm") ?: root
        val glossPatterns = (paradigmObject.array("glossPatterns") ?: JsonArray(emptyList()))
            .mapNotNull { element ->
                when (element) {
                    is JsonPrimitive -> element.contentOrNull?.trim()?.takeIf(String::isNotEmpty)
                        ?.let { StudyMeshGlossPattern(template = it) }
                    is JsonObject -> element.string("template")?.trim()?.takeIf(String::isNotEmpty)?.let {
                        StudyMeshGlossPattern(
                            template = it,
                            mood = element.string("mood")?.let(::studyMeshMoodFromWire),
                            neg = element.bool("neg"),
                            soft = element.bool("soft"),
                        )
                    }
                    else -> null
                }
            }
        return StudyMeshParadigmResult(
            paradigm = StudyMeshParadigm(
                realizations = parseRealizations(paradigmObject.array("realizations")),
                glossCells = parseRealizations(paradigmObject.array("glossCells")),
                punctuation = paradigmObject.string("punctuation")?.trim().orEmpty(),
                glossPatterns = glossPatterns,
            ),
            glossHints = parseGlossHints(root.obj("glossHints")),
        )
    }

    fun parseGrammar(content: String): List<StudyMeshGrammarCard> {
        val root = objectRoot(content, "Study Mesh grammar")
        val cards = root.array("grammar") ?: root.array("cards")
            ?: throw IllegalArgumentException("Study Mesh grammar response did not contain a card list.")
        return cards.mapNotNull { element ->
            val item = element as? JsonObject ?: return@mapNotNull null
            val wordId = item.string("wordId")?.trim()?.takeIf(String::isNotEmpty) ?: return@mapNotNull null
            StudyMeshGrammarCard(
                wordId = wordId,
                note = item.string("note")?.trim().orEmpty(),
                realizations = parseRealizations(item.array("realizations")),
                glossCells = parseRealizations(item.array("glossCells")),
            )
        }.distinctBy { it.wordId }
    }

    fun parseNatural(content: String): List<String> {
        val root = objectRoot(content, "Study Mesh validation")
        val sentences = root.array("natural") ?: root.array("sentences") ?: root.array("naturalSentences")
            ?: throw IllegalArgumentException("Study Mesh validation response did not contain a sentence list.")
        return sentences.mapNotNull { (it as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf(String::isNotEmpty) }
            .distinct()
    }

    fun parseClauseSplit(content: String): List<String> {
        val root = objectRoot(content, "Study Mesh clause split")
        val clauses = root.array("clauses") ?: root.array("spans")
            ?: throw IllegalArgumentException("Study Mesh clause split response did not contain a clause list.")
        return clauses.mapNotNull { (it as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf(String::isNotEmpty) }
    }

    private fun parseWord(element: JsonElement, source: StudyMeshWordSource): StudyMeshWord? {
        val item = element as? JsonObject ?: return null
        val id = item.string("id")?.trim()?.takeIf(String::isNotEmpty) ?: return null
        val surface = item.string("surface")?.trim()?.takeIf(String::isNotEmpty) ?: return null
        val role = item.string("role")?.let(::role) ?: return null
        return StudyMeshWord(
            id = id,
            surface = surface,
            reading = item.string("reading")?.trim()?.takeIf(String::isNotEmpty),
            gloss = item.string("gloss")?.trim().orEmpty(),
            role = role,
            source = source,
            transitive = item.bool("transitive") ?: false,
            accepts = strings(item.array("accepts")),
            classes = strings(item.array("classes") ?: item.array("cats")),
            moods = moodList(item.array("moods")),
            glossByVerb = item.obj("glossByVerb")?.mapNotNull { (key, value) ->
                val gloss = (value as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf(String::isNotEmpty)
                    ?: return@mapNotNull null
                key.trim().takeIf(String::isNotEmpty)?.let { it to gloss }
            }?.toMap().orEmpty(),
        )
    }

    private fun parseChunk(element: JsonElement): StudyMeshChunk? {
        val item = element as? JsonObject ?: return null
        val text = item.string("text")?.takeIf(String::isNotEmpty) ?: return null
        return StudyMeshChunk(
            text = text,
            reading = item.string("reading")?.trim()?.takeIf(String::isNotEmpty),
            role = item.string("role")?.let(::role) ?: StudyMeshRole.PARTICLE,
            wordId = item.string("wordId")?.trim()?.takeIf(String::isNotEmpty),
            spaceAfter = item.bool("spaceAfter") ?: false,
            verbMarker = item.bool("verbMarker") ?: false,
        )
    }

    private fun parseRealizations(array: JsonArray?): List<StudyMeshRealization> =
        array?.mapNotNull { parseRealization(it) }.orEmpty().distinct()

    private fun parseRealization(element: JsonElement): StudyMeshRealization? {
        val item = element as? JsonObject ?: return null
        val template = (item.string("template") ?: item.string("surface") ?: item.string("gloss"))
            ?.trim()?.takeIf(::studyMeshTemplateValid) ?: return null
        return StudyMeshRealization(
            template = template,
            reading = item.string("reading")?.trim()?.takeIf(::studyMeshTemplateValid),
            mood = item.string("mood")?.let(::studyMeshMoodFromWire),
            neg = item.bool("neg"),
            soft = item.bool("soft"),
            agreesWith = item.string("agreesWith")?.trim()?.takeIf(String::isNotEmpty),
            wordId = item.string("wordId")?.trim()?.takeIf(String::isNotEmpty),
            modal = item.string("modal")?.trim()?.takeIf(String::isNotEmpty),
        )
    }

    private fun parseGlossHints(hints: JsonObject?): StudyMeshGlossHints? = hints?.let {
        StudyMeshGlossHints(
            moods = it.obj("moods")?.mapNotNull { (key, value) ->
                val mood = studyMeshMoodFromWire(key) ?: return@mapNotNull null
                val gloss = (value as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf(String::isNotEmpty)
                    ?: return@mapNotNull null
                mood.wireName() to gloss
            }?.toMap().orEmpty(),
            neg = it.string("neg")?.trim()?.takeIf(String::isNotEmpty) ?: "not",
            soft = it.string("soft")?.trim()?.takeIf(String::isNotEmpty) ?: "please",
            pattern = it.string("pattern")?.trim().orEmpty(),
        )
    }

    private fun role(value: String): StudyMeshRole? =
        StudyMeshRole.entries.firstOrNull { it.name.equals(value.trim(), ignoreCase = true) }

    private fun strings(array: JsonArray?): List<String> =
        array?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf(String::isNotEmpty) }
            .orEmpty().distinct()

    private fun moodList(array: JsonArray?): List<StudyMeshMood> =
        array?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull?.let(::studyMeshMoodFromWire) }
            .orEmpty().distinct()

    private fun objectRoot(content: String, context: String): JsonObject =
        parseRoot(content) as? JsonObject
            ?: throw IllegalArgumentException("$context response was not a JSON object.")

    private fun parseRoot(content: String): JsonElement =
        json.parseToJsonElement(extractJson(stripJsonFences(content)))

    private fun extractJson(content: String): String {
        val start = content.indexOfFirst { it == '{' || it == '[' }
        if (start < 0) throw IllegalArgumentException("Study Mesh response did not contain JSON.")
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
        throw IllegalArgumentException("Study Mesh response contained incomplete JSON.")
    }

    private fun JsonObject.string(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull

    private fun JsonObject.bool(key: String): Boolean? =
        (this[key] as? JsonPrimitive)?.contentOrNull?.trim()?.lowercase()?.let {
            when (it) {
                "true" -> true
                "false" -> false
                else -> null
            }
        }

    private fun JsonObject.obj(key: String): JsonObject? = this[key] as? JsonObject

    private fun JsonObject.array(key: String): JsonArray? = this[key] as? JsonArray
}

internal data class MeshExtractPayload(
    val seed: StudyMeshSeed,
    val words: List<StudyMeshWord>,
    val realizations: List<StudyMeshRealization>,
    val glossHints: StudyMeshGlossHints?,
    val inflects: Boolean,
)
