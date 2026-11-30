package com.timbo.note.ui.folder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.timbo.note.domain.model.Folder
import com.timbo.note.domain.model.Timbo
import com.timbo.note.domain.repository.FolderRepository
import com.timbo.note.domain.repository.TimboRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FolderViewModel(
    private val folderId: String,
    private val folderRepository: FolderRepository,
    private val timboRepository: TimboRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val folder: StateFlow<Folder?> = folderRepository.getFolderById(folderId)
        .catch { emit(null) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val timbos: StateFlow<List<Timbo>> = timboRepository.getTimbosForFolder(folderId)
        .catch { emit(emptyList()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            _isLoading.value = false
        }
    }

    fun deleteTimbo(id: String) {
        viewModelScope.launch {
            timboRepository.deleteTimbo(id)
        }
    }

    fun togglePin(timbo: Timbo) {
        viewModelScope.launch {
            timboRepository.updateTimbo(timbo.copy(isPinned = !timbo.isPinned))
        }
    }
    
    fun setAlarm(timbo: Timbo, time: Long) {
        // Placeholder for alarm setting logic
    }

    class Factory(
        private val folderId: String,
        private val folderRepository: FolderRepository,
        private val timboRepository: TimboRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(FolderViewModel::class.java)) {
                return FolderViewModel(folderId, folderRepository, timboRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
