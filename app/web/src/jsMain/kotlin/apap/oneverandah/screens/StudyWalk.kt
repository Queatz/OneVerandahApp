package apap.oneverandah.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import apap.oneverandah.Styles
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.i18n.UiStrings
import kotlin.js.Date
import kotlinx.coroutines.delay
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text

internal data class StudyWalkWord(
    val text: String,
    val emojis: List<String>,
    val sentenceIndex: Int,
    val tokenIndex: Int,
)

internal data class StudyWalkStreamToken(
    val text: String,
    val wordIndex: Int? = null,
)

internal data class StudyWalkEmojiBob(
    val durationMs: Int,
    val delayMs: Int,
)

internal enum class StudyWalkPhase { READY, PRACTICE, CHALLENGE, WAITING }

internal data class StudyWalkProgress(
    val phase: StudyWalkPhase = StudyWalkPhase.READY,
    val wordIndex: Int = 0,
    val elapsedMs: Long = 0L,
    val revealed: Boolean = false,
    val jumpTargetMs: Long? = null,
)

internal data class StudyWalkTick(
    val progress: StudyWalkProgress,
    val speakWord: Boolean = false,
)

internal const val STUDY_WALK_START_OFFSET_PERCENT = 110.0
internal const val STUDY_WALK_CENTER_PERCENT = 50.0
internal const val STUDY_WALK_EXIT_OFFSET_PERCENT = -100.0
internal const val STUDY_WALK_TOKEN_SPACING_PERCENT = 50.0
internal const val STUDY_WALK_SPEED_PERCENT_PER_SECOND = 20.0 / 3.0
internal const val STUDY_WALK_SPEED_BOOST_MULTIPLIER = 4L
internal const val STUDY_WALK_JUMP_SPEED_MULTIPLIER = 24L
internal const val STUDY_WALK_JUMP_EASE_MS = 1_500L
internal const val STUDY_WALK_JUMP_MIN_MULTIPLIER = 2L
internal const val STUDY_WALK_TAP_MAX_MS = 250L
private const val STUDY_WALK_TICK_MS = 40L

internal fun studyWalkStreamTokens(words: List<StudyWalkWord>): List<StudyWalkStreamToken> = buildList {
    words.forEachIndexed { wordIndex, word ->
        word.emojis.forEach { emoji -> add(StudyWalkStreamToken(emoji)) }
        add(StudyWalkStreamToken(word.text, wordIndex))
    }
}

internal fun studyWalkTokenOffsetPercent(tokenIndex: Int, elapsedMs: Long): Double =
    STUDY_WALK_START_OFFSET_PERCENT + tokenIndex * STUDY_WALK_TOKEN_SPACING_PERCENT -
            elapsedMs.coerceAtLeast(0L) / 1_000.0 * STUDY_WALK_SPEED_PERCENT_PER_SECOND

internal fun studyWalkEmojiBob(token: StudyWalkStreamToken, tokenIndex: Int): StudyWalkEmojiBob? {
    if (token.wordIndex != null) return null
    val index = tokenIndex.coerceAtLeast(0)
    return StudyWalkEmojiBob(
        durationMs = 1_800 + (index % 5) * 400,
        delayMs = (index * 370) % 2_200,
    )
}

internal fun studyWalkWordMidpointMs(words: List<StudyWalkWord>, wordIndex: Int): Long? {
    val tokenIndex = studyWalkStreamTokens(words).indexOfFirst { it.wordIndex == wordIndex }
    if (tokenIndex < 0) return null
    val distance = STUDY_WALK_START_OFFSET_PERCENT + tokenIndex * STUDY_WALK_TOKEN_SPACING_PERCENT -
            STUDY_WALK_CENTER_PERCENT
    return kotlin.math.ceil(distance / STUDY_WALK_SPEED_PERCENT_PER_SECOND * 1_000.0).toLong()
}

internal fun studyWalkStageEndMs(words: List<StudyWalkWord>): Long {
    val lastTokenIndex = studyWalkStreamTokens(words).lastIndex
    if (lastTokenIndex < 0) return 0L
    val distance = STUDY_WALK_START_OFFSET_PERCENT + lastTokenIndex * STUDY_WALK_TOKEN_SPACING_PERCENT -
            STUDY_WALK_EXIT_OFFSET_PERCENT
    return kotlin.math.ceil(distance / STUDY_WALK_SPEED_PERCENT_PER_SECOND * 1_000.0).toLong()
}

internal fun startStudyWalk(progress: StudyWalkProgress, wordCount: Int): StudyWalkProgress =
    if (progress.phase == StudyWalkPhase.READY && wordCount > 0) {
        StudyWalkProgress(phase = StudyWalkPhase.PRACTICE)
    } else {
        progress
    }

internal fun studyWalkJumpSpeedMultiplier(remainingMs: Long): Long {
    if (remainingMs >= STUDY_WALK_JUMP_EASE_MS) return STUDY_WALK_JUMP_SPEED_MULTIPLIER
    val eased = STUDY_WALK_JUMP_SPEED_MULTIPLIER * remainingMs.coerceAtLeast(0L) / STUDY_WALK_JUMP_EASE_MS
    return eased.coerceAtLeast(STUDY_WALK_JUMP_MIN_MULTIPLIER)
}

internal fun advanceStudyWalk(
    progress: StudyWalkProgress,
    elapsedMs: Long,
    words: List<StudyWalkWord>,
    speedMultiplier: Long = 1L,
): StudyWalkTick {
    if (words.isEmpty() || progress.phase !in setOf(StudyWalkPhase.PRACTICE, StudyWalkPhase.CHALLENGE)) {
        return StudyWalkTick(progress)
    }
    val jumpTargetMs = progress.jumpTargetMs
    val remainingMs = jumpTargetMs?.let { (it - progress.elapsedMs).coerceAtLeast(0L) }
    val effectiveMultiplier =
        if (remainingMs != null) studyWalkJumpSpeedMultiplier(remainingMs) else speedMultiplier.coerceAtLeast(1L)
    val scaledMs = elapsedMs.coerceAtLeast(0L) * effectiveMultiplier
    val deltaMs = if (remainingMs != null) minOf(scaledMs, remainingMs) else scaledMs
    val elapsed = progress.elapsedMs + deltaMs
    val stageEndMs = studyWalkStageEndMs(words)
    if (progress.phase == StudyWalkPhase.PRACTICE) {
        val midpointMs = studyWalkWordMidpointMs(words, progress.wordIndex)
        val speakWord = midpointMs != null && progress.elapsedMs < midpointMs && elapsed >= midpointMs
        if (elapsed >= stageEndMs) {
            return StudyWalkTick(StudyWalkProgress(phase = StudyWalkPhase.CHALLENGE), speakWord)
        }
        return StudyWalkTick(
            progress.copy(
                elapsedMs = elapsed,
                wordIndex = if (speakWord) progress.wordIndex + 1 else progress.wordIndex,
                jumpTargetMs = jumpTargetMs?.takeIf { elapsed < it },
            ),
            speakWord,
        )
    }

    val nextChallengeWordIndex = progress.wordIndex + if (progress.revealed) 1 else 0
    val nextMidpointMs = studyWalkWordMidpointMs(words, nextChallengeWordIndex)
    if (nextMidpointMs != null && progress.elapsedMs < nextMidpointMs && elapsed >= nextMidpointMs) {
        return StudyWalkTick(
            progress.copy(
                phase = StudyWalkPhase.WAITING,
                wordIndex = nextChallengeWordIndex,
                elapsedMs = nextMidpointMs,
                revealed = false,
                jumpTargetMs = null,
            ),
        )
    }

    if (elapsed >= stageEndMs) return StudyWalkTick(StudyWalkProgress())
    return StudyWalkTick(progress.copy(elapsedMs = elapsed, jumpTargetMs = jumpTargetMs?.takeIf { elapsed < it }))
}

internal fun jumpStudyWalk(progress: StudyWalkProgress, words: List<StudyWalkWord>): StudyWalkProgress {
    if (words.isEmpty()) return progress
    val nextWordIndex = when (progress.phase) {
        StudyWalkPhase.PRACTICE -> progress.wordIndex
        StudyWalkPhase.CHALLENGE -> progress.wordIndex + if (progress.revealed) 1 else 0
        else -> return progress
    }
    val targetMs = studyWalkWordMidpointMs(words, nextWordIndex) ?: studyWalkStageEndMs(words)
    return if (targetMs > progress.elapsedMs) progress.copy(jumpTargetMs = targetMs) else progress
}

internal fun revealStudyWalkWord(progress: StudyWalkProgress): StudyWalkProgress =
    if (progress.phase == StudyWalkPhase.WAITING) {
        progress.copy(phase = StudyWalkPhase.CHALLENGE, revealed = true)
    } else {
        progress
    }

@Composable
internal fun StudyWalkTab(
    words: List<StudyWalkWord>,
    session: StudySessionResponse,
    strings: UiStrings,
    opened: Boolean,
    onRetry: ((() -> Unit) -> Unit),
    onSpeakWord: (StudyWalkWord) -> Unit,
) {
    val copy = strings.chatWalk
    val latestOnSpeakWord by rememberUpdatedState(onSpeakWord)
    var pressedAtMs by remember(session.text) { mutableStateOf<Long?>(null) }
    val latestPressedAtMs by rememberUpdatedState(pressedAtMs)
    var progress by remember(session.text) { mutableStateOf(StudyWalkProgress()) }
    val streamTokens = studyWalkStreamTokens(words)

    LaunchedEffect(progress.phase, progress.wordIndex, progress.revealed, words.size, streamTokens.size) {
        while (progress.phase == StudyWalkPhase.PRACTICE || progress.phase == StudyWalkPhase.CHALLENGE) {
            delay(STUDY_WALK_TICK_MS)
            val previousIndex = progress.wordIndex
            val pressStart = latestPressedAtMs
            val speedMultiplier =
                if (pressStart != null && Date.now().toLong() - pressStart >= STUDY_WALK_TAP_MAX_MS) {
                    STUDY_WALK_SPEED_BOOST_MULTIPLIER
                } else {
                    1L
                }
            val tick = advanceStudyWalk(progress, STUDY_WALK_TICK_MS, words, speedMultiplier)
            progress = tick.progress
            if (tick.speakWord) words.getOrNull(previousIndex)?.let(latestOnSpeakWord)
        }
    }

    fun releaseWalkPress() {
        val pressStart = pressedAtMs
        pressedAtMs = null
        if (pressStart != null && Date.now().toLong() - pressStart < STUDY_WALK_TAP_MAX_MS) {
            progress = jumpStudyWalk(progress, words)
        }
    }

    Div(attrs = { classes(Styles.studyWalkWrap) }) {
        when {
            !opened -> {
                Div(attrs = { classes(Styles.studyWalkStart) }) {
                    Span(attrs = { classes(Styles.studyWalkIcon) }) { Text("🚶") }
                    P(attrs = { classes(Styles.studyWalkTitle) }) { Text(copy.title) }
                    P(attrs = { classes(Styles.studyWalkHint) }) { Text(copy.hint) }
                }
            }
            session.wordEmojis == null && session.wordEmojisFailed -> {
                Div(attrs = { classes(Styles.studyWalkMessage) }) {
                    P { Text(copy.error) }
                    Button(attrs = {
                        classes(Styles.studyWalkPrimary)
                        attr("type", "button")
                        onClick { onRetry {} }
                    }) { Text(copy.retry) }
                }
            }
            session.wordEmojis == null -> Div(attrs = { classes(Styles.studyWalkMessage) }) {
                Span(attrs = { classes(Styles.chatStatus) }) { Text(copy.preparing) }
            }
            words.isEmpty() -> Div(attrs = { classes(Styles.studyWalkMessage) }) {
                P { Text(copy.empty) }
            }
            progress.phase == StudyWalkPhase.READY -> {
                Div(attrs = { classes(Styles.studyWalkStart) }) {
                    Span(attrs = { classes(Styles.studyWalkIcon) }) { Text("🚶") }
                    P(attrs = { classes(Styles.studyWalkTitle) }) { Text(copy.title) }
                    P(attrs = { classes(Styles.studyWalkHint) }) { Text(copy.hint) }
                    Button(attrs = {
                        classes(Styles.studyWalkPrimary)
                        attr("type", "button")
                        onClick { progress = startStudyWalk(progress, words.size) }
                    }) { Text(copy.startPractice) }
                }
            }
            else -> {
                Div(attrs = {
                    classes(Styles.studyWalkStage)
                    attr("aria-label", if (progress.phase == StudyWalkPhase.PRACTICE) copy.practice else copy.challenge)
                }) {
                    Div(attrs = {
                        classes(Styles.studyWalkSky)
                        onMouseDown { pressedAtMs = Date.now().toLong() }
                        onMouseUp { releaseWalkPress() }
                        onMouseLeave { pressedAtMs = null }
                        onTouchStart { pressedAtMs = Date.now().toLong() }
                        onTouchEnd { releaseWalkPress() }
                        onTouchCancel { pressedAtMs = null }
                    }) {
                        P(attrs = { classes(Styles.studyWalkStageLabel) }) {
                            Text(if (progress.phase == StudyWalkPhase.PRACTICE) copy.practice else copy.challenge)
                        }
                        streamTokens.forEachIndexed { tokenIndex, token ->
                            val wordIndex = token.wordIndex
                            val isChallengeWord = wordIndex != null &&
                                    progress.phase in setOf(StudyWalkPhase.CHALLENGE, StudyWalkPhase.WAITING)
                            val isRevealed = wordIndex != null &&
                                    (wordIndex < progress.wordIndex || (wordIndex == progress.wordIndex && progress.revealed))
                            val left = studyWalkTokenOffsetPercent(tokenIndex, progress.elapsedMs)
                            if (isChallengeWord && !isRevealed) {
                                val isCurrentQuestion = wordIndex == progress.wordIndex
                                Button(attrs = {
                                    classes(Styles.studyWalkQuestion, Styles.studyWalkToken)
                                    style { property("left", "$left%") }
                                    attr("type", "button")
                                    attr("aria-label", copy.tapReveal)
                                    if (!isCurrentQuestion || progress.phase != StudyWalkPhase.WAITING) attr("disabled", "")
                                    onMouseDown {
                                        it.stopPropagation()
                                        pressedAtMs = null
                                    }
                                    onTouchStart {
                                        it.stopPropagation()
                                        pressedAtMs = null
                                    }
                                    onClick {
                                        it.stopPropagation()
                                        pressedAtMs = null
                                        if (progress.phase == StudyWalkPhase.WAITING && isCurrentQuestion) {
                                            progress = revealStudyWalkWord(progress)
                                            words.getOrNull(progress.wordIndex)?.let(latestOnSpeakWord)
                                        }
                                    }
                                }) { Text("?") }
                            } else {
                                Span(attrs = {
                                    classes(Styles.studyWalkToken)
                                    if (wordIndex != null) classes(Styles.studyWalkWord)
                                    style { property("left", "$left%") }
                                }) {
                                    val bob = studyWalkEmojiBob(token, tokenIndex)
                                    if (bob == null) {
                                        Text(token.text)
                                    } else {
                                        Span(attrs = {
                                            classes(Styles.studyWalkEmoji)
                                            style {
                                                property("animation-duration", "${bob.durationMs}ms")
                                                property("animation-delay", "${bob.delayMs}ms")
                                            }
                                        }) { Text(token.text) }
                                    }
                                }
                            }
                        }
                    }
                    if (progress.phase == StudyWalkPhase.WAITING) {
                        P(attrs = { classes(Styles.studyWalkTapHint) }) { Text(copy.tapReveal) }
                    }
                }
            }
        }
    }
}