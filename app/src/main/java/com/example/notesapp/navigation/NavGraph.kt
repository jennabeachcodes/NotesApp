package com.example.notesapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.notesapp.data.NoteEntity
import com.example.notesapp.ui.AddEditScreen
import com.example.notesapp.ui.DetailScreen
import com.example.notesapp.ui.NoteViewModel

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object AddEdit : Screen("add_edit?noteId={noteId}") {
        fun withId(id: Int?) = if (id != null) "add_edit?noteId=$id" else "add_edit"
    }
    object Detail : Screen("detail/{noteId}") {
        fun withId(id: Int) = "detail/$id"
    }
}

@Composable
fun AppNavGraph(
    viewModel: NoteViewModel,
    startDestination: String = Screen.Home.route  // default is Home, overridden by notification deep-link
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onNoteClick = { note: NoteEntity ->
                    navController.navigate(Screen.Detail.withId(note.id))
                },
                onAddNoteClick = {
                    navController.navigate(Screen.AddEdit.withId(null))
                }
            )
        }

        composable(
            route = Screen.AddEdit.route,
            arguments = listOf(navArgument("noteId") {
                type = NavType.IntType
                defaultValue = -1
            })
        ) { backStack ->
            val noteId = backStack.arguments?.getInt("noteId")?.takeIf { it != -1 }
            AddEditScreen(
                viewModel = viewModel,
                noteId = noteId,
                onSaved = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument("noteId") { type = NavType.IntType })
        ) { backStack ->
            val noteId = backStack.arguments!!.getInt("noteId")
            DetailScreen(
                viewModel = viewModel,
                noteId = noteId,
                onEdit = { navController.navigate(Screen.AddEdit.withId(noteId)) },
                onDelete = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = false }
                    }
                }
            )
        }
    }
}