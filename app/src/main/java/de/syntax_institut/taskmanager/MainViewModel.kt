package de.syntax_institut.taskmanager

// app/src/main/java/de/syntax_institut/taskmanager/MainViewModel.kt
// MainViewModel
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
// TODO: ║  MainViewModel.kt   ║
// TODO: ╚═════════════════════╝

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import de.syntax_institut.taskmanager.data.local.Task
import de.syntax_institut.taskmanager.data.local.TaskDao
import de.syntax_institut.taskmanager.data.local.User
import de.syntax_institut.taskmanager.data.local.UserDao
import de.syntax_institut.taskmanager.data.local.UserTaskCrossRef
import de.syntax_institut.taskmanager.data.local.UserWithTasks
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


// TODO: ┏━ TASK #1.1 | #653
// TODO: ┗━ Datastore einrichten

// Hier hält ViewModel den Datastore bereit
class MainViewModel(
    private val dataStore: DataStore<Preferences>,
    private val taskDao: TaskDao,
    private val userDao: UserDao
) : ViewModel() {

    private val showDoneTasksKey = booleanPreferencesKey("show_done_tasks")
    private val appStartCountKey = intPreferencesKey("app_start_count")

    init {
        insertDefaultUser()
    }


    // TODO: ┏━ TASK #1.2 | #654
    // TODO: ┗━ Einstellung laden und anzeigen

    // Hier lädt ViewModel den gespeicherten Switch Zustand
    val showDoneTasks: StateFlow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[showDoneTasksKey] ?: false
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    // TODO: ┏━ TASK #2.2 | #658
    // TODO: ┗━ ToDos aus Datenbank anzeigen

    // Hier lädt ViewModel alle gespeicherten Aufgaben
    val tasks: StateFlow<List<Task>> = taskDao.getAllTasks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // TODO: ┏━ TASK #3.3 | #663
    // TODO: ┗━ Alle erledigten ToDos anzeigen

    // Hier lädt ViewModel erledigte Aufgaben
    val doneTasks: StateFlow<List<Task>> = taskDao.getDoneTasks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // TODO: ┏━ TASK #4.2 | #666
    // TODO: ┗━ Beziehung erstellen

    // Hier lädt ViewModel Nutzer mit Aufgaben
    val usersWithTasks: StateFlow<List<UserWithTasks>> = userDao.getUsersWithTasks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // TODO: ┏━ TASK #4.4 | #668
    // TODO: ┗━ Mehrere User und ToDos verwalten

    // Hier lädt ViewModel alle Nutzer
    val users: StateFlow<List<User>> = userDao.getAllUsers()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // TODO: ┏━ TASK #1.4 | #656
    // TODO: ┗━ App-Aufrufe tracken und anzeigen

    // Hier lädt ViewModel gezählte App Starts
    val appStartCount: StateFlow<Int> = dataStore.data
        .map { preferences ->
            preferences[appStartCountKey] ?: 0
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0
        )

    // TODO: ┏━ TASK #1.3 | #655
    // TODO: ┗━ Gespeicherten Wert ändern

    // Hier speichert ViewModel neue Switch Auswahl
    fun updateShowDoneTasks(isChecked: Boolean) {
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[showDoneTasksKey] = isChecked
            }
        }
    }

    // TODO: ┏━ TASK #1.4 | #656
    // TODO: ┗━ App-Aufrufe tracken und anzeigen

    // Hier erhöht ViewModel jeden App Start
    fun increaseAppStartCount() {
        viewModelScope.launch {
            dataStore.edit { preferences ->
                val currentAppStartCount = preferences[appStartCountKey] ?: 0
                preferences[appStartCountKey] = currentAppStartCount + 1
            }
        }
    }

    // TODO: ┏━ TASK #2.3 | #659
    // TODO: ┗━ ToDos der Datenbank hinzufügen

    // Hier speichert ViewModel neue Aufgaben
    fun addTask(title: String, deadline: String, userIds: List<Int> = listOf(0)) {
        val trimmedTitle = title.trim()
        val trimmedDeadline = deadline.trim()
        val selectedUserIds = if (userIds.isEmpty()) listOf(0) else userIds

        if (trimmedTitle.isNotEmpty()) {
            viewModelScope.launch {
                val task = Task(
                    title = trimmedTitle,
                    deadline = trimmedDeadline,
                    userId = selectedUserIds.first()
                )
                val taskId = taskDao.insertTask(task).toInt()

                selectedUserIds.forEach { userId ->
                    val userTaskCrossRef = UserTaskCrossRef(
                        userId = userId,
                        taskId = taskId
                    )
                    taskDao.insertUserTaskCrossRef(userTaskCrossRef)
                }
            }
        }
    }

    // TODO: ┏━ TASK #3.1 | #661
    // TODO: ┗━ ToDos entfernen

    // Hier löscht ViewModel Aufgaben aus Datenbank
    fun deleteTask(task: Task) {
        viewModelScope.launch {
            taskDao.deleteTask(task)
        }
    }

    // TODO: ┏━ TASK #3.2 | #662
    // TODO: ┗━ ToDos updaten

    // Hier wechselt ViewModel erledigten Zustand
    fun toggleTaskDone(task: Task) {
        viewModelScope.launch {
            val updatedTask = task.copy(isDone = !task.isDone)
            taskDao.updateTask(updatedTask)
        }
    }

    // TODO: ┏━ TASK #3.4 | #664
    // TODO: ┗━ ToDos bearbeiten

    // Hier speichert ViewModel bearbeitete Aufgabe
    fun updateTask(task: Task, title: String, deadline: String) {
        val trimmedTitle = title.trim()
        val trimmedDeadline = deadline.trim()

        if (trimmedTitle.isNotEmpty()) {
            viewModelScope.launch {
                val updatedTask = task.copy(
                    title = trimmedTitle,
                    deadline = trimmedDeadline
                )
                taskDao.updateTask(updatedTask)
            }
        }
    }

    // TODO: ┏━ TASK #4.1 | #665
    // TODO: ┗━ User Entity hinzufügen

    // Hier legt ViewModel festen Nutzer an
    private fun insertDefaultUser() {
        viewModelScope.launch {
            val user = User(
                id = 0,
                name = "Bob"
            )
            userDao.insertUser(user)
        }
    }

    // TODO: ┏━ TASK #4.4 | #668
    // TODO: ┗━ Mehrere User und ToDos verwalten

    // Hier erstellt ViewModel weitere Nutzer
    fun addUser(name: String) {
        val trimmedName = name.trim()

        if (trimmedName.isNotEmpty()) {
            viewModelScope.launch {
                val nextUserId = (users.value.maxOfOrNull { user -> user.id } ?: 0) + 1
                val user = User(
                    id = nextUserId,
                    name = trimmedName
                )
                userDao.insertUser(user)
            }
        }
    }
}


// TODO: ┏━ TASK #1.1 | #653
// TODO: ┗━ Datastore einrichten

// Hier erstellt Factory das ViewModel mit Datastore
class MainViewModelFactory(
    private val dataStore: DataStore<Preferences>,
    private val taskDao: TaskDao,
    private val userDao: UserDao
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MainViewModel(
            dataStore = dataStore,
            taskDao = taskDao,
            userDao = userDao
        ) as T
    }
}
