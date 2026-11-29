package com.example.songwiki.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.songwiki.data.local.Author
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

    // Holds the song that is currently being edited (null if we are creating a new one).
    private val _songToEdit = MutableStateFlow<Song?>(null)
    val songToEdit: StateFlow<Song?> = _songToEdit.asStateFlow()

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

    // Sets the song to be edited. If null, the UI knows it's creating a new song.
    fun setSongToEdit(song: Song?) {
        _songToEdit.value = song
    }

    // ============================================================================
    // CREATE (Insert) OPERATIONS
    // ============================================================================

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

    // Adds a song along with an author. Creates the author if they don't exist.
    fun addSongWithAuthor(title: String, lyrics: String, context: String, rating: Int, authorName: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // 1. Check if author exists
                val existingAuthor = repository.getAuthorByName(authorName)

                val authorId: Int
                if (existingAuthor is DataResult.Success) {
                    authorId = existingAuthor.data.id
                } else {
                    // 2. Create new author if not found
                    val newAuthor = Author(fullName = authorName, country = "Unknown")
                    val newAuthorResult = repository.insertAuthor(newAuthor)
                    if (newAuthorResult is DataResult.Success) {
                        authorId = newAuthorResult.data.toInt()
                    } else {
                        _errorMessage.value = "Failed to create author."
                        _isLoading.value = false
                        return@launch
                    }
                }

                // 3. Create the song
                val newSong = Song(
                    title = title,
                    originalLyrics = lyrics,
                    context = context,
                    rating = rating,
                    authorId = authorId,
                    ownerId = 1 // Hardcoded admin ID for now
                )

                when (val result = repository.insertSong(newSong)) {
                    is DataResult.Success -> {
                        _isLoading.value = false
                        loadSongs() // Refresh list
                    }
                    is DataResult.Error -> {
                        _isLoading.value = false
                        _errorMessage.value = result.message
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    // ============================================================================
    // UPDATE OPERATIONS
    // ============================================================================

    // Updates an existing song and handles the DataResult (Success/Error).
    fun updateExistingSong(title: String, lyrics: String, context: String, rating: Int, authorName: String, originalSong: Song) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Check if author exists (or create if new)
                val existingAuthor = repository.getAuthorByName(authorName)
                val authorId: Int
                if (existingAuthor is DataResult.Success) {
                    authorId = existingAuthor.data.id
                } else {
                    val newAuthor = Author(fullName = authorName, country = "Unknown")
                    val newAuthorResult = repository.insertAuthor(newAuthor)
                    authorId = (newAuthorResult as DataResult.Success).data.toInt()
                }

                // Create the updated song object
                val updatedSong = originalSong.copy(
                    title = title,
                    originalLyrics = lyrics,
                    context = context,
                    rating = rating,
                    authorId = authorId
                )

                when (val result = repository.updateSong(updatedSong)) {
                    is DataResult.Success -> {
                        _isLoading.value = false
                        loadSongs() // Refresh list
                        _songToEdit.value = null // Reset edit mode
                    }
                    is DataResult.Error -> {
                        _isLoading.value = false
                        _errorMessage.value = result.message
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error updating: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    // ============================================================================
    // DELETE OPERATIONS
    // ============================================================================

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

    // ============================================================================
    // UTILITY FUNCTIONS
    // ============================================================================

    // Clears the error message from the UI state (so the UI can hide the error dialog).
    fun clearError() {
        _errorMessage.value = null
    }
}