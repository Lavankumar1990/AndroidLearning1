package com.nithyan.dailytasks.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nithyan.dailytasks.feature.calendar.CalendarScreen
import com.nithyan.dailytasks.feature.insights.InsightsScreen
import com.nithyan.dailytasks.feature.notes.AddEditNoteScreen
import com.nithyan.dailytasks.feature.notes.NotesScreen
import com.nithyan.dailytasks.feature.settings.SettingsScreen
import com.nithyan.dailytasks.feature.task.AddTaskScreen
import com.nithyan.dailytasks.feature.task.TaskDetailScreen
import com.nithyan.dailytasks.feature.today.TodayScreen

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    data object Today : Screen("today", "Today", Icons.Default.CheckCircle)
    data object Calendar : Screen("calendar", "Calendar", Icons.Default.CalendarMonth)
    data object Notes : Screen("notes", "Notes", Icons.Default.Note)
    data object Insights : Screen("insights", "Insights", Icons.Default.Analytics)
    data object Settings : Screen("settings", "Settings", Icons.Default.Settings)

    data object AddTask : Screen("add_task", "Add Task")
    data object TaskDetail : Screen("task_detail/{taskId}", "Task Detail") {
        fun createRoute(taskId: String) = "task_detail/$taskId"
    }
    data object AddEditNote : Screen("add_edit_note?noteId={noteId}", "Note") {
        fun createRoute(noteId: String? = null) = if (noteId != null) "add_edit_note?noteId=$noteId" else "add_edit_note"
    }
}

val bottomNavScreens = listOf(
    Screen.Today,
    Screen.Calendar,
    Screen.Notes,
    Screen.Insights,
    Screen.Settings
)

@Composable
fun DailyTasksNavHost(
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isBottomBarVisible = bottomNavScreens.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (isBottomBarVisible) {
                NavigationBar {
                    bottomNavScreens.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon!!, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Today.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Today.route) {
                TodayScreen(
                    onNavigateToAddTask = { navController.navigate(Screen.AddTask.route) },
                    onNavigateToTaskDetail = { taskId -> navController.navigate(Screen.TaskDetail.createRoute(taskId)) }
                )
            }
            composable(Screen.Calendar.route) {
                CalendarScreen(
                    onNavigateToTaskDetail = { taskId -> navController.navigate(Screen.TaskDetail.createRoute(taskId)) }
                )
            }
            composable(Screen.Notes.route) {
                NotesScreen(
                    onNavigateToAddNote = { navController.navigate(Screen.AddEditNote.createRoute(null)) },
                    onNavigateToNoteDetail = { noteId -> navController.navigate(Screen.AddEditNote.createRoute(noteId)) }
                )
            }
            composable(Screen.Insights.route) {
                InsightsScreen()
            }
            composable(Screen.Settings.route) {
                SettingsScreen()
            }
            composable(Screen.AddTask.route) {
                AddTaskScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.TaskDetail.route,
                arguments = listOf(navArgument("taskId") { type = NavType.StringType })
            ) { backStackEntry ->
                val taskId = backStackEntry.arguments?.getString("taskId") ?: ""
                TaskDetailScreen(
                    taskId = taskId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.AddEditNote.route,
                arguments = listOf(navArgument("noteId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) { backStackEntry ->
                val noteId = backStackEntry.arguments?.getString("noteId")
                AddEditNoteScreen(
                    noteId = noteId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
