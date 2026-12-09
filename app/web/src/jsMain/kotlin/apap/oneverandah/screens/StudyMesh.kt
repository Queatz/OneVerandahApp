package apap.oneverandah.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import apap.oneverandah.Styles
import apap.oneverandah.api.StudyBuildElement
import apap.oneverandah.api.StudyBuildElementKind
import apap.oneverandah.api.StudyBuildState
import apap.oneverandah.api.StudyBuildStatus
import apap.oneverandah.api.StudyMeshChunk
import apap.oneverandah.api.StudyMeshEngine
import apap.oneverandah.api.StudyMeshMood
import apap.oneverandah.api.StudyMeshRole
import apap.oneverandah.api.StudyMeshSeed
import apap.oneverandah.api.StudyMeshSlots
import apap.oneverandah.api.StudyMeshTweak
import apap.oneverandah.api.StudyMeshTweakGroup
import apap.oneverandah.api.StudyMeshTweakKind
import apap.oneverandah.api.StudyMeshWordSource
import apap.oneverandah.api.StudyMeshWorld
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.isStudyMeshKind
import apap.oneverandah.api.studyMeshStateKey
import apap.oneverandah.api.studyMeshWordsIn
import apap.oneverandah.api.wireName
import apap.oneverandah.components.MaterialSymbol
import apap.oneverandah.i18n.StudyMeshStrings
import kotlinx.browser.window
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.web.attributes.disabled
import org.jetbrains.compose.web.attributes.ref
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.events.Event
import kotlin.random.Random

internal const val STUDY_MESH_TRAIL_WINDOW = 8
internal const val STUDY_MESH_LONG_PRESS_MS = 350
internal const val STUDY_MESH_EXIT_MS = 180L
internal const val STUDY_MESH_PREVIEW_SPEECH_MS = 250L

/**
 * Learner mesh state: the walk so far plus a cursor into it. Deliberately in-memory only —
 * nothing here is written back to the session.
 */
internal data class StudyMeshProgress(
    val history: List<StudyMeshSlots>,
    val cursor: Int,
    val touched: Set<String>,
) {
    val state: StudyMeshSlots get() = history[cursor]
    val seed: StudyMeshSlots get() = history.first()
    val canUndo: Boolean get() = cursor > 0
    val canRedo: Boolean get() = cursor < history.lastIndex
}

/**
 * The mesh is playable from its first checkpoint, so a missing optional step is only "still
 * building" while the queue could yet deliver it. A failed step is reported as partial instead.
 */
internal fun studyMeshStillBuilding(world: StudyMeshWorld, buildState: StudyBuildState?): Boolean {
    if (buildState == null) return false
    if (buildState.inFlight.any { it.kind.isStudyMeshKind() }) return true
    if (buildState.status != StudyBuildStatus.BUILDING && buildState.status != StudyBuildStatus.PREPARING) return false
    val failed = buildState.failed.mapTo(mutableSetOf()) { it.kind }
    return listOf(
        StudyBuildElementKind.MESH_LEXICON to world.expanded,
        StudyBuildElementKind.MESH_PARADIGM to world.paradigmReady,
        StudyBuildElementKind.MESH_GRAMMAR to world.grammarReady,
        StudyBuildElementKind.MESH_VALIDATE to world.validated,
    ).any { (kind, ready) -> !ready && kind !in failed }
}

internal fun studyMeshProgressFor(seed: StudyMeshSeed): StudyMeshProgress =
    StudyMeshProgress(listOf(seed.slots), 0, studyMeshWordsIn(seed.slots))

internal fun studyMeshApply(progress: StudyMeshProgress, next: StudyMeshSlots): StudyMeshProgress {
    if (studyMeshStateKey(next) == studyMeshStateKey(progress.state)) return progress
    val history = progress.history.take(progress.cursor + 1) + next
    return StudyMeshProgress(history, history.lastIndex, progress.touched + studyMeshWordsIn(next))
}

internal fun studyMeshUndo(progress: StudyMeshProgress): StudyMeshProgress =
    if (progress.canUndo) progress.copy(cursor = progress.cursor - 1) else progress

internal fun studyMeshRedo(progress: StudyMeshProgress): StudyMeshProgress =
    if (progress.canRedo) progress.copy(cursor = progress.cursor + 1) else progress


internal fun studyMeshSurprise(
    engine: StudyMeshEngine,
    progress: StudyMeshProgress,
    random: Random = Random.Default,
): StudyMeshProgress {
    val tweaks = engine.getTweaks(progress.state).flatMap { it.tweaks }.filterNot { it.selected }
    if (tweaks.isEmpty()) return progress
    return studyMeshApply(progress, tweaks[random.nextInt(tweaks.size)].apply(progress.state))
}

internal enum class StudyMeshPiecePhase { STEADY, ENTER, REPLACE, EXIT }

internal data class StudyMeshPiece(
    val id: String,
    val chunk: StudyMeshChunk,
    val phase: StudyMeshPiecePhase,
    /** Bumped whenever the piece must be rebuilt, which is what restarts its animation. */
    val revision: Int,
)

/**
 * A slot is identified by its role rather than its word, so swapping the verb reads as a replace
 * instead of a remove plus an add. Markers are identified by the side of the verb they sit on,
 * so a changed ending replaces the old one rather than leaving and arriving.
 */
private fun studyMeshPieceIds(chunks: List<StudyMeshChunk>): List<String> {
    val verbIndex = chunks.indexOfFirst { it.role == StudyMeshRole.VERB }
    val ordinals = mutableMapOf<String, Int>()
    return chunks.mapIndexed { index, chunk ->
        val base = when {
            chunk.wordId != null || chunk.role != StudyMeshRole.PARTICLE -> chunk.role.name
            else -> {
                val side = if (verbIndex in 0 until index) "pre" else "post"
                val owner = if (chunk.verbMarker) "verb" else "clause"
                "${chunk.role.name}:$owner:$side"
            }
        }
        val ordinal = ordinals[base] ?: 0
        ordinals[base] = ordinal + 1
        "$base:$ordinal"
    }
}

/**
 * Diffs the specimen so only the pieces that actually changed animate. Departing pieces are kept
 * in place for one exit animation; the caller drops them once it has played.
 */
internal fun studyMeshPieces(
    previous: List<StudyMeshPiece>,
    next: List<StudyMeshChunk>,
): List<StudyMeshPiece> {
    val live = previous.filterNot { it.phase == StudyMeshPiecePhase.EXIT }
    if (live.map { it.chunk } == next) return previous
    val ids = studyMeshPieceIds(next)
    val nextIds = ids.toSet()
    val byId = previous.associateBy { it.id }
    val liveIds = live.mapTo(mutableSetOf()) { it.id }
    val fresh = next.mapIndexed { index, chunk ->
        val id = ids[index]
        val old = byId[id]
        when {
            old == null || old.phase == StudyMeshPiecePhase.EXIT ->
                StudyMeshPiece(id, chunk, StudyMeshPiecePhase.ENTER, (old?.revision ?: -1) + 1)
            old.chunk.text != chunk.text || old.chunk.reading != chunk.reading ->
                StudyMeshPiece(id, chunk, StudyMeshPiecePhase.REPLACE, old.revision + 1)
            else -> StudyMeshPiece(id, chunk, StudyMeshPiecePhase.STEADY, old.revision)
        }
    }
    val anchors = fresh.withIndex().filter { it.value.id in liveIds }.map { it.index }
    var survived = 0
    val departing = mutableMapOf<Int, MutableList<StudyMeshPiece>>()
    previous.forEach { piece ->
        if (piece.id in nextIds) {
            if (piece.phase != StudyMeshPiecePhase.EXIT) survived++
        } else {
            departing.getOrPut(anchors.getOrElse(survived) { fresh.size }) { mutableListOf() }
                .add(piece.copy(phase = StudyMeshPiecePhase.EXIT))
        }
    }
    val out = ArrayList<StudyMeshPiece>()
    fresh.forEachIndexed { index, piece ->
        departing[index]?.let { out += it }
        out += piece
    }
    departing[fresh.size]?.let { out += it }
    return out
}

@Composable
internal fun StudyMeshTab(
    session: StudySessionResponse,
    buildState: StudyBuildState?,
    strings: StudyMeshStrings,
    onSpeak: suspend (String) -> Unit,
    onRetry: (List<StudyBuildElement>) -> Unit,
) {
    val world = session.meshWorld
    var showReading by remember(session.text) { mutableStateOf(true) }
    var showGloss by remember(session.text) { mutableStateOf(true) }
    Div(attrs = { classes(Styles.studyMeshShell) }) {
        Div(attrs = { classes(Styles.studyMeshHeading) }) {
            Div {
                Span(attrs = { classes(Styles.studyMeshEyebrow) }) { Text(strings.tab) }
                P(attrs = { classes(Styles.studyMeshTitle) }) { Text(strings.title) }
            }
            Span(attrs = { classes(Styles.studyMeshHint) }) { Text(strings.hint) }
        }
        when {
            session.text.isBlank() -> Div(attrs = { classes(Styles.studyMeshStatus) }) {
                Span { Text("🕸️") }
                P { Text(strings.noText) }
            }
            world == null || world.seeds.isEmpty() -> {
                val failed = session.meshFailed ||
                    buildState?.failed.orEmpty().any { it.kind == StudyBuildElementKind.MESH_EXTRACT }
                Div(attrs = { classes(Styles.studyMeshStatus) }) {
                    Span { Text(if (failed) "🌧️" else "🕸️") }
                    P { Text(if (failed) strings.failed else strings.preparing) }
                    if (failed) {
                        Button(attrs = {
                            classes(Styles.studyMeshRetry)
                            attr("type", "button")
                            onClick { onRetry(listOf(StudyBuildElement(StudyBuildElementKind.MESH_EXTRACT))) }
                        }) { Text(strings.retry) }
                    }
                }
            }
            else -> StudyMeshPlayground(
                engine = remember(world) { StudyMeshEngine(world) },
                seedKey = world.seeds.map { it.id },
                buildState = buildState,
                meshFailed = session.meshFailed,
                strings = strings,
                showReading = showReading,
                showGloss = showGloss,
                onToggleReading = { showReading = !showReading },
                onToggleGloss = { showGloss = !showGloss },
                onSpeak = onSpeak,
                onRetry = onRetry,
            )
        }
    }
}

@Composable
private fun StudyMeshPlayground(
    engine: StudyMeshEngine,
    seedKey: List<String>,
    buildState: StudyBuildState?,
    meshFailed: Boolean,
    strings: StudyMeshStrings,
    showReading: Boolean,
    showGloss: Boolean,
    onToggleReading: () -> Unit,
    onToggleGloss: () -> Unit,
    onSpeak: suspend (String) -> Unit,
    onRetry: (List<StudyBuildElement>) -> Unit,
) {
    val firstSeed = engine.firstSeed ?: return
    var progress by remember(seedKey) { mutableStateOf(studyMeshProgressFor(firstSeed)) }
    var previewCode by remember(seedKey) { mutableStateOf<String?>(null) }
    var morphNonce by remember(seedKey) { mutableStateOf(0) }
    var spokenSurface by remember(seedKey) { mutableStateOf(engine.surface(firstSeed.slots)) }
    var spokenCommit by remember(seedKey) { mutableStateOf(engine.surface(firstSeed.slots)) }
    val speechScope = rememberCoroutineScope()
    var speechJob by remember(seedKey) { mutableStateOf<Job?>(null) }

    val state = progress.state
    val tweakGroups = remember(engine, state) { engine.getTweaks(state) }
    val starTweaks = remember(tweakGroups) { studyMeshStarTweaks(tweakGroups) }
    val previewState = previewCode?.let { code -> engine.tweakByCode(state, code)?.apply(state) }
    val shown = previewState ?: state
    val chunks = engine.render(shown)
    var pieces by remember(seedKey) { mutableStateOf(studyMeshPieces(emptyList(), chunks)) }
    val shownPieces = studyMeshPieces(pieces, chunks)
    if (shownPieces != pieces) pieces = shownPieces
    LaunchedEffect(shownPieces) {
        if (shownPieces.none { it.phase == StudyMeshPiecePhase.EXIT }) return@LaunchedEffect
        delay(STUDY_MESH_EXIT_MS)
        pieces = shownPieces.filterNot { it.phase == StudyMeshPiecePhase.EXIT }
    }
    val reading = engine.reading(shown)
    val gloss = engine.gloss(shown)
    val surface = engine.surface(shown)
    val surfaceForSpeech = engine.surface(state)
    val activeWordIds = chunks.mapNotNull { it.wordId }.distinct()
    val coverage = engine.coverage(progress.touched)
    val originSeedId = engine.seedFor(progress.seed)?.id
    val optionalFailures = buildState?.failed.orEmpty().filter {
        it.kind.isStudyMeshKind() && it.kind != StudyBuildElementKind.MESH_EXTRACT
    }
    val stillBuilding = studyMeshStillBuilding(engine.world, buildState)
    val glossComplete = engine.glossComplete(shown)

    fun move(next: StudyMeshSlots) {
        progress = studyMeshApply(progress, next)
        previewCode = null
        morphNonce += 1
    }

    fun jump(next: StudyMeshProgress) {
        progress = next
        previewCode = null
        morphNonce += 1
    }

    fun speak(text: String) {
        speechJob?.cancel()
        spokenSurface = text
        speechJob = speechScope.launch { onSpeak(text) }
    }

    LaunchedEffect(morphNonce) {
        if (morphNonce == 0) return@LaunchedEffect
        MeshSfx.unlock()
        MeshSfx.morph()
    }

    LaunchedEffect(surface, surfaceForSpeech) {
        // Whatever is still loading belongs to a sentence we no longer show, so it never played.
        speechJob?.takeIf { it.isActive }?.let {
            it.cancel()
            spokenSurface = spokenCommit
        }
        if (surface.isBlank()) return@LaunchedEffect
        if (surface != surfaceForSpeech) {
            delay(STUDY_MESH_PREVIEW_SPEECH_MS)
        } else {
            if (surface == spokenCommit) return@LaunchedEffect
            spokenCommit = surface
            if (surface == spokenSurface) return@LaunchedEffect
        }
        speak(surface)
    }

    StudyMeshConstellation(
        engine = engine,
        activeWordIds = activeWordIds,
        morphNonce = morphNonce,
        label = strings.title,
        tweaksByWordId = starTweaks,
        previewCode = previewCode,
        onApply = { tweak -> move(tweak.apply(state)) },
        onPreview = { code -> previewCode = code },
        onPreviewEnd = { code -> if (previewCode == code) previewCode = null },
    )

    if (stillBuilding) {
        Div(attrs = { classes(Styles.studyPreparingMeanings) }) {
            MaterialSymbol("progress_activity")
            Span { Text(strings.building) }
        }
    }

    if (optionalFailures.isNotEmpty() || meshFailed) {
        Div(attrs = { classes(Styles.studyMeshPartial) }) {
            Span { Text(strings.partial) }
            Button(attrs = {
                classes(Styles.studyMeshRetry)
                attr("type", "button")
                onClick {
                    onRetry(optionalFailures.ifEmpty { listOf(StudyBuildElement(StudyBuildElementKind.MESH_LEXICON)) })
                }
            }) { Text(strings.retry) }
        }
    }

    Div(attrs = { classes(Styles.studyMeshStudySet) }) {
        engine.seeds.forEachIndexed { index, seed ->
            Button(attrs = {
                classes(Styles.studyMeshSeedChip)
                if (seed.id == originSeedId) classes(Styles.studyMeshSeedChipActive)
                attr("type", "button")
                attr("aria-label", strings.seedLabel(index + 1))
                onClick { jump(studyMeshProgressFor(seed)) }
            }) { Text(seed.raw.ifBlank { strings.seedLabel(index + 1) }) }
        }
    }

    Div(attrs = { classes(Styles.studyMeshSpecimen) }) {
        Div(attrs = { classes(Styles.studyMeshXray) }) {
            shownPieces.forEach { piece ->
                key(piece.id, piece.revision) {
                    Span(attrs = {
                        classes(Styles.studyMeshPiece)
                        when (piece.phase) {
                            StudyMeshPiecePhase.ENTER -> classes(Styles.studyMeshPieceEnter)
                            StudyMeshPiecePhase.EXIT -> classes(Styles.studyMeshPieceExit)
                            else -> Unit
                        }
                    }) {
                        Span(attrs = {
                            classes(Styles.studyMeshChunk, studyMeshRoleClass(piece.chunk.role))
                            when (piece.phase) {
                                StudyMeshPiecePhase.ENTER -> classes(Styles.studyMeshChunkEnter)
                                StudyMeshPiecePhase.REPLACE -> classes(Styles.studyMeshChunkReplace)
                                StudyMeshPiecePhase.EXIT -> classes(Styles.studyMeshChunkExit)
                                StudyMeshPiecePhase.STEADY -> Unit
                            }
                            if (piece.phase == StudyMeshPiecePhase.EXIT) attr("aria-hidden", "true")
                            piece.chunk.wordId?.let { wordId ->
                                engine.word(wordId)?.takeIf { it.source == StudyMeshWordSource.STUDY_TEXT }?.let {
                                    attr("data-source", "study_text")
                                }
                            }
                        }) { Text(if (piece.chunk.spaceAfter) "${piece.chunk.text} " else piece.chunk.text) }
                    }
                }
            }
        }
        if (showReading && !reading.isNullOrBlank()) {
            Span(attrs = { classes(Styles.studyMeshReading) }) { Text(reading) }
        }
        if (showGloss && (gloss.isNotBlank() || !glossComplete)) {
            Span(attrs = { classes(Styles.studyMeshGloss) }) {
                Text(gloss)
                if (!glossComplete) {
                    Span(attrs = { classes(Styles.studyMeshGlossPartial) }) { Text(strings.glossPartial) }
                }
            }
        }
        Div(attrs = { classes(Styles.studyMeshTags) }) {
            if (shown.mood != StudyMeshMood.PRESENT) {
                Span(attrs = { classes(Styles.studyMeshTag) }) {
                    Text(engine.world.glossHints.moods[shown.mood.wireName()] ?: shown.mood.wireName())
                }
            }
            if (shown.neg) {
                Span(attrs = { classes(Styles.studyMeshTag, Styles.studyMeshTagNegative) }) {
                    Text(engine.world.glossHints.neg)
                }
            }
            if (shown.soft) {
                Span(attrs = { classes(Styles.studyMeshTag) }) { Text(engine.world.glossHints.soft) }
            }
            if (previewState != null) {
                Span(attrs = { classes(Styles.studyMeshTag) }) { Text(strings.previewHint) }
            }
        }
    }

    Div(attrs = { classes(Styles.studyMeshControls) }) {
        Button(attrs = {
            classes(Styles.studyMeshControl)
            attr("type", "button")
            if (!progress.canUndo) disabled()
            onClick { jump(studyMeshUndo(progress)) }
        }) { Text(strings.undo) }
        Button(attrs = {
            classes(Styles.studyMeshControl)
            attr("type", "button")
            if (!progress.canRedo) disabled()
            onClick { jump(studyMeshRedo(progress)) }
        }) { Text(strings.redo) }
        Button(attrs = {
            classes(Styles.studyMeshControl)
            attr("type", "button")
            onClick { jump(studyMeshSurprise(engine, progress)) }
        }) { Text(strings.surprise) }
        Button(attrs = {
            classes(Styles.studyMeshControl)
            attr("type", "button")
            onClick { move(progress.seed) }
        }) { Text(strings.reset) }
        Button(attrs = {
            classes(Styles.studyMeshControl)
            attr("type", "button")
            attr("aria-label", strings.speak)
            onClick { MeshSfx.unlock(); speak(surface) }
        }) { MaterialSymbol("volume_up") }
        Button(attrs = {
            classes(Styles.studyMeshControl)
            if (showReading) classes(Styles.studyMeshControlActive)
            attr("type", "button")
            attr("aria-pressed", showReading.toString())
            onClick { onToggleReading() }
        }) { Text(strings.toggleReading) }
        Button(attrs = {
            classes(Styles.studyMeshControl)
            if (showGloss) classes(Styles.studyMeshControlActive)
            attr("type", "button")
            attr("aria-pressed", showGloss.toString())
            onClick { onToggleGloss() }
        }) { Text(strings.toggleGloss) }
    }

    Div(attrs = { classes(Styles.studyMeshDeck) }) {
        tweakGroups.forEach { group ->
            if (group.tweaks.isEmpty()) return@forEach
            Div(attrs = { classes(Styles.studyMeshDeckGroup) }) {
                Span(attrs = { classes(Styles.studyMeshDeckLabel) }) { Text(studyMeshGroupLabel(strings, group.key)) }
                Div(attrs = { classes(Styles.studyMeshDeckChips) }) {
                    group.tweaks.forEach { tweak ->
                        MeshTweakChip(
                            tweak = tweak,
                            groupKey = group.key,
                            sublabel = studyMeshChipSublabel(strings, group.key, tweak),
                            previewing = previewCode == tweak.code,
                            onApply = { move(tweak.apply(state)) },
                            onPreview = { previewCode = tweak.code },
                            onPreviewEnd = { if (previewCode == tweak.code) previewCode = null },
                        )
                    }
                }
            }
        }
    }

    Div(attrs = { classes(Styles.studyMeshTrail) }) {
        Span(attrs = { classes(Styles.studyMeshDeckLabel) }) { Text(strings.trail) }
        val walk = progress.history.take(progress.cursor + 1)
        val offset = (walk.size - STUDY_MESH_TRAIL_WINDOW).coerceAtLeast(0)
        walk.drop(offset).forEachIndexed { index, step ->
            val current = offset + index == progress.cursor
            Span(attrs = {
                classes(Styles.studyMeshTrailStep)
                if (current) classes(Styles.studyMeshTrailStepCurrent)
            }) { Text(engine.surface(step)) }
        }
    }
    Span(attrs = { classes(Styles.studyMeshCoverage) }) {
        Text(strings.coverage(coverage.totalTouched, coverage.total))
    }
}

private fun studyMeshGroupLabel(strings: StudyMeshStrings, key: String): String = when (key) {
    "time" -> strings.groupTime
    "subject" -> strings.groupSubject
    "verb" -> strings.groupVerb
    "object" -> strings.groupObject
    "modal" -> strings.groupModal
    "mood" -> strings.groupMood
    "negation" -> strings.groupNegation
    "soft" -> strings.groupSoft
    else -> key
}

/** Deck chips wear the tint their slot wears in the specimen; moods and markers are particles there. */
internal fun studyMeshChipRoleClass(groupKey: String): String? = when (groupKey) {
    "time" -> studyMeshRoleClass(StudyMeshRole.TIME)
    "subject" -> studyMeshRoleClass(StudyMeshRole.SUBJECT)
    "verb" -> studyMeshRoleClass(StudyMeshRole.VERB)
    "object" -> studyMeshRoleClass(StudyMeshRole.OBJECT)
    "modal" -> studyMeshRoleClass(StudyMeshRole.MODAL)
    "mood", "negation", "soft" -> studyMeshRoleClass(StudyMeshRole.PARTICLE)
    else -> null
}

/**
 * The star a word owns, so the constellation offers exactly the moves the deck offers.
 * Only slot codes carry a word id; a mood, a negation or a slot removal has no star.
 */
internal fun studyMeshStarTweaks(groups: List<StudyMeshTweakGroup>): Map<String, StudyMeshTweak> {
    val byWordId = LinkedHashMap<String, StudyMeshTweak>()
    groups.forEach { group ->
        if (group.key !in STUDY_MESH_SLOT_KEYS) return@forEach
        group.tweaks.forEach { tweak ->
            val parts = tweak.code.split(':', limit = 3)
            if (parts.size != 3 || parts[0] != group.key) return@forEach
            if (parts[1] !in STUDY_MESH_STAR_KINDS) return@forEach
            if (!byWordId.containsKey(parts[2])) byWordId[parts[2]] = tweak
        }
    }
    return byWordId
}

private val STUDY_MESH_SLOT_KEYS = setOf("time", "subject", "verb", "object", "modal")
private val STUDY_MESH_STAR_KINDS = setOf("add", "replace")

private fun studyMeshChipSublabel(strings: StudyMeshStrings, groupKey: String, tweak: StudyMeshTweak): String = when {
    groupKey == "negation" -> if (tweak.selected) strings.makePositive else strings.makeNegative
    groupKey == "soft" -> if (tweak.selected) strings.dropSoftener else strings.softenRequest
    tweak.kind == StudyMeshTweakKind.REMOVE -> strings.removeSlot
    else -> tweak.sublabel
}

@Composable
private fun MeshTweakChip(
    tweak: StudyMeshTweak,
    groupKey: String,
    sublabel: String,
    previewing: Boolean,
    onApply: () -> Unit,
    onPreview: () -> Unit,
    onPreviewEnd: () -> Unit,
) {
    var held by remember(tweak.code) { mutableStateOf(false) }
    Button(attrs = {
        classes(Styles.studyMeshChip)
        studyMeshChipRoleClass(groupKey)?.let { classes(it) }
        classes(
            when (tweak.kind) {
                StudyMeshTweakKind.ADD -> Styles.studyMeshChipAdd
                StudyMeshTweakKind.REMOVE -> Styles.studyMeshChipRemove
                StudyMeshTweakKind.REPLACE -> Styles.studyMeshChipReplace
            },
        )
        if (tweak.selected) classes(Styles.studyMeshChipSelected)
        if (previewing) classes(Styles.studyMeshChipPreview)
        attr("type", "button")
        attr("aria-pressed", tweak.selected.toString())
        attr("data-code", tweak.code)
        attr("data-selected", tweak.selected.toString())
        ref { element ->
            var timer = 0
            val onDown: (Event) -> Unit = {
                held = false
                timer = window.setTimeout({
                    held = true
                    onPreview()
                }, STUDY_MESH_LONG_PRESS_MS)
            }
            val onUp: (Event) -> Unit = {
                window.clearTimeout(timer)
                onPreviewEnd()
            }
            element.addEventListener("pointerdown", onDown)
            element.addEventListener("pointerup", onUp)
            element.addEventListener("pointerleave", onUp)
            element.addEventListener("pointercancel", onUp)
            onDispose {
                window.clearTimeout(timer)
                element.removeEventListener("pointerdown", onDown)
                element.removeEventListener("pointerup", onUp)
                element.removeEventListener("pointerleave", onUp)
                element.removeEventListener("pointercancel", onUp)
            }
        }
        onClick {
            if (held) {
                held = false
            } else {
                onApply()
            }
        }
    }) {
        Span(attrs = { classes(Styles.studyMeshChipLabel) }) { Text(tweak.label) }
        if (sublabel.isNotBlank()) {
            Span(attrs = { classes(Styles.studyMeshChipSublabel) }) { Text(sublabel) }
        }
    }
}

private object MeshSfx {
    private var context: dynamic = null

    fun unlock() {
        runCatching {
            if (context == null) context = newMeshAudioContext()
            context.resume()
        }
    }

    private fun tone(frequency: Double, durationMs: Int, volume: Double, startDelayMs: Int = 0) {
        runCatching {
            if (context == null) context = newMeshAudioContext()
            val oscillator = context.createOscillator()
            val gain = context.createGain()
            val now = (context.currentTime as Double) + startDelayMs / 1_000.0
            oscillator.type = "sine"
            oscillator.frequency.setValueAtTime(frequency, now)
            gain.gain.setValueAtTime(volume, now)
            gain.gain.exponentialRampToValueAtTime(0.001, now + durationMs / 1_000.0)
            oscillator.connect(gain)
            gain.connect(context.destination)
            oscillator.start(now)
            oscillator.stop(now + durationMs / 1_000.0)
        }
    }

    fun morph() {
        tone(588.0, 130, 0.018)
        tone(784.0, 165, 0.014, startDelayMs = 70)
    }
}

private fun newMeshAudioContext(): dynamic = js("new (window.AudioContext || window.webkitAudioContext)()")
