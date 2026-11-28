package com.example.songwiki.ui.viewmodel



import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.songwiki.data.local.AppDatabase
import com.example.songwiki.data.repository.SongRepository

// The "HR Manager" that assembles the ViewModel with its required dependencies
class ViewModelFactory(private val context: Context) : ViewModelProvider.Factory {

    // This function is called when the UI needs a new ViewModel
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        // Check if the requested ViewModel is our SongViewModel
        if (modelClass.isAssignableFrom(SongViewModel::class.java)) {

            // Step 1: Build the Database connection (the Kitchen)
            val database = AppDatabase.getDatabase(context)

            // Step 2: Build the Repository (the Manager) by passing all DAOs
            val repository = SongRepository(
                database.userDao(),
                database.songDao(),
                database.authorDao(),
                database.performanceDao(),
                database.translationDao()
            )

            // Step 3: Hand over the Manager to the ViewModel (the DJ) and return it
            @Suppress("UNCHECKED_CAST")
            return SongViewModel(repository) as T
        }

        // If an unknown ViewModel is requested, throw an error (Bouncer)
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}