package de.syntax_institut.taskmanager.data.local

// app/src/main/java/de/syntax_institut/taskmanager/data/local/UserDao.kt
// UserDao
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
// TODO: ║     UserDao.kt      ║
// TODO: ╚═════════════════════╝

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow


// TODO: ┏━ TASK #4.1 | #665
// TODO: ┗━ User Entity hinzufügen

// Hier fügt DAO Nutzer hinzu
@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUser(user: User)

    // TODO: ┏━ TASK #4.4 | #668
    // TODO: ┗━ Mehrere User und ToDos verwalten

    // Hier lädt DAO alle Nutzer
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>

    // TODO: ┏━ TASK #4.2 | #666
    // TODO: ┗━ Beziehung erstellen

    // Hier lädt DAO Nutzer mit Aufgaben
    @Transaction
    @Query("SELECT * FROM users")
    fun getUsersWithTasks(): Flow<List<UserWithTasks>>
}
