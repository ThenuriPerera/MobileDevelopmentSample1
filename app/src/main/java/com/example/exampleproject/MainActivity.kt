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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.exampleproject.data.database.TaskDatabase
import com.example.exampleproject.data.model.Task
import com.example.exampleproject.data.repository.TaskRepository
import com.example.exampleproject.ui.screens.AddTaskScreen
import com.example.exampleproject.ui.screens.EditTaskScreen
import com.example.exampleproject.ui.screens.HomeScreen
import com.example.exampleproject.ui.theme.ExampleProjectTheme
import com.example.exampleproject.viewmodel.TaskViewModel
import com.example.exampleproject.viewmodel.TaskViewModelFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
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

        // Create the Room database
        val database = TaskDatabase.getDatabase(this)

        // Create the Repository
        val repository = TaskRepository(database.taskDao())

        // Create the ViewModel using its Factory
        val factory = TaskViewModelFactory(repository)

        val taskViewModel = ViewModelProvider(
            this,
            factory
        )[TaskViewModel::class.java]

        // Insert sample tasks only if the database is empty
        lifecycleScope.launch {
            if (repository.allTasks.first().isEmpty()) {

                repository.insertTask(
                    Task(
                        title = "Complete Android Assignment",
                        description = "Finish the mobile development assignment",
                        category = "Assignment"
                    )
                )

                repository.insertTask(
                    Task(
                        title = "Study Database Management",
                        description = "Review database lecture notes",
                        category = "Study"
                    )
                )

                repository.insertTask(
                    Task(
                        title = "Review Kotlin Notes",
                        description = "Study Kotlin programming concepts",
                        category = "Study",
                        isCompleted = true
                    )
                )
            }
        }

        setContent {
            ExampleProjectTheme {

                val navController = rememberNavController()

                // Observe tasks from the Room database
                val tasks by taskViewModel.allTasks.collectAsState()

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
                                val task = tasks.firstOrNull {
                                    it.id == taskId
                                }

                                if (task != null) {
                                    taskViewModel.deleteTask(task)
                                }
                            },

                            onCompletionChange = { taskId, isCompleted ->

                                val task = tasks.firstOrNull {
                                    it.id == taskId
                                }

                                if (task != null) {
                                    taskViewModel.updateTask(
                                        task.copy(
                                            isCompleted = isCompleted
                                        )
                                    )
                                }
                            }
                        )
                    }

                    // ADD TASK SCREEN
                    composable(AppRoutes.ADD_TASK) {

                        AddTaskScreen(

                            onSave = {
                                    title, description, category, dueDate ->

                                val newTask = Task(
                                    title = title,
                                    description = description,
                                    category = category,
                                    dueDate = parseDueDate(dueDate)
                                )

                                taskViewModel.insertTask(newTask)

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

                                onUpdate = {
                                        title, description, category, dueDate ->

                                    val updatedTask = task.copy(
                                        title = title,
                                        description = description,
                                        category = category,
                                        dueDate = parseDueDate(dueDate)
                                    )

                                    taskViewModel.updateTask(updatedTask)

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
