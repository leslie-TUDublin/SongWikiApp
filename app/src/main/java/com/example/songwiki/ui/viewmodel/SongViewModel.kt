package com.example.songwiki.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.songwiki.data.local.Author
import com.example.songwiki.data.local.Song
import com.example.songwiki.data.local.User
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

    // Holds the current text entered in the search bar (Restored from old version!).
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
    // AUTHENTICATION OPERATIONS (The "Bouncer" checking IDs at the door)
    // ============================================================================

    // Checks if username and password match a record in the database.
    // Uses a callback (onResult) to tell the UI whether to navigate forward or show an error.
    fun loginUser(username: String, password: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val user = repository.loginUser(username, password)
                _isLoading.value = false
                onResult(user != null) // true if user exists, false otherwise
            } catch (e: Exception) {
                _isLoading.value = false
                onResult(false)
            }
        }
    }

    // Registers a new user in the database.
    // Returns (true, null) on success, or (false, "Error message") if something goes wrong.
    fun registerUser(username: String, password: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Create new user (isAdmin = false by default for regular sign-ups)
                val newUser = User(username = username, password = password, isAdmin = false)

                // NOTE: Make sure your DAO/Repository rejects duplicate usernames!
                val success = repository.registerUser(newUser)

                _isLoading.value = false
                if (success) {
                    onResult(true, null)
                } else {
                    onResult(false, "Username already exists or failed to create user.")
                }
            } catch (e: Exception) {
                _isLoading.value = false
                onResult(false, "Error: ${e.message}")
            }
        }
    }

    // ============================================================================
    // SONG OPERATIONS (The "DJ" mixing the tracks)
    // ============================================================================

    // Fetches all songs from the Repository and updates the UI state.
    fun loadSongs() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getAllSongs().collect { songList ->
                _songs.value = songList
                _isLoading.value = false
            }
        }
    }

    // Sets which song the user clicked to edit (or null to clear).
    fun setSongToEdit(song: Song?) {
        _songToEdit.value = song
    }

    // Finds an existing author or creates a new one, then saves the new song to the DB.
    fun addSongWithAuthor(title: String, lyrics: String, context: String, rating: Int, authorName: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val existingAuthor = repository.getAuthorByName(authorName)
                val authorId = if (existingAuthor is DataResult.Success) {
                    existingAuthor.data.id
                } else {
                    val newAuthor = Author(fullName = authorName, country = "Unknown")
                    (repository.insertAuthor(newAuthor) as DataResult.Success).data.toInt()
                }

                val newSong = Song(
                    title = title,
                    originalLyrics = lyrics,
                    context = context,
                    rating = rating,
                    authorId = authorId,
                    ownerId = 1
                )
                repository.insertSong(newSong)
                _isLoading.value = false
                loadSongs()
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    // Updates an existing song's details and links it to the updated/existing author.
    fun updateExistingSong(title: String, lyrics: String, context: String, rating: Int, authorName: String, originalSong: Song) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val existingAuthor = repository.getAuthorByName(authorName)
                val authorId = if (existingAuthor is DataResult.Success) {
                    existingAuthor.data.id
                } else {
                    val newAuthor = Author(fullName = authorName, country = "Unknown")
                    (repository.insertAuthor(newAuthor) as DataResult.Success).data.toInt()
                }

                val updatedSong = originalSong.copy(
                    title = title,
                    originalLyrics = lyrics,
                    context = context,
                    rating = rating,
                    authorId = authorId
                )
                repository.updateSong(updatedSong)
                _isLoading.value = false
                loadSongs()
                _songToEdit.value = null
            } catch (e: Exception) {
                _errorMessage.value = "Error updating: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    // Removes a song from the database and refreshes the list.
    fun deleteSong(song: Song) {
        viewModelScope.launch {
            repository.deleteSong(song)
            loadSongs()
        }
    }

    // Clears the current error message after the UI has shown it.
    fun clearError() {
        _errorMessage.value = null
    }
}