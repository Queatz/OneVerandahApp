package apap.oneverandah.chat

import apap.oneverandah.api.StudyBuildElement
import apap.oneverandah.api.StudyBuildElementKind
import apap.oneverandah.api.StudyBuildState
import apap.oneverandah.api.StudyBuildStatus
import apap.oneverandah.api.StudyInspection
import apap.oneverandah.api.StudyInspectionRequest
import apap.oneverandah.api.StudyInspectionSentence
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudySentence
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class StudyBuildTasksTest {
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