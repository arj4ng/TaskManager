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
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import de.syntax_institut.taskmanager.data.local.User
import de.syntax_institut.taskmanager.data.local.UserWithTasks
import de.syntax_institut.taskmanager.ui.theme.TaskManagerTheme

val ComponentActivity.dataStore by preferencesDataStore(name = "user_settings")


// TODO: ┏━ TASK #1.1 | #653
// TODO: ┗━ Datastore einrichten

// Hier verbindet Activity UI mit Datastore
class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels {
        val database = TaskDatabase.getDatabase(this)
        val taskDao = database.taskDao()
        val userDao = database.userDao()

        MainViewModelFactory(
            dataStore = dataStore,
            taskDao = taskDao,
            userDao = userDao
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
                val doneTasks by mainViewModel.doneTasks.collectAsState()
                val usersWithTasks by mainViewModel.usersWithTasks.collectAsState()
                val users by mainViewModel.users.collectAsState()

                // TODO: ┏━ TASK #4.2 | #666
                // TODO: ┗━ Beziehung erstellen

                // Hier prüft Logcat Nutzer mit Aufgaben
                Log.d("userAndTasks", usersWithTasks.toString())

                TaskManagerScreen(
                    showDoneTasks = showDoneTasks,
                    appStartCount = appStartCount,
                    tasks = tasks,
                    doneTasks = doneTasks,
                    users = users,
                    usersWithTasks = usersWithTasks,
                    onAddTask = mainViewModel::addTask,
                    onAddUser = mainViewModel::addUser,
                    onDeleteTask = mainViewModel::deleteTask,
                    onToggleTaskDone = mainViewModel::toggleTaskDone,
                    onUpdateTask = mainViewModel::updateTask,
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
    doneTasks: List<Task>,
    users: List<User>,
    usersWithTasks: List<UserWithTasks>,
    onAddTask: (String, String, List<Int>) -> Unit,
    onAddUser: (String) -> Unit,
    onDeleteTask: (Task) -> Unit,
    onToggleTaskDone: (Task) -> Unit,
    onUpdateTask: (Task, String, String) -> Unit,
    onShowDoneTasksChange: (Boolean) -> Unit
) {
    var taskTitle by remember { mutableStateOf("") }
    var taskDeadline by remember { mutableStateOf("") }
    var userName by remember { mutableStateOf("") }
    var selectedUserIds by remember { mutableStateOf(listOf(0)) }
    var isAddViewVisible by remember { mutableStateOf(false) }
    var selectedTask by remember { mutableStateOf<Task?>(null) }
    var editedTask by remember { mutableStateOf<Task?>(null) }
    var editTitle by remember { mutableStateOf("") }
    var editDeadline by remember { mutableStateOf("") }
    val visibleTasks = if (showDoneTasks) doneTasks else tasks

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

        when {
            editedTask != null -> {
                // TODO: ┏━ TASK #3.4 | #664
                // TODO: ┗━ ToDos bearbeiten

                // Hier zeigt UI Bearbeitungsansicht
                TaskEditView(
                    title = editTitle,
                    deadline = editDeadline,
                    onTitleChange = { editTitle = it },
                    onDeadlineChange = { editDeadline = it },
                    onSaveTask = {
                        onUpdateTask(editedTask!!, editTitle, editDeadline)
                        editedTask = null
                    },
                    onBack = { editedTask = null },
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 24.dp)
                )
            }

            selectedTask != null -> {
                // TODO: ┏━ TASK #2.4 | #660
                // TODO: ┗━ ToDo erweitern und weitere Views

                // Hier zeigt UI Details einer Aufgabe
                TaskDetail(
                    task = selectedTask!!,
                    onDeleteTask = { task ->
                        onDeleteTask(task)
                        selectedTask = null
                    },
                    onToggleTaskDone = { task ->
                        onToggleTaskDone(task)
                        selectedTask = task.copy(isDone = !task.isDone)
                    },
                    onEditTask = { task ->
                        editTitle = task.title
                        editDeadline = task.deadline
                        editedTask = task
                        selectedTask = null
                    },
                    onBack = { selectedTask = null },
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 24.dp)
                )
            }

            isAddViewVisible -> {
                // TODO: ┏━ TASK #2.4 | #660
                // TODO: ┗━ ToDo erweitern und weitere Views

                // Hier zeigt UI größere Eingabeansicht
                TaskCreateView(
                    title = taskTitle,
                    deadline = taskDeadline,
                    users = users,
                    selectedUserIds = selectedUserIds,
                    onTitleChange = { taskTitle = it },
                    onDeadlineChange = { taskDeadline = it },
                    onSelectedUserChange = { userId ->
                        selectedUserIds = if (selectedUserIds.contains(userId)) {
                            selectedUserIds - userId
                        } else {
                            selectedUserIds + userId
                        }
                    },
                    onAddTask = {
                        onAddTask(taskTitle, taskDeadline, selectedUserIds)
                        taskTitle = ""
                        taskDeadline = ""
                        selectedUserIds = listOf(0)
                        isAddViewVisible = false
                    },
                    onBack = { isAddViewVisible = false },
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 24.dp)
                )
            }

            else -> {
                // TODO: ┏━ TASK #3.3 | #663
                // TODO: ┗━ Alle erledigten ToDos anzeigen

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 24.dp)
                ) {
                    // Hier wählt UI passende Aufgabenliste
                    TaskList(
                        tasks = visibleTasks,
                        onTaskClick = onToggleTaskDone,
                        onDeleteTask = onDeleteTask,
                        onEditTask = { task ->
                            editTitle = task.title
                            editDeadline = task.deadline
                            editedTask = task
                        },
                        modifier = Modifier.weight(1f)
                    )

                    // TODO: ┏━ TASK #4.3 | #667
                    // TODO: ┗━ UI erweitern

                    // Hier zeigt UI Bobs Aufgaben
                    UserTaskList(
                        usersWithTasks = usersWithTasks,
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 18.dp)
                    )

                    // TODO: ┏━ TASK #4.4 | #668
                    // TODO: ┗━ Mehrere User und ToDos verwalten

                    // Hier erstellt UI neue Nutzer
                    UserAdd(
                        name = userName,
                        onNameChange = { userName = it },
                        onAddUser = {
                            onAddUser(userName)
                            userName = ""
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                    )
                }

                // TODO: ┏━ TASK #2.4 | #660
                // TODO: ┗━ ToDo erweitern und weitere Views

                // Hier öffnet UI neue Aufgabenansicht
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    onClick = { isAddViewVisible = true }
                ) {
                    Text("Neue ToDo")
                }
            }
        }
    }
}


// TODO: ┏━ TASK #2.2 | #658
// TODO: ┗━ ToDos aus Datenbank anzeigen

// Hier zeigt UI eine Aufgabe
@Composable
fun TaskItem(
    task: Task,
    onTaskClick: (Task) -> Unit,
    onDeleteTask: (Task) -> Unit,
    onEditTask: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onTaskClick(task) },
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
                text = if (task.isDone) "[erledigt] ${task.title}" else task.title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF4D505B)
            )

            if (task.deadline.isNotEmpty()) {
                Text(
                    text = task.deadline,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF4D505B)
                )
            }

            // TODO: ┏━ TASK #3.4 | #664
            // TODO: ┗━ ToDos bearbeiten

            // Hier öffnet UI Bearbeitung
            Text(
                modifier = Modifier
                    .padding(start = 18.dp)
                    .clickable { onEditTask(task) },
                text = "Bearbeiten",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF4D505B)
            )

            // TODO: ┏━ TASK #3.1 | #661
            // TODO: ┗━ ToDos entfernen

            // Hier löscht UI gewählte Aufgabe
            Text(
                modifier = Modifier
                    .padding(start = 18.dp)
                    .clickable { onDeleteTask(task) },
                text = "Löschen",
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
    onTaskClick: (Task) -> Unit,
    onDeleteTask: (Task) -> Unit,
    onEditTask: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth()
    ) {
        items(tasks) { task ->
            TaskItem(
                task = task,
                onTaskClick = onTaskClick,
                onDeleteTask = onDeleteTask,
                onEditTask = onEditTask
            )
        }
    }
}


// TODO: ┏━ TASK #4.3 | #667
// TODO: ┗━ UI erweitern

// Hier zeigt UI Aufgaben vom Nutzer
@Composable
fun UserTaskList(
    usersWithTasks: List<UserWithTasks>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "ToDos der User:",
            style = MaterialTheme.typography.headlineSmall,
            color = Color(0xFF24232B)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(top = 12.dp)
        ) {
            items(usersWithTasks) { userWithTasks ->
                Text(
                    modifier = Modifier.padding(top = 8.dp),
                    text = userWithTasks.user.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF24232B)
                )

                userWithTasks.tasks.forEach { task ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFE6E8F1)
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 4.dp
                        )
                    ) {
                        Text(
                            modifier = Modifier.padding(18.dp),
                            text = if (task.isDone) "[erledigt] ${task.title}" else task.title,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFF4D505B)
                        )
                    }
                }

                if (userWithTasks.tasks.isEmpty()) {
                    Text(
                        modifier = Modifier.padding(top = 6.dp, bottom = 6.dp),
                        text = "Keine ToDos",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF4D505B)
                    )
                }
            }
        }
    }
}


// TODO: ┏━ TASK #4.4 | #668
// TODO: ┗━ Mehrere User und ToDos verwalten

// Hier nimmt UI neue Nutzer an
@Composable
fun UserAdd(
    name: String,
    onNameChange: (String) -> Unit,
    onAddUser: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextField(
            value = name,
            onValueChange = onNameChange,
            modifier = Modifier.weight(1f),
            placeholder = {
                Text("Name eingeben...")
            }
        )

        Spacer(modifier = Modifier.width(10.dp))

        Button(onClick = onAddUser) {
            Text("User erstellen")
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
    onAddTask: (String, String) -> Unit,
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
                onAddTask(text, "")
                onValueChange("")
            }
        ) {
            Text("ToDo erstellen")
        }
    }
}


// TODO: ┏━ TASK #2.4 | #660
// TODO: ┗━ ToDo erweitern und weitere Views

// Hier sammelt UI mehr Aufgabendaten
@Composable
fun TaskCreateView(
    title: String,
    deadline: String,
    users: List<User>,
    selectedUserIds: List<Int>,
    onTitleChange: (String) -> Unit,
    onDeadlineChange: (String) -> Unit,
    onSelectedUserChange: (Int) -> Unit,
    onAddTask: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "Neue ToDo",
            style = MaterialTheme.typography.headlineSmall,
            color = Color(0xFF24232B)
        )

        TextField(
            value = title,
            onValueChange = onTitleChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp),
            placeholder = {
                Text("Titel eingeben...")
            }
        )

        TextField(
            value = deadline,
            onValueChange = onDeadlineChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            placeholder = {
                Text("Deadline eingeben...")
            }
        )

        // TODO: ┏━ TASK #4.4 | #668
        // TODO: ┗━ Mehrere User und ToDos verwalten

        // Hier wählt UI Nutzer für Aufgabe
        Text(
            modifier = Modifier.padding(top = 18.dp),
            text = "User auswählen:",
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFF24232B)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            users.forEach { user ->
                Button(
                    onClick = { onSelectedUserChange(user.id) }
                ) {
                    Text(if (selectedUserIds.contains(user.id)) "[${user.name}]" else user.name)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = onBack) {
                Text("Zurück")
            }

            Button(onClick = onAddTask) {
                Text("ToDo erstellen")
            }
        }
    }
}


// TODO: ┏━ TASK #3.4 | #664
// TODO: ┗━ ToDos bearbeiten

// Hier bearbeitet UI Aufgabendaten
@Composable
fun TaskEditView(
    title: String,
    deadline: String,
    onTitleChange: (String) -> Unit,
    onDeadlineChange: (String) -> Unit,
    onSaveTask: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "ToDo bearbeiten",
            style = MaterialTheme.typography.headlineSmall,
            color = Color(0xFF24232B)
        )

        TextField(
            value = title,
            onValueChange = onTitleChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp),
            placeholder = {
                Text("Titel eingeben...")
            }
        )

        TextField(
            value = deadline,
            onValueChange = onDeadlineChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            placeholder = {
                Text("Deadline eingeben...")
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = onBack) {
                Text("Zurück")
            }

            Button(onClick = onSaveTask) {
                Text("Speichern")
            }
        }
    }
}


// TODO: ┏━ TASK #2.4 | #660
// TODO: ┗━ ToDo erweitern und weitere Views

// Hier zeigt UI Aufgabendetails
@Composable
fun TaskDetail(
    task: Task,
    onDeleteTask: (Task) -> Unit,
    onToggleTaskDone: (Task) -> Unit,
    onEditTask: (Task) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "ToDo Details",
            style = MaterialTheme.typography.headlineSmall,
            color = Color(0xFF24232B)
        )

        Text(
            modifier = Modifier.padding(top = 18.dp),
            text = "Titel: ${task.title}",
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFF4D505B)
        )

        Text(
            modifier = Modifier.padding(top = 10.dp),
            text = "Deadline: ${task.deadline.ifEmpty { "Keine Deadline" }}",
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFF4D505B)
        )

        Text(
            modifier = Modifier.padding(top = 10.dp),
            text = if (task.isDone) "Status: Erledigt" else "Status: Offen",
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFF4D505B)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = onBack) {
                Text("Zurück")
            }

            // TODO: ┏━ TASK #3.2 | #662
            // TODO: ┗━ ToDos updaten

            // Hier wechselt Detailansicht erledigten Zustand
            Button(onClick = { onToggleTaskDone(task) }) {
                Text(if (task.isDone) "Öffnen" else "Erledigt")
            }

            // TODO: ┏━ TASK #3.4 | #664
            // TODO: ┗━ ToDos bearbeiten

            // Hier öffnet Detailansicht Bearbeitung
            Button(onClick = { onEditTask(task) }) {
                Text("Bearbeiten")
            }

            // TODO: ┏━ TASK #3.1 | #661
            // TODO: ┗━ ToDos entfernen

            // Hier löscht Detailansicht Aufgabe
            Button(onClick = { onDeleteTask(task) }) {
                Text("Löschen")
            }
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
                Task(title = "E-Mail beantworten", deadline = "25.07.2026"),
                Task(title = "Meeting planen", deadline = "26.07.2026")
            ),
            doneTasks = listOf(
                Task(title = "Haare schneiden", deadline = "27.07.2026", isDone = true)
            ),
            users = listOf(
                User(id = 0, name = "Bob"),
                User(id = 1, name = "Anna")
            ),
            usersWithTasks = emptyList(),
            onAddTask = { _, _, _ -> },
            onAddUser = {},
            onDeleteTask = {},
            onToggleTaskDone = {},
            onUpdateTask = { _, _, _ -> },
            onShowDoneTasksChange = {}
        )
    }
}
