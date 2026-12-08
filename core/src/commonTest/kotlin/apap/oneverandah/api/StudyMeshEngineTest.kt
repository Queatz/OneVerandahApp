package apap.oneverandah.api

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Engine fixtures. Japanese exercises particles, spacing-free rendering and a fusional
 * ending; English exercises spaces, subject agreement, auxiliary chains, suppletion and a
 * clause-level softener; Burmese exercises a circumfix and an unspaced particle chain;
 * Burmese progressive reproduces the reported bug, where the ending lives inside the verb
 * complex and the negative counterpart is never declared. None is special-cased by the engine.
 *
 * Verb surfaces are always the bare stem the cells attach to — for Japanese that is the
 * -masu stem, not the dictionary form.
 */
internal object StudyMeshFixtures {

    fun japanese(): StudyMeshWorld {
        val lexicon = listOf(
            StudyMeshWord("watashi", "私", "わたし", "I", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("gohan", "ごはん", null, "rice", StudyMeshRole.OBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("taberu", "食べ", "たべ", "eat", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT, transitive = true),
            StudyMeshWord("kinou", "きのう", null, "yesterday", StudyMeshRole.TIME, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("mizu", "水", "みず", "water", StudyMeshRole.OBJECT, StudyMeshWordSource.GENERATED),
            StudyMeshWord("anata", "あなた", null, "you", StudyMeshRole.SUBJECT, StudyMeshWordSource.GENERATED),
            StudyMeshWord("nomu", "飲み", "のみ", "drink", StudyMeshRole.VERB, StudyMeshWordSource.GENERATED, transitive = true),
            StudyMeshWord("iku", "行き", "い", "go", StudyMeshRole.VERB, StudyMeshWordSource.GENERATED, transitive = false),
        )
        fun pieces(verb: String, verbReading: String, time: Boolean = false) = buildList {
            if (time) add(StudyMeshChunk("きのう", null, StudyMeshRole.TIME, "kinou"))
            add(StudyMeshChunk("私", "わたし", StudyMeshRole.SUBJECT, "watashi"))
            add(StudyMeshChunk("は", "わ", StudyMeshRole.PARTICLE))
            add(StudyMeshChunk("ごはん", null, StudyMeshRole.OBJECT, "gohan"))
            add(StudyMeshChunk("を", "お", StudyMeshRole.PARTICLE))
            add(StudyMeshChunk(verb, verbReading, StudyMeshRole.VERB, "taberu"))
            add(StudyMeshChunk("。", null, StudyMeshRole.PUNCT))
        }
        val seeds = listOf(
            seed(
                "ja-0", "私はごはんを食べます。", "I eat rice.",
                StudyMeshSlots(subject = "watashi", verb = "taberu", objectSlot = "gohan"),
                pieces("食べます", "たべます"),
            ),
            seed(
                "ja-1", "私はごはんを食べました。", "I ate rice.",
                StudyMeshSlots(subject = "watashi", verb = "taberu", objectSlot = "gohan", mood = StudyMeshMood.PAST),
                pieces("食べました", "たべました"),
            ),
            seed(
                "ja-2", "私はごはんを食べません。", "I do not eat rice.",
                StudyMeshSlots(subject = "watashi", verb = "taberu", objectSlot = "gohan", neg = true),
                pieces("食べません", "たべません"),
            ),
            seed(
                "ja-3", "きのう私はごはんを食べました。", "Yesterday I ate rice.",
                StudyMeshSlots(time = "kinou", subject = "watashi", verb = "taberu", objectSlot = "gohan", mood = StudyMeshMood.PAST),
                pieces("食べました", "たべました", time = true),
            ),
        )
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = seeds,
            lexicon = lexicon,
            grammar = listOf(
                StudyMeshGrammarCard(
                    wordId = "taberu",
                    note = "Polite -masu stem: -ます present, -ました past, -ません negative.",
                    realizations = listOf(
                        StudyMeshRealization("{v}ています", "{v}ています", mood = StudyMeshMood.PROGRESSIVE),
                        StudyMeshRealization("{v}たいです", "{v}たいです", mood = StudyMeshMood.WANT),
                        StudyMeshRealization("{v}たかったです", "{v}たかったです", mood = StudyMeshMood.WANTED),
                        StudyMeshRealization("{v}ましょう", "{v}ましょう", mood = StudyMeshMood.LETS),
                        StudyMeshRealization("{v}てください", "{v}てください", mood = StudyMeshMood.PLEASE),
                        StudyMeshRealization("{v}でしょう", "{v}でしょう", mood = StudyMeshMood.WILL),
                    ),
                    glossCells = listOf(
                        StudyMeshRealization("eat", mood = StudyMeshMood.PRESENT),
                        StudyMeshRealization("ate", mood = StudyMeshMood.PAST),
                    ),
                ),
                // Deliberately no gloss cells: the periphrastic fallback must carry the tense.
                StudyMeshGrammarCard(wordId = "nomu", note = "Polite -masu stem of 飲む."),
            ),
            paradigm = StudyMeshParadigm(
                realizations = listOf(
                    StudyMeshRealization("{v}ます", "{v}ます", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("{v}ません", "{v}ません", mood = StudyMeshMood.PRESENT, neg = true),
                    StudyMeshRealization("{v}ました", "{v}ました", mood = StudyMeshMood.PAST, neg = false),
                    StudyMeshRealization("{v}ませんでした", "{v}ませんでした", mood = StudyMeshMood.PAST, neg = true),
                ),
                glossCells = listOf(
                    StudyMeshRealization("{v}", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("do not {base}", mood = StudyMeshMood.PRESENT, neg = true),
                    StudyMeshRealization("{v}", mood = StudyMeshMood.PAST, neg = false),
                    StudyMeshRealization("did {base}", mood = StudyMeshMood.PAST, neg = false),
                    StudyMeshRealization("did not {base}", mood = StudyMeshMood.PAST, neg = true),
                ),
                punctuation = "。",
            ),
            glossHints = StudyMeshGlossHints(
                moods = mapOf("past" to "did", "will" to "will", "want" to "want to"),
                neg = "not",
                soft = "please",
            ),
            expanded = true,
            paradigmReady = true,
            grammarReady = true,
        )
    }

    fun english(): StudyMeshWorld {
        val lexicon = listOf(
            StudyMeshWord("i", "I", null, "I", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("she", "She", null, "she", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord(
                "eat", "eat", null, "eat", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT,
                transitive = true, accepts = listOf("food"),
            ),
            StudyMeshWord(
                "rice", "rice", null, "rice", StudyMeshRole.OBJECT, StudyMeshWordSource.STUDY_TEXT,
                classes = listOf("food"),
            ),
            StudyMeshWord("yesterday", "Yesterday", null, "yesterday", StudyMeshRole.TIME, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord(
                "bread", "bread", null, "bread", StudyMeshRole.OBJECT, StudyMeshWordSource.GENERATED,
                classes = listOf("food"),
            ),
            StudyMeshWord(
                "water", "water", null, "water", StudyMeshRole.OBJECT, StudyMeshWordSource.GENERATED,
                classes = listOf("drink"),
            ),
            StudyMeshWord(
                "tomorrow", "Tomorrow", null, "tomorrow", StudyMeshRole.TIME, StudyMeshWordSource.GENERATED,
                moods = listOf(StudyMeshMood.WILL),
            ),
            StudyMeshWord("sleep", "sleep", null, "sleep", StudyMeshRole.VERB, StudyMeshWordSource.GENERATED, transitive = false),
        )
        fun pieces(subject: String, subjectSurface: String, verbSurface: String, auxiliary: String? = null, time: Boolean = false) =
            buildList {
                if (time) add(StudyMeshChunk("Yesterday", null, StudyMeshRole.TIME, "yesterday", spaceAfter = true))
                add(StudyMeshChunk(subjectSurface, null, StudyMeshRole.SUBJECT, subject, spaceAfter = true))
                if (auxiliary != null) add(StudyMeshChunk(auxiliary, null, StudyMeshRole.PARTICLE, null, spaceAfter = true, verbMarker = true))
                add(StudyMeshChunk(verbSurface, null, StudyMeshRole.VERB, "eat", spaceAfter = true))
                add(StudyMeshChunk("rice", null, StudyMeshRole.OBJECT, "rice"))
                add(StudyMeshChunk(".", null, StudyMeshRole.PUNCT))
            }
        val seeds = listOf(
            seed(
                "en-0", "I eat rice.", "I eat rice.",
                StudyMeshSlots(subject = "i", verb = "eat", objectSlot = "rice"),
                pieces("i", "I", "eat"),
            ),
            seed(
                "en-1", "She eats rice.", "She eats rice.",
                StudyMeshSlots(subject = "she", verb = "eat", objectSlot = "rice"),
                pieces("she", "She", "eats"),
            ),
            seed(
                "en-2", "I ate rice.", "I ate rice.",
                StudyMeshSlots(subject = "i", verb = "eat", objectSlot = "rice", mood = StudyMeshMood.PAST),
                pieces("i", "I", "ate"),
            ),
            seed(
                "en-3", "I do not eat rice.", "I do not eat rice.",
                StudyMeshSlots(subject = "i", verb = "eat", objectSlot = "rice", neg = true),
                pieces("i", "I", "eat", auxiliary = "do not"),
            ),
            seed(
                "en-4", "Yesterday I ate rice.", "Yesterday I ate rice.",
                StudyMeshSlots(time = "yesterday", subject = "i", verb = "eat", objectSlot = "rice", mood = StudyMeshMood.PAST),
                pieces("i", "I", "ate", time = true),
            ),
        )
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = seeds,
            lexicon = lexicon,
            grammar = listOf(
                StudyMeshGrammarCard(
                    wordId = "eat",
                    note = "Third-person singular adds -s; past is suppletive.",
                    realizations = listOf(
                        StudyMeshRealization("ate", mood = StudyMeshMood.PAST, neg = false),
                        StudyMeshRealization("did not {v}", mood = StudyMeshMood.PAST, neg = true),
                    ),
                    glossCells = listOf(
                        StudyMeshRealization("eat", mood = StudyMeshMood.PRESENT),
                        StudyMeshRealization("eats", mood = StudyMeshMood.PRESENT, agreesWith = "she"),
                        StudyMeshRealization("ate", mood = StudyMeshMood.PAST),
                    ),
                ),
            ),
            paradigm = StudyMeshParadigm(
                realizations = listOf(
                    StudyMeshRealization("{v}", mood = StudyMeshMood.PRESENT, neg = false, soft = false),
                    StudyMeshRealization("{v}s", mood = StudyMeshMood.PRESENT, neg = false, agreesWith = "she"),
                    StudyMeshRealization("do not {v}", mood = StudyMeshMood.PRESENT, neg = true),
                    StudyMeshRealization("does not {v}", mood = StudyMeshMood.PRESENT, neg = true, agreesWith = "she"),
                    StudyMeshRealization("will {v}", mood = StudyMeshMood.WILL, neg = false, soft = false),
                    StudyMeshRealization("will not {v}", mood = StudyMeshMood.WILL, neg = true, soft = false),
                    // Politeness is a property of the clause, not of the verb.
                    StudyMeshRealization("{clause}, please", mood = StudyMeshMood.WILL, soft = true),
                ),
                glossCells = listOf(
                    StudyMeshRealization("{v}", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("do not {base}", mood = StudyMeshMood.PRESENT, neg = true),
                    StudyMeshRealization("does not {base}", mood = StudyMeshMood.PRESENT, neg = true, agreesWith = "she"),
                    StudyMeshRealization("{v}", mood = StudyMeshMood.PAST, neg = false),
                    StudyMeshRealization("did {base}", mood = StudyMeshMood.PAST, neg = false),
                    StudyMeshRealization("did not {base}", mood = StudyMeshMood.PAST, neg = true),
                    StudyMeshRealization("will {base}", mood = StudyMeshMood.WILL, neg = false),
                    StudyMeshRealization("will not {base}", mood = StudyMeshMood.WILL, neg = true),
                ),
                punctuation = ".",
            ),
            glossHints = StudyMeshGlossHints(moods = mapOf("past" to "did", "will" to "will"), neg = "not", soft = "please"),
            expanded = true,
            paradigmReady = true,
            grammarReady = true,
        )
    }

    /**
     * An isolating language with a circumfix negation (prefix + unspaced final particle)
     * and a three-piece negative request. Every bundle is declared as one whole template
     * with no ordering hints at all — the shape that used to collapse to a single marker.
     */
    fun burmese(): StudyMeshWorld {
        val lexicon = listOf(
            StudyMeshWord("nga", "ငါ", null, "I", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord(
                "htamin", "ထမင်း", null, "rice", StudyMeshRole.OBJECT, StudyMeshWordSource.STUDY_TEXT,
                classes = listOf("food"),
            ),
            StudyMeshWord(
                "sa", "စား", null, "eat", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT,
                transitive = true, accepts = listOf("food"),
            ),
            StudyMeshWord("nin", "နင်", null, "you", StudyMeshRole.SUBJECT, StudyMeshWordSource.GENERATED),
            StudyMeshWord(
                "thauk", "သောက်", null, "drink", StudyMeshRole.VERB, StudyMeshWordSource.GENERATED,
                transitive = true, accepts = listOf("drink"),
            ),
            StudyMeshWord(
                "ye", "ရေ", null, "water", StudyMeshRole.OBJECT, StudyMeshWordSource.GENERATED,
                classes = listOf("drink"),
            ),
        )
        fun pieces(vararg markers: String) = buildList {
            add(StudyMeshChunk("ငါ", null, StudyMeshRole.SUBJECT, "nga", spaceAfter = true))
            add(StudyMeshChunk("ထမင်း", null, StudyMeshRole.OBJECT, "htamin", spaceAfter = true))
            markers.forEach { marker ->
                if (marker == "စား") add(StudyMeshChunk(marker, null, StudyMeshRole.VERB, "sa"))
                else add(StudyMeshChunk(marker, null, StudyMeshRole.PARTICLE, null, verbMarker = true))
            }
            add(StudyMeshChunk("။", null, StudyMeshRole.PUNCT))
        }
        val seeds = listOf(
            seed(
                "my-0", "ငါ ထမင်း စားတယ်။", "I eat rice.",
                StudyMeshSlots(subject = "nga", verb = "sa", objectSlot = "htamin"),
                pieces("စား", "တယ်"),
            ),
            seed(
                "my-1", "ငါ ထမင်း မစားဘူး။", "I do not eat rice.",
                StudyMeshSlots(subject = "nga", verb = "sa", objectSlot = "htamin", neg = true),
                pieces("မ", "စား", "ဘူး"),
            ),
            seed(
                "my-2", "ငါ ထမင်း စားခဲ့တယ်။", "I ate rice.",
                StudyMeshSlots(subject = "nga", verb = "sa", objectSlot = "htamin", mood = StudyMeshMood.PAST),
                pieces("စား", "ခဲ့", "တယ်"),
            ),
            seed(
                "my-3", "ငါ ထမင်း စားပါ။", "Please eat rice.",
                StudyMeshSlots(subject = "nga", verb = "sa", objectSlot = "htamin", mood = StudyMeshMood.PLEASE),
                pieces("စား", "ပါ"),
            ),
            seed(
                "my-4", "ငါ ထမင်း မစားပါနဲ့။", "Please do not eat rice.",
                StudyMeshSlots(subject = "nga", verb = "sa", objectSlot = "htamin", mood = StudyMeshMood.PLEASE, neg = true),
                pieces("မ", "စား", "ပါ", "နဲ့"),
            ),
        )
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = seeds,
            lexicon = lexicon,
            grammar = listOf(
                StudyMeshGrammarCard(
                    wordId = "sa",
                    glossCells = listOf(
                        StudyMeshRealization("eat", mood = StudyMeshMood.PRESENT),
                        StudyMeshRealization("ate", mood = StudyMeshMood.PAST),
                        StudyMeshRealization("eat", mood = StudyMeshMood.PLEASE),
                    ),
                ),
            ),
            paradigm = StudyMeshParadigm(
                realizations = listOf(
                    StudyMeshRealization("{v}တယ်", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("မ{v}ဘူး", mood = StudyMeshMood.PRESENT, neg = true),
                    StudyMeshRealization("{v}ခဲ့တယ်", mood = StudyMeshMood.PAST, neg = false),
                    StudyMeshRealization("မ{v}ခဲ့ဘူး", mood = StudyMeshMood.PAST, neg = true),
                    StudyMeshRealization("{v}ပါ", mood = StudyMeshMood.PLEASE, neg = false),
                    StudyMeshRealization("မ{v}ပါနဲ့", mood = StudyMeshMood.PLEASE, neg = true),
                ),
                glossCells = listOf(
                    StudyMeshRealization("{v}", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("do not {base}", mood = StudyMeshMood.PRESENT, neg = true),
                    StudyMeshRealization("{v}", mood = StudyMeshMood.PAST, neg = false),
                    StudyMeshRealization("did {base}", mood = StudyMeshMood.PAST, neg = false),
                    StudyMeshRealization("did not {base}", mood = StudyMeshMood.PAST, neg = true),
                    StudyMeshRealization("{v}", mood = StudyMeshMood.PLEASE, neg = false),
                    StudyMeshRealization("do not {base}", mood = StudyMeshMood.PLEASE, neg = true),
                ),
                punctuation = "။",
                glossPatterns = listOf(
                    StudyMeshGlossPattern("[{time} ][{subject} ]{verb}[ {object}]."),
                    StudyMeshGlossPattern("Please {verb}[ {object}].", mood = StudyMeshMood.PLEASE),
                ),
            ),
            glossHints = StudyMeshGlossHints(moods = mapOf("past" to "did", "please" to "please"), neg = "not", soft = "please"),
            inflecting = false,
            expanded = true,
            paradigmReady = true,
            grammarReady = true,
        )
    }

    /**
     * The reported bug. The progressive ending နေတယ် is fused into the verb complex, only
     * the affirmative progressive is declared, and a second verb has no cells of its own.
     * The negative progressive must be derived by analogy, never concatenated.
     */
    fun burmeseProgressive(): StudyMeshWorld {
        val lexicon = listOf(
            StudyMeshWord("thuma", "သူမ", null, "she", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("seik", "စိတ်မကောင်းဖြစ်", null, "feel sorry", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("aloup", "အလုပ်များ", null, "be busy with work", StudyMeshRole.VERB, StudyMeshWordSource.GENERATED),
            StudyMeshWord("amay", "အမေ", null, "my mother", StudyMeshRole.SUBJECT, StudyMeshWordSource.GENERATED),
        )
        val seeds = listOf(
            seed(
                "my-p0", "သူမ စိတ်မကောင်းဖြစ်နေတယ်။", "She is feeling sorry.",
                StudyMeshSlots(subject = "thuma", verb = "seik", mood = StudyMeshMood.PROGRESSIVE),
                listOf(
                    StudyMeshChunk("သူမ", null, StudyMeshRole.SUBJECT, "thuma", spaceAfter = true),
                    StudyMeshChunk("စိတ်မကောင်းဖြစ်နေတယ်", null, StudyMeshRole.VERB, "seik"),
                    StudyMeshChunk("။", null, StudyMeshRole.PUNCT),
                ),
            ),
        )
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = seeds,
            lexicon = lexicon,
            grammar = listOf(
                StudyMeshGrammarCard(
                    wordId = "seik",
                    glossCells = listOf(
                        StudyMeshRealization("feel sorry", mood = StudyMeshMood.PRESENT),
                        StudyMeshRealization("feeling sorry", mood = StudyMeshMood.PROGRESSIVE),
                        StudyMeshRealization("felt sorry", mood = StudyMeshMood.PAST),
                    ),
                ),
                StudyMeshGrammarCard(
                    wordId = "aloup",
                    glossCells = listOf(StudyMeshRealization("being busy with work", mood = StudyMeshMood.PROGRESSIVE)),
                ),
            ),
            paradigm = StudyMeshParadigm(
                realizations = listOf(
                    StudyMeshRealization("{v}တယ်", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("မ{v}ဘူး", mood = StudyMeshMood.PRESENT, neg = true),
                    StudyMeshRealization("{v}နေတယ်", mood = StudyMeshMood.PROGRESSIVE, neg = false),
                    StudyMeshRealization("{v}ခဲ့တယ်", mood = StudyMeshMood.PAST, neg = false),
                    StudyMeshRealization("မ{v}ခဲ့ဘူး", mood = StudyMeshMood.PAST, neg = true),
                    StudyMeshRealization("{v}မယ်", mood = StudyMeshMood.WILL, neg = false),
                ),
                glossCells = listOf(
                    StudyMeshRealization("{v}", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("do not {base}", mood = StudyMeshMood.PRESENT, neg = true),
                    StudyMeshRealization("is {v}", mood = StudyMeshMood.PROGRESSIVE, neg = false),
                    StudyMeshRealization("is not {v}", mood = StudyMeshMood.PROGRESSIVE, neg = true),
                    StudyMeshRealization("{v}", mood = StudyMeshMood.PAST, neg = false),
                    StudyMeshRealization("did {base}", mood = StudyMeshMood.PAST, neg = false),
                    StudyMeshRealization("did not {base}", mood = StudyMeshMood.PAST, neg = true),
                    StudyMeshRealization("will {base}", mood = StudyMeshMood.WILL, neg = false),
                    StudyMeshRealization("will not {base}", mood = StudyMeshMood.WILL, neg = true),
                ),
                punctuation = "။",
            ),
            glossHints = StudyMeshGlossHints(
                moods = mapOf("progressive" to "is...-ing", "past" to "did", "will" to "will"),
                neg = "not",
            ),
            expanded = true,
            paradigmReady = true,
            grammarReady = true,
        )
    }

    /** Study text alone: no expansion, no grammar cards, no paradigm, no validation. */
    fun studyTextOnly(): StudyMeshWorld {
        val full = japanese()
        return full.copy(
            lexicon = full.lexicon.filter { it.source == StudyMeshWordSource.STUDY_TEXT },
            grammar = emptyList(),
            paradigm = StudyMeshParadigm(),
            expanded = false,
            paradigmReady = false,
            grammarReady = false,
            validated = false,
        )
    }

    private fun seed(
        id: String,
        raw: String,
        gloss: String,
        slots: StudyMeshSlots,
        chunks: List<StudyMeshChunk>,
    ) = StudyMeshSeed(id = id, raw = raw, gloss = gloss, sentenceIndex = id.hashCode(), slots = slots, chunks = chunks)
}

class StudyMeshEngineTest {

    private val japanese = StudyMeshEngine(StudyMeshFixtures.japanese())
    private val english = StudyMeshEngine(StudyMeshFixtures.english())
    private val burmese = StudyMeshEngine(StudyMeshFixtures.burmese())
    private val progressive = StudyMeshEngine(StudyMeshFixtures.burmeseProgressive())
    private val engines = listOf(japanese, english, burmese, progressive)

    @Test
    fun everySeedRoundTripsToItsOriginalSurface() {
        engines.forEach { engine ->
            engine.seeds.forEach { seed ->
                assertEquals(seed.raw, engine.surface(seed.slots), "round-trip failed for ${seed.id}")
            }
        }
    }

    @Test
    fun invisibleFormattingCharactersAreNotContent() {
        assertEquals("私はごはんを食べます。", studyMeshSurfaceKey("私は\u200Bごはんを\u2060食べます。"))
        assertEquals("Ieatrice.", studyMeshSurfaceKey("\uFEFFI eat\u200B rice."))
        assertEquals("ab", studyMeshSurfaceKey("a\u200Cb\u200D"))
        assertTrue(studyMeshSurfaceKey("a\u0301") != studyMeshSurfaceKey("a"), "combining marks are content")
        assertTrue(studyMeshSurfaceKey("eat.") != studyMeshSurfaceKey("eat"), "punctuation is content")
    }

    @Test
    fun alignmentLooksPastZeroWidthGlueForTheFollowingSpace() {
        val chunks = listOf(
            StudyMeshChunk("I", role = StudyMeshRole.SUBJECT),
            StudyMeshChunk("eat", role = StudyMeshRole.VERB),
            StudyMeshChunk("rice.", role = StudyMeshRole.OBJECT),
        )

        val aligned = studyMeshAlignChunks(chunks, "I eat\u200B rice.")

        assertEquals(listOf(true, true, false), aligned.map { it.spaceAfter })
    }

    @Test
    fun studyTextOnlyMeshStillRendersEverySeed() {
        val engine = StudyMeshEngine(StudyMeshFixtures.studyTextOnly())
        engine.seeds.forEach { seed ->
            assertEquals(seed.raw, engine.surface(seed.slots))
        }
        assertTrue(engine.getTweaks(engine.seeds.first().slots).isNotEmpty())
    }

    @Test
    fun firstSeedIsTheOpeningSentence() {
        assertEquals("私はごはんを食べます。", japanese.firstSeed?.raw)
        assertEquals("I eat rice.", english.firstSeed?.raw)
        assertEquals("ငါ ထမင်း စားတယ်။", burmese.firstSeed?.raw)
    }

    @Test
    fun normalizeRepairsEveryRuleBranch() {
        val base = StudyMeshSlots(subject = "watashi", verb = "taberu", objectSlot = "gohan")

        val unknownVerb = japanese.normalize(base.copy(verb = "nonexistent"))
        assertEquals("taberu", unknownVerb.verb)

        val wrongRoleVerb = japanese.normalize(base.copy(verb = "gohan"))
        assertEquals("taberu", wrongRoleVerb.verb)

        val wrongRoleTime = japanese.normalize(base.copy(time = "gohan"))
        assertNull(wrongRoleTime.time)

        val wrongRoleSubject = japanese.normalize(base.copy(subject = "taberu"))
        assertNull(wrongRoleSubject.subject)

        val wrongRoleObject = japanese.normalize(base.copy(objectSlot = "watashi"))
        assertNull(wrongRoleObject.objectSlot)

        val intransitive = japanese.normalize(base.copy(verb = "iku"))
        assertNull(intransitive.objectSlot)

        val unsupportedSoft = english.normalize(english.seeds.first().slots.copy(soft = true))
        assertTrue(!unsupportedSoft.soft)
    }

    @Test
    fun semanticCompatibilityFiltersObjectsAndTimeWords() {
        val base = english.seeds.first().slots
        val incompatible = english.normalize(base.copy(objectSlot = "water"))
        assertNull(incompatible.objectSlot)
        assertEquals("bread", english.normalize(base.copy(objectSlot = "bread")).objectSlot)

        val objectCodes = english.getTweaks(base).first { it.key == "object" }.tweaks.map { it.code }
        assertTrue(objectCodes.none { it.endsWith(":water") }, "an impossible object must not be offered")
        assertTrue(objectCodes.any { it.endsWith(":bread") })

        val wrongTime = english.normalize(base.copy(time = "tomorrow"))
        assertNull(wrongTime.time)
        val rightTime = english.normalize(base.copy(time = "tomorrow", mood = StudyMeshMood.WILL))
        assertEquals("tomorrow", rightTime.time)
    }

    @Test
    fun normalizeIsIdempotent() {
        val states = listOf(
            StudyMeshSlots(verb = "taberu"),
            StudyMeshSlots(subject = "watashi", verb = "iku", objectSlot = "gohan"),
            StudyMeshSlots(time = "mizu", subject = "nomu", verb = "zzz", objectSlot = "kinou", neg = true, soft = true),
            StudyMeshSlots(verb = ""),
        ) + engines.flatMap { engine -> engine.seeds.map { it.slots } }
        engines.forEach { engine ->
            states.forEach { state ->
                val once = engine.normalize(state)
                assertEquals(once, engine.normalize(once))
            }
        }
    }

    @Test
    fun randomWalksAlwaysRenderAndStayNormalized() {
        val random = Random(20260812)
        engines.forEach { engine ->
            repeat(1000) {
                var state = engine.seeds.random(random).slots
                repeat(6) {
                    val tweaks = engine.getTweaks(state).flatMap { it.tweaks }
                    assertTrue(tweaks.isNotEmpty())
                    state = tweaks.random(random).apply(state)
                    assertTrue(engine.render(state).isNotEmpty(), "rendered empty for $state")
                    assertTrue(engine.surface(state).isNotBlank())
                    assertEquals(state, engine.normalize(state), "walk reached a non-normalized state")
                }
            }
        }
    }

    @Test
    fun everyTweakMovesExactlyOneSlot() {
        engines.forEach { engine ->
            engine.seeds.forEach { seed ->
                engine.getTweaks(seed.slots).flatMap { it.tweaks }.forEach { tweak ->
                    if (tweak.selected) return@forEach
                    val moved = tweak.apply(seed.slots)
                    assertNotNull(
                        engine.oneMove(seed.slots, moved),
                        "tweak ${tweak.code} moved more than one slot",
                    )
                }
            }
        }
    }

    @Test
    fun everyOfferedTweakChangesTheSentence() {
        engines.forEach { engine ->
            engine.seeds.forEach { seed ->
                val before = engine.surface(seed.slots)
                engine.getTweaks(seed.slots).flatMap { it.tweaks }.forEach { tweak ->
                    if (tweak.selected) return@forEach
                    assertTrue(
                        engine.surface(tweak.apply(seed.slots)) != before,
                        "tweak ${tweak.code} is a no-op on ${seed.id}",
                    )
                }
            }
        }
    }

    @Test
    fun selectedOptionsStayVisibleInsteadOfDisappearing() {
        engines.forEach { engine ->
            val seed = engine.seeds.first()
            val groups = engine.getTweaks(seed.slots)
            listOf("subject", "verb", "object").forEach { key ->
                val group = groups.firstOrNull { it.key == key } ?: return@forEach
                assertTrue(group.tweaks.any { it.selected }, "$key group hides the current choice")
            }
            val moods = groups.first { it.key == "mood" }.tweaks
            assertEquals(1, moods.count { it.selected })
            assertTrue(moods.first { it.selected }.code.endsWith(seed.slots.mood.wireName()))
        }
    }

    @Test
    fun impossibleSoftenerIsNeverOffered() {
        burmese.seeds.forEach { seed ->
            assertTrue(
                burmese.getTweaks(seed.slots).none { it.key == "soft" },
                "Burmese fixture declares no softener, so none may be offered on ${seed.id}",
            )
        }
        val present = english.seeds.first().slots
        assertTrue(english.getTweaks(present).none { it.key == "soft" }, "the softener only fits the future mood")
        val future = present.copy(mood = StudyMeshMood.WILL)
        val soft = english.getTweaks(future).first { it.key == "soft" }.tweaks.single()
        assertEquals("…, please", soft.label)
        assertEquals("I will eat rice, please.", english.surface(soft.apply(future)))
    }

    @Test
    fun clauseLevelSoftenerWrapsTheFinishedClauseInsideTheTerminator() {
        val future = english.seeds.first().slots.copy(mood = StudyMeshMood.WILL, soft = true)
        assertEquals("I will eat rice, please.", english.surface(future))
        val chunks = english.render(future)
        assertEquals(".", chunks.last().text)
        assertEquals(StudyMeshRole.PUNCT, chunks.last().role)
        assertEquals("please", chunks[chunks.lastIndex - 1].text)
        // The verb cell is not marked for softness a second time.
        assertEquals(listOf("will"), chunks.filter { it.verbMarker }.map { it.text })
        assertEquals("I will eat rice, please.", english.gloss(future))
    }

    @Test
    fun unrealizableMoodsAreNotOffered() {
        val groups = english.getTweaks(english.seeds.first().slots)
        val moods = groups.first { it.key == "mood" }.tweaks.map { it.code.substringAfterLast(':') }
        assertEquals(listOf("past", "present", "will"), moods.sorted())
        val bare = StudyMeshEngine(StudyMeshFixtures.studyTextOnly())
        val fallback = bare.getTweaks(bare.seeds.first().slots).first { it.key == "mood" }.tweaks
        assertTrue(fallback.none { it.code.endsWith(":want") }, "no confirmed form means no button")
    }

    @Test
    fun everyDeclaredMoodStaysAvailableOnEverySeed() {
        val base = progressive.seeds.first().slots
        val moods = progressive.getTweaks(base).first { it.key == "mood" }.tweaks.map { it.code.substringAfterLast(':') }
        assertEquals(listOf("past", "present", "progressive", "will"), moods.sorted())
        listOf("thuma", "amay").forEach { subject ->
            listOf("seik", "aloup").forEach { verb ->
                val state = base.copy(subject = subject, verb = verb)
                val offered = progressive.getTweaks(state).first { it.key == "mood" }.tweaks
                    .map { it.code.substringAfterLast(':') }
                assertEquals(listOf("past", "present", "progressive", "will"), offered.sorted(), "$subject/$verb lost moods")
            }
        }
    }

    @Test
    fun moodChipsShowTheStudyLanguageForm() {
        val base = burmese.seeds.first().slots
        assertEquals("စားတယ်", burmese.moodLabel(base, StudyMeshMood.PRESENT))
        assertEquals("စားခဲ့တယ်", burmese.moodLabel(base, StudyMeshMood.PAST))
        assertEquals("စားပါ", burmese.moodLabel(base, StudyMeshMood.PLEASE))
        val chips = burmese.getTweaks(base).first { it.key == "mood" }.tweaks
        chips.forEach { chip ->
            assertTrue(chip.label.any { it in '\u1000'..'\u103f' }, "top line must be the study language: ${chip.label}")
            assertTrue(chip.sublabel.none { it in '\u1000'..'\u103f' }, "sublabel must be the learner language")
        }
        assertEquals("did not eat", english.moodLabel(english.seeds.first().slots.copy(neg = true), StudyMeshMood.PAST))
    }

    @Test
    fun anyTwoStudyTextSeedsAreConnectedByOneSlotMoves() {
        engines.forEach { engine ->
            engine.seeds.forEach { from ->
                engine.seeds.forEach { to ->
                    val path = engine.bfs(from.slots, to.slots)
                    assertTrue(path.isNotEmpty())
                    assertEquals(engine.stateKey(from.slots), engine.stateKey(path.first()))
                    assertEquals(engine.stateKey(to.slots), engine.stateKey(path.last()))
                    for (index in 1 until path.size) {
                        assertNotNull(
                            engine.oneMove(path[index - 1], path[index]),
                            "step $index of ${from.id}→${to.id} is not a one-slot move",
                        )
                    }
                }
            }
        }
    }

    @Test
    fun bareVerbHubsConnectDifferentVerbs() {
        val left = StudyMeshSlots(subject = "watashi", verb = "taberu", objectSlot = "gohan")
        val right = StudyMeshSlots(
            subject = "anata",
            verb = "nomu",
            objectSlot = "mizu",
            mood = StudyMeshMood.PAST,
        )
        val hub = StudyMeshSlots(verb = "nomu")
        listOf(japanese.bfs(left, hub) to hub, japanese.bfs(hub, right) to right).forEach { (path, goal) ->
            assertEquals(japanese.stateKey(goal), japanese.stateKey(path.last()))
            for (index in 1 until path.size) {
                assertNotNull(
                    japanese.oneMove(path[index - 1], path[index]),
                    "step $index through the bare-verb hub is not a one-slot move",
                )
            }
        }
    }

    @Test
    fun agreementRipplesAreReportedAsRippleMoves() {
        val base = english.seeds.first().slots
        assertEquals(
            StudyMeshMoveType.RIPPLE,
            english.oneMove(base, base.copy(subject = "she")),
        )
        assertEquals(
            StudyMeshMoveType.SOLID,
            english.oneMove(base, base.copy(time = "yesterday")),
        )
        assertNull(english.oneMove(base, base.copy(mood = StudyMeshMood.PAST, neg = true)))
        assertNull(english.oneMove(base, base))
        assertEquals("She eats rice.", english.surface(base.copy(subject = "she")))
    }

    @Test
    fun auxiliaryNegationKeepsTheVerbStemForUnseenCombinations() {
        val negatedPast = english.seeds[2].slots.copy(neg = true)
        assertEquals("I did not eat rice.", english.surface(negatedPast))
        assertEquals("She does not eat rice.", english.surface(negatedPast.copy(subject = "she", mood = StudyMeshMood.PRESENT)))
        val chunks = english.render(negatedPast)
        assertEquals(listOf("did", "not"), chunks.filter { it.verbMarker }.map { it.text })
        assertTrue(chunks.any { it.text == "eat" && it.role == StudyMeshRole.VERB })
    }

    @Test
    fun suppletiveWholeFormsBlockTheGeneralCells() {
        val past = english.seeds[2].slots
        assertEquals("I ate rice.", english.surface(past))
        assertEquals("She ate rice.", english.surface(past.copy(subject = "she")))
        val chunks = english.render(past)
        assertEquals("ate", chunks.single { it.role == StudyMeshRole.VERB }.text)
        assertTrue(chunks.none { it.verbMarker }, "a suppletive form carries no separable marker")
    }

    @Test
    fun inflectionalNegationUsesTheObservedForm() {
        val negated = japanese.seeds[2].slots
        assertEquals("私はごはんを食べません。", japanese.surface(negated))
        val generated = negated.copy(verb = "nomu", objectSlot = "mizu")
        assertEquals("私は水を飲みません。", japanese.surface(generated))
        assertTrue(japanese.reading(japanese.seeds.first().slots).orEmpty().contains("たべます"))
    }

    @Test
    fun circumfixNegationComposesInAnIsolatingLanguage() {
        val base = burmese.seeds.first().slots
        assertEquals("ငါ ထမင်း မစားဘူး။", burmese.surface(base.copy(neg = true)))
        assertEquals(
            "ငါ ထမင်း မစားခဲ့ဘူး။",
            burmese.surface(base.copy(neg = true, mood = StudyMeshMood.PAST)),
        )
        assertEquals(
            "ငါ ထမင်း မစားပါနဲ့။",
            burmese.surface(base.copy(neg = true, mood = StudyMeshMood.PLEASE)),
        )
        assertEquals("ငါ ထမင်း စားခဲ့တယ်။", burmese.surface(base.copy(mood = StudyMeshMood.PAST)))
        assertEquals("ငါ စားတယ်။", burmese.surface(base.copy(objectSlot = null)))
        assertEquals("နင် ထမင်း စားတယ်။", burmese.surface(base.copy(subject = "nin")))
        assertEquals("ငါ ရေ သောက်တယ်။", burmese.surface(base.copy(verb = "thauk", objectSlot = "ye")))
        assertEquals("မစားဘူး", burmese.negationLabel(base))
        val markers = burmese.render(base.copy(neg = true)).filter { it.verbMarker }.map { it.text }
        assertEquals(listOf("မ", "ဘူး"), markers, "both halves of the circumfix must survive without ordering hints")
    }

    @Test
    fun verbSwapKeepsTheProgressiveEnding() {
        val base = progressive.seeds.first().slots
        assertEquals("သူမ စိတ်မကောင်းဖြစ်နေတယ်။", progressive.surface(base))
        assertEquals("သူမ အလုပ်များနေတယ်။", progressive.surface(base.copy(verb = "aloup")))
        assertEquals("အမေ စိတ်မကောင်းဖြစ်နေတယ်။", progressive.surface(base.copy(subject = "amay")))
        assertEquals("အမေ အလုပ်များနေတယ်။", progressive.surface(base.copy(subject = "amay", verb = "aloup")))
    }

    @Test
    fun negationReachesAnUndeclaredMoodByAnalogy() {
        val base = progressive.seeds.first().slots
        assertEquals("သူမ မစိတ်မကောင်းဖြစ်နေဘူး။", progressive.surface(base.copy(neg = true)))
        assertEquals("သူမ မအလုပ်များနေဘူး။", progressive.surface(base.copy(neg = true, verb = "aloup")))
        assertEquals("မစိတ်မကောင်းဖြစ်နေဘူး", progressive.negationLabel(base))
        val markers = progressive.render(base.copy(neg = true)).filter { it.verbMarker }.map { it.text }
        assertEquals(listOf("မ", "နေဘူး"), markers)
    }

    @Test
    fun negationIsOfferedOnlyWhereTheLanguageMarksIt() {
        val base = progressive.seeds.first().slots
        listOf(StudyMeshMood.PRESENT, StudyMeshMood.PROGRESSIVE, StudyMeshMood.PAST).forEach { mood ->
            val state = base.copy(mood = mood)
            val chip = progressive.getTweaks(state).first { it.key == "negation" }.tweaks.single()
            assertTrue(
                progressive.surface(chip.apply(state)).contains("ဘူး"),
                "$mood must negate with the language's own marker",
            )
        }
        val future = base.copy(mood = StudyMeshMood.WILL)
        assertTrue(
            progressive.getTweaks(future).none { it.key == "negation" },
            "no future negative is attested or derivable, so none may be offered",
        )
    }

    @Test
    fun glossUsesLearnerLanguageFragments() {
        assertEquals("I eat rice.", english.gloss(english.seeds.first().slots))
        assertEquals(
            "She eats bread.",
            english.gloss(english.seeds.first().slots.copy(subject = "she", objectSlot = "bread")),
        )
        val past = japanese.gloss(japanese.seeds[1].slots.copy(verb = "nomu", objectSlot = "mizu"))
        assertTrue(past.contains("did"), "fallback gloss must carry the tense: $past")
    }

    @Test
    fun progressiveGlossNeverDoublesTheAuxiliaryOrMisplacesTheSuffix() {
        val base = progressive.seeds.first().slots
        assertEquals("She is feeling sorry.", progressive.gloss(base))
        assertEquals("She is being busy with work.", progressive.gloss(base.copy(verb = "aloup")))
        assertEquals("She is not feeling sorry.", progressive.gloss(base.copy(neg = true)))
        assertEquals("My mother is feeling sorry.", progressive.gloss(base.copy(subject = "amay")))
        assertEquals(
            "My mother is not being busy with work.",
            progressive.gloss(base.copy(subject = "amay", verb = "aloup", neg = true)),
        )
        listOf(base, base.copy(verb = "aloup"), base.copy(neg = true)).forEach { state ->
            val gloss = progressive.gloss(state)
            assertTrue(!gloss.contains("is...-ing"), "a label leaked into the sentence: $gloss")
            assertTrue(!gloss.contains("-ing "), "a suffix leaked onto the wrong word: $gloss")
            assertEquals(1, Regex("\\bis\\b").findAll(gloss).count(), "doubled auxiliary: $gloss")
        }
    }

    @Test
    fun glossPatternsReadAsSentencesNotWordSalad() {
        val base = burmese.seeds.first().slots
        burmese.seeds.forEach { seed -> assertEquals(seed.gloss, burmese.gloss(seed.slots)) }
        val unseen = base.copy(subject = "nin")
        assertEquals("You eat rice.", burmese.gloss(unseen))
        assertEquals("You do not eat rice.", burmese.gloss(unseen.copy(neg = true)))
        assertEquals("You ate rice.", burmese.gloss(unseen.copy(mood = StudyMeshMood.PAST)))
        assertEquals("You did not eat rice.", burmese.gloss(unseen.copy(mood = StudyMeshMood.PAST, neg = true)))
        assertEquals("You eat.", burmese.gloss(unseen.copy(objectSlot = null)))
        assertEquals("Please eat rice.", burmese.gloss(unseen.copy(mood = StudyMeshMood.PLEASE)))
        assertEquals("Please do not eat rice.", burmese.gloss(unseen.copy(mood = StudyMeshMood.PLEASE, neg = true)))
        // A verb whose gloss card never arrived still reads as a sentence, never as word salad.
        assertEquals(
            "You did drink water.",
            burmese.gloss(unseen.copy(verb = "thauk", objectSlot = "ye", mood = StudyMeshMood.PAST)),
        )
        assertEquals("I did not eat rice.", english.gloss(english.seeds[2].slots.copy(neg = true)))
        assertEquals("Yesterday I ate rice.", english.gloss(english.seeds[4].slots))
        assertEquals("She does not eat rice.", english.gloss(english.seeds[1].slots.copy(neg = true)))
        assertEquals("I will not eat rice.", english.gloss(english.seeds.first().slots.copy(mood = StudyMeshMood.WILL, neg = true)))
    }

    @Test
    fun attestedCellsComeFromTheWholeVerbComplex() {
        val world = StudyMeshFixtures.burmeseProgressive()
        val fused = studyMeshAttestedCells(world).single()
        assertEquals("{v}နေတယ်", fused.template)
        assertEquals("seik", fused.wordId)
        assertEquals(StudyMeshMood.PROGRESSIVE, fused.mood)
        assertEquals(false, fused.neg)

        // The same sentence with the ending split into its own particle yields the same cell.
        val split = world.copy(
            seeds = world.seeds.map { seed ->
                seed.copy(
                    chunks = listOf(
                        StudyMeshChunk("သူမ", null, StudyMeshRole.SUBJECT, "thuma", spaceAfter = true),
                        StudyMeshChunk("စိတ်မကောင်းဖြစ်", null, StudyMeshRole.VERB, "seik"),
                        StudyMeshChunk("နေတယ်", null, StudyMeshRole.PARTICLE, null, verbMarker = true),
                        StudyMeshChunk("။", null, StudyMeshRole.PUNCT),
                    ),
                )
            },
        )
        assertEquals(fused, studyMeshAttestedCells(split).single())
        assertEquals(world.seeds.first().raw, StudyMeshEngine(split).surface(world.seeds.first().slots))
    }

    @Test
    fun attestedDerivationRefusesAGuess() {
        fun world(verbSurface: String, complex: String) = StudyMeshWorld(
            lexicon = listOf(StudyMeshWord("v", verbSurface, null, "eat", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT)),
            seeds = listOf(
                StudyMeshSeed(
                    id = "s",
                    raw = "$complex။",
                    slots = StudyMeshSlots(verb = "v"),
                    chunks = listOf(
                        StudyMeshChunk(complex, null, StudyMeshRole.VERB, "v"),
                        StudyMeshChunk("။", null, StudyMeshRole.PUNCT),
                    ),
                ),
            ),
        )
        // The stem occurs twice: no unique hole placement exists.
        assertTrue(studyMeshAttestedCells(world("စား", "စားစားတယ်")).isEmpty())
        // The stem is the whole complex: an already-inflected lexicon surface proves nothing.
        assertTrue(studyMeshAttestedCells(world("စားတယ်", "စားတယ်")).isEmpty())
        assertEquals("{v}တယ်", studyMeshAttestedCells(world("စား", "စားတယ်")).single().template)
    }

    @Test
    fun aSpacedSentenceTerminatorSurvivesComposition() {
        fun world(spaced: Boolean) = StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            lexicon = listOf(
                StudyMeshWord("s", "Je", null, "I", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
                StudyMeshWord("v", "mange", null, "eat", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT),
            ),
            seeds = listOf(
                StudyMeshSeed(
                    id = "s",
                    raw = if (spaced) "Je mange !" else "Je mange!",
                    slots = StudyMeshSlots(subject = "s", verb = "v"),
                    chunks = listOf(
                        StudyMeshChunk("Je", null, StudyMeshRole.SUBJECT, "s", spaceAfter = true),
                        StudyMeshChunk("mange", null, StudyMeshRole.VERB, "v", spaceAfter = spaced),
                        StudyMeshChunk("!", null, StudyMeshRole.PUNCT),
                    ),
                ),
            ),
            paradigm = StudyMeshParadigm(
                realizations = listOf(
                    StudyMeshRealization("{v}", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("ne {v} pas", mood = StudyMeshMood.PRESENT, neg = true),
                ),
            ),
        )
        val spaced = StudyMeshEngine(world(spaced = true))
        assertEquals("Je mange !", spaced.surface(spaced.seeds.single().slots))
        assertEquals("Je ne mange pas !", spaced.surface(spaced.seeds.single().slots.copy(neg = true)))
        val tight = StudyMeshEngine(world(spaced = false))
        assertEquals("Je mange!", tight.surface(tight.seeds.single().slots))
        assertEquals("Je ne mange pas!", tight.surface(tight.seeds.single().slots.copy(neg = true)))
    }

    @Test
    fun analogyTransfersOnlyMatchingShapes() {
        val cells = listOf(
            StudyMeshRealization("{v}တယ်", mood = StudyMeshMood.PRESENT, neg = false),
            StudyMeshRealization("မ{v}ဘူး", mood = StudyMeshMood.PRESENT, neg = true),
            StudyMeshRealization("{v}နေတယ်", mood = StudyMeshMood.PROGRESSIVE, neg = false),
            StudyMeshRealization("{v}မယ်", mood = StudyMeshMood.WILL, neg = false),
        )
        val derived = studyMeshDerivedCells(cells)
        assertEquals("မ{v}နေဘူး", derived.single { it.mood == StudyMeshMood.PROGRESSIVE }.template)
        assertTrue(derived.none { it.mood == StudyMeshMood.WILL }, "မယ် does not end with တယ်, so nothing may be derived")
    }

    @Test
    fun analogyNeverStacksAuxiliaries() {
        val cells = listOf(
            StudyMeshRealization("{v}", mood = StudyMeshMood.PRESENT, neg = false),
            StudyMeshRealization("do not {v}", mood = StudyMeshMood.PRESENT, neg = true),
            StudyMeshRealization("is {v}ing", mood = StudyMeshMood.PROGRESSIVE, neg = false),
        )
        assertTrue(
            studyMeshDerivedCells(cells).isEmpty(),
            "\"do not is eating\" must be unreachable: the prefix slot is already occupied",
        )
    }

    @Test
    fun analogySkipsSuppletiveWholeForms() {
        val cells = listOf(
            StudyMeshRealization("{v}", mood = StudyMeshMood.PRESENT, neg = false),
            StudyMeshRealization("do not {v}", mood = StudyMeshMood.PRESENT, neg = true),
            StudyMeshRealization("ate", mood = StudyMeshMood.PAST, neg = false),
        )
        assertTrue(studyMeshDerivedCells(cells).none { it.mood == StudyMeshMood.PAST })
    }

    @Test
    fun templatesCarryAtMostOneHole() {
        assertTrue(studyMeshTemplateValid("မ{v}နေဘူး"))
        assertTrue(studyMeshTemplateValid("{clause}, please"))
        assertTrue(studyMeshTemplateValid("ate"))
        assertTrue(!studyMeshTemplateValid("{v}{v}"))
        assertTrue(!studyMeshTemplateValid("{v} {clause}"))
        assertTrue(!studyMeshTemplateValid("   "))
        assertEquals(STUDY_MESH_VERB_HOLE, studyMeshHoleOf("မ{v}ဘူး"))
        assertEquals(STUDY_MESH_CLAUSE_HOLE, studyMeshHoleOf("please {clause}"))
        assertEquals(STUDY_MESH_BASE_HOLE, studyMeshHoleOf("did not {base}"))
        assertNull(studyMeshHoleOf("ate"))
    }

    @Test
    fun moreSpecificCellsWinOutright() {
        val general = StudyMeshRealization("{v}တယ်", mood = StudyMeshMood.PRESENT, neg = false)
        val agreeing = general.copy(agreesWith = "nga")
        val lexical = agreeing.copy(wordId = "sa")
        assertTrue(general.specificity < agreeing.specificity)
        assertTrue(agreeing.specificity < lexical.specificity)
        val state = StudyMeshSlots(subject = "nga", verb = "sa")
        assertTrue(lexical.matches(state))
        assertTrue(!lexical.matches(state.copy(verb = "thauk")))
        assertTrue(!agreeing.matches(state.copy(subject = "nin")))
    }

    @Test
    fun coverageCountsStudyTextWordsAndExpansionsSeparately() {
        val touched = setOf("watashi", "gohan", "taberu", "mizu")
        val coverage = japanese.coverage(touched)
        assertEquals(3, coverage.studyTextTouched)
        assertEquals(4, coverage.studyTextTotal)
        assertEquals(1, coverage.generatedTouched)
        assertEquals(4, coverage.generatedTotal)
        assertEquals(4, coverage.totalTouched)
    }

    @Test
    fun constellationEmphasizesStudyTextWordsAndRespectsTheNodeCap() {
        val nodes = japanese.constellationNodes(limit = 6)
        assertEquals(6, nodes.size)
        assertEquals(4, nodes.count { it.source == StudyMeshWordSource.STUDY_TEXT })
        assertTrue(nodes.take(4).all { it.source == StudyMeshWordSource.STUDY_TEXT })
        nodes.forEach { node ->
            assertTrue(node.x in 0f..1f)
            assertTrue(node.y in 0f..1f)
        }
        val edges = japanese.constellationEdges(nodes)
        assertEquals(edges.size, edges.distinct().size)
        assertTrue(edges.all { (a, b) -> a < b })
        assertEquals(1, japanese.constellationNodes(limit = 1).size)
    }

    @Test
    fun stateKeyIsStableAndOrderIndependent() {
        val a = StudyMeshSlots(subject = "watashi", verb = "taberu", objectSlot = "gohan")
        val b = StudyMeshSlots(objectSlot = "gohan", verb = "taberu", subject = "watashi")
        assertEquals(japanese.stateKey(a), japanese.stateKey(b))
        assertTrue(japanese.stateKey(a) != japanese.stateKey(a.copy(neg = true)))
    }

    @Test
    fun chunkAlignmentRepairsExtractorSpacing() {
        val chunks = listOf(
            StudyMeshChunk("I", null, StudyMeshRole.SUBJECT, "i", spaceAfter = false),
            StudyMeshChunk("eat", null, StudyMeshRole.VERB, "eat", spaceAfter = false),
            StudyMeshChunk("rice.", null, StudyMeshRole.OBJECT, "rice"),
        )
        val aligned = studyMeshAlignChunks(chunks, "I eat rice.")
        assertTrue(aligned[0].spaceAfter)
        assertTrue(aligned[1].spaceAfter)
        assertTrue(!aligned[2].spaceAfter)
    }

    @Test
    fun meshSurvivesTotalFailureOfOptionalSteps() {
        val engine = StudyMeshEngine(StudyMeshFixtures.studyTextOnly())
        val seed = engine.seeds.first()
        assertEquals(seed.raw, engine.surface(seed.slots))
        val groups = engine.getTweaks(seed.slots)
        assertTrue(groups.any { it.key == "mood" })
        assertTrue(groups.any { it.key == "negation" })
        assertTrue(groups.none { it.key == "soft" })
        val verbs = groups.first { it.key == "verb" }.tweaks
        assertTrue(verbs.all { it.selected }, "no alternative verbs without expansion")
        val path = engine.bfs(engine.seeds.first().slots, engine.seeds.last().slots)
        assertTrue(path.size >= 2)
    }

    @Test
    fun mergeIsAdditiveOnly() {
        val base = StudyMeshFixtures.studyTextOnly()
        val full = StudyMeshFixtures.japanese()
        val merged = mergeStudyMeshWorlds(base, full)
        assertEquals(full.lexicon.size, merged.lexicon.size)
        assertEquals(base.seeds.size, merged.seeds.size)
        assertTrue(merged.expanded)
        val shrink = mergeStudyMeshWorlds(full, base)
        assertEquals(full.lexicon.size, shrink.lexicon.size)
        assertEquals(full.grammar.size, shrink.grammar.size)

        val paradigmOnly = StudyMeshFixtures.burmese()
        val withParadigm = mergeStudyMeshWorlds(paradigmOnly.copy(paradigm = StudyMeshParadigm()), paradigmOnly)
        assertEquals(paradigmOnly.paradigm, withParadigm.paradigm)
        val kept = mergeStudyMeshWorlds(paradigmOnly, paradigmOnly.copy(paradigm = StudyMeshParadigm()))
        assertEquals(paradigmOnly.paradigm, kept.paradigm)
    }

    @Test
    fun aWorldWrittenBeforeTheSchemaFieldIsRecognizableAsStale() {
        val current = StudyMeshFixtures.burmese()
        assertEquals(STUDY_MESH_SCHEMA_VERSION, current.schemaVersion)
        assertEquals(0, StudyMeshWorld().schemaVersion)
        assertEquals(STUDY_MESH_SCHEMA_VERSION, mergeStudyMeshWorlds(StudyMeshWorld(), current).schemaVersion)
    }
}
