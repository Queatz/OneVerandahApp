package apap.oneverandah.chat

import apap.oneverandah.api.StudyBuildElement
import apap.oneverandah.api.StudyBuildElementKind
import apap.oneverandah.api.StudyBuildStatus
import apap.oneverandah.api.StudyTokenStatus
import apap.oneverandah.api.isTenRoundExam
import apap.oneverandah.api.StudyTalkAudioKind
import apap.oneverandah.api.hasPhraseEmojis
import apap.oneverandah.api.isStudyGardenKind
import apap.oneverandah.api.isStudyMeshKind
import apap.oneverandah.api.isStudyScenesKind
import apap.oneverandah.api.studyMeshExpansionBatches
import apap.oneverandah.api.studyMeshGrammarBatches
import apap.oneverandah.api.studyMeshWorldStale
import apap.oneverandah.api.studyPracticePhrases

enum class StudyBuildTaskPool { TEXT, IMAGE }

enum class StudyBuildTaskPriority { URGENT, HIGH, LOW }

data class StudyBuildTask(
    val sessionId: String,
    val element: StudyBuildElement,
    val priorityOverride: StudyBuildTaskPriority? = null,
) {
    val key: String get() = "$sessionId:${element.key}"
    val pool: StudyBuildTaskPool
        get() = when (element.kind) {
            StudyBuildElementKind.PORTRAIT,
            StudyBuildElementKind.WORD_IMAGE,
            StudyBuildElementKind.SENTENCE_IMAGE,
            StudyBuildElementKind.PLAY_COVER,
            StudyBuildElementKind.TALK_SCENE_IMAGE,
            StudyBuildElementKind.TALK_EXPRESSION,
            StudyBuildElementKind.SCENE_IMAGE,
                -> StudyBuildTaskPool.IMAGE

            else -> StudyBuildTaskPool.TEXT
        }
    val priority: StudyBuildTaskPriority
        get() = priorityOverride ?: when (element.kind) {
            StudyBuildElementKind.DESCRIBE,
            StudyBuildElementKind.GROUPS,
            StudyBuildElementKind.STRUCTURES,
            StudyBuildElementKind.WORD_EMOJIS,
            StudyBuildElementKind.GARDEN_PLAN,
            StudyBuildElementKind.GARDEN_MUSIC,
            StudyBuildElementKind.SCENES_PLAN,
            StudyBuildElementKind.MESH_EXTRACT,
                -> StudyBuildTaskPriority.URGENT
            StudyBuildElementKind.GARDEN_EMOJIS,
            StudyBuildElementKind.GARDEN_LAYOUT ->
                if (element.gardenIndex == 0) StudyBuildTaskPriority.URGENT else StudyBuildTaskPriority.HIGH
            StudyBuildElementKind.WORD_IMAGE -> StudyBuildTaskPriority.LOW
            else -> StudyBuildTaskPriority.HIGH
        }
}

internal fun StudyBuildTask.withRecoveryPriority(lowPriority: Boolean): StudyBuildTask = when {
    !lowPriority ||
        element.kind == StudyBuildElementKind.DESCRIBE ||
        element.kind == StudyBuildElementKind.GROUPS ||
        element.kind == StudyBuildElementKind.STRUCTURES ||
        element.kind == StudyBuildElementKind.WORD_EMOJIS ||
        element.kind.isStudyGardenKind() ||
        element.kind.isStudyScenesKind() ||
        element.kind.isStudyMeshKind() -> this
    else -> copy(priorityOverride = StudyBuildTaskPriority.LOW)
}

class StudyBuildPlanner(
    private val maxAttempts: Int = 3,
    private val supportsTalkImages: Boolean = true,
    private val supportsTalkAudio: Boolean = true,
    private val supportsGardenMusic: Boolean = false,
) {
    fun plan(record: SavedStudySessionRecord): List<StudyBuildTask> =
        pendingElements(record)
            .filter { element ->
                element.key !in failedKeys(record) &&
                        (record.build?.attempts?.get(element.key) ?: 0) < elementAttemptLimit(element)
            }
            .map { StudyBuildTask(record.id, it) }

    fun exhausted(record: SavedStudySessionRecord): List<StudyBuildElement> =
        pendingElements(record).filter { element ->
            element.key !in failedKeys(record) &&
                    (record.build?.attempts?.get(element.key) ?: 0) >= elementAttemptLimit(element)
        }

    private fun pendingElements(record: SavedStudySessionRecord): List<StudyBuildElement> {
        val state = record.build ?: return emptyList()
        if (state.status == StudyBuildStatus.COMPLETE || state.status == StudyBuildStatus.PARTIAL) {
            return buildList {
                addAll(this@StudyBuildPlanner.pendingInspection(record))
                addAll(this@StudyBuildPlanner.pendingChunkBuilds(record))
                addAll(this@StudyBuildPlanner.pendingExampleDissections(record))
                addAll(this@StudyBuildPlanner.pendingWordRecallScenarios(record))
                addAll(this@StudyBuildPlanner.pendingTalkBuilds(record))
                addAll(this@StudyBuildPlanner.pendingDescribeBuilds(record))
                addAll(this@StudyBuildPlanner.pendingGroupsBuilds(record))
                addAll(this@StudyBuildPlanner.pendingStructuresBuilds(record))
                addAll(this@StudyBuildPlanner.pendingWordEmojiBuilds(record))
                addAll(this@StudyBuildPlanner.pendingGardenBuilds(record))
                addAll(this@StudyBuildPlanner.pendingScenesBuilds(record))
                addAll(this@StudyBuildPlanner.pendingMeshBuilds(record))
                addAll(
                    if (record.session.examScene?.isTenRoundExam() != true) {
                        listOf(StudyBuildElement(StudyBuildElementKind.EXAM))
                    } else {
                        emptyList()
                    }
                )
            }
        }

        if (record.session.sentences.isEmpty()) {
            if (state.status == StudyBuildStatus.PREPARING && record.buildRequest != null) {
                return listOf(StudyBuildElement(StudyBuildElementKind.PREPARE))
            }
            return listOf(StudyBuildElement(StudyBuildElementKind.SKELETON))
        }

        val elements = mutableListOf<StudyBuildElement>()
        if (record.name.isBlank()) elements += StudyBuildElement(StudyBuildElementKind.NAME)
        elements += pendingInspection(record)
        elements += pendingChunkBuilds(record)

        val dissectionsSettled = record.session.sentences.indices.all { index ->
            val sentence = record.session.sentences[index]
            sentence.tokens.none { it.status == StudyTokenStatus.PENDING } ||
                    isFailed(record, StudyBuildElement(StudyBuildElementKind.DISSECT, sentenceIndex = index))
        }
        record.session.sentences.forEachIndexed { sentenceIndex, sentence ->
            val dissection = StudyBuildElement(StudyBuildElementKind.DISSECT, sentenceIndex = sentenceIndex)
            val hasPendingTokens = sentence.tokens.any { it.status == StudyTokenStatus.PENDING }
            if (hasPendingTokens && !isFailed(record, dissection)) {
                elements += dissection
            }
        }

        val characters = record.session.characters
        val charactersDesigned = characters.isNotEmpty() ||
                isFailed(record, StudyBuildElement(StudyBuildElementKind.CHARACTERS))
        if (dissectionsSettled && charactersDesigned) {
            record.session.sentences.forEachIndexed { sentenceIndex, sentence ->
                sentence.tokens.forEachIndexed { tokenIndex, token ->
                    if (token.isDissectable && token.imageUrl.isNullOrBlank()) {
                        elements += StudyBuildElement(
                            StudyBuildElementKind.WORD_IMAGE,
                            sentenceIndex = sentenceIndex,
                            tokenIndex = tokenIndex,
                        )
                    }
                }
            }
        }

        if (dissectionsSettled) {
            elements += pendingExampleDissections(record)
            elements += pendingWordRecallScenarios(record)
        }

        if (characters.isEmpty()) {
            elements += StudyBuildElement(StudyBuildElementKind.CHARACTERS)
        } else {
            characters.forEach { character ->
                if (character.imageUrl.isNullOrBlank()) {
                    elements += StudyBuildElement(
                        StudyBuildElementKind.PORTRAIT,
                        characterId = character.id,
                    )
                }
            }
        }

        val mainCharacter = characters.firstOrNull { it.role.equals("main", ignoreCase = true) }
            ?: characters.firstOrNull()
        val mainPortrait = mainCharacter?.let {
            StudyBuildElement(StudyBuildElementKind.PORTRAIT, characterId = it.id)
        }
        val mainPortraitSettled = when {
            mainCharacter == null -> characters.isEmpty() && isFailed(
                record,
                StudyBuildElement(StudyBuildElementKind.CHARACTERS),
            )

            !mainCharacter.imageUrl.isNullOrBlank() -> true
            mainPortrait != null && isFailed(record, mainPortrait) -> true
            else -> false
        }

        if (mainPortraitSettled) {
            record.session.sentences.forEachIndexed { index, sentence ->
                if (sentence.imageUrl.isNullOrBlank()) {
                    elements += StudyBuildElement(StudyBuildElementKind.SENTENCE_IMAGE, sentenceIndex = index)
                }
            }
            if (record.session.playScenarios.isEmpty()) {
                elements += StudyBuildElement(StudyBuildElementKind.PLAY_SCENARIOS)
            } else {
                record.session.playScenarios.forEach { scenario ->
                    if (scenario.imageUrl.isNullOrBlank()) {
                        elements += StudyBuildElement(
                            StudyBuildElementKind.PLAY_COVER,
                            scenarioId = scenario.id,
                        )
                    }
                }
            }
        }

        val castSettled = when {
            characters.isEmpty() -> isFailed(record, StudyBuildElement(StudyBuildElementKind.CHARACTERS))
            else -> characters.all { character ->
                !character.imageUrl.isNullOrBlank() ||
                        isFailed(record, StudyBuildElement(StudyBuildElementKind.PORTRAIT, characterId = character.id))
            }
        }
        if (dissectionsSettled && castSettled && record.session.examScene?.isTenRoundExam() != true) {
            elements += StudyBuildElement(StudyBuildElementKind.EXAM)
        }
        if (dissectionsSettled && charactersDesigned) elements += pendingTalkBuilds(record)
        elements += pendingDescribeBuilds(record)
        elements += pendingGroupsBuilds(record)
        elements += pendingStructuresBuilds(record)
        elements += pendingWordEmojiBuilds(record)
        elements += pendingGardenBuilds(record)
        elements += pendingScenesBuilds(record)
        elements += pendingMeshBuilds(record)

        return elements
    }

    fun incompleteDescribeElements(record: SavedStudySessionRecord): List<StudyBuildElement> =
        pendingDescribeBuilds(record)

    fun incompleteGroupsElements(record: SavedStudySessionRecord): List<StudyBuildElement> =
        pendingGroupsBuilds(record)

    fun incompleteStructuresElements(record: SavedStudySessionRecord): List<StudyBuildElement> =
        pendingStructuresBuilds(record)

    fun incompleteWordEmojiElements(record: SavedStudySessionRecord): List<StudyBuildElement> =
        pendingWordEmojiBuilds(record)

    fun incompleteGardenElements(record: SavedStudySessionRecord): List<StudyBuildElement> =
        pendingGardenBuilds(record)

    fun incompleteScenesElements(record: SavedStudySessionRecord): List<StudyBuildElement> =
        pendingScenesBuilds(record, includeFailed = true)

    fun incompleteMeshElements(record: SavedStudySessionRecord): List<StudyBuildElement> =
        pendingMeshBuilds(record, includeFailed = true)

    /** Mesh steps run in spec order: extraction, lexicon batches, paradigm, grammar batches, validation. */
    private fun pendingMeshBuilds(
        record: SavedStudySessionRecord,
        includeFailed: Boolean = false,
    ): List<StudyBuildElement> {
        val session = record.session
        if (!session.meshAttempted || session.sentences.isEmpty()) return emptyList()
        val world = session.meshWorld?.takeUnless { studyMeshWorldStale(it) }
        val elements = mutableListOf<StudyBuildElement>()
        var extractionSettled = true
        session.sentences.forEachIndexed { index, sentence ->
            if (sentence.text.isBlank() || world?.seeds?.any { it.sentenceIndex == index } == true) {
                return@forEachIndexed
            }
            val element = StudyBuildElement(StudyBuildElementKind.MESH_EXTRACT, sentenceIndex = index)
            val failed = isFailed(record, element)
            if (failed && !includeFailed) return@forEachIndexed
            if (!failed) extractionSettled = false
            elements += element
        }
        if (!extractionSettled || world == null || world.seeds.isEmpty()) return elements

        var expansionSettled = true
        studyMeshExpansionBatches(world).forEachIndexed { batchIndex, _ ->
            if (batchIndex in world.expandedBatches) return@forEachIndexed
            val element = StudyBuildElement(StudyBuildElementKind.MESH_LEXICON, batchIndex = batchIndex)
            val failed = isFailed(record, element)
            if (failed && !includeFailed) return@forEachIndexed
            if (!failed) expansionSettled = false
            elements += element
        }
        if (!expansionSettled) return elements

        if (!world.paradigmReady) {
            val element = StudyBuildElement(StudyBuildElementKind.MESH_PARADIGM)
            val failed = isFailed(record, element)
            if (includeFailed || !failed) elements += element
            if (!failed) return elements
        }

        var grammarSettled = true
        studyMeshGrammarBatches(world).forEachIndexed { batchIndex, _ ->
            if (batchIndex in world.grammarBatches) return@forEachIndexed
            val element = StudyBuildElement(StudyBuildElementKind.MESH_GRAMMAR, batchIndex = batchIndex)
            val failed = isFailed(record, element)
            if (failed && !includeFailed) return@forEachIndexed
            if (!failed) grammarSettled = false
            elements += element
        }
        if (!grammarSettled || world.validated) return elements

        val validate = StudyBuildElement(StudyBuildElementKind.MESH_VALIDATE)
        if (includeFailed || !isFailed(record, validate)) elements += validate
        return elements
    }

    private fun pendingScenesBuilds(
        record: SavedStudySessionRecord,
        includeFailed: Boolean = false,
    ): List<StudyBuildElement> {
        val session = record.session
        if (session.sentences.isEmpty()) return emptyList()
        val scenes = session.scenesWorld?.scenes.orEmpty()
        if (scenes.isEmpty()) return listOf(StudyBuildElement(StudyBuildElementKind.SCENES_PLAN))

        val imageElements = scenes.mapIndexedNotNull { sceneIndex, scene ->
            if (scene.backgroundImageUrl.isNullOrBlank()) {
                StudyBuildElement(StudyBuildElementKind.SCENE_IMAGE, sceneIndex = sceneIndex)
            } else {
                null
            }
        }
        val nextImage = imageElements.firstOrNull { includeFailed || !isFailed(record, it) }
        return buildList {
            nextImage?.let(::add)
            scenes.forEachIndexed { sceneIndex, scene ->
                if (!scene.backgroundImageUrl.isNullOrBlank() && scene.bubbles.isEmpty()) {
                    add(StudyBuildElement(StudyBuildElementKind.SCENE_LAYOUT, sceneIndex = sceneIndex))
                }
            }
        }
    }

    private fun pendingGardenBuilds(record: SavedStudySessionRecord): List<StudyBuildElement> {
        val session = record.session
        if (!session.gardenAttempted || session.sentences.isEmpty() || studyPracticePhrases(session).isEmpty()) {
            return emptyList()
        }
        val dissectionsSettled = session.sentences.indices.all { index ->
            session.sentences[index].tokens.none { it.status == StudyTokenStatus.PENDING } ||
                    isFailed(record, StudyBuildElement(StudyBuildElementKind.DISSECT, sentenceIndex = index))
        }
        if (!dissectionsSettled) return emptyList()

        val world = session.gardenWorld
        return buildList {
            if (world?.gardens.isNullOrEmpty()) {
                add(StudyBuildElement(StudyBuildElementKind.GARDEN_PLAN))
            } else {
                world?.gardens.orEmpty().forEach { garden ->
                    if (!garden.hasPhraseEmojis()) {
                        add(StudyBuildElement(StudyBuildElementKind.GARDEN_EMOJIS, gardenIndex = garden.index))
                    }
                    if (garden.layout == null) {
                        add(StudyBuildElement(StudyBuildElementKind.GARDEN_LAYOUT, gardenIndex = garden.index))
                    }
                }
            }
            if (supportsGardenMusic && world?.musicUrl.isNullOrBlank()) {
                add(StudyBuildElement(StudyBuildElementKind.GARDEN_MUSIC))
            }
        }
    }

    private fun pendingDescribeBuilds(record: SavedStudySessionRecord): List<StudyBuildElement> {
        val session = record.session
        if (!session.describeAttempted || session.describe != null || session.sentences.isEmpty()) return emptyList()
        val dissectionsSettled = session.sentences.indices.all { index ->
            session.sentences[index].tokens.none { it.status == StudyTokenStatus.PENDING } ||
                    isFailed(record, StudyBuildElement(StudyBuildElementKind.DISSECT, sentenceIndex = index))
        }
        return if (dissectionsSettled) {
            listOf(StudyBuildElement(StudyBuildElementKind.DESCRIBE))
        } else {
            emptyList()
        }
    }

    private fun pendingGroupsBuilds(record: SavedStudySessionRecord): List<StudyBuildElement> {
        val session = record.session
        if (!session.groupsAttempted || session.groups != null || session.sentences.isEmpty()) return emptyList()
        val dissectionsSettled = session.sentences.indices.all { index ->
            session.sentences[index].tokens.none { it.status == StudyTokenStatus.PENDING } ||
                    isFailed(record, StudyBuildElement(StudyBuildElementKind.DISSECT, sentenceIndex = index))
        }
        return if (dissectionsSettled) {
            listOf(StudyBuildElement(StudyBuildElementKind.GROUPS))
        } else {
            emptyList()
        }
    }

    private fun pendingStructuresBuilds(record: SavedStudySessionRecord): List<StudyBuildElement> {
        val session = record.session
        if (!session.structuresAttempted || session.structures != null || session.sentences.isEmpty()) return emptyList()
        val dissectionsSettled = session.sentences.indices.all { index ->
            session.sentences[index].tokens.none { it.status == StudyTokenStatus.PENDING } ||
                    isFailed(record, StudyBuildElement(StudyBuildElementKind.DISSECT, sentenceIndex = index))
        }
        return if (dissectionsSettled) {
            listOf(StudyBuildElement(StudyBuildElementKind.STRUCTURES))
        } else {
            emptyList()
        }
    }

    private fun pendingWordEmojiBuilds(record: SavedStudySessionRecord): List<StudyBuildElement> {
        val session = record.session
        if (!session.wordEmojisAttempted || session.wordEmojis != null || session.sentences.isEmpty()) return emptyList()
        val dissectionsSettled = session.sentences.indices.all { index ->
            session.sentences[index].tokens.none { it.status == StudyTokenStatus.PENDING } ||
                    isFailed(record, StudyBuildElement(StudyBuildElementKind.DISSECT, sentenceIndex = index))
        }
        return if (dissectionsSettled) {
            listOf(StudyBuildElement(StudyBuildElementKind.WORD_EMOJIS))
        } else {
            emptyList()
        }
    }

    private fun pendingTalkBuilds(record: SavedStudySessionRecord): List<StudyBuildElement> =
        incompleteTalkElements(record).filterNot { isFailed(record, it) }

    fun incompleteTalkElements(record: SavedStudySessionRecord): List<StudyBuildElement> {
        val session = record.session
        if (session.sentences.isEmpty() || session.characters.isEmpty()) return emptyList()
        val dissectionsSettled = session.sentences.indices.all { index ->
            session.sentences[index].tokens.none { it.status == StudyTokenStatus.PENDING } ||
                    isFailed(record, StudyBuildElement(StudyBuildElementKind.DISSECT, sentenceIndex = index))
        }
        if (!dissectionsSettled) return emptyList()
        val world = session.talkWorld ?: return listOf(StudyBuildElement(StudyBuildElementKind.TALK_WORLD))
        val elements = mutableListOf<StudyBuildElement>()
        if (supportsTalkImages) {
            world.scenes.forEachIndexed { sceneIndex, scene ->
                val element = StudyBuildElement(
                    StudyBuildElementKind.TALK_SCENE_IMAGE,
                    sceneIndex = sceneIndex,
                )
                if (scene.backgroundImageUrl.isNullOrBlank()) elements += element
            }
            val usedExpressionIds = world.scenes.flatMap { scene ->
                scene.turns.map { it.expressionId }
            }.toSet()
            val settledPortraitCharacterIds = session.characters.filter { character ->
                !character.imageUrl.isNullOrBlank() ||
                        isFailed(record, StudyBuildElement(StudyBuildElementKind.PORTRAIT, characterId = character.id))
            }.mapTo(mutableSetOf()) { it.id }
            world.expressions.filter {
                it.id in usedExpressionIds && it.characterId in settledPortraitCharacterIds
            }.forEach { expression ->
                val element = StudyBuildElement(
                    StudyBuildElementKind.TALK_EXPRESSION,
                    expressionId = expression.id,
                )
                if (expression.imageUrl.isNullOrBlank()) elements += element
            }
        }
        if (supportsTalkAudio) {
            world.scenes.forEachIndexed { sceneIndex, scene ->
                scene.turns.forEachIndexed { turnIndex, turn ->
                    val characterAudio = StudyBuildElement(
                        kind = StudyBuildElementKind.TALK_AUDIO,
                        sceneIndex = sceneIndex,
                        turnIndex = turnIndex,
                        audioKind = StudyTalkAudioKind.CHARACTER_LINE,
                    )
                    if (turn.characterAudioUrl.isNullOrBlank()) elements += characterAudio
                    val replyAudio = StudyBuildElement(
                        kind = StudyBuildElementKind.TALK_AUDIO,
                        sceneIndex = sceneIndex,
                        turnIndex = turnIndex,
                        audioKind = StudyTalkAudioKind.REPLY,
                    )
                    if (turn.replyAudioUrl.isNullOrBlank()) elements += replyAudio
                }
            }
        }
        return elements
    }

    private fun pendingExampleDissections(record: SavedStudySessionRecord): List<StudyBuildElement> =
        record.session.sentences.flatMapIndexed { sentenceIndex, sentence ->
            sentence.tokens.mapIndexedNotNull { tokenIndex, token ->
                val element = StudyBuildElement(
                    StudyBuildElementKind.EXAMPLE_DISSECT,
                    sentenceIndex = sentenceIndex,
                    tokenIndex = tokenIndex,
                )
                if (
                    token.isDissectable &&
                    token.exampleSentences.isNotEmpty() &&
                    token.exampleSentences.any { it.tokens.isEmpty() } &&
                    !isFailed(record, element)
                ) {
                    element
                } else {
                    null
                }
            }
        }

    private fun pendingInspection(record: SavedStudySessionRecord): List<StudyBuildElement> =
        if (record.session.sentences.isNotEmpty() &&
            record.session.inspection == null &&
            !record.session.inspectionAttempted
        ) {
            listOf(StudyBuildElement(StudyBuildElementKind.INSPECTION))
        } else {
            emptyList()
        }

    private fun pendingChunkBuilds(record: SavedStudySessionRecord): List<StudyBuildElement> =
        record.session.sentences.mapIndexedNotNull { sentenceIndex, sentence ->
            if (sentence.chunks.isNotEmpty()) {
                null
            } else {
                StudyBuildElement(StudyBuildElementKind.CHUNKS, sentenceIndex = sentenceIndex)
            }
        }

    private fun pendingWordRecallScenarios(record: SavedStudySessionRecord): List<StudyBuildElement> =
        record.session.sentences.mapIndexedNotNull { sentenceIndex, sentence ->
            if (sentence.tokens.any { it.isDissectable && it.needConversation.isEmpty() }) {
                StudyBuildElement(StudyBuildElementKind.WORD_RECALL_SCENARIOS, sentenceIndex = sentenceIndex)
            } else {
                null
            }
        }

    private fun isFailed(record: SavedStudySessionRecord, element: StudyBuildElement): Boolean =
        element.key in failedKeys(record)

    private fun failedKeys(record: SavedStudySessionRecord): Set<String> =
        record.build?.failed.orEmpty().mapTo(mutableSetOf()) { it.key }

    private fun elementAttemptLimit(element: StudyBuildElement): Int =
        if (element.kind.isStudyGardenKind()) 1 else maxAttempts
}
