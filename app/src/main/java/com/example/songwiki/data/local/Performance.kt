package com.example.songwiki.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Entity representing a specific performance of a song by an artist in a given year
@Entity(
    tableName = "performances",
    indices = [Index("songId")],
    foreignKeys = [
        ForeignKey(
            entity = Song::class,
            parentColumns = ["id"],
            childColumns = ["songId"],
            onDelete = ForeignKey.CASCADE // If the song is deleted, its performances are deleted
        )
    ]
)
data class Performance(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val songId: Int,
    val performerName: String,
    val year: Int
)
