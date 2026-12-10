package apap.oneverandah.screens

import apap.oneverandah.Styles
import apap.oneverandah.i18n.stringsFor
import apap.oneverandah.model.Language
import kotlinx.browser.document
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.promise
import org.jetbrains.compose.web.renderComposable
import org.w3c.dom.HTMLButtonElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLInputElement
import org.w3c.dom.events.Event
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StudyWriteTabTest {

    private val strings = stringsFor(Language.ENGLISH)

    private fun host(): HTMLElement {
        Styles.install()
        val element = document.createElement("div") as HTMLElement
        document.body?.appendChild(element)
        return element
    }

    private fun HTMLElement.count(className: String): Int = querySelectorAll(".${className}").length

    private fun HTMLElement.select(selector: String): List<HTMLElement> {
        val nodes = querySelectorAll(selector)
        return (0 until nodes.length).map { nodes.item(it) as HTMLElement }
    }

    private fun HTMLElement.elements(className: String): List<HTMLElement> = select(".${className}")

    private fun HTMLElement.graphemes(): List<HTMLElement> = elements(Styles.studyWriteThreadGrapheme)

    private fun HTMLElement.threadInput(): HTMLInputElement =
        querySelectorAll(".${Styles.studyWriteThreadInput}").item(0) as HTMLInputElement

    private fun HTMLInputElement.type(value: String) {
        this.value = value
        dispatchEvent(Event("input"))
    }

    /** Lets the Compose frame clock apply pending state changes to the DOM. */
    private suspend fun settle() = delay(120)

    @Test
    fun `renders the thread with a blinking current letter and dimmed rest`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyWriteKeyboardPractice(sentences = listOf("A B"), strings = strings, autoFocus = false)
        }
        try {
            assertContains(element.textContent.orEmpty(), "Keyboard practice")
            assertEquals(3, element.count(Styles.studyWriteThreadGrapheme))
            val spans = element.graphemes()
            assertTrue(spans[0].classList.contains(Styles.studyWriteThreadCurrent))
            assertTrue(spans[1].classList.contains(Styles.studyWriteThreadSpace))
            assertEquals("\u00A0", spans[1].textContent)
            assertTrue(spans[2].classList.contains(Styles.studyWriteThreadPending))
            assertEquals(1, element.count(Styles.studyWriteThreadInput))
            assertEquals(0, element.count(Styles.studyWriteThreadWrong))
            settle()
            val row = element.elements(Styles.studyWriteThreadRow).single()
            assertContains(row.style.transform, "translateX(")
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `typing advances the cursor and a wrong key flashes without advancing`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyWriteKeyboardPractice(sentences = listOf("Hi"), strings = strings, autoFocus = false)
        }
        try {
            val input = element.threadInput()
            input.type("H")
            settle()
            assertTrue(element.graphemes()[0].classList.contains(Styles.studyWriteThreadTyped))
            assertTrue(element.graphemes()[1].classList.contains(Styles.studyWriteThreadCurrent))
            assertEquals("", input.value)

            input.type("x")
            settle()
            assertEquals(1, element.count(Styles.studyWriteThreadWrong))
            assertEquals("x", element.elements(Styles.studyWriteThreadWrong).single().textContent)
            assertTrue(element.graphemes()[1].classList.contains(Styles.studyWriteThreadCurrent))

            input.type("y")
            settle()
            assertEquals(1, element.count(Styles.studyWriteThreadWrong))
            assertEquals("y", element.elements(Styles.studyWriteThreadWrong).single().textContent)
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `completing the thread shows an enabled restart that resets it`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyWriteKeyboardPractice(sentences = listOf("Hi"), strings = strings, autoFocus = false)
        }
        try {
            val input = element.threadInput()
            input.type("H")
            settle()
            input.type("i")
            settle()
            assertEquals(0, element.count(Styles.studyWriteThreadCurrent))
            assertEquals(2, element.count(Styles.studyWriteThreadTyped))
            assertEquals(1, element.count(Styles.studyWriteThreadDone))
            assertContains(element.textContent.orEmpty(), "Thread complete!")
            val restart = element.querySelectorAll(".${Styles.studyWriteThreadDone} .${Styles.chip}")
                .item(0) as HTMLButtonElement
            assertEquals("Restart", restart.textContent)
            assertFalse(restart.disabled)

            restart.click()
            settle()
            assertEquals(0, element.count(Styles.studyWriteThreadDone))
            assertTrue(element.graphemes()[0].classList.contains(Styles.studyWriteThreadCurrent))
            assertTrue(element.graphemes()[1].classList.contains(Styles.studyWriteThreadPending))
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `IME composition is buffered until it commits`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyWriteKeyboardPractice(sentences = listOf("Hi"), strings = strings, autoFocus = false)
        }
        try {
            val input = element.threadInput()
            input.dispatchEvent(Event("compositionstart"))
            input.type("x")
            settle()
            assertEquals(0, element.count(Styles.studyWriteThreadWrong))
            assertEquals(0, element.count(Styles.studyWriteThreadTyped))

            input.value = "H"
            input.dispatchEvent(Event("compositionend"))
            settle()
            assertTrue(element.graphemes()[0].classList.contains(Styles.studyWriteThreadTyped))
            assertEquals("", input.value)
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `sentence prompt dims the unmatched suffix while typing`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyWriteSentenceCard(sentenceText = "I love you.", textLanguageTag = "en", strings = strings)
        }
        try {
            assertEquals(0, element.count(Styles.studyWritePromptDim))
            val field = element.querySelectorAll(".${Styles.chatInputField}").item(0) as HTMLInputElement
            field.type("I love")
            settle()
            assertEquals(1, element.count(Styles.studyWritePromptDim))
            var spans = element.elements(Styles.studyWritePrompt).single().select("span")
            assertEquals("I love", spans[0].textContent)
            assertEquals(" you.", spans[1].textContent)
            assertTrue(spans[1].classList.contains(Styles.studyWritePromptDim))

            field.type("I lx")
            settle()
            spans = element.elements(Styles.studyWritePrompt).single().select("span")
            assertEquals("I l", spans[0].textContent)
            assertEquals("ove you.", spans[1].textContent)

            field.type("")
            settle()
            assertEquals(0, element.count(Styles.studyWritePromptDim))
        } finally {
            composition.dispose()
            element.remove()
        }
    }
}
