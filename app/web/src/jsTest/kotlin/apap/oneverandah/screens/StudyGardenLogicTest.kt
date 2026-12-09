package apap.oneverandah.screens

import apap.oneverandah.api.StudyGarden
import apap.oneverandah.api.StudyGardenBridge
import apap.oneverandah.api.StudyGardenFeature
import apap.oneverandah.api.StudyGardenFeatureKind
import apap.oneverandah.api.STUDY_GARDEN_EMOJI_COUNT
import apap.oneverandah.api.STUDY_GARDEN_GRID_SIZE
import apap.oneverandah.api.StudyGardenLayout
import apap.oneverandah.api.StudyGardenPoint
import apap.oneverandah.api.StudyGardenPond
import apap.oneverandah.api.StudyGardenTholos
import apap.oneverandah.api.studyGardenIsWalkable
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class StudyGardenLogicTest {
    @Test
    fun `discovery phrases remain visible until leaving and visited tholoi can be revisited`() {
        val garden = garden()
        var state = StudyGardenGameState()

        state = beginStudyGardenVisit(state, garden.tholoi[0])
        repeat(3) { state = advanceStudyGardenSequence(state) }
        assertEquals(3, state.visibleEmojiCount)
        assertFalse(state.phraseRevealed)
        state = advanceStudyGardenSequence(state)
        assertTrue(state.phraseRevealed)
        assertEquals(setOf("first"), state.discoveredTholosIds)
        assertEquals("first", state.activeTholosId)
        assertTrue(state.phraseRevealed)
        state = finishStudyGardenPhraseReveal(state, garden)
        assertEquals(StudyGardenStage.DISCOVER, state.stage)

        state = beginStudyGardenVisit(state, garden.tholoi[0])
        assertEquals("first", state.activeTholosId)
        repeat(4) { state = advanceStudyGardenSequence(state) }
        assertTrue(state.phraseRevealed)
        state = finishStudyGardenPhraseReveal(state, garden)

        state = beginStudyGardenVisit(state, garden.tholoi[1])
        repeat(4) { state = advanceStudyGardenSequence(state) }
        assertTrue(state.phraseRevealed)
        state = finishStudyGardenPhraseReveal(state, garden)

        assertEquals(StudyGardenStage.RECALL, state.stage)
        assertEquals(setOf("first", "second"), state.discoveredTholosIds)
        assertEquals(null, state.activeTholosId)
    }

    @Test
    fun `text visits reveal every phrase then move through recall confirmation`() {
        val garden = garden()
        var state = StudyGardenGameState()

        garden.tholoi.forEachIndexed { index, tholos ->
            state = beginStudyGardenVisit(state, tholos)
            repeat(4) { state = advanceStudyGardenSequence(state) }
            assertTrue(state.phraseRevealed)
            state = finishStudyGardenTextVisit(state, garden)
            assertTrue(tholos.id in state.discoveredTholosIds)
            if (index == 0) {
                assertEquals(STUDY_GARDEN_EMOJI_COUNT, studyGardenTextEmojiCount(true, tholos.id, state))
                assertEquals(
                    0,
                    studyGardenTextEmojiCount(true, tholos.id, state.copy(stage = StudyGardenStage.RECALL)),
                )
            }
            assertEquals(
                if (index == garden.tholoi.lastIndex) StudyGardenStage.RECALL else StudyGardenStage.DISCOVER,
                state.stage,
            )
        }

        garden.tholoi.forEach { tholos ->
            state = beginStudyGardenVisit(state, tholos)
            repeat(4) { state = advanceStudyGardenSequence(state) }
            assertTrue(state.questionVisible)
            state = confirmStudyGardenRemembered(state, garden)
        }

        assertTrue(state.gardenComplete)
        assertEquals(garden.tholoi.map { it.id }.toSet(), state.rememberedTholosIds)
    }

    @Test
    fun `text completion marks cleared gardens and advances only when next garden is playable`() {
        val completed = StudyGardenGameState(gardenIndex = 0, gardenComplete = true)

        assertTrue(studyGardenTextGardenIsComplete(0, completed))
        assertEquals(completed, advanceStudyGardenTextCompletion(completed, nextGardenPlayable = false))

        val next = advanceStudyGardenTextCompletion(completed, nextGardenPlayable = true)

        assertEquals(1, next.gardenIndex)
        assertFalse(next.gardenComplete)
        assertTrue(studyGardenTextGardenIsComplete(0, next))
        assertFalse(studyGardenTextGardenIsComplete(1, next))
    }

    @Test
    fun `recall requires confirmation and shows a garden completion before advancing`() {
        val garden = garden()
        var state = StudyGardenGameState(stage = StudyGardenStage.RECALL)
        state = beginStudyGardenVisit(state, garden.tholoi[0])
        repeat(4) { state = advanceStudyGardenSequence(state) }
        assertTrue(state.questionVisible)
        val hidden = state.copy(questionVisible = false)
        assertEquals(hidden, confirmStudyGardenRemembered(hidden, garden))

        state = confirmStudyGardenRemembered(state, garden)
        assertEquals(setOf("first"), state.rememberedTholosIds)
        assertEquals(null, state.activeTholosId)

        state = beginStudyGardenVisit(state, garden.tholoi[1])
        repeat(4) { state = advanceStudyGardenSequence(state) }
        state = confirmStudyGardenRemembered(state, garden)

        assertEquals(0, state.gardenIndex)
        assertTrue(state.gardenComplete)
        assertEquals(setOf("first", "second"), state.rememberedTholosIds)
        state = continueStudyGarden(state)
        assertEquals(1, state.gardenIndex)
        assertEquals(StudyGardenStage.DISCOVER, state.stage)
        assertEquals(emptySet(), state.rememberedTholosIds)
    }

    @Test
    fun `walk movement collides with ponds unless the destination is on a bridge`() {
        val blockedLayout = StudyGardenLayout(
            ponds = listOf(StudyGardenPond("pond", 0.5f, 0.5f, 0.15f)),
        )
        val starting = StudyGardenPlayer(0.35f, 0.5f)

        assertEquals(starting, moveStudyGardenPlayer(blockedLayout, starting, 0.1f, 0f))

        val bridgeLayout = blockedLayout.copy(
            bridges = listOf(
                StudyGardenBridge("bridge", StudyGardenPoint(0.3f, 0.5f), StudyGardenPoint(0.7f, 0.5f), 0.08f),
            ),
        )
        val bridged = moveStudyGardenPlayer(bridgeLayout, starting, 0.1f, 0f)
        assertTrue(abs(bridged.x - 0.45f) < 0.0001f)
        assertEquals(0.5f, bridged.y)
        assertFalse(studyGardenIsWalkable(blockedLayout, 0.5f, 0.5f))
        assertTrue(studyGardenIsWalkable(bridgeLayout, 0.5f, 0.5f))
    }

    @Test
    fun `click path routes around ponds and includes walkable endpoints`() {
        val layout = StudyGardenLayout(
            ponds = listOf(StudyGardenPond("pond", 0.5f, 0.5f, 0.17f)),
        )
        val path = findStudyGardenPath(layout, StudyGardenPoint(0.1f, 0.5f), StudyGardenPoint(0.9f, 0.5f))

        assertTrue(path.size > 2)
        assertTrue(kotlin.math.abs(path.first().x - 0.1f) < 1f / STUDY_GARDEN_GRID_SIZE)
        assertTrue(kotlin.math.abs(path.last().x - 0.9f) < 1f / STUDY_GARDEN_GRID_SIZE)
        assertTrue(path.all { studyGardenIsWalkable(layout, it.x, it.y) })
        assertNotEquals(0.5f, path[path.size / 2].x)
    }

    @Test
    fun `screen clicks account for the camera zoom and preserve direction`() {
        val camera = StudyGardenCamera(x = 0.55f, y = 0.42f, zoom = 2.3f)

        val target = studyGardenScreenToWorld(0.72f, 0.61f, camera)
        val rendered = studyGardenWorldToScreen(target, camera)

        assertTrue(target.x > camera.x)
        assertTrue(target.y > camera.y)
        assertTrue(kotlin.math.abs(rendered.x - 0.72f) < 0.0001f)
        assertTrue(kotlin.math.abs(rendered.y - 0.61f) < 0.0001f)
    }

    @Test
    fun `tap coordinates normalize against canvas bounds and reject invalid rectangles`() {
        assertEquals(
            StudyGardenPoint(0.75f, 0.25f),
            studyGardenNormalizePointer(175.0, 75.0, 100.0, 50.0, 100.0, 100.0),
        )
        assertEquals(null, studyGardenNormalizePointer(100.0, 50.0, 100.0, 50.0, 0.0, 100.0))
        assertEquals(null, studyGardenNormalizePointer(201.0, 50.0, 100.0, 50.0, 100.0, 100.0))
    }

    @Test
    fun `remaining tholoi follow the active stage and stage two lights undiscovered memories`() {
        val tholoi = garden().tholoi
        val discovered = StudyGardenGameState(discoveredTholosIds = setOf("first"))

        assertEquals(1, studyGardenRemainingTholosCount(tholoi, discovered))
        assertFalse(studyGardenTholosNeedsGlow(discovered, "first"))
        assertTrue(studyGardenTholosNeedsGlow(discovered, "second"))

        val recall = discovered.copy(stage = StudyGardenStage.RECALL)
        assertEquals(2, studyGardenRemainingTholosCount(tholoi, recall))
        assertTrue(studyGardenTholosNeedsGlow(recall, "first"))
        assertTrue(studyGardenTholosNeedsGlow(recall.copy(rememberedTholosIds = setOf("first")), "second"))
        assertEquals(1, studyGardenRemainingTholosCount(tholoi, recall.copy(rememberedTholosIds = setOf("first"))))
        assertFalse(studyGardenTholosNeedsGlow(recall.copy(gardenComplete = true), "first"))
    }

    @Test
    fun `camera eases from overview and gardens receive distinct weather and animal routes`() {
        val player = StudyGardenPlayer(0.8f, 0.2f)
        val camera = StudyGardenCamera()
        val nextCamera = followStudyGardenCamera(camera, player)
        val animal = StudyGardenFeature("animal-loop", StudyGardenFeatureKind.ANIMAL, "🦌", 0.42f, 0.61f)
        val route = studyGardenAnimalRoute(animal)

        assertEquals(1f, camera.zoom)
        assertTrue(nextCamera.x > camera.x && nextCamera.x < player.x)
        assertTrue(nextCamera.zoom > camera.zoom)
        val zoomedCamera = (0 until 300).fold(camera) { current, _ -> followStudyGardenCamera(current, player) }
        assertTrue(kotlin.math.abs(zoomedCamera.zoom - 2.35f) < 0.0001f)
        assertEquals(7, (0..6).map(::studyGardenWeather).distinct().size)
        assertEquals(4, route.size)
        assertNotEquals(sampleStudyGardenAnimalRoute(route, 0f), sampleStudyGardenAnimalRoute(route, 1.5f))
        assertTrue(route.all { kotlin.math.abs(it.x - animal.x) < 0.1f && kotlin.math.abs(it.y - animal.y) < 0.1f })
    }

    @Test
    fun `first emoji appears immediately and later sequence steps use a two second cadence`() {
        assertEquals(0L, studyGardenSequenceDelayMillis(0))
        assertEquals(2_000L, studyGardenSequenceDelayMillis(1))
        assertEquals(2_000L, studyGardenSequenceDelayMillis(3))
        assertEquals(2_000L, studyGardenSequenceDelayMillis(4))
    }

    @Test
    fun `emoji flight expands into the phrase seeded rotating orbit`() {
        val tholos = garden().tholoi.first().copy(x = 0.5f, y = 0.5f)
        val samePhrase = tholos.copy(id = "revisited-tholos")
        val otherPhrase = garden().tholoi.last().copy(x = 0.5f, y = 0.5f)
        val launch = studyGardenEmojiMotionPosition(tholos, emojiIndex = 0, frame = 0, progress = 0f)
        val halfway = studyGardenEmojiMotionPosition(tholos, emojiIndex = 0, frame = 22, progress = 0.5f)
        val settled = studyGardenEmojiMotionPosition(tholos, emojiIndex = 0, frame = 44, progress = 1f)
        val orbitAtSameFrame = studyGardenOrbitEmojiPosition(tholos, emojiIndex = 0, frame = 44)
        val repeatedLaunch = studyGardenEmojiMotionPosition(samePhrase, emojiIndex = 0, frame = 0, progress = 1f)
        val otherLaunch = studyGardenEmojiMotionPosition(otherPhrase, emojiIndex = 0, frame = 0, progress = 1f)
        val launchRadius = kotlin.math.sqrt(
            (repeatedLaunch.x - samePhrase.x) * (repeatedLaunch.x - samePhrase.x) +
                (repeatedLaunch.y - samePhrase.y) * (repeatedLaunch.y - samePhrase.y),
        )
        val halfwayRadius = kotlin.math.sqrt(
            (halfway.x - tholos.x) * (halfway.x - tholos.x) +
                (halfway.y - tholos.y) * (halfway.y - tholos.y),
        )
        val closeZoomEmojiSize = STUDY_GARDEN_ORBIT_EMOJI_SIZE * 4.7

        assertEquals(StudyGardenPoint(tholos.x, tholos.y), launch)
        assertEquals(orbitAtSameFrame, settled)
        assertTrue(kotlin.math.abs(halfwayRadius - STUDY_GARDEN_EMOJI_ORBIT_RADIUS * 0.5f) < 0.0001f)
        assertTrue(kotlin.math.abs(launchRadius - 0.0375f) < 0.0001f)
        assertNotEquals(repeatedLaunch, otherLaunch)
        assertTrue(closeZoomEmojiSize > 140.0)

        val camera = StudyGardenCamera(x = 0.5f, y = 0.5f, zoom = 4.7f)
        val screenPositions = (0..2).map { index ->
            val position = studyGardenEmojiMotionPosition(tholos, index, frame = 44, progress = 1f)
            studyGardenWorldToScreen(position, camera)
        }
        val halfSize = (closeZoomEmojiSize / 2.0).toFloat()
        assertTrue(screenPositions.all { (it.x * 720f - halfSize) >= 0f && (it.x * 720f + halfSize) <= 720f })
        assertTrue(screenPositions.all { (it.y * 720f - halfSize) >= 0f && (it.y * 720f + halfSize) <= 720f })
    }

    @Test
    fun `weather particles follow camera movement at the same frame and later frames`() {
        val camera = StudyGardenCamera(x = 0.5f, y = 0.5f, zoom = 2f)
        val pannedCamera = camera.copy(x = 0.51f)

        fun points(currentCamera: StudyGardenCamera, frame: Int) = studyGardenWeatherScreenPoints(
            camera = currentCamera,
            width = 720f,
            height = 720f,
            frame = frame,
            particlesPerTile = 2,
            seed = 85,
            driftXPerFrame = 0.00014f,
            swayY = 0.0018f,
            paddingPixels = 400f,
        )

        val initial = points(camera, frame = 0)
        val panned = points(pannedCamera, frame = 0)
        val laterInitial = points(camera, frame = 48)
        val laterPanned = points(pannedCamera, frame = 48)

        assertTrue(initial.isNotEmpty())
        assertEquals(initial.size, panned.size)
        assertEquals(initial.size, laterInitial.size)
        assertEquals(laterInitial.size, laterPanned.size)
        assertEquals(-14.4f, panned.first().x - initial.first().x, 0.02f)
        assertEquals(-14.4f, laterPanned.first().x - laterInitial.first().x, 0.02f)
    }

    @Test
    fun `recall stage starts at the spawn and resets camera position`() {
        val spawn = StudyGardenPoint(0.82f, 0.17f)

        val pose = studyGardenPoseAtSpawn(spawn)

        assertEquals(StudyGardenPlayer(spawn.x, spawn.y), pose.player)
        assertEquals(spawn.x, pose.camera.x)
        assertEquals(spawn.y, pose.camera.y)
        assertEquals(1f, pose.camera.zoom)
    }

    @Test
    fun `viewport culling rejects distant points and retains crossing elements`() {
        val camera = StudyGardenCamera(x = 0.5f, y = 0.5f, zoom = 2f)

        assertTrue(studyGardenPointVisible(StudyGardenPoint(0.6f, 0.4f), camera, 720f, 720f))
        assertFalse(studyGardenPointVisible(StudyGardenPoint(0.9f, 0.5f), camera, 720f, 720f))
        assertTrue(
            studyGardenBoundsVisible(
                listOf(StudyGardenPoint(0.1f, 0.5f), StudyGardenPoint(0.9f, 0.5f)),
                camera,
                720f,
                720f,
            ),
        )
    }

    @Test
    fun `discovered emojis orbit around the tholos`() {
        val tholos = garden().tholoi.first()

        val firstPosition = studyGardenOrbitEmojiPosition(tholos, 0, 0)
        val laterPosition = studyGardenOrbitEmojiPosition(tholos, 0, 48)
        val radius = kotlin.math.sqrt(
            (firstPosition.x - tholos.x) * (firstPosition.x - tholos.x) +
                    (firstPosition.y - tholos.y) * (firstPosition.y - tholos.y),
        )

        assertTrue(kotlin.math.abs(radius - STUDY_GARDEN_EMOJI_ORBIT_RADIUS) < 0.0001f)
        val slowerPosition = studyGardenOrbitEmojiPosition(tholos, 0, 168)
        val phraseSeed = tholos.phrase.fold(0) { total, char -> total * 31 + char.code } and 0x7fffffff
        val phraseAngle = phraseSeed % 360 * (kotlin.math.PI / 180.0)
        assertTrue(
            kotlin.math.abs(
                slowerPosition.x - tholos.x - kotlin.math.cos(phraseAngle + 1.0).toFloat() *
                    STUDY_GARDEN_EMOJI_ORBIT_RADIUS,
            ) < 0.0001f,
        )
        assertEquals(32.0, STUDY_GARDEN_ORBIT_EMOJI_SIZE)
        assertNotEquals(firstPosition, laterPosition)
        val otherSlots = (0..2).map { index -> studyGardenOrbitEmojiPosition(tholos, index, 0) }
        assertEquals(3, otherSlots.distinct().size)
    }

    @Test
    fun `canvas emoji font scales with the canvas backing size`() {
        assertEquals(32.0, studyGardenCanvasEmojiSize(32.0, 720.0, 720.0))
        assertEquals(16.0, studyGardenCanvasEmojiSize(32.0, 360.0, 360.0))
        assertEquals(16.0, studyGardenCanvasEmojiSize(32.0, 480.0, 360.0))
    }

    @Test
    fun `environment signature clusters stay close to each tholos`() {
        val tholos = garden().tholoi.first().copy(emojis = listOf("🧡", "💜", "💙"))

        val cluster = studyGardenSignatureCluster(tholos)

        assertTrue(cluster.size >= 8)
        assertTrue(cluster.none { it.emoji in tholos.emojis })
        assertNotEquals(cluster, studyGardenSignatureCluster(tholos.copy(id = "different-tholos")))
        assertTrue(cluster.all { kotlin.math.abs(it.x - tholos.x) < 0.12f && kotlin.math.abs(it.y - tholos.y) < 0.12f })
    }

    private fun garden() = StudyGarden(
        index = 0,
        theme = "Quiet grove",
        tholoi = listOf(
            StudyGardenTholos("first", "First phrase", 0.25f, 0.3f, listOf("🌿", "🌸", "🦋")),
            StudyGardenTholos("second", "Second phrase", 0.8f, 0.7f, listOf("🌧️", "🪟", "☕")),
        ),
    )
}