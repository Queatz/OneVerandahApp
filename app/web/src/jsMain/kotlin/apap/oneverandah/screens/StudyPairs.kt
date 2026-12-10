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
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyTokenStatus
import apap.oneverandah.components.MaterialSymbol
import apap.oneverandah.i18n.UiStrings
import kotlinx.coroutines.delay
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import kotlin.random.Random

internal data class StudyPairsWord(
    val sentenceIndex: Int,
    val tokenIndex: Int,
    val text: String,
    val meaning: String,
    val emojis: List<String> = emptyList(),
)

internal fun collectStudyPairsWords(session: StudySessionResponse): List<StudyPairsWord> =
    collectStudyCheckSentences(session).flatMap { sentence ->
        sentence.words.mapNotNull { word ->
            if (!word.isCue) return@mapNotNull null
            val meaning = word.contextualMeaning.trim().ifEmpty { word.literalMeaning.trim() }
            if (meaning.isEmpty()) null
            else StudyPairsWord(word.sentenceIndex, word.tokenIndex, word.text.trim(), meaning, word.emojis)
        }
    }

internal data class StudyPairsCard(
    val word: StudyPairsWord,
    val options: List<String>,
    val correctIndex: Int,
    val optionEmojis: List<List<String>>,
)

internal fun spreadStudyPairsWords(words: List<StudyPairsWord>): List<StudyPairsWord> {
    val spread = words.toMutableList()
    fun clashesAt(index: Int): Boolean {
        val text = spread[index].text
        return (index > 0 && spread[index - 1].text == text) ||
            (index + 1 < spread.size && spread[index + 1].text == text)
    }
    for (i in 1 until spread.size) {
        if (!clashesAt(i)) continue
        val swapIndex = ((i + 1 until spread.size) + (0 until i)).firstOrNull { candidate ->
            val a = spread[i]
            val b = spread[candidate]
            spread[i] = b
            spread[candidate] = a
            val ok = !clashesAt(i) && !clashesAt(candidate)
            spread[i] = a
            spread[candidate] = b
            ok
        }
        if (swapIndex != null) {
            val tmp = spread[i]
            spread[i] = spread[swapIndex]
            spread[swapIndex] = tmp
        }
    }
    return spread
}

internal fun buildStudyPairsDeck(
    session: StudySessionResponse,
    random: Random = Random.Default,
): List<StudyPairsCard> {
    val words = collectStudyPairsWords(session)
    val meanings = words.mapTo(mutableSetOf()) { it.meaning }
    val doubled = words
        .filter { word -> meanings.any { it != word.meaning } }
        .flatMap { word -> listOf(word, word) }
        .shuffled(random)
    return spreadStudyPairsWords(doubled).map { word ->
        val distractor = words.filter { it.meaning != word.meaning }.shuffled(random).first()
        val optionWords = listOf(word, distractor).shuffled(random)
        StudyPairsCard(
            word = word,
            options = optionWords.map { it.meaning },
            correctIndex = optionWords.indexOf(word),
            optionEmojis = optionWords.map { it.emojis },
        )
    }
}

internal data class StudyPairsProgress(
    val cardIndex: Int = 0,
    val wrongPick: Int? = null,
    val wrongNonce: Int = 0,
)

internal fun answerStudyPairs(
    progress: StudyPairsProgress,
    card: StudyPairsCard,
    optionIndex: Int,
): StudyPairsProgress =
    if (optionIndex == card.correctIndex) progress.copy(cardIndex = progress.cardIndex + 1, wrongPick = null)
    else progress.copy(wrongPick = optionIndex, wrongNonce = progress.wrongNonce + 1)

@Composable
internal fun StudyPairsTab(
    session: StudySessionResponse,
    anyLoading: Boolean,
    strings: UiStrings,
    onPlayToken: (Int, Int, String) -> Unit,
) {
    val pairsStrings = strings.chatPairs
    var shuffleNonce by remember(session.text) { mutableStateOf(0) }
    val deck = remember(session.text, session.sentences, shuffleNonce) { buildStudyPairsDeck(session) }
    var progress by remember(session.text, shuffleNonce) { mutableStateOf(StudyPairsProgress()) }
    var hidden by remember(session.text) { mutableStateOf(false) }
    val hasPendingWords = session.sentences.any { sentence ->
        sentence.tokens.any { it.status == StudyTokenStatus.PENDING }
    }
    val currentCard = deck.getOrNull(progress.cardIndex)

    DisposableEffect(Unit) {
        onDispose { stopActiveStudyAudio() }
    }

    val latestProgress by rememberUpdatedState(progress)
    LaunchedEffect(progress.wrongNonce) {
        val nonce = progress.wrongNonce
        if (progress.wrongPick == null) return@LaunchedEffect
        delay(600)
        if (latestProgress.wrongNonce == nonce) {
            progress = latestProgress.copy(wrongPick = null)
        }
    }

    LaunchedEffect(progress.cardIndex, shuffleNonce, currentCard?.word?.text) {
        val card = currentCard ?: return@LaunchedEffect
        onPlayToken(card.word.sentenceIndex, card.word.tokenIndex, card.word.text)
    }

    Div(attrs = { classes(Styles.studyPairsShell) }) {
        Div(attrs = { classes(Styles.studyPairsHeader) }) {
            Span(attrs = { classes(Styles.studyPairsTitle) }) { Text(pairsStrings.tab) }
            if (deck.isNotEmpty()) {
                Span(attrs = { classes(Styles.studyPairsProgress) }) {
                    Text(pairsStrings.progress((progress.cardIndex + 1).coerceAtMost(deck.size), deck.size))
                }
            }
        }

        when {
            anyLoading || hasPendingWords -> {
                Div(attrs = { classes(Styles.studyPreparingMeanings) }) {
                    MaterialSymbol("progress_activity")
                    Text(strings.chatStudyPreparingMeanings)
                }
            }
            deck.isEmpty() -> {
                Div(attrs = { classes(Styles.studyPreparingMeanings) }) { Text(pairsStrings.empty) }
            }
            currentCard == null -> {
                LaunchedEffect(Unit) { PairsSfx.complete() }
                Div(attrs = { classes(Styles.studyPairsComplete) }) {
                    Div(attrs = {
                        classes(Styles.studyPairsCelebration)
                        attr("aria-hidden", "true")
                    }) { Text("🎉") }
                    P(attrs = { classes(Styles.studyPairsCompleteText) }) { Text(pairsStrings.complete) }
                    Button(attrs = {
                        classes(Styles.chip)
                        attr("type", "button")
                        onClick {
                            stopActiveStudyAudio()
                            shuffleNonce += 1
                        }
                    }) { Text(pairsStrings.restart) }
                }
            }
            else -> {
                val card = currentCard
                Div(attrs = { classes(Styles.studySessionHint) }) { Text(pairsStrings.hint) }
                Div(attrs = { classes(Styles.studyPairsStage) }) {
                    Button(attrs = {
                        classes(Styles.studyPairsWord)
                        attr("type", "button")
                        attr(
                            "aria-label",
                            if (hidden) pairsStrings.hiddenWord else pairsStrings.playWord(card.word.text),
                        )
                        onClick {
                            hidden = !hidden
                            onPlayToken(card.word.sentenceIndex, card.word.tokenIndex, card.word.text)
                        }
                    }) {
                        if (hidden) MaterialSymbol("volume_up") else Text(card.word.text)
                    }
                    Div(attrs = { classes(Styles.studyPairsOptions) }) {
                        card.options.forEachIndexed { optionIndex, option ->
                            Button(attrs = {
                                classes(Styles.studyPairsOption)
                                if (progress.wrongPick == optionIndex) classes(Styles.studyPairsOptionWrong)
                                attr("type", "button")
                                onClick {
                                    PairsSfx.unlock()
                                    if (optionIndex == card.correctIndex) {
                                        PairsSfx.correct()
                                        stopActiveStudyAudio()
                                    } else {
                                        PairsSfx.wrong()
                                    }
                                    progress = answerStudyPairs(progress, card, optionIndex)
                                }
                            }) {
                                StudyWordEmojiRow(
                                    emojis = card.optionEmojis[optionIndex],
                                    additionalClass = Styles.studyPairsOptionEmojis,
                                )
                                Text(option)
                            }
                        }
                    }
                }
            }
        }
    }
}

private object PairsSfx {
    private var context: dynamic = null

    fun unlock() {
        runCatching {
            if (context == null) context = newPairsAudioContext()
            context.resume()
        }
    }

    private fun tone(frequency: Double, durationMs: Int, volume: Double, startDelayMs: Int = 0) {
        runCatching {
            if (context == null) context = newPairsAudioContext()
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

    fun correct() = tone(660.0, 120, 0.025)
    fun wrong() = tone(180.0, 160, 0.025)
    fun complete() {
        tone(520.0, 120, 0.025)
        tone(700.0, 130, 0.025, startDelayMs = 110)
        tone(920.0, 220, 0.025, startDelayMs = 230)
    }
}

private fun newPairsAudioContext(): dynamic = js("new (window.AudioContext || window.webkitAudioContext)()")
