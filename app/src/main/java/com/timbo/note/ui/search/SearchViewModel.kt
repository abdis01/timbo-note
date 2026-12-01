package com.timbo.note.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.timbo.note.domain.model.BlockType
import com.timbo.note.domain.model.Folder
import com.timbo.note.domain.model.Timbo
import com.timbo.note.domain.repository.FolderRepository
import com.timbo.note.domain.repository.TimboRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*

enum class SearchFilter(val label: String) {
    ALL("All"),
    PINNED("Pinned"),
    CHECKLISTS("Checklists"),
    REMINDERS("Reminders")
}

data class SearchResults(
    val timbos: List<Timbo> = emptyList(),
    val folders: List<Folder> = emptyList()
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val timboRepository: TimboRepository,
    private val folderRepository: FolderRepository,
    private val userId: String
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _filter = MutableStateFlow(SearchFilter.ALL)
    val filter: StateFlow<SearchFilter> = _filter.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    val recentPinned: StateFlow<List<Timbo>> = timboRepository.getAllTimbos(userId)
        .map { list ->
            list.sortedWith(compareByDescending<Timbo> { it.isPinned }.thenByDescending { it.updatedAt }).take(6)
        }
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val results: StateFlow<SearchResults> = combine(
        _query.debounce(250),
        _filter
    ) { q, activeFilter -> q to activeFilter }
        .flatMapLatest { (q, activeFilter) ->
            if (q.isBlank() && activeFilter == SearchFilter.ALL) {
                _isSearching.value = false
                flowOf(SearchResults())
            } else {
                _isSearching.value = true
                val timbosFlow = if (q.isBlank()) {
                    timboRepository.getAllTimbos(userId)
                } else {
                    timboRepository.searchTimbos(userId, q)
                }
                val foldersFlow = if (q.isBlank()) {
                    flowOf(emptyList())
                } else {
                    folderRepository.getAllFolders(userId).map { folders ->
                        folders.filter {
                            it.date.contains(q, ignoreCase = true) ||
                                it.dayLabel.contains(q, ignoreCase = true)
                        }
                    }
                }
                combine(timbosFlow, foldersFlow) { timbos, folders ->
                    val filteredTimbos = when (activeFilter) {
                        SearchFilter.ALL -> timbos
                        SearchFilter.PINNED -> timbos.filter { it.isPinned }
                        SearchFilter.CHECKLISTS -> timbos.filter {
                            it.blocks.any { b -> b.type == BlockType.CHECKLIST || b.type == BlockType.RADIO_BUTTON }
                        }
                        SearchFilter.REMINDERS -> timbos.filter {
                            it.alarm != null || it.blocks.any { b -> b.type == BlockType.REMINDER }
                        }
                    }
                    _isSearching.value = false
                    SearchResults(filteredTimbos, folders)
                }.catch {
                    _isSearching.value = false
                    emit(SearchResults())
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SearchResults()
        )

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun onFilterChange(newFilter: SearchFilter) {
        _filter.value = newFilter
    }

    fun clearQuery() {
        _query.value = ""
    }

    class Factory(
        private val timboRepository: TimboRepository,
        private val folderRepository: FolderRepository,
        private val userId: String
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SearchViewModel(timboRepository, folderRepository, userId) as T
        }
    }
}
