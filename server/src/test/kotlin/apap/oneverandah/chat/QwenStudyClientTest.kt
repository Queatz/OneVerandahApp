package apap.oneverandah.chat

import apap.oneverandah.api.StudyTranslateRequest
import apap.oneverandah.api.StudyExamBeatKind
import apap.oneverandah.api.StudyExampleSentence
import apap.oneverandah.api.StudyDescribeRequest
import apap.oneverandah.api.StudyGroupsRequest
import apap.oneverandah.api.StudyMeshExtractRequest
import apap.oneverandah.api.StudyMeshGrammarRequest
import apap.oneverandah.api.StudyMeshParadigmRequest
import apap.oneverandah.api.StudyMeshRole
import apap.oneverandah.api.StudyMeshSeed
import apap.oneverandah.api.StudyMeshSlots
import apap.oneverandah.api.StudyMeshWord
import apap.oneverandah.api.StudyMeshWordSource
import apap.oneverandah.api.StudyStructuresRequest
import apap.oneverandah.api.StudyWordGroup
import apap.oneverandah.api.StudyWordGroupItem
import apap.oneverandah.api.StudyExampleToken
import apap.oneverandah.api.StudyQaRequest
import apap.oneverandah.api.StudyChunk
import apap.oneverandah.api.StudySentence
import apap.oneverandah.api.StudyNearSynonym
import apap.oneverandah.api.StudyStoryCharacter
import apap.oneverandah.api.StudyToken
import apap.oneverandah.api.StudyTokenStatus
import apap.oneverandah.api.StudyScene
import apap.oneverandah.api.StudyWordRecallLine
import apap.oneverandah.config.QwenChatConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpTimeoutCapability
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.headersOf
import java.io.EOFException
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.encodeToString

class QwenStudyClientTest {
    @Test
    fun `chunk generation parses contiguous word indices and requests word aligned boundaries`() = runBlocking {
        val requestBodies = mutableListOf<String>()
        val engine = MockEngine { request ->
            requestBodies += (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            respond(
                content = qwenChatResponse(
                    """{"chunks":[{"text":"we are","gloss":"we are","grammarNote":"subject and verb","wordIndices":[0,1]},{"text":"ready!","gloss":"ready","grammarNote":"adjective","wordIndices":[2]}]}""",
                ),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        val chunks = ai.chunkSentence(
            StudyChunkGenerationRequest(
                sentenceText = "We are ready!",
                tokens = listOf("We", "are", "ready", "!"),
                textLanguageTag = "en",
                languageTag = "my",
            ),
        )

        assertEquals(
            listOf(
                StudyChunk("we are", "we are", "subject and verb", listOf(0, 1)),
                StudyChunk("ready!", "ready", "adjective", listOf(2)),
            ),
            chunks,
        )
        assertContains(requestBodies.single(), "between adjacent source word tokens")
        assertContains(requestBodies.single(), "Learner UI language: Burmese")
        client.close()
    }

    @Test
    fun `word recall conversations blank target words in bilingual dialogue lines`() = runBlocking {
        val requestBodies = mutableListOf<String>()
        val engine = MockEngine { request ->
            requestBodies += (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            respond(
                content = qwenChatResponse(
                    """{"scenarios":[{"tokenIndex":0,"lines":[{"speaker":"Mina","text":"___! Stop the bike!","translation":"___! Stop the bike!"},{"speaker":"Kai","text":"___, there's a child ahead!","translation":"___, there's a child ahead!"}]},{"tokenIndex":1,"lines":[{"speaker":"Mina","text":"___ said it was ready.","translation":"___ said it was ready."},{"speaker":"Kai","text":"___? I thought you did.","translation":"___? I thought you did."},{"speaker":"Mina","text":"No, ___ was someone else.","translation":"No, ___ was someone else."}]}]}""",
                ),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        val conversations = ai.generateWordRecallScenarios(
            StudyNeedScenarioGenerationRequest(
                sentenceText = "သူမက လှတယ်။",
                tokens = listOf(
                    StudyNeedScenarioToken(0, "လှ", "beautiful", "beautiful", "neutral"),
                    StudyNeedScenarioToken(1, "က", "subject marker", "marks the subject", "neutral"),
                ),
                textLanguageTag = "my",
                languageTag = "en",
            ),
        )

        assertEquals(
            mapOf(
                0 to listOf(
                    StudyWordRecallLine("Mina", "___! Stop the bike!", "___! Stop the bike!"),
                    StudyWordRecallLine("Kai", "___, there's a child ahead!", "___, there's a child ahead!"),
                ),
                1 to listOf(
                    StudyWordRecallLine("Mina", "___ said it was ready.", "___ said it was ready."),
                    StudyWordRecallLine("Kai", "___? I thought you did.", "___? I thought you did."),
                    StudyWordRecallLine("Mina", "No, ___ was someone else.", "No, ___ was someone else."),
                ),
            ),
            conversations,
        )
        assertContains(requestBodies.single(), "2–3 distinct speakers")
        assertContains(requestBodies.single(), "2–3 times")
        assertContains(requestBodies.single(), "Replace every occurrence of the target form with exactly")
        assertContains(requestBodies.single(), "matching learner-language translation")
        assertContains(requestBodies.single(), "Replace the matching translated word or phrase with exactly")
        assertContains(requestBodies.single(), "never a bare array or JSON string")
        client.close()
    }

    @Test
    fun `word recall conversation parser accepts common JSON root shapes`() {
        val scenario = """{"tokenIndex":0,"lines":[{"speaker":"Mina","text":"___!","translation":"___!"},{"speaker":"Kai","text":"___?","translation":"___?"}]}"""
        val scenarios = """{"scenarios":[$scenario]}"""
        val expected = mapOf(
            0 to listOf(
                StudyWordRecallLine("Mina", "___!", "___!"),
                StudyWordRecallLine("Kai", "___?", "___?"),
            ),
        )

        listOf(
            "[$scenario]",
            Json.encodeToString(scenarios),
            """Preamble text
                ```json
                [$scenario]
                ```""".trimIndent(),
            scenario,
            """{"conversations":[$scenario]}""",
            """{"dialogues":[$scenario]}""",
        ).forEach { content ->
            assertEquals(expected, QwenStudyNeedScenarioParser.parse(content, setOf(0)), content)
        }
    }

    @Test
    fun `word recall conversation parser rejects unrelated arrays and shows invalid output preview`() {
        assertFailsWith<IllegalArgumentException> {
            QwenStudyNeedScenarioParser.parse("[\"not a conversation\"]", setOf(0))
        }
        val exception = assertFailsWith<IllegalArgumentException> {
            QwenStudyNeedScenarioParser.parse("not JSON from qwen", setOf(0))
        }
        assertContains(exception.message.orEmpty(), "not JSON from qwen")
    }

    @Test
    fun `word recall conversation parser rejects missing requested token indices`() {
        assertFailsWith<IllegalArgumentException> {
            QwenStudyNeedScenarioParser.parse(
                """{"scenarios":[{"tokenIndex":0,"lines":[{"speaker":"Mina","text":"___!","translation":"___!"},{"speaker":"Kai","text":"___!","translation":"___!"}]}]}""",
                setOf(0, 2),
            )
        }
    }

    @Test
    fun `word recall conversation parser rejects missing blanks and a single speaker`() {
        assertFailsWith<IllegalArgumentException> {
            QwenStudyNeedScenarioParser.parse(
                """{"scenarios":[{"tokenIndex":0,"lines":[{"speaker":"Mina","text":"Hello!","translation":"Hello!"},{"speaker":"Kai","text":"Hi!","translation":"Hi!"}]}]}""",
                setOf(0),
            )
        }
        assertFailsWith<IllegalArgumentException> {
            QwenStudyNeedScenarioParser.parse(
                """{"scenarios":[{"tokenIndex":0,"lines":[{"speaker":"Mina","text":"___!","translation":"___!"},{"speaker":"Mina","text":"___!","translation":"___!"}]}]}""",
                setOf(0),
            )
        }
    }

    @Test
    fun `dissect prompt requires examples to use the source context meaning`() = runBlocking {
        val requestBodies = mutableListOf<String>()
        val engine = MockEngine { request ->
            requestBodies += (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            respond(
                content = qwenChatResponse(
                    """{"sentenceText":"သင့်အပြုံးက ရယ်စရာကောင်းလှတယ်","tokens":[{"text":"လှ","literalMeaning":"beautiful","register":"neutral","contextualMeaning":"very","situations":["complimenting someone's appearance","describing a painting","reacting to a view"],"nearSynonyms":[],"exampleSentences":[{"text":"သူမက လှတယ်။","translation":"She is beautiful."}]}]}""",
                ),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        val sentence = ai.dissectSentence(
            StudyDissectGenerationRequest(
                text = "သင့်အပြုံးက ရယ်စရာကောင်းလှတယ်",
                sentenceText = "သင့်အပြုံးက ရယ်စရာကောင်းလှတယ်",
                tokens = listOf("လှ"),
                textLanguageTag = "my",
                languageTag = "en",
            ),
        )

        assertContains(requestBodies.single(), "same contextual meaning")
        assertContains(requestBodies.single(), "statement/declarative")
        assertContains(requestBodies.single(), "question/interrogative")
        assertContains(requestBodies.single(), "command/imperative")
        assertContains(requestBodies.single(), "exclamation/exclamatory")
        assertContains(requestBodies.single(), "minor/fragment")
        assertEquals(3, sentence.tokens.single().situations.size)
        client.close()
    }

    @Test
    fun `study Q&A and inspection prompts request brief safe answers and exact word alignment`() = runBlocking {
        val requestBodies = mutableListOf<String>()
        val replies = ArrayDeque(
            listOf(
                """{"answer":"It describes a friendly greeting."}""",
                """{"translation":"Bonjour.","sentences":[{"sourceText":"Hello.","translatedText":"Bonjour.","sourceTokens":[{"text":"Hello","mappingId":"1"},{"text":"."}],"translatedTokens":[{"text":"Bonjour","mappingId":"1"},{"text":"."}]}]}""",
            ),
        )
        val engine = MockEngine { request ->
            requestBodies += (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            respond(
                content = qwenChatResponse(replies.removeFirst()),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        assertEquals(
            "It describes a friendly greeting.",
            ai.answerStudyQa(StudyQaRequest("Hello.", "en", "en", "What is it?")),
        )
        val inspection = ai.inspectStudyTranslation(
            apap.oneverandah.api.StudyInspectionRequest("Hello.", "en", "fr", listOf("Hello.")),
        )

        assertEquals("Bonjour.", inspection.translation)
        assertEquals("1", inspection.sentences.single().sourceTokens.first().mappingId)
        assertEquals("1", inspection.sentences.single().translatedTokens.first().mappingId)
        assertContains(requestBodies.first(), "super short")
        assertContains(requestBodies.last(), "concatenating token")
        assertContains(requestBodies.last(), "mappingId")
        client.close()
    }

    @Test
    fun `inspection parser preserves unmatched words without assigning them a mapping`() {
        val inspection = QwenStudyInspectionParser.parse(
            """{"translation":"La bonne journée.","sentences":[{"sourceText":"The good day.","translatedText":"La bonne journée.","sourceTokens":[{"text":"The "},{"text":"good","mappingId":"1"},{"text":" day."}],"translatedTokens":[{"text":"La "},{"text":"bonne","mappingId":"1"},{"text":" journée."}]}]}""",
        )

        assertEquals("The good day.", inspection.sentences.single().sourceText)
        assertEquals("The ", inspection.sentences.single().sourceTokens.first().text)
        assertEquals(null, inspection.sentences.single().sourceTokens.first().mappingId)
        assertEquals("1", inspection.sentences.single().sourceTokens[1].mappingId)
        assertEquals("1", inspection.sentences.single().translatedTokens[1].mappingId)
    }

    @Test
    fun `Describe prompt uses heavy creative pass in target language then translates and aligns`() = runBlocking {
        val requestBodies = mutableListOf<String>()
        val draftPassages = (1..4).joinToString(",") { index ->
            """{"text":"I wake up early, you know, since I slept late—$index."}"""
        }
        val draftResponse = """{"passages":[$draftPassages]}"""
        fun alignResponseFor(index: Int): String = """
            {
              "title":"Morning $index",
              "translation":"Je me lève tôt, tu sais, comme j'ai dormi tard—$index.",
              "sentences":[
                {
                  "targetText":"I wake up early, you know, since I slept late—$index.",
                  "translatedText":"Je me lève tôt, tu sais, comme j'ai dormi tard—$index.",
                  "targetTokens":[{"text":"I ","mappingId":"1"},{"text":"wake up early, you know, since I slept late—$index","mappingId":null},{"text":"."}],
                  "translatedTokens":[{"text":"Je ","mappingId":"1"},{"text":"me lève tôt, tu sais, comme j'ai dormi tard—$index."}]
                }
              ]
            }
        """.trimIndent()
        val engine = MockEngine { request ->
            val rawBody = (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            synchronized(requestBodies) {
                requestBodies += rawBody
            }
            val match = Regex("late—(\\d+)\\.").find(rawBody)
            val payload = if (rawBody.contains("Write four natural, casual, first-person spoken passages")) {
                draftResponse
            } else {
                alignResponseFor(match?.groupValues?.get(1)?.toInt() ?: 1)
            }
            respond(
                content = qwenChatResponse(payload),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        val passages = ai.generateStudyDescribe(
            StudyDescribeRequest(
                text = "I wake.",
                textLanguageTag = "en",
                languageTag = "fr",
                examples = listOf(StudyExampleSentence("I wake early.", "Je me lève tôt.")),
            ),
        )

        assertEquals(5, requestBodies.size)
        val draftBody = requestBodies.first()
        val draftJson = Json.parseToJsonElement(draftBody).jsonObject
        val draftSystem = draftJson["messages"]!!.jsonArray[0].jsonObject["content"]!!.jsonPrimitive.content
        val draftUser = draftJson["messages"]!!.jsonArray[1].jsonObject["content"]!!.jsonPrimitive.content
        val alignBodies = requestBodies.drop(1)
        val alignJson = Json.parseToJsonElement(alignBodies.first()).jsonObject
        val alignSystem = alignJson["messages"]!!.jsonArray[0].jsonObject["content"]!!.jsonPrimitive.content

        assertEquals(4, passages.size)
        assertEquals(listOf("Morning 1", "Morning 2", "Morning 3", "Morning 4"), passages.map { it.title })
        assertEquals("I wake up early, you know, since I slept late—1.", passages.first().text)
        assertEquals("1", passages.first().sentences.single().sourceTokens.first().mappingId)
        assertNull(passages.first().sentences.single().sourceTokens[1].mappingId)
        assertNull(passages.first().sentences.single().sourceTokens[2].mappingId)
        assertEquals("1", passages.first().sentences.single().translatedTokens.first().mappingId)

        assertEquals("qwen4-max", draftJson["model"]?.jsonPrimitive?.content)
        assertEquals("true", draftJson["enable_thinking"]?.jsonPrimitive?.content)
        assertFalse(draftSystem.lines().any { it.startsWith(" ") })
        assertFalse(draftSystem.contains("source", ignoreCase = true))
        assertFalse(draftSystem.contains("French", ignoreCase = true))
        assertFalse(draftSystem.contains("\"translation\""))
        assertFalse(draftSystem.contains("\"sentences\""))
        assertContains(draftSystem, "80%")
        assertContains(draftSystem, "Across the four passages overall")
        assertContains(draftSystem, "first-person")
        assertContains(draftSystem, "distinct everyday situations")
        assertContains(draftSystem, "casual, modern, conversational native speech")
        assertContains(draftSystem, "distinct spoken and literary registers")
        assertContains(draftSystem, "Strictly avoid literary grammar, bookish expressions, stiff clauses")
        assertContains(draftSystem, "connectors, fillers, contractions, softeners, and sentence endings or particles")
        assertContains(draftSystem, "Drop redundant subjects or pronouns when clear from context, where natural in English (en)")
        assertContains(draftSystem, "never insert extra spaces inside words or before attached endings or particles")
        assertContains(draftSystem, "English (en)")
        assertContains(draftSystem, "never a bare array or JSON string")
        assertContains(draftBody, "\"temperature\":0.78")
        assertContains(draftUser, "I wake early.")
        assertContains(draftUser, "I wake.")
        assertTrue(draftUser.trimEnd().endsWith("everyday life."))
        assertFalse(draftBody.contains("Burmese"))
        assertFalse(draftBody.contains("Myanmar"))
        assertFalse(draftBody.contains("Mandalay"))
        assertFalse(draftBody.contains("Singapore"))
        assertFalse(draftBody.contains("Style contrast"))
        assertFalse(draftBody.contains("ကျွန်တော်"))
        assertFalse(draftBody.contains("ညီမလေး"))

        assertFalse(alignSystem.lines().any { it.startsWith(" ") })
        assertFalse(alignSystem.contains("source", ignoreCase = true))
        assertContains(alignSystem, "French (fr)")
        assertContains(alignSystem, "targetText")
        assertContains(alignSystem, "targetTokens")
        assertContains(alignSystem, "Omit \"mappingId\" (or set it to null) for unmapped tokens")
        assertContains(alignSystem, "never drop spaces")
        assertContains(alignSystem, "never a bare array or JSON string")
        alignBodies.forEach { alignBody ->
            val alignBodyJson = Json.parseToJsonElement(alignBody).jsonObject
            assertEquals("qwen4-max", alignBodyJson["model"]?.jsonPrimitive?.content)
            assertEquals("false", alignBodyJson["enable_thinking"]?.jsonPrimitive?.content)
            assertContains(alignBody, "\"temperature\":0.2")
            assertContains(alignBody, "Target-language spoken passage")
        }

        val emptyExamplesBodies = mutableListOf<String>()
        val emptyExamplesAi = DashScopeStudyAiClient(
            qwenConfig(),
            HttpClient(
                MockEngine { request ->
                    val rawBody = (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
                    synchronized(emptyExamplesBodies) {
                        emptyExamplesBodies += rawBody
                    }
                    val match = Regex("late—(\\d+)\\.").find(rawBody)
                    val payload = if (rawBody.contains("Write four natural, casual, first-person spoken passages")) {
                        draftResponse
                    } else {
                        alignResponseFor(match?.groupValues?.get(1)?.toInt() ?: 1)
                    }
                    respond(
                        content = qwenChatResponse(payload),
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json"),
                    )
                },
            ),
        )
        emptyExamplesAi.generateStudyDescribe(
            StudyDescribeRequest(
                text = "I wake.",
                textLanguageTag = "en",
                languageTag = "fr",
                examples = emptyList(),
            ),
        )
        assertFalse(emptyExamplesBodies.first().contains("Lesson example sentences"))
        client.close()
    }

    @Test
    fun `Describe alignment retries once per passage if sentences omit passage words`() = runBlocking {
        var draftCalls = 0
        val alignAttempts = IntArray(4)
        val draftResponse = """
            {"passages":[
              {"text":"One first. One second."},
              {"text":"Two only."},
              {"text":"Three only."},
              {"text":"Four only."}
            ]}
        """.trimIndent()
        val engine = MockEngine { request ->
            val rawBody = (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            val payload = if (rawBody.contains("Write four natural, casual, first-person spoken passages")) {
                draftCalls += 1
                draftResponse
            } else {
                val passageNumber = when {
                    rawBody.contains("One first.") -> 1
                    rawBody.contains("Two only.") -> 2
                    rawBody.contains("Three only.") -> 3
                    else -> 4
                }
                val attempt = synchronized(alignAttempts) { ++alignAttempts[passageNumber - 1] }
                if (passageNumber == 1 && attempt == 1) {
                    """{"title":"One","translation":"Un premier. Un deuxième.","sentences":[{"targetText":"One first.","translatedText":"Un premier."}]}"""
                } else if (passageNumber == 1) {
                    """
                        {
                          "title":"One",
                          "translation":"Un premier. Un deuxième.",
                          "sentences":[
                            {"targetText":"One first.","translatedText":"Un premier.","targetTokens":[{"text":"One first."}],"translatedTokens":[{"text":"Un premier."}]},
                            {"targetText":"One second.","translatedText":"Un deuxième.","targetTokens":[{"text":"One second."}],"translatedTokens":[{"text":"Un deuxième."}]}
                          ]
                        }
                    """.trimIndent()
                } else {
                    val word = listOf("Two", "Three", "Four")[passageNumber - 2]
                    """{"title":"$word","translation":"$word seul.","sentences":[{"targetText":"$word only.","translatedText":"$word seul."}]}"""
                }
            }
            respond(
                content = qwenChatResponse(payload),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        val passages = ai.generateStudyDescribe(
            StudyDescribeRequest(text = "One.", textLanguageTag = "en", languageTag = "fr"),
        )

        assertEquals(1, draftCalls)
        assertEquals(2, alignAttempts[0])
        assertEquals(2, passages.first().sentences.size)
        assertEquals("One second.", passages.first().sentences[1].sourceText)
        client.close()
    }

    @Test
    fun `Describe parser recovers dropped token whitespace and handles null or legacy keys`() {
        val parsed = QwenStudyDescribeParser.parse(
            """
            {
              "passages": [
                {
                  "title": "Morning",
                  "text": "I wake.",
                  "translation": "Je me lève.",
                  "sentences": [
                    {
                      "targetText": "I wake.",
                      "translatedText": "Je me lève.",
                      "targetTokens": [
                        {"text": "I", "mappingId": "1"},
                        {"text": "wake", "mappingId": ""},
                        {"text": "."}
                      ],
                      "translatedTokens": [
                        {"text": "Je", "mappingId": "1"},
                        {"text": "me", "mappingId": null},
                        {"text": "lève."}
                      ]
                    }
                  ]
                },
                {
                  "title": "Evening",
                  "text": "I sleep.",
                  "translation": "Je dors.",
                  "sentences": [
                    {
                      "sourceText": "I sleep.",
                      "translatedText": "Je dors.",
                      "sourceTokens": [
                        {"text": "I", "mappingId": "1"},
                        {"text": "walk."}
                      ],
                      "translatedTokens": [
                        {"text": "Je ", "mappingId": "1"},
                        {"text": "dors."}
                      ]
                    }
                  ]
                }
              ]
            }
            """.trimIndent(),
        )

        val firstSentence = parsed[0].sentences.single()
        assertEquals(listOf("I", " ", "wake", "."), firstSentence.sourceTokens.map { it.text })
        assertEquals("I wake.", firstSentence.sourceTokens.joinToString("") { it.text })
        assertEquals("1", firstSentence.sourceTokens[0].mappingId)
        assertNull(firstSentence.sourceTokens[1].mappingId)
        assertNull(firstSentence.sourceTokens[2].mappingId)
        assertEquals(listOf("Je", " ", "me", " ", "lève."), firstSentence.translatedTokens.map { it.text })
        assertEquals("1", firstSentence.translatedTokens[0].mappingId)

        val mismatchedSentence = parsed[1].sentences.single()
        assertEquals(listOf("I sleep."), mismatchedSentence.sourceTokens.map { it.text })
        assertNull(mismatchedSentence.sourceTokens.single().mappingId)
        assertNull(mismatchedSentence.translatedTokens.first().mappingId)

        assertFailsWith<IllegalArgumentException> {
            QwenStudyDescribeParser.parseDrafts(
                """{"passages":[{"text":"A."},{"text":""},{"text":"C."},{"text":"D."}]}""",
            )
        }
        assertFailsWith<IllegalArgumentException> {
            QwenStudyDescribeParser.parseAlignedPassage(
                "First sentence. Second sentence.",
                """{"title":"One","translation":"Première. Deuxième.","sentences":[{"targetText":"First sentence.","translatedText":"Première."}]}""",
            )
        }
    }

    @Test
    fun `Describe parser accepts wrapped JSON strings arrays and prose and shows previews on invalid input`() {
        val alignedJson = """
            {
              "title":"Morning",
              "translation":"Je me lève.",
              "sentences":[
                {
                  "targetText":"I wake.",
                  "translatedText":"Je me lève.",
                  "targetTokens":[{"text":"I ","mappingId":"1"},{"text":"wake."}],
                  "translatedTokens":[{"text":"Je ","mappingId":"1"},{"text":"me lève."}]
                }
              ]
            }
        """.trimIndent()

        listOf(
            alignedJson,
            Json.encodeToString(alignedJson),
            Json.encodeToString("```json\n$alignedJson\n```"),
            "[$alignedJson]",
            """{"passage":$alignedJson}""",
            """{"passages":[$alignedJson]}""",
            """[Note] Here is the alignment:
                ```json
                $alignedJson
                ```""".trimIndent(),
        ).forEach { payload ->
            val parsed = QwenStudyDescribeParser.parseAlignedPassage("I wake.", payload)
            assertEquals("Morning", parsed.title, payload)
            assertEquals("Je me lève.", parsed.translation, payload)
            assertEquals("1", parsed.sentences.single().sourceTokens.first().mappingId, payload)
        }

        val sentenceArray = """
            [
              {"targetText":"I went home.","translatedText":"Je suis rentré."},
              {"targetText":"I felt tired.","translatedText":"J'étais fatigué."}
            ]
        """.trimIndent()
        val parsedSentenceArray = QwenStudyDescribeParser.parseAlignedPassage(
            "I went home. I felt tired.",
            sentenceArray,
        )
        assertEquals("Je suis rentré. J'étais fatigué.", parsedSentenceArray.translation)
        assertEquals("Je suis rentré.", parsedSentenceArray.title)
        assertEquals(2, parsedSentenceArray.sentences.size)

        val draftsJson = """{"passages":[{"text":"One."},{"text":"Two."},{"text":"Three."},{"text":"Four."}]}"""
        listOf(
            draftsJson,
            Json.encodeToString(draftsJson),
            """[{"text":"One."},{"text":"Two."},{"text":"Three."},{"text":"Four."}]""",
            """Here are the drafts:
                ```json
                [{"text":"One."},{"text":"Two."},{"text":"Three."},{"text":"Four."}]
                ```""".trimIndent(),
        ).forEach { payload ->
            assertEquals(listOf("One.", "Two.", "Three.", "Four."), QwenStudyDescribeParser.parseDrafts(payload), payload)
        }

        val arrayError = assertFailsWith<IllegalArgumentException> {
            QwenStudyDescribeParser.parseAlignedPassage("I wake.", """["not an alignment"]""")
        }
        assertContains(arrayError.message.orEmpty(), "root must be a JSON object")
        assertContains(arrayError.message.orEmpty(), "not an alignment")

        val nullError = assertFailsWith<IllegalArgumentException> {
            QwenStudyDescribeParser.parseAlignedPassage("I wake.", "null")
        }
        assertContains(nullError.message.orEmpty(), "null")

        val textError = assertFailsWith<IllegalArgumentException> {
            QwenStudyDescribeParser.parseAlignedPassage("I wake.", "not JSON from qwen")
        }
        assertContains(textError.message.orEmpty(), "not JSON from qwen")
    }

    @Test
    fun `Describe alignment retries on null DashScope content and non-object roots up to three attempts`() = runBlocking {
        val alignAttempts = IntArray(4)
        val draftResponse = """
            {"passages":[
              {"text":"One only."},
              {"text":"Two only."},
              {"text":"Three only."},
              {"text":"Four only."}
            ]}
        """.trimIndent()
        val engine = MockEngine { request ->
            val rawBody = (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            if (rawBody.contains("Write four natural, casual, first-person spoken passages")) {
                respond(
                    content = qwenChatResponse(draftResponse),
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
            } else {
                val passageNumber = when {
                    rawBody.contains("One only.") -> 1
                    rawBody.contains("Two only.") -> 2
                    rawBody.contains("Three only.") -> 3
                    else -> 4
                }
                val attempt = synchronized(alignAttempts) { ++alignAttempts[passageNumber - 1] }
                val body = when {
                    passageNumber == 1 && attempt == 1 -> """{"choices":[{"message":{"content":null}}]}"""
                    passageNumber == 1 && attempt == 2 -> qwenChatResponse("""["invalid"]""")
                    else -> {
                        val word = listOf("One", "Two", "Three", "Four")[passageNumber - 1]
                        qwenChatResponse(
                            Json.encodeToString(
                                """{"title":"$word","translation":"$word seul.","sentences":[{"targetText":"$word only.","translatedText":"$word seul."}]}""",
                            ),
                        )
                    }
                }
                respond(
                    content = body,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
            }
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        val passages = ai.generateStudyDescribe(
            StudyDescribeRequest(text = "One.", textLanguageTag = "en", languageTag = "fr"),
        )

        assertEquals(3, alignAttempts[0])
        assertEquals(listOf("One", "Two", "Three", "Four"), passages.map { it.title })
        client.close()
    }

    @Test
    fun `Groups parser supports universal and language-specific keys emojis fences and empty sets`() {
        val raw = """
            ```json
            {
              "groupings": [
                {
                  "group_name": "Relative Days",
                  "category": "Ordered Sequences & Scales",
                  "is_ordered": true,
                  "items": [
                    { "burmese": "မနေ့က", "gloss": "yesterday", "emoji": "⏪📅", "in_source_text": false },
                    { "text": "ဒီနေ့", "gloss": "today", "emoji": "☀️📍", "in_session": true },
                    { "text": "မနက်ဖြန်", "gloss": "tomorrow", "in_session": true }
                  ],
                  "usage_note": "Spoken Burmese uses ဒီနေ့ for today."
                },
                {
                  "group_name": "Direction Pair",
                  "category": "Opposites, Converse Pairs & Spatial Systems",
                  "is_ordered": false,
                  "items": [
                    { "text": "ဘယ်", "gloss": "left", "emoji": "⬅️", "in_session": true },
                    { "text": "ညာ", "gloss": "right", "emoji": "➡️", "in_session": false }
                  ],
                  "usage_note": "null"
                }
              ]
            }
            ```
        """.trimIndent()

        val parsed = QwenStudyGroupsParser.parse(raw)
        assertEquals(2, parsed.size)
        assertEquals("Relative Days", parsed[0].name)
        assertEquals(true, parsed[0].isOrdered)
        assertEquals("Spoken Burmese uses ဒီနေ့ for today.", parsed[0].usageNote)
        assertEquals(
            listOf(
                StudyWordGroupItem("မနေ့က", "yesterday", "⏪📅", inSession = false),
                StudyWordGroupItem("ဒီနေ့", "today", "☀️📍", inSession = true),
                StudyWordGroupItem("မနက်ဖြန်", "tomorrow", "🔹", inSession = true),
            ),
            parsed[0].items,
        )
        assertNull(parsed[1].usageNote)
        assertEquals(false, parsed[1].isOrdered)

        assertEquals(emptyList(), QwenStudyGroupsParser.parse("""{"groupings":[]}"""))
        assertFailsWith<IllegalArgumentException> {
            QwenStudyGroupsParser.parse("""{"unexpected":true}""")
        }
        assertFailsWith<IllegalArgumentException> {
            QwenStudyGroupsParser.parse("not valid json")
        }
    }

    @Test
    fun `generateStudyGroups sends study text and word examples with language-agnostic prompt`() = runBlocking {
        val requestBodies = mutableListOf<String>()
        val models = mutableListOf<String>()
        val engine = MockEngine { request ->
            val body = (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            requestBodies += body
            models += Json.parseToJsonElement(body).jsonObject["model"]?.jsonPrimitive?.content.orEmpty()
            respond(
                content = qwenChatResponse(
                    """{"groupings":[{"group_name":"Relative Days","category":"Ordered Sequences & Scales","is_ordered":true,"items":[{"text":"きのう","gloss":"yesterday","emoji":"⏪","in_session":false},{"text":"きょう","gloss":"today","emoji":"☀️","in_session":true},{"text":"あした","gloss":"tomorrow","emoji":"🌅","in_session":true}],"usage_note":null}]}""",
                ),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val config = qwenConfig().copy(chatHeavyModel = "qwen-heavy-groups")
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(config, client)

        val groups = ai.generateStudyGroups(
            StudyGroupsRequest(
                text = "きょうは忙しい。",
                textLanguageTag = "ja",
                languageTag = "vi",
                examples = listOf(StudyExampleSentence("あした会いましょう。", "Hẹn gặp ngày mai.")),
            ),
        )

        assertEquals(listOf("qwen-heavy-groups"), models)
        val sentBody = requestBodies.single()
        assertContains(sentBody, "Japanese linguistics expert")
        assertContains(sentBody, "Vietnamese")
        assertContains(sentBody, "きょうは忙しい。")
        assertContains(sentBody, "あした会いましょう。")
        assertEquals(1, groups.size)
        assertEquals("Relative Days", groups.single().name)
        assertEquals(listOf(false, true, true), groups.single().items.map { it.inSession })
        client.close()
    }

    @Test
    fun `Structures parser skips simple patterns accepts empty results and keeps five variations`() {
        val variations = (1..6).joinToString(",") { index ->
            """{"text":"句子$index。","pronunciation":"reading $index","translation":"Phrase $index."}"""
        }
        val parsed = QwenStudyStructuresParser.parse(
            """{"structures":[
                {"pattern":"[Verb] + ます","examplesFromText":[{"text":"走ります。","translation":"I run."}],"explanation":"Simple ending.","variations":[]},
                {"pattern":"[Subject] + [Object] + [Verb]","examplesFromText":[{"text":"彼は本を読む。","translation":"He reads a book."}],"explanation":"The subject acts on an object with a verb.","variations":[$variations]}
            ]}""",
        )

        assertEquals(1, parsed.size)
        assertEquals("[Subject] + [Object] + [Verb]", parsed.single().pattern)
        assertEquals(listOf("彼は本を読む。"), parsed.single().examplesFromText.map { it.text })
        assertEquals(5, parsed.single().variations.size)
        assertEquals(List(5) { "" }, parsed.single().variations.map { it.pronunciation })
        assertEquals(emptyList(), QwenStudyStructuresParser.parse("""{"structures":[]}"""))
        assertFailsWith<IllegalArgumentException> {
            QwenStudyStructuresParser.parse("""{"unexpected":true}""")
        }
    }

    @Test
    fun `generateStudyStructures sends text and language-neutral prompt`() = runBlocking {
        val requestBodies = mutableListOf<String>()
        val variations = (1..5).joinToString(",") { index ->
            """{"text":"彼は本を読みます$index。","pronunciation":"hon o yomimasu $index","translation":"Il lit le livre $index."}"""
        }
        val engine = MockEngine { request ->
            requestBodies += (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            respond(
                content = qwenChatResponse(
                    """{"structures":[{"pattern":"[Subject] + [Object] + [Verb]","examplesFromText":[{"text":"彼は本を読む。","translation":"Il lit un livre."}],"explanation":"Le sujet agit sur un objet avec un verbe.","variations":[$variations]}]}""",
                ),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        val structures = ai.generateStudyStructures(
            StudyStructuresRequest(
                text = "彼は本を読む。",
                textLanguageTag = "ja",
                languageTag = "fr",
            ),
        )

        val body = requestBodies.single()
        assertContains(body, "Japanese")
        assertContains(body, "French")
        assertContains(body, "彼は本を読む。")
        assertContains(body, "do not assume any particular language pair")
        assertFalse(body.contains("pronunciation"))
        assertFalse(body.contains("Burmese linguistics expert"))
        assertEquals(1, structures.size)
        assertEquals(5, structures.single().variations.size)
        client.close()
    }

    @Test
    fun `example sentence dissection returns ordered contextual word glosses`() = runBlocking {
        val requestBodies = mutableListOf<String>()
        val engine = MockEngine { request ->
            requestBodies += (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            respond(
                content = qwenChatResponse(
                    """{"sentences":[{"text":"သူမက လှတယ်။","tokens":[{"text":"သူမ","translation":"she","contextualMeaning":"she"},{"text":"က","translation":"subject marker","contextualMeaning":"marks the subject"},{"text":"လှ","translation":"very","contextualMeaning":"very"},{"text":"တယ်","translation":"is","contextualMeaning":"statement ending"}]}]}""",
                ),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        val examples = ai.dissectExampleSentences(
            StudyExampleDissectGenerationRequest(
                word = "လှ",
                contextualMeaning = "very",
                exampleSentences = listOf(StudyExampleSentence("သူမက လှတယ်။", "She is beautiful.")),
                textLanguageTag = "my",
                languageTag = "en",
            ),
        )

        assertEquals(
            listOf(
                StudyExampleSentence(
                    text = "သူမက လှတယ်။",
                    translation = "She is beautiful.",
                    tokens = listOf(
                        StudyExampleToken("သူမ", "she", "she"),
                        StudyExampleToken("က", "subject marker", "marks the subject"),
                        StudyExampleToken("လှ", "very", "very"),
                        StudyExampleToken("တယ်", "is", "statement ending"),
                    ),
                ),
            ),
            examples,
        )
        assertContains(requestBodies.single(), "same sense")
        client.close()
    }

    @Test
    fun `study translation parses text and includes source and target languages in the prompt`() = runBlocking {
        val requestBodies = mutableListOf<String>()
        val engine = MockEngine { request ->
            requestBodies += (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            respond(
                content = qwenChatResponse("""{"text":"Bonjour."}"""),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        val translated = ai.translateStudyText(
            StudyTranslateRequest(
                text = "Hello.",
                targetLanguageTag = "fr",
                sourceLanguageTag = "en",
            ),
        )

        assertEquals("Bonjour.", translated)
        assertContains(requestBodies.single(), "Translate the supplied lesson passage")
        assertContains(requestBodies.single(), "French (language tag: fr)")
        assertContains(requestBodies.single(), "English (tag: en)")
        client.close()
    }

    @Test
    fun `study skeleton and dissect use the heavy chat model`() = runBlocking {
        val models = mutableListOf<String>()
        val requestBodies = mutableListOf<String>()
        val engine = MockEngine { request ->
            val body = (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            requestBodies += body
            models += Json.parseToJsonElement(body).jsonObject["model"]?.jsonPrimitive?.content.orEmpty()
            val content = when (models.size) {
                1 -> """{"textLanguageTag":"vi","sentences":[{"text":"Xin chào.","tokens":[{"text":"Xin chào","status":"PENDING"},{"text":".","status":"PLAIN"}]}]}"""
                else -> """{"sentenceText":"Xin chào.","tokens":[{"text":"Xin chào","literalMeaning":"Hello","register":"neutral","contextualMeaning":"Greeting","nearSynonyms":[{"text":"chào","translation":"hello","difference":"more casual than the target greeting"}],"exampleSentences":[{"text":"Xin chào bạn.","translation":"Hello friend."},{"text":"Chào buổi sáng.","translation":"Good morning."},{"text":"Xin chào mọi người.","translation":"Hello everyone."}]},{"text":".","literalMeaning":"","register":"","contextualMeaning":"","nearSynonyms":[],"exampleSentences":[]}]}"""
            }
            respond(
                content = qwenChatResponse(content),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        ai.generateSkeleton(StudyGenerationRequest(text = "Xin chào.", languageTag = "en"))
        val dissected = ai.dissectSentence(
            StudyDissectGenerationRequest(
                text = "Xin chào.",
                sentenceText = "Xin chào.",
                tokens = listOf("Xin chào", "."),
                textLanguageTag = "vi",
                languageTag = "en",
            ),
        )

        assertEquals(listOf("qwen4-max", "qwen4-max"), models)
        assertEquals(
            listOf(StudyNearSynonym("chào", "hello", "more casual than the target greeting")),
            dissected.tokens.first().nearSynonyms,
        )
        assertEquals(
            listOf(null, null),
            requestBodies.map { Json.parseToJsonElement(it).jsonObject["enable_thinking"]?.jsonPrimitive?.content },
        )
        assertContains(requestBodies.last(), "Explain how each differs from the target token")
        assertContains(requestBodies.last(), "must be non-empty")
        client.close()
    }

    @Test
    fun `study intent generation uses the flash chat model`() = runBlocking {
        val models = mutableListOf<String>()
        val engine = MockEngine { request ->
            val body = (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            models += Json.parseToJsonElement(body).jsonObject["model"]?.jsonPrimitive?.content.orEmpty()
            respond(
                content = qwenChatResponse("""{"text":"Anh thích em."}"""),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        val composed = ai.generateStudyIntent(
            StudyGenerationRequest(
                text = "sentences about talking about relationships in Vietnamese",
                languageTag = "en",
            ),
        )

        assertEquals("Anh thích em.", composed)
        assertEquals(listOf("qwen3.8-flash"), models)
        client.close()
    }

    @Test
    fun `study session name generation returns a learner-facing title`() = runBlocking {
        var requestBody = ""
        val engine = MockEngine { request ->
            requestBody = (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            respond(
                content = qwenChatResponse("""{"name":"Ordering food politely"}"""),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        val name = ai.generateStudySessionName("Ordering food in Vietnamese", "en")

        assertEquals("Ordering food politely", name)
        assertContains(requestBody, "what the learner will know how to say")
        assertContains(requestBody, "English")
        client.close()
    }

    @Test
    fun `study intent retries when the model connection closes before any data`() = runBlocking {
        var calls = 0
        val engine = MockEngine {
            calls += 1
            if (calls == 1) {
                throw EOFException("Not enough data available")
            }
            respond(
                content = qwenChatResponse("""{"text":"Anh thích em."}"""),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        val composed = ai.generateStudyIntent(
            StudyGenerationRequest(
                text = "sentences about talking about relationships in Vietnamese",
                languageTag = "en",
            ),
        )

        assertEquals("Anh thích em.", composed)
        assertEquals(2, calls)
        client.close()
    }

    @Test
    fun `study intent does not retry a model error response`() = runBlocking {
        var calls = 0
        val engine = MockEngine {
            calls += 1
            respond(
                content = """{"error":"bad request"}""",
                status = HttpStatusCode.BadRequest,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        assertFailsWith<QwenChatException> {
            ai.generateStudyIntent(
                StudyGenerationRequest(text = "Xin chào.", languageTag = "en"),
            )
        }
        assertEquals(1, calls)
        client.close()
    }

    @Test
    fun `study text extraction uses the flash chat model`() = runBlocking {
        val models = mutableListOf<String>()
        val engine = MockEngine { request ->
            val body = (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            models += Json.parseToJsonElement(body).jsonObject["model"]?.jsonPrimitive?.content.orEmpty()
            respond(
                content = qwenChatResponse("""{"text":"¿Cómo estás?"}"""),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        val extracted = ai.extractStudyText(
            StudyGenerationRequest(
                text = "A natural greeting is ¿Cómo estás? when you meet someone.",
                languageTag = "en",
            ),
        )

        assertEquals("¿Cómo estás?", extracted)
        assertEquals(listOf("qwen3.8-flash"), models)
        client.close()
    }

    @Test
    fun `lighter study tasks use the default flash chat model`() = runBlocking {
        val models = mutableListOf<String>()
        val requestBodies = mutableListOf<String>()
        val engine = MockEngine { request ->
            val body = (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            requestBodies += body
            models += Json.parseToJsonElement(body).jsonObject["model"]?.jsonPrimitive?.content.orEmpty()
            val content = when (models.size) {
                1 -> """{"natural":true,"summary":"Natural usage."}"""
                2 -> """{"characters":[{"id":"main","name":"Lan","role":"main","description":"Young woman in linen"}]}"""
                3 -> """{"scenarios":[{"description":"A neighbor greets you.","openingLine":"Xin chào!"},{"description":"A vendor offers fruit.","openingLine":null},{"description":"A classmate asks a question.","openingLine":"Bạn rảnh không?"},{"description":"Someone waves from across the courtyard.","openingLine":null}]}"""
                4 -> """{"description":"They smile.","reply":"Thật sao?"}"""
                5 -> """{"feedback":"Add the missing word."}"""
                6 -> """{"correct":true,"feedback":""}"""
                else -> """{"sentences":[{"text":"Xin chào.","translation":"Hello."},{"text":"Tạm biệt.","translation":"Goodbye."},{"text":"Cảm ơn.","translation":"Thank you."},{"text":"Không sao.","translation":"No problem."},{"text":"Hẹn gặp lại.","translation":"See you later."},{"text":"Bạn khỏe không?","translation":"How are you?"},{"text":"Tôi ổn.","translation":"I am fine."},{"text":"Đi thôi.","translation":"Let's go."},{"text":"Chờ một chút.","translation":"Wait a moment."},{"text":"Được rồi.","translation":"Alright."}]}"""
            }
            respond(
                content = qwenChatResponse(content),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        ai.evaluateWordUsage(
            StudyWordPlaygroundGenerationRequest(
                word = "chào",
                sentence = "Xin chào.",
                textLanguageTag = "vi",
                languageTag = "en",
            ),
        )
        ai.designStoryCharacters(
            StudyCharactersGenerationRequest(text = "Xin chào.", textLanguageTag = "vi"),
        )
        ai.generatePlayScenarios(
            StudyPlayScenariosGenerationRequest(
                text = "Xin chào.",
                textLanguageTag = "vi",
                languageTag = "en",
                characters = emptyList(),
            ),
        )
        ai.generatePlayTurn(
            StudyPlayTurnGenerationRequest(
                text = "Xin chào.",
                textLanguageTag = "vi",
                languageTag = "en",
                scenarioDescription = "A neighbor greets you.",
                characters = emptyList(),
                history = emptyList(),
                userMessage = "Chào bạn!",
            ),
        )
        ai.evaluateWriteAttempt(
            StudyWriteCheckGenerationRequest(
                expected = "Xin chào.",
                attempt = "Xin chao.",
                textLanguageTag = "vi",
                languageTag = "en",
            ),
        )
        ai.evaluateExpressAttempt(
            StudyExpressCheckGenerationRequest(
                meaning = "Hello.",
                attempt = "Xin chào.",
                textLanguageTag = "vi",
                languageTag = "en",
                referenceText = "Xin chào.",
            ),
        )
        ai.generateExpressSentences(
            StudyExpressGenerateGenerationRequest(
                text = "Xin chào.",
                textLanguageTag = "vi",
                languageTag = "en",
                vocabulary = listOf("chào"),
            ),
        )

        assertEquals(
            listOf(
                "qwen3.8-flash",
                "qwen3.8-flash",
                "qwen3.8-flash",
                "qwen3.8-flash",
                "qwen3.8-flash",
                "qwen3.8-flash",
                "qwen3.8-flash",
            ),
            models,
        )
        assertEquals(
            List(models.size) { "false" },
            requestBodies.map { Json.parseToJsonElement(it).jsonObject["enable_thinking"]?.jsonPrimitive?.content },
        )
        assertContains(requestBodies[2], "spoken text ONLY in the study/source language Vietnamese (vi)")
        assertContains(requestBodies[2], "Never write an opening line in English (en) unless English is also the study language")
        assertContains(requestBodies[3], "reply MUST be written ONLY in the study/source language Vietnamese (vi)")
        assertContains(requestBodies[3], "Never write the reply in English (en) unless English is also the study language")
        client.close()
    }

    @Test
    fun `play prompts identify Burmese as the study language`() = runBlocking {
        val bodies = mutableListOf<String>()
        val engine = MockEngine { request ->
            bodies += (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            val content = if (bodies.size == 1) {
                """{"scenarios":[{"description":"A neighbor greets you.","openingLine":"မင်္ဂလာပါ။"},{"description":"A vendor offers fruit.","openingLine":null},{"description":"A classmate asks a question.","openingLine":"နေကောင်းလား။"},{"description":"Someone waves from across the courtyard.","openingLine":null}]}"""
            } else {
                """{"description":"They smile.","reply":"နေကောင်းလား။"}"""
            }
            respond(
                content = qwenChatResponse(content),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        ai.generatePlayScenarios(
            StudyPlayScenariosGenerationRequest(
                text = "မင်္ဂလာပါ။",
                textLanguageTag = "my",
                languageTag = "en",
                characters = emptyList(),
            ),
        )
        ai.generatePlayTurn(
            StudyPlayTurnGenerationRequest(
                text = "မင်္ဂလာပါ။",
                textLanguageTag = "my",
                languageTag = "en",
                scenarioDescription = "A neighbor greets you.",
                characters = emptyList(),
                history = emptyList(),
                userMessage = "Hello!",
            ),
        )

        assertContains(bodies[0], "spoken text ONLY in the study/source language Burmese (my)")
        assertContains(bodies[0], "Never write an opening line in English (en) unless English is also the study language")
        assertContains(bodies[1], "reply MUST be written ONLY in the study/source language Burmese (my)")
        assertContains(bodies[1], "Never write the reply in English (en) unless English is also the study language")
        client.close()
    }

    @Test
    fun `intended scene design uses the flash chat model`() = runBlocking {
        val models = mutableListOf<String>()
        val bodies = mutableListOf<String>()
        val engine = MockEngine { request ->
            val body = (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            bodies += body
            models += Json.parseToJsonElement(body).jsonObject["model"]?.jsonPrimitive?.content.orEmpty()
            respond(
                content = qwenChatResponse(
                    """{"scene":"A young woman smiles from a sunlit doorway, cinematic medium shot."}""",
                ),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        val scene = ai.designIntendedScene(
            StudySceneGenerationRequest(
                sentence = "Lan mỉm cười.",
                fullText = "Lan mỉm cười. Minh vẫy tay.",
                sentenceIndex = 0,
                sentenceCount = 2,
                scenarioDescription = "A neighbor greets you.",
                spokenLine = "Xin chào!",
                natural = false,
            ),
        )

        assertEquals("A young woman smiles from a sunlit doorway, cinematic medium shot.", scene)
        assertEquals(listOf("qwen3.8-flash"), models)
        assertContains(bodies.single(), "Play scenario setup to interpret visually")
        assertContains(bodies.single(), "A neighbor greets you.")
        assertContains(bodies.single(), "Spoken line for emotional context only")
        assertContains(bodies.single(), "The learner's usage was judged unnatural")
        client.close()
    }

    @Test
    fun `intended scene parser accepts aliases and fences`() {
        val scene = QwenStudySceneParser.parse(
            """
            ```json
            {"description":"A neighbor waves from a courtyard in warm evening light."}
            ```
            """.trimIndent(),
        )
        assertEquals("A neighbor waves from a courtyard in warm evening light.", scene)
    }

    @Test
    fun `study exam scene parser accepts a three beat script`() {
        val scene = QwenStudyExamSceneParser.parse(
            """
            ```json
            {
              "id":"market-scene",
              "setting":"At the neighborhood market.",
              "beats":[
                {"id":"listen-1","kind":"LISTEN","speakerId":"main","speakerName":"Lan","line":"Xin chào.","prompt":"What did Lan mean?","expectedMeaning":"A greeting.","sourceSentence":"Xin chào."},
                {"id":"speak-1","kind":"SPEAK","speakerId":"main","speakerName":"Lan","prompt":"Greet Lan.","expectedMeaning":"Return the greeting.","sourceSentence":"Xin chào."},
                {"id":"speak-2","kind":"SPEAK","speakerId":"main","speakerName":"Lan","prompt":"Ask if Lan is well.","expectedMeaning":"Ask a polite follow-up.","sourceSentence":"Xin chào."}
              ],
              "overall":5
            }
            ```
            """.trimIndent(),
        )

        assertEquals("market-scene", scene.id)
        assertEquals(3, scene.beats.size)
        assertEquals(listOf(StudyExamBeatKind.LISTEN, StudyExamBeatKind.SPEAK, StudyExamBeatKind.SPEAK), scene.beats.map { it.kind })
        assertEquals("Xin chào.", scene.beats.first().line)
        assertEquals(emptyList(), scene.outline)
    }

    @Test
    fun `study exam plan parser reads setting and outline`() {
        val plan = QwenStudyExamPlanParser.parse(
            """{"id":"tea","setting":"At a tea stall.","outline":["Help Min order tea","Give Min the tea"]}""",
        )

        assertEquals("tea", plan.id)
        assertEquals("At a tea stall.", plan.setting)
        assertEquals(listOf("Help Min order tea", "Give Min the tea"), plan.outline)
    }

    @Test
    fun `study exam scene parser reads a beats-only chunk`() {
        val beats = QwenStudyExamSceneParser.parseBeats(
            """
            {"beats":[
              {"id":"listen-1","kind":"LISTEN","speakerId":"main","speakerName":"Lan","line":"Chào buổi sáng.","prompt":"What did Lan mean?","expectedMeaning":"A greeting.","sourceSentence":"Xin chào."},
              {"id":"speak-1","kind":"SPEAK","speakerId":"main","speakerName":"Lan","prompt":"Greet Lan.","expectedMeaning":"Return the greeting.","sourceSentence":"Xin chào."}
            ]}
            """.trimIndent(),
        )

        assertEquals(2, beats.size)
        assertEquals("Chào buổi sáng.", beats.first().line)
        assertEquals(StudyExamBeatKind.LISTEN, beats.first().kind)
    }

    @Test
    fun `study exam scene parser keeps a beat when the source sentence is omitted`() {
        val scene = QwenStudyExamSceneParser.parse(
            """
            {
              "setting":"At the market.",
              "beats":[
                {"kind":"LISTEN","speakerName":"Lan","line":"Xin chào.","prompt":"What did Lan mean?","expectedMeaning":"A greeting."},
                {"kind":"SPEAK","prompt":"Greet Lan.","meaning":"Return the greeting.","studySentence":"Xin chào."},
                {"kind":"SPEAK","prompt":"Ask if Lan is well.","expectedMeaning":"Ask a follow-up."}
              ]
            }
            """.trimIndent(),
        )

        assertEquals(listOf("", "Xin chào.", ""), scene.beats.map { it.sourceSentence })
        assertEquals("Return the greeting.", scene.beats[1].expectedMeaning)
    }

    @Test
    fun `study exam judgment parser accepts only beat points and feedback`() {
        val judgment = QwenStudyExamJudgmentParser.parse(
            """{"points":2,"feedback":"You understood and responded clearly.","overall":5,"grade":5}""",
        )

        assertEquals(2, judgment.points)
        assertEquals("You understood and responded clearly.", judgment.feedback)
        assertFailsWith<IllegalArgumentException> {
            QwenStudyExamJudgmentParser.parse("""{"points":5,"feedback":"Too high."}""")
        }
    }

    @Test
    fun `study exam prompts constrain the cast languages and situated transcript scores`() = runBlocking {
        val bodies = mutableListOf<String>()
        val engine = MockEngine { request ->
            bodies += (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            val content = examGenerationContent(bodies.size)
                ?: """{"points":2,"feedback":"You responded clearly."}"""
            respond(
                content = qwenChatResponse(content),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        val scene = ai.generateExamScene(
            StudyExamSceneGenerationRequest(
                text = "Xin chào.",
                textLanguageTag = "vi",
                languageTag = "en",
                sentences = listOf(StudySentence(text = "Xin chào.", tokens = emptyList())),
                characters = listOf(StudyStoryCharacter("main", "Lan", "main", "A neighbor.")),
            ),
        )
        val judgment = ai.evaluateExamBeat(
            StudyExamBeatJudgmentRequest(
                setting = scene.setting,
                beat = scene.beats.first(),
                transcript = "Hello.",
                textLanguageTag = "vi",
                languageTag = "en",
            ),
        )

        assertEquals(20, scene.beats.size)
        assertEquals("market-scene", scene.id)
        assertEquals(10, scene.outline.size)
        assertEquals((1..10).map { "Câu $it." }, scene.beats.filter { it.kind == StudyExamBeatKind.LISTEN }.map { it.line })
        assertEquals(2, judgment.points)
        assertEquals(2, bodies.size)
        bodies.forEach { body ->
            assertContains(body, "qwen3.8-flash")
            assertContains(body, "\"enable_thinking\":false")
        }
        assertContains(bodies[0], "Never copy or quote the study sentences")
        assertContains(bodies[0], "Allowed cast only")
        assertContains(bodies[0], "Lan")
        assertContains(bodies[0], "Never paste, quote, or lightly reframe a study sentence")
        assertContains(bodies[0], "EXACTLY 10 rounds")
        assertContains(bodies[0], "EXACTLY 20 beats")
        assertContains(bodies[0], "SPEAK beat must answer or react to the immediately preceding LISTEN beat")
        assertContains(bodies[0], "Never mirror the character's question or turn their statement into the same question back")
        assertContains(bodies[1], "Merely repeating the heard study-language line is not comprehension")
        assertContains(bodies[1], "without responding to the moment")
        client.close()
    }

    @Test
    fun `study exam generation remumbers colliding beat ids`() = runBlocking {
        val bodies = mutableListOf<String>()
        val engine = MockEngine { request ->
            bodies += (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            val content = examSceneJson(reuseFirstIds = true)
            respond(
                content = qwenChatResponse(content),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        val scene = ai.generateExamScene(
            StudyExamSceneGenerationRequest(
                text = "Xin chào.",
                textLanguageTag = "vi",
                languageTag = "en",
                sentences = listOf(StudySentence(text = "Xin chào.", tokens = emptyList())),
                characters = listOf(StudyStoryCharacter("main", "Lan", "main", "A neighbor.")),
            ),
        )

        assertEquals(20, scene.beats.size)
        assertEquals(scene.beats.map { it.id }.distinct().size, scene.beats.size)
        assertEquals((1..10).map { "listen-$it" }, scene.beats.filter { it.kind == StudyExamBeatKind.LISTEN }.map { it.id })
        assertEquals((1..10).map { "speak-$it" }, scene.beats.filter { it.kind == StudyExamBeatKind.SPEAK }.map { it.id })
        client.close()
    }

    @Test
    fun `study exam generation rejects repeated listen lines`() = runBlocking {
        val engine = MockEngine {
            respond(
                content = qwenChatResponse(examSceneJson(repeatListenLines = true)),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        assertFailsWith<IllegalArgumentException> {
            ai.generateExamScene(
                StudyExamSceneGenerationRequest(
                    text = "Xin chào.",
                    textLanguageTag = "vi",
                    languageTag = "en",
                    sentences = listOf(StudySentence(text = "Xin chào.", tokens = emptyList())),
                    characters = listOf(StudyStoryCharacter("main", "Lan", "main", "A neighbor.")),
                ),
            )
        }
        client.close()
    }

    @Test
    fun `study Talk generation uses the regular model and bilingual study materials`() = runBlocking {
        val requestBodies = mutableListOf<String>()
        var requestTimeoutMillis: Long? = null
        val engine = MockEngine { request ->
            requestBodies += (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            requestTimeoutMillis = request.getCapabilityOrNull(HttpTimeoutCapability)?.requestTimeoutMillis
            respond(
                content = qwenChatResponse(talkWorldJson()),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        val world = ai.generateTalkWorld(
            StudyTalkGenerationRequest(
                text = "Xin chào.",
                textLanguageTag = "vi",
                languageTag = "en",
                sentences = listOf(
                    StudySentence(
                        text = "Xin chào.",
                        tokens = listOf(StudyToken(text = "Xin chào", status = StudyTokenStatus.READY)),
                    ),
                ),
                characters = listOf(StudyStoryCharacter("main", "Lan", "main", "A neighbor.")),
            ),
        )

        assertEquals(6, world.scenes.size)
        assertTrue(world.scenes.all { it.turns.size == 3 })
        assertEquals("Xin chào.", world.scenes.first().turns.first().reply)
        assertContains(requestBodies.single(), "qwen3.8-flash")
        assertContains(requestBodies.single(), "\"enable_thinking\":true")
        assertContains(requestBodies.single(), "intention must be first-person self-talk in English")
        assertContains(requestBodies.single(), "every learner reply must include at least one word")
        assertContains(requestBodies.single(), "meaningfully different conversation in every scene")
        assertContains(requestBodies.single(), "never repeat or lightly rephrase another scene's dialogue")
        assertContains(requestBodies.single(), "do not copy any study sentence verbatim")
        assertContains(requestBodies.single(), "A characterLine may be a natural reaction")
        assertContains(requestBodies.single(), "all six locations distinct and visually varied")
        assertContains(requestBodies.single(), "empty scenery directions only")
        assertContains(requestBodies.single(), "never mention people")
        assertContains(requestBodies.single(), "Study vocabulary pool required in learner replies")
        assertContains(requestBodies.single(), "- Xin chào")
        assertContains(requestBodies.single(), "Full source text for theme continuity")
        assertEquals(TALK_WORLD_HTTP_REQUEST_TIMEOUT_MILLIS, requestTimeoutMillis)
        client.close()
    }

    private fun examGenerationContent(callIndex: Int): String? =
        if (callIndex == 1) examSceneJson() else null

    private fun examSceneJson(reuseFirstIds: Boolean = false, repeatListenLines: Boolean = false): String {
        val outline = (1..10).joinToString(",") { "\"Task $it\"" }
        val beats = (1..10).flatMap { round ->
            val idRound = if (reuseFirstIds) 1 else round
            listOf(
                """{"id":"listen-$idRound","kind":"LISTEN","speakerId":"main","speakerName":"Lan","line":"Câu ${if (repeatListenLines) 1 else round}.","prompt":"What did Lan mean?","expectedMeaning":"Meaning $round.","sourceSentence":"Xin chào."}""",
                """{"id":"speak-$idRound","kind":"SPEAK","speakerId":"main","speakerName":"Lan","prompt":"Reply $round.","expectedMeaning":"Reply $round.","sourceSentence":"Xin chào."}""",
            )
        }.joinToString(",")
        return """{"id":"market-scene","setting":"At the neighborhood market.","outline":[$outline],"beats":[$beats]}"""
    }

    private fun talkWorldJson(): String {
        val scenes = (1..6).joinToString(",") { sceneIndex ->
            val turns = (1..3).joinToString(",") { turnIndex ->
                """{"id":"turn-$turnIndex","speakerCharacterId":"main","expressionId":"main-happy","characterLine":"Xin chào.","intention":"I want to say hello.","reply":"Xin chào."}"""
            }
            """{"id":"scene-$sceneIndex","title":"Scene $sceneIndex","description":"A connected neighborhood moment.","turns":[$turns]}"""
        }
        return """{"setting":"A friendly neighborhood.","scenes":[$scenes]}"""
    }

    @Test
    fun `scene vision request attaches background image and uses configured vision model`() = runBlocking {
        var requestBody = ""
        val engine = MockEngine { request ->
            requestBody = (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            respond(
                content = qwenChatResponse(
                    """{"bubbles":[{"sentenceIndex":0,"x":0.2,"y":0.25,"width":0.3,"height":0.16}]}""",
                ),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig().copy(visionModel = "scene-vision"), client)

        val bubbles = ai.generateStudySceneBubbleLayout(
            scene = StudyScene("scene-1", "Cafe", "A warm cafe.", listOf(0)),
            sentences = mapOf(0 to "A cup of tea, please."),
            imageUrl = "https://images.example.test/cafe.png",
        )

        val request = Json.parseToJsonElement(requestBody).jsonObject
        val userContent = request["messages"]!!.jsonArray.last().jsonObject["content"]!!.jsonArray
        assertEquals("scene-vision", request["model"]!!.jsonPrimitive.content)
        assertEquals("image_url", userContent.last().jsonObject["type"]!!.jsonPrimitive.content)
        assertContains(userContent.last().toString(), "https://images.example.test/cafe.png")
        assertEquals(0.2f, bubbles.single().x)
        client.close()
    }

    @Test
    fun `mesh extract prompt puts a verbless label noun in subject and never in time`() = runBlocking {
        val requestBodies = mutableListOf<String>()
        val engine = MockEngine { request ->
            requestBodies += (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            respond(
                content = qwenChatResponse(
                    """{"seed":{"gloss":"Monday.","slots":{"subject":"monday","verb":null},"chunks":[{"text":"Monday","role":"subject","wordId":"monday"},{"text":".","role":"punct"}]},"words":[{"id":"monday","surface":"Monday","gloss":"Monday","role":"subject"}],"realizations":[]}""",
                ),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        val result = ai.extractStudyMesh(
            StudyMeshExtractRequest(
                text = "Monday. Tuesday.",
                textLanguageTag = "en",
                languageTag = "en",
                sentence = "Monday.",
                sentenceIndex = 0,
            ),
        )

        val sentBody = requestBodies.single()
        assertContains(sentBody, "A verbless sentence is a label or a nominal predicate, not an event")
        assertContains(sentBody, "its noun goes in subject with role subject and time stays null")
        assertContains(sentBody, "A time word locates an event in time, so it only exists alongside a verb.")
        assertEquals("", result.seeds.single().slots.verb)
        assertEquals("monday", result.seeds.single().slots.subject)
        assertNull(result.seeds.single().slots.time)
        client.close()
    }

    @Test
    fun `mesh extract prompt makes a modal its own lexeme and keeps negation on the complex`() = runBlocking {
        val requestBodies = mutableListOf<String>()
        val engine = MockEngine { request ->
            requestBodies += (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            respond(
                content = qwenChatResponse(
                    """{"seed":{"gloss":"I must eat rice.","slots":{"subject":"i","verb":"eat","object":"rice","modal":"must"},"chunks":[{"text":"I ","role":"subject","wordId":"i"},{"text":"must ","role":"modal","wordId":"must"},{"text":"eat ","role":"verb","wordId":"eat"},{"text":"rice","role":"object","wordId":"rice"},{"text":".","role":"punct"}]},"words":[{"id":"must","surface":"must","gloss":"must","role":"modal"}],"realizations":[{"template":"must {v}","mood":"present","neg":false,"modal":"must"},{"template":"must not {v}","mood":"present","neg":true,"modal":"must"}]}""",
                ),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        val result = ai.extractStudyMesh(
            StudyMeshExtractRequest(
                text = "I must eat rice.",
                textLanguageTag = "en",
                languageTag = "en",
                sentence = "I must eat rice.",
                sentenceIndex = 0,
            ),
        )

        val sentBody = requestBodies.single()
        assertContains(sentBody, "\\\"modal\\\":\\\"id-or-null\\\"")
        assertContains(sentBody, "is its own words entry with role modal and its own chunk beside the verb")
        assertContains(sentBody, "Name its id in slots.modal; slots.verb stays the main verb.")
        assertContains(sentBody, "Negation attaches to the finite element of that complex, not to the bare main verb.")
        assertEquals("must", result.seeds.single().slots.modal)
        assertEquals("eat", result.seeds.single().slots.verb)
        assertEquals(StudyMeshRole.MODAL, result.words.single().role)
        assertEquals(listOf("must", "must"), result.realizations.map { it.modal })
        client.close()
    }

    @Test
    fun `mesh paradigm and grammar prompts scope modal cells to the whole complex`() = runBlocking {
        val requestBodies = mutableListOf<String>()
        val engine = MockEngine { request ->
            requestBodies += (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            val content = if (requestBodies.last().contains("Declare the verb paradigm")) {
                """{"paradigm":{"realizations":[{"template":"{v}","mood":"present","neg":false},{"template":"do not {v}","mood":"present","neg":true},{"template":"must {v}","mood":"present","neg":false,"modal":"must"},{"template":"must not {v}","mood":"present","neg":true,"modal":"must"}],"glossCells":[{"template":"{v}","mood":"present","neg":false}],"punctuation":"."}}"""
            } else {
                """{"grammar":[{"wordId":"eat","note":"Regular.","realizations":[],"glossCells":[{"template":"eat","mood":"present","neg":false}]}]}"""
            }
            respond(
                content = qwenChatResponse(content),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)
        val must = StudyMeshWord("must", "must", null, "must", StudyMeshRole.MODAL, StudyMeshWordSource.STUDY_TEXT)
        val eat = StudyMeshWord("eat", "eat", null, "eat", StudyMeshRole.VERB, StudyMeshWordSource.STUDY_TEXT)

        ai.generateStudyMeshParadigm(
            StudyMeshParadigmRequest(
                text = "I must eat rice.",
                textLanguageTag = "en",
                languageTag = "en",
                words = listOf(eat, must),
                seeds = listOf(
                    StudyMeshSeed(
                        id = "en-0",
                        raw = "I must eat rice.",
                        gloss = "I must eat rice.",
                        slots = StudyMeshSlots(verb = "eat", modal = "must"),
                    ),
                ),
            ),
        )
        ai.generateStudyMeshGrammar(
            StudyMeshGrammarRequest(
                text = "I must eat rice.",
                textLanguageTag = "en",
                languageTag = "en",
                words = listOf(eat),
                modals = listOf(must),
            ),
        )

        val paradigmBody = requestBodies[0]
        assertContains(paradigmBody, "\\\"modal\\\":null}")
        assertContains(paradigmBody, "A modal cell must contain the modal itself, name its mood")
        assertContains(paradigmBody, "each modal named in the seeds needs its own affirmative AND negative cells")
        assertContains(paradigmBody, "must | I must eat rice.")
        val grammarBody = requestBodies[1]
        assertContains(grammarBody, "Modal lexemes: use these exact ids in modal")
        assertContains(grammarBody, "must | must | must")
        client.close()
    }

    @Test
    fun `mesh clause split prompt demands verbatim reading-order spans and uses the heavy model`() = runBlocking {
        val models = mutableListOf<String>()
        val requestBodies = mutableListOf<String>()
        val engine = MockEngine { request ->
            val body = (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            requestBodies += body
            models += Json.parseToJsonElement(body).jsonObject["model"]?.jsonPrimitive?.content.orEmpty()
            respond(
                content = qwenChatResponse("""{"clauses":["if it rains","I stay home"]}"""),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        val spans = ai.splitStudyMeshClauses(
            StudyMeshExtractRequest(
                text = "if it rains I stay home",
                textLanguageTag = "en",
                languageTag = "en",
                sentence = "if it rains I stay home",
                sentenceIndex = 0,
            ),
        )

        val sentBody = requestBodies.single()
        assertContains(sentBody, "contiguous verbatim spans")
        assertContains(sentBody, "EXACT substring of the sentence, copied character for character in reading order")
        assertContains(sentBody, "Never rewrite, translate, normalize, reorder or add words")
        assertContains(sentBody, "Do NOT split a single clause: a serial-verb chain, an auxiliary chain")
        assertContains(sentBody, "only whitespace, punctuation, symbols and emoji may fall between them")
        assertContains(sentBody, "Give 2 to 6 spans")
        assertContains(sentBody, "if it rains I stay home")
        assertEquals(listOf("qwen4-max"), models)
        assertEquals(listOf("if it rains", "I stay home"), spans)
        client.close()
    }

    @Test
    fun `clause split parser preserves order and repeats and accepts the spans alias`() {
        assertEquals(
            listOf("I eat", "I eat", "rice"),
            QwenStudyMeshParser.parseClauseSplit("""{"clauses":["I eat","I eat","rice"]}"""),
            "repeats and reading order survive: the splitter never dedups",
        )
        assertEquals(
            listOf("first", "second"),
            QwenStudyMeshParser.parseClauseSplit("""{"spans":["  first  ","second"]}"""),
            "trims each span and reads the spans alias",
        )
        assertEquals(
            listOf("kept"),
            QwenStudyMeshParser.parseClauseSplit("""{"clauses":["","  ","kept"]}"""),
            "drops only blank spans",
        )
        assertFailsWith<IllegalArgumentException> {
            QwenStudyMeshParser.parseClauseSplit("""{"words":[]}""")
        }
    }

    @Test
    fun `mesh extract prompt flags conditional reason and coordinate clauses as embedded`() = runBlocking {
        val requestBodies = mutableListOf<String>()
        val engine = MockEngine { request ->
            requestBodies += (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            respond(
                content = qwenChatResponse(
                    """{"seed":{"gloss":"I eat rice.","embedded":false,"slots":{"subject":"i","verb":"eat","object":"rice"},"chunks":[{"text":"I ","role":"subject","wordId":"i"},{"text":"eat ","role":"verb","wordId":"eat"},{"text":"rice","role":"object","wordId":"rice"},{"text":".","role":"punct"}]},"words":[{"id":"i","surface":"I","gloss":"I","role":"subject"},{"id":"eat","surface":"eat","gloss":"eat","role":"verb","transitive":true},{"id":"rice","surface":"rice","gloss":"rice","role":"object"}],"realizations":[{"template":"{v}"}]}""",
                ),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(engine)
        val ai = DashScopeStudyAiClient(qwenConfig(), client)

        ai.extractStudyMesh(
            StudyMeshExtractRequest(
                text = "I eat rice.",
                textLanguageTag = "en",
                languageTag = "en",
                sentence = "I eat rice.",
                sentenceIndex = 0,
            ),
        )

        val sentBody = requestBodies.single()
        assertContains(sentBody, "a conditional, reason or coordinate clause chained onto the main clause")
        assertContains(sentBody, "A single clause with a serial-verb or auxiliary chain is NOT embedded.")
        assertContains(sentBody, "shows it as written or splits it into clauses")
        client.close()
    }

    private fun qwenConfig() = QwenChatConfig(
        chatEndpoint = "https://example.test/chat",
        chatModel = "qwen3.8-flash",
        chatHeavyModel = "qwen4-max",
        ttsEndpoint = "https://example.test/tts",
        ttsModel = "qwen-audio-3.0-tts-flash",
        ttsVoice = "longanhuan_v3.6",
        voiceDesignEndpoint = "https://example.test/customization",
        voiceDesignModel = "voice-enrollment",
        asrEndpoint = "wss://example.test/realtime",
        asrModel = "qwen3-asr-flash-realtime",
        apiKey = "test-key",
    )

    private fun qwenChatResponse(content: String): String {
        val escaped = content
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
        return """{"choices":[{"message":{"content":"$escaped"}}]}"""
    }
}
