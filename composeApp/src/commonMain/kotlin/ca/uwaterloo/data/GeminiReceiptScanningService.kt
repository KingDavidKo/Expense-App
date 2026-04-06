package ca.uwaterloo.data

import ca.uwaterloo.data.gemini.Content
import ca.uwaterloo.data.gemini.GeminiReceiptResponse
import ca.uwaterloo.data.gemini.GeminiRequest
import ca.uwaterloo.data.gemini.GeminiResponse
import ca.uwaterloo.data.gemini.GenerationConfig
import ca.uwaterloo.data.gemini.InlineData
import ca.uwaterloo.data.gemini.Part
import ca.uwaterloo.domain.ReceiptItem
import ca.uwaterloo.domain.ReceiptScanningService
import ca.uwaterloo.domain.ScannedReceipt
import ca.uwaterloo.domain.TaxLine
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

class GeminiReceiptScanningService( // sends both prompt + base64 image, asks Gemini to return strict JSON
    private val httpClient: HttpClient = HttpClientProvider.client,
    private val apiKey: String = GeneratedApiConfig.GEMINI_API_KEY
) : ReceiptScanningService {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private val baseUrl =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"

    @OptIn(ExperimentalEncodingApi::class)
    override suspend fun scanReceipt(
        imageBytes: ByteArray,
        taxCategories: List<String>,
        taxLines: List<TaxLine>,
        budgetCategories: List<String>
    ): Result<ScannedReceipt> = runCatching {
        require(apiKey.isNotBlank()) { "Gemini API key is not configured. Add GEMINI_API_KEY to local.properties." }

        val base64Image = Base64.encode(imageBytes)
        val prompt = buildPrompt(taxCategories, taxLines, budgetCategories)

        val request = GeminiRequest(
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(text = prompt),
                        Part(
                            inlineData = InlineData(
                                mimeType = "image/jpeg",
                                data = base64Image
                            )
                        )
                    )
                )
            ),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json",
                temperature = 0.1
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

        val contentText = geminiResponse.candidates
            ?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            ?: throw Exception("Empty response from Gemini")

        val receiptData = json.decodeFromString<GeminiReceiptResponse>(contentText)

        ScannedReceipt(
            merchant = receiptData.merchant,
            amount = receiptData.amount,
            date = receiptData.date,
            taxCategory = normalizeToAllowedValue(
                value = receiptData.taxCategory,
                allowedValues = taxCategories,
                defaultValue = taxCategories.firstOrNull().orEmpty()
            ),
            craTaxLineNumber = normalizeTaxLine(
                receiptData.craTaxLineNumber,
                taxLines
            ),
            budgetCategory = normalizeToAllowedValue(
                value = receiptData.budgetCategory,
                allowedValues = budgetCategories,
                defaultValue = budgetCategories.firstOrNull().orEmpty()
            ),
            creditCard = receiptData.creditCard,
            items = receiptData.items.map { ReceiptItem(it.name, it.price) }
        )
    }
// prompting
    private fun buildPrompt(
        taxCategories: List<String>,
        taxLines: List<TaxLine>,
        budgetCategories: List<String>
    ): String = """
        Analyze this receipt image and extract the following information as JSON.

        Return ONLY valid JSON with this exact structure:
        {
            "merchant": "store name",
            "amount": 0.00,
            "date": "YYYY-MM-DD",
            "taxCategory": "category name",
            "craTaxLineNumber": "line number",
            "budgetCategory": "category name",
            "creditCard": "**** XXXX or empty string if not visible",
            "items": [{"name": "item name", "price": 0.00}]
        }

        Rules:
        - "merchant" is the store or business name on the receipt.
        - "amount" must be the total amount paid (including tax). Use the final total, not subtotal.
        - "date" must be in YYYY-MM-DD format. Extract from the receipt date.
        - "taxCategory" must be exactly one of: ${taxCategories.joinToString(", ") { "\"$it\"" }}. Choose the most appropriate based on the merchant and items purchased.
        - "craTaxLineNumber" must be exactly one of these CRA lines:
          ${taxLines.joinToString("\n          ") { "- ${it.lineNumber}: ${it.title}" }}
          Match line choice to the merchant and purchased items. Use line "0000" when expense is not tax-deductible.
        - "budgetCategory" must be exactly one of: ${budgetCategories.joinToString(", ") { "\"$it\"" }}. Choose the most appropriate based on the merchant and items purchased. If none fit well, use the first option.
        - "creditCard" should show the last 4 digits if visible on the receipt, formatted as "**** XXXX". If not visible, use an empty string "".
        - "items" should list individual purchased items with their prices. Include tax as a separate item if visible.
        - If any field cannot be determined from the receipt, use reasonable defaults: empty string for text, 0.0 for numbers, today's date for date.
    """.trimIndent()

    private fun normalizeTaxLine(value: String, taxLines: List<TaxLine>): String {
        val allowed = taxLines.map { it.lineNumber }
        return normalizeToAllowedValue(
            value = value,
            allowedValues = allowed,
            defaultValue = "0000"
        )
    }
    private fun normalizeToAllowedValue( // normalizes category/tax-line values to allowed app options
        value: String,
        allowedValues: List<String>,
        defaultValue: String
    ): String {
        if (allowedValues.isEmpty()) return defaultValue
        val match = allowedValues.firstOrNull { it.equals(value.trim(), ignoreCase = true) }
        return match ?: defaultValue
    }
}

