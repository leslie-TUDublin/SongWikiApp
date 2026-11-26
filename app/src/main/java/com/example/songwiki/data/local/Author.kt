package com.example.songwiki.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Entity representing a songwriter or composer
@Entity(tableName = "authors")
data class Author(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val country: String
)
