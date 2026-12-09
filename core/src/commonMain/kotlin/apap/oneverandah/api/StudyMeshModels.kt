package apap.oneverandah.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Bumped whenever the extraction/expansion payload shape changes, invalidating cached AI output.
 * A field added with a default that leaves every stored world behaving as before does not bump
 * it: only a stored world that would render differently needs a paid rebuild.
 */
const val STUDY_MESH_SCHEMA_VERSION = 4

/**
 * Bumped whenever the mesh prompts change, invalidating cached AI output. A stored world is
 * never rebuilt for this: only [STUDY_MESH_SCHEMA_VERSION] makes one stale.
 */
const val STUDY_MESH_PROMPT_VERSION = 7

/** Expansion and grammar-card batch size, matching the other batched study steps. */
const val STUDY_MESH_BATCH_SIZE = 8

/** Hole for the verb's citation form, or for its mood-resolved form when a cell is a pure modifier. */
const val STUDY_MESH_VERB_HOLE = "{v}"

/** Hole for a whole finished clause, used by clause-level markers such as English "please". */
const val STUDY_MESH_CLAUSE_HOLE = "{clause}"

/** Hole for the uninflected learner-language gloss of the verb. */
const val STUDY_MESH_BASE_HOLE = "{base}"

@Serializable
enum class StudyMeshRole {
    @SerialName("time") TIME,
    @SerialName("subject") SUBJECT,
    @SerialName("object") OBJECT,
    @SerialName("verb") VERB,
    @SerialName("modal") MODAL,
    @SerialName("particle") PARTICLE,
    @SerialName("punct") PUNCT,
}

@Serializable
enum class StudyMeshWordSource {
    @SerialName("study_text") STUDY_TEXT,
    @SerialName("generated") GENERATED,
}

@Serializable
enum class StudyMeshMood {
    @SerialName("will") WILL,
    @SerialName("present") PRESENT,
    @SerialName("past") PAST,
    @SerialName("progressive") PROGRESSIVE,
    @SerialName("want") WANT,
    @SerialName("wanted") WANTED,
    @SerialName("lets") LETS,
    @SerialName("please") PLEASE,
}

/**
 * One paradigm cell: how a feature bundle is realized, as a whole form rather than a
 * pile of affixes. A cell wins outright over less specific ones, so a circumfix
 * (`မ{v}ဘူး`), an auxiliary chain (`did not {v}`), a fused ending (`{v}တယ်`) and a
 * suppletive word (`ate`) are all the same data and none needs a special case.
 *
 * [template] holds at most one hole. `{v}` takes the bare verb stem, `{clause}` takes a
 * finished clause, and no hole at all means the template *is* the whole form. [reading]
 * is a parallel template carrying the same hole.
 *
 * Null features are wildcards. The more features a cell names, the more specific it is.
 */
@Serializable
data class StudyMeshRealization(
    val template: String = "",
    val reading: String? = null,
    val mood: StudyMeshMood? = null,
    val neg: Boolean? = null,
    val soft: Boolean? = null,
    /** Subject word id this cell agrees with; null means "any subject". */
    val agreesWith: String? = null,
    /** Verb this cell belongs to; null means it applies to the whole language. */
    val wordId: String? = null,
    /** Modal lexeme this cell realizes; null means it applies with or without one. */
    val modal: String? = null,
) {
    val specificity: Int
        get() = (if (modal != null) 32 else 0) +
            (if (wordId != null) 16 else 0) +
            (if (agreesWith != null) 8 else 0) +
            (if (mood != null) 4 else 0) +
            (if (neg != null) 2 else 0) +
            (if (soft != null) 1 else 0)

    /**
     * True when a `{v}` hole is glued to adjacent letters, so the template assumes a
     * particular stem shape. A separate-word chain ("did not {v}") assumes nothing.
     */
    val fusesStem: Boolean
        get() {
            if (studyMeshHoleOf(template) != STUDY_MESH_VERB_HOLE) return false
            val pre = template.substringBefore(STUDY_MESH_VERB_HOLE)
            val post = template.substringAfter(STUDY_MESH_VERB_HOLE)
            return (pre.isNotEmpty() && !pre.last().isWhitespace()) ||
                (post.isNotEmpty() && !post.first().isWhitespace())
        }

    /**
     * True when the cell marks only polarity or politeness, leaving the mood to another
     * cell. It wraps the form that mood already resolved ("не {v}" over "хочу"), rather
     * than the citation form, which would give the infinitive "не хотеть".
     */
    val modifiesOnly: Boolean
        get() = mood == null && modal == null && (neg == true || soft == true)

    fun matches(state: StudyMeshSlots, ignoreSoft: Boolean = false): Boolean {
        if (modal != null && modal != state.modal) return false
        if (wordId != null && wordId != state.verb) return false
        if (agreesWith != null && agreesWith != state.subject) return false
        if (mood != null && mood != state.mood) return false
        if (neg != null && neg != state.neg) return false
        if (!ignoreSoft && soft != null && soft != state.soft) return false
        return true
    }

    /**
     * Removes a stem the template restates right against the hole. A model that leaves its example
     * verb fused there ("သွား{v}တယ်") would say the stem twice once the stem is dropped in. Only the
     * stem being inserted is removed, so a marker spelling some other verb is left alone.
     */
    fun withoutStemLeak(stem: String, stemReading: String? = null): StudyMeshRealization {
        if (stem.isBlank() || studyMeshHoleOf(template) != STUDY_MESH_VERB_HOLE) return this
        val pre = template.substringBefore(STUDY_MESH_VERB_HOLE)
        val post = template.substringAfter(STUDY_MESH_VERB_HOLE)
        val trimmedPre = if (pre.endsWith(stem)) pre.dropLast(stem.length) else pre
        val trimmedPost = if (post.startsWith(stem)) post.drop(stem.length) else post
        if (trimmedPre == pre && trimmedPost == post) return this
        val parallel = reading?.takeIf { studyMeshHoleOf(it) == STUDY_MESH_VERB_HOLE }?.let { form ->
            val spoken = stemReading?.takeIf { it.isNotBlank() } ?: return@let null
            val spokenPre = form.substringBefore(STUDY_MESH_VERB_HOLE)
            val spokenPost = form.substringAfter(STUDY_MESH_VERB_HOLE)
            (if (spokenPre.endsWith(spoken)) spokenPre.dropLast(spoken.length) else spokenPre) +
                STUDY_MESH_VERB_HOLE +
                (if (spokenPost.startsWith(spoken)) spokenPost.drop(spoken.length) else spokenPost)
        }
        return copy(template = trimmedPre + STUDY_MESH_VERB_HOLE + trimmedPost, reading = parallel)
    }
}

/** The hole a template carries, or null when the template is a whole form. */
fun studyMeshHoleOf(template: String): String? = when {
    STUDY_MESH_VERB_HOLE in template -> STUDY_MESH_VERB_HOLE
    STUDY_MESH_CLAUSE_HOLE in template -> STUDY_MESH_CLAUSE_HOLE
    STUDY_MESH_BASE_HOLE in template -> STUDY_MESH_BASE_HOLE
    else -> null
}

/** True when the template is usable: non-blank and carrying at most one hole. */
fun studyMeshTemplateValid(template: String): Boolean {
    if (template.isBlank()) return false
    val holes = listOf(STUDY_MESH_VERB_HOLE, STUDY_MESH_CLAUSE_HOLE, STUDY_MESH_BASE_HOLE)
    return holes.sumOf { hole -> template.split(hole).size - 1 } <= 1
}

/**
 * A learner-language sentence skeleton. `{time} {subject} {verb} {object} {soft}` are
 * filled by the engine; `[...]` groups vanish when any placeholder inside them is empty.
 * Tense and polarity live in the verb's gloss cell, never here, so auxiliaries cannot double.
 */
@Serializable
data class StudyMeshGlossPattern(
    val template: String = "",
    val mood: StudyMeshMood? = null,
    val neg: Boolean? = null,
    val soft: Boolean? = null,
)

/**
 * Language-level morphology, produced by one build-queue call. Nothing here is
 * language-specific code: the engine only ever reads these declarations.
 */
@Serializable
data class StudyMeshParadigm(
    /** Cells realizing the verb (`{v}` or whole forms) and the clause (`{clause}`). */
    val realizations: List<StudyMeshRealization> = emptyList(),
    /** Learner-language cells, filled with the verb's gloss (`{v}`) or plain gloss (`{base}`). */
    val glossCells: List<StudyMeshRealization> = emptyList(),
    /** Sentence terminator observed in the text, used when no seed frame supplies one. */
    val punctuation: String = "",
    val glossPatterns: List<StudyMeshGlossPattern> = emptyList(),
) {
    val isEmpty: Boolean
        get() = realizations.isEmpty() && glossCells.isEmpty() &&
            punctuation.isBlank() && glossPatterns.isEmpty()
}

/**
 * Slot layer: the mesh lives here. Every non-null slot holds a lexicon word id,
 * never a surface form, so rendering stays the only place word order lives.
 */
@Serializable
data class StudyMeshSlots(
    val time: String? = null,
    val subject: String? = null,
    val verb: String,
    @SerialName("object") val objectSlot: String? = null,
    val soft: Boolean = false,
    val neg: Boolean = false,
    val mood: StudyMeshMood = StudyMeshMood.PRESENT,
    /**
     * Modal lexeme of the verb complex ("must", နိုင်, phải). A feature of the complex, not a
     * frame position: the winning verb cell emits it, so a circumfix and an auxiliary chain
     * are the same data.
     */
    val modal: String? = null,
)

/** Surface layer: one rendered piece of a sentence. */
@Serializable
data class StudyMeshChunk(
    val text: String,
    val reading: String? = null,
    val role: StudyMeshRole,
    val wordId: String? = null,
    val spaceAfter: Boolean = false,
    /** Particles only: true when the piece marks the verb (tense, mood, polarity, politeness). */
    val verbMarker: Boolean = false,
)

@Serializable
data class StudyMeshWord(
    val id: String,
    /**
     * Verbs carry the citation form (the dictionary entry: хотеть, 食べる, eat, ထွက်).
     * A language whose verbs keep that form inside their inflections realizes them with
     * language-level templates; one that mutates it needs whole forms per lexeme.
     */
    val surface: String,
    val reading: String? = null,
    /** Learner-language gloss. */
    val gloss: String,
    val role: StudyMeshRole,
    val source: StudyMeshWordSource,
    /** Verbs only: whether an object slot is grammatical with this verb. */
    val transitive: Boolean = false,
    /** Verbs only: semantic categories this verb accepts. Empty means "no restriction known". */
    val accepts: List<String> = emptyList(),
    /** Objects only: semantic categories this word belongs to. */
    val classes: List<String> = emptyList(),
    /** Time words only: moods this word is compatible with. Empty means "any mood". */
    val moods: List<StudyMeshMood> = emptyList(),
    /** Objects only: learner-language gloss overrides keyed by the verb they pair with. */
    val glossByVerb: Map<String, String> = emptyMap(),
)

@Serializable
data class StudyMeshGrammarCard(
    val wordId: String,
    /** Learner-language explanation of the inflection or government rule. */
    val note: String = "",
    /** Cells for this word only: irregular forms, agreement, suppletion. */
    val realizations: List<StudyMeshRealization> = emptyList(),
    /** Learner-language verb phrases per feature bundle, so glosses read as real sentences. */
    val glossCells: List<StudyMeshRealization> = emptyList(),
)

/**
 * Learner-language **labels** for chips and tags. These are never assembled into a
 * sentence: a label like "is...-ing" is a description, not a fragment.
 */
@Serializable
data class StudyMeshGlossHints(
    val moods: Map<String, String> = emptyMap(),
    val neg: String = "not",
    val soft: String = "please",
    /** Default learner-language skeleton, refined by the paradigm step. */
    val pattern: String = "",
)

/** One study-text sentence, decomposed into slots plus its literal surface pieces. */
@Serializable
data class StudyMeshSeed(
    val id: String,
    val raw: String,
    val reading: String? = null,
    val gloss: String = "",
    val sentenceIndex: Int = -1,
    val slots: StudyMeshSlots,
    val chunks: List<StudyMeshChunk> = emptyList(),
    /**
     * The sentence embeds a clause the slot layer cannot represent ("I want you to come").
     * Such a seed is shown as written: swapping its slots would silently drop the clause.
     */
    val embedded: Boolean = false,
)

/**
 * AI-derived mesh content, persisted with the study session. Learner mesh state
 * (current sentence, trail, undo stack, coverage) is deliberately never stored here.
 */
@Serializable
data class StudyMeshWorld(
    /** Documents written before this field existed decode as 0 and are rebuilt. */
    val schemaVersion: Int = 0,
    val seeds: List<StudyMeshSeed> = emptyList(),
    val lexicon: List<StudyMeshWord> = emptyList(),
    val grammar: List<StudyMeshGrammarCard> = emptyList(),
    val glossHints: StudyMeshGlossHints = StudyMeshGlossHints(),
    val paradigm: StudyMeshParadigm = StudyMeshParadigm(),
    /** Batch indexes whose expansion call succeeded; resume skips these. */
    val expandedBatches: List<Int> = emptyList(),
    /** Batch indexes whose grammar-card call succeeded; resume skips these. */
    val grammarBatches: List<Int> = emptyList(),
    /** False when the study language marks no inflection on these words. */
    val inflecting: Boolean = true,
    /** True once the language-level paradigm call succeeded. */
    val paradigmReady: Boolean = false,
    /** True once the expansion step added compatible partner words. */
    val expanded: Boolean = false,
    /** True once grammar cards were generated (or skipped for an isolating language). */
    val grammarReady: Boolean = false,
    /** True once generated sentences were naturalness-checked. */
    val validated: Boolean = false,
    /** State keys of generated sentences the validator judged natural. */
    val naturalKeys: List<String> = emptyList(),
    /** State keys the validator judged unnatural; the deck never offers a move into one. */
    val unnaturalKeys: List<String> = emptyList(),
)

/** A world written by an older schema decodes with no usable cells, so it must be rebuilt. */
fun studyMeshWorldStale(world: StudyMeshWorld?): Boolean =
    world != null && world.schemaVersion < STUDY_MESH_SCHEMA_VERSION

@Serializable
data class StudyMeshExtractRequest(
    val text: String,
    val textLanguageTag: String,
    val languageTag: String,
    val sentence: String,
    val sentenceIndex: Int,
)

@Serializable
data class StudyMeshExtractResult(
    val seeds: List<StudyMeshSeed>,
    val words: List<StudyMeshWord> = emptyList(),
    /** Cells observed in this sentence, including its negative counterpart. */
    val realizations: List<StudyMeshRealization> = emptyList(),
    val glossHints: StudyMeshGlossHints? = null,
    /** False when the study language marks no inflection on these words. */
    val inflects: Boolean = true,
)

@Serializable
data class StudyMeshExpandRequest(
    val text: String,
    val textLanguageTag: String,
    val languageTag: String,
    val words: List<StudyMeshWord>,
)

@Serializable
data class StudyMeshGrammarRequest(
    val text: String,
    val textLanguageTag: String,
    val languageTag: String,
    val words: List<StudyMeshWord>,
    /** Agreement targets, supplied as context so cells can name a subject word id. */
    val subjects: List<StudyMeshWord> = emptyList(),
    /** Modal lexemes, supplied as context so cells can name the modal they realize. */
    val modals: List<StudyMeshWord> = emptyList(),
    val paradigm: StudyMeshParadigm = StudyMeshParadigm(),
    /** Per verb, the bundles the paradigm cannot realize for it, computed not guessed. */
    val gaps: Map<String, List<String>> = emptyMap(),
)

/** One language-level call: the whole morphology of the study language, plus gloss skeletons. */
@Serializable
data class StudyMeshParadigmRequest(
    val text: String,
    val textLanguageTag: String,
    val languageTag: String,
    val seeds: List<StudyMeshSeed> = emptyList(),
    val words: List<StudyMeshWord> = emptyList(),
    val realizations: List<StudyMeshRealization> = emptyList(),
)

@Serializable
data class StudyMeshParadigmResult(
    val paradigm: StudyMeshParadigm = StudyMeshParadigm(),
    val glossHints: StudyMeshGlossHints? = null,
)

@Serializable
data class StudyMeshValidateRequest(
    val text: String,
    val textLanguageTag: String,
    val languageTag: String,
    val sentences: List<String>,
)

/**
 * Expansion batches over study-text words. The lexicon is append-only, so batch
 * indexes stay stable across steps and can be checkpointed individually.
 */
fun studyMeshExpansionBatches(world: StudyMeshWorld): List<List<StudyMeshWord>> =
    world.lexicon
        // A generated modal would need its own paradigm cells, which only the study text can prove.
        .filter { it.source == StudyMeshWordSource.STUDY_TEXT && it.role != StudyMeshRole.MODAL }
        .chunked(STUDY_MESH_BATCH_SIZE)

/**
 * Grammar-card batches over verbs. Isolating languages need these too: the cards carry the
 * learner-language gloss cells that make computed sentences read as real sentences.
 */
fun studyMeshGrammarBatches(world: StudyMeshWorld): List<List<StudyMeshWord>> =
    world.lexicon.filter { it.role == StudyMeshRole.VERB }.chunked(STUDY_MESH_BATCH_SIZE)

fun StudyMeshRole.isSlotRole(): Boolean = when (this) {
    StudyMeshRole.TIME, StudyMeshRole.SUBJECT, StudyMeshRole.OBJECT, StudyMeshRole.VERB -> true
    StudyMeshRole.MODAL, StudyMeshRole.PARTICLE, StudyMeshRole.PUNCT -> false
}

fun StudyMeshMood.wireName(): String = name.lowercase()

fun studyMeshMoodFromWire(value: String): StudyMeshMood? =
    StudyMeshMood.entries.firstOrNull { it.name.equals(value.trim(), ignoreCase = true) }

/** Additive merge: expansion and grammar steps must never discard extracted study-text content. */
fun mergeStudyMeshWorlds(existing: StudyMeshWorld?, incoming: StudyMeshWorld): StudyMeshWorld {
    if (existing == null) return incoming
    val seeds = (existing.seeds + incoming.seeds.filter { seed -> existing.seeds.none { it.sentenceIndex == seed.sentenceIndex && it.id == seed.id } })
        .distinctBy { it.sentenceIndex to it.id }
    val incomingById = incoming.lexicon.associateBy { it.id }
    val lexicon = existing.lexicon.map { word ->
        val extra = incomingById[word.id] ?: return@map word
        word.copy(
            reading = word.reading ?: extra.reading,
            gloss = word.gloss.ifBlank { extra.gloss },
            transitive = word.transitive || extra.transitive,
            accepts = word.accepts.ifEmpty { extra.accepts },
            classes = word.classes.ifEmpty { extra.classes },
            moods = word.moods.ifEmpty { extra.moods },
            glossByVerb = extra.glossByVerb + word.glossByVerb,
        )
    } + incoming.lexicon.filter { word -> existing.lexicon.none { it.id == word.id } }
    val grammarByWord = existing.grammar.associateBy { it.wordId }
    val grammar = existing.grammar.map { card ->
        val extra = incoming.grammar.firstOrNull { it.wordId == card.wordId } ?: return@map card
        card.copy(
            note = card.note.ifBlank { extra.note },
            realizations = (card.realizations + extra.realizations).distinct(),
            glossCells = (card.glossCells + extra.glossCells).distinct(),
        )
    } + incoming.grammar.filter { it.wordId !in grammarByWord }
    return incoming.copy(
        schemaVersion = maxOf(existing.schemaVersion, incoming.schemaVersion),
        seeds = seeds,
        lexicon = lexicon,
        grammar = grammar,
        glossHints = mergeStudyMeshGlossHints(existing.glossHints, incoming.glossHints),
        paradigm = mergeStudyMeshParadigms(existing.paradigm, incoming.paradigm),
        expandedBatches = (existing.expandedBatches + incoming.expandedBatches).distinct().sorted(),
        grammarBatches = (existing.grammarBatches + incoming.grammarBatches).distinct().sorted(),
        inflecting = existing.inflecting && incoming.inflecting,
        paradigmReady = existing.paradigmReady || incoming.paradigmReady,
        expanded = existing.expanded || incoming.expanded,
        grammarReady = existing.grammarReady || incoming.grammarReady,
        validated = existing.validated || incoming.validated,
        naturalKeys = (existing.naturalKeys + incoming.naturalKeys).distinct(),
        unnaturalKeys = (existing.unnaturalKeys + incoming.unnaturalKeys).distinct(),
    )
}

private fun mergeStudyMeshGlossHints(
    existing: StudyMeshGlossHints,
    incoming: StudyMeshGlossHints,
): StudyMeshGlossHints {
    val primary = if (existing.moods.isNotEmpty()) existing else incoming
    val secondary = if (primary === existing) incoming else existing
    return primary.copy(
        moods = primary.moods + secondary.moods.filterKeys { it !in primary.moods },
        pattern = primary.pattern.ifBlank { secondary.pattern },
    )
}

private fun mergeStudyMeshParadigms(existing: StudyMeshParadigm, incoming: StudyMeshParadigm): StudyMeshParadigm =
    StudyMeshParadigm(
        realizations = (existing.realizations + incoming.realizations).distinct(),
        glossCells = (existing.glossCells + incoming.glossCells).distinct(),
        punctuation = existing.punctuation.ifBlank { incoming.punctuation },
        glossPatterns = (existing.glossPatterns + incoming.glossPatterns).distinct(),
    )