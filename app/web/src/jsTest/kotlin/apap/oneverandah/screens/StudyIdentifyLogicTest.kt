package apap.oneverandah.screens

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StudyIdentifyLogicTest {
    private val words = (1..8).map { StudyIdentifyWord("word$it", "image$it") }

    @Test
    fun `coins occupy a staggered grid and retain every word`() {
        val coins = layoutStudyIdentifyCoins(words, random = Random(21))
        val columns = studyIdentifyColumnCount(words.size)
        val rows = coins.groupBy { it.topPx / STUDY_IDENTIFY_COIN_SPACING_PX }

        assertEquals(words.size, coins.size)
        assertEquals(words.toSet(), coins.map { it.word }.toSet())
        assertEquals(3, columns)
        assertTrue(rows.size < coins.size)
        assertTrue(rows.values.any { it.size > 1 })
        assertTrue(coins.map { it.xPercent }.toSet().size > 1)
        assertTrue(coins.all { it.xPercent in 18.0..82.0 })
        coins.groupBy { it.topPx / STUDY_IDENTIFY_COIN_SPACING_PX }.values.forEach { row ->
            row.sortedBy { it.xPercent }.zipWithNext().forEach { (left, right) ->
                assertTrue(right.xPercent - left.xPercent >= 18.0)
            }
        }
    }

    @Test
    fun `fullscreen shifts preserve the stagger remainder`() {
        val coins = layoutStudyIdentifyCoins(words, random = Random(21))
        val shifts = coins.map(::studyIdentifyFullscreenShift)

        assertTrue(shifts.map { it.xPx }.toSet().size > 1)
        assertTrue(shifts.map { it.yPx }.toSet().size > 1)
        assertTrue(shifts.all { it.xPx in -16.0..16.0 })
        assertTrue(shifts.all { it.yPx in 0..(STUDY_IDENTIFY_STAGGER_PX + 15) })
    }

    @Test
    fun `image updates preserve the existing coin layout`() {
        val coins = layoutStudyIdentifyCoins(words, random = Random(21))
        val refreshedWords = words.map { it.copy(imageUrl = "refreshed-${it.text}") }
        val refreshedCoins = updateStudyIdentifyCoinImages(coins, refreshedWords)

        assertEquals(coins.map { it.word.text to (it.xPercent to it.topPx) }, refreshedCoins.map { it.word.text to (it.xPercent to it.topPx) })
        assertEquals(refreshedWords.associate { it.text to it.imageUrl }, refreshedCoins.associate { it.word.text to it.word.imageUrl })
    }

    @Test
    fun `examine flips freely and ready resets every coin to photo side`() {
        val initial = StudyIdentifyProgress()
        assertFalse(studyIdentifyCoinShowsWord(initial, 2))
        val examined = flipStudyIdentifyCoin(initial, coinIndex = 2, coinCount = words.size)
        assertTrue(studyIdentifyCoinShowsWord(examined, 2))
        val examinedMore = flipStudyIdentifyCoin(examined, coinIndex = 5, coinCount = words.size)
        val turnedBack = flipStudyIdentifyCoin(examinedMore, coinIndex = 2, coinCount = words.size)

        assertFalse(studyIdentifyCoinShowsWord(turnedBack, 2))
        assertEquals(setOf(5), turnedBack.flippedCoinIndexes)
        val quiz = startStudyIdentify(turnedBack, coinCount = words.size, random = Random(8))
        assertEquals(StudyIdentifyPhase.QUIZ, quiz.phase)
        assertTrue(quiz.flippedCoinIndexes.isEmpty())
        assertEquals((0 until words.size).toSet(), quiz.quizOrder.toSet())
        assertEquals(null, quiz.revealedCoinIndex)
    }

    @Test
    fun `auto unflip returns one examine coin to photo side`() {
        val flipped = StudyIdentifyProgress(flippedCoinIndexes = setOf(2, 5))

        val unflipped = unflipStudyIdentifyCoin(flipped, coinIndex = 2)

        assertFalse(studyIdentifyCoinShowsWord(unflipped, 2))
        assertTrue(studyIdentifyCoinShowsWord(unflipped, 5))
        assertEquals(setOf(5), unflipped.flippedCoinIndexes)
    }

    @Test
    fun `auto unflip is a no-op for a photo coin or during quiz`() {
        val examine = StudyIdentifyProgress()
        val quiz = StudyIdentifyProgress(
            phase = StudyIdentifyPhase.QUIZ,
            quizOrder = listOf(2),
            revealedCoinIndex = 2,
        )

        assertEquals(examine, unflipStudyIdentifyCoin(examine, coinIndex = 2))
        assertEquals(quiz, unflipStudyIdentifyCoin(quiz, coinIndex = 2))
    }

    @Test
    fun `only the glowing coin reveals and the final reveal resets the round`() {
        val firstQuiz = StudyIdentifyProgress(
            phase = StudyIdentifyPhase.QUIZ,
            quizOrder = listOf(3, 1),
        )

        val ignored = flipStudyIdentifyCoin(firstQuiz, coinIndex = 1, coinCount = words.size)
        assertEquals(firstQuiz, ignored)
        assertFalse(studyIdentifyCoinShowsWord(ignored, 1))

        val firstRevealed = flipStudyIdentifyCoin(firstQuiz, coinIndex = 3, coinCount = words.size)
        assertEquals(3, firstRevealed.revealedCoinIndex)
        assertTrue(studyIdentifyCoinShowsWord(firstRevealed, 3))
        val next = advanceStudyIdentify(firstRevealed)
        assertEquals(StudyIdentifyPhase.QUIZ, next.phase)
        assertEquals(1, next.quizPosition)
        assertEquals(null, next.revealedCoinIndex)

        val finalRevealed = flipStudyIdentifyCoin(next, coinIndex = 1, coinCount = words.size)
        assertEquals(StudyIdentifyProgress(), advanceStudyIdentify(finalRevealed))
        assertFalse(advanceStudyIdentify(firstQuiz) == StudyIdentifyProgress())
    }
}