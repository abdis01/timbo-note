package com.timbo.note.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.timbo.note.data.repository.AIChatRepository
import com.timbo.note.domain.LocalUser
import com.timbo.note.domain.model.BlockType
import com.timbo.note.domain.model.ChecklistItem
import com.timbo.note.domain.model.ContentBlock
import com.timbo.note.domain.model.Folder
import com.timbo.note.domain.model.MessageRole
import com.timbo.note.domain.model.Timbo
import com.timbo.note.domain.repository.ContentBlockRepository
import com.timbo.note.domain.repository.FolderRepository
import com.timbo.note.domain.repository.TimboRepository
import com.timbo.note.domain.util.LocalProfile
import com.timbo.note.domain.util.LocalProfileRepository
import com.timbo.note.ui.components.NoteExportHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class HomeViewModel(
    private val profileRepository: LocalProfileRepository,
    private val folderRepository: FolderRepository,
    private val timboRepository: TimboRepository,
    private val contentBlockRepository: ContentBlockRepository,
    private val aiChatRepository: AIChatRepository
) : ViewModel() {

    private val _currentUser = MutableStateFlow<LocalProfile?>(null)
    val currentUser: StateFlow<LocalProfile?> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val lastMessagePreview: StateFlow<String?> = aiChatRepository.getChatMessages(LocalUser.ID, null)
        .map { messages ->
            messages.lastOrNull { it.role == MessageRole.ASSISTANT }?.content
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
            val now = System.currentTimeMillis()
            val newTimbo = Timbo(
                id = UUID.randomUUID().toString(),
                folderId = folder.id,
                userId = LocalUser.ID,
                title = "",
                createdAt = now,
                updatedAt = now
            )
            timboRepository.createTimbo(newTimbo)
            onCreated(newTimbo.id)
        }
    }

    fun createTemplatedTimbo(templateId: String, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val folder = folderRepository.getOrCreateTodayFolder(LocalUser.ID)
            val now = System.currentTimeMillis()
            val timboId = UUID.randomUUID().toString()
            val (title, blocks) = when (templateId) {
                "meeting" -> "Meeting Notes" to listOf(
                    BlockType.CALLOUT to NoteExportHelper.encodeCalloutContent("note", "Attendees & goal"),
                    BlockType.HEADING to "H2|Agenda & Notes",
                    BlockType.TEXT to "",
                    BlockType.HEADING to "H2|Action Items",
                    BlockType.CHECKLIST to ""
                )
                "journal" -> "Daily Reflection" to listOf(
                    BlockType.QUOTE to "What deserves my full attention today?",
                    BlockType.HEADING to "H2|Thoughts",
                    BlockType.TEXT to "",
                    BlockType.DIVIDER to "",
                    BlockType.HEADING to "H2|Priorities",
                    BlockType.CHECKLIST to ""
                )
                else -> "Task Sprint" to listOf(
                    BlockType.CALLOUT to NoteExportHelper.encodeCalloutContent("tip", "Keep the list focused on today."),
                    BlockType.CHECKLIST to ""
                )
            }

            timboRepository.createTimbo(
                Timbo(
                    id = timboId,
                    folderId = folder.id,
                    userId = LocalUser.ID,
                    title = title,
                    createdAt = now,
                    updatedAt = now
                )
            )

            blocks.forEachIndexed { index, (type, content) ->
                val blockId = UUID.randomUUID().toString()
                contentBlockRepository.addBlock(
                    ContentBlock(
                        id = blockId,
                        timboId = timboId,
                        type = type,
                        content = content,
                        position = index
                    )
                )
                if (type == BlockType.CHECKLIST) {
                    contentBlockRepository.addChecklistItem(
                        ChecklistItem(
                            id = UUID.randomUUID().toString(),
                            blockId = blockId,
                            text = "First item",
                            isChecked = false,
                            position = 0
                        )
                    )
                }
            }
            onCreated(timboId)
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
            val newTitle = if (timbo.title.isBlank()) "Untitled (Copy)" else "${timbo.title} (Copy)"
            timboRepository.createTimbo(
                timbo.copy(
                    id = newId,
                    title = newTitle,
                    isPinned = false,
                    alarm = null,
                    createdAt = now,
                    updatedAt = now
                )
            )
            timbo.blocks.sortedBy { it.position }.forEachIndexed { index, block ->
                val newBlockId = UUID.randomUUID().toString()
                val items = block.checklistItems?.mapIndexed { idx, item ->
                    item.copy(id = UUID.randomUUID().toString(), blockId = newBlockId, position = idx)
                }
                contentBlockRepository.addBlock(
                    block.copy(
                        id = newBlockId,
                        timboId = newId,
                        checklistItems = items,
                        position = index
                    )
                )
            }
            onCreated(newId)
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
        private val contentBlockRepository: ContentBlockRepository,
        private val aiChatRepository: AIChatRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                return HomeViewModel(
                    profileRepository,
                    folderRepository,
                    timboRepository,
                    contentBlockRepository,
                    aiChatRepository
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
