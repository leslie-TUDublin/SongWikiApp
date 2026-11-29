package com.example.songwiki

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.songwiki.ui.screens.*
import com.example.songwiki.ui.theme.SongWikiTheme
import com.example.songwiki.ui.viewmodel.SongViewModel
import com.example.songwiki.ui.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SongWikiTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val songViewModel: SongViewModel = viewModel(factory = ViewModelFactory(context))

    Scaffold { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "login",
            modifier = Modifier.padding(innerPadding)
        ) {
            // 1. Login Route
            composable("login") {
                LoginScreen(
                    songViewModel = songViewModel,
                    onLoginSuccess = {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate("register")
                    }
                )
            }

            // 2. Register Route (NEW)
            composable("register") {
                RegisterScreen(
                    songViewModel = songViewModel,
                    onRegisterSuccess = {
                        // After successful registration, go back to login
                        navController.navigate("login") {
                            popUpTo("register") { inclusive = true }
                        }
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            // 3. Home Route
            composable("home") {
                HomeScreen(
                    onNavigateToSongList = { navController.navigate("song_list") },
                    onNavigateToAddSong = { navController.navigate("add_song") },
                    onNavigateToLogin = {
                        navController.navigate("login") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                )
            }

            // 4. Song List Route
            composable("song_list") {
                SongListScreen(
                    songViewModel = songViewModel,
                    onNavigateToAddSong = { navController.navigate("add_song") },
                    onNavigateToEditSong = { navController.navigate("add_song") },
                    onNavigateToDetail = { song ->
                        navController.navigate("song_detail/${song.id}")
                    },
                    onNavigateBack = { navController.navigate("home") }
                )
            }

            // 5. Add/Edit Route
            composable("add_song") {
                AddEditSongScreen(
                    songViewModel = songViewModel,
                    onNavigateBack = { navController.navigate("song_list") }
                )
            }

            // 6. Song Detail Route
            composable("song_detail/{songId}") { backStackEntry ->
                val songId = backStackEntry.arguments?.getString("songId")?.toIntOrNull()
                val songs by songViewModel.songs.collectAsState()
                val selectedSong = songs.find { it.id == songId }

                if (selectedSong != null) {
                    SongDetailScreen(
                        song = selectedSong,
                        onNavigateBack = { navController.popBackStack() }
                    )
                } else {
                    Text("Song not found")
                }
            }
        }
    }
}
