package apap.oneverandah.screens

import apap.oneverandah.Styles
import apap.oneverandah.api.SpeechRequest
import apap.oneverandah.api.StudyExampleSentence
import apap.oneverandah.api.StudySentence
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyToken
import apap.oneverandah.api.StudyTokenStatus
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.w3c.dom.HTMLElement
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
    fun `fps monitor keeps effects enabled at 60 fps`() {
        val monitor = StudyBubblesFpsMonitor()

        repeat(61) { frame ->
            monitor.sample(frame * (1_000.0 / 60.0))
        }

        assertFalse(monitor.effectsDisabled)
    }

    @Test
    fun `fps monitor disables effects below 50 fps`() {
        val monitor = StudyBubblesFpsMonitor()

        repeat(41) { frame ->
            monitor.sample(frame * 25.0)
        }

        assertTrue(monitor.effectsDisabled)
    }

    @Test
    fun `fps monitor ignores long frame stalls and then resumes sampling`() {
        val monitor = StudyBubblesFpsMonitor()
        repeat(21) { frame ->
            monitor.sample(frame * 25.0)
        }

        monitor.sample(1_000.0)
        assertFalse(monitor.effectsDisabled)

        repeat(41) { frame ->
            monitor.sample(1_000.0 + frame * 25.0)
        }

        assertTrue(monitor.effectsDisabled)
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
    fun `keeps at least 8 bubbles planned ahead including the correct sentence`() {
        val prompt = sampleSentences[2]
        val leftoverDistractors = sampleSentences
            .filterNot { it.id == prompt.id }
            .take(3)
            .map { PlannedBubbleEntry(sentence = it, armForMiss = false) }

        val fromEmpty = ensureStudyBubblesPlannedAhead(
            sentences = sampleSentences,
            prompt = prompt,
            queue = emptyList(),
            random = Random(4),
        )
        assertTrue(fromEmpty.size >= STUDY_BUBBLES_PLAN_WINDOW)
        assertTrue(fromEmpty.take(STUDY_BUBBLES_PLAN_WINDOW).any { it.sentence.id == prompt.id })

        val repaired = ensureStudyBubblesPlannedAhead(
            sentences = sampleSentences,
            prompt = prompt,
            queue = leftoverDistractors,
            random = Random(9),
        )
        assertTrue(repaired.size >= STUDY_BUBBLES_PLAN_WINDOW)
        assertTrue(repaired.take(STUDY_BUBBLES_PLAN_WINDOW).any { it.sentence.id == prompt.id })

        val alreadyReady = ensureStudyBubblesPlannedAhead(
            sentences = sampleSentences,
            prompt = prompt,
            queue = fromEmpty,
            random = Random(11),
        )
        assertEquals(fromEmpty.map { it.sentence.id }, alreadyReady.map { it.sentence.id })

        val started = startStudyBubblesGame(sampleSentences, random = Random(21))
        val startPrompt = assertNotNull(started.currentPrompt)
        assertTrue(started.bubbles.take(STUDY_BUBBLES_PLAN_WINDOW).any { it.sentenceId == startPrompt.id })
        assertTrue(started.plannedQueue.size >= STUDY_BUBBLES_PLAN_WINDOW)
        assertTrue(started.plannedQueue.take(STUDY_BUBBLES_PLAN_WINDOW).any { it.sentence.id == startPrompt.id })

        val afterTap = tapStudyBubble(
            started,
            started.bubbles.first { it.sentenceId == startPrompt.id }.id,
            random = Random(21),
        ).state
        val nextPrompt = assertNotNull(afterTap.currentPrompt)
        assertTrue(afterTap.plannedQueue.size >= STUDY_BUBBLES_PLAN_WINDOW)
        assertTrue(afterTap.plannedQueue.take(STUDY_BUBBLES_PLAN_WINDOW).any { it.sentence.id == nextPrompt.id })

        var stepped = afterTap
        repeat(40) {
            stepped = stepStudyBubbles(stepped.copy(lives = 3), dtSeconds = 0.2, random = Random(21))
            val livePrompt = assertNotNull(stepped.currentPrompt)
            assertTrue(stepped.plannedQueue.size >= STUDY_BUBBLES_PLAN_WINDOW)
            assertTrue(stepped.plannedQueue.take(STUDY_BUBBLES_PLAN_WINDOW).any { it.sentence.id == livePrompt.id })
        }
    }

    @Test
    fun `holding space triples bubble travel speed without advancing the speed ramp`() {
        assertTrue(isStudyBubblesBoostKey(" "))
        assertTrue(isStudyBubblesBoostKey("Spacebar"))
        assertTrue(isStudyBubblesBoostKey("x", code = "Space"))
        assertFalse(isStudyBubblesBoostKey("Enter"))
        assertEquals(3.0, STUDY_BUBBLES_SPACE_SPEED_MULTIPLIER, 1e-9)
        assertEquals(studyBubbleSpeed(12.0) * 3.0, studyBubbleTravelSpeed(12.0, 3.0), 1e-9)

        val rng = Random(3)
        val state = startStudyBubblesGame(sampleSentences, random = rng)
        val trackedId = state.bubbles.first().id
        val startX = state.bubbles.first { it.id == trackedId }.x
        val dt = 0.4
        val normal = stepStudyBubbles(state, dtSeconds = dt, random = rng, speedMultiplier = 1.0)
        val boosted = stepStudyBubbles(
            state,
            dtSeconds = dt,
            random = rng,
            speedMultiplier = STUDY_BUBBLES_SPACE_SPEED_MULTIPLIER,
        )
        val normalDx = startX - normal.bubbles.first { it.id == trackedId }.x
        val boostedDx = startX - boosted.bubbles.first { it.id == trackedId }.x
        assertEquals(normalDx * 3.0, boostedDx, 1e-6)
        assertEquals(normal.elapsedSeconds, boosted.elapsedSeconds, 1e-9)
    }

    @Test
    fun `correct tap grants a 6x speed burst that dies down over 4 seconds`() {
        assertEquals(6.0, STUDY_BUBBLES_CORRECT_BOOST_MULTIPLIER, 1e-9)
        assertEquals(4.0, STUDY_BUBBLES_CORRECT_BOOST_SECONDS, 1e-9)
        assertEquals(6.0, studyBubbleCorrectBoostMultiplier(4.0), 1e-9)
        assertEquals(3.5, studyBubbleCorrectBoostMultiplier(2.0), 1e-9)
        assertEquals(1.0, studyBubbleCorrectBoostMultiplier(0.0), 1e-9)
        assertEquals(6.0, studyBubbleCombinedSpeedMultiplier(spaceMultiplier = 3.0, correctBoostRemainingSeconds = 4.0), 1e-9)
        assertEquals(3.0, studyBubbleCombinedSpeedMultiplier(spaceMultiplier = 3.0, correctBoostRemainingSeconds = 0.0), 1e-9)
        assertEquals(3.0, studyBubbleCombinedSpeedMultiplier(spaceMultiplier = 3.0, correctBoostRemainingSeconds = 1.0), 1e-9)

        val rng = Random(8)
        val started = startStudyBubblesGame(sampleSentences, random = rng)
        assertEquals(0.0, started.correctBoostRemainingSeconds, 1e-9)

        val prompt = assertNotNull(started.currentPrompt)
        val wrongBubble = started.bubbles.first { it.targetText != prompt.targetText }
        val afterWrong = tapStudyBubble(started, wrongBubble.id, random = rng).state
        assertEquals(0.0, afterWrong.correctBoostRemainingSeconds, 1e-9)

        val correctBubble = started.bubbles.first { it.targetText == prompt.targetText }
        val afterCorrect = tapStudyBubble(started, correctBubble.id, random = rng)
        assertEquals(StudyBubbleTapResult.CORRECT, afterCorrect.result)
        assertEquals(STUDY_BUBBLES_CORRECT_BOOST_SECONDS, afterCorrect.state.correctBoostRemainingSeconds, 1e-9)

        val tracked = afterCorrect.state.bubbles.first { !it.popping }
        val startX = tracked.x
        val dt = 0.25
        val boosted = stepStudyBubbles(afterCorrect.state, dtSeconds = dt, random = rng)
        val baseline = stepStudyBubbles(
            afterCorrect.state.copy(correctBoostRemainingSeconds = 0.0),
            dtSeconds = dt,
            random = rng,
        )
        val boostedDx = startX - boosted.bubbles.first { it.id == tracked.id }.x
        val baselineDx = startX - baseline.bubbles.first { it.id == tracked.id }.x
        assertEquals(baselineDx * 6.0, boostedDx, 1e-6)
        assertEquals(STUDY_BUBBLES_CORRECT_BOOST_SECONDS - dt, boosted.correctBoostRemainingSeconds, 1e-9)
        assertEquals(baseline.elapsedSeconds, boosted.elapsedSeconds, 1e-9)

        val withSpace = stepStudyBubbles(
            afterCorrect.state,
            dtSeconds = dt,
            random = rng,
            speedMultiplier = STUDY_BUBBLES_SPACE_SPEED_MULTIPLIER,
        )
        val withSpaceDx = startX - withSpace.bubbles.first { it.id == tracked.id }.x
        assertEquals(boostedDx, withSpaceDx, 1e-6)

        var decaying = afterCorrect.state.copy(lives = 3)
        repeat(16) {
            decaying = stepStudyBubbles(decaying.copy(lives = 3), dtSeconds = dt, random = rng)
        }
        assertEquals(0.0, decaying.correctBoostRemainingSeconds, 1e-9)
        assertEquals(1.0, studyBubbleCorrectBoostMultiplier(decaying.correctBoostRemainingSeconds), 1e-9)

        decaying = decaying.copy(lives = 3)
        decaying = ensureCorrectBubbleOnScreen(decaying, rng)
        val nextCorrect = decaying.bubbles.first {
            !it.popping && it.targetText == decaying.currentPrompt!!.targetText
        }
        val retriggered = tapStudyBubble(
            decaying.copy(correctBoostRemainingSeconds = 1.2),
            nextCorrect.id,
            random = rng,
        ).state
        assertEquals(STUDY_BUBBLES_CORRECT_BOOST_SECONDS, retriggered.correctBoostRemainingSeconds, 1e-9)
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
        val dt = 0.25
        var previousIds = state.bubbles.map { it.id }.toSet()
        var sawRightSpawn = false
        var sawLeftExit = false

        repeat(1_000) {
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
    fun `bubble floating speed starts slow and increases gradually over time`() {
        assertEquals(0.013, studyBubbleSpeed(0.0), 1e-6)
        val speeds = listOf(0.0, 30.0, 90.0, 180.0, 300.0, 480.0).map(::studyBubbleSpeed)
        for (i in 1 until speeds.size) {
            assertTrue(speeds[i] > speeds[i - 1], "Speed at index $i (${speeds[i]}) should exceed ${speeds[i - 1]}")
        }
    }

    @Test
    fun `wrong bubble tap loses a life triggers sky hurt flash without popping and zero lives ends game`() {
        val rng = Random(12)
        val state = startStudyBubblesGame(sampleSentences, random = rng)
        val prompt = assertNotNull(state.currentPrompt)
        val wrongBubble = state.bubbles.first { it.targetText != prompt.targetText }

        val firstWrong = tapStudyBubble(state, wrongBubble.id, random = rng)
        assertEquals(StudyBubbleTapResult.WRONG, firstWrong.result)
        assertEquals(2, firstWrong.state.lives)
        assertEquals(STUDY_BUBBLES_HURT_FLASH_SECONDS, firstWrong.state.hurtFlashSeconds, 1e-6)
        assertEquals(1, firstWrong.state.hurtCount)
        val afterFirstWrongBubble = firstWrong.state.bubbles.first { it.id == wrongBubble.id }
        assertFalse(afterFirstWrongBubble.popping)
        assertTrue(afterFirstWrongBubble.wrongFlashSeconds > 0.0)

        val secondWrong = tapStudyBubble(firstWrong.state, wrongBubble.id, random = rng)
        assertEquals(1, secondWrong.state.lives)
        assertEquals(2, secondWrong.state.hurtCount)
        assertEquals(STUDY_BUBBLES_HURT_FLASH_SECONDS, secondWrong.state.hurtFlashSeconds, 1e-6)
        assertEquals(StudyBubblesPhase.PLAYING, secondWrong.state.phase)

        val thirdWrong = tapStudyBubble(secondWrong.state, wrongBubble.id, random = rng)
        assertEquals(StudyBubbleTapResult.WRONG_GAME_OVER, thirdWrong.result)
        assertEquals(0, thirdWrong.state.lives)
        assertEquals(3, thirdWrong.state.hurtCount)
        assertEquals(STUDY_BUBBLES_HURT_FLASH_SECONDS, thirdWrong.state.hurtFlashSeconds, 1e-6)
        assertEquals(StudyBubblesPhase.GAME_OVER, thirdWrong.state.phase)
    }

    @Test
    fun `correct bubble drifting off left edge loses a life and triggers sky hurt flash`() {
        val rng = Random(19)
        var state = startStudyBubblesGame(sampleSentences.take(4), random = rng)
        assertEquals(3, state.lives)
        assertEquals(0, state.hurtCount)

        var safetySteps = 0
        while (state.lives == 3 && safetySteps < 600) {
            state = stepStudyBubbles(state, dtSeconds = 0.2, random = rng)
            safetySteps += 1
        }
        assertEquals(2, state.lives)
        assertEquals(1, state.missCount)
        assertEquals(1, state.hurtCount)
        assertEquals(STUDY_BUBBLES_HURT_FLASH_SECONDS, state.hurtFlashSeconds, 1e-6)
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

    @Test
    fun `bubbles do not squish on the right edge and render with 2x text and padding`() {
        Styles.install()
        val host = (document.createElement("div") as HTMLElement).apply {
            setAttribute("style", "width:960px;height:560px;position:relative;")
        }
        val sky = (document.createElement("div") as HTMLElement).apply {
            className = Styles.studyBubblesSky
            setAttribute("style", "width:960px;height:440px;")
        }
        val hurtFlash = (document.createElement("div") as HTMLElement).apply {
            className = Styles.studyBubblesSkyHurtFlash
        }
        sky.appendChild(hurtFlash)

        val xPositions = listOf(1.0, 0.96, 0.85, 0.5, 0.1, 0.0)
        val renderedBubbles = xPositions.mapIndexed { index, x ->
            val item = StudyBubbleItem(
                id = index + 1,
                sentenceId = "s-1",
                targetText = "Chào buổi sáng tất cả mọi người hôm nay.",
                x = x,
                lane = 2,
                yPercent = 48.0,
            )
            (document.createElement("button") as HTMLElement).apply {
                className = Styles.studyBubblesItem
                setAttribute("style", studyBubbleStyleValue(item, elapsedSeconds = 0.0))
                val span = (document.createElement("span") as HTMLElement).apply {
                    className = Styles.studyBubblesItemText
                    textContent = item.targetText
                }
                appendChild(span)
                sky.appendChild(this)
            }
        }
        host.appendChild(sky)
        document.body!!.appendChild(host)

        try {
            val referenceWidth = renderedBubbles[3].offsetWidth
            val referenceHeight = renderedBubbles[3].offsetHeight
            assertTrue(referenceWidth > 180, "Expected spacious bubble width, got $referenceWidth")
            renderedBubbles.forEachIndexed { index, element ->
                assertEquals(
                    referenceWidth,
                    element.offsetWidth,
                    "Bubble at x=${xPositions[index]} should not be squished horizontally",
                )
                assertEquals(
                    referenceHeight,
                    element.offsetHeight,
                    "Bubble at x=${xPositions[index]} should keep identical height without extra line wrapping",
                )
            }

            val skyRect = sky.getBoundingClientRect()
            val rightSpawnRect = renderedBubbles.first().getBoundingClientRect()
            val leftExitRect = renderedBubbles.last().getBoundingClientRect()
            assertTrue(abs(rightSpawnRect.left - skyRect.right) <= 1.5)
            assertTrue(abs(leftExitRect.right - skyRect.left) <= 1.5)

            val computed = window.getComputedStyle(renderedBubbles.first())
            val fontSizePx = computed.fontSize.removeSuffix("px").toDouble()
            val padTopPx = computed.paddingTop.removeSuffix("px").toDouble()
            val padLeftPx = computed.paddingLeft.removeSuffix("px").toDouble()
            assertTrue(fontSizePx >= 22.0, "Expected ~2x bubble font size (>=22px), got $fontSizePx")
            assertTrue(padTopPx >= 14.0, "Expected larger vertical padding, got $padTopPx")
            assertTrue(padLeftPx >= 24.0, "Expected larger horizontal padding, got $padLeftPx")

            val flashRect = hurtFlash.getBoundingClientRect()
            assertEquals(skyRect.width, flashRect.width, 1.0)
            assertEquals(skyRect.height, flashRect.height, 1.0)
        } finally {
            host.remove()
        }
    }

    @Test
    fun `low fps class disables bubble blur and star animation`() {
        Styles.install()
        val shell = (document.createElement("div") as HTMLElement).apply {
            className = Styles.studyBubblesShell
        }
        val star = (document.createElement("div") as HTMLElement).apply {
            className = Styles.studyBubblesStar
        }
        val bubble = (document.createElement("button") as HTMLElement).apply {
            className = Styles.studyBubblesItem
        }
        shell.appendChild(star)
        shell.appendChild(bubble)
        document.body!!.appendChild(shell)

        try {
            assertTrue(window.getComputedStyle(star).animationName != "none")
            assertEquals("blur(3px)", window.getComputedStyle(bubble).getPropertyValue("backdrop-filter"))

            shell.classList.add(Styles.studyBubblesLowFps)

            assertEquals("none", window.getComputedStyle(star).animationName)
            assertEquals("none", window.getComputedStyle(bubble).getPropertyValue("backdrop-filter"))
        } finally {
            shell.remove()
        }
    }

    @Test
    fun `speaks bubble text out loud only when tapped bubble is correct`() {
        assertTrue(StudyBubbleTapResult.CORRECT.shouldSpeakBubbleText())
        assertTrue(StudyBubbleTapResult.CORRECT_EXTRA_LIFE.shouldSpeakBubbleText())
        assertTrue(StudyBubbleTapResult.CORRECT_COMPLETE.shouldSpeakBubbleText())
        assertFalse(StudyBubbleTapResult.WRONG.shouldSpeakBubbleText())
        assertFalse(StudyBubbleTapResult.WRONG_GAME_OVER.shouldSpeakBubbleText())
        assertFalse(StudyBubbleTapResult.IGNORED.shouldSpeakBubbleText())

        assertEquals(
            listOf("Xin chào.", "Chào buổi sáng.", "Hẹn gặp lại."),
            studyBubblePreloadTexts(
                sentences = listOf(
                    StudyBubbleSentence("1", "Good morning.", "  Chào buổi sáng.  "),
                    StudyBubbleSentence("2", "Hello.", "Xin chào."),
                    StudyBubbleSentence("3", "Dup.", "Chào buổi sáng."),
                    StudyBubbleSentence("4", "See you.", "Hẹn gặp lại."),
                ),
                currentPrompt = StudyBubbleSentence("2", "Hello.", "Xin chào."),
            ),
        )

        val scope = CoroutineScope(Dispatchers.Unconfined)
        val cached = mutableMapOf(
            SpeechRequest("Xin chào.", "vi") to "data:audio/mpeg;base64,cached-hello",
        )
        val pendingFetches = mutableMapOf<String, CompletableDeferred<String>>()
        val fetchedRequests = mutableListOf<SpeechRequest>()
        val playedUrls = mutableListOf<String>()
        var primedCount = 0
        var stoppedCount = 0

        val controller = StudyBubblesSpeechController(
            scope = scope,
            textLanguageTag = "vi",
            lookupCachedUrl = { cached[it] },
            fetchSpeechUrl = { request ->
                fetchedRequests += request
                pendingFetches.getOrPut(request.text) { CompletableDeferred() }.await()
            },
            primePlayback = { primedCount += 1 },
            playSpeech = { playedUrls += it },
            stopSpeech = { stoppedCount += 1 },
        )

        // Wrong or ignored taps never speak or fetch audio.
        controller.onTapOutcome("Sai rồi.", StudyBubbleTapResult.WRONG)
        controller.onTapOutcome("Sai rồi.", StudyBubbleTapResult.WRONG_GAME_OVER)
        controller.onTapOutcome("Xin chào.", StudyBubbleTapResult.IGNORED)
        assertTrue(playedUrls.isEmpty())
        assertTrue(fetchedRequests.isEmpty())
        assertEquals(0, primedCount)

        // Cached correct tap plays immediately without needing priming or network fetch.
        controller.onTapOutcome("  Xin chào.  ", StudyBubbleTapResult.CORRECT)
        assertEquals(listOf("data:audio/mpeg;base64,cached-hello"), playedUrls)
        assertTrue(fetchedRequests.isEmpty())
        assertEquals(0, primedCount)

        // Uncached correct tap primes audio and plays once fetched; stale slower tap is superseded.
        controller.onTapOutcome("Chào buổi sáng.", StudyBubbleTapResult.CORRECT_EXTRA_LIFE)
        assertEquals(1, primedCount)
        assertEquals(listOf(SpeechRequest("Chào buổi sáng.", "vi")), fetchedRequests)
        assertEquals(1, playedUrls.size)

        controller.onTapOutcome("Hẹn gặp lại.", StudyBubbleTapResult.CORRECT_COMPLETE)
        assertEquals(2, primedCount)
        assertEquals(2, fetchedRequests.size)

        // Slower earlier phrase finishes first -> ignored because a newer correct bubble was tapped.
        pendingFetches.getValue("Chào buổi sáng.").complete("data:audio/mpeg;base64,morning")
        assertEquals(listOf("data:audio/mpeg;base64,cached-hello"), playedUrls)

        // Latest correct phrase finishes -> spoken out loud!
        pendingFetches.getValue("Hẹn gặp lại.").complete("data:audio/mpeg;base64,see-you")
        assertEquals(
            listOf(
                "data:audio/mpeg;base64,cached-hello",
                "data:audio/mpeg;base64,see-you",
            ),
            playedUrls,
        )

        // Subsequent tap of an already-fetched phrase plays synchronously from memory cache.
        controller.onTapOutcome("Chào buổi sáng.", StudyBubbleTapResult.CORRECT)
        assertEquals(
            listOf(
                "data:audio/mpeg;base64,cached-hello",
                "data:audio/mpeg;base64,see-you",
                "data:audio/mpeg;base64,morning",
            ),
            playedUrls,
        )
        assertEquals(2, fetchedRequests.size)

        // Reset stops active speech and suppresses any in-flight tap playback.
        controller.onTapOutcome("Tạm biệt.", StudyBubbleTapResult.CORRECT)
        controller.reset()
        pendingFetches.getValue("Tạm biệt.").complete("data:audio/mpeg;base64,bye")
        assertEquals(1, stoppedCount)
        assertEquals(3, playedUrls.size)
    }

    private fun ensureCorrectBubbleOnScreen(
        initial: StudyBubblesGameState,
        random: Random,
    ): StudyBubblesGameState {
        var current = initial
        var guard = 0
        while (
            current.bubbles.none { !it.popping && it.targetText == current.currentPrompt?.targetText } &&
            guard < 500
        ) {
            current = stepStudyBubbles(current, dtSeconds = 0.25, random = random)
            guard += 1
        }
        return current
    }
}
