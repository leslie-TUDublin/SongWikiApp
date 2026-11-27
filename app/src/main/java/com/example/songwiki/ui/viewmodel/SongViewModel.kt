package com.example.songwiki.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.songwiki.data.local.Song
import com.example.songwiki.data.repository.DataResult
import com.example.songwiki.data.repository.SongRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ViewModel acts as the "Pitcher" throwing data (StateFlow) to the UI "Catcher"
class SongViewModel(private val repository: SongRepository) : ViewModel() {

    // ============================================================================
    // UI STATE (The "Balls" that the Pitcher throws)
    // ============================================================================

    // Holds the list of songs to be displayed on the screen.
    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs: StateFlow<List<Song>> = _songs.asStateFlow()

    // Holds the loading state (true = spinner is visible, false = hidden).
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Holds the error message to show to the user (e.g., "Failed to load").
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Holds the current text entered in the search bar.
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // ============================================================================
    // INITIALIZATION
    // ============================================================================

    // Automatically loads songs when the ViewModel is created.
    init {
        loadSongs()
    }

    // ============================================================================
    // SONG OPERATIONS (The "DJ" mixing the tracks)
    // ============================================================================

    // Fetches all songs from the Repository and updates the UI state.
    // Uses viewModelScope to launch a coroutine (non-blocking background work).
    fun loadSongs() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            repository.getAllSongs()
                .collect { songList ->
                    _songs.value = songList
                    _isLoading.value = false
                }
        }
    }

    // Updates the search query and fetches matching songs from the Repository.
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            if (query.isEmpty()) {
                loadSongs() // Reload all songs if search bar is empty
            } else {
                repository.searchSongs(query)
                    .collect { songList ->
                        _songs.value = songList
                    }
            }
        }
    }

    // Adds a new song to the database and handles the DataResult (Success/Error).
    fun addSong(song: Song) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = repository.insertSong(song)) {
                is DataResult.Success -> {
                    _isLoading.value = false
                    loadSongs() // Refresh the list after adding
                }
                is DataResult.Error -> {
                    _isLoading.value = false
                    _errorMessage.value = result.message // Throw the error ball to the UI
                }
            }
        }
    }

    // Deletes a song from the database and handles the DataResult (Success/Error).
    fun deleteSong(song: Song) {
        viewModelScope.launch {
            when (val result = repository.deleteSong(song)) {
                is DataResult.Success -> {
                    loadSongs() // Refresh the list after deletion
                }
                is DataResult.Error -> {
                    _errorMessage.value = result.message // Show the error to the user
                }
            }
        }
    }

    // Clears the error message from the UI state (so the UI can hide the error dialog).
    fun clearError() {
        _errorMessage.value = null
    }
}