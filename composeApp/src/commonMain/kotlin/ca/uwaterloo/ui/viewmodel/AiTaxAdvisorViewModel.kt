package ca.uwaterloo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.uwaterloo.data.GeminiTaxAdvisorService
import ca.uwaterloo.domain.Model
import ca.uwaterloo.utils.formatCurrency
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ChatMessage(
    val text: String,
    val isUser: Boolean
)

data class AITaxAdvisorUiState(
    val messages: List<ChatMessage> = emptyList(),
    val currentInput: String = "",
    val isLoading: Boolean = false,
    val selectedRange: String? = null,
    val errorMessage: String? = null
)

class AITaxAdvisorViewModel(
    private val model: Model = Model(),
    private val geminiTaxAdvisorService: GeminiTaxAdvisorService = GeminiTaxAdvisorService()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AITaxAdvisorUiState())
    val uiState: StateFlow<AITaxAdvisorUiState> = _uiState.asStateFlow()

    private var waitingForPeriod = true
    private var exportContext: String = ""

    init {
        appendAssistantMessage(
            "Hi! I’m your AI tax advisor. What tax period would you like to inquire about? " +
                "Please use YYYY-MM-DD to YYYY-MM-DD. Please note that for your privacy and security, we do not store nor use your data or this conversation history."
        )
    }

    fun onInputChanged(value: String) {
        _uiState.value = _uiState.value.copy(currentInput = value)
    }

    fun sendMessage() {
        val message = _uiState.value.currentInput.trim()
        if (message.isEmpty() || _uiState.value.isLoading) return

        _uiState.value = _uiState.value.copy(currentInput = "", errorMessage = null)
        appendUserMessage(message)

        if (waitingForPeriod) {
            handlePeriodSelection(message)
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val transcript = _uiState.value.messages
                .takeLast(10)
                .joinToString("\n") { entry ->
                    if (entry.isUser) "User: ${entry.text}" else "Advisor: ${entry.text}"
                }

            val prompt = buildAdvisorPrompt(
                context = exportContext,
                transcript = transcript,
                latestQuestion = message
            )

            geminiTaxAdvisorService.ask(prompt)
                .onSuccess { reply ->
                    appendAssistantMessage(reply)
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message ?: "Unable to reach AI tax advisor right now."
                    )
                    appendAssistantMessage("I couldn't process that just now. Please try again.")
                }

            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }

    fun resetConversation() {
        waitingForPeriod = true
        exportContext = ""
        _uiState.value = AITaxAdvisorUiState()
        appendAssistantMessage(
            "New chat started. What tax period would you like to inquire about? " +
                "Please use YYYY-MM-DD to YYYY-MM-DD format to begin our conversation."
        )
    }

    private fun handlePeriodSelection(message: String) {
        val period = parsePeriod(message)
        if (period == null) {
            appendAssistantMessage(
                "I couldn’t read that period. Please enter it as YYYY-MM-DD to YYYY-MM-DD so I can have more information on how to assist you better."
            )
            return
        }

        val (startDate, endDate) = period
        val lines = model.getTaxLinesForRange(startDate, endDate)
        val total = lines.sumOf { it.amount }
        val receipts = lines.sumOf { it.receiptCount }
        val table = model.generateTaxTable(lines)

        exportContext = buildString {
            appendLine("Selected Tax Period: $startDate to $endDate")
            appendLine("Total Deductible: $${formatCurrency(total)}")
            appendLine("Total Receipts: $receipts")
            appendLine("Export Tax Table:")
            append(table)
        }

        waitingForPeriod = false
        _uiState.value = _uiState.value.copy(selectedRange = "$startDate to $endDate")

        appendAssistantMessage(
            "Great — I’ve loaded your tax data for $startDate to $endDate. " +
                "Ask me any tax question and I’ll use that period as reference."
        )
    }

    private fun parsePeriod(input: String): Pair<String, String>? {
        val regex = Regex("(\\d{4}-\\d{2}-\\d{2})\\s*(?:to|-)\\s*(\\d{4}-\\d{2}-\\d{2})", RegexOption.IGNORE_CASE)
        val match = regex.find(input) ?: return null
        val start = match.groupValues[1]
        val end = match.groupValues[2]
        return if (start <= end) start to end else end to start
    }

    private fun buildAdvisorPrompt(
        context: String,
        transcript: String,
        latestQuestion: String
    ): String = """
        You are an AI tax advisor for a personal finance app focused on Canadian tax guidance.
        Use the provided export data context as your primary reference.
        Provide practical tax tips and guidance based on the user's selected date range data.
        If data is missing, clearly say what is missing and provide best-effort guidance.
        Keep answers concise and actionable.
        Do not claim guaranteed outcomes; suggest consulting a tax professional for filing decisions.

        Export Data Context:
        $context

        Recent Conversation:
        $transcript

        User's latest question:
        $latestQuestion
    """.trimIndent()

    private fun appendUserMessage(text: String) {
        _uiState.value = _uiState.value.copy(
            messages = _uiState.value.messages + ChatMessage(text = text, isUser = true)
        )
    }

    private fun appendAssistantMessage(text: String) {
        _uiState.value = _uiState.value.copy(
            messages = _uiState.value.messages + ChatMessage(text = text, isUser = false)
        )
    }
}
