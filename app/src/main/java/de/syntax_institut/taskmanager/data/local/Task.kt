package de.syntax_institut.taskmanager.data.local

// app/src/main/java/de/syntax_institut/taskmanager/data/local/Task.kt
// Task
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
// TODO: ║       Task.kt       ║
// TODO: ╚═════════════════════╝

import androidx.room.Entity
import androidx.room.PrimaryKey


// TODO: ┏━ TASK #2.1 | #657
// TODO: ┗━ Datenbank einrichten

// Hier beschreibt Entity eine Aufgabe
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,

    // TODO: ┏━ TASK #2.4 | #660
    // TODO: ┗━ ToDo erweitern und weitere Views

    // Hier speichert Entity optionale Frist
    val deadline: String = "",

    // TODO: ┏━ TASK #3.2 | #662
    // TODO: ┗━ ToDos updaten

    // Hier speichert Entity erledigten Zustand
    val isDone: Boolean = false,

    // TODO: ┏━ TASK #4.2 | #666
    // TODO: ┗━ Beziehung erstellen

    // Hier verbindet Aufgabe festen Nutzer
    val userId: Int = 0
)
