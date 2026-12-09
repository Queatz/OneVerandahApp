package apap.oneverandah.screens

import apap.oneverandah.api.StudyExampleSentence
import apap.oneverandah.api.StudyExampleToken
import apap.oneverandah.api.StudySentence
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyToken
import apap.oneverandah.api.StudyTokenStatus
import apap.oneverandah.api.StudyWordEmojis
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StudyCheckLogicTest {
    @Test
    fun `check lays out main sentences word by word without example sentences`() {
        val sentences = collectStudyCheckSentences(checkSession())

        assertEquals(listOf(0, 1), sentences.map { it.index })
        assertEquals(listOf("I", " ", "love", " ", "you", "."), sentences[0].words.map { it.text })
        assertEquals(listOf("I", " ", "sleep"), sentences[1].words.map { it.text })
        assertEquals(9, sentences.sumOf { it.words.size })
        val love = sentences[0].words[2]
        assertTrue(love.isCue)
        assertEquals("affection", love.literalMeaning)
        assertEquals("to feel affection", love.contextualMeaning)
        assertEquals(listOf("❤️"), love.emojis)
        assertEquals("https://img/love.png", love.imageUrl)
        assertEquals(0, love.sentenceIndex)
        assertEquals(2, love.tokenIndex)
    }

    @Test
    fun `only dissectable word tokens become cue columns`() {
        val session = checkSession().copy(
            sentences = listOf(
                StudySentence(
                    text = "I ! later",
                    tokens = listOf(
                        StudyToken("I", literalMeaning = "me"),
                        StudyToken(" ", status = StudyTokenStatus.PLAIN),
                        StudyToken("!", status = StudyTokenStatus.PLAIN, literalMeaning = "punctuation"),
                        StudyToken("later", status = StudyTokenStatus.READY),
                        StudyToken("love", literalMeaning = "affection"),
                    ),
                ),
            ),
        )

        val words = collectStudyCheckSentences(session).single().words

        assertEquals(listOf(true, false, false, false, true), words.map { it.isCue })
    }

    @Test
    fun `blank image urls normalize to null`() {
        val session = checkSession().copy(
            sentences = listOf(
                StudySentence(
                    text = "love",
                    tokens = listOf(StudyToken("love", literalMeaning = "affection", imageUrl = "   ")),
                ),
            ),
        )

        assertNull(collectStudyCheckSentences(session).single().words.single().imageUrl)
    }

    @Test
    fun `next hides meanings then emojis then photo and stops at blanks`() {
        val stages = generateSequence(StudyCheckStage.FULL, ::advanceStudyCheckStage).take(6).toList()

        assertEquals(
            listOf(
                StudyCheckStage.FULL,
                StudyCheckStage.WITHOUT_MEANINGS,
                StudyCheckStage.WITHOUT_EMOJIS,
                StudyCheckStage.WITHOUT_PHOTO,
                StudyCheckStage.WITHOUT_PHOTO,
                StudyCheckStage.WITHOUT_PHOTO,
            ),
            stages,
        )
        assertEquals(listOf(true, false, false, false), stages.take(4).map(::studyCheckShowsMeanings))
        assertEquals(listOf(true, true, false, false), stages.take(4).map(::studyCheckShowsEmojis))
        assertEquals(listOf(true, true, true, false), stages.take(4).map(::studyCheckShowsPhoto))
        assertFalse(studyCheckShowsMeanings(StudyCheckStage.WITHOUT_PHOTO))
        assertFalse(studyCheckShowsEmojis(StudyCheckStage.WITHOUT_PHOTO))
        assertFalse(studyCheckShowsPhoto(StudyCheckStage.WITHOUT_PHOTO))
    }

    private fun checkSession(): StudySessionResponse {
        val example = StudyExampleSentence(
            text = "I love rice.",
            translation = "I care for rice.",
            tokens = listOf(
                StudyExampleToken("I", translation = "me"),
                StudyExampleToken(" "),
                StudyExampleToken("love", translation = "affection"),
                StudyExampleToken(" "),
                StudyExampleToken("rice", translation = "grain"),
                StudyExampleToken("."),
            ),
        )
        return StudySessionResponse(
            text = "I love you. I sleep.",
            textLanguageTag = "en",
            wordEmojis = listOf(StudyWordEmojis("love", listOf("❤️"))),
            sentences = listOf(
                StudySentence(
                    text = "I love you.",
                    tokens = listOf(
                        StudyToken("I", literalMeaning = "me", contextualMeaning = "the speaker"),
                        StudyToken(" ", status = StudyTokenStatus.PLAIN),
                        StudyToken(
                            "love",
                            literalMeaning = "affection",
                            contextualMeaning = "to feel affection",
                            imageUrl = "https://img/love.png",
                            exampleSentences = listOf(example),
                        ),
                        StudyToken(" ", status = StudyTokenStatus.PLAIN),
                        StudyToken("you", literalMeaning = "the person addressed"),
                        StudyToken(".", status = StudyTokenStatus.PLAIN),
                    ),
                ),
                StudySentence(
                    text = "I sleep",
                    tokens = listOf(
                        StudyToken("I", literalMeaning = "me"),
                        StudyToken(" ", status = StudyTokenStatus.PLAIN),
                        StudyToken("sleep", literalMeaning = "to rest"),
                    ),
                ),
            ),
        )
    }
}
