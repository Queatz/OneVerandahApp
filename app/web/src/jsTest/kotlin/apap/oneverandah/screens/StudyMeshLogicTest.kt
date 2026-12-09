package apap.oneverandah.screens

import apap.oneverandah.Styles
import apap.oneverandah.api.STUDY_MESH_SCHEMA_VERSION
import apap.oneverandah.api.StudyBuildElement
import apap.oneverandah.api.StudyBuildElementKind
import apap.oneverandah.api.StudyBuildState
import apap.oneverandah.api.StudyBuildStatus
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
import apap.oneverandah.api.StudyMeshTweakKind
import apap.oneverandah.api.StudyMeshWord
import apap.oneverandah.api.StudyMeshWordSource
import apap.oneverandah.api.StudyMeshWorld
import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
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

/** The same mesh carrying a separate-word modal, so the deck grows a modal group. */
internal fun studyMeshModalTestWorld(): StudyMeshWorld {
    val base = studyMeshTestWorld()
    return base.copy(
        seeds = listOf(
            StudyMeshSeed(
                id = "en-modal",
                raw = "I must eat rice.",
                gloss = "I must eat rice.",
                sentenceIndex = 0,
                slots = StudyMeshSlots(subject = "i", verb = "eat", objectSlot = "rice", modal = "must"),
                chunks = listOf(
                    StudyMeshChunk("I", null, StudyMeshRole.SUBJECT, "i", spaceAfter = true),
                    StudyMeshChunk("must", null, StudyMeshRole.MODAL, "must", spaceAfter = true),
                    StudyMeshChunk("eat", null, StudyMeshRole.VERB, "eat", spaceAfter = true),
                    StudyMeshChunk("rice", null, StudyMeshRole.OBJECT, "rice"),
                    StudyMeshChunk(".", null, StudyMeshRole.PUNCT),
                ),
            ),
        ),
        lexicon = base.lexicon + StudyMeshWord("must", "must", null, "must", StudyMeshRole.MODAL, StudyMeshWordSource.STUDY_TEXT),
        paradigm = base.paradigm.copy(
            realizations = base.paradigm.realizations + listOf(
                StudyMeshRealization("must {v}", mood = StudyMeshMood.PRESENT, neg = false, modal = "must"),
                StudyMeshRealization("must not {v}", mood = StudyMeshMood.PRESENT, neg = true, modal = "must"),
            ),
            glossCells = base.paradigm.glossCells + listOf(
                StudyMeshRealization("must {base}", mood = StudyMeshMood.PRESENT, neg = false, modal = "must"),
                StudyMeshRealization("must not {base}", mood = StudyMeshMood.PRESENT, neg = true, modal = "must"),
            ),
        ),
    )
}

class StudyMeshLogicTest {

    private val engine = StudyMeshEngine(studyMeshTestWorld())
    private val firstSeed = engine.firstSeed!!

    @Test
    fun `deck groups map to the tint their slot wears in the specimen`() {
        assertEquals(Styles.studyMeshRoleTime, studyMeshChipRoleClass("time"))
        assertEquals(Styles.studyMeshRoleSubject, studyMeshChipRoleClass("subject"))
        assertEquals(Styles.studyMeshRoleVerb, studyMeshChipRoleClass("verb"))
        assertEquals(Styles.studyMeshRoleObject, studyMeshChipRoleClass("object"))
        assertEquals(Styles.studyMeshRoleModal, studyMeshChipRoleClass("modal"))
        listOf("mood", "negation", "soft").forEach {
            assertEquals(Styles.studyMeshRoleParticle, studyMeshChipRoleClass(it))
        }
        assertNull(studyMeshChipRoleClass("unknown"))
    }

    @Test
    fun `a star owns the slot move its chip owns`() {
        val stars = studyMeshStarTweaks(engine.getTweaks(firstSeed.slots))

        assertEquals(setOf("i", "she", "eat", "rice", "bread"), stars.keys)
        assertEquals("object:replace:bread", stars.getValue("bread").code)
        assertTrue(stars.getValue("rice").selected)
        assertFalse(stars.getValue("bread").selected)
    }

    @Test
    fun `a modal owns a star like any other slot word`() {
        val modalEngine = StudyMeshEngine(studyMeshModalTestWorld())
        val stars = studyMeshStarTweaks(modalEngine.getTweaks(modalEngine.firstSeed!!.slots))
        assertEquals("modal:replace:must", stars.getValue("must").code)
        assertTrue(stars.getValue("must").selected)
    }

    @Test
    fun `moods negations and slot removals own no star`() {
        val negated = firstSeed.slots.copy(neg = true)
        val groups = engine.getTweaks(negated)
        val stars = studyMeshStarTweaks(groups)

        assertTrue(groups.flatMap { it.tweaks }.any { it.code == "negation:remove" })
        assertTrue(groups.flatMap { it.tweaks }.any { it.code == "object:remove" })
        assertEquals(setOf("i", "she", "eat", "rice", "bread"), stars.keys)
        assertTrue(stars.values.all { it.kind != StudyMeshTweakKind.REMOVE })
    }

    @Test
    fun `a verb that cannot take the current object owns no star`() {
        val world = studyMeshTestWorld()
        val intransitive = world.copy(
            lexicon = world.lexicon + StudyMeshWord(
                "sleep", "sleep", null, "sleep", StudyMeshRole.VERB, StudyMeshWordSource.GENERATED,
            ),
        )
        val withSleep = StudyMeshEngine(intransitive)

        val stars = studyMeshStarTweaks(withSleep.getTweaks(withSleep.firstSeed!!.slots))

        assertFalse("sleep" in stars)
        assertTrue("eat" in stars)
    }

    @Test
    fun `an embedded seed leaves every star inert`() {
        val world = studyMeshTestWorld()
        val embedded = world.copy(seeds = world.seeds.map { it.copy(embedded = true) })
        val engine = StudyMeshEngine(embedded)

        assertEquals(emptyMap(), studyMeshStarTweaks(engine.getTweaks(engine.firstSeed!!.slots)))
    }

    @Test
    fun `a word id carrying a colon stays whole`() {
        val world = studyMeshTestWorld()
        val colons = world.copy(
            lexicon = world.lexicon.map { if (it.id == "bread") it.copy(id = "gen:bread") else it },
        )
        val engine = StudyMeshEngine(colons)

        val stars = studyMeshStarTweaks(engine.getTweaks(engine.firstSeed!!.slots))

        assertEquals("object:replace:gen:bread", stars.getValue("gen:bread").code)
    }

    @Test
    fun `a still constellation keeps every star on its dot`() {
        (0 until 20).forEach { frame ->
            assertEquals(0.0 to 0.0, studyMeshDrift(3, frame * 7, animated = false))
        }
    }

    @Test
    fun `drift stays inside its radius and neighbours are out of phase`() {
        var outOfPhase = false
        (0 until 200).forEach { frame ->
            (0 until 8).forEach { index ->
                val (x, y) = studyMeshDrift(index, frame, animated = true)
                assertTrue(abs(x) <= STUDY_MESH_DRIFT_RADIUS, "drift must never leave the dot's neighbourhood")
                assertTrue(abs(y) <= STUDY_MESH_DRIFT_RADIUS)
            }
            if (studyMeshDrift(0, frame, animated = true) != studyMeshDrift(1, frame, animated = true)) outOfPhase = true
        }
        assertTrue(outOfPhase, "two stars must not march in lockstep")
    }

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

    @Test
    fun `only the swapped slot animates and reconciling twice changes nothing`() {
        val opened = studyMeshPieces(emptyList(), engine.render(firstSeed.slots))
        assertTrue(opened.all { it.phase == StudyMeshPiecePhase.ENTER })
        assertEquals(opened, studyMeshPieces(opened, engine.render(firstSeed.slots)))

        val bread = studyMeshPieces(opened, engine.render(firstSeed.slots.copy(objectSlot = "bread")))
        assertEquals(opened.map { it.id }, bread.map { it.id })
        assertEquals(
            listOf(
                StudyMeshPiecePhase.STEADY,
                StudyMeshPiecePhase.STEADY,
                StudyMeshPiecePhase.REPLACE,
                StudyMeshPiecePhase.STEADY,
            ),
            bread.map { it.phase },
        )
        assertEquals(opened[0].revision, bread[0].revision, "an untouched piece must keep its node")
        assertTrue(bread[2].revision > opened[2].revision, "a replaced piece must be rebuilt to animate")
        assertEquals(bread, studyMeshPieces(bread, engine.render(firstSeed.slots.copy(objectSlot = "bread"))))
    }

    @Test
    fun `a dropped slot lingers where it stood and comes back as an enter`() {
        val opened = studyMeshPieces(emptyList(), engine.render(firstSeed.slots))
        val dropped = studyMeshPieces(opened, engine.render(firstSeed.slots.copy(objectSlot = null)))
        assertEquals(listOf("SUBJECT:0", "VERB:0", "OBJECT:0", "PUNCT:0"), dropped.map { it.id })
        assertEquals(StudyMeshPiecePhase.EXIT, dropped[2].phase)
        assertEquals("rice", dropped[2].chunk.text)

        val purged = dropped.filterNot { it.phase == StudyMeshPiecePhase.EXIT }
        assertEquals(purged, studyMeshPieces(purged, engine.render(firstSeed.slots.copy(objectSlot = null))))

        val restored = studyMeshPieces(dropped, engine.render(firstSeed.slots))
        assertEquals(4, restored.size, "the returning slot takes the departing piece's place")
        assertEquals(StudyMeshPiecePhase.ENTER, restored[2].phase)
        assertTrue(restored[2].revision > dropped[2].revision)
    }

    @Test
    fun `negation enters markers and a new ending replaces the verb without exits`() {
        val opened = studyMeshPieces(emptyList(), engine.render(firstSeed.slots))
        val negative = studyMeshPieces(opened, engine.render(firstSeed.slots.copy(neg = true)))
        assertEquals(2, negative.count { it.phase == StudyMeshPiecePhase.ENTER })
        assertTrue(negative.none { it.phase == StudyMeshPiecePhase.EXIT })
        assertEquals(StudyMeshPiecePhase.STEADY, negative.single { it.id == "VERB:0" }.phase)

        val past = studyMeshPieces(opened, engine.render(firstSeed.slots.copy(mood = StudyMeshMood.PAST)))
        assertTrue(past.none { it.phase == StudyMeshPiecePhase.EXIT })
        assertEquals(StudyMeshPiecePhase.REPLACE, past.single { it.id == "VERB:0" }.phase)
    }

    @Test
    fun `the mesh says it is still building only while a step could yet arrive`() {
        val world = studyMeshTestWorld()
        val building = StudyBuildState(status = StudyBuildStatus.BUILDING)
        assertTrue(studyMeshStillBuilding(world, building), "validation has not run yet")
        assertTrue(
            studyMeshStillBuilding(
                world.copy(validated = true),
                StudyBuildState(
                    status = StudyBuildStatus.BUILDING,
                    inFlight = listOf(StudyBuildElement(StudyBuildElementKind.MESH_GRAMMAR)),
                ),
            ),
        )
        assertFalse(studyMeshStillBuilding(world.copy(validated = true), building))
        assertFalse(studyMeshStillBuilding(world, null))
        assertFalse(
            studyMeshStillBuilding(
                world,
                StudyBuildState(
                    status = StudyBuildStatus.PARTIAL,
                    failed = listOf(StudyBuildElement(StudyBuildElementKind.MESH_VALIDATE)),
                ),
            ),
            "a failed step is reported as partial, never as still building",
        )
    }

    @Test
    fun `an embedded specimen is marked as a partial translation`() {
        val world = studyMeshTestWorld()
        val seed = world.seeds.first()
        val embedded = world.copy(
            lexicon = world.lexicon + StudyMeshWord(
                "come", "come", null, "come", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT,
            ),
            seeds = listOf(
                seed.copy(
                    raw = "I eat rice and come.",
                    gloss = "",
                    embedded = true,
                    chunks = listOf(
                        StudyMeshChunk("I", null, StudyMeshRole.SUBJECT, "i", spaceAfter = true),
                        StudyMeshChunk("eat", null, StudyMeshRole.VERB, "eat", spaceAfter = true),
                        StudyMeshChunk("rice", null, StudyMeshRole.OBJECT, "rice", spaceAfter = true),
                        StudyMeshChunk("and", null, StudyMeshRole.PARTICLE, null, spaceAfter = true),
                        StudyMeshChunk("come", null, StudyMeshRole.VERB, "come"),
                        StudyMeshChunk(".", null, StudyMeshRole.PUNCT),
                    ),
                ),
            ),
        )
        val engine = StudyMeshEngine(embedded)
        val state = embedded.seeds.single().slots
        assertTrue(engine.getTweaks(state).isEmpty())
        assertFalse(engine.glossComplete(state), "the slot gloss cannot say the second clause")
        assertTrue(StudyMeshEngine(world).glossComplete(seed.slots))
    }
}
