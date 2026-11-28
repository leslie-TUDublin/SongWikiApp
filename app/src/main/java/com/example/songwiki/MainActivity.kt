package com.example.songwiki

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.songwiki.ui.screens.AddEditSongScreen
import com.example.songwiki.ui.screens.HomeScreen
import com.example.songwiki.ui.screens.LoginScreen
import com.example.songwiki.ui.screens.SongListScreen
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

    // The Factory creates the ViewModel once, and all screens share it
    val songViewModel: SongViewModel = viewModel(factory = ViewModelFactory(context))

    Scaffold { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "login", // Start at the Bouncer's door
            modifier = Modifier.padding(innerPadding)
        ) {
            // 1. Login Route
            composable("login") {
                LoginScreen(
                    songViewModel = songViewModel,
                    onLoginSuccess = {
                        // If login is successful, go to home and CLEAR the login screen from history
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { /* To be added later */ }
                )
            }

            // 2. Home Route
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

            // Placeholders for next screens
            composable("song_list") {
                SongListScreen(
                    songViewModel = songViewModel,
                    onNavigateToAddSong = { navController.navigate("add_song") },
                    onNavigateBack = { navController.navigate("home") }
                )
            }

            composable("add_song") {
                AddEditSongScreen(
                    songViewModel = songViewModel,
                    onNavigateBack = { navController.navigate("song_list") }
                )
            }
        }
    }
}