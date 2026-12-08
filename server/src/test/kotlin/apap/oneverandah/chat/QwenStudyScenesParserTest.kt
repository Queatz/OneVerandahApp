package apap.oneverandah.chat

import apap.oneverandah.api.StudyScene
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class QwenStudyScenesParserTest {
    @Test
    fun `scene plans tolerate fences and prose around JSON`() {
        val scenes = QwenStudyScenesParser.parsePlan(
            """Plan:
                ```json
                {"scenes":[{"id":"cafe","title":"At the cafe","description":"A cozy cafe counter.","sentenceIndexes":[0,1]}]}
                ```
            """.trimIndent(),
        )

        assertEquals(1, scenes.size)
        assertEquals("At the cafe", scenes.single().title)
        assertEquals(listOf(0, 1), scenes.single().sentenceIndexes)
    }

    @Test
    fun `vision layout parses normalized bubbles and fills missing ids`() {
        val scene = StudyScene("scene-1", "Cafe", "A cafe.", listOf(0, 1))
        val bubbles = QwenStudyScenesParser.parseBubbleLayout(
            """{"bubbles":[{"sentenceIndex":0,"x":0.12,"y":0.2,"width":0.3,"height":0.16},{"sentenceIndex":1,"x":0.55,"y":0.62,"width":0.24,"height":0.15}]}""",
            scene,
        )

        assertEquals(listOf(0, 1), bubbles.map { it.sentenceIndex })
        assertEquals("scene-1-bubble-1", bubbles.first().id)
        assertEquals(0.55f, bubbles.last().x)
        assertTrue(bubbles.all { it.x in 0f..1f && it.y in 0f..1f })
    }
}