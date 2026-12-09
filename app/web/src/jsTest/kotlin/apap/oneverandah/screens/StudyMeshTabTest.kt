package apap.oneverandah.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import apap.oneverandah.Styles
import apap.oneverandah.api.StudyBuildElement
import apap.oneverandah.api.StudyBuildElementKind
import apap.oneverandah.api.StudyBuildState
import apap.oneverandah.api.StudyBuildStatus
import apap.oneverandah.api.StudyMeshRole
import apap.oneverandah.api.StudyMeshWord
import apap.oneverandah.api.StudyMeshWordSource
import apap.oneverandah.api.StudyMeshWorld
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.i18n.stringsFor
import apap.oneverandah.model.Language
import kotlinx.browser.document
import kotlinx.browser.window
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
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class StudyMeshTabTest {

    private val strings = stringsFor(Language.ENGLISH)

    private fun session(
        world: StudyMeshWorld? = studyMeshTestWorld(),
        text: String = "I eat rice. She eats rice. I ate rice.",
        failed: Boolean = false,
    ) = StudySessionResponse(
        text = text,
        textLanguageTag = "en",
        sentences = emptyList(),
        meshWorld = world,
        meshAttempted = true,
        meshFailed = failed,
    )

    private fun host(): HTMLElement {
        Styles.install()
        val element = document.createElement("div") as HTMLElement
        document.body?.appendChild(element)
        return element
    }

    private fun HTMLElement.button(label: String): HTMLButtonElement {
        val buttons = querySelectorAll(".${Styles.studyMeshControl}")
        for (index in 0 until buttons.length) {
            val button = buttons.item(index) as HTMLButtonElement
            if (button.textContent.orEmpty() == label) return button
        }
        error("No mesh control labelled \"$label\"")
    }

    /** Departing pieces linger for one exit animation, so they are not part of the sentence. */
    private fun HTMLElement.specimen(): String =
        querySelectorAll(".${Styles.studyMeshXray} .${Styles.studyMeshChunk}:not(.${Styles.studyMeshChunkExit})")
            .let { nodes -> (0 until nodes.length).joinToString("") { nodes.item(it)?.textContent.orEmpty() } }

    private fun HTMLElement.trail(): List<String> =
        querySelectorAll(".${Styles.studyMeshTrailStep}").let { steps ->
            (0 until steps.length).map { steps.item(it)?.textContent.orEmpty() }
        }

    /** Lets the Compose frame clock apply pending state changes to the DOM. */
    private suspend fun settle() = delay(120)

    @Test
    fun `mesh is registered once inside the exposure tab group`() {
        val groups = studySessionModeGroups()
        val exposure = groups.single { it.group == StudySessionTabGroup.EXPOSURE }
        assertEquals(1, exposure.modes.count { it == StudySessionMode.MESH })
        assertTrue(groups.filter { it.group != StudySessionTabGroup.EXPOSURE }.none { StudySessionMode.MESH in it.modes })
        assertEquals("Mesh", strings.chatMesh.tab)
    }

    @Test
    fun `opens on the first study text sentence with one chip per seed`() {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { },
            )
        }
        try {
            val chips = element.querySelectorAll(".${Styles.studyMeshSeedChip}")
            assertEquals(3, chips.length)
            assertEquals("I eat rice.", chips.item(0)?.textContent)
            assertEquals("She eats rice.", chips.item(1)?.textContent)
            val active = element.querySelectorAll(".${Styles.studyMeshSeedChipActive}")
            assertEquals(1, active.length)
            assertEquals("I eat rice.", active.item(0)?.textContent)
            assertEquals("I eat rice.", element.specimen())
            assertEquals(1, element.querySelectorAll(".${Styles.studyMeshCanvas}").length)
            assertEquals(1, element.querySelectorAll(".${Styles.studyMeshXray}").length)
            assertTrue(element.querySelectorAll(".${Styles.studyMeshChunk}").length >= 4)
            assertTrue(element.querySelectorAll(".${Styles.studyMeshDeckGroup}").length >= 4)
            assertEquals(listOf("I eat rice."), element.trail())
            assertContains(element.textContent.orEmpty(), "3 / 5 words touched")
            assertEquals(0, element.querySelectorAll(".${Styles.studyMeshPartial}").length)
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `seed chips load another study text sentence verbatim`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { },
            )
        }
        try {
            (element.querySelectorAll(".${Styles.studyMeshSeedChip}").item(1) as HTMLButtonElement).click()
            settle()
            assertEquals("She eats rice.", element.specimen())
            assertEquals(listOf("She eats rice."), element.trail())
            assertEquals(
                "She eats rice.",
                element.querySelectorAll(".${Styles.studyMeshSeedChipActive}").item(0)?.textContent,
            )
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `clause siblings sharing a sentence index each get a chip and their own specimen`() = MainScope().promise {
        val base = studyMeshTestWorld()
        val first = base.seeds[0]
        val sibling = base.seeds[1].copy(id = first.id + "-c2", sentenceIndex = first.sentenceIndex)
        val world = base.copy(seeds = listOf(first, sibling))
        val element = host()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(world = world, text = "I eat rice. She eats rice."),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { },
            )
        }
        try {
            val chips = element.querySelectorAll(".${Styles.studyMeshSeedChip}")
            assertEquals(2, chips.length)
            assertEquals("I eat rice.", chips.item(0)?.textContent)
            assertEquals("She eats rice.", chips.item(1)?.textContent)
            assertEquals("I eat rice.", element.specimen())

            (chips.item(1) as HTMLButtonElement).click()
            settle()
            assertEquals("She eats rice.", element.specimen())
            assertEquals(
                "She eats rice.",
                element.querySelectorAll(".${Styles.studyMeshSeedChipActive}").item(0)?.textContent,
            )
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    private fun HTMLElement.star(wordId: String): HTMLElement = assertNotNull(
        querySelector(".${Styles.studyMeshStar}[data-word-id='$wordId']") as? HTMLElement,
    )

    @Test
    fun `every word gets a star over a decorative canvas`() {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { },
            )
        }
        try {
            val sky = assertNotNull(element.querySelector(".${Styles.studyMeshSky}") as? HTMLElement)
            assertEquals("group", sky.getAttribute("role"))
            assertEquals(strings.chatMesh.title, sky.getAttribute("aria-label"))
            assertEquals(1, sky.querySelectorAll(".${Styles.studyMeshCanvas}[aria-hidden='true']").length)
            assertEquals(5, sky.querySelectorAll(".${Styles.studyMeshStar}").length)
            listOf("i", "she", "eat", "rice", "bread").forEach { wordId ->
                val star = element.star(wordId)
                assertEquals("button", star.getAttribute("role"))
                assertEquals("0", star.getAttribute("tabindex"))
            }
            assertEquals("bread: bread", element.star("bread").getAttribute("aria-label"))
            assertEquals("true", element.star("rice").getAttribute("aria-pressed"))
            assertEquals("false", element.star("bread").getAttribute("aria-pressed"))
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `tapping a star moves its slot exactly as the chip does`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { },
            )
        }
        try {
            element.star("bread").click()
            settle()
            assertEquals("I eat bread.", element.specimen())
            assertEquals(listOf("I eat rice.", "I eat bread."), element.trail())
            assertEquals("true", element.star("bread").getAttribute("aria-pressed"))
            assertFalse(element.button(strings.chatMesh.undo).disabled)
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `hovering a star previews and leaving restores the sentence`() = MainScope().promise {
        val element = host()
        val spoken = mutableListOf<String>()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { spoken += it },
                onRetry = { },
            )
        }
        try {
            val bread = element.star("bread")
            bread.dispatchEvent(Event("pointerenter"))
            settle()
            assertEquals("I eat bread.", element.specimen())
            assertEquals(listOf("I eat rice."), element.trail())
            delay(STUDY_MESH_PREVIEW_SPEECH_MS + 60)
            assertEquals(listOf("I eat bread."), spoken, "a hovered sentence is spoken too")

            bread.dispatchEvent(Event("pointerleave"))
            settle()
            assertEquals("I eat rice.", element.specimen())
            assertEquals(1, spoken.size, "leaving must not say the old sentence again")

            // A touch compatibility event must not strand a preview after the finger lifts.
            val touch = Event("pointerenter")
            touch.asDynamic().pointerType = "touch"
            bread.dispatchEvent(touch)
            settle()
            assertEquals("I eat rice.", element.specimen())
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `a word the sentence cannot take is dim and inert`() = MainScope().promise {
        val world = studyMeshTestWorld()
        val element = host()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(
                    world = world.copy(
                        lexicon = world.lexicon + StudyMeshWord(
                            "sleep", "sleep", null, "sleep", StudyMeshRole.VERB, StudyMeshWordSource.GENERATED,
                        ),
                    ),
                ),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { },
            )
        }
        try {
            val sleep = element.star("sleep")
            assertTrue(sleep.classList.contains(Styles.studyMeshStarInert))
            assertEquals("true", sleep.getAttribute("aria-disabled"))
            assertEquals("-1", sleep.getAttribute("tabindex"))

            sleep.click()
            settle()
            assertEquals("I eat rice.", element.specimen())
            assertEquals(listOf("I eat rice."), element.trail())
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `holding a star previews and swallows the trailing click`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { },
            )
        }
        try {
            val bread = element.star("bread")
            bread.dispatchEvent(Event("pointerdown"))
            delay(STUDY_MESH_LONG_PRESS_MS.toLong() + 120)
            assertEquals("I eat bread.", element.specimen())
            assertEquals(listOf("I eat rice."), element.trail())

            bread.click()
            bread.dispatchEvent(Event("pointerup"))
            settle()
            assertEquals("I eat rice.", element.specimen())
            assertEquals(listOf("I eat rice."), element.trail())

            bread.click()
            settle()
            assertEquals("I eat bread.", element.specimen())
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `a star drifts with the dot it covers`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { },
            )
        }
        try {
            var drifted = false
            repeat(20) {
                delay(40)
                if (element.star("bread").style.getPropertyValue("transform").contains("px")) drifted = true
            }
            assertTrue(drifted, "the star must follow its dot instead of sitting at the resting place")
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `a pointer that only sweeps the stars says nothing`() = MainScope().promise {
        val element = host()
        val spoken = mutableListOf<String>()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { spoken += it },
                onRetry = { },
            )
        }
        try {
            settle()
            val bread = element.star("bread")
            bread.dispatchEvent(Event("pointerenter"))
            delay(80)
            bread.dispatchEvent(Event("pointerleave"))
            val she = element.star("she")
            she.dispatchEvent(Event("pointerenter"))
            delay(80)
            she.dispatchEvent(Event("pointerleave"))
            settle()
            assertEquals(emptyList(), spoken, "a sweep must not queue one utterance per star")
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `audio that loads after the specimen moved on never plays`() = MainScope().promise {
        val element = host()
        val played = mutableListOf<String>()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { phrase ->
                    delay(200)
                    played += phrase
                },
                onRetry = { },
            )
        }
        try {
            val bread = element.star("bread")
            bread.dispatchEvent(Event("pointerenter"))
            delay(STUDY_MESH_PREVIEW_SPEECH_MS + 50)
            bread.dispatchEvent(Event("pointerleave"))
            delay(400)
            assertEquals(emptyList(), played, "the preview was abandoned before its audio arrived")

            (element.querySelector(".${Styles.studyMeshChip}[data-code='object:replace:bread']") as HTMLButtonElement).click()
            delay(400)
            assertEquals(listOf("I eat bread."), played, "a sentence still on screen does play")
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `tapping a tweak changes one slot and undo redo walk the trail`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { },
            )
        }
        try {
            val chip = assertNotNull(
                element.querySelector(".${Styles.studyMeshChip}[data-code='object:replace:bread']") as? HTMLButtonElement,
            )
            assertTrue(chip.classList.contains(Styles.studyMeshChipReplace))
            assertTrue(element.button(strings.chatMesh.undo).disabled)
            assertTrue(element.button(strings.chatMesh.redo).disabled)

            chip.click()
            settle()
            assertEquals("I eat bread.", element.specimen())
            assertEquals(listOf("I eat rice.", "I eat bread."), element.trail())
            assertEquals(
                1,
                element.querySelectorAll(".${Styles.studyMeshTrailStepCurrent}").length,
            )
            assertEquals(
                "I eat bread.",
                element.querySelector(".${Styles.studyMeshTrailStepCurrent}")?.textContent,
            )
            assertFalse(element.button(strings.chatMesh.undo).disabled)

            element.button(strings.chatMesh.undo).click()
            settle()
            assertEquals("I eat rice.", element.specimen())
            assertEquals(listOf("I eat rice."), element.trail())
            assertFalse(element.button(strings.chatMesh.redo).disabled)

            element.button(strings.chatMesh.redo).click()
            settle()
            assertEquals("I eat bread.", element.specimen())
            assertTrue(element.button(strings.chatMesh.redo).disabled)

            element.button(strings.chatMesh.reset).click()
            settle()
            assertEquals("I eat rice.", element.specimen())
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `long press previews a tweak without applying it`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { },
            )
        }
        try {
            val chip = assertNotNull(
                element.querySelector(".${Styles.studyMeshChip}[data-code='negation:add']") as? HTMLButtonElement,
            )
            chip.dispatchEvent(Event("pointerdown"))
            delay(STUDY_MESH_LONG_PRESS_MS.toLong() + 120)
            assertTrue(chip.classList.contains(Styles.studyMeshChipPreview))
            assertEquals("I do not eat rice.", element.specimen())
            assertContains(element.textContent.orEmpty(), strings.chatMesh.previewHint)
            assertEquals(listOf("I eat rice."), element.trail())

            // The click that ends a long press must not also apply the tweak.
            chip.click()
            chip.dispatchEvent(Event("pointerup"))
            settle()
            assertEquals("I eat rice.", element.specimen())
            assertEquals(listOf("I eat rice."), element.trail())
            assertEquals(0, element.querySelectorAll(".${Styles.studyMeshChipPreview}").length)

            chip.click()
            settle()
            assertEquals("I do not eat rice.", element.specimen())
            assertEquals(listOf("I eat rice.", "I do not eat rice."), element.trail())
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `every sentence change is spoken and a settled preview is spoken once`() = MainScope().promise {
        val element = host()
        val spoken = mutableListOf<String>()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { spoken += it },
                onRetry = { },
            )
        }
        try {
            settle()
            assertEquals(emptyList(), spoken, "opening the tab must not speak over the learner")

            (element.querySelector(".${Styles.studyMeshControl}[aria-label='${strings.chatMesh.speak}']") as HTMLButtonElement).click()
            settle()
            assertEquals(listOf("I eat rice."), spoken)

            (element.querySelector(".${Styles.studyMeshChip}[data-code='object:replace:bread']") as HTMLButtonElement).click()
            settle()
            assertEquals(listOf("I eat rice.", "I eat bread."), spoken)

            element.button(strings.chatMesh.undo).click()
            settle()
            assertEquals(listOf("I eat rice.", "I eat bread.", "I eat rice."), spoken)

            val chip = assertNotNull(
                element.querySelector(".${Styles.studyMeshChip}[data-code='negation:add']") as? HTMLButtonElement,
            )
            chip.dispatchEvent(Event("pointerdown"))
            delay(STUDY_MESH_LONG_PRESS_MS.toLong() + 120)
            assertEquals("I do not eat rice.", element.specimen())
            delay(STUDY_MESH_PREVIEW_SPEECH_MS + 60)
            assertEquals(
                listOf("I eat rice.", "I eat bread.", "I eat rice.", "I do not eat rice."),
                spoken,
                "a preview held long enough is worth saying",
            )
            chip.dispatchEvent(Event("pointerup"))
            settle()
            assertEquals(4, spoken.size, "restoring the committed sentence is not news")
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `the option in use stays visible and highlighted`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { },
            )
        }
        try {
            val rice = assertNotNull(
                element.querySelector(".${Styles.studyMeshChip}[data-code='object:replace:rice']") as? HTMLButtonElement,
            )
            assertEquals("true", rice.getAttribute("data-selected"))
            assertEquals("true", rice.getAttribute("aria-pressed"))
            assertTrue(rice.classList.contains(Styles.studyMeshChipSelected))

            (element.querySelector(".${Styles.studyMeshChip}[data-code='object:replace:bread']") as HTMLButtonElement).click()
            settle()
            val bread = assertNotNull(
                element.querySelector(".${Styles.studyMeshChip}[data-code='object:replace:bread']") as? HTMLButtonElement,
            )
            assertTrue(bread.classList.contains(Styles.studyMeshChipSelected))
            val stillThere = assertNotNull(
                element.querySelector(".${Styles.studyMeshChip}[data-code='object:replace:rice']") as? HTMLButtonElement,
            )
            assertEquals("false", stillThere.getAttribute("data-selected"))
            assertFalse(stillThere.classList.contains(Styles.studyMeshChipSelected))
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `the specimen is pinned and the deck speaks the learner language`() {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { },
            )
        }
        try {
            val specimen = assertNotNull(element.querySelector(".${Styles.studyMeshSpecimen}") as? HTMLElement)
            assertEquals("sticky", window.getComputedStyle(specimen).position)
            assertEquals(0, element.querySelectorAll(".study-mesh-note").length)
            val headings = element.querySelectorAll(".${Styles.studyMeshDeckLabel}").let { labels ->
                (0 until labels.length).map { labels.item(it)?.textContent.orEmpty() }
            }
            assertContains(headings, strings.chatMesh.groupObject)
            assertContains(headings, strings.chatMesh.groupNegation)
            val negation = assertNotNull(
                element.querySelector(".${Styles.studyMeshChip}[data-code='negation:add'] .${Styles.studyMeshChipSublabel}"),
            )
            assertEquals(strings.chatMesh.makeNegative, negation.textContent)
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `the dissected sentence leads the specimen and only punctuation is unshaded`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { },
            )
        }
        try {
            val specimen = assertNotNull(element.querySelector(".${Styles.studyMeshSpecimen}") as? HTMLElement)
            assertTrue(assertNotNull(specimen.firstElementChild).classList.contains(Styles.studyMeshXray))

            (element.querySelector(".${Styles.studyMeshChip}[data-code='negation:add']") as HTMLButtonElement).click()
            settle()
            fun background(className: String): String {
                val node = assertNotNull(specimen.querySelector(".$className") as? HTMLElement)
                return window.getComputedStyle(node).backgroundColor
            }
            listOf(Styles.studyMeshRoleSubject, Styles.studyMeshRoleVerb, Styles.studyMeshRoleParticle)
                .forEach { assertTrue(background(it) != "rgba(0, 0, 0, 0)", "$it must stay shaded") }
            assertEquals("rgba(0, 0, 0, 0)", background(Styles.studyMeshRolePunct))
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `only the changed chunk is rebuilt in the specimen`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { },
            )
        }
        try {
            fun pieces(): List<HTMLElement> =
                element.querySelectorAll(".${Styles.studyMeshXray} .${Styles.studyMeshChunk}")
                    .let { nodes -> (0 until nodes.length).map { nodes.item(it) as HTMLElement } }

            val before = pieces()
            assertEquals(4, before.size)
            (element.querySelector(".${Styles.studyMeshChip}[data-code='object:replace:bread']") as HTMLButtonElement).click()
            settle()
            val after = pieces()
            assertEquals(4, after.size)
            assertTrue(before[0] === after[0], "an untouched chunk must keep its DOM node")
            assertTrue(before[1] === after[1], "an untouched chunk must keep its DOM node")
            assertTrue(before[3] === after[3], "an untouched chunk must keep its DOM node")
            assertFalse(before[2] === after[2], "the swapped chunk must be rebuilt so its animation runs")
            assertTrue(after[2].classList.contains(Styles.studyMeshChunkReplace))
            assertEquals(1, element.querySelectorAll(".${Styles.studyMeshChunkReplace}").length)
            assertEquals(0, element.querySelectorAll(".${Styles.studyMeshChunkExit}").length)
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `a removed chunk plays its exit and then leaves the specimen`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { },
            )
        }
        try {
            fun punctLeft(): Double = assertNotNull(
                element.querySelector(".${Styles.studyMeshXray} .${Styles.studyMeshRolePunct}") as? HTMLElement,
            ).getBoundingClientRect().left

            delay(340)
            fun pieceOf(role: String): HTMLElement = assertNotNull(
                element.querySelector(".${Styles.studyMeshXray} .${Styles.studyMeshPiece}:has(.$role)") as? HTMLElement,
            )

            val before = punctLeft()
            val objectWidth = pieceOf(Styles.studyMeshRoleObject).getBoundingClientRect().width
            (element.querySelector(".${Styles.studyMeshChip}[data-code='object:remove']") as HTMLButtonElement).click()
            settle()
            assertEquals("I eat.", element.specimen())
            assertEquals(1, element.querySelectorAll(".${Styles.studyMeshChunkExit}").length)
            assertEquals(1, element.querySelectorAll(".${Styles.studyMeshPieceExit}").length)
            assertTrue(
                pieceOf(Styles.studyMeshRoleObject).getBoundingClientRect().width < objectWidth * .6,
                "the removed word must shrink towards zero width, padding included",
            )
            assertTrue(punctLeft() < before, "the words after a removed word must slide over, not jump")
            delay(STUDY_MESH_EXIT_MS + 120)
            assertEquals(0, element.querySelectorAll(".${Styles.studyMeshChunkExit}").length)
            assertEquals(3, element.querySelectorAll(".${Styles.studyMeshXray} .${Styles.studyMeshChunk}").length)
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `an added word opens its own width so the words after it slide over`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { },
            )
        }
        try {
            fun punctLeft(): Double = assertNotNull(
                element.querySelector(".${Styles.studyMeshXray} .${Styles.studyMeshRolePunct}") as? HTMLElement,
            ).getBoundingClientRect().left

            (element.querySelector(".${Styles.studyMeshChip}[data-code='object:remove']") as HTMLButtonElement).click()
            delay(STUDY_MESH_EXIT_MS + 120)
            val before = punctLeft()
            val add = assertNotNull(
                element.querySelector(".${Styles.studyMeshChip}[data-code^='object:add']") as? HTMLButtonElement,
            )
            add.click()
            settle()
            assertEquals(1, element.querySelectorAll(".${Styles.studyMeshPieceEnter}").length)
            assertTrue(punctLeft() > before, "the words after an added word must slide over, not jump")
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `the modal group is labelled tinted and removable`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(world = studyMeshModalTestWorld(), text = "I must eat rice."),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { },
            )
        }
        try {
            val headings = element.querySelectorAll(".${Styles.studyMeshDeckLabel}").let { labels ->
                (0 until labels.length).map { labels.item(it)?.textContent.orEmpty() }
            }
            assertContains(headings, strings.chatMesh.groupModal)
            assertEquals("I must eat rice.", element.specimen())
            val chips = element.querySelectorAll(".${Styles.studyMeshChip}[data-code^='modal:']")
            assertTrue(chips.length > 0, "no modal chips")
            (0 until chips.length).forEach {
                assertTrue((chips.item(it) as HTMLElement).classList.contains(Styles.studyMeshRoleModal))
            }
            (element.querySelector(".${Styles.studyMeshChip}[data-code='modal:remove']") as HTMLButtonElement).click()
            settle()
            assertEquals("I eat rice.", element.specimen())
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `deck chips wear the tint their slot wears in the specimen`() = MainScope().promise {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { },
            )
        }
        try {
            (element.querySelector(".${Styles.studyMeshChip}[data-code='negation:add']") as HTMLButtonElement).click()
            settle()
            listOf(
                "subject" to Styles.studyMeshRoleSubject,
                "verb" to Styles.studyMeshRoleVerb,
                "object" to Styles.studyMeshRoleObject,
                "mood" to Styles.studyMeshRoleParticle,
                "negation" to Styles.studyMeshRoleParticle,
                "soft" to Styles.studyMeshRoleParticle,
            ).forEach { (group, role) ->
                val chips = element.querySelectorAll(".${Styles.studyMeshChip}[data-code^='$group:']")
                assertTrue(chips.length > 0, "no chips in group $group")
                (0 until chips.length).forEach {
                    val chip = assertNotNull(chips.item(it) as? HTMLElement)
                    assertTrue(chip.classList.contains(role), "$group chip must wear $role")
                }
            }
            fun background(selector: String): String = window.getComputedStyle(
                assertNotNull(element.querySelector(selector) as? HTMLElement),
            ).backgroundColor
            listOf(Styles.studyMeshRoleSubject, Styles.studyMeshRoleObject, Styles.studyMeshRoleParticle).forEach { role ->
                assertEquals(
                    background(".${Styles.studyMeshXray} .$role"),
                    background(".${Styles.studyMeshChip}.$role[data-selected='false']"),
                    "$role chip must match its specimen tint",
                )
            }
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `reading and gloss toggles survive new mesh data`() = MainScope().promise {
        val base = studyMeshTestWorld().let { world ->
            world.copy(
                seeds = world.seeds.map { seed ->
                    seed.copy(
                        reading = "reading line",
                        chunks = seed.chunks.map { chunk -> chunk.copy(reading = "read") },
                    )
                },
            )
        }
        var current by mutableStateOf(session(world = base))
        val element = host()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = current,
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { },
            )
        }
        try {
            element.button(strings.chatMesh.toggleReading).click()
            settle()
            assertEquals(0, element.querySelectorAll(".${Styles.studyMeshReading}").length)

            current = session(
                world = base.copy(
                    lexicon = base.lexicon + StudyMeshWord(
                        "soup", "soup", null, "soup", StudyMeshRole.OBJECT, StudyMeshWordSource.GENERATED,
                    ),
                ),
            )
            settle()
            assertNotNull(
                element.querySelector(".${Styles.studyMeshChip}[data-code='object:replace:soup']"),
                "the new data must reach the deck",
            )
            assertEquals(0, element.querySelectorAll(".${Styles.studyMeshReading}").length)
            assertEquals("false", element.button(strings.chatMesh.toggleReading).getAttribute("aria-pressed"))
            assertEquals(1, element.querySelectorAll(".${Styles.studyMeshGloss}").length)
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `reading and gloss toggles hide their lines`() = MainScope().promise {
        val world = studyMeshTestWorld().let { base ->
            base.copy(
                seeds = base.seeds.map { seed ->
                    seed.copy(
                        reading = "reading line",
                        chunks = seed.chunks.map { chunk -> chunk.copy(reading = "read") },
                    )
                },
            )
        }
        val element = host()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(world = world),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { },
            )
        }
        try {
            assertEquals(1, element.querySelectorAll(".${Styles.studyMeshReading}").length)
            assertEquals(1, element.querySelectorAll(".${Styles.studyMeshGloss}").length)
            element.button(strings.chatMesh.toggleReading).click()
            element.button(strings.chatMesh.toggleGloss).click()
            settle()
            assertEquals(0, element.querySelectorAll(".${Styles.studyMeshReading}").length)
            assertEquals(0, element.querySelectorAll(".${Styles.studyMeshGloss}").length)
            assertEquals("false", element.button(strings.chatMesh.toggleReading).getAttribute("aria-pressed"))
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `failed extraction offers a retry instead of a dead end`() {
        val element = host()
        val retries = mutableListOf<StudyBuildElement>()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(world = null, failed = true),
                buildState = StudyBuildState(
                    status = StudyBuildStatus.PARTIAL,
                    failed = listOf(StudyBuildElement(StudyBuildElementKind.MESH_EXTRACT, sentenceIndex = 0)),
                ),
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { retries += it },
            )
        }
        try {
            assertContains(element.textContent.orEmpty(), strings.chatMesh.failed)
            assertEquals(0, element.querySelectorAll(".${Styles.studyMeshSeedChip}").length)
            val retry = assertNotNull(element.querySelector(".${Styles.studyMeshRetry}") as? HTMLButtonElement)
            retry.click()
            assertEquals(listOf(StudyBuildElementKind.MESH_EXTRACT), retries.map { it.kind })
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `optional step failure keeps the study text mesh playable`() {
        val element = host()
        val retries = mutableListOf<StudyBuildElement>()
        val studyTextOnly = studyMeshTestWorld().let { base ->
            base.copy(
                lexicon = base.lexicon.filter { it.source == StudyMeshWordSource.STUDY_TEXT },
                grammar = emptyList(),
                expanded = false,
                grammarReady = false,
            )
        }
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(world = studyTextOnly),
                buildState = StudyBuildState(
                    status = StudyBuildStatus.PARTIAL,
                    failed = listOf(
                        StudyBuildElement(StudyBuildElementKind.MESH_LEXICON, sentenceIndex = 0),
                        StudyBuildElement(StudyBuildElementKind.MESH_GRAMMAR, sentenceIndex = 0),
                    ),
                ),
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { retries += it },
            )
        }
        try {
            assertContains(element.textContent.orEmpty(), strings.chatMesh.partial)
            assertEquals(3, element.querySelectorAll(".${Styles.studyMeshSeedChip}").length)
            assertEquals("I eat rice.", element.specimen())
            assertTrue(element.querySelectorAll(".${Styles.studyMeshChip}").length > 0)
            (element.querySelector(".${Styles.studyMeshPartial} .${Styles.studyMeshRetry}") as HTMLButtonElement).click()
            assertEquals(
                listOf(StudyBuildElementKind.MESH_LEXICON, StudyBuildElementKind.MESH_GRAMMAR),
                retries.map { it.kind },
            )
        } finally {
            composition.dispose()
            element.remove()
        }
    }

    @Test
    fun `missing study text explains why the mesh is unavailable`() {
        val element = host()
        val composition = renderComposable(root = element) {
            StudyMeshTab(
                session = session(world = null, text = ""),
                buildState = null,
                strings = strings.chatMesh,
                onSpeak = { },
                onRetry = { },
            )
        }
        try {
            assertContains(element.textContent.orEmpty(), strings.chatMesh.noText)
            assertEquals(0, element.querySelectorAll(".${Styles.studyMeshSeedChip}").length)
            assertEquals(0, element.querySelectorAll(".${Styles.studyMeshRetry}").length)
        } finally {
            composition.dispose()
            element.remove()
        }
    }
}
