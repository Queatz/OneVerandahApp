package apap.oneverandah.chat

import apap.oneverandah.api.StudyGarden
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class QwenStudyGardenParserTest {
    @Test
    fun `garden themes tolerate fences and prose around JSON`() {
        val themes = QwenStudyGardenParser.parseThemes(
            "Here are the themes:\n```json\n{\"themes\":[{\"index\":0,\"theme\":\"Foggy lotus pond\"},\"Bamboo at dusk\"]}\n```",
        )

        assertEquals(listOf("Foggy lotus pond", "Bamboo at dusk"), themes)
    }

    @Test
    fun `phrase emojis map by stable tholos id`() {
        val garden = StudyGarden(
            index = 0,
            theme = "A quiet grove",
            tholoi = listOf(
                apap.oneverandah.api.StudyGardenTholos("one", "Phrase one", 0.2f, 0.2f),
                apap.oneverandah.api.StudyGardenTholos("two", "Phrase two", 0.8f, 0.8f),
            ),
        )

        val emojis = QwenStudyGardenParser.parsePhraseEmojis(
            """{"tholoi":[{"id":"two","emojis":["🌧️","🪟","☕"]},{"id":"one","emojis":["🌿","🌸","🦋"]}]}""",
            garden,
        )

        assertEquals(listOf("🌿", "🌸", "🦋"), emojis["one"])
        assertEquals(listOf("🌧️", "🪟", "☕"), emojis["two"])
    }

    @Test
    fun `layout parser accepts array and object coordinate forms`() {
        val layout = QwenStudyGardenParser.parseLayout(
            """{"spawn":[0.4,0.6],"ponds":[{"id":"pond","center":{"x":0.7,"y":0.5},"radius":0.1}],"bridges":[{"id":"bridge","from":[0.6,0.5],"to":{"x":0.8,"y":0.5}}],"paths":[{"id":"path","points":[[0.2,0.2],[0.8,0.8]]}],"features":[{"id":"flower","kind":"FLOWER","emoji":"🌼","x":0.3,"y":0.4}],"palette":{"fog":"#AABBCC"}}""",
        )

        assertEquals(0.4f, layout.spawn.x)
        assertEquals(0.6f, layout.spawn.y)
        assertEquals(0.7f, layout.ponds.single().x)
        assertEquals(0.8f, layout.bridges.single().to.x)
        assertEquals(2, layout.paths.single().points.size)
        assertEquals("#AABBCC", layout.palette.fog)
        assertTrue(layout.features.single().emoji == "🌼")
    }
}