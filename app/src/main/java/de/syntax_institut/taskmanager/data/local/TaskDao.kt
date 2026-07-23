package de.syntax_institut.taskmanager.data.local

// app/src/main/java/de/syntax_institut/taskmanager/data/local/TaskDao.kt
// TaskDao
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
// TODO: ║     TaskDao.kt      ║
// TODO: ╚═════════════════════╝

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow


// TODO: ┏━ TASK #2.1 | #657
// TODO: ┗━ Datenbank einrichten

// Hier bündelt DAO Datenbankzugriffe
@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks")
    fun getAllTasks(): Flow<List<Task>>

    // TODO: ┏━ TASK #3.3 | #663
    // TODO: ┗━ Alle erledigten ToDos anzeigen

    // Hier lädt DAO nur erledigte Aufgaben
    @Query("SELECT * FROM tasks WHERE isDone = 1")
    fun getDoneTasks(): Flow<List<Task>>

    @Insert
    suspend fun insertTask(task: Task): Long

    // TODO: ┏━ TASK #4.5 | #669
    // TODO: ┗━ ToDos an mehreren User verteilen

    // Hier speichert DAO Nutzer Aufgaben Verbindung
    @Insert
    suspend fun insertUserTaskCrossRef(userTaskCrossRef: UserTaskCrossRef)

    @Delete
    suspend fun deleteTask(task: Task)

    // TODO: ┏━ TASK #3.2 | #662
    // TODO: ┗━ ToDos updaten

    // Hier aktualisiert DAO eine Aufgabe
    @Update
    suspend fun updateTask(task: Task)
}
