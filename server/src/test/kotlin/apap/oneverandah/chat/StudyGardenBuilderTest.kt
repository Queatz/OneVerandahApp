package apap.oneverandah.chat

import apap.oneverandah.api.StudyGarden
import apap.oneverandah.api.StudyGardenLayout
import apap.oneverandah.api.StudyGardenPath
import apap.oneverandah.api.StudyGardenPoint
import apap.oneverandah.api.StudyGardenPond
import apap.oneverandah.api.StudyGardenTholos
import apap.oneverandah.api.studyGardenIsWalkable
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.assertFailsWith

class StudyGardenBuilderTest {
    @Test
    fun `garden planning batches six phrases and places tholoi apart from spawn`() {
        val phrases = (1..7).map { "Phrase $it" }

        val world = StudyGardenBuilder.planWorld(phrases, listOf("First", "First"), Random(7))

        assertEquals(listOf(6, 1), world.gardens.map { it.tholoi.size })
        assertEquals(listOf(0, 1), world.gardens.map { it.index })
        assertTrue(world.gardens.map { it.theme }.distinct().size == 2)
        world.gardens.flatMap { it.tholoi }.forEach { tholos ->
            assertTrue(tholos.x in 0f..1f && tholos.y in 0f..1f)
            assertTrue((tholos.x - 0.5f) * (tholos.x - 0.5f) + (tholos.y - 0.5f) * (tholos.y - 0.5f) >= 0.045f)
        }
    }

    @Test
    fun `emoji validation requires three distinct emojis for every tholos`() {
        val garden = garden()

        assertFailsWith<IllegalArgumentException> {
            StudyGardenBuilder.withPhraseEmojis(garden, mapOf("tholos-1" to listOf("🌿", "🌸")))
        }
        assertFailsWith<IllegalArgumentException> {
            StudyGardenBuilder.withPhraseEmojis(garden, mapOf("tholos-1" to listOf("🌿", "🌿", "🌿")))
        }
        assertEquals(
            listOf("🌿", "🌸", "🦋"),
            StudyGardenBuilder.withPhraseEmojis(
                garden,
                mapOf("tholos-1" to listOf(" 🌿 ", "🌸", "🦋", "🐝")),
            ).tholoi.single().emojis,
        )
    }

    @Test
    fun `layout clamps values derives bridge across a path pond crossing and keeps tholoi reachable`() {
        val garden = garden().copy(
            tholoi = listOf(StudyGardenTholos("tholos-1", "Phrase", 0.9f, 0.9f)),
        )
        val generated = StudyGardenLayout(
            spawn = StudyGardenPoint(0.5f, 0.5f),
            ponds = listOf(StudyGardenPond("pond-1", 0.75f, 0.5f, 0.12f)),
            paths = listOf(
                StudyGardenPath(
                    "crossing-path",
                    listOf(StudyGardenPoint(0.4f, 0.5f), StudyGardenPoint(0.9f, 0.5f)),
                    width = 0.03f,
                ),
            ),
            palette = apap.oneverandah.api.StudyGardenPalette(ground = "bad-color"),
        )

        val normalized = StudyGardenBuilder.normalizeLayout(garden, generated)

        assertEquals(1, normalized.ponds.size)
        assertTrue(normalized.bridges.any { it.id == "bridge-pond-1-crossing-path" })
        assertTrue(studyGardenIsWalkable(normalized, 0.75f, 0.5f))
        assertTrue(normalized.features.size >= 18)
        assertEquals(StudyGardenLayout().palette.ground, normalized.palette.ground)
        assertTrue(normalized.paths.all { path -> path.points.all { it.x in 0f..1f && it.y in 0f..1f } })
    }

    @Test
    fun `layout drops ponds that would block spawn or a phrase tholos`() {
        val garden = garden().copy(
            tholoi = listOf(StudyGardenTholos("tholos-1", "Phrase", 0.8f, 0.8f)),
        )
        val layout = StudyGardenBuilder.normalizeLayout(
            garden,
            StudyGardenLayout(
                ponds = listOf(
                    StudyGardenPond("spawn-pond", 0.5f, 0.5f, 0.14f),
                    StudyGardenPond("phrase-pond", 0.8f, 0.8f, 0.12f),
                ),
            ),
        )

        assertTrue(layout.ponds.isEmpty())
        assertTrue(studyGardenIsWalkable(layout, layout.spawn.x, layout.spawn.y))
        assertFalse(studyGardenIsWalkable(layout, -0.01f, 0.5f))
    }

    @Test
    fun `layout moves spawn away from phrase tholoi and derives bridges for fallback paths`() {
        val garden = garden().copy(
            tholoi = listOf(StudyGardenTholos("tholos-1", "Phrase", 0.9f, 0.9f)),
        )
        val layout = StudyGardenBuilder.normalizeLayout(
            garden,
            StudyGardenLayout(
                spawn = StudyGardenPoint(0.9f, 0.9f),
                ponds = listOf(StudyGardenPond("crossing-pond", 0.65f, 0.65f, 0.1f)),
            ),
        )
        val spawnDistanceSquared = (layout.spawn.x - 0.9f) * (layout.spawn.x - 0.9f) +
                (layout.spawn.y - 0.9f) * (layout.spawn.y - 0.9f)

        assertTrue(spawnDistanceSquared >= 0.0225f)
        assertTrue(layout.paths.isNotEmpty())
        assertTrue(layout.bridges.any { it.id.startsWith("bridge-crossing-pond-path-to-") })
    }

    @Test
    fun `layout places a distinct environmental cluster beside every tholos`() {
        val garden = garden().copy(
            tholoi = listOf(
                StudyGardenTholos("tholos-a", "First phrase", 0.24f, 0.3f),
                StudyGardenTholos("tholos-b", "Second phrase", 0.78f, 0.72f),
            ),
        )

        val layout = StudyGardenBuilder.normalizeLayout(garden, StudyGardenLayout())

        garden.tholoi.forEach { tholos ->
            val cluster = layout.features.filter { it.id.startsWith("garden-${garden.index}-${tholos.id}-cluster-") }
            assertEquals(5, cluster.size)
            assertTrue(cluster.all { feature ->
                val dx = feature.x - tholos.x
                val dy = feature.y - tholos.y
                dx * dx + dy * dy < 0.12f * 0.12f
            })
        }
    }

    private fun garden() = StudyGarden(
        index = 0,
        theme = "Misty courtyard",
        tholoi = listOf(StudyGardenTholos("tholos-1", "Phrase", 0.8f, 0.8f)),
    )
}