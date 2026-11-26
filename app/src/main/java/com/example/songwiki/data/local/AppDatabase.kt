package com.example.songwiki.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// The main Room Database class that connects all entities and DAOs
@Database(
    entities = [User::class, Author::class, Song::class, Performance::class, Translation::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // Exposing DAOs so the Repository can access the database queries
    abstract fun userDao(): UserDao
    abstract fun authorDao(): AuthorDao
    abstract fun songDao(): SongDao
    abstract fun performanceDao(): PerformanceDao
    abstract fun translationDao(): TranslationDao

    // Singleton pattern to ensure only one instance of the database exists
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "songwiki_database"
                )
                    .fallbackToDestructiveMigration() // For development: drops and recreates DB on version change
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}