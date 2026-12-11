package apap.oneverandah.screens

import apap.oneverandah.api.StudyExampleSentence
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.sqrt
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StudyExploreLogicTest {

    private fun word(text: String, meaning: String = "meaning of $text"): StudyVocabularyRow =
        StudyVocabularyRow(sentenceIndex = 0, tokenIndex = 0, word = text, meaning = meaning, literalMeaning = meaning)

    private fun assertMinSpacing(dots: List<StudyExploreDot>) {
        val (worldWidth, worldHeight) = studyExploreWorldSize(dots.size)
        dots.forEachIndexed { i, a ->
            dots.drop(i + 1).forEach { b ->
                val distance = hypot((a.x - b.x) * worldWidth, (a.y - b.y) * worldHeight)
                assertTrue(
                    distance >= STUDY_EXPLORE_MIN_SPACING_PX - 1e-6,
                    "dots ${a.id} and ${b.id} too close: $distance < $STUDY_EXPLORE_MIN_SPACING_PX",
                )
            }
        }
    }

    @Test
    fun `builder is deterministic, mixes kinds, dots inside the world and spaced apart`() {
        val words = listOf(word("Cat"), word("sleeps"), word("bird"))
        val phrases = listOf(
            StudyExampleSentence("The cat sleeps.", "A cat is resting."),
            StudyExampleSentence("Birds fly.", "Les oiseaux volent."),
        )
        val emojisFor: (String) -> List<String> = { if (it == "Cat") listOf("🐱") else emptyList() }

        val first = buildStudyExploreDots(words, phrases, emojisFor)
        val second = buildStudyExploreDots(words, phrases, emojisFor)

        assertEquals(first, second)
        assertEquals(5, first.size)
        assertEquals(3, first.count { it.kind == StudyExploreDotKind.WORD })
        assertEquals(2, first.count { it.kind == StudyExploreDotKind.PHRASE })
        assertEquals(5, first.map { it.id }.toSet().size)
        first.forEach { dot ->
            assertTrue(dot.x in 0.0..1.0, "x out of bounds: ${dot.x}")
            assertTrue(dot.y in 0.0..1.0, "y out of bounds: ${dot.y}")
            assertTrue(dot.sizePx >= 6.0)
        }
        assertMinSpacing(first)
        assertEquals(listOf("🐱"), first.first { it.text == "Cat" }.emojis)
        assertEquals(emptyList(), first.first { it.kind == StudyExploreDotKind.PHRASE }.emojis)
        assertEquals(0, first.first { it.kind == StudyExploreDotKind.PHRASE }.hue)
    }

    @Test
    fun `builder dedupes case-insensitively across kinds and caps the deck`() {
        val dots = buildStudyExploreDots(
            words = listOf(word("Cat"), word("cat"), word("Dog"), word(" ")),
            phrases = listOf(
                StudyExampleSentence("cat", "feline"),
                StudyExampleSentence("Birds fly.", "Les oiseaux volent."),
            ),
            emojisFor = { emptyList() },
        )
        assertEquals(setOf("Cat", "Dog", "Birds fly."), dots.map { it.text }.toSet())

        val many = buildStudyExploreDots(
            words = (1..100).map { word("word$it") },
            phrases = emptyList(),
            emojisFor = { emptyList() },
        )
        assertEquals(STUDY_EXPLORE_DOT_LIMIT, many.size)
        assertEquals((1..64).map { "word$it" }.toSet(), many.map { it.text }.toSet())
    }

    @Test
    fun `dot size grows with text length and clamps per kind`() {
        assertEquals(6.0, studyExploreDotSizePx("", StudyExploreDotKind.WORD))
        assertEquals(7.0, studyExploreDotSizePx("a", StudyExploreDotKind.WORD))
        assertEquals(13.0, studyExploreDotSizePx("x".repeat(100), StudyExploreDotKind.WORD))
        assertEquals(9.0, studyExploreDotSizePx("", StudyExploreDotKind.PHRASE))
        assertEquals(27.0, studyExploreDotSizePx("x".repeat(100), StudyExploreDotKind.PHRASE))
        assertTrue(
            studyExploreDotSizePx("ab", StudyExploreDotKind.WORD) <
                studyExploreDotSizePx("abcd", StudyExploreDotKind.WORD),
        )
        assertTrue(
            studyExploreDotSizePx("ab", StudyExploreDotKind.PHRASE) <
                studyExploreDotSizePx("abcd", StudyExploreDotKind.PHRASE),
        )
        assertEquals(
            studyExploreDotSizePx("cat", StudyExploreDotKind.WORD),
            studyExploreDotSizePx("  cat  ", StudyExploreDotKind.WORD),
        )
    }

    @Test
    fun `a full deck keeps every dot at least the minimum spacing apart in the world`() {
        val phrases = (1..64).map { StudyExampleSentence("a fairly long practice phrase number $it", "hint $it") }
        val dots = buildStudyExploreDots(emptyList(), phrases, { emptyList() })
        assertEquals(64, dots.size)
        assertMinSpacing(dots)
    }

    @Test
    fun `world size grows with the dot count using the spacing cell`() {
        assertEquals(0.0 to 0.0, studyExploreWorldSize(0))
        val cell = STUDY_EXPLORE_MIN_SPACING_PX * 1.4
        val (cols, rows) = studyExploreGrid(64)
        assertEquals(cols * cell to rows * cell, studyExploreWorldSize(64))
        assertTrue(studyExploreWorldSize(64).first > studyExploreWorldSize(4).first)
        assertTrue(studyExploreWorldSize(64).second > studyExploreWorldSize(4).second)
        assertEquals(ceil(sqrt(64 * 1.6)).toInt(), cols)
    }

    @Test
    fun `word hue stays in range and ignores case and padding`() {
        val samples = listOf("Cat", "sleeps", "", "a", "မြန်မာ", "x".repeat(200), "Tiếng Việt")
        samples.forEach { word ->
            val hue = studyExploreWordHue(word)
            assertTrue(hue in 0..359, "hue out of range for '$word': $hue")
            assertEquals(hue, studyExploreWordHue(word))
        }
        assertEquals(studyExploreWordHue("cat"), studyExploreWordHue("  Cat  "))
    }

    @Test
    fun `reveal levels step at the documented boundaries`() {
        assertEquals(3, studyExploreRevealLevel(0.0, 10.0))
        assertEquals(3, studyExploreRevealLevel(16.0, 10.0))
        assertEquals(2, studyExploreRevealLevel(16.5, 10.0))
        assertEquals(2, studyExploreRevealLevel(90.0, 10.0))
        assertEquals(1, studyExploreRevealLevel(90.5, 10.0))
        assertEquals(1, studyExploreRevealLevel(170.0, 10.0))
        assertEquals(0, studyExploreRevealLevel(170.5, 10.0))
        assertEquals(0, studyExploreRevealLevel(1000.0, 10.0))
        assertEquals(3, studyExploreRevealLevel(106.0, 100.0))
    }

    @Test
    fun `pan centers small worlds and slides large worlds opposite the pointer`() {
        assertEquals(150.0 to 150.0, studyExplorePanOffset(null, 100.0, 100.0, 400.0, 400.0))
        assertEquals(150.0 to 150.0, studyExplorePanOffset(0.0 to 1.0, 100.0, 100.0, 400.0, 400.0))

        assertEquals(0.0 to 0.0, studyExplorePanOffset(0.0 to 0.0, 1000.0, 800.0, 400.0, 400.0))
        assertEquals(-600.0 to -400.0, studyExplorePanOffset(1.0 to 1.0, 1000.0, 800.0, 400.0, 400.0))
        assertEquals(-300.0 to -200.0, studyExplorePanOffset(null, 1000.0, 800.0, 400.0, 400.0))
        assertEquals(-600.0 to 0.0, studyExplorePanOffset(2.0 to -1.0, 1000.0, 800.0, 400.0, 400.0))
    }

    @Test
    fun `the fixed point places a dot under the pointer at its own viewport fraction`() {
        val dot = StudyExploreDot("w:cat", StudyExploreDotKind.WORD, "Cat", "m", emptyList(), 0.3, 0.7, 10.0, 200)
        val worldWidth = 1000.0
        val worldHeight = 800.0
        val viewportWidth = 400.0
        val viewportHeight = 300.0
        val pan = studyExplorePanOffset(dot.x to dot.y, worldWidth, worldHeight, viewportWidth, viewportHeight)
        val screen = studyExploreDotScreenPosition(dot, worldWidth, worldHeight, pan.first, pan.second)
        assertEquals(dot.x * viewportWidth, screen.first, 1e-9)
        assertEquals(dot.y * viewportHeight, screen.second, 1e-9)
    }

    @Test
    fun `nearest revealed dot picks the closest on-dot match in screen space`() {
        val near = StudyExploreDot("word:a", StudyExploreDotKind.WORD, "a", "m", emptyList(), 0.5, 0.5, 200.0, 10)
        val far = StudyExploreDot("word:b", StudyExploreDotKind.WORD, "b", "m", emptyList(), 0.6, 0.5, 200.0, 20)
        val dots = listOf(near, far)
        val worldWidth = 1000.0
        val worldHeight = 400.0

        assertEquals(near, studyExploreNearestRevealedDot(dots, 540.0 to 200.0, worldWidth, worldHeight, 0.0, 0.0))
        assertEquals(far, studyExploreNearestRevealedDot(dots, 594.0 to 200.0, worldWidth, worldHeight, 0.0, 0.0))
        assertNull(studyExploreNearestRevealedDot(dots, 550.0 to 10.0, worldWidth, worldHeight, 0.0, 0.0))
        assertNull(studyExploreNearestRevealedDot(dots, null, worldWidth, worldHeight, 0.0, 0.0))
        assertNull(studyExploreNearestRevealedDot(dots, 540.0 to 200.0, 0.0, worldHeight, 0.0, 0.0))
        assertNull(studyExploreNearestRevealedDot(emptyList(), 540.0 to 200.0, worldWidth, worldHeight, 0.0, 0.0))

        assertEquals(near, studyExploreNearestRevealedDot(dots, 440.0 to 200.0, worldWidth, worldHeight, -100.0, 0.0))

        val small = listOf(near.copy(sizePx = 20.0), far.copy(sizePx = 20.0))
        assertEquals(near.copy(sizePx = 20.0), studyExploreNearestRevealedDot(small, 505.0 to 200.0, worldWidth, worldHeight, 0.0, 0.0))
        assertNull(studyExploreNearestRevealedDot(small, 550.0 to 200.0, worldWidth, worldHeight, 0.0, 0.0))
    }

    @Test
    fun `pointer offset rejects non-finite coordinates`() {
        assertEquals(90.0 to 60.0, studyExplorePointerOffset(100.0, 80.0, 10.0, 20.0))
        assertNull(studyExplorePointerOffset(Double.NaN, 80.0, 10.0, 20.0))
        assertNull(studyExplorePointerOffset(100.0, Double.POSITIVE_INFINITY, 10.0, 20.0))
        assertNull(studyExplorePointerOffset(100.0, 80.0, Double.NEGATIVE_INFINITY, 20.0))
    }

    @Test
    fun `builder shuffles word and phrase locations by seed`() {
        val words = (1..12).map { word("word$it") }
        val phrases = (1..12).map { StudyExampleSentence("phrase number $it", "hint $it") }
        val a = buildStudyExploreDots(words, phrases, { emptyList() }, random = Random(1))
        val b = buildStudyExploreDots(words, phrases, { emptyList() }, random = Random(2))
        assertEquals(a.map { it.id }.toSet(), b.map { it.id }.toSet())
        assertNotEquals(a.map { it.id }, b.map { it.id })
        val kinds = a.map { it.kind }
        assertTrue(kinds != kinds.sortedBy { it.ordinal }, "kinds should be interleaved, not segregated")
    }

    @Test
    fun `reveal progress ramps from far to on-dot`() {
        assertEquals(0.0, studyExploreRevealProgress(170.0, 10.0))
        assertEquals(0.0, studyExploreRevealProgress(400.0, 10.0))
        assertEquals(1.0, studyExploreRevealProgress(16.0, 10.0))
        assertEquals(1.0, studyExploreRevealProgress(0.0, 10.0))
        assertTrue(studyExploreRevealProgress(60.0, 10.0) > studyExploreRevealProgress(120.0, 10.0))
        assertTrue(studyExploreRevealProgress(93.0, 10.0) in 0.0..1.0)
    }

    @Test
    fun `revealed info count grows one piece at a time`() {
        assertEquals(0, studyExploreRevealedInfoCount(0.0, 4))
        assertEquals(1, studyExploreRevealedInfoCount(0.01, 4))
        assertEquals(2, studyExploreRevealedInfoCount(0.5, 4))
        assertEquals(4, studyExploreRevealedInfoCount(1.0, 4))
        assertEquals(0, studyExploreRevealedInfoCount(1.0, 0))
    }

    @Test
    fun `spiral particles order emojis then meaning words then answer and spread outward`() {
        val dot = StudyExploreDot(
            "word:cat", StudyExploreDotKind.WORD, "Cat", "a small pet", listOf("🐱", "😺"), 0.5, 0.5, 10.0, 200,
        )
        val particles = studyExploreParticles(dot)
        assertEquals(listOf("🐱", "😺", "a", "small", "pet", "Cat"), particles.map { it.text })
        assertEquals(
            listOf(
                StudyExploreParticleKind.EMOJI,
                StudyExploreParticleKind.EMOJI,
                StudyExploreParticleKind.MEANING,
                StudyExploreParticleKind.MEANING,
                StudyExploreParticleKind.MEANING,
                StudyExploreParticleKind.TEXT,
            ),
            particles.map { it.kind },
        )
        val radii = particles.map { hypot(it.dx, it.dy) }
        assertTrue(radii.zipWithNext().all { (a, b) -> b > a }, "spiral should spread outward")
        particles.forEach { assertTrue(it.dx.isFinite() && it.dy.isFinite()) }

        val phrase = StudyExploreDot(
            "phrase:x", StudyExploreDotKind.PHRASE, "Birds fly.", "Les oiseaux volent.", emptyList(), 0.5, 0.5, 20.0, 0,
        )
        assertEquals(
            listOf("Les", "oiseaux", "volent.", "Birds fly."),
            studyExploreParticles(phrase).map { it.text },
        )
    }

    @Test
    fun `particle fade ramps sequentially and clamps per piece`() {
        assertEquals(0.0, studyExploreParticleFade(0.0, 0, 4))
        assertEquals(0.04, studyExploreParticleFade(0.01, 0, 4), 1e-9)
        assertEquals(1.0, studyExploreParticleFade(0.25, 0, 4))
        assertEquals(0.0, studyExploreParticleFade(0.25, 1, 4))
        assertEquals(0.2, studyExploreParticleFade(0.3, 1, 4), 1e-9)
        assertEquals(1.0, studyExploreParticleFade(1.0, 3, 4))
        assertEquals(0.0, studyExploreParticleFade(1.0, 0, 0))
        assertEquals(0.0, studyExploreParticleFade(0.5, 4, 4))
    }

    @Test
    fun `drift pushes a particle radially outward by up to 12px`() {
        val base = StudyExploreParticle("x", StudyExploreParticleKind.MEANING, 3.0, 4.0)
        assertEquals(base, studyExploreDriftParticle(base, 0.0))
        val half = studyExploreDriftParticle(base, 0.5)
        val full = studyExploreDriftParticle(base, 1.0)
        assertEquals(11.0, hypot(half.dx, half.dy), 1e-9)
        assertEquals(17.0, hypot(full.dx, full.dy), 1e-9)
        assertEquals(base.dx / base.dy, full.dx / full.dy, 1e-9)
        assertTrue(hypot(full.dx, full.dy) - hypot(base.dx, base.dy) <= STUDY_EXPLORE_DRIFT_PX + 1e-9)
        val zero = StudyExploreParticle("x", StudyExploreParticleKind.MEANING, 0.0, 0.0)
        assertEquals(zero, studyExploreDriftParticle(zero, 1.0))
    }
}
