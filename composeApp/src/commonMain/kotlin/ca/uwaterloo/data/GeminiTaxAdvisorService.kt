package ca.uwaterloo.data

import ca.uwaterloo.data.gemini.Content
import ca.uwaterloo.data.gemini.GeminiRequest
import ca.uwaterloo.data.gemini.GeminiResponse
import ca.uwaterloo.data.gemini.GenerationConfig
import ca.uwaterloo.data.gemini.Part
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.serialization.json.Json

class GeminiTaxAdvisorService(
    private val httpClient: HttpClient = HttpClientProvider.client,
    private val apiKey: String = GeneratedApiConfig.GEMINI_API_KEY
) {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private val baseUrl =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"

    suspend fun ask(prompt: String): Result<String> = runCatching {
        require(apiKey.isNotBlank()) { "Gemini API key is not configured. Add GEMINI_API_KEY to local.properties." }

        val request = GeminiRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = prompt)))
            ),
            generationConfig = GenerationConfig(
                temperature = 0.3 // low randomness
            )
        )

        val response = httpClient.post("$baseUrl?key=$apiKey") {
            contentType(ContentType.Application.Json)
            setBody(json.encodeToString(GeminiRequest.serializer(), request))
        }

        if (response.status != HttpStatusCode.OK) {
            val errorBody = response.bodyAsText()
            val geminiError = runCatching {
                json.decodeFromString<GeminiResponse>(errorBody).error?.message
            }.getOrNull()
            throw Exception(geminiError ?: "Gemini API error (${response.status.value})")
        }

        val responseText = response.bodyAsText()
        val geminiResponse = json.decodeFromString<GeminiResponse>(responseText)

        geminiResponse.candidates
            ?.firstOrNull()
            ?.content
            ?.parts
            ?.mapNotNull { it.text }
            ?.joinToString("\n")
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: throw Exception("Empty response from Gemini")
    }
}
