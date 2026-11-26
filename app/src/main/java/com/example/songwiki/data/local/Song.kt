package com.example.songwiki.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Core entity representing a song with its details, linked to an author and a user
@Entity(
    tableName = "songs",
    indices = [Index("authorId"), Index("ownerId")],
    foreignKeys = [
        ForeignKey(
            entity = Author::class,
            parentColumns = ["id"],
            childColumns = ["authorId"],
            onDelete = ForeignKey.CASCADE // If author is deleted, their songs are deleted
        ),
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["ownerId"],
            onDelete = ForeignKey.SET_NULL // If user is deleted, the song remains with a null owner
        )
    ]
)
data class Song(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val originalLyrics: String,
    val album: String? = null,
    val rating: Int = 0,
    val audioUrl: String? = null,
    val context: String,
    val authorId: Int,
    val ownerId: Int? = null // Nullable to support SET_NULL on user deletion
)
