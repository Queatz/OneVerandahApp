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
import apap.oneverandah.api.SpeechRequest
import apap.oneverandah.api.StudyExampleSentence
import apap.oneverandah.api.StudyExpressGenerateRequest
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyTokenStatus
import apap.oneverandah.i18n.Localization
import apap.oneverandah.i18n.UiStrings
import apap.oneverandah.state.StudyAudioCache
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import org.jetbrains.compose.web.attributes.ref
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.Event
import org.w3c.dom.events.KeyboardEvent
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

internal const val STUDY_BUBBLES_BASE_SPEED = 0.013
internal const val STUDY_BUBBLES_MAX_SPEED_BONUS = 0.039
internal const val STUDY_BUBBLES_SPEED_RAMP_TAU_SECONDS = 150.0
internal const val STUDY_BUBBLES_SPACE_SPEED_MULTIPLIER = 3.0
internal const val STUDY_BUBBLES_CORRECT_BOOST_MULTIPLIER = 6.0
internal const val STUDY_BUBBLES_CORRECT_BOOST_SECONDS = 4.0
internal const val STUDY_BUBBLES_POP_DURATION_SECONDS = 0.36
internal const val STUDY_BUBBLES_WRONG_FLASH_SECONDS = 0.36
internal const val STUDY_BUBBLES_HURT_FLASH_SECONDS = 0.75
internal const val STUDY_BUBBLES_LOW_FPS_THRESHOLD = 50.0
internal const val STUDY_BUBBLES_FPS_SAMPLE_WINDOW_MS = 1_000.0
internal const val STUDY_BUBBLES_MAX_FRAME_INTERVAL_MS = 250.0
private const val STUDY_BUBBLES_SPAWN_SPACING_MIN = 0.068
private const val STUDY_BUBBLES_SPAWN_SPACING_MAX = 0.090
private const val STUDY_BUBBLES_EXTRA_LIFE_TOAST_SECONDS = 1.1

internal class StudyBubblesFpsMonitor {
    private var lastFrameTimeMs: Double? = null
    private var windowStartMs: Double? = null
    private var frameCount = 0

    var effectsDisabled = false
        private set

    fun sample(nowMs: Double): Boolean {
        if (effectsDisabled) return false

        val previousFrameTimeMs = lastFrameTimeMs
        lastFrameTimeMs = nowMs
        if (previousFrameTimeMs == null) {
            windowStartMs = nowMs
            return false
        }

        val frameIntervalMs = nowMs - previousFrameTimeMs
        if (frameIntervalMs < 0.0 || frameIntervalMs > STUDY_BUBBLES_MAX_FRAME_INTERVAL_MS) {
            windowStartMs = nowMs
            frameCount = 0
            return false
        }
        if (frameIntervalMs == 0.0) return false

        frameCount += 1
        val elapsedMs = nowMs - (windowStartMs ?: nowMs)
        if (elapsedMs < STUDY_BUBBLES_FPS_SAMPLE_WINDOW_MS) return false

        val averageFps = frameCount * 1_000.0 / elapsedMs
        if (averageFps < STUDY_BUBBLES_LOW_FPS_THRESHOLD) {
            effectsDisabled = true
            return true
        }

        windowStartMs = nowMs
        frameCount = 0
        return false
    }
}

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

internal fun StudyBubbleTapResult.shouldSpeakBubbleText(): Boolean = when (this) {
    StudyBubbleTapResult.CORRECT,
    StudyBubbleTapResult.CORRECT_EXTRA_LIFE,
    StudyBubbleTapResult.CORRECT_COMPLETE -> true
    StudyBubbleTapResult.IGNORED,
    StudyBubbleTapResult.WRONG,
    StudyBubbleTapResult.WRONG_GAME_OVER -> false
}

internal fun studyBubblePreloadTexts(
    sentences: List<StudyBubbleSentence>,
    currentPrompt: StudyBubbleSentence? = null,
): List<String> = buildList {
    val seen = mutableSetOf<String>()
    fun addIfValid(rawText: String?) {
        val trimmed = rawText?.trim().orEmpty()
        if (trimmed.isNotEmpty() && seen.add(trimmed)) {
            add(trimmed)
        }
    }
    addIfValid(currentPrompt?.targetText)
    sentences.forEach { addIfValid(it.targetText) }
}

internal class StudyBubblesSpeechController(
    private val scope: CoroutineScope,
    private val textLanguageTag: String,
    private val lookupCachedUrl: (SpeechRequest) -> String? = { request ->
        StudyAudioCache.get(request)?.let(StudyAudioCache::dataUrl)
    },
    private val fetchSpeechUrl: suspend (SpeechRequest) -> String = ::loadStudySpeechDataUrl,
    private val primePlayback: () -> Unit = ::primeStudyAudioPlayback,
    private val playSpeech: (String) -> Unit = { url -> playAudio(url, restart = true) },
    private val stopSpeech: () -> Unit = ::stopActiveStudyAudio,
) {
    private val speechUrls = mutableMapOf<String, String>()
    private val inFlightRequests = mutableMapOf<String, Deferred<String?>>()
    private var requestVersion = 0

    fun cachedUrl(rawText: String): String? {
        val spokenText = rawText.trim()
        if (spokenText.isEmpty()) return null
        speechUrls[spokenText]?.let { return it }
        val cached = lookupCachedUrl(SpeechRequest(spokenText, textLanguageTag)) ?: return null
        speechUrls[spokenText] = cached
        return cached
    }

    suspend fun loadUrl(rawText: String): String? {
        val spokenText = rawText.trim()
        if (spokenText.isEmpty()) return null
        cachedUrl(spokenText)?.let { return it }
        val existing = inFlightRequests[spokenText]
        val deferred = if (existing != null && !existing.isCancelled) {
            existing
        } else {
            scope.async {
                try {
                    fetchSpeechUrl(SpeechRequest(spokenText, textLanguageTag))
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Throwable) {
                    null
                }
            }.also { inFlightRequests[spokenText] = it }
        }
        return try {
            deferred.await()?.also { speechUrls[spokenText] = it }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Throwable) {
            null
        } finally {
            if (deferred.isCompleted && inFlightRequests[spokenText] === deferred) {
                inFlightRequests.remove(spokenText)
            }
        }
    }

    suspend fun preload(
        sentences: List<StudyBubbleSentence>,
        currentPrompt: StudyBubbleSentence? = null,
    ) {
        val texts = studyBubblePreloadTexts(sentences, currentPrompt)
        if (texts.isEmpty()) return
        val semaphore = Semaphore(3)
        coroutineScope {
            texts.map { text ->
                async {
                    if (cachedUrl(text) == null) {
                        semaphore.withPermit {
                            loadUrl(text)
                        }
                    }
                }
            }.awaitAll()
        }
    }

    fun prepareGesture() {
        primePlayback()
    }

    fun reset() {
        requestVersion += 1
        stopSpeech()
    }

    fun onTapOutcome(tappedText: String, result: StudyBubbleTapResult) {
        if (!result.shouldSpeakBubbleText()) return
        val spokenText = tappedText.trim()
        if (spokenText.isEmpty()) return
        requestVersion += 1
        val version = requestVersion
        val immediate = cachedUrl(spokenText)
        if (immediate != null) {
            playSpeech(immediate)
            return
        }
        primePlayback()
        scope.launch {
            val url = loadUrl(spokenText) ?: return@launch
            if (requestVersion == version) {
                playSpeech(url)
            }
        }
    }
}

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
    val hurtCount: Int = 0,
    val extraLifeFlashSeconds: Double = 0.0,
    val missCount: Int = 0,
    val correctBoostRemainingSeconds: Double = 0.0,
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
        dxPx = (cos(angle) * 54.0).roundToInt(),
        dyPx = (sin(angle) * 42.0).roundToInt(),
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

internal fun isStudyBubblesBoostKey(key: String?, code: String? = null): Boolean {
    if (code == "Space") return true
    val normalized = key ?: return false
    return normalized == " " || normalized.equals("Spacebar", ignoreCase = true)
}

private fun isStudyBubblesTypingTarget(): Boolean {
    val el = document.activeElement as? HTMLElement ?: return false
    val tag = el.tagName.lowercase()
    if (tag == "input" || tag == "textarea" || tag == "select") return true
    return el.isContentEditable
}

private fun plannedDistractors(
    sentences: List<StudyBubbleSentence>,
    prompt: StudyBubbleSentence,
    count: Int,
    random: Random,
): List<PlannedBubbleEntry> {
    if (count <= 0) return emptyList()
    val promptKey = normalizeStudyBubbleText(prompt.targetText)
    val pool = sentences.filterNot { normalizeStudyBubbleText(it.targetText) == promptKey }
        .ifEmpty { sentences }
    val picked = mutableListOf<PlannedBubbleEntry>()
    while (picked.size < count) {
        pool.shuffled(random).forEach { candidate ->
            if (picked.size < count) {
                picked += PlannedBubbleEntry(sentence = candidate, armForMiss = false)
            }
        }
    }
    return picked
}

/**
 * Keeps at least [STUDY_BUBBLES_PLAN_WINDOW] bubbles planned ahead, with the
 * current correct sentence guaranteed among those next 8.
 */
internal fun ensureStudyBubblesPlannedAhead(
    sentences: List<StudyBubbleSentence>,
    prompt: StudyBubbleSentence,
    queue: List<PlannedBubbleEntry>,
    random: Random = Random.Default,
): List<PlannedBubbleEntry> {
    if (sentences.isEmpty()) return emptyList()
    val promptKey = normalizeStudyBubbleText(prompt.targetText)
    fun isCorrect(entry: PlannedBubbleEntry): Boolean =
        normalizeStudyBubbleText(entry.sentence.targetText) == promptKey

    var nextQueue = queue
    if (!nextQueue.take(STUDY_BUBBLES_PLAN_WINDOW).any(::isCorrect)) {
        val window = buildStudyBubblePlanWindow(sentences, prompt, random)
        nextQueue = window + nextQueue.filterNot { it.armForMiss && isCorrect(it) }
    }
    if (nextQueue.size < STUDY_BUBBLES_PLAN_WINDOW) {
        nextQueue += plannedDistractors(
            sentences = sentences,
            prompt = prompt,
            count = STUDY_BUBBLES_PLAN_WINDOW - nextQueue.size,
            random = random,
        )
    }
    return nextQueue
}

internal fun studyBubbleSpeed(elapsedSeconds: Double): Double {
    val t = elapsedSeconds.coerceAtLeast(0.0)
    return STUDY_BUBBLES_BASE_SPEED +
        STUDY_BUBBLES_MAX_SPEED_BONUS * (1.0 - exp(-t / STUDY_BUBBLES_SPEED_RAMP_TAU_SECONDS))
}

internal fun studyBubbleTravelSpeed(
    elapsedSeconds: Double,
    speedMultiplier: Double = 1.0,
): Double = studyBubbleSpeed(elapsedSeconds) * speedMultiplier.coerceAtLeast(0.0)

internal fun studyBubbleCorrectBoostMultiplier(remainingSeconds: Double): Double {
    val duration = STUDY_BUBBLES_CORRECT_BOOST_SECONDS
    if (duration <= 0.0) return 1.0
    val t = remainingSeconds.coerceIn(0.0, duration)
    if (t <= 0.0) return 1.0
    return 1.0 + (STUDY_BUBBLES_CORRECT_BOOST_MULTIPLIER - 1.0) * (t / duration)
}

internal fun studyBubbleCombinedSpeedMultiplier(
    spaceMultiplier: Double = 1.0,
    correctBoostRemainingSeconds: Double = 0.0,
): Double = maxOf(
    spaceMultiplier.coerceAtLeast(0.0),
    studyBubbleCorrectBoostMultiplier(correctBoostRemainingSeconds),
)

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
        lane != lastLane && (spawnX - (laneRightmost[lane] ?: -1.0)) >= 0.38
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
    val jitterY = random.nextDouble(-1.2, 1.2)
    return StudyBubbleItem(
        id = id,
        sentenceId = entry.sentence.id,
        targetText = entry.sentence.targetText,
        x = x,
        lane = lane,
        yPercent = (laneCenterYPercent(lane) + jitterY).coerceIn(10.0, 86.0),
        speedFactor = random.nextDouble(0.97, 1.03),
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

    val firstWindow = buildStudyBubblePlanWindow(sentences, firstPrompt, random)
    val suffixCount = (STUDY_BUBBLES_TARGET_VISIBLE - STUDY_BUBBLES_PLAN_WINDOW).coerceAtLeast(0)
    val suffixEntries = plannedDistractors(sentences, firstPrompt, suffixCount, random)
    val initialEntries = firstWindow + suffixEntries

    val initialBubbles = mutableListOf<StudyBubbleItem>()
    var nextId = 1
    var lastLane = -1
    initialEntries.forEachIndexed { index, entry ->
        val x = 0.08 + index * 0.08
        val bubble = createBubbleItem(nextId++, entry, x, initialBubbles, lastLane, random)
        initialBubbles += bubble
        lastLane = bubble.lane
    }

    val nextQueue = ensureStudyBubblesPlannedAhead(
        sentences = sentences,
        prompt = firstPrompt,
        queue = emptyList(),
        random = random,
    )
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
            hurtCount = state.hurtCount + 1,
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
                correctBoostRemainingSeconds = STUDY_BUBBLES_CORRECT_BOOST_SECONDS,
            ),
            result = StudyBubbleTapResult.CORRECT_COMPLETE,
        )
    }

    val nextPrompt = chooseNextBubblePrompt(state.sentences, newTapCounts, prompt.id, random)
    val nextQueue = if (nextPrompt != null) {
        ensureStudyBubblesPlannedAhead(
            sentences = state.sentences,
            prompt = nextPrompt,
            queue = emptyList(),
            random = random,
        )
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
            distanceUntilNextSpawn = 0.0,
            extraLifeFlashSeconds = if (gainedHeart) STUDY_BUBBLES_EXTRA_LIFE_TOAST_SECONDS else state.extraLifeFlashSeconds,
            correctBoostRemainingSeconds = STUDY_BUBBLES_CORRECT_BOOST_SECONDS,
        ),
        result = outcomeResult,
    )
}

internal fun stepStudyBubbles(
    state: StudyBubblesGameState,
    dtSeconds: Double,
    random: Random = Random.Default,
    speedMultiplier: Double = 1.0,
): StudyBubblesGameState {
    if (state.phase != StudyBubblesPhase.PLAYING) return state
    val dt = dtSeconds.coerceAtLeast(0.0)
    if (dt == 0.0) return state

    val prompt = state.currentPrompt ?: return state
    val promptKey = normalizeStudyBubbleText(prompt.targetText)
    val newElapsed = state.elapsedSeconds + dt
    val combinedMultiplier = studyBubbleCombinedSpeedMultiplier(
        spaceMultiplier = speedMultiplier,
        correctBoostRemainingSeconds = state.correctBoostRemainingSeconds,
    )
    val speed = studyBubbleTravelSpeed(newElapsed, combinedMultiplier)
    val nextCorrectBoostRemaining = (state.correctBoostRemainingSeconds - dt).coerceAtLeast(0.0)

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
    val nextHurtCount = state.hurtCount + if (missedRightBubble) 1 else 0
    val nextExtraLifeFlash = (state.extraLifeFlashSeconds - dt).coerceAtLeast(0.0)
    val nextMissCount = state.missCount + if (missedRightBubble) 1 else 0

    if (lives == 0) {
        return state.copy(
            phase = StudyBubblesPhase.GAME_OVER,
            lives = 0,
            elapsedSeconds = newElapsed,
            bubbles = survivingBubbles,
            hurtFlashSeconds = nextHurtFlash,
            hurtCount = nextHurtCount,
            extraLifeFlashSeconds = nextExtraLifeFlash,
            missCount = nextMissCount,
            correctBoostRemainingSeconds = nextCorrectBoostRemaining,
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
            queue = ensureStudyBubblesPlannedAhead(state.sentences, prompt, emptyList(), random)
        }
    }

    var spawnDist = state.distanceUntilNextSpawn - speed * dt
    var nextId = state.nextBubbleId
    var lastLane = state.lastSpawnLane

    while (spawnDist <= 0.0 && state.sentences.isNotEmpty()) {
        queue = ensureStudyBubblesPlannedAhead(state.sentences, prompt, queue, random)
        val entry = queue.firstOrNull() ?: break
        queue = queue.drop(1)
        val overshoot = (-spawnDist).coerceIn(0.0, 0.03)
        val spawnX = (1.0 - overshoot).coerceIn(0.97, 1.0)
        val spawned = createBubbleItem(nextId++, entry, spawnX, survivingBubbles, lastLane, random)
        survivingBubbles += spawned
        lastLane = spawned.lane
        spawnDist += nextSpawnSpacing(random)
    }

    if (state.sentences.isNotEmpty()) {
        queue = ensureStudyBubblesPlannedAhead(state.sentences, prompt, queue, random)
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
        hurtCount = nextHurtCount,
        extraLifeFlashSeconds = nextExtraLifeFlash,
        missCount = nextMissCount,
        correctBoostRemainingSeconds = nextCorrectBoostRemaining,
    )
}

internal fun studyBubbleStyleValue(
    bubble: StudyBubbleItem,
    elapsedSeconds: Double,
): String {
    val bobOffsetPx = sin(elapsedSeconds * 1.9 + bubble.bobPhase) * 5.0
    val wrongShakePx = if (bubble.wrongFlashSeconds > 0.0) {
        val progress = 1.0 - (bubble.wrongFlashSeconds / STUDY_BUBBLES_WRONG_FLASH_SECONDS)
        sin(progress * PI * 4.0) * 8.0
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
    val xCqw = bubble.x * 100.0
    val translateXPercent = (bubble.x - 1.0) * 100.0
    return "top:${bubble.yPercent}%;" +
        "transform:translate3d(calc(${xCqw}cqw + ${translateXPercent}% + ${wrongShakePx}px)," +
        "calc(-50% + ${bobOffsetPx}px),0) scale($scale)"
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
    val speechController = remember(session.text, session.textLanguageTag) {
        StudyBubblesSpeechController(
            scope = scope,
            textLanguageTag = session.textLanguageTag,
        )
    }

    var generating by remember(session.text) { mutableStateOf(false) }
    var generateError by remember(session.text) { mutableStateOf<String?>(null) }
    var gameNonce by remember(session.text) { mutableStateOf(0) }
    var lowFpsEffects by remember { mutableStateOf(false) }
    val fpsMonitor = remember { StudyBubblesFpsMonitor() }
    var state by remember(session.text, gameNonce) {
        mutableStateOf(StudyBubblesGameState(sentences = sentences))
    }

    var shellElement by remember { mutableStateOf<HTMLElement?>(null) }
    var isFullscreen by remember { mutableStateOf(false) }
    var speedBoost by remember { mutableStateOf(false) }
    val latestFullscreen by rememberUpdatedState(isFullscreen)
    val latestShell by rememberUpdatedState(shellElement)
    val latestSpeedBoost by rememberUpdatedState(speedBoost)
    val latestPhase by rememberUpdatedState(state.phase)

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

    LaunchedEffect(session.text, session.textLanguageTag, sentences, meaningsStillLoading) {
        if (!meaningsStillLoading && sentences.isNotEmpty()) {
            speechController.preload(sentences, state.currentPrompt)
        }
    }

    DisposableEffect(speechController) {
        onDispose {
            speechController.reset()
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
            if (fpsMonitor.sample(nowMs)) lowFpsEffects = true
            val prev = lastTimeMs
            lastTimeMs = nowMs
            if (prev != null) {
                val dt = ((nowMs - prev) / 1_000.0).coerceIn(0.0, 0.1)
                if (dt > 0.0) {
                    val multiplier = if (latestSpeedBoost) {
                        STUDY_BUBBLES_SPACE_SPEED_MULTIPLIER
                    } else {
                        1.0
                    }
                    state = stepStudyBubbles(state, dt, speedMultiplier = multiplier)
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
        val onKeyDown: (Event) -> Unit = { event ->
            val keyboard = event.unsafeCast<KeyboardEvent>()
            val key = keyboard.key
            if ((key == "Escape" || key == "Esc") && latestFullscreen) {
                isFullscreen = false
                exitWatchFullscreen()
            }
            if (
                isStudyBubblesBoostKey(key, keyboard.code) &&
                latestPhase == StudyBubblesPhase.PLAYING &&
                !isStudyBubblesTypingTarget()
            ) {
                keyboard.preventDefault()
                if (!keyboard.repeat) {
                    speedBoost = true
                }
            }
        }
        val onKeyUp: (Event) -> Unit = { event ->
            val keyboard = event.unsafeCast<KeyboardEvent>()
            if (isStudyBubblesBoostKey(keyboard.key, keyboard.code)) {
                speedBoost = false
            }
        }
        val onBlur: (Event) -> Unit = {
            speedBoost = false
        }
        val onFullscreen: (Event) -> Unit = {
            val current = currentFullscreenElement()
            val element = latestShell
            when {
                element != null && current === element -> isFullscreen = true
                latestFullscreen && current == null -> isFullscreen = false
            }
        }
        window.addEventListener("keydown", onKeyDown)
        window.addEventListener("keyup", onKeyUp)
        window.addEventListener("blur", onBlur)
        document.addEventListener("fullscreenchange", onFullscreen)
        document.addEventListener("webkitfullscreenchange", onFullscreen)
        onDispose {
            window.removeEventListener("keydown", onKeyDown)
            window.removeEventListener("keyup", onKeyUp)
            window.removeEventListener("blur", onBlur)
            document.removeEventListener("fullscreenchange", onFullscreen)
            document.removeEventListener("webkitfullscreenchange", onFullscreen)
            if (latestShell != null && currentFullscreenElement() === latestShell) exitWatchFullscreen()
            speedBoost = false
        }
    }

    val totalGoal = sentences.size * STUDY_BUBBLES_REQUIRED_TAPS
    val masteredTaps = sentences.sumOf { sentence ->
        (state.tapCounts[sentence.id] ?: 0).coerceAtMost(STUDY_BUBBLES_REQUIRED_TAPS)
    }

    Div(attrs = {
        classes(Styles.studyBubblesShell)
        if (lowFpsEffects) classes(Styles.studyBubblesLowFps)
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
                        if (state.hurtFlashSeconds > 0.0) classes(Styles.studyBubblesLivesHurt)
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
            if (state.hurtFlashSeconds > 0.0) {
                if (state.hurtCount % 2 == 0) {
                    classes(Styles.studyBubblesStageHurtAlt)
                } else {
                    classes(Styles.studyBubblesStageHurt)
                }
            }
        }) {
            Div(attrs = { classes(Styles.studyBubblesSky) }) {
                if (state.hurtFlashSeconds > 0.0) {
                    key(state.hurtCount) {
                        Div(attrs = {
                            classes(Styles.studyBubblesSkyHurtFlash)
                            attr("aria-hidden", "true")
                        })
                    }
                }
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
                        val styleValue = studyBubbleStyleValue(bubble, state.elapsedSeconds)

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
                                speechController.onTapOutcome(bubble.targetText, outcome.result)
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
                                        speechController.prepareGesture()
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
                                        speechController.reset()
                                        speechController.prepareGesture()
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
                                        speechController.reset()
                                        speechController.prepareGesture()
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
        sweep(startFreq = 195.0, endFreq = 110.0, durationMs = 240, volume = 0.11, waveType = "sawtooth")
        sweep(startFreq = 125.0, endFreq = 72.0, durationMs = 260, volume = 0.10, startDelayMs = 30)
    }

    fun miss() {
        sweep(startFreq = 250.0, endFreq = 115.0, durationMs = 280, volume = 0.11, waveType = "triangle")
        sweep(startFreq = 135.0, endFreq = 78.0, durationMs = 290, volume = 0.10, startDelayMs = 45)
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
