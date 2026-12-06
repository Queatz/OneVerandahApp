package apap.oneverandah.screens

import apap.oneverandah.api.StudyExampleSentence
import apap.oneverandah.api.StudySentence
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyToken
import apap.oneverandah.api.StudyTokenStatus
import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class StudyBubblesLogicTest {
    private val sampleSentences = (1..10).map { index ->
        StudyBubbleSentence(
            id = "target-$index",
            sourceText = "Source sentence $index",
            targetText = "Target sentence $index",
        )
    }

    @Test
    fun `collects sentences from the same express speak listen source`() {
        val session = StudySessionResponse(
            text = "Xin chào bạn.",
            textLanguageTag = "vi",
            sentences = listOf(
                StudySentence(
                    text = "Xin chào bạn.",
                    tokens = listOf(
                        StudyToken(
                            text = "Xin chào",
                            status = StudyTokenStatus.READY,
                            exampleSentences = listOf(
                                StudyExampleSentence(text = "Xin chào.", translation = "Hello."),
                                StudyExampleSentence(text = "Chào buổi sáng.", translation = "Good morning."),
                            ),
                        ),
                    ),
                ),
            ),
            practiceSentences = listOf(
                StudyExampleSentence(text = "Hẹn gặp lại.", translation = "See you again."),
                StudyExampleSentence(text = "Xin chào.", translation = "Hello there."),
            ),
        )

        val collected = collectStudyBubbleSentences(session)
        assertEquals(
            listOf(
                "Hello." to "Xin chào.",
                "Good morning." to "Chào buổi sáng.",
                "See you again." to "Hẹn gặp lại.",
            ),
            collected.map { it.sourceText to it.targetText },
        )
    }

    @Test
    fun `plans bubbles in random orders with the correct bubble among the next 8`() {
        val correct = sampleSentences[3]
        val windows = (1..30).map { seed ->
            buildStudyBubblePlanWindow(sampleSentences, correct, random = Random(seed))
        }

        windows.forEach { window ->
            assertEquals(STUDY_BUBBLES_PLAN_WINDOW, window.size)
            assertEquals(1, window.count { it.sentence.id == correct.id })
            assertEquals(1, window.count { it.armForMiss })
            assertTrue(window.indexOfFirst { it.sentence.id == correct.id } in 0 until 8)
        }
        val positions = windows.map { window -> window.indexOfFirst { it.sentence.id == correct.id } }.toSet()
        assertTrue(positions.size > 3)
        assertTrue(windows.map { w -> w.map { it.sentence.id } }.toSet().size > 5)
    }

    @Test
    fun `bubbles float right to left and maintain approximately 12 visible bubbles on average`() {
        val rng = Random(77)
        var state = startStudyBubblesGame(sampleSentences, random = rng)
        assertEquals(STUDY_BUBBLES_TARGET_VISIBLE, state.bubbles.count(::isStudyBubbleVisible))

        val initialFirst = state.bubbles.first()
        val steppedOnce = stepStudyBubbles(state, dtSeconds = 0.2, random = rng)
        val movedFirst = steppedOnce.bubbles.first { it.id == initialFirst.id }
        assertTrue(movedFirst.x < initialFirst.x)

        // Prevent game over during long steady-state observation by keeping lives topped up on misses,
        // while verifying newly spawned bubbles enter on the right and old ones exit on the left.
        val visibleSamples = mutableListOf<Int>()
        val dt = 0.1
        var previousIds = state.bubbles.map { it.id }.toSet()
        var sawRightSpawn = false
        var sawLeftExit = false

        repeat(900) {
            val beforePositions = state.bubbles.associate { it.id to it.x }
            state = stepStudyBubbles(state.copy(lives = 3), dtSeconds = dt, random = rng)
            val currentIds = state.bubbles.map { it.id }.toSet()
            val added = state.bubbles.filter { it.id !in previousIds }
            if (added.isNotEmpty()) {
                sawRightSpawn = true
                added.forEach { spawned -> assertTrue(spawned.x in 0.95..1.0) }
            }
            val removedIds = previousIds - currentIds
            if (removedIds.any { id -> (beforePositions[id] ?: 1.0) < 0.1 }) {
                sawLeftExit = true
            }
            previousIds = currentIds
            visibleSamples += state.bubbles.count(::isStudyBubbleVisible)
        }

        assertTrue(sawRightSpawn)
        assertTrue(sawLeftExit)
        val averageVisible = visibleSamples.average()
        assertTrue(
            abs(averageVisible - 12.0) <= 1.5,
            "Expected average visible bubbles near 12, got $averageVisible",
        )
    }

    @Test
    fun `bubble floating speed increases gradually over time`() {
        val speeds = listOf(0.0, 15.0, 45.0, 90.0, 180.0, 300.0).map(::studyBubbleSpeed)
        for (i in 1 until speeds.size) {
            assertTrue(speeds[i] > speeds[i - 1], "Speed at index $i (${speeds[i]}) should exceed ${speeds[i - 1]}")
        }
    }

    @Test
    fun `wrong bubble tap loses a life without popping and zero lives ends game`() {
        val rng = Random(12)
        var state = startStudyBubblesGame(sampleSentences, random = rng)
        val prompt = assertNotNull(state.currentPrompt)
        val wrongBubble = state.bubbles.first { it.targetText != prompt.targetText }

        val firstWrong = tapStudyBubble(state, wrongBubble.id, random = rng)
        assertEquals(StudyBubbleTapResult.WRONG, firstWrong.result)
        assertEquals(2, firstWrong.state.lives)
        val afterFirstWrongBubble = firstWrong.state.bubbles.first { it.id == wrongBubble.id }
        assertFalse(afterFirstWrongBubble.popping)
        assertTrue(afterFirstWrongBubble.wrongFlashSeconds > 0.0)

        val secondWrong = tapStudyBubble(firstWrong.state, wrongBubble.id, random = rng)
        assertEquals(1, secondWrong.state.lives)
        assertEquals(StudyBubblesPhase.PLAYING, secondWrong.state.phase)

        val thirdWrong = tapStudyBubble(secondWrong.state, wrongBubble.id, random = rng)
        assertEquals(StudyBubbleTapResult.WRONG_GAME_OVER, thirdWrong.result)
        assertEquals(0, thirdWrong.state.lives)
        assertEquals(StudyBubblesPhase.GAME_OVER, thirdWrong.state.phase)
    }

    @Test
    fun `correct bubble drifting off left edge loses a life`() {
        val rng = Random(19)
        var state = startStudyBubblesGame(sampleSentences.take(4), random = rng)
        assertEquals(3, state.lives)

        var safetySteps = 0
        while (state.lives == 3 && safetySteps < 500) {
            state = stepStudyBubbles(state, dtSeconds = 0.1, random = rng)
            safetySteps += 1
        }
        assertEquals(2, state.lives)
        assertEquals(1, state.missCount)
        assertEquals(StudyBubblesPhase.PLAYING, state.phase)
    }

    @Test
    fun `every 10 correct taps grants an extra life capped at 3`() {
        val rng = Random(31)
        val bigPool = (1..12).map { index ->
            StudyBubbleSentence("s-$index", "Source $index", "Target $index")
        }
        var state = startStudyBubblesGame(bigPool, random = rng)

        // Lose two lives down to 1.
        val wrong1 = state.bubbles.first { it.targetText != state.currentPrompt!!.targetText }
        state = tapStudyBubble(state, wrong1.id, random = rng).state
        state = tapStudyBubble(state, wrong1.id, random = rng).state
        assertEquals(1, state.lives)

        // Tap 10 correct bubbles -> should gain +1 life (1 -> 2).
        repeat(10) { stepIndex ->
            state = ensureCorrectBubbleOnScreen(state, rng)
            val correctBubble = state.bubbles.first {
                !it.popping && it.targetText == state.currentPrompt!!.targetText
            }
            val outcome = tapStudyBubble(state, correctBubble.id, random = rng)
            state = outcome.state
            assertTrue(state.bubbles.first { it.id == correctBubble.id }.popping)
            if (stepIndex < 9) {
                assertEquals(1, state.lives)
            } else {
                assertEquals(StudyBubbleTapResult.CORRECT_EXTRA_LIFE, outcome.result)
                assertEquals(2, state.lives)
            }
        }

        // Next 10 correct taps -> 2 -> 3.
        repeat(10) {
            state = ensureCorrectBubbleOnScreen(state, rng)
            val correctBubble = state.bubbles.first {
                !it.popping && it.targetText == state.currentPrompt!!.targetText
            }
            state = tapStudyBubble(state, correctBubble.id, random = rng).state
        }
        assertEquals(3, state.lives)

        // Next 10 correct taps while already at 3 lives -> stays capped at max 3.
        repeat(10) {
            state = ensureCorrectBubbleOnScreen(state, rng)
            val correctBubble = state.bubbles.first {
                !it.popping && it.targetText == state.currentPrompt!!.targetText
            }
            state = tapStudyBubble(state, correctBubble.id, random = rng).state
        }
        assertEquals(3, state.lives)
    }

    @Test
    fun `game ends only when every sentence has been correctly tapped 3 times each`() {
        val rng = Random(5)
        val threeSentences = sampleSentences.take(3)
        var state = startStudyBubblesGame(threeSentences, random = rng)
        val totalRequired = threeSentences.size * STUDY_BUBBLES_REQUIRED_TAPS

        repeat(totalRequired) { tapNumber ->
            assertEquals(StudyBubblesPhase.PLAYING, state.phase)
            state = ensureCorrectBubbleOnScreen(state, rng)
            val prompt = assertNotNull(state.currentPrompt)
            assertTrue((state.tapCounts[prompt.id] ?: 0) < STUDY_BUBBLES_REQUIRED_TAPS)
            val correctBubble = state.bubbles.first {
                !it.popping && it.targetText == prompt.targetText
            }
            val outcome = tapStudyBubble(state, correctBubble.id, random = rng)
            state = outcome.state
            if (tapNumber < totalRequired - 1) {
                assertEquals(StudyBubblesPhase.PLAYING, state.phase)
            } else {
                assertEquals(StudyBubbleTapResult.CORRECT_COMPLETE, outcome.result)
                assertEquals(StudyBubblesPhase.COMPLETE, state.phase)
            }
        }

        threeSentences.forEach { sentence ->
            assertEquals(3, state.tapCounts[sentence.id])
        }
    }

    private fun ensureCorrectBubbleOnScreen(
        initial: StudyBubblesGameState,
        random: Random,
    ): StudyBubblesGameState {
        var current = initial
        var guard = 0
        while (
            current.bubbles.none { !it.popping && it.targetText == current.currentPrompt?.targetText } &&
            guard < 300
        ) {
            current = stepStudyBubbles(current, dtSeconds = 0.1, random = random)
            guard += 1
        }
        return current
    }
}
