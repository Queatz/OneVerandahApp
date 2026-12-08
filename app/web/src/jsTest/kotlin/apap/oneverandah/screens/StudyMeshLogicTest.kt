package apap.oneverandah.screens

import apap.oneverandah.api.STUDY_MESH_SCHEMA_VERSION
import apap.oneverandah.api.StudyMeshChunk
import apap.oneverandah.api.StudyMeshEngine
import apap.oneverandah.api.StudyMeshGlossHints
import apap.oneverandah.api.StudyMeshGlossPattern
import apap.oneverandah.api.StudyMeshGrammarCard
import apap.oneverandah.api.StudyMeshMood
import apap.oneverandah.api.StudyMeshParadigm
import apap.oneverandah.api.StudyMeshRealization
import apap.oneverandah.api.StudyMeshRole
import apap.oneverandah.api.StudyMeshSeed
import apap.oneverandah.api.StudyMeshSlots
import apap.oneverandah.api.StudyMeshWord
import apap.oneverandah.api.StudyMeshWordSource
import apap.oneverandah.api.StudyMeshWorld
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Small English mesh: agreement and suppletion on the verb, periphrastic negation, one expansion word. */
internal fun studyMeshTestWorld(): StudyMeshWorld {
    fun pieces(subjectSurface: String, verbSurface: String, objectText: String) = listOf(
        StudyMeshChunk(subjectSurface, null, StudyMeshRole.SUBJECT, if (subjectSurface == "I") "i" else "she", spaceAfter = true),
        StudyMeshChunk(verbSurface, null, StudyMeshRole.VERB, "eat", spaceAfter = true),
        StudyMeshChunk(objectText, null, StudyMeshRole.OBJECT, if (objectText == "rice") "rice" else "bread"),
        StudyMeshChunk(".", null, StudyMeshRole.PUNCT),
    )
    return StudyMeshWorld(
        schemaVersion = STUDY_MESH_SCHEMA_VERSION,
        seeds = listOf(
            StudyMeshSeed(
                id = "en-0",
                raw = "I eat rice.",
                gloss = "I eat rice.",
                sentenceIndex = 0,
                slots = StudyMeshSlots(subject = "i", verb = "eat", objectSlot = "rice"),
                chunks = pieces("I", "eat", "rice"),
            ),
            StudyMeshSeed(
                id = "en-1",
                raw = "She eats rice.",
                gloss = "She eats rice.",
                sentenceIndex = 1,
                slots = StudyMeshSlots(subject = "she", verb = "eat", objectSlot = "rice"),
                chunks = pieces("She", "eats", "rice"),
            ),
            StudyMeshSeed(
                id = "en-2",
                raw = "I ate rice.",
                gloss = "I ate rice.",
                sentenceIndex = 2,
                slots = StudyMeshSlots(subject = "i", verb = "eat", objectSlot = "rice", mood = StudyMeshMood.PAST),
                chunks = pieces("I", "ate", "rice"),
            ),
        ),
        lexicon = listOf(
            StudyMeshWord("i", "I", null, "I", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("she", "She", null, "she", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("eat", "eat", null, "eat", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT, transitive = true),
            StudyMeshWord("rice", "rice", null, "rice", StudyMeshRole.OBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("bread", "bread", null, "bread", StudyMeshRole.OBJECT, StudyMeshWordSource.GENERATED),
        ),
        grammar = listOf(
            StudyMeshGrammarCard(
                wordId = "eat",
                note = "Third-person singular adds -s; past is irregular.",
                realizations = listOf(
                    StudyMeshRealization("eats", mood = StudyMeshMood.PRESENT, neg = false, agreesWith = "she"),
                    StudyMeshRealization("ate", mood = StudyMeshMood.PAST, neg = false),
                ),
                glossCells = listOf(
                    StudyMeshRealization("{v}"),
                    StudyMeshRealization("ate", mood = StudyMeshMood.PAST),
                ),
            ),
        ),
        glossHints = StudyMeshGlossHints(
            moods = mapOf("past" to "did"),
            neg = "not",
            soft = "please",
            pattern = "[{subject} ]{verb}[ {object}].",
        ),
        paradigm = StudyMeshParadigm(
            realizations = listOf(
                StudyMeshRealization("{v}", mood = StudyMeshMood.PRESENT, neg = false),
                StudyMeshRealization("do not {v}", mood = StudyMeshMood.PRESENT, neg = true),
                StudyMeshRealization("did not {v}", mood = StudyMeshMood.PAST, neg = true),
                StudyMeshRealization("will {v}", mood = StudyMeshMood.WILL, neg = false),
                StudyMeshRealization("will not {v}", mood = StudyMeshMood.WILL, neg = true),
                StudyMeshRealization("{clause}, please", soft = true),
            ),
            glossCells = listOf(
                StudyMeshRealization("{v}"),
                StudyMeshRealization("do not {v}", neg = true),
                StudyMeshRealization("did not {base}", mood = StudyMeshMood.PAST, neg = true),
            ),
            punctuation = ".",
            glossPatterns = listOf(StudyMeshGlossPattern("[{subject} ]{verb}[ {object}].")),
        ),
        paradigmReady = true,
        expanded = true,
        grammarReady = true,
    )
}

class StudyMeshLogicTest {

    private val engine = StudyMeshEngine(studyMeshTestWorld())
    private val firstSeed = engine.firstSeed!!

    @Test
    fun `progress opens on the seed and counts its words as touched`() {
        val progress = studyMeshProgressFor(firstSeed)
        assertEquals(firstSeed.slots, progress.state)
        assertEquals(firstSeed.slots, progress.seed)
        assertFalse(progress.canUndo)
        assertFalse(progress.canRedo)
        assertEquals(setOf("i", "eat", "rice"), progress.touched)
    }

    @Test
    fun `apply ignores a no-op move and keeps the cursor`() {
        val progress = studyMeshProgressFor(firstSeed)
        assertEquals(progress, studyMeshApply(progress, progress.state.copy()))
        assertEquals(1, progress.history.size)
    }

    @Test
    fun `apply truncates the redo tail and accumulates touched words`() {
        val start = studyMeshProgressFor(firstSeed)
        val bread = studyMeshApply(start, start.state.copy(objectSlot = "bread"))
        val negated = studyMeshApply(bread, bread.state.copy(neg = true))
        assertEquals(3, negated.history.size)
        assertTrue(negated.canUndo)
        assertFalse(negated.canRedo)

        val back = studyMeshUndo(studyMeshUndo(negated))
        assertEquals(start.state, back.state)
        assertTrue(back.canRedo)

        val past = studyMeshApply(back, back.state.copy(mood = StudyMeshMood.PAST))
        assertEquals(2, past.history.size)
        assertFalse(past.canRedo)
        assertTrue("bread" in past.touched, "Touched words survive a branch switch")
    }

    @Test
    fun `undo and redo stay inside the walk`() {
        val start = studyMeshProgressFor(firstSeed)
        assertEquals(start, studyMeshUndo(start))
        assertEquals(start, studyMeshRedo(start))
        val moved = studyMeshApply(start, start.state.copy(neg = true))
        assertEquals(start.state, studyMeshUndo(moved).state)
        assertEquals(moved.state, studyMeshRedo(studyMeshUndo(moved)).state)
        assertEquals(moved, studyMeshRedo(moved))
    }

    @Test
    fun `surprise always lands on a normalized one-slot neighbour`() {
        var progress = studyMeshProgressFor(firstSeed)
        val random = Random(7)
        repeat(50) {
            val before = progress.state
            progress = studyMeshSurprise(engine, progress, random)
            val after = progress.state
            assertEquals(after, engine.normalize(after))
            assertTrue(engine.surface(after).isNotBlank())
            if (after != before) {
                assertTrue(engine.oneMove(before, after) != null, "Surprise must take a single-slot step")
            }
        }
    }
}
