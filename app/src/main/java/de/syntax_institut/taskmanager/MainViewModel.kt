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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


// TODO: ┏━ TASK #1.1 | #653
// TODO: ┗━ Datastore einrichten

// Hier hält ViewModel den Datastore bereit
class MainViewModel(
    private val dataStore: DataStore<Preferences>
) : ViewModel() {

    private val showDoneTasksKey = booleanPreferencesKey("show_done_tasks")
    private val appStartCountKey = intPreferencesKey("app_start_count")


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
}


// TODO: ┏━ TASK #1.1 | #653
// TODO: ┗━ Datastore einrichten

// Hier erstellt Factory das ViewModel mit Datastore
class MainViewModelFactory(
    private val dataStore: DataStore<Preferences>
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MainViewModel(dataStore) as T
    }
}
