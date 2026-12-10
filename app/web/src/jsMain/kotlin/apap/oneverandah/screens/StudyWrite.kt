package apap.oneverandah.screens

import androidx.compose.runtime.Composable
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
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyWriteCheckRequest
import apap.oneverandah.components.ChatInput
import apap.oneverandah.components.MaterialSymbol
import apap.oneverandah.i18n.Localization
import apap.oneverandah.i18n.UiStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Input
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLInputElement
import org.w3c.dom.events.Event

/** NFC so IME-composed text compares equal to precomposed targets. */
internal fun studyWriteNormalize(text: String): String =
    text.asDynamic().normalize("NFC") as String

/**
 * Splits text into grapheme clusters so a letter built from several key presses
 * (Burmese mark sequences, Vietnamese Telex vowels) is treated as one typing unit.
 */
internal fun studyWriteGraphemes(text: String): List<String> {
    if (text.isEmpty()) return emptyList()
    val segmenter = js("new Intl.Segmenter(undefined, { granularity: 'grapheme' })")
    val segments = segmenter.segment(studyWriteNormalize(text).asDynamic())
    val arrayFrom = js("Array.from")
    val entries = arrayFrom(segments)
    val length = entries.length as Int
    return (0 until length).map { entries[it].segment as String }
}

/** Sentences shown in the Write tab, shortest first, including dissection examples. */
internal fun studyWriteSortedSentences(session: StudySessionResponse): List<String> =
    (session.sentences.map { it.text } + collectExpressPracticeSentences(session).map { it.text })
        .filter { it.isNotBlank() }
        .sortedBy { it.length }

/** Longest exact common prefix (code units) between the sentence and the learner input. */
internal fun studyWriteCommonPrefixLength(sentence: String, input: String): Int {
    val limit = minOf(sentence.length, input.length)
    var index = 0
    while (index < limit && sentence[index] == input[index]) index++
    return index
}

/**
 * State of the keyboard-practice thread. [progress] counts fully typed graphemes;
 * [pending] holds committed code points that are still a prefix of the current grapheme
 * (a Burmese syllable mid-keystroke); [wrong] is the letter to flash after a divergent key.
 */
internal data class StudyWriteThreadState(
    val graphemes: List<String>,
    val progress: Int = 0,
    val pending: String = "",
    val wrong: String? = null,
    val wrongNonce: Int = 0,
)

internal fun studyWriteThreadStart(text: String): StudyWriteThreadState =
    StudyWriteThreadState(graphemes = studyWriteGraphemes(text))

internal fun studyWriteThreadComplete(state: StudyWriteThreadState): Boolean =
    state.graphemes.isNotEmpty() && state.progress >= state.graphemes.size

/**
 * Consumes committed input against the thread. A whole grapheme advances the cursor;
 * a partial prefix waits for more keys; a divergence flashes the wrong letter and resets
 * the pending buffer without advancing.
 */
internal fun studyWriteThreadAdvance(
    state: StudyWriteThreadState,
    committed: String,
): StudyWriteThreadState {
    if (committed.isEmpty() || studyWriteThreadComplete(state)) return state
    var progress = state.progress
    var pending = studyWriteNormalize(state.pending + committed)
    var wrong = state.wrong
    var wrongNonce = state.wrongNonce
    while (pending.isNotEmpty() && progress < state.graphemes.size) {
        val expected = state.graphemes[progress]
        when {
            pending.startsWith(expected) -> {
                pending = pending.removePrefix(expected)
                progress++
            }
            expected.startsWith(pending) -> break
            else -> {
                wrong = studyWriteGraphemes(pending).firstOrNull() ?: pending
                wrongNonce++
                pending = ""
                break
            }
        }
    }
    return state.copy(progress = progress, pending = pending, wrong = wrong, wrongNonce = wrongNonce)
}

/**
 * Keyboard-practice typing game: the whole sentence thread sits at 50% opacity, the
 * current grapheme blinks and stays centered, typed graphemes turn solid, and a wrong
 * key flashes above the thread for two seconds. A transparent input captures keystrokes
 * and IME composition so multi-key scripts type naturally.
 */
@Composable
internal fun StudyWriteKeyboardPractice(
    sentences: List<String>,
    strings: UiStrings,
    autoFocus: Boolean,
) {
    val threadText = remember(sentences) { sentences.joinToString(" ") }
    var state by remember(sentences) { mutableStateOf(studyWriteThreadStart(threadText)) }
    var viewportRef by remember { mutableStateOf<HTMLElement?>(null) }
    var rowRef by remember { mutableStateOf<HTMLElement?>(null) }
    var inputRef by remember { mutableStateOf<HTMLInputElement?>(null) }
    val latestState by rememberUpdatedState(state)
    val commit = rememberUpdatedState<(String) -> Unit>({ value ->
        state = studyWriteThreadAdvance(latestState, value)
    })

    // Keep the current grapheme centered by sliding the row under the fixed viewport.
    LaunchedEffect(state.progress, state.graphemes, viewportRef, rowRef) {
        val viewport = viewportRef ?: return@LaunchedEffect
        val row = rowRef ?: return@LaunchedEffect
        delay(16)
        val current = row.children.item(state.progress) as? HTMLElement ?: return@LaunchedEffect
        val center = current.offsetLeft + current.offsetWidth / 2.0
        val shift = viewport.clientWidth / 2.0 - center
        row.style.transform = "translateX(${shift}px)"
    }

    // Fade the wrong letter away after two seconds; a newer wrong key cancels this timer.
    LaunchedEffect(state.wrongNonce) {
        if (latestState.wrong == null) return@LaunchedEffect
        delay(2000)
        state = latestState.copy(wrong = null)
    }

    if (state.graphemes.isEmpty()) return

    Div(attrs = { classes(Styles.studyWriteKeyboard) }) {
        Span(attrs = { classes(Styles.studySessionHint) }) { Text(strings.chatWriteKeyboardHint) }
        Div(attrs = { classes(Styles.studyWriteThreadStage) }) {
            state.wrong?.let { wrongText ->
                key(state.wrongNonce) {
                    Div(attrs = {
                        classes(Styles.studyWriteThreadWrong)
                        attr("aria-hidden", "true")
                    }) { Text(wrongText) }
                }
            }
            Div(attrs = {
                classes(Styles.studyWriteThreadViewport)
                ref { viewportRef = it; onDispose { if (viewportRef === it) viewportRef = null } }
            }) {
                Div(attrs = {
                    classes(Styles.studyWriteThreadRow)
                    ref { rowRef = it; onDispose { if (rowRef === it) rowRef = null } }
                }) {
                    state.graphemes.forEachIndexed { index, grapheme ->
                        val isSpace = grapheme == " "
                        Span(attrs = {
                            classes(Styles.studyWriteThreadGrapheme)
                            when {
                                index < state.progress -> classes(Styles.studyWriteThreadTyped)
                                index == state.progress -> classes(Styles.studyWriteThreadCurrent)
                                else -> classes(Styles.studyWriteThreadPending)
                            }
                            if (isSpace) classes(Styles.studyWriteThreadSpace)
                        }) { Text(if (isSpace) "\u00A0" else grapheme) }
                    }
                }
            }
            Input(type = InputType.Text) {
                classes(Styles.studyWriteThreadInput)
                attr("aria-label", strings.chatWriteKeyboardHint)
                attr("autocomplete", "off")
                attr("autocorrect", "off")
                attr("autocapitalize", "off")
                attr("spellcheck", "false")
                ref { element ->
                    inputRef = element
                    val composing = booleanArrayOf(false)
                    fun flush() {
                        val value = element.value
                        element.value = ""
                        if (value.isNotEmpty()) commit.value(value)
                    }
                    val onCompositionStart: (Event) -> Unit = { composing[0] = true }
                    val onCompositionEnd: (Event) -> Unit = {
                        composing[0] = false
                        flush()
                    }
                    val onInput: (Event) -> Unit = { event ->
                        val isComposing = event.asDynamic().isComposing as? Boolean ?: false
                        if (!composing[0] && !isComposing) flush()
                    }
                    element.addEventListener("compositionstart", onCompositionStart)
                    element.addEventListener("compositionend", onCompositionEnd)
                    element.addEventListener("input", onInput)
                    if (autoFocus) {
                        element.asDynamic().focus(js("{ preventScroll: true }"))
                    }
                    onDispose {
                        element.removeEventListener("compositionstart", onCompositionStart)
                        element.removeEventListener("compositionend", onCompositionEnd)
                        element.removeEventListener("input", onInput)
                        if (inputRef === element) inputRef = null
                    }
                }
            }
        }
        if (studyWriteThreadComplete(state)) {
            Div(attrs = { classes(Styles.studyWriteThreadDone) }) {
                Span(attrs = {
                    classes(Styles.studyWriteCorrect)
                    attr("role", "status")
                }) {
                    MaterialSymbol("check_circle")
                    Span { Text(strings.chatWriteKeyboardComplete) }
                }
                Button(attrs = {
                    classes(Styles.chip)
                    attr("type", "button")
                    onClick {
                        state = studyWriteThreadStart(threadText)
                        inputRef?.asDynamic()?.focus(js("{ preventScroll: true }"))
                    }
                }) { Text(strings.chatWriteKeyboardRestart) }
            }
        }
    }
}

/** Compares learner input to a study sentence after light whitespace normalization. */
internal fun studyWriteMatches(expected: String, actual: String): Boolean {
    fun normalize(value: String): String =
        value.trim().replace(Regex("\\s+"), " ")
    return normalize(expected) == normalize(actual)
}

/**
 * One Write-tab sentence: the prompt dims to 50% while typing except the exact prefix
 * the learner has matched so far, which stays solid.
 */
@Composable
internal fun StudyWriteSentenceCard(
    sentenceText: String,
    textLanguageTag: String,
    strings: UiStrings,
) {
    val scope = rememberCoroutineScope()
    val languageTag = Localization.language.tag
    var draft by remember(sentenceText) { mutableStateOf("") }
    var correct by remember(sentenceText) { mutableStateOf(false) }
    var checking by remember(sentenceText) { mutableStateOf(false) }
    var feedback by remember(sentenceText) { mutableStateOf<String?>(null) }

    fun check(value: String?) {
        val candidate = value?.trim().orEmpty()
        if (candidate.isEmpty() || checking) return
        if (studyWriteMatches(sentenceText, candidate)) {
            correct = true
            draft = sentenceText
            feedback = null
            checking = false
            return
        }
        correct = false
        draft = candidate
        feedback = null
        checking = true
        scope.launch {
            runCatching {
                ChatApi.studyWriteCheck(
                    StudyWriteCheckRequest(
                        expected = sentenceText,
                        attempt = candidate,
                        textLanguageTag = textLanguageTag,
                        languageTag = languageTag,
                    ),
                )
            }.onSuccess { response ->
                if (response.correct || studyWriteMatches(sentenceText, candidate)) {
                    correct = true
                    draft = sentenceText
                    feedback = null
                } else {
                    feedback = response.feedback.trim().takeIf { it.isNotEmpty() }
                        ?: strings.chatWriteFeedbackError
                }
            }.onFailure {
                feedback = strings.chatWriteFeedbackError
            }
            checking = false
        }
    }

    val prefixLength = studyWriteCommonPrefixLength(sentenceText, draft)
    val dimRest = draft.isNotEmpty() && !correct

    Div(attrs = { classes(Styles.studyWriteBlock) }) {
        P(attrs = { classes(Styles.studyWritePrompt) }) {
            Span { Text(sentenceText.substring(0, prefixLength)) }
            Span(attrs = { if (dimRest) classes(Styles.studyWritePromptDim) }) {
                Text(sentenceText.substring(prefixLength))
            }
        }
        if (correct) {
            Div(attrs = {
                classes(Styles.studyWriteCorrect)
                attr("role", "status")
            }) {
                MaterialSymbol("check_circle")
                Span { Text(strings.chatWriteCorrect) }
            }
        } else {
            ChatInput(
                value = draft,
                onValueChange = {
                    draft = it
                    if (feedback != null) feedback = null
                },
                onSend = { check(it) },
                placeholder = strings.chatWritePlaceholder,
                languageTag = textLanguageTag,
                multiline = sentenceText.length > 48,
                autoFocus = false,
            )
            if (checking) {
                Div(attrs = {
                    classes(Styles.studyWriteChecking)
                    attr("role", "status")
                }) {
                    MaterialSymbol("progress_activity")
                    Span { Text(strings.chatWriteChecking) }
                }
            } else {
                feedback?.let { message ->
                    P(attrs = {
                        classes(Styles.studyWriteFeedback)
                        attr("role", "status")
                    }) { Text(message) }
                }
            }
        }
    }
}
