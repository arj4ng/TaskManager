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
import androidx.room.Junction
import androidx.room.Relation


// TODO: ┏━ TASK #4.2 | #666
// TODO: ┗━ Beziehung erstellen

// Hier verbindet Relation Nutzer mit Aufgaben
data class UserWithTasks(
    @Embedded
    val user: User,

    // TODO: ┏━ TASK #4.5 | #669
    // TODO: ┗━ ToDos an mehreren User verteilen

    // Hier lädt Relation Aufgaben über Zwischentabelle
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = UserTaskCrossRef::class,
            parentColumn = "userId",
            entityColumn = "taskId"
        )
    )
    val tasks: List<Task>
)
