package apap.oneverandah.screens

import apap.oneverandah.Styles
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyStructure
import apap.oneverandah.api.StudyStructureExample
import apap.oneverandah.api.StudyStructureVariation
import apap.oneverandah.i18n.stringsFor
import apap.oneverandah.model.Language
import kotlinx.browser.document
import org.jetbrains.compose.web.renderComposable
import org.w3c.dom.HTMLButtonElement
import org.w3c.dom.HTMLElement
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull

class StudyStructuresTabTest {
    @Test
    fun `renders patterns source examples explanation and five practice variations`() {
        Styles.install()
        val host = document.createElement("div") as HTMLElement
        document.body?.appendChild(host)
        val structure = StudyStructure(
            pattern = "[Subject] + [Object] + [Verb]",
            examplesFromText = listOf(StudyStructureExample("彼は本を読む。", "He reads a book.")),
            explanation = "The subject acts on an object with a verb.",
            variations = (1..5).map { index ->
                StudyStructureVariation(
                    text = "Sentence $index.",
                    pronunciation = "reading $index",
                    translation = "Meaning $index.",
                )
            },
        )
        val session = StudySessionResponse(
            text = "彼は本を読む。",
            textLanguageTag = "ja",
            sentences = emptyList(),
            structures = listOf(structure),
            structuresAttempted = true,
        )
        val composition = renderComposable(root = host) {
            StudyStructuresTab(
                session = session,
                strings = stringsFor(Language.ENGLISH),
                opened = true,
                onRetry = { done -> done() },
            )
        }
        try {
            assertEquals(1, host.querySelectorAll(".${Styles.studyGroupsCard}").length)
            assertEquals(1, host.querySelectorAll(".${Styles.studyGroupsTitle}").length)
            assertEquals(5, host.querySelectorAll(".${Styles.studyStructuresVariation}").length)
            assertEquals(0, host.querySelectorAll("ol, li").length)
            assertContains(host.textContent.orEmpty(), structure.pattern)
            assertContains(host.textContent.orEmpty(), "彼は本を読む。")
            assertContains(host.textContent.orEmpty(), "He reads a book.")
            assertContains(host.textContent.orEmpty(), structure.explanation)
            assertContains(host.textContent.orEmpty(), "Sentence 5.")
            assertContains(host.textContent.orEmpty(), "Meaning 5.")
            assertFalse(host.textContent.orEmpty().contains("reading"))
        } finally {
            composition.dispose()
            host.remove()
        }
    }

    @Test
    fun `renders empty result when no complex structures were found`() {
        val host = document.createElement("div") as HTMLElement
        document.body?.appendChild(host)
        val session = StudySessionResponse(
            text = "Hello.",
            textLanguageTag = "en",
            sentences = emptyList(),
            structures = emptyList(),
            structuresAttempted = true,
        )
        val composition = renderComposable(root = host) {
            StudyStructuresTab(
                session = session,
                strings = stringsFor(Language.ENGLISH),
                opened = true,
                onRetry = { done -> done() },
            )
        }
        try {
            assertContains(host.textContent.orEmpty(), "No complex sentence structures were found")
            assertEquals(0, host.querySelectorAll(".${Styles.studyGroupsCard}").length)
        } finally {
            composition.dispose()
            host.remove()
        }
    }

    @Test
    fun `renders retry after a generation error and invokes callback`() {
        val host = document.createElement("div") as HTMLElement
        document.body?.appendChild(host)
        var retries = 0
        val session = StudySessionResponse(
            text = "Hello.",
            textLanguageTag = "en",
            sentences = emptyList(),
            structuresAttempted = true,
            structuresFailed = true,
        )
        val composition = renderComposable(root = host) {
            StudyStructuresTab(
                session = session,
                strings = stringsFor(Language.ENGLISH),
                opened = true,
                onRetry = { done ->
                    retries += 1
                    done()
                },
            )
        }
        try {
            assertContains(host.textContent.orEmpty(), "Couldn't load sentence structures")
            val retry = assertNotNull(host.querySelector("button") as? HTMLButtonElement)
            retry.click()
            assertEquals(1, retries)
        } finally {
            composition.dispose()
            host.remove()
        }
    }
}