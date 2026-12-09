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
 * Verb surfaces are citation forms — the dictionary entry. A language whose verbs keep that
 * form inside their inflections (Burmese, English) realizes them with language-level templates;
 * one that mutates it (Russian, Japanese-as-citation) needs whole forms per lexeme. The older
 * Japanese fixture keeps -masu stems because they are witnessed invariant, which exercises the
 * other side of that split.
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

    /** One object slot, two object occurrences: the second one is sentence material, not a slot. */
    fun vietnameseTwoObjects(): StudyMeshWorld {
        val lexicon = listOf(
            StudyMeshWord("anh", "Anh", null, "I", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("o", "ở", null, "be at", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT, transitive = true),
            StudyMeshWord("day", "đây", null, "here", StudyMeshRole.OBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("em", "em", null, "you", StudyMeshRole.OBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("nha", "nhà", null, "home", StudyMeshRole.OBJECT, StudyMeshWordSource.GENERATED),
        )
        val slots = StudyMeshSlots(subject = "anh", verb = "o", objectSlot = "day")
        val seed = StudyMeshSeed(
            id = "mesh-seed-0",
            raw = "Anh luôn ở đây bên cạnh em.",
            gloss = "I am always here beside you.",
            sentenceIndex = 0,
            slots = slots,
            chunks = listOf(
                StudyMeshChunk("Anh", null, StudyMeshRole.SUBJECT, "anh"),
                StudyMeshChunk("luôn", null, StudyMeshRole.PARTICLE),
                StudyMeshChunk("ở", null, StudyMeshRole.VERB, "o"),
                StudyMeshChunk("đây", null, StudyMeshRole.OBJECT, "day"),
                StudyMeshChunk("bên cạnh", null, StudyMeshRole.PARTICLE),
                StudyMeshChunk("em", null, StudyMeshRole.OBJECT, "em"),
                StudyMeshChunk(".", null, StudyMeshRole.PUNCT),
            ),
        )
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = listOf(seed),
            lexicon = lexicon,
            paradigm = StudyMeshParadigm(realizations = listOf(StudyMeshRealization("{v}")), punctuation = "."),
        )
    }

    /** A degree word and a sentence-final particle are not inflection and must not be deleted. */
    fun vietnameseParticles(): StudyMeshWorld {
        val lexicon = listOf(
            StudyMeshWord("w-lo", "lo lắng", null, "worry", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT),
        )
        val negative = StudyMeshSeed(
            id = "mesh-seed-0",
            raw = "Đừng lo lắng quá nhé.",
            gloss = "Do not worry too much.",
            sentenceIndex = 0,
            slots = StudyMeshSlots(verb = "w-lo", neg = true),
            chunks = listOf(
                StudyMeshChunk("Đừng", null, StudyMeshRole.PARTICLE, null, verbMarker = true),
                StudyMeshChunk("lo lắng", null, StudyMeshRole.VERB, "w-lo"),
                StudyMeshChunk("quá", null, StudyMeshRole.PARTICLE),
                StudyMeshChunk("nhé", null, StudyMeshRole.PARTICLE),
                StudyMeshChunk(".", null, StudyMeshRole.PUNCT),
            ),
        )
        val affirmative = StudyMeshSeed(
            id = "mesh-seed-1",
            raw = "cứ lo lắng nhé.",
            gloss = "Go ahead and worry.",
            sentenceIndex = 1,
            slots = StudyMeshSlots(verb = "w-lo"),
            chunks = listOf(
                StudyMeshChunk("cứ", null, StudyMeshRole.PARTICLE),
                StudyMeshChunk("lo lắng", null, StudyMeshRole.VERB, "w-lo"),
                StudyMeshChunk("nhé", null, StudyMeshRole.PARTICLE),
                StudyMeshChunk(".", null, StudyMeshRole.PUNCT),
            ),
        )
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = listOf(negative, affirmative),
            lexicon = lexicon,
            paradigm = StudyMeshParadigm(
                realizations = listOf(
                    StudyMeshRealization("Đừng {v}", neg = true),
                    StudyMeshRealization("{v}", neg = false),
                ),
                punctuation = ".",
            ),
        )
    }

    /** Two verb chunks, one verb slot: the second verb is a fixed part of the sentence. */
    fun burmeseTwoVerbs(): StudyMeshWorld {
        val lexicon = listOf(
            StudyMeshWord("w-coffee", "ဘယ်ကက်ဖီ", "be kephi", "which coffee", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("w-go", "သွား", "thwa", "go / leave", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("w-choose", "ရွေးချယ်", "yweche", "choose", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT),
        )
        val seed = StudyMeshSeed(
            id = "mesh-seed-0",
            raw = "ဘယ်ကက်ဖီသွားမလဲ ရွေးချယ်နည်း",
            gloss = "Which coffee to go for, how to choose.",
            sentenceIndex = 0,
            slots = StudyMeshSlots(subject = "w-coffee", verb = "w-go", mood = StudyMeshMood.WILL),
            chunks = listOf(
                StudyMeshChunk("ဘယ်ကက်ဖီ", "be kephi", StudyMeshRole.SUBJECT, "w-coffee"),
                StudyMeshChunk("သွား", "thwa", StudyMeshRole.VERB, "w-go"),
                StudyMeshChunk("မလဲ", "male", StudyMeshRole.PARTICLE, null, verbMarker = true),
                StudyMeshChunk("ရွေးချယ်နည်း", "yweche ne", StudyMeshRole.VERB, "w-choose"),
            ),
        )
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = listOf(seed),
            lexicon = lexicon,
            paradigm = StudyMeshParadigm(
                realizations = listOf(StudyMeshRealization("{v}မလဲ", "{v}male", mood = StudyMeshMood.WILL)),
            ),
        )
    }

    /**
     * A stem-mutating language. Verbs are stored as citation forms, so no verb keeps its
     * surface inside its own inflection; every observed bundle is a whole form on the
     * grammar card. The paradigm still carries `{v}у` and `{v}л` — endings abstracted from
     * one lexeme's mutated stem, which must never reach another lexeme.
     */
    fun russian(): StudyMeshWorld {
        val lexicon = listOf(
            StudyMeshWord("ya", "Я", null, "I", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("ty", "ты", null, "you", StudyMeshRole.SUBJECT, StudyMeshWordSource.GENERATED),
            StudyMeshWord("khotet", "хотеть", null, "want", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("priti", "прийти", null, "come", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT),
        )
        val seeds = listOf(
            seed(
                "ru-0", "Я хочу.", "I want.",
                StudyMeshSlots(subject = "ya", verb = "khotet"),
                listOf(
                    StudyMeshChunk("Я", null, StudyMeshRole.SUBJECT, "ya", spaceAfter = true),
                    StudyMeshChunk("хочу", null, StudyMeshRole.VERB, "khotet"),
                    StudyMeshChunk(".", null, StudyMeshRole.PUNCT),
                ),
            ),
            seed(
                "ru-1", "Я пришёл.", "I came.",
                StudyMeshSlots(subject = "ya", verb = "priti", mood = StudyMeshMood.PAST),
                listOf(
                    StudyMeshChunk("Я", null, StudyMeshRole.SUBJECT, "ya", spaceAfter = true),
                    StudyMeshChunk("пришёл", null, StudyMeshRole.VERB, "priti"),
                    StudyMeshChunk(".", null, StudyMeshRole.PUNCT),
                ),
            ),
        )
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = seeds,
            lexicon = lexicon,
            grammar = listOf(
                StudyMeshGrammarCard(
                    wordId = "khotet",
                    realizations = listOf(
                        StudyMeshRealization("хочу", mood = StudyMeshMood.PRESENT, neg = false),
                        StudyMeshRealization("хотел", mood = StudyMeshMood.PAST, neg = false),
                    ),
                    glossCells = listOf(
                        StudyMeshRealization("want", mood = StudyMeshMood.PRESENT),
                        StudyMeshRealization("wanted", mood = StudyMeshMood.PAST),
                    ),
                ),
                // Only the observed past is on record: the present must not borrow an ending.
                StudyMeshGrammarCard(
                    wordId = "priti",
                    realizations = listOf(StudyMeshRealization("пришёл", mood = StudyMeshMood.PAST, neg = false)),
                    glossCells = listOf(
                        StudyMeshRealization("come", mood = StudyMeshMood.PRESENT),
                        StudyMeshRealization("came", mood = StudyMeshMood.PAST),
                    ),
                ),
            ),
            paradigm = StudyMeshParadigm(
                realizations = listOf(
                    StudyMeshRealization("{v}у", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("{v}л", mood = StudyMeshMood.PAST, neg = false),
                    StudyMeshRealization("не {v}", neg = true),
                ),
                glossCells = listOf(
                    StudyMeshRealization("{v}", neg = false),
                    StudyMeshRealization("do not {base}", neg = true),
                ),
                punctuation = ".",
            ),
            expanded = true,
            paradigmReady = true,
            grammarReady = true,
        )
    }

    /** The reported clausal embedding: the slot layer cannot represent the second clause. */
    fun russianEmbedded(): StudyMeshWorld {
        val seed = StudyMeshSeed(
            id = "ru-embedded",
            raw = "Я хочу, чтобы ты пришёл.",
            gloss = "I want you to come.",
            sentenceIndex = 0,
            slots = StudyMeshSlots(subject = "ya", verb = "khotet"),
            embedded = true,
            chunks = listOf(
                StudyMeshChunk("Я", null, StudyMeshRole.SUBJECT, "ya", spaceAfter = true),
                StudyMeshChunk("хочу", null, StudyMeshRole.VERB, "khotet"),
                StudyMeshChunk(",", null, StudyMeshRole.PUNCT, null, spaceAfter = true),
                StudyMeshChunk("чтобы", null, StudyMeshRole.PARTICLE, null, spaceAfter = true),
                StudyMeshChunk("ты", null, StudyMeshRole.SUBJECT, "ty", spaceAfter = true),
                StudyMeshChunk("пришёл", null, StudyMeshRole.VERB, "priti"),
                StudyMeshChunk(".", null, StudyMeshRole.PUNCT),
            ),
        )
        return russian().copy(seeds = listOf(seed))
    }

    /**
     * Noun-only counting labels beside the verbal sentences of the same language. The quantity
     * travels inside the noun word, so two labels differ in a slot id and keep their own frames.
     */
    fun verbless(): StudyMeshWorld {
        val base = russian()
        val flowers = StudyMeshWord(
            "tri-tsvetka", "Три цветка", null, "three flowers", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT,
        )
        val birds = StudyMeshWord(
            "dve-ptitsy", "Две птицы", null, "two birds", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT,
        )
        fun label(id: String, word: StudyMeshWord, gloss: String) = seed(
            id, word.surface + ".", gloss,
            StudyMeshSlots(subject = word.id, verb = ""),
            listOf(
                StudyMeshChunk(word.surface, null, StudyMeshRole.SUBJECT, word.id),
                StudyMeshChunk(".", null, StudyMeshRole.PUNCT),
            ),
        )
        return base.copy(
            seeds = listOf(label("ru-label-0", flowers, "Three flowers."), label("ru-label-1", birds, "Two birds.")) +
                base.seeds,
            lexicon = listOf(
                flowers,
                birds,
                StudyMeshWord("knigu", "книгу", null, "a book", StudyMeshRole.OBJECT, StudyMeshWordSource.GENERATED),
            ) + base.lexicon,
        )
    }

    /**
     * An unspaced counting label in a language whose paradigm also declares a clause-level
     * realis marker. That marker belongs to a verb complex this sentence does not have.
     */
    fun verblessUnspaced(): StudyMeshWorld {
        val flowers = StudyMeshWord(
            "pan-hnlon", "ပန်းသုံးပန်း", null, "three flowers", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT,
        )
        val birds = StudyMeshWord(
            "hngak-hnkaung", "ငှက်နှစ်ကောင်", null, "two birds", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT,
        )
        fun label(word: StudyMeshWord, gloss: String) = seed(
            "my-" + word.id, word.surface + "။", gloss,
            StudyMeshSlots(subject = word.id, verb = ""),
            listOf(
                StudyMeshChunk(word.surface, null, StudyMeshRole.SUBJECT, word.id),
                StudyMeshChunk("။", null, StudyMeshRole.PUNCT),
            ),
        )
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = listOf(label(flowers, "Three flowers."), label(birds, "Two birds.")),
            lexicon = listOf(flowers, birds),
            paradigm = StudyMeshParadigm(
                realizations = listOf(StudyMeshRealization("{clause}တယ်", mood = StudyMeshMood.PRESENT, neg = false)),
                glossCells = listOf(StudyMeshRealization("{clause}", mood = StudyMeshMood.PRESENT, neg = false)),
                punctuation = "။",
            ),
            expanded = true,
            paradigmReady = true,
        )
    }

    /**
     * The reported weekday text: seven identical labels whose noun extraction called a time word
     * in some sentences and a subject in others, splitting one deck into two.
     */
    fun dayLabels(): StudyMeshWorld {
        val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
        val words = days.mapIndexed { index, day ->
            StudyMeshWord(
                day.lowercase(), day, null, day,
                if (index % 2 == 0) StudyMeshRole.TIME else StudyMeshRole.SUBJECT,
                StudyMeshWordSource.STUDY_TEXT,
            )
        }
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = words.map { word ->
                seed(
                    "day-" + word.id, word.surface + ".", word.gloss + ".",
                    if (word.role == StudyMeshRole.TIME) {
                        StudyMeshSlots(time = word.id, verb = "")
                    } else {
                        StudyMeshSlots(subject = word.id, verb = "")
                    },
                    listOf(
                        StudyMeshChunk(word.surface, null, word.role, word.id),
                        StudyMeshChunk(".", null, StudyMeshRole.PUNCT),
                    ),
                )
            },
            lexicon = words,
            paradigm = StudyMeshParadigm(punctuation = "."),
            expanded = true,
            paradigmReady = true,
        )
    }

    /** The same labels beside a sentence where a weekday really does locate an event in time. */
    fun dayLabelsMixed(): StudyMeshWorld {
        val base = dayLabels()
        val i = StudyMeshWord("i", "I", null, "I", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT)
        val go = StudyMeshWord("go", "go", null, "go", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT)
        val verbal = seed(
            "day-verbal", "On Monday I go.", "On Monday I go.",
            StudyMeshSlots(time = "monday", subject = "i", verb = "go"),
            listOf(
                StudyMeshChunk("On", null, StudyMeshRole.PARTICLE, null, spaceAfter = true),
                StudyMeshChunk("Monday", null, StudyMeshRole.TIME, "monday", spaceAfter = true),
                StudyMeshChunk("I", null, StudyMeshRole.SUBJECT, "i", spaceAfter = true),
                StudyMeshChunk("go", null, StudyMeshRole.VERB, "go"),
                StudyMeshChunk(".", null, StudyMeshRole.PUNCT),
            ),
        )
        return base.copy(seeds = base.seeds + verbal, lexicon = base.lexicon + listOf(i, go))
    }

    /**
     * The same language stored as citation forms: 食べる never survives inside 食べます,
     * so the language-level -ます template is unusable and each verb carries its own forms.
     */
    fun japaneseCitation(): StudyMeshWorld {
        val lexicon = listOf(
            StudyMeshWord("watashi", "私", "わたし", "I", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("taberu", "食べる", "たべる", "eat", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("nomu", "飲む", "のむ", "drink", StudyMeshRole.VERB, StudyMeshWordSource.GENERATED),
            StudyMeshWord("iku", "行く", "いく", "go", StudyMeshRole.VERB, StudyMeshWordSource.GENERATED),
        )
        fun pieces(verb: String, reading: String, wordId: String) = listOf(
            StudyMeshChunk("私", "わたし", StudyMeshRole.SUBJECT, "watashi"),
            StudyMeshChunk("は", "わ", StudyMeshRole.PARTICLE),
            StudyMeshChunk(verb, reading, StudyMeshRole.VERB, wordId),
            StudyMeshChunk("。", null, StudyMeshRole.PUNCT),
        )
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = listOf(
                seed(
                    "jac-0", "私は食べます。", "I eat.",
                    StudyMeshSlots(subject = "watashi", verb = "taberu"),
                    pieces("食べます", "たべます", "taberu"),
                ),
            ),
            lexicon = lexicon,
            grammar = listOf(
                StudyMeshGrammarCard(
                    wordId = "taberu",
                    realizations = listOf(
                        StudyMeshRealization("食べます", "たべます", mood = StudyMeshMood.PRESENT, neg = false),
                        StudyMeshRealization("食べません", "たべません", mood = StudyMeshMood.PRESENT, neg = true),
                    ),
                    glossCells = listOf(StudyMeshRealization("eat", mood = StudyMeshMood.PRESENT)),
                ),
                StudyMeshGrammarCard(
                    wordId = "nomu",
                    realizations = listOf(
                        StudyMeshRealization("飲みます", "のみます", mood = StudyMeshMood.PRESENT, neg = false),
                        StudyMeshRealization("飲みません", "のみません", mood = StudyMeshMood.PRESENT, neg = true),
                    ),
                    glossCells = listOf(StudyMeshRealization("drink", mood = StudyMeshMood.PRESENT)),
                ),
            ),
            paradigm = StudyMeshParadigm(
                realizations = listOf(
                    StudyMeshRealization("{v}ます", "{v}ます", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("{v}ません", "{v}ません", mood = StudyMeshMood.PRESENT, neg = true),
                ),
                glossCells = listOf(
                    StudyMeshRealization("{v}", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("do not {base}", mood = StudyMeshMood.PRESENT, neg = true),
                ),
                punctuation = "。",
            ),
            expanded = true,
            paradigmReady = true,
            grammarReady = true,
        )
    }

    /**
     * A tied noun and its verb. [split] stores them as two lexemes, which is what lets
     * negation reach the verb alone; the fused storage reproduces the reported defect.
     */
    fun burmeseCompound(split: Boolean): StudyMeshWorld {
        val lexicon = buildList {
            add(StudyMeshWord("kyunau", "ကျွန်တော်", null, "I", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT))
            if (split) {
                add(StudyMeshWord("yayii", "ခရီး", null, "trip", StudyMeshRole.OBJECT, StudyMeshWordSource.STUDY_TEXT))
                add(StudyMeshWord("thwet", "ထွက်", null, "go out", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT, transitive = true))
            } else {
                add(
                    StudyMeshWord(
                        "yayiithwet", "ခရီးထွက်", null, "go on a trip",
                        StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT,
                    ),
                )
            }
        }
        val chunks = buildList {
            add(StudyMeshChunk("ကျွန်တော်", null, StudyMeshRole.SUBJECT, "kyunau", spaceAfter = true))
            if (split) {
                add(StudyMeshChunk("ခရီး", null, StudyMeshRole.OBJECT, "yayii"))
                add(StudyMeshChunk("ထွက်", null, StudyMeshRole.VERB, "thwet"))
            } else {
                add(StudyMeshChunk("ခရီးထွက်", null, StudyMeshRole.VERB, "yayiithwet"))
            }
            add(StudyMeshChunk("တယ်", null, StudyMeshRole.PARTICLE, null, verbMarker = true))
            add(StudyMeshChunk("။", null, StudyMeshRole.PUNCT))
        }
        val slots = if (split) {
            StudyMeshSlots(subject = "kyunau", verb = "thwet", objectSlot = "yayii")
        } else {
            StudyMeshSlots(subject = "kyunau", verb = "yayiithwet")
        }
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = listOf(seed("my-c-0", "ကျွန်တော် ခရီးထွက်တယ်။", "I go on a trip.", slots, chunks)),
            lexicon = lexicon,
            grammar = listOf(
                StudyMeshGrammarCard(
                    wordId = slots.verb,
                    glossCells = listOf(StudyMeshRealization("go out", mood = StudyMeshMood.PRESENT)),
                ),
            ),
            paradigm = StudyMeshParadigm(
                realizations = listOf(
                    StudyMeshRealization("{v}တယ်", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("မ{v}ဘူး", mood = StudyMeshMood.PRESENT, neg = true),
                ),
                glossCells = listOf(
                    StudyMeshRealization("{v}", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("do not {base}", mood = StudyMeshMood.PRESENT, neg = true),
                ),
                punctuation = "။",
            ),
            inflecting = false,
            expanded = true,
            paradigmReady = true,
            grammarReady = true,
        )
    }

    /**
     * A polar question in two scripts. Neither language has a question mood the slot layer
     * could name, so the question particle sits outside the verb complex and the terminator
     * is the question mark rather than the full stop.
     */
    fun polarQuestion(spaced: Boolean): StudyMeshWorld {
        if (spaced) {
            val lexicon = listOf(
                StudyMeshWord("anh", "Anh", null, "you", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
                StudyMeshWord("toi", "Tôi", null, "I", StudyMeshRole.SUBJECT, StudyMeshWordSource.GENERATED),
                StudyMeshWord("an", "ăn", null, "eat", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT, transitive = true),
                StudyMeshWord("uong", "uống", null, "drink", StudyMeshRole.VERB, StudyMeshWordSource.GENERATED, transitive = true),
                StudyMeshWord("com", "cơm", null, "rice", StudyMeshRole.OBJECT, StudyMeshWordSource.STUDY_TEXT),
                StudyMeshWord("nuoc", "nước", null, "water", StudyMeshRole.OBJECT, StudyMeshWordSource.GENERATED),
            )
            fun pieces(subject: StudyMeshWord, verb: StudyMeshWord, obj: StudyMeshWord) = listOf(
                StudyMeshChunk(subject.surface, null, StudyMeshRole.SUBJECT, subject.id, spaceAfter = true),
                StudyMeshChunk(verb.surface, null, StudyMeshRole.VERB, verb.id, spaceAfter = true),
                StudyMeshChunk(obj.surface, null, StudyMeshRole.OBJECT, obj.id, spaceAfter = true),
                StudyMeshChunk("à", null, StudyMeshRole.PARTICLE),
                StudyMeshChunk("?", null, StudyMeshRole.PUNCT),
            )
            return StudyMeshWorld(
                schemaVersion = STUDY_MESH_SCHEMA_VERSION,
                seeds = listOf(
                    seed(
                        "vi-q0", "Anh ăn cơm à?", "Do you eat rice?",
                        StudyMeshSlots(subject = "anh", verb = "an", objectSlot = "com"),
                        pieces(lexicon[0], lexicon[2], lexicon[4]),
                    ),
                    seed(
                        "vi-q1", "Tôi uống nước à?", "Do I drink water?",
                        StudyMeshSlots(subject = "toi", verb = "uong", objectSlot = "nuoc"),
                        pieces(lexicon[1], lexicon[3], lexicon[5]),
                    ),
                ),
                lexicon = lexicon,
                paradigm = StudyMeshParadigm(
                    realizations = listOf(
                        StudyMeshRealization("{v}", mood = StudyMeshMood.PRESENT, neg = false),
                        StudyMeshRealization("không {v}", mood = StudyMeshMood.PRESENT, neg = true),
                        StudyMeshRealization("đã {v}", mood = StudyMeshMood.PAST, neg = false),
                        StudyMeshRealization("đã không {v}", mood = StudyMeshMood.PAST, neg = true),
                    ),
                    glossCells = listOf(
                        StudyMeshRealization("{v}", mood = StudyMeshMood.PRESENT, neg = false),
                        StudyMeshRealization("do not {base}", mood = StudyMeshMood.PRESENT, neg = true),
                        StudyMeshRealization("did {base}", mood = StudyMeshMood.PAST, neg = false),
                        StudyMeshRealization("did not {base}", mood = StudyMeshMood.PAST, neg = true),
                    ),
                    punctuation = "?",
                ),
                glossHints = StudyMeshGlossHints(moods = mapOf("past" to "did"), neg = "not"),
                expanded = true,
                paradigmReady = true,
            )
        }
        val lexicon = listOf(
            StudyMeshWord("watashi", "私", "わたし", "I", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("dare", "だれ", null, "who", StudyMeshRole.SUBJECT, StudyMeshWordSource.GENERATED),
            StudyMeshWord("gohan", "ごはん", null, "rice", StudyMeshRole.OBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("taberu", "食べ", "たべ", "eat", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT, transitive = true),
            StudyMeshWord("nomu", "飲み", "のみ", "drink", StudyMeshRole.VERB, StudyMeshWordSource.GENERATED, transitive = true),
        )
        fun pieces(subject: StudyMeshWord, marker: String, verb: StudyMeshWord, form: String, reading: String) = listOf(
            StudyMeshChunk(subject.surface, subject.reading, StudyMeshRole.SUBJECT, subject.id),
            StudyMeshChunk(marker, null, StudyMeshRole.PARTICLE),
            StudyMeshChunk("ごはん", null, StudyMeshRole.OBJECT, "gohan"),
            StudyMeshChunk("を", null, StudyMeshRole.PARTICLE),
            StudyMeshChunk(form, reading, StudyMeshRole.VERB, verb.id),
            StudyMeshChunk("か", null, StudyMeshRole.PARTICLE),
            StudyMeshChunk("。", null, StudyMeshRole.PUNCT),
        )
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = listOf(
                seed(
                    "ja-q0", "私はごはんを食べますか。", "Do I eat rice?",
                    StudyMeshSlots(subject = "watashi", verb = "taberu", objectSlot = "gohan"),
                    pieces(lexicon[0], "は", lexicon[3], "食べます", "たべます"),
                ),
                seed(
                    "ja-q1", "だれがごはんを飲みますか。", "Who drinks rice?",
                    StudyMeshSlots(subject = "dare", verb = "nomu", objectSlot = "gohan"),
                    pieces(lexicon[1], "が", lexicon[4], "飲みます", "のみます"),
                ),
            ),
            lexicon = lexicon,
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
                    StudyMeshRealization("did {base}", mood = StudyMeshMood.PAST, neg = false),
                    StudyMeshRealization("did not {base}", mood = StudyMeshMood.PAST, neg = true),
                ),
                punctuation = "。",
            ),
            glossHints = StudyMeshGlossHints(moods = mapOf("past" to "did"), neg = "not"),
            expanded = true,
            paradigmReady = true,
        )
    }

    /** A question seed in a text that also contains a statement with the same role set. */
    fun questionAmongStatements(): StudyMeshWorld {
        val questions = polarQuestion(spaced = false)
        val question = questions.seeds.first()
        val statement = question.copy(
            id = "ja-s0",
            raw = "私はごはんを食べました。",
            gloss = "I ate rice.",
            sentenceIndex = question.sentenceIndex + 1,
            slots = question.slots.copy(mood = StudyMeshMood.PAST),
            chunks = question.chunks.filter { it.text != "か" }.map {
                if (it.role == StudyMeshRole.VERB) it.copy(text = "食べました", reading = "たべました") else it
            },
        )
        return questions.copy(seeds = listOf(statement) + questions.seeds)
    }

    /** A counting existential whose numeral and classifier travel inside the noun slot. */
    fun burmeseExistential(): StudyMeshWorld {
        val tree = StudyMeshWord("thitpin-titpin", "သစ်ပင်တစ်ပင်", null, "one tree", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT)
        val birds = StudyMeshWord("hngak-hnkaung", "ငှက်နှစ်ကောင်", null, "two birds", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT)
        val exist = StudyMeshWord("shi", "ရှိ", null, "exist / have", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT)
        fun pieces(noun: StudyMeshWord) = listOf(
            StudyMeshChunk(noun.surface, null, StudyMeshRole.SUBJECT, noun.id),
            StudyMeshChunk("ရှိသည်", null, StudyMeshRole.VERB, "shi"),
            StudyMeshChunk("။", null, StudyMeshRole.PUNCT),
        )
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = listOf(
                seed(
                    "my-ex-0", tree.surface + "ရှိသည်။", "There is one tree.",
                    StudyMeshSlots(subject = tree.id, verb = "shi"),
                    pieces(tree),
                ),
                seed(
                    "my-ex-1", birds.surface + "ရှိသည်။", "There are two birds.",
                    StudyMeshSlots(subject = birds.id, verb = "shi"),
                    pieces(birds),
                ),
            ),
            lexicon = listOf(tree, birds, exist),
            paradigm = StudyMeshParadigm(
                realizations = listOf(
                    StudyMeshRealization("{v}သည်", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("မ{v}ဘူး", mood = StudyMeshMood.PRESENT, neg = true),
                    StudyMeshRealization("{v}ခဲ့သည်", mood = StudyMeshMood.PAST, neg = false),
                    StudyMeshRealization("မ{v}ခဲ့ဘူး", mood = StudyMeshMood.PAST, neg = true),
                ),
                glossCells = listOf(
                    StudyMeshRealization("{v}", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("do not {base}", mood = StudyMeshMood.PRESENT, neg = true),
                    StudyMeshRealization("did {base}", mood = StudyMeshMood.PAST, neg = false),
                    StudyMeshRealization("did not {base}", mood = StudyMeshMood.PAST, neg = true),
                ),
                punctuation = "။",
            ),
            glossHints = StudyMeshGlossHints(moods = mapOf("past" to "did"), neg = "not"),
            expanded = true,
            paradigmReady = true,
        )
    }

    /**
     * The reported coarser extraction of the same counting text: one flower lexeme, and the
     * numeral-plus-classifier left outside the slot as a particle. Two different quantities
     * are then the same slot state.
     */
    fun burmeseCountingSplit(): StudyMeshWorld {
        val flower = StudyMeshWord("pan", "ပန်း", null, "flower", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT)
        val exist = StudyMeshWord("shi", "ရှိ", null, "exist / have", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT)
        fun pieces(quantity: String) = listOf(
            StudyMeshChunk(flower.surface, null, StudyMeshRole.SUBJECT, flower.id),
            StudyMeshChunk(quantity, null, StudyMeshRole.PARTICLE),
            StudyMeshChunk("ရှိသည်", null, StudyMeshRole.VERB, "shi"),
            StudyMeshChunk("။", null, StudyMeshRole.PUNCT),
        )
        val slots = StudyMeshSlots(subject = flower.id, verb = "shi")
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = listOf(
                seed("my-count-1", "ပန်းတစ်ပင်ရှိသည်။", "There is one flower.", slots, pieces("တစ်ပင်")),
                seed("my-count-3", "ပန်းသုံးပန်းရှိသည်။", "There are three flowers.", slots, pieces("သုံးပန်း")),
            ),
            lexicon = listOf(flower, exist),
            paradigm = StudyMeshParadigm(
                realizations = listOf(
                    StudyMeshRealization("{v}သည်", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("မ{v}ဘူး", mood = StudyMeshMood.PRESENT, neg = true),
                ),
                punctuation = "။",
            ),
            glossHints = StudyMeshGlossHints(neg = "not"),
            expanded = true,
            paradigmReady = true,
        )
    }

    /** Russian past agrees with the subject's gender and number, not with its person. */
    fun russianPastAgreement(): StudyMeshWorld {
        val lexicon = listOf(
            StudyMeshWord("ya", "Я", null, "I", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("ona", "Она", null, "she", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("my", "Мы", null, "we", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("priti", "прийти", null, "come", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT),
        )
        fun sentence(subject: StudyMeshWord, form: String, gloss: String) = seed(
            "ru-past-" + subject.id, subject.surface + " " + form + ".", gloss,
            StudyMeshSlots(subject = subject.id, verb = "priti", mood = StudyMeshMood.PAST),
            listOf(
                StudyMeshChunk(subject.surface, null, StudyMeshRole.SUBJECT, subject.id, spaceAfter = true),
                StudyMeshChunk(form, null, StudyMeshRole.VERB, "priti"),
                StudyMeshChunk(".", null, StudyMeshRole.PUNCT),
            ),
        )
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = listOf(
                sentence(lexicon[0], "пришёл", "I came."),
                sentence(lexicon[1], "пришла", "She came."),
                sentence(lexicon[2], "пришли", "We came."),
            ),
            lexicon = lexicon,
            grammar = listOf(
                StudyMeshGrammarCard(
                    wordId = "priti",
                    note = "Past agrees in gender and number with the subject.",
                    realizations = listOf(
                        StudyMeshRealization("пришёл", mood = StudyMeshMood.PAST, neg = false, agreesWith = "ya"),
                        StudyMeshRealization("пришла", mood = StudyMeshMood.PAST, neg = false, agreesWith = "ona"),
                        StudyMeshRealization("пришли", mood = StudyMeshMood.PAST, neg = false, agreesWith = "my"),
                    ),
                    glossCells = listOf(
                        StudyMeshRealization("come", mood = StudyMeshMood.PRESENT),
                        StudyMeshRealization("came", mood = StudyMeshMood.PAST),
                    ),
                ),
            ),
            paradigm = StudyMeshParadigm(
                realizations = listOf(StudyMeshRealization("не {v}", neg = true)),
                glossCells = listOf(
                    StudyMeshRealization("{v}", neg = false),
                    StudyMeshRealization("do not {base}", neg = true),
                ),
                punctuation = ".",
            ),
            expanded = true,
            paradigmReady = true,
            grammarReady = true,
        )
    }

    /** Agreement inside a progressive bundle, affirmative and negative. */
    fun englishProgressiveAgreement(): StudyMeshWorld {
        val lexicon = listOf(
            StudyMeshWord("i", "I", null, "I", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("she", "She", null, "she", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("eat", "eat", null, "eat", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT, transitive = true),
            StudyMeshWord("rice", "rice", null, "rice", StudyMeshRole.OBJECT, StudyMeshWordSource.STUDY_TEXT),
        )
        fun pieces(subject: StudyMeshWord, auxiliary: String) = listOf(
            StudyMeshChunk(subject.surface, null, StudyMeshRole.SUBJECT, subject.id, spaceAfter = true),
            StudyMeshChunk(auxiliary, null, StudyMeshRole.PARTICLE, null, spaceAfter = true, verbMarker = true),
            StudyMeshChunk("eating", null, StudyMeshRole.VERB, "eat", spaceAfter = true),
            StudyMeshChunk("rice", null, StudyMeshRole.OBJECT, "rice"),
            StudyMeshChunk(".", null, StudyMeshRole.PUNCT),
        )
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = listOf(
                seed(
                    "en-prog-i", "I am eating rice.", "I am eating rice.",
                    StudyMeshSlots(subject = "i", verb = "eat", objectSlot = "rice", mood = StudyMeshMood.PROGRESSIVE),
                    pieces(lexicon[0], "am"),
                ),
                seed(
                    "en-prog-she", "She is eating rice.", "She is eating rice.",
                    StudyMeshSlots(subject = "she", verb = "eat", objectSlot = "rice", mood = StudyMeshMood.PROGRESSIVE),
                    pieces(lexicon[1], "is"),
                ),
                seed(
                    "en-prog-i-neg", "I am not eating rice.", "I am not eating rice.",
                    StudyMeshSlots(subject = "i", verb = "eat", objectSlot = "rice", mood = StudyMeshMood.PROGRESSIVE, neg = true),
                    pieces(lexicon[0], "am not"),
                ),
            ),
            lexicon = lexicon,
            paradigm = StudyMeshParadigm(
                realizations = listOf(
                    StudyMeshRealization("{v}", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("{v}s", mood = StudyMeshMood.PRESENT, neg = false, agreesWith = "she"),
                    StudyMeshRealization("am {v}ing", mood = StudyMeshMood.PROGRESSIVE, neg = false, agreesWith = "i"),
                    StudyMeshRealization("is {v}ing", mood = StudyMeshMood.PROGRESSIVE, neg = false, agreesWith = "she"),
                    StudyMeshRealization("am not {v}ing", mood = StudyMeshMood.PROGRESSIVE, neg = true, agreesWith = "i"),
                    StudyMeshRealization("is not {v}ing", mood = StudyMeshMood.PROGRESSIVE, neg = true, agreesWith = "she"),
                ),
                glossCells = listOf(
                    StudyMeshRealization("{v}", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("am {v}ing", mood = StudyMeshMood.PROGRESSIVE, neg = false, agreesWith = "i"),
                    StudyMeshRealization("is {v}ing", mood = StudyMeshMood.PROGRESSIVE, neg = false, agreesWith = "she"),
                    StudyMeshRealization("am not {v}ing", mood = StudyMeshMood.PROGRESSIVE, neg = true, agreesWith = "i"),
                    StudyMeshRealization("is not {v}ing", mood = StudyMeshMood.PROGRESSIVE, neg = true, agreesWith = "she"),
                ),
                punctuation = ".",
            ),
            expanded = true,
            paradigmReady = true,
        )
    }

    /**
     * Objects stored in the case their verb governs: читать takes the accusative, помогать
     * the dative. The case is a compatibility class, the same opaque tag the engine already
     * uses for semantic selection.
     */
    fun russianCase(): StudyMeshWorld {
        val lexicon = listOf(
            StudyMeshWord("ya", "Я", null, "I", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord(
                "chitat", "читать", null, "read", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT,
                transitive = true, accepts = listOf("accusative"),
            ),
            StudyMeshWord(
                "pomogat", "помогать", null, "help", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT,
                transitive = true, accepts = listOf("dative"),
            ),
            StudyMeshWord(
                "knigu", "книгу", null, "a book", StudyMeshRole.OBJECT, StudyMeshWordSource.STUDY_TEXT,
                classes = listOf("accusative"),
            ),
            StudyMeshWord(
                "drugu", "другу", null, "a friend", StudyMeshRole.OBJECT, StudyMeshWordSource.STUDY_TEXT,
                classes = listOf("dative"),
            ),
        )
        fun sentence(verb: StudyMeshWord, form: String, obj: StudyMeshWord, gloss: String) = seed(
            "ru-case-" + verb.id, "Я " + form + " " + obj.surface + ".", gloss,
            StudyMeshSlots(subject = "ya", verb = verb.id, objectSlot = obj.id),
            listOf(
                StudyMeshChunk("Я", null, StudyMeshRole.SUBJECT, "ya", spaceAfter = true),
                StudyMeshChunk(form, null, StudyMeshRole.VERB, verb.id, spaceAfter = true),
                StudyMeshChunk(obj.surface, null, StudyMeshRole.OBJECT, obj.id),
                StudyMeshChunk(".", null, StudyMeshRole.PUNCT),
            ),
        )
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = listOf(
                sentence(lexicon[1], "читаю", lexicon[3], "I read a book."),
                sentence(lexicon[2], "помогаю", lexicon[4], "I help a friend."),
            ),
            lexicon = lexicon,
            grammar = listOf(
                StudyMeshGrammarCard(
                    wordId = "chitat",
                    realizations = listOf(StudyMeshRealization("читаю", mood = StudyMeshMood.PRESENT, neg = false, agreesWith = "ya")),
                    glossCells = listOf(StudyMeshRealization("read", mood = StudyMeshMood.PRESENT)),
                ),
                StudyMeshGrammarCard(
                    wordId = "pomogat",
                    realizations = listOf(StudyMeshRealization("помогаю", mood = StudyMeshMood.PRESENT, neg = false, agreesWith = "ya")),
                    glossCells = listOf(StudyMeshRealization("help", mood = StudyMeshMood.PRESENT)),
                ),
            ),
            paradigm = StudyMeshParadigm(
                realizations = listOf(StudyMeshRealization("не {v}", neg = true)),
                glossCells = listOf(
                    StudyMeshRealization("{v}", neg = false),
                    StudyMeshRealization("do not {base}", neg = true),
                ),
                punctuation = ".",
            ),
            expanded = true,
            paradigmReady = true,
            grammarReady = true,
        )
    }

    /** A subject case marker written as its own word: it belongs to the noun, not the verb. */
    fun burmeseSubjectMarker(): StudyMeshWorld {
        val lexicon = listOf(
            StudyMeshWord("nga", "ငါ", null, "I", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("thu", "သူ", null, "they", StudyMeshRole.SUBJECT, StudyMeshWordSource.GENERATED),
            StudyMeshWord("htamin", "ထမင်း", null, "rice", StudyMeshRole.OBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("sa", "စား", null, "eat", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT, transitive = true),
        )
        fun sentence(subject: StudyMeshWord) = seed(
            "my-k-" + subject.id, subject.surface + "က ထမင်းစားတယ်။", subject.gloss + " eat rice.",
            StudyMeshSlots(subject = subject.id, verb = "sa", objectSlot = "htamin"),
            listOf(
                StudyMeshChunk(subject.surface, null, StudyMeshRole.SUBJECT, subject.id),
                StudyMeshChunk("က", null, StudyMeshRole.PARTICLE, null, spaceAfter = true),
                StudyMeshChunk("ထမင်း", null, StudyMeshRole.OBJECT, "htamin"),
                StudyMeshChunk("စားတယ်", null, StudyMeshRole.VERB, "sa"),
                StudyMeshChunk("။", null, StudyMeshRole.PUNCT),
            ),
        )
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = listOf(sentence(lexicon[0]), sentence(lexicon[1])),
            lexicon = lexicon,
            paradigm = StudyMeshParadigm(
                realizations = listOf(
                    StudyMeshRealization("{v}တယ်", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("မ{v}ဘူး", mood = StudyMeshMood.PRESENT, neg = true),
                    StudyMeshRealization("{v}ခဲ့တယ်", mood = StudyMeshMood.PAST, neg = false),
                ),
                glossCells = listOf(
                    StudyMeshRealization("{v}", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("do not {base}", mood = StudyMeshMood.PRESENT, neg = true),
                    StudyMeshRealization("did {base}", mood = StudyMeshMood.PAST, neg = false),
                ),
                punctuation = "။",
            ),
            glossHints = StudyMeshGlossHints(moods = mapOf("past" to "did"), neg = "not"),
            expanded = true,
            paradigmReady = true,
        )
    }

    /**
     * A separate-word modal, addressed by `slots.modal`. [asSecondVerb] tags the same lexeme's
     * chunk as a second verb, the way a serial-verb language is extracted; only the tagging
     * differs, so both must reach the same cells.
     */
    fun englishModal(asSecondVerb: Boolean = false): StudyMeshWorld {
        val lexicon = listOf(
            StudyMeshWord("i", "I", null, "I", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("eat", "eat", null, "eat", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT, transitive = true),
            StudyMeshWord("rice", "rice", null, "rice", StudyMeshRole.OBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("must", "must", null, "must", StudyMeshRole.MODAL, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("can", "can", null, "can", StudyMeshRole.MODAL, StudyMeshWordSource.STUDY_TEXT),
        )
        val modalChunk = if (asSecondVerb) {
            StudyMeshChunk("must", null, StudyMeshRole.VERB, "must", spaceAfter = true)
        } else {
            StudyMeshChunk("must", null, StudyMeshRole.MODAL, "must", spaceAfter = true)
        }
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = listOf(
                seed(
                    "en-modal-0", "I must eat rice.", "I must eat rice.",
                    StudyMeshSlots(subject = "i", verb = "eat", objectSlot = "rice", modal = "must"),
                    listOf(
                        StudyMeshChunk("I", null, StudyMeshRole.SUBJECT, "i", spaceAfter = true),
                        modalChunk,
                        StudyMeshChunk("eat", null, StudyMeshRole.VERB, "eat", spaceAfter = true),
                        StudyMeshChunk("rice", null, StudyMeshRole.OBJECT, "rice"),
                        StudyMeshChunk(".", null, StudyMeshRole.PUNCT),
                    ),
                ),
                seed(
                    "en-modal-1", "I ate rice.", "I ate rice.",
                    StudyMeshSlots(subject = "i", verb = "eat", objectSlot = "rice", mood = StudyMeshMood.PAST),
                    listOf(
                        StudyMeshChunk("I", null, StudyMeshRole.SUBJECT, "i", spaceAfter = true),
                        StudyMeshChunk("ate", null, StudyMeshRole.VERB, "eat", spaceAfter = true),
                        StudyMeshChunk("rice", null, StudyMeshRole.OBJECT, "rice"),
                        StudyMeshChunk(".", null, StudyMeshRole.PUNCT),
                    ),
                ),
            ),
            lexicon = lexicon,
            grammar = listOf(
                StudyMeshGrammarCard(
                    wordId = "eat",
                    realizations = listOf(StudyMeshRealization("ate", mood = StudyMeshMood.PAST, neg = false)),
                    glossCells = listOf(
                        StudyMeshRealization("eat", mood = StudyMeshMood.PRESENT),
                        StudyMeshRealization("ate", mood = StudyMeshMood.PAST),
                    ),
                ),
            ),
            paradigm = StudyMeshParadigm(
                realizations = listOf(
                    StudyMeshRealization("{v}", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("do not {v}", mood = StudyMeshMood.PRESENT, neg = true),
                    StudyMeshRealization("will {v}", mood = StudyMeshMood.WILL, neg = false),
                    StudyMeshRealization("must {v}", mood = StudyMeshMood.PRESENT, neg = false, modal = "must"),
                    StudyMeshRealization("must not {v}", mood = StudyMeshMood.PRESENT, neg = true, modal = "must"),
                    StudyMeshRealization("can {v}", mood = StudyMeshMood.PRESENT, neg = false, modal = "can"),
                    StudyMeshRealization("cannot {v}", mood = StudyMeshMood.PRESENT, neg = true, modal = "can"),
                ),
                glossCells = listOf(
                    StudyMeshRealization("{v}", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("do not {base}", mood = StudyMeshMood.PRESENT, neg = true),
                    StudyMeshRealization("will {base}", mood = StudyMeshMood.WILL, neg = false),
                    StudyMeshRealization("must {base}", mood = StudyMeshMood.PRESENT, neg = false, modal = "must"),
                    StudyMeshRealization("must not {base}", mood = StudyMeshMood.PRESENT, neg = true, modal = "must"),
                    StudyMeshRealization("can {base}", mood = StudyMeshMood.PRESENT, neg = false, modal = "can"),
                    StudyMeshRealization("cannot {base}", mood = StudyMeshMood.PRESENT, neg = true, modal = "can"),
                ),
                punctuation = ".",
            ),
            glossHints = StudyMeshGlossHints(moods = mapOf("past" to "did", "will" to "will"), neg = "not"),
            expanded = true,
            paradigmReady = true,
            grammarReady = true,
        )
    }

    /**
     * The same modal dimension with the modal AFTER the verb and negation split around both:
     * မ{v}နိုင်ဘူး. One cell carries the whole complex, so no per-language branch is needed.
     */
    fun burmeseModal(): StudyMeshWorld {
        val lexicon = listOf(
            StudyMeshWord("nga", "ငါ", null, "I", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("htamin", "ထမင်း", null, "rice", StudyMeshRole.OBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("sa", "စား", null, "eat", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT, transitive = true),
            StudyMeshWord("naing", "နိုင်", null, "can", StudyMeshRole.MODAL, StudyMeshWordSource.STUDY_TEXT),
        )
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = listOf(
                seed(
                    "my-modal-0", "ငါ ထမင်းစားနိုင်တယ်။", "I can eat rice.",
                    StudyMeshSlots(subject = "nga", verb = "sa", objectSlot = "htamin", modal = "naing"),
                    listOf(
                        StudyMeshChunk("ငါ", null, StudyMeshRole.SUBJECT, "nga", spaceAfter = true),
                        StudyMeshChunk("ထမင်း", null, StudyMeshRole.OBJECT, "htamin"),
                        StudyMeshChunk("စား", null, StudyMeshRole.VERB, "sa"),
                        StudyMeshChunk("နိုင်", null, StudyMeshRole.MODAL, "naing"),
                        StudyMeshChunk("တယ်", null, StudyMeshRole.PARTICLE, null, verbMarker = true),
                        StudyMeshChunk("။", null, StudyMeshRole.PUNCT),
                    ),
                ),
            ),
            lexicon = lexicon,
            paradigm = StudyMeshParadigm(
                realizations = listOf(
                    StudyMeshRealization("{v}တယ်", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("မ{v}ဘူး", mood = StudyMeshMood.PRESENT, neg = true),
                    StudyMeshRealization("{v}နိုင်တယ်", mood = StudyMeshMood.PRESENT, neg = false, modal = "naing"),
                    StudyMeshRealization("မ{v}နိုင်ဘူး", mood = StudyMeshMood.PRESENT, neg = true, modal = "naing"),
                ),
                glossCells = listOf(
                    StudyMeshRealization("{v}", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization("do not {base}", mood = StudyMeshMood.PRESENT, neg = true),
                    StudyMeshRealization("can {base}", mood = StudyMeshMood.PRESENT, neg = false, modal = "naing"),
                    StudyMeshRealization("cannot {base}", mood = StudyMeshMood.PRESENT, neg = true, modal = "naing"),
                ),
                punctuation = "။",
            ),
            glossHints = StudyMeshGlossHints(neg = "not"),
            expanded = true,
            paradigmReady = true,
        )
    }

    /** Negation of a constituent, not of the clause: the verb stays affirmative. */
    fun englishConstituentNegation(): StudyMeshWorld {
        val base = english()
        val contrast = seed(
            "en-constituent", "She eats bread, not rice.", "She eats bread, not rice.",
            StudyMeshSlots(subject = "she", verb = "eat", objectSlot = "bread"),
            listOf(
                StudyMeshChunk("She", null, StudyMeshRole.SUBJECT, "she", spaceAfter = true),
                StudyMeshChunk("eats", null, StudyMeshRole.VERB, "eat", spaceAfter = true),
                StudyMeshChunk("bread", null, StudyMeshRole.OBJECT, "bread"),
                StudyMeshChunk(",", null, StudyMeshRole.PUNCT, null, spaceAfter = true),
                StudyMeshChunk("not", null, StudyMeshRole.PARTICLE, null, spaceAfter = true),
                StudyMeshChunk("rice", null, StudyMeshRole.OBJECT, "rice"),
                StudyMeshChunk(".", null, StudyMeshRole.PUNCT),
            ),
        )
        return base.copy(seeds = base.seeds + contrast)
    }

    /** Negative concord: the object is itself negative, yet the clause carries one marker. */
    fun spanishNegativeConcord(): StudyMeshWorld {
        val lexicon = listOf(
            StudyMeshWord("yo", "Yo", null, "I", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("ver", "ver", null, "see", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT, transitive = true),
            StudyMeshWord("nada", "nada", null, "nothing", StudyMeshRole.OBJECT, StudyMeshWordSource.STUDY_TEXT),
            StudyMeshWord("libro", "el libro", null, "the book", StudyMeshRole.OBJECT, StudyMeshWordSource.STUDY_TEXT),
        )
        fun sentence(obj: StudyMeshWord, negative: Boolean, gloss: String) = seed(
            "es-" + obj.id, "Yo " + (if (negative) "no " else "") + "veo " + obj.surface + ".", gloss,
            StudyMeshSlots(subject = "yo", verb = "ver", objectSlot = obj.id, neg = negative),
            buildList {
                add(StudyMeshChunk("Yo", null, StudyMeshRole.SUBJECT, "yo", spaceAfter = true))
                if (negative) add(StudyMeshChunk("no", null, StudyMeshRole.PARTICLE, null, spaceAfter = true, verbMarker = true))
                add(StudyMeshChunk("veo", null, StudyMeshRole.VERB, "ver", spaceAfter = true))
                add(StudyMeshChunk(obj.surface, null, StudyMeshRole.OBJECT, obj.id))
                add(StudyMeshChunk(".", null, StudyMeshRole.PUNCT))
            },
        )
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = listOf(
                sentence(lexicon[2], true, "I see nothing."),
                sentence(lexicon[3], false, "I see the book."),
            ),
            lexicon = lexicon,
            grammar = listOf(
                StudyMeshGrammarCard(
                    wordId = "ver",
                    realizations = listOf(StudyMeshRealization("veo", mood = StudyMeshMood.PRESENT, neg = false, agreesWith = "yo")),
                    glossCells = listOf(StudyMeshRealization("see", mood = StudyMeshMood.PRESENT)),
                ),
            ),
            paradigm = StudyMeshParadigm(
                realizations = listOf(StudyMeshRealization("no {v}", neg = true)),
                glossCells = listOf(
                    StudyMeshRealization("{v}", neg = false),
                    StudyMeshRealization("do not {base}", neg = true),
                ),
                punctuation = ".",
            ),
            expanded = true,
            paradigmReady = true,
            grammarReady = true,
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

    // One test per fixture: 4000 walks in a single case overruns the browser runner's per-test budget.
    @Test fun randomWalksAlwaysRenderAndStayNormalizedJapanese() = assertWalksStayNormalized(japanese)

    @Test fun randomWalksAlwaysRenderAndStayNormalizedEnglish() = assertWalksStayNormalized(english)

    @Test fun randomWalksAlwaysRenderAndStayNormalizedBurmese() = assertWalksStayNormalized(burmese)

    @Test fun randomWalksAlwaysRenderAndStayNormalizedProgressive() = assertWalksStayNormalized(progressive)

    @Test fun randomWalksAlwaysRenderAndStayNormalizedVerbless() =
        assertWalksStayNormalized(StudyMeshEngine(StudyMeshFixtures.verbless()))

    @Test fun randomWalksAlwaysRenderAndStayNormalizedDayLabels() =
        assertWalksStayNormalized(StudyMeshEngine(StudyMeshFixtures.dayLabels()))

    private fun assertWalksStayNormalized(engine: StudyMeshEngine) {
        val random = Random(20260812)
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
        val reading = japanese.reading(japanese.seeds.first().slots).orEmpty()
        assertTrue(reading.contains("たべ") && reading.contains("ます"), reading)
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
    fun anObjectGlossNeverRestatesTheVerb() {
        val reported = restatingGlossWorld("bathe", "warm water", "bathe with warm water")
        assertEquals("Will not bathe with warm water", reported.gloss(restatingGlossState))
        val drink = restatingGlossWorld("drink", "warm water", "drink warm water", verbSurface = "သောက်")
        assertEquals("Will not drink warm water", drink.gloss(restatingGlossState))
        val plain = restatingGlossWorld("bathe", "bathe with warm water", null)
        assertEquals("Will not bathe with warm water", plain.gloss(restatingGlossState))
    }

    @Test
    fun anEmptyOverrideSilencesATiedObject() {
        val blank = restatingGlossWorld("bathe", "water", "")
        assertEquals("Will not bathe", blank.gloss(restatingGlossState))
        val whole = restatingGlossWorld("bathe", "water", "bathe")
        assertEquals("Will not bathe", whole.gloss(restatingGlossState))
    }

    @Test
    fun anObjectThatMerelyEndsInTheVerbsWordIsKept() {
        val water = restatingGlossWorld("water", "warm water", null, verbSurface = "ရေလောင်း")
        assertEquals("Will not water warm water", water.gloss(restatingGlossState))
        val walk = restatingGlossWorld("take", "a walk", null, verbSurface = "ယူ")
        assertEquals("Will not take a walk", walk.gloss(restatingGlossState))
    }

    @Test
    fun theVerbShareIsRemovedInAnUnspacedLearnerScript() {
        val engine = restatingGlossWorld(
            verbGloss = "入浴する",
            objectGloss = "温水",
            override = "入浴する温水",
            pattern = "[{subject}]{verb}[{object}]",
            negative = "{v}ない",
        )
        assertEquals("入浴するない温水", engine.gloss(restatingGlossState))
    }

    private val restatingGlossState =
        StudyMeshSlots(verb = "bathe", objectSlot = "warm", mood = StudyMeshMood.WILL, neg = true)

    /**
     * The reported shape: a tied noun split off the verb, and a generated object whose
     * verb-specific gloss restates the verb. The learner-language wording is a parameter so
     * one rule is exercised in both a spaced and an unspaced script.
     */
    private fun restatingGlossWorld(
        verbGloss: String,
        objectGloss: String,
        override: String?,
        pattern: String = "[{subject} ]{verb}[ {object}]",
        negative: String = "will not {v}",
        verbSurface: String = "ချိုး",
    ) = StudyMeshEngine(
        StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = listOf(
                StudyMeshSeed(
                    id = "my-0",
                    raw = "ရေချိုးမယ်။",
                    gloss = "I will bathe.",
                    sentenceIndex = 0,
                    slots = StudyMeshSlots(verb = "bathe", objectSlot = "ye", mood = StudyMeshMood.WILL),
                    chunks = listOf(
                        StudyMeshChunk("ရေ", null, StudyMeshRole.OBJECT, "ye"),
                        StudyMeshChunk(verbSurface, null, StudyMeshRole.VERB, "bathe"),
                        StudyMeshChunk("မယ်", null, StudyMeshRole.PARTICLE, verbMarker = true),
                        StudyMeshChunk("။", null, StudyMeshRole.PUNCT),
                    ),
                ),
            ),
            lexicon = listOf(
                StudyMeshWord("ye", "ရေ", null, "water", StudyMeshRole.OBJECT, StudyMeshWordSource.STUDY_TEXT),
                StudyMeshWord("bathe", verbSurface, null, verbGloss, StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT, transitive = true),
                StudyMeshWord(
                    "warm", "ရေပူ", null, objectGloss, StudyMeshRole.OBJECT, StudyMeshWordSource.GENERATED,
                    glossByVerb = if (override == null) emptyMap() else mapOf("bathe" to override),
                ),
            ),
            grammar = listOf(
                StudyMeshGrammarCard(
                    wordId = "bathe",
                    note = "",
                    glossCells = listOf(StudyMeshRealization(verbGloss, mood = StudyMeshMood.PRESENT, neg = false)),
                ),
            ),
            paradigm = StudyMeshParadigm(
                realizations = listOf(
                    StudyMeshRealization("{v}မယ်", mood = StudyMeshMood.WILL, neg = false),
                    StudyMeshRealization("မ{v}ဘူး", mood = StudyMeshMood.WILL, neg = true),
                ),
                glossCells = listOf(StudyMeshRealization(negative, mood = StudyMeshMood.WILL, neg = true)),
                punctuation = "။",
                glossPatterns = listOf(StudyMeshGlossPattern(pattern)),
            ),
            glossHints = StudyMeshGlossHints(moods = mapOf("will" to "will")),
            expanded = true,
            paradigmReady = true,
            grammarReady = true,
        ),
    )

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
        // The citation form occurs twice: no unique hole placement exists, so the observed form
        // is recorded whole for this lexeme instead of guessing where the hole goes.
        val doubled = studyMeshAttestedCells(world("စား", "စားစားတယ်")).single()
        assertEquals("စားစားတယ်", doubled.template)
        assertEquals("v", doubled.wordId)
        assertNull(studyMeshHoleOf(doubled.template))
        // The citation form is the whole complex: an already-inflected lexicon surface proves nothing.
        assertTrue(studyMeshAttestedCells(world("စားတယ်", "စားတယ်")).isEmpty())
        assertEquals("{v}တယ်", studyMeshAttestedCells(world("စား", "စားတယ်")).single().template)
    }

    @Test
    fun aPastCellThatRestatesTheStemDoesNotSayItTwice() {
        fun world(pastTemplate: String) = StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            lexicon = listOf(
                StudyMeshWord("kyaw", "ကျွန်တော်", null, "I", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
                StudyMeshWord("zay", "ဈေး", null, "market", StudyMeshRole.OBJECT, StudyMeshWordSource.STUDY_TEXT),
                StudyMeshWord("thwa", "သွား", null, "go", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT, transitive = true),
                StudyMeshWord("louk", "လုပ်", null, "do", StudyMeshRole.VERB, StudyMeshWordSource.GENERATED),
            ),
            seeds = listOf(
                StudyMeshSeed(
                    id = "my-0",
                    raw = "ကျွန်တော် ဈေးသွားတယ်။",
                    slots = StudyMeshSlots(subject = "kyaw", verb = "thwa", objectSlot = "zay"),
                    chunks = listOf(
                        StudyMeshChunk("ကျွန်တော်", null, StudyMeshRole.SUBJECT, "kyaw", spaceAfter = true),
                        StudyMeshChunk("ဈေး", null, StudyMeshRole.OBJECT, "zay"),
                        StudyMeshChunk("သွား", null, StudyMeshRole.VERB, "thwa"),
                        StudyMeshChunk("တယ်", null, StudyMeshRole.PARTICLE, null, verbMarker = true),
                        StudyMeshChunk("။", null, StudyMeshRole.PUNCT),
                    ),
                ),
            ),
            paradigm = StudyMeshParadigm(
                realizations = listOf(
                    StudyMeshRealization("{v}တယ်", mood = StudyMeshMood.PRESENT, neg = false),
                    StudyMeshRealization(pastTemplate, mood = StudyMeshMood.PAST, neg = false),
                ),
                punctuation = "။",
            ),
            paradigmReady = true,
        )
        val present = StudyMeshSlots(subject = "kyaw", verb = "thwa", objectSlot = "zay")
        val past = present.copy(mood = StudyMeshMood.PAST)
        listOf("သွား{v}တယ်", "{v}သွားတယ်").forEach { leaked ->
            val engine = StudyMeshEngine(world(leaked))
            assertEquals("ကျွန်တော် ဈေးသွားတယ်။", engine.surface(past))
            assertEquals("သွားတယ်", engine.moodLabel(present, StudyMeshMood.PAST))
        }
        // A marker that happens to spell another verb is real morphology, not a leak.
        val serial = StudyMeshEngine(world("{v}သွားတယ်"))
        assertEquals(
            "လုပ်သွားတယ်",
            serial.moodLabel(present.copy(verb = "louk", objectSlot = null), StudyMeshMood.PAST),
        )
    }

    @Test
    fun stemLeakRepairKeepsTheReadingParallel() {
        val leaked = StudyMeshRealization("သွား{v}တယ်", reading = "thwa{v}te")
        val repaired = leaked.withoutStemLeak("သွား", "thwa")
        assertEquals("{v}တယ်", repaired.template)
        assertEquals("{v}te", repaired.reading)
        assertEquals(leaked, leaked.withoutStemLeak("စား", "sa"))
        assertEquals(leaked, leaked.withoutStemLeak(""))
    }

    @Test
    fun anAuxiliaryThatSpellsAVerbIsNotALeak() {
        val base = StudyMeshFixtures.english()
        val engine = StudyMeshEngine(
            base.copy(
                lexicon = base.lexicon +
                    StudyMeshWord("do", "do", null, "do", StudyMeshRole.VERB, StudyMeshWordSource.GENERATED),
            ),
        )
        assertEquals("I do not do.", engine.surface(StudyMeshSlots(subject = "i", verb = "do", neg = true)))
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
    fun constellationEdgesJoinWordsThatShareASeed() {
        val nodes = japanese.constellationNodes(limit = 8)
        val joined = japanese.constellationEdges(nodes)
            .map { (a, b) -> nodes[a].wordId to nodes[b].wordId }
            .toSet()

        assertEquals(
            setOf(
                "watashi" to "gohan", "watashi" to "taberu", "gohan" to "taberu",
                "watashi" to "kinou", "gohan" to "kinou", "taberu" to "kinou",
            ),
            joined,
        )
    }

    @Test
    fun everyConstellationEdgeIsAttestedBySomeSeed() {
        engines.forEach { engine ->
            val nodes = engine.constellationNodes(limit = 8)
            val attested = engine.seeds.map { studyMeshWordsIn(it.slots) }
            engine.constellationEdges(nodes).forEach { (a, b) ->
                val from = nodes[a].wordId
                val to = nodes[b].wordId
                assertTrue(
                    attested.any { from in it && to in it },
                    "no seed carries both $from and $to",
                )
            }
        }
    }

    @Test
    fun constellationEdgesSkipWordsTheNodeCapDropped() {
        val nodes = japanese.constellationNodes(limit = 3)
        assertEquals(listOf("watashi", "gohan", "taberu"), nodes.map { it.wordId })

        val edges = japanese.constellationEdges(nodes)

        assertEquals(3, edges.size)
        assertTrue(edges.all { (a, b) -> a < b })
    }

    @Test
    fun embeddedSeedsStillAttestCoOccurrence() {
        val world = StudyMeshFixtures.japanese()
        val embedded = world.copy(seeds = world.seeds.map { if (it.id == "ja-3") it.copy(embedded = true) else it })
        val nodes = japanese.constellationNodes(limit = 8)

        assertEquals(
            japanese.constellationEdges(nodes),
            StudyMeshEngine(embedded).constellationEdges(nodes),
        )
    }

    @Test
    fun aWorldOfSingleWordSeedsHasNoEdges() {
        val world = StudyMeshFixtures.japanese()
        val lonely = world.copy(seeds = world.seeds.map { it.copy(slots = StudyMeshSlots(verb = "taberu")) })
        val engine = StudyMeshEngine(lonely)

        assertEquals(emptyList(), engine.constellationEdges(engine.constellationNodes(limit = 8)))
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
    fun seedsAreKeyedBySentenceSoAReusedIdNeverDropsOne() {
        val world = StudyMeshFixtures.studyTextOnly()
        val first = world.seeds.first()
        val second = first.copy(raw = "Another sentence.", sentenceIndex = first.sentenceIndex + 1)
        val merged = mergeStudyMeshWorlds(world.copy(seeds = listOf(first)), world.copy(seeds = listOf(second)))

        assertEquals(listOf(first.sentenceIndex, second.sentenceIndex), merged.seeds.map { it.sentenceIndex })
        assertEquals(second.raw, merged.seeds.last().raw)

        val again = mergeStudyMeshWorlds(merged, world.copy(seeds = listOf(second.copy(raw = "Ignored."))))
        assertEquals(merged.seeds, again.seeds)
    }

    @Test
    fun clauseSiblingsShareASentenceIndexButKeepDistinctIds() {
        val world = StudyMeshFixtures.studyTextOnly()
        val first = world.seeds.first()
        val sibling = first.copy(id = first.id + "-c2", raw = "A second clause.")
        val merged = mergeStudyMeshWorlds(world.copy(seeds = listOf(first)), world.copy(seeds = listOf(sibling)))

        assertEquals(listOf(first.id, sibling.id), merged.seeds.map { it.id })
        assertEquals(listOf(first.sentenceIndex, first.sentenceIndex), merged.seeds.map { it.sentenceIndex })

        val again = mergeStudyMeshWorlds(merged, world.copy(seeds = listOf(sibling.copy(raw = "Ignored."))))
        assertEquals(merged.seeds, again.seeds)
    }

    @Test
    fun clauseSpansMustBeVerbatimOrderedAndCoverEveryLexicalWord() {
        val sentence = "I want the book."
        assertEquals(listOf("I want", "the book."), studyMeshClauseSpans(sentence, listOf("I want", "the book.")))
        assertEquals(listOf("I want", "the book."), studyMeshClauseSpans(sentence, listOf(" I want ", " the book. ")))

        assertNull(studyMeshClauseSpans(sentence, listOf(sentence)), "one span is not a split")
        assertNull(studyMeshClauseSpans(sentence, listOf("I", "want", "the", "book", ".", "x", "y")), "more than six spans")
        assertNull(studyMeshClauseSpans(sentence, listOf("I want", "book.")), "a gap may not swallow a lexical word")
        assertNull(studyMeshClauseSpans(sentence, listOf("the book.", "I want")), "spans must stay in reading order")
        assertNull(studyMeshClauseSpans(sentence, listOf("I want", "the pen.")), "spans must be verbatim substrings")
        assertNull(studyMeshClauseSpans("I want the book now.", listOf("I want", "the book")), "trailing lexical content must be covered")
        assertNull(studyMeshClauseSpans("I want 😭", listOf("I want", "😭")), "a span needs a lexical word")

        val emojiGap = "I want 😭 the book."
        assertEquals(listOf("I want", "the book."), studyMeshClauseSpans(emojiGap, listOf("I want", "the book.")))
    }

    @Test
    fun anEmbeddedSeedRendersVerbatimEvenWhenComposeWouldDrift() {
        val base = StudyMeshFixtures.russianEmbedded()
        val seed = base.seeds.first()
        // Drop the stored final period so the frame has no tail: compose would then append the
        // paradigm's punctuation, but the display-only short-circuit must return the chunks as written.
        val raw = seed.raw.removeSuffix(".")
        val chunks = seed.chunks.filterNot { it.role == StudyMeshRole.PUNCT && it.text == "." }
        val drifted = seed.copy(raw = raw, chunks = chunks)
        val world = base.copy(seeds = listOf(drifted))

        val playable = StudyMeshEngine(world.copy(seeds = listOf(drifted.copy(embedded = false))))
        assertTrue(playable.surface(drifted.slots) != raw, "compose appends paradigm punctuation when the frame has no tail")

        val engine = StudyMeshEngine(world)
        assertEquals(raw, engine.surface(drifted.slots))
        assertTrue(engine.getTweaks(drifted.slots).isEmpty())
    }

    @Test
    fun aMinimalEmbeddedLabelRendersVerbatimDespiteParadigmPunctuation() {
        val span = "ငိုချင်လို့တော့မဟုတ်ဘူး"
        val word = StudyMeshWord("label-0", span, null, "", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT)
        val seed = StudyMeshSeed(
            id = "mesh-seed-0-c2",
            raw = span,
            sentenceIndex = 0,
            slots = StudyMeshSlots(subject = "label-0", verb = ""),
            chunks = listOf(StudyMeshChunk(span, null, StudyMeshRole.SUBJECT, "label-0")),
            embedded = true,
        )
        val world = StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = listOf(seed),
            lexicon = listOf(word),
            paradigm = StudyMeshParadigm(punctuation = "။"),
        )
        val engine = StudyMeshEngine(world)
        assertEquals(span, engine.surface(seed.slots))
        assertTrue(engine.getTweaks(seed.slots).isEmpty())
    }

    @Test
    fun aSecondOccurrenceOfASlotRoleKeepsTheWordTheSeedPutThere() {
        val world = StudyMeshFixtures.vietnameseTwoObjects()
        val engine = StudyMeshEngine(world)
        val seed = world.seeds.first()
        assertEquals(seed.raw, engine.surface(seed.slots))
        assertEquals(
            "Anh luôn ở nhà bên cạnh em.",
            engine.surface(seed.slots.copy(objectSlot = "nha")),
        )
    }

    @Test
    fun twoVerbChunksNeverBothRenderTheSlotVerb() {
        val world = StudyMeshFixtures.burmeseTwoVerbs()
        val seed = world.seeds.first()
        assertEquals(seed.raw, StudyMeshEngine(world).surface(seed.slots))
    }

    @Test
    fun degreeAndFinalParticlesSurviveComposition() {
        val world = StudyMeshFixtures.vietnameseParticles()
        val engine = StudyMeshEngine(world)
        world.seeds.forEach { seed -> assertEquals(seed.raw, engine.surface(seed.slots)) }
        assertEquals("Đừng lo lắng quá nhé.", engine.surface(world.seeds.first().slots))
    }

    @Test
    fun aSeedUsesItsOwnFrameWhenAnotherSeedSharesItsRoles() {
        val world = StudyMeshFixtures.vietnameseParticles()
        val engine = StudyMeshEngine(world)
        assertEquals(2, world.seeds.size)
        assertEquals(world.seeds.map { it.raw }, world.seeds.map { engine.surface(it.slots) })
    }

    @Test
    fun readingSeparatesPiecesEvenInAnUnspacedScript() {
        val world = StudyMeshFixtures.burmeseTwoVerbs()
        val engine = StudyMeshEngine(world)
        assertEquals("be kephi thwa male yweche ne", engine.reading(world.seeds.first().slots))
    }

    @Test
    fun glossKeepsTheSpaceAroundASlash() {
        val world = StudyMeshFixtures.burmeseTwoVerbs()
        val bare = world.copy(seeds = world.seeds.map { it.copy(gloss = "") })
        assertEquals("Which coffee go / leave.", StudyMeshEngine(bare).gloss(bare.seeds.first().slots))
    }

    @Test
    fun aWorldWrittenBeforeTheSchemaFieldIsRecognizableAsStale() {
        val current = StudyMeshFixtures.burmese()
        assertEquals(STUDY_MESH_SCHEMA_VERSION, current.schemaVersion)
        assertEquals(0, StudyMeshWorld().schemaVersion)
        assertEquals(STUDY_MESH_SCHEMA_VERSION, mergeStudyMeshWorlds(StudyMeshWorld(), current).schemaVersion)
    }

    @Test
    fun anEndingLearnedOnOneCitationFormNeverReachesAnother() {
        val world = StudyMeshFixtures.russian()
        val engine = StudyMeshEngine(world)
        world.seeds.forEach { assertEquals(it.raw, engine.surface(it.slots)) }

        val base = world.seeds.first().slots
        val swapped = base.copy(verb = "priti")
        assertEquals("Я прийти.", engine.surface(swapped), "the citation form is the honest fallback, never пришёлу")
        assertTrue(
            engine.getTweaks(base).first { it.key == "verb" }.tweaks
                .none { !it.selected && it.apply(base).verb == "priti" },
            "a verb with no form for this bundle must not be offered",
        )
    }

    @Test
    fun polarityOnlyCellsWrapTheFormTheMoodAlreadyResolved() {
        val world = StudyMeshFixtures.russian()
        val engine = StudyMeshEngine(world)
        val base = world.seeds.first().slots
        assertEquals("Я не хочу.", engine.surface(base.copy(neg = true)))
        assertEquals("Я не хотел.", engine.surface(base.copy(neg = true, mood = StudyMeshMood.PAST)))
        assertEquals(
            "Я не пришёл.",
            engine.surface(world.seeds[1].slots.copy(neg = true)),
            "a per-lexeme whole form still wins outright; the modifier wraps it",
        )
        val negated = engine.render(base.copy(neg = true))
        assertEquals(listOf("не"), negated.filter { it.verbMarker }.map { it.text })
        assertEquals("хочу", negated.single { it.role == StudyMeshRole.VERB }.text)
    }

    @Test
    fun wholeFormsPerLexemeCarryALanguageThatMutatesItsCitationForm() {
        val world = StudyMeshFixtures.japaneseCitation()
        val engine = StudyMeshEngine(world)
        val base = world.seeds.first().slots
        assertEquals("私は食べます。", engine.surface(base))
        assertEquals("私は飲みます。", engine.surface(base.copy(verb = "nomu")))
        assertEquals("私は食べません。", engine.surface(base.copy(neg = true)))
        assertEquals("私は飲みません。", engine.surface(base.copy(verb = "nomu", neg = true)))
        assertEquals(
            "私は行く。",
            engine.surface(base.copy(verb = "iku")),
            "an unrecorded verb must not borrow ます onto its dictionary form",
        )
        assertTrue(
            engine.getTweaks(base).first { it.key == "verb" }.tweaks
                .none { !it.selected && it.apply(base).verb == "iku" },
        )
    }

    @Test
    fun aRegularEndingSurvivesWhenTheLanguageKeepsItsCitationForm() {
        val base = english.seeds.first().slots
        assertEquals("She eats rice.", english.surface(base.copy(subject = "she")))
        assertEquals(
            "She sleeps.",
            english.surface(StudyMeshSlots(subject = "she", verb = "sleep")),
            "a generated verb keeps the fused ending: suppletion elsewhere must not drop it",
        )
    }

    @Test
    fun aTiedNounIsItsOwnChunkSoNegationReachesTheVerbAlone() {
        val split = StudyMeshFixtures.burmeseCompound(split = true)
        val engine = StudyMeshEngine(split)
        val base = split.seeds.first().slots
        assertEquals("ကျွန်တော် ခရီးထွက်တယ်။", engine.surface(base))
        assertEquals("ကျွန်တော် ခရီးမထွက်ဘူး။", engine.surface(base.copy(neg = true)))

        val fused = StudyMeshFixtures.burmeseCompound(split = false)
        assertEquals(
            "ကျွန်တော် မခရီးထွက်ဘူး။",
            StudyMeshEngine(fused).surface(fused.seeds.first().slots.copy(neg = true)),
            "the same engine on a coarser lexicon reproduces the defect: this is granularity, not a language branch",
        )
    }

    @Test
    fun anEmbeddedSeedIsShownAsWrittenAndNeverDegraded() {
        val world = StudyMeshFixtures.russianEmbedded()
        val engine = StudyMeshEngine(world)
        val seed = world.seeds.first()
        assertEquals(seed.raw, engine.surface(seed.slots))
        assertTrue(engine.getTweaks(seed.slots).isEmpty(), "swapping a slot would silently drop the clause")
        assertEquals(seed.gloss, engine.gloss(seed.slots))
        assertTrue(engine.glossComplete(seed.slots))

        val bare = world.copy(seeds = world.seeds.map { it.copy(gloss = "") })
        assertTrue(
            !StudyMeshEngine(bare).glossComplete(seed.slots),
            "without the recorded translation the slot gloss cannot say the subordinate clause",
        )

        val two = StudyMeshFixtures.burmeseTwoVerbs()
        assertTrue(
            StudyMeshEngine(two).getTweaks(two.seeds.first().slots).isNotEmpty(),
            "two verb chunks alone are not embedding",
        )
    }

    @Test
    fun aValidatorRejectionRemovesExactlyThatChip() {
        val world = StudyMeshFixtures.burmese()
        val engine = StudyMeshEngine(world)
        val base = world.seeds.first().slots
        val before = engine.getTweaks(base).flatMap { it.tweaks }.filter { !it.selected }
        val target = before.first()
        val rejected = studyMeshStateKey(target.apply(base))

        val pruned = StudyMeshEngine(world.copy(unnaturalKeys = listOf(rejected)))
        val after = pruned.getTweaks(base).flatMap { it.tweaks }.filter { !it.selected }
        assertEquals(before.size - 1, after.size)
        assertTrue(after.none { studyMeshStateKey(it.apply(base)) == rejected })
        assertEquals(
            listOf(rejected),
            mergeStudyMeshWorlds(world, world.copy(unnaturalKeys = listOf(rejected))).unnaturalKeys,
        )
    }

    @Test
    fun glossCompletenessFollowsWhatTheSpecimenShows() {
        assertTrue(english.glossComplete(english.seeds.first().slots))
        assertTrue(burmese.glossComplete(burmese.seeds.first().slots.copy(neg = true)))
        val past = burmese.seeds.first().slots.copy(mood = StudyMeshMood.PAST)
        assertTrue(burmese.glossComplete(past))

        val world = StudyMeshFixtures.burmese()
        val stripped = world.copy(
            seeds = world.seeds.map { it.copy(gloss = "") },
            grammar = world.grammar.map { it.copy(glossCells = emptyList()) },
            paradigm = world.paradigm.copy(glossCells = emptyList()),
        )
        assertTrue(
            !StudyMeshEngine(stripped).glossComplete(past),
            "nothing carries the past, so the dictionary phrase would read as present",
        )
    }

    /**
     * Russian mutates the citation form away: "хотеть" is observed as "хочу". The study text
     * itself proves that form, so the sentence must compose even when the extraction returned
     * no whole-form entry — and the fused ending it learned must not reach another verb.
     */
    private fun mutatedStemWorld(declaredWholeForm: Boolean): StudyMeshWorld {
        val cells = buildList {
            add(StudyMeshRealization(STUDY_MESH_VERB_HOLE + "у", mood = StudyMeshMood.PRESENT))
            if (declaredWholeForm) {
                add(StudyMeshRealization("хочу", mood = StudyMeshMood.PRESENT, wordId = "hotet"))
            }
        }
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = listOf(
                StudyMeshSeed(
                    id = "ru",
                    raw = "Я хочу.",
                    gloss = "I want.",
                    slots = StudyMeshSlots(subject = "ya", verb = "hotet"),
                    chunks = listOf(
                        StudyMeshChunk("Я", null, StudyMeshRole.SUBJECT, "ya", spaceAfter = true),
                        StudyMeshChunk("хочу", null, StudyMeshRole.VERB, "hotet"),
                        StudyMeshChunk(".", null, StudyMeshRole.PUNCT),
                    ),
                ),
            ),
            lexicon = listOf(
                StudyMeshWord("ya", "я", null, "I", StudyMeshRole.SUBJECT, StudyMeshWordSource.STUDY_TEXT),
                StudyMeshWord("hotet", "хотеть", null, "want", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT),
                StudyMeshWord("chitat", "читать", null, "read", StudyMeshRole.VERB, StudyMeshWordSource.GENERATED),
            ),
            paradigm = StudyMeshParadigm(realizations = cells),
        )
    }

    @Test
    fun aMutatedCitationFormComposesWithoutAModelSuppliedWholeForm() {
        listOf(false, true).forEach { declared ->
            val world = mutatedStemWorld(declaredWholeForm = declared)
            assertEquals(
                "Я хочу.",
                StudyMeshEngine(world).surface(world.seeds[0].slots),
                "the observed form was not realized (declared=$declared)",
            )
        }
    }

    @Test
    fun aMutatedStemStillBlocksTheFusedEndingFromAnotherVerb() {
        val world = mutatedStemWorld(declaredWholeForm = false)
        assertTrue(studyMeshStemMutating(world), "the language mutates stems, so fused cells cannot transfer")
        val engine = StudyMeshEngine(world)
        val other = world.seeds[0].slots.copy(verb = "chitat")
        assertEquals(
            "Я читать.",
            engine.surface(other),
            "an ending learned on хотеть was carried onto читать",
        )
    }

    /**
     * A politeness particle can sit on the last noun of a sentence, far from the verb it
     * belongs to. Only the verb's own run is rebuilt from a cell, so a marker outside that
     * run has to stay in the frame or the sentence loses it.
     */
    private fun distantMarkerWorld(
        spaced: Boolean,
        flagged: Boolean,
        clauseCell: Boolean,
        soft: Boolean,
    ): StudyMeshWorld {
        val verb = if (spaced) "ka" else "အဆင်ပြေ"
        val aspect = if (spaced) "ti" else "သွားပြီဗျ"
        val noun = if (spaced) "nu" else "ကျေးဇူး"
        val polite = if (spaced) "pa" else "ပါ"
        val gap = if (spaced) " " else ""
        val raw = verb + gap + aspect + gap + noun + gap + polite
        val chunks = listOf(
            StudyMeshChunk(verb, null, StudyMeshRole.VERB, "v", spaceAfter = spaced),
            StudyMeshChunk(aspect, null, StudyMeshRole.PARTICLE, null, spaceAfter = spaced, verbMarker = true),
            StudyMeshChunk(noun, null, StudyMeshRole.OBJECT, "n", spaceAfter = spaced),
            StudyMeshChunk(polite, null, StudyMeshRole.PARTICLE, null, verbMarker = flagged),
        )
        val cells = buildList {
            add(StudyMeshRealization(STUDY_MESH_VERB_HOLE + gap + aspect, mood = StudyMeshMood.PRESENT))
            if (clauseCell) add(StudyMeshRealization(STUDY_MESH_CLAUSE_HOLE + gap + polite, soft = true))
        }
        return StudyMeshWorld(
            schemaVersion = STUDY_MESH_SCHEMA_VERSION,
            seeds = listOf(
                StudyMeshSeed(
                    id = "distant",
                    raw = raw,
                    gloss = "It is fine, thanks.",
                    slots = StudyMeshSlots(verb = "v", objectSlot = "n", soft = soft),
                    chunks = chunks,
                ),
            ),
            lexicon = listOf(
                StudyMeshWord("v", verb, null, "be fine", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT),
                StudyMeshWord("n", noun, null, "thanks", StudyMeshRole.OBJECT, StudyMeshWordSource.STUDY_TEXT),
            ),
            paradigm = StudyMeshParadigm(realizations = cells),
        )
    }

    @Test
    fun aVerbMarkerOutsideTheVerbRunStaysInTheSentence() {
        listOf(false, true).forEach { spaced ->
            val world = distantMarkerWorld(spaced = spaced, flagged = true, clauseCell = false, soft = false)
            assertEquals(
                world.seeds[0].raw,
                StudyMeshEngine(world).surface(world.seeds[0].slots),
                "a distant marker was dropped (spaced=$spaced)",
            )
        }
    }

    @Test
    fun aDistantMarkerMatchingAnUnselectedClauseCellStaysInTheSentence() {
        listOf(false, true).forEach { spaced ->
            val world = distantMarkerWorld(spaced = spaced, flagged = false, clauseCell = true, soft = false)
            assertEquals(
                world.seeds[0].raw,
                StudyMeshEngine(world).surface(world.seeds[0].slots),
                "an unselected clause cell stole a literal marker (spaced=$spaced)",
            )
        }
    }

    @Test
    fun aDistantMarkerIsNotDoubledWhenItsClauseCellWins() {
        listOf(false, true).forEach { spaced ->
            val world = distantMarkerWorld(spaced = spaced, flagged = false, clauseCell = true, soft = true)
            assertEquals(
                world.seeds[0].raw,
                StudyMeshEngine(world).surface(world.seeds[0].slots),
                "the clause cell and the frame both emitted the marker (spaced=$spaced)",
            )
        }
    }

    // ------------------------------------------------------------ verbless clauses

    @Test
    fun aVerblessSeedComposesVerbatimInBothScripts() {
        listOf(StudyMeshFixtures.verbless(), StudyMeshFixtures.verblessUnspaced()).forEach { world ->
            val engine = StudyMeshEngine(world)
            engine.seeds.filter { it.slots.verb.isBlank() }.forEach { seed ->
                assertEquals(seed.raw, engine.surface(seed.slots), "verbless round-trip failed for ${seed.id}")
            }
        }
    }

    @Test
    fun aClauseCellNeverWrapsAClauseWithNoVerb() {
        val engine = StudyMeshEngine(StudyMeshFixtures.verblessUnspaced())
        val seed = engine.seeds.first()
        assertEquals("ပန်းသုံးပန်း။", engine.surface(seed.slots), "a realis marker attached to a counting label")
        assertEquals("ငှက်နှစ်ကောင်။", engine.surface(seed.slots.copy(subject = "hngak-hnkaung")))
    }

    @Test
    fun nounSwapsKeepTheirOwnFramesAndTheirOwnGloss() {
        val engine = StudyMeshEngine(StudyMeshFixtures.verbless())
        val flowers = engine.seeds.first { it.id == "ru-label-0" }
        val birds = engine.seeds.first { it.id == "ru-label-1" }
        assertEquals(setOf("tri-tsvetka"), studyMeshWordsIn(flowers.slots))
        val swapped = flowers.slots.copy(subject = birds.slots.subject)
        assertEquals("Две птицы.", engine.surface(swapped))
        assertEquals("Two birds.", engine.gloss(swapped))
        assertTrue(engine.glossComplete(swapped))

        // A noun-only state no seed attests still glosses from the skeleton, with no verbal hole.
        val bare = flowers.slots.copy(subject = "ya")
        assertEquals("Я.", engine.surface(bare))
        assertEquals("I.", engine.gloss(bare))
        assertTrue(engine.glossComplete(bare), "a clause with no verb has nothing verbal left to say")
        assertTrue(
            !engine.glossComplete(bare.copy(mood = StudyMeshMood.PAST)),
            "nothing in a verbless clause attests a past",
        )
    }

    @Test
    fun normalizeNeverInventsAVerbForAVerblessClause() {
        val engine = StudyMeshEngine(StudyMeshFixtures.verbless())
        val blank = StudyMeshSlots(subject = "tri-tsvetka", verb = "")
        assertEquals(blank, engine.normalize(blank))
        assertEquals(blank, engine.normalize(engine.normalize(blank)))
        assertEquals("khotet", engine.normalize(blank.copy(verb = "no-such-verb")).verb)
        // No verb exists to license an object, so the transitivity repair must not strip one.
        val withObject = blank.copy(objectSlot = "knigu")
        assertEquals(withObject, engine.normalize(withObject))
    }

    @Test
    fun aVerblessStateWithholdsEveryVerbalChip() {
        val engine = StudyMeshEngine(StudyMeshFixtures.verbless())
        val label = engine.seeds.first().slots
        assertEquals(listOf("subject"), engine.getTweaks(label).map { it.key })
        val verbal = engine.seeds.first { it.id == "ru-0" }.slots
        assertTrue(
            engine.getTweaks(verbal).map { it.key }.containsAll(listOf("verb", "mood", "negation")),
            "the verbal seed in the same world keeps its verbal chips",
        )
    }

    @Test
    fun removingTheLastNounIsNotAMove() {
        listOf(StudyMeshFixtures.verbless(), StudyMeshFixtures.verblessUnspaced()).forEach { world ->
            val engine = StudyMeshEngine(world)
            val label = engine.seeds.first().slots
            val tweaks = engine.getTweaks(label).flatMap { it.tweaks }
            assertTrue(tweaks.none { it.code.endsWith(":remove") }, "a verbless clause with no noun says nothing")
            tweaks.forEach { tweak ->
                assertTrue(
                    engine.surface(tweak.apply(label)).any { it.isLetter() },
                    "tweak ${tweak.code} left only punctuation",
                )
            }
        }
    }

    @Test
    fun twoVerblessSeedsAreConnectedByOneSlotMoves() {
        listOf(StudyMeshFixtures.verbless(), StudyMeshFixtures.verblessUnspaced()).forEach { world ->
            val engine = StudyMeshEngine(world)
            val labels = engine.seeds.filter { it.slots.verb.isBlank() }
            labels.forEach { from ->
                labels.forEach { to ->
                    val path = engine.bfs(from.slots, to.slots)
                    assertTrue(path.isNotEmpty(), "${from.id}→${to.id} is unreachable")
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

    // ------------------------------------------------- a label's noun is never a time adjunct

    @Test
    fun everyWeekdayLabelCompetesForTheOneNounSlot() {
        val world = StudyMeshFixtures.dayLabels()
        val engine = StudyMeshEngine(world)
        val ids = world.lexicon.map { it.id }.toSet()
        assertEquals(ids.size, engine.seeds.size)
        engine.seeds.forEach { seed ->
            assertNull(seed.slots.time, "${seed.id} locates an event in time that it does not have")
            assertTrue(seed.slots.subject in ids, "${seed.id} lost its noun")
            assertEquals(seed.raw, engine.surface(seed.slots), "round-trip failed for ${seed.id}")
            assertEquals(seed.gloss, engine.gloss(seed.slots))
            val groups = engine.getTweaks(seed.slots)
            assertEquals(listOf("subject"), groups.map { it.key }, "${seed.id} is split across two decks")
            val offered = groups.single().tweaks.map { it.code.substringAfterLast(':') }.toSet()
            assertEquals(ids, offered, "${seed.id} cannot reach every other day")
        }
    }

    @Test
    fun aWeekdaySwapIsOneMoveAndNeverAddsASecondNoun() {
        val world = StudyMeshFixtures.dayLabels()
        val engine = StudyMeshEngine(world)
        val rawMonday = world.seeds.first { it.id == "day-monday" }.slots
        val rawTuesday = world.seeds.first { it.id == "day-tuesday" }.slots
        assertEquals("monday", rawMonday.time, "the stored world still carries the split")
        assertEquals("tuesday", rawTuesday.subject)
        world.seeds.forEach { from ->
            world.seeds.filter { it.id != from.id }.forEach { to ->
                assertNotNull(engine.oneMove(from.slots, to.slots), "${from.id}→${to.id} is not a one-slot move")
            }
        }
        val tweak = engine.tweakByCode(rawMonday, "subject:replace:tuesday")
        assertNotNull(tweak, "Tuesday is not offered from Monday")
        val moved = tweak.apply(rawMonday)
        assertEquals("Tuesday.", engine.surface(moved), "the swap added a noun instead of replacing one")
        assertEquals("Tuesday.", engine.gloss(moved))
        assertEquals(engine.normalize(rawTuesday), moved)
        assertEquals(
            engine.normalize(rawTuesday),
            engine.normalize(rawMonday.copy(subject = "tuesday")),
            "a verbless clause kept two noun slots",
        )
    }

    @Test
    fun aVerbalSeedKeepsItsGenuineTimeAdjunct() {
        val engine = StudyMeshEngine(StudyMeshFixtures.dayLabelsMixed())
        val verbal = engine.seeds.first { it.id == "day-verbal" }
        assertEquals("monday", verbal.slots.time)
        assertEquals("On Monday I go.", engine.surface(verbal.slots))
        assertTrue(engine.getTweaks(verbal.slots).map { it.key }.contains("time"))
        val swapped = engine.tweakByCode(verbal.slots, "time:replace:wednesday")!!.apply(verbal.slots)
        assertEquals("On Wednesday I go.", engine.surface(swapped))

        val label = engine.seeds.first { it.id == "day-monday" }
        assertNull(label.slots.time)
        assertEquals("Monday.", engine.surface(label.slots))
        assertEquals(listOf("subject"), engine.getTweaks(label.slots).map { it.key })
    }

    // ------------------------------------------------------------ questions

    @Test
    fun anUnspacedQuestionParticleIsNeitherStrandedNorDoubled() {
        val world = StudyMeshFixtures.polarQuestion(spaced = false)
        val engine = StudyMeshEngine(world)
        world.seeds.forEach { assertEquals(it.raw, engine.surface(it.slots), "question round-trip failed for ${it.id}") }
        val base = world.seeds.first().slots
        assertEquals("私はごはんを食べましたか。", engine.surface(base.copy(mood = StudyMeshMood.PAST)))
        assertEquals("私はごはんを食べませんか。", engine.surface(base.copy(neg = true)))
        assertEquals("私はごはんを食べませんでしたか。", engine.surface(base.copy(mood = StudyMeshMood.PAST, neg = true)))
        assertEquals("私はごはんを飲みますか。", engine.surface(base.copy(verb = "nomu")))
        assertEquals(1, engine.render(base.copy(mood = StudyMeshMood.PAST)).count { it.text == "か" })
    }

    @Test
    fun aSpacedQuestionKeepsItsParticleAndItsTerminator() {
        val world = StudyMeshFixtures.polarQuestion(spaced = true)
        val engine = StudyMeshEngine(world)
        world.seeds.forEach { assertEquals(it.raw, engine.surface(it.slots), "question round-trip failed for ${it.id}") }
        val base = world.seeds.first().slots
        assertEquals("Anh đã ăn cơm à?", engine.surface(base.copy(mood = StudyMeshMood.PAST)))
        assertEquals("Anh không ăn cơm à?", engine.surface(base.copy(neg = true)))
        assertEquals("Anh uống nước à?", engine.surface(base.copy(verb = "uong", objectSlot = "nuoc")))
        assertEquals("?", engine.render(base.copy(neg = true)).last().text)
        assertEquals(1, engine.render(base.copy(mood = StudyMeshMood.PAST)).count { it.text == "à" })
    }

    @Test
    fun aQuestionStaysAQuestionWhenTheTextAlsoHasStatements() {
        val world = StudyMeshFixtures.questionAmongStatements()
        val engine = StudyMeshEngine(world)
        world.seeds.forEach { assertEquals(it.raw, engine.surface(it.slots), "round-trip failed for ${it.id}") }
        val question = world.seeds.first { it.id == "ja-q0" }.slots
        assertEquals(
            "私はごはんを食べませんか。",
            engine.surface(question.copy(neg = true)),
            "negating a question turned it into a statement: the question particle is not in the slot layer",
        )
    }

    // ------------------------------------------------------------ numerals and classifiers

    @Test
    fun aQuantityInsideTheNounTravelsWithTheSlot() {
        val world = StudyMeshFixtures.burmeseExistential()
        val engine = StudyMeshEngine(world)
        world.seeds.forEach { assertEquals(it.raw, engine.surface(it.slots), "round-trip failed for ${it.id}") }
        val one = world.seeds.first().slots
        val two = world.seeds[1].slots
        assertTrue(engine.stateKey(one) != engine.stateKey(two), "two quantities must not share one state key")
        assertEquals(world.seeds[1], engine.seedFor(two))
        val swapped = one.copy(subject = "hngak-hnkaung")
        assertEquals("ငှက်နှစ်ကောင်ရှိသည်။", engine.surface(swapped))
        assertEquals("There are two birds.", engine.gloss(swapped))
        assertEquals("သစ်ပင်တစ်ပင်မရှိဘူး။", engine.surface(one.copy(neg = true)))
        assertEquals("ငှက်နှစ်ကောင်မရှိဘူး။", engine.surface(swapped.copy(neg = true)))
    }

    @Test
    fun aQuantityOutsideTheNounIsGranularityNotALanguageBranch() {
        val world = StudyMeshFixtures.burmeseCountingSplit()
        val engine = StudyMeshEngine(world)
        val one = world.seeds.first()
        val three = world.seeds[1]
        assertEquals(
            engine.stateKey(one.slots),
            engine.stateKey(three.slots),
            "a quantity left in a particle makes two sentences one state",
        )
        assertEquals(one, engine.seedFor(three.slots), "the reported mis-activation: seed 3 selects seed 1")
        assertEquals(
            one.raw,
            engine.surface(three.slots),
            "the coarser lexicon cannot show the second quantity at all; the fix is extraction granularity, not a Burmese branch",
        )
    }

    // ------------------------------------------------------------ agreement outside the present

    @Test
    fun pastAgreementFollowsTheSubjectOutsideThePresent() {
        val world = StudyMeshFixtures.russianPastAgreement()
        val engine = StudyMeshEngine(world)
        world.seeds.forEach { assertEquals(it.raw, engine.surface(it.slots), "round-trip failed for ${it.id}") }
        val masculine = world.seeds.first().slots
        assertEquals("Она пришла.", engine.surface(masculine.copy(subject = "ona")))
        assertEquals("Мы пришли.", engine.surface(masculine.copy(subject = "my")))
        assertEquals("Она не пришла.", engine.surface(masculine.copy(subject = "ona", neg = true)))
        assertEquals("Мы не пришли.", engine.surface(masculine.copy(subject = "my", neg = true)))
        assertEquals(
            StudyMeshMoveType.RIPPLE,
            engine.oneMove(masculine, masculine.copy(subject = "ona")),
            "a subject swap that changes the verb's form is a ripple, not a solid move",
        )
    }

    @Test
    fun agreementHoldsInsideAProgressiveAndItsNegative() {
        val world = StudyMeshFixtures.englishProgressiveAgreement()
        val engine = StudyMeshEngine(world)
        world.seeds.forEach { assertEquals(it.raw, engine.surface(it.slots), "round-trip failed for ${it.id}") }
        val base = world.seeds.first().slots
        assertEquals("She is eating rice.", engine.surface(base.copy(subject = "she")))
        assertEquals("I am not eating rice.", engine.surface(base.copy(neg = true)))
        assertEquals("She is not eating rice.", engine.surface(base.copy(subject = "she", neg = true)))
        assertEquals("She eats rice.", engine.surface(base.copy(subject = "she", mood = StudyMeshMood.PRESENT)))
    }

    // ------------------------------------------------------------ case marking

    @Test
    fun aSwappedObjectKeepsTheCaseItsVerbGoverns() {
        val world = StudyMeshFixtures.russianCase()
        val engine = StudyMeshEngine(world)
        world.seeds.forEach { assertEquals(it.raw, engine.surface(it.slots), "round-trip failed for ${it.id}") }
        val read = world.seeds.first().slots
        assertTrue(
            engine.getTweaks(read).first { it.key == "object" }.tweaks.none { !it.selected && it.label == "другу" },
            "a dative object must not be offered to an accusative verb",
        )
        assertEquals("Я не читаю книгу.", engine.surface(read.copy(neg = true)))
        assertEquals(
            "Я помогаю.",
            engine.surface(read.copy(verb = "pomogat")),
            "an object the new verb cannot govern is dropped, not left in the wrong case",
        )
    }

    @Test
    fun aSubjectCaseMarkerIsNeitherStrandedNorDoubled() {
        val world = StudyMeshFixtures.burmeseSubjectMarker()
        val engine = StudyMeshEngine(world)
        world.seeds.forEach { assertEquals(it.raw, engine.surface(it.slots), "round-trip failed for ${it.id}") }
        val base = world.seeds.first().slots
        assertEquals("သူက ထမင်းစားတယ်။", engine.surface(base.copy(subject = "thu")))
        assertEquals("ငါက ထမင်းမစားဘူး။", engine.surface(base.copy(neg = true)))
        assertEquals("ထမင်းစားတယ်။", engine.surface(base.copy(subject = null)), "a case marker cannot outlive its noun")
        assertEquals(1, engine.render(base.copy(subject = "thu")).count { it.text == "က" })
    }

    // ------------------------------------------------------------ separate-word modals

    @Test
    fun aSeparateWordModalSurvivesComposition() {
        val world = StudyMeshFixtures.englishModal()
        val engine = StudyMeshEngine(world)
        assertEquals("I must eat rice.", engine.surface(world.seeds.first().slots))
        val chain = StudyMeshFixtures.englishModal(asSecondVerb = true)
        assertEquals("I must eat rice.", StudyMeshEngine(chain).surface(chain.seeds.first().slots))
    }

    @Test
    fun negatingAModalParticleNegatesTheModalNotTheMainVerb() {
        val world = StudyMeshFixtures.englishModal()
        val engine = StudyMeshEngine(world)
        assertEquals(
            "I must not eat rice.",
            engine.surface(world.seeds.first().slots.copy(neg = true)),
            "negation dropped the modal and negated the main verb instead",
        )
    }

    @Test
    fun negatingAModalStoredAsASecondVerbNegatesTheModalNotTheMainVerb() {
        val chain = StudyMeshFixtures.englishModal(asSecondVerb = true)
        assertEquals(
            "I must not eat rice.",
            StudyMeshEngine(chain).surface(chain.seeds.first().slots.copy(neg = true)),
            "negation landed inside the modal chain instead of on the modal",
        )
    }

    @Test
    fun aPostVerbalModalInsideACircumfixNegatesTheWholeComplex() {
        val world = StudyMeshFixtures.burmeseModal()
        val engine = StudyMeshEngine(world)
        val base = world.seeds.single().slots
        assertEquals(world.seeds.single().raw, engine.surface(base))
        assertEquals("ငါ ထမင်းမစားနိုင်ဘူး။", engine.surface(base.copy(neg = true)))
        assertEquals("ငါ ထမင်းစားတယ်။", engine.surface(base.copy(modal = null)))
        assertEquals(
            listOf("နိုင်ဘူး"),
            engine.render(base.copy(neg = true)).filter { it.role == StudyMeshRole.MODAL }.map { it.text },
            "the modal is emitted once, by the cell, and keeps the marker fused to it in this script",
        )
        assertEquals("naing", engine.render(base).single { it.role == StudyMeshRole.MODAL }.wordId)
        assertEquals("I cannot eat rice.", engine.gloss(base.copy(neg = true)))
    }

    @Test
    fun theModalDeckSwapsAndRemovesTheModal() {
        val world = StudyMeshFixtures.englishModal()
        val engine = StudyMeshEngine(world)
        val base = world.seeds.first().slots
        val group = engine.getTweaks(base).single { it.key == "modal" }
        assertEquals(
            setOf("modal:replace:must", "modal:replace:can", "modal:remove"),
            group.tweaks.map { it.code }.toSet(),
        )
        assertTrue(group.tweaks.single { it.code == "modal:replace:must" }.selected)
        assertEquals("I can eat rice.", engine.surface(base.copy(modal = "can")))
        assertEquals("I cannot eat rice.", engine.surface(base.copy(modal = "can", neg = true)))
        assertEquals("I eat rice.", engine.surface(base.copy(modal = null)))
        assertEquals(
            "I eat rice.",
            engine.surface(group.tweaks.single { it.kind == StudyMeshTweakKind.REMOVE }.apply(base)),
        )
    }

    @Test
    fun aMoodTheModalCannotExpressIsNotOffered() {
        val world = StudyMeshFixtures.englishModal()
        val engine = StudyMeshEngine(world)
        val withModal = world.seeds.first().slots
        val moods = { state: StudyMeshSlots ->
            engine.getTweaks(state).single { it.key == "mood" }.tweaks.map { it.code }.toSet()
        }
        assertEquals(setOf("mood:replace:present"), moods(withModal))
        assertTrue("mood:replace:will" in moods(withModal.copy(modal = null)))
    }

    @Test fun randomWalksAlwaysRenderAndStayNormalizedModal() =
        assertWalksStayNormalized(StudyMeshEngine(StudyMeshFixtures.englishModal()))

    // ------------------------------------------------------------ negation scope

    @Test
    fun constituentNegationIsIndependentOfClauseNegation() {
        val world = StudyMeshFixtures.englishConstituentNegation()
        val engine = StudyMeshEngine(world)
        val seed = world.seeds.first { it.id == "en-constituent" }
        assertEquals(seed.raw, engine.surface(seed.slots))
        val negated = seed.slots.copy(neg = true)
        assertEquals("She does not eat bread, not rice.", engine.surface(negated))
        assertEquals(
            2,
            engine.render(negated).count { it.text == "not" },
            "the clause marker and the constituent marker are two different negations",
        )
    }

    @Test
    fun negativeConcordMarksTheClauseExactlyOnce() {
        val world = StudyMeshFixtures.spanishNegativeConcord()
        val engine = StudyMeshEngine(world)
        world.seeds.forEach { assertEquals(it.raw, engine.surface(it.slots), "round-trip failed for ${it.id}") }
        val concord = world.seeds.first().slots
        assertEquals(1, engine.surface(concord).split(" ").count { it == "no" }, "the clause is marked once")
        assertEquals("Yo no veo el libro.", engine.surface(concord.copy(objectSlot = "libro")))
        assertEquals("Yo veo el libro.", engine.surface(concord.copy(objectSlot = "libro", neg = false)))
    }
}
