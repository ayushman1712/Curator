package com.todo.curator.data

import java.time.LocalDate

data class SubTask(
    val id: Int,
    val title: String,
    val completed: Boolean = false,
)

data class TaskItem(
    val id: Int,
    val title: String,
    val description: String = "",
    val category: String,
    val dueDate: LocalDate? = null,
    val completedDate: LocalDate? = null,
    val completed: Boolean = false,
    val priority: Boolean = false,
    val subtasks: List<SubTask> = emptyList(),
)

enum class SortOption(val label: String) {
    NEWEST("Newest"),
    DEADLINE("Deadline"),
    CATEGORY("Category"),
}

data class DraftTask(
    val title: String = "",
    val description: String = "",
    val category: String = "Work",
    val dueDate: LocalDate? = null,
    val priority: Boolean = false,
    val subtasks: List<String> = emptyList(),
)
