package apap.oneverandah.screens

import apap.oneverandah.Styles
import apap.oneverandah.api.StudySentence
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyToken
import apap.oneverandah.api.StudyTokenStatus
import apap.oneverandah.i18n.stringsFor
import apap.oneverandah.model.Language
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.promise
import org.jetbrains.compose.web.renderComposable
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLSelectElement
import org.w3c.dom.events.Event
import org.w3c.dom.events.KeyboardEvent
import org.w3c.dom.events.KeyboardEventInit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StudyEmphasisTabTest {

    private val strings = stringsFor(Language.ENGLISH)

    private fun session() = StudySessionResponse(
        text = "I like it. She runs.",
        textLanguageTag = "en",
        sentences = listOf(
            StudySentence(
                text = "I like it.",
                tokens = listOf(
                    StudyToken("I", literalMeaning = "me", contextualMeaning = "the speaker"),
                    StudyToken(" ", status = StudyTokenStatus.PLAIN),
                    StudyToken("like", literalMeaning = "enjoy", contextualMeaning = "enjoy something"),
                    StudyToken(" it", status = StudyTokenStatus.PLAIN),
                ),
            ),
            StudySentence(
                text = "She runs.",
                tokens = listOf(
                    StudyToken("She", literalMeaning = "her", contextualMeaning = "that woman"),
                    StudyToken(" ", status = StudyTokenStatus.PLAIN),
                    StudyToken("runs", literalMeaning = "jogs", contextualMeaning = "moves fast"),
                    StudyToken(".", status = StudyTokenStatus.PLAIN),
                ),
            ),
        ),
    )

    private fun host(): HTMLElement {
        Styles.install()
        val element = document.createElement("div") as HTMLElement
        document.body?.appendChild(element)
        return element
    }

    /** Lets the Compose frame clock apply pending state changes to the DOM. */
    private suspend fun settle() = delay(120)

    private fun emphasizedWord(element: HTMLElement): String? =
        element.querySelector(".${Styles.studyEmphasisWord} b")?.textContent

    private fun meaningLine(element: HTMLElement): HTMLElement? =
        element.querySelector("p.${Styles.studyEmphasisTap}") as? HTMLElement

    private fun pressKey(key: String) {
        window.dispatchEvent(KeyboardEvent("keydown", KeyboardEventInit(key = key)))
    }

    @Test
    fun `tapping a word in the sentence jumps the emphasis to it`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyEmphasisTab(
                session = session(),
                messageId = null,
                wordImageFailed = emptyMap(),
                strings = strings,
                onRetryWordImage = { _, _ -> },
                shouldAutoPlay = false,
                onPlayToken = { _, _, _ -> },
                onPlaySentence = { },
            )
        }
        try {
            settle()
            assertEquals("I", emphasizedWord(element))
            val jumps = element.querySelectorAll(".${Styles.studyEmphasisSentence} .${Styles.studyEmphasisTap}")
            assertEquals(1, jumps.length)
            assertEquals("like", jumps.item(0)?.textContent)
            (jumps.item(0) as HTMLElement).click()
            settle()
            assertEquals("like", emphasizedWord(element))
            val jumpsAfter = element.querySelectorAll(".${Styles.studyEmphasisSentence} .${Styles.studyEmphasisTap}")
            assertEquals(1, jumpsAfter.length)
            assertEquals("I", jumpsAfter.item(0)?.textContent)
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `arrow keys move between words and wrap across sentences`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyEmphasisTab(
                session = session(),
                messageId = null,
                wordImageFailed = emptyMap(),
                strings = strings,
                onRetryWordImage = { _, _ -> },
                shouldAutoPlay = false,
                onPlayToken = { _, _, _ -> },
                onPlaySentence = { },
            )
        }
        try {
            settle()
            assertEquals("I", emphasizedWord(element))
            pressKey("ArrowRight")
            settle()
            assertEquals("like", emphasizedWord(element))
            pressKey("ArrowRight")
            settle()
            assertEquals("She", emphasizedWord(element))
            pressKey("ArrowRight")
            settle()
            assertEquals("runs", emphasizedWord(element))
            pressKey("ArrowRight")
            settle()
            assertEquals("I", emphasizedWord(element))
            pressKey("ArrowLeft")
            settle()
            assertEquals("runs", emphasizedWord(element))
            pressKey("a")
            settle()
            assertEquals("runs", emphasizedWord(element))
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `tapping the meaning hides it behind an eye button that reveals it again`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyEmphasisTab(
                session = session(),
                messageId = null,
                wordImageFailed = emptyMap(),
                strings = strings,
                onRetryWordImage = { _, _ -> },
                shouldAutoPlay = false,
                onPlayToken = { _, _, _ -> },
                onPlaySentence = { },
            )
        }
        try {
            settle()
            assertEquals("the speaker", meaningLine(element)?.textContent)
            meaningLine(element)!!.click()
            settle()
            assertNull(meaningLine(element))
            val eye = element.querySelector(".${Styles.studyPracticeRevealButton}") as? HTMLElement
            assertNotNull(eye)
            assertEquals(strings.chatEmphasis.revealMeaning, eye.getAttribute("aria-label"))
            eye.click()
            settle()
            assertEquals("the speaker", meaningLine(element)?.textContent)
            assertNull(element.querySelector(".${Styles.studyPracticeRevealButton}"))

            meaningLine(element)!!.click()
            settle()
            pressKey("ArrowRight")
            settle()
            assertEquals("like", emphasizedWord(element))
            assertEquals("enjoy something", meaningLine(element)?.textContent)
            pressKey("ArrowLeft")
            settle()
            assertEquals("I", emphasizedWord(element))
            assertNull(meaningLine(element))
            assertNotNull(element.querySelector(".${Styles.studyPracticeRevealButton}"))
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `follow-up words cover surrounding before and after modes`() {
        val session = session()
        val like = studyEmphasisWords(session).first { it.token.text == "like" }
        assertEquals(
            listOf("I", "like", " it"),
            studyEmphasisFollowUpWords(session, like, StudyEmphasisSpeakMode.SURROUNDING).map { it.token.text },
        )
        assertEquals(
            listOf("I", "like"),
            studyEmphasisFollowUpWords(session, like, StudyEmphasisSpeakMode.BEFORE).map { it.token.text },
        )
        assertEquals(
            listOf("like", " it"),
            studyEmphasisFollowUpWords(session, like, StudyEmphasisSpeakMode.AFTER).map { it.token.text },
        )
        assertTrue(studyEmphasisFollowUpWords(session, like, StudyEmphasisSpeakMode.SENTENCE).isEmpty())
        assertTrue(studyEmphasisFollowUpWords(session, like, StudyEmphasisSpeakMode.NONE).isEmpty())
    }

    @Test
    fun `follow-up words clamp at sentence edges and skip punctuation`() {
        val session = session()
        val words = studyEmphasisWords(session)
        val i = words.first { it.token.text == "I" }
        assertEquals(
            listOf("I", "like"),
            studyEmphasisFollowUpWords(session, i, StudyEmphasisSpeakMode.SURROUNDING).map { it.token.text },
        )
        assertEquals(
            listOf("I"),
            studyEmphasisFollowUpWords(session, i, StudyEmphasisSpeakMode.BEFORE).map { it.token.text },
        )
        val runs = words.first { it.token.text == "runs" }
        assertEquals(
            listOf("She", "runs"),
            studyEmphasisFollowUpWords(session, runs, StudyEmphasisSpeakMode.SURROUNDING).map { it.token.text },
        )
        assertEquals(
            listOf("runs"),
            studyEmphasisFollowUpWords(session, runs, StudyEmphasisSpeakMode.AFTER).map { it.token.text },
        )
        assertEquals(
            listOf(0, 2),
            studyEmphasisFollowUpWords(session, runs, StudyEmphasisSpeakMode.BEFORE).map { it.tokenIndex },
        )
    }

    @Test
    fun `speak mode dropdown lists all options and keeps the choice across words`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyEmphasisTab(
                session = session(),
                messageId = null,
                wordImageFailed = emptyMap(),
                strings = strings,
                onRetryWordImage = { _, _ -> },
                shouldAutoPlay = false,
                onPlayToken = { _, _, _ -> },
                onPlaySentence = { },
            )
        }
        try {
            settle()
            val select = element.querySelector(".${Styles.studyEmphasisSpeakMode}") as HTMLSelectElement
            assertEquals(5, select.options.length)
            assertEquals("SENTENCE", select.value)
            assertEquals(strings.chatEmphasis.speakSentence, select.options.item(0)?.textContent)
            assertEquals(strings.chatEmphasis.speakSurrounding, select.options.item(1)?.textContent)
            assertEquals(strings.chatEmphasis.speakBefore, select.options.item(2)?.textContent)
            assertEquals(strings.chatEmphasis.speakAfter, select.options.item(3)?.textContent)
            assertEquals(strings.chatEmphasis.speakNone, select.options.item(4)?.textContent)
            select.value = "BEFORE"
            select.dispatchEvent(Event("change"))
            settle()
            assertEquals("BEFORE", select.value)
            pressKey("ArrowRight")
            settle()
            assertEquals("like", emphasizedWord(element))
            val selectAfter = element.querySelector(".${Styles.studyEmphasisSpeakMode}") as HTMLSelectElement
            assertEquals("BEFORE", selectAfter.value)
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `tapping the emphasized word still replays it`() = MainScope().promise {
        val played = mutableListOf<Triple<Int, Int, String>>()
        val element = host()
        val composition = renderComposable(root = element) {
            StudyEmphasisTab(
                session = session(),
                messageId = null,
                wordImageFailed = emptyMap(),
                strings = strings,
                onRetryWordImage = { _, _ -> },
                shouldAutoPlay = false,
                onPlayToken = { sentenceIndex, tokenIndex, tokenText ->
                    played.add(Triple(sentenceIndex, tokenIndex, tokenText))
                },
                onPlaySentence = { },
            )
        }
        try {
            settle()
            assertTrue(played.isEmpty())
            (element.querySelector(".${Styles.studyEmphasisWord}") as HTMLElement).click()
            settle()
            assertEquals(listOf(Triple(0, 0, "I")), played)
        } finally {
            composition.dispose()
            element.remove()
        }
    }
}