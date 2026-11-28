package com.example.songwiki.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.songwiki.data.local.Song
import com.example.songwiki.ui.viewmodel.SongViewModel

@Composable
fun AddEditSongScreen(
    songViewModel: SongViewModel,
    onNavigateBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var lyrics by remember { mutableStateOf("") }
    var authorName by remember { mutableStateOf("") }
    var context by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf("5") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Add New Song", fontSize = 28.sp, style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(8.dp))

        // Title Input
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Song Title *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Author Name Input (We will auto-create the author in DB later)
        OutlinedTextField(
            value = authorName,
            onValueChange = { authorName = it },
            label = { Text("Author Name *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Lyrics Input (Multiline)
        OutlinedTextField(
            value = lyrics,
            onValueChange = { lyrics = it },
            label = { Text("Original Lyrics *") },
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            maxLines = 10
        )

        // Context Input
        OutlinedTextField(
            value = context,
            onValueChange = { context = it },
            label = { Text("Historical Context") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            maxLines = 5
        )

        // Rating Input
        OutlinedTextField(
            value = rating,
            onValueChange = { rating = it },
            label = { Text("Rating (1-5)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Save Button
        Button(
            onClick = {
                if (title.isNotBlank() && lyrics.isNotBlank() && authorName.isNotBlank()) {
                    // Create a dummy Song object
                    // Note: In a real app, we would look up the author ID by name first
                    val newSong = Song(
                        title = title,
                        originalLyrics = lyrics,
                        context = context,
                        rating = rating.toIntOrNull() ?: 5,
                        authorId = 1, // Hardcoded for now (we'll fix later)
                        ownerId = 1  // Hardcoded for now
                    )
                    // Call ViewModel to save
                    songViewModel.addSong(newSong)
                    onNavigateBack() // Go back to list
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = title.isNotBlank() && lyrics.isNotBlank() && authorName.isNotBlank()
        ) {
            Text("Save Song", fontSize = 18.sp)
        }

        TextButton(onClick = onNavigateBack, modifier = Modifier.fillMaxWidth()) {
            Text("Cancel")
        }
    }
}