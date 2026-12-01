package com.timbo.note.ui.folder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.timbo.note.domain.LocalUser
import com.timbo.note.domain.alarm.AlarmScheduler
import com.timbo.note.domain.model.AlarmInfo
import com.timbo.note.domain.model.AlarmRepeat
import com.timbo.note.domain.model.Folder
import com.timbo.note.domain.model.Timbo
import com.timbo.note.domain.repository.ContentBlockRepository
import com.timbo.note.domain.repository.FolderRepository
import com.timbo.note.domain.repository.TimboRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class FolderViewModel(
    private val folderId: String,
    private val folderRepository: FolderRepository,
    private val timboRepository: TimboRepository,
    private val contentBlockRepository: ContentBlockRepository,
    private val alarmScheduler: AlarmScheduler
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

    fun createTimboInFolder(onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val newId = UUID.randomUUID().toString()
            timboRepository.createTimbo(
                Timbo(
                    id = newId,
                    folderId = folderId,
                    userId = LocalUser.ID,
                    title = "",
                    createdAt = now,
                    updatedAt = now
                )
            )
            onCreated(newId)
        }
    }

    fun deleteTimbo(id: String) {
        viewModelScope.launch {
            alarmScheduler.removeAlarm(id)
            timboRepository.deleteTimbo(id)
        }
    }

    fun togglePin(timbo: Timbo) {
        viewModelScope.launch {
            timboRepository.updateTimbo(
                timbo.copy(isPinned = !timbo.isPinned, updatedAt = System.currentTimeMillis())
            )
        }
    }

    fun duplicateTimbo(timbo: Timbo, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val newId = UUID.randomUUID().toString()
            val copyTitle = if (timbo.title.isBlank()) "Untitled (Copy)" else "${timbo.title} (Copy)"
            timboRepository.createTimbo(
                timbo.copy(
                    id = newId,
                    title = copyTitle,
                    isPinned = false,
                    alarm = null,
                    createdAt = now,
                    updatedAt = now
                )
            )
            timbo.blocks.sortedBy { it.position }.forEachIndexed { idx, block ->
                val newBlockId = UUID.randomUUID().toString()
                val items = block.checklistItems?.mapIndexed { itemIdx, item ->
                    item.copy(id = UUID.randomUUID().toString(), blockId = newBlockId, position = itemIdx)
                }
                contentBlockRepository.addBlock(
                    block.copy(
                        id = newBlockId,
                        timboId = newId,
                        checklistItems = items,
                        position = idx
                    )
                )
            }
            onCreated(newId)
        }
    }

    fun setAlarm(timbo: Timbo, time: Long, repeat: AlarmRepeat = AlarmRepeat.NONE) {
        viewModelScope.launch {
            val alarm = AlarmInfo(time, repeat, "Timbo Bell")
            timboRepository.updateTimbo(timbo.copy(alarm = alarm, updatedAt = System.currentTimeMillis()))
            alarmScheduler.scheduleAlarm(timbo.id, timbo.title, time, repeat)
        }
    }

    fun removeAlarm(timbo: Timbo) {
        viewModelScope.launch {
            timboRepository.updateTimbo(timbo.copy(alarm = null, updatedAt = System.currentTimeMillis()))
            alarmScheduler.removeAlarm(timbo.id)
        }
    }

    class Factory(
        private val folderId: String,
        private val folderRepository: FolderRepository,
        private val timboRepository: TimboRepository,
        private val contentBlockRepository: ContentBlockRepository,
        private val alarmScheduler: AlarmScheduler
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(FolderViewModel::class.java)) {
                return FolderViewModel(
                    folderId,
                    folderRepository,
                    timboRepository,
                    contentBlockRepository,
                    alarmScheduler
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
