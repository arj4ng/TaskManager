<div align="center">

# 📋 TaskManager

### Native Android task management with relational data persistence

<p>
  <img src="https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/Jetpack_Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose"/>
  <img src="https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android"/>
  <img src="https://img.shields.io/badge/Material_3-6750A4?style=for-the-badge&logo=materialdesign&logoColor=white" alt="Material 3"/>
</p>

<p>
  <img src="https://img.shields.io/badge/Database-Room_2.6.1-555555?style=flat-square"/>
  <img src="https://img.shields.io/badge/Storage-DataStore-555555?style=flat-square"/>
  <img src="https://img.shields.io/badge/Architecture-MVVM--inspired-555555?style=flat-square"/>
  <img src="https://img.shields.io/badge/State-StateFlow-555555?style=flat-square"/>
  <img src="https://img.shields.io/badge/Min_SDK-24-555555?style=flat-square"/>
</p>

<p>
  An offline-capable task management application featuring persistent
  storage, reactive database queries, configurable preferences and
  many-to-many task assignments.
</p>

<a href="#overview">Overview</a> •
<a href="#features">Features</a> •
<a href="#architecture">Architecture</a> •
<a href="#database-design">Database</a> •
<a href="#technology-stack">Technology</a> •
<a href="#getting-started">Getting Started</a>

</div>

---

## Overview

TaskManager is a native Android application built with Kotlin,
Jetpack Compose and Material Design 3.

The project focuses on persistent application data, relational
database modeling and reactive state management.

Tasks and local user records are stored in a Room database,
while application preferences are persisted independently
using Jetpack DataStore.

The application supports complete task CRUD operations,
completion tracking and assigning individual tasks to
multiple local users.

## Features

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>📋 Task Management</h3>
      <ul>
        <li>Create new tasks</li>
        <li>Edit task titles and deadlines</li>
        <li>Delete existing tasks</li>
        <li>Toggle completion status</li>
        <li>Optional deadline information</li>
        <li>Non-empty title validation</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>👥 User Management</h3>
      <ul>
        <li>Create local user records</li>
        <li>Default user initialization</li>
        <li>Assign tasks to multiple users</li>
        <li>Many-to-many relationships</li>
        <li>User-specific task overview</li>
        <li>Multi-selection during task creation</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>💾 Persistent Storage</h3>
      <ul>
        <li>Room-backed SQLite database</li>
        <li>Persistent tasks and user records</li>
        <li>Dedicated data access objects</li>
        <li>Observable database queries</li>
        <li>Relational junction table</li>
        <li>Local offline operation</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>⚙️ Application Preferences</h3>
      <ul>
        <li>Persistent completion filter</li>
        <li>All-task and completed-task views</li>
        <li>Activity creation counter</li>
        <li>Jetpack Preferences DataStore</li>
        <li>Reactive preference observation</li>
      </ul>
    </td>
  </tr>
</table>

## Architecture

TaskManager uses an MVVM-inspired architecture that separates
the Compose presentation layer, application state and
persistent data access.

A custom ViewModel factory provides the required database
and DataStore dependencies to MainViewModel.

```mermaid
flowchart TD
    A["MainActivity"] --> B["Compose UI"]
    A --> C["MainViewModelFactory"]

    C --> D["MainViewModel"]

    B -->|User Actions| D
    D -->|StateFlow| B

    D --> E["TaskDao"]
    D --> F["UserDao"]
    D --> G["Preferences DataStore"]

    E --> H["Room Database"]
    F --> H

    H --> I["SQLite"]
    G --> J["Local Preferences"]
```

### Presentation Layer

Jetpack Compose provides the declarative application interface.

The main screen observes StateFlow values exposed by MainViewModel
and forwards user interactions through callback functions.

### State Management

MainViewModel manages:

- Task creation, editing and deletion
- Task completion status
- User creation and task assignments
- Observable task collections
- User-task relationship queries
- Persistent filter preferences
- Activity creation counter

Database and preference flows are converted into StateFlow
using stateIn and SharingStarted.WhileSubscribed.

### Asynchronous Operations

Database mutations and preference updates execute through
Kotlin Coroutines within viewModelScope.

Room Flow queries provide observable data that updates
the presentation layer when the underlying records change.

## Database Design

The application uses Room as an abstraction layer over SQLite.

The database contains three entities:

<table>
  <tr>
    <th>Entity</th>
    <th>Responsibility</th>
  </tr>
  <tr>
    <td><code>Task</code></td>
    <td>Task information, deadline and completion status.</td>
  </tr>
  <tr>
    <td><code>User</code></td>
    <td>Local user records.</td>
  </tr>
  <tr>
    <td><code>UserTaskCrossRef</code></td>
    <td>Associations between users and tasks.</td>
  </tr>
</table>

### Entity Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ USER_TASK_CROSS_REF : assigned
    TASKS ||--o{ USER_TASK_CROSS_REF : associated

    USERS {
        int id PK
        string name
    }

    TASKS {
        int id PK
        string title
        string deadline
        boolean isDone
        int userId
    }

    USER_TASK_CROSS_REF {
        int userId PK
        int taskId PK
    }
```

The diagram represents the logical relationships used by
Room's junction-based relation mapping.

### Many-to-Many Relationships

A user can be assigned multiple tasks, and a task can
be assigned to multiple users.

The UserTaskCrossRef entity implements this association
through a composite primary key consisting of:

- userId
- taskId

An additional index on taskId supports relationship lookups.

The UserWithTasks data class combines an embedded User
entity with its associated tasks using Room's Relation
and Junction annotations.

The Task entity also retains a userId field from an earlier
stage of the project's data model. The junction table is
used for the many-to-many relationship queries.

## Database Operations

### TaskDao

| Operation | Implementation |
| :--- | :--- |
| Read all tasks | Observable SQL query |
| Read completed tasks | Filtered SQL query |
| Create task | Room Insert |
| Update task | Room Update |
| Delete task | Room Delete |
| Assign task to user | Junction entity insertion |

### UserDao

| Operation | Implementation |
| :--- | :--- |
| Create user | Room Insert with conflict handling |
| Read all users | Observable SQL query |
| Read users with tasks | Transactional relationship query |

### Reactive Queries

The task list is retrieved using observable Room queries.

```kotlin
@Query("SELECT * FROM tasks")
fun getAllTasks(): Flow<List<Task>>

@Query("SELECT * FROM tasks WHERE isDone = 1")
fun getDoneTasks(): Flow<List<Task>>
```

Relationship queries retrieve users together with
their assigned tasks.

```kotlin
@Transaction
@Query("SELECT * FROM users")
fun getUsersWithTasks(): Flow<List<UserWithTasks>>
```

These queries allow the interface to react to database
changes without manually reloading the entire application.

## Task Assignment Workflow

```mermaid
flowchart TD
    A["Create Local Users"] --> B["Create New Task"]
    B --> C["Enter Title and Optional Deadline"]
    C --> D["Select One or More Users"]
    D --> E["Validate Task Title"]
    E --> F["Insert Task into Room"]
    F --> G["Retrieve Generated Task ID"]
    G --> H["Insert User-Task Associations"]
    H --> I["Room Flow Emits Updated Data"]
    I --> J["Compose UI Updates"]
```

If no users are selected, the application falls back
to the default local user.

## Preferences DataStore

Application preferences are stored separately from
relational task data.

| Preference | Type | Purpose |
| :--- | :--- | :--- |
| show_done_tasks | Boolean | Remembers the selected task filter |
| app_start_count | Integer | Counts MainActivity creation events |

DataStore exposes preference changes as Flow values,
which are converted into StateFlow for UI observation.

The filter preference is retained across application
restarts.

## User Interface

| Component | Responsibility |
| :--- | :--- |
| TaskManagerScreen | Main application interface and view state |
| TaskList | Scrollable task collection |
| TaskItem | Individual task card and actions |
| TaskCreateView | Task creation and user selection |
| TaskEditView | Editing task titles and deadlines |
| TaskDetail | Implemented task detail composable |
| UserTaskList | Tasks grouped by assigned user |
| UserAdd | Local user creation |
| TaskAdd | Compact task input component |

The main application switches between list, creation
and editing views through Compose state.

A task detail component is implemented, although the
current task list interaction toggles completion rather
than opening the detail view.

## Technology Stack

| Technology | Version / Purpose |
| :--- | :--- |
| **Kotlin** | 2.0.0 |
| **Jetpack Compose** | Declarative native UI |
| **Material Design 3** | Application components and styling |
| **Room** | 2.6.1 |
| **SQLite** | Relational local database |
| **Preferences DataStore** | 1.1.1 |
| **Kotlin Coroutines** | Asynchronous operations |
| **Flow / StateFlow** | Reactive data observation |
| **ViewModel** | Application state management |
| **KSP** | 2.0.0-1.0.21 |
| **Android Gradle Plugin** | 8.7.3 |
| **Gradle Kotlin DSL** | Build configuration |

## Project Structure

```text
app/src/main/
├── java/de/syntax_institut/taskmanager/
│   ├── MainActivity.kt
│   ├── MainViewModel.kt
│   │
│   ├── data/
│   │   └── local/
│   │       ├── Task.kt
│   │       ├── User.kt
│   │       ├── UserTaskCrossRef.kt
│   │       ├── UserWithTasks.kt
│   │       ├── TaskDao.kt
│   │       ├── UserDao.kt
│   │       └── TaskDatabase.kt
│   │
│   └── ui/
│       └── theme/
│           ├── Color.kt
│           ├── Theme.kt
│           └── Type.kt
│
└── res/
    ├── drawable/
    ├── values/
    └── mipmap/
```

## Development Milestones

The project was developed incrementally, progressing
from basic persistence to relational task management.

| Stage | Implementation |
| :---: | :--- |
| 01 | Persistent application preferences |
| 02 | Room database integration |
| 03 | Task creation and deadline information |
| 04 | Task deletion and completion updates |
| 05 | SQL-based completion filtering |
| 06 | Task editing |
| 07 | User entity and relationship modeling |
| 08 | User-specific task presentation |
| 09 | Multiple local user records |
| 10 | Many-to-many task assignments |

The Git commit history documents the incremental
implementation of these features.

## Development Focus

- Relational database design
- Local data persistence
- SQL queries and CRUD operations
- Many-to-many entity relationships
- Composite primary keys
- Database indexing
- Reactive database observation
- Coroutine-based database operations
- Persistent application preferences
- Manual dependency injection
- Native Android application development

## Android Development Portfolio

| Stage | Project | Technical Focus |
| :---: | :--- | :--- |
| 01 | [Social Media UI Component Catalog](https://github.com/arj4ng/SocialMedia-UIcomponentCatalog) | Reusable UI components |
| 02 | [Social Media Android](https://github.com/arj4ng/SocialMedia-Android) | Screen composition |
| 03 | [Songify](https://github.com/arj4ng/Songify) | Reactive state and navigation |
| 04 | [Learnify](https://github.com/arj4ng/Learnify) | Collaborative development and multimedia |
| 05 | [OnlineShopper](https://github.com/arj4ng/OnlineShopper) | REST APIs and remote data |
| 06 | **TaskManager** | Local persistence and relational databases |

## Getting Started

### Requirements

- Android Studio
- Android SDK 35
- JDK 17 or a compatible newer Gradle JDK
- Android 7.0 (API 24) or newer

No external API credentials or backend services are required.

### Installation

```bash
git clone https://github.com/arj4ng/TaskManager.git
cd TaskManager
```

Open the project in Android Studio, synchronize Gradle
dependencies and run the application on an Android emulator
or connected physical device.

The local database and preference storage are initialized
by the application.

### Build

```bash
./gradlew assembleDebug
```

### Android Configuration

| Configuration | Value |
| :--- | :--- |
| Minimum SDK | API 24 |
| Target SDK | API 34 |
| Compile SDK | API 35 |
| JVM Target | Java 11 |
| Database Schema Version | 6 |
| Application Version | 1.0 |

## Potential Improvements

- Explicit, non-destructive database migrations
- Foreign key constraints and cascading relationship cleanup
- Transactional task and assignment creation
- Automatically generated user identifiers
- Editing existing task assignments
- Structured deadline validation and date picker
- Task sorting and additional filtering options
- Connecting the task detail view to the main list
- Improved UI state restoration
- Repository-based data abstraction
- Automated database and ViewModel tests

## Project Scope

TaskManager was developed as part of my Android application
development training at Syntax Institut.

The project demonstrates local database integration,
relational data modeling, reactive state management and
persistent application preferences.

User records and task assignments are stored locally.
The application does not implement authentication,
remote collaboration or cloud synchronization.

The current database configuration uses destructive migration
fallback during schema changes and is intended for educational
development rather than production data retention.

---

<div align="center">

### Author

**Arjang Khademi**

Software Developer · UI/UX Design · Creative Technology

<a href="https://github.com/arj4ng">
  <img src="https://img.shields.io/badge/GitHub-arj4ng-181717?style=for-the-badge&logo=github&logoColor=white" alt="GitHub"/>
</a>

<br/><br/>

<sub>Built with Kotlin, Jetpack Compose, Room and DataStore.</sub>

</div>
