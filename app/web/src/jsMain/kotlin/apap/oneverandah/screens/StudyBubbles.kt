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
import apap.oneverandah.api.ChatApi
import apap.oneverandah.api.StudyExampleSentence
import apap.oneverandah.api.StudyExpressGenerateRequest
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyTokenStatus
import apap.oneverandah.i18n.Localization
import apap.oneverandah.i18n.UiStrings
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.launch
import org.jetbrains.compose.web.attributes.ref
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.Event
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

internal const val STUDY_BUBBLES_INITIAL_LIVES = 3
internal const val STUDY_BUBBLES_MAX_LIVES = 3
internal const val STUDY_BUBBLES_EXTRA_LIFE_INTERVAL = 10
internal const val STUDY_BUBBLES_REQUIRED_TAPS = 3
internal const val STUDY_BUBBLES_PLAN_WINDOW = 8
internal const val STUDY_BUBBLES_TARGET_VISIBLE = 12
internal const val STUDY_BUBBLES_LANE_COUNT = 5

internal const val STUDY_BUBBLES_BASE_SPEED = 0.052
internal const val STUDY_BUBBLES_MAX_SPEED_BONUS = 0.13
internal const val STUDY_BUBBLES_SPEED_RAMP_TAU_SECONDS = 120.0
internal const val STUDY_BUBBLES_POP_DURATION_SECONDS = 0.36
internal const val STUDY_BUBBLES_WRONG_FLASH_SECONDS = 0.36
private const val STUDY_BUBBLES_SPAWN_SPACING_MIN = 0.068
private const val STUDY_BUBBLES_SPAWN_SPACING_MAX = 0.090
private const val STUDY_BUBBLES_HURT_FLASH_SECONDS = 0.42
private const val STUDY_BUBBLES_EXTRA_LIFE_TOAST_SECONDS = 1.1

internal data class StudyBubbleSentence(
    val id: String,
    val sourceText: String,
    val targetText: String,
)

internal data class PlannedBubbleEntry(
    val sentence: StudyBubbleSentence,
    val armForMiss: Boolean,
)

internal data class StudyBubbleItem(
    val id: Int,
    val sentenceId: String,
    val targetText: String,
    val x: Double,
    val lane: Int,
    val yPercent: Double,
    val speedFactor: Double = 1.0,
    val bobPhase: Double = 0.0,
    val forgiveExit: Boolean = false,
    val popping: Boolean = false,
    val popElapsedSeconds: Double = 0.0,
    val wrongFlashSeconds: Double = 0.0,
)

internal enum class StudyBubblesPhase { READY, PLAYING, COMPLETE, GAME_OVER }

internal enum class StudyBubbleTapResult {
    IGNORED,
    CORRECT,
    CORRECT_EXTRA_LIFE,
    CORRECT_COMPLETE,
    WRONG,
    WRONG_GAME_OVER,
}

internal data class StudyBubbleTapOutcome(
    val state: StudyBubblesGameState,
    val result: StudyBubbleTapResult,
)

internal data class StudyBubblesGameState(
    val phase: StudyBubblesPhase = StudyBubblesPhase.READY,
    val sentences: List<StudyBubbleSentence> = emptyList(),
    val currentPrompt: StudyBubbleSentence? = null,
    val tapCounts: Map<String, Int> = emptyMap(),
    val lives: Int = STUDY_BUBBLES_INITIAL_LIVES,
    val correctTaps: Int = 0,
    val elapsedSeconds: Double = 0.0,
    val bubbles: List<StudyBubbleItem> = emptyList(),
    val plannedQueue: List<PlannedBubbleEntry> = emptyList(),
    val distanceUntilNextSpawn: Double = 0.0,
    val nextBubbleId: Int = 1,
    val lastSpawnLane: Int = -1,
    val hurtFlashSeconds: Double = 0.0,
    val extraLifeFlashSeconds: Double = 0.0,
    val missCount: Int = 0,
)

internal data class StudyBubbleStar(
    val xPercent: Double,
    val yPercent: Double,
    val sizePx: Double,
    val durationSec: Double,
    val delaySec: Double,
)

private data class PopDropletVector(val dxPx: Int, val dyPx: Int)

private val POP_DROPLET_VECTORS: List<PopDropletVector> = (0 until 6).map { index ->
    val angle = index * (2.0 * PI / 6.0) + 0.35
    PopDropletVector(
        dxPx = (cos(angle) * 34.0).roundToInt(),
        dyPx = (sin(angle) * 26.0).roundToInt(),
    )
}

internal fun normalizeStudyBubbleText(text: String): String =
    text.trim().replace(Regex("\\s+"), " ").lowercase()

/**
 * Collects the same practice sentence pairs used by Express, Speak, and Listen.
 * Ground prompt uses [StudyExampleSentence.translation] (source/learner language) and
 * sky bubbles use [StudyExampleSentence.text] (target language).
 */
internal fun collectStudyBubbleSentences(session: StudySessionResponse): List<StudyBubbleSentence> =
    collectStudyBubbleSentencesFromExamples(collectExpressPracticeSentences(session))

internal fun collectStudyBubbleSentencesFromExamples(
    examples: List<StudyExampleSentence>,
): List<StudyBubbleSentence> {
    val seenTargets = linkedSetOf<String>()
    val result = mutableListOf<StudyBubbleSentence>()
    examples.forEach { example ->
        val target = example.text.trim()
        if (target.isEmpty()) return@forEach
        val targetKey = normalizeStudyBubbleText(target)
        if (!seenTargets.add(targetKey)) return@forEach
        val source = example.translation.trim().ifEmpty { target }
        result += StudyBubbleSentence(
            id = targetKey,
            sourceText = source,
            targetText = target,
        )
    }
    return result
}

/**
 * Plans a batch of [STUDY_BUBBLES_PLAN_WINDOW] (8) bubbles in random order with
 * [correctSentence] guaranteed to be one of those 8 bubbles.
 */
internal fun buildStudyBubblePlanWindow(
    sentences: List<StudyBubbleSentence>,
    correctSentence: StudyBubbleSentence,
    random: Random = Random.Default,
): List<PlannedBubbleEntry> {
    if (sentences.isEmpty()) return emptyList()
    val correctKey = normalizeStudyBubbleText(correctSentence.targetText)
    val distractorPool = sentences.filterNot { normalizeStudyBubbleText(it.targetText) == correctKey }
    val distractors = if (distractorPool.isEmpty()) {
        List(STUDY_BUBBLES_PLAN_WINDOW - 1) {
            PlannedBubbleEntry(sentence = correctSentence, armForMiss = false)
        }
    } else {
        val picked = mutableListOf<PlannedBubbleEntry>()
        while (picked.size < STUDY_BUBBLES_PLAN_WINDOW - 1) {
            distractorPool.shuffled(random).forEach { candidate ->
                if (picked.size < STUDY_BUBBLES_PLAN_WINDOW - 1) {
                    picked += PlannedBubbleEntry(sentence = candidate, armForMiss = false)
                }
            }
        }
        picked
    }
    return (distractors + PlannedBubbleEntry(sentence = correctSentence, armForMiss = true)).shuffled(random)
}

internal fun studyBubbleSpeed(elapsedSeconds: Double): Double {
    val t = elapsedSeconds.coerceAtLeast(0.0)
    return STUDY_BUBBLES_BASE_SPEED +
        STUDY_BUBBLES_MAX_SPEED_BONUS * (1.0 - exp(-t / STUDY_BUBBLES_SPEED_RAMP_TAU_SECONDS))
}

internal fun isStudyBubbleVisible(bubble: StudyBubbleItem): Boolean =
    !bubble.popping && bubble.x > 0.0 && bubble.x <= 1.0

private fun nextSpawnSpacing(random: Random): Double =
    random.nextDouble(STUDY_BUBBLES_SPAWN_SPACING_MIN, STUDY_BUBBLES_SPAWN_SPACING_MAX)

private fun laneCenterYPercent(lane: Int): Double {
    val clamped = lane.coerceIn(0, STUDY_BUBBLES_LANE_COUNT - 1)
    return 13.0 + clamped * 17.5
}

private fun chooseNextBubbleLane(
    existingBubbles: List<StudyBubbleItem>,
    spawnX: Double,
    lastLane: Int,
    random: Random,
): Int {
    val active = existingBubbles.filterNot { it.popping }
    val laneRightmost = (0 until STUDY_BUBBLES_LANE_COUNT).associateWith { lane ->
        active.filter { it.lane == lane }.maxOfOrNull { it.x } ?: -1.0
    }
    val roomyLanes = (0 until STUDY_BUBBLES_LANE_COUNT).filter { lane ->
        lane != lastLane && (spawnX - (laneRightmost[lane] ?: -1.0)) >= 0.34
    }
    if (roomyLanes.isNotEmpty()) {
        return roomyLanes[random.nextInt(roomyLanes.size)]
    }
    val nonRepeating = (0 until STUDY_BUBBLES_LANE_COUNT).filter { it != lastLane }.ifEmpty {
        (0 until STUDY_BUBBLES_LANE_COUNT).toList()
    }
    val minRightmost = nonRepeating.minOf { laneRightmost[it] ?: -1.0 }
    val best = nonRepeating.filter { (laneRightmost[it] ?: -1.0) <= minRightmost + 0.04 }
    return best[random.nextInt(best.size)]
}

private fun createBubbleItem(
    id: Int,
    entry: PlannedBubbleEntry,
    x: Double,
    existingBubbles: List<StudyBubbleItem>,
    lastLane: Int,
    random: Random,
): StudyBubbleItem {
    val lane = chooseNextBubbleLane(existingBubbles, x, lastLane, random)
    val jitterY = random.nextDouble(-2.0, 2.0)
    return StudyBubbleItem(
        id = id,
        sentenceId = entry.sentence.id,
        targetText = entry.sentence.targetText,
        x = x,
        lane = lane,
        yPercent = (laneCenterYPercent(lane) + jitterY).coerceIn(10.0, 86.0),
        speedFactor = random.nextDouble(0.95, 1.05),
        bobPhase = random.nextDouble(0.0, 2.0 * PI),
        forgiveExit = !entry.armForMiss,
    )
}

private fun chooseNextBubblePrompt(
    sentences: List<StudyBubbleSentence>,
    tapCounts: Map<String, Int>,
    previousPromptId: String?,
    random: Random,
): StudyBubbleSentence? {
    val remaining = sentences.filter { (tapCounts[it.id] ?: 0) < STUDY_BUBBLES_REQUIRED_TAPS }
    if (remaining.isEmpty()) return null
    val varied = remaining.filterNot { it.id == previousPromptId }.ifEmpty { remaining }
    return varied[random.nextInt(varied.size)]
}

internal fun startStudyBubblesGame(
    sentences: List<StudyBubbleSentence>,
    random: Random = Random.Default,
): StudyBubblesGameState {
    if (sentences.isEmpty()) return StudyBubblesGameState(phase = StudyBubblesPhase.READY)
    val firstPrompt = chooseNextBubblePrompt(sentences, emptyMap(), null, random)
        ?: return StudyBubblesGameState(phase = StudyBubblesPhase.READY)

    val distractorPool = sentences.filterNot { it.id == firstPrompt.id }.ifEmpty { sentences }
    val initialPrefixCount = STUDY_BUBBLES_TARGET_VISIBLE - STUDY_BUBBLES_PLAN_WINDOW
    val prefixEntries = mutableListOf<PlannedBubbleEntry>()
    while (prefixEntries.size < initialPrefixCount) {
        distractorPool.shuffled(random).forEach { candidate ->
            if (prefixEntries.size < initialPrefixCount) {
                prefixEntries += PlannedBubbleEntry(sentence = candidate, armForMiss = false)
            }
        }
    }
    val firstWindow = buildStudyBubblePlanWindow(sentences, firstPrompt, random)
    val initialEntries = prefixEntries + firstWindow

    val initialBubbles = mutableListOf<StudyBubbleItem>()
    var nextId = 1
    var lastLane = -1
    initialEntries.forEachIndexed { index, entry ->
        val x = 0.14 + index * 0.076
        val bubble = createBubbleItem(nextId++, entry, x, initialBubbles, lastLane, random)
        initialBubbles += bubble
        lastLane = bubble.lane
    }

    val nextQueue = buildStudyBubblePlanWindow(sentences, firstPrompt, random)
    return StudyBubblesGameState(
        phase = StudyBubblesPhase.PLAYING,
        sentences = sentences,
        currentPrompt = firstPrompt,
        tapCounts = emptyMap(),
        lives = STUDY_BUBBLES_INITIAL_LIVES,
        correctTaps = 0,
        elapsedSeconds = 0.0,
        bubbles = initialBubbles,
        plannedQueue = nextQueue,
        distanceUntilNextSpawn = nextSpawnSpacing(random),
        nextBubbleId = nextId,
        lastSpawnLane = lastLane,
    )
}

internal fun tapStudyBubble(
    state: StudyBubblesGameState,
    bubbleId: Int,
    random: Random = Random.Default,
): StudyBubbleTapOutcome {
    if (state.phase != StudyBubblesPhase.PLAYING) {
        return StudyBubbleTapOutcome(state, StudyBubbleTapResult.IGNORED)
    }
    val prompt = state.currentPrompt ?: return StudyBubbleTapOutcome(state, StudyBubbleTapResult.IGNORED)
    val targetIndex = state.bubbles.indexOfFirst { it.id == bubbleId }
    if (targetIndex < 0) return StudyBubbleTapOutcome(state, StudyBubbleTapResult.IGNORED)
    val clicked = state.bubbles[targetIndex]
    if (clicked.popping) return StudyBubbleTapOutcome(state, StudyBubbleTapResult.IGNORED)

    val isCorrect = normalizeStudyBubbleText(clicked.targetText) == normalizeStudyBubbleText(prompt.targetText)
    if (!isCorrect) {
        val nextLives = (state.lives - 1).coerceAtLeast(0)
        val updatedBubbles = state.bubbles.mapIndexed { index, item ->
            if (index == targetIndex) {
                item.copy(wrongFlashSeconds = STUDY_BUBBLES_WRONG_FLASH_SECONDS)
            } else {
                item
            }
        }
        val nextPhase = if (nextLives == 0) StudyBubblesPhase.GAME_OVER else StudyBubblesPhase.PLAYING
        val nextState = state.copy(
            phase = nextPhase,
            lives = nextLives,
            bubbles = updatedBubbles,
            hurtFlashSeconds = STUDY_BUBBLES_HURT_FLASH_SECONDS,
        )
        val result = if (nextLives == 0) {
            StudyBubbleTapResult.WRONG_GAME_OVER
        } else {
            StudyBubbleTapResult.WRONG
        }
        return StudyBubbleTapOutcome(nextState, result)
    }

    val newCorrectTaps = state.correctTaps + 1
    val earnedExtraLifeTrigger = newCorrectTaps % STUDY_BUBBLES_EXTRA_LIFE_INTERVAL == 0
    val newLives = if (earnedExtraLifeTrigger) {
        (state.lives + 1).coerceAtMost(STUDY_BUBBLES_MAX_LIVES)
    } else {
        state.lives
    }
    val gainedHeart = newLives > state.lives

    val newTapCounts = state.tapCounts.toMutableMap().apply {
        put(prompt.id, (get(prompt.id) ?: 0) + 1)
    }
    val allMastered = state.sentences.isNotEmpty() && state.sentences.all { sentence ->
        (newTapCounts[sentence.id] ?: 0) >= STUDY_BUBBLES_REQUIRED_TAPS
    }

    val updatedBubbles = state.bubbles.mapIndexed { index, item ->
        when {
            index == targetIndex -> item.copy(
                popping = true,
                popElapsedSeconds = 0.0,
                wrongFlashSeconds = 0.0,
                forgiveExit = true,
            )
            !item.popping -> item.copy(forgiveExit = true)
            else -> item
        }
    }

    if (allMastered) {
        return StudyBubbleTapOutcome(
            state = state.copy(
                phase = StudyBubblesPhase.COMPLETE,
                tapCounts = newTapCounts,
                lives = newLives,
                correctTaps = newCorrectTaps,
                bubbles = updatedBubbles,
                plannedQueue = emptyList(),
                extraLifeFlashSeconds = if (gainedHeart) STUDY_BUBBLES_EXTRA_LIFE_TOAST_SECONDS else state.extraLifeFlashSeconds,
            ),
            result = StudyBubbleTapResult.CORRECT_COMPLETE,
        )
    }

    val nextPrompt = chooseNextBubblePrompt(state.sentences, newTapCounts, prompt.id, random)
    val nextQueue = if (nextPrompt != null) {
        buildStudyBubblePlanWindow(state.sentences, nextPrompt, random)
    } else {
        emptyList()
    }
    val outcomeResult = if (earnedExtraLifeTrigger) {
        StudyBubbleTapResult.CORRECT_EXTRA_LIFE
    } else {
        StudyBubbleTapResult.CORRECT
    }
    return StudyBubbleTapOutcome(
        state = state.copy(
            currentPrompt = nextPrompt,
            tapCounts = newTapCounts,
            lives = newLives,
            correctTaps = newCorrectTaps,
            bubbles = updatedBubbles,
            plannedQueue = nextQueue,
            extraLifeFlashSeconds = if (gainedHeart) STUDY_BUBBLES_EXTRA_LIFE_TOAST_SECONDS else state.extraLifeFlashSeconds,
        ),
        result = outcomeResult,
    )
}

internal fun stepStudyBubbles(
    state: StudyBubblesGameState,
    dtSeconds: Double,
    random: Random = Random.Default,
): StudyBubblesGameState {
    if (state.phase != StudyBubblesPhase.PLAYING) return state
    val dt = dtSeconds.coerceAtLeast(0.0)
    if (dt == 0.0) return state

    val prompt = state.currentPrompt ?: return state
    val promptKey = normalizeStudyBubbleText(prompt.targetText)
    val newElapsed = state.elapsedSeconds + dt
    val speed = studyBubbleSpeed(newElapsed)

    var lives = state.lives
    var missedRightBubble = false
    val survivingBubbles = mutableListOf<StudyBubbleItem>()

    for (bubble in state.bubbles) {
        if (bubble.popping) {
            val popAge = bubble.popElapsedSeconds + dt
            if (popAge < STUDY_BUBBLES_POP_DURATION_SECONDS) {
                survivingBubbles += bubble.copy(popElapsedSeconds = popAge)
            }
            continue
        }
        val nextX = bubble.x - speed * bubble.speedFactor * dt
        val nextWrongFlash = (bubble.wrongFlashSeconds - dt).coerceAtLeast(0.0)
        if (nextX <= 0.0) {
            if (!bubble.forgiveExit && normalizeStudyBubbleText(bubble.targetText) == promptKey) {
                lives = (lives - 1).coerceAtLeast(0)
                missedRightBubble = true
            }
        } else {
            survivingBubbles += bubble.copy(x = nextX, wrongFlashSeconds = nextWrongFlash)
        }
    }

    val nextHurtFlash = if (missedRightBubble) {
        STUDY_BUBBLES_HURT_FLASH_SECONDS
    } else {
        (state.hurtFlashSeconds - dt).coerceAtLeast(0.0)
    }
    val nextExtraLifeFlash = (state.extraLifeFlashSeconds - dt).coerceAtLeast(0.0)
    val nextMissCount = state.missCount + if (missedRightBubble) 1 else 0

    if (lives == 0) {
        return state.copy(
            phase = StudyBubblesPhase.GAME_OVER,
            lives = 0,
            elapsedSeconds = newElapsed,
            bubbles = survivingBubbles,
            hurtFlashSeconds = nextHurtFlash,
            extraLifeFlashSeconds = nextExtraLifeFlash,
            missCount = nextMissCount,
        )
    }

    var queue = state.plannedQueue
    if (missedRightBubble) {
        val armedOnScreen = survivingBubbles.any {
            !it.popping && !it.forgiveExit && normalizeStudyBubbleText(it.targetText) == promptKey
        }
        val armedInQueue = queue.any {
            it.armForMiss && normalizeStudyBubbleText(it.sentence.targetText) == promptKey
        }
        if (!armedOnScreen && !armedInQueue) {
            queue = buildStudyBubblePlanWindow(state.sentences, prompt, random)
        }
    }

    var spawnDist = state.distanceUntilNextSpawn - speed * dt
    var nextId = state.nextBubbleId
    var lastLane = state.lastSpawnLane

    while (spawnDist <= 0.0 && state.sentences.isNotEmpty()) {
        if (queue.isEmpty()) {
            queue = buildStudyBubblePlanWindow(state.sentences, prompt, random)
        }
        val entry = queue.firstOrNull() ?: break
        queue = queue.drop(1)
        val overshoot = (-spawnDist).coerceIn(0.0, 0.03)
        val spawnX = (1.0 - overshoot).coerceIn(0.97, 1.0)
        val spawned = createBubbleItem(nextId++, entry, spawnX, survivingBubbles, lastLane, random)
        survivingBubbles += spawned
        lastLane = spawned.lane
        spawnDist += nextSpawnSpacing(random)
    }

    return state.copy(
        lives = lives,
        elapsedSeconds = newElapsed,
        bubbles = survivingBubbles,
        plannedQueue = queue,
        distanceUntilNextSpawn = spawnDist,
        nextBubbleId = nextId,
        lastSpawnLane = lastLane,
        hurtFlashSeconds = nextHurtFlash,
        extraLifeFlashSeconds = nextExtraLifeFlash,
        missCount = nextMissCount,
    )
}

internal fun buildStudyBubbleStars(
    count: Int = 32,
    random: Random = Random(42),
): List<StudyBubbleStar> = List(count) { index ->
    val column = index % 8
    val row = index / 8
    StudyBubbleStar(
        xPercent = ((column + 0.18 + random.nextDouble(0.0, 0.68)) * (100.0 / 8.0)).coerceIn(3.0, 97.0),
        yPercent = ((row + 0.14 + random.nextDouble(0.0, 0.72)) * (92.0 / 4.0)).coerceIn(4.0, 92.0),
        sizePx = random.nextDouble(1.6, 3.6),
        durationSec = random.nextDouble(2.2, 4.8),
        delaySec = random.nextDouble(0.0, 3.5),
    )
}

@Composable
internal fun StudyBubblesTab(
    session: StudySessionResponse,
    anyLoading: Boolean,
    autoStart: Boolean,
    strings: UiStrings,
    onPracticeSentences: (List<StudyExampleSentence>) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val copy = strings.chatBubbles
    val learnerLanguageTag = Localization.language.tag
    val vocabulary = remember(session) { collectExpressVocabulary(session) }
    val sentences = remember(session) { collectStudyBubbleSentences(session) }
    val stars = remember { buildStudyBubbleStars() }

    var generating by remember(session.text) { mutableStateOf(false) }
    var generateError by remember(session.text) { mutableStateOf<String?>(null) }
    var gameNonce by remember(session.text) { mutableStateOf(0) }
    var state by remember(session.text, gameNonce) {
        mutableStateOf(StudyBubblesGameState(sentences = sentences))
    }

    var shellElement by remember { mutableStateOf<HTMLElement?>(null) }
    var isFullscreen by remember { mutableStateOf(false) }
    val latestFullscreen by rememberUpdatedState(isFullscreen)
    val latestShell by rememberUpdatedState(shellElement)

    val meaningsStillLoading = anyLoading || session.sentences.any { sentence ->
        sentence.tokens.any { it.status == StudyTokenStatus.PENDING }
    }

    fun generateMore() {
        if (generating) return
        generating = true
        generateError = null
        scope.launch {
            runCatching {
                ChatApi.studyExpressGenerate(
                    StudyExpressGenerateRequest(
                        text = session.text,
                        textLanguageTag = session.textLanguageTag,
                        languageTag = learnerLanguageTag,
                        vocabulary = vocabulary,
                        previousSentences = emptyList(),
                    ),
                )
            }.onSuccess { response ->
                val fresh = response.sentences.mapNotNull { item ->
                    val text = item.text.trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                    val translation = item.translation.trim().takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                    StudyExampleSentence(text = text, translation = translation)
                }
                if (fresh.isNotEmpty()) {
                    onPracticeSentences(fresh)
                } else {
                    generateError = strings.chatExpressFeedbackError
                }
            }.onFailure {
                generateError = strings.chatExpressFeedbackError
            }
            generating = false
        }
    }

    LaunchedEffect(session.text, sentences.isEmpty(), meaningsStillLoading, generating, generateError) {
        if (!meaningsStillLoading && !generating && generateError == null && sentences.isEmpty()) {
            generateMore()
        }
    }

    LaunchedEffect(sentences, meaningsStillLoading, autoStart, gameNonce) {
        if (!meaningsStillLoading && sentences.isNotEmpty() && state.phase == StudyBubblesPhase.READY) {
            state = if (autoStart) {
                startStudyBubblesGame(sentences)
            } else {
                state.copy(sentences = sentences)
            }
        }
    }

    LaunchedEffect(state.missCount) {
        if (state.missCount > 0) {
            if (state.phase == StudyBubblesPhase.GAME_OVER) {
                BubblesSfx.gameOver()
            } else {
                BubblesSfx.miss()
            }
        }
    }

    DisposableEffect(state.phase, gameNonce) {
        if (state.phase != StudyBubblesPhase.PLAYING) {
            return@DisposableEffect onDispose { }
        }
        var active = true
        var rafId = 0
        var lastTimeMs: Double? = null

        fun frame(nowMs: Double) {
            if (!active) return
            val prev = lastTimeMs
            lastTimeMs = nowMs
            if (prev != null) {
                val dt = ((nowMs - prev) / 1_000.0).coerceIn(0.0, 0.1)
                if (dt > 0.0) {
                    state = stepStudyBubbles(state, dt)
                }
            }
            if (active && state.phase == StudyBubblesPhase.PLAYING) {
                rafId = window.requestAnimationFrame(::frame)
            }
        }

        rafId = window.requestAnimationFrame(::frame)
        onDispose {
            active = false
            window.cancelAnimationFrame(rafId)
        }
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
            val element = latestShell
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
            if (latestShell != null && currentFullscreenElement() === latestShell) exitWatchFullscreen()
        }
    }

    val totalGoal = sentences.size * STUDY_BUBBLES_REQUIRED_TAPS
    val masteredTaps = sentences.sumOf { sentence ->
        (state.tapCounts[sentence.id] ?: 0).coerceAtMost(STUDY_BUBBLES_REQUIRED_TAPS)
    }

    Div(attrs = {
        classes(Styles.studyBubblesShell)
        if (isFullscreen) classes(Styles.studyBubblesFullscreen)
        ref { element ->
            shellElement = element
            onDispose { if (shellElement === element) shellElement = null }
        }
    }) {
        Div(attrs = { classes(Styles.studyBubblesHeader) }) {
            Span(attrs = { classes(Styles.studyBubblesTitle) }) { Text(copy.tab) }
            if (sentences.isNotEmpty() && !meaningsStillLoading) {
                Div(attrs = { classes(Styles.studyBubblesHud) }) {
                    Span(attrs = { classes(Styles.studyBubblesBadge) }) {
                        Text(copy.progress(masteredTaps, totalGoal))
                    }
                    if (state.lives < STUDY_BUBBLES_MAX_LIVES && state.phase == StudyBubblesPhase.PLAYING) {
                        Span(attrs = { classes(Styles.studyBubblesBadge) }) {
                            Text(
                                copy.extraLifeCounter(
                                    state.correctTaps % STUDY_BUBBLES_EXTRA_LIFE_INTERVAL,
                                    STUDY_BUBBLES_EXTRA_LIFE_INTERVAL,
                                ),
                            )
                        }
                    }
                    Span(attrs = {
                        classes(Styles.studyBubblesLives)
                        attr("aria-label", copy.livesLabel(state.lives, STUDY_BUBBLES_MAX_LIVES))
                    }) {
                        repeat(STUDY_BUBBLES_MAX_LIVES) { heartIndex ->
                            Span(attrs = {
                                classes(Styles.studyBubblesHeart)
                                if (heartIndex >= state.lives) classes(Styles.studyBubblesHeartLost)
                                attr("aria-hidden", "true")
                            }) { Text("♥") }
                        }
                    }
                }
            }
            Button(attrs = {
                classes(Styles.studyBubblesIconButton)
                attr("type", "button")
                attr("aria-label", if (isFullscreen) strings.chatWatchExitFullscreen else strings.chatWatchFullscreen)
                attr("aria-pressed", isFullscreen.toString())
                onClick {
                    BubblesSfx.unlock()
                    if (isFullscreen) {
                        isFullscreen = false
                        exitWatchFullscreen()
                    } else {
                        isFullscreen = true
                        shellElement?.let(::requestWatchFullscreen)
                    }
                }
            }) { Text(if (isFullscreen) "⤢" else "⛶") }
        }

        Div(attrs = {
            classes(Styles.studyBubblesStage)
            if (state.hurtFlashSeconds > 0.0) classes(Styles.studyBubblesStageHurt)
        }) {
            Div(attrs = { classes(Styles.studyBubblesSky) }) {
                Div(attrs = {
                    classes(Styles.studyBubblesMoon)
                    attr("aria-hidden", "true")
                })
                stars.forEachIndexed { starIndex, star ->
                    key(starIndex) {
                        Span(attrs = {
                            classes(Styles.studyBubblesStar)
                            attr("aria-hidden", "true")
                            attr(
                                "style",
                                "left:${star.xPercent}%;top:${star.yPercent}%;" +
                                    "width:${star.sizePx}px;height:${star.sizePx}px;" +
                                    "--twinkle-duration:${star.durationSec}s;--twinkle-delay:-${star.delaySec}s",
                            )
                        })
                    }
                }

                if (state.extraLifeFlashSeconds > 0.0) {
                    Div(attrs = {
                        classes(Styles.studyBubblesLifeToast)
                        attr("role", "status")
                    }) { Text(copy.extraLifeEarned) }
                }

                state.bubbles.forEach { bubble ->
                    key(bubble.id) {
                        val bobOffsetPx = sin(state.elapsedSeconds * 1.9 + bubble.bobPhase) * 5.0
                        val wrongShakePx = if (bubble.wrongFlashSeconds > 0.0) {
                            val progress = 1.0 - (bubble.wrongFlashSeconds / STUDY_BUBBLES_WRONG_FLASH_SECONDS)
                            sin(progress * PI * 4.0) * 6.0
                        } else {
                            0.0
                        }
                        val scale = if (bubble.popping) {
                            val popProgress = (bubble.popElapsedSeconds / STUDY_BUBBLES_POP_DURATION_SECONDS)
                                .coerceIn(0.0, 1.0)
                            1.0 + 0.34 * popProgress
                        } else {
                            1.0
                        }
                        val xPercent = bubble.x * 100.0
                        val translateXPercent = (bubble.x - 1.0) * 100.0
                        val styleValue = "left:${xPercent}%;top:${bubble.yPercent}%;" +
                            "transform:translate3d(calc(${translateXPercent}% + ${wrongShakePx}px)," +
                            "calc(-50% + ${bobOffsetPx}px),0) scale($scale)"

                        Button(attrs = {
                            classes(Styles.studyBubblesItem)
                            if (bubble.popping) classes(Styles.studyBubblesItemPopping)
                            if (bubble.wrongFlashSeconds > 0.0) classes(Styles.studyBubblesItemWrong)
                            attr("type", "button")
                            attr("aria-label", bubble.targetText)
                            attr("style", styleValue)
                            if (bubble.popping || state.phase != StudyBubblesPhase.PLAYING) {
                                attr("disabled", "")
                            }
                            onClick {
                                BubblesSfx.unlock()
                                val outcome = tapStudyBubble(state, bubble.id)
                                state = outcome.state
                                when (outcome.result) {
                                    StudyBubbleTapResult.CORRECT -> BubblesSfx.pop()
                                    StudyBubbleTapResult.CORRECT_EXTRA_LIFE -> {
                                        BubblesSfx.pop()
                                        BubblesSfx.extraLife()
                                    }
                                    StudyBubbleTapResult.CORRECT_COMPLETE -> {
                                        BubblesSfx.pop()
                                        BubblesSfx.victory()
                                    }
                                    StudyBubbleTapResult.WRONG -> BubblesSfx.wrong()
                                    StudyBubbleTapResult.WRONG_GAME_OVER -> {
                                        BubblesSfx.wrong()
                                        BubblesSfx.gameOver()
                                    }
                                    StudyBubbleTapResult.IGNORED -> Unit
                                }
                            }
                        }) {
                            Span(attrs = { classes(Styles.studyBubblesItemText) }) {
                                Text(bubble.targetText)
                            }
                            if (bubble.popping) {
                                Span(attrs = {
                                    classes(Styles.studyBubblesPopRing)
                                    attr("aria-hidden", "true")
                                })
                                POP_DROPLET_VECTORS.forEachIndexed { dropletIndex, vector ->
                                    key(dropletIndex) {
                                        Span(attrs = {
                                            classes(Styles.studyBubblesPopDroplet)
                                            attr("aria-hidden", "true")
                                            attr("style", "--dx:${vector.dxPx}px;--dy:${vector.dyPx}px")
                                        })
                                    }
                                }
                            }
                        }
                    }
                }

                when {
                    meaningsStillLoading || generating -> {
                        Div(attrs = { classes(Styles.studyBubblesOverlay) }) {
                            Div(attrs = { classes(Styles.studyBubblesOverlayCard) }) {
                                P(attrs = { classes(Styles.studyBubblesOverlayHint) }) { Text(copy.preparing) }
                            }
                        }
                    }
                    generateError != null && sentences.isEmpty() -> {
                        Div(attrs = { classes(Styles.studyBubblesOverlay) }) {
                            Div(attrs = { classes(Styles.studyBubblesOverlayCard) }) {
                                P(attrs = { classes(Styles.studyBubblesOverlayHint) }) { Text(generateError!!) }
                                Button(attrs = {
                                    classes(Styles.studyBubblesPrimary)
                                    attr("type", "button")
                                    onClick {
                                        generateError = null
                                        generateMore()
                                    }
                                }) { Text(copy.retry) }
                            }
                        }
                    }
                    sentences.isEmpty() -> {
                        Div(attrs = { classes(Styles.studyBubblesOverlay) }) {
                            Div(attrs = { classes(Styles.studyBubblesOverlayCard) }) {
                                P(attrs = { classes(Styles.studyBubblesOverlayHint) }) { Text(copy.empty) }
                            }
                        }
                    }
                    state.phase == StudyBubblesPhase.READY -> {
                        Div(attrs = { classes(Styles.studyBubblesOverlay) }) {
                            Div(attrs = { classes(Styles.studyBubblesOverlayCard) }) {
                                P(attrs = { classes(Styles.studyBubblesOverlayTitle) }) { Text(copy.tab) }
                                P(attrs = { classes(Styles.studyBubblesOverlayHint) }) { Text(copy.hint) }
                                Button(attrs = {
                                    classes(Styles.studyBubblesPrimary)
                                    attr("type", "button")
                                    onClick {
                                        BubblesSfx.unlock()
                                        state = startStudyBubblesGame(sentences)
                                    }
                                }) { Text(copy.start) }
                            }
                        }
                    }
                    state.phase == StudyBubblesPhase.COMPLETE -> {
                        Div(attrs = { classes(Styles.studyBubblesOverlay) }) {
                            Div(attrs = { classes(Styles.studyBubblesOverlayCard) }) {
                                P(attrs = { classes(Styles.studyBubblesOverlayTitle) }) { Text(copy.complete) }
                                P(attrs = { classes(Styles.studyBubblesOverlayHint) }) {
                                    Text(copy.progress(totalGoal, totalGoal))
                                }
                                Button(attrs = {
                                    classes(Styles.studyBubblesPrimary)
                                    attr("type", "button")
                                    onClick {
                                        BubblesSfx.unlock()
                                        gameNonce += 1
                                        state = startStudyBubblesGame(sentences)
                                    }
                                }) { Text(copy.playAgain) }
                            }
                        }
                    }
                    state.phase == StudyBubblesPhase.GAME_OVER -> {
                        Div(attrs = { classes(Styles.studyBubblesOverlay) }) {
                            Div(attrs = { classes(Styles.studyBubblesOverlayCard) }) {
                                P(attrs = { classes(Styles.studyBubblesOverlayTitle) }) { Text(copy.gameOver) }
                                P(attrs = { classes(Styles.studyBubblesOverlayHint) }) {
                                    Text(copy.progress(masteredTaps, totalGoal))
                                }
                                Button(attrs = {
                                    classes(Styles.studyBubblesPrimary)
                                    attr("type", "button")
                                    onClick {
                                        BubblesSfx.unlock()
                                        gameNonce += 1
                                        state = startStudyBubblesGame(sentences)
                                    }
                                }) { Text(copy.playAgain) }
                            }
                        }
                    }
                }
            }

            Div(attrs = { classes(Styles.studyBubblesGround) }) {
                Div(attrs = {
                    classes(Styles.studyBubblesGrassHills)
                    attr("aria-hidden", "true")
                })
                Div(attrs = {
                    classes(Styles.studyBubblesGrassBlades)
                    attr("aria-hidden", "true")
                })
                val prompt = state.currentPrompt
                if (prompt != null && state.phase == StudyBubblesPhase.PLAYING) {
                    val promptTaps = (state.tapCounts[prompt.id] ?: 0).coerceIn(0, STUDY_BUBBLES_REQUIRED_TAPS)
                    Div(attrs = { classes(Styles.studyBubblesPromptCard) }) {
                        P(attrs = { classes(Styles.studyBubblesPromptText) }) {
                            Text(prompt.sourceText)
                        }
                        Div(attrs = {
                            classes(Styles.studyBubblesPromptDots)
                            attr("aria-hidden", "true")
                        }) {
                            repeat(STUDY_BUBBLES_REQUIRED_TAPS) { index ->
                                Span(attrs = {
                                    classes(Styles.studyBubblesPromptDot)
                                    if (index < promptTaps) classes(Styles.studyBubblesPromptDotDone)
                                })
                            }
                        }
                    }
                } else {
                    Div(attrs = { classes(Styles.studyBubblesPromptCard) }) {
                        P(attrs = { classes(Styles.studyBubblesPromptText) }) {
                            Text(
                                when {
                                    meaningsStillLoading || generating -> copy.preparing
                                    sentences.isEmpty() -> copy.empty
                                    else -> copy.hint
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

private object BubblesSfx {
    private var context: dynamic = null

    fun unlock() {
        runCatching {
            if (context == null) context = newBubblesAudioContext()
            context.resume()
        }
    }

    private fun sweep(
        startFreq: Double,
        endFreq: Double,
        durationMs: Int,
        volume: Double,
        startDelayMs: Int = 0,
        waveType: String = "sine",
    ) {
        runCatching {
            if (context == null) context = newBubblesAudioContext()
            val oscillator = context.createOscillator()
            val gain = context.createGain()
            val now = (context.currentTime as Double) + startDelayMs / 1_000.0
            val end = now + durationMs / 1_000.0
            oscillator.type = waveType
            oscillator.frequency.setValueAtTime(startFreq, now)
            oscillator.frequency.exponentialRampToValueAtTime(endFreq.coerceAtLeast(20.0), end)
            gain.gain.setValueAtTime(volume, now)
            gain.gain.exponentialRampToValueAtTime(0.001, end)
            oscillator.connect(gain)
            gain.connect(context.destination)
            oscillator.start(now)
            oscillator.stop(end)
        }
    }

    fun pop() {
        sweep(startFreq = 310.0, endFreq = 980.0, durationMs = 82, volume = 0.09)
        sweep(startFreq = 1_180.0, endFreq = 1_560.0, durationMs = 65, volume = 0.035, startDelayMs = 45)
    }

    fun wrong() {
        sweep(startFreq = 195.0, endFreq = 135.0, durationMs = 150, volume = 0.06, waveType = "triangle")
    }

    fun miss() {
        sweep(startFreq = 260.0, endFreq = 145.0, durationMs = 210, volume = 0.065)
    }

    fun extraLife() {
        sweep(startFreq = 587.33, endFreq = 595.0, durationMs = 110, volume = 0.06, startDelayMs = 0)
        sweep(startFreq = 783.99, endFreq = 795.0, durationMs = 120, volume = 0.06, startDelayMs = 95)
        sweep(startFreq = 1_046.5, endFreq = 1_060.0, durationMs = 190, volume = 0.07, startDelayMs = 195)
    }

    fun victory() {
        sweep(startFreq = 523.25, endFreq = 530.0, durationMs = 120, volume = 0.065, startDelayMs = 0)
        sweep(startFreq = 659.25, endFreq = 668.0, durationMs = 120, volume = 0.065, startDelayMs = 100)
        sweep(startFreq = 783.99, endFreq = 795.0, durationMs = 130, volume = 0.065, startDelayMs = 200)
        sweep(startFreq = 1_046.5, endFreq = 1_060.0, durationMs = 260, volume = 0.075, startDelayMs = 310)
    }

    fun gameOver() {
        sweep(startFreq = 330.0, endFreq = 294.0, durationMs = 160, volume = 0.06, startDelayMs = 0)
        sweep(startFreq = 277.0, endFreq = 196.0, durationMs = 260, volume = 0.065, startDelayMs = 150)
    }
}

private fun newBubblesAudioContext(): dynamic =
    js("new (window.AudioContext || window.webkitAudioContext)()")
