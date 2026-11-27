package com.example.songwiki.data.repository

import com.example.songwiki.data.local.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch

// A custom Result wrapper to safely pass either valid data OR user-friendly error messages to the UI.
// Prevents the app from crashing when database errors occur.
sealed class DataResult<out T> {
    data class Success<T>(val data: T) : DataResult<T>()
    data class Error(val message: String) : DataResult<Nothing>()
}

// The Repository acts as a clean, safe bridge between the local Database (DAOs) and the UI (ViewModels).
class SongRepository(
    private val userDao: UserDao,
    private val songDao: SongDao,
    private val authorDao: AuthorDao,
    private val performanceDao: PerformanceDao,
    private val translationDao: TranslationDao
) {

    // ============================================================================
    // USER OPERATIONS
    // ============================================================================

    // Authenticates a user in a background thread (suspend).
    // Returns Success with the User object, or Error if credentials do not match or DB fails.
    suspend fun loginUser(username: String, password: String): DataResult<User> {
        return try {
            val user = userDao.login(username, password)
            if (user != null) {
                DataResult.Success(user)
            } else {
                DataResult.Error("Invalid username or password. Please try again.")
            }
        } catch (e: Exception) {
            DataResult.Error("Database error: Could not connect. ${e.localizedMessage}")
        }
    }

    // Registers a new user account.
    // Catches database conflicts (e.g., if the username is already taken).
    suspend fun registerUser(user: User): DataResult<Boolean> {
        return try {
            userDao.insertUser(user)
            DataResult.Success(true)
        } catch (e: Exception) {
            DataResult.Error("Registration failed. Username might already exist.")
        }
    }

    // ============================================================================
    // SONG OPERATIONS (Flow streams handle background threads & live updates automatically)
    // ============================================================================

    // Retrieves all songs sorted alphabetically as a reactive stream.
    // Uses .catch as a safety net to emit an empty list instead of crashing if reading fails.
    fun getAllSongs(): Flow<List<Song>> = songDao.getAllSongs()
        .catch { e -> emit(emptyList()) }

    // Retrieves songs sorted by rating from highest to lowest.
    fun getTopRatedSongs(): Flow<List<Song>> = songDao.getTopRatedSongs()
        .catch { e -> emit(emptyList()) }

    // Searches for songs whose title matches the search query.
    fun searchSongs(query: String): Flow<List<Song>> = songDao.searchSongs(query)
        .catch { e -> emit(emptyList()) }

    // Retrieves all songs written by a specific author (filtered by authorId).
    fun getSongsByAuthor(authorId: Int): Flow<List<Song>> = songDao.getSongsByAuthor(authorId)
        .catch { e -> emit(emptyList()) }

    // Retrieves all distinct songs performed by a specific performer (uses SQL INNER JOIN in DAO).
    fun getSongsByPerformer(performerName: String): Flow<List<Song>> = songDao.getSongsByPerformer(performerName)
        .catch { e -> emit(emptyList()) }

    // Fetches a single song by its unique ID.
    // Uses suspend and try-catch because it returns a single snapshot rather than a continuous stream.
    suspend fun getSongById(songId: Int): DataResult<Song> {
        return try {
            val song = songDao.getSongById(songId)
            if (song != null) {
                DataResult.Success(song)
            } else {
                DataResult.Error("Song not found in the database.")
            }
        } catch (e: Exception) {
            DataResult.Error("Failed to load song details.")
        }
    }

    // Inserts a new song into the database and returns its generated row ID.
    // Catches write errors (e.g., invalid foreign key for authorId).
    suspend fun insertSong(song: Song): DataResult<Long> {
        return try {
            val id = songDao.insertSong(song)
            DataResult.Success(id)
        } catch (e: Exception) {
            DataResult.Error("Could not save the song. Please check your inputs.")
        }
    }

    // Updates an existing song's details.
    suspend fun updateSong(song: Song): DataResult<Boolean> {
        return try {
            songDao.updateSong(song)
            DataResult.Success(true)
        } catch (e: Exception) {
            DataResult.Error("Failed to update the song.")
        }
    }

    // Deletes a song from the database (also cascades to its performances and translations).
    suspend fun deleteSong(song: Song): DataResult<Boolean> {
        return try {
            songDao.deleteSong(song)
            DataResult.Success(true)
        } catch (e: Exception) {
            DataResult.Error("Could not delete the song. It might be linked to other records.")
        }
    }

    // ============================================================================
    // AUTHOR OPERATIONS
    // ============================================================================

    // Searches for a specific author by their exact full name.
    suspend fun getAuthorByName(fullName: String): DataResult<Author> {
        return try {
            val author = authorDao.getAuthorByName(fullName)
            if (author != null) {
                DataResult.Success(author)
            } else {
                DataResult.Error("Author not found.")
            }
        } catch (e: Exception) {
            DataResult.Error("Database error while searching for the author.")
        }
    }

    // Adds a new author to the database and returns their generated ID.
    suspend fun insertAuthor(author: Author): DataResult<Long> {
        return try {
            DataResult.Success(authorDao.insertAuthor(author))
        } catch (e: Exception) {
            DataResult.Error("Failed to add the author.")
        }
    }

    // Retrieves a live-updating list of all authors.
    fun getAllAuthors(): Flow<List<Author>> = authorDao.getAllAuthors()
        .catch { e -> emit(emptyList()) }

    // ============================================================================
    // PERFORMANCE & TRANSLATION OPERATIONS
    // ============================================================================

    // Retrieves all performances for a specific song, ordered by year.
    fun getPerformancesForSong(songId: Int): Flow<List<Performance>> = performanceDao.getPerformancesForSong(songId)
        .catch { e -> emit(emptyList()) }

    // Adds a new performance record for a song.
    suspend fun insertPerformance(performance: Performance): DataResult<Boolean> {
        return try {
            performanceDao.insertPerformance(performance)
            DataResult.Success(true)
        } catch (e: Exception) {
            DataResult.Error("Failed to add the performance record.")
        }
    }

    // Updates an existing performance record (e.g., fixing performer name or year).
    suspend fun updatePerformance(performance: Performance): DataResult<Boolean> {
        return try {
            performanceDao.updatePerformance(performance)
            DataResult.Success(true)
        } catch (e: Exception) {
            DataResult.Error("Failed to update the performance record.")
        }
    }

    // Deletes a specific performance record.
    suspend fun deletePerformance(performance: Performance): DataResult<Boolean> {
        return try {
            performanceDao.deletePerformance(performance)
            DataResult.Success(true)
        } catch (e: Exception) {
            DataResult.Error("Could not delete the performance.")
        }
    }

    // Retrieves all translations available for a specific song.
    fun getTranslationsForSong(songId: Int): Flow<List<Translation>> = translationDao.getTranslationsForSong(songId)
        .catch { e -> emit(emptyList()) }

    // Adds a new translation for a song.
    suspend fun insertTranslation(translation: Translation): DataResult<Boolean> {
        return try {
            translationDao.insertTranslation(translation)
            DataResult.Success(true)
        } catch (e: Exception) {
            DataResult.Error("Failed to add the translation.")
        }
    }

    // Updates an existing translation (e.g., editing translated text or language).
    suspend fun updateTranslation(translation: Translation): DataResult<Boolean> {
        return try {
            translationDao.updateTranslation(translation)
            DataResult.Success(true)
        } catch (e: Exception) {
            DataResult.Error("Failed to update the translation.")
        }
    }

    // Deletes a specific translation record.
    suspend fun deleteTranslation(translation: Translation): DataResult<Boolean> {
        return try {
            translationDao.deleteTranslation(translation)
            DataResult.Success(true)
        } catch (e: Exception) {
            DataResult.Error("Could not delete the translation.")
        }
    }
}