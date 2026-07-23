package de.syntax_institut.taskmanager.data.local

// app/src/main/java/de/syntax_institut/taskmanager/data/local/UserWithTasks.kt
// UserWithTasks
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
// TODO: ║  UserWithTasks.kt  ║
// TODO: ╚═════════════════════╝

import androidx.room.Embedded
import androidx.room.Relation


// TODO: ┏━ TASK #4.2 | #666
// TODO: ┗━ Beziehung erstellen

// Hier verbindet Relation Nutzer mit Aufgaben
data class UserWithTasks(
    @Embedded
    val user: User,
    @Relation(
        parentColumn = "id",
        entityColumn = "userId"
    )
    val tasks: List<Task>
)
