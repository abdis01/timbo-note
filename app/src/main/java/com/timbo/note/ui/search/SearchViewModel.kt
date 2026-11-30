package com.timbo.note.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.timbo.note.domain.model.Folder
import com.timbo.note.domain.model.Timbo
import com.timbo.note.domain.repository.FolderRepository
import com.timbo.note.domain.repository.TimboRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SearchResults(
    val timbos: List<Timbo> = emptyList(),
    val folders: List<Folder> = emptyList()
)

@OptIn(FlowPreview::class, kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val timboRepository: TimboRepository,
    private val folderRepository: FolderRepository,
    private val userId: String
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query = _query.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching = _isSearching.asStateFlow()

    val results: StateFlow<SearchResults> = _query
        .debounce(300)
        .flatMapLatest { q ->
            if (q.isBlank()) {
                flowOf(SearchResults())
            } else {
                _isSearching.value = true
                combine(
                    timboRepository.searchTimbos(userId, q),
                    folderRepository.getAllFolders(userId).map { folders -> 
                        folders.filter { it.date.contains(q, ignoreCase = true) }
                    }
                ) { timbos, folders ->
                    _isSearching.value = false
                    SearchResults(timbos, folders)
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
