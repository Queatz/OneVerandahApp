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

class StudyPairsTabTest {

    private val strings = stringsFor(Language.ENGLISH)

    private val meanings = mapOf(
        "I" to "the speaker",
        "love" to "affection",
        "you" to "the person addressed",
    )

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

    private fun host(): HTMLElement {
        Styles.install()
        val element = document.createElement("div") as HTMLElement
        document.body?.appendChild(element)
        return element
    }

    private fun HTMLElement.count(className: String): Int = querySelectorAll(".${className}").length

    private fun HTMLElement.wordButton(): HTMLButtonElement =
        querySelectorAll(".${Styles.studyPairsWord}").item(0) as HTMLButtonElement

    private fun HTMLElement.optionButtons(): List<HTMLButtonElement> {
        val options = querySelectorAll(".${Styles.studyPairsOption}")
        return (0 until options.length).map { options.item(it) as HTMLButtonElement }
    }

    private fun HTMLElement.progressText(): String =
        querySelectorAll(".${Styles.studyPairsProgress}").item(0)?.textContent.orEmpty()

    private fun HTMLElement.correctOption(): HTMLButtonElement {
        val word = wordButton().textContent.orEmpty()
        val meaning = meanings[word] ?: error("unexpected word: $word")
        return optionButtons().first { it.textContent.orEmpty().contains(meaning) }
    }

    /** Lets the Compose frame clock apply pending state changes to the DOM. */
    private suspend fun settle() = delay(120)

    @Test
    fun `shows the counter, a spoken word and two meaning options`() = MainScope().promise {
        val played = mutableListOf<Triple<Int, Int, String>>()
        val element = host()
        val composition = renderComposable(root = element) {
            StudyPairsTab(
                session = session(),
                anyLoading = false,
                strings = strings,
                onPlayToken = { sentenceIndex, tokenIndex, text -> played.add(Triple(sentenceIndex, tokenIndex, text)) },
            )
        }
        try {
            settle()
            assertEquals("1 / 6", element.progressText())
            val word = element.wordButton().textContent.orEmpty()
            assertTrue(word in meanings, "unexpected word: $word")
            val options = element.optionButtons()
            assertEquals(2, options.size)
            assertTrue(options.any { it.textContent.orEmpty().contains(meanings.getValue(word)) })
            assertEquals(word, played.last().third)
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `a wrong pick flashes once and the card stays until the right pick`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyPairsTab(
                session = session(),
                anyLoading = false,
                strings = strings,
                onPlayToken = { _, _, _ -> },
            )
        }
        try {
            settle()
            val correct = element.correctOption()
            element.optionButtons().first { it !== correct }.click()
            settle()
            assertEquals(1, element.count(Styles.studyPairsOptionWrong))
            assertEquals("1 / 6", element.progressText())

            delay(700)
            settle()
            assertEquals(0, element.count(Styles.studyPairsOptionWrong))
            assertEquals("1 / 6", element.progressText())

            element.correctOption().click()
            settle()
            assertEquals("2 / 6", element.progressText())
            assertEquals(0, element.count(Styles.studyPairsOptionWrong))
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `tapping the word hides it for later cards until tapped again`() = MainScope().promise {
        val played = mutableListOf<Triple<Int, Int, String>>()
        val element = host()
        val composition = renderComposable(root = element) {
            StudyPairsTab(
                session = session(),
                anyLoading = false,
                strings = strings,
                onPlayToken = { sentenceIndex, tokenIndex, text -> played.add(Triple(sentenceIndex, tokenIndex, text)) },
            )
        }
        try {
            settle()
            val word = element.wordButton().textContent.orEmpty()
            val correctMeaning = meanings.getValue(word)
            val playsBefore = played.size
            element.wordButton().click()
            settle()
            assertEquals(1, element.count("${Styles.studyPairsWord} .${Styles.materialSymbols}"))
            assertEquals(word, played.last().third)
            assertTrue(played.size > playsBefore)

            element.optionButtons().first { it.textContent.orEmpty().contains(correctMeaning) }.click()
            settle()
            assertEquals("2 / 6", element.progressText())
            assertEquals(1, element.count("${Styles.studyPairsWord} .${Styles.materialSymbols}"))

            element.wordButton().click()
            settle()
            assertEquals(0, element.count("${Styles.studyPairsWord} .${Styles.materialSymbols}"))
            assertTrue(element.wordButton().textContent.orEmpty() in meanings)
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `option buttons carry the emojis of the word they belong to`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyPairsTab(
                session = session(),
                anyLoading = false,
                strings = strings,
                onPlayToken = { _, _, _ -> },
            )
        }
        try {
            settle()
            repeat(6) {
                element.optionButtons().forEach { option ->
                    val text = option.textContent.orEmpty()
                    assertEquals(text.contains("affection"), text.contains("❤️"), "emoji mismatch on: $text")
                }
                element.correctOption().click()
                settle()
            }
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `answering every card twice completes the deck and restart reshuffles`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyPairsTab(
                session = session(),
                anyLoading = false,
                strings = strings,
                onPlayToken = { _, _, _ -> },
            )
        }
        try {
            settle()
            repeat(6) {
                element.correctOption().click()
                settle()
            }
            assertContains(element.textContent.orEmpty(), "Complete!")
            assertEquals(1, element.count(Styles.studyPairsCelebration))
            val restart = element.querySelectorAll(".${Styles.studyPairsComplete} button").item(0) as HTMLButtonElement
            assertEquals("Practice again", restart.textContent)
            restart.click()
            settle()
            assertEquals("1 / 6", element.progressText())
            assertTrue(element.wordButton().textContent.orEmpty() in meanings)
        } finally {
            composition.dispose()
            element.remove()
        }
    }
}
