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
import com.example.songwiki.ui.viewmodel.SongViewModel
import androidx.compose.material3.TopAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditSongScreen(
    songViewModel: SongViewModel,
    onNavigateBack: () -> Unit
) {
    // Check if we are editing an existing song or creating a new one
    val songToEdit by songViewModel.songToEdit.collectAsState()
    val isEditing = songToEdit != null

    // State variables for the input fields
    var title by remember { mutableStateOf(songToEdit?.title ?: "") }
    var lyrics by remember { mutableStateOf(songToEdit?.originalLyrics ?: "") }
    var context by remember { mutableStateOf(songToEdit?.context ?: "") }
    var rating by remember { mutableStateOf((songToEdit?.rating ?: 5).toString()) }
    var authorName by remember { mutableStateOf("Traditional Irish") }

    // State to hold validation error message (Foolproofing)
    var validationError by remember { mutableStateOf<String?>(null) }

    // --- FOOLPROOFING FUNCTION ---
    // Checks for spaces, symbols, AND gibberish words (no vowels like "ааа ттт ррр")
    fun isValidInput(text: String, minLength: Int = 3): Boolean {
        val trimmed = text.trim()

        // 1. Check if it's empty or too short
        if (trimmed.length < minLength) return false

        // 2. Check if it contains only spaces or symbols (no letters at all)
        if (trimmed.none { it.isLetter() }) return false

        // 3. "Smart Fool" Check: Ensure words have vowels (prevents "ааа ттт ррр")
        val vowels = "aeiouyAEIOUYаеиіоуАЕИІОУ"
        val words = trimmed.split("\\s+".toRegex())

        // If the user typed multiple words, check if at least one looks like a real word
        return words.any { word -> word.any { char -> char in vowels } }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Song" else "Add New Song") },
                navigationIcon = {
                    TextButton(onClick = {
                        songViewModel.setSongToEdit(null)
                        onNavigateBack()
                    }) {
                        Text("Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        Text(if (isEditing) "Edit Song" else "Add New Song", fontSize = 28.sp)

        OutlinedTextField(
            value = title,
            onValueChange = { title = it; validationError = null },
            label = { Text("Song Title *") },
            modifier = Modifier.fillMaxWidth(),
            isError = validationError != null
        )

        OutlinedTextField(
            value = authorName,
            onValueChange = { authorName = it; validationError = null },
            label = { Text("Author Name *") },
            modifier = Modifier.fillMaxWidth(),
            isError = validationError != null
        )

        OutlinedTextField(
            value = lyrics,
            onValueChange = { lyrics = it; validationError = null },
            label = { Text("Original Lyrics *") },
            modifier = Modifier.fillMaxWidth().height(150.dp),
            maxLines = 10,
            isError = validationError != null
        )

        OutlinedTextField(
            value = context,
            onValueChange = { context = it },
            label = { Text("Historical Context") },
            modifier = Modifier.fillMaxWidth().height(100.dp),
            maxLines = 5
        )

        OutlinedTextField(
            value = rating,
            onValueChange = { rating = it; validationError = null },
            label = { Text("Rating (1-5)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            isError = validationError != null
        )

        // Show Error Message if validation fails
        if (validationError != null) {
            Text(text = validationError!!, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                // 1. Check for spaces, symbols, and gibberish in text fields
                if (!isValidInput(title, minLength = 3)) {
                    validationError = "Title must be a real word (at least 3 letters, containing vowels)."
                } else if (!isValidInput(authorName, minLength = 2)) {
                    validationError = "Author name must be a real name."
                } else if (!isValidInput(lyrics, minLength = 5)) {
                    validationError = "Lyrics must contain actual words, not just random letters."
                } else {
                    // 2. Check for nonsense rating (must be between 1 and 5)
                    val ratingInt = rating.toIntOrNull()
                    if (ratingInt == null || ratingInt < 1 || ratingInt > 5) {
                        validationError = "Rating must be a number between 1 and 5."
                    } else {
                        // ALL GOOD - Save or Update the song!
                        if (isEditing) {
                            songViewModel.updateExistingSong(
                                title, lyrics, context, ratingInt, authorName, songToEdit!!
                            )
                        } else {
                            songViewModel.addSongWithAuthor(
                                title, lyrics, context, ratingInt, authorName
                            )
                        }
                        onNavigateBack()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text(if (isEditing) "Update Song" else "Save Song", fontSize = 18.sp)
        }

        TextButton(onClick = {
            songViewModel.setSongToEdit(null) // Reset edit mode
            onNavigateBack()
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Cancel")
        }
    }
} }