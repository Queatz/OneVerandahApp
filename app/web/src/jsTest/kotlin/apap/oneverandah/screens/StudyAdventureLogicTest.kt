package apap.oneverandah.screens

import apap.oneverandah.api.StudyAdventureProgress
import apap.oneverandah.api.StudyExampleSentence
import apap.oneverandah.api.StudyExampleToken
import apap.oneverandah.api.StudySentence
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyToken
import apap.oneverandah.api.StudyTokenStatus
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StudyAdventureLogicTest {
    @Test
    fun `levels include translatable ready words and deduplicated translated examples`() {
        val example = StudyExampleSentence(
            text = "Children are playing.",
            translation = "Children are playing.",
            tokens = listOf(
                StudyExampleToken("Children", translation = "kids", contextualMeaning = "kids"),
                StudyExampleToken("are", translation = "are"),
                StudyExampleToken("playing", contextualMeaning = "playing a game"),
            ),
        )
        val session = StudySessionResponse(
            text = "In the park, children play.",
            textLanguageTag = "en",
            sentences = listOf(
                StudySentence(
                    text = "In the park, children play.",
                    imageUrl = "https://example.test/park.jpg",
                    translation = "Children are playing in the garden.",
                    tokens = listOf(
                        StudyToken("In", literalMeaning = "in", contextualMeaning = "inside", imageUrl = "https://example.test/in-word.jpg"),
                        StudyToken("the", status = StudyTokenStatus.PLAIN),
                        StudyToken("park", literalMeaning = "garden", contextualMeaning = "garden", exampleSentences = listOf(example, example)),
                        StudyToken("later", status = StudyTokenStatus.PENDING, contextualMeaning = "after"),
                        StudyToken("play", status = StudyTokenStatus.READY),
                    ),
                ),
                StudySentence(
                    text = "Still loading.",
                    tokens = listOf(StudyToken("loading", status = StudyTokenStatus.PENDING)),
                ),
            ),
        )

        val levels = buildAdventureLevels(session)

        assertEquals(1, levels.size)
        assertEquals("https://example.test/park.jpg", levels.single().imageUrl)
        assertEquals(listOf("In", "park"), levels.single().sentence.words.map { it.targetText })
        assertEquals(listOf("in; inside", "garden"), levels.single().sentence.words.map { it.sourceText })
        assertEquals("https://example.test/in-word.jpg", levels.single().sentence.words.first().imageUrl)
        assertEquals("Children are playing in the garden.", levels.single().sentence.translation)
        assertEquals(listOf("In the park, children play.", "Children are playing."), levels.single().sentences.map { it.text })
        assertEquals(listOf("kids", "are", "playing a game"), levels.single().sentences.last().words.map { it.sourceText })
        assertEquals("Children are playing.", levels.single().sentences.last().translation)
    }

    @Test
    fun `level review makes paired shuffled cards and flips between target and meaning`() {
        val words = listOf(
            AdventureWord("one", "meaning one"),
            AdventureWord("ONE", "meaning one", imageUrl = "https://example.test/one-word.jpg"),
            AdventureWord("two", "meaning two"),
            AdventureWord("three", "meaning three"),
            AdventureWord("four", "meaning four"),
            AdventureWord("five", "meaning five"),
        )

        val deck = adventureReviewDeck(words, Random(1))
        val keys = words.map { it.targetText.trim().lowercase() to it.sourceText.trim().lowercase() }.distinct()

        assertEquals(keys.size * 2, deck.size)
        assertEquals(keys.toSet(), deck.map { it.word.targetText.trim().lowercase() to it.word.sourceText.trim().lowercase() }.toSet())
        keys.forEach { (target, source) ->
            val pairedCards = deck.filter {
                it.word.targetText.trim().lowercase() == target && it.word.sourceText.trim().lowercase() == source
            }
            assertEquals(2, pairedCards.size)
            assertEquals(setOf(false, true), pairedCards.map { it.startsOnMeaning }.toSet())
        }
        assertEquals("https://example.test/one-word.jpg", deck.first { it.word.targetText.equals("one", ignoreCase = true) }.word.imageUrl)
        assertEquals("one", adventureReviewCardText(words.first(), flipped = false))
        assertEquals("meaning one", adventureReviewCardText(words.first(), flipped = true))
        assertEquals(false, adventureReviewCardShowingMeaning(AdventureReviewCard(words.first(), false), toggled = false))
        assertEquals(true, adventureReviewCardShowingMeaning(AdventureReviewCard(words.first(), false), toggled = true))
        assertEquals(true, adventureReviewCardShowingMeaning(AdventureReviewCard(words.first(), true), toggled = false))
        assertEquals(false, adventureReviewCardShowingMeaning(AdventureReviewCard(words.first(), true), toggled = true))
        assertEquals(true, toggleAdventureReviewCard(false))
        assertEquals(false, toggleAdventureReviewCard(true))
    }

    @Test
    fun `main sentence without a translation does not use joined word glosses`() {
        val session = StudySessionResponse(
            text = "In the park.",
            textLanguageTag = "en",
            sentences = listOf(
                StudySentence(
                    text = "In the park.",
                    tokens = listOf(
                        StudyToken("In", contextualMeaning = "inside"),
                        StudyToken("park", contextualMeaning = "garden"),
                    ),
                ),
            ),
        )

        assertEquals("", buildAdventureLevels(session).single().sentence.translation)
    }

    @Test
    fun `timer shortens by health and is bounded at three seconds`() {
        assertEquals(listOf(15_000, 13_000, 11_000, 9_000, 7_000, 5_000, 3_000), (0..6).map(::adventureTimerMs))
        assertEquals(3_000, adventureTimerMs(7))
        assertEquals(15_000, adventureTimerMs(-1))
    }

    @Test
    fun `correct wrong and duplicate word clicks update only the prompted word`() {
        val words = listOf(
            AdventureWord("play", "play"),
            AdventureWord("playing", "playing"),
            AdventureWord("play", "play"),
        )
        val initialStreaks = listOf(0, 0, 0)
        assertEquals(listOf(1, 0, 0), applyAdventureClick(listOf(0, 0, 0), initialStreaks, words, 0, 0, 1).health)
        assertEquals(listOf(0, 0, 0), applyAdventureClick(listOf(1, 0, 0), initialStreaks, words, 0, 1, 1).health)
        assertEquals(listOf(1, 0, 0), applyAdventureClick(listOf(0, 0, 0), initialStreaks, words, 0, 2, 2).health)
        assertEquals(listOf(7, 0, 0), applyAdventureClick(listOf(7, 0, 0), initialStreaks, words, 0, 0, 1).health)
    }

    @Test
    fun `three consecutive correct clicks master the word`() {
        val words = listOf(AdventureWord("play", "jouer"))
        var result = AdventureClickResult(listOf(0), listOf(0))

        repeat(2) {
            result = applyAdventureClick(result.health, result.streaks, words, 0, 0, 1)
        }
        assertEquals(listOf(2), result.health)
        assertEquals(listOf(2), result.streaks)
        assertNull(result.streakMasteredIndex)

        result = applyAdventureClick(result.health, result.streaks, words, 0, 0, 1)

        assertEquals(listOf(ADVENTURE_MAX_HEALTH), result.health)
        assertEquals(listOf(3), result.streaks)
        assertEquals(0, result.streakMasteredIndex)
    }

    @Test
    fun `a miss resets only the prompted word streak`() {
        val words = listOf(AdventureWord("play", "jouer"), AdventureWord("run", "courir"))
        var result = AdventureClickResult(listOf(0, 0), listOf(0, 0))
        result = applyAdventureClick(result.health, result.streaks, words, 0, 0, 1)
        result = applyAdventureClick(result.health, result.streaks, words, 0, 0, 1)
        result = applyAdventureClick(result.health, result.streaks, words, 0, 1, 1)

        assertEquals(listOf(1, 0), result.health)
        assertEquals(listOf(0, 0), result.streaks)
        assertNull(result.streakMasteredIndex)
    }

    @Test
    fun `streak continues while other words are prompted`() {
        val words = listOf(AdventureWord("play", "jouer"), AdventureWord("run", "courir"))
        var result = AdventureClickResult(listOf(0, 0), listOf(0, 0))
        result = applyAdventureClick(result.health, result.streaks, words, 0, 0, 1)
        result = applyAdventureClick(result.health, result.streaks, words, 1, 1, 1)
        result = applyAdventureClick(result.health, result.streaks, words, 0, 0, 1)

        assertEquals(listOf(2, 1), result.health)
        assertEquals(listOf(2, 1), result.streaks)
        assertNull(result.streakMasteredIndex)
    }

    @Test
    fun `timeouts lose one health and never go below zero`() {
        assertEquals(listOf(0, 3), applyAdventureTimeout(listOf(0, 3), listOf(0, 0), 0).health)
        assertEquals(listOf(0, 2), applyAdventureTimeout(listOf(0, 3), listOf(0, 0), 1).health)
        assertEquals(listOf(0, 3), applyAdventureTimeout(listOf(0, 3), listOf(0, 0), 8).health)
    }

    @Test
    fun `timeout resets only the timed out word streak`() {
        val timedOut = applyAdventureTimeout(listOf(2, 1), listOf(2, 1), 0)

        assertEquals(listOf(1, 1), timedOut.health)
        assertEquals(listOf(0, 1), timedOut.streaks)
    }

    @Test
    fun `prompt selection skips completed words and avoids repeating the previous prompt`() {
        assertEquals(1, pickAdventurePrompt(listOf(7, 0, 7), random = Random(4)))
        val next = pickAdventurePrompt(listOf(0, 0, 0), previous = 1, random = Random(2))
        assertTrue(next == 0 || next == 2)
        assertNull(pickAdventurePrompt(listOf(7, 7)))
    }

    @Test
    fun `unlocking follows completed levels and progress merge never regresses completion`() {
        assertEquals(setOf(0), adventureUnlockedLevels(null, 4))
        assertEquals(setOf(0, 1, 2), adventureUnlockedLevels(StudyAdventureProgress(completedLevels = 2), 4))
        assertEquals(setOf(0, 1, 2, 3), adventureUnlockedLevels(StudyAdventureProgress(completedLevels = 8), 4))

        val completed = StudyAdventureProgress(completedLevels = 2, levelIndex = 2, updatedAt = 100)
        val older = StudyAdventureProgress(completedLevels = 1, levelIndex = 1, updatedAt = 200)
        assertEquals(completed, mergeAdventureProgress(completed, older))
        assertEquals(StudyAdventureProgress(completedLevels = 2, levelIndex = 3, updatedAt = 300), mergeAdventureProgress(
            completed,
            StudyAdventureProgress(completedLevels = 2, levelIndex = 3, updatedAt = 300),
        ))
    }

    @Test
    fun `stage intro formats level and 1-based stage count correctly`() {
        assertEquals("Level 1 • Stage 1 / 19", adventureStageIntro("Level 1", 1, 19))
        assertEquals("Level 2 • Stage 3 / 5", adventureStageIntro("Level 2", 3, 5))
        assertEquals("Level 3 • Stage 1 / 1", adventureStageIntro("Level 3", 0, 0))
    }
}