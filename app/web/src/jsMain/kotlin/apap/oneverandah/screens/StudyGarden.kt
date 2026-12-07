package apap.oneverandah.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import apap.oneverandah.Styles
import apap.oneverandah.api.STUDY_GARDEN_EMOJI_COUNT
import apap.oneverandah.api.STUDY_GARDEN_GRID_SIZE
import apap.oneverandah.api.StudyBuildState
import apap.oneverandah.api.StudyGarden
import apap.oneverandah.api.StudyGardenLayout
import apap.oneverandah.api.StudyGardenPoint
import apap.oneverandah.api.StudyGardenTholos
import apap.oneverandah.api.StudyGardenWorld
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyTokenStatus
import apap.oneverandah.api.isStudyGardenKind
import apap.oneverandah.api.isPlayable
import apap.oneverandah.api.studyGardenIsWalkable
import apap.oneverandah.api.studyPracticePhrases
import apap.oneverandah.i18n.StudyGardenStrings
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.awaitCancellation
import org.jetbrains.compose.web.attributes.ButtonType
import org.jetbrains.compose.web.attributes.type
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Canvas
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.Audio
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.Event
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.sqrt

internal enum class StudyGardenStage { DISCOVER, RECALL }

internal data class StudyGardenGameState(
    val gardenIndex: Int = 0,
    val stage: StudyGardenStage = StudyGardenStage.DISCOVER,
    val discoveredTholosIds: Set<String> = emptySet(),
    val rememberedTholosIds: Set<String> = emptySet(),
    val activeTholosId: String? = null,
    val visibleEmojiCount: Int = 0,
    val phraseRevealed: Boolean = false,
    val questionVisible: Boolean = false,
    val sequenceId: Int = 0,
    val gardenComplete: Boolean = false,
)

internal data class StudyGardenPlayer(val x: Float, val y: Float)

internal data class StudyGardenCamera(
    val x: Float = 0.5f,
    val y: Float = 0.5f,
    val zoom: Float = STUDY_GARDEN_START_ZOOM,
)

internal data class StudyGardenPose(
    val player: StudyGardenPlayer,
    val camera: StudyGardenCamera,
)

internal data class StudyGardenViewport(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
)

internal fun studyGardenPoseAtSpawn(spawn: StudyGardenPoint): StudyGardenPose = StudyGardenPose(
    player = StudyGardenPlayer(spawn.x, spawn.y),
    camera = StudyGardenCamera(x = spawn.x, y = spawn.y),
)

internal fun studyGardenViewport(
    camera: StudyGardenCamera,
    width: Float,
    height: Float,
    paddingPixels: Float = 0f,
): StudyGardenViewport {
    val safeZoom = camera.zoom.coerceAtLeast(0.01f)
    val halfWidth = (0.5f + paddingPixels / width.coerceAtLeast(1f)) / safeZoom
    val halfHeight = (0.5f + paddingPixels / height.coerceAtLeast(1f)) / safeZoom
    return StudyGardenViewport(
        left = camera.x - halfWidth,
        top = camera.y - halfHeight,
        right = camera.x + halfWidth,
        bottom = camera.y + halfHeight,
    )
}

internal fun studyGardenPointVisible(
    point: StudyGardenPoint,
    camera: StudyGardenCamera,
    width: Float,
    height: Float,
    paddingPixels: Float = 0f,
): Boolean {
    val view = studyGardenViewport(camera, width, height, paddingPixels)
    return point.x in view.left..view.right && point.y in view.top..view.bottom
}

internal fun studyGardenBoundsVisible(
    points: List<StudyGardenPoint>,
    camera: StudyGardenCamera,
    width: Float,
    height: Float,
    paddingPixels: Float = 0f,
): Boolean {
    if (points.isEmpty()) return false
    val view = studyGardenViewport(camera, width, height, paddingPixels)
    val minX = points.minOf { it.x }
    val maxX = points.maxOf { it.x }
    val minY = points.minOf { it.y }
    val maxY = points.maxOf { it.y }
    return maxX >= view.left && minX <= view.right && maxY >= view.top && minY <= view.bottom
}

internal fun studyGardenSequenceDelayMillis(step: Int): Long =
    if (step == 0) 0L else STUDY_GARDEN_SEQUENCE_STEP_MS

internal fun studyGardenWeatherScreenPoints(
    camera: StudyGardenCamera,
    width: Float,
    height: Float,
    frame: Int,
    particlesPerTile: Int,
    seed: Int,
    driftXPerFrame: Float = 0f,
    driftYPerFrame: Float = 0f,
    swayX: Float = 0f,
    swayY: Float = 0f,
    paddingPixels: Float = 0f,
): List<StudyGardenPoint> {
    val viewport = studyGardenViewport(camera, width, height, paddingPixels)
    val firstTileX = floor(viewport.left / STUDY_GARDEN_WEATHER_TILE_SIZE).toInt()
    val lastTileX = floor(viewport.right / STUDY_GARDEN_WEATHER_TILE_SIZE).toInt()
    val firstTileY = floor(viewport.top / STUDY_GARDEN_WEATHER_TILE_SIZE).toInt()
    val lastTileY = floor(viewport.bottom / STUDY_GARDEN_WEATHER_TILE_SIZE).toInt()
    val points = mutableListOf<StudyGardenPoint>()
    for (tileY in firstTileY..lastTileY) {
        for (tileX in firstTileX..lastTileX) {
            repeat(particlesPerTile.coerceAtLeast(0)) { index ->
                val particleSeed = seed * 0.1732050808 + index * 1.61803398875
                val phase = frame / 31.0 + particleSeed
                val localX = studyGardenPositiveModulo(
                    (particleSeed * 0.61803398875).toFloat() * STUDY_GARDEN_WEATHER_TILE_SIZE +
                        frame * driftXPerFrame + kotlin.math.sin(phase).toFloat() * swayX,
                    STUDY_GARDEN_WEATHER_TILE_SIZE,
                )
                val localY = studyGardenPositiveModulo(
                    (particleSeed * 0.41421356237).toFloat() * STUDY_GARDEN_WEATHER_TILE_SIZE +
                        frame * driftYPerFrame + kotlin.math.cos(phase).toFloat() * swayY,
                    STUDY_GARDEN_WEATHER_TILE_SIZE,
                )
                val worldPoint = StudyGardenPoint(
                    tileX * STUDY_GARDEN_WEATHER_TILE_SIZE + localX,
                    tileY * STUDY_GARDEN_WEATHER_TILE_SIZE + localY,
                )
                val screenPoint = studyGardenWorldToScreen(worldPoint, camera)
                points += StudyGardenPoint(screenPoint.x * width, screenPoint.y * height)
            }
        }
    }
    return points
}

private fun studyGardenPositiveModulo(value: Float, modulus: Float): Float =
    ((value % modulus) + modulus) % modulus

internal enum class StudyGardenWeather { MIST, WIND, CLOUDS, DRIZZLE, RAIN, SNOW, DUST }

internal fun studyGardenWeather(gardenIndex: Int): StudyGardenWeather =
    StudyGardenWeather.entries[((gardenIndex % StudyGardenWeather.entries.size) + StudyGardenWeather.entries.size) % StudyGardenWeather.entries.size]

internal fun followStudyGardenCamera(
    camera: StudyGardenCamera,
    player: StudyGardenPlayer,
    amount: Float = STUDY_GARDEN_CAMERA_LAG,
): StudyGardenCamera {
    val zoom = camera.zoom + (STUDY_GARDEN_FOLLOW_ZOOM - camera.zoom) * amount
    val edge = (0.5f / zoom).coerceIn(0f, 0.5f)
    return StudyGardenCamera(
        x = (camera.x + (player.x - camera.x) * amount).coerceIn(edge, 1f - edge),
        y = (camera.y + (player.y - camera.y) * amount).coerceIn(edge, 1f - edge),
        zoom = zoom,
    )
}

internal fun studyGardenScreenToWorld(
    screenX: Float,
    screenY: Float,
    camera: StudyGardenCamera,
): StudyGardenPoint = StudyGardenPoint(
    x = (camera.x + (screenX - 0.5f) / camera.zoom).coerceIn(0f, 1f),
    y = (camera.y + (screenY - 0.5f) / camera.zoom).coerceIn(0f, 1f),
)

internal fun studyGardenNormalizePointer(
    clientX: Double,
    clientY: Double,
    left: Double,
    top: Double,
    width: Double,
    height: Double,
): StudyGardenPoint? {
    if (!clientX.isFinite() || !clientY.isFinite() || !left.isFinite() || !top.isFinite() ||
        !width.isFinite() || !height.isFinite() || width <= 0.0 || height <= 0.0
    ) return null
    val x = ((clientX - left) / width).toFloat()
    val y = ((clientY - top) / height).toFloat()
    if (x !in 0f..1f || y !in 0f..1f) return null
    return StudyGardenPoint(x, y)
}

internal fun studyGardenRemainingTholosCount(
    tholoi: List<StudyGardenTholos>,
    state: StudyGardenGameState,
): Int = tholoi.count { tholos ->
    when (state.stage) {
        StudyGardenStage.DISCOVER -> tholos.id !in state.discoveredTholosIds
        StudyGardenStage.RECALL -> tholos.id !in state.rememberedTholosIds
    }
}

internal fun studyGardenTholosNeedsGlow(state: StudyGardenGameState, tholosId: String): Boolean =
    !state.gardenComplete && when (state.stage) {
        StudyGardenStage.DISCOVER -> tholosId !in state.discoveredTholosIds
        StudyGardenStage.RECALL -> tholosId !in state.rememberedTholosIds
    }

internal fun studyGardenWorldToScreen(
    point: StudyGardenPoint,
    camera: StudyGardenCamera,
): StudyGardenPoint = StudyGardenPoint(
    x = 0.5f + (point.x - camera.x) * camera.zoom,
    y = 0.5f + (point.y - camera.y) * camera.zoom,
)

internal const val STUDY_GARDEN_EMOJI_ORBIT_RADIUS = 0.0375f

internal fun studyGardenEmojiMotionPosition(
    tholos: StudyGardenTholos,
    emojiIndex: Int,
    frame: Int,
    progress: Float,
): StudyGardenPoint {
    val phraseSeed = tholos.phrase.fold(0) { total, char -> total * 31 + char.code } and 0x7fffffff
    val phraseAngle = phraseSeed % 360 * (PI / 180.0)
    val angle = phraseAngle + emojiIndex * PI * 2.0 / 3.0 + frame / 168.0
    val radius = STUDY_GARDEN_EMOJI_ORBIT_RADIUS * progress.coerceIn(0f, 1f)
    return StudyGardenPoint(
        x = tholos.x + kotlin.math.cos(angle).toFloat() * radius,
        y = tholos.y + kotlin.math.sin(angle).toFloat() * radius,
    )
}

internal fun studyGardenAnimalRoute(feature: apap.oneverandah.api.StudyGardenFeature): List<StudyGardenPoint> {
    val seed = feature.id.fold(0) { total, char -> total * 31 + char.code } and 0x7fffffff
    val radiusX = 0.018f + (seed % 12) / 1000f
    val radiusY = radiusX * (0.65f + (seed / 13 % 40) / 100f)
    val points = listOf(0f, 1f, 2f, 3f).map { step ->
        val angle = seed.rem(360) * (PI.toFloat() / 180f) + step * PI.toFloat() / 2f
        StudyGardenPoint(
            (feature.x + kotlin.math.cos(angle) * radiusX).coerceIn(0.035f, 0.965f),
            (feature.y + kotlin.math.sin(angle) * radiusY).coerceIn(0.035f, 0.965f),
        )
    }
    return points
}

internal fun sampleStudyGardenAnimalRoute(route: List<StudyGardenPoint>, progress: Float): StudyGardenPoint {
    if (route.isEmpty()) return StudyGardenPoint(0.5f, 0.5f)
    if (route.size == 1) return route.single()
    val cycle = (progress % route.size).let { if (it < 0f) it + route.size else it }
    val from = route[cycle.toInt()]
    val to = route[(cycle.toInt() + 1) % route.size]
    val fraction = cycle - cycle.toInt()
    return StudyGardenPoint(from.x + (to.x - from.x) * fraction, from.y + (to.y - from.y) * fraction)
}

internal fun beginStudyGardenVisit(
    state: StudyGardenGameState,
    tholos: StudyGardenTholos,
): StudyGardenGameState {
    if (state.activeTholosId != null) return state
    if (state.stage == StudyGardenStage.RECALL && tholos.id in state.rememberedTholosIds) return state
    if (state.gardenComplete) return state
    return state.copy(
        activeTholosId = tholos.id,
        visibleEmojiCount = 0,
        phraseRevealed = false,
        questionVisible = false,
        sequenceId = state.sequenceId + 1,
    )
}

internal fun advanceStudyGardenSequence(
    state: StudyGardenGameState,
): StudyGardenGameState {
    if (state.activeTholosId == null) return state
    if (state.visibleEmojiCount < STUDY_GARDEN_EMOJI_COUNT) {
        return state.copy(visibleEmojiCount = state.visibleEmojiCount + 1)
    }
    return when (state.stage) {
        StudyGardenStage.DISCOVER -> {
            if (state.phraseRevealed) state else state.copy(
                discoveredTholosIds = state.discoveredTholosIds + state.activeTholosId,
                phraseRevealed = true,
            )
        }
        StudyGardenStage.RECALL -> state.copy(questionVisible = true)
    }
}

internal fun finishStudyGardenPhraseReveal(
    state: StudyGardenGameState,
    garden: StudyGarden,
): StudyGardenGameState {
    if (state.activeTholosId == null) return state
    val allDiscovered = garden.tholoi.isNotEmpty() &&
            state.discoveredTholosIds.size >= garden.tholoi.size
    return state.copy(
        stage = if (allDiscovered) StudyGardenStage.RECALL else state.stage,
        activeTholosId = null,
        visibleEmojiCount = 0,
        phraseRevealed = false,
        questionVisible = false,
    )
}

internal fun finishStudyGardenTextVisit(
    state: StudyGardenGameState,
    garden: StudyGarden,
): StudyGardenGameState =
    if (state.stage == StudyGardenStage.DISCOVER && state.phraseRevealed) {
        finishStudyGardenPhraseReveal(state, garden)
    } else {
        state
    }

internal fun confirmStudyGardenRemembered(
    state: StudyGardenGameState,
    garden: StudyGarden,
): StudyGardenGameState {
    val tholosId = state.activeTholosId ?: return state
    if (state.stage != StudyGardenStage.RECALL || !state.questionVisible) return state
    val remembered = state.rememberedTholosIds + tholosId
    if (garden.tholoi.isNotEmpty() && remembered.size >= garden.tholoi.size) {
        return state.copy(
            rememberedTholosIds = remembered,
            activeTholosId = null,
            visibleEmojiCount = 0,
            questionVisible = false,
            gardenComplete = true,
        )
    }
    return state.copy(
        rememberedTholosIds = remembered,
        activeTholosId = null,
        visibleEmojiCount = 0,
        questionVisible = false,
    )
}

internal fun studyGardenTextEmojiCount(
    isCurrentGarden: Boolean,
    tholosId: String,
    state: StudyGardenGameState,
): Int {
    if (!isCurrentGarden) return 0
    if (state.activeTholosId == tholosId) return state.visibleEmojiCount
    return if (state.stage == StudyGardenStage.DISCOVER && tholosId in state.discoveredTholosIds) {
        STUDY_GARDEN_EMOJI_COUNT
    } else {
        0
    }
}

internal fun studyGardenTextGardenIsComplete(gardenIndex: Int, state: StudyGardenGameState): Boolean =
    gardenIndex < state.gardenIndex || (gardenIndex == state.gardenIndex && state.gardenComplete)

internal fun advanceStudyGardenTextCompletion(
    state: StudyGardenGameState,
    nextGardenPlayable: Boolean,
): StudyGardenGameState =
    if (state.gardenComplete && nextGardenPlayable) continueStudyGarden(state) else state

internal fun continueStudyGarden(state: StudyGardenGameState): StudyGardenGameState =
    StudyGardenGameState(gardenIndex = state.gardenIndex + 1)

internal fun restartStudyGardenJourney(): StudyGardenGameState = StudyGardenGameState()

internal fun moveStudyGardenPlayer(
    layout: StudyGardenLayout,
    player: StudyGardenPlayer,
    deltaX: Float,
    deltaY: Float,
): StudyGardenPlayer {
    val targetX = (player.x + deltaX).coerceIn(0f, 1f)
    val targetY = (player.y + deltaY).coerceIn(0f, 1f)
    val diagonal = StudyGardenPlayer(targetX, targetY)
    if (studyGardenIsWalkable(layout, diagonal.x, diagonal.y)) return diagonal
    val horizontal = StudyGardenPlayer(targetX, player.y)
    if (deltaX != 0f && studyGardenIsWalkable(layout, horizontal.x, horizontal.y)) return horizontal
    val vertical = StudyGardenPlayer(player.x, targetY)
    if (deltaY != 0f && studyGardenIsWalkable(layout, vertical.x, vertical.y)) return vertical
    return player
}

internal fun findStudyGardenPath(
    layout: StudyGardenLayout,
    start: StudyGardenPoint,
    destination: StudyGardenPoint,
): List<StudyGardenPoint> {
    val side = STUDY_GARDEN_GRID_SIZE
    fun grid(point: StudyGardenPoint): Pair<Int, Int> =
        (point.x.coerceIn(0f, 1f) * (side - 1)).toInt() to
                (point.y.coerceIn(0f, 1f) * (side - 1)).toInt()
    fun point(cell: Pair<Int, Int>) = StudyGardenPoint(cell.first.toFloat() / (side - 1), cell.second.toFloat() / (side - 1))
    fun walkable(cell: Pair<Int, Int>) = studyGardenIsWalkable(layout, cell.first.toFloat() / (side - 1), cell.second.toFloat() / (side - 1))

    val origin = grid(start)
    val goal = grid(destination)
    val queue = ArrayDeque<Pair<Int, Int>>()
    val previous = mutableMapOf<Pair<Int, Int>, Pair<Int, Int>?>()
    queue.addLast(origin)
    previous[origin] = null
    var closest = origin
    var closestDistance = gridDistance(origin, goal)
    while (queue.isNotEmpty()) {
        val current = queue.removeFirst()
        val distance = gridDistance(current, goal)
        if (distance < closestDistance && walkable(current)) {
            closest = current
            closestDistance = distance
        }
        if (current == goal && walkable(current)) {
            closest = current
            break
        }
        listOf(current.first - 1 to current.second, current.first + 1 to current.second,
            current.first to current.second - 1, current.first to current.second + 1).forEach { next ->
            if (next.first !in 0 until side || next.second !in 0 until side || next in previous) return@forEach
            if (walkable(next)) {
                previous[next] = current
                queue.addLast(next)
            }
        }
    }
    if (closest == origin) return listOf(point(origin))
    val cells = mutableListOf<Pair<Int, Int>>()
    var cell: Pair<Int, Int>? = closest
    while (cell != null) {
        cells += cell
        cell = previous[cell]
    }
    return cells.asReversed().map(::point)
}

private fun gridDistance(first: Pair<Int, Int>, second: Pair<Int, Int>): Int =
    abs(first.first - second.first) + abs(first.second - second.second)

@Composable
internal fun StudyGardenTab(
    session: StudySessionResponse,
    world: StudyGardenWorld?,
    buildState: StudyBuildState?,
    strings: StudyGardenStrings,
    onRetry: ((() -> Unit) -> Unit),
    onSpeakPhrase: (String) -> Unit,
) {
    val practicePhrases = remember(session.text, session.sentences, session.practiceSentences) {
        studyPracticePhrases(session)
    }
    var gameState by remember(session.text, session.textLanguageTag) { mutableStateOf(StudyGardenGameState()) }
    var player by remember(session.text, session.textLanguageTag, gameState.gardenIndex) {
        val spawn = world?.gardens?.firstOrNull { it.index == gameState.gardenIndex }?.layout?.spawn
        mutableStateOf(StudyGardenPlayer(spawn?.x ?: 0.5f, spawn?.y ?: 0.5f))
    }
    var camera by remember(session.text, session.textLanguageTag, gameState.gardenIndex) { mutableStateOf(StudyGardenCamera()) }
    var clickPath by remember { mutableStateOf(emptyList<StudyGardenPoint>()) }
    var heldKeys by remember { mutableStateOf(emptySet<String>()) }
    var enteredTholosId by remember(session.text) { mutableStateOf<String?>(null) }
    var musicEnabled by remember(world?.musicUrl) { mutableStateOf(true) }
    var canvas by remember { mutableStateOf<HTMLCanvasElement?>(null) }
    var gardenStageElement by remember { mutableStateOf<HTMLElement?>(null) }
    var isFullscreen by remember { mutableStateOf(false) }
    var retrying by remember { mutableStateOf(false) }
    var stageAnnouncement by remember { mutableStateOf(false) }
    var textOnly by remember(session.text, session.textLanguageTag) { mutableStateOf(false) }
    val garden = world?.gardens?.firstOrNull { it.index == gameState.gardenIndex }
    val playableGarden = garden?.takeIf { it.isPlayable() }
    val layout = garden?.layout
    val activeTholos = garden?.tholoi?.firstOrNull { it.id == gameState.activeTholosId }
    val gardenFailed = buildState?.failed.orEmpty().any { it.kind.isStudyGardenKind() }
    val gardenBuilding = buildState?.status == apap.oneverandah.api.StudyBuildStatus.BUILDING
    val phrasesStillBuilding = session.sentences.isEmpty() || session.sentences.any { sentence ->
        sentence.tokens.any { it.status == StudyTokenStatus.PENDING }
    }
    val nextGarden = world?.gardens?.firstOrNull { it.index == gameState.gardenIndex + 1 }
    val nextGardenPlayable = nextGarden?.isPlayable() == true
    val latestGarden by rememberUpdatedState(playableGarden)
    val latestGameState by rememberUpdatedState(gameState)
    val latestPlayer by rememberUpdatedState(player)
    val latestClickPath by rememberUpdatedState(clickPath)
    val latestHeldKeys by rememberUpdatedState(heldKeys)
    val latestCamera by rememberUpdatedState(camera)
    val latestLayout by rememberUpdatedState(layout)

    LaunchedEffect(gameState.activeTholosId, gameState.sequenceId, gameState.stage, garden?.index) {
        val activeId = gameState.activeTholosId ?: return@LaunchedEffect
        val sequenceId = gameState.sequenceId
        repeat(STUDY_GARDEN_EMOJI_COUNT) { step ->
            delay(studyGardenSequenceDelayMillis(step))
            if (gameState.activeTholosId != activeId || gameState.sequenceId != sequenceId) return@LaunchedEffect
            gameState = advanceStudyGardenSequence(gameState)
            playStudyGardenSound(StudyGardenSound.EMOJI)
        }
        delay(STUDY_GARDEN_SEQUENCE_STEP_MS)
        if (gameState.activeTholosId != activeId || gameState.sequenceId != sequenceId) return@LaunchedEffect
        val sequenceResult = advanceStudyGardenSequence(gameState)
        if (sequenceResult.phraseRevealed) {
            playStudyGardenSound(StudyGardenSound.REVEAL)
            activeTholos?.phrase?.let(onSpeakPhrase)
            gameState = sequenceResult
        } else if (sequenceResult.questionVisible) {
            gameState = sequenceResult
            playStudyGardenSound(StudyGardenSound.QUESTION)
        } else {
            gameState = sequenceResult
        }
    }

    LaunchedEffect(textOnly, gameState.activeTholosId, gameState.phraseRevealed, gameState.stage, gameState.sequenceId, garden?.index) {
        val activeId = gameState.activeTholosId ?: return@LaunchedEffect
        val activeGarden = garden ?: return@LaunchedEffect
        if (!textOnly || gameState.stage != StudyGardenStage.DISCOVER || !gameState.phraseRevealed) {
            return@LaunchedEffect
        }
        val allDiscovered = gameState.discoveredTholosIds.size >= activeGarden.tholoi.size
        if (allDiscovered) delay(STUDY_GARDEN_TEXT_FINAL_PHRASE_HOLD_MS)
        val currentState = latestGameState
        if (currentState.activeTholosId != activeId || !currentState.phraseRevealed || !textOnly) return@LaunchedEffect
        val nextState = finishStudyGardenTextVisit(currentState, activeGarden)
        gameState = nextState
        if (currentState.stage != nextState.stage && nextState.stage == StudyGardenStage.RECALL) {
            layout?.spawn?.let { spawn ->
                val pose = studyGardenPoseAtSpawn(spawn)
                player = pose.player
                camera = pose.camera
                clickPath = emptyList()
                heldKeys = emptySet()
            }
            stageAnnouncement = true
        }
    }

    LaunchedEffect(player, garden?.tholoi, gameState.activeTholosId, gameState.stage, textOnly) {
        if (textOnly) return@LaunchedEffect
        val currentState = gameState
        val activeId = currentState.activeTholosId
        if (activeId != null) {
            val active = garden?.tholoi?.firstOrNull { it.id == activeId }
            if (active != null && distanceSquared(player.x, player.y, active.x, active.y) >
                STUDY_GARDEN_THOLOS_RADIUS * STUDY_GARDEN_THOLOS_RADIUS
            ) {
                val previousStage = currentState.stage
                gameState = finishStudyGardenPhraseReveal(currentState, garden)
                enteredTholosId = null
                if (previousStage == StudyGardenStage.DISCOVER && gameState.stage == StudyGardenStage.RECALL) {
                    stageAnnouncement = true
                }
            }
            return@LaunchedEffect
        }
        val nearby = garden?.tholoi?.firstOrNull { tholos ->
            distanceSquared(player.x, player.y, tholos.x, tholos.y) <= STUDY_GARDEN_THOLOS_RADIUS * STUDY_GARDEN_THOLOS_RADIUS
        }
        if (nearby == null) {
            enteredTholosId = null
        } else if (enteredTholosId != nearby.id && !currentState.gardenComplete) {
            enteredTholosId = nearby.id
            val nextState = beginStudyGardenVisit(currentState, nearby)
            if (nextState.activeTholosId != currentState.activeTholosId) playStudyGardenSound(StudyGardenSound.DISCOVER)
            gameState = nextState
        }
    }

    LaunchedEffect(garden?.index, layout?.spawn) {
        layout?.spawn?.let { spawn -> player = StudyGardenPlayer(spawn.x, spawn.y) }
        camera = StudyGardenCamera()
        enteredTholosId = null
        clickPath = emptyList()
        heldKeys = emptySet()
        stageAnnouncement = false
    }

    DisposableEffect(canvas, garden?.index) {
        val element = canvas ?: return@DisposableEffect onDispose { }
        val onPointerDown: (Event) -> Unit = pointerHandler@{ event ->
            val activeLayout = latestLayout ?: return@pointerHandler
            if (latestGameState.gardenComplete) return@pointerHandler
            val rect = element.getBoundingClientRect()
            val clientX = event.asDynamic().clientX.toString().toDoubleOrNull() ?: return@pointerHandler
            val clientY = event.asDynamic().clientY.toString().toDoubleOrNull() ?: return@pointerHandler
            val screenPoint = studyGardenNormalizePointer(clientX, clientY, rect.left, rect.top, rect.width, rect.height)
                ?: return@pointerHandler
            val destination = studyGardenScreenToWorld(screenPoint.x, screenPoint.y, latestCamera)
            val currentPlayer = latestPlayer
            event.preventDefault()
            playStudyGardenSound(StudyGardenSound.CLICK)
            clickPath = findStudyGardenPath(
                activeLayout,
                StudyGardenPoint(currentPlayer.x, currentPlayer.y),
                destination,
            )
        }
        val onKeyDown: (Event) -> Unit = { event ->
            val target = event.target as? HTMLElement
            val tagName = target?.tagName?.lowercase()
            val editableTarget = tagName in setOf("input", "textarea", "select") ||
                    target?.getAttribute("contenteditable") == "true"
            val key = (event.asDynamic().key as? String)?.lowercase()
            if (!editableTarget && key in STUDY_GARDEN_MOVEMENT_KEYS && latestLayout != null) {
                event.preventDefault()
                if (key !in heldKeys) playStudyGardenSound(StudyGardenSound.CLICK)
                heldKeys = heldKeys + key!!
            }
        }
        val onKeyUp: (Event) -> Unit = { event ->
            val key = (event.asDynamic().key as? String)?.lowercase()
            if (key in STUDY_GARDEN_MOVEMENT_KEYS) heldKeys = heldKeys - key!!
        }
        val onBlur: (Event) -> Unit = { heldKeys = emptySet() }
        window.addEventListener("keydown", onKeyDown)
        window.addEventListener("keyup", onKeyUp)
        window.addEventListener("blur", onBlur)
        element.addEventListener("pointerdown", onPointerDown)
        onDispose {
            window.removeEventListener("keydown", onKeyDown)
            window.removeEventListener("keyup", onKeyUp)
            window.removeEventListener("blur", onBlur)
            element.removeEventListener("pointerdown", onPointerDown)
        }
    }

    DisposableEffect(gardenStageElement) {
        val element = gardenStageElement ?: return@DisposableEffect onDispose { }
        val updateFullscreen: (Event) -> Unit = { isFullscreen = isStudyGardenFullscreen(element) }
        document.addEventListener("fullscreenchange", updateFullscreen)
        document.addEventListener("webkitfullscreenchange", updateFullscreen)
        document.addEventListener("mozfullscreenchange", updateFullscreen)
        document.addEventListener("MSFullscreenChange", updateFullscreen)
        isFullscreen = isStudyGardenFullscreen(element)
        onDispose {
            document.removeEventListener("fullscreenchange", updateFullscreen)
            document.removeEventListener("webkitfullscreenchange", updateFullscreen)
            document.removeEventListener("mozfullscreenchange", updateFullscreen)
            document.removeEventListener("MSFullscreenChange", updateFullscreen)
        }
    }

    LaunchedEffect(stageAnnouncement, gameState.gardenIndex) {
        if (stageAnnouncement) {
            delay(STUDY_GARDEN_STAGE_ANNOUNCEMENT_MS)
            stageAnnouncement = false
        }
    }

    LaunchedEffect(textOnly, gameState.gardenComplete, gameState.gardenIndex, nextGardenPlayable) {
        if (textOnly && gameState.gardenComplete && nextGardenPlayable) {
            playStudyGardenSound(StudyGardenSound.COMPLETE)
            gameState = advanceStudyGardenTextCompletion(gameState, nextGardenPlayable)
        }
    }

    val musicUrl = world?.musicUrl?.takeIf(String::isNotBlank)
    LaunchedEffect(musicUrl, musicEnabled) {
        if (musicUrl == null || !musicEnabled) return@LaunchedEffect
        val audio = Audio(musicUrl).apply {
            loop = true
            volume = STUDY_GARDEN_MUSIC_VOLUME
            preload = "auto"
        }
        runCatching { audio.play() }
        try {
            awaitCancellation()
        } finally {
            audio.pause()
            audio.currentTime = 0.0
        }
    }

    LaunchedEffect(canvas, playableGarden) {
        val element = canvas ?: return@LaunchedEffect
        val context = element.getContext("2d") as? CanvasRenderingContext2D ?: return@LaunchedEffect
        var animationFrame = 0
        var emojiFlightCount = 0
        var emojiFlightStartFrame = 0
        var activeSequenceId = -1
        var loopCamera = camera
        var previousStage = latestGameState.stage
        while (isActive) {
            val activeGarden = latestGarden
            val activeLayout = latestLayout
            if (activeGarden != null && activeLayout != null) {
                val state = latestGameState
                val keys = latestHeldKeys
                val path = latestClickPath
                var nextPlayer = latestPlayer
                val stageReset = previousStage == StudyGardenStage.DISCOVER && state.stage == StudyGardenStage.RECALL
                if (stageReset) {
                    val pose = studyGardenPoseAtSpawn(activeLayout.spawn)
                    nextPlayer = pose.player
                    loopCamera = pose.camera
                    player = nextPlayer
                    camera = loopCamera
                    clickPath = emptyList()
                    heldKeys = emptySet()
                }
                previousStage = state.stage
                if (!state.gardenComplete && !stageReset) {
                    val dx = (if ("d" in keys || "arrowright" in keys) 1f else 0f) -
                            (if ("a" in keys || "arrowleft" in keys) 1f else 0f)
                    val dy = (if ("s" in keys || "arrowdown" in keys) 1f else 0f) -
                            (if ("w" in keys || "arrowup" in keys) 1f else 0f)
                    if (dx != 0f || dy != 0f) {
                        val length = sqrt(dx * dx + dy * dy)
                        nextPlayer = moveStudyGardenPlayer(
                            activeLayout,
                            nextPlayer,
                            dx / length * STUDY_GARDEN_MOVEMENT_STEP,
                            dy / length * STUDY_GARDEN_MOVEMENT_STEP,
                        )
                        clickPath = emptyList()
                    } else if (path.size > 1) {
                        val destination = path[1]
                        val distance = sqrt(distanceSquared(nextPlayer.x, nextPlayer.y, destination.x, destination.y))
                        if (distance <= STUDY_GARDEN_MOVEMENT_STEP) {
                            nextPlayer = StudyGardenPlayer(destination.x, destination.y)
                            clickPath = path.drop(1)
                        } else if (distance > 0f) {
                            val moved = moveStudyGardenPlayer(
                                activeLayout,
                                nextPlayer,
                                (destination.x - nextPlayer.x) / distance * STUDY_GARDEN_MOVEMENT_STEP,
                                (destination.y - nextPlayer.y) / distance * STUDY_GARDEN_MOVEMENT_STEP,
                            )
                            nextPlayer = if (moved == nextPlayer && studyGardenIsWalkable(activeLayout, destination.x, destination.y)) {
                                StudyGardenPlayer(destination.x, destination.y)
                            } else {
                                moved
                            }
                        }
                    }
                }
                if (nextPlayer != latestPlayer) player = nextPlayer
                if (!stageReset) loopCamera = followStudyGardenCamera(loopCamera, nextPlayer)
                camera = loopCamera
                val frameState = latestGameState
                if (frameState.sequenceId != activeSequenceId || frameState.visibleEmojiCount != emojiFlightCount) {
                    activeSequenceId = frameState.sequenceId
                    emojiFlightCount = frameState.visibleEmojiCount
                    emojiFlightStartFrame = animationFrame
                }
                val bounds = element.getBoundingClientRect()
                val canvasWidth = bounds.width.toInt().coerceAtLeast(1)
                val canvasHeight = bounds.height.toInt().coerceAtLeast(1)
                if (element.width != canvasWidth) element.width = canvasWidth
                if (element.height != canvasHeight) element.height = canvasHeight
                drawStudyGardenFrame(
                    context = context,
                    width = element.width.toDouble(),
                    height = element.height.toDouble(),
                    garden = activeGarden,
                    state = frameState,
                    player = nextPlayer,
                    camera = loopCamera,
                    frame = animationFrame,
                    emojiFlightStartFrame = emojiFlightStartFrame,
                )
                animationFrame++
            }
            delay(STUDY_GARDEN_RENDER_FRAME_MS)
        }
    }

    Div(attrs = { classes(Styles.studyGardenShell) }) {
        if (practicePhrases.isEmpty() && !phrasesStillBuilding && session.sentences.isNotEmpty()) {
            Div(attrs = { classes(Styles.studyGardenStatus) }) {
                Span { Text("🌱") }
                P { Text(strings.empty) }
            }
        } else if (playableGarden == null) {
            Div(attrs = { classes(Styles.studyGardenStatus) }) {
                Span { Text(if (gardenFailed) "🌫️" else "🕯️") }
                P { Text(when {
                    gardenFailed -> strings.failed
                    gardenBuilding || session.gardenAttempted || practicePhrases.isEmpty() -> strings.preparing
                    else -> strings.preparing
                }) }
                if (gardenFailed && !gardenBuilding) {
                    Button(attrs = {
                        type(ButtonType.Button)
                        classes(Styles.btnSecondary)
                        if (retrying) attr("disabled", "")
                        onClick {
                            if (!retrying) {
                                retrying = true
                                onRetry { retrying = false }
                            }
                        }
                    }) { Text(if (retrying) strings.preparing else strings.retry) }
                }
            }
        } else {
            Div(attrs = { classes(Styles.studyGardenHeading) }) {
                if (!textOnly) {
                    Div {
                        Span(attrs = { classes(Styles.studyGardenEyebrow) }) {
                            Text(strings.garden(gameState.gardenIndex + 1))
                        }
                        Span(attrs = { classes(Styles.studyGardenTitle) }) { Text(playableGarden.theme) }
                    }
                }
                Div(attrs = { classes(Styles.studyGardenActions) }) {
                    Span(attrs = { classes(Styles.studyGardenProgress) }) {
                        val completeCount = if (gameState.stage == StudyGardenStage.DISCOVER) {
                            gameState.discoveredTholosIds.size
                        } else {
                            gameState.rememberedTholosIds.size
                        }
                        Text(strings.progress(completeCount, playableGarden.tholoi.size))
                    }
                    if (musicUrl != null) {
                        Button(attrs = {
                            type(ButtonType.Button)
                            classes(Styles.studyGardenMusic)
                            attr("aria-label", if (musicEnabled) strings.musicOff else strings.musicOn)
                            onClick { musicEnabled = !musicEnabled }
                        }) { Text(if (musicEnabled) "♫" else "♪") }
                    }
                }
            }
            Div(attrs = { classes(Styles.studyGardenModeSwitch) }) {
                Button(attrs = {
                    type(ButtonType.Button)
                    classes(Styles.studyGardenModeButton)
                    if (!textOnly) classes(Styles.studyGardenModeButtonActive)
                    attr("aria-pressed", (!textOnly).toString())
                    onClick { textOnly = false }
                }) { Text(strings.visualMode) }
                Button(attrs = {
                    type(ButtonType.Button)
                    classes(Styles.studyGardenModeButton)
                    if (textOnly) classes(Styles.studyGardenModeButtonActive)
                    attr("aria-pressed", textOnly.toString())
                    onClick { textOnly = true }
                }) { Text(strings.textOnlyMode) }
            }
            Div(attrs = {
                classes(Styles.studyGardenStage)
                if (textOnly) classes(Styles.studyGardenTextStage)
                ref { element ->
                    gardenStageElement = element
                    onDispose { if (gardenStageElement === element) gardenStageElement = null }
                }
            }) {
                val currentCamera = camera
                if (textOnly) {
                    Div(attrs = { classes(Styles.studyGardenTextWorld) }) {
                        world.gardens.sortedBy { it.index }.forEach { listedGarden ->
                            val isCurrentGarden = listedGarden.index == gameState.gardenIndex && listedGarden.isPlayable()
                            val gardenComplete = studyGardenTextGardenIsComplete(listedGarden.index, gameState)
                            Div(attrs = { classes(Styles.studyGardenTextGarden) }) {
                                Span(attrs = { classes(Styles.studyGardenTextGardenTitle) }) {
                                    Text(strings.garden(listedGarden.index + 1))
                                    if (listedGarden.theme.isNotBlank()) Text(" · ${listedGarden.theme}")
                                    if (gardenComplete) {
                                        Span(attrs = { classes(Styles.studyGardenTextGardenComplete) }) { Text("✓") }
                                    }
                                }
                                Div(attrs = { classes(Styles.studyGardenTextTholoi) }) {
                                    listedGarden.tholoi.forEach { tholos ->
                                        val isActive = isCurrentGarden && gameState.activeTholosId == tholos.id
                                        val isRemembered = isCurrentGarden && tholos.id in gameState.rememberedTholosIds
                                        val showPhrase = isCurrentGarden && gameState.stage == StudyGardenStage.DISCOVER &&
                                                tholos.id in gameState.discoveredTholosIds && !isActive
                                        Div(attrs = { classes(Styles.studyGardenTextTholos) }) {
                                            Button(attrs = {
                                                type(ButtonType.Button)
                                                classes(Styles.studyGardenTextTholosButton)
                                                if (!isCurrentGarden || gameState.gardenComplete || isRemembered ||
                                                    gameState.activeTholosId != null
                                                ) attr("disabled", "")
                                                onClick {
                                                    if (isCurrentGarden && gameState.activeTholosId == null) {
                                                        val nextState = beginStudyGardenVisit(gameState, tholos)
                                                        if (nextState.activeTholosId != gameState.activeTholosId) {
                                                            playStudyGardenSound(StudyGardenSound.DISCOVER)
                                                        }
                                                        gameState = nextState
                                                    }
                                                }
                                            }) { Text("🏛️") }
                                            val visibleEmojiCount = studyGardenTextEmojiCount(isCurrentGarden, tholos.id, gameState)
                                            if (visibleEmojiCount > 0) {
                                                Span(attrs = { classes(Styles.studyGardenTextEmojis) }) {
                                                    Text(tholos.emojis.take(visibleEmojiCount).joinToString(" "))
                                                }
                                            }
                                            if (showPhrase || (isActive && gameState.phraseRevealed)) {
                                                Span(attrs = { classes(Styles.studyGardenTextPhrase) }) { Text(tholos.phrase) }
                                            }
                                            if (isActive && gameState.questionVisible) {
                                                Button(attrs = {
                                                    type(ButtonType.Button)
                                                    classes(Styles.studyGardenTextConfirm)
                                                    onClick {
                                                        playStudyGardenSound(StudyGardenSound.CONFIRM)
                                                        gameState = confirmStudyGardenRemembered(gameState, playableGarden)
                                                    }
                                                }) { Text("?") }
                                            }
                                        }
                                    }
                                }
                            }
                            }
                        Div(attrs = { classes(Styles.studyGardenCanvasActions) }) {
                            Button(attrs = {
                                type(ButtonType.Button)
                                classes(Styles.studyGardenFullscreen)
                                attr("aria-label", if (isFullscreen) strings.exitFullscreen else strings.fullscreen)
                                onClick { toggleStudyGardenFullscreen(gardenStageElement) }
                            }) { Text(if (isFullscreen) "⤢" else "⛶") }
                        }
                    }
                } else {
                    Canvas(attrs = {
                        classes(Styles.studyGardenCanvas)
                        attr("tabindex", "0")
                        attr("aria-label", strings.controlsHint)
                        ref { element ->
                            canvas = element
                            element.width = STUDY_GARDEN_CANVAS_WIDTH
                            element.height = STUDY_GARDEN_CANVAS_HEIGHT
                            onDispose { if (canvas === element) canvas = null }
                        }
                    })
                    Div(attrs = { classes(Styles.studyGardenCanvasActions) }) {
                        Span(attrs = { classes(Styles.studyGardenRemaining) }) {
                            Text(strings.remaining(studyGardenRemainingTholosCount(playableGarden.tholoi, gameState)))
                        }
                        Button(attrs = {
                            type(ButtonType.Button)
                            classes(Styles.studyGardenFullscreen)
                            attr("aria-label", if (isFullscreen) strings.exitFullscreen else strings.fullscreen)
                            onClick { toggleStudyGardenFullscreen(gardenStageElement) }
                        }) { Text(if (isFullscreen) "⤢" else "⛶") }
                    }
                }
                if (!textOnly && gameState.activeTholosId != null && activeTholos != null &&
                    (gameState.phraseRevealed || gameState.questionVisible)
                ) {
                    val cardPosition = studyGardenWorldToScreen(
                        StudyGardenPoint(activeTholos.x, activeTholos.y),
                        currentCamera,
                    )
                    Div(attrs = {
                        classes(Styles.studyGardenPhraseCard)
                        attr("style", "left:${cardPosition.x * 100}%;top:${cardPosition.y * 100}%;")
                    }) {
                        if (gameState.phraseRevealed) {
                            Span(attrs = { classes(Styles.studyGardenPhrase) }) { Text(activeTholos.phrase) }
                        } else if (gameState.questionVisible) {
                            Button(attrs = {
                                type(ButtonType.Button)
                                classes(Styles.studyGardenQuestion)
                                attr("aria-label", strings.confirmRemembered)
                                onClick {
                                    playStudyGardenSound(StudyGardenSound.CONFIRM)
                                    gameState = confirmStudyGardenRemembered(gameState, playableGarden)
                                }
                            }) { Text("?") }
                        }
                    }
                }
                if (gameState.stage == StudyGardenStage.RECALL && stageAnnouncement && !gameState.gardenComplete) {
                    Div(attrs = { classes(Styles.studyGardenAnnouncement) }) { Text(strings.stageComplete) }
                }
                if (!textOnly && gameState.gardenComplete) {
                    val journeyComplete = gameState.gardenIndex >= (world.gardens.maxOfOrNull { it.index } ?: 0)
                    Div(attrs = { classes(Styles.studyGardenComplete) }) {
                        Span { Text(if (journeyComplete) "🌙" else "✨") }
                        P { Text(if (journeyComplete) strings.journeyComplete else strings.gardenComplete(gameState.gardenIndex + 1)) }
                        if (journeyComplete) {
                            Button(attrs = {
                                type(ButtonType.Button)
                                classes(Styles.btnSecondary)
                                onClick {
                                    playStudyGardenSound(StudyGardenSound.COMPLETE)
                                    gameState = restartStudyGardenJourney()
                                    player = StudyGardenPlayer(layout?.spawn?.x ?: 0.5f, layout?.spawn?.y ?: 0.5f)
                                    camera = StudyGardenCamera()
                                }
                            }) { Text(strings.wanderAgain) }
                        } else if (nextGardenPlayable) {
                            Button(attrs = {
                                type(ButtonType.Button)
                                classes(Styles.btnSecondary)
                                onClick {
                                    playStudyGardenSound(StudyGardenSound.COMPLETE)
                                    gameState = continueStudyGarden(gameState)
                                }
                            }) { Text(strings.continueJourney) }
                        } else {
                            P { Text(strings.waitingNext) }
                            if (gardenFailed && !gardenBuilding) {
                                Button(attrs = {
                                    type(ButtonType.Button)
                                    classes(Styles.btnSecondary)
                                    if (retrying) attr("disabled", "")
                                    onClick {
                                        if (!retrying) {
                                            retrying = true
                                            onRetry { retrying = false }
                                        }
                                    }
                                }) { Text(if (retrying) strings.preparing else strings.retry) }
                            }
                        }
                    }
                }
            }
            Div(attrs = { classes(Styles.studyGardenHint) }) {
                Span { Text(if (gameState.stage == StudyGardenStage.DISCOVER) "🔎" else "🧠") }
                Text(if (gameState.stage == StudyGardenStage.DISCOVER) strings.discoverHint else strings.recallHint)
                Span { Text(strings.controlsHint) }
            }
        }
    }
}

private fun distanceSquared(x1: Float, y1: Float, x2: Float, y2: Float): Float {
    val dx = x1 - x2
    val dy = y1 - y2
    return dx * dx + dy * dy
}

private fun toggleStudyGardenFullscreen(element: HTMLElement?) {
    if (element == null) return
    val doc = document.asDynamic()
    if (isStudyGardenFullscreen(element)) {
        val exit = doc.exitFullscreen
            ?: doc.webkitExitFullscreen
            ?: doc.webkitCancelFullScreen
            ?: doc.mozCancelFullScreen
            ?: doc.msExitFullscreen
        if (exit != null) runCatching { exit.call(document) }
        return
    }
    val target = element.asDynamic()
    val request = target.requestFullscreen
        ?: target.webkitRequestFullscreen
        ?: target.webkitRequestFullScreen
        ?: target.mozRequestFullScreen
        ?: target.msRequestFullscreen
    if (request != null) {
        val result = runCatching { request.call(element) }.getOrNull()
        if (result != null) runCatching { result.catch { } }
    }
}

private fun isStudyGardenFullscreen(element: HTMLElement): Boolean {
    val doc = document.asDynamic()
    val current = doc.fullscreenElement
        ?: doc.webkitFullscreenElement
        ?: doc.mozFullScreenElement
        ?: doc.msFullscreenElement
    return current === element
}

private const val STUDY_GARDEN_CANVAS_WIDTH = 720
private const val STUDY_GARDEN_CANVAS_HEIGHT = 720
private const val STUDY_GARDEN_SEQUENCE_STEP_MS = 2_000L
private const val STUDY_GARDEN_WEATHER_TILE_SIZE = 0.25f
private const val STUDY_GARDEN_RENDER_FRAME_MS = 16L
private const val STUDY_GARDEN_MOVEMENT_STEP = 0.0042f
private const val STUDY_GARDEN_THOLOS_RADIUS = 0.052f
private const val STUDY_GARDEN_MUSIC_VOLUME = 0.11
private const val STUDY_GARDEN_STAGE_ANNOUNCEMENT_MS = 5_500L
private const val STUDY_GARDEN_TEXT_FINAL_PHRASE_HOLD_MS = 2_000L
private const val STUDY_GARDEN_START_ZOOM = 1f
private const val STUDY_GARDEN_FOLLOW_ZOOM = 2.35f
private const val STUDY_GARDEN_CAMERA_LAG = 0.055f
private val STUDY_GARDEN_MOVEMENT_KEYS = setOf("w", "a", "s", "d", "arrowup", "arrowleft", "arrowdown", "arrowright")

private enum class StudyGardenSound(val frequency: Double, val durationMs: Int, val volume: Double) {
    CLICK(520.0, 55, 0.045),
    DISCOVER(420.0, 130, 0.055),
    EMOJI(600.0, 150, 0.06),
    REVEAL(720.0, 240, 0.07),
    QUESTION(540.0, 170, 0.055),
    CONFIRM(790.0, 220, 0.065),
    COMPLETE(860.0, 280, 0.07),
}

private object StudyGardenSfx {
    private var context: dynamic = null

    fun play(sound: StudyGardenSound) {
        if (sound == StudyGardenSound.COMPLETE) {
            tone(620.0, 130, 0.06, 0)
            tone(790.0, 150, 0.065, 110)
            tone(980.0, 250, 0.07, 230)
        } else {
            tone(sound.frequency, sound.durationMs, sound.volume)
        }
    }

    private fun tone(frequency: Double, durationMs: Int, volume: Double, startDelayMs: Int = 0) {
        runCatching {
            if (context == null) context = newStudyGardenAudioContext()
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
}

private fun playStudyGardenSound(sound: StudyGardenSound) = StudyGardenSfx.play(sound)

private fun newStudyGardenAudioContext(): dynamic = js("new (window.AudioContext || window.webkitAudioContext)()")
