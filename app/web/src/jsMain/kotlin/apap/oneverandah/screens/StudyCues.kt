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
import kotlinx.browser.window
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.Event
import kotlin.random.Random

internal data class StudyCueCard(
    val sourceKey: String,
    val sentenceParts: List<String>,
    val missingTokenIndex: Int,
    val answer: String,
    val meaning: String,
)

internal enum class StudyCuePhase { PROMPT, REVEAL, COMPLETE }

internal data class StudyCueProgress(
    val phase: StudyCuePhase = StudyCuePhase.PROMPT,
    val cardIndex: Int = 0,
)

internal fun collectStudyCueCards(session: StudySessionResponse): List<StudyCueCard> = buildList {
    session.sentences.forEachIndexed { sentenceIndex, sentence ->
        val parts = sentence.tokens.map { it.text }
        sentence.tokens.forEachIndexed { tokenIndex, token ->
            val answer = token.text.trim()
            if (token.status == StudyTokenStatus.PLAIN || answer.none(Char::isLetterOrDigit)) return@forEachIndexed
            val meaning = token.contextualMeaning.trim().ifEmpty { token.literalMeaning.trim() }
            if (meaning.isNotEmpty()) {
                add(
                    StudyCueCard(
                        sourceKey = "sentence:$sentenceIndex",
                        sentenceParts = parts,
                        missingTokenIndex = tokenIndex,
                        answer = answer,
                        meaning = meaning,
                    ),
                )
            }
        }
    }

    val examples = session.sentences
        .flatMap { sentence -> sentence.tokens.flatMap { it.exampleSentences } }
        .filter { example -> example.tokens.isNotEmpty() && example.text.isNotBlank() }
        .distinctBy { it.text.trim().lowercase() }
    examples.forEach { example ->
        val parts = example.tokens.map { it.text }
        example.tokens.forEachIndexed { tokenIndex, token ->
            val answer = token.text.trim()
            if (answer.none(Char::isLetterOrDigit)) return@forEachIndexed
            val meaning = token.contextualMeaning.trim().ifEmpty { token.translation.trim() }
            if (meaning.isNotEmpty()) {
                add(
                    StudyCueCard(
                        sourceKey = "example:${example.text.trim().lowercase()}",
                        sentenceParts = parts,
                        missingTokenIndex = tokenIndex,
                        answer = answer,
                        meaning = meaning,
                    ),
                )
            }
        }
    }
}

internal fun buildStudyCueDeck(
    session: StudySessionResponse,
    random: Random = Random.Default,
): List<StudyCueCard> = collectStudyCueCards(session).shuffled(random)

internal fun appendNewStudyCueCards(
    existing: List<StudyCueCard>,
    incoming: List<StudyCueCard>,
): List<StudyCueCard> {
    val knownCards = existing.mapTo(mutableSetOf()) { it.sourceKey to it.missingTokenIndex }
    val additions = incoming.filter { knownCards.add(it.sourceKey to it.missingTokenIndex) }
    return existing + additions
}

internal fun revealStudyCue(progress: StudyCueProgress): StudyCueProgress =
    if (progress.phase == StudyCuePhase.PROMPT) progress.copy(phase = StudyCuePhase.REVEAL) else progress

internal fun continueStudyCue(progress: StudyCueProgress, deckSize: Int): StudyCueProgress {
    if (progress.phase != StudyCuePhase.REVEAL || deckSize <= 0) return progress
    val nextIndex = progress.cardIndex + 1
    return progress.copy(
        phase = if (nextIndex >= deckSize) StudyCuePhase.COMPLETE else StudyCuePhase.PROMPT,
        cardIndex = nextIndex,
    )
}

internal fun restartStudyCue(progress: StudyCueProgress, deckSize: Int): StudyCueProgress =
    if (progress.phase == StudyCuePhase.COMPLETE && deckSize > 0) StudyCueProgress() else progress

@Composable
internal fun StudyCuesTab(
    session: StudySessionResponse,
    anyLoading: Boolean,
    strings: UiStrings,
    keyboardEnabled: Boolean,
) {
    val sourceCards = remember(session.text, session.sentences) { collectStudyCueCards(session) }
    var shuffleNonce by remember(session.text) { mutableStateOf(0) }
    var deck by remember(session.text) { mutableStateOf(StudyCueDeckState()) }
    var progress by remember(session.text) { mutableStateOf(StudyCueProgress()) }
    val speechUrls = remember(session.text, session.textLanguageTag) { mutableMapOf<String, String>() }
    val speechRequests = remember(session.text, session.textLanguageTag) { mutableMapOf<String, Deferred<String?>>() }
    val scope = rememberCoroutineScope()
    val cuesStrings = strings.chatCues
    val hasPendingWords = session.sentences.any { sentence ->
        sentence.tokens.any { it.status == StudyTokenStatus.PENDING }
    }
    val currentCard = deck.cards.getOrNull(progress.cardIndex)
    val preloadAnswers = deck.cards.drop(progress.cardIndex).take(4)
        .map { it.answer.trim() }
        .filter(String::isNotEmpty)
        .distinct()

    suspend fun speechUrl(text: String): String? {
        val spokenText = text.trim()
        if (spokenText.isEmpty()) return null
        speechUrls[spokenText]?.let { return it }
        val request = speechRequests[spokenText] ?: scope.async(start = CoroutineStart.LAZY) {
            try {
                withTimeoutOrNull(15_000L) {
                    loadStudySpeechDataUrl(SpeechRequest(spokenText, session.textLanguageTag))
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Throwable) {
                null
            }
        }.also { speechRequests[spokenText] = it }
        return try {
            request.await()?.also { speechUrls[spokenText] = it }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Throwable) {
            null
        } finally {
            if (request.isCompleted && speechRequests[spokenText] === request) {
                speechRequests.remove(spokenText)
            }
        }
    }

    fun speakAnswer(text: String) {
        scope.launch {
            speechUrl(text)?.let { url -> playAudio(url, restart = true) }
        }
    }

    LaunchedEffect(session.text, sourceCards, shuffleNonce) {
        val shuffled = sourceCards.shuffled()
        if (deck.shuffleNonce != shuffleNonce) {
            deck = StudyCueDeckState(shuffleNonce = shuffleNonce, cards = shuffled)
            progress = StudyCueProgress()
        } else {
            val previousSize = deck.cards.size
            val updatedCards = appendNewStudyCueCards(deck.cards, shuffled)
            if (updatedCards.size > previousSize && progress.phase == StudyCuePhase.COMPLETE) {
                progress = StudyCueProgress(cardIndex = previousSize)
            }
            deck = deck.copy(cards = updatedCards)
        }
    }

    LaunchedEffect(preloadAnswers) {
        preloadAnswers.map { answer -> async { speechUrl(answer) } }.awaitAll()
    }

    LaunchedEffect(
        progress.phase,
        progress.cardIndex,
        currentCard?.sourceKey,
        currentCard?.missingTokenIndex,
    ) {
        if (progress.phase == StudyCuePhase.REVEAL) {
            val card = currentCard ?: return@LaunchedEffect
            speechUrl(card.answer)?.let { url -> playAudio(url, restart = true) }
        }
    }

    fun actOnCurrentCue() {
        CueSfx.unlock()
        when (progress.phase) {
            StudyCuePhase.PROMPT -> {
                progress = revealStudyCue(progress)
                CueSfx.reveal()
            }
            StudyCuePhase.REVEAL -> {
                stopActiveStudyAudio()
                progress = continueStudyCue(progress, deck.cards.size)
                CueSfx.advance()
            }
            StudyCuePhase.COMPLETE -> Unit
        }
    }

    val latestAction by rememberUpdatedState { actOnCurrentCue() }
    val latestKeyboardEnabled by rememberUpdatedState(keyboardEnabled)
    DisposableEffect(Unit) {
        val onKey: (Event) -> Unit = { event ->
            val key = event.asDynamic().key as? String
            val repeated = event.asDynamic().repeat as? Boolean ?: false
            val target = event.target as? HTMLElement
            if (
                latestKeyboardEnabled &&
                (key == " " || key == "Spacebar") &&
                !repeated &&
                !studyCueKeyboardTargetIsEditable(target)
            ) {
                event.preventDefault()
                latestAction()
            }
        }
        window.addEventListener("keydown", onKey)
        onDispose {
            window.removeEventListener("keydown", onKey)
            stopActiveStudyAudio()
        }
    }

    Div(attrs = { classes(Styles.studyCuesShell) }) {
        Div(attrs = { classes(Styles.studyCuesHeader) }) {
            Span(attrs = { classes(Styles.studyCuesTitle) }) { Text(cuesStrings.tab) }
            if (deck.cards.isNotEmpty()) {
                Span(attrs = { classes(Styles.studyCuesProgress) }) {
                    Text(cuesStrings.progress((progress.cardIndex + 1).coerceAtMost(deck.cards.size), deck.cards.size))
                }
            }
        }

        when {
            anyLoading || hasPendingWords || deck.shuffleNonce != shuffleNonce -> {
                Div(attrs = { classes(Styles.studyCuesNotice) }) { Text(cuesStrings.preparing) }
            }
            deck.cards.isEmpty() -> {
                Div(attrs = { classes(Styles.studyCuesNotice) }) { Text(cuesStrings.empty) }
            }
            progress.phase == StudyCuePhase.COMPLETE -> {
                Div(attrs = { classes(Styles.studyCuesComplete) }) {
                    P { Text(cuesStrings.complete) }
                    Button(attrs = {
                        classes(Styles.studyCuesButton)
                        attr("type", "button")
                        onClick {
                            stopActiveStudyAudio()
                            shuffleNonce += 1
                        }
                    }) { Text(cuesStrings.restart) }
                }
            }
            else -> {
                val card = deck.cards.getOrNull(progress.cardIndex) ?: return@Div
                key(card.sourceKey, card.missingTokenIndex) {
                    Div(attrs = { classes(Styles.studyCuesStage) }) {
                        Div(attrs = {
                            classes(Styles.studyCuesSentence)
                            attr("aria-live", "polite")
                        }) {
                            card.sentenceParts.forEachIndexed { index, part ->
                                if (index != card.missingTokenIndex) {
                                    Span { Text(part) }
                                } else {
                                    val leadingSpace = part.takeWhile(Char::isWhitespace)
                                    val trailingSpace = part.takeLastWhile(Char::isWhitespace)
                                    Text(leadingSpace)
                                    if (progress.phase == StudyCuePhase.REVEAL) {
                                        Button(attrs = {
                                            classes(Styles.studyCuesBlank, Styles.studyCuesRevealed)
                                            attr("type", "button")
                                            attr("aria-label", cuesStrings.playWord(card.answer))
                                            onClick { speakAnswer(card.answer) }
                                        }) { Text(card.answer) }
                                    } else {
                                        Span(attrs = {
                                            classes(Styles.studyCuesBlank)
                                            attr("aria-label", cuesStrings.missingWord)
                                        }) {
                                            Text("\u00a0".repeat(card.answer.length.coerceAtLeast(4)))
                                        }
                                    }
                                    Text(trailingSpace)
                                }
                            }
                        }
                        Div(attrs = { classes(Styles.studyCuesMeaning) }) {
                            Span(attrs = { classes(Styles.studyCuesArrow); attr("aria-hidden", "true") }) { Text("↑") }
                            val emojis = session.wordEmojisFor(card.answer)
                            if (emojis.isNotEmpty()) {
                                Div(attrs = {
                                    classes(Styles.studyWordEmojiRow)
                                    attr("aria-hidden", "true")
                                }) { Text(emojis.joinToString(" ")) }
                            }
                            P { Text(card.meaning) }
                        }
                        Button(attrs = {
                            classes(Styles.studyCuesButton)
                            attr("type", "button")
                            onClick { actOnCurrentCue() }
                        }) {
                            Text(if (progress.phase == StudyCuePhase.PROMPT) cuesStrings.reveal else cuesStrings.continueLabel)
                        }
                    }
                }
            }
        }
    }
}

private data class StudyCueDeckState(
    val shuffleNonce: Int = 0,
    val cards: List<StudyCueCard> = emptyList(),
)

private fun studyCueKeyboardTargetIsEditable(target: HTMLElement?): Boolean {
    val tag = target?.tagName?.lowercase() ?: return false
    if (tag == "input" || tag == "textarea" || tag == "select" || tag == "button") return true
    return target.isContentEditable
}

private object CueSfx {
    private var context: dynamic = null

    fun unlock() {
        runCatching {
            if (context == null) context = newCueAudioContext()
            context.resume()
        }
    }

    private fun tone(frequency: Double, durationMs: Int, volume: Double) {
        runCatching {
            if (context == null) context = newCueAudioContext()
            val oscillator = context.createOscillator()
            val gain = context.createGain()
            val now = context.currentTime as Double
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

    fun reveal() = tone(520.0, 170, 0.025)
    fun advance() = tone(660.0, 130, 0.02)
}

private fun newCueAudioContext(): dynamic = js("new (window.AudioContext || window.webkitAudioContext)()")