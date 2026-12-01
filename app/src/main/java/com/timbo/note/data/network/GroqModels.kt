package com.timbo.note.data.network

data class ChatCompletionRequest(
    val model: String = "openai/gpt-oss-120b",
    val messages: List<ChatMessage>,
    val temperature: Float? = null,
    val max_tokens: Int? = null,
    val response_format: Map<String, String>? = null
)

data class ChatMessage(
    val role: String,
    val content: String
)

data class ChatCompletionResponse(
    val id: String? = null,
    val `object`: String? = null,
    val choices: List<Choice>? = null,
    val usage: Usage? = null,
    val error: GroqError? = null
)

data class Choice(
    val index: Int? = null,
    val message: ChatMessage? = null,
    val finish_reason: String? = null
)

data class Usage(
    val prompt_tokens: Int? = null,
    val completion_tokens: Int? = null,
    val total_tokens: Int? = null
)

data class GroqError(
    val message: String? = null,
    val type: String? = null
)
