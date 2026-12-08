package apap.oneverandah.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import apap.oneverandah.Styles
import apap.oneverandah.api.StudyBuildElement
import apap.oneverandah.api.StudyBuildElementKind
import apap.oneverandah.api.StudyBuildState
import apap.oneverandah.api.StudyMeshEngine
import apap.oneverandah.api.StudyMeshMood
import apap.oneverandah.api.StudyMeshSeed
import apap.oneverandah.api.StudyMeshSlots
import apap.oneverandah.api.StudyMeshTweak
import apap.oneverandah.api.StudyMeshTweakKind
import apap.oneverandah.api.StudyMeshWordSource
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.isStudyMeshKind
import apap.oneverandah.api.studyMeshStateKey
import apap.oneverandah.api.studyMeshWordsIn
import apap.oneverandah.api.wireName
import apap.oneverandah.components.MaterialSymbol
import apap.oneverandah.i18n.StudyMeshStrings
import kotlinx.browser.window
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

@Composable
internal fun StudyMeshTab(
    session: StudySessionResponse,
    buildState: StudyBuildState?,
    strings: StudyMeshStrings,
    onSpeak: (String) -> Unit,
    onRetry: (List<StudyBuildElement>) -> Unit,
) {
    val world = session.meshWorld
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
                buildState = buildState,
                meshFailed = session.meshFailed,
                strings = strings,
                onSpeak = onSpeak,
                onRetry = onRetry,
            )
        }
    }
}

@Composable
private fun StudyMeshPlayground(
    engine: StudyMeshEngine,
    buildState: StudyBuildState?,
    meshFailed: Boolean,
    strings: StudyMeshStrings,
    onSpeak: (String) -> Unit,
    onRetry: (List<StudyBuildElement>) -> Unit,
) {
    val firstSeed = engine.firstSeed ?: return
    var progress by remember(engine) { mutableStateOf(studyMeshProgressFor(firstSeed)) }
    var previewCode by remember(engine) { mutableStateOf<String?>(null) }
    var morphNonce by remember(engine) { mutableStateOf(0) }
    var showReading by remember(engine) { mutableStateOf(true) }
    var showGloss by remember(engine) { mutableStateOf(true) }
    var spokenSurface by remember(engine) { mutableStateOf(engine.surface(firstSeed.slots)) }

    val state = progress.state
    val previewState = previewCode?.let { code -> engine.tweakByCode(state, code)?.apply(state) }
    val shown = previewState ?: state
    val chunks = engine.render(shown)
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

    LaunchedEffect(surfaceForSpeech) {
        if (surfaceForSpeech == spokenSurface) return@LaunchedEffect
        spokenSurface = surfaceForSpeech
        MeshSfx.unlock()
        MeshSfx.morph()
        if (surfaceForSpeech.isNotBlank()) onSpeak(surfaceForSpeech)
    }

    StudyMeshConstellation(
        engine = engine,
        activeWordIds = activeWordIds,
        morphNonce = morphNonce,
        label = strings.title,
    )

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
        key(surface) {
            Div(attrs = { classes(Styles.studyMeshXray, Styles.studyMeshMorph) }) {
                chunks.forEach { chunk ->
                    Span(attrs = {
                        classes(Styles.studyMeshChunk, studyMeshRoleClass(chunk.role))
                        chunk.wordId?.let { wordId ->
                            engine.word(wordId)?.takeIf { it.source == StudyMeshWordSource.STUDY_TEXT }?.let {
                                attr("data-source", "study_text")
                            }
                        }
                    }) { Text(if (chunk.spaceAfter) "${chunk.text} " else chunk.text) }
                }
            }
        }
        if (showReading && !reading.isNullOrBlank()) {
            Span(attrs = { classes(Styles.studyMeshReading) }) { Text(reading) }
        }
        if (showGloss && gloss.isNotBlank()) {
            Span(attrs = { classes(Styles.studyMeshGloss) }) { Text(gloss) }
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
            onClick { MeshSfx.unlock(); onSpeak(surface) }
        }) { MaterialSymbol("volume_up") }
        Button(attrs = {
            classes(Styles.studyMeshControl)
            if (showReading) classes(Styles.studyMeshControlActive)
            attr("type", "button")
            attr("aria-pressed", showReading.toString())
            onClick { showReading = !showReading }
        }) { Text(strings.toggleReading) }
        Button(attrs = {
            classes(Styles.studyMeshControl)
            if (showGloss) classes(Styles.studyMeshControlActive)
            attr("type", "button")
            attr("aria-pressed", showGloss.toString())
            onClick { showGloss = !showGloss }
        }) { Text(strings.toggleGloss) }
    }

    Div(attrs = { classes(Styles.studyMeshDeck) }) {
        engine.getTweaks(state).forEach { group ->
            if (group.tweaks.isEmpty()) return@forEach
            Div(attrs = { classes(Styles.studyMeshDeckGroup) }) {
                Span(attrs = { classes(Styles.studyMeshDeckLabel) }) { Text(studyMeshGroupLabel(strings, group.key)) }
                Div(attrs = { classes(Styles.studyMeshDeckChips) }) {
                    group.tweaks.forEach { tweak ->
                        MeshTweakChip(
                            tweak = tweak,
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
    "mood" -> strings.groupMood
    "negation" -> strings.groupNegation
    "soft" -> strings.groupSoft
    else -> key
}

private fun studyMeshChipSublabel(strings: StudyMeshStrings, groupKey: String, tweak: StudyMeshTweak): String = when {
    groupKey == "negation" -> if (tweak.selected) strings.makePositive else strings.makeNegative
    groupKey == "soft" -> if (tweak.selected) strings.dropSoftener else strings.softenRequest
    tweak.kind == StudyMeshTweakKind.REMOVE -> strings.removeSlot
    else -> tweak.sublabel
}

@Composable
private fun MeshTweakChip(
    tweak: StudyMeshTweak,
    sublabel: String,
    previewing: Boolean,
    onApply: () -> Unit,
    onPreview: () -> Unit,
    onPreviewEnd: () -> Unit,
) {
    var held by remember(tweak.code) { mutableStateOf(false) }
    Button(attrs = {
        classes(Styles.studyMeshChip)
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
