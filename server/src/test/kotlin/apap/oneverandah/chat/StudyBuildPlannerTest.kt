package apap.oneverandah.chat

import apap.oneverandah.api.StudyBuildElement
import apap.oneverandah.api.StudyBuildElementKind
import apap.oneverandah.api.StudyBuildMode
import apap.oneverandah.api.StudyBuildRequest
import apap.oneverandah.api.StudyBuildState
import apap.oneverandah.api.StudyBuildStatus
import apap.oneverandah.api.StudyExamBeat
import apap.oneverandah.api.StudyExamBeatKind
import apap.oneverandah.api.StudyExamScene
import apap.oneverandah.api.StudyExampleSentence
import apap.oneverandah.api.StudyChunk
import apap.oneverandah.api.StudyGarden
import apap.oneverandah.api.StudyGardenTholos
import apap.oneverandah.api.StudyGardenWorld
import apap.oneverandah.api.StudyScene
import apap.oneverandah.api.StudySceneBubble
import apap.oneverandah.api.StudyScenesWorld
import apap.oneverandah.api.StudyInspection
import apap.oneverandah.api.StudySentence
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyStoryCharacter
import apap.oneverandah.api.StudyTalkExpression
import apap.oneverandah.api.StudyTalkScene
import apap.oneverandah.api.StudyTalkTurn
import apap.oneverandah.api.StudyTalkWorld
import apap.oneverandah.api.StudyToken
import apap.oneverandah.api.StudyTokenStatus
import apap.oneverandah.api.isStudyScenesKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StudyBuildPlannerTest {
    private val planner = StudyBuildPlanner(maxAttempts = 3)

    @Test
    fun `preparation and skeleton are strictly ordered`() {
        val preparing = record(
            state = StudyBuildState(status = StudyBuildStatus.PREPARING),
            request = StudyBuildRequest("Prompt", "en", mode = StudyBuildMode.INTENT),
        )
        assertEquals(listOf(StudyBuildElementKind.PREPARE), planner.plan(preparing).map { it.element.kind })

        val prepared = preparing.copy(
            text = "Prepared text.",
            textLanguageTag = "vi",
            session = session(text = "Prepared text.", sentences = emptyList()),
            build = StudyBuildState(status = StudyBuildStatus.BUILDING),
            buildRequest = null,
        )
        assertEquals(listOf(StudyBuildElementKind.SKELETON), planner.plan(prepared).map { it.element.kind })
    }

    @Test
    fun `sentence dissection and cast precede dependent images and exam`() {
        val skeleton = record(
            state = StudyBuildState(status = StudyBuildStatus.BUILDING),
            currentSession = session(
                sentences = listOf(
                    StudySentence("Xin.", listOf(StudyToken("Xin", StudyTokenStatus.PENDING))),
                ),
            ),
        )
        assertEquals(
            setOf(
                StudyBuildElementKind.NAME,
                StudyBuildElementKind.DISSECT,
                StudyBuildElementKind.CHARACTERS,
                StudyBuildElementKind.CHUNKS,
                StudyBuildElementKind.SCENES_PLAN,
            ),
            planner.plan(skeleton).map { it.element.kind }.toSet(),
        )

        val dissected = skeleton.copy(
            name = "Greeting",
            session = skeleton.session.copy(
                sentences = listOf(
                    StudySentence(
                        "Xin.",
                        listOf(StudyToken("Xin", StudyTokenStatus.READY, literalMeaning = "hello")),
                    ),
                ),
                characters = listOf(StudyStoryCharacter("main", "Lan", "main", "Young neighbor")),
            ),
        )
        assertEquals(
            setOf(
                StudyBuildElementKind.PORTRAIT,
                StudyBuildElementKind.WORD_IMAGE,
                StudyBuildElementKind.CHUNKS,
                StudyBuildElementKind.WORD_RECALL_SCENARIOS,
                StudyBuildElementKind.TALK_WORLD,
                StudyBuildElementKind.SCENES_PLAN,
            ),
            planner.plan(dissected).map { it.element.kind }.toSet(),
        )

        val portraitReady = dissected.copy(
            session = dissected.session.copy(
                sentences = listOf(
                    StudySentence(
                        "Xin.",
                        listOf(StudyToken("Xin", StudyTokenStatus.READY, literalMeaning = "hello")),
                    ),
                ),
                characters = listOf(
                    StudyStoryCharacter("main", "Lan", "main", "Young neighbor", imageUrl = "https://img/portrait"),
                ),
            ),
        )
        assertEquals(
            setOf(
                StudyBuildElementKind.WORD_IMAGE,
                StudyBuildElementKind.SENTENCE_IMAGE,
                StudyBuildElementKind.PLAY_SCENARIOS,
                StudyBuildElementKind.EXAM,
                StudyBuildElementKind.CHUNKS,
                StudyBuildElementKind.WORD_RECALL_SCENARIOS,
                StudyBuildElementKind.TALK_WORLD,
                StudyBuildElementKind.SCENES_PLAN,
            ),
            planner.plan(portraitReady).map { it.element.kind }.toSet(),
        )
    }

    @Test
    fun `completed assets are skipped and failed elements are not planned again`() {
        val ready = record(
            state = StudyBuildState(
                status = StudyBuildStatus.BUILDING,
                failed = listOf(StudyBuildElement(StudyBuildElementKind.PLAY_COVER, scenarioId = "play-1")),
            ),
            currentSession = session(
                sentences = listOf(
                    StudySentence(
                        "Xin.",
                        listOf(
                            StudyToken(
                                "Xin",
                                StudyTokenStatus.READY,
                                literalMeaning = "hello",
                                imageUrl = "https://img/word",
                                needConversation = listOf(
                                    apap.oneverandah.api.StudyWordRecallLine("Mina", "___!", "___!"),
                                    apap.oneverandah.api.StudyWordRecallLine("Kai", "___!", "___!"),
                                ),
                            ),
                        ),
                        imageUrl = "https://img/sentence",
                        chunks = listOf(StudyChunk("Xin", "hello", "greeting", listOf(0))),
                        breakdownSuffixes = listOf("Xin."),
                        breakdownAudioReady = true,
                    ),
                ),
                characters = listOf(
                    StudyStoryCharacter("main", "Lan", "main", "Young neighbor", imageUrl = "https://img/portrait"),
                ),
                playScenarios = listOf(
                    apap.oneverandah.api.StudyPlayScenario("play-1", "At a market."),
                ),
                examScene = tenRoundExam(),
                talkWorld = completeTalkWorld(),
                scenesWorld = StudyScenesWorld(
                    listOf(
                        StudyScene(
                            "scene-1",
                            "Neighborhood",
                            "A friendly street.",
                            listOf(0),
                            backgroundImageUrl = "https://img/street",
                            bubbles = listOf(StudySceneBubble("bubble-1", 0, 0.2f, 0.2f, 0.3f, 0.2f)),
                        ),
                    ),
                ),
            ),
            name = "Greeting",
        )

        assertTrue(planner.plan(ready).isEmpty())
    }

    @Test
    fun `missing exams are planned for completed and partial sessions`() {
        listOf(StudyBuildStatus.COMPLETE, StudyBuildStatus.PARTIAL).forEach { status ->
            val saved = record(
                state = StudyBuildState(status = status),
                currentSession = session(),
            )

            assertTrue(planner.plan(saved).any { it.element.kind == StudyBuildElementKind.EXAM })
        }
    }

    @Test
    fun `older Talk world waits for the used character portrait before building its expression`() {
        val source = completeTalkWorld()
        val world = source.copy(
            scenes = source.scenes.map { it.copy(backgroundImageUrl = null) },
            expressions = source.expressions.map { it.copy(imageUrl = null) },
        )
        val saved = record(
            state = StudyBuildState(status = StudyBuildStatus.PARTIAL),
            currentSession = session(
                sentences = listOf(StudySentence("Xin.", emptyList())),
                characters = listOf(
                    StudyStoryCharacter("main", "Lan", "main", "Neighbor"),
                    StudyStoryCharacter("other", "Kim", "friend", "Friend"),
                ),
                talkWorld = world,
            ),
        )
        val tasks = planner.plan(saved).map { it.element }
        assertEquals(6, tasks.count { it.kind == StudyBuildElementKind.TALK_SCENE_IMAGE })
        assertTrue(tasks.none { it.kind == StudyBuildElementKind.TALK_EXPRESSION })

        val portraitFailed = saved.copy(
            build = requireNotNull(saved.build).copy(
                failed = listOf(StudyBuildElement(StudyBuildElementKind.PORTRAIT, characterId = "main")),
            ),
        )
        assertEquals(
            listOf("main-neutral"),
            planner.plan(portraitFailed).filter { it.element.kind == StudyBuildElementKind.TALK_EXPRESSION }
                .map { it.element.expressionId },
        )
    }

    @Test
    fun `word images wait until dissection and character design work settles`() {
        val partiallyDissected = record(
            state = StudyBuildState(status = StudyBuildStatus.BUILDING),
            currentSession = session(
                sentences = listOf(
                    StudySentence("Xin.", listOf(StudyToken("Xin", StudyTokenStatus.READY, literalMeaning = "hello"))),
                    StudySentence("Chào.", listOf(StudyToken("Chào", StudyTokenStatus.PENDING))),
                ),
            ),
            name = "Greeting",
        )

        val pendingKinds = planner.plan(partiallyDissected).map { it.element.kind }.toSet()
        assertTrue(StudyBuildElementKind.DISSECT in pendingKinds)
        assertTrue(StudyBuildElementKind.CHUNKS in pendingKinds)
        assertTrue(StudyBuildElementKind.CHARACTERS in pendingKinds)
        assertTrue(StudyBuildElementKind.WORD_IMAGE !in pendingKinds)

        val textWorkSettled = partiallyDissected.copy(
            session = partiallyDissected.session.copy(
                sentences = partiallyDissected.session.sentences.map { sentence ->
                    sentence.copy(tokens = sentence.tokens.map {
                        it.copy(
                            status = StudyTokenStatus.READY,
                            literalMeaning = "meaning"
                        )
                    })
                },
                characters = listOf(StudyStoryCharacter("main", "Lan", "main", "Young neighbor")),
            ),
        )
        val dependentWork = planner.plan(textWorkSettled).map { it.element.kind }.toSet()
        assertTrue(StudyBuildElementKind.WORD_IMAGE in dependentWork)
        assertTrue(StudyBuildElementKind.CHUNKS in dependentWork)
        assertTrue(StudyBuildElementKind.PORTRAIT in dependentWork)
        assertTrue(StudyBuildElementKind.WORD_RECALL_SCENARIOS in dependentWork)
    }

    @Test
    fun `missing scenarios backfill completed sessions`() {
        val complete = record(
            state = StudyBuildState(status = StudyBuildStatus.COMPLETE),
            currentSession = session(
                sentences = listOf(
                    StudySentence(
                        "Xin.",
                        listOf(StudyToken("Xin", StudyTokenStatus.READY, literalMeaning = "hello")),
                    ),
                ),
            ),
        )

        assertEquals(
            setOf(
                StudyBuildElementKind.CHUNKS,
                StudyBuildElementKind.WORD_RECALL_SCENARIOS,
                StudyBuildElementKind.EXAM,
                StudyBuildElementKind.SCENES_PLAN,
            ),
            planner.plan(complete).map { it.element.kind }.toSet(),
        )
    }

    @Test
    fun `incomplete talk elements include failed and exhausted missing expressions`() {
        val expression = StudyBuildElement(
            kind = StudyBuildElementKind.TALK_EXPRESSION,
            expressionId = "main-neutral",
        )
        val originalWorld = completeTalkWorld()
        val world = originalWorld.copy(
            expressions = originalWorld.expressions.map {
                if (it.id == expression.expressionId) it.copy(imageUrl = null) else it
            },
        )
        val incomplete = record(
            state = StudyBuildState(
                status = StudyBuildStatus.PARTIAL,
                failed = listOf(expression),
                failureReasons = mapOf(expression.key to "provider timed out"),
                attempts = mapOf(expression.key to 3),
            ),
            currentSession = session(
                sentences = listOf(
                    StudySentence("Xin.", listOf(StudyToken("Xin", StudyTokenStatus.READY, literalMeaning = "hello"))),
                ),
                characters = listOf(
                    StudyStoryCharacter(
                        "main",
                        "Lan",
                        "main",
                        "Young neighbor",
                        imageUrl = "https://img/portrait",
                    ),
                ),
                talkWorld = world,
            ),
        )

        assertEquals(listOf(expression), planner.incompleteTalkElements(incomplete))
        assertTrue(planner.plan(incomplete).none { it.element.key == expression.key })
    }

    @Test
    fun `example dissection jobs have stable word keys and backfill completed sessions`() {
        val exampleToken = StudyToken(
            text = "လှ",
            status = StudyTokenStatus.READY,
            contextualMeaning = "very",
            exampleSentences = listOf(
                StudyExampleSentence("သူမက လှတယ်။", "She is very beautiful."),
                StudyExampleSentence("လှလွန်းတယ်။", "It is very beautiful."),
            ),
        )
        val currentSession = session(sentences = listOf(StudySentence("သင့်အပြုံးက လှတယ်။", listOf(exampleToken))))

        val building = record(
            state = StudyBuildState(status = StudyBuildStatus.BUILDING),
            currentSession = currentSession,
            name = "A smile",
        )
        assertEquals(
            listOf("EXAMPLE_DISSECT:0:0"),
            planner.plan(building).filter { it.element.kind == StudyBuildElementKind.EXAMPLE_DISSECT }
                .map { it.element.key },
        )

        val completed = building.copy(build = StudyBuildState(status = StudyBuildStatus.COMPLETE))
        assertTrue(planner.plan(completed).any { it.element.kind == StudyBuildElementKind.CHUNKS })
        assertEquals(
            listOf("EXAMPLE_DISSECT:0:0"),
            planner.plan(completed).filter { it.element.kind == StudyBuildElementKind.EXAMPLE_DISSECT }
                .map { it.element.key },
        )
    }

    @Test
    fun `inspection is planned once until attempted or persisted`() {
        val source = session(
            sentences = listOf(StudySentence("Xin.", listOf(StudyToken("Xin", StudyTokenStatus.READY)))),
            inspectionAttempted = false,
        )
        val building = record(
            state = StudyBuildState(status = StudyBuildStatus.BUILDING),
            currentSession = source,
            name = "Greeting",
        )

        assertEquals(1, planner.plan(building).count { it.element.kind == StudyBuildElementKind.INSPECTION })
        assertEquals(
            1,
            planner.plan(building.copy(build = StudyBuildState(status = StudyBuildStatus.COMPLETE)))
                .count { it.element.kind == StudyBuildElementKind.INSPECTION },
        )
        assertTrue(
            planner.plan(building.copy(session = source.copy(inspectionAttempted = true)))
                .none { it.element.kind == StudyBuildElementKind.INSPECTION },
        )
        assertTrue(
            planner.plan(
                building.copy(session = source.copy(inspection = StudyInspection(translation = "Xin."))),
            ).none { it.element.kind == StudyBuildElementKind.INSPECTION },
        )
    }

    @Test
    fun `describe is planned only after it is requested and sentence dissections settle`() {
        val source = session(
            sentences = listOf(StudySentence("Xin.", listOf(StudyToken("Xin", StudyTokenStatus.PENDING)))),
            describeAttempted = true,
        )
        val building = record(
            state = StudyBuildState(status = StudyBuildStatus.BUILDING),
            currentSession = source,
            name = "Greeting",
        )

        assertTrue(planner.plan(building).none { it.element.kind == StudyBuildElementKind.DESCRIBE })
        val describeTask = planner.plan(
            building.copy(
                session = source.copy(
                    sentences = listOf(StudySentence("Xin.", listOf(StudyToken("Xin", StudyTokenStatus.READY)))),
                ),
            ),
        ).single { it.element.kind == StudyBuildElementKind.DESCRIBE }
        assertEquals(StudyBuildTaskPriority.URGENT, describeTask.priority)
        assertTrue(
            planner.plan(building.copy(session = source.copy(
                describe = listOf(
                    apap.oneverandah.api.StudyDescribePassage("A greeting", "Xin.", "Hello."),
                ),
            ))).none { it.element.kind == StudyBuildElementKind.DESCRIBE },
        )
        assertTrue(
            planner.plan(building.copy(session = source.copy(describeAttempted = false)))
                .none { it.element.kind == StudyBuildElementKind.DESCRIBE },
        )
    }

    @Test
    fun `groups is planned only after it is requested and sentence dissections settle`() {
        val source = session(
            sentences = listOf(StudySentence("Xin.", listOf(StudyToken("Xin", StudyTokenStatus.PENDING)))),
            groupsAttempted = true,
        )
        val building = record(
            state = StudyBuildState(status = StudyBuildStatus.BUILDING),
            currentSession = source,
            name = "Greeting",
        )

        assertTrue(planner.plan(building).none { it.element.kind == StudyBuildElementKind.GROUPS })
        val groupsTask = planner.plan(
            building.copy(
                session = source.copy(
                    sentences = listOf(StudySentence("Xin.", listOf(StudyToken("Xin", StudyTokenStatus.READY)))),
                ),
            ),
        ).single { it.element.kind == StudyBuildElementKind.GROUPS }
        assertEquals(StudyBuildTaskPriority.URGENT, groupsTask.priority)
        assertTrue(
            planner.plan(
                building.copy(
                    session = source.copy(
                        groups = listOf(
                            apap.oneverandah.api.StudyWordGroup(
                                name = "Greetings",
                                items = listOf(
                                    apap.oneverandah.api.StudyWordGroupItem("xin chào", "hello", "👋", true),
                                    apap.oneverandah.api.StudyWordGroupItem("tạm biệt", "goodbye", "🙋", false),
                                ),
                            ),
                        ),
                    ),
                ),
            ).none { it.element.kind == StudyBuildElementKind.GROUPS },
        )
        assertTrue(
            planner.plan(building.copy(session = source.copy(groupsAttempted = false)))
                .none { it.element.kind == StudyBuildElementKind.GROUPS },
        )
    }

    @Test
    fun `structures are planned only after request and settled sentence dissections`() {
        val source = session(
            sentences = listOf(StudySentence("Xin.", listOf(StudyToken("Xin", StudyTokenStatus.PENDING)))),
            structuresAttempted = true,
        )
        val building = record(
            state = StudyBuildState(status = StudyBuildStatus.BUILDING),
            currentSession = source,
            name = "Greeting",
        )

        assertTrue(planner.plan(building).none { it.element.kind == StudyBuildElementKind.STRUCTURES })
        val structuresTask = planner.plan(
            building.copy(
                session = source.copy(
                    sentences = listOf(StudySentence("Xin.", listOf(StudyToken("Xin", StudyTokenStatus.READY)))),
                ),
            ),
        ).single { it.element.kind == StudyBuildElementKind.STRUCTURES }
        assertEquals(StudyBuildTaskPriority.URGENT, structuresTask.priority)
        assertTrue(
            planner.plan(building.copy(session = source.copy(structures = emptyList())))
                .none { it.element.kind == StudyBuildElementKind.STRUCTURES },
        )
        assertTrue(
            planner.plan(building.copy(session = source.copy(structuresAttempted = false)))
                .none { it.element.kind == StudyBuildElementKind.STRUCTURES },
        )
    }

    @Test
    fun `word emojis are planned only after request and settled dissection`() {
        val source = session(
            sentences = listOf(StudySentence("Xin.", listOf(StudyToken("Xin", StudyTokenStatus.PENDING)))),
        ).copy(wordEmojisAttempted = true)
        val building = record(
            state = StudyBuildState(status = StudyBuildStatus.BUILDING),
            currentSession = source,
            name = "Greeting",
        )

        assertTrue(planner.plan(building).none { it.element.kind == StudyBuildElementKind.WORD_EMOJIS })
        val emojiTask = planner.plan(
            building.copy(
                session = source.copy(
                    sentences = listOf(
                        StudySentence("Xin.", listOf(StudyToken("Xin", StudyTokenStatus.READY, literalMeaning = "hello"))),
                    ),
                ),
            ),
        ).single { it.element.kind == StudyBuildElementKind.WORD_EMOJIS }
        assertEquals(StudyBuildTaskPriority.URGENT, emojiTask.priority)
        assertTrue(
            planner.plan(building.copy(session = source.copy(wordEmojisAttempted = false)))
                .none { it.element.kind == StudyBuildElementKind.WORD_EMOJIS },
        )
        assertTrue(
            planner.plan(
                building.copy(
                    session = source.copy(wordEmojis = listOf(apap.oneverandah.api.StudyWordEmojis("Xin", listOf("👋", "💬")))),
                ),
            ).none { it.element.kind == StudyBuildElementKind.WORD_EMOJIS },
        )
    }

    @Test
    fun `garden planning waits for lazy request and dissection then plans each garden step once`() {
        val gardenPlanner = StudyBuildPlanner(maxAttempts = 3, supportsGardenMusic = true)
        val examples = (1..7).map { StudyExampleSentence("Phrase $it", "Meaning $it") }
        val settledSession = session(
            sentences = listOf(
                StudySentence("Xin.", listOf(StudyToken("Xin", StudyTokenStatus.READY, exampleSentences = examples))),
            ),
        )
        val unrequested = record(
            state = StudyBuildState(status = StudyBuildStatus.BUILDING),
            currentSession = settledSession,
            name = "Greeting",
        )
        assertTrue(gardenPlanner.plan(unrequested).none { it.element.kind.name.startsWith("GARDEN_") })

        val opened = unrequested.copy(session = settledSession.copy(gardenAttempted = true))
        assertEquals(
            setOf(StudyBuildElementKind.GARDEN_PLAN, StudyBuildElementKind.GARDEN_MUSIC),
            gardenPlanner.plan(opened).map { it.element.kind }.filter { it.name.startsWith("GARDEN_") }.toSet(),
        )
        assertEquals(
            setOf(StudyBuildElementKind.GARDEN_PLAN),
            StudyBuildPlanner().plan(opened).map { it.element.kind }.filter { it.name.startsWith("GARDEN_") }.toSet(),
        )
        val unsettled = opened.copy(
            session = settledSession.copy(
                gardenAttempted = true,
                sentences = listOf(
                    StudySentence("Xin.", listOf(StudyToken("Xin", StudyTokenStatus.PENDING, exampleSentences = examples))),
                ),
            ),
        )
        assertTrue(gardenPlanner.plan(unsettled).none { it.element.kind.name.startsWith("GARDEN_") })

        val world = StudyGardenWorld(
            gardens = (0..1).map { index ->
                StudyGarden(
                    index = index,
                    theme = "Garden $index",
                    tholoi = listOf(StudyGardenTholos("tholos-$index", "Phrase", 0.3f, 0.4f)),
                )
            },
            musicUrl = "https://audio/garden.mp3",
        )
        val planned = opened.copy(session = opened.session.copy(gardenWorld = world))
        val gardenTasks = gardenPlanner.plan(planned).map { it.element }
            .filter { it.kind.name.startsWith("GARDEN_") }
        assertEquals(4, gardenTasks.size)
        assertEquals(setOf(0, 1), gardenTasks.mapNotNull { it.gardenIndex }.toSet())
        assertTrue(gardenTasks.none {
            it.kind == StudyBuildElementKind.GARDEN_PLAN || it.kind == StudyBuildElementKind.GARDEN_MUSIC
        })

        val attemptedOnce = planned.copy(
            build = planned.build?.copy(attempts = mapOf("GARDEN_LAYOUT:0" to 1)),
        )
        assertTrue(gardenPlanner.plan(attemptedOnce).none {
            it.element.kind == StudyBuildElementKind.GARDEN_LAYOUT && it.element.gardenIndex == 0
        })
    }

    @Test
    fun `scene planner skips completed assets and exposes missing image and layout steps`() {
        val source = record(
            state = StudyBuildState(status = StudyBuildStatus.BUILDING),
            currentSession = session(sentences = listOf(StudySentence("Xin.", listOf(StudyToken("Xin", StudyTokenStatus.READY))))),
            name = "Greeting",
        )
        val plan = planner.plan(source).filter { it.element.kind.isStudyScenesKind() }
        assertEquals(listOf(StudyBuildElementKind.SCENES_PLAN), plan.map { it.element.kind })

        val world = StudyScenesWorld(
            listOf(
                StudyScene(
                    id = "scene-1",
                    title = "Cafe",
                    description = "A cafe.",
                    sentenceIndexes = listOf(0),
                    backgroundImageUrl = "https://img/cafe",
                    bubbles = listOf(StudySceneBubble("bubble-1", 0, 0.2f, 0.2f, 0.3f, 0.2f)),
                ),
                StudyScene("scene-2", "Park", "A park.", listOf(0)),
            ),
        )
        val planned = source.copy(session = source.session.copy(scenesWorld = world))
        val assets = planner.plan(planned).filter { it.element.kind.isStudyScenesKind() }.map { it.element }
        assertEquals(listOf("SCENE_IMAGE:1"), assets.filter { it.kind == StudyBuildElementKind.SCENE_IMAGE }.map { it.key })
        assertTrue(assets.none { it.kind == StudyBuildElementKind.SCENE_LAYOUT })

        val layoutPending = planned.copy(
            session = planned.session.copy(
                scenesWorld = world.copy(
                    scenes = world.scenes.mapIndexed { index, scene ->
                        if (index == 0) scene.copy(bubbles = emptyList()) else scene.copy(backgroundImageUrl = "https://img/park")
                    },
                ),
            ),
        )
        val layout = planner.plan(layoutPending).filter { it.element.kind == StudyBuildElementKind.SCENE_LAYOUT }
        assertEquals(listOf("SCENE_LAYOUT:0", "SCENE_LAYOUT:1"), layout.map { it.element.key })
        assertTrue(
            planner.plan(
                layoutPending.copy(
                    build = layoutPending.build!!.copy(
                        failed = listOf(StudyBuildElement(StudyBuildElementKind.SCENE_LAYOUT, sceneIndex = 0)),
                    ),
                ),
            ).none { it.element == StudyBuildElement(StudyBuildElementKind.SCENE_LAYOUT, sceneIndex = 0) },
        )
    }

    private fun record(
        state: StudyBuildState,
        request: StudyBuildRequest? = null,
        currentSession: StudySessionResponse = session(),
        name: String = "",
    ) = SavedStudySessionRecord(
        id = "study-1",
        deviceTokenHash = "device-hash",
        languageTag = "en",
        text = currentSession.text,
        textLanguageTag = currentSession.textLanguageTag,
        session = currentSession,
        createdAt = 1L,
        updatedAt = 1L,
        name = name,
        build = state,
        buildRequest = request,
    )

    private fun session(
        text: String = "Xin.",
        sentences: List<StudySentence> = emptyList(),
        inspectionAttempted: Boolean = true,
        describeAttempted: Boolean = false,
        groupsAttempted: Boolean = false,
        structuresAttempted: Boolean = false,
        characters: List<StudyStoryCharacter> = emptyList(),
        playScenarios: List<apap.oneverandah.api.StudyPlayScenario> = emptyList(),
        examScene: StudyExamScene? = null,
        talkWorld: StudyTalkWorld? = null,
        scenesWorld: StudyScenesWorld? = null,
    ) = StudySessionResponse(
        text = text,
        textLanguageTag = "vi",
        sentences = sentences,
        inspectionAttempted = inspectionAttempted,
        describeAttempted = describeAttempted,
        groupsAttempted = groupsAttempted,
        structuresAttempted = structuresAttempted,
        characters = characters,
        playScenarios = playScenarios,
        examScene = examScene,
        talkWorld = talkWorld,
        scenesWorld = scenesWorld,
    )

    private fun tenRoundExam() = StudyExamScene(
        id = "exam-1",
        setting = "At a market.",
        outline = (1..10).map { "Round $it" },
        beats = (1..10).flatMap { round ->
            listOf(
                StudyExamBeat(
                    id = "listen-$round",
                    kind = StudyExamBeatKind.LISTEN,
                    speakerId = "main",
                    speakerName = "Lan",
                    line = "Xin.",
                    prompt = "What did Lan say?",
                    expectedMeaning = "A greeting.",
                    sourceSentence = "Xin.",
                ),
                StudyExamBeat(
                    id = "speak-$round",
                    kind = StudyExamBeatKind.SPEAK,
                    speakerId = "main",
                    speakerName = "Lan",
                    prompt = "Respond to Lan.",
                    expectedMeaning = "A suitable greeting.",
                    sourceSentence = "Xin.",
                ),
            )
        },
    )

    private fun completeTalkWorld() = StudyTalkWorld(
        setting = "A friendly neighborhood",
        scenes = List(6) { sceneIndex ->
            StudyTalkScene(
                id = "scene-${sceneIndex + 1}",
                title = "Scene ${sceneIndex + 1}",
                description = "A connected moment",
                backgroundImageUrl = "https://img/scene-${sceneIndex + 1}",
                turns = List(3) { turnIndex ->
                    StudyTalkTurn(
                        id = "turn-${turnIndex + 1}",
                        speakerCharacterId = "main",
                        expressionId = "main-neutral",
                        characterLine = "Xin.",
                        intention = "I want to say hello.",
                        reply = "Xin.",
                        characterAudioUrl = "https://audio/character",
                        replyAudioUrl = "https://audio/reply",
                    )
                },
            )
        },
        expressions = listOf("neutral", "happy", "curious", "concerned").map { emotion ->
            StudyTalkExpression("main-$emotion", "main", emotion, "https://img/$emotion")
        },
    )
}
