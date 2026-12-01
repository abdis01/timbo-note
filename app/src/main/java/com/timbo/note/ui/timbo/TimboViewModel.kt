package com.timbo.note.ui.timbo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.timbo.note.domain.alarm.AlarmScheduler
import com.timbo.note.domain.model.AlarmInfo
import com.timbo.note.domain.model.AlarmRepeat
import com.timbo.note.domain.model.BlockType
import com.timbo.note.domain.model.ChecklistItem
import com.timbo.note.domain.model.ContentBlock
import com.timbo.note.domain.model.Timbo
import com.timbo.note.domain.repository.ContentBlockRepository
import com.timbo.note.domain.repository.TimboRepository
import com.timbo.note.ui.components.NoteExportHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Stack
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

    private val _newlyAddedBlockId = MutableStateFlow<String?>(null)
    val newlyAddedBlockId: StateFlow<String?> = _newlyAddedBlockId.asStateFlow()

    init {
        viewModelScope.launch {
            timboRepository.getTimboById(timboId).collect { dbTimbo ->
                _timbo.value = dbTimbo
                _isLoading.value = false
            }
        }
        viewModelScope.launch {
            contentBlockRepository.getBlocksForTimbo(timboId).collect { dbBlocks ->
                _blocks.value = dbBlocks
            }
        }
    }

    private var pendingTitleSave: Job? = null
    private val pendingBlockSaves = mutableMapOf<String, Job>()
    private val pendingChecklistItemSaves = mutableMapOf<String, Job>()

    fun updateTitle(title: String) {
        val current = _timbo.value ?: return
        val updatedTimbo = current.copy(title = title, updatedAt = System.currentTimeMillis())
        _timbo.value = updatedTimbo

        pendingTitleSave?.cancel()
        pendingTitleSave = viewModelScope.launch {
            delay(400)
            timboRepository.updateTimbo(updatedTimbo)
        }
    }

    fun addBlock(type: BlockType, content: String = "") {
        viewModelScope.launch {
            val currentBlocks = _blocks.value
            val nextPosition = currentBlocks.maxOfOrNull { it.position }?.plus(1) ?: 0
            val initialContent = when {
                content.isNotEmpty() -> content
                type == BlockType.HEADING -> "H1|"
                type == BlockType.CODE -> "code|"
                type == BlockType.CALLOUT -> NoteExportHelper.encodeCalloutContent("tip", "")
                else -> ""
            }
            val newBlock = ContentBlock(
                id = UUID.randomUUID().toString(),
                timboId = timboId,
                type = type,
                content = initialContent,
                position = nextPosition
            )
            _newlyAddedBlockId.value = newBlock.id
            contentBlockRepository.addBlock(newBlock)
            touchUpdatedAt()
        }
    }

    fun convertBlockType(blockId: String, newType: BlockType, newContent: String = "") {
        val current = _blocks.value.find { it.id == blockId } ?: return
        val resolvedContent = when {
            newContent.isNotEmpty() -> newContent
            newType == BlockType.CALLOUT -> NoteExportHelper.encodeCalloutContent("tip", "")
            newType == BlockType.CODE -> "code|"
            newType == BlockType.HEADING -> "H1|"
            else -> ""
        }
        val updated = current.copy(type = newType, content = resolvedContent)
        _blocks.value = _blocks.value.map { if (it.id == blockId) updated else it }
        pendingBlockSaves[blockId]?.cancel()
        viewModelScope.launch {
            contentBlockRepository.updateBlock(updated)
            touchUpdatedAt()
        }
    }

    fun updateBlock(block: ContentBlock) {
        _blocks.value = _blocks.value.map { if (it.id == block.id) block else it }

        pendingBlockSaves[block.id]?.cancel()
        pendingBlockSaves[block.id] = viewModelScope.launch {
            delay(400)
            contentBlockRepository.updateBlock(block)
            pendingBlockSaves.remove(block.id)
            touchUpdatedAt()
        }
    }

    private val deletedBlocksStack = Stack<Pair<ContentBlock, List<ChecklistItem>>>()
    private val _undoAvailable = MutableStateFlow(false)
    val undoAvailable: StateFlow<Boolean> = _undoAvailable.asStateFlow()

    fun canUndo(): Boolean = !deletedBlocksStack.isEmpty()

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
                touchUpdatedAt()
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
                touchUpdatedAt()
            }
        }
    }

    fun duplicateBlock(blockId: String) {
        viewModelScope.launch {
            val sorted = _blocks.value.sortedBy { it.position }
            val index = sorted.indexOfFirst { it.id == blockId }
            if (index == -1) return@launch
            val source = sorted[index]
            val newBlockId = UUID.randomUUID().toString()
            val clonedItems = source.checklistItems?.mapIndexed { idx, item ->
                item.copy(id = UUID.randomUUID().toString(), blockId = newBlockId, position = idx)
            }
            val cloned = source.copy(
                id = newBlockId,
                checklistItems = clonedItems,
                position = index + 1
            )
            // Shift subsequent blocks
            sorted.drop(index + 1).forEachIndexed { offset, b ->
                contentBlockRepository.updateBlock(b.copy(position = index + 2 + offset))
            }
            contentBlockRepository.addBlock(cloned)
            touchUpdatedAt()
        }
    }

    fun moveBlockUp(blockId: String) {
        val sorted = _blocks.value.sortedBy { it.position }
        val idx = sorted.indexOfFirst { it.id == blockId }
        if (idx > 0) reorderSortedBlocks(sorted, idx, idx - 1)
    }

    fun moveBlockDown(blockId: String) {
        val sorted = _blocks.value.sortedBy { it.position }
        val idx = sorted.indexOfFirst { it.id == blockId }
        if (idx in 0 until sorted.lastIndex) reorderSortedBlocks(sorted, idx, idx + 1)
    }

    fun reorderBlocks(from: Int, to: Int) {
        val sorted = _blocks.value.sortedBy { it.position }
        reorderSortedBlocks(sorted, from, to)
    }

    private fun reorderSortedBlocks(sorted: List<ContentBlock>, from: Int, to: Int) {
        viewModelScope.launch {
            val currentList = sorted.toMutableList()
            if (from in currentList.indices && to in currentList.indices) {
                val item = currentList.removeAt(from)
                currentList.add(to, item)
                _blocks.value = currentList.mapIndexed { index, b -> b.copy(position = index) }
                currentList.forEachIndexed { index, block ->
                    if (block.position != index) {
                        contentBlockRepository.updateBlock(block.copy(position = index))
                    }
                }
                touchUpdatedAt()
            }
        }
    }

    fun applyTemplate(templateId: String) {
        viewModelScope.launch {
            val current = _timbo.value ?: return@launch
            when (templateId) {
                "meeting" -> {
                    if (current.title.isBlank() || current.title == "Untitled") {
                        timboRepository.updateTimbo(current.copy(title = "Meeting Notes", updatedAt = System.currentTimeMillis()))
                    }
                    addTemplateBlocks(
                        listOf(
                            BlockType.CALLOUT to NoteExportHelper.encodeCalloutContent("note", "Attendees & goal"),
                            BlockType.HEADING to "H2|Agenda & Discussion",
                            BlockType.TEXT to "",
                            BlockType.HEADING to "H2|Action Items",
                            BlockType.CHECKLIST to ""
                        )
                    )
                }
                "journal" -> {
                    if (current.title.isBlank() || current.title == "Untitled") {
                        timboRepository.updateTimbo(current.copy(title = "Daily Reflection", updatedAt = System.currentTimeMillis()))
                    }
                    addTemplateBlocks(
                        listOf(
                            BlockType.QUOTE to "What deserves my full attention today?",
                            BlockType.HEADING to "H2|Notes",
                            BlockType.TEXT to "",
                            BlockType.DIVIDER to "",
                            BlockType.HEADING to "H2|Top Priorities",
                            BlockType.CHECKLIST to ""
                        )
                    )
                }
                "tasks" -> {
                    if (current.title.isBlank() || current.title == "Untitled") {
                        timboRepository.updateTimbo(current.copy(title = "Task List", updatedAt = System.currentTimeMillis()))
                    }
                    addTemplateBlocks(
                        listOf(
                            BlockType.CALLOUT to NoteExportHelper.encodeCalloutContent("tip", "Focus on 3 outcomes today."),
                            BlockType.CHECKLIST to ""
                        )
                    )
                }
            }
        }
    }

    private suspend fun addTemplateBlocks(items: List<Pair<BlockType, String>>) {
        val basePos = (_blocks.value.maxOfOrNull { it.position } ?: -1) + 1
        items.forEachIndexed { index, (type, content) ->
            val blockId = UUID.randomUUID().toString()
            val block = ContentBlock(
                id = blockId,
                timboId = timboId,
                type = type,
                content = content,
                position = basePos + index
            )
            contentBlockRepository.addBlock(block)
            if (type == BlockType.CHECKLIST) {
                contentBlockRepository.addChecklistItem(
                    ChecklistItem(
                        id = UUID.randomUUID().toString(),
                        blockId = blockId,
                        text = "First task",
                        isChecked = false,
                        position = 0
                    )
                )
            }
        }
        touchUpdatedAt()
    }

    fun duplicateTimbo(onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val current = _timbo.value ?: return@launch
            val newId = UUID.randomUUID().toString()
            val now = System.currentTimeMillis()
            val copyTitle = if (current.title.isBlank()) "Untitled (Copy)" else "${current.title} (Copy)"
            val newTimbo = current.copy(
                id = newId,
                title = copyTitle,
                isPinned = false,
                alarm = null,
                createdAt = now,
                updatedAt = now
            )
            timboRepository.createTimbo(newTimbo)
            _blocks.value.sortedBy { it.position }.forEachIndexed { idx, block ->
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

    fun togglePin() {
        viewModelScope.launch {
            timbo.value?.let { current ->
                timboRepository.updateTimbo(
                    current.copy(isPinned = !current.isPinned, updatedAt = System.currentTimeMillis())
                )
            }
        }
    }

    fun setPinned(pinned: Boolean) {
        viewModelScope.launch {
            timbo.value?.let { current ->
                if (current.isPinned != pinned) {
                    timboRepository.updateTimbo(
                        current.copy(isPinned = pinned, updatedAt = System.currentTimeMillis())
                    )
                }
            }
        }
    }

    fun setAlarm(timeMillis: Long, repeat: AlarmRepeat) {
        viewModelScope.launch {
            timbo.value?.let { current ->
                val alarmInfo = AlarmInfo(timeMillis, repeat, "Timbo Bell")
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
            timbo.value?.alarm?.let { alarmScheduler.removeAlarm(timboId) }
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
            touchUpdatedAt()
        }
    }

    fun updateChecklistItemText(itemId: String, newText: String) {
        var targetItem: ChecklistItem? = null
        _blocks.value = _blocks.value.map { block ->
            if (block.checklistItems != null) {
                block.copy(
                    checklistItems = block.checklistItems.map { item ->
                        if (item.id == itemId) {
                            val updated = item.copy(text = newText)
                            targetItem = updated
                            updated
                        } else item
                    }
                )
            } else block
        }
        val itemToSave = targetItem ?: return
        pendingChecklistItemSaves[itemId]?.cancel()
        pendingChecklistItemSaves[itemId] = viewModelScope.launch {
            delay(350)
            contentBlockRepository.updateChecklistItem(itemToSave)
            pendingChecklistItemSaves.remove(itemId)
            touchUpdatedAt()
        }
    }

    fun deleteChecklistItem(itemId: String) {
        _blocks.value = _blocks.value.map { block ->
            if (block.checklistItems != null) {
                block.copy(checklistItems = block.checklistItems.filterNot { it.id == itemId })
            } else block
        }
        viewModelScope.launch {
            contentBlockRepository.deleteChecklistItem(itemId)
            touchUpdatedAt()
        }
    }

    fun clearCompletedChecklistItems(blockId: String) {
        val block = _blocks.value.find { it.id == blockId } ?: return
        val completedIds = block.checklistItems.orEmpty().filter { it.isChecked }.map { it.id }
        if (completedIds.isEmpty()) return
        _blocks.value = _blocks.value.map { b ->
            if (b.id == blockId) {
                b.copy(checklistItems = b.checklistItems.orEmpty().filterNot { it.isChecked })
            } else b
        }
        viewModelScope.launch {
            completedIds.forEach { contentBlockRepository.deleteChecklistItem(it) }
            touchUpdatedAt()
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
            touchUpdatedAt()
        }
    }

    private suspend fun touchUpdatedAt() {
        val current = _timbo.value ?: return
        timboRepository.updateTimbo(current.copy(updatedAt = System.currentTimeMillis()))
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
