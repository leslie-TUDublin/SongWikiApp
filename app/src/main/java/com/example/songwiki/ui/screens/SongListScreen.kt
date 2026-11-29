package com.example.songwiki.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.songwiki.R
import com.example.songwiki.data.local.Song
import com.example.songwiki.ui.ShakeDetector
import com.example.songwiki.ui.viewmodel.SongViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongListScreen(
    songViewModel: SongViewModel,
    onNavigateToAddSong: () -> Unit,
    onNavigateToEditSong: () -> Unit,
    onNavigateToDetail: (Song) -> Unit,
    onNavigateBack: () -> Unit
) {
    // ============================================================================
    // UI STATE (Catching the "Balls" thrown by the ViewModel Pitcher)
    // ============================================================================
    val songs by songViewModel.songs.collectAsState()
    val isLoading by songViewModel.isLoading.collectAsState()
    var selectedSong by remember { mutableStateOf<Song?>(null) }

    // ============================================================================
    // HARDWARE SENSOR: ACCELEROMETER ("Shake to get a random song")
    // ============================================================================
    val context = LocalContext.current

    // DisposableEffect safely turns the sensor ON when this screen opens
    // and turns it OFF when the user leaves the screen (prevents battery drain!).
    DisposableEffect(songs) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        // Create our custom seismograph listener
        val shakeDetector = ShakeDetector {
            if (songs.isNotEmpty()) {
                val randomSong = songs.random()
                onNavigateToDetail(randomSong) // Open random song details!
            }
        }

        // Start listening to phone movement
        accelerometer?.let {
            sensorManager.registerListener(shakeDetector, it, SensorManager.SENSOR_DELAY_UI)
        }

        // Cleanup when user navigates away
        onDispose {
            sensorManager.unregisterListener(shakeDetector)
        }
    }

    // ============================================================================
    // SCREEN LAYOUT
    // ============================================================================
    Scaffold(
        topBar = {
            TopAppBar(
                // Localized title from strings.xml (English / Spanish / Irish)
                title = { Text(stringResource(R.string.song_library_title)) },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) {
                        Text(stringResource(R.string.back_button))
                    }
                }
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
                    // --- LOCALIZED SHAKE HINT BANNER ---
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            ),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.shake_hint),
                                modifier = Modifier.padding(12.dp),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    // --- SONG CARDS LIST ---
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

                                // 2. Author ID
                                Text(
                                    text = "Author: Traditional Irish (ID: ${song.authorId})",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))

                                // 3. Context
                                Text(
                                    text = "Context: ${song.context}",
                                    fontSize = 14.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))

                                // 4. Rating
                                Text(text = "Rating: ${song.rating}/5", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }

        // ============================================================================
        // OPTIONS DIALOG (View Details / Edit / Delete)
        // ============================================================================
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