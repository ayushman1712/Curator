package com.todo.curator.data

import java.time.LocalDate

object SampleData {
    val baseCategories = listOf("All", "Work", "Personal", "Wishlist")

    fun tasks(today: LocalDate = LocalDate.now()): List<TaskItem> = listOf(
        TaskItem(
            id = 1,
            title = "Finalize Brand Guidelines",
            description = "Review typography tokens and spacing scale for the launch kit.",
            category = "Work",
            dueDate = today,
            priority = true,
            subtasks = listOf(
                SubTask(1, "Review colors", true),
                SubTask(2, "Update typography sheet"),
            ),
        ),
        TaskItem(
            id = 2,
            title = "Renew Spotify Subscription",
            description = "Check family plan settings.",
            category = "Personal",
            dueDate = today.plusDays(1),
        ),
        TaskItem(
            id = 3,
            title = "Call Architects Office",
            description = "Discuss the mezzanine floor lighting proposal.",
            category = "Work",
            dueDate = today.plusDays(2),
        ),
        TaskItem(
            id = 4,
            title = "Pick up dry cleaning",
            category = "Personal",
            dueDate = today.plusDays(3),
            completedDate = today.minusDays(1),
            completed = true,
        ),
        TaskItem(
            id = 5,
            title = "Buy minimalist desk lamp",
            description = "From the wishlist collection",
            category = "Wishlist",
            dueDate = today.minusDays(2),
            completedDate = today.minusDays(2),
            completed = true,
        ),
        TaskItem(
            id = 6,
            title = "Plan April reading list",
            description = "Collect five books to start next month.",
            category = "Wishlist",
            dueDate = today.plusDays(4),
        ),
        TaskItem(
            id = 7,
            title = "Submit travel reimbursement",
            category = "Work",
            dueDate = today.minusDays(5),
            completedDate = today.minusDays(5),
            completed = true,
        ),
        TaskItem(
            id = 8,
            title = "Book dentist appointment",
            category = "Health",
            dueDate = today.plusDays(6),
        ),
    )
}
