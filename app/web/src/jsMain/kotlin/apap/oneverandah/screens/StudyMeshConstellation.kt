package apap.oneverandah.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import apap.oneverandah.Styles
import apap.oneverandah.api.StudyMeshEngine
import apap.oneverandah.api.StudyMeshNode
import apap.oneverandah.api.StudyMeshRole
import apap.oneverandah.api.StudyMeshTweak
import apap.oneverandah.api.StudyMeshWordSource
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.compose.web.attributes.ref
import org.jetbrains.compose.web.dom.Canvas
import org.jetbrains.compose.web.dom.Div
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.Event
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal const val STUDY_MESH_NODE_LIMIT = 64
internal const val STUDY_MESH_LOW_END_NODE_LIMIT = 32
internal const val STUDY_MESH_PULSE_FRAMES = 30
private const val STUDY_MESH_DRIFT_SPEED = 0.011
internal const val STUDY_MESH_DRIFT_RADIUS = 0.007

/** Normalized offset of a node from its resting place; the canvas dot and its star must share it. */
internal fun studyMeshDrift(index: Int, frame: Int, animated: Boolean): Pair<Double, Double> {
    if (!animated) return 0.0 to 0.0
    return sin(frame * STUDY_MESH_DRIFT_SPEED + index) * STUDY_MESH_DRIFT_RADIUS to
        cos(frame * STUDY_MESH_DRIFT_SPEED + index * 1.7) * STUDY_MESH_DRIFT_RADIUS
}

internal fun studyMeshRoleColor(role: StudyMeshRole): String = when (role) {
    StudyMeshRole.TIME -> "#a9d3f0"
    StudyMeshRole.SUBJECT -> "#a9e0be"
    StudyMeshRole.VERB -> "#f2c795"
    StudyMeshRole.OBJECT -> "#d9b7f0"
    StudyMeshRole.MODAL -> "#f0b3c2"
    StudyMeshRole.PARTICLE -> "#b3c0d8"
    StudyMeshRole.PUNCT -> "#9aa6c0"
}

internal fun studyMeshRoleClass(role: StudyMeshRole): String = when (role) {
    StudyMeshRole.TIME -> Styles.studyMeshRoleTime
    StudyMeshRole.SUBJECT -> Styles.studyMeshRoleSubject
    StudyMeshRole.VERB -> Styles.studyMeshRoleVerb
    StudyMeshRole.OBJECT -> Styles.studyMeshRoleObject
    StudyMeshRole.MODAL -> Styles.studyMeshRoleModal
    StudyMeshRole.PARTICLE -> Styles.studyMeshRoleParticle
    StudyMeshRole.PUNCT -> Styles.studyMeshRolePunct
}

/** One constellation frame. Pure apart from the canvas writes, so it can be drawn once for reduced motion. */
internal fun drawStudyMeshConstellationFrame(
    context: CanvasRenderingContext2D,
    width: Double,
    height: Double,
    nodes: List<StudyMeshNode>,
    edges: List<Pair<Int, Int>>,
    activeWordIds: List<String>,
    reachableWordIds: Set<String>,
    frame: Int,
    pulseAge: Int,
    animated: Boolean,
) {
    context.clearRect(0.0, 0.0, width, height)
    if (nodes.isEmpty()) return
    val scale = (min(width, height) / 220.0).coerceAtLeast(0.5)
    val positions = nodes.mapIndexed { index, node ->
        val (driftX, driftY) = studyMeshDrift(index, frame, animated)
        (node.x + driftX) * width to (node.y + driftY) * height
    }
    val activeIndices = activeWordIds.mapNotNull { wordId ->
        nodes.indexOfFirst { it.wordId == wordId }.takeIf { it >= 0 }
    }.distinct()

    context.save()
    context.strokeStyle = "rgba(158, 178, 226, .16)"
    context.lineWidth = 1.0
    edges.forEach { (from, to) ->
        val a = positions.getOrNull(from) ?: return@forEach
        val b = positions.getOrNull(to) ?: return@forEach
        context.beginPath()
        context.moveTo(a.first, a.second)
        context.lineTo(b.first, b.second)
        context.stroke()
    }
    context.restore()

    if (activeIndices.size > 1) {
        context.save()
        context.strokeStyle = "rgba(255, 232, 186, .78)"
        context.lineWidth = 1.6 * scale
        context.asDynamic().setLineDash(arrayOf(6.0 * scale, 5.0 * scale))
        context.asDynamic().lineDashOffset = if (animated) -(frame % 1000) * 0.6 * scale else 0.0
        context.beginPath()
        activeIndices.forEachIndexed { order, index ->
            val point = positions[index]
            if (order == 0) context.moveTo(point.first, point.second) else context.lineTo(point.first, point.second)
        }
        context.stroke()
        context.restore()
    }

    nodes.forEachIndexed { index, node ->
        val point = positions[index]
        val studyText = node.source == StudyMeshWordSource.STUDY_TEXT
        val active = index in activeIndices
        val reachable = node.wordId in reachableWordIds
        val radius = (if (studyText) 5.4 else 3.2) * scale
        context.save()
        context.globalAlpha = when {
            !reachable -> 0.22
            studyText -> 1.0
            else -> 0.55
        }
        context.fillStyle = studyMeshRoleColor(node.role)
        if (active) {
            context.shadowColor = studyMeshRoleColor(node.role)
            context.shadowBlur = 14.0 * scale
        }
        context.beginPath()
        context.arc(point.first, point.second, radius, 0.0, kotlin.math.PI * 2)
        context.fill()
        context.restore()

        if (active && animated && pulseAge in 0 until STUDY_MESH_PULSE_FRAMES) {
            val progress = pulseAge.toDouble() / STUDY_MESH_PULSE_FRAMES
            context.save()
            context.globalAlpha = 1.0 - progress
            context.strokeStyle = studyMeshRoleColor(node.role)
            context.lineWidth = 1.4 * scale
            context.beginPath()
            context.arc(point.first, point.second, radius + progress * 16.0 * scale, 0.0, kotlin.math.PI * 2)
            context.stroke()
            context.restore()
        }

        context.save()
        context.globalAlpha = when {
            !reachable -> 0.28
            active -> 0.95
            studyText -> 0.66
            else -> 0.5
        }
        context.fillStyle = "#e6ecf8"
        context.font = "${(10.5 * scale).coerceAtLeast(9.0)}px system-ui, sans-serif"
        context.asDynamic().textAlign = "center"
        context.asDynamic().textBaseline = "top"
        context.fillText(node.surface, point.first, point.second + radius + 3.0 * scale, width / 3.0)
        context.restore()
    }
}

@Composable
internal fun StudyMeshConstellation(
    engine: StudyMeshEngine,
    activeWordIds: List<String>,
    morphNonce: Int,
    label: String,
    tweaksByWordId: Map<String, StudyMeshTweak>,
    previewCode: String?,
    onApply: (StudyMeshTweak) -> Unit,
    onPreview: (String) -> Unit,
    onPreviewEnd: (String) -> Unit,
) {
    var canvas by remember { mutableStateOf<HTMLCanvasElement?>(null) }
    // Plain map, not snapshot state: the frame loop reads it without provoking recomposition.
    val starElements = remember { mutableMapOf<String, HTMLElement>() }
    var lowEnd by remember { mutableStateOf(false) }
    val reducedMotion = remember { window.matchMedia("(prefers-reduced-motion: reduce)").matches }
    val fpsMonitor = remember { StudyBubblesFpsMonitor() }
    val nodes = remember(engine, lowEnd) {
        engine.constellationNodes(if (lowEnd) STUDY_MESH_LOW_END_NODE_LIMIT else STUDY_MESH_NODE_LIMIT)
    }
    val edges = remember(nodes) { engine.constellationEdges(nodes) }
    val reachableWordIds = tweaksByWordId.keys
    val latestActive by rememberUpdatedState(activeWordIds)
    val latestMorph by rememberUpdatedState(morphNonce)
    val latestReachable by rememberUpdatedState(reachableWordIds)
    val redrawKey = if (reducedMotion) activeWordIds + reachableWordIds.sorted() else emptyList()

    DisposableEffect(canvas, nodes, edges, reducedMotion, redrawKey) {
        val element = canvas ?: return@DisposableEffect onDispose { }
        val context = element.getContext("2d") as? CanvasRenderingContext2D ?: return@DisposableEffect onDispose { }
        var active = true
        var rafId = 0
        var frame = 0
        var pulseStart = -STUDY_MESH_PULSE_FRAMES
        var seenMorph = latestMorph

        fun paint() {
            val bounds = element.getBoundingClientRect()
            val width = bounds.width.toInt().coerceAtLeast(1)
            val height = bounds.height.toInt().coerceAtLeast(1)
            if (element.width != width) element.width = width
            if (element.height != height) element.height = height
            if (latestMorph != seenMorph) {
                seenMorph = latestMorph
                pulseStart = frame
            }
            drawStudyMeshConstellationFrame(
                context = context,
                width = width.toDouble(),
                height = height.toDouble(),
                nodes = nodes,
                edges = edges,
                activeWordIds = latestActive,
                reachableWordIds = latestReachable,
                frame = frame,
                pulseAge = frame - pulseStart,
                animated = !reducedMotion,
            )
            nodes.forEachIndexed { index, node ->
                val star = starElements[node.wordId] ?: return@forEachIndexed
                val (driftX, driftY) = studyMeshDrift(index, frame, !reducedMotion)
                star.style.setProperty(
                    "transform",
                    "translate(-50%, -50%) translate(${driftX * width}px, ${driftY * height}px)",
                )
            }
            frame++
        }

        fun tick(nowMs: Double) {
            if (!active) return
            if (fpsMonitor.sample(nowMs)) lowEnd = true
            val bounds = element.getBoundingClientRect()
            val onScreen = bounds.bottom > 0.0 && bounds.top < window.innerHeight.toDouble()
            if (onScreen && document.asDynamic().hidden != true) paint()
            if (active) rafId = window.requestAnimationFrame(::tick)
        }

        if (reducedMotion) {
            paint()
        } else {
            rafId = window.requestAnimationFrame(::tick)
        }
        onDispose {
            active = false
            window.cancelAnimationFrame(rafId)
        }
    }

    Div(attrs = {
        classes(Styles.studyMeshSky)
        attr("role", "group")
        attr("aria-label", label)
    }) {
        Canvas(attrs = {
            classes(Styles.studyMeshCanvas)
            attr("aria-hidden", "true")
            ref { element ->
                canvas = element
                onDispose { if (canvas === element) canvas = null }
            }
        })
        // Inert stars first so a reachable star wins any overlap by DOM order alone.
        nodes.forEach { node ->
            if (node.wordId in tweaksByWordId) return@forEach
            key(node.wordId) {
                MeshStar(
                    node, engine.word(node.wordId)?.gloss, null, previewCode,
                    starElements, onApply, onPreview, onPreviewEnd,
                )
            }
        }
        nodes.forEach { node ->
            val tweak = tweaksByWordId[node.wordId] ?: return@forEach
            key(node.wordId) {
                MeshStar(
                    node, engine.word(node.wordId)?.gloss, tweak, previewCode,
                    starElements, onApply, onPreview, onPreviewEnd,
                )
            }
        }
    }
}

@Composable
private fun MeshStar(
    node: StudyMeshNode,
    gloss: String?,
    tweak: StudyMeshTweak?,
    previewCode: String?,
    starElements: MutableMap<String, HTMLElement>,
    onApply: (StudyMeshTweak) -> Unit,
    onPreview: (String) -> Unit,
    onPreviewEnd: (String) -> Unit,
) {
    var held by remember(tweak?.code) { mutableStateOf(false) }
    Div(attrs = {
        classes(Styles.studyMeshStar)
        classes(studyMeshRoleClass(node.role))
        if (tweak == null) classes(Styles.studyMeshStarInert)
        if (tweak != null && previewCode == tweak.code) classes(Styles.studyMeshStarPreview)
        attr("role", "button")
        attr("data-word-id", node.wordId)
        attr("aria-label", if (gloss.isNullOrBlank()) node.surface else "${node.surface}: $gloss")
        if (tweak == null) {
            attr("aria-disabled", "true")
            attr("tabindex", "-1")
            ref { element ->
                starElements[node.wordId] = element
                onDispose { if (starElements[node.wordId] === element) starElements.remove(node.wordId) }
            }
        } else {
            attr("tabindex", "0")
            attr("aria-pressed", tweak.selected.toString())
        }
        style {
            property("left", "${node.x * 100}%")
            property("top", "${node.y * 100}%")
            property("transform", "translate(-50%, -50%)")
        }
        if (tweak != null) {
            val code = tweak.code
            ref { element ->
                starElements[node.wordId] = element
                var timer = 0
                val onDown: (Event) -> Unit = {
                    held = false
                    timer = window.setTimeout({
                        held = true
                        onPreview(code)
                    }, STUDY_MESH_LONG_PRESS_MS)
                }
                val onUp: (Event) -> Unit = {
                    window.clearTimeout(timer)
                    onPreviewEnd(code)
                }
                // Touch fires a compatibility mouseenter after pointerup, which would strand a preview.
                val onEnter: (Event) -> Unit = { event ->
                    if (event.asDynamic().pointerType != "touch") onPreview(code)
                }
                val onLeave: (Event) -> Unit = { event ->
                    window.clearTimeout(timer)
                    if (event.asDynamic().pointerType != "touch") onPreviewEnd(code)
                }
                element.addEventListener("pointerdown", onDown)
                element.addEventListener("pointerup", onUp)
                element.addEventListener("pointercancel", onUp)
                element.addEventListener("pointerenter", onEnter)
                element.addEventListener("pointerleave", onLeave)
                onDispose {
                    if (starElements[node.wordId] === element) starElements.remove(node.wordId)
                    window.clearTimeout(timer)
                    element.removeEventListener("pointerdown", onDown)
                    element.removeEventListener("pointerup", onUp)
                    element.removeEventListener("pointercancel", onUp)
                    element.removeEventListener("pointerenter", onEnter)
                    element.removeEventListener("pointerleave", onLeave)
                }
            }
            onClick {
                if (held) held = false else onApply(tweak)
            }
            onKeyDown { event ->
                val key = event.asDynamic().key as? String
                if (key == "Enter" || key == " ") {
                    event.preventDefault()
                    onApply(tweak)
                }
            }
        }
    })
}
