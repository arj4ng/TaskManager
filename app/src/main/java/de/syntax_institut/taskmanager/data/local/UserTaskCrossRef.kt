package de.syntax_institut.taskmanager.data.local

// app/src/main/java/de/syntax_institut/taskmanager/data/local/UserTaskCrossRef.kt
// UserTaskCrossRef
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
// TODO: ║ UserTaskCrossRef.kt ║
// TODO: ╚═════════════════════╝

import androidx.room.Entity
import androidx.room.Index


// TODO: ┏━ TASK #4.5 | #669
// TODO: ┗━ ToDos an mehreren User verteilen

// Hier verbindet Tabelle Nutzer und Aufgaben
@Entity(
    primaryKeys = ["userId", "taskId"],
    indices = [Index("taskId")]
)
data class UserTaskCrossRef(
    val userId: Int,
    val taskId: Int
)
