package com.example.exampleproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.exampleproject.data.model.Task
import com.example.exampleproject.ui.screens.AddTaskScreen
import com.example.exampleproject.ui.screens.EditTaskScreen
import com.example.exampleproject.ui.screens.HomeScreen
import com.example.exampleproject.ui.theme.ExampleProjectTheme
import java.text.SimpleDateFormat
import java.util.Locale

private object AppRoutes {
    const val HOME = "home"
    const val ADD_TASK = "add_task"
    const val EDIT_TASK = "edit_task/{taskId}"

    fun editTask(taskId: Int): String {
        return "edit_task/$taskId"
    }
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ExampleProjectTheme {

                val navController = rememberNavController()

                val tasks = remember {
                    mutableStateListOf(
                        Task(
                            id = 1,
                            title = "Complete Android Assignment",
                            description = "Finish the mobile development assignment",
                            category = "Assignment"
                        ),
                        Task(
                            id = 2,
                            title = "Study Database Management",
                            description = "Review database lecture notes",
                            category = "Study"
                        ),
                        Task(
                            id = 3,
                            title = "Review Kotlin Notes",
                            description = "Study Kotlin programming concepts",
                            category = "Study",
                            isCompleted = true
                        )
                    )
                }

                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.HOME
                ) {

                    // HOME SCREEN
                    composable(AppRoutes.HOME) {

                        HomeScreen(
                            tasks = tasks,

                            onAddTaskClick = {
                                navController.navigate(AppRoutes.ADD_TASK)
                            },

                            onEditTaskClick = { task ->
                                navController.navigate(
                                    AppRoutes.editTask(task.id)
                                )
                            },

                            onDeleteTaskClick = { taskId ->
                                tasks.removeAll { it.id == taskId }
                            },

                            onCompletionChange = { taskId, isCompleted ->
                                val index = tasks.indexOfFirst {
                                    it.id == taskId
                                }

                                if (index != -1) {
                                    tasks[index] = tasks[index].copy(
                                        isCompleted = isCompleted
                                    )
                                }
                            }
                        )
                    }

                    // ADD TASK SCREEN
                    composable(AppRoutes.ADD_TASK) {

                        AddTaskScreen(
                            onSave = { title, description, category, dueDate ->

                                val newTask = Task(
                                    id = (tasks.maxOfOrNull { it.id } ?: 0) + 1,
                                    title = title,
                                    description = description,
                                    category = category,
                                    dueDate = parseDueDate(dueDate)
                                )

                                tasks.add(newTask)

                                navController.popBackStack()
                            },

                            onCancel = {
                                navController.popBackStack()
                            }
                        )
                    }

                    // EDIT TASK SCREEN
                    composable(
                        route = AppRoutes.EDIT_TASK,
                        arguments = listOf(
                            navArgument("taskId") {
                                type = NavType.IntType
                            }
                        )
                    ) { backStackEntry ->

                        val taskId = backStackEntry.arguments?.getInt("taskId")

                        val task = tasks.firstOrNull {
                            it.id == taskId
                        }

                        if (task != null) {

                            EditTaskScreen(
                                task = task,

                                onUpdate = { title, description, category, dueDate ->

                                    val index = tasks.indexOfFirst {
                                        it.id == task.id
                                    }

                                    if (index != -1) {
                                        tasks[index] = tasks[index].copy(
                                            title = title,
                                            description = description,
                                            category = category,
                                            dueDate = parseDueDate(dueDate)
                                        )
                                    }

                                    navController.popBackStack()
                                },

                                onCancel = {
                                    navController.popBackStack()
                                }
                            )

                        } else {

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "Task not found",
                                    style = MaterialTheme.typography.titleLarge
                                )

                                Button(
                                    onClick = {
                                        navController.popBackStack()
                                    }
                                ) {
                                    Text("Go Back")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun parseDueDate(date: String): Long? {

        if (date.isBlank()) return null

        return runCatching {
            SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
            ).apply {
                isLenient = false
            }.parse(date)?.time
        }.getOrNull()
    }
}
