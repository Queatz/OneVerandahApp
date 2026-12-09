package apap.oneverandah.api

import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class StudyMeshTweakKind { ADD, REMOVE, REPLACE }

/** One legal one-slot move. [apply] is pure: it never consults the network. */
data class StudyMeshTweak(
    val label: String,
    val sublabel: String,
    val kind: StudyMeshTweakKind,
    val code: String,
    /** True for the option the sentence already uses; applying it is the identity. */
    val selected: Boolean = false,
    val apply: (StudyMeshSlots) -> StudyMeshSlots,
)

/** Stable group key ("time", "subject", "verb", "object", "mood", "negation", "soft"). */
data class StudyMeshTweakGroup(val key: String, val tweaks: List<StudyMeshTweak>)

enum class StudyMeshMoveType { SOLID, RIPPLE }

data class StudyMeshCoverage(
    val studyTextTouched: Int,
    val studyTextTotal: Int,
    val generatedTouched: Int,
    val generatedTotal: Int,
) {
    val totalTouched: Int get() = studyTextTouched + generatedTouched
    val total: Int get() = studyTextTotal + generatedTotal
}

data class StudyMeshNode(
    val wordId: String,
    val surface: String,
    val role: StudyMeshRole,
    val source: StudyMeshWordSource,
    /** Normalized canvas coordinates in 0..1. */
    val x: Float,
    val y: Float,
)

private const val GOLDEN_ANGLE_RADIANS = 2.39996322972865332
private const val MESH_BFS_VISIT_BUDGET = 20_000
private const val DEFAULT_GLOSS_PATTERN = "[{time} ][{subject} ]{verb}[ {object}][, {soft}]."

/** Marks that hug the word before them, across the scripts the study text can use. */
private const val GLOSS_CLOSING_PUNCTUATION = ".,;:!?…)]}”’»။၊॥।、。，；：！？"

/**
 * Comparison key for study surfaces. Invisible formatting characters — zero-width spaces,
 * joiners, bidi marks, BOM — are segmentation hints rather than content, so a decomposition
 * that drops them still says the same thing. Diacritics and punctuation are kept.
 */
fun studyMeshSurfaceKey(text: String): String =
    text.filterNot { it.isWhitespace() || it.category == CharCategory.FORMAT }

/**
 * Verifies an AI clause split of [sentence] into contiguous verbatim spans, language-agnostically.
 * Returns the trimmed spans in reading order, or null when the split cannot be trusted: 2..6
 * spans, each a non-empty verbatim substring carrying at least one letter, located in order
 * without overlap, with every gap (leading, between, trailing) free of letters and digits — only
 * whitespace, punctuation, symbols, emoji and formatting may sit between clauses. A null result
 * means the caller falls back to a display-only seed rather than trusting a rewritten sentence.
 */
fun studyMeshClauseSpans(sentence: String, spans: List<String>): List<String>? {
    val cleaned = spans.map { it.trim() }
    if (cleaned.size !in 2..6) return null
    if (cleaned.any { it.isEmpty() || it.none { c -> c.isLetter() } }) return null
    var cursor = 0
    var prevEnd = 0
    for (span in cleaned) {
        val start = sentence.indexOf(span, cursor)
        if (start < 0) return null
        if (!studyMeshGapNonLexical(sentence, prevEnd, start)) return null
        cursor = start + span.length
        prevEnd = cursor
    }
    if (!studyMeshGapNonLexical(sentence, prevEnd, sentence.length)) return null
    return cleaned
}

private fun studyMeshGapNonLexical(text: String, from: Int, to: Int): Boolean =
    (from until to).none { text[it].isLetterOrDigit() }

/** Whitespace-safe re-alignment of extracted pieces against the original study-text surface. */
fun studyMeshAlignChunks(chunks: List<StudyMeshChunk>, raw: String): List<StudyMeshChunk> {
    var cursor = 0
    return chunks.map { chunk ->
        val start = raw.indexOf(chunk.text, cursor)
        if (start < 0) return@map chunk
        cursor = start + chunk.text.length
        var probe = cursor
        while (probe < raw.length && raw[probe].category == CharCategory.FORMAT) probe++
        val next = raw.getOrNull(probe)
        chunk.copy(spaceAfter = next == ' ' || next == '\t' || next == '\u00A0')
    }
}

fun studyMeshStateKey(state: StudyMeshSlots): String = buildString {
    append("t=").append(state.time ?: "-")
    append("|s=").append(state.subject ?: "-")
    append("|v=").append(state.verb)
    append("|o=").append(state.objectSlot ?: "-")
    append("|f=").append(if (state.soft) 1 else 0)
    append("|n=").append(if (state.neg) 1 else 0)
    append("|m=").append(state.mood.wireName())
    append("|md=").append(state.modal ?: "-")
}

fun studyMeshWordsIn(state: StudyMeshSlots): Set<String> =
    listOfNotNull(state.time, state.subject, state.verb.takeIf { it.isNotBlank() }, state.objectSlot, state.modal).toSet()

/**
 * A verbless clause has no event to locate in time, so it has one noun slot, not two: a time
 * word alone is the predicate nominal (extraction may lexically call a weekday a time word),
 * and a time word beside a subject is a leftover of that same reading.
 */
private fun studyMeshPredicateSlots(state: StudyMeshSlots): StudyMeshSlots =
    if (state.verb.isBlank() && state.time != null) {
        state.copy(time = null, subject = state.subject ?: state.time)
    } else {
        state
    }

/** The seed carries the same repair, chunk role included, so its frame marks that noun live. */
private fun studyMeshPredicateSeed(seed: StudyMeshSeed): StudyMeshSeed {
    val slots = studyMeshPredicateSlots(seed.slots)
    if (slots == seed.slots) return seed
    val moved = seed.slots.time.takeIf { seed.slots.subject == null }
    return seed.copy(
        slots = slots,
        chunks = seed.chunks.map { chunk ->
            if (moved != null && chunk.role == StudyMeshRole.TIME && chunk.wordId == moved) {
                chunk.copy(role = StudyMeshRole.SUBJECT)
            } else {
                chunk
            }
        },
    )
}

/**
 * The deterministic mesh engine. Everything the learner touches — sentences, tweaks,
 * edges, paths — is computed here from AI-extracted study-text content. No AI call is
 * reachable from this class, and no learner state is stored in it.
 *
 * Two language-agnostic layers do all the work:
 *  - **frames** carry word order and the particles that belong to noun slots, derived
 *    from the study-text seeds;
 *  - **paradigm cells** realize a feature bundle as a whole form. The most specific
 *    matching cell wins outright, so a circumfix, an auxiliary chain, a fused ending
 *    and a suppletive word are all the same data and none needs a special case.
 *
 * Every playable state, including the seeds themselves, is composed from those cells, so a
 * defect can never hide behind a real sentence. An [StudyMeshSeed.embedded] seed is the one
 * exception: a clause the slot layer cannot decompose is shown verbatim as written and never
 * degraded, so a messy study sentence still reads correctly instead of failing the build.
 */
class StudyMeshEngine(val world: StudyMeshWorld) {

    private val wordsById: Map<String, StudyMeshWord> = world.lexicon.associateBy { it.id }
    private val verbs: List<StudyMeshWord> = world.lexicon.filter { it.role == StudyMeshRole.VERB }
    private val times: List<StudyMeshWord> = world.lexicon.filter { it.role == StudyMeshRole.TIME }
    private val subjects: List<StudyMeshWord> = world.lexicon.filter { it.role == StudyMeshRole.SUBJECT }
    private val objects: List<StudyMeshWord> = world.lexicon.filter { it.role == StudyMeshRole.OBJECT }
    private val modals: List<StudyMeshWord> = world.lexicon.filter { it.role == StudyMeshRole.MODAL }
    private val grammarByWord: Map<String, StudyMeshGrammarCard> = world.grammar.associateBy { it.wordId }
    private val canonicalSeeds: List<StudyMeshSeed> = world.seeds.map { studyMeshPredicateSeed(it) }
    private val seedsByKey: Map<String, StudyMeshSeed> = buildMap {
        canonicalSeeds.forEach { seed ->
            val key = studyMeshStateKey(seed.slots)
            if (!containsKey(key)) put(key, seed)
        }
    }

    private val usesSpaces: Boolean = canonicalSeeds.any { seed -> seed.chunks.any { it.spaceAfter } }

    private val declaredCells: List<StudyMeshRealization> =
        world.grammar.flatMap { card -> card.realizations.map { it.copy(wordId = card.wordId) } } +
            world.paradigm.realizations

    private val attestedCells: List<StudyMeshRealization> = studyMeshAttestedCells(world)

    private val stemMutating: Boolean = studyMeshStemMutating(world)

    /** Attested cells come first so an observed form wins a specificity tie. */
    private val surfaceCells: List<StudyMeshRealization> = buildList {
        addAll(attestedCells)
        addAll(declaredCells)
        addAll(studyMeshDerivedCells(attestedCells + declaredCells))
    }.filter { studyMeshTemplateValid(it.template) }
        .filterNot { stemMutating && it.wordId == null && it.fusesStem }
        .distinct()

    private val verbCells: List<StudyMeshRealization> =
        surfaceCells.filter { studyMeshHoleOf(it.template) != STUDY_MESH_CLAUSE_HOLE }
    private val clauseCells: List<StudyMeshRealization> =
        surfaceCells.filter { studyMeshHoleOf(it.template) == STUDY_MESH_CLAUSE_HOLE }

    private val wordCells: Map<String, List<StudyMeshRealization>> =
        surfaceCells.filter { it.wordId != null }.groupBy { it.wordId!! }

    private val glossCells: List<StudyMeshRealization> =
        world.grammar.flatMap { card -> card.glossCells.map { it.copy(wordId = card.wordId) } } +
            world.paradigm.glossCells.filter { studyMeshHoleOf(it.template) != null }

    private val markerTexts: Set<String> = studyMeshMarkerTexts(declaredCells)

    /** Literal tokens per clause cell, so compose can drop the seed's own copy without re-parsing. */
    private val clauseMarkerTexts: Map<String, Set<String>> =
        clauseCells.associate { it.template to studyMeshMarkerTexts(listOf(it)) }

    /** Combinations the study text itself attests, so repairs never rewrite a real sentence. */
    private val attestedObjects: Set<Pair<String, String>> =
        canonicalSeeds.mapNotNull { seed -> seed.slots.objectSlot?.let { seed.slots.verb to it } }.toSet()
    private val attestedTimeMoods: Set<Pair<String, StudyMeshMood>> =
        canonicalSeeds.mapNotNull { seed -> seed.slots.time?.let { it to seed.slots.mood } }.toSet()
    private val attestedSoft: Boolean = canonicalSeeds.any { it.slots.soft }

    /** Surface forms observed in the study text, keyed by word + feature bundle (+ agreeing subject). */
    private val observedForms: Map<String, StudyMeshChunk> = buildMap {
        canonicalSeeds.forEach { seed ->
            seed.chunks.forEach { chunk ->
                val wordId = chunk.wordId ?: return@forEach
                if (!chunk.role.isSlotRole()) return@forEach
                val agreeing = formKey(wordId, seed.slots, seed.slots.subject)
                val wildcard = formKey(wordId, seed.slots, null)
                if (!containsKey(agreeing)) put(agreeing, chunk)
                if (!containsKey(wildcard)) put(wildcard, chunk)
            }
        }
    }

    private val frames: List<MeshFrame> = buildFrames()

    /** Majority role order across seeds; used only to place slots a frame has never seen. */
    val roleOrder: List<StudyMeshRole> = deriveRoleOrder()

    private val renderCache = HashMap<String, List<StudyMeshChunk>>()

    val seeds: List<StudyMeshSeed> get() = canonicalSeeds

    val firstSeed: StudyMeshSeed? get() = canonicalSeeds.firstOrNull()

    fun word(wordId: String): StudyMeshWord? = wordsById[wordId]

    fun grammarCard(wordId: String): StudyMeshGrammarCard? = grammarByWord[wordId]

    fun seedFor(state: StudyMeshSlots): StudyMeshSeed? = seedsByKey[studyMeshStateKey(state)]

    fun stateKey(state: StudyMeshSlots): String = studyMeshStateKey(state)

    // ---------------------------------------------------------------- surface layer

    fun render(state: StudyMeshSlots): List<StudyMeshChunk> {
        val normalized = normalize(state)
        val key = studyMeshStateKey(normalized)
        renderCache[key]?.let { return it }
        seedsByKey[key]?.takeIf { it.embedded }?.let { seed ->
            renderCache[key] = seed.chunks
            return seed.chunks
        }
        val chunks = compose(normalized)
        renderCache[key] = chunks
        return chunks
    }

    fun surface(state: StudyMeshSlots): String = render(state).joinToString("") { chunk ->
        if (chunk.spaceAfter) "${chunk.text} " else chunk.text
    }.trim()

    /** Pronunciation is read word by word, so pieces stay separated even in unspaced scripts. */
    fun reading(state: StudyMeshSlots): String? {
        val parts = render(state).mapNotNull { it.reading?.takeIf(String::isNotBlank) }
        return parts.takeIf { it.isNotEmpty() }?.joinToString(" ")
    }

    /** Learner-language gloss, filled from a build-time skeleton so it reads as a sentence. */
    fun gloss(state: StudyMeshSlots): String {
        val normalized = normalize(state)
        seedsByKey[studyMeshStateKey(normalized)]?.gloss?.takeIf { it.isNotBlank() }?.let { return it }
        val cell = selectGlossCell(normalized)
        val values = mapOf(
            "time" to normalized.time?.let { wordsById[it]?.gloss }.orEmpty(),
            "subject" to normalized.subject?.let { wordsById[it]?.gloss }.orEmpty(),
            "object" to objectGloss(normalized, cell),
            "verb" to verbGloss(normalized, cell),
            "soft" to if (normalized.soft && cell?.soft == null) softGlossLabel() else "",
        )
        return tidyGloss(fillPattern(glossPattern(normalized), values))
    }

    /**
     * False when the gloss cannot say everything the specimen shows: a rendered word no slot
     * represents, a slot the skeleton omits, or a mood nothing in the gloss carries — the
     * dictionary phrase alone would read as present. The learner is told the gloss is partial
     * rather than being shown a shorter sentence.
     */
    fun glossComplete(state: StudyMeshSlots): Boolean {
        val normalized = normalize(state)
        seedsByKey[studyMeshStateKey(normalized)]?.gloss?.takeIf { it.isNotBlank() }?.let { return true }
        val represented = setOfNotNull(
            normalized.time, normalized.subject, normalized.verb, normalized.objectSlot, normalized.modal,
        )
        if (render(normalized).any { it.wordId != null && it.wordId !in represented }) return false
        val pattern = glossPattern(normalized)
        if (normalized.time != null && "{time}" !in pattern) return false
        if (normalized.subject != null && "{subject}" !in pattern) return false
        if (normalized.objectSlot != null && "{object}" !in pattern) return false
        if (normalized.verb.isBlank()) {
            return normalized.mood == StudyMeshMood.PRESENT && !normalized.neg && !normalized.soft
        }
        val cell = selectGlossCell(normalized)
            ?: return normalized.mood == StudyMeshMood.PRESENT || verbPhraseCell(normalized)?.mood != null
        return verbGloss(normalized, cell).isNotBlank()
    }

    /** Study-language realization of a mood, used as the top line of a mood chip. */
    fun moodLabel(state: StudyMeshSlots, mood: StudyMeshMood): String {
        val target = normalize(normalize(state).copy(mood = mood))
        return complexText(target).ifBlank { markerSketch(target) }.ifBlank { mood.wireName() }
    }

    /** Study-language result of toggling negation, used as the top line of the negation chip. */
    fun negationLabel(state: StudyMeshSlots): String {
        val current = normalize(state)
        val target = normalize(current.copy(neg = !current.neg))
        return toggleLabel(current, target)
    }

    /** Study-language result of toggling the softener, used as the top line of the softener chip. */
    fun softLabel(state: StudyMeshSlots): String {
        val current = normalize(state)
        val target = normalize(current.copy(soft = !current.soft))
        return toggleLabel(current, target)
    }

    private fun toggleLabel(from: StudyMeshSlots, to: StudyMeshSlots): String {
        val before = complexText(from)
        val after = complexText(to)
        if (before != after) return after
        val clause = selectClauseCell(to)
        if (clause != null && clause != selectClauseCell(from)) {
            return clause.template.replace(STUDY_MESH_CLAUSE_HOLE, "…").trim()
        }
        return markerSketch(to)
    }

    /** The winning cell with its stem shown as an ellipsis: "မ…နေဘူး", "did not …". */
    private fun markerSketch(state: StudyMeshSlots): String {
        val cell = selectVerbCell(state) ?: selectClauseCell(state) ?: return ""
        return cell.template.replace(STUDY_MESH_VERB_HOLE, "…").replace(STUDY_MESH_CLAUSE_HOLE, "…").trim()
    }

    private fun complexText(state: StudyMeshSlots): String =
        verbChunks(state, tailSpace = false).joinToString("") { chunk ->
            if (chunk.spaceAfter) "${chunk.text} " else chunk.text
        }.trim()

    // ---------------------------------------------------------------- repairs

    /** Never rejects: repairs an impossible combination into a legal sentence. Idempotent. */
    fun normalize(raw: StudyMeshSlots): StudyMeshSlots {
        val state = studyMeshPredicateSlots(raw)
        var verb = state.verb
        if (verb.isNotBlank()) {
            val verbWord = wordsById[verb]
            if (verbWord == null || verbWord.role != StudyMeshRole.VERB) verb = verbs.firstOrNull()?.id.orEmpty()
        }
        var time = state.time
        if (time != null && wordsById[time]?.role != StudyMeshRole.TIME) time = null
        if (time != null && time to state.mood !in attestedTimeMoods) {
            val allowed = wordsById[time]?.moods.orEmpty()
            if (allowed.isNotEmpty() && state.mood !in allowed) time = null
        }
        var subject = state.subject
        if (subject != null) {
            val role = wordsById[subject]?.role
            // A verbless predicate nominal may carry a time word's lexical role.
            if (role != StudyMeshRole.SUBJECT && !(verb.isBlank() && role == StudyMeshRole.TIME)) subject = null
        }
        var objectSlot = state.objectSlot
        if (objectSlot != null && wordsById[objectSlot]?.role != StudyMeshRole.OBJECT) objectSlot = null
        if (objectSlot != null && verb.isNotBlank() && verb to objectSlot !in attestedObjects) {
            val owner = wordsById[verb]
            val target = wordsById[objectSlot]
            if (owner?.transitive != true) {
                objectSlot = null
            } else if (
                target != null &&
                owner.accepts.isNotEmpty() && target.classes.isNotEmpty() &&
                owner.accepts.none { it in target.classes }
            ) {
                objectSlot = null
            }
        }
        var soft = state.soft
        if (soft && !softSupported(state.copy(verb = verb))) soft = false
        var modal = state.modal
        if (modal != null && (verb.isBlank() || wordsById[modal]?.role != StudyMeshRole.MODAL)) modal = null
        if (modal != null && !modalRealizable(state.copy(verb = verb, soft = soft), modal)) modal = null
        return StudyMeshSlots(
            time = time,
            subject = subject,
            verb = verb,
            objectSlot = objectSlot,
            soft = soft,
            neg = state.neg,
            mood = state.mood,
            modal = modal,
        )
    }

    // ---------------------------------------------------------------- moves

    /**
     * Every legal one-slot move from [state], grouped for the tweak deck. The option in
     * use is included and marked [StudyMeshTweak.selected]; everything else is guaranteed
     * to change the rendered sentence.
     */
    fun getTweaks(state: StudyMeshSlots): List<StudyMeshTweakGroup> {
        val normalized = normalize(state)
        val baseKey = studyMeshStateKey(normalized)
        if (seedsByKey[baseKey]?.embedded == true) return emptyList()
        val baseSurface = surface(normalized)
        val rejected = world.unnaturalKeys.toSet()
        fun keep(tweaks: List<StudyMeshTweak>): List<StudyMeshTweak> = tweaks.filter { tweak ->
            if (tweak.selected) return@filter true
            val moved = tweak.apply(normalized)
            val movedKey = studyMeshStateKey(moved)
            movedKey != baseKey &&
                movedKey !in rejected &&
                surface(moved) != baseSurface &&
                realizable(moved) &&
                oneMove(normalized, moved) != null
        }

        val groups = ArrayList<StudyMeshTweakGroup>()
        // A verbless clause has no verb complex to inflect, so only its noun slots stay live.
        val verbal = normalized.verb.isNotBlank()
        if (verbal) {
            groups += StudyMeshTweakGroup("time", keep(slotTweaks("time", times, normalized.time)))
        }
        // A verbless clause has one noun slot, so every nominal word competes for it.
        val subjectChoices = if (verbal) subjects else subjects + times
        groups += StudyMeshTweakGroup("subject", keep(slotTweaks("subject", subjectChoices, normalized.subject)))
        val verbChoices = if (verbal) verbs.filter { it.id == normalized.verb || takesObject(it, normalized.objectSlot) } else emptyList()
        groups += StudyMeshTweakGroup("verb", keep(slotTweaks("verb", verbChoices, normalized.verb)))
        groups += StudyMeshTweakGroup(
            "object",
            keep(slotTweaks("object", objects.filter { takesObject(wordsById[normalized.verb], it.id) }, normalized.objectSlot)),
        )
        if (verbal) {
            groups += StudyMeshTweakGroup(
                "modal",
                keep(
                    slotTweaks(
                        "modal",
                        modals.filter { it.id == normalized.modal || modalRealizable(normalized, it.id) },
                        normalized.modal,
                    ),
                ),
            )
            groups += StudyMeshTweakGroup(
                "mood",
                keep(
                    StudyMeshMood.entries.filter { it == normalized.mood || moodRealizable(normalized, it) }.map { mood ->
                        StudyMeshTweak(
                            label = moodLabel(normalized, mood),
                            sublabel = moodGlossLabel(mood),
                            kind = StudyMeshTweakKind.REPLACE,
                            code = "mood:replace:${mood.wireName()}",
                            selected = mood == normalized.mood,
                        ) { current -> normalize(current.copy(mood = mood)) }
                    },
                ),
            )
            groups += StudyMeshTweakGroup(
                "negation",
                keep(
                    listOf(
                        StudyMeshTweak(
                            label = negationLabel(normalized),
                            sublabel = "",
                            kind = if (normalized.neg) StudyMeshTweakKind.REMOVE else StudyMeshTweakKind.ADD,
                            code = if (normalized.neg) "negation:remove" else "negation:add",
                            selected = normalized.neg,
                        ) { current -> normalize(current.copy(neg = !current.neg)) },
                    ),
                ),
            )
        }
        if (verbal && softSupported(normalized)) {
            groups += StudyMeshTweakGroup(
                "soft",
                keep(
                    listOf(
                        StudyMeshTweak(
                            label = softLabel(normalized),
                            sublabel = "",
                            kind = if (normalized.soft) StudyMeshTweakKind.REMOVE else StudyMeshTweakKind.ADD,
                            code = if (normalized.soft) "soft:remove" else "soft:add",
                            selected = normalized.soft,
                        ) { current -> normalize(current.copy(soft = !current.soft)) },
                    ),
                ),
            )
        }
        return groups.filter { it.tweaks.isNotEmpty() }
    }

    fun tweakByCode(state: StudyMeshSlots, code: String): StudyMeshTweak? =
        getTweaks(state).flatMap { it.tweaks }.firstOrNull { it.code == code }

    /** SOLID when only the moved slot's surface changed, RIPPLE when agreement spread further. */
    fun oneMove(a: StudyMeshSlots, b: StudyMeshSlots): StudyMeshMoveType? {
        val from = normalize(a)
        val to = normalize(b)
        val changed = ArrayList<String>()
        if (from.time != to.time) changed += "time"
        if (from.subject != to.subject) changed += "subject"
        if (from.verb != to.verb) changed += "verb"
        if (from.objectSlot != to.objectSlot) changed += "object"
        if (from.modal != to.modal) changed += "modal"
        if (from.mood != to.mood) changed += "mood"
        if (from.neg != to.neg) changed += "neg"
        if (from.soft != to.soft) changed += "soft"
        if (changed.size != 1) return null
        val primary = when (changed.first()) {
            "time" -> StudyMeshRole.TIME
            "subject" -> StudyMeshRole.SUBJECT
            "object" -> StudyMeshRole.OBJECT
            else -> StudyMeshRole.VERB
        }
        val markers = primary != StudyMeshRole.VERB
        fun shape(state: StudyMeshSlots) = render(state)
            .filter { (it.role.isSlotRole() && it.role != primary) || (markers && it.verbMarker) }
            .map { it.text }
        return if (shape(from) == shape(to)) StudyMeshMoveType.SOLID else StudyMeshMoveType.RIPPLE
    }

    /**
     * Shortest drill path between two states, inclusive of both ends.
     *
     * Slot moves are independent, so a walk that fixes one differing slot per step has
     * length equal to the slot distance — a lower bound, hence already shortest. A real
     * breadth-first search runs only when repairs make that walk illegal.
     */
    fun bfs(a: StudyMeshSlots, b: StudyMeshSlots): List<StudyMeshSlots> {
        val from = normalize(a)
        val to = normalize(b)
        if (studyMeshStateKey(from) == studyMeshStateKey(to)) return listOf(from)
        val direct = directWalk(from, to)
        if (direct != null) return direct
        val parents = HashMap<String, String>()
        val states = HashMap<String, StudyMeshSlots>()
        val fromKey = studyMeshStateKey(from)
        val toKey = studyMeshStateKey(to)
        parents[fromKey] = fromKey
        states[fromKey] = from
        var frontier = listOf(from)
        var visited = 1
        while (frontier.isNotEmpty() && visited < MESH_BFS_VISIT_BUDGET) {
            val next = ArrayList<StudyMeshSlots>()
            frontier.forEach { current ->
                getTweaks(current).forEach { group ->
                    group.tweaks.forEach { tweak ->
                        if (tweak.selected) return@forEach
                        val moved = tweak.apply(current)
                        val key = studyMeshStateKey(moved)
                        if (parents.containsKey(key)) return@forEach
                        parents[key] = studyMeshStateKey(current)
                        states[key] = moved
                        visited++
                        if (key == toKey) return unwind(parents, states, fromKey, toKey)
                        next += moved
                    }
                }
            }
            frontier = next
        }
        return listOf(from, to)
    }

    private fun unwind(
        parents: Map<String, String>,
        states: Map<String, StudyMeshSlots>,
        fromKey: String,
        toKey: String,
    ): List<StudyMeshSlots> {
        val path = ArrayList<StudyMeshSlots>()
        var cursor = toKey
        while (true) {
            states[cursor]?.let { path += it }
            if (cursor == fromKey) break
            cursor = parents[cursor] ?: break
        }
        return path.reversed()
    }

    /** One-slot-per-step walk, or null when a repair would break the one-move guarantee. */
    private fun directWalk(from: StudyMeshSlots, to: StudyMeshSlots): List<StudyMeshSlots>? {
        val path = ArrayList<StudyMeshSlots>()
        var current = from
        path += current
        fun step(next: StudyMeshSlots) {
            val repaired = normalize(next)
            if (studyMeshStateKey(repaired) != studyMeshStateKey(current)) {
                current = repaired
                path += current
            }
        }
        if (to.objectSlot == null || !takesObject(wordsById[to.verb], to.objectSlot)) {
            step(current.copy(objectSlot = null))
        }
        if (to.time == null) step(current.copy(time = null))
        if (to.subject == null) step(current.copy(subject = null))
        step(current.copy(verb = to.verb))
        // After the verb: whether a modal can be carried depends on which verb is in place.
        step(current.copy(modal = to.modal))
        step(current.copy(mood = to.mood))
        step(current.copy(neg = to.neg))
        step(current.copy(soft = to.soft))
        if (to.subject != null) step(current.copy(subject = to.subject))
        if (to.time != null) step(current.copy(time = to.time))
        if (to.objectSlot != null) step(current.copy(objectSlot = to.objectSlot))
        if (studyMeshStateKey(current) != studyMeshStateKey(to)) return null
        for (index in 1 until path.size) {
            if (oneMove(path[index - 1], path[index]) == null) return null
        }
        return path
    }

    // ---------------------------------------------------------------- coverage & constellation

    fun coverage(touchedWordIds: Set<String>): StudyMeshCoverage {
        val studyText = world.lexicon.filter { it.source == StudyMeshWordSource.STUDY_TEXT }
        val generated = world.lexicon.filter { it.source == StudyMeshWordSource.GENERATED }
        return StudyMeshCoverage(
            studyTextTouched = studyText.count { it.id in touchedWordIds },
            studyTextTotal = studyText.size,
            generatedTouched = generated.count { it.id in touchedWordIds },
            generatedTotal = generated.size,
        )
    }

    /** Golden-angle spiral; study-text words take the bright inner slots and survive the node cap. */
    fun constellationNodes(limit: Int = 64): List<StudyMeshNode> {
        val ordered = world.lexicon.filter { it.source == StudyMeshWordSource.STUDY_TEXT } +
            world.lexicon.filter { it.source == StudyMeshWordSource.GENERATED }
        val kept = ordered.take(limit.coerceAtLeast(1))
        val count = kept.size.coerceAtLeast(1)
        return kept.mapIndexed { index, word ->
            val radius = 0.44f * sqrt((index + 0.5f) / count)
            val angle = index * GOLDEN_ANGLE_RADIANS
            StudyMeshNode(
                wordId = word.id,
                surface = word.surface,
                role = word.role,
                source = word.source,
                x = 0.5f + radius * cos(angle).toFloat(),
                y = 0.5f + radius * sin(angle).toFloat(),
            )
        }
    }

    /**
     * Words that share a study-text seed, deduplicated and index-based for cheap canvas drawing.
     * An embedded seed still attests its words travelling together; only its tweaks are withheld.
     */
    fun constellationEdges(nodes: List<StudyMeshNode>): List<Pair<Int, Int>> {
        val indexByWordId = nodes.withIndex().associate { (index, node) -> node.wordId to index }
        val edges = LinkedHashSet<Pair<Int, Int>>()
        canonicalSeeds.forEach { seed ->
            val present = studyMeshWordsIn(seed.slots).mapNotNull { indexByWordId[it] }
            present.forEachIndexed { order, from ->
                present.drop(order + 1).forEach { to ->
                    edges += if (from < to) from to to else to to from
                }
            }
        }
        return edges.toList()
    }

    // ---------------------------------------------------------------- composition

    private fun compose(state: StudyMeshSlots): List<StudyMeshChunk> {
        val frame = selectFrame(state)
        val parts = frame.parts.toMutableList()
        slotRoles.forEach { role ->
            if (slotValue(state, role) == null) return@forEach
            if (parts.none { it.role == role }) {
                parts.add(insertionIndex(parts, role), MeshPart(role = role, spaceAfter = usesSpaces))
            }
        }
        val chunks = ArrayList<StudyMeshChunk>()
        val verbTokens = verbChunks(state, tailSpace = false).map { it.text }.toSet()
        val clauseCell = selectClauseCell(state)
        val clauseTokens = clauseCell?.let { clauseMarkerTexts[it.template] } ?: emptySet()
        parts.forEach { part ->
            if (part.role != null) {
                if (!part.live) {
                    val fixed = part.wordId ?: return@forEach
                    val form = resolveWord(fixed, state)
                    chunks += StudyMeshChunk(form.text, form.reading, part.role, fixed, part.spaceAfter)
                    return@forEach
                }
                val wordId = slotValue(state, part.role) ?: return@forEach
                if (part.role == StudyMeshRole.VERB) {
                    chunks += verbChunks(state, part.spaceAfter)
                } else {
                    val form = resolveWord(wordId, state)
                    chunks += StudyMeshChunk(form.text, form.reading, part.role, wordId, part.spaceAfter)
                }
            } else {
                if (part.attachTo != null && slotValue(state, part.attachTo) == null) return@forEach
                if (part.attachTo == StudyMeshRole.VERB && part.text.trim() in verbTokens) return@forEach
                if (clauseTokens.isNotEmpty() && part.text.trim() in clauseTokens) return@forEach
                chunks += StudyMeshChunk(part.text, part.reading, StudyMeshRole.PARTICLE, null, part.spaceAfter)
            }
        }
        if (chunks.isEmpty()) {
            chunks += verbChunks(state, tailSpace = false)
        }
        val body = if (clauseCell != null) wrapMarkers(chunks, clauseCell, STUDY_MESH_CLAUSE_HOLE) else chunks
        val out = ArrayList(body)
        if (frame.tail.isNotEmpty()) {
            frame.tail.forEach {
                out += StudyMeshChunk(it.text, it.reading, StudyMeshRole.PUNCT, null, it.spaceAfter)
            }
        } else if (world.paradigm.punctuation.isNotBlank()) {
            out += StudyMeshChunk(world.paradigm.punctuation, null, StudyMeshRole.PUNCT)
        }
        return out.mapIndexed { index, chunk ->
            val next = out.getOrNull(index + 1)
            val keepSpace = next != null &&
                (next.role != StudyMeshRole.PUNCT || (frame.tailSpaced && index == body.lastIndex))
            val spaceAfter = chunk.spaceAfter && keepSpace
            if (spaceAfter == chunk.spaceAfter) chunk else chunk.copy(spaceAfter = spaceAfter)
        }
    }

    /**
     * The verb complex: one winning cell filled with the citation form. Literal runs become
     * particles, so a circumfix shows up as two markers around the verb rather than one.
     */
    private fun verbChunks(state: StudyMeshSlots, tailSpace: Boolean): List<StudyMeshChunk> {
        if (state.verb.isBlank()) return emptyList()
        val stem = wordsById[state.verb]
        val stemText = stem?.surface ?: state.verb
        val cell = selectVerbCell(state)?.withoutStemLeak(stemText, stem?.reading)
            ?: return listOf(StudyMeshChunk(stemText, stem?.reading, StudyMeshRole.VERB, state.verb, tailSpace))
        if (studyMeshHoleOf(cell.template) == null) {
            return listOf(StudyMeshChunk(cell.template, cell.reading, StudyMeshRole.VERB, state.verb, tailSpace))
        }
        // A polarity-only cell wraps the form the mood already resolved, not the citation form.
        if (cell.modifiesOnly) {
            val inner = verbChunks(state.copy(neg = false, soft = false), tailSpace)
            return wrapMarkers(inner, cell, STUDY_MESH_VERB_HOLE, tailSpace, verbMarker = true)
        }
        val pre = cell.template.substringBefore(STUDY_MESH_VERB_HOLE)
        val post = cell.template.substringAfter(STUDY_MESH_VERB_HOLE)
        val reading = cell.reading?.takeIf { STUDY_MESH_VERB_HOLE in it }
        val preReading = reading?.substringBefore(STUDY_MESH_VERB_HOLE)
        val postReading = reading?.substringAfter(STUDY_MESH_VERB_HOLE)
        val preTokens = literalTokens(pre)
        val postTokens = literalTokens(post)
        val modalWord = state.modal?.let { wordsById[it] }
        var modalNamed = false
        // The cell emits the modal as a literal. A script that fuses it with the next marker keeps
        // the whole token, the way a fused verb form keeps its ending: splitting would cut the reading.
        fun marker(text: String, reading: String?, spaceAfter: Boolean): StudyMeshChunk =
            if (modalWord != null && !modalNamed && modalWord.surface in text) {
                modalNamed = true
                StudyMeshChunk(
                    text,
                    reading ?: modalWord.reading?.takeIf { it.isNotBlank() },
                    StudyMeshRole.MODAL,
                    modalWord.id,
                    spaceAfter,
                    verbMarker = true,
                )
            } else {
                markerChunk(text, reading, spaceAfter)
            }
        val chunks = ArrayList<StudyMeshChunk>()
        preTokens.forEachIndexed { index, token ->
            val space = if (index < preTokens.lastIndex) true else pre.endsWithSpace()
            chunks += marker(token, preReading.takeIf { preTokens.size == 1 }, space)
        }
        val stemSpace = if (postTokens.isNotEmpty()) post.startsWithSpace() else tailSpace
        chunks += StudyMeshChunk(
            text = stemText,
            reading = stem?.reading ?: cell.reading?.takeIf { STUDY_MESH_VERB_HOLE !in it },
            role = StudyMeshRole.VERB,
            wordId = state.verb,
            spaceAfter = stemSpace,
        )
        postTokens.forEachIndexed { index, token ->
            val space = if (index < postTokens.lastIndex) true else tailSpace
            chunks += marker(token, postReading.takeIf { postTokens.size == 1 }, space)
        }
        return chunks
    }

    private fun markerChunk(text: String, reading: String?, spaceAfter: Boolean) =
        StudyMeshChunk(text, reading, StudyMeshRole.PARTICLE, null, spaceAfter, verbMarker = true)

    /** Markers wrap a finished run: the whole clause, or a verb form a polarity cell modifies. */
    private fun wrapMarkers(
        inner: List<StudyMeshChunk>,
        cell: StudyMeshRealization,
        hole: String,
        tailSpace: Boolean = false,
        verbMarker: Boolean = false,
    ): List<StudyMeshChunk> {
        val pre = cell.template.substringBefore(hole)
        val post = cell.template.substringAfter(hole)
        val reading = cell.reading?.takeIf { studyMeshHoleOf(it) == hole }
        val preReading = reading?.substringBefore(hole)
        val postReading = reading?.substringAfter(hole)
        val preTokens = literalTokens(pre)
        val postTokens = literalTokens(post)
        val out = ArrayList<StudyMeshChunk>()
        preTokens.forEachIndexed { index, token ->
            val space = if (index < preTokens.lastIndex) true else pre.endsWithSpace()
            out += StudyMeshChunk(
                token, preReading.takeIf { preTokens.size == 1 }, StudyMeshRole.PARTICLE, null, space, verbMarker,
            )
        }
        val body = inner.toMutableList()
        if (postTokens.isNotEmpty() && body.isNotEmpty()) {
            val last = body.lastIndex
            body[last] = body[last].copy(spaceAfter = post.startsWithSpace())
        }
        out += body
        postTokens.forEachIndexed { index, token ->
            val space = if (index < postTokens.lastIndex) true else tailSpace
            out += StudyMeshChunk(
                token, postReading.takeIf { postTokens.size == 1 }, StudyMeshRole.PARTICLE, null, space, verbMarker,
            )
        }
        return out
    }

    /**
     * Paninian blocking: the most specific matching cell wins outright. Softness is
     * ignored here when a clause-level cell already carries it, so it is never marked twice.
     */
    private fun selectVerbCell(state: StudyMeshSlots): StudyMeshRealization? {
        if (state.verb.isBlank()) return null
        val clauseSoft = state.soft && clauseCells.any { it.soft == true && it.matches(state) }
        return verbCells.filter { it.matches(state, ignoreSoft = clauseSoft) }
            .maxByOrNull { it.specificity - (if (clauseSoft && it.soft != null) 1 else 0) }
    }

    private fun selectClauseCell(state: StudyMeshSlots): StudyMeshRealization? {
        // Clause cells carry verbal morphology; a verbless clause keeps only what its frame attests.
        if (state.verb.isBlank()) return null
        return clauseCells.filter { it.matches(state) }.maxByOrNull { it.specificity }
    }

    /** A mood is only offerable when the language actually marks it on this verb. */
    private fun moodRealizable(state: StudyMeshSlots, mood: StudyMeshMood): Boolean {
        val target = normalize(state.copy(mood = mood))
        val cell = selectVerbCell(target) ?: return false
        // A cell that drops the modal would win on specificity alone; the mood must keep it.
        if (target.modal != null && cell.modal != target.modal) return false
        return cell.mood != null || mood == StudyMeshMood.PRESENT
    }

    /** A move is only offerable when a cell actually realizes it; a bare stem is not a sentence. */
    private fun realizable(state: StudyMeshSlots): Boolean = when {
        // Nor is a terminator on its own: a verbless clause still needs a noun to say anything.
        state.verb.isBlank() -> studyMeshWordsIn(state).isNotEmpty()
        verbCells.isEmpty() -> true
        else -> selectVerbCell(state) != null
    }

    /**
     * A modal is only offerable when a cell realizes this verb complex carrying it. Reads the
     * cells directly: going through [normalize] would ask this question again forever.
     */
    private fun modalRealizable(state: StudyMeshSlots, id: String): Boolean {
        val target = state.copy(modal = id)
        if (target.verb.isBlank()) return false
        return selectVerbCell(target)?.modal == id
    }

    private fun softSupported(state: StudyMeshSlots): Boolean {
        val target = state.copy(soft = true)
        if (surfaceCells.any { it.soft == true && it.matches(target) }) return true
        return attestedSoft
    }

    private fun takesObject(verb: StudyMeshWord?, objectId: String?): Boolean {
        if (objectId == null) return true
        // No verb exists to license an object, so only a pairing the study text itself attests is offered.
        if (verb == null) return "" to objectId in attestedObjects
        if (verb.id to objectId in attestedObjects) return true
        if (!verb.transitive) return false
        val target = wordsById[objectId] ?: return false
        if (verb.accepts.isEmpty() || target.classes.isEmpty()) return true
        return verb.accepts.any { it in target.classes }
    }

    // ---------------------------------------------------------------- gloss

    private fun moodGlossLabel(mood: StudyMeshMood): String =
        world.glossHints.moods[mood.wireName()]?.takeIf { it.isNotBlank() } ?: mood.wireName()

    private fun softGlossLabel(): String = world.glossHints.soft

    private fun objectGloss(state: StudyMeshSlots, cell: StudyMeshRealization?): String {
        val word = wordsById[state.objectSlot] ?: return ""
        val override = word.glossByVerb[state.verb]
        // A declared-but-empty override says the object adds nothing here: a tied or cognate
        // object the learner language already carries inside the verb ("bathe" for ရေချိုး).
        if (override != null && override.isBlank()) return ""
        return slotLocalGloss(override ?: word.gloss, state, cell)
    }

    /**
     * A slot says only its own share of the meaning. The skeleton already spells the verb, so a
     * gloss that opens by restating it ("bathe with warm water" for warm water) would say it
     * twice. The verb's share is removed, leaving the residue ("with warm water"); a gloss that
     * is nothing but the verb leaves the slot silent. Only a leading restatement is removed, so
     * an object that merely ends in the verb's word ("warm water" for a verb "water") is kept.
     */
    private fun slotLocalGloss(gloss: String, state: StudyMeshSlots, cell: StudyMeshRealization?): String {
        val verb = wordsById[state.verb] ?: return gloss
        val meanings = buildList {
            add(verbGloss(state, cell))
            add(verbPhrase(state, verb))
            add(verb.gloss)
            glossCells.filter { it.wordId == state.verb }.forEach {
                add(it.template.replace(STUDY_MESH_VERB_HOLE, verb.gloss).replace(STUDY_MESH_BASE_HOLE, verb.gloss))
            }
        }.filter { it.isNotBlank() }.distinct().sortedByDescending { it.length }
        val trimmed = gloss.trim()
        meanings.forEach { meaning ->
            if (!trimmed.startsWith(meaning)) return@forEach
            val end = meaning.length
            if (!glossWordEnds(trimmed, end)) return@forEach
            return trimmed.substring(end).trim()
        }
        return gloss
    }

    /** In a script that marks no word boundaries with spaces, a substring is already a word. */
    private fun glossWordEnds(text: String, end: Int): Boolean {
        val next = text.getOrNull(end) ?: return true
        if (next.isWhitespace() || next in GLOSS_CLOSING_PUNCTUATION) return true
        return text.none { it.isWhitespace() }
    }

    /**
     * Two levels, mirroring the surface strata: a per-verb cell supplies the mood's verb
     * phrase ("feeling sorry"), then a language-level cell wraps it ("is {v}"). Tense and
     * polarity therefore live in exactly one place and auxiliaries cannot double.
     */
    private fun verbGloss(state: StudyMeshSlots, cell: StudyMeshRealization?): String {
        val word = wordsById[state.verb] ?: return ""
        val phrase = verbPhrase(state, word)
        if (cell == null) return phrase
        return when (studyMeshHoleOf(cell.template)) {
            STUDY_MESH_VERB_HOLE -> cell.template.replace(STUDY_MESH_VERB_HOLE, phrase)
            STUDY_MESH_BASE_HOLE -> cell.template.replace(STUDY_MESH_BASE_HOLE, word.gloss)
            else -> cell.template
        }
    }

    /** The verb's own learner-language phrase for this mood, ignoring clause-level features. */
    private fun verbPhrase(state: StudyMeshSlots, word: StudyMeshWord): String {
        val cell = verbPhraseCell(state) ?: return word.gloss
        return when (studyMeshHoleOf(cell.template)) {
            STUDY_MESH_VERB_HOLE, STUDY_MESH_BASE_HOLE ->
                cell.template.replace(STUDY_MESH_VERB_HOLE, word.gloss).replace(STUDY_MESH_BASE_HOLE, word.gloss)
            else -> cell.template
        }
    }

    /** Polarity and softness belong to the clause cell, so only unmarked phrases qualify here. */
    private fun verbPhraseCell(state: StudyMeshSlots): StudyMeshRealization? =
        glossCells.filter {
            it.wordId == state.verb &&
                (it.neg == null || !it.neg) &&
                (it.soft == null || !it.soft) &&
                (it.mood == null || it.mood == state.mood) &&
                (it.agreesWith == null || it.agreesWith == state.subject)
        }.maxByOrNull { it.specificity }

    /**
     * When the verb's own mood phrase is unknown, a periphrastic `{base}` template is
     * preferred: it carries the tense itself instead of silently dropping it.
     */
    private fun selectGlossCell(state: StudyMeshSlots): StudyMeshRealization? {
        val candidates = glossCells.filter { it.wordId == null && it.matches(state) }
        if (candidates.isEmpty()) return null
        val resolved = state.mood == StudyMeshMood.PRESENT || verbPhraseCell(state)?.mood != null
        val wanted = if (resolved) STUDY_MESH_VERB_HOLE else STUDY_MESH_BASE_HOLE
        val preferred = candidates.filter { studyMeshHoleOf(it.template) == wanted }
        return preferred.ifEmpty { candidates }.maxByOrNull { it.specificity }
    }

    private fun glossPattern(state: StudyMeshSlots): String {
        var best: StudyMeshGlossPattern? = null
        var bestScore = -1
        world.paradigm.glossPatterns.forEach { pattern ->
            if (pattern.template.isBlank()) return@forEach
            if (pattern.mood != null && pattern.mood != state.mood) return@forEach
            if (pattern.neg != null && pattern.neg != state.neg) return@forEach
            if (pattern.soft != null && pattern.soft != state.soft) return@forEach
            var score = 0
            if (pattern.mood != null) score += 4
            if (pattern.neg != null) score += 2
            if (pattern.soft != null) score += 1
            if (score > bestScore) {
                bestScore = score
                best = pattern
            }
        }
        return best?.template ?: world.glossHints.pattern.ifBlank { DEFAULT_GLOSS_PATTERN }
    }

    private fun slotValue(state: StudyMeshSlots, role: StudyMeshRole): String? = when (role) {
        StudyMeshRole.TIME -> state.time
        StudyMeshRole.SUBJECT -> state.subject
        StudyMeshRole.VERB -> state.verb.takeIf { it.isNotBlank() }
        StudyMeshRole.OBJECT -> state.objectSlot
        // The modal belongs to the verb complex a cell realizes, so it is never a frame position.
        StudyMeshRole.MODAL, StudyMeshRole.PARTICLE, StudyMeshRole.PUNCT -> null
    }

    private fun formKey(wordId: String, state: StudyMeshSlots, subject: String?): String =
        "$wordId|${state.mood.wireName()}|${if (state.neg) 1 else 0}|${if (state.soft) 1 else 0}|${subject ?: "-"}"

    /** Noun slots: an observed form, else a whole-form cell for this word, else the lexicon surface. */
    private fun resolveWord(wordId: String, state: StudyMeshSlots): ResolvedForm {
        observedForms[formKey(wordId, state, state.subject)]?.let {
            return ResolvedForm(it.text, it.reading)
        }
        observedForms[formKey(wordId, state, null)]?.let {
            return ResolvedForm(it.text, it.reading)
        }
        wordCells[wordId].orEmpty()
            .filter { studyMeshHoleOf(it.template) == null && it.matches(state) }
            .maxByOrNull { it.specificity }
            ?.let { return ResolvedForm(it.template, it.reading) }
        val word = wordsById[wordId]
        return ResolvedForm(word?.surface ?: wordId, word?.reading)
    }

    private fun insertionIndex(parts: List<MeshPart>, role: StudyMeshRole): Int {
        val target = roleOrder.indexOf(role)
        val lastEarlier = parts.indexOfLast { part ->
            part.role != null && roleOrder.indexOf(part.role) < target
        }
        if (lastEarlier >= 0) {
            var index = lastEarlier + 1
            while (index < parts.size && parts[index].role == null && parts[index].attachTo == parts[lastEarlier].role) index++
            return index
        }
        val firstLater = parts.indexOfFirst { part -> part.role != null && roleOrder.indexOf(part.role) > target }
        return if (firstLater >= 0) firstLater else parts.size
    }

    private fun deriveRoleOrder(): List<StudyMeshRole> {
        val canonical = listOf(
            StudyMeshRole.TIME,
            StudyMeshRole.SUBJECT,
            StudyMeshRole.OBJECT,
            StudyMeshRole.VERB,
        )
        val votes = HashMap<Pair<StudyMeshRole, StudyMeshRole>, Int>()
        canonicalSeeds.forEach { seed ->
            val roles = seed.chunks.mapNotNull { it.role.takeIf { role -> role.isSlotRole() } }.distinct()
            roles.forEachIndexed { index, earlier ->
                roles.drop(index + 1).forEach { later ->
                    votes[earlier to later] = (votes[earlier to later] ?: 0) + 1
                }
            }
        }
        if (votes.isEmpty()) return canonical
        return canonical.sortedWith { left, right ->
            val forward = votes[left to right] ?: 0
            val backward = votes[right to left] ?: 0
            when {
                forward > backward -> -1
                backward > forward -> 1
                else -> canonical.indexOf(left) - canonical.indexOf(right)
            }
        }
    }

    /**
     * Seed frames keep word order and everything the paradigm does not realize. The verb run
     * is dropped and rebuilt from a cell, so a mood change can never be silently cancelled by
     * a borrowed sentence; material outside that run is kept, because deleting a degree word
     * or a sentence-final particle changes what the sentence says.
     *
     * A role can occur twice in one sentence while the slot layer addresses it once. Only the
     * occurrence the seed's slots name is live; the rest keep the word the seed put there.
     */
    private fun buildFrames(): List<MeshFrame> = canonicalSeeds.mapIndexed { index, seed ->
        val aligned = studyMeshAlignChunks(seed.chunks, seed.raw)
        val slotIndexes = aligned.withIndex().filter { it.value.role.isSlotRole() && it.value.wordId != null }
        val verbRunIndexes = seedVerbRunIndexes(seed, markerTexts)
        val verbRun = verbRunIndexes.toSet()
        val parts = ArrayList<MeshPart>()
        val tail = ArrayList<MeshPart>()
        val liveRoles = HashSet<StudyMeshRole>()
        var tailStart = -1
        aligned.forEachIndexed { chunkIndex, chunk ->
            if (chunk.role.isSlotRole() && chunk.wordId != null) {
                val named = chunk.wordId == slotValue(seed.slots, chunk.role)
                // A second occurrence inside the run is rebuilt by the cell, not kept as a frame word.
                if (!named && chunkIndex in verbRun) return@forEachIndexed
                val live = named && liveRoles.add(chunk.role)
                // The cell replaces the whole run, so it inherits the run's trailing space, not the stem's.
                val spaceAfter = if (chunkIndex in verbRun) aligned[verbRunIndexes.last()].spaceAfter else chunk.spaceAfter
                parts += MeshPart(
                    role = chunk.role,
                    spaceAfter = spaceAfter,
                    wordId = chunk.wordId,
                    live = live,
                )
                return@forEachIndexed
            }
            val before = slotIndexes.lastOrNull { it.index < chunkIndex }?.value?.role
            val after = slotIndexes.firstOrNull { it.index > chunkIndex }?.value?.role
            if (chunk.role == StudyMeshRole.PUNCT && after == null) {
                if (tailStart < 0) tailStart = chunkIndex
                tail += MeshPart(role = null, text = chunk.text, reading = chunk.reading, spaceAfter = chunk.spaceAfter)
                return@forEachIndexed
            }
            if (chunkIndex in verbRun) return@forEachIndexed
            parts += MeshPart(
                role = null,
                text = chunk.text,
                reading = chunk.reading,
                spaceAfter = chunk.spaceAfter,
                attachTo = before ?: after,
            )
        }
        MeshFrame(
            roles = slotIndexes.map { it.value.role }.toSet(),
            parts = parts,
            tail = tail,
            key = studyMeshStateKey(seed.slots),
            slots = seed.slots,
            tailSpaced = tailStart > 0 && aligned[tailStart - 1].spaceAfter,
        )
    }

    /**
     * A frame carries material the slot layer cannot address: a contrast phrase, a question
     * particle, a distant marker. Among frames of the same shape the state's own words and
     * bundle decide, or the first frame that happens to fit deletes that material.
     */
    private fun selectFrame(state: StudyMeshSlots): MeshFrame {
        if (frames.isEmpty()) {
            return MeshFrame(
                roles = emptySet(),
                parts = roleOrder.map { MeshPart(role = it, spaceAfter = usesSpaces) },
                tail = emptyList(),
                slots = StudyMeshSlots(verb = ""),
            )
        }
        frames.firstOrNull { it.key == studyMeshStateKey(state) }?.let { return it }
        val roles = slotRoles.filter { slotValue(state, it) != null }.toSet()
        return frames.maxWithOrNull(
            compareBy(
                { frame ->
                    when {
                        frame.roles == roles -> 4
                        frame.roles.containsAll(roles) -> 2
                        roles.containsAll(frame.roles) -> 1
                        else -> 0
                    }
                },
                { frame -> slotRoles.count { slotValue(state, it) != null && slotValue(state, it) == slotValue(frame.slots, it) } },
                { frame -> -bundleDistance(state, frame.slots) },
            ),
        ) ?: frames.first()
    }

    private fun bundleDistance(a: StudyMeshSlots, b: StudyMeshSlots): Int =
        (if (a.mood == b.mood) 0 else 1) + (if (a.neg == b.neg) 0 else 1) + (if (a.soft == b.soft) 0 else 1) +
            (if (a.modal == b.modal) 0 else 1)

    private fun slotTweaks(key: String, words: List<StudyMeshWord>, current: String?): List<StudyMeshTweak> {
        if (words.isEmpty()) return emptyList()
        val kind = if (current == null) StudyMeshTweakKind.ADD else StudyMeshTweakKind.REPLACE
        val tweaks = words.map { word ->
            StudyMeshTweak(
                label = word.surface,
                sublabel = word.gloss,
                kind = kind,
                code = "$key:${kind.name.lowercase()}:${word.id}",
                selected = word.id == current,
            ) { state -> normalize(withSlot(state, key, word.id)) }
        }.toMutableList()
        if (current != null && key != "verb") {
            tweaks += StudyMeshTweak(
                label = "∅",
                sublabel = "",
                kind = StudyMeshTweakKind.REMOVE,
                code = "$key:remove",
            ) { state -> normalize(withSlot(state, key, null)) }
        }
        return tweaks
    }

    private fun withSlot(state: StudyMeshSlots, key: String, wordId: String?): StudyMeshSlots = when (key) {
        "time" -> state.copy(time = wordId)
        "subject" -> state.copy(subject = wordId)
        "object" -> state.copy(objectSlot = wordId)
        "modal" -> state.copy(modal = wordId)
        else -> state.copy(verb = wordId ?: state.verb)
    }

    private companion object {
        val slotRoles = listOf(
            StudyMeshRole.TIME,
            StudyMeshRole.SUBJECT,
            StudyMeshRole.OBJECT,
            StudyMeshRole.VERB,
        )
    }
}

// ------------------------------------------------------------------ paradigm derivation

/** Literal marker text declared by cells, used to keep verb markers out of seed frames. */
fun studyMeshMarkerTexts(cells: List<StudyMeshRealization>): Set<String> = buildSet {
    cells.forEach { cell ->
        val hole = studyMeshHoleOf(cell.template)
        val literals = if (hole == null) listOf(cell.template) else listOf(
            cell.template.substringBefore(hole),
            cell.template.substringAfter(hole),
        )
        literals.forEach { literal -> literalTokens(literal).forEach { add(it) } }
    }
    remove("")
}

/**
 * The verb complex a seed actually shows: the verb chunk plus the markers fused to it.
 * Returns chunk indexes so callers can both read the text and drop the markers.
 */
private fun seedVerbRunIndexes(seed: StudyMeshSeed, markerTexts: Set<String>): List<Int> {
    val aligned = studyMeshAlignChunks(seed.chunks, seed.raw)
    val verbIndex = aligned.indexOfFirst { it.role == StudyMeshRole.VERB && it.wordId == seed.slots.verb }
    if (verbIndex < 0) return emptyList()
    fun marks(index: Int): Boolean {
        val chunk = aligned.getOrNull(index) ?: return false
        // A modal is part of the complex whether extraction called it a modal, a marker or a
        // second verb, so the cell rebuilds it instead of the frame freezing it in place.
        if (chunk.role == StudyMeshRole.MODAL) return true
        if (chunk.role == StudyMeshRole.VERB) return chunk.wordId != null && chunk.wordId == seed.slots.modal
        if (chunk.role != StudyMeshRole.PARTICLE) return false
        return chunk.verbMarker || chunk.text.trim() in markerTexts
    }
    var start = verbIndex
    var end = verbIndex
    while (marks(start - 1)) start--
    while (marks(end + 1)) end++
    return (start..end).toList()
}

/**
 * No verb keeps its citation form inside its own observed verb run, yet some verb has a whole
 * form on record: this language mutates stems, so a fused ending learned on one lexeme cannot
 * be carried to another. Whole forms and separate-word chains still apply, and a language with
 * no whole form on record is given the benefit of the doubt rather than starved.
 */
fun studyMeshStemMutating(world: StudyMeshWorld): Boolean {
    val markerTexts = studyMeshMarkerTexts(
        world.paradigm.realizations + world.grammar.flatMap { it.realizations },
    )
    val verbs = world.lexicon.filter { it.role == StudyMeshRole.VERB }.associateBy { it.id }
    val runs = world.seeds.mapNotNull { seed ->
        val citation = verbs[seed.slots.verb]?.surface?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
        val run = studyMeshVerbRun(seed, markerTexts).takeIf { it.isNotBlank() } ?: return@mapNotNull null
        run to citation
    }
    if (runs.any { (run, citation) -> run != citation && run.split(citation).size == 2 }) return false
    val declared = world.paradigm.realizations +
        world.grammar.flatMap { card -> card.realizations.map { it.copy(wordId = card.wordId) } }
    return runs.any { (run, citation) -> run.split(citation).size != 2 } ||
        declared.any { it.wordId != null && studyMeshHoleOf(it.template) == null }
}

/**
 * Whole forms the grammar call must supply per verb: bundles whose only language-level cell
 * glues {v} to letters, which a stem-mutating language cannot apply to a citation form. Empty
 * for a language that keeps its citation form, so those cards stay free of redundant forms.
 */
fun studyMeshGrammarGaps(world: StudyMeshWorld, verbs: List<StudyMeshWord>): Map<String, List<String>> {
    if (!studyMeshStemMutating(world)) return emptyMap()
    val bundles = world.paradigm.realizations
        .filter { it.wordId == null && it.fusesStem }
        .map { cell ->
            listOfNotNull(
                cell.mood?.wireName(),
                cell.neg?.let { if (it) "negative" else "affirmative" },
                cell.soft?.takeIf { it }?.let { "softened" },
                cell.agreesWith?.let { "agrees with $it" },
                cell.modal?.let { "modal $it" },
            ).joinToString(" ").ifBlank { "default" }
        }.distinct()
    if (bundles.isEmpty()) return emptyMap()
    return verbs.associate { it.id to bundles }
}

/** The verb complex a seed shows, as one string written the way the sentence writes it. */
fun studyMeshVerbRun(seed: StudyMeshSeed, markerTexts: Set<String>): String {
    val aligned = studyMeshAlignChunks(seed.chunks, seed.raw)
    return seedVerbRunIndexes(seed, markerTexts)
        .map { aligned[it] }
        .joinToString("") { if (it.spaceAfter) "${it.text} " else it.text }
        .trimEnd()
}

/**
 * Cells the study text itself proves, derived mechanically with no AI involvement. Where the
 * citation form survives inside the observed verb complex it is replaced with a hole; where the
 * language mutates it away ("хотеть" → "хочу") the whole complex is recorded for that lexeme.
 * Either way the sentence is its own evidence, so an extraction never depends on the model
 * remembering to restate a form the text already shows.
 */
fun studyMeshAttestedCells(world: StudyMeshWorld): List<StudyMeshRealization> {
    val markerTexts = studyMeshMarkerTexts(
        world.paradigm.realizations + world.grammar.flatMap { it.realizations },
    )
    val stems = world.lexicon.filter { it.role == StudyMeshRole.VERB }.associateBy { it.id }
    val cells = ArrayList<StudyMeshRealization>()
    world.seeds.forEach { seed ->
        val stem = stems[seed.slots.verb]?.surface?.takeIf { it.isNotBlank() } ?: return@forEach
        val indexes = seedVerbRunIndexes(seed, markerTexts)
        if (indexes.isEmpty()) return@forEach
        val aligned = studyMeshAlignChunks(seed.chunks, seed.raw)
        val run = indexes.map { aligned[it] }
        val text = studyMeshVerbRun(seed, markerTexts)
        // A citation form that fills the whole complex proves nothing and would outrank real cells.
        if (text == stem) return@forEach
        if (text.split(stem).size != 2) {
            cells += StudyMeshRealization(
                template = text,
                mood = seed.slots.mood,
                neg = seed.slots.neg,
                soft = seed.slots.soft,
                agreesWith = seed.slots.subject,
                wordId = seed.slots.verb,
                modal = seed.slots.modal,
            )
            return@forEach
        }
        val stemReading = stems[seed.slots.verb]?.reading?.takeIf { it.isNotBlank() }
        val reading = if (stemReading != null && run.all { !it.reading.isNullOrBlank() }) {
            run.joinToString("") { if (it.spaceAfter) "${it.reading} " else it.reading.orEmpty() }
                .trimEnd()
                .split(stemReading)
                .takeIf { it.size == 2 }
                ?.joinToString(STUDY_MESH_VERB_HOLE)
        } else {
            null
        }
        cells += StudyMeshRealization(
            template = text.replace(stem, STUDY_MESH_VERB_HOLE),
            reading = reading,
            mood = seed.slots.mood,
            neg = seed.slots.neg,
            soft = seed.slots.soft,
            agreesWith = seed.slots.subject,
            wordId = seed.slots.verb,
            modal = seed.slots.modal,
        )
    }
    return cells.distinct()
}

/**
 * Fills gaps by analogy, never by concatenation. A missing cell is derived only when a
 * donor pair attests the same one-feature contrast elsewhere and the base form carries no
 * competing prefix. Burmese `("", တယ်) → (မ, ဘူး)` transfers onto `("", နေတယ်)` to give
 * `မ{v}နေဘူး`; English `is {v}-ing` refuses, because "is" already occupies the prefix slot.
 * Suppletive whole forms never take part.
 */
fun studyMeshDerivedCells(cells: List<StudyMeshRealization>): List<StudyMeshRealization> {
    val usable = cells.filter {
        studyMeshHoleOf(it.template) == STUDY_MESH_VERB_HOLE && studyMeshTemplateValid(it.template) && it.mood != null
    }
    val groups = usable.groupBy { Triple(it.wordId, it.agreesWith, it.modal) }
    fun index(group: List<StudyMeshRealization>) = group.associateBy { Triple(it.mood, it.neg ?: false, it.soft ?: false) }
    val language = index(groups[Triple(null, null, null)].orEmpty())
    val derived = ArrayList<StudyMeshRealization>()
    groups.forEach { (_, group) ->
        val own = index(group)
        group.forEach { base ->
            listOf(true, false).forEach { negated ->
                // A modal complex borrows only inside its own modal: a plain donor's affixes would drop it.
                val borrowed = if (base.modal == null) deriveFeature(base, own, language, negated) else null
                derived += deriveFeature(base, own, own, negated) ?: borrowed ?: return@forEach
            }
        }
    }
    return derived.distinct().filter { candidate -> cells.none { it.template == candidate.template && sameBundle(it, candidate) } }
}

private fun sameBundle(a: StudyMeshRealization, b: StudyMeshRealization): Boolean =
    a.wordId == b.wordId && a.agreesWith == b.agreesWith && a.mood == b.mood && a.modal == b.modal &&
        (a.neg ?: false) == (b.neg ?: false) && (a.soft ?: false) == (b.soft ?: false)

/** [negated] picks which boolean feature to flip: polarity, or softness. */
private fun deriveFeature(
    base: StudyMeshRealization,
    own: Map<Triple<StudyMeshMood?, Boolean, Boolean>, StudyMeshRealization>,
    donors: Map<Triple<StudyMeshMood?, Boolean, Boolean>, StudyMeshRealization>,
    negated: Boolean,
): StudyMeshRealization? {
    val mood = base.mood ?: return null
    val baseNeg = base.neg ?: false
    val baseSoft = base.soft ?: false
    val from = if (negated) baseNeg else baseSoft
    val to = !from
    val targetKey = if (negated) Triple(mood, to, baseSoft) else Triple(mood, baseNeg, to)
    if (own.containsKey(targetKey)) return null
    val donor = donors.entries.firstOrNull { (key, _) ->
        key.first != mood && key.second == (if (negated) from else baseNeg) && key.third == (if (negated) baseSoft else from)
    }?.let { (key, affirmative) ->
        val contrastKey = if (negated) Triple(key.first, to, baseSoft) else Triple(key.first, baseNeg, to)
        donors[contrastKey]?.let { affirmative to it }
    } ?: return null
    val template = transferTemplate(donor.first.template, donor.second.template, base.template) ?: return null
    val reading = if (listOf(donor.first.reading, donor.second.reading, base.reading).all { it != null }) {
        transferTemplate(donor.first.reading!!, donor.second.reading!!, base.reading!!)
    } else {
        null
    }
    return base.copy(
        template = template,
        reading = reading,
        neg = if (negated) to else base.neg,
        soft = if (negated) base.soft else to,
    )
}

/** Applies the donor contrast to the base form, or refuses when the shapes do not line up. */
private fun transferTemplate(from: String, to: String, base: String): String? {
    val fromPre = from.substringBefore(STUDY_MESH_VERB_HOLE)
    val fromPost = from.substringAfter(STUDY_MESH_VERB_HOLE)
    val toPre = to.substringBefore(STUDY_MESH_VERB_HOLE)
    val toPost = to.substringAfter(STUDY_MESH_VERB_HOLE)
    val basePre = base.substringBefore(STUDY_MESH_VERB_HOLE)
    val basePost = base.substringAfter(STUDY_MESH_VERB_HOLE)
    if (basePre != fromPre) return null
    if (!basePost.endsWith(fromPost)) return null
    val result = toPre + STUDY_MESH_VERB_HOLE + basePost.dropLast(fromPost.length) + toPost
    return result.takeIf { it != base && studyMeshTemplateValid(it) }
}

private fun literalTokens(literal: String): List<String> =
    literal.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }

private fun String.startsWithSpace(): Boolean = isNotEmpty() && first().isWhitespace()

private fun String.endsWithSpace(): Boolean = isNotEmpty() && last().isWhitespace()

/** Fills `{key}` placeholders; a `[...]` group disappears when any placeholder inside it is empty. */
private fun fillPattern(template: String, values: Map<String, String>): String {
    val out = StringBuilder()
    var index = 0
    while (index < template.length) {
        when (val char = template[index]) {
            '[' -> {
                val close = template.indexOf(']', index + 1)
                if (close < 0) {
                    out.append(char)
                    index++
                } else {
                    val inner = template.substring(index + 1, close)
                    val keys = patternKeys(inner)
                    if (keys.all { values[it]?.isNotBlank() == true }) out.append(fillPattern(inner, values))
                    index = close + 1
                }
            }
            '{' -> {
                val close = template.indexOf('}', index + 1)
                if (close < 0) {
                    out.append(char)
                    index++
                } else {
                    out.append(values[template.substring(index + 1, close)].orEmpty())
                    index = close + 1
                }
            }
            else -> {
                out.append(char)
                index++
            }
        }
    }
    return out.toString()
}

private fun patternKeys(text: String): List<String> {
    val keys = ArrayList<String>()
    var index = text.indexOf('{')
    while (index >= 0) {
        val close = text.indexOf('}', index + 1)
        if (close < 0) break
        keys += text.substring(index + 1, close)
        index = text.indexOf('{', close + 1)
    }
    return keys
}

/**
 * Collapses whitespace, closes up terminal and closing punctuation, and capitalizes the opening
 * letter. Separators such as "/", "&" or "-" keep their spaces: "there is / exist" is a choice
 * between readings, not a word followed by a full stop.
 */
private fun tidyGloss(text: String): String {
    val collapsed = text.replace(Regex("\\s+"), " ").trim()
    val out = StringBuilder()
    collapsed.forEachIndexed { index, char ->
        if (char == ' ') {
            val next = collapsed.getOrNull(index + 1)
            if (next == null || next in GLOSS_CLOSING_PUNCTUATION) return@forEachIndexed
        }
        out.append(char)
    }
    val result = out.toString().trim()
    return result.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
}

private data class ResolvedForm(val text: String, val reading: String?)

private data class MeshPart(
    val role: StudyMeshRole?,
    val text: String = "",
    val reading: String? = null,
    val spaceAfter: Boolean = false,
    val attachTo: StudyMeshRole? = null,
    /** Slot occurrences only: the word the seed put here. */
    val wordId: String? = null,
    /** False for a second occurrence of a role the slot layer cannot address; it stays as written. */
    val live: Boolean = true,
)

private data class MeshFrame(
    val roles: Set<StudyMeshRole>,
    val parts: List<MeshPart>,
    val tail: List<MeshPart>,
    val slots: StudyMeshSlots,
    val key: String = "",
    /** Whether the study text itself puts a space before the sentence terminator. */
    val tailSpaced: Boolean = false,
)