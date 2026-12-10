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
import kotlin.math.hypot
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertNull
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

    private fun host(): HTMLElement {
        Styles.install()
        val element = document.createElement("div") as HTMLElement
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

    private fun HTMLElement.anchors(): List<HTMLElement> {
        val children = field().children
        return (0 until children.length).map { children.item(it) as HTMLElement }
    }

    private fun HTMLElement.dotButton(): HTMLButtonElement =
        querySelectorAll(".${Styles.studyExploreDot}").item(0) as HTMLButtonElement

    private fun HTMLElement.moveMouseTo(x: Double, y: Double) {
        val event = Event("mousemove")
        event.asDynamic().clientX = x
        event.asDynamic().clientY = y
        dispatchEvent(event)
    }

    /** Lets the Compose frame clock apply pending state changes to the DOM. */
    private suspend fun settle() = delay(120)

    @Test
    fun `renders one hidden dot per word and phrase with kind classes and a legend`() = MainScope().promise {
        val element = host()
        val composition = mount(element, session())
        try {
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
    fun `closer pointer gradually reveals emojis then meaning words then the answer`() = MainScope().promise {
        val element = host()
        val composition = mount(element, session())
        try {
            val session = session()
            val dots = expectedDots(session)
            val catIndex = dots.indexOfFirst { it.text == "Cat" }
            val cat = dots[catIndex]
            val field = element.field()
            val rect = field.getBoundingClientRect()
            val centerX = rect.left + cat.x * rect.width
            val centerY = rect.top + cat.y * rect.height
            val catAnchor = element.anchors()[catIndex]

            field.moveMouseTo(centerX - 400.0, centerY)
            settle()
            assertEquals(0, catAnchor.count(Styles.studyExploreParticle))

            field.moveMouseTo(centerX - 120.0, centerY)
            settle()
            val midCount = catAnchor.count(Styles.studyExploreParticle)
            assertTrue(midCount >= 1)
            assertContains(catAnchor.textContent.orEmpty(), "🐱")
            assertEquals(0, catAnchor.count(Styles.studyExploreParticleText))

            field.moveMouseTo(centerX - 40.0, centerY)
            settle()
            assertTrue(catAnchor.count(Styles.studyExploreParticle) > midCount)
            assertEquals(0, catAnchor.count(Styles.studyExploreParticleText))

            field.moveMouseTo(centerX, centerY)
            settle()
            assertEquals("Cat", catAnchor.querySelector(".${Styles.studyExploreParticleText}")?.textContent)
            assertEquals("Cat", catAnchor.dotButton().getAttribute("aria-label"))
            assertTrue(catAnchor.dotButton().classList.contains(Styles.studyExploreDotActive))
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
            val cat = expectedDots(session()).first { it.text == "Cat" }
            val field = element.field()
            val rect = field.getBoundingClientRect()
            field.moveMouseTo(rect.left + cat.x * rect.width, rect.top + cat.y * rect.height)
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
            val cat = expectedDots(session()).first { it.text == "Cat" }
            val field = element.field()
            val rect = field.getBoundingClientRect()
            val centerX = rect.left + cat.x * rect.width
            val centerY = rect.top + cat.y * rect.height

            field.moveMouseTo(centerX, centerY)
            delay(400)
            assertEquals(listOf("Cat"), spoken)

            field.dispatchEvent(Event("mouseleave"))
            settle()
            field.moveMouseTo(centerX, centerY)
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
    fun `info particles fade in and drift outward as the pointer approaches`() = MainScope().promise {
        val element = host()
        val composition = mount(element, session())
        try {
            val dots = expectedDots(session())
            val catIndex = dots.indexOfFirst { it.text == "Cat" }
            val cat = dots[catIndex]
            val field = element.field()
            val rect = field.getBoundingClientRect()
            val centerX = rect.left + cat.x * rect.width
            val centerY = rect.top + cat.y * rect.height
            val catAnchor = element.anchors()[catIndex]

            field.moveMouseTo(centerX - 120.0, centerY)
            settle()
            val far = catAnchor.elements(Styles.studyExploreParticleMeaning).first()
            val farOpacity = far.style.opacity.toDouble()
            val farRadius = hypot(far.style.left.removeSuffix("px").toDouble(), far.style.top.removeSuffix("px").toDouble())

            field.moveMouseTo(centerX - 40.0, centerY)
            settle()
            val near = catAnchor.elements(Styles.studyExploreParticleMeaning).first()
            val nearOpacity = near.style.opacity.toDouble()
            val nearRadius = hypot(near.style.left.removeSuffix("px").toDouble(), near.style.top.removeSuffix("px").toDouble())

            assertTrue(nearOpacity > farOpacity, "opacity should rise: $farOpacity -> $nearOpacity")
            assertTrue(nearRadius > farRadius, "drift should grow: $farRadius -> $nearRadius")
            assertTrue(nearRadius - farRadius <= 12.0 + 1e-6)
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
