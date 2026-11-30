package com.timbo.note.data.network

import retrofit2.http.Body
import retrofit2.http.POST

interface GroqApiService {
    @POST("v1/chat/completions")
    suspend fun sendChatCompletion(
        @Body request: ChatCompletionRequest
    ): ChatCompletionResponse
}
