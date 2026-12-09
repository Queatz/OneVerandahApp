package apap.oneverandah.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import apap.oneverandah.Styles
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyTokenStatus
import apap.oneverandah.api.wordEmojisFor
import apap.oneverandah.components.MaterialSymbol
import apap.oneverandah.i18n.UiStrings
import kotlinx.coroutines.delay
import org.jetbrains.compose.web.dom.B
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Img
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text

internal enum class StudyCheckStage { FULL, WITHOUT_MEANINGS, WITHOUT_EMOJIS, WITHOUT_PHOTO }

internal fun advanceStudyCheckStage(stage: StudyCheckStage): StudyCheckStage =
    StudyCheckStage.entries.getOrNull(stage.ordinal + 1) ?: stage

internal fun studyCheckShowsMeanings(stage: StudyCheckStage): Boolean = stage == StudyCheckStage.FULL

internal fun studyCheckShowsEmojis(stage: StudyCheckStage): Boolean =
    stage == StudyCheckStage.FULL || stage == StudyCheckStage.WITHOUT_MEANINGS

internal fun studyCheckShowsPhoto(stage: StudyCheckStage): Boolean = stage != StudyCheckStage.WITHOUT_PHOTO

internal data class StudyCheckWord(
    val sentenceIndex: Int,
    val tokenIndex: Int,
    val text: String,
    val literalMeaning: String,
    val contextualMeaning: String,
    val imageUrl: String?,
    val emojis: List<String>,
    val isCue: Boolean,
)

internal data class StudyCheckSentence(
    val index: Int,
    val words: List<StudyCheckWord>,
)

internal fun collectStudyCheckSentences(session: StudySessionResponse): List<StudyCheckSentence> =
    session.sentences.mapIndexed { sentenceIndex, sentence ->
        StudyCheckSentence(
            index = sentenceIndex,
            words = sentence.tokens.mapIndexed { tokenIndex, token ->
                StudyCheckWord(
                    sentenceIndex = sentenceIndex,
                    tokenIndex = tokenIndex,
                    text = token.text,
                    literalMeaning = token.literalMeaning,
                    contextualMeaning = token.contextualMeaning,
                    imageUrl = token.imageUrl?.takeIf(String::isNotBlank),
                    emojis = session.wordEmojisFor(token.text),
                    isCue = token.isDissectable && token.text.any(Char::isLetterOrDigit),
                )
            },
        )
    }

@Composable
internal fun StudyCheckTab(
    session: StudySessionResponse,
    anyLoading: Boolean,
    messageId: String?,
    wordImageFailed: Map<String, Boolean>,
    strings: UiStrings,
    onPlayToken: (Int, Int, String) -> Unit,
) {
    val checkStrings = strings.chatCheck
    val sentences = remember(session.text, session.sentences) { collectStudyCheckSentences(session) }
    val stages = remember(session.text) { mutableStateMapOf<Int, StudyCheckStage>() }
    val hasPendingWords = session.sentences.any { sentence ->
        sentence.tokens.any { it.status == StudyTokenStatus.PENDING }
    }

    DisposableEffect(Unit) {
        onDispose { stopActiveStudyAudio() }
    }

    Div(attrs = { classes(Styles.studyCheckShell) }) {
        when {
            anyLoading || hasPendingWords -> {
                Div(attrs = { classes(Styles.studyPreparingMeanings) }) {
                    MaterialSymbol("progress_activity")
                    Text(strings.chatStudyPreparingMeanings)
                }
            }
            sentences.isEmpty() -> {
                Div(attrs = { classes(Styles.studyPreparingMeanings) }) { Text(checkStrings.empty) }
            }
            else -> {
                Div(attrs = { classes(Styles.studySessionHint) }) { Text(checkStrings.hint) }
                Div(attrs = {
                    classes(Styles.studyCheckList)
                    attr("role", "list")
                    attr("aria-label", checkStrings.tab)
                }) {
                    sentences.forEach { sentence ->
                        val stage = stages[sentence.index] ?: StudyCheckStage.FULL
                        Div(attrs = {
                            classes(Styles.studyCheckSentence)
                            attr("role", "listitem")
                        }) {
                            Div(attrs = { classes(Styles.studyCheckWords) }) {
                                sentence.words.forEach { word ->
                                    if (word.isCue) {
                                        StudyCheckWordColumn(
                                            word = word,
                                            stage = stage,
                                            messageId = messageId,
                                            wordImageFailed = wordImageFailed,
                                            strings = strings,
                                            onPlayToken = onPlayToken,
                                        )
                                    } else {
                                        Span(attrs = { classes(Styles.studyCheckPlain) }) { Text(word.text) }
                                    }
                                }
                            }
                            Button(attrs = {
                                classes(Styles.chip, Styles.studyCheckNext)
                                attr("type", "button")
                                onClick {
                                    stages[sentence.index] =
                                        if (stage == StudyCheckStage.WITHOUT_PHOTO) StudyCheckStage.FULL
                                        else advanceStudyCheckStage(stage)
                                }
                            }) {
                                Text(if (stage == StudyCheckStage.WITHOUT_PHOTO) checkStrings.reset else checkStrings.next)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyCheckWordColumn(
    word: StudyCheckWord,
    stage: StudyCheckStage,
    messageId: String?,
    wordImageFailed: Map<String, Boolean>,
    strings: UiStrings,
    onPlayToken: (Int, Int, String) -> Unit,
) {
    var revealed by remember(word.sentenceIndex, word.tokenIndex) { mutableStateOf(false) }
    var revealNonce by remember(word.sentenceIndex, word.tokenIndex) { mutableStateOf(0) }
    LaunchedEffect(revealNonce) {
        if (revealNonce == 0) return@LaunchedEffect
        delay(2_000)
        revealed = false
    }
    val imageKey = messageId?.let { "$it#${word.sentenceIndex}#${word.tokenIndex}" }
    val imageFailed = imageKey != null && wordImageFailed[imageKey] == true
    val answer = word.text.trim()

    Div(attrs = { classes(Styles.studyCheckWord) }) {
        Button(attrs = {
            classes(Styles.studyCheckBlank)
            attr("type", "button")
            if (revealed) {
                attr("aria-label", answer)
            } else {
                attr("aria-label", strings.chatPracticeReveal)
                attr("title", strings.chatPracticeReveal)
            }
            onClick {
                revealed = true
                revealNonce += 1
                onPlayToken(word.sentenceIndex, word.tokenIndex, answer)
            }
        }) {
            if (revealed) {
                key(revealNonce) {
                    Span(attrs = { classes(Styles.studyCheckRevealFade) }) { Text(answer) }
                }
            }
        }
        if (studyCheckShowsPhoto(stage)) {
            Div(attrs = { classes(Styles.studyCheckPhoto) }) {
                when {
                    word.imageUrl != null -> Img(src = word.imageUrl, alt = strings.chatStudyWordImageAlt, attrs = {
                        classes(Styles.studyCheckPhotoImage)
                    })
                    imageFailed -> MaterialSymbol("broken_image")
                    else -> MaterialSymbol("image")
                }
            }
        }
        if (studyCheckShowsEmojis(stage)) {
            StudyWordEmojiRow(emojis = word.emojis, additionalClass = Styles.studyCheckEmojiRow)
        }
        if (studyCheckShowsMeanings(stage)) {
            Div(attrs = { classes(Styles.studyCheckMeaning) }) {
                studyVocabularyMeaningLines(word.literalMeaning, word.contextualMeaning)
                    .forEachIndexed { meaningIndex, meaning ->
                        P(attrs = {
                            classes(Styles.studyCheckMeaningLine)
                            if (meaningIndex > 0) classes(Styles.studyCheckContextMeaning)
                        }) {
                            if (meaningIndex == 0) {
                                B { Text(meaning) }
                            } else {
                                Text(meaning)
                            }
                        }
                    }
            }
        }
    }
}
