package apap.oneverandah.screens

import apap.oneverandah.api.StudyExampleSentence
import apap.oneverandah.api.StudySentence
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyToken
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StudyWriteLogicTest {

    @Test
    fun `sorts sentences and dissection examples shortest first`() {
        val session = StudySessionResponse(
            text = "A longer sentence. Hi.",
            textLanguageTag = "en",
            sentences = listOf(
                StudySentence(
                    text = "A longer sentence.",
                    tokens = listOf(
                        StudyToken(
                            "longer",
                            exampleSentences = listOf(StudyExampleSentence("Mid example", "နမူနာ")),
                        ),
                    ),
                ),
                StudySentence(text = "Hi.", tokens = listOf(StudyToken("Hi"))),
            ),
            practiceSentences = listOf(StudyExampleSentence("Tiny", "သေး")),
        )
        assertEquals(
            listOf("Hi.", "Tiny", "Mid example", "A longer sentence."),
            studyWriteSortedSentences(session),
        )
    }

    @Test
    fun `drops blank sentences`() {
        val session = StudySessionResponse(
            text = "Ok",
            textLanguageTag = "en",
            sentences = listOf(
                StudySentence(text = "", tokens = emptyList()),
                StudySentence(text = "   ", tokens = emptyList()),
                StudySentence(text = "Ok", tokens = listOf(StudyToken("Ok"))),
            ),
        )
        assertEquals(listOf("Ok"), studyWriteSortedSentences(session))
    }

    @Test
    fun `normalizes decomposed text to NFC`() {
        assertEquals("ế", studyWriteNormalize("e\u0302\u0301"))
    }

    @Test
    fun `graphemes keep Vietnamese clusters together`() {
        assertEquals(listOf("V", "i", "ệ", "t"), studyWriteGraphemes("Việt"))
        assertEquals(listOf("ế"), studyWriteGraphemes("e\u0302\u0301"))
    }

    @Test
    fun `graphemes follow platform clusters for Burmese`() {
        assertEquals(listOf("ကို"), studyWriteGraphemes("ကို"))
        // ICU breaks before spacing vowel signs, so "ကော်" is two clusters.
        assertEquals(listOf("ကေ", "ာ်"), studyWriteGraphemes("ကော်"))
        assertEquals(listOf("A", " ", "ကို"), studyWriteGraphemes("A ကို"))
    }

    @Test
    fun `advance types a split Burmese syllable key by key`() {
        var state = studyWriteThreadStart("ကော်")
        state = studyWriteThreadAdvance(state, "က")
        assertEquals(0, state.progress)
        state = studyWriteThreadAdvance(state, "ေ")
        assertEquals(1, state.progress)
        state = studyWriteThreadAdvance(state, "ာ")
        assertEquals(1, state.progress)
        assertEquals("ာ", state.pending)
        state = studyWriteThreadAdvance(state, "်")
        assertTrue(studyWriteThreadComplete(state))
    }

    @Test
    fun `advance consumes whole graphemes one key at a time`() {
        var state = studyWriteThreadStart("Hi")
        state = studyWriteThreadAdvance(state, "H")
        assertEquals(1, state.progress)
        assertNull(state.wrong)
        assertFalse(studyWriteThreadComplete(state))
        state = studyWriteThreadAdvance(state, "i")
        assertEquals(2, state.progress)
        assertTrue(studyWriteThreadComplete(state))
    }

    @Test
    fun `advance consumes multi-grapheme commits`() {
        val state = studyWriteThreadAdvance(studyWriteThreadStart("Hello"), "Hel")
        assertEquals(3, state.progress)
        assertEquals("", state.pending)
    }

    @Test
    fun `advance waits for a partial Burmese syllable`() {
        var state = studyWriteThreadStart("ကို")
        state = studyWriteThreadAdvance(state, "က")
        assertEquals(0, state.progress)
        assertEquals("က", state.pending)
        assertNull(state.wrong)
        state = studyWriteThreadAdvance(state, "ိ")
        assertEquals(0, state.progress)
        assertEquals("ကိ", state.pending)
        state = studyWriteThreadAdvance(state, "ု")
        assertEquals(1, state.progress)
        assertEquals("", state.pending)
        assertTrue(studyWriteThreadComplete(state))
    }

    @Test
    fun `advance accepts a whole Vietnamese cluster commit`() {
        var state = studyWriteThreadStart("Việt")
        state = studyWriteThreadAdvance(state, "V")
        state = studyWriteThreadAdvance(state, "iệ")
        assertEquals(3, state.progress)
        state = studyWriteThreadAdvance(state, "t")
        assertTrue(studyWriteThreadComplete(state))
    }

    @Test
    fun `wrong key flashes without advancing`() {
        val state = studyWriteThreadAdvance(studyWriteThreadStart("Hi"), "x")
        assertEquals(0, state.progress)
        assertEquals("x", state.wrong)
        assertEquals(1, state.wrongNonce)
        assertEquals("", state.pending)
    }

    @Test
    fun `divergence after a partial syllable clears the buffer`() {
        var state = studyWriteThreadAdvance(studyWriteThreadStart("ကို"), "က")
        state = studyWriteThreadAdvance(state, "x")
        assertEquals(0, state.progress)
        assertEquals("", state.pending)
        assertEquals("က", state.wrong)
        assertEquals(1, state.wrongNonce)
    }

    @Test
    fun `advance ignores input once complete and on empty threads`() {
        val complete = studyWriteThreadAdvance(studyWriteThreadStart("Hi"), "Hi")
        assertEquals(complete, studyWriteThreadAdvance(complete, "x"))
        assertFalse(studyWriteThreadComplete(studyWriteThreadStart("")))
    }

    @Test
    fun `common prefix is exact and case sensitive`() {
        assertEquals(3, studyWriteCommonPrefixLength("Hello", "Hel"))
        assertEquals(2, studyWriteCommonPrefixLength("Hello", "Hex"))
        assertEquals(0, studyWriteCommonPrefixLength("Hello", ""))
        assertEquals(0, studyWriteCommonPrefixLength("Hello", "hello"))
        assertEquals(5, studyWriteCommonPrefixLength("Hello", "Hello!"))
    }
}
