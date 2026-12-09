package apap.oneverandah.chat

import apap.oneverandah.api.STUDY_MESH_SCHEMA_VERSION
import apap.oneverandah.api.StudyBuildElement
import apap.oneverandah.api.StudyBuildElementKind
import apap.oneverandah.api.StudyBuildState
import apap.oneverandah.api.StudyBuildStatus
import apap.oneverandah.api.StudyMeshChunk
import apap.oneverandah.api.StudyMeshEngine
import apap.oneverandah.api.StudyMeshExpandRequest
import apap.oneverandah.api.StudyMeshExtractRequest
import apap.oneverandah.api.StudyMeshExtractResult
import apap.oneverandah.api.StudyMeshGlossHints
import apap.oneverandah.api.StudyMeshGlossPattern
import apap.oneverandah.api.StudyMeshGrammarCard
import apap.oneverandah.api.StudyMeshGrammarRequest
import apap.oneverandah.api.StudyMeshMood
import apap.oneverandah.api.StudyMeshParadigm
import apap.oneverandah.api.StudyMeshParadigmRequest
import apap.oneverandah.api.StudyMeshParadigmResult
import apap.oneverandah.api.StudyMeshRealization
import apap.oneverandah.api.StudyMeshRole
import apap.oneverandah.api.StudyMeshSeed
import apap.oneverandah.api.StudyMeshSlots
import apap.oneverandah.api.StudyMeshValidateRequest
import apap.oneverandah.api.StudyMeshWord
import apap.oneverandah.api.StudyMeshWordSource
import apap.oneverandah.api.StudyMeshWorld
import apap.oneverandah.api.StudySentence
import apap.oneverandah.api.studyMeshHoleOf
import apap.oneverandah.api.studyMeshStateKey
import apap.oneverandah.api.StudySessionResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class StudyMeshBuildTest {
    private val sentence = "I want the book."

    private val studyWords = listOf(
        StudyMeshWord("w-i", "I", gloss = "je", role = StudyMeshRole.SUBJECT, source = StudyMeshWordSource.STUDY_TEXT),
        StudyMeshWord(
            "w-want",
            "want",
            gloss = "vouloir",
            role = StudyMeshRole.VERB,
            source = StudyMeshWordSource.STUDY_TEXT,
            transitive = true,
        ),
        StudyMeshWord("w-book", "the book", gloss = "le livre", role = StudyMeshRole.OBJECT, source = StudyMeshWordSource.STUDY_TEXT),
        StudyMeshWord("w-dot", ".", gloss = ".", role = StudyMeshRole.PUNCT, source = StudyMeshWordSource.STUDY_TEXT),
    )

    private val seed = StudyMeshSeed(
        id = "mesh-seed-0",
        raw = sentence,
        gloss = "Je veux le livre.",
        sentenceIndex = 0,
        slots = StudyMeshSlots(subject = "w-i", verb = "w-want", objectSlot = "w-book"),
        chunks = listOf(
            StudyMeshChunk("I", role = StudyMeshRole.SUBJECT, wordId = "w-i", spaceAfter = true),
            StudyMeshChunk("want", role = StudyMeshRole.VERB, wordId = "w-want", spaceAfter = true),
            StudyMeshChunk("the book", role = StudyMeshRole.OBJECT, wordId = "w-book"),
            StudyMeshChunk(".", role = StudyMeshRole.PUNCT, wordId = "w-dot"),
        ),
    )

    private val extractCells = listOf(
        StudyMeshRealization("{v}"),
        StudyMeshRealization("do not {v}", neg = true),
    )

    private fun extractResult(inflects: Boolean = true) = StudyMeshExtractResult(
        seeds = listOf(seed),
        words = studyWords,
        realizations = extractCells,
        glossHints = StudyMeshGlossHints(moods = mapOf("past" to "au passé"), neg = "ne pas"),
        inflects = inflects,
    )

    private val paradigmCells = listOf(
        StudyMeshRealization("{v}ed", mood = StudyMeshMood.PAST, neg = false),
        StudyMeshRealization("did not {v}", mood = StudyMeshMood.PAST, neg = true),
        StudyMeshRealization("will {v}", mood = StudyMeshMood.WILL, neg = false),
        StudyMeshRealization("will not {v}", mood = StudyMeshMood.WILL, neg = true),
        StudyMeshRealization("{clause}, please", soft = true),
    )

    private val paradigmResult = StudyMeshParadigmResult(
        paradigm = StudyMeshParadigm(
            realizations = paradigmCells,
            glossCells = listOf(
                StudyMeshRealization("{v}"),
                StudyMeshRealization("ne {v} pas", neg = true),
            ),
            punctuation = ".",
            glossPatterns = listOf(StudyMeshGlossPattern("[{subject} ]{verb}[ {object}].")),
        ),
        glossHints = StudyMeshGlossHints(pattern = "[{subject} ]{verb}[ {object}]."),
    )

    private val russianSentence = "Я хочу книгу."

    private val russianWords = listOf(
        StudyMeshWord("w-ya", "Я", gloss = "je", role = StudyMeshRole.SUBJECT, source = StudyMeshWordSource.STUDY_TEXT),
        StudyMeshWord(
            "w-khotet",
            "хотеть",
            gloss = "vouloir",
            role = StudyMeshRole.VERB,
            source = StudyMeshWordSource.STUDY_TEXT,
            transitive = true,
        ),
        StudyMeshWord("w-kniga", "книгу", gloss = "le livre", role = StudyMeshRole.OBJECT, source = StudyMeshWordSource.STUDY_TEXT),
        StudyMeshWord("w-ru-dot", ".", gloss = ".", role = StudyMeshRole.PUNCT, source = StudyMeshWordSource.STUDY_TEXT),
    )

    private val russianCells = listOf(
        StudyMeshRealization("хочу", wordId = "w-khotet", mood = StudyMeshMood.PRESENT, neg = false),
        StudyMeshRealization("не {v}", neg = true),
    )

    private fun russianResult(cells: List<StudyMeshRealization> = russianCells) = StudyMeshExtractResult(
        seeds = listOf(StudyMeshSeed(
            id = "mesh-seed-0",
            raw = russianSentence,
            gloss = "Je veux le livre.",
            sentenceIndex = 0,
            slots = StudyMeshSlots(subject = "w-ya", verb = "w-khotet", objectSlot = "w-kniga"),
            chunks = listOf(
                StudyMeshChunk("Я", role = StudyMeshRole.SUBJECT, wordId = "w-ya", spaceAfter = true),
                StudyMeshChunk("хочу", role = StudyMeshRole.VERB, wordId = "w-khotet", spaceAfter = true),
                StudyMeshChunk("книгу", role = StudyMeshRole.OBJECT, wordId = "w-kniga"),
                StudyMeshChunk(".", role = StudyMeshRole.PUNCT, wordId = "w-ru-dot"),
            ),
        )),
        words = russianWords,
        realizations = cells,
    )

    private val russianParadigm = StudyMeshParadigmResult(
        paradigm = StudyMeshParadigm(
            realizations = listOf(
                StudyMeshRealization("{v}у", mood = StudyMeshMood.PRESENT, neg = false),
                StudyMeshRealization("не {v}", neg = true),
            ),
            glossCells = listOf(StudyMeshRealization("{v}")),
            punctuation = ".",
            glossPatterns = listOf(StudyMeshGlossPattern("[{subject} ]{verb}[ {object}].")),
        ),
    )

    private val verblessSentence = "Trois fleurs."

    private val verblessWords = listOf(
        StudyMeshWord(
            "w-fleurs",
            "Trois fleurs",
            gloss = "trois fleurs",
            role = StudyMeshRole.SUBJECT,
            source = StudyMeshWordSource.STUDY_TEXT,
        ),
        StudyMeshWord("w-fr-dot", ".", gloss = ".", role = StudyMeshRole.PUNCT, source = StudyMeshWordSource.STUDY_TEXT),
    )

    private val verblessResult = StudyMeshExtractResult(
        seeds = listOf(StudyMeshSeed(
            id = "mesh-seed-0",
            raw = verblessSentence,
            gloss = "Trois fleurs.",
            sentenceIndex = 0,
            slots = StudyMeshSlots(subject = "w-fleurs", verb = ""),
            chunks = listOf(
                StudyMeshChunk("Trois fleurs", role = StudyMeshRole.SUBJECT, wordId = "w-fleurs"),
                StudyMeshChunk(".", role = StudyMeshRole.PUNCT, wordId = "w-fr-dot"),
            ),
        )),
        words = verblessWords,
        realizations = emptyList(),
    )

    private val verblessParadigm = StudyMeshParadigmResult(
        paradigm = StudyMeshParadigm(punctuation = "."),
    )

    private val generatedWord = StudyMeshWord(
        "gen-letter",
        "the letter",
        gloss = "la lettre",
        role = StudyMeshRole.OBJECT,
        source = StudyMeshWordSource.GENERATED,
    )

    private class Harness(
        val inflects: Boolean = true,
        var grammarFailure: (() -> Unit)? = null,
        var paradigmFailure: (() -> Unit)? = null,
        var extractOverride: StudyMeshExtractResult? = null,
        var paradigmOverride: StudyMeshParadigmResult? = null,
        val extractByIndex: Map<Int, StudyMeshExtractResult> = emptyMap(),
        val extractBySentence: Map<String, StudyMeshExtractResult> = emptyMap(),
        var splitOverride: List<String> = emptyList(),
        var splitFailure: (() -> Unit)? = null,
    ) {
        val extractCalls = mutableListOf<StudyMeshExtractRequest>()
        val splitCalls = mutableListOf<StudyMeshExtractRequest>()
        val expandCalls = mutableListOf<StudyMeshExpandRequest>()
        val paradigmCalls = mutableListOf<StudyMeshParadigmRequest>()
        val grammarCalls = mutableListOf<StudyMeshGrammarRequest>()
        val validateCalls = mutableListOf<StudyMeshValidateRequest>()
        lateinit var store: StudySessionStore
        lateinit var service: StudyService
        lateinit var tasks: StudyBuildTasks
        lateinit var planner: StudyBuildPlanner
    }

    private suspend fun harness(
        inflects: Boolean = true,
        grammarFailure: (() -> Unit)? = null,
        paradigmFailure: (() -> Unit)? = null,
        extractOverride: StudyMeshExtractResult? = null,
        paradigmOverride: StudyMeshParadigmResult? = null,
        initialWorld: StudyMeshWorld? = null,
        sessionId: String = "mesh-build",
        sentences: List<String> = listOf(sentence),
        extractByIndex: Map<Int, StudyMeshExtractResult> = emptyMap(),
        extractBySentence: Map<String, StudyMeshExtractResult> = emptyMap(),
        splitOverride: List<String> = emptyList(),
        splitFailure: (() -> Unit)? = null,
    ): Harness {
        val harness = Harness(
            inflects, grammarFailure, paradigmFailure, extractOverride, paradigmOverride,
            extractByIndex, extractBySentence, splitOverride, splitFailure,
        )
        val text = sentences.joinToString(" ")
        val repository = InMemoryStudySessionsRepository()
        val store = StudySessionStore(repository)
        val ai = object : StudyAiClient by FakeStudyAiClient() {
            override suspend fun extractStudyMesh(request: StudyMeshExtractRequest): StudyMeshExtractResult {
                harness.extractCalls += request
                return harness.extractBySentence[request.sentence]
                    ?: harness.extractByIndex[request.sentenceIndex]
                    ?: harness.extractOverride
                    ?: extractResult(harness.inflects)
            }

            override suspend fun splitStudyMeshClauses(request: StudyMeshExtractRequest): List<String> {
                harness.splitCalls += request
                harness.splitFailure?.invoke()
                return harness.splitOverride
            }

            override suspend fun expandStudyMeshLexicon(request: StudyMeshExpandRequest): List<StudyMeshWord> {
                harness.expandCalls += request
                return listOf(generatedWord)
            }

            override suspend fun generateStudyMeshParadigm(request: StudyMeshParadigmRequest): StudyMeshParadigmResult {
                harness.paradigmCalls += request
                harness.paradigmFailure?.invoke()
                return harness.paradigmOverride ?: paradigmResult
            }

            override suspend fun generateStudyMeshGrammar(request: StudyMeshGrammarRequest): List<StudyMeshGrammarCard> {
                harness.grammarCalls += request
                harness.grammarFailure?.invoke()
                return request.words.map { word ->
                    StudyMeshGrammarCard(
                        wordId = word.id,
                        note = "Past tense changes the verb form.",
                        realizations = if (harness.inflects) {
                            listOf(StudyMeshRealization("wanted", mood = StudyMeshMood.PAST, neg = false))
                        } else {
                            emptyList()
                        },
                        glossCells = listOf(
                            StudyMeshRealization("{v}"),
                            StudyMeshRealization("voulu", mood = StudyMeshMood.PAST),
                        ),
                    )
                }
            }

            override suspend fun validateStudyMeshSentences(request: StudyMeshValidateRequest): List<String> {
                harness.validateCalls += request
                return request.sentences.take(2)
            }
        }
        val deviceService = DeviceService(
            repository = InMemoryDeviceRepository(),
            tokenGenerator = { "mesh-build-token-abcdefghijklmnopqrst" },
        )
        val sessions = StudySessionsService(repository, deviceService)
        val session = StudySessionResponse(
            text = text,
            textLanguageTag = "en",
            sentences = sentences.map { StudySentence(it, emptyList()) },
            meshAttempted = true,
            meshWorld = initialWorld,
        )
        store.create(
            SavedStudySessionRecord(
                id = sessionId,
                deviceTokenHash = "device-hash",
                languageTag = "fr",
                text = text,
                textLanguageTag = "en",
                session = session,
                createdAt = 1,
                updatedAt = 1,
                build = StudyBuildState(status = StudyBuildStatus.BUILDING),
            ),
        )
        harness.store = store
        harness.service = StudyService(ai)
        harness.tasks = StudyBuildTasks(store, harness.service, sessions)
        harness.planner = StudyBuildPlanner()
        return harness
    }

    private fun extractTask(sessionId: String = "mesh-build") =
        StudyBuildTask(sessionId, StudyBuildElement(StudyBuildElementKind.MESH_EXTRACT, sentenceIndex = 0))

    private fun batchTask(kind: StudyBuildElementKind, index: Int = 0, sessionId: String = "mesh-build") =
        StudyBuildTask(sessionId, StudyBuildElement(kind, batchIndex = index))

    private fun paradigmTask(sessionId: String = "mesh-build") =
        StudyBuildTask(sessionId, StudyBuildElement(StudyBuildElementKind.MESH_PARADIGM))

    @Test
    fun `extraction seeds the study sentence verbatim and calls AI once per sentence`() = runBlocking {
        val harness = harness()

        harness.tasks.execute(extractTask())
        harness.tasks.execute(extractTask())

        assertEquals(1, harness.extractCalls.size)
        assertEquals(sentence, harness.extractCalls.single().sentence)
        assertEquals("en", harness.extractCalls.single().textLanguageTag)
        assertEquals("fr", harness.extractCalls.single().languageTag)
        val world = assertNotNull(harness.store.findById("mesh-build")?.session?.meshWorld)
        assertEquals(STUDY_MESH_SCHEMA_VERSION, world.schemaVersion)
        assertEquals(sentence, world.seeds.single().raw)
        assertEquals(studyWords.map { it.id }, world.lexicon.map { it.id })
        assertTrue(world.lexicon.all { it.source == StudyMeshWordSource.STUDY_TEXT })
        assertEquals(extractCells, world.paradigm.realizations)
        assertEquals(sentence, StudyMeshEngine(world).surface(world.seeds.single().slots))
        val saved = assertNotNull(harness.store.findById("mesh-build")).session
        assertTrue(saved.meshAttempted)
        assertEquals(false, saved.meshFailed)
    }

    @Test
    fun `every study sentence keeps its own seed when the model reuses one seed id`() = runBlocking {
        val second = "I want the pen."
        val secondResult = extractResult().let { result ->
            val base = result.seeds.single()
            result.copy(
                seeds = listOf(base.copy(
                    raw = second,
                    sentenceIndex = 1,
                    slots = base.slots.copy(objectSlot = "w-pen"),
                    chunks = base.chunks.map {
                        if (it.wordId == "w-book") it.copy(text = "the pen", wordId = "w-pen") else it
                    },
                )),
                words = result.words.map {
                    if (it.id == "w-book") it.copy(id = "w-pen", surface = "the pen", gloss = "le stylo") else it
                },
            )
        }
        val harness = harness(
            sentences = listOf(sentence, second),
            extractByIndex = mapOf(1 to secondResult),
        )

        harness.tasks.execute(extractTask())
        harness.tasks.execute(
            StudyBuildTask("mesh-build", StudyBuildElement(StudyBuildElementKind.MESH_EXTRACT, sentenceIndex = 1)),
        )

        val world = assertNotNull(harness.store.findById("mesh-build")?.session?.meshWorld)
        assertEquals(listOf(sentence, second), world.seeds.map { it.raw })
        assertEquals(listOf(0, 1), world.seeds.map { it.sentenceIndex })
        assertEquals(2, world.seeds.map { it.id }.distinct().size)
        world.seeds.forEach { seed -> assertEquals(seed.raw, StudyMeshEngine(world).surface(seed.slots)) }
    }

    @Test
    fun `extraction rejects a verb surface that is not the citation form`() = runBlocking {
        val inflected = extractResult().let { result ->
            result.copy(words = result.words.map { if (it.id == "w-want") it.copy(surface = "wanted") else it })
        }
        val harness = harness(extractOverride = inflected)

        val failure = assertFailsWith<IllegalArgumentException> { harness.tasks.execute(extractTask()) }

        assertTrue(failure.message.orEmpty().contains("citation form"), failure.message.orEmpty())
        val saved = assertNotNull(harness.store.findById("mesh-build")).session
        assertEquals(null, saved.meshWorld)
        assertTrue(saved.meshFailed)
    }

    @Test
    fun `cells that cannot rebuild the sentence fall back to a display-only seed`() = runBlocking {
        val harness = harness(extractOverride = extractResult().copy(realizations = listOf(StudyMeshRealization("{v}ed"))))

        harness.tasks.execute(extractTask())

        val world = assertNotNull(harness.store.findById("mesh-build")?.session?.meshWorld)
        val seed = world.seeds.single()
        assertTrue(seed.embedded)
        assertEquals(sentence, seed.raw)
        assertEquals(sentence, StudyMeshEngine(world).surface(seed.slots))
        assertTrue(world.paradigm.realizations.isEmpty())
        assertTrue(StudyMeshEngine(world).getTweaks(seed.slots).isEmpty())
    }

    private fun wantSpanResult(span: String) = StudyMeshExtractResult(
        seeds = listOf(StudyMeshSeed(
            id = "mesh-seed-0",
            raw = span,
            gloss = "Je veux.",
            sentenceIndex = 0,
            slots = StudyMeshSlots(subject = "w-i", verb = "w-want"),
            chunks = listOf(
                StudyMeshChunk("I", role = StudyMeshRole.SUBJECT, wordId = "w-i", spaceAfter = true),
                StudyMeshChunk("want", role = StudyMeshRole.VERB, wordId = "w-want"),
            ),
        )),
        words = listOf(
            StudyMeshWord("w-i", "I", gloss = "je", role = StudyMeshRole.SUBJECT, source = StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("w-want", "want", gloss = "vouloir", role = StudyMeshRole.VERB, source = StudyMeshWordSource.STUDY_TEXT, transitive = true),
        ),
        realizations = listOf(StudyMeshRealization("{v}")),
    )

    // Each independent sub-extraction carries its own label word id, so sibling labels keep distinct state
    // keys and the engine's first-wins seed lookup never collapses one clause onto another.
    private fun labelSpanResult(span: String, labelId: String = "w-label") = StudyMeshExtractResult(
        seeds = listOf(StudyMeshSeed(
            id = "mesh-seed-0",
            raw = span,
            gloss = "",
            sentenceIndex = 0,
            slots = StudyMeshSlots(subject = labelId, verb = ""),
            chunks = listOf(StudyMeshChunk(span, role = StudyMeshRole.SUBJECT, wordId = labelId)),
        )),
        words = listOf(StudyMeshWord(labelId, span, gloss = "", role = StudyMeshRole.SUBJECT, source = StudyMeshWordSource.STUDY_TEXT)),
        realizations = emptyList(),
    )

    @Test
    fun `a run-on that cannot compose is split into one playable seed per clause`() = runBlocking {
        val wantSpan = "I want"
        val bookSpan = "the book."
        val harness = harness(
            extractOverride = extractResult().copy(realizations = listOf(StudyMeshRealization("{v}ed"))),
            extractBySentence = mapOf(wantSpan to wantSpanResult(wantSpan), bookSpan to labelSpanResult(bookSpan)),
            splitOverride = listOf(wantSpan, bookSpan),
        )

        harness.tasks.execute(extractTask())

        val world = assertNotNull(harness.store.findById("mesh-build")?.session?.meshWorld)
        assertEquals(listOf("mesh-seed-0", "mesh-seed-0-c2"), world.seeds.map { it.id })
        assertEquals(listOf(wantSpan, bookSpan), world.seeds.map { it.raw })
        assertTrue(world.seeds.all { it.sentenceIndex == 0 })
        assertTrue(world.seeds.none { it.embedded }, "every clause seed stays playable")
        assertEquals(1, harness.splitCalls.size)
        assertEquals(3, harness.extractCalls.size)
        assertEquals(listOf(StudyMeshRealization("{v}")), world.paradigm.realizations)
        val engine = StudyMeshEngine(world)
        world.seeds.forEach { assertEquals(it.raw, engine.surface(it.slots)) }
        assertEquals(false, assertNotNull(harness.store.findById("mesh-build")).session.meshFailed)
    }

    @Test
    fun `a split whose spans are not verbatim falls back to a display-only seed`() = runBlocking {
        val harness = harness(
            extractOverride = extractResult().copy(realizations = listOf(StudyMeshRealization("{v}ed"))),
            splitOverride = listOf("I want", "the pen."),
        )

        harness.tasks.execute(extractTask())

        val world = assertNotNull(harness.store.findById("mesh-build")?.session?.meshWorld)
        val seed = world.seeds.single()
        assertTrue(seed.embedded)
        assertEquals(sentence, seed.raw)
        assertEquals(1, harness.splitCalls.size, "the split was asked once, then its bad spans rejected")
        assertTrue(world.paradigm.realizations.isEmpty())
        assertEquals(sentence, StudyMeshEngine(world).surface(seed.slots))
    }

    @Test
    fun `an embedded seed that still composes is kept display-only without a split call`() = runBlocking {
        val embedded = extractResult().let { it.copy(seeds = listOf(it.seeds.single().copy(embedded = true))) }
        val harness = harness(extractOverride = embedded)

        harness.tasks.execute(extractTask())

        val world = assertNotNull(harness.store.findById("mesh-build")?.session?.meshWorld)
        val seed = world.seeds.single()
        assertTrue(seed.embedded)
        assertEquals(sentence, seed.raw)
        assertTrue(harness.splitCalls.isEmpty(), "a seed that composes never triggers a split")
        assertEquals(extractCells, world.paradigm.realizations, "cells that composed are retained")
        assertEquals(sentence, StudyMeshEngine(world).surface(seed.slots))
        assertTrue(StudyMeshEngine(world).getTweaks(seed.slots).isEmpty())
    }

    @Test
    fun `a clause that cannot be extracted stays display-only beside its playable siblings`() = runBlocking {
        val wantSpan = "I want"
        val bookSpan = "the book."
        val badBook = labelSpanResult(bookSpan).let { result ->
            result.copy(
                seeds = listOf(result.seeds.single().copy(chunks = listOf(StudyMeshChunk("the pen", role = StudyMeshRole.SUBJECT, wordId = "w-label")))),
                words = listOf(StudyMeshWord("w-label", "the pen", gloss = "", role = StudyMeshRole.SUBJECT, source = StudyMeshWordSource.STUDY_TEXT)),
            )
        }
        val harness = harness(
            extractOverride = extractResult().copy(realizations = listOf(StudyMeshRealization("{v}ed"))),
            extractBySentence = mapOf(wantSpan to wantSpanResult(wantSpan), bookSpan to badBook),
            splitOverride = listOf(wantSpan, bookSpan),
        )

        harness.tasks.execute(extractTask())

        val world = assertNotNull(harness.store.findById("mesh-build")?.session?.meshWorld)
        assertEquals(2, world.seeds.size)
        val playable = world.seeds[0]
        val fallback = world.seeds[1]
        assertEquals(wantSpan, playable.raw)
        assertFalse(playable.embedded)
        assertEquals("mesh-seed-0-c2", fallback.id)
        assertEquals(bookSpan, fallback.raw)
        assertTrue(fallback.embedded)
        assertEquals("mesh-seed-0-c2-label", fallback.slots.subject)
        assertEquals("", fallback.slots.verb)
        assertTrue(world.lexicon.any { it.id == "mesh-seed-0-c2-label" && it.surface == bookSpan })
        val engine = StudyMeshEngine(world)
        world.seeds.forEach { assertEquals(it.raw, engine.surface(it.slots)) }
    }

    @Test
    fun `clause seeds are checkpointed once and a re-run does not split again`() = runBlocking {
        val wantSpan = "I want"
        val bookSpan = "the book."
        val harness = harness(
            extractOverride = extractResult().copy(realizations = listOf(StudyMeshRealization("{v}ed"))),
            extractBySentence = mapOf(wantSpan to wantSpanResult(wantSpan), bookSpan to labelSpanResult(bookSpan)),
            splitOverride = listOf(wantSpan, bookSpan),
        )

        harness.tasks.execute(extractTask())
        harness.tasks.execute(extractTask())

        assertEquals(3, harness.extractCalls.size, "the second run is a no-op")
        assertEquals(1, harness.splitCalls.size)
        val world = assertNotNull(harness.store.findById("mesh-build")?.session?.meshWorld)
        assertEquals(listOf(wantSpan, bookSpan), world.seeds.map { it.raw })
    }

    @Test
    fun `the reported Burmese run-on splits into playable clause seeds instead of failing`() = runBlocking {
        val runOn = "အခုချိန်မှာ တစ်ယောက်”ကအဆင်ပြေလားလာမေးရင် ဖက်ငိုမိမှာ ငိုချင်လို့တော့မဟုတ်ဘူး ဖက်ချင်လို့😭"
        val clause1 = "အခုချိန်မှာ တစ်ယောက်”ကအဆင်ပြေလားလာမေးရင်"
        val clause2 = "ဖက်ငိုမိမှာ"
        val clause3 = "ငိုချင်လို့တော့မဟုတ်ဘူး ဖက်ချင်လို့"
        // The whole run-on reproduces verbatim in chunks, but a mutating verb cell makes the slot
        // layer compose a different surface, so the compose guard fails and the splitter is asked.
        val subjectSurface = "အခုချိန်မှာ တစ်ယောက်”ကအဆင်ပြေလားလာမေးရင် ဖက်"
        val top = StudyMeshExtractResult(
            seeds = listOf(StudyMeshSeed(
                id = "mesh-seed-0",
                raw = runOn,
                gloss = "",
                sentenceIndex = 0,
                slots = StudyMeshSlots(subject = "w-sub", verb = "w-verb"),
                chunks = listOf(
                    StudyMeshChunk(subjectSurface, role = StudyMeshRole.SUBJECT, wordId = "w-sub"),
                    StudyMeshChunk("ငို", role = StudyMeshRole.VERB, wordId = "w-verb"),
                    StudyMeshChunk("မိမှာ ငိုချင်လို့တော့မဟုတ်ဘူး ဖက်ချင်လို့😭", role = StudyMeshRole.PARTICLE),
                ),
            )),
            words = listOf(
                StudyMeshWord("w-sub", subjectSurface, gloss = "", role = StudyMeshRole.SUBJECT, source = StudyMeshWordSource.STUDY_TEXT),
                StudyMeshWord("w-verb", "ငို", gloss = "", role = StudyMeshRole.VERB, source = StudyMeshWordSource.STUDY_TEXT),
            ),
            realizations = listOf(StudyMeshRealization("{v}တယ်")),
        )
        val harness = harness(
            sentences = listOf(runOn),
            extractOverride = top,
            extractBySentence = mapOf(
                clause1 to labelSpanResult(clause1, "w-l1"),
                clause2 to labelSpanResult(clause2, "w-l2"),
                clause3 to labelSpanResult(clause3, "w-l3"),
            ),
            splitOverride = listOf(clause1, clause2, clause3),
        )

        harness.tasks.execute(extractTask())

        val saved = assertNotNull(harness.store.findById("mesh-build")).session
        assertEquals(false, saved.meshFailed)
        val world = assertNotNull(saved.meshWorld)
        assertEquals(listOf("mesh-seed-0", "mesh-seed-0-c2", "mesh-seed-0-c3"), world.seeds.map { it.id })
        assertEquals(listOf(clause1, clause2, clause3), world.seeds.map { it.raw })
        assertTrue(world.seeds.all { it.sentenceIndex == 0 })
        assertTrue(world.seeds.none { it.embedded }, "the emoji gap and stray quote do not block playable clauses")
        assertEquals(1, harness.splitCalls.size)
        assertEquals(4, harness.extractCalls.size)
        val engine = StudyMeshEngine(world)
        world.seeds.forEach { assertEquals(it.raw, engine.surface(it.slots)) }
        assertTrue(world.seeds.any { engine.getTweaks(it.slots).isNotEmpty() }, "the clause seeds are interactive")
    }

    @Test
    fun `a rejected extraction is re-asked instead of replayed from the cache`() = runBlocking {
        val truncated = extractResult().let { result ->
            result.copy(seeds = listOf(result.seeds.single().copy(chunks = result.seeds.single().chunks.dropLast(1))))
        }
        val harness = harness(extractOverride = truncated)
        val request = StudyMeshExtractRequest(
            text = sentence,
            textLanguageTag = "en",
            languageTag = "fr",
            sentence = "I want\u200B the book.",
            sentenceIndex = 0,
        )

        val failure = assertFailsWith<IllegalArgumentException> { harness.service.extractStudyMesh(request) }
        assertTrue(failure.message.orEmpty().contains("reproduce the study sentence verbatim"), failure.message.orEmpty())
        assertTrue(failure.message.orEmpty().contains("\"I want the book\""), failure.message.orEmpty())
        assertTrue(failure.message.orEmpty().contains("\\u200b"), failure.message.orEmpty())
        assertFailsWith<IllegalArgumentException> { harness.service.extractStudyMesh(request) }
        assertEquals(2, harness.extractCalls.size)

        harness.extractOverride = null
        harness.service.extractStudyMesh(request)
        harness.service.extractStudyMesh(request)
        assertEquals(3, harness.extractCalls.size)
    }

    @Test
    fun `extraction tolerates a zero-width space the model dropped`() = runBlocking {
        val harness = harness()
        val withGlue = "I want\u200B the book."
        val request = StudyMeshExtractRequest(
            text = withGlue,
            textLanguageTag = "en",
            languageTag = "fr",
            sentence = withGlue,
            sentenceIndex = 0,
        )

        val result = harness.service.extractStudyMesh(request)

        assertEquals(1, harness.extractCalls.size)
        assertEquals(withGlue, result.seeds.single().raw)
        assertEquals(listOf(true, true, false, false), result.seeds.single().chunks.map { it.spaceAfter })
    }

    @Test
    fun `a rejected paradigm is re-asked instead of replayed from the cache`() = runBlocking {
        val harness = harness(
            paradigmOverride = StudyMeshParadigmResult(
                paradigm = StudyMeshParadigm(realizations = listOf(StudyMeshRealization("{v}ed", mood = StudyMeshMood.PAST))),
            ),
        )
        val request = StudyMeshParadigmRequest(
            text = sentence,
            textLanguageTag = "en",
            languageTag = "fr",
            seeds = listOf(seed),
            words = studyWords,
        )

        assertFailsWith<IllegalArgumentException> { harness.service.generateStudyMeshParadigm(request) }
        assertFailsWith<IllegalArgumentException> { harness.service.generateStudyMeshParadigm(request) }
        assertEquals(2, harness.paradigmCalls.size)

        harness.paradigmOverride = null
        harness.service.generateStudyMeshParadigm(request)
        harness.service.generateStudyMeshParadigm(request)
        assertEquals(3, harness.paradigmCalls.size)
    }

    @Test
    fun `planner runs extraction before expansion before paradigm before grammar before validation`() = runBlocking {
        val harness = harness()
        val sessionId = "mesh-build"

        suspend fun kinds(): List<StudyBuildElementKind> =
            harness.planner.plan(harness.store.findById(sessionId)!!)
                .map { it.element.kind }
                .filter { it.name.startsWith("MESH") }

        assertEquals(listOf(StudyBuildElementKind.MESH_EXTRACT), kinds())
        harness.tasks.execute(extractTask())
        assertEquals(listOf(StudyBuildElementKind.MESH_LEXICON), kinds())
        harness.tasks.execute(batchTask(StudyBuildElementKind.MESH_LEXICON))
        assertEquals(listOf(StudyBuildElementKind.MESH_PARADIGM), kinds())
        harness.tasks.execute(paradigmTask())
        assertEquals(listOf(StudyBuildElementKind.MESH_GRAMMAR), kinds())
        harness.tasks.execute(batchTask(StudyBuildElementKind.MESH_GRAMMAR))
        assertEquals(listOf(StudyBuildElementKind.MESH_VALIDATE), kinds())
        harness.tasks.execute(StudyBuildTask(sessionId, StudyBuildElement(StudyBuildElementKind.MESH_VALIDATE)))
        assertEquals(emptyList(), kinds())
    }

    @Test
    fun `paradigm is one language-level call that carries every seed and the whole lexicon`() = runBlocking {
        val harness = harness()
        harness.tasks.execute(extractTask())
        harness.tasks.execute(batchTask(StudyBuildElementKind.MESH_LEXICON))

        harness.tasks.execute(paradigmTask())
        harness.tasks.execute(paradigmTask())

        val request = harness.paradigmCalls.single()
        assertEquals(sentence, request.text)
        assertEquals("fr", request.languageTag)
        assertEquals(listOf(seed.id), request.seeds.map { it.id })
        assertEquals(5, request.words.size)
        assertEquals(extractCells, request.realizations)
        val world = assertNotNull(harness.store.findById("mesh-build")?.session?.meshWorld)
        assertTrue(world.paradigmReady)
        assertEquals(extractCells + paradigmCells, world.paradigm.realizations)
        assertEquals(
            "au passé",
            world.glossHints.moods["past"],
            "the paradigm step must not discard extraction gloss hints",
        )
        assertEquals("[{subject} ]{verb}[ {object}].", world.glossHints.pattern)
        val engine = StudyMeshEngine(world)
        val slots = world.seeds.single().slots
        assertEquals("I wanted the book.", engine.surface(slots.copy(mood = StudyMeshMood.PAST)))
        assertEquals("I did not want the book.", engine.surface(slots.copy(mood = StudyMeshMood.PAST, neg = true)))
        assertEquals("I want the book, please.", engine.surface(slots.copy(soft = true)))
    }

    @Test
    fun `paradigm must declare both polarities`() = runBlocking {
        val harness = harness(
            paradigmOverride = StudyMeshParadigmResult(
                paradigm = StudyMeshParadigm(realizations = listOf(StudyMeshRealization("{v}ed", mood = StudyMeshMood.PAST))),
            ),
        )
        harness.tasks.execute(extractTask())
        harness.tasks.execute(batchTask(StudyBuildElementKind.MESH_LEXICON))

        val failure = assertFailsWith<IllegalArgumentException> { harness.tasks.execute(paradigmTask()) }

        assertTrue(failure.message.orEmpty().contains("negative realization"), failure.message.orEmpty())
        val world = assertNotNull(harness.store.findById("mesh-build")?.session?.meshWorld)
        assertEquals(false, world.paradigmReady)
        assertEquals(extractCells, world.paradigm.realizations)
        assertEquals(5, world.lexicon.size)
        assertEquals(false, harness.store.findById("mesh-build")?.session?.meshFailed)
    }

    @Test
    fun `paradigm failure keeps extraction and expansion complete`() = runBlocking {
        val harness = harness(paradigmFailure = { throw IllegalStateException("paradigm provider unavailable") })
        val sessionId = "mesh-build"
        harness.tasks.execute(extractTask())
        harness.tasks.execute(batchTask(StudyBuildElementKind.MESH_LEXICON))

        assertFailsWith<IllegalStateException> { harness.tasks.execute(paradigmTask()) }

        val world = assertNotNull(harness.store.findById(sessionId)?.session?.meshWorld)
        assertEquals(sentence, world.seeds.single().raw)
        assertEquals(5, world.lexicon.size)
        assertEquals(false, world.paradigmReady)
        assertTrue(world.grammar.isEmpty())
        assertEquals(false, harness.store.findById(sessionId)?.session?.meshFailed)

        harness.paradigmFailure = null
        harness.tasks.execute(paradigmTask())

        assertEquals(1, harness.extractCalls.size)
        assertEquals(1, harness.expandCalls.size)
        assertEquals(2, harness.paradigmCalls.size)
        assertTrue(assertNotNull(harness.store.findById(sessionId)?.session?.meshWorld).paradigmReady)
    }

    @Test
    fun `grammar failure keeps extraction and expansion complete and resume re-calls only grammar`() = runBlocking {
        val harness = harness(grammarFailure = { throw IllegalStateException("grammar provider unavailable") })
        val sessionId = "mesh-build"
        harness.tasks.execute(extractTask())
        harness.tasks.execute(batchTask(StudyBuildElementKind.MESH_LEXICON))
        harness.tasks.execute(paradigmTask())

        assertFailsWith<IllegalStateException> {
            harness.tasks.execute(batchTask(StudyBuildElementKind.MESH_GRAMMAR))
        }

        val world = assertNotNull(harness.store.findById(sessionId)?.session?.meshWorld)
        assertEquals(sentence, world.seeds.single().raw)
        assertEquals(5, world.lexicon.size)
        assertEquals(listOf(0), world.expandedBatches)
        assertTrue(world.paradigmReady)
        assertTrue(world.grammar.isEmpty())
        assertEquals(false, harness.store.findById(sessionId)?.session?.meshFailed)
        assertEquals(
            listOf(StudyBuildElementKind.MESH_GRAMMAR),
            harness.planner.plan(harness.store.findById(sessionId)!!)
                .map { it.element.kind }
                .filter { it.name.startsWith("MESH") },
        )

        val failedElement = StudyBuildElement(StudyBuildElementKind.MESH_GRAMMAR, batchIndex = 0)
        val failedRecord = harness.store.update(sessionId, immediate = true) { latest ->
            latest.copy(build = latest.build!!.copy(failed = listOf(failedElement)))
        }!!
        assertEquals(
            listOf(StudyBuildElementKind.MESH_VALIDATE),
            harness.planner.plan(failedRecord).map { it.element.kind }.filter { it.name.startsWith("MESH") },
        )
        val resumable = harness.planner.incompleteMeshElements(failedRecord).filter { it.kind.name.startsWith("MESH") }
        assertTrue(failedElement in resumable)
        assertTrue(resumable.none { it.kind == StudyBuildElementKind.MESH_EXTRACT })
        assertTrue(resumable.none { it.kind == StudyBuildElementKind.MESH_LEXICON })
        assertTrue(resumable.none { it.kind == StudyBuildElementKind.MESH_PARADIGM })

        harness.grammarFailure = null
        harness.tasks.execute(batchTask(StudyBuildElementKind.MESH_GRAMMAR))

        assertEquals(1, harness.extractCalls.size)
        assertEquals(1, harness.expandCalls.size)
        assertEquals(2, harness.grammarCalls.size)
        val resumed = assertNotNull(harness.store.findById(sessionId)?.session?.meshWorld)
        assertEquals(5, resumed.lexicon.size)
        assertEquals(listOf("w-want"), resumed.grammar.map { it.wordId })
        assertTrue(resumed.grammarReady)
    }

    @Test
    fun `cancelling a mesh step preserves earlier checkpoints`() = runBlocking {
        val harness = harness(grammarFailure = { throw CancellationException("session closed") })
        harness.tasks.execute(extractTask())
        harness.tasks.execute(batchTask(StudyBuildElementKind.MESH_LEXICON))
        harness.tasks.execute(paradigmTask())

        assertFailsWith<CancellationException> {
            harness.tasks.execute(batchTask(StudyBuildElementKind.MESH_GRAMMAR))
        }

        val world = assertNotNull(harness.store.findById("mesh-build")?.session?.meshWorld)
        assertEquals(sentence, world.seeds.single().raw)
        assertEquals(5, world.lexicon.size)
        assertEquals(listOf(0), world.expandedBatches)
        assertTrue(world.grammar.isEmpty())
        assertEquals(false, harness.store.findById("mesh-build")?.session?.meshFailed)
    }

    @Test
    fun `isolating languages still receive gloss cards so computed glosses read as sentences`() = runBlocking {
        val harness = harness(inflects = false)
        harness.tasks.execute(extractTask())
        harness.tasks.execute(batchTask(StudyBuildElementKind.MESH_LEXICON))
        harness.tasks.execute(paradigmTask())
        assertEquals(
            listOf(StudyBuildElementKind.MESH_GRAMMAR),
            harness.planner.plan(harness.store.findById("mesh-build")!!)
                .map { it.element.kind }
                .filter { it.name.startsWith("MESH") },
        )

        harness.tasks.execute(batchTask(StudyBuildElementKind.MESH_GRAMMAR))

        assertEquals(1, harness.grammarCalls.size)
        val world = assertNotNull(harness.store.findById("mesh-build")?.session?.meshWorld)
        assertTrue(world.grammarReady)
        assertTrue(world.grammar.single().realizations.isEmpty())
        assertTrue(world.grammar.single().glossCells.isNotEmpty())
    }

    @Test
    fun `validation only asks about computed sentences and never rewrites study text`() = runBlocking {
        val harness = harness()
        harness.tasks.execute(extractTask())
        harness.tasks.execute(batchTask(StudyBuildElementKind.MESH_LEXICON))
        harness.tasks.execute(paradigmTask())
        harness.tasks.execute(batchTask(StudyBuildElementKind.MESH_GRAMMAR))

        harness.tasks.execute(StudyBuildTask("mesh-build", StudyBuildElement(StudyBuildElementKind.MESH_VALIDATE)))
        harness.tasks.execute(StudyBuildTask("mesh-build", StudyBuildElement(StudyBuildElementKind.MESH_VALIDATE)))

        assertEquals(1, harness.validateCalls.size)
        val asked = harness.validateCalls.single().sentences
        assertTrue(asked.isNotEmpty(), "expected computed candidates")
        assertTrue(sentence !in asked, "study text was sent to the validator: $asked")
        val world = assertNotNull(harness.store.findById("mesh-build")?.session?.meshWorld)
        assertTrue(world.validated)
        assertEquals(2, world.naturalKeys.size)
        assertEquals(sentence, world.seeds.single().raw)
        assertEquals(sentence, StudyMeshEngine(world).surface(world.seeds.single().slots))
    }

    @Test
    fun `study-text-only mesh survives total failure of the optional steps`() = runBlocking {
        val harness = harness()
        harness.tasks.execute(extractTask())
        val record = harness.store.update("mesh-build", immediate = true) { latest ->
            latest.copy(
                build = latest.build!!.copy(
                    failed = listOf(
                        StudyBuildElement(StudyBuildElementKind.MESH_LEXICON, batchIndex = 0),
                        StudyBuildElement(StudyBuildElementKind.MESH_PARADIGM),
                        StudyBuildElement(StudyBuildElementKind.MESH_GRAMMAR, batchIndex = 0),
                        StudyBuildElement(StudyBuildElementKind.MESH_VALIDATE),
                    ),
                ),
            )
        }!!

        assertTrue(harness.planner.plan(record).none { it.element.kind.name.startsWith("MESH") })
        val world = assertNotNull(record.session.meshWorld)
        val engine = StudyMeshEngine(world)
        assertEquals(sentence, engine.surface(world.seeds.single().slots))
        assertTrue(engine.getTweaks(world.seeds.single().slots).isNotEmpty())
        assertEquals(false, record.session.meshFailed)
    }

    @Test
    fun `a world written by an older schema is rebuilt instead of migrated`() = runBlocking {
        val stale = StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION - 1,
            seeds = listOf(seed.copy(id = "old-seed", raw = "I wanted the book.")),
            lexicon = studyWords,
            grammar = listOf(StudyMeshGrammarCard("w-want", note = "stale card")),
            expandedBatches = listOf(0),
            grammarBatches = listOf(0),
            paradigmReady = true,
            expanded = true,
            grammarReady = true,
            validated = true,
            naturalKeys = listOf("stale-key"),
        )
        val harness = harness(initialWorld = stale)

        assertEquals(
            listOf(StudyBuildElementKind.MESH_EXTRACT),
            harness.planner.plan(harness.store.findById("mesh-build")!!)
                .map { it.element.kind }
                .filter { it.name.startsWith("MESH") },
            "a stale world must plan as if it were empty",
        )

        harness.tasks.execute(extractTask())

        val world = assertNotNull(harness.store.findById("mesh-build")?.session?.meshWorld)
        assertEquals(STUDY_MESH_SCHEMA_VERSION, world.schemaVersion)
        assertEquals(listOf(seed.id), world.seeds.map { it.id })
        assertTrue(world.grammar.isEmpty())
        assertTrue(world.naturalKeys.isEmpty())
        assertEquals(false, world.paradigmReady)
        assertEquals(false, world.validated)
        assertEquals(sentence, StudyMeshEngine(world).surface(world.seeds.single().slots))
    }

    @Test
    fun `mesh AI calls are reachable only from build queue steps`() {
        val root = listOf(File("src/main/kotlin"), File("server/src/main/kotlin")).first { it.isDirectory }
        val methods = listOf(
            "extractStudyMesh",
            "splitStudyMeshClauses",
            "expandStudyMeshLexicon",
            "generateStudyMeshParadigm",
            "generateStudyMeshGrammar",
            "validateStudyMeshSentences",
        )
        val aiCallers = mutableListOf<String>()
        val serviceCallers = mutableListOf<String>()
        root.walkTopDown().filter { it.isFile && it.extension == "kt" }.forEach { file ->
            val source = file.readText()
            methods.forEach { method ->
                if (Regex("""aiClient\s*\.\s*$method\s*\(""").containsMatchIn(source)) aiCallers += file.name
                if (Regex("""studyService\s*\.\s*$method\s*\(""").containsMatchIn(source)) serviceCallers += file.name
            }
        }
        assertEquals(listOf("StudyService.kt"), aiCallers.distinct().sorted())
        assertEquals(listOf("StudyBuildTasks.kt"), serviceCallers.distinct().sorted())
    }

    @Test
    fun `a citation form outside the observed word is accepted when the whole form is recorded`() = runBlocking {
        val harness = harness(sentences = listOf(russianSentence), extractOverride = russianResult())

        harness.tasks.execute(extractTask())

        val world = assertNotNull(harness.store.findById("mesh-build")?.session?.meshWorld)
        assertEquals("хотеть", world.lexicon.single { it.id == "w-khotet" }.surface)
        assertTrue(world.paradigm.realizations.any { it.wordId == "w-khotet" && it.template == "хочу" })
        assertEquals(russianSentence, StudyMeshEngine(world).surface(world.seeds.single().slots))
    }

    @Test
    fun `a whole form stamped with an unknown lexeme is dropped instead of becoming a wildcard`() = runBlocking {
        val orphan = russianResult(russianCells.map { if (it.template == "хочу") it.copy(wordId = "w-ghost") else it })
        val harness = harness(sentences = listOf(russianSentence), extractOverride = orphan)

        harness.tasks.execute(extractTask())

        val world = assertNotNull(harness.store.findById("mesh-build")?.session?.meshWorld)
        assertTrue(world.paradigm.realizations.none { it.wordId == "w-ghost" })
        assertTrue(
            world.paradigm.realizations.none { it.wordId == null && studyMeshHoleOf(it.template) == null },
            "${world.paradigm.realizations}",
        )
        assertEquals(russianSentence, StudyMeshEngine(world).surface(world.seeds.single().slots))
    }

    @Test
    fun `a mutated citation form composes without a model-supplied whole form`() = runBlocking {
        val bare = russianResult(listOf(StudyMeshRealization("не {v}", neg = true)))
        val harness = harness(sentences = listOf(russianSentence), extractOverride = bare)

        harness.tasks.execute(extractTask())

        val world = assertNotNull(harness.store.findById("mesh-build")?.session?.meshWorld)
        assertEquals("хотеть", world.lexicon.single { it.id == "w-khotet" }.surface)
        val seed = world.seeds.single()
        val engine = StudyMeshEngine(world)
        assertEquals(russianSentence, engine.surface(seed.slots))
        assertEquals("Я не хочу книгу.", engine.surface(seed.slots.copy(neg = true)))
    }

    @Test
    fun `grammar is asked for whole forms only where the language mutates the citation form`() = runBlocking {
        val russian = harness(
            sentences = listOf(russianSentence),
            extractOverride = russianResult(),
            paradigmOverride = russianParadigm,
        )
        russian.tasks.execute(extractTask())
        russian.tasks.execute(batchTask(StudyBuildElementKind.MESH_LEXICON))
        russian.tasks.execute(paradigmTask())
        russian.tasks.execute(batchTask(StudyBuildElementKind.MESH_GRAMMAR))
        assertEquals(listOf("present affirmative"), russian.grammarCalls.single().gaps["w-khotet"])

        val english = harness()
        english.tasks.execute(extractTask())
        english.tasks.execute(batchTask(StudyBuildElementKind.MESH_LEXICON))
        english.tasks.execute(paradigmTask())
        english.tasks.execute(batchTask(StudyBuildElementKind.MESH_GRAMMAR))
        assertTrue(english.grammarCalls.single().gaps.isEmpty(), "${english.grammarCalls.single().gaps}")
    }

    @Test
    fun `validator rejections are persisted and prune exactly those tweaks`() = runBlocking {
        val harness = harness()
        harness.tasks.execute(extractTask())
        harness.tasks.execute(batchTask(StudyBuildElementKind.MESH_LEXICON))
        harness.tasks.execute(paradigmTask())
        harness.tasks.execute(batchTask(StudyBuildElementKind.MESH_GRAMMAR))
        harness.tasks.execute(StudyBuildTask("mesh-build", StudyBuildElement(StudyBuildElementKind.MESH_VALIDATE)))

        val world = assertNotNull(harness.store.findById("mesh-build")?.session?.meshWorld)
        assertTrue(world.unnaturalKeys.isNotEmpty(), "expected the rejected candidates to be recorded")
        val base = world.seeds.single().slots
        val offered = StudyMeshEngine(world).getTweaks(base).flatMap { it.tweaks }
        assertTrue(offered.none { studyMeshStateKey(it.apply(base)) in world.unnaturalKeys })
    }

    @Test
    fun `the mesh cache sits above validation so a rejection is never memoized`() {
        val root = listOf(File("src/main/kotlin"), File("server/src/main/kotlin")).first { it.isDirectory }
        val owners = root.walkTopDown()
            .filter { it.isFile && it.extension == "kt" && it.name != "StudyMeshCache.kt" }
            .filter { it.readText().contains("StudyMeshCache(") }
            .map { it.name }
            .distinct()
            .sorted()
            .toList()
        assertEquals(listOf("StudyService.kt"), owners)
    }

    @Test
    fun `extraction parser reads a missing null or blank verb as no verb`() {
        val template = """
            {"seed":{"gloss":"Trois fleurs.","slots":{VERB"subject":"w-fleurs"}},"words":[{"id":"w-fleurs","surface":"Trois fleurs","gloss":"trois fleurs","role":"subject"}]}
        """.trimIndent()
        listOf("\"verb\":null,", "\"verb\":\"\",", "\"verb\":\"  \",", "").forEach { field ->
            val payload = QwenStudyMeshParser.parseExtract(template.replace("VERB", field), verblessSentence, 0)
            assertEquals("", payload.seed.slots.verb, "verb field was $field")
            assertEquals("w-fleurs", payload.seed.slots.subject)
            assertEquals(1, payload.words.size)
        }
    }

    @Test
    fun `a noun-only sentence is extracted and checkpointed without a verb`() = runBlocking {
        val harness = harness(sentences = listOf(verblessSentence), extractOverride = verblessResult)

        harness.tasks.execute(extractTask())

        assertEquals(1, harness.extractCalls.size)
        val world = assertNotNull(harness.store.findById("mesh-build")?.session?.meshWorld)
        val seed = world.seeds.single()
        assertEquals(verblessSentence, seed.raw)
        assertEquals("", seed.slots.verb)
        assertEquals(verblessSentence, StudyMeshEngine(world).surface(seed.slots))
        assertEquals(false, harness.store.findById("mesh-build")?.session?.meshFailed)
        val engine = StudyMeshEngine(world)
        assertEquals(listOf("subject"), engine.getTweaks(seed.slots).map { it.key })
    }

    @Test
    fun `a blank verb slot is repaired from a labelled verb chunk`() = runBlocking {
        val omitted = extractResult().let { it.copy(seeds = listOf(it.seeds.single().copy(slots = it.seeds.single().slots.copy(verb = "")))) }
        val harness = harness(extractOverride = omitted)

        harness.tasks.execute(extractTask())

        val world = assertNotNull(harness.store.findById("mesh-build")?.session?.meshWorld)
        val seed = world.seeds.single()
        assertEquals("w-want", seed.slots.verb, "a labelled verb chunk must not stay frozen")
        assertEquals(sentence, StudyMeshEngine(world).surface(seed.slots))
        assertTrue(StudyMeshEngine(world).getTweaks(seed.slots).any { it.key == "verb" })
    }

    @Test
    fun `an all-verbless world needs no polarity cells and no grammar batches`() = runBlocking {
        val harness = harness(
            sentences = listOf(verblessSentence),
            extractOverride = verblessResult,
            paradigmOverride = verblessParadigm,
        )
        harness.tasks.execute(extractTask())
        harness.tasks.execute(batchTask(StudyBuildElementKind.MESH_LEXICON))
        harness.tasks.execute(paradigmTask())

        suspend fun kinds(): List<StudyBuildElementKind> =
            harness.planner.plan(harness.store.findById("mesh-build")!!)
                .map { it.element.kind }
                .filter { it.name.startsWith("MESH") }

        assertTrue(harness.paradigmCalls.single().words.none { it.role == StudyMeshRole.VERB })
        assertTrue(kinds().none { it == StudyBuildElementKind.MESH_GRAMMAR }, "no verb means no grammar to ask for")
        assertTrue(harness.grammarCalls.isEmpty())
        kinds().forEach { kind -> harness.tasks.execute(StudyBuildTask("mesh-build", StudyBuildElement(kind))) }
        assertEquals(emptyList(), kinds())
        val world = assertNotNull(harness.store.findById("mesh-build")?.session?.meshWorld)
        assertTrue(world.paradigmReady)
        assertEquals(verblessSentence, StudyMeshEngine(world).surface(world.seeds.single().slots))
    }
}
