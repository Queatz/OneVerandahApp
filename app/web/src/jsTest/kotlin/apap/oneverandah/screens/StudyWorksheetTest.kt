package apap.oneverandah.screens

import apap.oneverandah.api.StudyDescribePassage
import apap.oneverandah.api.StudyExampleSentence
import apap.oneverandah.api.StudyInspection
import apap.oneverandah.api.StudyInspectionSentence
import apap.oneverandah.api.StudyInspectionToken
import apap.oneverandah.api.StudySentence
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyStructure
import apap.oneverandah.api.StudyStructureExample
import apap.oneverandah.api.StudyStructureVariation
import apap.oneverandah.api.StudyToken
import apap.oneverandah.api.StudyTokenStatus
import apap.oneverandah.api.StudyWordEmojis
import apap.oneverandah.api.StudyWordGroup
import apap.oneverandah.api.StudyWordGroupItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StudyWorksheetTest {
    @Test
    fun `collects ready vocabulary and translated phrases once`() {
        val session = StudySessionResponse(
            text = "Hola, mundo.",
            textLanguageTag = "es",
            sentences = listOf(
                StudySentence(
                    text = "Hola, mundo.",
                    translation = "Hello, world.",
                    tokens = listOf(
                        StudyToken(
                            text = "Hola",
                            literalMeaning = "hello",
                            contextualMeaning = "greeting",
                            exampleSentences = listOf(
                                StudyExampleSentence("Hola, mundo.", "Hello, world."),
                                StudyExampleSentence("¿Dónde estás?", "Where are you?"),
                                StudyExampleSentence("Sin traducción", ""),
                            ),
                        ),
                        StudyToken(text = "mundo", literalMeaning = "world"),
                        StudyToken(
                            text = "incomplete",
                            status = StudyTokenStatus.PENDING,
                            literalMeaning = "not ready",
                        ),
                        StudyToken(
                            text = "example-only",
                            exampleSentences = listOf(StudyExampleSentence("Only an example", "Solo un ejemplo")),
                        ),
                    ),
                ),
            ),
            practiceSentences = listOf(
                StudyExampleSentence("¿Dónde estás?", "Where are you?"),
                StudyExampleSentence("No translation", ""),
            ),
        )

        assertEquals(
            StudyWorksheetContent(
                vocabulary = listOf(
                    StudyWorksheetVocabularyItem("hello / greeting", "Hola"),
                    StudyWorksheetVocabularyItem("world", "mundo"),
                ),
                phrases = listOf(
                    StudyWorksheetPhraseItem("Hello, world.", "Hola, mundo."),
                    StudyWorksheetPhraseItem("Where are you?", "¿Dónde estás?"),
                    StudyWorksheetPhraseItem("Solo un ejemplo", "Only an example"),
                ),
            ),
            studyWorksheetContent(session),
        )
    }

    @Test
    fun `escapes content and keeps answers after the answer key page break`() {
        val session = StudySessionResponse(
            text = "Say <hello> & 'thanks'.",
            textLanguageTag = "en",
            sentences = listOf(
                StudySentence(
                    text = "Say <hello> & 'thanks'.",
                    translation = "Diga \"sí\" & <por favor>",
                    tokens = listOf(StudyToken(text = "<hello>", literalMeaning = "salutation & 'greeting'")),
                ),
            ),
        )
        val html = assertNotNull(buildStudyWorksheetHtml(session, labels))
        val exercises = html.substringBefore("<section class=\"answer-key\">")
        val answerKey = html.substringAfter("<section class=\"answer-key\">")

        assertTrue(html.contains("Diga &quot;sí&quot; &amp; &lt;por favor&gt;"))
        assertTrue(html.contains("salutation &amp; &#39;greeting&#39;"))
        assertFalse(exercises.contains("&lt;hello&gt;"))
        assertTrue(answerKey.contains("&lt;hello&gt;"))
        assertTrue(html.contains("break-before: page"))
    }

    @Test
    fun `empty worksheet has no printable html`() {
        val session = StudySessionResponse(
            text = "Unfinished",
            textLanguageTag = "es",
            sentences = listOf(
                StudySentence(
                    text = "Unfinished phrase",
                    tokens = listOf(StudyToken(text = "unfinished", status = StudyTokenStatus.PENDING)),
                ),
            ),
        )

        assertTrue(studyWorksheetContent(session).isEmpty)
        assertNull(buildStudyWorksheetHtml(session, labels))
    }

    @Test
    fun `availability tracks which section data the session has`() {
        val bare = StudySessionResponse(
            text = "Hola",
            textLanguageTag = "es",
            sentences = listOf(
                StudySentence(text = "Hola", tokens = listOf(StudyToken(text = "Hola", literalMeaning = "hello"))),
            ),
        )
        assertEquals(
            listOf(
                StudyWorksheetSection.CORE,
                StudyWorksheetSection.READ,
                StudyWorksheetSection.CUES,
                StudyWorksheetSection.CHECK,
            ),
            availableStudyWorksheetSections(bare),
        )
        assertEquals(StudyWorksheetSection.entries.toList(), availableStudyWorksheetSections(fullSession()))
    }

    @Test
    fun `default sections keep the worksheet core-only`() {
        val html = assertNotNull(buildStudyWorksheetHtml(fullSession(), labels))
        assertTrue(html.contains("<div class=\"exercise vocabulary\">"))
        assertTrue(html.contains("<p class=\"instructions\">"))
        assertTrue(html.contains("section + section { break-before: page"))
        assertFalse(html.contains("<h2>Translation</h2>"))
        assertFalse(html.contains("<div class=\"cues-grid\">"))
        assertFalse(html.contains("<div class=\"check-blank\">"))
        assertFalse(html.contains("<p class=\"read-sentence\">"))
        assertFalse(html.contains("<p class=\"act-cues\">"))
    }

    @Test
    fun `builds only the selected sections with inline highlight colors`() {
        val html = assertNotNull(
            buildStudyWorksheetHtml(fullSession(), labels, setOf(StudyWorksheetSection.TRANSLATION, StudyWorksheetSection.GROUPS)),
        )
        assertTrue(html.contains("<h2>Translation</h2>"))
        assertTrue(html.contains("<h2>Groups</h2>"))
        assertTrue(html.contains("style=\"background-color:#d8eaff\""))
        assertFalse(html.contains("var(--"))
        assertFalse(html.contains("<p class=\"instructions\">"))
        assertFalse(html.contains("<div class=\"exercise vocabulary\">"))
        assertFalse(html.contains("<div class=\"cues-grid\">"))
        assertFalse(html.contains("<div class=\"check-blank\">"))
        assertFalse(html.contains("<p class=\"read-sentence\">"))
        assertFalse(html.contains("<p class=\"act-cues\">"))
        assertFalse(html.contains("<section class=\"answer-key\">"))
    }

    @Test
    fun `renders describe groups and structures in a print-friendly way`() {
        val html = assertNotNull(
            buildStudyWorksheetHtml(
                fullSession(),
                labels,
                setOf(StudyWorksheetSection.DESCRIBE, StudyWorksheetSection.GROUPS, StudyWorksheetSection.STRUCTURES),
            ),
        )
        assertTrue(html.contains("<h3>My day</h3>"))
        assertTrue(html.contains("style=\"background-color:#d8eaff\""))
        assertTrue(html.contains("<h3>Greetings</h3>"))
        assertTrue(html.contains("👋 Hola — hello (In this text) → 👋 Adiós — goodbye"))
        assertTrue(html.contains("Use with friends."))
        assertTrue(html.contains("<h3>Greeting + noun</h3>"))
        assertTrue(html.contains("A greeting followed by a noun."))
        assertTrue(html.contains("<p class=\"prompt\">Hola amigo</p>"))
        assertTrue(html.contains("<p class=\"translation\">Hello friend</p>"))
    }

    @Test
    fun `read section lists sentences and practice phrases`() {
        val html = assertNotNull(buildStudyWorksheetHtml(fullSession(), labels, setOf(StudyWorksheetSection.READ)))
        assertTrue(html.contains("<p class=\"read-sentence\">Hola mundo</p>"))
        assertTrue(html.contains("<p class=\"read-sentence\">Hola amigo</p>"))
        assertTrue(html.contains("<p class=\"read-sentence\">Uno dos</p>"))
        assertTrue(html.contains("<p class=\"read-sentence\">Cinco seis</p>"))
    }

    @Test
    fun `act section gives every phrase randomized cues without immediate repeats`() {
        val html = assertNotNull(buildStudyWorksheetHtml(fullSession(), labels, setOf(StudyWorksheetSection.ACT)))
        val cueLines = Regex("<p class=\"act-cues\">(.*?)</p>").findAll(html).map { it.groupValues[1].split(" · ") }.toList()
        assertEquals(4, cueLines.size)
        val sets = listOf(STUDY_ACT_EMOTIONS, STUDY_ACT_VOLUMES, STUDY_ACT_SPEEDS, STUDY_ACT_AUDIENCES)
            .map { cues -> cues.map { "${it.emoji} ${it.label}" }.toSet() }
        cueLines.forEach { cues ->
            assertEquals(4, cues.size)
            cues.forEachIndexed { index, cue -> assertTrue(cue in sets[index], "unexpected cue: $cue") }
        }
        cueLines.zipWithNext { a, b -> assertTrue(a[0] != b[0], "emotion repeated: ${a[0]}") }
    }

    @Test
    fun `cues grid blanks answers and keeps them in the answer key`() {
        val html = assertNotNull(buildStudyWorksheetHtml(fullSession(), labels, setOf(StudyWorksheetSection.CUES)))
        val exercises = html.substringBefore("<section class=\"answer-key\">")
        val answerKey = html.substringAfter("<section class=\"answer-key\">")
        assertTrue(exercises.contains("<div class=\"cues-grid\">"))
        assertTrue(exercises.contains("<p class=\"cue-sentence\">1. <span class=\"blank\">&nbsp;&nbsp;&nbsp;&nbsp;</span>"))
        assertTrue(exercises.contains("<p class=\"cue-meaning\">greeting</p>"))
        assertTrue(exercises.contains("↑ 👋"))
        assertTrue(answerKey.contains("<div class=\"cues-key\">"))
        assertTrue(answerKey.contains("<span class=\"cues-key-item\">1. Hola</span>"))
        assertTrue(answerKey.contains("<span class=\"cues-key-item\">2. mundo</span>"))
        assertTrue(html.contains(".cues-key { display: grid; grid-template-columns: repeat(auto-fill, minmax(120px, 1fr))"))
        assertFalse(answerKey.contains("class=\"blank\""))
        assertFalse(answerKey.contains("(greeting)"))
    }

    @Test
    fun `check section prints bordered blanks without background and keeps photos`() {
        val html = assertNotNull(buildStudyWorksheetHtml(fullSession(), labels, setOf(StudyWorksheetSection.CHECK)))
        assertTrue(html.contains("<div class=\"check-blank\"></div>"))
        val blankCss = html.lines().first { it.contains(".check-blank {") }
        assertFalse(blankCss.contains("background"), "check blank must stay background-free: $blankCss")
        assertTrue(blankCss.contains("border-radius: 12px"))
        assertTrue(html.lines().first { it.contains(".check-photo {") }.contains("border-radius: 10px"))
        assertTrue(html.contains("<img class=\"check-photo\" src=\"https://example.com/hola.png\" alt=\"\">"))
        assertTrue(html.contains("<div class=\"check-photo check-photo-empty\"></div>"))
        assertTrue(html.contains("<span class=\"check-plain\"> </span>"))
        assertTrue(html.contains("<p class=\"check-meaning\"><b>hello</b></p>"))
        assertTrue(html.contains("<p class=\"check-meaning-context\">greeting</p>"))
        assertTrue(html.contains("<div class=\"check-emojis\">👋</div>"))
    }

    private fun fullSession(): StudySessionResponse {
        val inspectionSentence = StudyInspectionSentence(
            sourceText = "Hola mundo",
            translatedText = "Hello world",
            sourceTokens = listOf(StudyInspectionToken("Hola", "m1"), StudyInspectionToken(" mundo")),
            translatedTokens = listOf(StudyInspectionToken("Hello", "m1"), StudyInspectionToken(" world")),
        )
        return StudySessionResponse(
            text = "Hola mundo",
            textLanguageTag = "es",
            sentences = listOf(
                StudySentence(
                    text = "Hola mundo",
                    translation = "Hello world",
                    tokens = listOf(
                        StudyToken(
                            text = "Hola",
                            literalMeaning = "hello",
                            contextualMeaning = "greeting",
                            imageUrl = "https://example.com/hola.png",
                            exampleSentences = listOf(StudyExampleSentence("Hola amigo", "Hello friend")),
                        ),
                        StudyToken(text = " ", status = StudyTokenStatus.PLAIN),
                        StudyToken(text = "mundo", literalMeaning = "world"),
                    ),
                ),
            ),
            practiceSentences = listOf(
                StudyExampleSentence("Uno dos", "One two"),
                StudyExampleSentence("Tres cuatro", "Three four"),
                StudyExampleSentence("Cinco seis", "Five six"),
            ),
            inspection = StudyInspection(translation = "Hello world", sentences = listOf(inspectionSentence)),
            describe = listOf(
                StudyDescribePassage(
                    title = "My day",
                    text = "Hola mundo",
                    translation = "Hello world",
                    sentences = listOf(inspectionSentence),
                ),
            ),
            groups = listOf(
                StudyWordGroup(
                    name = "Greetings",
                    category = "social",
                    isOrdered = true,
                    items = listOf(
                        StudyWordGroupItem("Hola", "hello", "👋", inSession = true),
                        StudyWordGroupItem("Adiós", "goodbye", "👋"),
                    ),
                    usageNote = "Use with friends.",
                ),
            ),
            structures = listOf(
                StudyStructure(
                    pattern = "Greeting + noun",
                    examplesFromText = listOf(StudyStructureExample("Hola mundo", "Hello world")),
                    explanation = "A greeting followed by a noun.",
                    variations = listOf(StudyStructureVariation("Hola amigo", translation = "Hello friend")),
                ),
            ),
            wordEmojis = listOf(StudyWordEmojis("Hola", listOf("👋")), StudyWordEmojis("mundo", listOf("🌍"))),
        )
    }

    private val labels = StudyWorksheetLabels(
        title = "Worksheet",
        instructions = "Write the answer.",
        vocabulary = "Vocabulary",
        phrases = "Phrases",
        answerKey = "Answer key",
    )
}