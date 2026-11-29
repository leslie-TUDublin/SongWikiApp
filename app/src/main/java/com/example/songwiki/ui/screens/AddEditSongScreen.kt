package com.example.songwiki.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.songwiki.R
import com.example.songwiki.ui.viewmodel.SongViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditSongScreen(
    songViewModel: SongViewModel,
    onNavigateBack: () -> Unit
) {
    // ============================================================================
    // UI STATE & EDIT MODE DETECTION
    // ============================================================================
    // Check if we are editing an existing song or creating a brand new one
    val songToEdit by songViewModel.songToEdit.collectAsState()
    val isEditing = songToEdit != null

    // State variables for the input fields (pre-filled if editing an existing song)
    var title by remember { mutableStateOf(songToEdit?.title ?: "") }
    var lyrics by remember { mutableStateOf(songToEdit?.originalLyrics ?: "") }
    var context by remember { mutableStateOf(songToEdit?.context ?: "") }
    var rating by remember { mutableStateOf((songToEdit?.rating ?: 5).toString()) }
    var authorName by remember { mutableStateOf("Traditional Irish") }

    // State to hold validation error message (Foolproofing)
    var validationError by remember { mutableStateOf<String?>(null) }

    // ============================================================================
    // FOOLPROOFING FUNCTION (Input Validation)
    // ============================================================================
    // Checks for spaces, symbols, AND gibberish words (no vowels like "ааа ттт ррр")
    fun isValidInput(text: String, minLength: Int = 3): Boolean {
        val trimmed = text.trim()

        // 1. Check if it's empty or too short
        if (trimmed.length < minLength) return false

        // 2. Check if it contains only spaces or symbols (no letters at all)
        if (trimmed.none { it.isLetter() }) return false

        // 3. "Smart Fool" Check: Ensure words have vowels (supports English, Ukrainian & Irish accents!)
        val vowels = "aeiouyAEIOUYаеиіоуАЕИІОУáéíóúÁÉÍÓÚ"
        val words = trimmed.split("\\s+".toRegex())

        // Ensure at least one word looks like a real word with vowels
        return words.any { word -> word.any { char -> char in vowels } }
    }

    // Dynamic localized title based on whether we are adding or editing
    val screenTitle = if (isEditing) {
        stringResource(R.string.edit_song_title)
    } else {
        stringResource(R.string.add_new_song)
    }

    // ============================================================================
    // SCREEN LAYOUT
    // ============================================================================
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(screenTitle) },
                navigationIcon = {
                    TextButton(onClick = {
                        songViewModel.setSongToEdit(null) // Clear edit state on exit
                        onNavigateBack()
                    }) {
                        Text(stringResource(R.string.back_button))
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
            Text(screenTitle, fontSize = 28.sp)

            // 1. Song Title Input
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; validationError = null },
                label = { Text(stringResource(R.string.song_title_label)) },
                modifier = Modifier.fillMaxWidth(),
                isError = validationError != null
            )

            // 2. Author Name Input
            OutlinedTextField(
                value = authorName,
                onValueChange = { authorName = it; validationError = null },
                label = { Text(stringResource(R.string.author_name_label)) },
                modifier = Modifier.fillMaxWidth(),
                isError = validationError != null
            )

            // 3. Original Lyrics Input
            OutlinedTextField(
                value = lyrics,
                onValueChange = { lyrics = it; validationError = null },
                label = { Text(stringResource(R.string.original_lyrics_label)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                maxLines = 10,
                isError = validationError != null
            )

            // 4. Historical Context Input (Optional)
            OutlinedTextField(
                value = context,
                onValueChange = { context = it },
                label = { Text(stringResource(R.string.historical_context_label)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                maxLines = 5
            )

            // 5. Rating Input (1 to 5)
            OutlinedTextField(
                value = rating,
                onValueChange = { rating = it; validationError = null },
                label = { Text(stringResource(R.string.rating_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                isError = validationError != null
            )

            // Show Error Message if validation fails
            if (validationError != null) {
                Text(text = validationError!!, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ============================================================================
            // SAVE / UPDATE BUTTON WITH VALIDATION
            // ============================================================================
            Button(
                onClick = {
                    // Step 1: Check for spaces, symbols, and gibberish in text fields
                    if (!isValidInput(title, minLength = 3)) {
                        validationError = "Title must be a real word (at least 3 letters, containing vowels)."
                    } else if (!isValidInput(authorName, minLength = 2)) {
                        validationError = "Author name must be a real name."
                    } else if (!isValidInput(lyrics, minLength = 5)) {
                        validationError = "Lyrics must contain actual words, not just random letters."
                    } else {
                        // Step 2: Check for nonsense rating (must be between 1 and 5)
                        val ratingInt = rating.toIntOrNull()
                        if (ratingInt == null || ratingInt < 1 || ratingInt > 5) {
                            validationError = "Rating must be a number between 1 and 5."
                        } else {
                            // ALL GOOD - Save new song or Update existing song in the DB!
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = if (isEditing) {
                        stringResource(R.string.update_song_button)
                    } else {
                        stringResource(R.string.save_song_button)
                    },
                    fontSize = 18.sp
                )
            }

            // Cancel Button
            TextButton(
                onClick = {
                    songViewModel.setSongToEdit(null) // Reset edit mode
                    onNavigateBack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.cancel_button))
            }
        }
    }
}