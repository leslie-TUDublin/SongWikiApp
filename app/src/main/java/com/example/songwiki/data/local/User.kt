package com.example.songwiki.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Entity representing a user in the system (both regular users and admins)
@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val password: String,
    val isAdmin: Boolean = false
)
