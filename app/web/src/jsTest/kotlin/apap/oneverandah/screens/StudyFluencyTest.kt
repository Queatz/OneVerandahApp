package apap.oneverandah.screens

import apap.oneverandah.api.SpeechWordTiming
import apap.oneverandah.api.StudyComprehendActionKind
import apap.oneverandah.api.StudyComprehendEnvironment
import apap.oneverandah.api.StudyComprehendGroundType
import apap.oneverandah.api.StudyComprehendObject
import apap.oneverandah.api.StudyComprehendObjectAction
import apap.oneverandah.api.StudyComprehendScene
import apap.oneverandah.api.StudyComprehendTask
import apap.oneverandah.api.StudyComprehendTile
import apap.oneverandah.api.StudyComprehendTimeOfDay
import apap.oneverandah.api.StudyComprehendWeather
import apap.oneverandah.api.StudyComprehendWorld
import apap.oneverandah.api.StudyDescribePassage
import apap.oneverandah.api.StudyExampleSentence
import apap.oneverandah.api.StudyExamBeat
import apap.oneverandah.api.StudyExamBeatKind
import apap.oneverandah.api.StudyExamScene
import apap.oneverandah.api.StudyInspection
import apap.oneverandah.api.StudyInspectionSentence
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudySentence
import apap.oneverandah.api.StudyTalkScene
import apap.oneverandah.api.StudyTalkTurn
import apap.oneverandah.api.StudyTalkWorld
import apap.oneverandah.api.StudyToken
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StudyFluencyTest {
    @Test
    fun `fluency collects target language content from populated session sources and sorts by length`() {
        val comprehendObject = StudyComprehendObject(
            id = "character",
            spriteId = "character-sprite",
            x = 1,
            z = 1,
            targetName = "Comprehend character name",
            actions = listOf(
                StudyComprehendObjectAction("give", StudyComprehendActionKind.INSPECT, "Give"),
                StudyComprehendObjectAction("take", StudyComprehendActionKind.INSPECT, "Take"),
            ),
            spokenText = "Comprehend greeting.",
            acceptSpokenText = "Comprehend acceptance.",
            declineSpokenText = "Comprehend refusal.",
        )
        val comprehendScene = StudyComprehendScene(
            id = "scene",
            title = "Learner-language title",
            description = "Learner-language description",
            environment = StudyComprehendEnvironment.OUTDOOR,
            timeOfDay = StudyComprehendTimeOfDay.DAYTIME,
            weather = StudyComprehendWeather.SUNNY,
            playerSpawnX = 0,
            playerSpawnZ = 0,
            tiles = listOf(StudyComprehendTile(StudyComprehendGroundType.GRASS)),
            objects = listOf(comprehendObject),
            tasks = listOf(StudyComprehendTask("task", "Learner-language task")),
        )
        val session = StudySessionResponse(
            text = "Long main text not used when sentence rows are present.",
            textLanguageTag = "es",
            sentences = listOf(
                StudySentence(
                    text = "I am ready.",
                    tokens = listOf(
                        StudyToken(
                            text = "ready",
                            exampleSentences = listOf(StudyExampleSentence("Token example sentence.")),
                        ),
                    ),
                ),
            ),
            practiceSentences = listOf(
                StudyExampleSentence("Practice example."),
                StudyExampleSentence("TOKEN EXAMPLE SENTENCE."),
            ),
            inspection = StudyInspection(
                translation = "Learner-language translation",
                sentences = listOf(
                    StudyInspectionSentence(
                        sourceText = "Target inspection words.",
                        translatedText = "Learner-language translated words",
                    ),
                ),
            ),
            describe = listOf(
                StudyDescribePassage(
                    "Learner-language title",
                    "Describe passage.",
                    "Learner-language translation",
                    sentences = listOf(
                        StudyInspectionSentence("Describe target sentence.", "Learner-language translated sentence"),
                    ),
                ),
            ),
            talkWorld = StudyTalkWorld(
                setting = "Learner-language setting",
                scenes = listOf(
                    StudyTalkScene(
                        id = "talk-scene",
                        title = "Learner-language title",
                        description = "Learner-language description",
                        turns = listOf(
                            StudyTalkTurn(
                                id = "turn",
                                speakerCharacterId = "speaker",
                                expressionId = "expression",
                                characterLine = "Talk character line.",
                                intention = "Learner-language intention",
                                reply = "Talk learner reply.",
                            ),
                        ),
                    ),
                ),
            ),
            comprehendWorld = StudyComprehendWorld("setting", sprites = emptyList(), scenes = listOf(comprehendScene)),
            examScene = StudyExamScene(
                id = "exam",
                setting = "Learner-language setting",
                beats = listOf(
                    StudyExamBeat(
                        id = "beat",
                        kind = StudyExamBeatKind.LISTEN,
                        speakerId = "speaker",
                        speakerName = "Name",
                        line = "Test target line.",
                        prompt = "Learner-language prompt",
                        expectedMeaning = "Learner-language meaning",
                        sourceSentence = "Test source sentence.",
                    ),
                ),
            ),
        )

        val texts = collectStudyFluencyTexts(session)

        assertEquals(texts.size, texts.distinctBy { it.lowercase() }.size)
        assertEquals(texts.sortedWith(compareBy<String> { it.length }.thenBy { it.lowercase() }), texts)
        listOf(
            "I am ready.",
            "Target inspection words.",
            "Describe passage.",
            "Describe target sentence.",
            "Token example sentence.",
            "Practice example.",
            "Talk character line.",
            "Talk learner reply.",
            "Comprehend greeting.",
            "Comprehend character name",
            "Comprehend acceptance.",
            "Comprehend refusal.",
            "Test target line.",
        ).forEach { expected -> assertTrue(expected in texts, "Missing target-language text: $expected") }
        listOf("Give", "Take").forEach { excluded -> assertTrue(excluded !in texts, "Unexpected Comprehend command: $excluded") }
        listOf("Learner-language translation", "translated words", "Learner-language prompt", "Test source sentence.")
            .forEach { excluded -> assertTrue(texts.none { it.contains(excluded, ignoreCase = true) }) }
    }

    @Test
    fun `main text is used when sentence records are missing and blank text is ignored`() {
        val session = StudySessionResponse(text = "  Target   fallback text. ", textLanguageTag = "es", sentences = emptyList())
        assertEquals(listOf("Target fallback text."), collectStudyFluencyTexts(session))
        assertEquals(emptyList(), collectStudyFluencyTexts(session.copy(text = "  ")))
    }

    @Test
    fun `stages use three speed bands with listen stages at the start of each band`() {
        assertEquals(listOf(0.6, 0.6, 0.6, 0.8, 0.8, 0.8, 1.0, 1.0), (1..8).map(::studyFluencyStageSpeed))
        assertEquals(listOf(1_667, 1_667, 1_667, 1_250, 1_250, 1_250, 1_000, 1_000), (1..8).map { studyFluencyStageDurationMs(1_000, it) })
        assertEquals(listOf(true, false, false, true, false, false, true, false), (1..8).map(::studyFluencyStageIsListening))
        assertEquals(1, studyFluencyStageDurationMs(0, 1))
    }

    @Test
    fun `countdown routes listen and speak stages and all eight stages advance`() {
        var progress = StudyFluencyProgress(stage = 1, phase = StudyFluencyPhase.COUNTDOWN)
        progress = finishStudyFluencyCountdown(progress)
        assertEquals(StudyFluencyPhase.LISTENING, progress.phase)
        progress = finishStudyFluencyListen(progress)
        assertEquals(StudyFluencyProgress(stage = 2, phase = StudyFluencyPhase.COUNTDOWN), progress)

        progress = finishStudyFluencyCountdown(progress)
        assertEquals(StudyFluencyPhase.RUNNING, progress.phase)
        progress = finishStudyFluencyTimer(progress)
        assertEquals(StudyFluencyProgress(stage = 3, phase = StudyFluencyPhase.COUNTDOWN), progress)

        progress = StudyFluencyProgress(stage = 4, phase = StudyFluencyPhase.COUNTDOWN)
        progress = finishStudyFluencyCountdown(progress)
        assertEquals(StudyFluencyPhase.LISTENING, progress.phase)
        progress = finishStudyFluencyListen(progress)
        assertEquals(StudyFluencyProgress(stage = 5, phase = StudyFluencyPhase.COUNTDOWN), progress)

        progress = StudyFluencyProgress(stage = 7, phase = StudyFluencyPhase.COUNTDOWN)
        progress = finishStudyFluencyCountdown(progress)
        assertEquals(StudyFluencyPhase.LISTENING, progress.phase)
        progress = finishStudyFluencyListen(progress)
        assertEquals(StudyFluencyProgress(stage = 8, phase = StudyFluencyPhase.COUNTDOWN), progress)
        progress = finishStudyFluencyCountdown(progress)
        assertEquals(StudyFluencyPhase.RUNNING, progress.phase)
        assertEquals(StudyFluencyPhase.COMPLETE, finishStudyFluencyTimer(progress).phase)
    }

    @Test
    fun `word timings select the current word and manual navigation wraps only when requested`() {
        val timings = listOf(
            SpeechWordTiming("one", beginMs = 100, endMs = 350),
            SpeechWordTiming("two", beginMs = 400, endMs = 650),
            SpeechWordTiming("three", beginMs = 700, endMs = 950),
        )
        assertEquals(0, studyFluencyWordIndexAt(timings, 0))
        assertEquals(1, studyFluencyWordIndexAt(timings, 500))
        assertEquals(1, studyFluencyWordIndexAt(timings, 675))
        assertEquals(2, studyFluencyWordIndexAt(timings, 1_200))
        assertEquals(2, studyFluencyMoveWord(1, 1, 3))
        assertEquals(2, studyFluencyMoveWord(2, 1, 3))
        assertEquals(0, studyFluencyMoveWord(0, -1, 3))
        assertEquals(0, studyFluencyMoveWord(2, 1, 3, wrap = true))
        assertEquals(2, studyFluencyMoveWord(0, -1, 3, wrap = true))
        assertEquals(-1, studyFluencyMoveWord(0, 1, 0))
        assertEquals(-1, studyFluencyWordIndexAt(emptyList(), 500))
    }
}