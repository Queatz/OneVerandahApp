package apap.oneverandah.api

import apap.oneverandah.model.Language
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.descriptors.element
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put

@Serializable
data class ChatRequest(
    val conversationId: String? = null,
    val message: String,
    val languageTag: String,
) {
    fun normalizedOrNull(): ChatRequest? {
        val normalizedMessage = message.trim().takeIf { it.isNotEmpty() } ?: return null
        return copy(
            conversationId = conversationId?.trim()?.takeIf { it.isNotEmpty() },
            message = normalizedMessage,
            languageTag = Language.fromTag(languageTag).tag,
        )
    }
}

@Serializable
data class ChatResponse(
    val conversationId: String,
    val message: ChatMessage,
    /**
     * True while a faster short reply is shown and the fuller reply is still running.
     * Final responses set this to false (default) so older clients ignore the field.
     */
    val partial: Boolean = false,
)

@Serializable
data class ChatHistoryResponse(
    val conversationId: String,
    val messages: List<ChatMessage>,
)

@Serializable
data class ChatMessage(
    val id: String,
    val sender: ChatSender,
    val text: String,
    val createdAt: Long,
    val miniApp: ChatMiniApp? = null,
    val followUpQuestions: List<String> = emptyList(),
)

@Serializable
enum class ChatSender {
    AI,
    YOU,
}

@Serializable
sealed interface ChatMiniApp

@Serializable
@SerialName("language_study")
data class LanguageStudyMiniApp(
    val sentence: String,
    val targetLanguageTag: String,
    val tokens: List<LanguageStudyToken>,
) : ChatMiniApp

@Serializable
data class LanguageStudyToken(
    val text: String,
    val definition: String,
    val contextualMeaning: String,
)

@Serializable
@SerialName("resident_card")
data class ResidentCardMiniApp(
    val residentId: String,
    val name: String,
    val address: String,
    val phone: String,
    val photo: String,
    val sex: String,
    val intro: String,
) : ChatMiniApp

@Serializable
@SerialName("fact")
data class FactMiniApp(
    val factId: String,
    val title: String,
    val body: String,
    val icon: String,
) : ChatMiniApp

@Serializable
data class SpeechRequest(
    val text: String,
    val languageTag: String,
) {
    fun normalizedOrNull(): SpeechRequest? {
        val normalizedText = text.trim().takeIf { it.isNotEmpty() } ?: return null
        return copy(
            text = normalizedText,
            languageTag = Language.normalizeContentTag(languageTag),
        )
    }
}

/**
 * Word-level timing for a synthesized utterance.
 *
 * Times are milliseconds from the start of the audio. Optional [beginIndex]/
 * [endIndex] are character offsets into the synthesized source text when the
 * TTS provider supplies them (end is exclusive when present).
 */
@Serializable
data class SpeechWordTiming(
    val text: String,
    val beginMs: Int,
    val endMs: Int,
    val beginIndex: Int = -1,
    val endIndex: Int = -1,
)

@Serializable
data class SpeechResponse(
    val audioBase64: String,
    val contentType: String,
    val words: List<SpeechWordTiming> = emptyList(),
)

/**
 * Progressive load state for a study token.
 *
 * - [PLAIN]: punctuation / non-lexical; never dissected
 * - [PENDING]: lexical token awaiting sentence dissection
 * - [READY]: full dissection available
 * - [ERROR]: reserved for UI-level failure presentation (optional on tokens)
 */
@Serializable
enum class StudyTokenStatus {
    PLAIN,
    PENDING,
    READY,
    ERROR,
}

/**
 * Request to open an on-demand language study session for arbitrary chat text.
 *
 * [languageTag] is the learner's language and is used for explanations
 * (literal meaning, register, context, synonym glosses, example translations).
 * The language of [text] itself is detected server-side for tokenization and
 * example sentence source text.
 *
 * `POST /api/chat/study` returns a lightweight skeleton (tokens only); full
 * meanings are filled via [StudyDissectSentenceRequest].
 */
@Serializable
data class StudySessionRequest(
    val text: String,
    val languageTag: String,
    val sourceMessageId: String? = null,
) {
    fun normalizedOrNull(): StudySessionRequest? {
        val normalizedText = text.trim().takeIf { it.isNotEmpty() } ?: return null
        return copy(
            text = normalizedText,
            languageTag = Language.normalizeLearnerLanguageTag(languageTag),
            sourceMessageId = sourceMessageId?.trim()?.takeIf { it.isNotEmpty() },
        )
    }
}

/** Request to translate lesson text before opening it as a study session. */
@Serializable
data class StudyTranslateRequest(
    val text: String,
    val targetLanguageTag: String,
    val sourceLanguageTag: String? = null,
) {
    fun normalizedOrNull(): StudyTranslateRequest? {
        val normalizedText = text.trim().takeIf { it.isNotEmpty() } ?: return null
        val targetTag = targetLanguageTag.trim().takeIf { it.isNotEmpty() } ?: return null
        return copy(
            text = normalizedText,
            targetLanguageTag = Language.normalizeLearnerLanguageTag(targetTag),
            sourceLanguageTag = sourceLanguageTag?.trim()?.takeIf { it.isNotEmpty() },
        )
    }
}

@Serializable
data class StudyQaTurn(
    val question: String,
    val answer: String,
    val pending: Boolean = false,
    val failed: Boolean = false,
    val id: String = "",
)

fun mergeStudyQaTurns(stored: List<StudyQaTurn>, incoming: List<StudyQaTurn>): List<StudyQaTurn> {
    val merged = stored.toMutableList()
    incoming.forEachIndexed { index, turn ->
        val matchIndex = if (turn.id.isNotBlank()) {
            merged.indexOfFirst { it.id == turn.id }
        } else {
            merged.indexOfFirst { it.id.isBlank() && it.question == turn.question }
                .takeIf { it >= 0 }
                ?: index.takeIf { merged.getOrNull(it)?.id.isNullOrBlank() && merged.getOrNull(it)?.question == turn.question }
                ?: -1
        }
        if (matchIndex < 0) {
            merged += turn
        } else {
            val storedTurn = merged[matchIndex]
            merged[matchIndex] = if (
                storedTurn.answer.isNotBlank() && (turn.pending || turn.answer.isBlank())
            ) {
                storedTurn
            } else {
                turn.copy(id = turn.id.ifBlank { storedTurn.id })
            }
        }
    }
    return merged.takeLast(20)
}

@Serializable
data class StudyQaRequest(
    val text: String,
    val textLanguageTag: String,
    val languageTag: String,
    val question: String,
    val history: List<StudyQaTurn> = emptyList(),
    val sessionId: String? = null,
) {
    fun normalizedOrNull(): StudyQaRequest? {
        val normalizedText = text.trim().takeIf(String::isNotEmpty) ?: return null
        val normalizedQuestion = question.trim().takeIf(String::isNotEmpty) ?: return null
        val normalizedHistory = history.mapNotNull { turn ->
            val q = turn.question.trim()
            val a = turn.answer.trim()
            if (q.isEmpty() || a.isEmpty()) null else StudyQaTurn(q, a)
        }.takeLast(20)
        return copy(
            text = normalizedText,
            textLanguageTag = Language.normalizeContentTag(textLanguageTag),
            languageTag = Language.normalizeLearnerLanguageTag(languageTag),
            question = normalizedQuestion,
            history = normalizedHistory,
            sessionId = sessionId?.trim()?.takeIf(String::isNotEmpty),
        )
    }
}

@Serializable
data class StudyQaResponse(
    val answer: String,
    val session: StudySessionResponse? = null,
    val queued: Boolean = false,
)

@Serializable
data class StudyInspectionRequest(
    val text: String,
    val textLanguageTag: String,
    val languageTag: String,
    val sentences: List<String>,
) {
    fun normalizedOrNull(): StudyInspectionRequest? {
        val normalizedText = text.trim().takeIf(String::isNotEmpty) ?: return null
        val normalizedSentences = sentences.map(String::trim).filter(String::isNotEmpty)
        if (normalizedSentences.isEmpty()) return null
        return copy(
            text = normalizedText,
            textLanguageTag = Language.normalizeContentTag(textLanguageTag),
            languageTag = Language.normalizeLearnerLanguageTag(languageTag),
            sentences = normalizedSentences,
        )
    }
}

@Serializable
data class StudyInspectionToken(
    val text: String,
    val mappingId: String? = null,
)

@Serializable
data class StudyInspectionSentence(
    val sourceText: String,
    val translatedText: String,
    val sourceTokens: List<StudyInspectionToken> = emptyList(),
    val translatedTokens: List<StudyInspectionToken> = emptyList(),
)

@Serializable
data class StudyInspection(
    val translation: String,
    val sentences: List<StudyInspectionSentence> = emptyList(),
)

@Serializable
data class StudyDescribeRequest(
    val text: String,
    val textLanguageTag: String,
    val languageTag: String,
    val examples: List<StudyExampleSentence> = emptyList(),
) {
    fun normalizedOrNull(): StudyDescribeRequest? {
        val normalizedText = text.trim().takeIf(String::isNotEmpty) ?: return null
        return copy(
            text = normalizedText,
            textLanguageTag = Language.normalizeContentTag(textLanguageTag),
            languageTag = Language.normalizeLearnerLanguageTag(languageTag),
            examples = examples.mapNotNull { example ->
                val exampleText = example.text.trim().takeIf(String::isNotEmpty) ?: return@mapNotNull null
                example.copy(text = exampleText, translation = example.translation.trim())
            },
        )
    }
}

@Serializable
data class StudyDescribePassage(
    val title: String,
    val text: String,
    val translation: String,
    val sentences: List<StudyInspectionSentence> = emptyList(),
)

const val STUDY_DESCRIBE_PASSAGE_COUNT = 4

@Serializable
data class StudyGroupsRequest(
    val text: String,
    val textLanguageTag: String,
    val languageTag: String,
    val examples: List<StudyExampleSentence> = emptyList(),
) {
    fun normalizedOrNull(): StudyGroupsRequest? {
        val normalizedText = text.trim().takeIf(String::isNotEmpty) ?: return null
        return copy(
            text = normalizedText,
            textLanguageTag = Language.normalizeContentTag(textLanguageTag),
            languageTag = Language.normalizeLearnerLanguageTag(languageTag),
            examples = examples.mapNotNull { example ->
                val exampleText = example.text.trim().takeIf(String::isNotEmpty) ?: return@mapNotNull null
                example.copy(text = exampleText, translation = example.translation.trim())
            },
        )
    }
}

@Serializable
data class StudyStructuresRequest(
    val text: String,
    val textLanguageTag: String,
    val languageTag: String,
) {
    fun normalizedOrNull(): StudyStructuresRequest? {
        val normalizedText = text.trim().takeIf(String::isNotEmpty) ?: return null
        return copy(
            text = normalizedText,
            textLanguageTag = Language.normalizeContentTag(textLanguageTag),
            languageTag = Language.normalizeLearnerLanguageTag(languageTag),
        )
    }
}

@Serializable
data class StudyStructureExample(
    val text: String,
    val translation: String,
)

@Serializable
data class StudyStructureVariation(
    val text: String,
    val pronunciation: String = "",
    val translation: String,
)

@Serializable
data class StudyStructure(
    val pattern: String,
    val examplesFromText: List<StudyStructureExample> = emptyList(),
    val explanation: String,
    val variations: List<StudyStructureVariation> = emptyList(),
)

@Serializable
data class StudyWordGroupItem(
    val text: String,
    val gloss: String,
    val emoji: String = "",
    val inSession: Boolean = false,
)

@Serializable
data class StudyWordGroup(
    val name: String,
    val category: String = "",
    val isOrdered: Boolean = false,
    val items: List<StudyWordGroupItem> = emptyList(),
    val usageNote: String? = null,
)

@Serializable
data class StudyWordEmojiTarget(
    val word: String,
    val meaning: String,
)

@Serializable
data class StudyWordEmojisRequest(
    val textLanguageTag: String,
    val words: List<StudyWordEmojiTarget>,
) {
    fun normalizedOrNull(): StudyWordEmojisRequest? {
        val normalizedWords = words.mapNotNull { target ->
            val word = target.word.trim().takeIf(String::isNotEmpty) ?: return@mapNotNull null
            val meaning = target.meaning.trim().takeIf(String::isNotEmpty) ?: return@mapNotNull null
            target.copy(word = word, meaning = meaning)
        }.distinctBy { it.word.lowercase() }
        if (normalizedWords.isEmpty()) return null
        return copy(
            textLanguageTag = Language.normalizeContentTag(textLanguageTag),
            words = normalizedWords,
        )
    }
}

@Serializable
data class StudyWordEmojis(
    val word: String,
    val emojis: List<String>,
)

/**
 * Study text produced from a learner prompt (parse mode).
 *
 * `POST /api/chat/study/intent` turns a request such as "sentences about
 * talking about relationships in Vietnamese" into the actual study material,
 * which the client then sends to [StudySessionRequest] as usual.
 */
@Serializable
data class StudyIntentResponse(
    val text: String,
)

/**
 * Named cast member for Study-tab story visuals.
 *
 * Designed once per session, then used as a reference portrait so every sentence
 * panel keeps the same main (and optional secondary) character.
 */
@Serializable
data class StudyStoryCharacter(
    /** Stable id within the session (e.g. "main", "secondary"). */
    val id: String,
    /** Short given name used in prompts ("Lan", "Minh"). */
    val name: String,
    /** "main" or "secondary". */
    val role: String,
    /** Visual appearance description for portraits and scene prompts. */
    val description: String,
    /** Async job id for the character reference portrait. */
    val imageId: String? = null,
    /** Public URL of the completed reference portrait. */
    val imageUrl: String? = null,
)

/** Study-session payload returned by `POST /api/chat/study` (skeleton or merged). */
@Serializable
data class StudySessionResponse(
    val text: String,
    val textLanguageTag: String,
    val sentences: List<StudySentence>,
    /**
     * Story cast for Study-tab visuals. Empty on fresh skeletons; filled after
     * character design and persisted so portraits are not regenerated.
     */
    val characters: List<StudyStoryCharacter> = emptyList(),
    /**
     * Play-tab role-play scenarios with full conversation history and images.
     * Empty on fresh skeletons; filled once (and updated on each turn) so reopen
     * can resume without regenerating scenarios or chats.
     */
    val playScenarios: List<StudyPlayScenario> = emptyList(),
    /** Extra Listen/Express prompts shared across both tabs and persisted with the session. */
    val practiceSentences: List<StudyExampleSentence> = emptyList(),
    /** Fixed character-led exam script, generated lazily when Test is first opened. */
    val examScene: StudyExamScene? = null,
    /** Server-built visual-novel Talk world; learner progress is deliberately not stored here. */
    val talkWorld: StudyTalkWorld? = null,
    /** Server-generated 3-scene 3D Comprehend world; learner progress is never persisted on the server. */
    val comprehendWorld: StudyComprehendWorld? = null,
    /** Persisted context questions and short AI answers. */
    val qa: List<StudyQaTurn> = emptyList(),
    /** Translation and aligned inspection tokens generated once by the session builder. */
    val inspection: StudyInspection? = null,
    /** True once inspection generation has started, including when its sole attempt fails. */
    val inspectionAttempted: Boolean = false,
    val inspectionFailed: Boolean = false,
    /** First-person generated passages, created lazily when Describe is opened. */
    val describe: List<StudyDescribePassage>? = null,
    /** True once Describe was opened and generation was requested. */
    val describeAttempted: Boolean = false,
    val describeFailed: Boolean = false,
    /** Linguistic word groupings and sequences, created lazily when Groups is opened. */
    val groups: List<StudyWordGroup>? = null,
    /** True once Groups was opened and generation was requested. */
    val groupsAttempted: Boolean = false,
    val groupsFailed: Boolean = false,
    /** Core grammatical sentence structures, created lazily when Structures is opened. */
    val structures: List<StudyStructure>? = null,
    /** True once Structures generation has been requested. */
    val structuresAttempted: Boolean = false,
    val structuresFailed: Boolean = false,
    /** Mnemonic emoji cues for target-language words, generated lazily and stored with the session. */
    val wordEmojis: List<StudyWordEmojis>? = null,
    val wordEmojisAttempted: Boolean = false,
    val wordEmojisFailed: Boolean = false,
    /** Garden world generated lazily and persisted with the study session. */
    val gardenWorld: StudyGardenWorld? = null,
    /** True once Garden generation has been requested, including after a failed attempt. */
    val gardenAttempted: Boolean = false,
    /** AI-generated illustrated scenes, with separately persisted image and bubble-layout steps. */
    val scenesWorld: StudyScenesWorld? = null,
    /** Mesh lexicon, seeds, and grammar cards extracted from the study text; learner progress is never stored. */
    val meshWorld: StudyMeshWorld? = null,
    /** True once Mesh generation has been requested, including after a failed attempt. */
    val meshAttempted: Boolean = false,
    val meshFailed: Boolean = false,
)

@Serializable
data class StudyTalkWorld(
    val setting: String,
    val scenes: List<StudyTalkScene>,
    val expressions: List<StudyTalkExpression> = emptyList(),
)

@Serializable
data class StudyTalkScene(
    val id: String,
    val title: String,
    val description: String,
    val backgroundImageUrl: String? = null,
    val turns: List<StudyTalkTurn>,
)

@Serializable
data class StudyTalkTurn(
    val id: String,
    val speakerCharacterId: String,
    val expressionId: String,
    /** Spoken line from a character; shown after the learner reveals it. */
    val characterLine: String,
    /** First-person intention in the learner's UI language. */
    val intention: String,
    val reply: String,
    val characterAudioUrl: String? = null,
    val replyAudioUrl: String? = null,
)

@Serializable
data class StudyTalkExpression(
    val id: String,
    val characterId: String,
    val emotion: String,
    val imageUrl: String? = null,
)

const val STUDY_TALK_SCENE_COUNT = 6
const val STUDY_TALK_MIN_TURNS_PER_SCENE = 3
const val STUDY_TALK_MAX_TURNS_PER_SCENE = 6

@Serializable
enum class StudyExamBeatKind {
    LISTEN,
    SPEAK,
}

@Serializable
data class StudyExamBeat(
    val id: String,
    val kind: StudyExamBeatKind,
    val speakerId: String,
    val speakerName: String,
    val line: String? = null,
    val prompt: String,
    val expectedMeaning: String,
    val sourceSentence: String,
)

@Serializable
data class StudyExamScene(
    val id: String,
    val setting: String,
    val outline: List<String> = emptyList(),
    val beats: List<StudyExamBeat> = emptyList(),
)

const val STUDY_EXAM_ROUND_COUNT = 10
const val STUDY_EXAM_BEAT_COUNT = STUDY_EXAM_ROUND_COUNT * 2

fun StudyExamScene.isTenRoundExam(): Boolean {
    if (beats.size != STUDY_EXAM_BEAT_COUNT) return false
    if (outline.size != STUDY_EXAM_ROUND_COUNT || outline.any { it.isBlank() }) return false
    return beats.withIndex().all { (index, beat) ->
        val expected = if (index % 2 == 0) StudyExamBeatKind.LISTEN else StudyExamBeatKind.SPEAK
        beat.kind == expected && beat.prompt.isNotBlank()
    }
}

@Serializable
data class StudyExamGrade(
    val overall: Int,
    val listening: Int,
    val speaking: Int,
    val feedback: String,
    val scoredAt: Long,
)

@Serializable
data class StudyAdventureProgress(
    val completedLevels: Int = 0,
    val levelIndex: Int = 0,
    val sentenceIndex: Int = 0,
    val stage: Int = 1,
    val updatedAt: Long = 0,
) {
    fun normalizedOrNull(): StudyAdventureProgress? {
        if (completedLevels < 0 || levelIndex < 0 || sentenceIndex < 0 || stage !in 1..2 || updatedAt < 0) {
            return null
        }
        return this
    }
}

@Serializable
data class StudyBreakdownSentenceProgress(
    val step: Int = 1,
    val backchainRound: Int = 0,
    val backchainRep: Int = 0,
    val shadowRep: Int = 0,
    val completed: Boolean = false,
    /** Set when the learner explicitly restarts, so a newer reset can clear completion. */
    val restartedAt: Long = 0,
    /** Version 1 is the original four-step flow; new writes use version 2. */
    val schemaVersion: Int = 1,
    /** Interleaved token indices still awaiting their three successful recalls. */
    val wordRecallQueue: List<Int> = emptyList(),
    val wordRecallCorrect: Map<Int, Int> = emptyMap(),
    val wordRecallKnown: Set<Int> = emptySet(),
    val wordRecallRevealed: Boolean = false,
)

@Serializable
data class StudyBreakdownProgress(
    val sentences: Map<Int, StudyBreakdownSentenceProgress> = emptyMap(),
    val updatedAt: Long = 0,
) {
    fun normalizedOrNull(): StudyBreakdownProgress? {
        if (updatedAt < 0) return null
        val normalizedSentences = mutableMapOf<Int, StudyBreakdownSentenceProgress>()
        sentences.forEach { (index, progress) ->
            if (index < 0) return null
            normalizedSentences[index] = progress.normalizedOrNull() ?: return null
        }
        return copy(sentences = normalizedSentences)
    }
}

private fun StudyBreakdownSentenceProgress.normalizedOrNull(): StudyBreakdownSentenceProgress? {
    if (backchainRound < 0 || backchainRep !in 0..5 || shadowRep !in 0..5 || restartedAt < 0) return null
    val normalizedStep = when (schemaVersion) {
        1 -> {
            if (step !in 1..4 || (completed && step != 4)) return null
            when {
                completed -> 5
                step == 1 -> 1
                else -> step + 1
            }
        }
        2 -> {
            if (step !in 1..5 || (completed && step != 5)) return null
            if (wordRecallQueue.any { it < 0 } || wordRecallQueue.distinct().size != wordRecallQueue.size ||
                wordRecallCorrect.any { (index, correct) -> index < 0 || correct !in 0..3 } ||
                wordRecallKnown.any { it < 0 } || wordRecallQueue.any { it in wordRecallKnown }
            ) return null
            step
        }
        else -> return null
    }
    return copy(schemaVersion = 2, step = normalizedStep)
}

@Serializable
data class StudyExamSceneRequest(
    val session: StudySessionResponse,
    val languageTag: String,
) {
    fun normalizedOrNull(): StudyExamSceneRequest? {
        val normalizedText = session.text.trim().takeIf { it.isNotEmpty() } ?: return null
        if (session.sentences.isEmpty()) return null
        return copy(
            languageTag = Language.normalizeLearnerLanguageTag(languageTag),
            session = session.copy(
                text = normalizedText,
                textLanguageTag = Language.normalizeContentTag(session.textLanguageTag),
                examScene = null,
            ),
        )
    }
}

@Serializable
data class StudyExamScoreAnswer(
    val beatId: String,
    val transcript: String,
)

@Serializable
data class StudyExamScoreRequest(
    val sessionId: String,
    val answers: List<StudyExamScoreAnswer> = emptyList(),
) {
    fun normalizedOrNull(): StudyExamScoreRequest? {
        val normalizedSessionId = sessionId.trim().takeIf { it.isNotEmpty() } ?: return null
        return copy(
            sessionId = normalizedSessionId,
            answers = answers.mapNotNull { answer ->
                val beatId = answer.beatId.trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                answer.copy(beatId = beatId, transcript = answer.transcript.trim())
            },
        )
    }
}

@Serializable
data class StudyExamBeatScore(
    val beatId: String,
    val points: Int,
    val feedback: String,
)

@Serializable
data class StudyExamScoreResponse(
    val grade: StudyExamGrade,
    val beats: List<StudyExamBeatScore> = emptyList(),
)

/** One sentence from the source text, tokenized for interactive study. */
@Serializable
data class StudySentence(
    val text: String,
    val tokens: List<StudyToken>,
    /**
     * Async job id for the expressive Study-tab visual.
     * Poll [StudyPlaygroundImageResponse] until ready; persisted so reopen can resume.
     */
    val imageId: String? = null,
    /**
     * Public URL of the completed Study-tab visual. When set, the client must not
     * regenerate the image for this sentence.
     */
    val imageUrl: String? = null,
    /** Full sentence translation in the learner's active UI language. */
    val translation: String = "",
    val chunks: List<StudyChunk> = emptyList(),
    /** Exact cumulative suffixes used by Backchain, from the last chunk to the full sentence. */
    val breakdownSuffixes: List<String> = emptyList(),
    /** True when the builder has attempted to warm all Breakdown audio in the shared TTS cache. */
    val breakdownAudioReady: Boolean = false,
)

@Serializable
data class StudyChunk(
    val text: String,
    val gloss: String,
    val grammarNote: String,
    /** Indices into [StudySentence.tokens] for the words represented by this chunk. */
    val wordIndices: List<Int>,
)

/**
 * One example sentence for a dissected [StudyToken].
 *
 * [text] is written in the source-text language; [translation] is written in
 * the learner's active UI language.
 */
@Serializable
data class StudyExampleToken(
    val text: String,
    val translation: String = "",
    val contextualMeaning: String = "",
)

@Serializable
data class StudyExampleSentence(
    val text: String,
    val translation: String = "",
    val tokens: List<StudyExampleToken> = emptyList(),
)

/** A close alternative with a learner-language translation and contrast. */
@Serializable(with = StudyNearSynonymSerializer::class)
data class StudyNearSynonym(
    val text: String,
    val translation: String = "",
    val difference: String = "",
)

/** Accepts old session data where near synonyms were stored as plain strings. */
object StudyNearSynonymSerializer : KSerializer<StudyNearSynonym> {
    override val descriptor: SerialDescriptor = buildClassSerialDescriptor("StudyNearSynonym") {
        element<String>("text")
        element<String>("translation")
        element<String>("difference")
    }

    override fun deserialize(decoder: Decoder): StudyNearSynonym {
        val jsonDecoder = decoder as? JsonDecoder
            ?: throw SerializationException("StudyNearSynonym can only be decoded from JSON")
        return when (val element = jsonDecoder.decodeJsonElement()) {
            is JsonPrimitive -> {
                if (!element.isString) throw SerializationException("StudyNearSynonym string must be text")
                StudyNearSynonym(text = element.content)
            }
            is JsonObject -> StudyNearSynonym(
                text = element.string("text"),
                translation = element.string("translation"),
                difference = element.string("difference"),
            )
            else -> throw SerializationException("StudyNearSynonym must be a string or object")
        }
    }

    override fun serialize(encoder: Encoder, value: StudyNearSynonym) {
        val jsonEncoder = encoder as? JsonEncoder
            ?: throw SerializationException("StudyNearSynonym can only be encoded as JSON")
        jsonEncoder.encodeJsonElement(
            buildJsonObject {
                put("text", value.text)
                put("translation", value.translation)
                put("difference", value.difference)
            },
        )
    }

    private fun JsonObject.string(key: String): String =
        (this[key] as? JsonPrimitive)?.contentOrNull.orEmpty()
}

/** One line in a cached Word Recall conversation, paired with its learner-language translation. */
@Serializable
data class StudyWordRecallLine(
    val speaker: String,
    val text: String,
    val translation: String,
)

/**
 * A token inside a [StudySentence].
 *
 * Lexical tokens start as [StudyTokenStatus.PENDING] on the skeleton and become
 * [StudyTokenStatus.READY] after per-sentence dissection. Punctuation stays
 * [StudyTokenStatus.PLAIN] with empty dissection fields.
 *
 * [imageId]/[imageUrl] hold the pre-generated expressive word visual for
 * dissectable tokens (prompted from the word + contextual meaning).
 */
@Serializable
data class StudyToken(
    val text: String,
    val status: StudyTokenStatus = StudyTokenStatus.READY,
    val literalMeaning: String = "",
    val register: String = "",
    val contextualMeaning: String = "",
    val nearSynonyms: List<StudyNearSynonym> = emptyList(),
    val exampleSentences: List<StudyExampleSentence> = emptyList(),
    /** Async word-image job id; poll [StudyPlaygroundImageResponse]. */
    val imageId: String? = null,
    /** Public URL once the word visual is ready. */
    val imageUrl: String? = null,
    /** Cached Word Recall conversation with occurrences of this word blanked in both languages. */
    val needConversation: List<StudyWordRecallLine> = emptyList(),
    /** Three concise situations in which this contextual sense would naturally be used. */
    val situations: List<String> = emptyList(),
) {
    /** True when this token is ready for full interactive dissection. */
    val isDissectable: Boolean
        get() = status == StudyTokenStatus.READY && (
            literalMeaning.isNotBlank() ||
                contextualMeaning.isNotBlank() ||
                register.isNotBlank() ||
                situations.isNotEmpty() ||
                nearSynonyms.isNotEmpty() ||
                exampleSentences.isNotEmpty()
            )
}

/**
 * Request to dissect one skeleton sentence into full token details.
 *
 * [tokens] must be the ordered token texts from the skeleton so the server can
 * align AI output back to the UI token stream.
 */
@Serializable
data class StudyDissectSentenceRequest(
    val text: String,
    val sentenceText: String,
    val tokens: List<String>,
    val textLanguageTag: String,
    val languageTag: String,
) {
    fun normalizedOrNull(): StudyDissectSentenceRequest? {
        val normalizedText = text.trim().takeIf { it.isNotEmpty() } ?: return null
        val normalizedSentence = sentenceText.trim().takeIf { it.isNotEmpty() } ?: return null
        val normalizedTokens = tokens.map { it.trim() }.filter { it.isNotEmpty() }
        if (normalizedTokens.isEmpty()) return null
        return copy(
            text = normalizedText,
            sentenceText = normalizedSentence,
            tokens = normalizedTokens,
            textLanguageTag = Language.normalizeContentTag(textLanguageTag),
            languageTag = Language.normalizeLearnerLanguageTag(languageTag),
        )
    }
}

/** One fully dissected sentence returned by `POST /api/chat/study/dissect`. */
@Serializable
data class StudyDissectSentenceResponse(
    val sentenceText: String,
    val tokens: List<StudyToken>,
    val translation: String = "",
)

/**
 * Request to test a dissected word inside a learner-authored sentence.
 *
 * [sentence] should be written in the source/study language ([textLanguageTag]).
 * [summary] feedback is written in the learner's active UI language ([languageTag]).
 */
@Serializable
data class StudyWordPlaygroundRequest(
    val word: String,
    val sentence: String,
    val textLanguageTag: String,
    val languageTag: String,
    val literalMeaning: String = "",
    val contextualMeaning: String = "",
) {
    fun normalizedOrNull(): StudyWordPlaygroundRequest? {
        val normalizedWord = word.trim().takeIf { it.isNotEmpty() } ?: return null
        val normalizedSentence = sentence.trim().takeIf { it.isNotEmpty() } ?: return null
        return copy(
            word = normalizedWord,
            sentence = normalizedSentence,
            textLanguageTag = Language.normalizeContentTag(textLanguageTag),
            languageTag = Language.normalizeLearnerLanguageTag(languageTag),
            literalMeaning = literalMeaning.trim(),
            contextualMeaning = contextualMeaning.trim(),
        )
    }
}

/**
 * Immediate playground judgment plus an async comic-image job id.
 *
 * Poll [StudyPlaygroundImageResponse] with [imageId] until the comic is ready.
 */
@Serializable
data class StudyWordPlaygroundResponse(
    val natural: Boolean,
    val summary: String,
    val imageId: String,
)

/** Lifecycle of a study-playground comic image job. */
@Serializable
enum class StudyPlaygroundImageStatus {
    PENDING,
    GENERATING,
    COMPLETED,
    FAILED,
}

/** Status payload for `GET /api/chat/study/playground/image/{imageId}`. */
@Serializable
data class StudyPlaygroundImageResponse(
    val imageId: String,
    val status: StudyPlaygroundImageStatus,
    val imageUrl: String? = null,
)

/**
 * Design a main (and optional secondary) story character for Study-tab visuals.
 *
 * Returns cast members with portrait [StudyStoryCharacter.imageId] jobs started;
 * poll [StudyPlaygroundImageResponse] until each [StudyStoryCharacter.imageUrl] is ready.
 */
@Serializable
data class StudyStoryCharactersRequest(
    val text: String,
    val textLanguageTag: String = "",
) {
    fun normalizedOrNull(): StudyStoryCharactersRequest? {
        val normalizedText = text.trim().takeIf { it.isNotEmpty() } ?: return null
        return copy(
            text = normalizedText,
            textLanguageTag = textLanguageTag.trim().takeIf { it.isNotEmpty() }
                ?.let { Language.fromTag(it).tag }
                .orEmpty(),
        )
    }
}

/** Cast designed for a study text, with portrait jobs already enqueued. */
@Serializable
data class StudyStoryCharactersResponse(
    val characters: List<StudyStoryCharacter>,
)

/**
 * Request an expressive Study-tab visual for one skeleton sentence.
 *
 * Returns an [imageId] immediately; poll [StudyPlaygroundImageResponse] until
 * the image is ready, then persist [StudySentence.imageUrl] on the session.
 * When [characters] include portrait URLs, the generator uses them as named
 * identity references so panels feel like one continuous story.
 */
@Serializable
data class StudySentenceImageRequest(
    val sentenceText: String,
    /** Full source text for story continuity across panels. */
    val fullText: String = "",
    /** Zero-based index of this sentence in the session. */
    val sentenceIndex: Int = 0,
    /** Total sentence count in the session (for "panel N of M" guidance). */
    val sentenceCount: Int = 1,
    /** Named cast with optional reference portrait URLs. */
    val characters: List<StudyStoryCharacter> = emptyList(),
) {
    fun normalizedOrNull(): StudySentenceImageRequest? {
        val normalized = sentenceText.trim().takeIf { it.isNotEmpty() } ?: return null
        val cast = characters.mapNotNull { character ->
            val name = character.name.trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null
            val role = character.role.trim().ifEmpty { "main" }
            val description = character.description.trim()
            StudyStoryCharacter(
                id = character.id.trim().ifEmpty { role },
                name = name,
                role = role,
                description = description,
                imageId = character.imageId?.trim()?.takeIf { it.isNotEmpty() },
                imageUrl = character.imageUrl?.trim()?.takeIf { it.isNotEmpty() },
            )
        }
        return copy(
            sentenceText = normalized,
            fullText = fullText.trim(),
            sentenceIndex = sentenceIndex.coerceAtLeast(0),
            sentenceCount = sentenceCount.coerceAtLeast(1),
            characters = cast,
        )
    }
}

/** Immediate ack for a Study-tab sentence visual job. */
@Serializable
data class StudySentenceImageResponse(
    val imageId: String,
)

/**
 * Request an expressive Study-tab visual for one dissected word/phrase.
 *
 * Returns an [imageId] immediately; poll [StudyPlaygroundImageResponse] until
 * the image is ready, then persist [StudyToken.imageUrl] on the session.
 * The generator designs a movie-like scene from the first [exampleSentences]
 * entry (else [contextualMeaning]) and never paints [word] itself.
 */
@Serializable
data class StudyWordImageRequest(
    val word: String,
    val contextualMeaning: String = "",
    val exampleSentences: List<StudyExampleSentence> = emptyList(),
    val textLanguageTag: String = "",
    val characters: List<StudyStoryCharacter> = emptyList(),
) {
    fun normalizedOrNull(): StudyWordImageRequest? {
        val normalizedWord = word.trim().takeIf { it.isNotEmpty() } ?: return null
        return copy(
            word = normalizedWord,
            contextualMeaning = contextualMeaning.trim(),
            exampleSentences = exampleSentences.mapNotNull { example ->
                val text = example.text.trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                example.copy(text = text, translation = example.translation.trim())
            },
            textLanguageTag = textLanguageTag.trim().takeIf(String::isNotEmpty)
                ?.let(Language::normalizeContentTag).orEmpty(),
            characters = characters.map { character ->
                character.copy(
                    name = character.name.trim(),
                    role = character.role.trim(),
                    description = character.description.trim(),
                )
            },
        )
    }
}

/** Immediate ack for a Study-tab word visual job. */
@Serializable
data class StudyWordImageResponse(
    val imageId: String,
)

/**
 * Request four related role-play scenario starters for the Play tab.
 *
 * [languageTag] is the learner's UI language (scenario setup text).
 * Dialogue lines are written in the study/source language ([textLanguageTag]).
 */
@Serializable
data class StudyPlayScenariosRequest(
    val text: String,
    val textLanguageTag: String,
    val languageTag: String,
    val characters: List<StudyStoryCharacter> = emptyList(),
) {
    fun normalizedOrNull(): StudyPlayScenariosRequest? {
        val normalizedText = text.trim().takeIf { it.isNotEmpty() } ?: return null
        val cast = characters.mapNotNull { character ->
            val name = character.name.trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null
            val role = character.role.trim().ifEmpty { "main" }
            StudyStoryCharacter(
                id = character.id.trim().ifEmpty { role },
                name = name,
                role = role,
                description = character.description.trim(),
                imageId = character.imageId?.trim()?.takeIf { it.isNotEmpty() },
                imageUrl = character.imageUrl?.trim()?.takeIf { it.isNotEmpty() },
            )
        }
        return copy(
            text = normalizedText,
            textLanguageTag = Language.normalizeContentTag(textLanguageTag),
            languageTag = Language.normalizeLearnerLanguageTag(languageTag),
            characters = cast,
        )
    }
}

/**
 * One turn in a persisted Play-tab conversation (opening beat or later reply).
 *
 * [text] may be empty for an opening beat that only has a scene description.
 * [imageId]/[imageUrl] attach the cover/beat visual when present.
 */
@Serializable
data class StudyPlayChatMessage(
    val speaker: StudyPlaySpeaker,
    val text: String = "",
    val description: String = "",
    val imageId: String? = null,
    val imageUrl: String? = null,
)

/** One Play-tab scenario starter with optional opening line and full chat history. */
@Serializable
data class StudyPlayScenario(
    val id: String,
    /** Short scene setup for the learner (UI language). */
    val description: String,
    /** Optional first line spoken by the other person (study language). */
    val openingLine: String? = null,
    /** Async cover-image job id; poll [StudyPlaygroundImageResponse]. */
    val imageId: String? = null,
    /** Public URL once the cover image is ready. */
    val imageUrl: String? = null,
    /**
     * Full conversation for this scenario, including the opening beat.
     * Persisted so follow-up chats and images survive reopen.
     */
    val messages: List<StudyPlayChatMessage> = emptyList(),
)

@Serializable
data class StudyPlayScenariosResponse(
    val scenarios: List<StudyPlayScenario>,
)

/** Speaker in a Play-tab conversation history. */
@Serializable
enum class StudyPlaySpeaker {
    USER,
    OTHER,
}

/** One prior turn used when generating the next Play-tab reply. */
@Serializable
data class StudyPlayHistoryMessage(
    val speaker: StudyPlaySpeaker,
    val text: String,
    val description: String = "",
)

/**
 * Continue a Play-tab conversation after the learner sends a message.
 *
 * Returns the other character's reply plus a fresh async cover image job.
 */
@Serializable
data class StudyPlayTurnRequest(
    val text: String,
    val textLanguageTag: String,
    val languageTag: String,
    val scenarioDescription: String,
    val userMessage: String,
    val history: List<StudyPlayHistoryMessage> = emptyList(),
    val characters: List<StudyStoryCharacter> = emptyList(),
) {
    fun normalizedOrNull(): StudyPlayTurnRequest? {
        val normalizedText = text.trim().takeIf { it.isNotEmpty() } ?: return null
        val normalizedScenario = scenarioDescription.trim().takeIf { it.isNotEmpty() } ?: return null
        val normalizedUser = userMessage.trim().takeIf { it.isNotEmpty() } ?: return null
        val cast = characters.mapNotNull { character ->
            val name = character.name.trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null
            val role = character.role.trim().ifEmpty { "main" }
            StudyStoryCharacter(
                id = character.id.trim().ifEmpty { role },
                name = name,
                role = role,
                description = character.description.trim(),
                imageId = character.imageId?.trim()?.takeIf { it.isNotEmpty() },
                imageUrl = character.imageUrl?.trim()?.takeIf { it.isNotEmpty() },
            )
        }
        val cleanedHistory = history.mapNotNull { item ->
            val line = item.text.trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null
            StudyPlayHistoryMessage(
                speaker = item.speaker,
                text = line,
                description = item.description.trim(),
            )
        }
        return copy(
            text = normalizedText,
            textLanguageTag = Language.normalizeContentTag(textLanguageTag),
            languageTag = Language.normalizeLearnerLanguageTag(languageTag),
            scenarioDescription = normalizedScenario,
            userMessage = normalizedUser,
            history = cleanedHistory,
            characters = cast,
        )
    }
}

/** Immediate Play-tab turn payload; poll [imageId] for the cover image. */
@Serializable
data class StudyPlayTurnResponse(
    /** Short scene beat for this reply (UI language). */
    val description: String,
    /** Other character dialogue in the study language. */
    val reply: String,
    val imageId: String,
)

/**
 * Ask the coach why a Write-tab attempt does not match the expected sentence.
 *
 * [languageTag] is the learner UI language for the feedback text.
 * [textLanguageTag] is the study/source language of [expected] and [attempt].
 */
@Serializable
data class StudyWriteCheckRequest(
    val expected: String,
    val attempt: String,
    val textLanguageTag: String,
    val languageTag: String,
) {
    fun normalizedOrNull(): StudyWriteCheckRequest? {
        val normalizedExpected = expected.trim().takeIf { it.isNotEmpty() } ?: return null
        val normalizedAttempt = attempt.trim().takeIf { it.isNotEmpty() } ?: return null
        return copy(
            expected = normalizedExpected,
            attempt = normalizedAttempt,
            textLanguageTag = Language.normalizeContentTag(textLanguageTag),
            languageTag = Language.normalizeLearnerLanguageTag(languageTag),
        )
    }
}

/** Coaching note for an incorrect (or near-miss) Write-tab attempt. */
@Serializable
data class StudyWriteCheckResponse(
    /** True only when attempt matches expected after light normalization. */
    val correct: Boolean,
    /** Short explanation in the learner UI language; empty when correct. */
    val feedback: String = "",
)

/**
 * Express-tab check: does the learner's attempt convey [meaning] in the study language?
 *
 * [meaning] is shown in the learner UI language ([languageTag]).
 * [attempt] should be written in the study/source language ([textLanguageTag]).
 * [referenceText] is an optional known good sentence in the study language (not required
 * for a match — semantic meaning is enough).
 */
@Serializable
data class StudyExpressCheckRequest(
    val meaning: String,
    val attempt: String,
    val textLanguageTag: String,
    val languageTag: String,
    val referenceText: String = "",
) {
    fun normalizedOrNull(): StudyExpressCheckRequest? {
        val normalizedMeaning = meaning.trim().takeIf { it.isNotEmpty() } ?: return null
        val normalizedAttempt = attempt.trim().takeIf { it.isNotEmpty() } ?: return null
        return copy(
            meaning = normalizedMeaning,
            attempt = normalizedAttempt,
            textLanguageTag = Language.normalizeContentTag(textLanguageTag),
            languageTag = Language.normalizeLearnerLanguageTag(languageTag),
            referenceText = referenceText.trim(),
        )
    }
}

/** Judgment for an Express-tab production attempt. */
@Serializable
data class StudyExpressCheckResponse(
    /** True when the attempt correctly expresses the prompted meaning. */
    val correct: Boolean,
    /** Short coaching note in the learner UI language; empty when correct. */
    val feedback: String = "",
)

/** Listen-tab check: does the learner's translation convey the heard sentence's meaning? */
@Serializable
data class StudyListenCheckRequest(
    val sourceText: String,
    val expectedMeaning: String,
    val attempt: String,
    val textLanguageTag: String,
    val languageTag: String,
) {
    fun normalizedOrNull(): StudyListenCheckRequest? {
        val normalizedSource = sourceText.trim().takeIf { it.isNotEmpty() } ?: return null
        val normalizedMeaning = expectedMeaning.trim().takeIf { it.isNotEmpty() } ?: return null
        val normalizedAttempt = attempt.trim().takeIf { it.isNotEmpty() } ?: return null
        return copy(
            sourceText = normalizedSource,
            expectedMeaning = normalizedMeaning,
            attempt = normalizedAttempt,
            textLanguageTag = Language.normalizeContentTag(textLanguageTag),
            languageTag = Language.normalizeLearnerLanguageTag(languageTag),
        )
    }
}

/** Judgment for a Listen-tab translation attempt. */
@Serializable
data class StudyListenCheckResponse(
    val correct: Boolean,
    val feedback: String = "",
)

/**
 * Ask the model for a fresh batch of Express practice sentences using related vocabulary.
 *
 * [vocabulary] are study-language words/phrases from the session.
 * [previousSentences] are already-seen study-language lines to avoid repeating.
 * Returned [StudyExampleSentence.text] is study language; [StudyExampleSentence.translation]
 * is the learner UI language prompt.
 */
@Serializable
data class StudyExpressGenerateRequest(
    val text: String,
    val textLanguageTag: String,
    val languageTag: String,
    val vocabulary: List<String> = emptyList(),
    val previousSentences: List<String> = emptyList(),
) {
    fun normalizedOrNull(): StudyExpressGenerateRequest? {
        val normalizedText = text.trim().takeIf { it.isNotEmpty() } ?: return null
        return copy(
            text = normalizedText,
            textLanguageTag = Language.normalizeContentTag(textLanguageTag),
            languageTag = Language.normalizeLearnerLanguageTag(languageTag),
            vocabulary = vocabulary.map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
            previousSentences = previousSentences.map { it.trim() }.filter { it.isNotEmpty() },
        )
    }
}

/** Batch of Express practice prompts (typically 10). */
@Serializable
data class StudyExpressGenerateResponse(
    val sentences: List<StudyExampleSentence>,
)

@Serializable
data class ChatErrorResponse(val error: String)

@Serializable
data class DeviceTokenResponse(val deviceToken: String)

@Serializable
data class SaveChatMessageRequest(
    val sourceMessageId: String? = null,
    val sender: ChatSender,
    val text: String,
    val createdAt: Long,
    val miniApp: ChatMiniApp? = null,
    val followUpQuestions: List<String> = emptyList(),
) {
    fun normalizedOrNull(): SaveChatMessageRequest? {
        val normalizedText = text.trim().takeIf { it.isNotEmpty() } ?: return null
        return copy(
            sourceMessageId = sourceMessageId?.trim()?.takeIf { it.isNotEmpty() },
            text = normalizedText,
            followUpQuestions = followUpQuestions.map { it.trim() }.filter { it.isNotEmpty() },
        )
    }
}

@Serializable
data class SavedChatMessage(
    val id: String,
    val sourceMessageId: String? = null,
    val sender: ChatSender,
    val text: String,
    val createdAt: Long,
    val savedAt: Long,
    val miniApp: ChatMiniApp? = null,
    val followUpQuestions: List<String> = emptyList(),
)

@Serializable
data class SavedChatMessagesResponse(val items: List<SavedChatMessage>)

/**
 * Upsert a progressive study session for the current device.
 *
 * Called automatically as the client receives the skeleton and each sentence
 * dissection so the learner can resume later from the chat empty state.
 */
@Serializable
data class SaveStudySessionRequest(
    val sourceMessageId: String? = null,
    val languageTag: String,
    val session: StudySessionResponse,
) {
    fun normalizedOrNull(): SaveStudySessionRequest? {
        val normalizedText = session.text.trim().takeIf { it.isNotEmpty() } ?: return null
        if (session.sentences.isEmpty()) return null
        return copy(
            sourceMessageId = sourceMessageId?.trim()?.takeIf { it.isNotEmpty() },
            languageTag = Language.normalizeLearnerLanguageTag(languageTag),
            session = session.copy(
                text = normalizedText,
                textLanguageTag = Language.normalizeContentTag(session.textLanguageTag),
            ),
        )
    }
}

@Serializable
data class RenameStudySessionRequest(val name: String = "") {
    fun normalizedOrNull(): RenameStudySessionRequest? {
        val normalizedName = name.trim().takeIf { it.isNotEmpty() } ?: return null
        return copy(name = normalizedName)
    }
}

@Serializable
enum class StudyBuildMode { EXACT, INTENT, TRANSLATE }

@Serializable
data class StudyBuildRequest(
    val text: String,
    val languageTag: String,
    val sourceMessageId: String? = null,
    val mode: StudyBuildMode = StudyBuildMode.EXACT,
    val targetLanguageTag: String? = null,
    val sourceLanguageTag: String? = null,
) {
    fun normalizedOrNull(): StudyBuildRequest? {
        val normalizedText = text.trim().takeIf { it.isNotEmpty() } ?: return null
        val targetLanguage = targetLanguageTag?.trim()?.takeIf { it.isNotEmpty() }
        if (mode == StudyBuildMode.TRANSLATE && targetLanguage == null) return null
        return copy(
            text = normalizedText,
            languageTag = Language.normalizeLearnerLanguageTag(languageTag),
            sourceMessageId = sourceMessageId?.trim()?.takeIf { it.isNotEmpty() },
            targetLanguageTag = targetLanguage,
            sourceLanguageTag = sourceLanguageTag?.trim()?.takeIf { it.isNotEmpty() },
        )
    }
}

@Serializable
enum class StudyBuildElementKind {
    PREPARE,
    SKELETON,
    NAME,
    DISSECT,
    CHUNKS,
    WORD_RECALL_SCENARIOS,
    EXAMPLE_DISSECT,
    WORD_IMAGE,
    CHARACTERS,
    PORTRAIT,
    SENTENCE_IMAGE,
    PLAY_SCENARIOS,
    PLAY_COVER,
    EXAM,
    TALK_WORLD,
    TALK_SCENE_IMAGE,
    TALK_EXPRESSION,
    TALK_AUDIO,
    INSPECTION,
    DESCRIBE,
    GROUPS,
    STRUCTURES,
    WORD_EMOJIS,
    GARDEN_PLAN,
    GARDEN_EMOJIS,
    GARDEN_LAYOUT,
    GARDEN_MUSIC,
    SCENES_PLAN,
    SCENE_IMAGE,
    SCENE_LAYOUT,
    MESH_EXTRACT,
    MESH_LEXICON,
    MESH_PARADIGM,
    MESH_GRAMMAR,
    MESH_VALIDATE,
}

@Serializable
data class StudyBuildElement(
    val kind: StudyBuildElementKind,
    val sentenceIndex: Int? = null,
    val tokenIndex: Int? = null,
    val characterId: String? = null,
    val scenarioId: String? = null,
    val sceneIndex: Int? = null,
    val turnIndex: Int? = null,
    val expressionId: String? = null,
    val audioKind: StudyTalkAudioKind? = null,
    val gardenIndex: Int? = null,
    val batchIndex: Int? = null,
) {
    val key: String
        get() = when (kind) {
            StudyBuildElementKind.DISSECT,
            StudyBuildElementKind.CHUNKS,
            StudyBuildElementKind.WORD_RECALL_SCENARIOS,
            StudyBuildElementKind.SENTENCE_IMAGE -> "${kind.name}:${sentenceIndex ?: -1}"
            StudyBuildElementKind.EXAMPLE_DISSECT,
            StudyBuildElementKind.WORD_IMAGE -> "${kind.name}:${sentenceIndex ?: -1}:${tokenIndex ?: -1}"
            StudyBuildElementKind.PORTRAIT -> "${kind.name}:${characterId.orEmpty()}"
            StudyBuildElementKind.PLAY_COVER -> "${kind.name}:${scenarioId.orEmpty()}"
            StudyBuildElementKind.TALK_SCENE_IMAGE -> "${kind.name}:${sceneIndex ?: -1}"
            StudyBuildElementKind.SCENE_IMAGE,
            StudyBuildElementKind.SCENE_LAYOUT -> "${kind.name}:${sceneIndex ?: -1}"
            StudyBuildElementKind.TALK_EXPRESSION -> "${kind.name}:${expressionId.orEmpty()}"
            StudyBuildElementKind.TALK_AUDIO -> "${kind.name}:${sceneIndex ?: -1}:${turnIndex ?: -1}:${audioKind?.name.orEmpty()}"
            StudyBuildElementKind.GARDEN_EMOJIS,
            StudyBuildElementKind.GARDEN_LAYOUT -> "${kind.name}:${gardenIndex ?: -1}"
            StudyBuildElementKind.MESH_EXTRACT -> "${kind.name}:${sentenceIndex ?: -1}"
            StudyBuildElementKind.MESH_LEXICON,
            StudyBuildElementKind.MESH_GRAMMAR -> "${kind.name}:${batchIndex ?: -1}"
            else -> kind.name
        }
}

fun StudyBuildElementKind.isStudyGardenKind(): Boolean = when (this) {
    StudyBuildElementKind.GARDEN_PLAN,
    StudyBuildElementKind.GARDEN_EMOJIS,
    StudyBuildElementKind.GARDEN_LAYOUT,
    StudyBuildElementKind.GARDEN_MUSIC -> true
    else -> false
}

fun StudyBuildElementKind.isStudyScenesKind(): Boolean = when (this) {
    StudyBuildElementKind.SCENES_PLAN,
    StudyBuildElementKind.SCENE_IMAGE,
    StudyBuildElementKind.SCENE_LAYOUT -> true
    else -> false
}

fun StudyBuildElementKind.isStudyMeshKind(): Boolean = when (this) {
    StudyBuildElementKind.MESH_EXTRACT,
    StudyBuildElementKind.MESH_LEXICON,
    StudyBuildElementKind.MESH_PARADIGM,
    StudyBuildElementKind.MESH_GRAMMAR,
    StudyBuildElementKind.MESH_VALIDATE -> true
    else -> false
}

@Serializable
enum class StudyTalkAudioKind { CHARACTER_LINE, REPLY }

@Serializable
enum class StudyBuildStatus { PREPARING, BUILDING, COMPLETE, PARTIAL }

@Serializable
enum class StudyBuildJournalOutcome { STARTED, SUCCEEDED, FAILED, RETRYING, REVIVED }

@Serializable
data class StudyBuildJournalEntry(
    val timestamp: Long,
    val element: StudyBuildElement,
    val outcome: StudyBuildJournalOutcome,
    val attempt: Int = 0,
    val elapsedMs: Long? = null,
    val detail: String? = null,
)

@Serializable
data class StudyBuildState(
    val status: StudyBuildStatus,
    val failed: List<StudyBuildElement> = emptyList(),
    val failureReasons: Map<String, String> = emptyMap(),
    val inFlight: List<StudyBuildElement> = emptyList(),
    val attempts: Map<String, Int> = emptyMap(),
    val updatedAt: Long = 0,
    val journal: List<StudyBuildJournalEntry> = emptyList(),
    val automaticRevives: Map<String, Int> = emptyMap(),
)

@Serializable
sealed interface StudyBuildEvent {
    @Serializable
    data class Snapshot(val session: SavedStudySession) : StudyBuildEvent

    @Serializable
    data class Skeleton(val session: StudySessionResponse) : StudyBuildEvent

    @Serializable
    data class SentenceDissected(val index: Int, val sentence: StudySentence) : StudyBuildEvent

    @Serializable
    data class WordImage(val sentenceIndex: Int, val tokenIndex: Int, val imageUrl: String) : StudyBuildEvent

    @Serializable
    data class SentenceImage(val index: Int, val imageUrl: String) : StudyBuildEvent

    @Serializable
    data class Characters(val characters: List<StudyStoryCharacter>) : StudyBuildEvent

    @Serializable
    data class PlayScenarios(val scenarios: List<StudyPlayScenario>) : StudyBuildEvent

    @Serializable
    data class ExamScene(val scene: StudyExamScene) : StudyBuildEvent

    @Serializable
    data class TalkWorld(val world: StudyTalkWorld) : StudyBuildEvent

    @Serializable
    data class GardenWorld(val world: StudyGardenWorld) : StudyBuildEvent

    @Serializable
    data class ScenesWorld(val world: StudyScenesWorld) : StudyBuildEvent

    @Serializable
    data class MeshWorld(val world: StudyMeshWorld) : StudyBuildEvent

    @Serializable
    data class Renamed(val name: String) : StudyBuildEvent

    @Serializable
    data class Build(val state: StudyBuildState) : StudyBuildEvent

    @Serializable
    data object Heartbeat : StudyBuildEvent

    @Serializable
    data object Done : StudyBuildEvent
}

@Serializable
data class StudyBuildRetryRequest(val elements: List<StudyBuildElement> = emptyList())

/** A study session snapshot scoped to a device token. */
@Serializable
data class SavedStudySession(
    val id: String,
    val sourceMessageId: String? = null,
    val languageTag: String,
    val text: String,
    val textLanguageTag: String,
    val session: StudySessionResponse,
    val createdAt: Long,
    val updatedAt: Long,
    val name: String = "",
    val examGrade: StudyExamGrade? = null,
    val build: StudyBuildState? = null,
    val adventureProgress: StudyAdventureProgress? = null,
    val breakdownProgress: StudyBreakdownProgress? = null,
)

@Serializable
data class SavedStudySessionSummary(
    val id: String,
    val sourceMessageId: String? = null,
    val languageTag: String,
    val text: String,
    val textLanguageTag: String,
    val createdAt: Long,
    val updatedAt: Long,
    val sentenceImageUrls: List<String> = emptyList(),
    val name: String = "",
    val examGrade: StudyExamGrade? = null,
)

fun StudySessionResponse.sentenceImageUrls(): List<String> = sentences.mapNotNull { sentence ->
    sentence.imageUrl?.trim()?.takeIf { it.isNotEmpty() }
}

fun StudySessionResponse.wordEmojisFor(word: String): List<String> {
    val key = word.trim().lowercase()
    if (key.isEmpty()) return emptyList()
    return wordEmojis.orEmpty().firstOrNull { it.word.trim().lowercase() == key }?.emojis.orEmpty()
}

@Serializable
data class SavedStudySessionsResponse(val items: List<SavedStudySessionSummary>)

/** Paged study sessions from other devices, newest first. */
@Serializable
data class CommunityStudySessionsResponse(
    val items: List<SavedStudySessionSummary>,
    val nextCursor: String? = null,
)
