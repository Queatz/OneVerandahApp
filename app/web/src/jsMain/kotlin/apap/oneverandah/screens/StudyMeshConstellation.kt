package apap.oneverandah.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import apap.oneverandah.Styles
import apap.oneverandah.api.StudyMeshEngine
import apap.oneverandah.api.StudyMeshNode
import apap.oneverandah.api.StudyMeshRole
import apap.oneverandah.api.StudyMeshWordSource
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.compose.web.attributes.ref
import org.jetbrains.compose.web.dom.Canvas
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.HTMLCanvasElement
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal const val STUDY_MESH_NODE_LIMIT = 64
internal const val STUDY_MESH_LOW_END_NODE_LIMIT = 32
internal const val STUDY_MESH_PULSE_FRAMES = 30
private const val STUDY_MESH_DRIFT_SPEED = 0.011
private const val STUDY_MESH_DRIFT_RADIUS = 0.007

internal fun studyMeshRoleColor(role: StudyMeshRole): String = when (role) {
    StudyMeshRole.TIME -> "#a9d3f0"
    StudyMeshRole.SUBJECT -> "#a9e0be"
    StudyMeshRole.VERB -> "#f2c795"
    StudyMeshRole.OBJECT -> "#d9b7f0"
    StudyMeshRole.PARTICLE -> "#b3c0d8"
    StudyMeshRole.PUNCT -> "#9aa6c0"
}

internal fun studyMeshRoleClass(role: StudyMeshRole): String = when (role) {
    StudyMeshRole.TIME -> Styles.studyMeshRoleTime
    StudyMeshRole.SUBJECT -> Styles.studyMeshRoleSubject
    StudyMeshRole.VERB -> Styles.studyMeshRoleVerb
    StudyMeshRole.OBJECT -> Styles.studyMeshRoleObject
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
    frame: Int,
    pulseAge: Int,
    animated: Boolean,
) {
    context.clearRect(0.0, 0.0, width, height)
    if (nodes.isEmpty()) return
    val scale = (min(width, height) / 220.0).coerceAtLeast(0.5)
    val positions = nodes.mapIndexed { index, node ->
        val driftX = if (animated) sin(frame * STUDY_MESH_DRIFT_SPEED + index) * STUDY_MESH_DRIFT_RADIUS else 0.0
        val driftY = if (animated) cos(frame * STUDY_MESH_DRIFT_SPEED + index * 1.7) * STUDY_MESH_DRIFT_RADIUS else 0.0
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
        val radius = (if (studyText) 5.4 else 3.2) * scale
        context.save()
        context.globalAlpha = if (studyText) 1.0 else 0.55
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
) {
    var canvas by remember { mutableStateOf<HTMLCanvasElement?>(null) }
    var lowEnd by remember { mutableStateOf(false) }
    val reducedMotion = remember { window.matchMedia("(prefers-reduced-motion: reduce)").matches }
    val fpsMonitor = remember { StudyBubblesFpsMonitor() }
    val nodes = remember(engine, lowEnd) {
        engine.constellationNodes(if (lowEnd) STUDY_MESH_LOW_END_NODE_LIMIT else STUDY_MESH_NODE_LIMIT)
    }
    val edges = remember(nodes) { engine.constellationEdges(nodes) }
    val latestActive by rememberUpdatedState(activeWordIds)
    val latestMorph by rememberUpdatedState(morphNonce)
    val redrawKey = if (reducedMotion) activeWordIds else emptyList()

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
                frame = frame,
                pulseAge = frame - pulseStart,
                animated = !reducedMotion,
            )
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

    Canvas(attrs = {
        classes(Styles.studyMeshCanvas)
        attr("aria-label", label)
        attr("role", "img")
        ref { element ->
            canvas = element
            onDispose { if (canvas === element) canvas = null }
        }
    })
}
