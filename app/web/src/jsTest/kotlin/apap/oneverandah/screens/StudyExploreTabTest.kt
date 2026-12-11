package apap.oneverandah.screens

import androidx.compose.runtime.Composition
import apap.oneverandah.Styles
import apap.oneverandah.api.StudyExampleSentence
import apap.oneverandah.api.StudySentence
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyToken
import apap.oneverandah.api.StudyTokenStatus
import apap.oneverandah.api.StudyWordEmojis
import apap.oneverandah.api.wordEmojisFor
import apap.oneverandah.i18n.stringsFor
import apap.oneverandah.model.Language
import kotlinx.browser.document
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.promise
import org.jetbrains.compose.web.renderComposable
import org.w3c.dom.HTMLButtonElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.Event
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StudyExploreTabTest {

    private val strings = stringsFor(Language.ENGLISH)

    private fun session(): StudySessionResponse = StudySessionResponse(
        text = "Cat sleeps.",
        textLanguageTag = "en",
        sentences = listOf(
            StudySentence(
                text = "Cat sleeps.",
                tokens = listOf(
                    StudyToken("Cat", literalMeaning = "feline", contextualMeaning = "a small pet"),
                    StudyToken(" ", status = StudyTokenStatus.PLAIN),
                    StudyToken("sleeps", literalMeaning = "rests"),
                ),
            ),
        ),
        practiceSentences = listOf(StudyExampleSentence("The cat sleeps.", "A cat is resting.")),
        wordEmojis = listOf(StudyWordEmojis("cat", listOf("🐱"))),
    )

    private fun expectedDots(session: StudySessionResponse): List<StudyExploreDot> =
        buildStudyExploreDots(
            words = studyVocabularyRows(session.sentences),
            phrases = collectExpressPracticeSentences(session),
            emojisFor = { session.wordEmojisFor(it) },
        )

    private fun host(widthPx: Int = 1200): HTMLElement {
        Styles.install()
        val element = document.createElement("div") as HTMLElement
        element.style.width = "${widthPx}px"
        document.body?.appendChild(element)
        return element
    }

    private fun mount(
        element: HTMLElement,
        session: StudySessionResponse,
        anyLoading: Boolean = false,
        spoken: MutableList<String> = mutableListOf(),
    ): Composition = renderComposable(root = element) {
        StudyExploreTab(session = session, anyLoading = anyLoading, strings = strings, onSpeak = { spoken += it })
    }

    private fun HTMLElement.count(className: String): Int = querySelectorAll(".${className}").length

    private fun HTMLElement.elements(className: String): List<HTMLElement> {
        val nodes = querySelectorAll(".${className}")
        return (0 until nodes.length).map { nodes.item(it) as HTMLElement }
    }

    private fun HTMLElement.field(): HTMLElement = elements(Styles.studyExploreField).single()

    private fun HTMLElement.world(): HTMLElement = elements(Styles.studyExploreWorld).single()

    private fun HTMLElement.anchors(): List<HTMLElement> {
        val children = world().children
        return (0 until children.length).map { children.item(it) as HTMLElement }
    }

    private fun HTMLElement.dotButton(): HTMLButtonElement =
        querySelectorAll(".${Styles.studyExploreDot}").item(0) as HTMLButtonElement

    private fun HTMLElement.worldPanX(): Double =
        world().style.transform
            .removePrefix("translate(")
            .removeSuffix(")")
            .split(",")[0]
            .removeSuffix("px")
            .trim()
            .toDouble()

    private fun HTMLElement.moveMouseTo(x: Double, y: Double) {
        val event = Event("mousemove")
        event.asDynamic().clientX = x
        event.asDynamic().clientY = y
        dispatchEvent(event)
    }

    /** Lets the Compose frame clock apply pending state changes to the DOM. */
    private suspend fun settle() = delay(120)

    @Test
    fun `renders one hidden dot per word and phrase inside a world with kind classes and a legend`() = MainScope().promise {
        val element = host()
        val composition = mount(element, session())
        try {
            settle()
            assertEquals(1, element.count(Styles.studyExploreWorld))
            val buttons = element.elements(Styles.studyExploreDot)
            assertEquals(3, buttons.size)
            assertEquals(2, element.count(Styles.studyExploreDotWord))
            assertEquals(1, element.count(Styles.studyExploreDotPhrase))
            assertEquals(0, element.count(Styles.studyExploreParticle))
            buttons.forEach { button ->
                assertEquals(strings.chatStudyExplore.hiddenDot, button.getAttribute("aria-label"))
            }
            assertContains(element.textContent.orEmpty(), strings.chatStudyExplore.hint)
            assertContains(element.textContent.orEmpty(), strings.chatStudyExplore.legendWords)
            assertContains(element.textContent.orEmpty(), strings.chatStudyExplore.legendPhrases)
            assertEquals(2, element.count(Styles.studyExploreLegendSwatch))
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `moving the mouse right pans the world left`() = MainScope().promise {
        val element = host(widthPx = 300)
        val composition = mount(element, session())
        try {
            settle()
            val field = element.field()
            val fieldRect = field.getBoundingClientRect()
            assertTrue(
                element.world().getBoundingClientRect().width > fieldRect.width,
                "world should be wider than the viewport so panning is active",
            )
            val centerY = fieldRect.top + fieldRect.height / 2.0

            field.moveMouseTo(fieldRect.left + 5.0, centerY)
            settle()
            val leftPan = element.worldPanX()

            field.moveMouseTo(fieldRect.right - 5.0, centerY)
            settle()
            val rightPan = element.worldPanX()

            assertTrue(rightPan < leftPan, "pan should move opposite the mouse: $leftPan -> $rightPan")
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `pointer on a dot reveals its answer and marks it active`() = MainScope().promise {
        val element = host()
        val composition = mount(element, session())
        try {
            settle()
            val catIndex = expectedDots(session()).indexOfFirst { it.text == "Cat" }
            val field = element.field()
            val catAnchor = element.anchors()[catIndex]
            val center = catAnchor.getBoundingClientRect()

            field.moveMouseTo(center.left - 500.0, center.top)
            settle()
            assertEquals(0, catAnchor.count(Styles.studyExploreParticle))

            field.moveMouseTo(center.left, center.top)
            settle()
            assertEquals("Cat", catAnchor.querySelector(".${Styles.studyExploreParticleText}")?.textContent)
            assertEquals("Cat", catAnchor.dotButton().getAttribute("aria-label"))
            assertTrue(catAnchor.dotButton().classList.contains(Styles.studyExploreDotActive))
            assertContains(catAnchor.textContent.orEmpty(), "🐱")
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `dwelling on a dot speaks after a delay and leaving clears the reveal`() = MainScope().promise {
        val element = host()
        val spoken = mutableListOf<String>()
        val composition = mount(element, session(), spoken = spoken)
        try {
            settle()
            val catIndex = expectedDots(session()).indexOfFirst { it.text == "Cat" }
            val field = element.field()
            val center = element.anchors()[catIndex].getBoundingClientRect()
            field.moveMouseTo(center.left, center.top)
            settle()
            assertEquals(emptyList(), spoken)

            delay(400)
            assertEquals(listOf("Cat"), spoken)

            field.dispatchEvent(Event("mouseleave"))
            settle()
            assertEquals(0, element.count(Styles.studyExploreParticle))
            assertEquals(0, element.count(Styles.studyExploreDotActive))
            assertEquals(listOf("Cat"), spoken)
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `re-entering an already spoken dot reveals without speaking again`() = MainScope().promise {
        val element = host()
        val spoken = mutableListOf<String>()
        val composition = mount(element, session(), spoken = spoken)
        try {
            settle()
            val catIndex = expectedDots(session()).indexOfFirst { it.text == "Cat" }
            val field = element.field()
            val center = element.anchors()[catIndex].getBoundingClientRect()

            field.moveMouseTo(center.left, center.top)
            delay(400)
            assertEquals(listOf("Cat"), spoken)

            field.dispatchEvent(Event("mouseleave"))
            settle()
            field.moveMouseTo(center.left, center.top)
            settle()
            assertEquals(1, element.count(Styles.studyExploreParticleText))
            delay(300)
            assertEquals(listOf("Cat"), spoken)
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `clicking a phrase dot reveals and speaks immediately without a double dwell speech`() = MainScope().promise {
        val element = host()
        val spoken = mutableListOf<String>()
        val composition = mount(element, session(), spoken = spoken)
        try {
            settle()
            val phraseAnchor = element.anchors().first { it.dotButton().classList.contains(Styles.studyExploreDotPhrase) }
            phraseAnchor.dotButton().click()
            settle()
            assertEquals("The cat sleeps.", phraseAnchor.querySelector(".${Styles.studyExploreParticleText}")?.textContent)
            assertEquals(listOf("The cat sleeps."), spoken)
            assertEquals(4, phraseAnchor.count(Styles.studyExploreParticleMeaning))
            assertTrue(phraseAnchor.dotButton().classList.contains(Styles.studyExploreDotActive))

            delay(300)
            assertEquals(listOf("The cat sleeps."), spoken)
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `shows preparing while loading or words pending and empty when nothing is ready`() = MainScope().promise {
        val loadingElement = host()
        val loading = mount(loadingElement, session(), anyLoading = true)
        try {
            assertEquals(1, loadingElement.count(Styles.studyPreparingMeanings))
            assertEquals(0, loadingElement.count(Styles.studyExploreField))
        } finally {
            loading.dispose()
            loadingElement.remove()
        }

        val pendingElement = host()
        val pendingSession = session().let { base ->
            base.copy(
                sentences = base.sentences.map { sentence ->
                    sentence.copy(tokens = sentence.tokens.map { it.copy(status = StudyTokenStatus.PENDING) })
                },
            )
        }
        val pending = mount(pendingElement, pendingSession)
        try {
            assertEquals(1, pendingElement.count(Styles.studyPreparingMeanings))
            assertEquals(0, pendingElement.count(Styles.studyExploreField))
        } finally {
            pending.dispose()
            pendingElement.remove()
        }

        val emptyElement = host()
        val empty = mount(
            emptyElement,
            StudySessionResponse(text = "Nothing yet.", textLanguageTag = "en", sentences = emptyList()),
        )
        try {
            assertContains(emptyElement.textContent.orEmpty(), strings.chatStudyExplore.empty)
            assertEquals(0, emptyElement.count(Styles.studyExploreField))
        } finally {
            empty.dispose()
            emptyElement.remove()
        }
    }
}
