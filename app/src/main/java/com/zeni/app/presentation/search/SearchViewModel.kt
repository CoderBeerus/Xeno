package com.zeni.app.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zeni.app.domain.model.Anime
import com.zeni.app.domain.repository.MetadataRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: MetadataRepository
) : ViewModel() {

    private val _searchResults = MutableStateFlow<List<Anime>>(emptyList())
    val searchResults: StateFlow<List<Anime>> = _searchResults

    fun search(query: String) {
        viewModelScope.launch {
            if (query.isNotEmpty()) {
                _searchResults.value = repository.searchAnime(query)
            } else {
                _searchResults.value = emptyList()
            }
        }
    }
}
