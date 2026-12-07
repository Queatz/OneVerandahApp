package apap.oneverandah.screens

import apap.oneverandah.api.StudyGarden
import apap.oneverandah.api.StudyGardenFeature
import apap.oneverandah.api.StudyGardenFeatureKind
import apap.oneverandah.api.StudyGardenPoint
import apap.oneverandah.api.StudyGardenTholos
import org.w3c.dom.CanvasRenderingContext2D
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

internal data class StudyGardenClusterDecoration(
    val emoji: String,
    val x: Float,
    val y: Float,
    val scale: Float,
)

internal const val STUDY_GARDEN_ORBIT_EMOJI_SIZE = 32.0
internal const val STUDY_GARDEN_EMOJI_REFERENCE_SIZE = 720.0

internal fun studyGardenCanvasEmojiSize(size: Double, width: Double, height: Double): Double =
    size * min(width, height).coerceAtLeast(1.0) / STUDY_GARDEN_EMOJI_REFERENCE_SIZE

internal fun studyGardenOrbitEmojiPosition(
    tholos: StudyGardenTholos,
    emojiIndex: Int,
    frame: Int,
): StudyGardenPoint {
    return studyGardenEmojiMotionPosition(tholos, emojiIndex, frame, progress = 1f)
}

internal fun studyGardenSignatureCluster(tholos: StudyGardenTholos): List<StudyGardenClusterDecoration> {
    val offset = (tholos.id.fold(0) { total, char -> total * 31 + char.code } and 0x7fffffff) % 360
    val decorations = mutableListOf<StudyGardenClusterDecoration>()
    repeat(9) { index ->
        val angle = (offset + index * 40) * (PI.toFloat() / 180f)
        val radius = 0.045f + (index % 3) * 0.012f
        val emoji = STUDY_GARDEN_CLUSTER_EMOJIS[(offset / 7 + index * 3 + tholos.id.length * 5) % STUDY_GARDEN_CLUSTER_EMOJIS.size]
        decorations += StudyGardenClusterDecoration(
            emoji = emoji,
            x = (tholos.x + cos(angle) * radius).coerceIn(0.025f, 0.975f),
            y = (tholos.y + sin(angle) * radius * 0.78f).coerceIn(0.025f, 0.975f),
            scale = if (index < 3) 0.96f else 0.66f + (index % 2) * 0.12f,
        )
    }
    return decorations
}

internal fun drawStudyGardenFrame(
    context: CanvasRenderingContext2D,
    width: Double,
    height: Double,
    garden: StudyGarden,
    state: StudyGardenGameState,
    player: StudyGardenPlayer,
    camera: StudyGardenCamera,
    frame: Int,
    emojiFlightStartFrame: Int,
) {
    val layout = garden.layout ?: return
    val w = width.toFloat()
    val h = height.toFloat()
    context.clearRect(0.0, 0.0, width, height)
    context.fillStyle = "#101d1c"
    context.fillRect(0.0, 0.0, width, height)
    drawWorld(context, garden, state, player, camera, w, h, frame, emojiFlightStartFrame)
    context.save()
    context.asDynamic().setTransform(1, 0, 0, 1, 0, 0)
    drawWeather(context, garden.index, layout.palette.fog, width, height, frame, camera)
    context.restore()
    val fog = context.createRadialGradient(width * 0.5, height * 0.47, height * 0.08, width * 0.5, height * 0.47, height * 0.82)
    fog.addColorStop(0.0, "rgba(210, 220, 207, 0.015)")
    fog.addColorStop(0.62, "rgba(188, 206, 195, 0.08)")
    fog.addColorStop(1.0, "rgba(169, 181, 176, 0.32)")
    context.fillStyle = fog
    context.fillRect(0.0, 0.0, width, height)
}

private fun drawWorld(
    context: CanvasRenderingContext2D,
    garden: StudyGarden,
    state: StudyGardenGameState,
    player: StudyGardenPlayer,
    camera: StudyGardenCamera,
    width: Float,
    height: Float,
    frame: Int,
    emojiFlightStartFrame: Int,
) {
    val layout = garden.layout ?: return
    context.save()
    context.translate(
        (width * 0.5f - camera.x * width * camera.zoom).toDouble(),
        (height * 0.5f - camera.y * height * camera.zoom).toDouble(),
    )
    context.scale(camera.zoom.toDouble(), camera.zoom.toDouble())
    val ground = context.createLinearGradient(0.0, 0.0, width.toDouble(), height.toDouble())
    ground.addColorStop(0.0, layout.palette.ground)
    ground.addColorStop(1.0, "#172b27")
    context.fillStyle = ground
    context.fillRect(0.0, 0.0, width.toDouble(), height.toDouble())
    drawGroundTexture(context, garden.index, width, height, camera)
    drawPaths(context, layout.paths, width, height, layout.palette.path, camera)
    drawPonds(context, layout.ponds, width, height, frame, camera)
    drawBridges(context, layout.bridges, width, height, camera)

    layout.features.sortedBy { it.y }.forEachIndexed { index, feature ->
        val position = gardenFeaturePosition(feature, frame, index)
        if (studyGardenPointVisible(position, camera, width, height, paddingPixels = 42f * feature.scale)) {
            drawGardenFeature(context, feature, position, width, height, frame, index)
        }
    }
    garden.tholoi.forEach { tholos ->
        studyGardenSignatureCluster(tholos).forEach decorationLoop@{ decoration ->
            if (!studyGardenPointVisible(
                    StudyGardenPoint(decoration.x, decoration.y), camera, width, height, paddingPixels = 30f,
                )
            ) return@decorationLoop
            drawEmoji(
                context,
                decoration.emoji,
                decoration.x * width,
                decoration.y * height,
                17.0 * decoration.scale,
                alpha = 0.82,
                shadow = "rgba(19, 32, 25, .55)",
            )
        }
    }
    garden.tholoi.sortedBy { it.y }.forEach { tholos ->
        val active = state.activeTholosId == tholos.id
        if (active || studyGardenPointVisible(StudyGardenPoint(tholos.x, tholos.y), camera, width, height, 220f)) {
            drawTholos(context, tholos, state, width, height, frame, emojiFlightStartFrame, camera)
        }
    }
    drawPlayer(context, player, width, height, frame)
    context.restore()
}

private fun drawGroundTexture(
    context: CanvasRenderingContext2D,
    gardenIndex: Int,
    width: Float,
    height: Float,
    camera: StudyGardenCamera,
) {
    context.save()
    repeat(240) { index ->
        val seed = (index * 7919 + gardenIndex * 104729) and 0x7fffffff
        val x = ((seed * 0.000123f) % 1f) * width
        val y = (((seed / 17) * 0.000319f) % 1f) * height
        if (!studyGardenPointVisible(StudyGardenPoint(x / width, y / height), camera, width, height, 4f)) return@repeat
        val radius = 1.0 + (index % 4) * 0.55
        context.globalAlpha = 0.035 + (index % 5) * 0.008
        context.beginPath()
        context.ellipse(
            x.toDouble(), y.toDouble(), radius * 1.8, radius, ((index % 7) - 3) * 0.12,
            0.0, PI * 2,
        )
        context.fillStyle = if (index % 3 == 0) "#d8d1a2" else "#081a16"
        context.fill()
    }
    repeat(26) { index ->
        val x = ((index * 0.137f + gardenIndex * 0.071f) % 1f) * width
        val y = ((index * 0.291f + gardenIndex * 0.043f) % 1f) * height
        if (!studyGardenPointVisible(StudyGardenPoint(x / width, y / height), camera, width, height, 20f)) return@repeat
        context.globalAlpha = 0.08
        context.beginPath()
        context.ellipse(x.toDouble(), y.toDouble(), 18.0, 8.0, index * 0.4, 0.0, PI * 2)
        context.fillStyle = if (index % 2 == 0) "#8a9b70" else "#142a22"
        context.fill()
    }
    context.globalAlpha = 1.0
    context.restore()
}

private fun drawPaths(
    context: CanvasRenderingContext2D,
    paths: List<apap.oneverandah.api.StudyGardenPath>,
    width: Float,
    height: Float,
    pathColor: String,
    camera: StudyGardenCamera,
) {
    paths.forEach { path ->
        if (path.points.size < 2) return@forEach
        if (!studyGardenBoundsVisible(path.points, camera, width, height, path.width * min(width, height) * 2f)) {
            return@forEach
        }
        context.save()
        context.beginPath()
        context.asDynamic().lineCap = "round"
        context.asDynamic().lineJoin = "round"
        context.moveTo((path.points.first().x * width).toDouble(), (path.points.first().y * height).toDouble())
        path.points.zipWithNext().forEach { (from, to) ->
            val middleX = (from.x + to.x) * width * 0.5f
            val middleY = (from.y + to.y) * height * 0.5f
            context.quadraticCurveTo((from.x * width).toDouble(), (from.y * height).toDouble(), middleX.toDouble(), middleY.toDouble())
        }
        val last = path.points.last()
        context.lineTo((last.x * width).toDouble(), (last.y * height).toDouble())
        context.lineWidth = (path.width * min(width, height) * 1.9f).toDouble()
        context.strokeStyle = "rgba(12, 21, 18, .46)"
        context.stroke()
        context.lineWidth = (path.width * min(width, height)).toDouble()
        context.strokeStyle = pathColor
        context.stroke()
        context.lineWidth = max(path.width * min(width, height) * 0.15f, 1.5f).toDouble()
        context.strokeStyle = "rgba(230, 222, 187, .26)"
        context.stroke()
        context.restore()
    }
}

private fun drawPonds(
    context: CanvasRenderingContext2D,
    ponds: List<apap.oneverandah.api.StudyGardenPond>,
    width: Float,
    height: Float,
    frame: Int,
    camera: StudyGardenCamera,
) {
    ponds.forEachIndexed { pondIndex, pond ->
        val radius = pond.radius * min(width, height)
        if (!studyGardenPointVisible(
                StudyGardenPoint(pond.x, pond.y), camera, width, height, paddingPixels = radius * 1.3f + 24f,
            )
        ) return@forEachIndexed
        val x = pond.x * width
        val y = pond.y * height
        context.save()
        context.shadowColor = "rgba(2, 12, 13, .52)"
        context.shadowBlur = 22.0
        context.beginPath()
        context.moveTo((x - radius * 0.88f).toDouble(), (y - radius * 0.2f).toDouble())
        context.bezierCurveTo(
            (x - radius * 1.2f).toDouble(), (y - radius * 0.9f).toDouble(),
            (x - radius * 0.08f).toDouble(), (y - radius * 1.12f).toDouble(),
            (x + radius * 0.35f).toDouble(), (y - radius * 0.83f).toDouble(),
        )
        context.bezierCurveTo(
            (x + radius * 1.14f).toDouble(), (y - radius * 0.79f).toDouble(),
            (x + radius * 1.18f).toDouble(), (y + radius * 0.27f).toDouble(),
            (x + radius * 0.62f).toDouble(), (y + radius * 0.77f).toDouble(),
        )
        context.bezierCurveTo(
            (x + radius * 0.13f).toDouble(), (y + radius * 1.18f).toDouble(),
            (x - radius * 1.08f).toDouble(), (y + radius * 0.86f).toDouble(),
            (x - radius * 0.88f).toDouble(), (y - radius * 0.2f).toDouble(),
        )
        context.closePath()
        context.fillStyle = "#18322e"
        context.fill()
        context.shadowBlur = 0.0
        val water = context.createLinearGradient(x.toDouble(), (y - radius).toDouble(), (x + radius).toDouble(), (y + radius).toDouble())
        water.addColorStop(0.0, "#78a4a0")
        water.addColorStop(0.32, "#3f7777")
        water.addColorStop(1.0, "#244e59")
        context.fillStyle = water
        context.fill()
        context.lineWidth = 2.5
        context.strokeStyle = "rgba(190, 211, 183, .44)"
        context.stroke()
        repeat(3) { ring ->
            val ripple = ((frame / 5 + pondIndex * 19 + ring * 31) % 100) / 100f
            context.beginPath()
            context.ellipse(
                x + sin(frame / 70.0 + pondIndex) * radius * 0.12,
                y + cos(frame / 80.0 + ring) * radius * 0.12,
                (radius * (0.18f + ripple * 0.24f)).toDouble(),
                (radius * (0.07f + ripple * 0.08f)).toDouble(),
                -0.15, 0.0, PI * 2,
            )
            context.strokeStyle = "rgba(223, 239, 218, ${0.14f + (1f - ripple) * 0.15f})"
            context.lineWidth = 1.4
            context.stroke()
        }
        repeat(2) { lily ->
            val lilyX = x + (lily - 0.5f) * radius * 0.85f
            val lilyY = y + (if (lily == 0) -0.1f else 0.28f) * radius
            context.beginPath()
            context.ellipse(lilyX.toDouble(), lilyY.toDouble(), (radius * 0.14f).toDouble(), (radius * 0.085f).toDouble(), 0.18, 0.0, PI * 2)
            context.fillStyle = "#799879"
            context.fill()
            drawEmoji(context, if (lily == 0) "🪷" else "🌼", lilyX, lilyY - 5f, 16.0, alpha = 0.9)
        }
        context.restore()
    }
}

private fun drawBridges(
    context: CanvasRenderingContext2D,
    bridges: List<apap.oneverandah.api.StudyGardenBridge>,
    width: Float,
    height: Float,
    camera: StudyGardenCamera,
) {
    bridges.forEach { bridge ->
        if (!studyGardenBoundsVisible(
                listOf(bridge.from, bridge.to), camera, width, height,
                paddingPixels = bridge.width * min(width, height) * 2f + 8f,
            )
        ) return@forEach
        val x1 = bridge.from.x * width
        val y1 = bridge.from.y * height
        val x2 = bridge.to.x * width
        val y2 = bridge.to.y * height
        val dx = x2 - x1
        val dy = y2 - y1
        val length = kotlin.math.sqrt(dx * dx + dy * dy)
        if (length <= 0f) return@forEach
        val nx = -dy / length
        val ny = dx / length
        val halfWidth = bridge.width * min(width, height) * 0.56f
        context.save()
        context.beginPath()
        context.moveTo(x1.toDouble(), y1.toDouble())
        context.lineTo(x2.toDouble(), y2.toDouble())
        context.lineWidth = (halfWidth * 2.6f).toDouble()
        context.strokeStyle = "rgba(7, 17, 15, .55)"
        context.asDynamic().lineCap = "round"
        context.stroke()
        context.lineWidth = (halfWidth * 2.0f).toDouble()
        context.strokeStyle = "#523f31"
        context.stroke()
        context.lineWidth = (halfWidth * 1.56f).toDouble()
        context.strokeStyle = "#a88760"
        context.stroke()
        val plankCount = (length / max(halfWidth * 0.7f, 5f)).toInt().coerceIn(3, 18)
        repeat(plankCount + 1) { index ->
            val ratio = index.toFloat() / plankCount
            val x = x1 + dx * ratio
            val y = y1 + dy * ratio
            context.beginPath()
            context.moveTo((x + nx * halfWidth * 0.8f).toDouble(), (y + ny * halfWidth * 0.8f).toDouble())
            context.lineTo((x - nx * halfWidth * 0.8f).toDouble(), (y - ny * halfWidth * 0.8f).toDouble())
            context.lineWidth = max(1.3f, halfWidth * 0.19f).toDouble()
            context.strokeStyle = if (index % 2 == 0) "#d0ad78" else "#795a40"
            context.stroke()
        }
        context.restore()
    }
}

private fun gardenFeaturePosition(feature: StudyGardenFeature, frame: Int, featureIndex: Int): StudyGardenPoint =
    if (feature.kind == StudyGardenFeatureKind.ANIMAL) {
        sampleStudyGardenAnimalRoute(studyGardenAnimalRoute(feature), frame / 240f + featureIndex * 0.27f)
    } else {
        StudyGardenPoint(feature.x, feature.y)
    }

private fun drawGardenFeature(
    context: CanvasRenderingContext2D,
    feature: StudyGardenFeature,
    position: StudyGardenPoint,
    width: Float,
    height: Float,
    frame: Int,
    featureIndex: Int,
) {
    val x = position.x * width
    val y = position.y * height
    when (feature.kind) {
        StudyGardenFeatureKind.TREE -> {
            context.save()
            context.globalAlpha = 0.32
            context.beginPath()
            context.ellipse(x.toDouble(), (y + 15).toDouble(), 22.0 * feature.scale, 8.0 * feature.scale, 0.1, 0.0, PI * 2)
            context.fillStyle = "#081713"
            context.fill()
            context.restore()
            drawEmoji(context, "🪵", x, y + 9f, 22.0 * feature.scale, alpha = 0.96)
            drawEmoji(context, feature.emoji, x, y - 9f, 37.0 * feature.scale, alpha = 0.98)
        }
        StudyGardenFeatureKind.FLOWER, StudyGardenFeatureKind.PLANT -> {
            val bob = sin(frame / 18.0 + featureIndex * 2.3) * 1.6
            drawEmoji(context, "🌿", x, (y + 4f).toDouble(), 20.0 * feature.scale, alpha = 0.78)
            drawEmoji(context, feature.emoji, x, y - 6f + bob.toFloat(), 24.0 * feature.scale, alpha = 0.98)
        }
        StudyGardenFeatureKind.BUG -> {
            val bob = sin(frame / 9.0 + feature.x * 17.0) * 4.0
            drawEmoji(context, feature.emoji, x + cos(frame / 31.0 + featureIndex) * 4.0, y + bob, 20.0 * feature.scale, alpha = 0.92)
        }
        StudyGardenFeatureKind.ANIMAL -> {
            drawEmoji(context, feature.emoji, x, y, 27.0 * feature.scale, alpha = 0.98)
        }
        StudyGardenFeatureKind.LANTERN -> {
            val flicker = 0.48 + (sin(frame / 9.0 + featureIndex) + 1.0) * 0.12
            context.save()
            context.globalAlpha = flicker
            context.beginPath()
            context.arc(x.toDouble(), y.toDouble(), 21.0 * feature.scale, 0.0, PI * 2)
            context.fillStyle = "rgba(255, 195, 99, .35)"
            context.fill()
            context.restore()
            drawEmoji(context, feature.emoji, x, y, 29.0 * feature.scale, alpha = 1.0)
        }
        else -> drawEmoji(context, feature.emoji, x, y, 26.0 * feature.scale, alpha = 0.95)
    }
}

private fun drawTholos(
    context: CanvasRenderingContext2D,
    tholos: StudyGardenTholos,
    state: StudyGardenGameState,
    width: Float,
    height: Float,
    frame: Int,
    emojiFlightStartFrame: Int,
    camera: StudyGardenCamera,
) {
    val x = tholos.x * width
    val y = tholos.y * height
    val needsGlow = studyGardenTholosNeedsGlow(state, tholos.id)
    val pulse = (sin(frame / 17.0 + tholos.x * 8.0) + 1.0) * 0.5
    if (needsGlow) {
        context.save()
        context.globalAlpha = 0.45 + pulse * 0.23
        val light = context.createRadialGradient(x.toDouble(), y.toDouble(), 2.0, x.toDouble(), y.toDouble(), 53.0)
        light.addColorStop(0.0, "rgba(255, 220, 138, .48)")
        light.addColorStop(1.0, "rgba(255, 210, 124, 0)")
        context.fillStyle = light
        context.beginPath()
        context.arc(x.toDouble(), y.toDouble(), 53.0, 0.0, PI * 2)
        context.fill()
        context.restore()
    }
    context.save()
    context.beginPath()
    context.ellipse(x.toDouble(), (y + 13).toDouble(), 34.0, 13.0, 0.0, 0.0, PI * 2)
    context.fillStyle = "rgba(7, 15, 13, .62)"
    context.fill()
    context.beginPath()
    context.ellipse(x.toDouble(), (y + 8).toDouble(), 29.0, 9.5, 0.0, 0.0, PI * 2)
    context.strokeStyle = if (needsGlow) "rgba(255, 225, 160, .82)" else "rgba(156, 169, 148, .48)"
    context.lineWidth = 2.2
    context.stroke()
    drawEmoji(context, "⛩️", x, y - 1f, 43.0, alpha = if (needsGlow) 1.0 else 0.72)
    if (needsGlow) {
        context.globalAlpha = 0.45 + pulse * 0.2
        drawEmoji(context, "✨", x + 24.0, y - 27.0, 13.0, alpha = 1.0)
        context.globalAlpha = 1.0
    }
    context.restore()

    val active = state.activeTholosId == tholos.id
    if (!active && state.stage == StudyGardenStage.DISCOVER && tholos.id in state.discoveredTholosIds) {
        tholos.emojis.take(3).forEachIndexed { index, emoji ->
            val orbitPosition = studyGardenOrbitEmojiPosition(tholos, index, frame)
            if (studyGardenPointVisible(orbitPosition, camera, width, height, paddingPixels = 90f)) {
                val orbitX = orbitPosition.x * width
                val orbitY = orbitPosition.y * height + sin(frame / 10.0 + index) * 3.5
                context.save()
                context.shadowColor = "rgba(255, 228, 172, .78)"
                context.shadowBlur = 12.0
                drawEmoji(context, emoji, orbitX, orbitY, STUDY_GARDEN_ORBIT_EMOJI_SIZE, alpha = 0.95)
                context.restore()
            }
        }
    }
    if (active && state.visibleEmojiCount > 0) {
        val age = (frame - emojiFlightStartFrame).coerceAtLeast(0)
        val flight = (age / STUDY_GARDEN_EMOJI_FLIGHT_FRAMES.toFloat()).coerceIn(0f, 1f)
        val eased = flight * flight * (3f - 2f * flight)
        context.save()
        tholos.emojis.take(state.visibleEmojiCount).forEachIndexed { index, emoji ->
            val isFlying = index == state.visibleEmojiCount - 1 && flight < 1f
            val progress = if (isFlying) eased else 1f
            val position = studyGardenEmojiMotionPosition(tholos, index, frame, progress)
            context.globalAlpha = if (isFlying) 0.62 + progress * 0.38 else 1.0
            context.shadowColor = "rgba(255, 232, 175, .84)"
            context.shadowBlur = if (isFlying) 16.0 else 8.0
            drawEmoji(context, emoji, position.x * width, position.y * height, STUDY_GARDEN_ORBIT_EMOJI_SIZE, alpha = 1.0)
        }
        context.restore()
    }
}

private fun drawPlayer(context: CanvasRenderingContext2D, player: StudyGardenPlayer, width: Float, height: Float, frame: Int) {
    val x = player.x * width
    val y = player.y * height
    val bob = sin(frame / 7.0) * 1.8
    context.save()
    context.beginPath()
    context.ellipse(x.toDouble(), (y + 14).toDouble(), 18.0, 8.0, 0.0, 0.0, PI * 2)
    context.fillStyle = "rgba(7, 14, 12, .48)"
    context.fill()
    drawEmoji(context, "🧑‍🌾", x, y - 2f + bob.toFloat(), 31.0, alpha = 1.0)
    context.restore()
}

private fun drawWeather(
    context: CanvasRenderingContext2D,
    gardenIndex: Int,
    fogColor: String,
    width: Double,
    height: Double,
    frame: Int,
    camera: StudyGardenCamera,
) {
    context.save()
    when (studyGardenWeather(gardenIndex)) {
        StudyGardenWeather.MIST -> {
            studyGardenWeatherScreenPoints(
                camera, width.toFloat(), height.toFloat(), frame, particlesPerTile = 1, seed = gardenIndex + 5,
                driftXPerFrame = 0.000035f, swayY = 0.0008f, paddingPixels = (width * 0.35).toFloat(),
            ).forEach { point ->
                val x = point.x.toDouble()
                val y = point.y.toDouble()
                context.globalAlpha = 0.075
                context.beginPath()
                context.ellipse(x, y, width * 0.34, height * 0.055, 0.0, 0.0, PI * 2)
                context.fillStyle = fogColor
                context.fill()
            }
        }
        StudyGardenWeather.WIND -> {
            studyGardenWeatherScreenPoints(
                camera, width.toFloat(), height.toFloat(), frame, particlesPerTile = 3, seed = gardenIndex + 35,
                driftXPerFrame = 0.00018f, swayY = 0.0012f, paddingPixels = 50f,
            ).forEach { point ->
                val x = point.x.toDouble()
                val y = point.y.toDouble()
                context.globalAlpha = 0.24
                context.beginPath()
                context.moveTo(x, y)
                context.quadraticCurveTo(x + 15.0, y - 5.0, x + 38.0, y + 1.0)
                context.strokeStyle = "rgba(218, 227, 205, .64)"
                context.lineWidth = 1.2
                context.stroke()
            }
        }
        StudyGardenWeather.CLOUDS -> {
            studyGardenWeatherScreenPoints(
                camera, width.toFloat(), height.toFloat(), frame, particlesPerTile = 1, seed = gardenIndex + 7,
                driftXPerFrame = 0.000055f, swayY = 0.00035f, paddingPixels = 110f,
            ).forEach { point ->
                val x = point.x.toDouble()
                val y = point.y.toDouble()
                context.globalAlpha = 0.13
                context.beginPath()
                context.ellipse(x, y, 76.0, 19.0, 0.0, 0.0, PI * 2)
                context.ellipse(x + 24.0, y - 8.0, 42.0, 23.0, 0.0, 0.0, PI * 2)
                context.fillStyle = "#d3d9d3"
                context.fill()
            }
        }
        StudyGardenWeather.DRIZZLE, StudyGardenWeather.RAIN -> {
            val isRain = studyGardenWeather(gardenIndex) == StudyGardenWeather.RAIN
            studyGardenWeatherScreenPoints(
                camera, width.toFloat(), height.toFloat(), frame, particlesPerTile = if (isRain) 7 else 4,
                seed = gardenIndex + 54,
                driftXPerFrame = if (isRain) 0.00024f else 0.00015f,
                driftYPerFrame = if (isRain) 0.00042f else 0.00026f,
                paddingPixels = 25f,
            ).forEach { point ->
                val x = point.x.toDouble()
                val y = point.y.toDouble()
                context.globalAlpha = if (isRain) 0.26 else 0.18
                context.beginPath()
                context.moveTo(x, y)
                context.lineTo(x - 5.0, y + if (isRain) 16.0 else 10.0)
                context.strokeStyle = "#c2d6d5"
                context.lineWidth = if (isRain) 1.4 else 1.0
                context.stroke()
            }
        }
        StudyGardenWeather.SNOW -> {
            studyGardenWeatherScreenPoints(
                camera, width.toFloat(), height.toFloat(), frame, particlesPerTile = 5, seed = gardenIndex + 72,
                driftXPerFrame = 0.00009f, driftYPerFrame = 0.00018f,
                swayX = 0.0014f, paddingPixels = 5f,
            ).forEachIndexed { index, point ->
                val x = point.x.toDouble()
                val y = point.y.toDouble()
                context.globalAlpha = 0.38 + (index % 4) * 0.08
                context.beginPath()
                context.arc(x, y, 1.2 + index % 3 * 0.45, 0.0, PI * 2)
                context.fillStyle = "#f1f0e8"
                context.fill()
            }
        }
        StudyGardenWeather.DUST -> {
            studyGardenWeatherScreenPoints(
                camera, width.toFloat(), height.toFloat(), frame, particlesPerTile = 6, seed = gardenIndex + 85,
                driftXPerFrame = 0.00014f, swayY = 0.0018f, paddingPixels = 5f,
            ).forEachIndexed { index, point ->
                val x = point.x.toDouble()
                val y = point.y.toDouble()
                context.globalAlpha = 0.16 + (index % 5) * 0.035
                context.beginPath()
                context.arc(x, y, 1.4 + index % 3 * 0.6, 0.0, PI * 2)
                context.fillStyle = if (index % 3 == 0) "#f0d7a1" else "#d8d9c4"
                context.fill()
            }
        }
    }
    studyGardenWeatherScreenPoints(
        camera, width.toFloat(), height.toFloat(), frame, particlesPerTile = 1, seed = gardenIndex + 127,
        driftXPerFrame = 0.00003f, swayX = 0.001f, swayY = 0.001f, paddingPixels = 5f,
    ).forEachIndexed { index, point ->
        val x = point.x.toDouble()
        val y = point.y.toDouble()
        val pulse = (sin(frame / 14.0 + index * 1.7) + 1.0) * 0.5
        context.globalAlpha = 0.18 + pulse * 0.36
        context.beginPath()
        context.arc(x, y, 1.4 + pulse * 2.2, 0.0, PI * 2)
        context.fillStyle = "#e4f0cd"
        context.fill()
    }
    context.globalAlpha = 1.0
    context.restore()
}

private fun drawEmoji(
    context: CanvasRenderingContext2D,
    emoji: String,
    x: Number,
    y: Number,
    size: Number,
    alpha: Number,
    shadow: String = "rgba(8, 17, 14, .7)",
) {
    context.save()
    context.globalAlpha = alpha.toDouble()
    val fontSize = studyGardenCanvasEmojiSize(size.toDouble(), context.canvas.width.toDouble(), context.canvas.height.toDouble())
    context.font = "${fontSize}px system-ui, sans-serif"
    context.asDynamic().textAlign = "center"
    context.asDynamic().textBaseline = "middle"
    context.shadowColor = shadow
    context.shadowBlur = 7.0
    context.fillText(emoji, x.toDouble(), y.toDouble())
    context.restore()
}

private const val STUDY_GARDEN_EMOJI_FLIGHT_FRAMES = 44
private val STUDY_GARDEN_CLUSTER_EMOJIS = listOf("🌿", "🌸", "🪨", "🍄", "🪷", "🌱", "🦋", "🌼", "🌳", "🐝", "🪴", "🪑")