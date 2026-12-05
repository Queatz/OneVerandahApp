package apap.oneverandah.screens

import apap.oneverandah.api.StudyExampleSentence
import apap.oneverandah.api.StudyExampleToken
import apap.oneverandah.api.StudySentence
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyToken
import apap.oneverandah.api.StudyTokenStatus
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class StudyCuesLogicTest {
    @Test
    fun `deck has one card per word in main and unique example breakdowns`() {
        val deck = collectStudyCueCards(cueSession())

        assertEquals(6, deck.size)
        assertEquals(listOf("I", "love", "you"), deck.filter { it.sourceKey == "sentence:0" }.map { it.answer })
        assertEquals(listOf("I", "love", "you"), deck.filter { it.sourceKey.startsWith("example:") }.map { it.answer })
        assertEquals("to feel affection", deck.single { it.sourceKey == "sentence:0" && it.answer == "love" }.meaning)
        assertEquals("first person", deck.single { it.sourceKey.startsWith("example:") && it.answer == "I" }.meaning)
        assertEquals("to care deeply", deck.single { it.sourceKey.startsWith("example:") && it.answer == "love" }.meaning)
    }

    @Test
    fun `deck skips punctuation and words without a cue`() {
        val session = cueSession().copy(
            sentences = listOf(
                StudySentence(
                    text = "I ! later",
                    tokens = listOf(
                        StudyToken("I", literalMeaning = "me"),
                        StudyToken(" ", status = StudyTokenStatus.PLAIN),
                        StudyToken("!", status = StudyTokenStatus.PLAIN, literalMeaning = "punctuation"),
                        StudyToken(" ", status = StudyTokenStatus.PLAIN),
                        StudyToken("later"),
                    ),
                ),
            ),
        )

        val deck = collectStudyCueCards(session)

        assertEquals(listOf("I"), deck.map { it.answer })
    }

    @Test
    fun `deck shuffles every card and late cards append without duplicates`() {
        val source = collectStudyCueCards(cueSession())
        val shuffled = buildStudyCueDeck(cueSession(), Random(14))

        assertEquals(source.size, shuffled.size)
        assertEquals(source.toSet(), shuffled.toSet())
        assertNotEquals(source, shuffled)
        assertEquals(shuffled, appendNewStudyCueCards(shuffled, source))
    }

    @Test
    fun `reveal continue and restart advance through the deck`() {
        val firstReveal = revealStudyCue(StudyCueProgress())
        assertEquals(StudyCuePhase.REVEAL, firstReveal.phase)

        val secondPrompt = continueStudyCue(firstReveal, deckSize = 2)
        assertEquals(StudyCueProgress(cardIndex = 1), secondPrompt)

        val complete = continueStudyCue(revealStudyCue(secondPrompt), deckSize = 2)
        assertEquals(StudyCueProgress(StudyCuePhase.COMPLETE, cardIndex = 2), complete)
        assertEquals(StudyCueProgress(), restartStudyCue(complete, deckSize = 2))
    }

    @Test
    fun `invalid cue transitions are no-ops`() {
        val prompt = StudyCueProgress()
        val reveal = revealStudyCue(prompt)
        val complete = StudyCueProgress(StudyCuePhase.COMPLETE, cardIndex = 1)

        assertEquals(prompt, continueStudyCue(prompt, deckSize = 2))
        assertEquals(reveal, revealStudyCue(reveal))
        assertEquals(reveal, continueStudyCue(reveal, deckSize = 0))
        assertEquals(complete, restartStudyCue(complete, deckSize = 0))
        assertTrue(restartStudyCue(prompt, deckSize = 2) == prompt)
    }

    private fun cueSession(): StudySessionResponse {
        val example = StudyExampleSentence(
            text = "I love you!",
            translation = "I care for you!",
            tokens = listOf(
                StudyExampleToken("I", translation = "me", contextualMeaning = "first person"),
                StudyExampleToken(" "),
                StudyExampleToken("love", translation = "affection", contextualMeaning = "to care deeply"),
                StudyExampleToken(" "),
                StudyExampleToken("you", translation = "you", contextualMeaning = "the person addressed"),
                StudyExampleToken("!", translation = "punctuation"),
            ),
        )
        return StudySessionResponse(
            text = "I love you.",
            textLanguageTag = "en",
            sentences = listOf(
                StudySentence(
                    text = "I love you.",
                    tokens = listOf(
                        StudyToken("I", literalMeaning = "me", contextualMeaning = "the speaker"),
                        StudyToken(" ", status = StudyTokenStatus.PLAIN),
                        StudyToken("love", literalMeaning = "affection", contextualMeaning = "to feel affection"),
                        StudyToken(" ", status = StudyTokenStatus.PLAIN),
                        StudyToken("you", literalMeaning = "the person addressed"),
                        StudyToken(".", status = StudyTokenStatus.PLAIN),
                    ),
                ).let { sentence ->
                    sentence.copy(
                        tokens = sentence.tokens.mapIndexed { index, token ->
                            if (index == 0 || index == 2) token.copy(exampleSentences = listOf(example)) else token
                        },
                    )
                },
            ),
        )
    }
}