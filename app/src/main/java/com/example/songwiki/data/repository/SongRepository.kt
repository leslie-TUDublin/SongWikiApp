package com.example.songwiki.data.repository

import com.example.songwiki.data.local.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch

// A custom Result wrapper to safely pass data OR error messages to the UI
sealed class DataResult<out T> {
    data class Success<T>(val data: T) : DataResult<T>()
    data class Error(val message: String) : DataResult<Nothing>()
}

// The Manager that connects the Database (DAO) with the UI (ViewModel)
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

    // Attempts to log in a user. Returns the user object if found, or null.
    suspend fun loginUser(username: String, password: String): User? {
        return try {
            userDao.login(username, password)
        } catch (e: Exception) {
            null // Return null if database throws an error
        }
    }

    // Registers a new user
    suspend fun registerUser(user: User): Boolean {
        return try {
            userDao.insertUser(user)
            true
        } catch (e: Exception) {
            false
        }
    }

    // ============================================================================
    // SONG OPERATIONS
    // ============================================================================

    fun getAllSongs(): Flow<List<Song>> = songDao.getAllSongs().catch { e -> emit(emptyList()) }

    fun getTopRatedSongs(): Flow<List<Song>> = songDao.getTopRatedSongs().catch { e -> emit(emptyList()) }

    fun searchSongs(query: String): Flow<List<Song>> = songDao.searchSongs(query).catch { e -> emit(emptyList()) }

    suspend fun getSongById(songId: Int): DataResult<Song> {
        return try {
            val song = songDao.getSongById(songId)
            if (song != null) DataResult.Success(song) else DataResult.Error("Song not found.")
        } catch (e: Exception) {
            DataResult.Error("Failed to load song details.")
        }
    }

    suspend fun insertSong(song: Song): DataResult<Long> {
        return try {
            DataResult.Success(songDao.insertSong(song))
        } catch (e: Exception) {
            DataResult.Error("Could not save the song.")
        }
    }

    suspend fun updateSong(song: Song): DataResult<Boolean> {
        return try {
            songDao.updateSong(song)
            DataResult.Success(true)
        } catch (e: Exception) {
            DataResult.Error("Failed to update the song.")
        }
    }

    suspend fun deleteSong(song: Song): DataResult<Boolean> {
        return try {
            songDao.deleteSong(song)
            DataResult.Success(true)
        } catch (e: Exception) {
            DataResult.Error("Could not delete the song.")
        }
    }

    // ============================================================================
    // AUTHOR OPERATIONS
    // ============================================================================

    suspend fun getAuthorByName(fullName: String): DataResult<Author> {
        return try {
            val author = authorDao.getAuthorByName(fullName)
            if (author != null) DataResult.Success(author) else DataResult.Error("Author not found.")
        } catch (e: Exception) {
            DataResult.Error("Database error while searching for the author.")
        }
    }

    suspend fun insertAuthor(author: Author): DataResult<Long> {
        return try {
            DataResult.Success(authorDao.insertAuthor(author))
        } catch (e: Exception) {
            DataResult.Error("Failed to add the author.")
        }
    }

    fun getAllAuthors(): Flow<List<Author>> = authorDao.getAllAuthors().catch { e -> emit(emptyList()) }

    // ============================================================================
    // PERFORMANCE & TRANSLATION OPERATIONS
    // ============================================================================

    fun getPerformancesForSong(songId: Int): Flow<List<Performance>> = performanceDao.getPerformancesForSong(songId).catch { e -> emit(emptyList()) }

    suspend fun insertPerformance(performance: Performance): DataResult<Boolean> {
        return try {
            performanceDao.insertPerformance(performance)
            DataResult.Success(true)
        } catch (e: Exception) {
            DataResult.Error("Failed to add the performance record.")
        }
    }

    suspend fun deletePerformance(performance: Performance): DataResult<Boolean> {
        return try {
            performanceDao.deletePerformance(performance)
            DataResult.Success(true)
        } catch (e: Exception) {
            DataResult.Error("Could not delete the performance.")
        }
    }

    fun getTranslationsForSong(songId: Int): Flow<List<Translation>> = translationDao.getTranslationsForSong(songId).catch { e -> emit(emptyList()) }

    suspend fun insertTranslation(translation: Translation): DataResult<Boolean> {
        return try {
            translationDao.insertTranslation(translation)
            DataResult.Success(true)
        } catch (e: Exception) {
            DataResult.Error("Failed to add the translation.")
        }
    }

    suspend fun deleteTranslation(translation: Translation): DataResult<Boolean> {
        return try {
            translationDao.deleteTranslation(translation)
            DataResult.Success(true)
        } catch (e: Exception) {
            DataResult.Error("Could not delete the translation.")
        }
    }
}