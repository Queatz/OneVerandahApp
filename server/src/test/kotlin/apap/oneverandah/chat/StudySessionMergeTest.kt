package apap.oneverandah.chat

import apap.oneverandah.api.StudyBuildState
import apap.oneverandah.api.StudyBuildStatus
import apap.oneverandah.api.StudyDescribePassage
import apap.oneverandah.api.StudyExamScene
import apap.oneverandah.api.StudyExampleSentence
import apap.oneverandah.api.StudyGarden
import apap.oneverandah.api.StudyGardenLayout
import apap.oneverandah.api.StudyGardenTholos
import apap.oneverandah.api.StudyGardenWorld
import apap.oneverandah.api.StudyScene
import apap.oneverandah.api.StudySceneBubble
import apap.oneverandah.api.StudyScenesWorld
import apap.oneverandah.api.StudyInspection
import apap.oneverandah.api.StudyInspectionSentence
import apap.oneverandah.api.StudyPlayChatMessage
import apap.oneverandah.api.StudyPlayScenario
import apap.oneverandah.api.StudyPlaySpeaker
import apap.oneverandah.api.StudySentence
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyQaTurn
import apap.oneverandah.api.StudyStoryCharacter
import apap.oneverandah.api.StudyTalkExpression
import apap.oneverandah.api.StudyTalkScene
import apap.oneverandah.api.StudyTalkTurn
import apap.oneverandah.api.StudyTalkWorld
import apap.oneverandah.api.StudyToken
import apap.oneverandah.api.StudyTokenStatus
import apap.oneverandah.api.StudyWordRecallLine
import apap.oneverandah.api.StudyWordEmojis
import kotlin.test.Test
import kotlin.test.assertEquals

class StudySessionMergeTest {
    @Test
    fun `stale client save cannot downgrade server fields and keeps longer play history`() {
        val exam = StudyExamScene(id = "server-exam", setting = "At the market.")
        val talkWorld = StudyTalkWorld(
            setting = "Server setting",
            scenes = listOf(
                StudyTalkScene(
                    id = "scene-1",
                    title = "Server scene",
                    description = "Server story",
                    backgroundImageUrl = "https://img/background",
                    turns = listOf(
                        StudyTalkTurn(
                            id = "turn-1",
                            speakerCharacterId = "main",
                            expressionId = "main-happy",
                            characterLine = "Xin chào.",
                            intention = "I want to say hello.",
                            reply = "Xin chào.",
                            characterAudioUrl = "https://audio/character",
                            replyAudioUrl = "https://audio/reply",
                        ),
                    ),
                ),
            ),
            expressions = listOf(StudyTalkExpression("main-happy", "main", "happy", "https://img/expression")),
        )
        val build = StudyBuildState(status = StudyBuildStatus.BUILDING, attempts = mapOf("DISSECT:0" to 1))
        val serverMessage = StudyPlayChatMessage(
            speaker = StudyPlaySpeaker.OTHER,
            text = "Xin chào.",
            description = "Server opening.",
            imageId = "message-image",
            imageUrl = "https://img/message",
        )
        val stored = record(
            StudySessionResponse(
                text = "Xin chào.",
                textLanguageTag = "vi",
                sentences = listOf(
                    StudySentence(
                        text = "Xin chào.",
                        tokens = listOf(
                            StudyToken(
                                text = "Xin",
                                status = StudyTokenStatus.READY,
                                literalMeaning = "hello",
                                contextualMeaning = "A greeting.",
                                situations = listOf("Meeting a neighbor", "Answering a phone", "Starting a conversation"),
                                needConversation = listOf(
                                    StudyWordRecallLine("Mina", "___!", "___!"),
                                    StudyWordRecallLine("Kai", "___!", "___!"),
                                ),
                                imageId = "word-image",
                                imageUrl = "https://img/word",
                            ),
                        ),
                        imageId = "sentence-image",
                        imageUrl = "https://img/sentence",
                    ),
                ),
                characters = listOf(
                    StudyStoryCharacter(
                        "main",
                        "Lan",
                        "main",
                        "Portrait",
                        "portrait",
                        "https://img/portrait"
                    )
                ),
                playScenarios = listOf(
                    StudyPlayScenario(
                        id = "play-1",
                        description = "Server scenario.",
                        openingLine = "Server opening.",
                        imageId = "cover-image",
                        imageUrl = "https://img/cover",
                        messages = listOf(serverMessage),
                    ),
                ),
                practiceSentences = listOf(StudyExampleSentence("Server practice.", "Old practice.")),
                examScene = exam,
                talkWorld = talkWorld,
                qa = listOf(StudyQaTurn("What does it mean?", "A greeting.")),
                inspection = StudyInspection(
                    translation = "Hello.",
                    sentences = listOf(StudyInspectionSentence("Xin chào.", "Hello.")),
                ),
                describe = listOf(
                    StudyDescribePassage(
                        title = "A greeting",
                        text = "I say xin chào.",
                        translation = "Je dis xin chào.",
                        sentences = listOf(StudyInspectionSentence("I say xin chào.", "Je dis xin chào.")),
                    ),
                ),
                describeAttempted = true,
                groups = listOf(
                    apap.oneverandah.api.StudyWordGroup(
                        name = "Greetings",
                        items = listOf(
                            apap.oneverandah.api.StudyWordGroupItem("xin chào", "hello", "👋", inSession = true),
                            apap.oneverandah.api.StudyWordGroupItem("tạm biệt", "goodbye", "🙋", inSession = false),
                        ),
                    ),
                ),
                groupsAttempted = true,
                wordEmojis = listOf(StudyWordEmojis("Xin", listOf("👋", "💬"))),
                wordEmojisAttempted = true,
            ),
            build = build,
        )
        val incoming = record(
            StudySessionResponse(
                text = "Xin chào.",
                textLanguageTag = "vi",
                sentences = listOf(
                    StudySentence(
                        text = "Xin chào.",
                        tokens = listOf(
                            StudyToken(
                                text = "Xin",
                                status = StudyTokenStatus.PENDING,
                                imageId = "stale-word-image",
                                imageUrl = "https://img/stale-word",
                            ),
                        ),
                        imageId = "stale-sentence-image",
                        imageUrl = "https://img/stale-sentence",
                    ),
                ),
                playScenarios = listOf(
                    StudyPlayScenario(
                        id = "play-1",
                        description = "Stale scenario.",
                        openingLine = "Stale opening.",
                        imageId = "stale-cover-image",
                        imageUrl = "https://img/stale-cover",
                        messages = listOf(
                            serverMessage.copy(imageId = "stale-message-image", imageUrl = "https://img/stale-message"),
                            StudyPlayChatMessage(speaker = StudyPlaySpeaker.USER, text = "How are you?"),
                        ),
                    ),
                ),
                practiceSentences = listOf(StudyExampleSentence("Client practice.", "New practice.")),
                talkWorld = talkWorld.copy(
                    setting = "Stale client setting",
                    scenes = talkWorld.scenes.map { it.copy(backgroundImageUrl = "https://img/stale-background") },
                ),
            ),
        )

        val merged = StudySessionMerge.mergeClientSave(stored, incoming)
        val sentence = merged.session.sentences.single()
        val scenario = merged.session.playScenarios.single()

        assertEquals(StudyTokenStatus.READY, sentence.tokens.single().status)
        assertEquals("hello", sentence.tokens.single().literalMeaning)
        assertEquals("A greeting.", sentence.tokens.single().contextualMeaning)
        assertEquals(3, sentence.tokens.single().situations.size)
        assertEquals(
            listOf(
                StudyWordRecallLine("Mina", "___!", "___!"),
                StudyWordRecallLine("Kai", "___!", "___!"),
            ),
            sentence.tokens.single().needConversation,
        )
        assertEquals("word-image", sentence.tokens.single().imageId)
        assertEquals("https://img/word", sentence.tokens.single().imageUrl)
        assertEquals("sentence-image", sentence.imageId)
        assertEquals("https://img/sentence", sentence.imageUrl)
        assertEquals(stored.session.characters, merged.session.characters)
        assertEquals("Server scenario.", scenario.description)
        assertEquals("Server opening.", scenario.openingLine)
        assertEquals("cover-image", scenario.imageId)
        assertEquals("https://img/cover", scenario.imageUrl)
        assertEquals(2, scenario.messages.size)
        assertEquals("message-image", scenario.messages.first().imageId)
        assertEquals("https://img/message", scenario.messages.first().imageUrl)
        assertEquals(incoming.session.practiceSentences, merged.session.practiceSentences)
        assertEquals(exam, merged.session.examScene)
        assertEquals(talkWorld, merged.session.talkWorld)
        assertEquals(stored.session.qa, merged.session.qa)
        assertEquals(stored.session.inspection, merged.session.inspection)
        assertEquals(stored.session.describe, merged.session.describe)
        assertEquals(true, merged.session.describeAttempted)
        assertEquals(false, merged.session.describeFailed)
        assertEquals(stored.session.groups, merged.session.groups)
        assertEquals(true, merged.session.groupsAttempted)
        assertEquals(false, merged.session.groupsFailed)
        assertEquals(stored.session.wordEmojis, merged.session.wordEmojis)
        assertEquals(true, merged.session.wordEmojisAttempted)
        assertEquals(false, merged.session.wordEmojisFailed)
        assertEquals(build, merged.build)
        assertEquals(stored.createdAt, merged.createdAt)
    }

    @Test
    fun `save in a different language does not carry server build content forward`() {
        val stored = record(
            StudySessionResponse(
                text = "Hello.",
                textLanguageTag = "en",
                sentences = listOf(
                    StudySentence(
                        text = "Hello.",
                        tokens = listOf(
                            StudyToken(
                                text = "Hello",
                                status = StudyTokenStatus.READY,
                                literalMeaning = "greeting"
                            )
                        ),
                    ),
                ),
                talkWorld = StudyTalkWorld("Old world", emptyList()),
            ),
            build = StudyBuildState(status = StudyBuildStatus.COMPLETE),
        )
        val incoming = record(
            StudySessionResponse(
                text = "Hello.",
                textLanguageTag = "en",
                sentences = listOf(
                    StudySentence(
                        text = "Hello.",
                        tokens = listOf(StudyToken(text = "Hello", status = StudyTokenStatus.PENDING)),
                    ),
                ),
                talkWorld = StudyTalkWorld("Stale client world", emptyList()),
            ),
            languageTag = "fr",
        )

        val merged = StudySessionMerge.mergeClientSave(stored, incoming)

        assertEquals(StudyTokenStatus.PENDING, merged.session.sentences.single().tokens.single().status)
        assertEquals(null, merged.build)
        assertEquals(null, merged.session.talkWorld)
        assertEquals(null, merged.session.wordEmojis)
        assertEquals(false, merged.session.wordEmojisAttempted)
    }

    @Test
    fun `same language save with changed text clears stale Talk world`() {
        val oldWorld = StudyTalkWorld("Old lesson", emptyList())
        val stored = record(
            StudySessionResponse("Old text", "vi", emptyList(), talkWorld = oldWorld),
            build = StudyBuildState(status = StudyBuildStatus.COMPLETE),
        )
        val incoming = record(
            StudySessionResponse("New text", "vi", emptyList(), talkWorld = oldWorld),
        )

        val merged = StudySessionMerge.mergeClientSave(stored, incoming)

        assertEquals("New text", merged.text)
        assertEquals(null, merged.session.talkWorld)
        assertEquals(null, merged.build)
    }

    @Test
    fun `client saves cannot clear completed Garden data and changed context resets it`() {
        val gardenWorld = StudyGardenWorld(
            gardens = listOf(
                StudyGarden(
                    index = 0,
                    theme = "Quiet lotus pond",
                    tholoi = listOf(StudyGardenTholos("tholos", "Xin chào.", 0.3f, 0.4f, listOf("🌿", "🌸", "🦋"))),
                    layout = StudyGardenLayout(),
                ),
            ),
            musicUrl = "https://audio/garden.mp3",
        )
        val stored = record(
            StudySessionResponse("Xin chào.", "vi", emptyList(), gardenWorld = gardenWorld, gardenAttempted = true),
            build = StudyBuildState(status = StudyBuildStatus.COMPLETE),
        )
        val staleSave = record(StudySessionResponse("Xin chào.", "vi", emptyList()))

        val merged = StudySessionMerge.mergeClientSave(stored, staleSave)
        val changedContext = StudySessionMerge.mergeClientSave(
            stored,
            record(StudySessionResponse("Xin tạm biệt.", "vi", emptyList())),
        )

        assertEquals(gardenWorld, merged.session.gardenWorld)
        assertEquals(true, merged.session.gardenAttempted)
        assertEquals(null, changedContext.session.gardenWorld)
        assertEquals(false, changedContext.session.gardenAttempted)
    }

    @Test
    fun `client saves cannot clear completed Scenes assets and changed context resets them`() {
        val scenesWorld = StudyScenesWorld(
            listOf(
                StudyScene(
                    id = "scene-1",
                    title = "Cafe",
                    description = "A quiet cafe.",
                    sentenceIndexes = listOf(0),
                    backgroundImageUrl = "https://img/cafe",
                    bubbles = listOf(StudySceneBubble("bubble-1", 0, 0.2f, 0.3f, 0.25f, 0.15f)),
                ),
            ),
        )
        val stored = record(
            StudySessionResponse("Xin chào.", "vi", emptyList(), scenesWorld = scenesWorld),
            build = StudyBuildState(status = StudyBuildStatus.COMPLETE),
        )
        val staleSave = record(StudySessionResponse("Xin chào.", "vi", emptyList()))

        val merged = StudySessionMerge.mergeClientSave(stored, staleSave)
        val changedContext = StudySessionMerge.mergeClientSave(
            stored,
            record(StudySessionResponse("Xin tạm biệt.", "vi", emptyList())),
        )

        assertEquals(scenesWorld, merged.session.scenesWorld)
        assertEquals(null, changedContext.session.scenesWorld)
    }

    private fun record(
        session: StudySessionResponse,
        languageTag: String = "en",
        build: StudyBuildState? = null,
    ) = SavedStudySessionRecord(
        id = "study-1",
        deviceTokenHash = "device-hash",
        sourceMessageId = "source-1",
        languageTag = languageTag,
        text = session.text,
        textLanguageTag = session.textLanguageTag,
        session = session,
        createdAt = 10L,
        updatedAt = 20L,
        name = "Session",
        build = build,
    )
}
