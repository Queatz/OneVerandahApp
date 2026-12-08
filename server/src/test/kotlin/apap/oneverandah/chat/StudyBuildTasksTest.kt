package apap.oneverandah.chat

import apap.oneverandah.api.StudyBuildElement
import apap.oneverandah.api.StudyBuildElementKind
import apap.oneverandah.api.StudyBuildState
import apap.oneverandah.api.StudyBuildStatus
import apap.oneverandah.api.StudyDescribePassage
import apap.oneverandah.api.StudyDescribeRequest
import apap.oneverandah.api.StudyExampleSentence
import apap.oneverandah.api.StudyGroupsRequest
import apap.oneverandah.api.StudyStructuresRequest
import apap.oneverandah.api.StudyStructure
import apap.oneverandah.api.StudyStructureExample
import apap.oneverandah.api.StudyStructureVariation
import apap.oneverandah.api.StudyWordGroup
import apap.oneverandah.api.StudyWordGroupItem
import apap.oneverandah.api.StudyWordEmojiTarget
import apap.oneverandah.api.StudyWordEmojis
import apap.oneverandah.api.StudyWordEmojisRequest
import apap.oneverandah.api.StudyInspection
import apap.oneverandah.api.StudyInspectionRequest
import apap.oneverandah.api.StudyInspectionSentence
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudySentence
import apap.oneverandah.api.StudyToken
import apap.oneverandah.api.StudyTokenStatus
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class StudyBuildTasksTest {
    @Test
    fun `describe task passes study text and existing examples then persists once`() = runBlocking {
        val repository = InMemoryStudySessionsRepository()
        val store = StudySessionStore(repository)
        val requests = mutableListOf<StudyDescribeRequest>()
        val ai = object : StudyAiClient by FakeStudyAiClient() {
            override suspend fun generateStudyDescribe(request: StudyDescribeRequest): List<StudyDescribePassage> {
                requests += request
                return (1..4).map { index ->
                    StudyDescribePassage(
                        title = "Morning $index",
                        text = "I wake up.",
                        translation = "Je me réveille.",
                        sentences = listOf(StudyInspectionSentence("I wake up.", "Je me réveille.")),
                    )
                }
            }
        }
        val deviceService = DeviceService(
            repository = InMemoryDeviceRepository(),
            tokenGenerator = { "describe-build-token-abcdefghijklmnop" },
        )
        val sessions = StudySessionsService(repository, deviceService)
        val tasks = StudyBuildTasks(store, StudyService(ai), sessions)
        val session = StudySessionResponse(
            text = "I wake up.",
            textLanguageTag = "en",
            sentences = listOf(
                StudySentence(
                    text = "I wake up.",
                    tokens = listOf(
                        StudyToken(
                            text = "wake",
                            status = StudyTokenStatus.READY,
                            exampleSentences = listOf(StudyExampleSentence("I wake early.", "Je me lève tôt.")),
                        ),
                    ),
                ),
            ),
            practiceSentences = listOf(StudyExampleSentence("I say hello.", "Je dis bonjour.")),
        )
        store.create(
            SavedStudySessionRecord(
                id = "describe-once",
                deviceTokenHash = "device-hash",
                languageTag = "fr",
                text = session.text,
                textLanguageTag = session.textLanguageTag,
                session = session,
                createdAt = 1,
                updatedAt = 1,
                build = StudyBuildState(status = StudyBuildStatus.BUILDING),
            ),
        )
        val task = StudyBuildTask("describe-once", StudyBuildElement(StudyBuildElementKind.DESCRIBE))

        tasks.execute(task)
        tasks.execute(task)

        assertEquals(1, requests.size)
        assertEquals("I wake up.", requests.single().text)
        assertEquals(setOf("I wake early.", "I say hello."), requests.single().examples.map { it.text }.toSet())
        val saved = assertNotNull(store.findById("describe-once")).session
        assertEquals(4, saved.describe?.size)
        assertEquals(true, saved.describeAttempted)
        assertEquals(false, saved.describeFailed)
    }

    @Test
    fun `groups task passes study text and dissected word examples then persists once`() = runBlocking {
        val repository = InMemoryStudySessionsRepository()
        val store = StudySessionStore(repository)
        val requests = mutableListOf<StudyGroupsRequest>()
        val ai = object : StudyAiClient by FakeStudyAiClient() {
            override suspend fun generateStudyGroups(request: StudyGroupsRequest): List<StudyWordGroup> {
                requests += request
                return listOf(
                    StudyWordGroup(
                        name = "Times of Day",
                        category = "Ordered Sequences & Scales",
                        isOrdered = true,
                        items = listOf(
                            StudyWordGroupItem("morning", "matin", "🌅", inSession = true),
                            StudyWordGroupItem("evening", "soir", "🌆", inSession = false),
                        ),
                    ),
                )
            }
        }
        val deviceService = DeviceService(
            repository = InMemoryDeviceRepository(),
            tokenGenerator = { "groups-build-token-abcdefghijklmnopqr" },
        )
        val sessions = StudySessionsService(repository, deviceService)
        val tasks = StudyBuildTasks(store, StudyService(ai), sessions)
        val session = StudySessionResponse(
            text = "Good morning.",
            textLanguageTag = "en",
            sentences = listOf(
                StudySentence(
                    text = "Good morning.",
                    tokens = listOf(
                        StudyToken(
                            text = "morning",
                            status = StudyTokenStatus.READY,
                            exampleSentences = listOf(StudyExampleSentence("Every morning I walk.", "Chaque matin je marche.")),
                        ),
                    ),
                ),
            ),
        )
        store.create(
            SavedStudySessionRecord(
                id = "groups-once",
                deviceTokenHash = "device-hash",
                languageTag = "fr",
                text = session.text,
                textLanguageTag = session.textLanguageTag,
                session = session,
                createdAt = 1,
                updatedAt = 1,
                build = StudyBuildState(status = StudyBuildStatus.BUILDING),
            ),
        )
        val task = StudyBuildTask("groups-once", StudyBuildElement(StudyBuildElementKind.GROUPS))

        tasks.execute(task)
        tasks.execute(task)

        assertEquals(1, requests.size)
        assertEquals("Good morning.", requests.single().text)
        assertEquals(listOf("Every morning I walk."), requests.single().examples.map { it.text })
        val saved = assertNotNull(store.findById("groups-once")).session
        assertEquals(1, saved.groups?.size)
        assertEquals("Times of Day", saved.groups?.single()?.name)
        assertEquals(true, saved.groupsAttempted)
        assertEquals(false, saved.groupsFailed)
    }

    @Test
    fun `structures task passes active text and persists its generated result once`() = runBlocking {
        val repository = InMemoryStudySessionsRepository()
        val store = StudySessionStore(repository)
        val requests = mutableListOf<StudyStructuresRequest>()
        val ai = object : StudyAiClient by FakeStudyAiClient() {
            override suspend fun generateStudyStructures(request: StudyStructuresRequest): List<StudyStructure> {
                requests += request
                return listOf(
                    StudyStructure(
                        pattern = "[Subject] + [Object] + [Verb]",
                        examplesFromText = listOf(StudyStructureExample("I read the book.", "Je lis le livre.")),
                        explanation = "The subject acts on an object with a verb.",
                        variations = (1..5).map { index ->
                            StudyStructureVariation(
                                text = "I read item $index.",
                                pronunciation = "reading $index",
                                translation = "Je lis l’élément $index.",
                            )
                        },
                    ),
                )
            }
        }
        val deviceService = DeviceService(
            repository = InMemoryDeviceRepository(),
            tokenGenerator = { "structures-build-token-abcdefghijkl" },
        )
        val sessions = StudySessionsService(repository, deviceService)
        val tasks = StudyBuildTasks(store, StudyService(ai), sessions)
        val session = StudySessionResponse(
            text = "I read the book.",
            textLanguageTag = "en",
            sentences = listOf(StudySentence("I read the book.", emptyList())),
        )
        store.create(
            SavedStudySessionRecord(
                id = "structures-once",
                deviceTokenHash = "device-hash",
                languageTag = "fr",
                text = session.text,
                textLanguageTag = session.textLanguageTag,
                session = session,
                createdAt = 1,
                updatedAt = 1,
                build = StudyBuildState(status = StudyBuildStatus.BUILDING),
            ),
        )
        val task = StudyBuildTask("structures-once", StudyBuildElement(StudyBuildElementKind.STRUCTURES))

        tasks.execute(task)
        tasks.execute(task)

        assertEquals(1, requests.size)
        assertEquals("I read the book.", requests.single().text)
        assertEquals("en", requests.single().textLanguageTag)
        assertEquals("fr", requests.single().languageTag)
        val saved = assertNotNull(store.findById("structures-once")).session
        assertEquals(1, saved.structures?.size)
        assertEquals(5, saved.structures?.single()?.variations?.size)
        assertEquals(true, saved.structuresAttempted)
        assertEquals(false, saved.structuresFailed)
    }

    @Test
    fun `word emoji task deduplicates dissected words and persists once`() = runBlocking {
        val repository = InMemoryStudySessionsRepository()
        val store = StudySessionStore(repository)
        val requests = mutableListOf<StudyWordEmojisRequest>()
        val ai = object : StudyAiClient by FakeStudyAiClient() {
            override suspend fun generateStudyWordEmojis(request: StudyWordEmojisRequest): List<StudyWordEmojis> {
                requests += request
                return listOf(StudyWordEmojis("walk", listOf("🚶", "👟")))
            }
        }
        val deviceService = DeviceService(
            repository = InMemoryDeviceRepository(),
            tokenGenerator = { "word-emoji-build-token-abcdefghijklmnop" },
        )
        val sessions = StudySessionsService(repository, deviceService)
        val tasks = StudyBuildTasks(store, StudyService(ai), sessions)
        val session = StudySessionResponse(
            text = "I walk.",
            textLanguageTag = "en",
            sentences = listOf(
                StudySentence(
                    text = "I walk.",
                    tokens = listOf(
                        StudyToken("walk", StudyTokenStatus.READY, contextualMeaning = "move on foot"),
                        StudyToken("Walk", StudyTokenStatus.READY, literalMeaning = "move on foot"),
                    ),
                ),
            ),
        )
        store.create(
            SavedStudySessionRecord(
                id = "word-emojis-once",
                deviceTokenHash = "device-hash",
                languageTag = "en",
                text = session.text,
                textLanguageTag = session.textLanguageTag,
                session = session,
                createdAt = 1,
                updatedAt = 1,
                build = StudyBuildState(status = StudyBuildStatus.BUILDING),
            ),
        )
        val task = StudyBuildTask("word-emojis-once", StudyBuildElement(StudyBuildElementKind.WORD_EMOJIS))

        tasks.execute(task)
        tasks.execute(task)

        assertEquals(1, requests.size)
        assertEquals(listOf(StudyWordEmojiTarget("walk", "move on foot")), requests.single().words)
        val saved = assertNotNull(store.findById("word-emojis-once")).session
        assertEquals(listOf(StudyWordEmojis("walk", listOf("🚶", "👟"))), saved.wordEmojis)
        assertTrue(saved.wordEmojisAttempted)
        assertEquals(false, saved.wordEmojisFailed)
    }

    @Test
    fun `inspection task calls AI once and skips already attempted sessions`() = runBlocking {
        val repository = InMemoryStudySessionsRepository()
        val store = StudySessionStore(repository)
        val calls = mutableListOf<StudyInspectionRequest>()
        val ai = object : StudyAiClient by FakeStudyAiClient() {
            override suspend fun inspectStudyTranslation(request: StudyInspectionRequest): StudyInspection {
                calls += request
                return StudyInspection(
                    translation = "Bonjour.",
                    sentences = listOf(StudyInspectionSentence("Hello.", "Bonjour.")),
                )
            }
        }
        val deviceService = DeviceService(
            repository = InMemoryDeviceRepository(),
            tokenGenerator = { "inspection-build-token-abcdefghijklmnop" },
        )
        val sessions = StudySessionsService(repository, deviceService)
        val tasks = StudyBuildTasks(store, StudyService(ai), sessions)
        val session = StudySessionResponse(
            text = "Hello.",
            textLanguageTag = "en",
            sentences = listOf(StudySentence("Hello.", emptyList())),
        )
        store.create(
            SavedStudySessionRecord(
                id = "inspect-once",
                deviceTokenHash = "device-hash",
                languageTag = "fr",
                text = session.text,
                textLanguageTag = session.textLanguageTag,
                session = session,
                createdAt = 1,
                updatedAt = 1,
                build = StudyBuildState(status = StudyBuildStatus.BUILDING),
            ),
        )
        val task = StudyBuildTask("inspect-once", StudyBuildElement(StudyBuildElementKind.INSPECTION))

        tasks.execute(task)
        tasks.execute(task)

        assertEquals(1, calls.size)
        assertEquals(listOf("Hello."), calls.single().sentences)
        assertEquals("Bonjour.", assertNotNull(store.findById("inspect-once")).session.inspection?.translation)

        store.create(
            SavedStudySessionRecord(
                id = "inspect-attempted",
                deviceTokenHash = "device-hash",
                languageTag = "fr",
                text = session.text,
                textLanguageTag = session.textLanguageTag,
                session = session.copy(inspectionAttempted = true),
                createdAt = 1,
                updatedAt = 1,
                build = StudyBuildState(status = StudyBuildStatus.BUILDING),
            ),
        )
        tasks.execute(task.copy(sessionId = "inspect-attempted"))
        assertEquals(1, calls.size)
    }
}