package com.timbo.note.ui.timbo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.timbo.note.domain.alarm.AlarmScheduler
import com.timbo.note.domain.model.AlarmRepeat
import com.timbo.note.domain.model.BlockType
import com.timbo.note.domain.model.ChecklistItem
import com.timbo.note.domain.model.ContentBlock
import com.timbo.note.domain.model.Timbo
import com.timbo.note.domain.repository.ContentBlockRepository
import com.timbo.note.domain.repository.TimboRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class TimboViewModel(
    private val timboId: String,
    private val timboRepository: TimboRepository,
    private val contentBlockRepository: ContentBlockRepository,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _timbo = MutableStateFlow<Timbo?>(null)
    val timbo: StateFlow<Timbo?> = _timbo.asStateFlow()

    private val _blocks = MutableStateFlow<List<ContentBlock>>(emptyList())
    val blocks: StateFlow<List<ContentBlock>> = _blocks.asStateFlow()

    init {
        viewModelScope.launch {
            _isLoading.value = false
        }
        viewModelScope.launch {
            timboRepository.getTimboById(timboId).collect { dbTimbo ->
                _timbo.value = dbTimbo
            }
        }
        viewModelScope.launch {
            contentBlockRepository.getBlocksForTimbo(timboId).collect { dbBlocks ->
                _blocks.value = dbBlocks
            }
        }
    }

    private var pendingTitleSave: kotlinx.coroutines.Job? = null
    private val pendingBlockSaves = mutableMapOf<String, kotlinx.coroutines.Job>()

    fun updateTitle(title: String) {
        val current = _timbo.value ?: return
        val updatedTimbo = current.copy(title = title, updatedAt = System.currentTimeMillis())
        
        // Optimistic UI update
        _timbo.value = updatedTimbo
        
        // Debounce database write for auto-save
        pendingTitleSave?.cancel()
        pendingTitleSave = viewModelScope.launch {
            kotlinx.coroutines.delay(500)
            timboRepository.updateTimbo(updatedTimbo)
        }
    }

    fun addBlock(type: BlockType, content: String = "") {
        viewModelScope.launch {
            val currentBlocks = _blocks.value
            val nextPosition = currentBlocks.maxOfOrNull { it.position }?.plus(1) ?: 0
            
            val newBlock = ContentBlock(
                id = UUID.randomUUID().toString(),
                timboId = timboId,
                type = type,
                content = content,
                position = nextPosition
            )
            // No debounce for adding a new block to ensure it appears immediately in DB and UI
            contentBlockRepository.addBlock(newBlock)
        }
    }

    fun updateBlock(block: ContentBlock) {
        // Optimistic UI update
        _blocks.value = _blocks.value.map { if (it.id == block.id) block else it }
        
        // Debounce database write
        pendingBlockSaves[block.id]?.cancel()
        pendingBlockSaves[block.id] = viewModelScope.launch {
            kotlinx.coroutines.delay(500)
            contentBlockRepository.updateBlock(block)
            pendingBlockSaves.remove(block.id)
        }
    }

    private val deletedBlocksStack = java.util.Stack<Pair<ContentBlock, List<ChecklistItem>>>()
    private val _undoAvailable = MutableStateFlow(false)
    val undoAvailable: StateFlow<Boolean> = _undoAvailable.asStateFlow()

    fun canUndo(): Boolean {
        return !deletedBlocksStack.isEmpty()
    }

    fun undoLastDelete() {
        viewModelScope.launch {
            if (!deletedBlocksStack.isEmpty()) {
                val popped = deletedBlocksStack.pop()
                val block = popped.first
                val checklistItems = popped.second
                contentBlockRepository.addBlock(block)
                checklistItems.forEach { item ->
                    contentBlockRepository.addChecklistItem(item)
                }
                _undoAvailable.value = !deletedBlocksStack.isEmpty()
            }
        }
    }

    fun deleteBlock(blockId: String) {
        viewModelScope.launch {
            val block = blocks.value.find { it.id == blockId }
            if (block != null) {
                val checklistItems = block.checklistItems ?: emptyList()
                deletedBlocksStack.push(Pair(block, checklistItems))
                contentBlockRepository.deleteBlock(blockId)
                _undoAvailable.value = true
            }
        }
    }

    fun reorderBlocks(from: Int, to: Int) {
        viewModelScope.launch {
            val currentList = blocks.value.toMutableList()
            if (from in currentList.indices && to in currentList.indices) {
                val item = currentList.removeAt(from)
                currentList.add(to, item)
                
                currentList.forEachIndexed { index, block ->
                    if (block.position != index) {
                        contentBlockRepository.updateBlock(block.copy(position = index))
                    }
                }
            }
        }
    }

    fun togglePin() {
        viewModelScope.launch {
            timbo.value?.let { current ->
                timboRepository.updateTimbo(current.copy(isPinned = !current.isPinned, updatedAt = System.currentTimeMillis()))
            }
        }
    }

    fun setAlarm(timeMillis: Long, repeat: AlarmRepeat) {
        viewModelScope.launch {
            timbo.value?.let { current ->
                val alarmInfo = com.timbo.note.domain.model.AlarmInfo(timeMillis, repeat, "Timbo Bell")
                timboRepository.updateTimbo(current.copy(alarm = alarmInfo, updatedAt = System.currentTimeMillis()))
                alarmScheduler.scheduleAlarm(current.id, current.title, timeMillis, repeat)
            }
        }
    }

    fun removeAlarm() {
        viewModelScope.launch {
            timbo.value?.let { current ->
                timboRepository.updateTimbo(current.copy(alarm = null, updatedAt = System.currentTimeMillis()))
                alarmScheduler.removeAlarm(current.id)
            }
        }
    }

    fun deleteTimbo(onCompleted: () -> Unit) {
        viewModelScope.launch {
            timboRepository.deleteTimbo(timboId)
            onCompleted()
        }
    }

    fun toggleChecklistItem(itemId: String, isChecked: Boolean) {
        _blocks.value = _blocks.value.map { block ->
            if (block.checklistItems != null) {
                block.copy(
                    checklistItems = block.checklistItems.map { item ->
                        if (item.id == itemId) item.copy(isChecked = isChecked) else item
                    }
                )
            } else block
        }
        viewModelScope.launch {
            contentBlockRepository.toggleChecklistItem(itemId, isChecked)
        }
    }

    fun addChecklistItem(blockId: String, text: String) {
        val block = _blocks.value.find { it.id == blockId } ?: return
        val nextPos = block.checklistItems?.maxOfOrNull { it.position }?.plus(1) ?: 0
        val newItem = ChecklistItem(
            id = UUID.randomUUID().toString(),
            blockId = blockId,
            text = text,
            isChecked = false,
            position = nextPos
        )
        _blocks.value = _blocks.value.map { b ->
            if (b.id == blockId) {
                b.copy(checklistItems = (b.checklistItems ?: emptyList()) + newItem)
            } else b
        }
        viewModelScope.launch {
            contentBlockRepository.addChecklistItem(newItem)
        }
    }

    class Factory(
        private val timboId: String,
        private val timboRepository: TimboRepository,
        private val contentBlockRepository: ContentBlockRepository,
        private val alarmScheduler: AlarmScheduler
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(TimboViewModel::class.java)) {
                return TimboViewModel(timboId, timboRepository, contentBlockRepository, alarmScheduler) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
