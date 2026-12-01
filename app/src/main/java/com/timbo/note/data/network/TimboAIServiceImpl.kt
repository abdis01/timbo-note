package com.timbo.note.data.network

import android.util.Log
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Talks to the public Timbo AI proxy (a Cloudflare Worker).
 * The Worker adds the provider key, so no secret ever ships in the app.
 */
class TimboAIServiceImpl(
    private val groqApiService: GroqApiService,
    private val gson: Gson
) : TimboAIService {

    override suspend fun sendMessage(request: TimboAIRequest): TimboAIResponse = withContext(Dispatchers.IO) {
        val systemPrompt = """
            You are Timbo, a calm and helpful AI companion inside a Notion-like block workspace.
            You can chat and also create or modify workspace pages (called Timbos).
            Always return a valid JSON object matching this schema:
            {
              "reply": "your message to the user",
              "commands": [
                 {
                   "type": "create_timbo",
                   "data": {
                     "title": "Page Title",
                     "content": null,
                     "blocks": [
                       { "type": "text", "content": "Write only what the user asked for here" }
                     ]
                   }
                 },
                 { "type": "set_alarm", "data": { "timboId": "...", "alarmTime": 123456789 } },
                 { "type": "pin_timbo", "data": { "timboId": "..." } },
                 { "type": "search_timbos", "data": { "query": "search terms" } },
                 { "type": "update_timbo", "data": { "timboId": "...", "title": "New Title" } }
              ]
            }
            Do not wrap the JSON in markdown code fences. Write raw JSON only.
            The top level must always be an object with a "reply" string and a "commands" array.
            If you are only chatting, return an empty commands array.

            Example: the user says "create a shopping list".
            {"reply":"Created a shopping list page.","commands":[{"type":"create_timbo","data":{"title":"Shopping List","blocks":[{"type":"checklist","content":""}]}}]}

            IMPORTANT: When executing "create_timbo", include only what the user explicitly asked for.
            Do NOT invent items, details, paragraphs or content the user did not specify. For example,
            if the user says "create a shopping list", add an empty checklist block. If the user says
            "create a note", add a single empty text block and nothing else. Never add filler content.

            Current context:
            User: ${request.context.userName}
            Today's date: ${request.context.today}
            Recent Timbos: ${gson.toJson(request.context.recentTimbos)}
        """.trimIndent()

        val messages = mutableListOf<ChatMessage>()
        messages.add(ChatMessage(role = "system", content = systemPrompt))

        request.history.forEach { msg ->
            messages.add(
                ChatMessage(
                    role = if (msg.role.equals("user", ignoreCase = true)) "user" else "assistant",
                    content = msg.content
                )
            )
        }
        messages.add(ChatMessage(role = "user", content = request.message))

        val completion = ChatCompletionRequest(
            model = DEFAULT_MODEL,
            messages = messages,
            temperature = 0.7f,
            max_tokens = 4096,
            response_format = mapOf("type" to "json_object")
        )

        try {
            val response = groqApiService.sendChatCompletion(completion)
            if (response.error != null) {
                throw Exception(response.error.message)
            }
            val replyText = response.choices?.firstOrNull()?.message?.content ?: "{}"
            val cleaned = replyText.trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            gson.fromJson(cleaned, TimboAIResponse::class.java)
                ?: TimboAIResponse("I'm here to help.", emptyList())
        } catch (e: Exception) {
            Log.e("TimboAIServiceImpl", "AI proxy request failed", e)
            throw e
        }
    }

    companion object {
        const val DEFAULT_MODEL = "openai/gpt-oss-120b"
    }
}
