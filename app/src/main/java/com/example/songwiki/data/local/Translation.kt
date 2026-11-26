package com.example.songwiki.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Entity representing a translated version of a song's lyrics
@Entity(
    tableName = "translations",
    indices = [Index("songId")],
    foreignKeys = [
        ForeignKey(
            entity = Song::class,
            parentColumns = ["id"],
            childColumns = ["songId"],
            onDelete = ForeignKey.CASCADE // If the song is deleted, its translations are deleted
        )
    ]
)
data class Translation(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val songId: Int,
    val language: String,
    val translatedLyrics: String,
    val translationType: String // e.g., "Literary" or "Literal"
)
