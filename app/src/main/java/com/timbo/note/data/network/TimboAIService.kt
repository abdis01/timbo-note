package com.timbo.note.data.network

interface TimboAIService {
    suspend fun sendMessage(request: TimboAIRequest): TimboAIResponse
}
