package com.example.songwiki.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.songwiki.R
import com.example.songwiki.data.LyricsApi
import com.example.songwiki.data.local.Song
import kotlinx.coroutines.launch
import retrofit2.HttpException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongDetailScreen(
    song: Song,
    onNavigateBack: () -> Unit
) {
    // ============================================================================
    // UI STATE & NETWORK VARIABLES
    // ============================================================================
    // State for manual artist name input required by the Lyrics.ovh API
    var artistInput by remember { mutableStateOf("") }

    // UI states for managing the network request lifecycle
    var fetchedLyrics by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Coroutine scope tied to this Composable's lifecycle for background network calls
    val coroutineScope = rememberCoroutineScope()
    // Remember the Retrofit API instance across recompositions
    val lyricsApi = remember { LyricsApi.create() }

    // ============================================================================
    // SCREEN LAYOUT
    // ============================================================================
    Scaffold(
        topBar = {
            TopAppBar(
                // Localized Screen Title ("Song Details")
                title = { Text(stringResource(R.string.song_details_title)) },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) {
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
                .verticalScroll(rememberScrollState())
        ) {
            // ============================================================================
            // LOCAL DATABASE DETAILS (From Room DB)
            // ============================================================================
            Text(text = song.title, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Rating: ${song.rating}/5",
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Localized label ("Local Lyrics:")
            Text(text = stringResource(R.string.local_lyrics_label), fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = song.originalLyrics, fontSize = 16.sp)

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            // ============================================================================
            // ONLINE LYRICS SEARCH SECTION (Retrofit REST API)
            // ============================================================================
            Text(
                text = stringResource(R.string.online_lookup_title),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Input field allowing the user to type the real artist's name
            OutlinedTextField(
                value = artistInput,
                onValueChange = {
                    artistInput = it
                    errorMessage = null // Clear previous errors when user types
                },
                label = { Text(stringResource(R.string.enter_artist_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Button to trigger the Retrofit network request
            Button(
                onClick = {
                    // Foolproofing: Validate that the user entered an artist name before calling the API
                    if (artistInput.isBlank()) {
                        errorMessage = "Please enter an artist name first."
                        return@Button
                    }

                    isLoading = true
                    errorMessage = null
                    fetchedLyrics = null

                    // Launch a coroutine so the network request does not block the UI thread
                    coroutineScope.launch {
                        try {
                            val response = lyricsApi.getLyrics(
                                artist = artistInput.trim(),
                                title = song.title.trim()
                            )
                            fetchedLyrics = response.lyrics ?: "Lyrics not found on server."
                        } catch (e: HttpException) {
                            // Handles HTTP status codes like 404 (Song/Artist not found)
                            errorMessage = if (e.code() == 404) {
                                "Lyrics not found for '${song.title}' by '$artistInput'."
                            } else {
                                "Server error (Code: ${e.code()}). Try again later."
                            }
                        } catch (e: Exception) {
                            // Handles connectivity issues (e.g., no internet, timeout)
                            errorMessage = "Network Error: Check your internet connection."
                        } finally {
                            // Always hide the loading spinner when the request finishes
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Text(stringResource(R.string.search_lyrics_button), fontSize = 18.sp)
                }
            }

            // ============================================================================
            // NETWORK RESPONSE DISPLAY
            // ============================================================================
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Medium
                )
            }

            if (fetchedLyrics != null) {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = stringResource(R.string.lyrics_from_internet),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = fetchedLyrics!!, fontSize = 16.sp)
            }

            // Extra bottom padding so the last lines scroll cleanly above the screen edge
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}