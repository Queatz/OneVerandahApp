package apap.oneverandah.screens

import apap.oneverandah.api.StudyExampleSentence
import apap.oneverandah.api.StudyInspection
import apap.oneverandah.api.StudyInspectionSentence
import apap.oneverandah.api.StudySentence
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyToken
import apap.oneverandah.api.StudyTokenStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StudyStoryTabTest {
    @Test
    fun `study mode groups contain tabs in requested progression order`() {
        val groups = studySessionModeGroups()

        assertEquals(
            listOf(
                StudySessionTabGroup.START,
                StudySessionTabGroup.EXPOSURE,
                StudySessionTabGroup.PRACTICE,
                StudySessionTabGroup.CHALLENGE,
                StudySessionTabGroup.FINISH,
            ),
            groups.map { it.group },
        )
        assertEquals(listOf(StudySessionMode.ALL, StudySessionMode.WATCH, StudySessionMode.QA), groups[0].modes)
        assertEquals(
            listOf(
                StudySessionMode.TRANSLATION,
                StudySessionMode.DESCRIBE,
                StudySessionMode.STUDY,
                StudySessionMode.STORY,
                StudySessionMode.ADVENTURE,
                StudySessionMode.WORDS,
                StudySessionMode.GROUPS,
                StudySessionMode.STRUCTURES,
                StudySessionMode.READ,
                StudySessionMode.IDENTIFY,
                StudySessionMode.SCENES,
                StudySessionMode.MESH,
                StudySessionMode.PAIRS,
                StudySessionMode.EXPLORE,
            ),
            groups[1].modes,
        )
        assertEquals(
            listOf(
                StudySessionMode.LISTEN,
                StudySessionMode.SPEAK,
                StudySessionMode.FLUENCY,
                StudySessionMode.ACT,
                StudySessionMode.RECALL,
                StudySessionMode.CUES,
                StudySessionMode.CHECK,
                StudySessionMode.WRITE,
                StudySessionMode.EXPRESS,
                StudySessionMode.EMPHASIS,
                StudySessionMode.VISUALIZE,
                StudySessionMode.WALK,
                StudySessionMode.BUBBLES,
                StudySessionMode.GARDEN,
            ),
            groups[2].modes,
        )
        assertEquals(
            listOf(StudySessionMode.PLAY, StudySessionMode.TALK, StudySessionMode.COMPREHEND),
            groups[3].modes,
        )
        assertEquals(listOf(StudySessionMode.TEST), groups[4].modes)
        assertTrue(StudySessionTabGroup.TOOLS !in groups.map { it.group })
    }

    @Test
    fun `Describe retry snapshot clears previous failure while retaining attempted state`() {
        val current = StudySessionResponse(
            text = "I wake early.",
            textLanguageTag = "en",
            sentences = emptyList(),
            describeAttempted = true,
            describeFailed = true,
        )
        val incoming = current.copy(describeFailed = false)

        val merged = mergeStudySessionSnapshot(current, incoming)

        assertTrue(merged.describeAttempted)
        assertEquals(false, merged.describeFailed)
    }

    @Test
    fun `Describe retry shows loading immediately while the retry is pending`() {
        val failed = StudySessionResponse(
            text = "I wake early.",
            textLanguageTag = "en",
            sentences = emptyList(),
            describeAttempted = true,
            describeFailed = true,
        )

        assertEquals(false, shouldShowDescribeLoading(failed, retrying = false))
        assertTrue(shouldShowDescribeLoading(failed, retrying = true))
        assertTrue(shouldShowDescribeLoading(failed.copy(describeFailed = false), retrying = false))
    }

    @Test
    fun `Groups retry snapshot clears previous failure and shows loading while pending`() {
        val current = StudySessionResponse(
            text = "ဒီနေ့ အလုပ်ရှိတယ်။",
            textLanguageTag = "my",
            sentences = emptyList(),
            groupsAttempted = true,
            groupsFailed = true,
        )
        val merged = mergeStudySessionSnapshot(current, current.copy(groupsFailed = false))

        assertTrue(merged.groupsAttempted)
        assertEquals(false, merged.groupsFailed)
        assertEquals(false, shouldShowGroupsLoading(current, retrying = false))
        assertTrue(shouldShowGroupsLoading(current, retrying = true))
        assertTrue(shouldShowGroupsLoading(merged, retrying = false))
    }

    @Test
    fun `Describe retry resolves persisted id from active or route session when mapping is missing`() {
        assertEquals("mapped-session", resolveStudyBuildSessionId("mapped-session", null, null))
        assertEquals("active-session", resolveStudyBuildSessionId(null, "active-session", null))
        assertEquals("route-session", resolveStudyBuildSessionId(null, null, "route-session"))
        assertEquals("mapped-session", resolveStudyBuildSessionId("mapped-session", "active-session", "route-session"))
    }

    @Test
    fun `Act cues use distinct emojis and rotate without immediate repeats`() {
        val allCues = STUDY_ACT_EMOTIONS + STUDY_ACT_VOLUMES + STUDY_ACT_AUDIENCES + STUDY_ACT_SPEEDS
        assertEquals(16, allCues.map { it.emoji }.toSet().size)
        assertEquals(
            listOf("Excited", "Happy", "Sad", "Scared", "Tired", "Surprised", "Indifferent"),
            STUDY_ACT_EMOTIONS.map { it.label },
        )
        assertEquals(listOf("Quietly", "Normally", "Loudly"), STUDY_ACT_VOLUMES.map { it.label })
        assertEquals(
            listOf("Thinking out loud", "To a friend", "To a group of people"),
            STUDY_ACT_AUDIENCES.map { it.label },
        )
        assertEquals(listOf("Slowly", "Normal", "Quickly"), STUDY_ACT_SPEEDS.map { it.label })

        var previous = nextStudyActPrompt()
        repeat(50) {
            val next = nextStudyActPrompt(previous)
            assertNotEquals(previous.emotion, next.emotion)
            assertNotEquals(previous.volume, next.volume)
            assertNotEquals(previous.audience, next.audience)
            assertNotEquals(previous.speed, next.speed)
            previous = next
        }
    }

    @Test
    fun `Story example activation speaks and toggles the word table`() {
        var spoken = false
        var toggled = false

        activateStudyExampleSentence(
            onPlay = { spoken = true },
            onToggleBreakdown = { toggled = true },
        )

        assertTrue(spoken)
        assertTrue(toggled)
    }

    @Test
    fun `emphasis includes ready words and continues in a loop`() {
        val session = StudySessionResponse(
            text = "I like it.",
            textLanguageTag = "en",
            sentences = listOf(
                StudySentence(
                    text = "I like it.",
                    tokens = listOf(
                        StudyToken("I", literalMeaning = "me"),
                        StudyToken(" ", status = StudyTokenStatus.PLAIN),
                        StudyToken("like", literalMeaning = "enjoy"),
                        StudyToken(" it", status = StudyTokenStatus.PENDING, literalMeaning = "that"),
                    ),
                ),
            ),
        )

        val words = studyEmphasisWords(session)
        assertEquals(listOf("I", "like"), words.map { it.token.text })
        val emphasizedSentence = studyEmphasisSentenceTokens(session, words.last())
        assertEquals(listOf("I", " ", "like", " it"), emphasizedSentence.map { it.token.text })
        assertEquals(listOf("", "", "", ""), emphasizedSentence.map { it.prefix })
        assertEquals(listOf(false, false, true, false), emphasizedSentence.map { it.emphasized })
        assertEquals(1, nextStudyEmphasisIndex(0, 2))
        assertEquals(0, nextStudyEmphasisIndex(1, 2))
        assertEquals(0, nextStudyEmphasisIndex(0, 0))
    }

    @Test
    fun `emphasis preserves spaces from a spaced sentence without spacing before punctuation`() {
        val session = StudySessionResponse(
            text = "Привет мир.",
            textLanguageTag = "ru",
            sentences = listOf(
                StudySentence(
                    text = "Привет мир.",
                    tokens = listOf(
                        StudyToken("Привет", literalMeaning = "hello"),
                        StudyToken("мир", literalMeaning = "world"),
                        StudyToken("."),
                    ),
                ),
            ),
        )

        val current = studyEmphasisWords(session).first()

        assertEquals(listOf("", " ", ""), studyEmphasisSentenceTokens(session, current).map { it.prefix })
    }

    @Test
    fun `emphasis does not add spaces to an unspaced sentence`() {
        val session = StudySessionResponse(
            text = "မင်္ဂလာပါကမ္ဘာ",
            textLanguageTag = "my",
            sentences = listOf(
                StudySentence(
                    text = "မင်္ဂလာပါကမ္ဘာ",
                    tokens = listOf(
                        StudyToken("မင်္ဂလာပါ", literalMeaning = "hello"),
                        StudyToken("ကမ္ဘာ", literalMeaning = "world"),
                    ),
                ),
            ),
        )

        val current = studyEmphasisWords(session).first()

        assertEquals(listOf("", ""), studyEmphasisSentenceTokens(session, current).map { it.prefix })
    }

    @Test
    fun `emphasis image lookahead wraps and never repeats current position`() {
        val words = listOf("one", "two", "three", "four", "five").mapIndexed { index, text ->
            StudyEmphasisWord(0, index, StudyToken(text))
        }

        assertEquals(
            listOf("one", "two", "three"),
            studyEmphasisUpcomingWords(words, currentIndex = 4).map { it.token.text },
        )
        assertEquals(
            listOf("two"),
            studyEmphasisUpcomingWords(words.take(2), currentIndex = 0).map { it.token.text },
        )
        assertTrue(studyEmphasisUpcomingWords(words.take(1), currentIndex = 0).isEmpty())
    }

    @Test
    fun `emphasis jump index resolves dissectable words across sentences`() {
        val session = StudySessionResponse(
            text = "I like it. She runs.",
            textLanguageTag = "en",
            sentences = listOf(
                StudySentence(
                    text = "I like it.",
                    tokens = listOf(
                        StudyToken("I", literalMeaning = "me"),
                        StudyToken(" ", status = StudyTokenStatus.PLAIN),
                        StudyToken("like", literalMeaning = "enjoy"),
                        StudyToken(".", status = StudyTokenStatus.PLAIN),
                    ),
                ),
                StudySentence(
                    text = "She runs.",
                    tokens = listOf(
                        StudyToken("She", literalMeaning = "her"),
                        StudyToken(" ", status = StudyTokenStatus.PLAIN),
                        StudyToken("runs", literalMeaning = "jogs"),
                        StudyToken(".", status = StudyTokenStatus.PLAIN),
                    ),
                ),
            ),
        )

        val words = studyEmphasisWords(session)
        assertEquals(0, studyEmphasisWordIndex(words, sentenceIndex = 0, tokenIndex = 0))
        assertEquals(1, studyEmphasisWordIndex(words, sentenceIndex = 0, tokenIndex = 2))
        assertEquals(2, studyEmphasisWordIndex(words, sentenceIndex = 1, tokenIndex = 0))
        assertEquals(3, studyEmphasisWordIndex(words, sentenceIndex = 1, tokenIndex = 2))
        assertNull(studyEmphasisWordIndex(words, sentenceIndex = 0, tokenIndex = 1))
        assertNull(studyEmphasisWordIndex(words, sentenceIndex = 0, tokenIndex = 3))
        assertNull(studyEmphasisWordIndex(words, sentenceIndex = 2, tokenIndex = 0))
    }

    @Test
    fun `emphasis arrow movement wraps in both directions`() {
        assertEquals(1, moveStudyEmphasisIndex(0, delta = 1, wordCount = 3))
        assertEquals(0, moveStudyEmphasisIndex(2, delta = 1, wordCount = 3))
        assertEquals(2, moveStudyEmphasisIndex(0, delta = -1, wordCount = 3))
        assertEquals(1, moveStudyEmphasisIndex(2, delta = -1, wordCount = 3))
        assertEquals(0, moveStudyEmphasisIndex(0, delta = 1, wordCount = 0))
        assertEquals(0, moveStudyEmphasisIndex(0, delta = -1, wordCount = 0))
    }

    @Test
    fun `translation ranges skip malformed sentence mappings without dropping full text`() {
        val inspection = StudyInspection(
            translation = "Bonjour. Au revoir.",
            sentences = listOf(
                StudyInspectionSentence("Hello.", "Bonjour."),
                StudyInspectionSentence("Broken.", "Not present."),
                StudyInspectionSentence("Goodbye.", "Au revoir."),
            ),
        )

        val ranges = studyInspectionRanges(inspection)

        assertEquals(listOf("Bonjour.", "Au revoir."), ranges.map {
            inspection.translation.substring(it.start, it.end)
        })
        assertEquals("Bonjour. Au revoir.", inspection.translation)
    }
    @Test
    fun `nextStoryContinuePosition advances within words then transitions to sentences`() {
        val (phase1, step1) = nextStoryContinuePosition(
            phase = StudyStoryPhase.WORDS,
            stepIndex = 0,
            wordStepCount = 3,
            sentenceCount = 2,
        )
        assertEquals(StudyStoryPhase.WORDS, phase1)
        assertEquals(1, step1)

        val (phase2, step2) = nextStoryContinuePosition(
            phase = StudyStoryPhase.WORDS,
            stepIndex = 2,
            wordStepCount = 3,
            sentenceCount = 2,
        )
        assertEquals(StudyStoryPhase.SENTENCES, phase2)
        assertEquals(0, step2)
    }

    @Test
    fun `nextStoryContinuePosition wraps to the first card after the last sentence`() {
        val (phase1, step1) = nextStoryContinuePosition(
            phase = StudyStoryPhase.SENTENCES,
            stepIndex = 0,
            wordStepCount = 3,
            sentenceCount = 2,
        )
        assertEquals(StudyStoryPhase.SENTENCES, phase1)
        assertEquals(1, step1)

        val (phase2, step2) = nextStoryContinuePosition(
            phase = StudyStoryPhase.SENTENCES,
            stepIndex = 1,
            wordStepCount = 3,
            sentenceCount = 2,
        )
        assertEquals(StudyStoryPhase.WORDS, phase2)
        assertEquals(0, step2)
    }

    @Test
    fun `currentStoryChapterIndex follows the active word or sentence step`() {
        val wordSteps = listOf(
            StoryWordStep(sentenceIndex = 0, tokenIndex = 0),
            StoryWordStep(sentenceIndex = 2, tokenIndex = 0),
        )

        assertEquals(2, currentStoryChapterIndex(StudyStoryPhase.WORDS, 1, wordSteps, sentenceCount = 3))
        assertEquals(1, currentStoryChapterIndex(StudyStoryPhase.SENTENCES, 1, wordSteps, sentenceCount = 3))
        assertEquals(null, currentStoryChapterIndex(StudyStoryPhase.WORDS, 0, emptyList(), sentenceCount = 0))
    }

    @Test
    fun `storyChapterPosition starts at the first word step for a selected sentence`() {
        val wordSteps = listOf(
            StoryWordStep(sentenceIndex = 1, tokenIndex = 0),
            StoryWordStep(sentenceIndex = 2, tokenIndex = 0),
            StoryWordStep(sentenceIndex = 2, tokenIndex = 1),
        )

        assertEquals(StudyStoryPhase.WORDS to 1, storyChapterPosition(2, wordSteps, sentenceCount = 3))
    }

    @Test
    fun `storyChapterPosition falls back to sentence phase when chapter has no word steps`() {
        val wordSteps = listOf(StoryWordStep(sentenceIndex = 0, tokenIndex = 0))

        assertEquals(StudyStoryPhase.SENTENCES to 1, storyChapterPosition(1, wordSteps, sentenceCount = 2))
        assertEquals(null, storyChapterPosition(2, wordSteps, sentenceCount = 2))
    }

    @Test
    fun `story chapter labels truncate long sentence text`() {
        val label = storyChapterLabel(12, "A very long sentence that should be shortened in the chapter selector.")

        assertTrue(label.startsWith("12. "))
        assertTrue(label.endsWith("…"))
        assertEquals(STORY_CHAPTER_LABEL_MAX_LENGTH, label.length)
    }

    @Test
    fun `collectStoryWordSteps produces steps for all dissectable tokens and examples`() {
        val session = StudySessionResponse(
            text = "Hello world",
            textLanguageTag = "en",
            sentences = listOf(
                StudySentence(
                    text = "Hello world",
                    tokens = listOf(
                        StudyToken(
                            text = "Hello",
                            literalMeaning = "greeting",
                            exampleSentences = listOf(
                                StudyExampleSentence("Hello there", "General greeting"),
                            ),
                        ),
                        StudyToken(text = " ", status = StudyTokenStatus.PLAIN),
                        StudyToken(text = "world", literalMeaning = "planet"),
                    ),
                ),
            ),
        )
        val steps = collectStoryWordSteps(session)
        assertEquals(3, steps.size)
        assertEquals(0, steps[0].sentenceIndex)
        assertEquals(0, steps[0].tokenIndex)
        assertEquals(null, steps[0].exampleIndex)

        assertEquals(0, steps[1].sentenceIndex)
        assertEquals(0, steps[1].tokenIndex)
        assertEquals(0, steps[1].exampleIndex)

        assertEquals(0, steps[2].sentenceIndex)
        assertEquals(2, steps[2].tokenIndex)
        assertEquals(null, steps[2].exampleIndex)
    }
}
