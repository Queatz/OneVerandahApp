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

internal fun advanceStudyWalk(
    progress: StudyWalkProgress,
    elapsedMs: Long,
    words: List<StudyWalkWord>,
    speedMultiplier: Long = 1L,
): StudyWalkTick {
    if (words.isEmpty() || progress.phase !in setOf(StudyWalkPhase.PRACTICE, StudyWalkPhase.CHALLENGE)) {
        return StudyWalkTick(progress)
    }
    val elapsed = progress.elapsedMs + elapsedMs.coerceAtLeast(0L) * speedMultiplier.coerceAtLeast(1L)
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
            ),
        )
    }

    if (elapsed >= stageEndMs) return StudyWalkTick(StudyWalkProgress())
    return StudyWalkTick(progress.copy(elapsedMs = elapsed))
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
    var speedingUp by remember(session.text) { mutableStateOf(false) }
    val latestSpeedingUp by rememberUpdatedState(speedingUp)
    var progress by remember(session.text) { mutableStateOf(StudyWalkProgress()) }
    val streamTokens = studyWalkStreamTokens(words)

    LaunchedEffect(progress.phase, progress.wordIndex, progress.revealed, words.size, streamTokens.size) {
        while (progress.phase == StudyWalkPhase.PRACTICE || progress.phase == StudyWalkPhase.CHALLENGE) {
            delay(STUDY_WALK_TICK_MS)
            val previousIndex = progress.wordIndex
            val speedMultiplier = if (latestSpeedingUp) STUDY_WALK_SPEED_BOOST_MULTIPLIER else 1L
            val tick = advanceStudyWalk(progress, STUDY_WALK_TICK_MS, words, speedMultiplier)
            progress = tick.progress
            if (tick.speakWord) words.getOrNull(previousIndex)?.let(latestOnSpeakWord)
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
                        onMouseDown { speedingUp = true }
                        onMouseUp { speedingUp = false }
                        onMouseLeave { speedingUp = false }
                        onTouchStart { speedingUp = true }
                        onTouchEnd { speedingUp = false }
                        onTouchCancel { speedingUp = false }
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
                                        speedingUp = false
                                    }
                                    onTouchStart {
                                        it.stopPropagation()
                                        speedingUp = false
                                    }
                                    onClick {
                                        it.stopPropagation()
                                        speedingUp = false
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