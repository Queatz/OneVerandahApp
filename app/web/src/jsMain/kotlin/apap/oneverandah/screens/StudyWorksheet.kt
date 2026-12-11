package apap.oneverandah.screens

import apap.oneverandah.api.StudyDescribePassage
import apap.oneverandah.api.StudyExampleSentence
import apap.oneverandah.api.StudyInspection
import apap.oneverandah.api.StudyInspectionSentence
import apap.oneverandah.api.StudyInspectionToken
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyStructure
import apap.oneverandah.api.StudyWordGroup
import apap.oneverandah.api.wordEmojisFor
import apap.oneverandah.i18n.UiStrings
import kotlinx.browser.window

internal data class StudyWorksheetVocabularyItem(
    val prompt: String,
    val answer: String,
)

internal data class StudyWorksheetPhraseItem(
    val prompt: String,
    val answer: String,
)

internal data class StudyWorksheetContent(
    val vocabulary: List<StudyWorksheetVocabularyItem>,
    val phrases: List<StudyWorksheetPhraseItem>,
) {
    val isEmpty: Boolean
        get() = vocabulary.isEmpty() && phrases.isEmpty()
}

internal enum class StudyWorksheetSection { CORE, TRANSLATION, DESCRIBE, GROUPS, STRUCTURES, READ, ACT, CUES, CHECK }

internal fun studyWorksheetSectionAvailable(session: StudySessionResponse, section: StudyWorksheetSection): Boolean =
    when (section) {
        StudyWorksheetSection.CORE -> !studyWorksheetContent(session).isEmpty
        StudyWorksheetSection.TRANSLATION -> session.inspection != null
        StudyWorksheetSection.DESCRIBE -> !session.describe.isNullOrEmpty()
        StudyWorksheetSection.GROUPS -> !session.groups.isNullOrEmpty()
        StudyWorksheetSection.STRUCTURES -> !session.structures.isNullOrEmpty()
        StudyWorksheetSection.READ -> session.sentences.isNotEmpty()
        StudyWorksheetSection.ACT -> collectExpressPracticeSentences(session).isNotEmpty()
        StudyWorksheetSection.CUES -> collectStudyCueCards(session).isNotEmpty()
        StudyWorksheetSection.CHECK -> collectStudyCheckSentences(session).any { sentence ->
            sentence.words.any { it.isCue }
        }
    }

internal fun availableStudyWorksheetSections(session: StudySessionResponse): List<StudyWorksheetSection> =
    StudyWorksheetSection.entries.filter { studyWorksheetSectionAvailable(session, it) }

internal fun StudyWorksheetSection.label(strings: UiStrings): String = when (this) {
    StudyWorksheetSection.CORE -> strings.chatWorksheetCore
    StudyWorksheetSection.TRANSLATION -> strings.chatTranslation.tab
    StudyWorksheetSection.DESCRIBE -> strings.chatDescribe.tab
    StudyWorksheetSection.GROUPS -> strings.chatGroups.tab
    StudyWorksheetSection.STRUCTURES -> strings.chatStructures.tab
    StudyWorksheetSection.READ -> strings.chatReadTab
    StudyWorksheetSection.ACT -> strings.chatAct.tab
    StudyWorksheetSection.CUES -> strings.chatCues.tab
    StudyWorksheetSection.CHECK -> strings.chatCheck.tab
}

internal data class StudyWorksheetLabels(
    val title: String,
    val instructions: String,
    val vocabulary: String,
    val phrases: String,
    val answerKey: String,
    val translation: String = "Translation",
    val describe: String = "Describe",
    val groups: String = "Groups",
    val structures: String = "Structures",
    val read: String = "Read",
    val act: String = "Act",
    val cues: String = "Cues",
    val check: String = "Check",
    val studyText: String = "Study text",
    val translationText: String = "Translation",
    val describeTranslation: String = "Translation",
    val sequenceBadge: String = "Sequence",
    val inSessionBadge: String = "In this text",
    val sourceExamples: String = "Examples from the text",
    val variations: String = "Variations",
)

internal fun studyWorksheetLabels(strings: UiStrings): StudyWorksheetLabels = StudyWorksheetLabels(
    title = strings.chatWorksheetTitle,
    instructions = strings.chatWorksheetInstructions,
    vocabulary = strings.chatWorksheetVocabulary,
    phrases = strings.chatWorksheetPhrases,
    answerKey = strings.chatWorksheetAnswerKey,
    translation = strings.chatTranslation.tab,
    describe = strings.chatDescribe.tab,
    groups = strings.chatGroups.tab,
    structures = strings.chatStructures.tab,
    read = strings.chatReadTab,
    act = strings.chatAct.tab,
    cues = strings.chatCues.tab,
    check = strings.chatCheck.tab,
    studyText = strings.chatTranslation.studyText,
    translationText = strings.chatTranslation.translation,
    describeTranslation = strings.chatDescribe.translation,
    sequenceBadge = strings.chatGroups.sequenceBadge,
    inSessionBadge = strings.chatGroups.inSessionBadge,
    sourceExamples = strings.chatStructures.sourceExamples,
    variations = strings.chatStructures.variations,
)

internal fun studyWorksheetContent(session: StudySessionResponse): StudyWorksheetContent {
    val vocabulary = studyVocabularyRows(session.sentences).mapNotNull { row ->
        val prompt = studyVocabularyMeaningLines(row.literalMeaning, row.meaning)
            .joinToString(" / ")
            .takeIf(String::isNotBlank)
            ?: return@mapNotNull null
        StudyWorksheetVocabularyItem(prompt = prompt, answer = row.word)
    }

    val translatedExampleKeys = (session.sentences.flatMap { sentence ->
        sentence.tokens.flatMap { it.exampleSentences }
    } + session.practiceSentences)
        .filter { it.text.isNotBlank() && it.translation.isNotBlank() }
        .map { worksheetPhraseKey(it.text, it.translation) }
        .toSet()
    val translatedMainSentences = session.sentences.map { sentence ->
        StudyExampleSentence(text = sentence.text, translation = sentence.translation)
    }
    val translatedExtraSentences = collectExpressPracticeSentences(session).filter { example ->
        worksheetPhraseKey(example.text, example.translation) in translatedExampleKeys
    }
    val seenPhrases = mutableSetOf<String>()
    val phrases = (translatedMainSentences + translatedExtraSentences).mapNotNull { example ->
        val text = example.text.trim()
        val translation = example.translation.trim()
        if (text.isEmpty() || translation.isEmpty() || !seenPhrases.add(text.lowercase())) {
            return@mapNotNull null
        }
        StudyWorksheetPhraseItem(prompt = translation, answer = text)
    }

    return StudyWorksheetContent(vocabulary = vocabulary, phrases = phrases)
}

internal fun buildStudyWorksheetHtml(
    session: StudySessionResponse,
    labels: StudyWorksheetLabels,
    sections: Set<StudyWorksheetSection> = setOf(StudyWorksheetSection.CORE),
): String? {
    val content = studyWorksheetContent(session)
    val includeCore = StudyWorksheetSection.CORE in sections && !content.isEmpty
    val cueCards = if (StudyWorksheetSection.CUES in sections) collectStudyCueCards(session) else emptyList()

    val body = buildString {
        if (includeCore) {
            appendLine("<p class=\"instructions\">${labels.instructions.escapeHtml()}</p>")
            appendWorksheetCoreSections(content, labels)
        }
        if (StudyWorksheetSection.TRANSLATION in sections) {
            session.inspection?.let { appendWorksheetTranslationSection(session, it, labels) }
        }
        if (StudyWorksheetSection.DESCRIBE in sections) {
            session.describe?.takeIf { it.isNotEmpty() }?.let { appendWorksheetDescribeSection(it, labels) }
        }
        if (StudyWorksheetSection.GROUPS in sections) {
            session.groups?.takeIf { it.isNotEmpty() }?.let { appendWorksheetGroupsSection(it, labels) }
        }
        if (StudyWorksheetSection.STRUCTURES in sections) {
            session.structures?.takeIf { it.isNotEmpty() }?.let { appendWorksheetStructuresSection(it, labels) }
        }
        if (StudyWorksheetSection.READ in sections && session.sentences.isNotEmpty()) {
            appendWorksheetReadSection(session, labels)
        }
        if (StudyWorksheetSection.ACT in sections) {
            val phrases = collectExpressPracticeSentences(session)
            if (phrases.isNotEmpty()) appendWorksheetActSection(phrases, labels)
        }
        if (cueCards.isNotEmpty()) appendWorksheetCuesSection(session, cueCards, labels)
        if (StudyWorksheetSection.CHECK in sections) {
            val sentences = collectStudyCheckSentences(session)
            if (sentences.any { sentence -> sentence.words.any { it.isCue } }) {
                appendWorksheetCheckSection(sentences, labels)
            }
        }
    }
    if (body.isEmpty()) return null

    val answerKey = buildString {
        if (includeCore) appendWorksheetCoreAnswerKey(content, labels)
        if (cueCards.isNotEmpty()) appendWorksheetCuesAnswerKey(cueCards, labels)
    }

    return buildString {
        appendLine("<!doctype html>")
        appendLine("<html><head><meta charset=\"utf-8\"><title>${labels.title.escapeHtml()}</title>")
        appendLine(
            """<style>
                @page { margin: 18mm; }
                body { color: #111; font: 12pt/1.5 Arial, sans-serif; margin: 0 auto; max-width: 760px; }
                h1 { font-size: 22pt; margin: 0 0 4mm; }
                h2 { border-bottom: 1px solid #777; font-size: 16pt; margin: 8mm 0 3mm; padding-bottom: 1mm; }
                h3 { font-size: 13pt; margin: 4mm 0 2mm; }
                .instructions { color: #333; margin: 0 0 6mm; }
                .exercise { break-inside: avoid; margin: 0 0 5mm; }
                .prompt { margin: 0 0 2mm; }
                .answer-line { border-bottom: 1px solid #777; height: 9mm; }
                .phrase .answer-line + .answer-line { margin-top: 2mm; }
                section + section { break-before: page; page-break-before: always; }
                .answer-key { break-before: page; page-break-before: always; }
                .answer { margin: 0 0 2mm; }
                .cues-key { display: grid; grid-template-columns: repeat(auto-fill, minmax(120px, 1fr)); gap: 1mm 4mm; }
                .subheading { font-weight: 700; margin: 3mm 0 1mm; }
                .passage-text { line-height: 1.9; margin: 0 0 3mm; }
                .hl { border-radius: 0.4em; padding: 0.08em 0.14em; box-decoration-break: clone;
                    -webkit-box-decoration-break: clone; -webkit-print-color-adjust: exact; print-color-adjust: exact; }
                .passage { break-inside: avoid; margin: 0 0 5mm; }
                .group { break-inside: avoid; margin: 0 0 5mm; }
                .meta { color: #333; margin: 0 0 2mm; }
                .note { color: #333; margin: 2mm 0 0; }
                .items { margin: 0 0 2mm; padding-left: 6mm; }
                .translation { color: #333; margin: 0 0 2mm; }
                .read-sentence { margin: 0 0 2mm; }
                .act-cues { margin: 1mm 0 0; }
                .cues-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 4mm 6mm; }
                .cue-card { break-inside: avoid; margin: 0; }
                .cue-sentence { margin: 0 0 1mm; }
                .blank { border-bottom: 1px solid #777; display: inline-block; }
                .cue-cue { margin: 0; }
                .cue-meaning { color: #333; margin: 0; }
                .check-sentence { break-inside: avoid; margin: 0 0 6mm; }
                .check-words { display: flex; flex-wrap: wrap; gap: 3mm; align-items: flex-start; }
                .check-word { width: 120px; }
                .check-blank { border: 1px solid #777; border-radius: 12px; height: 8mm; margin-bottom: 2mm; }
                .check-photo { width: 120px; height: 120px; border-radius: 10px; object-fit: cover; }
                .check-photo-empty { border: 1px solid #bbb; box-sizing: border-box; }
                .check-emojis { margin: 1mm 0; }
                .check-meaning { margin: 0; }
                .check-meaning-context { color: #333; margin: 0; }
                .check-plain { align-self: center; }
                @media screen { body { padding: 24px; } }
            </style></head><body>""".trimIndent(),
        )
        appendLine("<h1>${labels.title.escapeHtml()}</h1>")
        append(body)
        if (answerKey.isNotEmpty()) {
            appendLine("<section class=\"answer-key\"><h2>${labels.answerKey.escapeHtml()}</h2>")
            append(answerKey)
            appendLine("</section>")
        }
        appendLine("</body></html>")
    }
}

private fun StringBuilder.appendWorksheetCoreSections(content: StudyWorksheetContent, labels: StudyWorksheetLabels) {
    if (content.vocabulary.isNotEmpty()) {
        appendLine("<section><h2>${labels.vocabulary.escapeHtml()}</h2>")
        content.vocabulary.forEachIndexed { index, item ->
            appendLine(
                "<div class=\"exercise vocabulary\"><p class=\"prompt\">${index + 1}. " +
                    "${item.prompt.escapeHtml()}</p><div class=\"answer-line\"></div></div>",
            )
        }
        appendLine("</section>")
    }
    if (content.phrases.isNotEmpty()) {
        appendLine("<section><h2>${labels.phrases.escapeHtml()}</h2>")
        content.phrases.forEachIndexed { index, item ->
            appendLine(
                "<div class=\"exercise phrase\"><p class=\"prompt\">${index + 1}. " +
                    "${item.prompt.escapeHtml()}</p><div class=\"answer-line\"></div>" +
                    "<div class=\"answer-line\"></div></div>",
            )
        }
        appendLine("</section>")
    }
}

private fun StringBuilder.appendWorksheetCoreAnswerKey(content: StudyWorksheetContent, labels: StudyWorksheetLabels) {
    if (content.vocabulary.isNotEmpty()) {
        appendLine("<h3>${labels.vocabulary.escapeHtml()}</h3>")
        content.vocabulary.forEachIndexed { index, item ->
            appendLine(
                "<p class=\"answer\">${index + 1}. ${item.prompt.escapeHtml()} — " +
                    "${item.answer.escapeHtml()}</p>",
            )
        }
    }
    if (content.phrases.isNotEmpty()) {
        appendLine("<h3>${labels.phrases.escapeHtml()}</h3>")
        content.phrases.forEachIndexed { index, item ->
            appendLine(
                "<p class=\"answer\">${index + 1}. ${item.prompt.escapeHtml()} — " +
                    "${item.answer.escapeHtml()}</p>",
            )
        }
    }
}

private fun StringBuilder.appendWorksheetTranslationSection(
    session: StudySessionResponse,
    inspection: StudyInspection,
    labels: StudyWorksheetLabels,
) {
    val inspectionBySource = inspection.sentences.associateBy { it.sourceText.trim() }
    appendLine("<section><h2>${labels.translation.escapeHtml()}</h2>")
    appendLine("<p class=\"subheading\">${labels.studyText.escapeHtml()}</p>")
    val sourceHtml = session.sentences.joinToString(" ") { sentence ->
        val mapping = inspectionBySource[sentence.text.trim()]
        worksheetHighlightedHtml(
            text = sentence.text,
            tokens = mapping?.sourceTokens.orEmpty(),
            colors = mapping?.let(::worksheetMappingColors).orEmpty(),
        )
    }
    appendLine("<p class=\"passage-text\">$sourceHtml</p>")
    appendLine("<p class=\"subheading\">${labels.translationText.escapeHtml()}</p>")
    appendLine("<p class=\"passage-text\">${worksheetTranslatedHtml(inspection)}</p>")
    appendLine("</section>")
}

private fun StringBuilder.appendWorksheetDescribeSection(
    passages: List<StudyDescribePassage>,
    labels: StudyWorksheetLabels,
) {
    appendLine("<section><h2>${labels.describe.escapeHtml()}</h2>")
    passages.forEach { passage ->
        appendLine("<div class=\"passage\"><h3>${passage.title.escapeHtml()}</h3>")
        appendLine("<p class=\"passage-text\">${worksheetDescribeTextHtml(passage)}</p>")
        if (passage.translation.isNotBlank()) {
            appendLine("<p class=\"subheading\">${labels.describeTranslation.escapeHtml()}</p>")
            val inspection = StudyInspection(passage.translation, passage.sentences)
            appendLine("<p class=\"passage-text\">${worksheetTranslatedHtml(inspection)}</p>")
        }
        appendLine("</div>")
    }
    appendLine("</section>")
}

private fun StringBuilder.appendWorksheetGroupsSection(groups: List<StudyWordGroup>, labels: StudyWorksheetLabels) {
    appendLine("<section><h2>${labels.groups.escapeHtml()}</h2>")
    groups.forEach { group ->
        appendLine("<div class=\"group\"><h3>${group.name.escapeHtml()}</h3>")
        val meta = listOfNotNull(
            "→ ${labels.sequenceBadge}".takeIf { group.isOrdered },
            group.category.trim().takeIf { it.isNotEmpty() },
        )
        if (meta.isNotEmpty()) {
            appendLine("<p class=\"meta\">${meta.joinToString(" · ").escapeHtml()}</p>")
        }
        val items = group.items.map { item ->
            val emoji = item.emoji.trim().ifEmpty { "🔹" }
            val gloss = item.gloss.trim()
            buildString {
                append("$emoji ${item.text.trim()}")
                if (gloss.isNotEmpty()) append(" — $gloss")
                if (item.inSession) append(" (${labels.inSessionBadge})")
            }.escapeHtml()
        }
        if (group.isOrdered) {
            appendLine("<p class=\"prompt\">${items.joinToString(" → ")}</p>")
        } else {
            appendLine("<ul class=\"items\">")
            items.forEach { appendLine("<li>$it</li>") }
            appendLine("</ul>")
        }
        val note = group.usageNote?.trim()?.takeIf(String::isNotEmpty)
        if (note != null) appendLine("<p class=\"note\">${note.escapeHtml()}</p>")
        appendLine("</div>")
    }
    appendLine("</section>")
}

private fun StringBuilder.appendWorksheetStructuresSection(
    structures: List<StudyStructure>,
    labels: StudyWorksheetLabels,
) {
    appendLine("<section><h2>${labels.structures.escapeHtml()}</h2>")
    structures.forEach { structure ->
        appendLine("<div class=\"group\"><h3>${structure.pattern.escapeHtml()}</h3>")
        if (structure.examplesFromText.isNotEmpty()) {
            appendLine("<p class=\"subheading\">${labels.sourceExamples.escapeHtml()}</p>")
            structure.examplesFromText.forEach { example ->
                appendLine("<p class=\"prompt\">${example.text.escapeHtml()}</p>")
                if (example.translation.isNotBlank()) {
                    appendLine("<p class=\"translation\">${example.translation.escapeHtml()}</p>")
                }
            }
        }
        if (structure.explanation.isNotBlank()) {
            appendLine("<p class=\"note\">${structure.explanation.escapeHtml()}</p>")
        }
        if (structure.variations.isNotEmpty()) {
            appendLine("<p class=\"subheading\">${labels.variations.escapeHtml()}</p>")
            structure.variations.forEach { variation ->
                appendLine("<p class=\"prompt\">${variation.text.escapeHtml()}</p>")
                if (variation.translation.isNotBlank()) {
                    appendLine("<p class=\"translation\">${variation.translation.escapeHtml()}</p>")
                }
            }
        }
        appendLine("</div>")
    }
    appendLine("</section>")
}

private fun StringBuilder.appendWorksheetReadSection(session: StudySessionResponse, labels: StudyWorksheetLabels) {
    appendLine("<section><h2>${labels.read.escapeHtml()}</h2>")
    session.sentences.forEach { sentence ->
        appendLine("<p class=\"read-sentence\">${sentence.tokens.joinToString("") { it.text }.escapeHtml()}</p>")
    }
    collectExpressPracticeSentences(session).forEach { example ->
        appendLine("<p class=\"read-sentence\">${example.text.escapeHtml()}</p>")
    }
    appendLine("</section>")
}

private fun StringBuilder.appendWorksheetActSection(
    phrases: List<StudyExampleSentence>,
    labels: StudyWorksheetLabels,
) {
    appendLine("<section><h2>${labels.act.escapeHtml()}</h2>")
    var previous: StudyActPrompt? = null
    phrases.forEachIndexed { index, phrase ->
        val prompt = nextStudyActPrompt(previous)
        previous = prompt
        val cues = listOf(prompt.emotion, prompt.volume, prompt.speed, prompt.audience)
            .joinToString(" · ") { "${it.emoji} ${it.label}" }
        appendLine("<div class=\"exercise act\"><p class=\"prompt\">${index + 1}. ${phrase.text.escapeHtml()}</p>")
        val translation = phrase.translation.trim()
        if (translation.isNotEmpty() && translation != phrase.text.trim()) {
            appendLine("<p class=\"translation\">${translation.escapeHtml()}</p>")
        }
        appendLine("<p class=\"act-cues\">${cues.escapeHtml()}</p></div>")
    }
    appendLine("</section>")
}

private fun StringBuilder.appendWorksheetCuesSection(
    session: StudySessionResponse,
    cards: List<StudyCueCard>,
    labels: StudyWorksheetLabels,
) {
    appendLine("<section><h2>${labels.cues.escapeHtml()}</h2>")
    appendLine("<div class=\"cues-grid\">")
    cards.forEachIndexed { index, card ->
        appendLine("<div class=\"cue-card\"><p class=\"cue-sentence\">${index + 1}. ${worksheetCueSentenceHtml(card)}</p>")
        val emojis = session.wordEmojisFor(card.answer)
        val cueLine = (listOf("↑") + emojis).joinToString(" ")
        appendLine("<p class=\"cue-cue\">${cueLine.escapeHtml()}</p>")
        appendLine("<p class=\"cue-meaning\">${card.meaning.escapeHtml()}</p></div>")
    }
    appendLine("</div></section>")
}

private fun StringBuilder.appendWorksheetCuesAnswerKey(cards: List<StudyCueCard>, labels: StudyWorksheetLabels) {
    appendLine("<h3>${labels.cues.escapeHtml()}</h3>")
    appendLine("<div class=\"cues-key\">")
    cards.forEachIndexed { index, card ->
        appendLine("<span class=\"cues-key-item\">${index + 1}. ${card.answer.escapeHtml()}</span>")
    }
    appendLine("</div>")
}

private fun worksheetCueSentenceHtml(card: StudyCueCard): String = buildString {
    card.sentenceParts.forEachIndexed { index, part ->
        if (index != card.missingTokenIndex) {
            append(part.escapeHtml())
        } else {
            append(part.takeWhile(Char::isWhitespace).escapeHtml())
            append("<span class=\"blank\">${"&nbsp;".repeat(card.answer.length.coerceAtLeast(4))}</span>")
            append(part.takeLastWhile(Char::isWhitespace).escapeHtml())
        }
    }
}

private fun StringBuilder.appendWorksheetCheckSection(
    sentences: List<StudyCheckSentence>,
    labels: StudyWorksheetLabels,
) {
    appendLine("<section><h2>${labels.check.escapeHtml()}</h2>")
    sentences.forEach { sentence ->
        appendLine("<div class=\"check-sentence\"><div class=\"check-words\">")
        sentence.words.forEach { word ->
            if (!word.isCue) {
                appendLine("<span class=\"check-plain\">${word.text.escapeHtml()}</span>")
                return@forEach
            }
            appendLine("<div class=\"check-word\"><div class=\"check-blank\"></div>")
            if (word.imageUrl != null) {
                appendLine("<img class=\"check-photo\" src=\"${word.imageUrl.escapeHtml()}\" alt=\"\">")
            } else {
                appendLine("<div class=\"check-photo check-photo-empty\"></div>")
            }
            if (word.emojis.isNotEmpty()) {
                appendLine("<div class=\"check-emojis\">${word.emojis.joinToString(" ").escapeHtml()}</div>")
            }
            studyVocabularyMeaningLines(word.literalMeaning, word.contextualMeaning).forEachIndexed { index, meaning ->
                if (index == 0) {
                    appendLine("<p class=\"check-meaning\"><b>${meaning.escapeHtml()}</b></p>")
                } else {
                    appendLine("<p class=\"check-meaning-context\">${meaning.escapeHtml()}</p>")
                }
            }
            appendLine("</div>")
        }
        appendLine("</div></div>")
    }
    appendLine("</section>")
}

// The print window has no app stylesheet, so highlight tones are inlined from the light theme.
private val worksheetHighlightColors = listOf(
    "#d8eaff", "#fce1c4", "#e5ddff", "#d8f1df", "#ffe0e8", "#d9f0f3", "#f1e8c9", "#e8e8ec",
)

private fun worksheetMappingColors(sentence: StudyInspectionSentence): Map<String, String> {
    val ids = (sentence.sourceTokens + sentence.translatedTokens)
        .mapNotNull { it.mappingId }
        .distinct()
        .sorted()
    return ids.mapIndexed { index, id -> id to worksheetHighlightColors[index % worksheetHighlightColors.size] }.toMap()
}

private fun worksheetHighlightedHtml(
    text: String,
    tokens: List<StudyInspectionToken>,
    colors: Map<String, String>,
): String {
    val visibleTokens = if (tokens.isNotEmpty() && tokens.joinToString("") { it.text } == text) {
        tokens
    } else {
        listOf(StudyInspectionToken(text))
    }
    return visibleTokens.joinToString("") { token ->
        val color = token.mappingId?.let(colors::get)
        if (color == null) {
            token.text.escapeHtml()
        } else {
            "<span class=\"hl\" style=\"background-color:$color\">${token.text.escapeHtml()}</span>"
        }
    }
}

private fun worksheetTranslatedHtml(inspection: StudyInspection): String = buildString {
    val text = inspection.translation
    var cursor = 0
    studyInspectionRanges(inspection).forEach { range ->
        if (range.start > cursor) append(text.substring(cursor, range.start).escapeHtml())
        append(
            worksheetHighlightedHtml(
                text = range.sentence.translatedText,
                tokens = range.sentence.translatedTokens,
                colors = worksheetMappingColors(range.sentence),
            ),
        )
        cursor = range.end
    }
    if (cursor < text.length) append(text.substring(cursor).escapeHtml())
}

private fun worksheetDescribeTextHtml(passage: StudyDescribePassage): String = buildString {
    var cursor = 0
    passage.sentences.forEach { sentence ->
        val start = passage.text.indexOf(sentence.sourceText, cursor)
        if (start >= cursor) {
            if (start > cursor) append(passage.text.substring(cursor, start).escapeHtml())
            append(
                worksheetHighlightedHtml(
                    text = sentence.sourceText,
                    tokens = sentence.sourceTokens,
                    colors = worksheetMappingColors(sentence),
                ),
            )
            cursor = start + sentence.sourceText.length
        }
    }
    if (cursor < passage.text.length) append(passage.text.substring(cursor).escapeHtml())
}

internal fun openStudyWorksheet(html: String): Boolean {
    return runCatching {
        val printWindow = window.open("", "_blank") ?: return@runCatching false
        printWindow.document.open()
        printWindow.document.write(html)
        printWindow.document.close()
        window.setTimeout({
            printWindow.focus()
            printWindow.print()
        }, 250)
        true
    }.getOrDefault(false)
}

private fun worksheetPhraseKey(text: String, translation: String): String =
    "${translation.trim().lowercase()}|${text.trim().lowercase()}"

private fun String.escapeHtml(): String = replace("&", "&amp;")
    .replace("<", "&lt;")
    .replace(">", "&gt;")
    .replace("\"", "&quot;")
    .replace("'", "&#39;")
