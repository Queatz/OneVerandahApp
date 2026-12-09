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