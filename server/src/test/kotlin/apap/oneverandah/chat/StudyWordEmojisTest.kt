package apap.oneverandah.chat

import apap.oneverandah.api.StudyWordEmojis
import apap.oneverandah.api.StudyWordEmojisRequest
import apap.oneverandah.api.StudyWordEmojiTarget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.runBlocking

class StudyWordEmojisTest {
    @Test
    fun `Qwen parser keeps only mappings with two or three distinct emoji characters`() {
        val parsed = QwenStudyWordEmojisParser.parse(
            """{"words":[{"word":"house","emojis":["🏠","🔑","🪟","🌳"]},{"word":"walk","emojis":["🚶","👟"]},{"word":"empty","emojis":["not an emoji"]},{"word":"duplicate","emojis":["🌧️","🌧️"]}]}""",
        )

        assertEquals(
            listOf(
                StudyWordEmojis("house", listOf("🏠", "🔑", "🪟")),
                StudyWordEmojis("walk", listOf("🚶", "👟")),
            ),
            parsed,
        )
    }

    @Test
    fun `service normalizes mappings and rejects responses with no valid requested words`() = runBlocking {
        val client = object : StudyAiClient by FakeStudyAiClient() {
            override suspend fun generateStudyWordEmojis(request: StudyWordEmojisRequest): List<StudyWordEmojis> = listOf(
                StudyWordEmojis("unknown", listOf("🧭", "🗺️")),
                StudyWordEmojis("HOUSE", listOf("🏠", "🔑", "🪟", "🌳")),
                StudyWordEmojis("home", listOf("🏡")),
            )
        }
        val service = StudyService(client)
        val request = StudyWordEmojisRequest(
            textLanguageTag = "en-US",
            words = listOf(StudyWordEmojiTarget(" house ", " home "), StudyWordEmojiTarget("HOUSE", "ignored")),
        )

        assertEquals(
            listOf(StudyWordEmojis("house", listOf("🏠", "🔑", "🪟"))),
            service.generateStudyWordEmojis(request),
        )

        val invalidService = StudyService(object : StudyAiClient by FakeStudyAiClient() {
            override suspend fun generateStudyWordEmojis(request: StudyWordEmojisRequest): List<StudyWordEmojis> =
                listOf(StudyWordEmojis("house", listOf("🏠")))
        })
        assertFailsWith<IllegalArgumentException> {
            runBlocking {
                invalidService.generateStudyWordEmojis(
                    StudyWordEmojisRequest("en", listOf(StudyWordEmojiTarget("house", "home"))),
                )
            }
        }
        Unit
    }
}