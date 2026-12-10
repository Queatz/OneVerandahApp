package apap.oneverandah.screens

import apap.oneverandah.api.StudySentence
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyToken
import apap.oneverandah.api.StudyTokenStatus
import apap.oneverandah.api.StudyWordEmojis
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StudyPairsLogicTest {

    private fun session() = StudySessionResponse(
        text = "I love you.",
        textLanguageTag = "en",
        wordEmojis = listOf(StudyWordEmojis("love", listOf("❤️"))),
        sentences = listOf(
            StudySentence(
                text = "I love you.",
                tokens = listOf(
                    StudyToken("I", literalMeaning = "me", contextualMeaning = "the speaker"),
                    StudyToken(" ", status = StudyTokenStatus.PLAIN),
                    StudyToken("love", literalMeaning = "affection"),
                    StudyToken(" ", status = StudyTokenStatus.PLAIN),
                    StudyToken("you", literalMeaning = "the person addressed"),
                    StudyToken(".", status = StudyTokenStatus.PLAIN),
                ),
            ),
        ),
    )

    @Test
    fun `collects cue words with contextual meaning first`() {
        val words = collectStudyPairsWords(session())
        assertEquals(listOf("I", "love", "you"), words.map { it.text })
        assertEquals(listOf("the speaker", "affection", "the person addressed"), words.map { it.meaning })
        assertEquals(listOf(0 to 0, 0 to 2, 0 to 4), words.map { it.sentenceIndex to it.tokenIndex })
    }

    @Test
    fun `deck holds every word twice with a correct and a different option`() {
        val deck = buildStudyPairsDeck(session(), Random(7))
        assertEquals(6, deck.size)
        assertEquals(listOf(2, 2, 2), deck.groupBy { it.word.text }.values.map { it.size })
        deck.forEach { card ->
            assertEquals(2, card.options.size)
            assertEquals(card.word.meaning, card.options[card.correctIndex])
            assertEquals(2, card.options.distinct().size, "distractor must differ: ${card.options}")
            card.options.forEachIndexed { index, option ->
                val expected = if (option == "affection") listOf("❤️") else emptyList()
                assertEquals(expected, card.optionEmojis[index], "emojis must follow their word: $option")
            }
        }
        assertEquals(deck, buildStudyPairsDeck(session(), Random(7)))
    }

    @Test
    fun `deck never repeats the same word twice in a row`() {
        for (seed in 0..19) {
            val deck = buildStudyPairsDeck(session(), Random(seed.toLong()))
            deck.zipWithNext { a, b ->
                assertTrue(a.word.text != b.word.text, "seed $seed repeats ${a.word.text}: ${deck.map { it.word.text }}")
            }
        }
    }

    @Test
    fun `spread separates clashing neighbours`() {
        for (texts in listOf(listOf("A", "A", "B", "B"), listOf("A", "A", "B", "B", "C", "C"))) {
            val words = texts.mapIndexed { index, text ->
                StudyPairsWord(sentenceIndex = 0, tokenIndex = index, text = text, meaning = text)
            }
            val spread = spreadStudyPairsWords(words)
            assertEquals(words, spread.sortedBy { it.tokenIndex })
            spread.zipWithNext { a, b -> assertTrue(a.text != b.text, "clash left in ${spread.map { it.text }}") }
        }
    }

    @Test
    fun `correct answer advances and wrong answer marks the pick`() {
        val card = buildStudyPairsDeck(session(), Random(7)).first()
        val wrongIndex = 1 - card.correctIndex
        val afterWrong = answerStudyPairs(StudyPairsProgress(), card, wrongIndex)
        assertEquals(0, afterWrong.cardIndex)
        assertEquals(wrongIndex, afterWrong.wrongPick)
        assertEquals(1, afterWrong.wrongNonce)
        val againWrong = answerStudyPairs(afterWrong, card, wrongIndex)
        assertEquals(2, againWrong.wrongNonce)
        val afterCorrect = answerStudyPairs(againWrong, card, card.correctIndex)
        assertEquals(1, afterCorrect.cardIndex)
        assertNull(afterCorrect.wrongPick)
    }

    @Test
    fun `words without a distinct partner meaning are left out`() {
        val sameMeaning = StudySessionResponse(
            text = "a b",
            textLanguageTag = "en",
            sentences = listOf(
                StudySentence(
                    text = "a b",
                    tokens = listOf(
                        StudyToken("a", literalMeaning = "same"),
                        StudyToken("b", literalMeaning = "same"),
                    ),
                ),
            ),
        )
        assertTrue(buildStudyPairsDeck(sameMeaning).isEmpty())

        val noMeaning = StudySessionResponse(
            text = "a",
            textLanguageTag = "en",
            sentences = listOf(StudySentence(text = "a", tokens = listOf(StudyToken("a")))),
        )
        assertTrue(collectStudyPairsWords(noMeaning).isEmpty())
    }
}
