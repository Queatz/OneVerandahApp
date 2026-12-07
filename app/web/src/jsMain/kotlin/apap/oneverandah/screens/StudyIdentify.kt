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
import apap.oneverandah.api.SpeechRequest
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyTokenStatus
import apap.oneverandah.api.wordEmojisFor
import apap.oneverandah.i18n.UiStrings
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.web.attributes.ref
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Img
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.Event
import kotlin.random.Random

internal const val STUDY_IDENTIFY_COIN_SPACING_PX = 168
internal const val STUDY_IDENTIFY_STAGGER_PX = 26
internal const val STUDY_IDENTIFY_ANSWER_HOLD_MS = 850L

internal data class StudyIdentifyWord(
    val text: String,
    val imageUrl: String? = null,
)

internal data class StudyIdentifyCoin(
    val word: StudyIdentifyWord,
    val xPercent: Double,
    val topPx: Int,
)

internal data class StudyIdentifyFullscreenShift(
    val xPx: Double,
    val yPx: Int,
)

internal enum class StudyIdentifyPhase { EXAMINE, QUIZ }

internal data class StudyIdentifyProgress(
    val phase: StudyIdentifyPhase = StudyIdentifyPhase.EXAMINE,
    val flippedCoinIndexes: Set<Int> = emptySet(),
    val quizOrder: List<Int> = emptyList(),
    val quizPosition: Int = 0,
    val revealedCoinIndex: Int? = null,
)

internal fun studyIdentifyColumnCount(wordCount: Int): Int = when {
    wordCount <= 1 -> 1
    wordCount <= 4 -> 2
    else -> 3
}

internal fun layoutStudyIdentifyCoins(
    words: List<StudyIdentifyWord>,
    random: Random = Random.Default,
): List<StudyIdentifyCoin> {
    val shuffled = words.shuffled(random)
    val columns = studyIdentifyColumnCount(shuffled.size)
    return shuffled.mapIndexed { index, word ->
        val row = index / columns
        val col = index % columns
        val itemsInRow = (shuffled.size - row * columns).coerceAtMost(columns)
        val columnSpan = if (itemsInRow <= 1) 0.0 else 56.0 / (itemsInRow - 1)
        val xBase = 22.0 + col * columnSpan + if (row % 2 == 1) 5.5 else 0.0
        StudyIdentifyCoin(
            word = word,
            xPercent = (xBase + random.nextDouble(-3.4, 3.4)).coerceIn(18.0, 82.0),
            topPx = row * STUDY_IDENTIFY_COIN_SPACING_PX +
                (if (col % 2 == 1) STUDY_IDENTIFY_STAGGER_PX else 0) +
                random.nextInt(0, 16),
        )
    }
}

internal fun studyIdentifyFullscreenShift(coin: StudyIdentifyCoin): StudyIdentifyFullscreenShift =
    StudyIdentifyFullscreenShift(
        xPx = (coin.xPercent - 50.0) * 0.5,
        yPx = coin.topPx % STUDY_IDENTIFY_COIN_SPACING_PX,
    )

internal fun updateStudyIdentifyCoinImages(
    coins: List<StudyIdentifyCoin>,
    words: List<StudyIdentifyWord>,
): List<StudyIdentifyCoin> {
    val imageUrls = words.associate { it.text to it.imageUrl }
    return coins.map { coin ->
        coin.copy(word = coin.word.copy(imageUrl = imageUrls[coin.word.text]))
    }
}

internal fun startStudyIdentify(
    progress: StudyIdentifyProgress,
    coinCount: Int,
    random: Random = Random.Default,
): StudyIdentifyProgress = if (progress.phase == StudyIdentifyPhase.EXAMINE && coinCount > 0) {
    StudyIdentifyProgress(
        phase = StudyIdentifyPhase.QUIZ,
        quizOrder = (0 until coinCount).shuffled(random),
    )
} else {
    progress
}

internal fun flipStudyIdentifyCoin(
    progress: StudyIdentifyProgress,
    coinIndex: Int,
    coinCount: Int,
): StudyIdentifyProgress {
    if (coinIndex !in 0 until coinCount) return progress
    return when (progress.phase) {
        StudyIdentifyPhase.EXAMINE -> {
            val flipped = progress.flippedCoinIndexes.toMutableSet()
            if (!flipped.add(coinIndex)) flipped.remove(coinIndex)
            progress.copy(flippedCoinIndexes = flipped)
        }
        StudyIdentifyPhase.QUIZ -> {
            val activeCoin = progress.quizOrder.getOrNull(progress.quizPosition)
            if (coinIndex == activeCoin && progress.revealedCoinIndex == null) {
                progress.copy(revealedCoinIndex = coinIndex)
            } else {
                progress
            }
        }
    }
}

internal fun studyIdentifyCoinShowsWord(
    progress: StudyIdentifyProgress,
    coinIndex: Int,
): Boolean = when (progress.phase) {
    StudyIdentifyPhase.EXAMINE -> coinIndex in progress.flippedCoinIndexes
    StudyIdentifyPhase.QUIZ -> coinIndex == progress.revealedCoinIndex
}

internal fun unflipStudyIdentifyCoin(
    progress: StudyIdentifyProgress,
    coinIndex: Int,
): StudyIdentifyProgress = if (
    progress.phase == StudyIdentifyPhase.EXAMINE && coinIndex in progress.flippedCoinIndexes
) {
    progress.copy(flippedCoinIndexes = progress.flippedCoinIndexes - coinIndex)
} else {
    progress
}

internal fun advanceStudyIdentify(
    progress: StudyIdentifyProgress,
): StudyIdentifyProgress {
    if (progress.phase != StudyIdentifyPhase.QUIZ || progress.revealedCoinIndex == null) return progress
    val nextPosition = progress.quizPosition + 1
    return if (nextPosition >= progress.quizOrder.size) {
        StudyIdentifyProgress()
    } else {
        progress.copy(quizPosition = nextPosition, revealedCoinIndex = null)
    }
}

@Composable
internal fun StudyIdentifyTab(
    session: StudySessionResponse,
    anyLoading: Boolean,
    strings: UiStrings,
) {
    val vocabulary = studyVocabularyRows(session.sentences)
    val words = remember(vocabulary, session.sentences) {
        vocabulary.mapNotNull { row ->
            val sentence = session.sentences.getOrNull(row.sentenceIndex) ?: return@mapNotNull null
            val token = sentence.tokens.getOrNull(row.tokenIndex)
            StudyIdentifyWord(
                text = row.word,
                imageUrl = row.imageUrl?.takeIf(String::isNotBlank)
                    ?: token?.imageUrl?.takeIf(String::isNotBlank)
                    ?: sentence.imageUrl?.takeIf(String::isNotBlank),
            )
        }
    }
    var shuffleNonce by remember(session.text) { mutableStateOf(0) }
    val wordKeys = words.map { it.text }
    val coinLayout = remember(session.text, wordKeys, shuffleNonce) { layoutStudyIdentifyCoins(words) }
    val coins = remember(coinLayout, words) { updateStudyIdentifyCoinImages(coinLayout, words) }
    var progress by remember(session.text, shuffleNonce) { mutableStateOf(StudyIdentifyProgress()) }
    val coinElements = remember { mutableMapOf<Int, HTMLElement>() }
    var identifyElement by remember { mutableStateOf<HTMLElement?>(null) }
    var isFullscreen by remember { mutableStateOf(false) }
    val latestFullscreen by rememberUpdatedState(isFullscreen)
    val latestElement by rememberUpdatedState(identifyElement)
    val speechUrls = remember(session.text, session.textLanguageTag) { mutableMapOf<String, String>() }
    var examineSpeechJob by remember(session.text, session.textLanguageTag) { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    val copy = strings.chatIdentify
    val hasPendingWords = session.sentences.any { sentence -> sentence.tokens.any { it.status == StudyTokenStatus.PENDING } }
    val activeCoinIndex = progress.quizOrder.getOrNull(progress.quizPosition)

    suspend fun speechUrl(text: String): String? {
        val spokenText = text.trim()
        if (spokenText.isEmpty()) return null
        speechUrls[spokenText]?.let { return it }
        return try {
            loadStudySpeechDataUrl(SpeechRequest(spokenText, session.textLanguageTag))
                .also { speechUrls[spokenText] = it }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Throwable) {
            null
        }
    }

    fun speakWord(text: String) {
        scope.launch {
            speechUrl(text)?.let { playAudio(it, restart = true) }
        }
    }

    suspend fun speakWordUntilFinished(text: String): Boolean {
        return try {
            val url = withTimeoutOrNull(15_000L) { speechUrl(text) } ?: return false
            val playbackEnded = CompletableDeferred<Unit>()
            playAudio(url, restart = true, onEnded = {
                if (!playbackEnded.isCompleted) playbackEnded.complete(Unit)
            })
            withTimeoutOrNull(15_000L) {
                playbackEnded.await()
                true
            } ?: false
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Throwable) {
            false
        }
    }

    fun speakExaminedWord(text: String, coinIndex: Int) {
        examineSpeechJob?.cancel()
        examineSpeechJob = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                if (!speakWordUntilFinished(text)) delay(STUDY_IDENTIFY_ANSWER_HOLD_MS)
            } finally {
                progress = unflipStudyIdentifyCoin(progress, coinIndex)
            }
        }
    }

    LaunchedEffect(progress.phase, progress.quizPosition) {
        if (progress.phase == StudyIdentifyPhase.QUIZ) {
            activeCoinIndex?.let { coinElements[it]?.scrollIntoView() }
        }
    }
    LaunchedEffect(progress) {
        if (progress.phase == StudyIdentifyPhase.QUIZ && progress.revealedCoinIndex != null) {
            delay(STUDY_IDENTIFY_ANSWER_HOLD_MS)
            val next = advanceStudyIdentify(progress)
            if (next.phase == StudyIdentifyPhase.EXAMINE) {
                shuffleNonce += 1
            } else {
                progress = next
            }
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
        classes(Styles.studyIdentifyShell)
        if (isFullscreen) classes(Styles.studyIdentifyFullscreen)
        ref { element ->
            identifyElement = element
            onDispose { if (identifyElement === element) identifyElement = null }
        }
    }) {
        Div(attrs = { classes(Styles.studyIdentifyHeader) }) {
            Span(attrs = { classes(Styles.studyIdentifyTitle) }) { Text(copy.tab) }
            if (progress.phase == StudyIdentifyPhase.QUIZ) {
                Span(attrs = { classes(Styles.studyIdentifyProgress) }) {
                    Text(copy.progress((progress.quizPosition + 1).coerceAtMost(coins.size), coins.size))
                }
            }
            Button(attrs = {
                classes(Styles.studyIdentifyIconButton)
                attr("type", "button")
                attr("aria-label", if (isFullscreen) strings.chatWatchExitFullscreen else strings.chatWatchFullscreen)
                attr("aria-pressed", isFullscreen.toString())
                onClick {
                    if (isFullscreen) {
                        isFullscreen = false
                        exitWatchFullscreen()
                    } else {
                        identifyElement?.let(::requestWatchFullscreen)
                    }
                }
            }) { Text(if (isFullscreen) "⤢" else "⛶") }
        }
        P(attrs = { classes(Styles.studyIdentifyHint) }) {
            Text(if (progress.phase == StudyIdentifyPhase.EXAMINE) copy.instruction else copy.quizHint)
        }

        when {
            anyLoading || hasPendingWords -> {
                Div(attrs = { classes(Styles.studyIdentifyNotice) }) { Text(copy.preparing) }
            }
            coins.isEmpty() -> {
                Div(attrs = { classes(Styles.studyIdentifyNotice) }) { Text(copy.empty) }
            }
            else -> {
                val canvasHeight = (coins.maxOfOrNull { it.topPx } ?: 0) + STUDY_IDENTIFY_COIN_SPACING_PX
                Div(attrs = { classes(Styles.studyIdentifyStage) }) {
                    Div(attrs = {
                        classes(Styles.studyIdentifyCanvas)
                        attr("style", if (isFullscreen) "height:auto" else "height:${canvasHeight}px")
                    }) {
                        coins.forEachIndexed { index, coin ->
                            key(coin.word.text) {
                                val flipped = studyIdentifyCoinShowsWord(progress, index)
                                val isActive = progress.phase == StudyIdentifyPhase.QUIZ && index == activeCoinIndex
                                Button(attrs = {
                                    classes(Styles.studyIdentifyCoin)
                                    if (flipped) classes(Styles.studyIdentifyFlipped)
                                    if (isActive && !flipped) classes(Styles.studyIdentifyActive)
                                    attr("type", "button")
                                    val fullscreenShift = studyIdentifyFullscreenShift(coin)
                                    attr(
                                        "style",
                                        if (isFullscreen) {
                                            "left:auto;top:auto;--identify-shift-x:${fullscreenShift.xPx}px;--identify-shift-y:${fullscreenShift.yPx}px"
                                        } else {
                                            "left:${coin.xPercent}%;top:${coin.topPx}px"
                                        },
                                    )
                                    attr("aria-label", if (flipped) coin.word.text else copy.flipCoin)
                                    attr("aria-pressed", flipped.toString())
                                    ref { element ->
                                        coinElements[index] = element
                                        onDispose {
                                            if (coinElements[index] === element) coinElements.remove(index)
                                        }
                                    }
                                    onClick {
                                        IdentifySfx.unlock()
                                        val current = progress
                                        val wasShowingWord = studyIdentifyCoinShowsWord(current, index)
                                        val next = flipStudyIdentifyCoin(current, index, coins.size)
                                        progress = next
                                        if (!wasShowingWord && studyIdentifyCoinShowsWord(next, index)) {
                                            if (current.phase == StudyIdentifyPhase.EXAMINE) {
                                                speakExaminedWord(coin.word.text, index)
                                            } else {
                                                speakWord(coin.word.text)
                                            }
                                        }
                                        if (current.phase == StudyIdentifyPhase.EXAMINE) {
                                            IdentifySfx.flip()
                                        } else if (next != current) {
                                            IdentifySfx.correct()
                                        } else {
                                            IdentifySfx.incorrect()
                                        }
                                    }
                                }) {
                                    Div(attrs = { classes(Styles.studyIdentifyCoinInner) }) {
                                        Div(attrs = { classes(Styles.studyIdentifyCoinFace, Styles.studyIdentifyCoinPhoto) }) {
                                            if (coin.word.imageUrl != null) {
                                                Img(src = coin.word.imageUrl, alt = "", attrs = {
                                                    classes(Styles.studyIdentifyCoinImage)
                                                    ref { image ->
                                                        image.asDynamic().onerror = { }
                                                        onDispose { image.asDynamic().onerror = null }
                                                    }
                                                })
                                            } else {
                                                Span(attrs = { classes(Styles.studyIdentifyCoinPlaceholder) }) { Text("✦") }
                                            }
                                        }
                                        StudyWordEmojiRow(
                                            emojis = session.wordEmojisFor(coin.word.text),
                                            additionalClass = Styles.studyIdentifyCoinEmojis,
                                        )
                                        Div(attrs = { classes(Styles.studyIdentifyCoinFace, Styles.studyIdentifyCoinWord) }) {
                                            Span { Text(coin.word.text) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (progress.phase == StudyIdentifyPhase.EXAMINE) {
                    Div(attrs = { classes(Styles.studyIdentifyFooter) }) {
                        Button(attrs = {
                            classes(Styles.studyIdentifyPrimary)
                            attr("type", "button")
                            onClick {
                                IdentifySfx.unlock()
                                IdentifySfx.ready()
                                progress = startStudyIdentify(progress, coins.size)
                            }
                        }) { Text(copy.ready) }
                    }
                }
            }
        }
    }
}

private object IdentifySfx {
    private var context: dynamic = null

    fun unlock() {
        runCatching {
            if (context == null) context = newIdentifyAudioContext()
            context.resume()
        }
    }

    private fun tone(frequency: Double, durationMs: Int, volume: Double, startDelayMs: Int = 0) {
        runCatching {
            if (context == null) context = newIdentifyAudioContext()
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

    fun flip() = tone(480.0, 95, 0.02)
    fun correct() = tone(650.0, 135, 0.025)
    fun incorrect() = tone(245.0, 110, 0.015)
    fun ready() {
        tone(410.0, 120, 0.016)
        tone(540.0, 145, 0.016, startDelayMs = 85)
    }
}

private fun newIdentifyAudioContext(): dynamic = js("new (window.AudioContext || window.webkitAudioContext)()")