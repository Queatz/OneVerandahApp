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
import apap.oneverandah.api.SpeechRequest
import apap.oneverandah.api.SpeechWordTiming
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.i18n.UiStrings
import apap.oneverandah.state.StudyAudioCache
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLAudioElement
import org.w3c.dom.events.Event
import org.w3c.dom.events.KeyboardEvent
import kotlin.coroutines.resume
import kotlin.math.roundToInt

internal enum class StudyFluencyPhase { READY, LOADING, COUNTDOWN, RUNNING, LISTENING, COMPLETE }

internal data class StudyFluencyProgress(
    val stage: Int = 1,
    val phase: StudyFluencyPhase = StudyFluencyPhase.READY,
)

internal fun collectStudyFluencyTexts(session: StudySessionResponse): List<String> = buildList {
    fun addTargetText(rawText: String?) {
        val text = rawText.orEmpty().trim().replace(Regex("\\s+"), " ")
        if (text.isNotEmpty()) add(text)
    }

    if (session.sentences.isNotEmpty()) {
        session.sentences.forEach { addTargetText(it.text) }
    } else {
        addTargetText(session.text)
    }

    session.inspection?.sentences?.forEach { sentence -> addTargetText(sentence.sourceText) }
    session.describe.orEmpty().forEach { passage ->
        addTargetText(passage.text)
        passage.sentences.forEach { sentence -> addTargetText(sentence.sourceText) }
    }
    session.sentences.forEach { sentence ->
        sentence.tokens.forEach { token ->
            token.exampleSentences.forEach { example -> addTargetText(example.text) }
        }
    }
    session.practiceSentences.forEach { example -> addTargetText(example.text) }
    session.talkWorld?.scenes.orEmpty().forEach { scene ->
        scene.turns.forEach { turn ->
            addTargetText(turn.characterLine)
            addTargetText(turn.reply)
        }
    }
    session.comprehendWorld?.scenes.orEmpty().forEach { scene ->
        scene.objects.forEach { character ->
            addTargetText(character.targetName)
            addTargetText(character.spokenText)
            addTargetText(character.acceptSpokenText)
            addTargetText(character.declineSpokenText)
        }
    }
    session.examScene?.beats.orEmpty().forEach { beat -> addTargetText(beat.line) }
}.distinctBy { it.lowercase() }
    .sortedWith(compareBy<String> { it.length }.thenBy { it.lowercase() })

internal fun studyFluencyStageSpeed(stage: Int): Double = when (stage) {
    1, 2, 3 -> 0.6
    4, 5, 6 -> 0.8
    else -> 1.0
}

internal fun studyFluencyStageIsListening(stage: Int): Boolean = stage == 1 || stage == 4 || stage == 7

internal fun studyFluencyStageDurationMs(audioDurationMs: Int, stage: Int): Int =
    (audioDurationMs.coerceAtLeast(1) / studyFluencyStageSpeed(stage)).roundToInt().coerceAtLeast(1)

internal fun finishStudyFluencyCountdown(progress: StudyFluencyProgress): StudyFluencyProgress =
    if (progress.phase != StudyFluencyPhase.COUNTDOWN) {
        progress
    } else {
        progress.copy(phase = if (studyFluencyStageIsListening(progress.stage)) StudyFluencyPhase.LISTENING else StudyFluencyPhase.RUNNING)
    }

internal fun finishStudyFluencyTimer(progress: StudyFluencyProgress): StudyFluencyProgress =
    if (progress.phase != StudyFluencyPhase.RUNNING) {
        progress
    } else if (progress.stage < 8) {
        progress.copy(stage = progress.stage + 1, phase = StudyFluencyPhase.COUNTDOWN)
    } else {
        progress.copy(phase = StudyFluencyPhase.COMPLETE)
    }

internal fun finishStudyFluencyListen(progress: StudyFluencyProgress): StudyFluencyProgress =
    if (progress.phase == StudyFluencyPhase.LISTENING && progress.stage < 8) {
        progress.copy(stage = progress.stage + 1, phase = StudyFluencyPhase.COUNTDOWN)
    } else {
        progress
    }

internal fun studyFluencyWordIndexAt(words: List<SpeechWordTiming>, positionMs: Int): Int {
    if (words.isEmpty()) return -1
    val position = positionMs.coerceAtLeast(0)
    val activeIndex = words.indexOfFirst { position >= it.beginMs && position < it.endMs }
    if (activeIndex >= 0) return activeIndex
    return words.indexOfLast { it.beginMs <= position }.let { index ->
        if (index >= 0) index else 0
    }
}

internal fun studyFluencyMoveWord(index: Int, delta: Int, wordCount: Int, wrap: Boolean = false): Int =
    if (wordCount <= 0) {
        -1
    } else if (wrap) {
        ((index + delta) % wordCount + wordCount) % wordCount
    } else {
        (index + delta).coerceIn(0, wordCount - 1)
    }

@Composable
internal fun StudyFluencyTab(session: StudySessionResponse, strings: UiStrings) {
    val copy = strings.chatFluency
    val texts = remember(session) { collectStudyFluencyTexts(session) }
    var activeText by remember(session) { mutableStateOf<String?>(null) }
    var selectionVersion by remember(session) { mutableStateOf(0) }
    var progress by remember(session) { mutableStateOf(StudyFluencyProgress()) }
    var audioUrl by remember(session) { mutableStateOf<String?>(null) }
    var audioWords by remember(session) { mutableStateOf(emptyList<SpeechWordTiming>()) }
    var audioDurationMs by remember(session) { mutableStateOf(2_000) }
    var loading by remember(session) { mutableStateOf(false) }
    var audioUnavailable by remember(session) { mutableStateOf(false) }
    var elapsedMs by remember(session) { mutableStateOf(0) }
    var remainingMs by remember(session) { mutableStateOf(0) }
    var countdownValue by remember(session) { mutableStateOf<Int?>(null) }
    var highlightedWordIndex by remember(session) { mutableStateOf(0) }

    fun selectText(text: String) {
        StudyFluencySfx.prepare()
        stopActiveStudyAudio()
        primeStudyAudioPlayback()
        activeText = text
        selectionVersion += 1
        progress = StudyFluencyProgress(phase = StudyFluencyPhase.LOADING)
        audioUrl = null
        audioWords = emptyList()
        audioDurationMs = 2_000
        loading = true
        audioUnavailable = false
        elapsedMs = 0
        remainingMs = 0
        countdownValue = null
        highlightedWordIndex = 0
    }

    fun stopPractice() {
        stopActiveStudyAudio()
        activeText = null
        progress = StudyFluencyProgress()
        loading = false
        countdownValue = null
    }

    LaunchedEffect(activeText, selectionVersion, session.textLanguageTag) {
        val text = activeText ?: return@LaunchedEffect
        loading = true
        val speech = try {
            loadStudySpeech(SpeechRequest(text, session.textLanguageTag))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Throwable) {
            null
        }
        if (speech == null) {
            audioUnavailable = true
            audioWords = emptyList()
            audioUrl = null
            audioDurationMs = 2_000
        } else {
            val url = StudyAudioCache.dataUrl(speech)
            audioUrl = url
            audioWords = speech.words
            val timedDurationMs = watchClipDurationMs(speech.words)
            audioDurationMs = withTimeoutOrNull(4_000) {
                measureStudyFluencyAudioDurationMs(url)
            } ?: timedDurationMs
        }
        loading = false
        progress = StudyFluencyProgress(phase = StudyFluencyPhase.COUNTDOWN)
    }

    LaunchedEffect(activeText, selectionVersion, progress.stage, progress.phase, audioUrl, audioDurationMs) {
        when (progress.phase) {
            StudyFluencyPhase.COUNTDOWN -> {
                for (value in 3 downTo 1) {
                    countdownValue = value
                    StudyFluencySfx.tick()
                    delay(1_000)
                }
                countdownValue = null
                progress = finishStudyFluencyCountdown(progress)
            }
            StudyFluencyPhase.RUNNING -> {
                val duration = studyFluencyStageDurationMs(audioDurationMs, progress.stage)
                elapsedMs = 0
                remainingMs = duration
                while (elapsedMs < duration) {
                    delay(50)
                    elapsedMs = (elapsedMs + 50).coerceAtMost(duration)
                    remainingMs = duration - elapsedMs
                    if (audioWords.isNotEmpty()) {
                        val nativePositionMs = (elapsedMs * studyFluencyStageSpeed(progress.stage)).toInt()
                        highlightedWordIndex = studyFluencyWordIndexAt(audioWords, nativePositionMs)
                    }
                }
                StudyFluencySfx.bell()
                if (progress.stage < 8) delay(3_000)
                progress = finishStudyFluencyTimer(progress)
            }
            StudyFluencyPhase.LISTENING -> {
                val url = audioUrl
                if (url == null) {
                    progress = finishStudyFluencyListen(progress)
                    return@LaunchedEffect
                }
                playAudio(url, restart = true, playbackRate = studyFluencyStageSpeed(progress.stage), onEnded = {
                    progress = finishStudyFluencyListen(progress)
                })
                while (progress.phase == StudyFluencyPhase.LISTENING) {
                    delay(50)
                    val positionMs = activeStudyAudioPositionMs(url) ?: continue
                    if (audioWords.isNotEmpty()) {
                        highlightedWordIndex = studyFluencyWordIndexAt(audioWords, positionMs)
                    }
                }
            }
            else -> Unit
        }
    }

    val latestMoveWord by rememberUpdatedState<(Int, Boolean) -> Unit> { delta, wrap ->
        val wordCount = activeText?.split(Regex("\\s+")).orEmpty().size
        highlightedWordIndex = studyFluencyMoveWord(highlightedWordIndex, delta, wordCount, wrap)
    }
    DisposableEffect(activeText, audioWords.isEmpty()) {
        if (activeText != null && audioWords.isEmpty()) {
            val onKey: (Event) -> Unit = onKey@{ raw ->
                val activeElement = document.activeElement as? HTMLElement
                val tag = activeElement?.tagName?.lowercase()
                if (tag == "input" || tag == "textarea" || tag == "select" || activeElement?.asDynamic()?.isContentEditable == true) {
                    return@onKey
                }
                val event = raw.unsafeCast<KeyboardEvent>()
                val wrap = event.key == " " || event.key == "Spacebar"
                val delta = when (event.key) {
                    " ", "Spacebar", "ArrowRight" -> 1
                    "ArrowLeft" -> -1
                    else -> return@onKey
                }
                event.preventDefault()
                latestMoveWord(delta, wrap)
            }
            window.addEventListener("keydown", onKey)
            onDispose { window.removeEventListener("keydown", onKey) }
        } else {
            onDispose {}
        }
    }
    DisposableEffect(Unit) {
        onDispose { stopActiveStudyAudio() }
    }

    Div(attrs = { classes(Styles.studyFluency) }) {
        if (texts.isEmpty()) {
            P { Text(copy.empty) }
        } else {
            if (activeText == null) {
                Span(attrs = { classes(Styles.studySessionHint) }) { Text(copy.selectHint) }
            }
            Div(attrs = { classes(Styles.studyFluencyFeed) }) {
                texts.forEach { text ->
                    if (text == activeText) {
                        val words = text.split(Regex("\\s+")).filter(String::isNotEmpty)
                        val timedHighlight = audioWords.isNotEmpty()
                        val activeHighlightIndex = if (words.isEmpty()) 0 else highlightedWordIndex.coerceIn(0, words.lastIndex)
                        val currentStageDuration = studyFluencyStageDurationMs(audioDurationMs, progress.stage)
                        Div(attrs = {
                            classes(Styles.studyFluencyPaper)
                            classes(Styles.studyFluencySelected)
                            classes(Styles.studyFluencyActive)
                            attr("aria-current", "true")
                        }) {
                            Div(attrs = { classes(Styles.studyFluencyWords) }) {
                                words.forEachIndexed { index, word ->
                                    Span(attrs = {
                                        classes(Styles.studyFluencyWord)
                                        if (index == activeHighlightIndex) classes(Styles.studyFluencyWordHighlight)
                                        attr("role", "button")
                                        attr("tabindex", "0")
                                        onClick { highlightedWordIndex = index }
                                    }) { Text(word) }
                                    if (index < words.lastIndex) Text(" ")
                                }
                            }
                            when (progress.phase) {
                                StudyFluencyPhase.LOADING -> Span(attrs = { classes(Styles.studySessionHint) }) { Text(copy.loading) }
                                StudyFluencyPhase.COUNTDOWN -> {
                                    Span(attrs = { classes(Styles.studySessionHint, Styles.studySessionHintBold) }) {
                                        Text(copy.stage(
                                            progress.stage,
                                            (studyFluencyStageSpeed(progress.stage) * 100).roundToInt(),
                                            studyFluencyStageIsListening(progress.stage),
                                        ))
                                    }
                                    Div(attrs = {
                                        classes(Styles.studyFluencyCountdown)
                                        attr("aria-live", "assertive")
                                        attr("aria-label", countdownValue?.toString().orEmpty())
                                    }) {
                                        repeat(3) { index ->
                                            Span(attrs = {
                                                classes(Styles.studyFluencyCountdownDot)
                                                if (countdownValue != null && index < 4 - countdownValue!!) {
                                                    classes(Styles.studyFluencyCountdownDotActive)
                                                }
                                            })
                                        }
                                    }
                                }
                                StudyFluencyPhase.RUNNING -> {
                                    Span(attrs = { classes(Styles.studySessionHint) }) {
                                        Text(copy.stage(
                                            progress.stage,
                                            (studyFluencyStageSpeed(progress.stage) * 100).roundToInt(),
                                            false,
                                        ))
                                    }
                                    Div(attrs = { classes(Styles.studyFluencyProgress) }) {
                                        Span(attrs = {
                                            style {
                                                property("width", "${((elapsedMs.toDouble() / currentStageDuration) * 100).coerceIn(0.0, 100.0)}%")
                                            }
                                        })
                                    }
                                    Span(attrs = { classes(Styles.studySessionHint) }) { Text(formatStudyFluencyDuration(remainingMs)) }
                                }
                                StudyFluencyPhase.LISTENING -> Span(attrs = { classes(Styles.studySessionHint) }) {
                                    Text(copy.stage(progress.stage, (studyFluencyStageSpeed(progress.stage) * 100).roundToInt(), true))
                                }
                                StudyFluencyPhase.COMPLETE -> Span(attrs = { classes(Styles.studySessionHint) }) {
                                    Text(copy.stage(8, 100, false))
                                }
                                else -> Unit
                            }
                            if (!timedHighlight) {
                                Span(attrs = { classes(Styles.studySessionHint, Styles.studyFluencyKeyboardHint) }) { Text(copy.keyboardHint) }
                            }
                            if (audioUnavailable && progress.phase == StudyFluencyPhase.COMPLETE) {
                                Span(attrs = { classes(Styles.studySessionHint) }) { Text(copy.audioUnavailable) }
                            }
                            Text(" ")
                            Span(attrs = { classes(Styles.studySessionHint) }) {
                                Text(copy.nativeSpeakerSpeed(formatStudyFluencyDuration(audioDurationMs)))
                            }
                            Div(attrs = { classes(Styles.studyFluencyControls) }) {
                                Button(attrs = {
                                    classes(Styles.chip)
                                    attr("type", "button")
                                    onClick { selectText(text) }
                                }) { Text(copy.startOver) }
                                Button(attrs = {
                                    classes(Styles.chip)
                                    attr("type", "button")
                                    onClick { stopPractice() }
                                }) { Text(copy.stop) }
                            }
                        }
                    } else {
                        Button(attrs = {
                            classes(Styles.studyFluencyPaper)
                            attr("type", "button")
                            attr("aria-pressed", "false")
                            onClick { selectText(text) }
                        }) { Text(text) }
                    }
                }
            }
        }
    }
}

private fun formatStudyFluencyDuration(milliseconds: Int): String {
    val safeMs = milliseconds.coerceAtLeast(0)
    if (safeMs < 1_000) return "$safeMs ms"
    val tenths = ((safeMs / 100.0).roundToInt())
    return "${tenths / 10}.${tenths % 10} s"
}

private suspend fun measureStudyFluencyAudioDurationMs(url: String): Int? =
    suspendCancellableCoroutine { continuation ->
        val probe = document.createElement("audio") as HTMLAudioElement

        fun cleanup() {
            probe.asDynamic().onloadedmetadata = null
            probe.asDynamic().onerror = null
            probe.asDynamic().onabort = null
            runCatching {
                probe.removeAttribute("src")
                probe.load()
            }
        }

        fun complete(durationMs: Int?) {
            if (!continuation.isActive) return
            cleanup()
            continuation.resume(durationMs)
        }

        probe.asDynamic().preload = "metadata"
        probe.asDynamic().onloadedmetadata = {
            val duration = probe.duration
            complete(if (duration.isFinite() && duration > 0) (duration * 1_000.0).roundToInt() else null)
        }
        probe.asDynamic().onerror = { complete(null) }
        probe.asDynamic().onabort = { complete(null) }
        continuation.invokeOnCancellation { cleanup() }
        probe.src = url
        probe.load()
    }

private object StudyFluencySfx {
    private var context: dynamic = null

    fun prepare() {
        runCatching {
            if (context == null) context = newStudyFluencyAudioContext()
            context.resume()
        }
    }

    private fun tone(frequency: Double, durationMs: Int, delayMs: Int = 0) {
        runCatching {
            if (context == null) context = newStudyFluencyAudioContext()
            val oscillator = context.createOscillator()
            val gain = context.createGain()
            val now = (context.currentTime as Double) + delayMs / 1000.0
            oscillator.type = "sine"
            oscillator.frequency.setValueAtTime(frequency, now)
            gain.gain.setValueAtTime(0.09, now)
            gain.gain.exponentialRampToValueAtTime(0.001, now + durationMs / 1000.0)
            oscillator.connect(gain)
            gain.connect(context.destination)
            oscillator.start(now)
            oscillator.stop(now + durationMs / 1000.0)
        }
    }

    fun tick() = tone(560.0, 100)

    fun bell() {
        tone(740.0, 280)
        tone(990.0, 340, delayMs = 45)
    }
}

private fun newStudyFluencyAudioContext(): dynamic = js("new (window.AudioContext || window.webkitAudioContext)()")
