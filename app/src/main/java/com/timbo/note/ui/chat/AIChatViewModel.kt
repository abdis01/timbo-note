package com.timbo.note.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.timbo.note.data.repository.AIChatRepository
import com.timbo.note.domain.model.ChatMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class CommandFeedback(
    val text: String,
    val id: String = java.util.UUID.randomUUID().toString()
)

class AIChatViewModel(
    private val aiChatRepository: AIChatRepository,
    private val userId: String,
    private val timboId: String?
) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _commandFeedbacks = MutableStateFlow<List<CommandFeedback>>(emptyList())
    val commandFeedbacks: StateFlow<List<CommandFeedback>> = _commandFeedbacks.asStateFlow()

    init {
        viewModelScope.launch {
            aiChatRepository.getChatMessages(userId, timboId).collectLatest {
                _messages.value = it
            }
        }
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val result = aiChatRepository.sendMessage(text, timboId, userId)
                if (result.executedCommands.isNotEmpty()) {
                    val feedbacks = result.executedCommands.map { CommandFeedback(text = it) }
                    _commandFeedbacks.value = feedbacks
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Something went wrong"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun retry() {
        val lastMsg = _messages.value.lastOrNull { it.role == com.timbo.note.domain.model.MessageRole.USER }
        if (lastMsg != null) {
            sendMessage(lastMsg.content)
        }
    }

    fun dismissError() {
        _error.value = null
    }

    fun dismissCommandFeedback(id: String) {
        _commandFeedbacks.value = _commandFeedbacks.value.filter { it.id != id }
    }

    class Factory(
        private val aiChatRepository: AIChatRepository,
        private val userId: String,
        private val timboId: String?
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AIChatViewModel(aiChatRepository, userId, timboId) as T
        }
    }
}
