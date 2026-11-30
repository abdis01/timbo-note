package com.timbo.note.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.timbo.note.domain.LocalUser
import com.timbo.note.domain.model.Folder
import com.timbo.note.domain.model.Timbo
import com.timbo.note.domain.repository.FolderRepository
import com.timbo.note.domain.repository.TimboRepository
import com.timbo.note.domain.util.LocalProfile
import com.timbo.note.domain.util.LocalProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val profileRepository: LocalProfileRepository,
    private val folderRepository: FolderRepository,
    private val timboRepository: TimboRepository,
    private val aiChatRepository: com.timbo.note.data.repository.AIChatRepository
) : ViewModel() {

    private val _currentUser = MutableStateFlow<LocalProfile?>(null)
    val currentUser: StateFlow<LocalProfile?> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val lastMessagePreview: StateFlow<String?> = aiChatRepository.getChatMessages(LocalUser.ID, null)
        .map { messages ->
            messages.lastOrNull { it.role == com.timbo.note.domain.model.MessageRole.ASSISTANT }?.content
        }
        .catch { emit(null) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val folders: StateFlow<List<Folder>> = folderRepository.getAllFolders(LocalUser.ID)
        .catch { emit(emptyList()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allTimbos: StateFlow<List<Timbo>> = timboRepository.getAllTimbos(LocalUser.ID)
        .catch { emit(emptyList()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            _currentUser.value = profileRepository.getOrCreate()
            _isLoading.value = false
        }
    }

    fun getOrCreateTimboForShake(onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val folder = folderRepository.getOrCreateTodayFolder(LocalUser.ID)

            val newTimbo = Timbo(
                id = UUID.randomUUID().toString(),
                folderId = folder.id,
                userId = LocalUser.ID,
                title = "Untitled",
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            timboRepository.createTimbo(newTimbo)
            onCreated(newTimbo.id)
        }
    }

    fun deleteTimbo(timboId: String) {
        viewModelScope.launch {
            timboRepository.deleteTimbo(timboId)
        }
    }

    class Factory(
        private val profileRepository: LocalProfileRepository,
        private val folderRepository: FolderRepository,
        private val timboRepository: TimboRepository,
        private val aiChatRepository: com.timbo.note.data.repository.AIChatRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                return HomeViewModel(profileRepository, folderRepository, timboRepository, aiChatRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
