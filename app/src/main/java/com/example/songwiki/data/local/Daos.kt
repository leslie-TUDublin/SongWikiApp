package com.example.songwiki.data.local


import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// ============================================================================
// DAO for User operations
// ============================================================================
@Dao
interface UserDao {
    // Inserts a new user into the database (aborts if conflict occurs).
    // Executed by: Room/KSP built-in @Insert generator (no manual SQL needed).
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: User): Long

    // Authenticates a user by matching username and password.
    // Executed by: Custom SQL query defined for app login logic (verified at compile-time by Room/KSP).
    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    suspend fun login(username: String, password: String): User?

    // Retrieves a single user profile by their unique ID.
    // Executed by: Custom SQL query defined for app logic (verified by Room/KSP).
    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserById(userId: Int): User?
}

// ============================================================================
// DAO for Author operations
// ============================================================================
@Dao
interface AuthorDao {
    // Adds a new author to the database (ignores if a duplicate already exists).
    // Executed by: Room/KSP built-in @Insert generator.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAuthor(author: Author): Long

    // Finds a specific author by their exact full name.
    // Executed by: Custom SQL query defined for app logic (verified by Room/KSP).
    @Query("SELECT * FROM authors WHERE fullName = :fullName LIMIT 1")
    suspend fun getAuthorByName(fullName: String): Author?

    // Retrieves a live-updating list of all authors.
    // Executed by: Custom SQL query + Room Flow observer (auto-updates UI when data changes).
    @Query("SELECT * FROM authors")
    fun getAllAuthors(): Flow<List<Author>>
}

// ============================================================================
// DAO for Song operations
// ============================================================================
@Dao
interface SongDao {
    // Saves a new song or replaces an existing one with the same ID.
    // Executed by: Room/KSP built-in @Insert generator.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSong(song: Song): Long

    // Updates details of an existing song.
    // Executed by: Room/KSP built-in @Update generator (matches row by PrimaryKey).
    @Update
    suspend fun updateSong(song: Song)

    // Deletes a specific song from the database (also triggers CASCADE delete on performances/translations).
    // Executed by: Room/KSP built-in @Delete generator.
    @Delete
    suspend fun deleteSong(song: Song)

    // Retrieves all songs sorted alphabetically from A to Z.
    // Executed by: Custom SQL query + Room Flow observer.
    @Query("SELECT * FROM songs ORDER BY title ASC")
    fun getAllSongs(): Flow<List<Song>>

    // Retrieves full details of a single song by its ID.
    // Executed by: Custom SQL query defined for app logic (verified by Room/KSP).
    @Query("SELECT * FROM songs WHERE id = :songId")
    suspend fun getSongById(songId: Int): Song?

    // Searches for songs whose title contains the typed search query.
    // Executed by: Custom SQL query using LIKE operator + Room Flow observer.
    @Query("SELECT * FROM songs WHERE title LIKE '%' || :searchQuery || '%'")
    fun searchSongs(searchQuery: String): Flow<List<Song>>

    // Retrieves all songs written by a specific author, sorted alphabetically.
    // Executed by: Custom SQL query filtering by foreign key (authorId) + Room Flow observer.
    @Query("SELECT * FROM songs WHERE authorId = :authorId ORDER BY title ASC")
    fun getSongsByAuthor(authorId: Int): Flow<List<Song>>

    // Retrieves all songs sorted by rating from highest to lowest.
    // Executed by: Custom SQL query with DESC sorting + Room Flow observer.
    @Query("SELECT * FROM songs ORDER BY rating DESC")
    fun getTopRatedSongs(): Flow<List<Song>>

    // Retrieves all distinct songs performed by a specific performer (joins 'songs' and 'performances' tables).
    // Executed by: Custom SQL INNER JOIN query defined for app logic + Room Flow observer.
    @Query("""
        SELECT DISTINCT songs.* FROM songs 
        INNER JOIN performances ON songs.id = performances.songId 
        WHERE performances.performerName = :performerName 
        ORDER BY songs.title ASC
    """)
    fun getSongsByPerformer(performerName: String): Flow<List<Song>>
}

// ============================================================================
// DAO for Performance operations
// ============================================================================
@Dao
interface PerformanceDao {
    // Adds a new performance record or replaces an existing one.
    // Executed by: Room/KSP built-in @Insert generator.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPerformance(performance: Performance)

    // Updates an existing performance record.
    // Executed by: Room/KSP built-in @Update generator.
    @Update
    suspend fun updatePerformance(performance: Performance)

    // Deletes a specific performance record.
    // Executed by: Room/KSP built-in @Delete generator.
    @Delete
    suspend fun deletePerformance(performance: Performance)

    // Retrieves ALL performances for a specific song, sorted chronologically by year.
    // Executed by: Custom SQL query filtering by songId + Room Flow observer.
    @Query("SELECT * FROM performances WHERE songId = :songId ORDER BY year ASC")
    fun getPerformancesForSong(songId: Int): Flow<List<Performance>>
}

// ============================================================================
// DAO for Translation operations
// ============================================================================
@Dao
interface TranslationDao {
    // Adds a new song translation or replaces an existing one.
    // Executed by: Room/KSP built-in @Insert generator.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTranslation(translation: Translation)

    // Updates an existing translation.
    // Executed by: Room/KSP built-in @Update generator.
    @Update
    suspend fun updateTranslation(translation: Translation)

    // Deletes a specific translation.
    // Executed by: Room/KSP built-in @Delete generator.
    @Delete
    suspend fun deleteTranslation(translation: Translation)

    // Retrieves all available translations for a specific song.
    // Executed by: Custom SQL query filtering by songId + Room Flow observer.
    @Query("SELECT * FROM translations WHERE songId = :songId")
    fun getTranslationsForSong(songId: Int): Flow<List<Translation>>
}