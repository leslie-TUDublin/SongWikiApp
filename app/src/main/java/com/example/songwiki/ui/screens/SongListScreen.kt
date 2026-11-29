package com.example.songwiki.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.songwiki.data.local.Song
import com.example.songwiki.ui.viewmodel.SongViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongListScreen(
    songViewModel: SongViewModel,
    onNavigateToAddSong: () -> Unit,
    onNavigateToEditSong: () -> Unit,
    onNavigateToDetail: (Song) -> Unit, // NEW PARAMETER
    onNavigateBack: () -> Unit
) {
    val songs by songViewModel.songs.collectAsState()
    val isLoading by songViewModel.isLoading.collectAsState()

    var selectedSong by remember { mutableStateOf<Song?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SongWiki Library") },
                navigationIcon = { TextButton(onClick = onNavigateBack) { Text("Back") } }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                songViewModel.setSongToEdit(null)
                onNavigateToAddSong()
            }) {
                Text("+", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (songs.isEmpty()) {
                Text("No songs yet. Tap '+' to add one!", modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(songs) { song ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedSong = song },
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                // 1. Title
                                Text(text = song.title, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                Spacer(modifier = Modifier.height(4.dp))

                                // 2. Author (Placeholder since we only have authorId in Song)
                                // In a real app, you'd fetch the Author name via AuthorDao
                                Text(text = "Author: Traditional Irish (ID: ${song.authorId})", fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary)
                                Spacer(modifier = Modifier.height(4.dp))

                                // 3. Context
                                Text(text = "Context: ${song.context}", fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Spacer(modifier = Modifier.height(4.dp))

                                // 4. Rating
                                Text(text = "Rating: ${song.rating}/5", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }

        // Options Dialog (Edit / Delete / View Details)
        if (selectedSong != null) {
            AlertDialog(
                onDismissRequest = { selectedSong = null },
                title = { Text(selectedSong!!.title) },
                text = { Text("What would you like to do with this song?") },
                confirmButton = {
                    // VIEW DETAILS BUTTON
                    TextButton(onClick = {
                        val songToView = selectedSong
                        selectedSong = null
                        if (songToView != null) {
                            onNavigateToDetail(songToView)
                        }
                    }) {
                        Text("View Details")
                    }
                },
                dismissButton = {
                    Row {
                        // EDIT BUTTON
                        TextButton(onClick = {
                            songViewModel.setSongToEdit(selectedSong)
                            selectedSong = null
                            onNavigateToEditSong()
                        }) {
                            Text("Edit")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        // DELETE BUTTON
                        TextButton(onClick = {
                            songViewModel.deleteSong(selectedSong!!)
                            selectedSong = null
                        }) {
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            )
        }
    }
}