package apap.oneverandah.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import apap.oneverandah.Styles
import apap.oneverandah.api.StudyExampleSentence
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyTokenStatus
import apap.oneverandah.api.wordEmojisFor
import apap.oneverandah.components.MaterialSymbol
import apap.oneverandah.i18n.UiStrings
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.web.attributes.ref
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.Event
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

internal enum class StudyExploreDotKind { WORD, PHRASE }

internal data class StudyExploreDot(
    val id: String,
    val kind: StudyExploreDotKind,
    val text: String,
    val hint: String,
    val emojis: List<String>,
    val x: Double,
    val y: Double,
    val sizePx: Double,
    val hue: Int,
)

internal const val STUDY_EXPLORE_DOT_LIMIT = 64
internal const val STUDY_EXPLORE_SPEECH_MS = 250L
internal const val STUDY_EXPLORE_MIN_SPACING_PX = 144.0

internal fun studyExploreGrid(count: Int): Pair<Int, Int> {
    val cols = ceil(sqrt(count * 1.6)).toInt().coerceAtLeast(1)
    val rows = ceil(count.toDouble() / cols).toInt().coerceAtLeast(1)
    return cols to rows
}

internal fun studyExploreWorldSize(count: Int): Pair<Double, Double> {
    if (count <= 0) return 0.0 to 0.0
    val (cols, rows) = studyExploreGrid(count)
    val cell = STUDY_EXPLORE_MIN_SPACING_PX * 1.4
    return cols * cell to rows * cell
}

internal fun studyExploreDotSizePx(text: String, kind: StudyExploreDotKind): Double {
    val length = text.trim().length
    return when (kind) {
        StudyExploreDotKind.WORD -> (6.0 + 1.0 * length).coerceIn(6.0, 13.0)
        StudyExploreDotKind.PHRASE -> (9.0 + 0.6 * length).coerceIn(9.0, 27.0)
    }
}

internal fun studyExploreWordHue(word: String): Int {
    val hash = word.trim().lowercase().hashCode()
    return ((hash % 360) + 360) % 360
}

internal fun buildStudyExploreDots(
    words: List<StudyVocabularyRow>,
    phrases: List<StudyExampleSentence>,
    emojisFor: (String) -> List<String>,
    limit: Int = STUDY_EXPLORE_DOT_LIMIT,
    random: Random = Random(42),
): List<StudyExploreDot> {
    val seen = mutableSetOf<String>()
    val entries = buildList {
        words.forEach { row ->
            val text = row.word.trim()
            if (text.isNotEmpty() && seen.add(text.lowercase())) {
                add(StudyExploreDotKind.WORD to Triple(text, row.meaning.trim(), emojisFor(text)))
            }
        }
        phrases.forEach { phrase ->
            val text = phrase.text.trim()
            if (text.isNotEmpty() && seen.add(text.lowercase())) {
                add(StudyExploreDotKind.PHRASE to Triple(text, phrase.translation.trim(), emptyList()))
            }
        }
    }.take(limit)
    if (entries.isEmpty()) return emptyList()
    val ordered = entries.shuffled(random)
    val (cols, rows) = studyExploreGrid(ordered.size)
    val (worldWidth, worldHeight) = studyExploreWorldSize(ordered.size)
    val cellWidth = worldWidth / cols
    val cellHeight = worldHeight / rows
    val jitter = STUDY_EXPLORE_MIN_SPACING_PX * 0.15
    return ordered.mapIndexed { index, (kind, entry) ->
        val (text, hint, emojis) = entry
        val column = index % cols
        val row = index / cols
        val wx = (column + 0.5) * cellWidth + random.nextDouble(-jitter, jitter)
        val wy = (row + 0.5) * cellHeight + random.nextDouble(-jitter, jitter)
        StudyExploreDot(
            id = "${kind.name.lowercase()}:${text.lowercase()}",
            kind = kind,
            text = text,
            hint = hint,
            emojis = emojis,
            x = (wx / worldWidth).coerceIn(0.0, 1.0),
            y = (wy / worldHeight).coerceIn(0.0, 1.0),
            sizePx = studyExploreDotSizePx(text, kind),
            hue = if (kind == StudyExploreDotKind.WORD) studyExploreWordHue(text) else 0,
        )
    }
}

internal fun studyExploreRevealLevel(distancePx: Double, radiusPx: Double): Int = when {
    distancePx <= radiusPx + 6.0 -> 3
    distancePx <= 90.0 -> 2
    distancePx <= 170.0 -> 1
    else -> 0
}

internal enum class StudyExploreParticleKind { EMOJI, MEANING, TEXT }

internal data class StudyExploreParticle(
    val text: String,
    val kind: StudyExploreParticleKind,
    val dx: Double,
    val dy: Double,
)

internal const val STUDY_EXPLORE_SPIRAL_START_PX = 12.0
internal const val STUDY_EXPLORE_SPIRAL_GROWTH_PX = 8.0
internal const val STUDY_EXPLORE_GOLDEN_ANGLE = 2.399963229728653

internal fun studyExploreInfoPieces(dot: StudyExploreDot): List<Pair<String, StudyExploreParticleKind>> = buildList {
    if (dot.kind == StudyExploreDotKind.WORD) {
        dot.emojis.forEach { add(it to StudyExploreParticleKind.EMOJI) }
    }
    if (dot.hint.isNotBlank()) {
        dot.hint.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            .forEach { add(it to StudyExploreParticleKind.MEANING) }
    }
}

internal fun studyExploreParticles(dot: StudyExploreDot): List<StudyExploreParticle> {
    val pieces = studyExploreInfoPieces(dot) + listOf(dot.text to StudyExploreParticleKind.TEXT)
    val start = dot.sizePx / 2.0 + STUDY_EXPLORE_SPIRAL_START_PX
    return pieces.mapIndexed { index, (text, kind) ->
        val angle = index * STUDY_EXPLORE_GOLDEN_ANGLE
        val radius = start + STUDY_EXPLORE_SPIRAL_GROWTH_PX * sqrt((index + 1).toDouble())
        StudyExploreParticle(text, kind, cos(angle) * radius, sin(angle) * radius)
    }
}

internal fun studyExploreRevealProgress(distancePx: Double, radiusPx: Double): Double {
    val near = radiusPx + 6.0
    val far = 170.0
    return when {
        distancePx >= far -> 0.0
        distancePx <= near -> 1.0
        else -> ((far - distancePx) / (far - near)).coerceIn(0.0, 1.0)
    }
}

internal fun studyExploreRevealedInfoCount(progress: Double, infoCount: Int): Int =
    if (progress <= 0.0) 0 else ceil(progress * infoCount).toInt().coerceIn(0, infoCount)

internal const val STUDY_EXPLORE_DRIFT_PX = 12.0

internal fun studyExploreParticleFade(progress: Double, index: Int, infoCount: Int): Double =
    if (infoCount <= 0) 0.0 else (progress * infoCount - index).coerceIn(0.0, 1.0)

internal fun studyExploreDriftParticle(particle: StudyExploreParticle, fade: Double): StudyExploreParticle {
    val radius = hypot(particle.dx, particle.dy)
    if (radius <= 0.0) return particle
    val scale = (radius + STUDY_EXPLORE_DRIFT_PX * fade.coerceIn(0.0, 1.0)) / radius
    return particle.copy(dx = particle.dx * scale, dy = particle.dy * scale)
}

internal fun studyExplorePanAxis(fraction: Double, world: Double, viewport: Double): Double =
    if (world <= viewport) (viewport - world) / 2.0
    else 0.0 - fraction.coerceIn(0.0, 1.0) * (world - viewport)

internal fun studyExplorePanOffset(
    pointerFraction: Pair<Double, Double>?,
    worldWidth: Double,
    worldHeight: Double,
    viewportWidth: Double,
    viewportHeight: Double,
): Pair<Double, Double> {
    val fx = pointerFraction?.first ?: 0.5
    val fy = pointerFraction?.second ?: 0.5
    return studyExplorePanAxis(fx, worldWidth, viewportWidth) to
        studyExplorePanAxis(fy, worldHeight, viewportHeight)
}

internal fun studyExploreDotScreenPosition(
    dot: StudyExploreDot,
    worldWidth: Double,
    worldHeight: Double,
    panX: Double,
    panY: Double,
): Pair<Double, Double> = (dot.x * worldWidth + panX) to (dot.y * worldHeight + panY)

internal fun studyExplorePointerOffset(
    clientX: Double,
    clientY: Double,
    left: Double,
    top: Double,
): Pair<Double, Double>? {
    val x = clientX - left
    val y = clientY - top
    if (!x.isFinite() || !y.isFinite()) return null
    return x to y
}

internal fun studyExploreNearestRevealedDot(
    dots: List<StudyExploreDot>,
    pointerPx: Pair<Double, Double>?,
    worldWidth: Double,
    worldHeight: Double,
    panX: Double,
    panY: Double,
): StudyExploreDot? {
    if (pointerPx == null || worldWidth <= 0.0 || worldHeight <= 0.0) return null
    return dots.mapNotNull { dot ->
        val screen = studyExploreDotScreenPosition(dot, worldWidth, worldHeight, panX, panY)
        val distance = hypot(pointerPx.first - screen.first, pointerPx.second - screen.second)
        if (studyExploreRevealLevel(distance, dot.sizePx / 2.0) >= 3) dot to distance else null
    }.minByOrNull { it.second }?.first
}

@Composable
internal fun StudyExploreTab(
    session: StudySessionResponse,
    anyLoading: Boolean,
    strings: UiStrings,
    onSpeak: suspend (String) -> Unit,
) {
    val exploreStrings = strings.chatStudyExplore
    val dots = remember(session.text, session.sentences, session.practiceSentences) {
        buildStudyExploreDots(
            words = studyVocabularyRows(session.sentences),
            phrases = collectExpressPracticeSentences(session),
            emojisFor = { word -> session.wordEmojisFor(word) },
        )
    }
    var exploreElement by remember { mutableStateOf<HTMLElement?>(null) }
    var isFullscreen by remember { mutableStateOf(false) }
    val latestFullscreen by rememberUpdatedState(isFullscreen)
    val latestElement by rememberUpdatedState(exploreElement)
    var fieldElement by remember { mutableStateOf<HTMLElement?>(null) }
    var pointerPx by remember(session.text, dots) { mutableStateOf<Pair<Double, Double>?>(null) }
    var fieldSizePx by remember(session.text, dots) { mutableStateOf<Pair<Double, Double>?>(null) }
    val worldSize = remember(dots.size) { studyExploreWorldSize(dots.size) }
    val worldWidth = worldSize.first
    val worldHeight = worldSize.second
    var panPx by remember(session.text, dots) { mutableStateOf(0.0 to 0.0) }
    var touchStart by remember { mutableStateOf<Triple<Double, Double, Pair<Double, Double>>?>(null) }
    var touchMoved by remember { mutableStateOf(false) }
    var spokenDotIds by remember(session.text, dots) { mutableStateOf(emptySet<String>()) }
    val scope = rememberCoroutineScope()
    val latestOnSpeak by rememberUpdatedState(onSpeak)
    var speechJob by remember { mutableStateOf<Job?>(null) }
    var speechJobDotId by remember { mutableStateOf<String?>(null) }
    val hasPendingWords = session.sentences.any { sentence ->
        sentence.tokens.any { it.status == StudyTokenStatus.PENDING }
    }
    val viewportWidth = fieldSizePx?.first ?: 0.0
    val viewportHeight = fieldSizePx?.second ?: 0.0
    val activeDot = studyExploreNearestRevealedDot(
        dots,
        pointerPx,
        worldWidth,
        worldHeight,
        panPx.first,
        panPx.second,
    )
    fun speakDot(dot: StudyExploreDot) {
        speechJob?.cancel()
        speechJobDotId = dot.id
        speechJob = scope.launch { latestOnSpeak(dot.text) }
    }

    fun clampPan(pan: Pair<Double, Double>): Pair<Double, Double> {
        fun axis(value: Double, world: Double, viewport: Double): Double =
            if (world <= viewport) (viewport - world) / 2.0
            else value.coerceIn(-(world - viewport), 0.0)
        return axis(pan.first, worldWidth, viewportWidth) to axis(pan.second, worldHeight, viewportHeight)
    }

    fun revealDot(dot: StudyExploreDot) {
        val element = fieldElement ?: return
        val rect = element.getBoundingClientRect()
        fieldSizePx = rect.width to rect.height
        val pan = studyExplorePanOffset(dot.x to dot.y, worldWidth, worldHeight, rect.width, rect.height)
        panPx = pan
        pointerPx = studyExploreDotScreenPosition(dot, worldWidth, worldHeight, pan.first, pan.second)
    }

    LaunchedEffect(activeDot?.id) {
        val dot = activeDot
        if (speechJobDotId != dot?.id) {
            speechJob?.takeIf { it.isActive }?.cancel()
            speechJobDotId = null
        }
        if (dot == null || dot.id in spokenDotIds) return@LaunchedEffect
        delay(STUDY_EXPLORE_SPEECH_MS)
        if (dot.id in spokenDotIds) return@LaunchedEffect
        spokenDotIds = spokenDotIds + dot.id
        speakDot(dot)
    }

    DisposableEffect(Unit) {
        val onKey: (Event) -> Unit = { event ->
            val key = event.asDynamic().key as? String
            if ((key == "Escape" || key == "Esc") && latestFullscreen) {
                isFullscreen = false
                exitWatchFullscreen()
            }
        }
        val onFullscreen: (Event) -> Unit = {
            val current = currentFullscreenElement()
            val element = latestElement
            when {
                element != null && current === element -> isFullscreen = true
                latestFullscreen && current == null -> isFullscreen = false
            }
        }
        window.addEventListener("keydown", onKey)
        document.addEventListener("fullscreenchange", onFullscreen)
        document.addEventListener("webkitfullscreenchange", onFullscreen)
        onDispose {
            window.removeEventListener("keydown", onKey)
            document.removeEventListener("fullscreenchange", onFullscreen)
            document.removeEventListener("webkitfullscreenchange", onFullscreen)
            if (latestElement != null && currentFullscreenElement() === latestElement) exitWatchFullscreen()
            stopActiveStudyAudio()
        }
    }

    Div(attrs = {
        classes(Styles.studyExploreShell)
        if (isFullscreen) classes(Styles.studyExploreFullscreen)
        ref { element ->
            exploreElement = element
            onDispose { if (exploreElement === element) exploreElement = null }
        }
    }) {
        Div(attrs = { classes(Styles.studyExploreHeader) }) {
            Span(attrs = { classes(Styles.studyExploreTitle) }) { Text(exploreStrings.tab) }
            Button(attrs = {
                classes(Styles.studyExploreIconButton)
                attr("type", "button")
                attr("aria-label", if (isFullscreen) strings.chatWatchExitFullscreen else strings.chatWatchFullscreen)
                attr("aria-pressed", isFullscreen.toString())
                onClick {
                    if (isFullscreen) {
                        isFullscreen = false
                        exitWatchFullscreen()
                    } else {
                        exploreElement?.let(::requestWatchFullscreen)
                    }
                }
            }) { Text(if (isFullscreen) "⤢" else "⛶") }
        }

        when {
            anyLoading || hasPendingWords -> {
                Div(attrs = { classes(Styles.studyPreparingMeanings) }) {
                    MaterialSymbol("progress_activity")
                    Text(strings.chatStudyPreparingMeanings)
                }
            }
            dots.isEmpty() -> {
                Div(attrs = { classes(Styles.studyPreparingMeanings) }) { Text(exploreStrings.empty) }
            }
            else -> {
                Div(attrs = { classes(Styles.studySessionHint) }) { Text(exploreStrings.hint) }
                Div(attrs = { classes(Styles.studyExploreLegend) }) {
                    Span(attrs = {
                        classes(Styles.studyExploreLegendSwatch)
                        style { property("background", "hsl(200, 70%, 62%)") }
                    })
                    Span { Text(exploreStrings.legendWords) }
                    Span(attrs = {
                        classes(Styles.studyExploreLegendSwatch)
                        style { property("background", "#fff") }
                    })
                    Span { Text(exploreStrings.legendPhrases) }
                }
                Div(attrs = {
                    classes(Styles.studyExploreField)
                    ref { element ->
                        fieldElement = element
                        val rect = element.getBoundingClientRect()
                        if (rect.width > 0.0 && rect.height > 0.0) {
                            fieldSizePx = rect.width to rect.height
                            panPx = studyExplorePanOffset(null, worldWidth, worldHeight, rect.width, rect.height)
                        }
                        onDispose { if (fieldElement === element) fieldElement = null }
                    }
                    onMouseMove { event ->
                        val element = event.nativeEvent.currentTarget as? HTMLElement ?: return@onMouseMove
                        val rect = element.getBoundingClientRect()
                        val offset = studyExplorePointerOffset(
                            event.clientX.toDouble(),
                            event.clientY.toDouble(),
                            rect.left,
                            rect.top,
                        ) ?: return@onMouseMove
                        fieldSizePx = rect.width to rect.height
                        val quantized = (round(offset.first / 3.0) * 3.0) to (round(offset.second / 3.0) * 3.0)
                        if (pointerPx != quantized) pointerPx = quantized
                        if (rect.width > 0.0 && rect.height > 0.0) {
                            panPx = studyExplorePanOffset(
                                (quantized.first / rect.width) to (quantized.second / rect.height),
                                worldWidth,
                                worldHeight,
                                rect.width,
                                rect.height,
                            )
                        }
                    }
                    onMouseLeave {
                        pointerPx = null
                        panPx = studyExplorePanOffset(null, worldWidth, worldHeight, viewportWidth, viewportHeight)
                    }
                    onMouseDown { primeStudyAudioPlayback() }
                    onTouchStart { event ->
                        primeStudyAudioPlayback()
                        val touch = event.nativeEvent.asDynamic().touches[0] ?: return@onTouchStart
                        touchStart = Triple(
                            touch.clientX as Double,
                            touch.clientY as Double,
                            panPx,
                        )
                        touchMoved = false
                    }
                    onTouchMove { event ->
                        val start = touchStart ?: return@onTouchMove
                        val touch = event.nativeEvent.asDynamic().touches[0] ?: return@onTouchMove
                        val dx = (touch.clientX as Double) - start.first
                        val dy = (touch.clientY as Double) - start.second
                        if (hypot(dx, dy) > 10.0) touchMoved = true
                        pointerPx = null
                        panPx = clampPan((start.third.first + dx) to (start.third.second + dy))
                    }
                    onTouchEnd { event ->
                        val start = touchStart ?: return@onTouchEnd
                        touchStart = null
                        if (touchMoved) return@onTouchEnd
                        val element = fieldElement ?: return@onTouchEnd
                        val touch = event.nativeEvent.asDynamic().changedTouches[0] ?: return@onTouchEnd
                        val rect = element.getBoundingClientRect()
                        val offset = studyExplorePointerOffset(
                            touch.clientX as Double,
                            touch.clientY as Double,
                            rect.left,
                            rect.top,
                        ) ?: return@onTouchEnd
                        fieldSizePx = rect.width to rect.height
                        pointerPx = offset
                    }
                }) {
                    Div(attrs = {
                        classes(Styles.studyExploreWorld)
                        style {
                            property("width", "${worldWidth}px")
                            property("height", "${worldHeight}px")
                            property("transform", "translate(${panPx.first}px, ${panPx.second}px)")
                        }
                    }) {
                    dots.forEach { dot ->
                        key(dot.id) {
                            val pointer = pointerPx
                            val screen = studyExploreDotScreenPosition(dot, worldWidth, worldHeight, panPx.first, panPx.second)
                            val distance = if (pointer == null) {
                                null
                            } else {
                                hypot(pointer.first - screen.first, pointer.second - screen.second)
                            }
                            val radius = dot.sizePx / 2.0
                            val level = if (distance == null) 0 else studyExploreRevealLevel(distance, radius)
                            val progress = if (distance == null) 0.0 else studyExploreRevealProgress(distance, radius)
                            val particles = studyExploreParticles(dot)
                            val infoCount = particles.count { it.kind != StudyExploreParticleKind.TEXT }
                            val revealedInfo = studyExploreRevealedInfoCount(progress, infoCount)
                            Div(attrs = {
                                style {
                                    property("position", "absolute")
                                    property("left", "${dot.x * 100.0}%")
                                    property("top", "${dot.y * 100.0}%")
                                    property("width", "0")
                                    property("height", "0")
                                }
                            }) {
                                Button(attrs = {
                                    classes(Styles.studyExploreDot)
                                    classes(
                                        if (dot.kind == StudyExploreDotKind.WORD) Styles.studyExploreDotWord
                                        else Styles.studyExploreDotPhrase,
                                    )
                                    if (activeDot?.id == dot.id) classes(Styles.studyExploreDotActive)
                                    attr("type", "button")
                                    attr("aria-label", if (level >= 3) dot.text else exploreStrings.hiddenDot)
                                    style {
                                        property("width", "${dot.sizePx}px")
                                        property("height", "${dot.sizePx}px")
                                        property("--explore-hue", dot.hue.toString())
                                    }
                                    onClick {
                                        primeStudyAudioPlayback()
                                        revealDot(dot)
                                        spokenDotIds = spokenDotIds + dot.id
                                        speakDot(dot)
                                    }
                                    onFocus { revealDot(dot) }
                                    onBlur { pointerPx = null }
                                })
                                particles.forEachIndexed { index, particle ->
                                    val isAnswer = particle.kind == StudyExploreParticleKind.TEXT
                                    val fade = if (isAnswer) 1.0 else studyExploreParticleFade(progress, index, infoCount)
                                    val visible = if (isAnswer) level >= 3 else index < revealedInfo
                                    if (visible) {
                                        val drifted = if (isAnswer) particle else studyExploreDriftParticle(particle, fade)
                                        Span(attrs = {
                                            classes(Styles.studyExploreParticle)
                                            classes(
                                                when (particle.kind) {
                                                    StudyExploreParticleKind.EMOJI -> Styles.studyExploreParticleEmoji
                                                    StudyExploreParticleKind.MEANING -> Styles.studyExploreParticleMeaning
                                                    StudyExploreParticleKind.TEXT -> Styles.studyExploreParticleText
                                                },
                                            )
                                            style {
                                                property("left", "${drifted.dx}px")
                                                property("top", "${drifted.dy}px")
                                                property("opacity", fade.toString())
                                            }
                                        }) { Text(particle.text) }
                                    }
                                }
                            }
                        }
                    }
                    }
                }
            }
        }
    }
}
