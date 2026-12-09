package apap.oneverandah.chat

import apap.oneverandah.api.StudyBuildEvent
import apap.oneverandah.api.StudyBuildElementKind
import apap.oneverandah.api.StudyBuildMode
import apap.oneverandah.api.StudyBuildStatus
import apap.oneverandah.api.STUDY_MESH_SCHEMA_VERSION
import apap.oneverandah.api.StudyDissectSentenceRequest
import apap.oneverandah.api.StudyDescribeRequest
import apap.oneverandah.api.StudyGroupsRequest
import apap.oneverandah.api.StudyMeshEngine
import apap.oneverandah.api.StudyMeshExpandRequest
import apap.oneverandah.api.StudyMeshExtractRequest
import apap.oneverandah.api.StudyMeshGlossHints
import apap.oneverandah.api.StudyMeshGrammarRequest
import apap.oneverandah.api.StudyMeshParadigm
import apap.oneverandah.api.StudyMeshParadigmRequest
import apap.oneverandah.api.StudyMeshRole
import apap.oneverandah.api.StudyMeshValidateRequest
import apap.oneverandah.api.StudyMeshWorld
import apap.oneverandah.api.mergeStudyMeshWorlds
import apap.oneverandah.api.studyMeshExpansionBatches
import apap.oneverandah.api.studyMeshGrammarBatches
import apap.oneverandah.api.studyMeshGrammarGaps
import apap.oneverandah.api.studyMeshStateKey
import apap.oneverandah.api.studyMeshSurfaceKey
import apap.oneverandah.api.studyMeshWorldStale
import apap.oneverandah.api.StudyStructuresRequest
import apap.oneverandah.api.StudyWordEmojiTarget
import apap.oneverandah.api.StudyWordEmojisRequest
import apap.oneverandah.api.StudyGardenWorld
import apap.oneverandah.api.SpeechRequest
import apap.oneverandah.api.StudyExamSceneRequest
import apap.oneverandah.api.StudyInspectionRequest
import apap.oneverandah.api.StudyPlayScenariosRequest
import apap.oneverandah.api.StudySentenceImageRequest
import apap.oneverandah.api.StudySessionRequest
import apap.oneverandah.api.StudyStoryCharacter
import apap.oneverandah.api.StudyTokenStatus
import apap.oneverandah.api.StudyTalkAudioKind
import apap.oneverandah.api.hasPhraseEmojis
import apap.oneverandah.api.isStudyMeshKind
import apap.oneverandah.api.isTenRoundExam
import apap.oneverandah.api.studyPracticePhrases
import apap.oneverandah.model.Language
import kotlinx.coroutines.CancellationException
import org.slf4j.LoggerFactory

fun interface StudyBuildTaskExecutor {
    suspend fun execute(task: StudyBuildTask)
}

private const val MAX_MESH_VALIDATE_SENTENCES = 48

class StudyBuildTasks(
    private val store: StudySessionStore,
    private val studyService: StudyService,
    private val studySessionsService: StudySessionsService,
    private val speechService: SpeechService? = null,
    private val talkAudioGenerator: StudyTalkAudioGenerator? = null,
) : StudyBuildTaskExecutor {
    private val log = LoggerFactory.getLogger(StudyBuildTasks::class.java)
    override suspend fun execute(task: StudyBuildTask) {
        var record = store.findById(task.sessionId) ?: return
        if (task.element.kind.isStudyMeshKind() && studyMeshWorldStale(record.session.meshWorld)) {
            record = resetMeshWorld(record) ?: return
        }
        if (isComplete(record, task)) {
            verifyTalkTaskResult(task)
            verifyGardenTaskResult(task)
            verifyScenesTaskResult(task)
            verifyMeshTaskResult(task)
            return
        }

        when (task.element.kind) {
            StudyBuildElementKind.PREPARE -> prepare(record)
            StudyBuildElementKind.SKELETON -> buildSkeleton(record)
            StudyBuildElementKind.NAME -> generateName(record)
            StudyBuildElementKind.DISSECT -> dissect(record, task)
            StudyBuildElementKind.CHUNKS -> buildChunks(record, task)
            StudyBuildElementKind.WORD_RECALL_SCENARIOS -> buildWordRecallScenarios(record, task)
            StudyBuildElementKind.EXAMPLE_DISSECT -> dissectExamples(record, task)
            StudyBuildElementKind.WORD_IMAGE -> renderWordImage(record, task)
            StudyBuildElementKind.CHARACTERS -> designCharacters(record)
            StudyBuildElementKind.PORTRAIT -> renderPortrait(record, task)
            StudyBuildElementKind.SENTENCE_IMAGE -> renderSentenceImage(record, task)
            StudyBuildElementKind.PLAY_SCENARIOS -> designPlayScenarios(record)
            StudyBuildElementKind.PLAY_COVER -> renderPlayCover(record, task)
            StudyBuildElementKind.EXAM -> generateExam(record)
            StudyBuildElementKind.TALK_WORLD -> generateTalkWorld(record)
            StudyBuildElementKind.TALK_SCENE_IMAGE -> renderTalkSceneImage(record, task)
            StudyBuildElementKind.TALK_EXPRESSION -> renderTalkExpression(record, task)
            StudyBuildElementKind.TALK_AUDIO -> renderTalkAudio(record, task)
            StudyBuildElementKind.INSPECTION -> inspectTranslation(record)
            StudyBuildElementKind.DESCRIBE -> generateDescribe(record)
            StudyBuildElementKind.GROUPS -> generateGroups(record)
            StudyBuildElementKind.STRUCTURES -> generateStructures(record)
            StudyBuildElementKind.WORD_EMOJIS -> generateWordEmojis(record)
            StudyBuildElementKind.GARDEN_PLAN -> planGardens(record)
            StudyBuildElementKind.GARDEN_EMOJIS -> generateGardenEmojis(record, task)
            StudyBuildElementKind.GARDEN_LAYOUT -> generateGardenLayout(record, task)
            StudyBuildElementKind.GARDEN_MUSIC -> generateGardenMusic(record)
            StudyBuildElementKind.SCENES_PLAN -> planScenes(record)
            StudyBuildElementKind.SCENE_IMAGE -> renderSceneImage(record, task)
            StudyBuildElementKind.SCENE_LAYOUT -> generateSceneLayout(record, task)
            StudyBuildElementKind.MESH_EXTRACT -> extractMesh(record, task)
            StudyBuildElementKind.MESH_LEXICON -> expandMesh(record, task)
            StudyBuildElementKind.MESH_PARADIGM -> generateMeshParadigm(record)
            StudyBuildElementKind.MESH_GRAMMAR -> generateMeshGrammar(record, task)
            StudyBuildElementKind.MESH_VALIDATE -> validateMesh(record)
        }
        verifyTalkTaskResult(task)
        verifyGardenTaskResult(task)
        verifyScenesTaskResult(task)
        verifyMeshTaskResult(task)
    }

    private suspend fun verifyTalkTaskResult(task: StudyBuildTask) {
        val record = store.findById(task.sessionId) ?: return
        val world = record.session.talkWorld
        val errorMessage = when (task.element.kind) {
            StudyBuildElementKind.TALK_WORLD -> if (
                record.session.sentences.isNotEmpty() && record.session.characters.isNotEmpty() && world == null
            ) {
                "Talk world generation completed without creating a world."
            } else {
                null
            }

            StudyBuildElementKind.TALK_SCENE_IMAGE -> {
                val scene = world?.scenes?.getOrNull(task.element.sceneIndex ?: -1)
                if (scene == null || scene.backgroundImageUrl.isNullOrBlank()) {
                    "Talk scene image generation completed but did not produce an image URL."
                } else {
                    null
                }
            }

            StudyBuildElementKind.TALK_EXPRESSION -> {
                val expression = world?.expressions?.firstOrNull { it.id == task.element.expressionId }
                if (expression == null || expression.imageUrl.isNullOrBlank()) {
                    "Talk expression generation completed but did not produce an image URL."
                } else {
                    null
                }
            }

            StudyBuildElementKind.TALK_AUDIO -> {
                val turn = world?.scenes?.getOrNull(task.element.sceneIndex ?: -1)
                    ?.turns?.getOrNull(task.element.turnIndex ?: -1)
                val audioUrl = when (task.element.audioKind) {
                    StudyTalkAudioKind.CHARACTER_LINE -> turn?.characterAudioUrl
                    StudyTalkAudioKind.REPLY -> turn?.replyAudioUrl
                    null -> null
                }
                if (audioUrl.isNullOrBlank()) {
                    "Talk audio generation completed but did not produce an audio URL."
                } else {
                    null
                }
            }

            else -> null
        }
        if (errorMessage != null) throw IllegalStateException(errorMessage)
    }

    private suspend fun verifyGardenTaskResult(task: StudyBuildTask) {
        val session = store.findById(task.sessionId)?.session ?: return
        val errorMessage = when (task.element.kind) {
            StudyBuildElementKind.GARDEN_PLAN ->
                if (session.gardenWorld?.gardens.isNullOrEmpty()) "Garden planning completed without a garden." else null
            StudyBuildElementKind.GARDEN_EMOJIS -> {
                val garden = session.gardenWorld?.gardens?.firstOrNull { it.index == task.element.gardenIndex }
                if (garden == null || !garden.hasPhraseEmojis()) {
                    "Garden emoji generation did not produce three emojis for each phrase."
                } else {
                    null
                }
            }
            StudyBuildElementKind.GARDEN_LAYOUT -> {
                val garden = session.gardenWorld?.gardens?.firstOrNull { it.index == task.element.gardenIndex }
                if (garden?.layout == null) "Garden layout generation did not produce a layout." else null
            }
            StudyBuildElementKind.GARDEN_MUSIC ->
                if (session.gardenWorld?.musicUrl.isNullOrBlank()) "Garden music generation did not produce an audio URL." else null
            else -> null
        }
        if (errorMessage != null) throw IllegalStateException(errorMessage)
    }

    private suspend fun verifyScenesTaskResult(task: StudyBuildTask) {
        val session = store.findById(task.sessionId)?.session ?: return
        val scenes = session.scenesWorld?.scenes.orEmpty()
        val errorMessage = when (task.element.kind) {
            StudyBuildElementKind.SCENES_PLAN -> if (scenes.isEmpty()) {
                "Scene planning completed without creating a scene."
            } else {
                null
            }
            StudyBuildElementKind.SCENE_IMAGE -> {
                val scene = scenes.getOrNull(task.element.sceneIndex ?: -1)
                if (scene == null || scene.backgroundImageUrl.isNullOrBlank()) {
                    "Scene image generation completed without an image URL."
                } else {
                    null
                }
            }
            StudyBuildElementKind.SCENE_LAYOUT -> {
                val scene = scenes.getOrNull(task.element.sceneIndex ?: -1)
                if (scene == null || scene.bubbles.isEmpty()) {
                    "Scene layout analysis completed without speech-bubble positions."
                } else {
                    null
                }
            }
            else -> null
        }
        if (errorMessage != null) throw IllegalStateException(errorMessage)
    }

    private suspend fun prepare(record: SavedStudySessionRecord) {
        val request = record.buildRequest ?: return
        val preparedText = studyService.prepareText(request)
        val textLanguageTag = if (request.mode == StudyBuildMode.TRANSLATE) {
            Language.normalizeContentTag(requireNotNull(request.targetLanguageTag))
        } else {
            record.textLanguageTag
        }
        val updated = store.update(record.id) { current ->
            if (current.buildRequest == null) return@update current
            current.copy(
                text = preparedText,
                textLanguageTag = textLanguageTag,
                session = current.session.copy(text = preparedText, textLanguageTag = textLanguageTag),
                buildRequest = null,
                build = current.build?.copy(status = StudyBuildStatus.BUILDING),
            )
        } ?: return
        updated.build?.let { store.publish(record.id, StudyBuildEvent.Build(it)) }
    }

    private suspend fun buildSkeleton(record: SavedStudySessionRecord) {
        val session = studyService.skeleton(
            StudySessionRequest(
                text = record.text,
                languageTag = record.languageTag,
                sourceMessageId = record.sourceMessageId,
            ),
        )
        store.update(record.id, reason = StudyBuildEvent.Skeleton(session)) { current ->
            if (current.session.sentences.isNotEmpty()) return@update current
            current.copy(
                text = session.text,
                textLanguageTag = session.textLanguageTag,
                session = session,
                build = current.build?.copy(status = StudyBuildStatus.BUILDING),
            )
        }
    }

    private suspend fun inspectTranslation(record: SavedStudySessionRecord) {
        val current = store.findById(record.id) ?: return
        if (current.session.inspection != null || current.session.inspectionAttempted) return
        val started = store.update(record.id, immediate = true) { latest ->
            if (latest.session.inspection != null || latest.session.inspectionAttempted) return@update null
            latest.copy(
                session = latest.session.copy(inspectionAttempted = true, inspectionFailed = false),
            )
        } ?: return
        store.publish(record.id, StudyBuildEvent.Snapshot(started.toApi()))
        val inspection = try {
            studyService.inspectStudyTranslation(
                StudyInspectionRequest(
                    text = started.text,
                    textLanguageTag = started.textLanguageTag,
                    languageTag = started.languageTag,
                    sentences = started.session.sentences.map { it.text },
                ),
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            val failed = store.update(record.id, immediate = true) { latest ->
                latest.copy(session = latest.session.copy(inspectionFailed = true))
            }
            failed?.let { store.publish(record.id, StudyBuildEvent.Snapshot(it.toApi())) }
            return
        }
        val updated = store.update(record.id, immediate = true) { latest ->
            if (latest.session.inspection != null) return@update latest
            latest.copy(
                session = latest.session.copy(
                    inspection = inspection,
                    inspectionAttempted = true,
                    inspectionFailed = false,
                ),
            )
        } ?: return
        store.publish(record.id, StudyBuildEvent.Snapshot(updated.toApi()))
    }

    private suspend fun generateDescribe(record: SavedStudySessionRecord) {
        val current = store.findById(record.id) ?: return
        if (current.session.describe != null) return
        val started = store.update(record.id, immediate = true) { latest ->
            if (latest.session.describe != null) return@update null
            latest.copy(
                session = latest.session.copy(describeAttempted = true, describeFailed = false),
            )
        } ?: return
        store.publish(record.id, StudyBuildEvent.Snapshot(started.toApi()))
        val examples = (
            started.session.practiceSentences + started.session.sentences.flatMap { sentence ->
                sentence.tokens.flatMap { it.exampleSentences }
            }
        ).distinctBy { it.text.trim() }.filter { it.text.isNotBlank() }
        val describe = try {
            studyService.generateStudyDescribe(
                StudyDescribeRequest(
                    text = started.text,
                    textLanguageTag = started.textLanguageTag,
                    languageTag = started.languageTag,
                    examples = examples,
                ),
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            val failed = store.update(record.id, immediate = true) { latest ->
                if (latest.session.describe != null) return@update latest
                latest.copy(session = latest.session.copy(describeAttempted = true, describeFailed = true))
            }
            failed?.let { store.publish(record.id, StudyBuildEvent.Snapshot(it.toApi())) }
            throw failure
        }
        val updated = store.update(record.id, immediate = true) { latest ->
            if (latest.session.describe != null) return@update latest
            latest.copy(
                session = latest.session.copy(
                    describe = describe,
                    describeAttempted = true,
                    describeFailed = false,
                ),
            )
        } ?: return
        store.publish(record.id, StudyBuildEvent.Snapshot(updated.toApi()))
    }

    private suspend fun generateGroups(record: SavedStudySessionRecord) {
        val current = store.findById(record.id) ?: return
        if (current.session.groups != null) return
        val started = store.update(record.id, immediate = true) { latest ->
            if (latest.session.groups != null) return@update null
            latest.copy(
                session = latest.session.copy(groupsAttempted = true, groupsFailed = false),
            )
        } ?: return
        store.publish(record.id, StudyBuildEvent.Snapshot(started.toApi()))
        val examples = (
            started.session.sentences.flatMap { sentence ->
                sentence.tokens.flatMap { it.exampleSentences }
            } + started.session.practiceSentences
            ).distinctBy { it.text.trim() }.filter { it.text.isNotBlank() }
        val groups = try {
            studyService.generateStudyGroups(
                StudyGroupsRequest(
                    text = started.text,
                    textLanguageTag = started.textLanguageTag,
                    languageTag = started.languageTag,
                    examples = examples,
                ),
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            val failed = store.update(record.id, immediate = true) { latest ->
                if (latest.session.groups != null) return@update latest
                latest.copy(session = latest.session.copy(groupsAttempted = true, groupsFailed = true))
            }
            failed?.let { store.publish(record.id, StudyBuildEvent.Snapshot(it.toApi())) }
            throw failure
        }
        val updated = store.update(record.id, immediate = true) { latest ->
            if (latest.session.groups != null) return@update latest
            latest.copy(
                session = latest.session.copy(
                    groups = groups,
                    groupsAttempted = true,
                    groupsFailed = false,
                ),
            )
        } ?: return
        store.publish(record.id, StudyBuildEvent.Snapshot(updated.toApi()))
    }

    private suspend fun generateStructures(record: SavedStudySessionRecord) {
        val current = store.findById(record.id) ?: return
        if (current.session.structures != null) return
        val started = store.update(record.id, immediate = true) { latest ->
            if (latest.session.structures != null) return@update null
            latest.copy(
                session = latest.session.copy(structuresAttempted = true, structuresFailed = false),
            )
        } ?: return
        store.publish(record.id, StudyBuildEvent.Snapshot(started.toApi()))
        val structures = try {
            studyService.generateStudyStructures(
                StudyStructuresRequest(
                    text = started.text,
                    textLanguageTag = started.textLanguageTag,
                    languageTag = started.languageTag,
                ),
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            val failed = store.update(record.id, immediate = true) { latest ->
                if (latest.session.structures != null) return@update latest
                latest.copy(session = latest.session.copy(structuresAttempted = true, structuresFailed = true))
            }
            failed?.let { store.publish(record.id, StudyBuildEvent.Snapshot(it.toApi())) }
            throw failure
        }
        val updated = store.update(record.id, immediate = true) { latest ->
            if (latest.session.structures != null) return@update latest
            latest.copy(
                session = latest.session.copy(
                    structures = structures,
                    structuresAttempted = true,
                    structuresFailed = false,
                ),
            )
        } ?: return
        store.publish(record.id, StudyBuildEvent.Snapshot(updated.toApi()))
    }

    private suspend fun extractMesh(record: SavedStudySessionRecord, task: StudyBuildTask) {
        val index = task.element.sentenceIndex ?: return
        val current = store.findById(record.id) ?: return
        if (current.session.meshWorld?.seeds?.any { it.sentenceIndex == index } == true) return
        val sentence = current.session.sentences.getOrNull(index)?.text?.trim()?.takeIf(String::isNotEmpty) ?: return
        val started = startMeshStep(record) ?: return
        val result = try {
            studyService.extractStudyMesh(
                StudyMeshExtractRequest(
                    text = started.text,
                    textLanguageTag = started.textLanguageTag,
                    languageTag = started.languageTag,
                    sentence = sentence,
                    sentenceIndex = index,
                ),
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            failMeshStep(record, failure)
        }
        checkpointMesh(record) { world ->
            mergeStudyMeshWorlds(
                world,
                StudyMeshWorld(
                    schemaVersion = STUDY_MESH_SCHEMA_VERSION,
                    seeds = listOf(result.seed),
                    lexicon = result.words,
                    paradigm = StudyMeshParadigm(realizations = result.realizations),
                    glossHints = result.glossHints ?: StudyMeshGlossHints(),
                    inflecting = result.inflects,
                ),
            )
        }
    }

    private suspend fun expandMesh(record: SavedStudySessionRecord, task: StudyBuildTask) {
        val index = task.element.batchIndex ?: return
        val world = store.findById(record.id)?.session?.meshWorld ?: return
        if (index in world.expandedBatches) return
        val batch = studyMeshExpansionBatches(world).getOrNull(index) ?: return
        val started = startMeshStep(record) ?: return
        val words = try {
            studyService.expandStudyMeshLexicon(
                StudyMeshExpandRequest(
                    text = started.text,
                    textLanguageTag = started.textLanguageTag,
                    languageTag = started.languageTag,
                    words = batch,
                ),
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            failMeshStep(record, failure)
        }
        checkpointMesh(record) { latest ->
            val merged = mergeStudyMeshWorlds(latest, StudyMeshWorld(lexicon = words))
            merged.copy(
                expandedBatches = (merged.expandedBatches + index).distinct().sorted(),
                expanded = true,
            )
        }
    }

    /** One language-level call: how mood, polarity and politeness attach to any verb. */
    private suspend fun generateMeshParadigm(record: SavedStudySessionRecord) {
        val world = store.findById(record.id)?.session?.meshWorld ?: return
        if (world.paradigmReady || world.seeds.isEmpty()) return
        val started = startMeshStep(record) ?: return
        val result = try {
            studyService.generateStudyMeshParadigm(
                StudyMeshParadigmRequest(
                    text = started.text,
                    textLanguageTag = started.textLanguageTag,
                    languageTag = started.languageTag,
                    seeds = started.session.meshWorld?.seeds.orEmpty(),
                    words = started.session.meshWorld?.lexicon.orEmpty(),
                    realizations = world.paradigm.realizations,
                ),
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            failMeshStep(record, failure)
        }
        checkpointMesh(record) { latest ->
            val merged = mergeStudyMeshWorlds(
                latest,
                StudyMeshWorld(
                    paradigm = result.paradigm,
                    glossHints = result.glossHints ?: StudyMeshGlossHints(),
                ),
            )
            merged.copy(paradigmReady = true)
        }
    }

    private suspend fun generateMeshGrammar(record: SavedStudySessionRecord, task: StudyBuildTask) {
        val index = task.element.batchIndex ?: return
        val world = store.findById(record.id)?.session?.meshWorld ?: return
        if (index in world.grammarBatches) return
        val batch = studyMeshGrammarBatches(world).getOrNull(index) ?: return
        val started = startMeshStep(record) ?: return
        val cards = try {
            studyService.generateStudyMeshGrammar(
                StudyMeshGrammarRequest(
                    text = started.text,
                    textLanguageTag = started.textLanguageTag,
                    languageTag = started.languageTag,
                    words = batch,
                    subjects = world.lexicon.filter { it.role == StudyMeshRole.SUBJECT },
                    modals = world.lexicon.filter { it.role == StudyMeshRole.MODAL },
                    paradigm = world.paradigm,
                    gaps = studyMeshGrammarGaps(world, batch),
                ),
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            failMeshStep(record, failure)
        }
        checkpointMesh(record) { latest ->
            val merged = mergeStudyMeshWorlds(latest, StudyMeshWorld(grammar = cards))
            val batches = (merged.grammarBatches + index).distinct().sorted()
            merged.copy(
                grammarBatches = batches,
                grammarReady = batches.size >= studyMeshGrammarBatches(merged).size,
            )
        }
    }

    /** Naturalness is only ever asked about computed states; study-text seeds are never sent. */
    private suspend fun validateMesh(record: SavedStudySessionRecord) {
        val current = store.findById(record.id) ?: return
        val world = current.session.meshWorld ?: return
        if (world.validated) return
        val engine = StudyMeshEngine(world)
        val seedKeys = world.seeds.mapTo(mutableSetOf()) { studyMeshStateKey(it.slots) }
        val seedSurfaces = world.seeds.mapTo(mutableSetOf()) { studyMeshSurfaceKey(it.raw) }
        val candidates = linkedMapOf<String, String>()
        world.seeds.sortedBy { it.sentenceIndex }.forEach { seed ->
            engine.getTweaks(seed.slots).forEach { group ->
                group.tweaks.forEach tweak@{ tweak ->
                    if (tweak.selected) return@tweak
                    if (candidates.size >= MAX_MESH_VALIDATE_SENTENCES) return@tweak
                    val state = engine.normalize(tweak.apply(seed.slots))
                    val key = engine.stateKey(state)
                    if (key in seedKeys || key in candidates) return@tweak
                    val surface = engine.surface(state)
                    // Inflected languages can spell a computed state exactly like the study text.
                    if (studyMeshSurfaceKey(surface) in seedSurfaces) return@tweak
                    candidates[key] = surface
                }
            }
        }
        if (candidates.isEmpty()) {
            checkpointMesh(record) { it.copy(validated = true) }
            return
        }
        val started = startMeshStep(record) ?: return
        val natural = try {
            studyService.validateStudyMeshSentences(
                StudyMeshValidateRequest(
                    text = started.text,
                    textLanguageTag = started.textLanguageTag,
                    languageTag = started.languageTag,
                    sentences = candidates.values.toList(),
                ),
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            failMeshStep(record, failure)
        }.toSet()
        checkpointMesh(record) { latest ->
            latest.copy(
                validated = true,
                naturalKeys = (latest.naturalKeys + candidates.filterValues { it in natural }.keys).distinct(),
                unnaturalKeys = (latest.unnaturalKeys + candidates.filterValues { it !in natural }.keys).distinct(),
            )
        }
    }

    /** Mesh content is derived AI output, so an older-schema world is discarded rather than migrated. */
    private suspend fun resetMeshWorld(record: SavedStudySessionRecord): SavedStudySessionRecord? {
        val updated = store.update(record.id, immediate = true) { latest ->
            if (!studyMeshWorldStale(latest.session.meshWorld)) return@update null
            latest.copy(
                session = latest.session.copy(
                    meshWorld = StudyMeshWorld(schemaVersion = STUDY_MESH_SCHEMA_VERSION),
                    meshAttempted = false,
                    meshFailed = false,
                ),
            )
        } ?: return store.findById(record.id)
        store.publish(record.id, StudyBuildEvent.Snapshot(updated.toApi()))
        updated.session.meshWorld?.let { store.publish(record.id, StudyBuildEvent.MeshWorld(it)) }
        return updated
    }

    private suspend fun startMeshStep(record: SavedStudySessionRecord): SavedStudySessionRecord? {
        val started = store.update(record.id, immediate = true) { latest ->
            latest.copy(session = latest.session.copy(meshAttempted = true, meshFailed = false))
        } ?: return null
        store.publish(record.id, StudyBuildEvent.Snapshot(started.toApi()))
        return started
    }

    private suspend fun failMeshStep(record: SavedStudySessionRecord, failure: Exception): Nothing {
        val failed = store.update(record.id, immediate = true) { latest ->
            latest.copy(
                session = latest.session.copy(
                    meshAttempted = true,
                    meshFailed = latest.session.meshWorld == null,
                ),
            )
        }
        failed?.let { store.publish(record.id, StudyBuildEvent.Snapshot(it.toApi())) }
        throw failure
    }

    /** Every successful mesh call is persisted before the queue may start the next step. */
    private suspend fun checkpointMesh(
        record: SavedStudySessionRecord,
        merge: (StudyMeshWorld) -> StudyMeshWorld,
    ) {
        val updated = store.update(record.id, immediate = true) { latest ->
            latest.copy(
                session = latest.session.copy(
                    meshWorld = merge(
                        latest.session.meshWorld ?: StudyMeshWorld(schemaVersion = STUDY_MESH_SCHEMA_VERSION),
                    ),
                    meshAttempted = true,
                    meshFailed = false,
                ),
            )
        } ?: return
        store.publish(record.id, StudyBuildEvent.Snapshot(updated.toApi()))
        updated.session.meshWorld?.let { store.publish(record.id, StudyBuildEvent.MeshWorld(it)) }
    }

    private suspend fun verifyMeshTaskResult(task: StudyBuildTask) {
        if (!task.element.kind.isStudyMeshKind()) return
        val record = store.findById(task.sessionId) ?: return
        if (isComplete(record, task)) return
        throw IllegalStateException(
            "Study Mesh step ${task.element.kind.name.lowercase()} finished without checkpointing its result.",
        )
    }

    private suspend fun generateWordEmojis(record: SavedStudySessionRecord) {
        val current = store.findById(record.id) ?: return
        if (current.session.wordEmojis != null) return
        val started = store.update(record.id, immediate = true) { latest ->
            if (latest.session.wordEmojis != null) return@update null
            latest.copy(
                session = latest.session.copy(wordEmojisAttempted = true, wordEmojisFailed = false),
            )
        } ?: return
        store.publish(record.id, StudyBuildEvent.Snapshot(started.toApi()))
        val wordTargets = linkedMapOf<String, StudyWordEmojiTarget>()
        started.session.sentences.flatMap { it.tokens }
            .filter { it.isDissectable }
            .forEach { token ->
                val word = token.text.trim().takeIf(String::isNotEmpty) ?: return@forEach
                val meaning = token.contextualMeaning.trim().ifEmpty { token.literalMeaning.trim() }
                if (meaning.isNotEmpty()) {
                    wordTargets.putIfAbsent(word.lowercase(), StudyWordEmojiTarget(word, meaning))
                }
            }
        val emojis = try {
            studyService.generateStudyWordEmojis(
                StudyWordEmojisRequest(
                    textLanguageTag = started.textLanguageTag,
                    words = wordTargets.values.toList(),
                ),
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            val failed = store.update(record.id, immediate = true) { latest ->
                if (latest.session.wordEmojis != null) return@update latest
                latest.copy(session = latest.session.copy(wordEmojisAttempted = true, wordEmojisFailed = true))
            }
            failed?.let { store.publish(record.id, StudyBuildEvent.Snapshot(it.toApi())) }
            throw failure
        }
        val updated = store.update(record.id, immediate = true) { latest ->
            if (latest.session.wordEmojis != null) return@update latest
            latest.copy(
                session = latest.session.copy(
                    wordEmojis = emojis,
                    wordEmojisAttempted = true,
                    wordEmojisFailed = false,
                ),
            )
        } ?: return
        store.publish(record.id, StudyBuildEvent.Snapshot(updated.toApi()))
    }

    private suspend fun planGardens(record: SavedStudySessionRecord) {
        if (record.session.gardenWorld?.gardens.orEmpty().isNotEmpty()) return
        val world = studyService.planGardenWorld(
            phrases = studyPracticePhrases(record.session),
            textLanguageTag = record.textLanguageTag,
        )
        val updated = store.update(record.id) { current ->
            if (!sameGardenGenerationInput(current, record)) return@update current
            val existingWorld = current.session.gardenWorld ?: StudyGardenWorld()
            if (existingWorld.gardens.isNotEmpty()) return@update current
            current.copy(
                session = current.session.copy(
                    gardenWorld = existingWorld.copy(gardens = world.gardens),
                ),
            )
        } ?: return
        updated.session.gardenWorld?.let { store.publish(record.id, StudyBuildEvent.GardenWorld(it)) }
    }

    private suspend fun generateGardenEmojis(record: SavedStudySessionRecord, task: StudyBuildTask) {
        val gardenIndex = requireNotNull(task.element.gardenIndex)
        val garden = record.session.gardenWorld?.gardens?.firstOrNull { it.index == gardenIndex } ?: return
        if (garden.hasPhraseEmojis()) return
        val generatedGarden = studyService.gardenPhraseEmojis(garden, record.textLanguageTag)
        val generatedById = generatedGarden.tholoi.associateBy { it.id }
        val updated = store.update(record.id) { current ->
            if (!sameGardenGenerationInput(current, record)) return@update current
            val world = current.session.gardenWorld ?: return@update current
            val existing = world.gardens.firstOrNull { it.index == gardenIndex } ?: return@update current
            if (existing.hasPhraseEmojis()) return@update current
            val merged = existing.copy(
                tholoi = existing.tholoi.map { tholos ->
                    val generated = generatedById[tholos.id]
                    tholos.copy(emojis = tholos.emojis.ifEmpty { generated?.emojis.orEmpty() })
                },
            )
            current.copy(
                session = current.session.copy(
                    gardenWorld = world.copy(
                        gardens = world.gardens.map { if (it.index == gardenIndex) merged else it },
                    ),
                ),
            )
        } ?: return
        updated.session.gardenWorld?.let { store.publish(record.id, StudyBuildEvent.GardenWorld(it)) }
    }

    private suspend fun generateGardenLayout(record: SavedStudySessionRecord, task: StudyBuildTask) {
        val gardenIndex = requireNotNull(task.element.gardenIndex)
        val garden = record.session.gardenWorld?.gardens?.firstOrNull { it.index == gardenIndex } ?: return
        if (garden.layout != null) return
        val layout = studyService.gardenLayout(garden)
        val updated = store.update(record.id) { current ->
            if (!sameGardenGenerationInput(current, record)) return@update current
            val world = current.session.gardenWorld ?: return@update current
            val existing = world.gardens.firstOrNull { it.index == gardenIndex } ?: return@update current
            if (existing.layout != null) return@update current
            current.copy(
                session = current.session.copy(
                    gardenWorld = world.copy(
                        gardens = world.gardens.map { item ->
                            if (item.index == gardenIndex) item.copy(layout = layout) else item
                        },
                    ),
                ),
            )
        } ?: return
        updated.session.gardenWorld?.let { store.publish(record.id, StudyBuildEvent.GardenWorld(it)) }
    }

    private suspend fun generateGardenMusic(record: SavedStudySessionRecord) {
        if (!record.session.gardenWorld?.musicUrl.isNullOrBlank()) return
        val musicUrl = studyService.gardenMusic(record.text)
        val updated = store.update(record.id) { current ->
            if (!sameGardenGenerationInput(current, record)) return@update current
            val world = current.session.gardenWorld ?: StudyGardenWorld()
            if (!world.musicUrl.isNullOrBlank()) return@update current
            current.copy(session = current.session.copy(gardenWorld = world.copy(musicUrl = musicUrl)))
        } ?: return
        updated.session.gardenWorld?.let { store.publish(record.id, StudyBuildEvent.GardenWorld(it)) }
    }

    private suspend fun planScenes(record: SavedStudySessionRecord) {
        if (record.session.scenesWorld?.scenes.orEmpty().isNotEmpty()) return
        val world = studyService.planScenesWorld(
            text = record.text,
            textLanguageTag = record.textLanguageTag,
            sentences = record.session.sentences,
        )
        val updated = store.update(record.id) { current ->
            if (!sameSceneGenerationInput(current, record)) return@update current
            if (current.session.scenesWorld?.scenes.orEmpty().isNotEmpty()) return@update current
            current.copy(session = current.session.copy(scenesWorld = world))
        } ?: return
        updated.session.scenesWorld?.let { store.publish(record.id, StudyBuildEvent.ScenesWorld(it)) }
    }

    private suspend fun renderSceneImage(record: SavedStudySessionRecord, task: StudyBuildTask) {
        val sceneIndex = requireNotNull(task.element.sceneIndex)
        val world = record.session.scenesWorld ?: return
        val scene = world.scenes.getOrNull(sceneIndex) ?: return
        if (!scene.backgroundImageUrl.isNullOrBlank()) return
        val imageUrl = studyService.renderStudySceneBackground(scene)
        val updated = store.update(record.id) { current ->
            if (!sameSceneGenerationInput(current, record)) return@update current
            val currentWorld = current.session.scenesWorld ?: return@update current
            val currentScene = currentWorld.scenes.firstOrNull { it.id == scene.id } ?: return@update current
            if (!currentScene.backgroundImageUrl.isNullOrBlank()) return@update current
            current.copy(
                session = current.session.copy(
                    scenesWorld = currentWorld.copy(
                        scenes = currentWorld.scenes.map { item ->
                            if (item.id == scene.id) item.copy(backgroundImageUrl = imageUrl) else item
                        },
                    ),
                ),
            )
        } ?: return
        updated.session.scenesWorld?.let { store.publish(record.id, StudyBuildEvent.ScenesWorld(it)) }
    }

    private suspend fun generateSceneLayout(record: SavedStudySessionRecord, task: StudyBuildTask) {
        val sceneIndex = requireNotNull(task.element.sceneIndex)
        val world = record.session.scenesWorld ?: return
        val scene = world.scenes.getOrNull(sceneIndex) ?: return
        val imageUrl = scene.backgroundImageUrl?.takeIf(String::isNotBlank) ?: return
        if (scene.bubbles.isNotEmpty()) return
        val bubbles = studyService.sceneBubbleLayout(
            scene = scene,
            sentences = record.session.sentences,
            imageUrl = imageUrl,
        )
        val updated = store.update(record.id) { current ->
            if (!sameSceneGenerationInput(current, record)) return@update current
            val currentWorld = current.session.scenesWorld ?: return@update current
            val currentScene = currentWorld.scenes.firstOrNull { it.id == scene.id } ?: return@update current
            if (currentScene.bubbles.isNotEmpty()) return@update current
            current.copy(
                session = current.session.copy(
                    scenesWorld = currentWorld.copy(
                        scenes = currentWorld.scenes.map { item ->
                            if (item.id == scene.id) item.copy(bubbles = bubbles) else item
                        },
                    ),
                ),
            )
        } ?: return
        updated.session.scenesWorld?.let { store.publish(record.id, StudyBuildEvent.ScenesWorld(it)) }
    }

    private fun sameSceneGenerationInput(current: SavedStudySessionRecord, source: SavedStudySessionRecord): Boolean =
        current.text == source.text &&
                current.textLanguageTag == source.textLanguageTag &&
                current.session.sentences.map { it.text } == source.session.sentences.map { it.text }

    private fun sameGardenGenerationInput(
        current: SavedStudySessionRecord,
        source: SavedStudySessionRecord,
    ): Boolean = current.text == source.text &&
            current.textLanguageTag == source.textLanguageTag &&
            current.languageTag == source.languageTag &&
            studyPracticePhrases(current.session) == studyPracticePhrases(source.session)

    private suspend fun generateName(record: SavedStudySessionRecord) {
        val name = studySessionsService.generateName(record.text, record.languageTag)
        store.update(record.id, reason = StudyBuildEvent.Renamed(name)) { current ->
            if (current.name.isNotBlank()) return@update current
            current.copy(name = name)
        }
    }

    private suspend fun dissect(record: SavedStudySessionRecord, task: StudyBuildTask) {
        val sentenceIndex = requireNotNull(task.element.sentenceIndex)
        val sentence = record.session.sentences.getOrNull(sentenceIndex) ?: return
        val result = studyService.dissectOnly(
            StudyDissectSentenceRequest(
                text = record.text,
                sentenceText = sentence.text,
                tokens = sentence.tokens.map { it.text },
                textLanguageTag = record.textLanguageTag,
                languageTag = record.languageTag,
            ),
        )
        val mergedTokens = result.tokens.mapIndexed { index, token ->
            val previous = sentence.tokens.getOrNull(index) ?: return@mapIndexed token
            if (previous.status != StudyTokenStatus.PENDING) {
                previous.copy(
                    imageId = previous.imageId ?: token.imageId,
                    imageUrl = previous.imageUrl ?: token.imageUrl,
                )
            } else {
                token.copy(imageId = previous.imageId, imageUrl = previous.imageUrl)
            }
        }
        val dissectedSentence = sentence.copy(translation = result.translation, tokens = mergedTokens)
        store.update(
            record.id,
            reason = StudyBuildEvent.SentenceDissected(sentenceIndex, dissectedSentence)
        ) {
            if (it.session.sentences.getOrNull(sentenceIndex) == null) return@update it
            it.copy(
                session = it.session.copy(
                    sentences = it.session.sentences.mapIndexed { index, current ->
                        if (index == sentenceIndex) current.copy(
                            translation = result.translation,
                            tokens = mergedTokens,
                        ) else current
                    },
                ),
            )
        }
    }

    private suspend fun buildChunks(record: SavedStudySessionRecord, task: StudyBuildTask) {
        val sentenceIndex = requireNotNull(task.element.sentenceIndex)
        val sentence = record.session.sentences.getOrNull(sentenceIndex) ?: return
        if (sentence.breakdownAudioReady) return
        val (chunks, suffixes) = if (sentence.chunks.isNotEmpty()) {
            sentence.chunks to sentence.breakdownSuffixes.ifEmpty {
                apap.oneverandah.api.studyBreakdownSuffixes(
                    sentence.text,
                    sentence.tokens.map { it.text },
                    sentence.chunks,
                )
            }
        } else {
            studyService.chunkSentence(
                sentenceText = sentence.text,
                tokens = sentence.tokens,
                textLanguageTag = record.textLanguageTag,
                languageTag = record.languageTag,
            )
        }
        val chunksSaved = store.update(record.id) { current ->
            if (current.session.sentences.getOrNull(sentenceIndex) == null) return@update current
            current.copy(
                session = current.session.copy(
                    sentences = current.session.sentences.mapIndexed { index, item ->
                        if (index == sentenceIndex) item.copy(
                            chunks = chunks,
                            breakdownSuffixes = suffixes,
                            breakdownAudioReady = false,
                        ) else item
                    },
                ),
            )
        } ?: return
        chunksSaved.session.sentences.getOrNull(sentenceIndex)?.let { latest ->
            store.publish(record.id, StudyBuildEvent.SentenceDissected(sentenceIndex, latest))
        }

        val audioReady = runCatching {
            speechService?.let { speech ->
                (chunks.map { it.text } + suffixes).filter(String::isNotBlank).distinct().forEach { text ->
                    speech.synthesize(SpeechRequest(text = text, languageTag = record.textLanguageTag))
                }
            }
        }.onFailure { error ->
            log.warn(
                "Breakdown audio warmup failed for session {} sentence {}: {}",
                record.id,
                sentenceIndex,
                error.message,
            )
        }.isSuccess
        if (!audioReady) return
        val audioSaved = store.update(record.id) { current ->
            current.copy(
                session = current.session.copy(
                    sentences = current.session.sentences.mapIndexed { index, item ->
                        if (index == sentenceIndex) item.copy(breakdownAudioReady = true) else item
                    },
                ),
            )
        } ?: return
        audioSaved.session.sentences.getOrNull(sentenceIndex)?.let { latest ->
            store.publish(record.id, StudyBuildEvent.SentenceDissected(sentenceIndex, latest))
        }
    }

    private suspend fun buildWordRecallScenarios(record: SavedStudySessionRecord, task: StudyBuildTask) {
        val sentenceIndex = requireNotNull(task.element.sentenceIndex)
        val sentence = record.session.sentences.getOrNull(sentenceIndex) ?: return
        val scenarios = studyService.wordRecallScenarios(
            sentenceText = sentence.text,
            tokens = sentence.tokens,
            textLanguageTag = record.textLanguageTag,
            languageTag = record.languageTag,
        )
        if (scenarios.isEmpty()) return
        val updated = store.update(record.id) { current ->
            val existing = current.session.sentences.getOrNull(sentenceIndex) ?: return@update current
            val tokens = existing.tokens.mapIndexed { tokenIndex, token ->
                val conversation = scenarios[tokenIndex]?.takeIf { it.isNotEmpty() }
                if (token.isDissectable && token.needConversation.isEmpty() && conversation != null) {
                    token.copy(needConversation = conversation)
                } else {
                    token
                }
            }
            val sentences = current.session.sentences.toMutableList()
            sentences[sentenceIndex] = existing.copy(tokens = tokens)
            current.copy(session = current.session.copy(sentences = sentences))
        } ?: return
        updated.session.sentences.getOrNull(sentenceIndex)?.let { latest ->
            store.publish(record.id, StudyBuildEvent.SentenceDissected(sentenceIndex, latest))
        }
    }

    private suspend fun dissectExamples(record: SavedStudySessionRecord, task: StudyBuildTask) {
        val sentenceIndex = requireNotNull(task.element.sentenceIndex)
        val tokenIndex = requireNotNull(task.element.tokenIndex)
        val token = record.session.sentences.getOrNull(sentenceIndex)?.tokens?.getOrNull(tokenIndex) ?: return
        val examples = studyService.dissectExampleSentences(
            word = token.text,
            contextualMeaning = token.contextualMeaning,
            exampleSentences = token.exampleSentences,
            textLanguageTag = record.textLanguageTag,
            languageTag = record.languageTag,
        )
        val updated = store.update(record.id) { current ->
            val sentence = current.session.sentences.getOrNull(sentenceIndex) ?: return@update current
            if (sentence.tokens.getOrNull(tokenIndex) == null) return@update current
            current.copy(
                session = current.session.copy(
                    sentences = current.session.sentences.mapIndexed { index, currentSentence ->
                        if (index != sentenceIndex) currentSentence else currentSentence.copy(
                            tokens = currentSentence.tokens.mapIndexed { index, currentItem ->
                                if (index == tokenIndex) currentItem.copy(exampleSentences = examples) else currentItem
                            },
                        )
                    },
                ),
            )
        } ?: return
        updated.session.sentences.getOrNull(sentenceIndex)?.let { sentence ->
            store.publish(record.id, StudyBuildEvent.SentenceDissected(sentenceIndex, sentence))
        }
    }

    private suspend fun renderWordImage(record: SavedStudySessionRecord, task: StudyBuildTask) {
        val sentenceIndex = requireNotNull(task.element.sentenceIndex)
        val tokenIndex = requireNotNull(task.element.tokenIndex)
        val token = record.session.sentences.getOrNull(sentenceIndex)?.tokens?.getOrNull(tokenIndex) ?: return
        if (!token.imageUrl.isNullOrBlank()) return
        val url = studyService.renderWordImage(
            token = token,
            textLanguageTag = record.textLanguageTag,
            characters = record.session.characters,
        )
        store.update(
            record.id,
            reason = StudyBuildEvent.WordImage(sentenceIndex, tokenIndex, url),
        ) { current ->
            val sentence = current.session.sentences.getOrNull(sentenceIndex) ?: return@update current
            val currentToken = sentence.tokens.getOrNull(tokenIndex) ?: return@update current
            if (!currentToken.imageUrl.isNullOrBlank()) return@update current
            current.copy(
                session = current.session.copy(
                    sentences = current.session.sentences.mapIndexed { index, item ->
                        if (index != sentenceIndex) item else item.copy(
                            tokens = item.tokens.mapIndexed { tokenIndexInSentence, value ->
                                if (tokenIndexInSentence == tokenIndex) value.copy(imageUrl = url) else value
                            },
                        )
                    },
                ),
            )
        }
    }

    private suspend fun designCharacters(record: SavedStudySessionRecord) {
        val characters = studyService.designCast(record.text, record.textLanguageTag)
        store.update(record.id, reason = StudyBuildEvent.Characters(characters)) { current ->
            if (current.session.characters.isNotEmpty()) return@update current
            current.copy(session = current.session.copy(characters = characters))
        }
    }

    private suspend fun renderPortrait(record: SavedStudySessionRecord, task: StudyBuildTask) {
        val characterId = requireNotNull(task.element.characterId)
        val character = record.session.characters.firstOrNull { it.id == characterId } ?: return
        if (!character.imageUrl.isNullOrBlank()) return
        val url = studyService.renderPortrait(character)
        val characters =
            record.session.characters.map { item -> if (item.id == characterId) item.copy(imageUrl = url) else item }
        store.update(record.id, reason = StudyBuildEvent.Characters(characters)) { current ->
            val existing = current.session.characters.firstOrNull { it.id == characterId }
            if (existing == null || !existing.imageUrl.isNullOrBlank()) return@update current
            current.copy(session = current.session.copy(characters = current.session.characters.map { item ->
                if (item.id == characterId) item.copy(imageUrl = url) else item
            }))
        }
    }

    private suspend fun renderSentenceImage(record: SavedStudySessionRecord, task: StudyBuildTask) {
        val index = requireNotNull(task.element.sentenceIndex)
        val sentence = record.session.sentences.getOrNull(index) ?: return
        if (!sentence.imageUrl.isNullOrBlank()) return
        val url = studyService.renderSentenceImage(
            StudySentenceImageRequest(
                sentenceText = sentence.text,
                fullText = record.text,
                sentenceIndex = index,
                sentenceCount = record.session.sentences.size,
                characters = record.session.characters,
            ),
        )
        store.update(record.id, reason = StudyBuildEvent.SentenceImage(index, url)) { current ->
            val existing = current.session.sentences.getOrNull(index) ?: return@update current
            if (!existing.imageUrl.isNullOrBlank()) return@update current
            current.copy(
                session = current.session.copy(
                    sentences = current.session.sentences.mapIndexed { sentenceIndex, item ->
                        if (sentenceIndex == index) item.copy(imageUrl = url) else item
                    },
                ),
            )
        }
    }

    private suspend fun designPlayScenarios(record: SavedStudySessionRecord) {
        val scenarios = studyService.designPlayScenarios(
            StudyPlayScenariosRequest(
                text = record.text,
                textLanguageTag = record.textLanguageTag,
                languageTag = record.languageTag,
                characters = record.session.characters,
            ),
        )
        store.update(record.id, reason = StudyBuildEvent.PlayScenarios(scenarios)) { current ->
            if (current.session.playScenarios.isNotEmpty()) return@update current
            current.copy(session = current.session.copy(playScenarios = scenarios))
        }
    }

    private suspend fun renderPlayCover(record: SavedStudySessionRecord, task: StudyBuildTask) {
        val scenarioId = requireNotNull(task.element.scenarioId)
        val scenario = record.session.playScenarios.firstOrNull { it.id == scenarioId } ?: return
        if (!scenario.imageUrl.isNullOrBlank()) return
        val url = studyService.renderPlayCover(
            StudyPlayScenariosRequest(
                text = record.text,
                textLanguageTag = record.textLanguageTag,
                languageTag = record.languageTag,
                characters = record.session.characters,
            ),
            scenario,
        )
        val scenarios =
            record.session.playScenarios.map { item -> if (item.id == scenarioId) item.copy(imageUrl = url) else item }
        store.update(record.id, reason = StudyBuildEvent.PlayScenarios(scenarios)) { current ->
            val existing = current.session.playScenarios.firstOrNull { it.id == scenarioId }
            if (existing == null || !existing.imageUrl.isNullOrBlank()) return@update current
            current.copy(session = current.session.copy(playScenarios = current.session.playScenarios.map { item ->
                if (item.id == scenarioId) item.copy(imageUrl = url) else item
            }))
        }
    }

    private suspend fun generateExam(record: SavedStudySessionRecord) {
        val scene = studyService.examScene(
            StudyExamSceneRequest(session = record.session, languageTag = record.languageTag),
        )
        store.update(record.id, reason = StudyBuildEvent.ExamScene(scene)) { current ->
            if (current.session.examScene?.isTenRoundExam() == true) return@update current
            current.copy(session = current.session.copy(examScene = scene))
        }
    }

    private suspend fun generateTalkWorld(record: SavedStudySessionRecord) {
        if (record.session.talkWorld != null) return
        val world = studyService.talkWorld(
            StudyTalkGenerationRequest(
                text = record.text,
                textLanguageTag = record.textLanguageTag,
                languageTag = record.languageTag,
                sentences = record.session.sentences,
                characters = record.session.characters,
            ),
        )
        val updated = store.update(record.id) { current ->
            if (!sameTalkGenerationInput(current, record)) return@update current
            if (current.session.talkWorld != null) return@update current
            current.copy(session = current.session.copy(talkWorld = world))
        } ?: return
        updated.session.talkWorld?.let { store.publish(record.id, StudyBuildEvent.TalkWorld(it)) }
    }

    private suspend fun renderTalkSceneImage(record: SavedStudySessionRecord, task: StudyBuildTask) {
        val sceneIndex = requireNotNull(task.element.sceneIndex)
        val world = record.session.talkWorld ?: return
        val scene = world.scenes.getOrNull(sceneIndex) ?: return
        if (!scene.backgroundImageUrl.isNullOrBlank()) return
        val imageUrl = studyService.renderTalkSceneBackground(world, scene)
        val updated = store.update(record.id) { current ->
            val currentWorld = current.session.talkWorld ?: return@update current
            val currentScene = currentWorld.scenes.firstOrNull { it.id == scene.id } ?: return@update current
            if (
                currentWorld.setting != world.setting ||
                currentScene.title != scene.title ||
                currentScene.description != scene.description
            ) return@update current
            if (!currentScene.backgroundImageUrl.isNullOrBlank()) return@update current
            current.copy(
                session = current.session.copy(
                    talkWorld = currentWorld.copy(
                        scenes = currentWorld.scenes.map { item ->
                            if (item.id == scene.id) item.copy(backgroundImageUrl = imageUrl) else item
                        },
                    ),
                ),
            )
        } ?: return
        updated.session.talkWorld?.let { store.publish(record.id, StudyBuildEvent.TalkWorld(it)) }
    }

    private suspend fun renderTalkExpression(record: SavedStudySessionRecord, task: StudyBuildTask) {
        val expressionId = requireNotNull(task.element.expressionId)
        val world = record.session.talkWorld ?: return
        val expression = world.expressions.firstOrNull { it.id == expressionId } ?: return
        if (!expression.imageUrl.isNullOrBlank()) return
        val character = requireNotNull(record.session.characters.firstOrNull { it.id == expression.characterId }) {
            "Talk expression '$expressionId' references missing character '${expression.characterId}'."
        }
        val imageUrl = studyService.renderTalkExpression(expression, character)
        val updated = store.update(record.id) { current ->
            val currentWorld = current.session.talkWorld ?: return@update current
            val currentExpression = currentWorld.expressions.firstOrNull { it.id == expressionId } ?: return@update current
            val currentCharacter = current.session.characters.firstOrNull { it.id == character.id }
            if (
                currentExpression.characterId != expression.characterId ||
                currentExpression.emotion != expression.emotion ||
                currentCharacter == null
            ) return@update current
            if (!currentExpression.imageUrl.isNullOrBlank()) return@update current
            current.copy(
                session = current.session.copy(
                    talkWorld = currentWorld.copy(
                        expressions = currentWorld.expressions.map { item ->
                            if (item.id == expressionId) item.copy(imageUrl = imageUrl) else item
                        },
                    ),
                ),
            )
        } ?: return
        updated.session.talkWorld?.let { store.publish(record.id, StudyBuildEvent.TalkWorld(it)) }
    }

    private suspend fun renderTalkAudio(record: SavedStudySessionRecord, task: StudyBuildTask) {
        val sceneIndex = requireNotNull(task.element.sceneIndex)
        val turnIndex = requireNotNull(task.element.turnIndex)
        val audioKind = requireNotNull(task.element.audioKind)
        val world = record.session.talkWorld ?: return
        val scene = world.scenes.getOrNull(sceneIndex) ?: return
        val turn = scene.turns.getOrNull(turnIndex) ?: return
        val currentUrl = when (audioKind) {
            StudyTalkAudioKind.CHARACTER_LINE -> turn.characterAudioUrl
            StudyTalkAudioKind.REPLY -> turn.replyAudioUrl
        }
        if (!currentUrl.isNullOrBlank()) return
        val text = when (audioKind) {
            StudyTalkAudioKind.CHARACTER_LINE -> turn.characterLine
            StudyTalkAudioKind.REPLY -> turn.reply
        }
        val audioUrl = requireNotNull(talkAudioGenerator) { "Study Talk audio storage is not configured" }
            .generate(text, record.textLanguageTag)
        val updated = store.update(record.id) { current ->
            if (current.languageTag != record.languageTag || current.textLanguageTag != record.textLanguageTag) {
                return@update current
            }
            val currentWorld = current.session.talkWorld ?: return@update current
            val currentScene = currentWorld.scenes.firstOrNull { it.id == scene.id } ?: return@update current
            val currentTurn = currentScene.turns.firstOrNull { it.id == turn.id } ?: return@update current
            val alreadyGenerated = when (audioKind) {
                StudyTalkAudioKind.CHARACTER_LINE -> currentTurn.characterAudioUrl
                StudyTalkAudioKind.REPLY -> currentTurn.replyAudioUrl
            }
            if (!alreadyGenerated.isNullOrBlank()) return@update current
            current.copy(
                session = current.session.copy(
                    talkWorld = currentWorld.copy(
                        scenes = currentWorld.scenes.map { item ->
                            if (item.id != scene.id) item else item.copy(
                                turns = item.turns.map { currentItem ->
                                    if (currentItem.id != turn.id) currentItem else when (audioKind) {
                                        StudyTalkAudioKind.CHARACTER_LINE -> currentItem.copy(characterAudioUrl = audioUrl)
                                        StudyTalkAudioKind.REPLY -> currentItem.copy(replyAudioUrl = audioUrl)
                                    }
                                },
                            )
                        },
                    ),
                ),
            )
        } ?: return
        updated.session.talkWorld?.let { store.publish(record.id, StudyBuildEvent.TalkWorld(it)) }
    }

    private fun sameTalkGenerationInput(current: SavedStudySessionRecord, source: SavedStudySessionRecord): Boolean =
        current.text == source.text &&
                current.textLanguageTag == source.textLanguageTag &&
                current.languageTag == source.languageTag &&
                sameTalkSentenceInputs(current.session.sentences, source.session.sentences) &&
                sameTalkCharacterInputs(current.session.characters, source.session.characters, includePortrait = false)

    private fun sameTalkSentenceInputs(
        current: List<apap.oneverandah.api.StudySentence>,
        source: List<apap.oneverandah.api.StudySentence>,
    ): Boolean = current.size == source.size && current.zip(source).all { (left, right) ->
        left.text == right.text &&
                left.tokens.size == right.tokens.size && left.tokens.zip(right.tokens).all { (leftToken, rightToken) ->
            leftToken.text == rightToken.text &&
                    (leftToken.status == StudyTokenStatus.PLAIN) == (rightToken.status == StudyTokenStatus.PLAIN)
        }
    }

    private fun sameTalkCharacterInputs(
        current: List<StudyStoryCharacter>,
        source: List<StudyStoryCharacter>,
        includePortrait: Boolean,
    ): Boolean = current.size == source.size && current.zip(source).all { (left, right) ->
        left.id == right.id && left.name == right.name && left.role == right.role && left.description == right.description &&
                (!includePortrait || left.imageUrl == right.imageUrl)
    }


    private fun isComplete(record: SavedStudySessionRecord, task: StudyBuildTask): Boolean = when (task.element.kind) {
        StudyBuildElementKind.PREPARE -> record.buildRequest == null
        StudyBuildElementKind.SKELETON -> record.session.sentences.isNotEmpty()
        StudyBuildElementKind.NAME -> record.name.isNotBlank()
        StudyBuildElementKind.DISSECT -> {
            val sentence = task.element.sentenceIndex?.let(record.session.sentences::getOrNull)
            sentence != null && sentence.tokens.none { it.status == StudyTokenStatus.PENDING }
        }

        StudyBuildElementKind.CHUNKS -> record.session.sentences
            .getOrNull(task.element.sentenceIndex ?: -1)?.chunks?.isNotEmpty() == true

        StudyBuildElementKind.WORD_RECALL_SCENARIOS -> record.session.sentences
            .getOrNull(task.element.sentenceIndex ?: -1)?.tokens
            ?.filter { it.isDissectable }?.all { it.needConversation.isNotEmpty() } == true

        StudyBuildElementKind.EXAMPLE_DISSECT -> {
            val token = record.session.sentences.getOrNull(task.element.sentenceIndex ?: -1)
                ?.tokens?.getOrNull(task.element.tokenIndex ?: -1)
            token != null && token.exampleSentences.all { it.tokens.isNotEmpty() }
        }

        StudyBuildElementKind.WORD_IMAGE -> {
            val token = record.session.sentences.getOrNull(task.element.sentenceIndex ?: -1)
                ?.tokens?.getOrNull(task.element.tokenIndex ?: -1)
            !token?.imageUrl.isNullOrBlank()
        }

        StudyBuildElementKind.CHARACTERS -> record.session.characters.isNotEmpty()
        StudyBuildElementKind.PORTRAIT -> record.session.characters
            .firstOrNull { it.id == task.element.characterId }?.imageUrl.isNullOrBlank().not()

        StudyBuildElementKind.SENTENCE_IMAGE -> !record.session.sentences
            .getOrNull(task.element.sentenceIndex ?: -1)?.imageUrl.isNullOrBlank()

        StudyBuildElementKind.PLAY_SCENARIOS -> record.session.playScenarios.isNotEmpty()
        StudyBuildElementKind.PLAY_COVER -> !record.session.playScenarios
            .firstOrNull { it.id == task.element.scenarioId }?.imageUrl.isNullOrBlank()

        StudyBuildElementKind.EXAM -> record.session.examScene?.isTenRoundExam() == true
        StudyBuildElementKind.TALK_WORLD -> record.session.talkWorld != null
        StudyBuildElementKind.TALK_SCENE_IMAGE -> !record.session.talkWorld?.scenes
            ?.getOrNull(task.element.sceneIndex ?: -1)?.backgroundImageUrl.isNullOrBlank()
        StudyBuildElementKind.TALK_EXPRESSION -> !record.session.talkWorld?.expressions
            ?.firstOrNull { it.id == task.element.expressionId }?.imageUrl.isNullOrBlank()
        StudyBuildElementKind.TALK_AUDIO -> {
            val turn = record.session.talkWorld?.scenes?.getOrNull(task.element.sceneIndex ?: -1)
                ?.turns?.getOrNull(task.element.turnIndex ?: -1)
            val url = when (task.element.audioKind) {
                StudyTalkAudioKind.CHARACTER_LINE -> turn?.characterAudioUrl
                StudyTalkAudioKind.REPLY -> turn?.replyAudioUrl
                null -> null
            }
            !url.isNullOrBlank()
        }

        StudyBuildElementKind.INSPECTION -> record.session.inspection != null || record.session.inspectionAttempted
        StudyBuildElementKind.DESCRIBE -> record.session.describe != null
        StudyBuildElementKind.GROUPS -> record.session.groups != null
        StudyBuildElementKind.STRUCTURES -> record.session.structures != null
        StudyBuildElementKind.WORD_EMOJIS -> record.session.wordEmojis != null
        StudyBuildElementKind.GARDEN_PLAN -> record.session.gardenWorld?.gardens.orEmpty().isNotEmpty()
        StudyBuildElementKind.GARDEN_EMOJIS -> record.session.gardenWorld?.gardens
            ?.firstOrNull { it.index == task.element.gardenIndex }?.hasPhraseEmojis() == true
        StudyBuildElementKind.GARDEN_LAYOUT -> record.session.gardenWorld?.gardens
            ?.firstOrNull { it.index == task.element.gardenIndex }?.layout != null
        StudyBuildElementKind.GARDEN_MUSIC -> !record.session.gardenWorld?.musicUrl.isNullOrBlank()
        StudyBuildElementKind.SCENES_PLAN -> record.session.scenesWorld?.scenes.orEmpty().isNotEmpty()
        StudyBuildElementKind.SCENE_IMAGE -> !record.session.scenesWorld?.scenes
            ?.getOrNull(task.element.sceneIndex ?: -1)?.backgroundImageUrl.isNullOrBlank()
        StudyBuildElementKind.SCENE_LAYOUT -> record.session.scenesWorld?.scenes
            ?.getOrNull(task.element.sceneIndex ?: -1)?.bubbles?.isNotEmpty() == true
        StudyBuildElementKind.MESH_EXTRACT -> {
            val index = task.element.sentenceIndex ?: -1
            record.session.sentences.getOrNull(index)?.text.isNullOrBlank() ||
                    record.session.meshWorld?.seeds?.any { it.sentenceIndex == index } == true
        }
        StudyBuildElementKind.MESH_LEXICON -> {
            val world = record.session.meshWorld
            val index = task.element.batchIndex ?: -1
            world != null && (index in world.expandedBatches || index >= studyMeshExpansionBatches(world).size)
        }
        StudyBuildElementKind.MESH_PARADIGM -> record.session.meshWorld?.paradigmReady == true
        StudyBuildElementKind.MESH_GRAMMAR -> {
            val world = record.session.meshWorld
            val index = task.element.batchIndex ?: -1
            world != null && (index in world.grammarBatches || index >= studyMeshGrammarBatches(world).size)
        }
        StudyBuildElementKind.MESH_VALIDATE -> record.session.meshWorld?.validated != false
    }
}
