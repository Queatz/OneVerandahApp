package apap.oneverandah.screens

import apap.oneverandah.api.StudyExampleSentence
import apap.oneverandah.api.StudyExampleToken
import apap.oneverandah.api.StudySentence
import apap.oneverandah.api.StudyToken
import apap.oneverandah.api.StudyTokenStatus
import kotlin.test.Test
import kotlin.test.assertEquals

class StudyQaOverviewTest {
    @Test
    fun `counts unique session and example phrases and words case insensitively`() {
        val counts = studyQaOverviewCounts(
            listOf(
                StudySentence(
                    text = "Hola, mundo.",
                    tokens = listOf(
                        StudyToken(
                            text = "Hola",
                            exampleSentences = listOf(
                                StudyExampleSentence(
                                    text = "Hola, ejemplo.",
                                    tokens = listOf(StudyExampleToken("hola"), StudyExampleToken("mundo")),
                                ),
                                StudyExampleSentence(
                                    text = "Chào bạn.",
                                    tokens = listOf(StudyExampleToken("chào"), StudyExampleToken("bạn")),
                                ),
                            ),
                        ),
                        StudyToken(
                            text = "mundo",
                            exampleSentences = listOf(
                                StudyExampleSentence(
                                    text = " HOLA, EJEMPLO. ",
                                    tokens = listOf(StudyExampleToken("EJEMPLO"), StudyExampleToken("BẠN")),
                                ),
                            ),
                        ),
                    ),
                ),
                StudySentence(
                    text = " HOLA, MUNDO. ",
                    tokens = listOf(StudyToken("HOLA")),
                ),
            ),
        )

        assertEquals(StudyQaOverviewCounts(totalPhrases = 3, totalWords = 5), counts)
    }

    @Test
    fun `skips blank phrases and punctuation while counting pending lexical tokens`() {
        val counts = studyQaOverviewCounts(
            listOf(
                StudySentence(
                    text = "  ",
                    tokens = listOf(
                        StudyToken("!", status = StudyTokenStatus.PLAIN),
                        StudyToken("wait", status = StudyTokenStatus.PENDING),
                        StudyToken("..."),
                        StudyToken(
                            "example",
                            exampleSentences = listOf(
                                StudyExampleSentence(
                                    text = "Example!",
                                    tokens = listOf(StudyExampleToken("!!!"), StudyExampleToken("READY")),
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        )

        assertEquals(StudyQaOverviewCounts(totalPhrases = 1, totalWords = 3), counts)
    }

    @Test
    fun `empty session has zero phrases and words`() {
        assertEquals(StudyQaOverviewCounts(totalPhrases = 0, totalWords = 0), studyQaOverviewCounts(emptyList()))
    }
}