package com.example.notesapp

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.notesapp.navigation.AppNavGraph
import com.example.notesapp.notifications.NotificationHelper
import com.example.notesapp.ui.NoteViewModel
import com.example.notesapp.ui.theme.NotesAppTheme
import android.Manifest
import androidx.annotation.RequiresApi
import com.example.notesapp.navigation.Screen

class MainActivity : ComponentActivity() {
    private val viewModel: NoteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.createChannel(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1001)
        }

        // Read deep-link from notification intent
        val startDestination = if (
            intent?.getStringExtra("destination") == "detail" &&
            (intent?.getIntExtra("noteId", -1) ?: -1) != -1
        ) {
            "detail/${intent.getIntExtra("noteId", -1)}"
        } else {
            Screen.Home.route
        }

        setContent {
            NotesAppTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    AppNavGraph(
                        viewModel = viewModel,
                        startDestination = startDestination
                    )
                }
            }
        }
    }
}