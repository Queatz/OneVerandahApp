package apap.oneverandah.screens

import apap.oneverandah.Styles
import apap.oneverandah.api.StudySentence
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyToken
import apap.oneverandah.api.StudyTokenStatus
import apap.oneverandah.api.StudyWordEmojis
import apap.oneverandah.i18n.stringsFor
import apap.oneverandah.model.Language
import kotlinx.browser.document
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.promise
import org.jetbrains.compose.web.renderComposable
import org.w3c.dom.HTMLButtonElement
import org.w3c.dom.HTMLElement
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StudyCheckTabTest {

    private val strings = stringsFor(Language.ENGLISH)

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
                    StudyToken("love", literalMeaning = "affection", imageUrl = "https://img/love.png"),
                    StudyToken(" ", status = StudyTokenStatus.PLAIN),
                    StudyToken("you", literalMeaning = "the person addressed"),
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

    private fun HTMLElement.count(className: String): Int = querySelectorAll(".${className}").length

    private fun HTMLElement.nextButton(): HTMLButtonElement =
        querySelectorAll(".${Styles.studyCheckNext}").item(0) as HTMLButtonElement

    /** Lets the Compose frame clock apply pending state changes to the DOM. */
    private suspend fun settle() = delay(120)

    @Test
    fun `renders the hint and one cue column per word with a next button per sentence`() {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyCheckTab(
                session = session(),
                anyLoading = false,
                messageId = "m1",
                wordImageFailed = emptyMap(),
                strings = strings,
                onPlayToken = { _, _, _ -> },
            )
        }
        try {
            assertContains(element.textContent.orEmpty(), "Speak the sentence aloud from the visual cues and meanings.")
            assertEquals(3, element.count(Styles.studyCheckWord))
            assertEquals(3, element.count(Styles.studyCheckBlank))
            assertEquals(3, element.count(Styles.studyCheckPhoto))
            assertEquals(3, element.count(Styles.studyCheckMeaning))
            assertEquals(1, element.count(Styles.studyCheckEmojiRow))
            assertEquals(1, element.count(Styles.studyCheckNext))
            assertEquals(3, element.count(Styles.studyCheckPlain))
            assertEquals("", (element.querySelectorAll(".${Styles.studyCheckBlank}").item(0) as HTMLButtonElement).textContent)
            val blanks = element.querySelectorAll(".${Styles.studyCheckBlank}")
            val widths = (0 until blanks.length).map { (blanks.item(it) as HTMLElement).offsetWidth }
            assertEquals(1, widths.toSet().size, "blank widths should be uniform: $widths")
            val next = element.nextButton()
            assertEquals(next.parentElement?.clientWidth, next.offsetWidth, "next button should span the sentence")
            assertTrue(next.previousElementSibling?.classList?.contains(Styles.studyCheckWords) == true)
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `clicking a blank reveals the word with a fade and asks for its audio`() = MainScope().promise {
        val played = mutableListOf<Triple<Int, Int, String>>()
        val element = host()
        val composition = renderComposable(root = element) {
            StudyCheckTab(
                session = session(),
                anyLoading = false,
                messageId = "m1",
                wordImageFailed = emptyMap(),
                strings = strings,
                onPlayToken = { sentenceIndex, tokenIndex, text -> played.add(Triple(sentenceIndex, tokenIndex, text)) },
            )
        }
        try {
            (element.querySelectorAll(".${Styles.studyCheckBlank}").item(1) as HTMLButtonElement).click()
            settle()
            val blank = element.querySelectorAll(".${Styles.studyCheckBlank}").item(1) as HTMLButtonElement
            assertEquals("love", blank.textContent)
            assertEquals(1, element.count(Styles.studyCheckRevealFade))
            assertEquals(listOf(Triple(0, 2, "love")), played)
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `next hides meanings then emojis then photo and reset restores them`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyCheckTab(
                session = session(),
                anyLoading = false,
                messageId = "m1",
                wordImageFailed = emptyMap(),
                strings = strings,
                onPlayToken = { _, _, _ -> },
            )
        }
        try {
            element.nextButton().click()
            settle()
            assertEquals(0, element.count(Styles.studyCheckMeaning))
            assertEquals(1, element.count(Styles.studyCheckEmojiRow))
            assertEquals(3, element.count(Styles.studyCheckPhoto))

            element.nextButton().click()
            settle()
            assertEquals(0, element.count(Styles.studyCheckEmojiRow))
            assertEquals(3, element.count(Styles.studyCheckPhoto))

            element.nextButton().click()
            settle()
            assertEquals(0, element.count(Styles.studyCheckPhoto))
            assertEquals(3, element.count(Styles.studyCheckBlank))
            val reset = element.nextButton()
            assertEquals("Reset", reset.textContent)
            assertEquals(false, reset.disabled)

            reset.click()
            settle()
            assertEquals(3, element.count(Styles.studyCheckMeaning))
            assertEquals(1, element.count(Styles.studyCheckEmojiRow))
            assertEquals(3, element.count(Styles.studyCheckPhoto))
            assertEquals("Next", element.nextButton().textContent)
        } finally {
            composition.dispose()
            element.remove()
        }
    }
}
