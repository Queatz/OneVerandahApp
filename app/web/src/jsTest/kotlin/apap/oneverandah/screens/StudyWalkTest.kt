package apap.oneverandah.screens

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.math.abs

class StudyWalkTest {
    private val words = listOf(
        StudyWalkWord("one", listOf("🌱", "🌻"), sentenceIndex = 0, tokenIndex = 0),
        StudyWalkWord("two", listOf("🌊"), sentenceIndex = 0, tokenIndex = 1),
    )

    @Test
    fun `practice starts only when explicitly requested and speaks at midpoint once`() {
        val ready = StudyWalkProgress()
        assertEquals(ready, startStudyWalk(ready, wordCount = 0))

        var progress = startStudyWalk(ready, wordCount = 2)
        assertEquals(StudyWalkPhase.PRACTICE, progress.phase)
        val midpointMs = requireNotNull(studyWalkWordMidpointMs(words, 0))
        val midpoint = advanceStudyWalk(
            progress.copy(elapsedMs = midpointMs - 40L),
            elapsedMs = 40L,
            words = words,
        )
        assertTrue(midpoint.speakWord)
        progress = midpoint.progress
        assertFalse(advanceStudyWalk(progress, elapsedMs = 40L, words = words).speakWord)
    }

    @Test
    fun `tokens are spaced by half a screen and move three times slower`() {
        val stream = studyWalkStreamTokens(words)
        val offsets = stream.indices.map { studyWalkTokenOffsetPercent(it, elapsedMs = 4_000L) }
        offsets.zipWithNext().forEach { (earlier, later) ->
            assertTrue(abs(STUDY_WALK_TOKEN_SPACING_PERCENT - (later - earlier)) < 0.001)
        }
        assertTrue(abs(20.0 / 3.0 -
                (STUDY_WALK_START_OFFSET_PERCENT - studyWalkTokenOffsetPercent(0, 1_000L))) < 0.001)
        assertEquals(3.0, 20.0 / STUDY_WALK_SPEED_PERCENT_PER_SECOND)
    }

    @Test
    fun `background speed boost advances the stream four times faster`() {
        val progress = StudyWalkProgress(phase = StudyWalkPhase.PRACTICE)
        val normal = advanceStudyWalk(progress, elapsedMs = 40L, words = words)
        val boosted = advanceStudyWalk(
            progress,
            elapsedMs = 40L,
            words = words,
            speedMultiplier = STUDY_WALK_SPEED_BOOST_MULTIPLIER,
        )

        assertEquals(40L, normal.progress.elapsedMs)
        assertEquals(160L, boosted.progress.elapsedMs)
    }

    @Test
    fun `emoji bob timing varies by token and words do not bob`() {
        val stream = studyWalkStreamTokens(words)
        val firstBob = requireNotNull(studyWalkEmojiBob(stream[0], tokenIndex = 0))
        val secondBob = requireNotNull(studyWalkEmojiBob(stream[1], tokenIndex = 1))
        val wordToken = stream.first { it.wordIndex != null }

        assertNotEquals(firstBob.durationMs, secondBob.durationMs)
        assertNotEquals(firstBob.delayMs, secondBob.delayMs)
        assertEquals(null, studyWalkEmojiBob(wordToken, tokenIndex = 2))
    }

    @Test
    fun `challenge pauses with a visible question at center and completes only after the stream exits`() {
        val stageEndMs = studyWalkStageEndMs(words)
        val practiceEnd = advanceStudyWalk(
            StudyWalkProgress(phase = StudyWalkPhase.PRACTICE, wordIndex = words.size, elapsedMs = stageEndMs - 40L),
            elapsedMs = 40L,
            words = words,
        )
        assertEquals(StudyWalkPhase.CHALLENGE, practiceEnd.progress.phase)
        assertEquals(0, practiceEnd.progress.wordIndex)

        val firstWordMidpointMs = requireNotNull(studyWalkWordMidpointMs(words, 0))
        val paused = advanceStudyWalk(
            practiceEnd.progress.copy(elapsedMs = firstWordMidpointMs - 40L),
            elapsedMs = 40L,
            words = words,
        )
        assertEquals(StudyWalkPhase.WAITING, paused.progress.phase)
        assertFalse(paused.speakWord)
        val firstWordTokenIndex = studyWalkStreamTokens(words).indexOfFirst { it.wordIndex == 0 }
        assertEquals(STUDY_WALK_CENTER_PERCENT, studyWalkTokenOffsetPercent(firstWordTokenIndex, paused.progress.elapsedMs))
        assertTrue(studyWalkTokenOffsetPercent(firstWordTokenIndex, paused.progress.elapsedMs) > 0.0)

        val revealed = revealStudyWalkWord(paused.progress)
        assertEquals(StudyWalkPhase.CHALLENGE, revealed.phase)
        assertTrue(revealed.revealed)
        val secondWordMidpointMs = requireNotNull(studyWalkWordMidpointMs(words, 1))
        val secondPaused = advanceStudyWalk(
            revealed,
            elapsedMs = secondWordMidpointMs - revealed.elapsedMs,
            words = words,
        )
        assertEquals(StudyWalkPhase.WAITING, secondPaused.progress.phase)
        assertEquals(1, secondPaused.progress.wordIndex)
        val secondRevealed = revealStudyWalkWord(secondPaused.progress)
        val complete = advanceStudyWalk(
            secondRevealed,
            elapsedMs = stageEndMs - secondRevealed.elapsedMs,
            words = words,
        )
        assertEquals(StudyWalkProgress(), complete.progress)
    }

    @Test
    fun `tap jump in practice speeds up and lands exactly on the next word midpoint with speech`() {
        val progress = StudyWalkProgress(phase = StudyWalkPhase.PRACTICE)
        val jumped = jumpStudyWalk(progress, words)
        val midpointMs = requireNotNull(studyWalkWordMidpointMs(words, 0))
        assertEquals(midpointMs, jumped.jumpTargetMs)

        val midFlight = advanceStudyWalk(jumped, elapsedMs = 40L, words = words)
        assertEquals(40L * STUDY_WALK_JUMP_SPEED_MULTIPLIER, midFlight.progress.elapsedMs)
        assertEquals(midpointMs, midFlight.progress.jumpTargetMs)
        assertFalse(midFlight.speakWord)

        val landed = advanceStudyWalk(
            jumped.copy(elapsedMs = midpointMs - 40L),
            elapsedMs = 40L,
            words = words,
        )
        assertTrue(landed.speakWord)
        assertEquals(midpointMs, landed.progress.elapsedMs)
        assertEquals(null, landed.progress.jumpTargetMs)
        assertEquals(1, landed.progress.wordIndex)
    }

    @Test
    fun `tap jump in challenge pauses on the next question and after reveal targets the following word`() {
        val challenge = StudyWalkProgress(phase = StudyWalkPhase.CHALLENGE)
        val jumped = jumpStudyWalk(challenge, words)
        val midpointMs = requireNotNull(studyWalkWordMidpointMs(words, 0))
        assertEquals(midpointMs, jumped.jumpTargetMs)

        val landed = advanceStudyWalk(
            jumped.copy(elapsedMs = midpointMs - 40L),
            elapsedMs = 40L,
            words = words,
        )
        assertEquals(StudyWalkPhase.WAITING, landed.progress.phase)
        assertEquals(midpointMs, landed.progress.elapsedMs)
        assertEquals(null, landed.progress.jumpTargetMs)
        assertFalse(landed.speakWord)

        val revealed = revealStudyWalkWord(landed.progress)
        val next = jumpStudyWalk(revealed, words)
        assertEquals(studyWalkWordMidpointMs(words, 1), next.jumpTargetMs)
    }

    @Test
    fun `jump is ignored outside the moving phases and finishes the stage when no words remain`() {
        val ready = StudyWalkProgress()
        assertEquals(ready, jumpStudyWalk(ready, words))
        val waiting = StudyWalkProgress(phase = StudyWalkPhase.WAITING, elapsedMs = 1_000L)
        assertEquals(waiting, jumpStudyWalk(waiting, words))
        assertEquals(ready, jumpStudyWalk(ready, emptyList()))

        val practiceDone = StudyWalkProgress(
            phase = StudyWalkPhase.PRACTICE,
            wordIndex = words.size,
            elapsedMs = 100L,
        )
        val toStageEnd = jumpStudyWalk(practiceDone, words)
        assertEquals(studyWalkStageEndMs(words), toStageEnd.jumpTargetMs)
        val ended = advanceStudyWalk(
            toStageEnd.copy(elapsedMs = studyWalkStageEndMs(words) - 40L),
            elapsedMs = 40L,
            words = words,
        )
        assertEquals(StudyWalkPhase.CHALLENGE, ended.progress.phase)
        assertEquals(null, ended.progress.jumpTargetMs)
    }

    @Test
    fun `jump speed eases out near the target and ignores the hold boost`() {
        assertEquals(STUDY_WALK_JUMP_SPEED_MULTIPLIER, studyWalkJumpSpeedMultiplier(STUDY_WALK_JUMP_EASE_MS))
        assertEquals(STUDY_WALK_JUMP_SPEED_MULTIPLIER, studyWalkJumpSpeedMultiplier(STUDY_WALK_JUMP_EASE_MS * 10))
        assertEquals(12L, studyWalkJumpSpeedMultiplier(STUDY_WALK_JUMP_EASE_MS / 2))
        assertEquals(STUDY_WALK_JUMP_MIN_MULTIPLIER, studyWalkJumpSpeedMultiplier(10L))
        assertEquals(STUDY_WALK_JUMP_MIN_MULTIPLIER, studyWalkJumpSpeedMultiplier(0L))
        val samples = listOf(2_000L, 1_500L, 1_000L, 500L, 100L, 10L, 0L)
        samples.zipWithNext().forEach { (farther, nearer) ->
            assertTrue(studyWalkJumpSpeedMultiplier(farther) >= studyWalkJumpSpeedMultiplier(nearer))
        }

        val jumped = jumpStudyWalk(StudyWalkProgress(phase = StudyWalkPhase.PRACTICE), words)
        val boostedTick = advanceStudyWalk(
            jumped,
            elapsedMs = 40L,
            words = words,
            speedMultiplier = STUDY_WALK_SPEED_BOOST_MULTIPLIER,
        )
        assertEquals(40L * STUDY_WALK_JUMP_SPEED_MULTIPLIER, boostedTick.progress.elapsedMs)
    }

    @Test
    fun `practice keeps moving past the old six second cutoff until every token is off screen`() {
        val afterOldDuration = advanceStudyWalk(
            StudyWalkProgress(phase = StudyWalkPhase.PRACTICE),
            elapsedMs = 6_000L,
            words = words,
        )
        assertEquals(StudyWalkPhase.PRACTICE, afterOldDuration.progress.phase)
        assertTrue(studyWalkTokenOffsetPercent(studyWalkStreamTokens(words).lastIndex, 6_000L) >
                STUDY_WALK_EXIT_OFFSET_PERCENT)

        val fullyOffScreen = advanceStudyWalk(
            StudyWalkProgress(phase = StudyWalkPhase.PRACTICE, elapsedMs = studyWalkStageEndMs(words) - 40L),
            elapsedMs = 40L,
            words = words,
        )
        assertEquals(StudyWalkPhase.CHALLENGE, fullyOffScreen.progress.phase)
        assertTrue(studyWalkTokenOffsetPercent(studyWalkStreamTokens(words).lastIndex, studyWalkStageEndMs(words)) <=
                STUDY_WALK_EXIT_OFFSET_PERCENT)
    }
}