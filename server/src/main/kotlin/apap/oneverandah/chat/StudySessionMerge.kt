package apap.oneverandah.chat

import apap.oneverandah.api.StudyPlayScenario
import apap.oneverandah.api.StudyPlayChatMessage
import apap.oneverandah.api.StudySentence
import apap.oneverandah.api.StudySessionResponse
import apap.oneverandah.api.StudyToken
import apap.oneverandah.api.StudyTokenStatus
import apap.oneverandah.api.mergeStudyBreakdownProgress
import apap.oneverandah.api.mergeStudyComprehendWorlds
import apap.oneverandah.api.mergeStudyQaTurns
import apap.oneverandah.api.mergeStudyGardenWorlds
import apap.oneverandah.api.mergeStudyScenesWorlds
import apap.oneverandah.api.mergeStudyMeshWorlds

object StudySessionMerge {
    fun mergeClientSave(
        stored: SavedStudySessionRecord,
        incoming: SavedStudySessionRecord,
    ): SavedStudySessionRecord {
        val sameLanguage = stored.languageTag == incoming.languageTag
        val sameBuildContext = sameLanguage &&
                stored.text == incoming.text &&
                stored.textLanguageTag == incoming.textLanguageTag
        val session = if (sameBuildContext) {
            mergeSession(stored.session, incoming.session)
        } else if (sameLanguage) {
            incoming.session.copy(
                examScene = stored.session.examScene ?: incoming.session.examScene,
                talkWorld = null,
                comprehendWorld = null,
                groups = null,
                groupsAttempted = false,
                groupsFailed = false,
                structures = null,
                structuresAttempted = false,
                structuresFailed = false,
                wordEmojis = null,
                wordEmojisAttempted = false,
                wordEmojisFailed = false,
                gardenWorld = null,
                gardenAttempted = false,
                scenesWorld = null,
                meshWorld = null,
                meshAttempted = false,
                meshFailed = false,
            )
        } else {
            incoming.session.copy(
                talkWorld = null,
                comprehendWorld = null,
                groups = null,
                groupsAttempted = false,
                groupsFailed = false,
                structures = null,
                structuresAttempted = false,
                structuresFailed = false,
                wordEmojis = null,
                wordEmojisAttempted = false,
                wordEmojisFailed = false,
                gardenWorld = null,
                gardenAttempted = false,
                scenesWorld = null,
                meshWorld = null,
                meshAttempted = false,
                meshFailed = false,
            )
        }
        return incoming.copy(
            id = stored.id,
            deviceTokenHash = stored.deviceTokenHash,
            sourceMessageId = stored.sourceMessageId ?: incoming.sourceMessageId,
            createdAt = stored.createdAt,
            name = stored.name.ifBlank { incoming.name },
            examGrade = if (sameLanguage) stored.examGrade ?: incoming.examGrade else incoming.examGrade,
            visitorExamGrades = stored.visitorExamGrades,
            adventureProgress = if (sameBuildContext) stored.adventureProgress else null,
            visitorAdventureProgress = if (sameBuildContext) stored.visitorAdventureProgress else emptyMap(),
            breakdownProgress = if (sameBuildContext) {
                mergeStudyBreakdownProgress(stored.breakdownProgress, incoming.breakdownProgress)
            } else {
                incoming.breakdownProgress
            },
            visitorBreakdownProgress = if (sameBuildContext) stored.visitorBreakdownProgress else emptyMap(),
            build = if (sameBuildContext) stored.build ?: incoming.build else incoming.build,
            buildRequest = if (sameBuildContext) stored.buildRequest
                ?: incoming.buildRequest else incoming.buildRequest,
            session = session,
        )
    }

    private fun mergeSession(
        stored: StudySessionResponse,
        incoming: StudySessionResponse,
    ): StudySessionResponse {
        val incomingScenarios = incoming.playScenarios.associateBy { it.id }
        val scenarios = if (stored.playScenarios.isEmpty()) {
            incoming.playScenarios
        } else {
            stored.playScenarios.map { scenario ->
                val clientScenario = incomingScenarios[scenario.id]
                scenario.copy(
                    imageId = preferServer(scenario.imageId, clientScenario?.imageId),
                    imageUrl = preferServer(scenario.imageUrl, clientScenario?.imageUrl),
                    messages = mergeMessages(scenario.messages, clientScenario?.messages.orEmpty()),
                )
            }
        }
        val sentences = incoming.sentences.mapIndexed { sentenceIndex, sentence ->
            val serverSentence = stored.sentences.getOrNull(sentenceIndex)
                ?.takeIf { it.text == sentence.text }
                ?: return@mapIndexed sentence
            mergeSentence(serverSentence, sentence)
        } + stored.sentences.drop(incoming.sentences.size)

        return incoming.copy(
            sentences = sentences,
            characters = if (stored.characters.isEmpty()) {
                incoming.characters
            } else {
                val clientCharacters = incoming.characters.associateBy { it.id }
                stored.characters.map { character ->
                    val clientCharacter = clientCharacters[character.id]
                    character.copy(
                        imageId = preferServer(character.imageId, clientCharacter?.imageId),
                        imageUrl = preferServer(character.imageUrl, clientCharacter?.imageUrl),
                    )
                }
            },
            playScenarios = scenarios,
            practiceSentences = incoming.practiceSentences,
            examScene = stored.examScene ?: incoming.examScene,
            talkWorld = stored.talkWorld ?: incoming.talkWorld,
            comprehendWorld = mergeStudyComprehendWorlds(stored.comprehendWorld, incoming.comprehendWorld),
            qa = mergeStudyQaTurns(stored.qa, incoming.qa),
            inspection = stored.inspection ?: incoming.inspection,
            inspectionAttempted = stored.inspectionAttempted || incoming.inspectionAttempted,
            inspectionFailed = stored.inspectionFailed || incoming.inspectionFailed,
            describe = stored.describe ?: incoming.describe,
            describeAttempted = stored.describeAttempted || incoming.describeAttempted ||
                    stored.describe != null || incoming.describe != null,
            describeFailed = (stored.describe == null && incoming.describe == null) &&
                    (stored.describeFailed || incoming.describeFailed),
            groups = stored.groups ?: incoming.groups,
            groupsAttempted = stored.groupsAttempted || incoming.groupsAttempted ||
                    stored.groups != null || incoming.groups != null,
            groupsFailed = (stored.groups == null && incoming.groups == null) &&
                    (stored.groupsFailed || incoming.groupsFailed),
            structures = stored.structures ?: incoming.structures,
            structuresAttempted = stored.structuresAttempted || incoming.structuresAttempted ||
                    stored.structures != null || incoming.structures != null,
            structuresFailed = (stored.structures == null && incoming.structures == null) &&
                    (stored.structuresFailed || incoming.structuresFailed),
            wordEmojis = stored.wordEmojis ?: incoming.wordEmojis,
            wordEmojisAttempted = stored.wordEmojisAttempted || incoming.wordEmojisAttempted ||
                    stored.wordEmojis != null || incoming.wordEmojis != null,
            wordEmojisFailed = (stored.wordEmojis == null && incoming.wordEmojis == null) &&
                    (stored.wordEmojisFailed || incoming.wordEmojisFailed),
            gardenWorld = incoming.gardenWorld?.let { mergeStudyGardenWorlds(stored.gardenWorld, it) }
                ?: stored.gardenWorld,
            gardenAttempted = stored.gardenAttempted || incoming.gardenAttempted ||
                    stored.gardenWorld != null || incoming.gardenWorld != null,
            scenesWorld = incoming.scenesWorld?.let { mergeStudyScenesWorlds(stored.scenesWorld, it) }
                ?: stored.scenesWorld,
            meshWorld = incoming.meshWorld?.let { mergeStudyMeshWorlds(stored.meshWorld, it) }
                ?: stored.meshWorld,
            meshAttempted = stored.meshAttempted || incoming.meshAttempted ||
                    stored.meshWorld != null || incoming.meshWorld != null,
            meshFailed = (stored.meshWorld == null && incoming.meshWorld == null) &&
                    (stored.meshFailed || incoming.meshFailed),
        )
    }

    private fun mergeSentence(server: StudySentence, client: StudySentence): StudySentence {
        val tokens = client.tokens.mapIndexed { tokenIndex, token ->
            val serverToken = server.tokens.getOrNull(tokenIndex)
                ?.takeIf { it.text == token.text }
                ?: return@mapIndexed token
            mergeToken(serverToken, token)
        } + server.tokens.drop(client.tokens.size)
        return client.copy(
            tokens = tokens,
            imageId = preferServer(server.imageId, client.imageId),
            imageUrl = preferServer(server.imageUrl, client.imageUrl),
            chunks = server.chunks.ifEmpty { client.chunks },
            breakdownSuffixes = server.breakdownSuffixes.ifEmpty { client.breakdownSuffixes },
            breakdownAudioReady = server.breakdownAudioReady,
        )
    }

    private fun mergeToken(server: StudyToken, client: StudyToken): StudyToken {
        val clientCompletedPendingToken = server.status == StudyTokenStatus.PENDING &&
                client.status != StudyTokenStatus.PENDING
        return if (clientCompletedPendingToken) {
            client.copy(
                imageId = preferServer(server.imageId, client.imageId),
                imageUrl = preferServer(server.imageUrl, client.imageUrl),
                situations = server.situations.ifEmpty { client.situations },
                needConversation = server.needConversation.ifEmpty { client.needConversation },
            )
        } else {
            client.copy(
                status = server.status,
                literalMeaning = server.literalMeaning,
                register = server.register,
                contextualMeaning = server.contextualMeaning,
                situations = server.situations,
                nearSynonyms = server.nearSynonyms,
                exampleSentences = server.exampleSentences,
                imageId = preferServer(server.imageId, client.imageId),
                imageUrl = preferServer(server.imageUrl, client.imageUrl),
                needConversation = server.needConversation.ifEmpty { client.needConversation },
            )
        }
    }

    private fun mergeMessages(
        server: List<StudyPlayChatMessage>,
        client: List<StudyPlayChatMessage>,
    ) =
        (if (client.size > server.size) client else server).mapIndexed { index, message ->
            val serverMessage = server.getOrNull(index)
                ?.takeIf { it.speaker == message.speaker && it.text == message.text }
                ?: return@mapIndexed message
            message.copy(
                imageId = preferServer(serverMessage.imageId, message.imageId),
                imageUrl = preferServer(serverMessage.imageUrl, message.imageUrl),
            )
        }

    private fun preferServer(server: String?, client: String?): String? =
        server?.trim()?.takeIf { it.isNotEmpty() } ?: client
}
