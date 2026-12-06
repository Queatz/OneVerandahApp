package apap.oneverandah.screens

import apap.oneverandah.Styles
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyWordGroup
import apap.oneverandah.api.StudyWordGroupItem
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
import kotlin.test.assertTrue

class StudyGroupsTabTest {
    @Test
    fun `renders groups with glosses emojis in-session markings dark-mode styles and tap-to-speak`() {
        Styles.install()
        val styleText = document.getElementById("app-styles")?.textContent.orEmpty()
        assertContains(styleText, "@media (prefers-color-scheme: dark)")
        assertContains(styleText, "--study-groups-match-bg: #38295C;")

        val host = document.createElement("div") as HTMLElement
        document.body?.appendChild(host)
        val spokenUrls = mutableListOf<String>()
        val tokenAudio = mutableMapOf(
            "group:မနေ့က" to "data:audio/wav;base64,yesterday",
            "group:ဒီနေ့" to "data:audio/wav;base64,today",
        )
        val session = StudySessionResponse(
            text = "ဒီနေ့ မနက်ဖြန် သွားမယ်။",
            textLanguageTag = "my",
            sentences = emptyList(),
            groups = listOf(
                StudyWordGroup(
                    name = "Relative Days",
                    category = "Ordered Sequences & Scales",
                    isOrdered = true,
                    items = listOf(
                        StudyWordGroupItem("မနေ့က", "yesterday", "⏪📅", inSession = false),
                        StudyWordGroupItem("ဒီနေ့", "today", "☀️📍", inSession = true),
                        StudyWordGroupItem("မနက်ဖြန်", "tomorrow", "🌅", inSession = true),
                    ),
                    usageNote = "Spoken Burmese uses ဒီနေ့ for today.",
                ),
            ),
            groupsAttempted = true,
        )

        val composition = renderComposable(root = host) {
            StudyGroupsTab(
                session = session,
                tokenAudio = tokenAudio,
                strings = stringsFor(Language.ENGLISH),
                opened = true,
                onRetry = { done -> done() },
                onSpeakUrl = { spokenUrls += it },
            )
        }
        try {
            val cards = host.querySelectorAll(".${Styles.studyGroupsCard}")
            assertEquals(1, cards.length)
            assertContains(host.textContent.orEmpty(), "Relative Days")
            assertContains(host.textContent.orEmpty(), "Spoken Burmese uses ဒီနေ့ for today.")
            assertEquals(2, host.querySelectorAll(".${Styles.studyGroupsArrow}").length)

            val buttons = host.querySelectorAll(".${Styles.studyGroupsItem}")
            assertEquals(3, buttons.length)
            val yesterdayBtn = buttons.item(0) as HTMLButtonElement
            val todayBtn = buttons.item(1) as HTMLButtonElement
            val tomorrowBtn = buttons.item(2) as HTMLButtonElement

            assertFalse(yesterdayBtn.classList.contains(Styles.studyGroupsItemMatch))
            assertTrue(todayBtn.classList.contains(Styles.studyGroupsItemMatch))
            assertTrue(tomorrowBtn.classList.contains(Styles.studyGroupsItemMatch))
            assertEquals(2, host.querySelectorAll(".${Styles.studyGroupsInSessionBadge}").length)

            assertContains(yesterdayBtn.textContent.orEmpty(), "⏪📅")
            assertContains(yesterdayBtn.textContent.orEmpty(), "မနေ့က")
            assertContains(yesterdayBtn.textContent.orEmpty(), "yesterday")
            assertContains(todayBtn.textContent.orEmpty(), "☀️📍")
            assertContains(todayBtn.textContent.orEmpty(), "ဒီနေ့")
            assertContains(todayBtn.textContent.orEmpty(), "today")

            yesterdayBtn.click()
            todayBtn.click()
            assertEquals(
                listOf("data:audio/wav;base64,yesterday", "data:audio/wav;base64,today"),
                spokenUrls,
            )
        } finally {
            composition.dispose()
            host.remove()
        }
    }

    @Test
    fun `renders retry button when groups generation failed and invokes retry callback`() {
        val host = document.createElement("div") as HTMLElement
        document.body?.appendChild(host)
        var retryCalls = 0
        val failedSession = StudySessionResponse(
            text = "ဒီနေ့ သွားမယ်။",
            textLanguageTag = "my",
            sentences = emptyList(),
            groupsAttempted = true,
            groupsFailed = true,
        )

        val composition = renderComposable(root = host) {
            StudyGroupsTab(
                session = failedSession,
                tokenAudio = mutableMapOf(),
                strings = stringsFor(Language.ENGLISH),
                opened = true,
                onRetry = { done ->
                    retryCalls += 1
                    done()
                },
            )
        }
        try {
            val retryButton = assertNotNull(host.querySelector("button") as? HTMLButtonElement)
            assertContains(host.textContent.orEmpty(), "Couldn't load word groups")
            retryButton.click()
            assertEquals(1, retryCalls)
        } finally {
            composition.dispose()
            host.remove()
        }
    }
}
