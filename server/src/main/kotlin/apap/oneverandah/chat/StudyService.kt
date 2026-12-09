package apap.oneverandah.chat

import apap.oneverandah.api.STUDY_COMPREHEND_GRID_SIZE
import apap.oneverandah.api.STUDY_COMPREHEND_MIN_ACTIONS
import apap.oneverandah.api.STUDY_COMPREHEND_SCENE_COUNT
import apap.oneverandah.api.STUDY_COMPREHEND_TILE_COUNT
import apap.oneverandah.api.StudyComprehendBuildStatus
import apap.oneverandah.api.StudyComprehendEnvironment
import apap.oneverandah.api.StudyComprehendGenerateRequest
import apap.oneverandah.api.StudyComprehendJobResponse
import apap.oneverandah.api.StudyComprehendScene
import apap.oneverandah.api.StudyComprehendSpriteSpec
import apap.oneverandah.api.StudyComprehendTimeOfDay
import apap.oneverandah.api.StudyComprehendWeather
import apap.oneverandah.api.StudyComprehendWorld
import apap.oneverandah.api.mergeStudyComprehendWorlds
import apap.oneverandah.api.StudyDissectSentenceRequest
import apap.oneverandah.api.StudyDissectSentenceResponse
import apap.oneverandah.api.StudyChunk
import apap.oneverandah.api.alignStudyChunks
import apap.oneverandah.api.studyBreakdownSuffixes
import apap.oneverandah.api.StudyBuildMode
import apap.oneverandah.api.StudyBuildRequest
import apap.oneverandah.api.StudyExamBeat
import apap.oneverandah.api.StudyExamBeatKind
import apap.oneverandah.api.StudyExamBeatScore
import apap.oneverandah.api.StudyExamScene
import apap.oneverandah.api.StudyExamSceneRequest
import apap.oneverandah.api.StudyExamScoreRequest
import apap.oneverandah.api.StudyExamScoreResponse
import apap.oneverandah.api.STUDY_EXAM_BEAT_COUNT
import apap.oneverandah.api.STUDY_EXAM_ROUND_COUNT
import apap.oneverandah.api.isTenRoundExam
import apap.oneverandah.api.StudyExampleSentence
import apap.oneverandah.api.StudyExampleToken
import apap.oneverandah.api.StudyExpressCheckRequest
import apap.oneverandah.api.StudyExpressCheckResponse
import apap.oneverandah.api.StudyExpressGenerateRequest
import apap.oneverandah.api.StudyExpressGenerateResponse
import apap.oneverandah.api.StudyListenCheckRequest
import apap.oneverandah.api.StudyListenCheckResponse
import apap.oneverandah.api.StudyPlayChatMessage
import apap.oneverandah.api.StudyPlayHistoryMessage
import apap.oneverandah.api.StudyPlayScenario
import apap.oneverandah.api.StudyPlayScenariosRequest
import apap.oneverandah.api.StudyPlayScenariosResponse
import apap.oneverandah.api.StudyPlayTurnRequest
import apap.oneverandah.api.StudyPlayTurnResponse
import apap.oneverandah.api.StudyWriteCheckRequest
import apap.oneverandah.api.StudyWriteCheckResponse
import apap.oneverandah.api.StudyPlaygroundImageResponse
import apap.oneverandah.api.StudyPlaygroundImageStatus
import apap.oneverandah.api.StudySentence
import apap.oneverandah.api.StudySentenceImageRequest
import apap.oneverandah.api.StudySentenceImageResponse
import apap.oneverandah.api.StudyIntentResponse
import apap.oneverandah.api.StudyInspection
import apap.oneverandah.api.StudyInspectionRequest
import apap.oneverandah.api.StudyDescribePassage
import apap.oneverandah.api.StudyDescribeRequest
import apap.oneverandah.api.STUDY_DESCRIBE_PASSAGE_COUNT
import apap.oneverandah.api.StudyGroupsRequest
import apap.oneverandah.api.STUDY_MESH_SCHEMA_VERSION
import apap.oneverandah.api.StudyMeshEngine
import apap.oneverandah.api.StudyMeshExpandRequest
import apap.oneverandah.api.StudyMeshExtractRequest
import apap.oneverandah.api.StudyMeshExtractResult
import apap.oneverandah.api.StudyMeshGrammarCard
import apap.oneverandah.api.StudyMeshGrammarRequest
import apap.oneverandah.api.StudyMeshParadigm
import apap.oneverandah.api.StudyMeshParadigmRequest
import apap.oneverandah.api.StudyMeshParadigmResult
import apap.oneverandah.api.StudyMeshRealization
import apap.oneverandah.api.StudyMeshRole
import apap.oneverandah.api.StudyMeshValidateRequest
import apap.oneverandah.api.StudyMeshWord
import apap.oneverandah.api.StudyMeshWordSource
import apap.oneverandah.api.StudyMeshWorld
import apap.oneverandah.api.studyMeshAlignChunks
import apap.oneverandah.api.studyMeshHoleOf
import apap.oneverandah.api.studyMeshMarkerTexts
import apap.oneverandah.api.studyMeshSurfaceKey
import apap.oneverandah.api.studyMeshTemplateValid
import apap.oneverandah.api.studyMeshVerbRun
import apap.oneverandah.api.studyMeshClauseSpans
import apap.oneverandah.api.StudyMeshSeed
import apap.oneverandah.api.StudyMeshChunk
import apap.oneverandah.api.StudyMeshSlots
import apap.oneverandah.api.StudyStructuresRequest
import apap.oneverandah.api.StudyStructure
import apap.oneverandah.api.StudyWordEmojiTarget
import apap.oneverandah.api.StudyWordEmojis
import apap.oneverandah.api.StudyWordEmojisRequest
import apap.oneverandah.api.StudyGarden
import apap.oneverandah.api.StudyGardenLayout
import apap.oneverandah.api.StudyGardenWorld
import apap.oneverandah.api.STUDY_SCENES_MAX_COUNT
import apap.oneverandah.api.STUDY_SCENES_MIN_COUNT
import apap.oneverandah.api.StudyScene
import apap.oneverandah.api.StudySceneBubble
import apap.oneverandah.api.StudyScenesWorld
import apap.oneverandah.api.StudyWordGroup
import apap.oneverandah.api.StudyWordGroupItem
import apap.oneverandah.api.StudyQaRequest
import apap.oneverandah.api.StudyQaResponse
import apap.oneverandah.api.StudySessionRequest
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyTranslateRequest
import apap.oneverandah.api.StudyStoryCharacter
import apap.oneverandah.api.StudyStoryCharactersRequest
import apap.oneverandah.api.StudyStoryCharactersResponse
import apap.oneverandah.api.StudyNearSynonym
import apap.oneverandah.api.StudyToken
import apap.oneverandah.api.StudyTokenStatus
import apap.oneverandah.api.StudyTalkExpression
import apap.oneverandah.api.StudyTalkScene
import apap.oneverandah.api.StudyTalkTurn
import apap.oneverandah.api.StudyTalkWorld
import apap.oneverandah.api.STUDY_TALK_MAX_TURNS_PER_SCENE
import apap.oneverandah.api.STUDY_TALK_MIN_TURNS_PER_SCENE
import apap.oneverandah.api.STUDY_TALK_SCENE_COUNT
import apap.oneverandah.api.StudyWordRecallLine
import apap.oneverandah.api.StudyWordImageRequest
import apap.oneverandah.api.StudyWordImageResponse
import apap.oneverandah.api.StudyWordPlaygroundRequest
import apap.oneverandah.api.StudyWordPlaygroundResponse
import apap.oneverandah.images.PromptFactory
import apap.oneverandah.logging.SafeFailureDiagnostics
import apap.oneverandah.model.Language
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import org.slf4j.LoggerFactory

private const val playScenarioCount = 4
private const val STUDY_TALK_GENERATION_ATTEMPTS = 3
private const val STUDY_SCENE_IMAGE_SIZE = "1664*928"
private const val DEFAULT_COMPREHEND_MAX_ATTEMPTS = 3
private const val MAX_MESH_EXPANSION_WORDS_PER_BATCH = 24
private val DEFAULT_COMPREHEND_RETRY_BACKOFF_MILLIS = listOf(2_000L, 5_000L, 10_000L)
private val studyTalkWordSeparator = Regex("[\\p{P}\\p{S}]+")
private val studyTalkBackgroundForbiddenWords = setOf(
    "person", "people", "someone", "somebody", "anyone", "man", "men", "woman", "women", "child", "children",
    "character", "characters", "human", "figure", "figures", "face", "faces", "silhouette", "silhouettes",
    "portrait", "portraits", "shopkeeper", "vendor", "waiter", "customer", "neighbor", "neighbour", "seller",
    "stranger", "pedestrian", "commuter", "passenger", "barista", "cashier", "worker", "student", "teacher",
    "friend", "family", "couple", "crowd", "crowded", "group", "gardener", "staff",
    "speech", "dialog", "dialogue", "talk", "talking", "chat", "chatting", "conversation", "conversations",
    "speak", "speaking", "spoken", "bubble", "bubbles", "balloon", "balloons", "caption", "captions",
    "subtitle", "subtitles", "text", "writing", "written", "letter", "letters", "word", "words", "label",
    "labels", "sign", "signs", "signage", "logo", "logos", "watermark", "watermarks", "printed", "print",
    "menu", "newspaper", "poster", "notice", "billboard", "placard",
)
private val studyTalkBackgroundForbiddenPattern = Regex(
    "\\b(?:${studyTalkBackgroundForbiddenWords.joinToString("|") { Regex.escape(it) }})\\b",
    RegexOption.IGNORE_CASE,
)

private fun studyTalkWords(value: String): List<String> = value.lowercase()
    .replace(studyTalkWordSeparator, " ")
    .split(Regex("\\s+"))
    .filter(String::isNotEmpty)

private fun sanitizeTalkScenery(description: String, fallback: String = "An unoccupied location with quiet light and architectural detail."): String = description
    .replace(studyTalkBackgroundForbiddenPattern, " ")
    .replace(Regex("\\s+"), " ")
    .trim()
    .ifBlank { fallback }

private fun uniqueTalkText(value: String, fallback: String, used: MutableSet<String>): String {
    val base = value.trim().ifBlank { fallback }
    var candidate = base
    var suffix = 2
    fun normalized(text: String): String = studyTalkWords(text).joinToString(" ").ifBlank { text.lowercase() }
    while (!used.add(normalized(candidate))) {
        candidate = "$base ($suffix)"
        suffix++
    }
    return candidate
}

data class StudyGenerationRequest(
    val text: String,
    val languageTag: String,
)

/** Source material for an English movie-still description used by image prompts. */
data class StudySceneGenerationRequest(
    val sentence: String,
    val fullText: String = "",
    val sentenceIndex: Int = 0,
    val sentenceCount: Int = 1,
    val characters: List<StudyStoryCharacter> = emptyList(),
    val word: String = "",
    val contextualMeaning: String = "",
    val exampleTranslation: String = "",
    val scenarioDescription: String = "",
    val spokenLine: String = "",
    val natural: Boolean? = null,
    val textLanguageTag: String = "",
)

data class StudyDissectGenerationRequest(
    val text: String,
    val sentenceText: String,
    val tokens: List<String>,
    val textLanguageTag: String,
    val languageTag: String,
)

data class StudyChunkGenerationRequest(
    val sentenceText: String,
    val tokens: List<String>,
    val textLanguageTag: String,
    val languageTag: String,
)

data class StudyNeedScenarioToken(
    val tokenIndex: Int,
    val text: String,
    val literalMeaning: String,
    val contextualMeaning: String,
    val register: String,
)

data class StudyNeedScenarioGenerationRequest(
    val sentenceText: String,
    val tokens: List<StudyNeedScenarioToken>,
    val textLanguageTag: String,
    val languageTag: String,
)

data class StudyExampleDissectGenerationRequest(
    val word: String,
    val contextualMeaning: String,
    val exampleSentences: List<StudyExampleSentence>,
    val textLanguageTag: String,
    val languageTag: String,
)

data class StudyWordPlaygroundGenerationRequest(
    val word: String,
    val sentence: String,
    val textLanguageTag: String,
    val languageTag: String,
    val literalMeaning: String = "",
    val contextualMeaning: String = "",
)

data class StudyWordPlaygroundJudgment(
    val natural: Boolean,
    val summary: String,
)

data class StudyCharactersGenerationRequest(
    val text: String,
    val textLanguageTag: String,
)

data class StudyPlayScenariosGenerationRequest(
    val text: String,
    val textLanguageTag: String,
    val languageTag: String,
    val characters: List<StudyStoryCharacter> = emptyList(),
)

/** Scenario design from the model before image jobs are attached. */
data class StudyPlayScenarioDesign(
    val description: String,
    val openingLine: String? = null,
)

data class StudyPlayTurnGenerationRequest(
    val text: String,
    val textLanguageTag: String,
    val languageTag: String,
    val scenarioDescription: String,
    val userMessage: String,
    val history: List<StudyPlayHistoryMessage> = emptyList(),
    val characters: List<StudyStoryCharacter> = emptyList(),
)

data class StudyPlayTurnDesign(
    val description: String,
    val reply: String,
)

data class StudyExamSceneGenerationRequest(
    val text: String,
    val textLanguageTag: String,
    val languageTag: String,
    val sentences: List<StudySentence>,
    val characters: List<StudyStoryCharacter>,
)

data class StudyExamBeatJudgmentRequest(
    val setting: String,
    val beat: StudyExamBeat,
    val transcript: String,
    val textLanguageTag: String,
    val languageTag: String,
)

data class StudyExamJudgment(
    val points: Int,
    val feedback: String,
)

data class StudyWriteCheckGenerationRequest(
    val expected: String,
    val attempt: String,
    val textLanguageTag: String,
    val languageTag: String,
)

data class StudyWriteFeedback(
    val feedback: String,
)

data class StudyExpressCheckGenerationRequest(
    val meaning: String,
    val attempt: String,
    val textLanguageTag: String,
    val languageTag: String,
    val referenceText: String = "",
)

data class StudyExpressJudgment(
    val correct: Boolean,
    val feedback: String,
)

data class StudyListenCheckGenerationRequest(
    val sourceText: String,
    val expectedMeaning: String,
    val attempt: String,
    val textLanguageTag: String,
    val languageTag: String,
)

data class StudyExpressGenerateGenerationRequest(
    val text: String,
    val textLanguageTag: String,
    val languageTag: String,
    val vocabulary: List<String> = emptyList(),
    val previousSentences: List<String> = emptyList(),
)

data class StudyTalkGenerationRequest(
    val text: String,
    val textLanguageTag: String,
    val languageTag: String,
    val sentences: List<StudySentence>,
    val characters: List<StudyStoryCharacter>,
)

data class StudyScenesPlanRequest(
    val text: String,
    val textLanguageTag: String,
    val sentences: List<String>,
)

data class StudySceneDesign(
    val id: String,
    val title: String,
    val description: String,
    val sentenceIndexes: List<Int>,
)

/** Designed cast member before portrait jobs are attached. */
data class StudyCharacterDesign(
    val id: String,
    val name: String,
    val role: String,
    val description: String,
)

/**
 * Generates and stores a study image; returns a public URL.
 * [referenceImageUrls] are optional character (or other) identity references for R2I.
 */
fun interface StudyPlaygroundImageGenerator {
    suspend fun generate(prompt: String, referenceImageUrls: List<String>): String

    suspend fun generate(prompt: String, referenceImageUrls: List<String>, size: String?): String =
        generate(prompt, referenceImageUrls)

    suspend fun generateMaskedPortrait(
        prompt: String,
        referenceImageUrls: List<String>,
        maskPrompt: String,
        size: String? = null,
    ): String = generate("$prompt\n\n$maskPrompt", referenceImageUrls)
}

fun interface StudyTalkAudioGenerator {
    suspend fun generate(text: String, languageTag: String): String
}

fun interface StudyComprehendMusicGenerator {
    suspend fun generate(prompt: String): String
}

fun interface StudyGardenMusicGenerator {
    suspend fun generate(prompt: String, lyrics: String): String
}

interface StudyAiClient {
    /**
     * Pulls verbatim study-language material out of mixed chat/coaching text.
     * Default keeps the original so tests and lighter fakes stay unchanged.
     */
    suspend fun extractStudyText(request: StudyGenerationRequest): String = request.text.trim()

    /** Translates lesson text into the requested study language; lightweight clients keep it unchanged. */
    suspend fun translateStudyText(request: StudyTranslateRequest): String = request.text.trim()

    suspend fun answerStudyQa(request: StudyQaRequest): String = ""
    suspend fun inspectStudyTranslation(request: StudyInspectionRequest): StudyInspection =
        StudyInspection(translation = "", sentences = emptyList())
    suspend fun generateStudyDescribe(request: StudyDescribeRequest): List<StudyDescribePassage> =
        throw UnsupportedOperationException("Study Describe generation is not implemented by this AI client")
    suspend fun generateStudyGroups(request: StudyGroupsRequest): List<StudyWordGroup> =
        throw UnsupportedOperationException("Study Groups generation is not implemented by this AI client")
    suspend fun generateStudyStructures(request: StudyStructuresRequest): List<StudyStructure> =
        throw UnsupportedOperationException("Study Structures generation is not implemented by this AI client")
    /** Decomposes one study-text sentence into mesh slots, surface chunks, and lexicon words. */
    suspend fun extractStudyMesh(request: StudyMeshExtractRequest): StudyMeshExtractResult =
        throw UnsupportedOperationException("Study Mesh extraction is not implemented by this AI client")
    /**
     * Splits a sentence the slot layer cannot compose into contiguous verbatim clause spans.
     * Default is empty so lighter fakes stay unchanged; [StudyService] then keeps a display-only seed.
     */
    suspend fun splitStudyMeshClauses(request: StudyMeshExtractRequest): List<String> = emptyList()
    /** Adds compatible partner words for the supplied lexicon batch; never replaces study-text words. */
    suspend fun expandStudyMeshLexicon(request: StudyMeshExpandRequest): List<StudyMeshWord> =
        throw UnsupportedOperationException("Study Mesh expansion is not implemented by this AI client")
    /** Declares how mood, polarity and politeness attach to the verb, once per language. */
    suspend fun generateStudyMeshParadigm(request: StudyMeshParadigmRequest): StudyMeshParadigmResult =
        throw UnsupportedOperationException("Study Mesh paradigm generation is not implemented by this AI client")
    suspend fun generateStudyMeshGrammar(request: StudyMeshGrammarRequest): List<StudyMeshGrammarCard> =
        throw UnsupportedOperationException("Study Mesh grammar generation is not implemented by this AI client")
    /** Returns the subset of generated sentences that read naturally; study-text sentences are never sent. */
    suspend fun validateStudyMeshSentences(request: StudyMeshValidateRequest): List<String> =
        throw UnsupportedOperationException("Study Mesh validation is not implemented by this AI client")
    suspend fun generateStudyWordEmojis(request: StudyWordEmojisRequest): List<StudyWordEmojis> =
        throw UnsupportedOperationException("Study word emoji generation is not implemented by this AI client")
    suspend fun generateStudyGardenThemes(
        phraseBatches: List<List<String>>,
        textLanguageTag: String,
    ): List<String> = throw UnsupportedOperationException("Study Garden generation is not implemented by this AI client")
    suspend fun generateStudyGardenPhraseEmojis(
        garden: StudyGarden,
        textLanguageTag: String,
    ): Map<String, List<String>> =
        throw UnsupportedOperationException("Study Garden emoji generation is not implemented by this AI client")
    suspend fun generateStudyGardenLayout(garden: StudyGarden): StudyGardenLayout =
        throw UnsupportedOperationException("Study Garden layout generation is not implemented by this AI client")
    suspend fun generateStudyScenes(request: StudyScenesPlanRequest): List<StudySceneDesign> =
        listOf(
            StudySceneDesign(
                id = "scene-1",
                title = "A moment together",
                description = "A warm everyday place where the study conversation takes place.",
                sentenceIndexes = request.sentences.indices.toList(),
            ),
        )
    suspend fun generateStudySceneBubbleLayout(
        scene: StudyScene,
        sentences: Map<Int, String>,
        imageUrl: String,
    ): List<StudySceneBubble> = scene.sentenceIndexes.mapIndexed { index, sentenceIndex ->
        StudySceneBubble(
            id = "${scene.id}-bubble-${index + 1}",
            sentenceIndex = sentenceIndex,
            x = (0.08f + (index % 3) * 0.3f).coerceAtMost(0.65f),
            y = (0.12f + (index / 3) * 0.32f).coerceAtMost(0.6f),
            width = 0.28f,
            height = 0.18f,
        )
    }

    /**
     * Turns a learner prompt into the study text they meant (e.g. generate
     * example sentences). Default keeps the original so tests and fakes stay
     * unchanged; exact-mode clients skip this entirely.
     */
    suspend fun generateStudyIntent(request: StudyGenerationRequest): String = request.text.trim()

    suspend fun generateStudySessionName(text: String, languageTag: String): String = text.trim().take(80)

    /**
     * Turns a study sentence (or a word's first example) into a detailed English
     * movie-still description. Default is empty so tests and lighter fakes stay
     * unchanged; [StudyService] then uses a source-free English fallback.
     */
    suspend fun designIntendedScene(request: StudySceneGenerationRequest): String = ""

    suspend fun generateSkeleton(request: StudyGenerationRequest): StudySessionResponse
    suspend fun dissectSentence(request: StudyDissectGenerationRequest): StudySentence
    suspend fun chunkSentence(request: StudyChunkGenerationRequest): List<StudyChunk> = emptyList()
    suspend fun generateWordRecallScenarios(
        request: StudyNeedScenarioGenerationRequest,
    ): Map<Int, List<StudyWordRecallLine>> =
        throw UnsupportedOperationException("Word Recall conversation generation is not implemented by this AI client")
    suspend fun dissectExampleSentences(
        request: StudyExampleDissectGenerationRequest,
    ): List<StudyExampleSentence> = request.exampleSentences.map { example ->
        val meaning = example.translation.ifBlank { example.text }
        example.copy(
            tokens = listOf(
                StudyExampleToken(
                    text = example.text,
                    translation = meaning,
                    contextualMeaning = meaning,
                ),
            ),
        )
    }
    suspend fun evaluateWordUsage(request: StudyWordPlaygroundGenerationRequest): StudyWordPlaygroundJudgment
    suspend fun designStoryCharacters(request: StudyCharactersGenerationRequest): List<StudyCharacterDesign>
    suspend fun generatePlayScenarios(request: StudyPlayScenariosGenerationRequest): List<StudyPlayScenarioDesign>
    suspend fun generatePlayTurn(request: StudyPlayTurnGenerationRequest): StudyPlayTurnDesign
    suspend fun generateExamScene(request: StudyExamSceneGenerationRequest): StudyExamScene =
        throw UnsupportedOperationException("Study exam scene generation is not supported")

    suspend fun generateTalkWorld(request: StudyTalkGenerationRequest): StudyTalkWorld =
        fallbackStudyTalkWorld(request)

    suspend fun generateComprehendWorld(request: StudyComprehendGenerateRequest): StudyComprehendWorld =
        throw UnsupportedOperationException("Study Comprehend world generation is not supported")

    suspend fun evaluateExamBeat(request: StudyExamBeatJudgmentRequest): StudyExamJudgment =
        StudyExamJudgment(points = 0, feedback = "")

    suspend fun evaluateWriteAttempt(request: StudyWriteCheckGenerationRequest): StudyWriteFeedback
    suspend fun evaluateExpressAttempt(request: StudyExpressCheckGenerationRequest): StudyExpressJudgment
    suspend fun evaluateListenAttempt(request: StudyListenCheckGenerationRequest): StudyExpressJudgment =
        StudyExpressJudgment(correct = false, feedback = "")

    suspend fun generateExpressSentences(request: StudyExpressGenerateGenerationRequest): List<StudyExampleSentence>
}

class StudyService(
    private val aiClient: StudyAiClient,
    private val imageGenerator: StudyPlaygroundImageGenerator? = null,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
    private val idGenerator: () -> String = { UUID.randomUUID().toString() },
    private val clock: () -> Long = System::currentTimeMillis,
    private val talkCharacterImageSize: String? = null,
    private val talkAudioGenerator: StudyTalkAudioGenerator? = null,
    private val musicGenerator: StudyComprehendMusicGenerator? = null,
    private val comprehendMaxAttempts: Int = DEFAULT_COMPREHEND_MAX_ATTEMPTS,
    private val comprehendRetryBackoffMillis: List<Long> = DEFAULT_COMPREHEND_RETRY_BACKOFF_MILLIS,
    private val gardenMusicGenerator: StudyGardenMusicGenerator? = null,
) {
    private val log = LoggerFactory.getLogger(StudyService::class.java)

    /**
     * Mesh answers are cached here, around validation, never around the bare provider call:
     * a rejected answer must not be replayed to the queue's next attempt.
     */
    private val meshCache = StudyMeshCache()
    private val meshJson = Json { encodeDefaults = true }

    val supportsTalkImages: Boolean get() = imageGenerator != null
    val supportsGardenMusic: Boolean get() = gardenMusicGenerator != null

    suspend fun planGardenWorld(phrases: List<String>, textLanguageTag: String): StudyGardenWorld {
        val normalizedPhrases = phrases.map(String::trim).filter(String::isNotEmpty)
        require(normalizedPhrases.isNotEmpty()) { "Study Garden requires at least one practice phrase." }
        val phraseBatches = normalizedPhrases.chunked(apap.oneverandah.api.STUDY_GARDEN_PHRASES_PER_GARDEN)
        val themes = aiClient.generateStudyGardenThemes(phraseBatches, Language.normalizeContentTag(textLanguageTag))
        require(themes.size == phraseBatches.size) {
            "Study Garden must generate exactly one theme for each phrase group."
        }
        return StudyGardenBuilder.planWorld(normalizedPhrases, themes)
    }

    suspend fun gardenPhraseEmojis(garden: StudyGarden, textLanguageTag: String): StudyGarden =
        StudyGardenBuilder.withPhraseEmojis(
            garden,
            aiClient.generateStudyGardenPhraseEmojis(garden, Language.normalizeContentTag(textLanguageTag)),
        )

    suspend fun gardenLayout(garden: StudyGarden): StudyGardenLayout =
        StudyGardenBuilder.normalizeLayout(garden, aiClient.generateStudyGardenLayout(garden))

    suspend fun gardenMusic(studyText: String): String {
        val generator = requireNotNull(gardenMusicGenerator) { "Study Garden music generation is unavailable." }
        val url = generator.generate(
            "Create a gentle, loopable vocal ambient theme for exploring a secluded, foggy moonlit garden. " +
                    "Sing the supplied lyrics clearly and naturally, with soft breathy flute, distant bell tones, warm low strings, " +
                    "subtle water and night-insect textures, and no abrupt changes or percussion-heavy sections. Use only the supplied lyrics.",
            studyText,
        ).trim()
        require(url.isNotEmpty()) { "Study Garden music generation returned no audio URL." }
        return url
    }

    /** Shared async job store for playground stills, character portraits, and sentence visuals. */
    private val studyImages = ConcurrentHashMap<String, StudyPlaygroundImageResponse>()
    private val comprehendJobs = ConcurrentHashMap<String, StudyComprehendJobResponse>()
    private val activeComprehendJobByKey = ConcurrentHashMap<String, String>()
    private val comprehendCheckpoints = ConcurrentHashMap<String, StudyComprehendWorld>()

    /**
     * Parse-mode prep: generate the study text the learner asked for, which the
     * client then sends through [skeleton] as usual.
     */
    suspend fun intendedStudyText(rawRequest: StudySessionRequest): StudyIntentResponse {
        val request = requireNotNull(rawRequest.normalizedOrNull()) { "Study text must not be blank" }
        val composed = aiClient.generateStudyIntent(
            StudyGenerationRequest(
                text = request.text,
                languageTag = request.languageTag,
            ),
        ).trim().ifEmpty { request.text }
        return StudyIntentResponse(text = composed)
    }

    /** Translate existing lesson text before creating a study session for it. */
    suspend fun translateStudyText(rawRequest: StudyTranslateRequest): StudyIntentResponse {
        val request =
            requireNotNull(rawRequest.normalizedOrNull()) { "Study translation requires text and a target language" }
        val translated = aiClient.translateStudyText(request).trim().ifEmpty { request.text }
        return StudyIntentResponse(text = translated)
    }

    suspend fun answerStudyQa(rawRequest: StudyQaRequest): StudyQaResponse {
        val request = requireNotNull(rawRequest.normalizedOrNull()) {
            "Study Q&A requires non-blank study text and question"
        }
        val answer = aiClient.answerStudyQa(request).trim().take(600)
        require(answer.isNotEmpty()) { "Study Q&A answer must not be blank" }
        return StudyQaResponse(answer)
    }

    suspend fun inspectStudyTranslation(rawRequest: StudyInspectionRequest): StudyInspection {
        val request = requireNotNull(rawRequest.normalizedOrNull()) {
            "Study inspection requires non-blank text and at least one sentence"
        }
        val generated = aiClient.inspectStudyTranslation(request)
        val translation = generated.translation.trim()
        require(translation.isNotEmpty()) { "Study inspection translation must not be blank" }
        val sentencesBySource = generated.sentences.mapNotNull { sentence ->
            val source = sentence.sourceText.trim()
            val translated = sentence.translatedText.trim()
            if (source !in request.sentences || translated.isEmpty()) return@mapNotNull null
            source to sentence.copy(sourceText = source, translatedText = translated)
        }.toMap()
        val orderedSentences = request.sentences.mapNotNull(sentencesBySource::get)
        return StudyInspection(translation = translation, sentences = orderedSentences)
    }

    suspend fun generateStudyDescribe(rawRequest: StudyDescribeRequest): List<StudyDescribePassage> {
        val request = requireNotNull(rawRequest.normalizedOrNull()) {
            "Study Describe requires non-blank study text"
        }
        val generated = aiClient.generateStudyDescribe(request)
        require(generated.size == STUDY_DESCRIBE_PASSAGE_COUNT) {
            "Study Describe must generate exactly $STUDY_DESCRIBE_PASSAGE_COUNT passages"
        }
        return generated.mapIndexed { index, passage ->
            val title = passage.title.trim()
            val text = passage.text.trim()
            val translation = passage.translation.trim()
            require(title.isNotEmpty()) { "Study Describe passage ${index + 1} must have a title" }
            require(text.isNotEmpty()) { "Study Describe passage ${index + 1} must have target-language text" }
            require(translation.isNotEmpty()) { "Study Describe passage ${index + 1} must have a translation" }
            val sentences = passage.sentences.map { sentence ->
                val sourceText = sentence.sourceText.trim()
                val translatedText = sentence.translatedText.trim()
                require(sourceText.isNotEmpty() && text.contains(sourceText)) {
                    "Study Describe passage ${index + 1} has a sentence outside its target-language text"
                }
                require(translatedText.isNotEmpty() && translation.contains(translatedText)) {
                    "Study Describe passage ${index + 1} has a sentence outside its translation"
                }
                sentence.copy(sourceText = sourceText, translatedText = translatedText)
            }
            require(sentences.isNotEmpty()) { "Study Describe passage ${index + 1} must include sentence mappings" }
            passage.copy(title = title, text = text, translation = translation, sentences = sentences)
        }
    }

    suspend fun generateStudyGroups(rawRequest: StudyGroupsRequest): List<StudyWordGroup> {
        val request = requireNotNull(rawRequest.normalizedOrNull()) {
            "Study Groups requires non-blank study text"
        }
        val generated = aiClient.generateStudyGroups(request)
        if (generated.isEmpty()) return emptyList()
        val normalized = generated.mapNotNull { group ->
            val name = group.name.trim().takeIf(String::isNotEmpty) ?: return@mapNotNull null
            val category = group.category.trim()
            val usageNote = group.usageNote?.trim()
                ?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
            val itemsByWord = linkedMapOf<String, StudyWordGroupItem>()
            group.items.forEach { item ->
                val text = item.text.trim().takeIf(String::isNotEmpty) ?: return@forEach
                val gloss = item.gloss.trim().takeIf(String::isNotEmpty) ?: return@forEach
                val emoji = item.emoji.trim().ifEmpty { "🔹" }
                val existing = itemsByWord[text]
                itemsByWord[text] = if (existing == null) {
                    StudyWordGroupItem(
                        text = text,
                        gloss = gloss,
                        emoji = emoji,
                        inSession = item.inSession,
                    )
                } else {
                    existing.copy(inSession = existing.inSession || item.inSession)
                }
            }
            val items = itemsByWord.values.take(8)
            if (items.size < 2) return@mapNotNull null
            StudyWordGroup(
                name = name,
                category = category,
                isOrdered = group.isOrdered,
                items = items,
                usageNote = usageNote,
            )
        }
        require(normalized.isNotEmpty()) {
            "Study Groups must contain valid groupings when non-empty"
        }
        return normalized
    }

    suspend fun generateStudyStructures(rawRequest: StudyStructuresRequest): List<StudyStructure> {
        val request = requireNotNull(rawRequest.normalizedOrNull()) {
            "Study Structures requires non-blank study text"
        }
        val generated = aiClient.generateStudyStructures(request)
        if (generated.isEmpty()) return emptyList()
        return generated.mapNotNull { structure ->
            val pattern = structure.pattern.trim().takeIf(String::isNotEmpty) ?: return@mapNotNull null
            if (pattern.split('+').count { it.trim().isNotEmpty() } < 3) return@mapNotNull null
            val explanation = structure.explanation.trim().takeIf(String::isNotEmpty) ?: return@mapNotNull null
            val examples = structure.examplesFromText.mapNotNull { example ->
                val text = example.text.trim().takeIf(String::isNotEmpty) ?: return@mapNotNull null
                val translation = example.translation.trim().takeIf(String::isNotEmpty) ?: return@mapNotNull null
                if (!request.text.contains(text, ignoreCase = true)) return@mapNotNull null
                example.copy(text = text, translation = translation)
            }.distinctBy { it.text }
            if (examples.isEmpty()) return@mapNotNull null
            val variations = structure.variations.mapNotNull { variation ->
                val text = variation.text.trim().takeIf(String::isNotEmpty) ?: return@mapNotNull null
                val translation = variation.translation.trim().takeIf(String::isNotEmpty) ?: return@mapNotNull null
                variation.copy(
                    text = text,
                    pronunciation = "",
                    translation = translation,
                )
            }.take(5)
            if (variations.size < 5) return@mapNotNull null
            structure.copy(
                pattern = pattern,
                examplesFromText = examples,
                explanation = explanation,
                variations = variations,
            )
        }
    }

    /** Extraction is the one mandatory mesh step: its output must round-trip the study sentence verbatim. */
    suspend fun extractStudyMesh(rawRequest: StudyMeshExtractRequest): StudyMeshExtractResult {
        val sentence = rawRequest.sentence.trim()
        require(sentence.isNotEmpty()) { "Study Mesh extraction requires a non-blank study sentence" }
        val request = rawRequest.copy(text = rawRequest.text.trim(), sentence = sentence)
        val key = StudyMeshCacheKey(
            "extract",
            request.textLanguageTag,
            request.languageTag,
            meshJson.encodeToString(StudyMeshExtractRequest.serializer(), request),
        )
        return meshCache.getOrPut(key) { extractStudyMeshUncached(request) }
    }

    private suspend fun extractStudyMeshUncached(
        request: StudyMeshExtractRequest,
        allowSplit: Boolean = true,
    ): StudyMeshExtractResult {
        val sentence = request.sentence
        val result = aiClient.extractStudyMesh(request)
        val extracted = result.seeds.single()
        val words = result.words.mapNotNull { word ->
            val id = word.id.trim().takeIf(String::isNotEmpty) ?: return@mapNotNull null
            val surface = word.surface.trim().takeIf(String::isNotEmpty) ?: return@mapNotNull null
            word.copy(
                id = id,
                surface = surface,
                reading = word.reading?.trim()?.takeIf(String::isNotEmpty),
                gloss = word.gloss.trim(),
                source = StudyMeshWordSource.STUDY_TEXT,
            )
        }.distinctBy { it.id }
        val byId = words.associateBy { it.id }
        val slots = extracted.slots
        // A nominal predicate or a counting label has no verb at all; a blank slot is that clause type.
        require(slots.verb.isBlank() || byId.values.any { it.role == StudyMeshRole.VERB }) {
            "Study Mesh extraction must collect at least one verb from the study sentence"
        }
        require(slots.verb.isBlank() || byId[slots.verb]?.role == StudyMeshRole.VERB) {
            "Study Mesh seed verb must be a collected verb word"
        }
        listOf(
            slots.time to StudyMeshRole.TIME,
            slots.subject to StudyMeshRole.SUBJECT,
            slots.objectSlot to StudyMeshRole.OBJECT,
            slots.modal to StudyMeshRole.MODAL,
        ).forEach { (id, role) ->
            if (id != null) {
                require(byId[id]?.role == role) { "Study Mesh seed slot must reference a collected ${role.name.lowercase()} word" }
            }
        }
        val chunks = studyMeshAlignChunks(extracted.chunks.filter { it.text.isNotBlank() }, sentence)
        require(chunks.isNotEmpty()) { "Study Mesh extraction must produce surface chunks" }
        val rebuilt = chunks.joinToString("") { it.text + if (it.spaceAfter) " " else "" }
        require(studyMeshSurfaceKey(rebuilt) == studyMeshSurfaceKey(sentence)) {
            "Study Mesh chunks must reproduce the study sentence verbatim; " +
                "expected ${meshDiagnostic(sentence)}, chunks gave ${meshDiagnostic(rebuilt)}"
        }
        chunks.forEach { chunk ->
            val wordId = chunk.wordId ?: return@forEach
            require(byId.containsKey(wordId)) { "Study Mesh chunk references an unknown word id" }
        }
        // A labelled verb chunk still names the verb when the model left the slot blank; without it
        // the chunk would stay frozen and the seed would offer no verb moves.
        val verbId = slots.verb.ifBlank {
            chunks.firstOrNull { it.role == StudyMeshRole.VERB && byId[it.wordId]?.role == StudyMeshRole.VERB }
                ?.wordId.orEmpty()
        }
        val seed = extracted.copy(
            id = "mesh-seed-${request.sentenceIndex}",
            raw = sentence,
            reading = extracted.reading?.trim()?.takeIf(String::isNotEmpty),
            gloss = extracted.gloss.trim(),
            sentenceIndex = request.sentenceIndex,
            slots = slots.copy(verb = verbId),
            chunks = chunks,
        )
        val realizations = sanitizeMeshCells(result.realizations, byId)
        if (verbId.isNotBlank()) {
            val verbChunk = chunks.firstOrNull { it.role == StudyMeshRole.VERB && it.wordId == verbId }
            require(verbChunk != null) { "Study Mesh seed verb must have its own surface chunk" }
            val citation = words.first { it.id == verbId }.surface
            val run = studyMeshVerbRun(seed, studyMeshMarkerTexts(realizations))
            require(run == citation || !citation.contains(run)) {
                "Study Mesh verb surface must be the citation form, not an inflected expansion of the " +
                    "observed word; surface ${meshDiagnostic(citation)}, observed ${meshDiagnostic(run)}"
            }
        }
        // Probe genuine cell composition: an embedded seed renders verbatim by short-circuit, so
        // test it with the flag off to learn whether the cells really rebuild the sentence. A seed
        // that composes is kept as-is (playable, or display-only when the model declared it embedded).
        val probe = StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = listOf(seed.copy(embedded = false)),
            lexicon = words,
            paradigm = StudyMeshParadigm(realizations = realizations),
            inflecting = result.inflects,
        )
        val composed = StudyMeshEngine(probe).surface(seed.slots)
        if (studyMeshSurfaceKey(composed) == studyMeshSurfaceKey(sentence)) {
            return result.copy(seeds = listOf(seed), words = words, realizations = realizations)
        }
        // The slot layer cannot rebuild this sentence verbatim (a run-on, an embedded clause).
        // Split it into contiguous verbatim clause spans and extract each as its own seed; a span
        // that still cannot be decomposed stays display-only. A display-only whole-sentence seed is
        // the floor, so a chunk-verbatim sentence never fails the build. Cells that did not compose
        // are dropped rather than trusted.
        val spans = if (allowSplit) studyMeshClauseSpans(sentence, aiClient.splitStudyMeshClauses(request)) else null
        if (spans == null) {
            return result.copy(seeds = listOf(seed.copy(embedded = true)), words = words, realizations = emptyList())
        }
        val clauseSeeds = mutableListOf<StudyMeshSeed>()
        val clauseWords = mutableListOf<StudyMeshWord>()
        val clauseCells = mutableListOf<StudyMeshRealization>()
        spans.forEachIndexed { n, span ->
            val id = if (n == 0) "mesh-seed-${request.sentenceIndex}" else "mesh-seed-${request.sentenceIndex}-c${n + 1}"
            val sub = try {
                extractStudyMeshUncached(request.copy(sentence = span), allowSplit = false)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                null
            }
            if (sub != null) {
                clauseSeeds += sub.seeds.single().copy(id = id, sentenceIndex = request.sentenceIndex)
                clauseWords += sub.words
                clauseCells += sub.realizations
            } else {
                // A span the slot layer cannot decompose at all: keep it display-only with a distinct
                // subject word, so two failed spans never collide on the engine's first-wins state key.
                val wordId = "$id-label"
                clauseWords += StudyMeshWord(
                    id = wordId,
                    surface = span,
                    gloss = "",
                    role = StudyMeshRole.SUBJECT,
                    source = StudyMeshWordSource.STUDY_TEXT,
                )
                clauseSeeds += StudyMeshSeed(
                    id = id,
                    raw = span,
                    sentenceIndex = request.sentenceIndex,
                    slots = StudyMeshSlots(subject = wordId, verb = ""),
                    chunks = listOf(StudyMeshChunk(text = span, role = StudyMeshRole.SUBJECT, wordId = wordId)),
                    embedded = true,
                )
            }
        }
        return result.copy(
            seeds = clauseSeeds,
            words = clauseWords.distinctBy { it.id },
            realizations = clauseCells.distinct(),
        )
    }

    /** Rejections are logged, so the offending text has to be readable, bounded, and unambiguous. */
    private fun meshDiagnostic(text: String): String = buildString {
        append('"')
        text.take(160).forEach { ch ->
            when {
                ch == '\n' -> append("\\n")
                ch.isISOControl() || ch.category == CharCategory.FORMAT ->
                    append("\\u").append(ch.code.toString(16).padStart(4, '0'))
                else -> append(ch)
            }
        }
        append('"')
        if (text.length > 160) append('…')
    }

    /**
     * Cells are sanitized against the words we actually have. An unknown agreement target
     * becomes a wildcard, and a reading template must carry the same hole as its surface.
     * An unknown lexeme rejects the cell outright: nulling it would promote one verb's whole
     * wordform into a language-wide wildcard and render it for every other verb.
     */
    private fun sanitizeMeshCells(
        cells: List<StudyMeshRealization>,
        byId: Map<String, StudyMeshWord>,
    ): List<StudyMeshRealization> {
        val subjects = byId.values.filter { it.role == StudyMeshRole.SUBJECT }.mapTo(mutableSetOf()) { it.id }
        return cells.mapNotNull { cell ->
            val template = cell.template.trim().takeIf(::studyMeshTemplateValid) ?: return@mapNotNull null
            val wordId = cell.wordId?.trim()?.takeIf(String::isNotEmpty)
            if (wordId != null && wordId !in byId) return@mapNotNull null
            val modal = cell.modal?.trim()?.takeIf(String::isNotEmpty)
            if (modal != null && byId[modal]?.role != StudyMeshRole.MODAL) return@mapNotNull null
            val hole = studyMeshHoleOf(template)
            cell.copy(
                template = template,
                reading = cell.reading?.trim()?.takeIf { studyMeshHoleOf(it) == hole },
                agreesWith = cell.agreesWith?.trim()?.takeIf { it in subjects },
                wordId = wordId,
                modal = modal,
            )
        }.distinct()
    }

    suspend fun expandStudyMeshLexicon(request: StudyMeshExpandRequest): List<StudyMeshWord> {
        if (request.words.isEmpty()) return emptyList()
        val key = StudyMeshCacheKey(
            "expand",
            request.textLanguageTag,
            request.languageTag,
            meshJson.encodeToString(StudyMeshExpandRequest.serializer(), request),
        )
        return meshCache.getOrPut(key) {
            val known = request.words.mapTo(mutableSetOf()) { it.id }
            val surfaces = request.words.mapTo(mutableSetOf()) { it.surface.lowercase() }
            aiClient.expandStudyMeshLexicon(request).mapNotNull { word ->
                val id = word.id.trim().takeIf(String::isNotEmpty) ?: return@mapNotNull null
                val surface = word.surface.trim().takeIf(String::isNotEmpty) ?: return@mapNotNull null
                if (id in known || surface.lowercase() in surfaces) return@mapNotNull null
                known += id
                surfaces += surface.lowercase()
                word.copy(
                    id = id,
                    surface = surface,
                    reading = word.reading?.trim()?.takeIf(String::isNotEmpty),
                    gloss = word.gloss.trim(),
                    source = StudyMeshWordSource.GENERATED,
                )
            }.take(MAX_MESH_EXPANSION_WORDS_PER_BATCH)
        }
    }

    suspend fun generateStudyMeshGrammar(request: StudyMeshGrammarRequest): List<StudyMeshGrammarCard> {
        if (request.words.isEmpty()) return emptyList()
        val key = StudyMeshCacheKey(
            "grammar",
            request.textLanguageTag,
            request.languageTag,
            meshJson.encodeToString(StudyMeshGrammarRequest.serializer(), request),
        )
        return meshCache.getOrPut(key) {
            val requested = request.words.mapTo(mutableSetOf()) { it.id }
            val known = (request.words + request.subjects + request.modals).associateBy { it.id }
            aiClient.generateStudyMeshGrammar(request).mapNotNull { card ->
                val wordId = card.wordId.trim()
                if (wordId !in requested) return@mapNotNull null
                val realizations = sanitizeMeshCells(card.realizations, known).map { it.copy(wordId = null) }.distinct()
                val glossCells = sanitizeMeshCells(card.glossCells, known).map { it.copy(wordId = null) }.distinct()
                if (realizations.isEmpty() && glossCells.isEmpty() && card.note.isBlank()) return@mapNotNull null
                card.copy(
                    wordId = wordId,
                    note = card.note.trim(),
                    realizations = realizations,
                    glossCells = glossCells,
                )
            }.distinctBy { it.wordId }
        }
    }

    /**
     * The paradigm is language-level data. Two cells are the floor: without an affirmative and
     * a negative form the mesh cannot offer polarity at all, which is a retryable failure. A
     * lexicon with no verb has no polarity to offer, so the floor does not apply to it.
     */
    suspend fun generateStudyMeshParadigm(request: StudyMeshParadigmRequest): StudyMeshParadigmResult {
        if (request.seeds.isEmpty()) return StudyMeshParadigmResult()
        val key = StudyMeshCacheKey(
            "paradigm",
            request.textLanguageTag,
            request.languageTag,
            meshJson.encodeToString(StudyMeshParadigmRequest.serializer(), request),
        )
        return meshCache.getOrPut(key) {
            val byId = request.words.associateBy { it.id }
            val result = aiClient.generateStudyMeshParadigm(request)
            val realizations = sanitizeMeshCells(result.paradigm.realizations, byId)
            val hasVerbs = request.words.any { it.role == StudyMeshRole.VERB }
            // A modal-scoped cell cannot serve the plain verb, so the floor is counted without them.
            val plain = realizations.filter { it.modal == null }
            require(!hasVerbs || plain.any { it.neg != true }) {
                "Study Mesh paradigm must declare at least one affirmative realization"
            }
            require(!hasVerbs || plain.any { it.neg == true }) {
                "Study Mesh paradigm must declare at least one negative realization"
            }
            // The seed itself proves the affirmative modal form; only its negative has to be declared.
            request.seeds.mapNotNull { it.slots.modal }.distinct().forEach { modal ->
                require(realizations.any { it.modal == modal && it.neg == true }) {
                    "Study Mesh paradigm must declare a negative realization for modal $modal"
                }
            }
            val paradigm = result.paradigm.copy(
                realizations = realizations,
                glossCells = sanitizeMeshCells(result.paradigm.glossCells, byId),
                punctuation = result.paradigm.punctuation.trim(),
                glossPatterns = result.paradigm.glossPatterns.mapNotNull { pattern ->
                    pattern.copy(template = pattern.template.trim()).takeIf { it.template.isNotEmpty() }
                }.distinct(),
            )
            result.copy(paradigm = paradigm)
        }
    }

    /** Only computed sentences are checked; study-text sentences are never sent or altered. */
    suspend fun validateStudyMeshSentences(request: StudyMeshValidateRequest): List<String> {
        val sentences = request.sentences.map(String::trim).filter(String::isNotEmpty).distinct()
        if (sentences.isEmpty()) return emptyList()
        val trimmed = request.copy(sentences = sentences)
        val key = StudyMeshCacheKey(
            "validate",
            trimmed.textLanguageTag,
            trimmed.languageTag,
            meshJson.encodeToString(StudyMeshValidateRequest.serializer(), trimmed),
        )
        return meshCache.getOrPut(key) {
            val allowed = sentences.toSet()
            aiClient.validateStudyMeshSentences(trimmed)
                .map(String::trim)
                .filter { it in allowed }
                .distinct()
        }
    }

    suspend fun generateStudyWordEmojis(rawRequest: StudyWordEmojisRequest): List<StudyWordEmojis> {
        val request = rawRequest.normalizedOrNull() ?: return emptyList()
        val requestedWords = request.words.associateBy { it.word.lowercase() }
        val generated = aiClient.generateStudyWordEmojis(request)
        val normalized = generated.mapNotNull { item ->
            val requested = requestedWords[item.word.trim().lowercase()] ?: return@mapNotNull null
            val emojis = item.emojis.map(String::trim).filter(String::isNotEmpty).distinct().take(3)
            if (emojis.size !in 2..3) return@mapNotNull null
            StudyWordEmojis(word = requested.word, emojis = emojis)
        }.distinctBy { it.word.lowercase() }
        require(normalized.isNotEmpty()) {
            "Study word emoji generation must contain at least one valid word mapping"
        }
        return normalized
    }

    suspend fun prepareText(rawRequest: StudyBuildRequest): String {
        val request = requireNotNull(rawRequest.normalizedOrNull()) { "Study text must not be blank" }
        return when (request.mode) {
            StudyBuildMode.EXACT -> request.text
            StudyBuildMode.INTENT -> intendedStudyText(
                StudySessionRequest(text = request.text, languageTag = request.languageTag),
            ).text

            StudyBuildMode.TRANSLATE -> translateStudyText(
                StudyTranslateRequest(
                    text = request.text,
                    targetLanguageTag = requireNotNull(request.targetLanguageTag),
                    sourceLanguageTag = request.sourceLanguageTag,
                ),
            ).text
        }
    }

    /** Fast skeleton: language + sentences + tokens (no full dissections). */
    suspend fun skeleton(rawRequest: StudySessionRequest): StudySessionResponse =
        withContext(NonCancellable) {
            val request = requireNotNull(rawRequest.normalizedOrNull()) { "Study text must not be blank" }
            val generationRequest = StudyGenerationRequest(
                text = request.text,
                languageTag = request.languageTag,
            )
            val extracted = aiClient.extractStudyText(generationRequest).trim().ifEmpty { request.text }
            val generated = aiClient.generateSkeleton(
                generationRequest.copy(text = extracted),
            )
            generated.normalizedSkeleton(sourceText = extracted)
        }

    /** Full dissection without starting per-token image jobs. */
    suspend fun dissectOnly(rawRequest: StudyDissectSentenceRequest): StudyDissectSentenceResponse {
        val request = requireNotNull(rawRequest.normalizedOrNull()) {
            "Study dissect request requires non-blank text, sentence, and tokens"
        }
        val generated = aiClient.dissectSentence(
            StudyDissectGenerationRequest(
                text = request.text,
                sentenceText = request.sentenceText,
                tokens = request.tokens,
                textLanguageTag = request.textLanguageTag,
                languageTag = request.languageTag,
            ),
        )
        val sentence = generated.normalizedDissected(expectedTokens = request.tokens)
        val translation = sentence.translation.ifBlank {
            aiClient.translateStudyText(
                StudyTranslateRequest(
                    text = sentence.text,
                    targetLanguageTag = request.languageTag,
                    sourceLanguageTag = request.textLanguageTag,
                ),
            ).trim()
        }
        return StudyDissectSentenceResponse(
            sentenceText = sentence.text,
            tokens = sentence.tokens,
            translation = translation,
        )
    }

    suspend fun chunkSentence(
        sentenceText: String,
        tokens: List<StudyToken>,
        textLanguageTag: String,
        languageTag: String,
    ): Pair<List<StudyChunk>, List<String>> {
        val tokenTexts = tokens.map { it.text }
        val generated = runCatching {
            aiClient.chunkSentence(
                StudyChunkGenerationRequest(
                    sentenceText = sentenceText,
                    tokens = tokenTexts,
                    textLanguageTag = textLanguageTag,
                    languageTag = languageTag,
                ),
            )
        }.getOrElse { error ->
            log.warn("Study chunk generation failed; using word-aligned fallback: {}", error.message)
            emptyList()
        }
        val chunks = alignStudyChunks(sentenceText, tokenTexts, generated).map { chunk ->
            val fallbackGloss = chunk.wordIndices.mapNotNull { index ->
                tokens.getOrNull(index)?.let { token ->
                    token.contextualMeaning.ifBlank { token.literalMeaning }.takeIf(String::isNotBlank)
                }
            }.joinToString(" ")
            chunk.copy(
                gloss = chunk.gloss.trim().ifBlank { fallbackGloss },
                grammarNote = chunk.grammarNote.trim().takeUnless(::isPlaceholderGrammarNote).orEmpty(),
            )
        }
        return chunks to studyBreakdownSuffixes(sentenceText, tokenTexts, chunks)
    }

    suspend fun wordRecallScenarios(
        sentenceText: String,
        tokens: List<StudyToken>,
        textLanguageTag: String,
        languageTag: String,
    ): Map<Int, List<StudyWordRecallLine>> {
        val words = tokens.mapIndexedNotNull { tokenIndex, token ->
            if (!token.isDissectable || token.needConversation.isNotEmpty()) return@mapIndexedNotNull null
            StudyNeedScenarioToken(
                tokenIndex = tokenIndex,
                text = token.text,
                literalMeaning = token.literalMeaning,
                contextualMeaning = token.contextualMeaning,
                register = token.register,
            )
        }
        if (words.isEmpty()) return emptyMap()
        val generated = aiClient.generateWordRecallScenarios(
            StudyNeedScenarioGenerationRequest(
                sentenceText = sentenceText.trim(),
                tokens = words,
                textLanguageTag = Language.normalizeContentTag(textLanguageTag),
                languageTag = Language.normalizeLearnerLanguageTag(languageTag),
            ),
        )
        val expectedIndices = words.mapTo(mutableSetOf()) { it.tokenIndex }
        require(generated.keys.containsAll(expectedIndices) && expectedIndices.all { !generated[it].isNullOrEmpty() }) {
            "Word Recall conversation generation must return lines for every requested token"
        }
        return expectedIndices.associateWith { index ->
            generated.getValue(index).map { line ->
                require(line.speaker.isNotBlank() && line.text.isNotBlank() && line.translation.isNotBlank()) {
                    "Word Recall conversation lines must include speaker, text, and translation"
                }
                line.copy(
                    speaker = line.speaker.trim(),
                    text = line.text.trim(),
                    translation = line.translation.trim(),
                )
            }
        }
    }

    /** Full dissection for one skeleton sentence; tokens must match the skeleton order/text. */
    suspend fun dissectSentence(rawRequest: StudyDissectSentenceRequest): StudyDissectSentenceResponse {
        val dissected = dissectOnly(rawRequest)
        return dissected.copy(tokens = dissected.tokens.map { token ->
            attachWordImageJob(token, textLanguageTag = rawRequest.textLanguageTag)
        })
    }

    suspend fun dissectExampleSentences(
        word: String,
        contextualMeaning: String,
        exampleSentences: List<StudyExampleSentence>,
        textLanguageTag: String,
        languageTag: String,
    ): List<StudyExampleSentence> {
        if (exampleSentences.isEmpty()) return emptyList()
        val generated = aiClient.dissectExampleSentences(
            StudyExampleDissectGenerationRequest(
                word = word.trim(),
                contextualMeaning = contextualMeaning.trim(),
                exampleSentences = exampleSentences,
                textLanguageTag = textLanguageTag,
                languageTag = languageTag,
            ),
        )
        require(generated.size == exampleSentences.size) {
            "Dissected example sentences must match the requested example count"
        }
        return exampleSentences.mapIndexed { index, example ->
            val dissected = generated[index]
            require(dissected.text.trim() == example.text.trim()) {
                "Dissected example sentence text must match the requested example"
            }
            require(dissected.tokens.isNotEmpty() && dissected.tokens.all {
                it.text.isNotBlank() && it.translation.isNotBlank() && it.contextualMeaning.isNotBlank()
            }) {
                "Dissected example sentence must include contextual meanings for every token"
            }
            example.copy(tokens = dissected.tokens.map { token ->
                StudyExampleToken(
                    text = token.text.trim(),
                    translation = token.translation.trim(),
                    contextualMeaning = token.contextualMeaning.trim(),
                )
            })
        }
    }

    /**
     * Judges whether [rawRequest] uses the target word naturally, then starts an
     * async image job. Poll [playgroundImage] with the returned image id.
     */
    suspend fun playground(rawRequest: StudyWordPlaygroundRequest): StudyWordPlaygroundResponse {
        val request = requireNotNull(rawRequest.normalizedOrNull()) {
            "Study playground requires a non-blank word and sentence"
        }
        val judgment = aiClient.evaluateWordUsage(
            StudyWordPlaygroundGenerationRequest(
                word = request.word,
                sentence = request.sentence,
                textLanguageTag = request.textLanguageTag,
                languageTag = request.languageTag,
                literalMeaning = request.literalMeaning,
                contextualMeaning = request.contextualMeaning,
            ),
        )
        val summary = judgment.summary.trim().ifBlank {
            if (judgment.natural) {
                "Natural usage."
            } else {
                "This usage does not sound natural yet."
            }
        }
        val imageId = idGenerator().trim().ifBlank { UUID.randomUUID().toString() }
        enqueuePlaygroundImage(
            imageId = imageId,
            word = request.word,
            sentence = request.sentence,
            natural = judgment.natural,
            contextualMeaning = request.contextualMeaning.ifBlank { request.literalMeaning },
        )
        return StudyWordPlaygroundResponse(
            natural = judgment.natural,
            summary = summary,
            imageId = imageId,
        )
    }

    /**
     * Designs a main (and optional secondary) character for the full study text,
     * starts async reference-portrait jobs, and returns the cast for session persistence.
     */
    suspend fun storyCharacters(rawRequest: StudyStoryCharactersRequest): StudyStoryCharactersResponse {
        val request = requireNotNull(rawRequest.normalizedOrNull()) {
            "Study story characters require non-blank text"
        }
        val cast = designCast(request.text, request.textLanguageTag)
        val withJobs = cast.map { character ->
            val imageId = idGenerator().trim().ifBlank { UUID.randomUUID().toString() }
            enqueueStudyImage(
                imageId = imageId,
                prompt = characterPortraitPrompt(
                    StudyCharacterDesign(character.id, character.name, character.role, character.description),
                ),
                referenceImageUrls = emptyList(),
                logLabel = "character portrait (${character.name})",
            )
            character.copy(imageId = imageId, imageUrl = null)
        }
        return StudyStoryCharactersResponse(characters = withJobs)
    }

    suspend fun designCast(text: String, textLanguageTag: String): List<StudyStoryCharacter> {
        val request = requireNotNull(
            StudyStoryCharactersRequest(text = text, textLanguageTag = textLanguageTag).normalizedOrNull(),
        ) { "Study story characters require non-blank text" }
        val designed = runCatching {
            aiClient.designStoryCharacters(
                StudyCharactersGenerationRequest(
                    text = request.text,
                    textLanguageTag = request.textLanguageTag,
                ),
            )
        }.getOrElse { error ->
            log.warn("Study character design failed: {}", error.message)
            emptyList()
        }
        return normalizeCharacterDesigns(designed).ifEmpty { defaultStoryCharacters(request.text) }
            .map { character ->
                StudyStoryCharacter(
                    id = character.id,
                    name = character.name,
                    role = character.role,
                    description = character.description,
                )
            }
    }

    suspend fun renderPortrait(character: StudyStoryCharacter): String = renderStudyImage(
        prompt = characterPortraitPrompt(
            StudyCharacterDesign(character.id, character.name, character.role, character.description),
        ),
        referenceImageUrls = emptyList(),
        label = "character portrait (${character.name})",
    )

    /**
     * Starts an async expressive visual for one study sentence.
     * Poll [playgroundImage] (shared job store) with the returned image id.
     * Pass character portrait URLs on [StudySentenceImageRequest.characters] for story continuity.
     */
    suspend fun sentenceImage(rawRequest: StudySentenceImageRequest): StudySentenceImageResponse {
        val request = requireNotNull(rawRequest.normalizedOrNull()) {
            "Study sentence image requires non-blank sentence text"
        }
        val imageId = idGenerator().trim().ifBlank { UUID.randomUUID().toString() }
        val referenceUrls = request.characters.mapNotNull { it.imageUrl?.trim()?.takeIf(String::isNotEmpty) }
        enqueueStudyImage(
            imageId = imageId,
            prompt = { sentenceImagePrompt(request) },
            referenceImageUrls = referenceUrls,
            logLabel = "sentence visual",
        )
        return StudySentenceImageResponse(imageId = imageId)
    }

    suspend fun renderSentenceImage(rawRequest: StudySentenceImageRequest): String {
        val request = requireNotNull(rawRequest.normalizedOrNull()) {
            "Study sentence image requires non-blank sentence text"
        }
        val references = request.characters.mapNotNull { it.imageUrl?.trim()?.takeIf(String::isNotEmpty) }
        return renderStudyImage(sentenceImagePrompt(request), references, "sentence visual")
    }

    private suspend fun sentenceImagePrompt(request: StudySentenceImageRequest): String {
        val scene = resolveIntendedScene(
            StudySceneGenerationRequest(
                sentence = request.sentenceText,
                fullText = request.fullText,
                sentenceIndex = request.sentenceIndex,
                sentenceCount = request.sentenceCount,
                characters = request.characters,
            ),
        )
        return sentenceVisualPrompt(
            intendedScene = scene,
            sentenceIndex = request.sentenceIndex,
            sentenceCount = request.sentenceCount,
            characters = request.characters,
        )
    }

    /**
     * Starts an async expressive visual for one dissected word/phrase.
     * Poll [playgroundImage] with the returned image id, then persist on the token.
     */
    suspend fun wordImage(rawRequest: StudyWordImageRequest): StudyWordImageResponse {
        val request = requireNotNull(rawRequest.normalizedOrNull()) {
            "Study word image requires non-blank word text"
        }
        val imageId = idGenerator().trim().ifBlank { UUID.randomUUID().toString() }
        enqueueStudyImage(
            imageId = imageId,
            prompt = wordImagePrompt(
                word = request.word,
                contextualMeaning = request.contextualMeaning,
                exampleSentences = request.exampleSentences,
                textLanguageTag = request.textLanguageTag,
                characters = request.characters,
            ),
            referenceImageUrls = emptyList(),
            logLabel = "word visual",
        )
        return StudyWordImageResponse(imageId = imageId)
    }

    suspend fun renderWordImage(
        token: StudyToken,
        textLanguageTag: String = "",
        characters: List<StudyStoryCharacter> = emptyList(),
    ): String {
        val request = requireNotNull(
            StudyWordImageRequest(
                word = token.text,
                contextualMeaning = token.contextualMeaning,
                exampleSentences = token.exampleSentences,
                textLanguageTag = textLanguageTag,
                characters = characters,
            ).normalizedOrNull(),
        ) { "Study word image requires non-blank word text" }
        val prompt = wordImagePrompt(
            request.word,
            request.contextualMeaning,
            request.exampleSentences,
            request.textLanguageTag,
            request.characters,
        ).invoke()
        return renderStudyImage(
            prompt = prompt,
            referenceImageUrls = emptyList(),
            label = "word visual",
        )
    }

    /**
     * Generates four related role-play scenario starters and starts async cover images.
     * Poll [playgroundImage] for each scenario's [StudyPlayScenario.imageId].
     */
    suspend fun playScenarios(rawRequest: StudyPlayScenariosRequest): StudyPlayScenariosResponse {
        val request = requireNotNull(rawRequest.normalizedOrNull()) {
            "Study play scenarios require non-blank text"
        }
        val scenarios = designPlayScenarios(request).map { scenario ->
            val imageId = scenario.id
            val referenceUrls = request.characters.mapNotNull {
                it.imageUrl?.trim()?.takeIf(String::isNotEmpty)
            }
            enqueueStudyImage(
                imageId = imageId,
                prompt = { playCoverPrompt(request, scenario) },
                referenceImageUrls = referenceUrls,
                logLabel = "play scenario cover",
            )
            scenario.copy(imageId = imageId)
        }
        return StudyPlayScenariosResponse(scenarios = scenarios)
    }

    suspend fun designPlayScenarios(rawRequest: StudyPlayScenariosRequest): List<StudyPlayScenario> {
        val request = requireNotNull(rawRequest.normalizedOrNull()) {
            "Study play scenarios require non-blank text"
        }
        val designed = runCatching {
            aiClient.generatePlayScenarios(
                StudyPlayScenariosGenerationRequest(
                    text = request.text,
                    textLanguageTag = request.textLanguageTag,
                    languageTag = request.languageTag,
                    characters = request.characters,
                ),
            )
        }.getOrElse { error ->
            log.warn("Study play scenario generation failed: {}", error.message)
            emptyList()
        }
        val cleaned = normalizePlayScenarioDesigns(designed).map { design ->
            design.copy(
                openingLine = design.openingLine?.takeUnless {
                    request.textLanguageTag != "en" && looksPrimarilyEnglish(it)
                },
            )
        }
        val defaults = defaultPlayScenarios(request.textLanguageTag)
        val designs = (cleaned + defaults)
            .distinctBy { it.description.trim().lowercase() }
            .take(playScenarioCount)
            .let { merged -> if (merged.size < playScenarioCount) defaults.take(playScenarioCount) else merged }
        return designs.map { design ->
            val id = idGenerator().trim().ifBlank { UUID.randomUUID().toString() }
            StudyPlayScenario(
                id = id,
                description = design.description,
                openingLine = design.openingLine,
            )
        }
            .also { require(it.size == playScenarioCount) { "Play tab requires exactly four scenarios" } }
    }

    suspend fun renderPlayCover(
        rawRequest: StudyPlayScenariosRequest,
        scenario: StudyPlayScenario,
    ): String {
        val request = requireNotNull(rawRequest.normalizedOrNull()) {
            "Study play scenarios require non-blank text"
        }
        val references = request.characters.mapNotNull { it.imageUrl?.trim()?.takeIf(String::isNotEmpty) }
        return renderStudyImage(playCoverPrompt(request, scenario), references, "play scenario cover")
    }

    suspend fun talkWorld(request: StudyTalkGenerationRequest): StudyTalkWorld {
        val characters = request.characters.ifEmpty {
            defaultStoryCharacters(request.text).map { design ->
                StudyStoryCharacter(
                    id = design.id,
                    name = design.name,
                    role = design.role,
                    description = design.description,
                )
            }
        }
        require(characters.isNotEmpty()) { "Study Talk requires at least one character" }
        val emotions = listOf("neutral", "happy", "curious", "concerned")
        val expressions = characters.flatMap { character ->
            emotions.map { emotion ->
                StudyTalkExpression(
                    id = "${character.id}-$emotion",
                    characterId = character.id,
                    emotion = emotion,
                )
            }
        }
        val knownCharacters = characters.map { it.id }.toSet()
        val vocabulary = request.sentences.flatMap { sentence ->
            sentence.tokens.filter { it.status != StudyTokenStatus.PLAIN }.map { it.text.trim() }
        }.filter { it.isNotEmpty() && !looksLikePunctuationOnly(it) }
        val vocabularyWords = vocabulary.flatMap(::studyTalkWords).toSet()
        var lastFailure: IllegalArgumentException? = null
        repeat(STUDY_TALK_GENERATION_ATTEMPTS) { attempt ->
            try {
                val generated = aiClient.generateTalkWorld(request)
                require(generated.scenes.size == STUDY_TALK_SCENE_COUNT) {
                    "Study Talk requires exactly $STUDY_TALK_SCENE_COUNT scenes"
                }
                val usedTitles = mutableSetOf<String>()
                val usedDescriptions = mutableSetOf<String>()
                val scenes = generated.scenes.mapIndexed { sceneIndex, scene ->
                    require(scene.turns.size in STUDY_TALK_MIN_TURNS_PER_SCENE..STUDY_TALK_MAX_TURNS_PER_SCENE) {
                        "Study Talk scene ${sceneIndex + 1} must contain $STUDY_TALK_MIN_TURNS_PER_SCENE..$STUDY_TALK_MAX_TURNS_PER_SCENE turns"
                    }
                    val defaultTitle = "Scene ${sceneIndex + 1}"
                    val title = uniqueTalkText(sanitizeTalkScenery(scene.title, defaultTitle), defaultTitle, usedTitles)
                    val scenery = sanitizeTalkScenery(scene.description)
                    val description = uniqueTalkText(
                        scenery,
                        "An unoccupied location with quiet light and architectural detail.",
                        usedDescriptions,
                    )
                    val turns = scene.turns.mapIndexed { turnIndex, turn ->
                        require(turn.characterLine.isNotBlank() && turn.intention.isNotBlank() && turn.reply.isNotBlank()) {
                            "Study Talk turn ${sceneIndex + 1}.${turnIndex + 1} contains a blank line"
                        }
                        val speakerId = turn.speakerCharacterId.takeIf { it in knownCharacters }
                            ?: characters.first().id
                        val emotion = turn.expressionId.substringAfterLast('-').lowercase()
                            .takeIf { it in emotions } ?: "neutral"
                        val reply = if (vocabularyWords.isEmpty() || studyTalkWords(turn.reply).any { it in vocabularyWords }) {
                            turn.reply.trim()
                        } else {
                            val word = vocabulary.first()
                            val base = turn.reply.trim().trimEnd('.', '!', '?', ',', ';', ':')
                            "$base $word."
                        }
                        require(vocabularyWords.isEmpty() || studyTalkWords(reply).any { it in vocabularyWords }) {
                            "Study Talk turn ${sceneIndex + 1}.${turnIndex + 1} reply must use a word from the study pool"
                        }
                        turn.copy(
                            id = "scene-${sceneIndex + 1}-turn-${turnIndex + 1}",
                            speakerCharacterId = speakerId,
                            expressionId = "$speakerId-$emotion",
                            reply = reply,
                        )
                    }
                    scene.copy(
                        id = "scene-${sceneIndex + 1}",
                        title = title,
                        description = description,
                        turns = turns,
                    )
                }
                require(scenes.map { studyTalkWords(it.title).joinToString(" ").ifBlank { it.title.trim().lowercase() } }
                    .distinct().size == scenes.size) {
                    "Study Talk requires distinct scene titles"
                }
                require(scenes.map { studyTalkWords(it.description).joinToString(" ").ifBlank { it.description.trim().lowercase() } }
                    .distinct().size == scenes.size) {
                    "Study Talk requires distinct scene descriptions"
                }
                require(scenes.map(::studyTalkConversationFingerprint).distinct().size == scenes.size) {
                    "Study Talk requires different conversations in every scene"
                }
                return generated.copy(
                    setting = generated.setting.trim().ifBlank { "A connected neighborhood story" },
                    scenes = scenes,
                    expressions = expressions,
                )
            } catch (failure: IllegalArgumentException) {
                lastFailure = failure
                if (attempt < STUDY_TALK_GENERATION_ATTEMPTS - 1) {
                    log.warn(
                        "Study Talk world validation failed on generation attempt {}/{}: {}",
                        attempt + 1,
                        STUDY_TALK_GENERATION_ATTEMPTS,
                        failure.message,
                    )
                }
            }
        }
        throw requireNotNull(lastFailure)
    }

    suspend fun renderTalkSceneBackground(
        world: StudyTalkWorld,
        scene: StudyTalkScene,
    ): String =
        renderStudyImage(
            prompt = talkSceneBackgroundPrompt(world, scene),
            referenceImageUrls = emptyList(),
            label = "Talk scene background (${scene.title})",
        )

    suspend fun planScenesWorld(
        text: String,
        textLanguageTag: String,
        sentences: List<StudySentence>,
    ): StudyScenesWorld {
        require(sentences.isNotEmpty()) { "Study Scenes requires at least one sentence." }
        val sourceSentences = sentences.map { it.text.trim() }
        val generated = aiClient.generateStudyScenes(
            StudyScenesPlanRequest(text.trim(), textLanguageTag, sourceSentences),
        )
        val designs = generated.ifEmpty {
            listOf(
                StudySceneDesign(
                    id = "scene-1",
                    title = "A moment together",
                    description = "A warm everyday place where the study conversation takes place.",
                    sentenceIndexes = sourceSentences.indices.toList(),
                ),
            )
        }
        require(designs.size in STUDY_SCENES_MIN_COUNT..STUDY_SCENES_MAX_COUNT) {
            "Study Scenes requires between $STUDY_SCENES_MIN_COUNT and $STUDY_SCENES_MAX_COUNT scenes."
        }
        val usedTitles = mutableSetOf<String>()
        val scenes = designs.mapIndexed { index, design ->
            val title = design.title.trim().ifBlank { "Scene ${index + 1}" }
            require(usedTitles.add(title.lowercase())) { "Study Scenes requires distinct scene titles." }
            val sentenceIndexes = design.sentenceIndexes.distinct().filter { it in sourceSentences.indices }
            require(sentenceIndexes.isNotEmpty()) { "Study Scene ${index + 1} must reference a study sentence." }
            StudyScene(
                id = "scene-${index + 1}",
                title = title,
                description = design.description.trim().ifBlank { title },
                sentenceIndexes = sentenceIndexes,
            )
        }
        val assigned = scenes.flatMap { it.sentenceIndexes }.toSet()
        val missing = sourceSentences.indices.filterNot { it in assigned }
        val normalizedScenes = if (missing.isEmpty()) scenes else {
            scenes.mapIndexed { index, scene ->
                if (index == 0) scene.copy(sentenceIndexes = (scene.sentenceIndexes + missing).distinct()) else scene
            }
        }
        return StudyScenesWorld(normalizedScenes)
    }

    suspend fun renderStudySceneBackground(scene: StudyScene): String =
        renderStudyImage(
            prompt = PromptFactory.forStudySceneBackground(scene.description),
            referenceImageUrls = emptyList(),
            label = "Study scene background (${scene.title})",
            size = STUDY_SCENE_IMAGE_SIZE,
        )

    suspend fun sceneBubbleLayout(
        scene: StudyScene,
        sentences: List<StudySentence>,
        imageUrl: String,
    ): List<StudySceneBubble> {
        val indexedSentences = scene.sentenceIndexes.mapNotNull { index ->
            sentences.getOrNull(index)?.text?.trim()?.takeIf(String::isNotEmpty)?.let { index to it }
        }.toMap()
        require(indexedSentences.isNotEmpty()) { "Study Scene ${scene.id} has no valid sentence references." }
        val generated = aiClient.generateStudySceneBubbleLayout(scene, indexedSentences, imageUrl)
        val bySentence = generated.associateBy { it.sentenceIndex }
        require(indexedSentences.keys.all { it in bySentence }) {
            "Study Scene ${scene.id} layout must position every associated sentence."
        }
        return indexedSentences.keys.mapIndexed { index, sentenceIndex ->
            val bubble = bySentence.getValue(sentenceIndex)
            require(bubble.x.isFinite() && bubble.y.isFinite() && bubble.width.isFinite() && bubble.height.isFinite()) {
                "Study Scene ${scene.id} layout contains non-finite coordinates."
            }
            val width = bubble.width.coerceIn(0.16f, 0.72f)
            val height = bubble.height.coerceIn(0.1f, 0.4f)
            bubble.copy(
                id = "${scene.id}-bubble-${index + 1}",
                x = bubble.x.coerceIn(0f, 1f - width),
                y = bubble.y.coerceIn(0f, 1f - height),
                width = width,
                height = height,
            )
        }
    }

    suspend fun renderTalkExpression(
        expression: StudyTalkExpression,
        character: StudyStoryCharacter,
    ): String {
        val prompt = talkExpressionPrompt(character, expression.emotion)
        return requireNotNull(imageGenerator) { "Study images are not configured" }.generateMaskedPortrait(
            prompt = prompt,
            referenceImageUrls = listOfNotNull(character.imageUrl?.takeIf { it.isNotBlank() }),
            maskPrompt = STUDY_PERSON_MASK_PROMPT,
            size = talkCharacterImageSize,
        )
    }

    private fun talkSceneBackgroundPrompt(world: StudyTalkWorld, scene: StudyTalkScene): String =
        PromptFactory.forTalkSceneBackground(world.setting, scene.title, scene.description)

    private fun talkExpressionPrompt(character: StudyStoryCharacter, emotion: String): String = buildString {
        appendLine("Create a full-body character sprite of ${character.name} with a 2 pixel hard black outline.")
        appendLine("Preserve this character's identity and appearance: ${character.description}")
        appendLine("Expression and pose: ${talkEmotionDescription(emotion)}.")
        appendLine("Show one person only, centered, head to toe, facing the viewer.")
        appendLine("Plain white background; no props, no text, no frame, no shadow.")
    }

    suspend fun comprehendWorld(rawRequest: StudyComprehendGenerateRequest): StudyComprehendWorld {
        val request = requireNotNull(rawRequest.normalizedOrNull()) {
            "Study Comprehend requires non-blank text and at least one study sentence"
        }
        val characters = request.characters.ifEmpty {
            defaultStoryCharacters(request.text).map { design ->
                StudyStoryCharacter(
                    id = design.id,
                    name = design.name,
                    role = design.role,
                    description = design.description,
                )
            }
        }
        val normalizedRequest = request.copy(characters = characters)
        val verbatimSentences = request.sentences.map { studyTalkWords(it.text).joinToString(" ") }
            .filter(String::isNotEmpty)
            .toSet()

        val generated = aiClient.generateComprehendWorld(normalizedRequest)
        require(generated.scenes.size == STUDY_COMPREHEND_SCENE_COUNT) {
            "Study Comprehend requires exactly $STUDY_COMPREHEND_SCENE_COUNT scenes"
        }

        val defaultTimes = listOf(
            StudyComprehendTimeOfDay.MORNING,
            StudyComprehendTimeOfDay.DAYTIME,
            StudyComprehendTimeOfDay.EVENING,
            StudyComprehendTimeOfDay.NIGHT,
        )
        val defaultWeathers = listOf(
            StudyComprehendWeather.SUNNY,
            StudyComprehendWeather.BREEZY,
            StudyComprehendWeather.RAINY,
            StudyComprehendWeather.DUSTY,
            StudyComprehendWeather.COLD,
        )
        val usedTitles = mutableSetOf<String>()
        val usedTimes = mutableSetOf<StudyComprehendTimeOfDay>()
        val usedWeathers = mutableSetOf<StudyComprehendWeather>()

        val normalizedScenes = generated.scenes.mapIndexed { index, scene ->
            require(scene.tiles.size == STUDY_COMPREHEND_TILE_COUNT) {
                "Study Comprehend scene ${index + 1} must have $STUDY_COMPREHEND_TILE_COUNT tiles"
            }
            require(scene.possibleActionCount() >= STUDY_COMPREHEND_MIN_ACTIONS) {
                "Study Comprehend scene ${index + 1} must contain at least $STUDY_COMPREHEND_MIN_ACTIONS possible actions"
            }
            val occupiedCoords = HashSet<Int>()
            scene.objects.forEach { obj ->
                require(obj.x in 0 until STUDY_COMPREHEND_GRID_SIZE && obj.z in 0 until STUDY_COMPREHEND_GRID_SIZE) {
                    "Study Comprehend object ${obj.id} has out-of-bounds tile (${obj.x}, ${obj.z})"
                }
                require(occupiedCoords.add(obj.z * STUDY_COMPREHEND_GRID_SIZE + obj.x)) {
                    "Study Comprehend scene ${index + 1} has multiple objects on tile (${obj.x}, ${obj.z})"
                }
                require(obj.targetName.isNotBlank()) {
                    "Study Comprehend object ${obj.id} is missing targetName"
                }
                if (obj.isCharacter) {
                    val spokenNormalized = studyTalkWords(obj.spokenText.orEmpty()).joinToString(" ")
                    require(spokenNormalized.isNotEmpty() && spokenNormalized !in verbatimSentences) {
                        "Study Comprehend character ${obj.id} spokenText must not copy a study sentence verbatim"
                    }
                }
            }
            val title = uniqueTalkText(scene.title, "Scene ${index + 1}", usedTitles)
            val timeOfDay = if (usedTimes.add(scene.timeOfDay)) {
                scene.timeOfDay
            } else {
                defaultTimes.first { usedTimes.add(it) }
            }
            val weather = if (usedWeathers.add(scene.weather)) {
                scene.weather
            } else {
                defaultWeathers.first { usedWeathers.add(it) }
            }
            scene.copy(
                id = "scene-${index + 1}",
                title = title,
                timeOfDay = timeOfDay,
                weather = weather,
            )
        }

        return generated.copy(
            setting = generated.setting.trim().ifBlank { "An interactive comprehension story world" },
            scenes = normalizedScenes,
        )
    }

    suspend fun renderComprehendPlayerSprite(
        world: StudyComprehendWorld,
        textLanguageTag: String,
    ): String {
        val prompt = buildString {
            appendLine("Create a full-body explorer character sprite with a 2 pixel hard dark outline.")
            val appearance = world.playerVisualPrompt.trim().ifBlank {
                "Friendly young traveler dressed naturally for ${world.setting}, culturally authentic to language tag $textLanguageTag"
            }
            appendLine("Appearance: $appearance.")
            appendLine("Show one person only, centered, head to toe, standing naturally facing the viewer.")
            appendLine("Plain solid white background (#FFFFFF); no props, no ground plane, no shadow, no text, no frame.")
            appendLine(PromptFactory.ART_STYLE)
            append(PromptFactory.NO_TEXT)
        }
        return requireNotNull(imageGenerator) { "Study images are not configured" }.generateMaskedPortrait(
            prompt = prompt,
            referenceImageUrls = emptyList(),
            maskPrompt = STUDY_PERSON_MASK_PROMPT,
            size = talkCharacterImageSize,
        )
    }

    suspend fun renderComprehendSprite(
        sprite: StudyComprehendSpriteSpec,
        characters: List<StudyStoryCharacter>,
    ): String {
        val generator = requireNotNull(imageGenerator) { "Study images are not configured" }
        return if (sprite.isCharacter) {
            val matchedCharacter = sprite.characterId?.let { charId ->
                characters.firstOrNull { it.id == charId }
            }
            val prompt = buildString {
                val namePart = matchedCharacter?.name?.takeIf(String::isNotBlank) ?: sprite.id
                appendLine("Create a full-body character sprite of $namePart with a 2 pixel hard black outline.")
                val appearance = matchedCharacter?.description?.takeIf(String::isNotBlank) ?: sprite.visualPrompt
                appendLine("Preserve this character's identity and appearance: $appearance.")
                appendLine("Expression and pose: welcoming, expressive standing pose facing the viewer.")
                appendLine("Show one person only, centered, head to toe, facing the viewer.")
                appendLine("Plain solid white background (#FFFFFF); no props, no ground plane, no text, no frame, no shadow.")
                appendLine(PromptFactory.ART_STYLE)
                append(PromptFactory.NO_TEXT)
            }
            generator.generateMaskedPortrait(
                prompt = prompt,
                referenceImageUrls = listOfNotNull(matchedCharacter?.imageUrl?.takeIf(String::isNotBlank)),
                maskPrompt = STUDY_PERSON_MASK_PROMPT,
                size = talkCharacterImageSize,
            )
        } else {
            val prompt = buildString {
                appendLine("Create a single isolated 3D map billboard sprite of: ${sprite.visualPrompt.trim()}.")
                appendLine("Clean 2 pixel hard dark outline around the object silhouette.")
                appendLine("Show exactly one complete object centered inside the frame, front three-quarter view.")
                appendLine("Plain solid white background (#FFFFFF); no ground plane, no floor, no people, no cast shadow, no text, no frame.")
                appendLine(PromptFactory.ART_STYLE)
                append(PromptFactory.NO_TEXT)
            }
            generator.generateMaskedPortrait(
                prompt = prompt,
                referenceImageUrls = emptyList(),
                maskPrompt = STUDY_OBJECT_MASK_PROMPT,
                size = talkCharacterImageSize,
            )
        }
    }

    fun comprehendJob(jobId: String): StudyComprehendJobResponse? = comprehendJobs[jobId]

    fun isComprehendWorldComplete(world: StudyComprehendWorld): Boolean =
        world.assetsComplete && world.hasAllAssets(
            requireAudio = talkAudioGenerator != null,
            requireMusic = musicGenerator != null,
        )

    fun startComprehendJob(
        rawRequest: StudyComprehendGenerateRequest,
        onWorldReady: (suspend (StudyComprehendWorld) -> Unit)? = null,
    ): StudyComprehendJobResponse = startComprehendJob(
        rawRequest = rawRequest,
        seedWorld = null,
        onWorldCheckpoint = onWorldReady?.let { readyCallback ->
            { world, _ ->
                if (world.assetsComplete) {
                    readyCallback(world)
                }
            }
        },
    )

    fun startComprehendJob(
        rawRequest: StudyComprehendGenerateRequest,
        seedWorld: StudyComprehendWorld?,
        onWorldCheckpoint: (suspend (world: StudyComprehendWorld, immediate: Boolean) -> Unit)? = null,
    ): StudyComprehendJobResponse {
        val request = requireNotNull(rawRequest.normalizedOrNull()) {
            "Study Comprehend requires non-blank text and at least one study sentence"
        }
        val dedupeKey = request.sessionId
            ?: "${request.languageTag}|${request.textLanguageTag}|${request.text.hashCode()}"
        activeComprehendJobByKey[dedupeKey]?.let { existingJobId ->
            val existing = comprehendJobs[existingJobId]
            if (existing != null && existing.status != StudyComprehendBuildStatus.FAILED) {
                return existing
            }
        }

        val mergedSeed = mergeStudyComprehendWorlds(comprehendCheckpoints[dedupeKey], seedWorld)
        if (mergedSeed != null) {
            comprehendCheckpoints[dedupeKey] = mergedSeed
        }
        if (mergedSeed != null && isComprehendWorldComplete(mergedSeed)) {
            val cachedJobId = idGenerator().trim().ifBlank { UUID.randomUUID().toString() }
            val readyResponse = StudyComprehendJobResponse(
                jobId = cachedJobId,
                status = StudyComprehendBuildStatus.READY,
                completedSteps = 1,
                totalSteps = 1,
                world = mergedSeed,
            )
            comprehendJobs[cachedJobId] = readyResponse
            return readyResponse
        }

        val jobId = idGenerator().trim().ifBlank { UUID.randomUUID().toString() }
        val hasDesignedScenes = mergedSeed != null && mergedSeed.scenes.size == STUDY_COMPREHEND_SCENE_COUNT
        val initial = if (hasDesignedScenes) {
            val (done, total) = computeComprehendStepCounts(requireNotNull(mergedSeed))
            StudyComprehendJobResponse(
                jobId = jobId,
                status = StudyComprehendBuildStatus.GENERATING_ASSETS,
                completedSteps = done,
                totalSteps = total,
            )
        } else {
            StudyComprehendJobResponse(
                jobId = jobId,
                status = StudyComprehendBuildStatus.GENERATING_SCENES,
                completedSteps = 0,
                totalSteps = 2,
                inFlightSteps = listOf("COMPREHEND_SCENES"),
            )
        }
        comprehendJobs[jobId] = initial
        activeComprehendJobByKey[dedupeKey] = jobId

        scope.launch {
            val checkpointMutex = Mutex()
            val currentWorldRef = AtomicReference<StudyComprehendWorld?>(mergedSeed)
            val progressMutex = Any()
            val inFlightSteps = ConcurrentHashMap.newKeySet<String>()

            fun updateInFlightStep(stepKey: String, isInFlight: Boolean) {
                synchronized(progressMutex) {
                    if (isInFlight) {
                        inFlightSteps += stepKey
                    } else {
                        inFlightSteps -= stepKey
                    }
                    val current = comprehendJobs[jobId] ?: initial
                    comprehendJobs[jobId] = current.copy(inFlightSteps = inFlightSteps.sorted())
                }
            }

            suspend fun persistCheckpoint(
                immediate: Boolean,
                transform: (StudyComprehendWorld) -> StudyComprehendWorld,
            ): StudyComprehendWorld {
                val updated = checkpointMutex.withLock {
                    val base = requireNotNull(currentWorldRef.get())
                    val next = transform(base)
                    currentWorldRef.set(next)
                    comprehendCheckpoints[dedupeKey] = next
                    next
                }
                onWorldCheckpoint?.invoke(updated, immediate)
                return updated
            }

            try {
                val baseWorld = if (hasDesignedScenes) {
                    requireNotNull(mergedSeed).copy(assetsComplete = false).also { seeded ->
                        currentWorldRef.set(seeded)
                        comprehendCheckpoints[dedupeKey] = seeded
                    }
                } else {
                    val freshlyDesigned = runComprehendStepWithRetry(
                        jobId = jobId,
                        stepKey = "COMPREHEND_SCENES",
                        onStepStarted = { updateInFlightStep("COMPREHEND_SCENES", true) },
                        onStepFinished = { updateInFlightStep("COMPREHEND_SCENES", false) },
                    ) {
                        comprehendWorld(request)
                    }.copy(assetsComplete = false)
                    checkpointMutex.withLock {
                        currentWorldRef.set(freshlyDesigned)
                        comprehendCheckpoints[dedupeKey] = freshlyDesigned
                    }
                    onWorldCheckpoint?.invoke(freshlyDesigned, true)
                    freshlyDesigned
                }

                val characters = request.characters.ifEmpty {
                    defaultStoryCharacters(request.text).map { d ->
                        StudyStoryCharacter(d.id, d.name, d.role, d.description)
                    }
                }

                // Propagate any already-synthesized audio URL across duplicate character lines first
                val existingAudioByLine = collectExistingComprehendAudioMap(baseWorld)
                val normalizedBaseWorld = if (existingAudioByLine.isNotEmpty()) {
                    persistCheckpoint(immediate = false) { world ->
                        applyComprehendAudioMap(world, existingAudioByLine)
                    }
                } else {
                    baseWorld
                }

                val allSpokenLines = collectComprehendSpokenLines(normalizedBaseWorld)
                val missingSpokenLines = allSpokenLines.filter { it !in existingAudioByLine }
                val (initialCompleted, totalSteps) = computeComprehendStepCounts(normalizedBaseWorld)
                val completedCounter = AtomicInteger(initialCompleted)

                synchronized(progressMutex) {
                    comprehendJobs[jobId] = StudyComprehendJobResponse(
                        jobId = jobId,
                        status = StudyComprehendBuildStatus.GENERATING_ASSETS,
                        completedSteps = initialCompleted,
                        totalSteps = totalSteps,
                        inFlightSteps = inFlightSteps.sorted(),
                    )
                }

                fun recordStepDone() {
                    synchronized(progressMutex) {
                        val done = completedCounter.incrementAndGet()
                        comprehendJobs[jobId] = StudyComprehendJobResponse(
                            jobId = jobId,
                            status = StudyComprehendBuildStatus.GENERATING_ASSETS,
                            completedSteps = done,
                            totalSteps = totalSteps,
                            inFlightSteps = inFlightSteps.sorted(),
                        )
                    }
                }

                val assetSemaphore = Semaphore(permits = 3)
                val musicSemaphore = Semaphore(permits = 3)
                val assetFailures = CopyOnWriteArrayList<Throwable>()

                supervisorScope {
                    val pendingTasks = buildList {
                        if (normalizedBaseWorld.playerSpriteUrl.isNullOrBlank()) {
                            add(
                                async {
                                    try {
                                        val playerUrl = runComprehendStepWithRetry(
                                            jobId = jobId,
                                            stepKey = "PLAYER_SPRITE",
                                            semaphore = assetSemaphore,
                                            onStepStarted = { updateInFlightStep("PLAYER_SPRITE", true) },
                                            onStepFinished = { updateInFlightStep("PLAYER_SPRITE", false) },
                                        ) {
                                            renderComprehendPlayerSprite(normalizedBaseWorld, request.textLanguageTag)
                                        }
                                        persistCheckpoint(immediate = false) { world ->
                                            world.copy(playerSpriteUrl = playerUrl)
                                        }
                                        recordStepDone()
                                    } catch (cancelled: CancellationException) {
                                        throw cancelled
                                    } catch (error: Throwable) {
                                        assetFailures += error
                                    }
                                },
                            )
                        }

                        normalizedBaseWorld.sprites
                            .filter { it.imageUrl.isNullOrBlank() }
                            .forEach { sprite ->
                                add(
                                    async {
                                        try {
                                            val url = runComprehendStepWithRetry(
                                                jobId = jobId,
                                                stepKey = "SPRITE:${sprite.id}",
                                                semaphore = assetSemaphore,
                                                onStepStarted = { updateInFlightStep("SPRITE:${sprite.id}", true) },
                                                onStepFinished = { updateInFlightStep("SPRITE:${sprite.id}", false) },
                                            ) {
                                                renderComprehendSprite(sprite, characters)
                                            }
                                            persistCheckpoint(immediate = false) { world ->
                                                world.copy(
                                                    sprites = world.sprites.map { current ->
                                                        if (current.id == sprite.id) current.copy(imageUrl = url) else current
                                                    },
                                                )
                                            }
                                            recordStepDone()
                                        } catch (cancelled: CancellationException) {
                                            throw cancelled
                                        } catch (error: Throwable) {
                                            assetFailures += error
                                        }
                                    },
                                )
                            }

                        if (talkAudioGenerator != null) {
                            missingSpokenLines.forEachIndexed { lineIndex, line ->
                                add(
                                    async {
                                        try {
                                            val url = runComprehendStepWithRetry(
                                                jobId = jobId,
                                                stepKey = "TTS:${lineIndex + 1}",
                                                semaphore = assetSemaphore,
                                                onStepStarted = { updateInFlightStep("TTS:${lineIndex + 1}", true) },
                                                onStepFinished = { updateInFlightStep("TTS:${lineIndex + 1}", false) },
                                            ) {
                                                talkAudioGenerator.generate(line, request.textLanguageTag)
                                            }
                                            persistCheckpoint(immediate = false) { world ->
                                                applyComprehendAudioMap(world, mapOf(line to url))
                                            }
                                            recordStepDone()
                                        } catch (cancelled: CancellationException) {
                                            throw cancelled
                                        } catch (error: Throwable) {
                                            assetFailures += error
                                        }
                                    },
                                )
                            }
                        }

                        if (musicGenerator != null) {
                            normalizedBaseWorld.scenes
                                .mapIndexedNotNull { index, scene ->
                                    scene.takeIf { it.musicAudioUrl.isNullOrBlank() }?.let { index + 1 to it }
                                }
                                .forEach { (sceneNumber, scene) ->
                                    add(
                                        async {
                                            try {
                                                val prompt = comprehendSceneMusicPrompt(
                                                    world = normalizedBaseWorld,
                                                    scene = scene,
                                                    textLanguageTag = request.textLanguageTag,
                                                )
                                                val musicUrl = runComprehendStepWithRetry(
                                                    jobId = jobId,
                                                    stepKey = "MUSIC:${scene.id}",
                                                    semaphore = musicSemaphore,
                                                    onStepStarted = { updateInFlightStep("MUSIC:$sceneNumber", true) },
                                                    onStepFinished = { updateInFlightStep("MUSIC:$sceneNumber", false) },
                                                ) {
                                                    musicGenerator.generate(prompt)
                                                }
                                                persistCheckpoint(immediate = false) { world ->
                                                    world.copy(
                                                        scenes = world.scenes.map { current ->
                                                            if (current.id == scene.id) {
                                                                current.copy(musicAudioUrl = musicUrl)
                                                            } else {
                                                                current
                                                            }
                                                        },
                                                    )
                                                }
                                                recordStepDone()
                                            } catch (cancelled: CancellationException) {
                                                throw cancelled
                                            } catch (error: Throwable) {
                                                assetFailures += error
                                            }
                                        },
                                    )
                                }
                        }
                    }
                    pendingTasks.awaitAll()
                }

                if (assetFailures.isNotEmpty()) {
                    currentWorldRef.get()?.let { partial ->
                        onWorldCheckpoint?.invoke(partial, true)
                    }
                    throw assetFailures.first()
                }

                val finishedWorld = persistCheckpoint(immediate = true) { world ->
                    world.copy(assetsComplete = true)
                }
                comprehendJobs[jobId] = StudyComprehendJobResponse(
                    jobId = jobId,
                    status = StudyComprehendBuildStatus.READY,
                    completedSteps = totalSteps,
                    totalSteps = totalSteps,
                    world = finishedWorld,
                )
            } catch (cancelled: CancellationException) {
                activeComprehendJobByKey.remove(dedupeKey, jobId)
                throw cancelled
            } catch (error: Throwable) {
                log.warn(
                    "Study Comprehend generation failed for job {}: diagnostics={}",
                    jobId,
                    SafeFailureDiagnostics.describe(error),
                )
                activeComprehendJobByKey.remove(dedupeKey, jobId)
                comprehendJobs[jobId] = StudyComprehendJobResponse(
                    jobId = jobId,
                    status = StudyComprehendBuildStatus.FAILED,
                    completedSteps = comprehendJobs[jobId]?.completedSteps ?: 0,
                    totalSteps = comprehendJobs[jobId]?.totalSteps ?: 1,
                    error = StudyBuildFailureReason.display(error),
                )
            }
        }
        return initial
    }

    private suspend fun <T> runComprehendStepWithRetry(
        jobId: String,
        stepKey: String,
        semaphore: Semaphore? = null,
        onStepStarted: () -> Unit = {},
        onStepFinished: () -> Unit = {},
        block: suspend () -> T,
    ): T {
        val attemptLimit = comprehendMaxAttempts.coerceAtLeast(1)
        var lastError: Exception? = null
        for (attempt in 1..attemptLimit) {
            val attemptStartedAt = System.nanoTime()
            try {
                return withContext(
                    CoroutineName("study-comprehend job=$jobId step=$stepKey attempt=$attempt/$attemptLimit"),
                ) {
                    suspend fun runInFlight(): T {
                        onStepStarted()
                        return try {
                            block()
                        } finally {
                            onStepFinished()
                        }
                    }
                    if (semaphore != null) {
                        semaphore.withPermit { runInFlight() }
                    } else {
                        runInFlight()
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                lastError = error
                val elapsedMs = (System.nanoTime() - attemptStartedAt) / 1_000_000
                if (attempt < attemptLimit) {
                    val delayMillis = comprehendRetryBackoffMillis
                        .getOrElse(attempt - 1) { comprehendRetryBackoffMillis.lastOrNull() ?: 0L }
                        .coerceAtLeast(0L)
                    log.warn(
                        "Comprehend step {} for job {} failed on attempt {}/{}; elapsedMs={}; retrying in {}ms; failure={}; diagnostics={}",
                        stepKey,
                        jobId,
                        attempt,
                        attemptLimit,
                        elapsedMs,
                        delayMillis,
                        StudyBuildFailureReason.display(error),
                        SafeFailureDiagnostics.describe(error),
                    )
                    if (delayMillis > 0L) delay(delayMillis)
                } else {
                    log.error(
                        "Comprehend step {} for job {} failed after {}/{} attempts; elapsedMs={}; failure={}; diagnostics={}",
                        stepKey,
                        jobId,
                        attempt,
                        attemptLimit,
                        elapsedMs,
                        StudyBuildFailureReason.display(error),
                        SafeFailureDiagnostics.describe(error),
                    )
                    throw error
                }
            }
        }
        throw requireNotNull(lastError)
    }

    private fun collectComprehendSpokenLines(world: StudyComprehendWorld): List<String> {
        if (talkAudioGenerator == null) return emptyList()
        return world.scenes.flatMap { scene ->
            scene.objects.filter { it.isCharacter }.flatMap { obj ->
                listOfNotNull(
                    obj.spokenText?.takeIf(String::isNotBlank),
                    obj.acceptSpokenText?.takeIf(String::isNotBlank),
                    obj.declineSpokenText?.takeIf(String::isNotBlank),
                )
            }
        }.distinct()
    }

    private fun collectExistingComprehendAudioMap(world: StudyComprehendWorld): Map<String, String> {
        val map = LinkedHashMap<String, String>()
        world.scenes.forEach { scene ->
            scene.objects.forEach { obj ->
                if (!obj.isCharacter) return@forEach
                val spoken = obj.spokenText?.takeIf(String::isNotBlank)
                val spokenUrl = obj.spokenAudioUrl?.takeIf(String::isNotBlank)
                if (spoken != null && spokenUrl != null) map.putIfAbsent(spoken, spokenUrl)

                val accept = obj.acceptSpokenText?.takeIf(String::isNotBlank)
                val acceptUrl = obj.acceptAudioUrl?.takeIf(String::isNotBlank)
                if (accept != null && acceptUrl != null) map.putIfAbsent(accept, acceptUrl)

                val decline = obj.declineSpokenText?.takeIf(String::isNotBlank)
                val declineUrl = obj.declineAudioUrl?.takeIf(String::isNotBlank)
                if (decline != null && declineUrl != null) map.putIfAbsent(decline, declineUrl)
            }
        }
        return map
    }

    private fun applyComprehendAudioMap(
        world: StudyComprehendWorld,
        audioMap: Map<String, String>,
    ): StudyComprehendWorld {
        if (audioMap.isEmpty()) return world
        return world.copy(
            scenes = world.scenes.map { scene ->
                scene.copy(
                    objects = scene.objects.map { obj ->
                        if (!obj.isCharacter) {
                            obj
                        } else {
                            obj.copy(
                                spokenAudioUrl = obj.spokenAudioUrl?.takeIf(String::isNotBlank)
                                    ?: obj.spokenText?.let { audioMap[it] },
                                acceptAudioUrl = obj.acceptAudioUrl?.takeIf(String::isNotBlank)
                                    ?: obj.acceptSpokenText?.let { audioMap[it] },
                                declineAudioUrl = obj.declineAudioUrl?.takeIf(String::isNotBlank)
                                    ?: obj.declineSpokenText?.let { audioMap[it] },
                            )
                        }
                    },
                )
            },
        )
    }

    private fun computeComprehendStepCounts(world: StudyComprehendWorld): Pair<Int, Int> {
        val spokenLines = collectComprehendSpokenLines(world)
        val existingAudio = collectExistingComprehendAudioMap(world)
        val musicCount = if (musicGenerator != null) world.scenes.size else 0
        val total = 1 + 1 + world.sprites.size + spokenLines.size + musicCount

        var done = 1 // Scene design is complete
        if (!world.playerSpriteUrl.isNullOrBlank()) done += 1
        done += world.sprites.count { !it.imageUrl.isNullOrBlank() }
        done += spokenLines.count { it in existingAudio }
        if (musicGenerator != null) {
            done += world.scenes.count { !it.musicAudioUrl.isNullOrBlank() }
        }
        return done to total
    }

    private suspend fun playCoverPrompt(
        request: StudyPlayScenariosRequest,
        scenario: StudyPlayScenario,
    ): String {
        val scene = resolveIntendedScene(
            StudySceneGenerationRequest(
                sentence = "",
                fullText = request.text,
                characters = request.characters,
                scenarioDescription = scenario.description,
                spokenLine = scenario.openingLine.orEmpty(),
            ),
        )
        return playScenarioVisualPrompt(intendedScene = scene, characters = request.characters)
    }

    /**
     * Continues a Play-tab conversation: AI reply + async cover image for the new beat.
     */
    suspend fun playTurn(rawRequest: StudyPlayTurnRequest): StudyPlayTurnResponse {
        val request = requireNotNull(rawRequest.normalizedOrNull()) {
            "Study play turn requires non-blank text, scenario, and user message"
        }
        val designed = aiClient.generatePlayTurn(
            StudyPlayTurnGenerationRequest(
                text = request.text,
                textLanguageTag = request.textLanguageTag,
                languageTag = request.languageTag,
                scenarioDescription = request.scenarioDescription,
                userMessage = request.userMessage,
                history = request.history,
                characters = request.characters,
            ),
        )
        val description = designed.description.trim().ifBlank { request.scenarioDescription }
        val reply = designed.reply.trim().ifBlank {
            throw IllegalArgumentException("Play turn reply must not be blank")
        }
        require(request.textLanguageTag == "en" || !looksPrimarilyEnglish(reply)) {
            "Play turn reply must use the study language"
        }
        val imageId = idGenerator().trim().ifBlank { UUID.randomUUID().toString() }
        val referenceUrls = request.characters.mapNotNull {
            it.imageUrl?.trim()?.takeIf(String::isNotEmpty)
        }
        enqueueStudyImage(
            imageId = imageId,
            prompt = {
                val scene = resolveIntendedScene(
                    StudySceneGenerationRequest(
                        sentence = "",
                        fullText = request.text,
                        characters = request.characters,
                        scenarioDescription = description,
                        spokenLine = reply,
                    ),
                )
                playScenarioVisualPrompt(
                    intendedScene = scene,
                    characters = request.characters,
                )
            },
            referenceImageUrls = referenceUrls,
            logLabel = "play turn cover",
        )
        return StudyPlayTurnResponse(
            description = description,
            reply = reply,
            imageId = imageId,
        )
    }

    suspend fun examScene(rawRequest: StudyExamSceneRequest): StudyExamScene {
        val request = requireNotNull(rawRequest.normalizedOrNull()) {
            "Study exam scene requires non-blank text and at least one sentence"
        }
        val characters = normalizeExamCharacters(request.session.characters)
        val generated = runCatching {
            aiClient.generateExamScene(
                StudyExamSceneGenerationRequest(
                    text = request.session.text,
                    textLanguageTag = request.session.textLanguageTag,
                    languageTag = request.languageTag,
                    sentences = request.session.sentences,
                    characters = characters,
                ),
            )
        }.getOrElse { error ->
            log.warn("Study exam scene generation failed: {}", error.message, error)
            throw error
        }
        return runCatching { normalizeExamScene(generated, request.session.sentences, characters) }
            .getOrElse { error ->
                log.warn("Study exam scene normalization failed: {}", error.message, error)
                throw error
        }
    }

    suspend fun scoreExam(
        scene: StudyExamScene,
        request: StudyExamScoreRequest,
        textLanguageTag: String,
        languageTag: String,
    ): StudyExamScoreResponse {
        val answersByBeat = request.answers
            .mapNotNull { answer ->
                answer.beatId.trim().takeIf(String::isNotEmpty)?.let { it to answer.transcript.trim() }
            }
            .toMap()
        val beatScores = scene.beats.map { beat ->
            val transcript = answersByBeat[beat.id].orEmpty()
            if (transcript.isBlank()) {
                StudyExamBeatScore(beatId = beat.id, points = 0, feedback = "")
            } else {
                val judgment = runCatching {
                    aiClient.evaluateExamBeat(
                        StudyExamBeatJudgmentRequest(
                            setting = scene.setting,
                            beat = beat,
                            transcript = transcript,
                            textLanguageTag = Language.normalizeContentTag(textLanguageTag),
                            languageTag = Language.normalizeLearnerLanguageTag(languageTag),
                        ),
                    )
                }.getOrElse { error ->
                    log.warn("Study exam beat judgment failed: {}", error.message)
                    StudyExamJudgment(points = 0, feedback = "")
                }
                StudyExamBeatScore(
                    beatId = beat.id,
                    points = judgment.points.coerceIn(0, 2),
                    feedback = judgment.feedback.trim(),
                )
            }
        }
        val grade = StudyExamScoring.grade(
            beats = scene.beats,
            beatScores = beatScores,
            scoredAt = clock(),
            feedback = StudyExamScoring.feedback(languageTag),
        )
        return StudyExamScoreResponse(grade = grade, beats = beatScores)
    }

    private fun normalizeExamScene(
        generated: StudyExamScene,
        sentences: List<StudySentence>,
        characters: List<StudyStoryCharacter>,
    ): StudyExamScene {
        val sourceSentences = sentences.map { it.text.trim() }.filter(String::isNotEmpty)
        require(sourceSentences.isNotEmpty()) { "Study exam requires at least one source sentence" }
        require(generated.setting.isNotBlank()) { "Study exam scene setting must not be blank" }
        require(generated.beats.size == STUDY_EXAM_BEAT_COUNT) {
            "Study exam scene must contain exactly $STUDY_EXAM_BEAT_COUNT beats"
        }
        require(generated.beats.withIndex().all { (index, beat) ->
            val expected = if (index % 2 == 0) StudyExamBeatKind.LISTEN else StudyExamBeatKind.SPEAK
            beat.kind == expected
        }) { "Study exam rounds must alternate listen then speak" }
        val knownCharacters = characters.associateBy { it.id }
        val fallbackSpeaker = characters.first()
        val usedSentences = mutableSetOf<Int>()
        val beats = generated.beats.mapIndexed { index, beat ->
            val round = index / 2 + 1
            val id = if (beat.kind == StudyExamBeatKind.LISTEN) "listen-$round" else "speak-$round"
            val sourceSentence = resolveExamSourceSentence(
                rawSource = beat.sourceSentence,
                line = beat.line,
                sourceSentences = sourceSentences,
                used = usedSentences,
            )
            val speaker = knownCharacters[beat.speakerId.trim()] ?: fallbackSpeaker
            val line = if (beat.kind == StudyExamBeatKind.LISTEN) {
                beat.line?.trim()?.takeIf(String::isNotEmpty)
                    ?: throw IllegalArgumentException("Study exam listen beat missing line")
            } else {
                null
            }
            require(beat.prompt.isNotBlank()) { "Study exam beat prompt must not be blank" }
            require(beat.expectedMeaning.isNotBlank()) { "Study exam beat meaning must not be blank" }
            beat.copy(
                id = id,
                speakerId = speaker.id,
                speakerName = speaker.name,
                line = line,
                prompt = beat.prompt.trim(),
                expectedMeaning = beat.expectedMeaning.trim(),
                sourceSentence = sourceSentence,
            )
        }
        require(beats.map { it.id }.distinct().size == beats.size) { "Study exam beat ids must be unique" }
        val listenBeats = beats.filter { it.kind == StudyExamBeatKind.LISTEN }
        require(listenBeats.map { it.line.orEmpty().trim().lowercase() }.distinct().size == STUDY_EXAM_ROUND_COUNT) {
            "Study exam listen lines must be unique across all rounds"
        }
        require(listenBeats.map { it.prompt.trim().lowercase() }.distinct().size == STUDY_EXAM_ROUND_COUNT) {
            "Study exam listen prompts must be unique across all rounds"
        }
        val speakPrompts = beats.filter { it.kind == StudyExamBeatKind.SPEAK }.map { it.prompt }
        val outline = generated.outline.map { it.trim() }.filter(String::isNotEmpty)
            .takeIf { it.size == STUDY_EXAM_ROUND_COUNT }
            ?: speakPrompts
        require(outline.size == STUDY_EXAM_ROUND_COUNT) { "Study exam outline must contain 10 rounds" }
        val scene = generated.copy(
            id = generated.id.trim().ifEmpty { idGenerator().trim().ifEmpty { UUID.randomUUID().toString() } },
            setting = generated.setting.trim(),
            outline = outline,
            beats = beats,
        )
        require(scene.isTenRoundExam()) { "Study exam scene must be 10 alternating rounds" }
        return scene
    }

    private fun normalizeExamCharacters(characters: List<StudyStoryCharacter>): List<StudyStoryCharacter> {
        val known = characters
            .mapNotNull { character ->
                val id = character.id.trim().takeIf(String::isNotEmpty) ?: return@mapNotNull null
                val name = character.name.trim().takeIf(String::isNotEmpty) ?: return@mapNotNull null
                if (character.role != "main" && character.role != "secondary") return@mapNotNull null
                character.copy(id = id, name = name)
            }
            .sortedBy { if (it.role == "main") 0 else 1 }
            .distinctBy { it.id }
            .take(2)
        return known.ifEmpty {
            listOf(
                StudyStoryCharacter(
                    id = "main",
                    name = "Ari",
                    role = "main",
                    description = "A friendly local who helps the learner in the situation.",
                ),
            )
        }
    }

    /**
     * Explains why a Write-tab attempt is not an exact match of the expected sentence.
     * Exact-match correctness is decided here with light whitespace normalization.
     */
    suspend fun writeCheck(rawRequest: StudyWriteCheckRequest): StudyWriteCheckResponse {
        val request = requireNotNull(rawRequest.normalizedOrNull()) {
            "Study write check requires non-blank expected and attempt text"
        }
        if (writeAttemptMatches(request.expected, request.attempt)) {
            return StudyWriteCheckResponse(correct = true, feedback = "")
        }
        val designed = runCatching {
            aiClient.evaluateWriteAttempt(
                StudyWriteCheckGenerationRequest(
                    expected = request.expected,
                    attempt = request.attempt,
                    textLanguageTag = request.textLanguageTag,
                    languageTag = request.languageTag,
                ),
            )
        }.getOrElse { error ->
            log.warn("Study write check failed: {}", error.message)
            StudyWriteFeedback(feedback = "")
        }
        val feedback = designed.feedback.trim().ifBlank {
            defaultWriteFeedback(request.languageTag)
        }
        return StudyWriteCheckResponse(correct = false, feedback = feedback)
    }

    /**
     * Judges whether an Express-tab attempt correctly expresses the prompted meaning
     * in the study language. Exact wording is not required — semantic success is enough.
     */
    suspend fun expressCheck(rawRequest: StudyExpressCheckRequest): StudyExpressCheckResponse {
        val request = requireNotNull(rawRequest.normalizedOrNull()) {
            "Study express check requires non-blank meaning and attempt text"
        }
        // Fast path: learner typed the known reference sentence (when present).
        if (request.referenceText.isNotBlank() && writeAttemptMatches(request.referenceText, request.attempt)) {
            return StudyExpressCheckResponse(correct = true, feedback = "")
        }
        val judgment = runCatching {
            aiClient.evaluateExpressAttempt(
                StudyExpressCheckGenerationRequest(
                    meaning = request.meaning,
                    attempt = request.attempt,
                    textLanguageTag = request.textLanguageTag,
                    languageTag = request.languageTag,
                    referenceText = request.referenceText,
                ),
            )
        }.getOrElse { error ->
            log.warn("Study express check failed: {}", error.message)
            StudyExpressJudgment(correct = false, feedback = "")
        }
        if (judgment.correct) {
            return StudyExpressCheckResponse(correct = true, feedback = "")
        }
        val feedback = judgment.feedback.trim().ifBlank {
            defaultExpressFeedback(request.languageTag)
        }
        return StudyExpressCheckResponse(correct = false, feedback = feedback)
    }

    /** Checks a Listen-tab translation; exact normalized meanings avoid an AI call. */
    suspend fun listenCheck(rawRequest: StudyListenCheckRequest): StudyListenCheckResponse {
        val request = requireNotNull(rawRequest.normalizedOrNull()) {
            "Study listen check requires non-blank source, expected meaning, and attempt text"
        }
        if (writeAttemptMatches(request.expectedMeaning, request.attempt)) {
            return StudyListenCheckResponse(correct = true, feedback = "")
        }
        val judgment = runCatching {
            aiClient.evaluateListenAttempt(
                StudyListenCheckGenerationRequest(
                    sourceText = request.sourceText,
                    expectedMeaning = request.expectedMeaning,
                    attempt = request.attempt,
                    textLanguageTag = request.textLanguageTag,
                    languageTag = request.languageTag,
                ),
            )
        }.getOrElse { error ->
            log.warn("Study listen check failed: {}", error.message)
            StudyExpressJudgment(correct = false, feedback = "")
        }
        if (judgment.correct) return StudyListenCheckResponse(correct = true, feedback = "")
        val feedback = judgment.feedback.trim().ifBlank {
            defaultExpressFeedback(request.languageTag)
        }
        return StudyListenCheckResponse(correct = false, feedback = feedback)
    }

    /**
     * Generates a fresh batch of Express practice sentences (target + UI translation)
     * grounded in the study text vocabulary. Endless mode calls this when the queue is empty.
     */
    suspend fun expressGenerate(rawRequest: StudyExpressGenerateRequest): StudyExpressGenerateResponse {
        val request = requireNotNull(rawRequest.normalizedOrNull()) {
            "Study express generate requires non-blank source text"
        }
        val generated = runCatching {
            aiClient.generateExpressSentences(
                StudyExpressGenerateGenerationRequest(
                    text = request.text,
                    textLanguageTag = request.textLanguageTag,
                    languageTag = request.languageTag,
                    vocabulary = request.vocabulary,
                    previousSentences = request.previousSentences,
                ),
            )
        }.getOrElse { error ->
            log.warn("Study express generate failed: {}", error.message)
            emptyList()
        }
        val cleaned = normalizeExpressSentences(generated)
        val sentences = cleaned.ifEmpty {
            defaultExpressSentences(
                sourceText = request.text,
                textLanguageTag = request.textLanguageTag,
                languageTag = request.languageTag,
                vocabulary = request.vocabulary,
            )
        }
        require(sentences.isNotEmpty()) { "Express generate must return at least one sentence" }
        return StudyExpressGenerateResponse(sentences = sentences)
    }

    /** Current playground/sentence/character-image job status (shared store). */
    fun playgroundImage(imageId: String): StudyPlaygroundImageResponse? {
        val key = imageId.trim()
        if (key.isEmpty()) return null
        return studyImages[key]
    }

    private fun enqueuePlaygroundImage(
        imageId: String,
        word: String,
        sentence: String,
        natural: Boolean,
        contextualMeaning: String,
    ) {
        enqueueStudyImage(
            imageId = imageId,
            prompt = {
                val scene = resolveIntendedScene(
                    StudySceneGenerationRequest(
                        sentence = sentence,
                        word = word,
                        contextualMeaning = contextualMeaning,
                        natural = natural,
                    ),
                )
                playgroundComicPrompt(intendedScene = scene, natural = natural)
            },
            referenceImageUrls = emptyList(),
            logLabel = "playground visual",
        )
    }

    /** Attach a fresh async word-image job when the token is dissectable and has no URL yet. */
    private fun attachWordImageJob(
        token: StudyToken,
        textLanguageTag: String = "",
        characters: List<StudyStoryCharacter> = emptyList(),
    ): StudyToken {
        if (!token.isDissectable) {
            return token.copy(imageId = null, imageUrl = null)
        }
        val existingUrl = token.imageUrl?.trim()?.takeIf { it.isNotEmpty() }
        if (existingUrl != null) {
            return token.copy(
                imageId = token.imageId?.trim()?.takeIf { it.isNotEmpty() },
                imageUrl = existingUrl,
            )
        }
        val imageId = token.imageId?.trim()?.takeIf { it.isNotEmpty() }
            ?: idGenerator().trim().ifBlank { UUID.randomUUID().toString() }
        // Re-enqueue when the URL is still missing (new dissect or lost in-memory job).
        enqueueStudyImage(
            imageId = imageId,
            prompt = wordImagePrompt(
                word = token.text,
                contextualMeaning = token.contextualMeaning,
                exampleSentences = token.exampleSentences,
                textLanguageTag = textLanguageTag,
                characters = characters,
            ),
            referenceImageUrls = emptyList(),
            logLabel = "word visual",
        )
        return token.copy(imageId = imageId, imageUrl = null)
    }

    private fun wordImagePrompt(
        word: String,
        contextualMeaning: String,
        exampleSentences: List<StudyExampleSentence>,
        textLanguageTag: String = "",
        characters: List<StudyStoryCharacter> = emptyList(),
    ): suspend () -> String = {
        val example = exampleSentences.firstOrNull { it.text.trim().isNotEmpty() }
        val scene = resolveIntendedScene(
            StudySceneGenerationRequest(
                sentence = example?.text.orEmpty(),
                word = word,
                contextualMeaning = contextualMeaning,
                exampleTranslation = example?.translation.orEmpty(),
                textLanguageTag = textLanguageTag,
                characters = characters,
            ),
        )
        wordVisualPrompt(
            intendedScene = scene,
            textLanguageTag = textLanguageTag,
            characterDescriptions = characters.map { it.description },
        )
    }

    private suspend fun resolveIntendedScene(request: StudySceneGenerationRequest): String {
        val designed = runCatching { aiClient.designIntendedScene(request) }
            .onFailure { error ->
                log.warn("Study intended scene failed: {}", error.message)
            }
            .getOrDefault("")
            .trim()
        val sanitized = sanitizeIntendedScene(
            scene = designed,
            forbidden = listOf(
                request.sentence,
                request.word,
                request.fullText,
                request.scenarioDescription,
                request.spokenLine,
            ),
        )
        return sanitized.takeIf { it.isNotBlank() && looksPrimarilyEnglish(it) }
            ?: fallbackIntendedScene(
                contextualMeaning = request.contextualMeaning,
                exampleTranslation = request.exampleTranslation,
            )
    }

    suspend fun renderStudyImage(
        prompt: String,
        referenceImageUrls: List<String>,
        label: String,
        size: String? = null,
    ): String {
        val generator = imageGenerator ?: throw IllegalStateException("Study image generator is not configured")
        val references = referenceImageUrls.map { it.trim() }.filter { it.isNotEmpty() }
        val startedAt = System.currentTimeMillis()
        val url = runCatching { generator.generate(prompt, references, size) }
            .recoverCatching { error ->
                if (references.isEmpty()) throw error
                log.warn(
                    "Study {} with {} ref(s) failed: {}. Retrying without references.",
                    label,
                    references.size,
                    error.message,
                )
                generator.generate(prompt, emptyList(), size)
            }
            .getOrThrow()
        log.info(
            "Study {} image completed in {}ms (urlHost={})",
            label,
            System.currentTimeMillis() - startedAt,
            runCatching { java.net.URI(url).host }.getOrNull() ?: "?",
        )
        return url
    }

    private fun enqueueStudyImage(
        imageId: String,
        prompt: String,
        referenceImageUrls: List<String>,
        logLabel: String,
    ) {
        enqueueStudyImage(
            imageId = imageId,
            prompt = { prompt },
            referenceImageUrls = referenceImageUrls,
            logLabel = logLabel,
        )
    }

    private fun enqueueStudyImage(
        imageId: String,
        prompt: suspend () -> String,
        referenceImageUrls: List<String>,
        logLabel: String,
    ) {
        val generator = imageGenerator
        if (generator == null) {
            log.warn("Study {} skipped for {}: image generator is not configured", logLabel, imageId)
            studyImages[imageId] = StudyPlaygroundImageResponse(
                imageId = imageId,
                status = StudyPlaygroundImageStatus.FAILED,
            )
            return
        }
        val refs = referenceImageUrls.map { it.trim() }.filter { it.isNotEmpty() }
        studyImages[imageId] = StudyPlaygroundImageResponse(
            imageId = imageId,
            status = StudyPlaygroundImageStatus.PENDING,
        )
        scope.launch {
            val startedAt = System.currentTimeMillis()
            studyImages[imageId] = StudyPlaygroundImageResponse(
                imageId = imageId,
                status = StudyPlaygroundImageStatus.GENERATING,
            )
            log.info(
                "Study {} started for {} (refs={})",
                logLabel,
                imageId,
                refs.size,
            )
            val builtPrompt = runCatching { prompt() }.getOrElse { error ->
                log.error(
                    "Study {} prompt failed for {}: {}",
                    logLabel,
                    imageId,
                    error.message,
                    error,
                )
                studyImages[imageId] = StudyPlaygroundImageResponse(
                    imageId = imageId,
                    status = StudyPlaygroundImageStatus.FAILED,
                )
                return@launch
            }
            val result = runCatching { renderStudyImage(builtPrompt, refs, logLabel) }
            val elapsedMs = System.currentTimeMillis() - startedAt
            result
                .onSuccess { url ->
                    log.info("Study {} completed for {} in {}ms", logLabel, imageId, elapsedMs)
                    studyImages[imageId] = StudyPlaygroundImageResponse(
                        imageId = imageId,
                        status = StudyPlaygroundImageStatus.COMPLETED,
                        imageUrl = url,
                    )
                }
                .onFailure { error ->
                    log.error(
                        "Study {} generation failed for {} after {}ms: {}",
                        logLabel,
                        imageId,
                        elapsedMs,
                        error.message,
                        error,
                    )
                    studyImages[imageId] = StudyPlaygroundImageResponse(
                        imageId = imageId,
                        status = StudyPlaygroundImageStatus.FAILED,
                    )
                }
        }
    }
}

internal fun playgroundComicPrompt(intendedScene: String, natural: Boolean): String =
    PromptFactory.forPlayground(intendedScene = intendedScene, natural = natural)

/** Shared art direction so all study/catalog images stay in one realistic expressive world. */
internal const val STUDY_STORY_ART_STYLE: String = PromptFactory.ART_STYLE

/** Prompt for a single dissected word/phrase visual from an English intended scene. */
internal fun wordVisualPrompt(
    intendedScene: String,
    textLanguageTag: String = "",
    characterDescriptions: List<String> = emptyList(),
): String = PromptFactory.forWord(
    intendedScene = intendedScene,
    textLanguageTag = textLanguageTag,
    characterDescriptions = characterDescriptions,
)

/** Character reference portrait used as a named identity anchor for later scenes. */
internal fun characterPortraitPrompt(character: StudyCharacterDesign): String =
    PromptFactory.forCharacterPortrait(
        name = character.name,
        role = character.role,
        description = character.description,
    )

/** Prompt for the Study-tab expressive visual attached to each source sentence. */
internal fun sentenceVisualPrompt(
    intendedScene: String,
    sentenceIndex: Int = 0,
    sentenceCount: Int = 1,
    characters: List<StudyStoryCharacter> = emptyList(),
): String = PromptFactory.forSentence(
    intendedScene = intendedScene,
    sentenceIndex = sentenceIndex,
    sentenceCount = sentenceCount,
    characters = characters.toImageCharacters(),
)

/** Cover image for a Play-tab scenario starter or conversation beat. */
internal fun playScenarioVisualPrompt(
    intendedScene: String,
    characters: List<StudyStoryCharacter> = emptyList(),
): String = PromptFactory.forPlayScenario(
    intendedScene = intendedScene,
    characters = characters.toImageCharacters(),
)

internal val STUDY_PERSON_MASK_PROMPT = """
Generate a perfect binary segmentation mask of the person in this image.
White (#FFFFFF) = every pixel belonging to the person (including all internal details, lines, shadows, textures, crown).
Black (#000000) = everything else (background only).
No grays. No transparency. No missing internal elements.
The mask must be completely solid white inside the person's outline - no lines or gaps should appear transparent/black within the figure.
Preserve exact original dimensions and positioning.
""".trimIndent()

internal val STUDY_OBJECT_MASK_PROMPT = """
Generate a perfect binary segmentation mask of the single foreground object in this image.
White (#FFFFFF) = every pixel belonging to the object (including all internal details, surfaces, lines, shadows, and textures).
Black (#000000) = everything else (background only).
No grays. No transparency. No missing internal elements.
The mask must be completely solid white inside the object's outline - no lines or gaps should appear transparent/black within the object.
Preserve exact original dimensions and positioning.
""".trimIndent()

private fun talkEmotionDescription(emotion: String): String = when (emotion) {
    "happy" -> "warm, open smile and relaxed shoulders"
    "curious" -> "attentive, curious eyes and a slight forward lean"
    "concerned" -> "gentle concern, thoughtful eyes, and a reassuring posture"
    else -> "calm, friendly neutral expression"
}

internal fun fallbackStudyTalkWorld(request: StudyTalkGenerationRequest): StudyTalkWorld {
    val sceneLocations = listOf(
        "The Apartment Lobby" to "A sunlit apartment lobby with a front desk, potted plants, and glass entrance doors.",
        "A Corner Café" to "A cozy corner café with a pastry counter, two small tables, and a rain-streaked window.",
        "The Flower Market" to "An outdoor flower stall beneath a striped awning on a lively market lane.",
        "The Riverside Walk" to "A quiet riverside path with one wooden bench, willow trees, and a view of the water.",
        "The Community Garden" to "A leafy community garden with raised beds, stepping stones, and a small tool shed.",
        "The Train Platform" to "A bright train platform beneath a glass canopy, with tracks stretching into the distance.",
    )
    val characters = request.characters.ifEmpty {
        defaultStoryCharacters(request.text).map { design ->
            StudyStoryCharacter(
                id = design.id,
                name = design.name,
                role = design.role,
                description = design.description,
            )
        }
    }
    val sentences = request.sentences.filter { it.text.isNotBlank() }
    require(sentences.isNotEmpty()) { "Study Talk requires at least one source sentence" }
    val vocabularyWords = sentences.flatMap { sentence ->
        sentence.tokens.filter { it.status != StudyTokenStatus.PLAIN }.flatMap { studyTalkWords(it.text) }
    }.distinct().ifEmpty {
        sentences.flatMap { studyTalkWords(it.text) }.distinct().ifEmpty { listOf(sentences.first().text.trim()) }
    }
    fun fallbackPhrase(index: Int): String {
        val offset = index % vocabularyWords.size
        val repeats = index / vocabularyWords.size + 1
        val rotatedVocabulary = vocabularyWords.drop(offset) + vocabularyWords.take(offset)
        return (rotatedVocabulary + List(repeats) { vocabularyWords[offset] }).joinToString(" ")
    }
    return StudyTalkWorld(
        setting = "A friendly neighborhood connected by everyday conversations",
        scenes = List(STUDY_TALK_SCENE_COUNT) { sceneIndex ->
            val (title, description) = sceneLocations[sceneIndex]
            val turns = List(STUDY_TALK_MIN_TURNS_PER_SCENE) { turnIndex ->
                val character = characters[(sceneIndex + turnIndex) % characters.size]
                val phraseIndex = sceneIndex * STUDY_TALK_MIN_TURNS_PER_SCENE + turnIndex
                StudyTalkTurn(
                    id = "scene-${sceneIndex + 1}-turn-${turnIndex + 1}",
                    speakerCharacterId = character.id,
                    expressionId = "${character.id}-${listOf("neutral", "happy", "curious")[turnIndex % 3]}",
                    characterLine = fallbackPhrase(phraseIndex),
                    intention = "I want to continue this conversation in the ${title.lowercase()}.",
                    reply = fallbackPhrase(phraseIndex + STUDY_TALK_SCENE_COUNT * STUDY_TALK_MIN_TURNS_PER_SCENE),
                )
            }
            StudyTalkScene(
                id = "scene-${sceneIndex + 1}",
                title = title,
                description = description,
                turns = turns,
            )
        },
    )
}

private fun studyTalkConversationFingerprint(scene: StudyTalkScene): String = scene.turns.joinToString("\u0000") { turn ->
    val characterLine = studyTalkWords(turn.characterLine).joinToString(" ")
    val reply = studyTalkWords(turn.reply).joinToString(" ")
    "$characterLine\u0001$reply"
}

private fun List<StudyStoryCharacter>.toImageCharacters(): List<PromptFactory.CharacterRef> =
    map { character ->
        PromptFactory.CharacterRef(
            name = character.name,
            role = character.role,
            description = character.description,
            hasReferenceImage = !character.imageUrl.isNullOrBlank(),
        )
    }

internal fun normalizePlayScenarioDesigns(designs: List<StudyPlayScenarioDesign>): List<StudyPlayScenarioDesign> {
    val cleaned = designs.mapNotNull { design ->
        val description = design.description.trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        val opening = design.openingLine?.trim()?.takeIf { it.isNotEmpty() }
        StudyPlayScenarioDesign(description = description, openingLine = opening)
    }
    return cleaned.take(playScenarioCount)
}

internal fun defaultPlayScenarios(languageTag: String): List<StudyPlayScenarioDesign> {
    val studyLanguageTag = languageTag.trim().lowercase().substringBefore('-')
    val openingLines = when (studyLanguageTag) {
        "vi" -> listOf("Chào bạn, hôm nay bạn đi đâu vậy?", null, "Mình hỏi chút được không?", null)
        "zh" -> listOf("你好！你今天要去哪里？", null, "我可以问你一件事吗？", null)
        "ja" -> listOf("こんにちは！今日はどこへ行くの？", null, "ちょっと聞いてもいい？", null)
        "ko" -> listOf("안녕하세요! 오늘 어디 가세요?", null, "잠깐 여쭤봐도 될까요?", null)
        "ru" -> listOf("Здравствуйте! Как ваши дела?", null, "Можно вас спросить?", null)
        "es" -> listOf("¡Hola! ¿Adónde vas hoy?", null, "¿Puedo preguntarte algo?", null)
        "de" -> listOf("Hallo! Wohin gehst du heute?", null, "Darf ich dich kurz etwas fragen?", null)
        "en" -> listOf("Hi there — heading out?", null, "Mind if I ask something quick?", null)
        else -> List(playScenarioCount) { null }
    }
    val descriptions = listOf(
        "A neighbor greets you near the lobby.",
        "A shopkeeper offers a friendly suggestion.",
        "A classmate sits nearby and starts chatting.",
        "Someone approaches you on a quiet trail.",
    )
    return descriptions.mapIndexed { index, description ->
        StudyPlayScenarioDesign(description = description, openingLine = openingLines[index])
    }
}

internal fun resolveExamSourceSentence(
    rawSource: String,
    line: String?,
    sourceSentences: List<String>,
    used: MutableSet<Int>,
): String {
    val candidates = listOf(rawSource.trim(), line.orEmpty().trim()).filter(String::isNotEmpty)
    val exactIndex = sourceSentences.indexOfFirst { sentence ->
        candidates.any { it.equals(sentence, ignoreCase = true) }
    }
    if (exactIndex >= 0) {
        used += exactIndex
        return sourceSentences[exactIndex]
    }
    val containedIndex = sourceSentences.indices
        .filter { index ->
            val sentence = sourceSentences[index]
            sentence.length >= 2 && candidates.any { it.contains(sentence, ignoreCase = true) }
        }
        .maxByOrNull { sourceSentences[it].length }
    if (containedIndex != null) {
        used += containedIndex
        return sourceSentences[containedIndex]
    }
    if (sourceSentences.size == 1) return sourceSentences.first()
    val unused = sourceSentences.indices.firstOrNull { it !in used } ?: 0
    used += unused
    return sourceSentences[unused]
}

internal fun writeAttemptMatches(expected: String, actual: String): Boolean {
    fun normalize(value: String): String =
        value.trim().replace(Regex("\\s+"), " ")
    return normalize(expected) == normalize(actual)
}

internal fun defaultWriteFeedback(languageTag: String): String =
    when (Language.fromTag(languageTag).tag) {
        "vi" -> "Chưa khớp câu mẫu. Hãy so lại từng từ và dấu câu."
        "zh" -> "还没有完全一致。请再核对每个词和标点。"
        "ja" -> "まだ一致していません。語句と句読点をもう一度確認してください。"
        "ko" -> "아직 일치하지 않습니다. 단어와 문장 부호를 다시 확인해 보세요."
        "ru" -> "Пока не совпадает. Сверьте каждое слово и знаки препинания."
        else -> "Not an exact match yet. Compare each word and the punctuation."
    }

internal fun defaultExpressFeedback(languageTag: String): String =
    when (Language.fromTag(languageTag).tag) {
        "vi" -> "Chưa diễn đạt đúng ý. Hãy thử lại với từ vựng liên quan."
        "zh" -> "还没有准确表达这个意思。请用相关词汇再试一次。"
        "ja" -> "まだ意味を正しく表せていません。関連語彙でもう一度試してください。"
        "ko" -> "아직 의미를 정확히 표현하지 못했습니다. 관련 어휘로 다시 시도해 보세요."
        "ru" -> "Пока смысл передан неточно. Попробуйте снова с похожей лексикой."
        else -> "That doesn't quite express the meaning yet. Try again with related words."
    }

internal fun normalizeExpressSentences(sentences: List<StudyExampleSentence>): List<StudyExampleSentence> {
    val cleaned = sentences.mapNotNull { item ->
        val text = item.text.trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        val translation = item.translation.trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        StudyExampleSentence(text = text, translation = translation)
    }
    return cleaned
        .distinctBy { it.text.lowercase() to it.translation.lowercase() }
        .take(10)
}

internal fun defaultExpressSentences(
    sourceText: String,
    textLanguageTag: String,
    languageTag: String,
    vocabulary: List<String>,
): List<StudyExampleSentence> {
    val study = Language.fromTag(textLanguageTag).tag
    val ui = Language.fromTag(languageTag).tag
    val words = vocabulary.map { it.trim() }.filter { it.isNotEmpty() }.take(6)
    if (words.isNotEmpty() && study == "vi") {
        return words.take(3).flatMapIndexed { index, word ->
            listOf(
                StudyExampleSentence(
                    text = "Tôi muốn nói về $word.",
                    translation = when (ui) {
                        "vi" -> "Tôi muốn nói về $word."
                        "zh" -> "我想谈谈${word}。"
                        "ja" -> "${word}について話したいです。"
                        "ko" -> "${word}에 대해 이야기하고 싶어요."
                        "ru" -> "Я хочу поговорить о «$word»."
                        else -> "I want to talk about $word."
                    },
                ),
                StudyExampleSentence(
                    text = "Bạn hiểu $word không?",
                    translation = when (ui) {
                        "vi" -> "Bạn hiểu $word không?"
                        "zh" -> "你明白${word}吗？"
                        "ja" -> "${word}は分かりますか？"
                        "ko" -> "${word} 이해하시나요?"
                        "ru" -> "Вы понимаете «$word»?"
                        else -> "Do you understand $word?"
                    },
                ),
            ).take(if (index == 0) 2 else 1)
        }.take(10)
    }
    // Fallback: split source text into short practice lines.
    val chunks = sourceText
        .split(Regex("(?<=[.!?。！？…])\\s+|\\n+"))
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .take(10)
    if (chunks.isNotEmpty()) {
        return chunks.map { line ->
            StudyExampleSentence(
                text = line,
                translation = when (ui) {
                    "vi" -> "Hãy diễn đạt ý của câu này."
                    "zh" -> "请用学习语言表达这句话的意思。"
                    "ja" -> "この文の意味を学習言語で表してください。"
                    "ko" -> "이 문장의 의미를 학습 언어로 표현해 보세요."
                    "ru" -> "Выразите смысл этой фразы на изучаемом языке."
                    else -> "Express the meaning of this sentence."
                },
            )
        }
    }
    return listOf(
        StudyExampleSentence(
            text = sourceText.trim().ifBlank { "Hello." },
            translation = when (ui) {
                "vi" -> "Hãy diễn đạt ý này."
                "zh" -> "请表达这个意思。"
                "ja" -> "この意味を表してください。"
                "ko" -> "이 의미를 표현해 보세요."
                "ru" -> "Выразите этот смысл."
                else -> "Express this meaning."
            },
        ),
    )
}


internal fun normalizeCharacterDesigns(designs: List<StudyCharacterDesign>): List<StudyCharacterDesign> {
    val cleaned = designs.mapNotNull { design ->
        val name = design.name.trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        val role = when {
            design.role.equals("secondary", ignoreCase = true) -> "secondary"
            else -> "main"
        }
        val description = design.description.trim().ifEmpty {
            "Expressive everyday person with distinctive hair, clothing, and face"
        }
        StudyCharacterDesign(id = role, name = name, role = role, description = description)
    }
    if (cleaned.isEmpty()) return emptyList()

    val main = (cleaned.firstOrNull { it.role == "main" } ?: cleaned.first())
        .copy(id = "main", role = "main")
    val secondary = cleaned
        .firstOrNull { it.role == "secondary" && !it.name.equals(main.name, ignoreCase = true) }
        ?.copy(id = "secondary", role = "secondary")
        ?: cleaned.firstOrNull {
            it.role != "main" && !it.name.equals(
                main.name,
                ignoreCase = true
            ) && it !== cleaned.firstOrNull { c -> c.role == "main" }
        }?.copy(id = "secondary", role = "secondary")
        ?: cleaned.drop(1).firstOrNull { !it.name.equals(main.name, ignoreCase = true) }
            ?.copy(id = "secondary", role = "secondary")

    return listOfNotNull(main, secondary)
}

internal fun defaultStoryCharacters(sourceText: String): List<StudyCharacterDesign> {
    val looksVietnamese = sourceText.any { it in '\u00C0'..'\u1EF9' } ||
            sourceText.contains("Tôi", ignoreCase = true) ||
            sourceText.contains("bạn", ignoreCase = true)
    val looksRussian = sourceText.any { it in '\u0400'..'\u04FF' }
    return when {
        looksVietnamese -> listOf(
            StudyCharacterDesign(
                id = "main",
                name = "Lan",
                role = "main",
                description = "Young Vietnamese woman in her mid-20s, warm brown eyes, long dark hair loosely tied, simple linen blouse and soft earth-tone trousers, kind expressive face",
            ),
            StudyCharacterDesign(
                id = "secondary",
                name = "Minh",
                role = "secondary",
                description = "Young Vietnamese man around 30, short neat black hair, friendly open face, light shirt and dark trousers, slightly taller companion",
            ),
        )

        looksRussian -> listOf(
            StudyCharacterDesign(
                id = "main",
                name = "Anya",
                role = "main",
                description = "Young Russian woman in her mid-20s, light brown hair in a soft braid, fair freckled skin, knit sweater and simple coat, bright curious eyes",
            ),
            StudyCharacterDesign(
                id = "secondary",
                name = "Ivan",
                role = "secondary",
                description = "Young Russian man around 30, short sandy hair, gentle smile, wool scarf and practical jacket, calm supportive presence",
            ),
        )

        else -> listOf(
            StudyCharacterDesign(
                id = "main",
                name = "Alex",
                role = "main",
                description = "Approachable young adult with medium skin tone, short wavy dark hair, cozy sweater and jeans, open expressive face that reads clearly in every panel",
            ),
        )
    }
}

internal fun StudySessionResponse.normalizedSkeleton(sourceText: String): StudySessionResponse {
    val sentences = sentences.mapNotNull { sentence ->
        val sentenceText = sentence.text.trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        val tokens = sentence.tokens.mapNotNull { token ->
            val tokenText = token.text.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
            val isLexical = token.status != StudyTokenStatus.PLAIN && !looksLikePunctuationOnly(tokenText)
            StudyToken(
                text = tokenText,
                status = if (isLexical) StudyTokenStatus.PENDING else StudyTokenStatus.PLAIN,
                // Keep any already-persisted word visuals when reopening a session.
                imageId = if (isLexical) token.imageId?.trim()?.takeIf { it.isNotEmpty() } else null,
                imageUrl = if (isLexical) token.imageUrl?.trim()?.takeIf { it.isNotEmpty() } else null,
            )
        }
        if (tokens.isEmpty()) return@mapNotNull null
        StudySentence(
            text = sentenceText,
            tokens = tokens,
            imageId = sentence.imageId?.trim()?.takeIf { it.isNotEmpty() },
            imageUrl = sentence.imageUrl?.trim()?.takeIf { it.isNotEmpty() },
        )
    }
    require(sentences.isNotEmpty()) { "Study session must contain at least one sentence" }
    val cast = characters.mapNotNull { character ->
        val name = character.name.trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        StudyStoryCharacter(
            id = character.id.trim().ifEmpty { character.role.trim().ifEmpty { "main" } },
            name = name,
            role = character.role.trim().ifEmpty { "main" },
            description = character.description.trim(),
            imageId = character.imageId?.trim()?.takeIf { it.isNotEmpty() },
            imageUrl = character.imageUrl?.trim()?.takeIf { it.isNotEmpty() },
        )
    }
    val play = playScenarios.mapNotNull { scenario ->
        val description = scenario.description.trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        val opening = scenario.openingLine?.trim()?.takeIf { it.isNotEmpty() }
        val imageId = scenario.imageId?.trim()?.takeIf { it.isNotEmpty() }
        val imageUrl = scenario.imageUrl?.trim()?.takeIf { it.isNotEmpty() }
        val messages = scenario.messages.mapNotNull { message ->
            val text = message.text.trim()
            val msgDescription = message.description.trim()
            val msgImageId = message.imageId?.trim()?.takeIf { it.isNotEmpty() }
            val msgImageUrl = message.imageUrl?.trim()?.takeIf { it.isNotEmpty() }
            if (text.isEmpty() && msgDescription.isEmpty() && msgImageId == null && msgImageUrl == null) {
                return@mapNotNull null
            }
            StudyPlayChatMessage(
                speaker = message.speaker,
                text = text,
                description = msgDescription,
                imageId = msgImageId,
                imageUrl = msgImageUrl,
            )
        }
        StudyPlayScenario(
            id = scenario.id.trim().ifEmpty { imageId.orEmpty() }.ifEmpty { return@mapNotNull null },
            description = description,
            openingLine = opening,
            imageId = imageId,
            imageUrl = imageUrl,
            messages = messages,
        )
    }
    return StudySessionResponse(
        text = sourceText,
        textLanguageTag = Language.normalizeContentTag(textLanguageTag),
        sentences = sentences,
        characters = cast,
        playScenarios = play,
    )
}

internal fun StudySentence.normalizedDissected(expectedTokens: List<String>): StudySentence {
    val sentenceText = text.trim().takeIf { it.isNotEmpty() }
        ?: throw IllegalArgumentException("Dissected sentence text must not be blank")
    require(expectedTokens.isNotEmpty()) { "Expected token list must not be empty" }

    val byText = tokens
        .mapNotNull { token ->
            val tokenText = token.text.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
            tokenText to token
        }
        .groupBy({ it.first }, { it.second })
        .mapValues { (_, group) -> group.toMutableList() }

    val aligned = expectedTokens.map { expectedText ->
        val match = byText[expectedText]?.removeFirstOrNull()
            ?: throw IllegalArgumentException(
                "Dissected tokens must match skeleton order and text (missing \"$expectedText\")",
            )
        val cleaned = StudyToken(
            text = expectedText,
            status = StudyTokenStatus.READY,
            literalMeaning = match.literalMeaning.trim(),
            register = match.register.trim(),
            contextualMeaning = match.contextualMeaning.trim(),
            nearSynonyms = match.nearSynonyms.mapNotNull { synonym ->
                val synonymText = synonym.text.trim().takeIf(String::isNotEmpty) ?: return@mapNotNull null
                synonym.copy(
                    text = synonymText,
                    translation = synonym.translation.trim(),
                    difference = synonym.difference.trim(),
                )
            }.distinctBy(StudyNearSynonym::text),
            situations = match.situations.map(String::trim).filter(String::isNotEmpty).distinct(),
            exampleSentences = match.exampleSentences.mapNotNull { example ->
                val exampleText = example.text.trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                StudyExampleSentence(
                    text = exampleText,
                    translation = example.translation.trim(),
                )
            },
            imageId = match.imageId?.trim()?.takeIf { it.isNotEmpty() },
            imageUrl = match.imageUrl?.trim()?.takeIf { it.isNotEmpty() },
        )
        if (looksLikePunctuationOnly(expectedText) || !cleaned.hasDissectionContent()) {
            cleaned.copy(
                status = StudyTokenStatus.PLAIN,
                literalMeaning = "",
                register = "",
                contextualMeaning = "",
                nearSynonyms = emptyList(),
                situations = emptyList(),
                exampleSentences = emptyList(),
                imageId = null,
                imageUrl = null,
            )
        } else {
            cleaned.copy(status = StudyTokenStatus.READY)
        }
    }

    // Strict order equality: regenerated token texts must equal expected list exactly.
    require(aligned.map { it.text } == expectedTokens) {
        "Dissected tokens must match skeleton order and text"
    }

    return StudySentence(text = sentenceText, tokens = aligned, translation = translation.trim())
}

private fun isPlaceholderGrammarNote(note: String): Boolean =
    note.trim().trimEnd('.', '。').trim().equals("Phrase structure", ignoreCase = true)

private fun StudyToken.hasDissectionContent(): Boolean =
    literalMeaning.isNotBlank() ||
            contextualMeaning.isNotBlank() ||
            register.isNotBlank() ||
            nearSynonyms.isNotEmpty() ||
            situations.isNotEmpty() ||
            exampleSentences.isNotEmpty()

/** Heuristic for pure punctuation / symbols when the model omits an explicit plain flag. */
internal fun looksLikePunctuationOnly(text: String): Boolean {
    if (text.isEmpty()) return false
    return text.all { ch ->
        ch.isWhitespace() || (!ch.isLetterOrDigit() && ch.category != CharCategory.OTHER_LETTER)
    }
}

/** Drops source-language sentence/word copies so they cannot leak into the image prompt. */
internal fun sanitizeIntendedScene(scene: String, forbidden: List<String>): String {
    var cleaned = scene.trim()
    forbidden
        .map { it.trim() }
        .filter { it.length >= 2 }
        .sortedByDescending { it.length }
        .forEach { needle ->
            cleaned = cleaned.replace(needle, " ", ignoreCase = true)
        }
    return cleaned.replace(Regex("\\s+"), " ").trim()
}

internal fun looksPrimarilyEnglish(text: String): Boolean {
    val letters = text.filter { it.isLetter() }
    if (letters.isEmpty()) return false
    return letters.all { it in 'A'..'Z' || it in 'a'..'z' }
}

/** English movie-still fallback that never quotes the source sentence or word. */
internal fun fallbackIntendedScene(
    contextualMeaning: String = "",
    exampleTranslation: String = "",
): String {
    val visualIntent = listOf(exampleTranslation, contextualMeaning)
        .map { it.trim() }
        .firstOrNull { it.isNotEmpty() && looksPrimarilyEnglish(it) }
    return if (visualIntent != null) {
        "A cinematic movie still of $visualIntent, with clear emotion, natural body language, rich everyday environment, and dramatic natural lighting."
    } else {
        "A vivid cinematic everyday moment with clear character emotion, natural body language, rich environmental detail, and warm movie-still lighting."
    }
}

/**
 * Builds a strictly instrumental background-music prompt for `fun-music-v1`
 * tailored to the scene's environment, time of day, weather, custom terrain/architecture,
 * and target-language cultural instrumentation — explicitly assigning the lead melody to
 * instruments and scrubbing vocal/song/lyric triggers so the model never adds singing.
 */
internal fun comprehendSceneMusicPrompt(
    world: StudyComprehendWorld,
    scene: StudyComprehendScene,
    textLanguageTag: String,
): String {
    val environmentMood = when (scene.environment) {
        StudyComprehendEnvironment.INDOOR -> "intimate indoor room acoustics, warm resonant chamber ambiance"
        StudyComprehendEnvironment.OUTDOOR -> "open-air scenic landscape atmosphere, spacious natural depth"
    }
    val timeMood = when (scene.timeOfDay) {
        StudyComprehendTimeOfDay.MORNING -> "gentle morning dawn awakening, fresh hopeful instrumental theme, unhurried tempo"
        StudyComprehendTimeOfDay.DAYTIME -> "warm sunlit daytime flow, pleasant steady exploratory rhythm"
        StudyComprehendTimeOfDay.EVENING -> "golden-hour twilight warmth, reflective sunset nostalgia, relaxed moderato tempo"
        StudyComprehendTimeOfDay.NIGHT -> "serene moonlit night calm, quiet nocturnal mystery, slow tranquil adagio tempo"
    }
    val weatherMood = when (scene.weather) {
        StudyComprehendWeather.SUNNY -> "bright clear-sky warmth and sparkling harmonic overtones"
        StudyComprehendWeather.CLOUDY -> "soft overcast contemplation, mellow muted tones"
        StudyComprehendWeather.RAINY -> "cozy rain-kissed mood, delicate droplet-like pizzicato and Rhodes/harp"
        StudyComprehendWeather.DUSTY -> "earthy sun-baked textures, warm acoustic plucked strings and soft hand percussion"
        StudyComprehendWeather.HOT -> "shimmering warm summer air, languid relaxed groove"
        StudyComprehendWeather.COLD -> "crisp winter air, delicate crystalline bells and warm legato strings"
        StudyComprehendWeather.MISTY -> "ethereal misty atmosphere, floating ambient pads and breathy woodwinds"
        StudyComprehendWeather.SNOWY -> "hushed snowfall serenity, soft celesta, felt piano, and tender strings"
        StudyComprehendWeather.BREEZY -> "light airy breeze, graceful flute and flowing acoustic arpeggios"
    }
    val instrumentPalette = when (Language.fromTag(textLanguageTag).tag) {
        "vi" -> "lead melody on solo Vietnamese bamboo flute and plucked dan tranh zither, accompanied by warm acoustic guitar and soft chamber strings"
        "zh" -> "lead melody on solo guzheng zither and dizi bamboo flute, accompanied by soft erhu phrasing and warm chamber strings"
        "ja" -> "lead melody on solo koto and airy shakuhachi flute, accompanied by felt piano and lush chamber strings"
        "ko" -> "lead melody on expressive gayageum zither and soft daegeum flute, accompanied by warm piano and acoustic strings"
        "ru" -> "lead melody on solo cello and expressive woodwinds, accompanied by gentle acoustic guitar, warm classical strings, and soft piano"
        else -> "lead melody on felt piano and expressive woodwinds, accompanied by warm acoustic guitar and gentle chamber strings"
    }
    val customHint = scene.musicPrompt.trim()
        .takeIf { it.isNotEmpty() && looksMostlyAscii(it) }
        ?.let(::sanitizeInstrumentalMusicHint)
        ?.takeIf { it.isNotEmpty() }
    val sceneSummary = scene.description.trim()
        .takeIf { it.isNotEmpty() && looksMostlyAscii(it) }
        ?.let(::sanitizeInstrumentalMusicHint)
        ?.takeIf { it.isNotEmpty() }
    val settingSummary = world.setting.trim()
        .takeIf { it.isNotEmpty() && looksMostlyAscii(it) }
        ?.let(::sanitizeInstrumentalMusicHint)
        ?.takeIf { it.isNotEmpty() }

    return buildString {
        append("Purely instrumental background music (纯音乐, 纯器乐演奏, 无人声, 无歌词, 无伴唱), strictly 100% instrumental only — no vocals, no lyrics, no singing, no humming, no choir, no spoken word, no human voice. Seamless atmospheric exploration soundtrack. ")
        if (customHint != null) {
            append("Musical arrangement: ").append(customHint.trimEnd('.')).append(". ")
        }
        if (sceneSummary != null) {
            append("Ambient scene mood (instrumental score only, do not write lyrics): ").append(sceneSummary.trimEnd('.')).append(". ")
        } else if (settingSummary != null) {
            append("Ambient world mood (instrumental score only, do not write lyrics): ").append(settingSummary.trimEnd('.')).append(". ")
        }
        append("Mood: ").append(environmentMood).append("; ").append(timeMood).append("; ").append(weatherMood).append(". ")
        append("Instrumentation: ").append(instrumentPalette).append(". ")
        append("Instruments only, zero vocals, 无歌词无人声纯音乐.")
    }.replace(Regex("\\s+"), " ").trim().take(1_100)
}

private val lyricStructureTagRegex = Regex("\\[(?:intro|verse|chorus|bridge|outro|pre-chorus|hook)[^\\]]*]", RegexOption.IGNORE_CASE)
private val unnegatedVocalTriggerRegex = Regex(
    "(?<!\\b(?:no|without|zero|non|free\\s+of)\\s)\\b(?:songs?|ballads?|lullab(?:y|ies)|vocals?|vocalists?|sing(?:ing|ers?)?|sung|choirs?|chants?|chanting|hum(?:ming)?|voices?|lyrics?|lyrical|rap(?:ping)?|opera|arias?|a\\s*cappella|spoken\\s*words?)\\b",
    RegexOption.IGNORE_CASE,
)

internal fun sanitizeInstrumentalMusicHint(raw: String): String =
    raw
        .replace(lyricStructureTagRegex, " ")
        .replace(unnegatedVocalTriggerRegex, "instrumental piece")
        .replace(Regex("(?:instrumental piece\\s*)+", RegexOption.IGNORE_CASE), "instrumental piece ")
        .replace(Regex("\\s+"), " ")
        .trim()

private fun looksMostlyAscii(text: String): Boolean {
    val letters = text.filter { it.isLetter() }
    if (letters.isEmpty()) return false
    val latinCount = letters.count { it in 'A'..'Z' || it in 'a'..'z' }
    return latinCount.toDouble() / letters.length.toDouble() >= 0.75
}
