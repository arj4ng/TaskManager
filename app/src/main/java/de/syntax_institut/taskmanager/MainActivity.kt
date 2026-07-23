package de.syntax_institut.taskmanager

// app/src/main/java/de/syntax_institut/taskmanager/MainActivity.kt
// MainActivity
//
// Created by Arjang Khademi on 23.07.2026
/*
  ╔════════════════════════════════════════════════════════╗
  ║  █████╗ ██████╗      ██╗ ██╗  ██╗ ███╗   ██╗  ██████╗  ║
  ║ ██╔══██╗██╔══██╗     ██║ ██║  ██║ ████╗  ██║ ██╔════╝  ║
  ║ ███████║██████╔╝     ██║ ███████║ ██╔██╗ ██║ ██║  ███╗ ║
  ║ ██╔══██║██╔══██╗██   ██║ ╚════██║ ██║╚██╗██║ ██║   ██║ ║
  ║ ██║  ██║██║  ██║╚█████╔╝      ██║ ██║ ╚████║ ╚██████╔╝ ║
  ║ ╚═╝  ╚═╝╚═╝  ╚═╝ ╚════╝       ╚═╝ ╚═╝  ╚═══╝  ╚═════╝  ║
  ╚═════════════════════════════════════════ [ DEV TAG ] ══╝
*/

// TODO: ╔══ [ TaskManager ] ══╗
// TODO: ║   MainActivity.kt   ║
// TODO: ╚═════════════════════╝

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.preferencesDataStore
import de.syntax_institut.taskmanager.data.local.Task
import de.syntax_institut.taskmanager.data.local.TaskDatabase
import de.syntax_institut.taskmanager.ui.theme.TaskManagerTheme

val ComponentActivity.dataStore by preferencesDataStore(name = "user_settings")


// TODO: ┏━ TASK #1.1 | #653
// TODO: ┗━ Datastore einrichten

// Hier verbindet Activity UI mit Datastore
class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels {
        val taskDao = TaskDatabase.getDatabase(this).taskDao()

        MainViewModelFactory(
            dataStore = dataStore,
            taskDao = taskDao
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        mainViewModel.increaseAppStartCount()
        setContent {
            TaskManagerTheme {
                // TODO: ┏━ TASK #1.2 | #654
                // TODO: ┗━ Einstellung laden und anzeigen

                // Hier verbindet UI den Switch mit dem StateFlow
                val showDoneTasks by mainViewModel.showDoneTasks.collectAsState()
                val appStartCount by mainViewModel.appStartCount.collectAsState()
                val tasks by mainViewModel.tasks.collectAsState()

                TaskManagerScreen(
                    showDoneTasks = showDoneTasks,
                    appStartCount = appStartCount,
                    tasks = tasks,
                    onAddTask = mainViewModel::addTask,
                    onShowDoneTasksChange = mainViewModel::updateShowDoneTasks
                )
            }
        }
    }
}


// TODO: ┏━ TASK #1.1 | #653
// TODO: ┗━ UI erstellen und Datastore einrichten

// Hier zeigt UI aktuellen Filterzustand
@Composable
fun TaskManagerScreen(
    showDoneTasks: Boolean,
    appStartCount: Int,
    tasks: List<Task>,
    onAddTask: (String) -> Unit,
    onShowDoneTasksChange: (Boolean) -> Unit
) {
    var taskTitle by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAF8FF))
            .padding(start = 18.dp, top = 92.dp, end = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (showDoneTasks) "Erledigte Todo's" else "Alle ToDo's",
                style = MaterialTheme.typography.headlineSmall,
                color = Color(0xFF24232B)
            )

            // TODO: ┏━ TASK #1.3 | #655
            // TODO: ┗━ Gespeicherten Wert ändern

            // Hier speichert Switch jede Änderung
            Switch(
                checked = showDoneTasks,
                onCheckedChange = onShowDoneTasksChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFF314C84),
                    uncheckedThumbColor = Color(0xFF6B6D76),
                    uncheckedTrackColor = Color(0xFFE2E3EC),
                    uncheckedBorderColor = Color(0xFF6B6D76)
                )
            )
        }

        // TODO: ┏━ TASK #1.4 | #656
        // TODO: ┗━ App-Aufrufe tracken und anzeigen

        // Hier zeigt UI gezählte App Starts
        Text(
            modifier = Modifier.padding(top = 24.dp),
            text = "App Aufrufe: $appStartCount",
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFF4D505B)
        )

        // TODO: ┏━ TASK #2.2 | #658
        // TODO: ┗━ ToDos aus Datenbank anzeigen

        // Hier zeigt UI gespeicherte Aufgaben
        TaskList(
            tasks = tasks,
            modifier = Modifier
                .weight(1f)
                .padding(top = 24.dp)
        )

        // TODO: ┏━ TASK #2.3 | #659
        // TODO: ┗━ ToDos der Datenbank hinzufügen

        // Hier erstellt UI neue Aufgaben
        TaskAdd(
            text = taskTitle,
            onValueChange = { taskTitle = it },
            onAddTask = onAddTask,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        )
    }
}


// TODO: ┏━ TASK #2.2 | #658
// TODO: ┗━ ToDos aus Datenbank anzeigen

// Hier zeigt UI eine Aufgabe
@Composable
fun TaskItem(
    task: Task,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE6E8F1)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = task.title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF4D505B)
            )
        }
    }
}


// TODO: ┏━ TASK #2.2 | #658
// TODO: ┗━ ToDos aus Datenbank anzeigen

// Hier zeigt UI Aufgaben als Liste
@Composable
fun TaskList(
    tasks: List<Task>,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth()
    ) {
        items(tasks) { task ->
            TaskItem(task = task)
        }
    }
}


// TODO: ┏━ TASK #2.3 | #659
// TODO: ┗━ ToDos der Datenbank hinzufügen

// Hier nimmt UI neue Aufgaben an
@Composable
fun TaskAdd(
    text: String,
    onValueChange: (String) -> Unit,
    onAddTask: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextField(
            value = text,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            placeholder = {
                Text("Titel eingeben...")
            }
        )

        Spacer(modifier = Modifier.width(10.dp))

        Button(
            onClick = {
                onAddTask(text)
                onValueChange("")
            }
        ) {
            Text("ToDo erstellen")
        }
    }
}


@Preview(showBackground = true)
@Composable
fun TaskManagerScreenPreview() {
    TaskManagerTheme {
        TaskManagerScreen(
            showDoneTasks = false,
            appStartCount = 3,
            tasks = listOf(
                Task(title = "E-Mail beantworten"),
                Task(title = "Meeting planen")
            ),
            onAddTask = {},
            onShowDoneTasksChange = {}
        )
    }
}
