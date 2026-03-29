package com.todo.curator.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

data class StoredState(
    val tasks: List<TaskItem>,
    val categories: List<String>,
)

object TaskStorage {
    private const val PREFS = "curator_prefs"
    private const val KEY_STATE = "state_json"

    fun load(context: Context): StoredState {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_STATE, null) ?: return defaultState()
        return runCatching { parseState(raw) }.getOrElse { defaultState() }
    }

    fun save(
        context: Context,
        tasks: List<TaskItem>,
        categories: List<String>,
    ) {
        val payload = JSONObject().apply {
            put("categories", JSONArray(categories))
            put("tasks", JSONArray(tasks.map { encodeTask(it) }))
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_STATE, payload.toString())
            .apply()
    }

    private fun parseState(raw: String): StoredState {
        val root = JSONObject(raw)
        val categories = mutableListOf<String>()
        val categoryArray = root.optJSONArray("categories") ?: JSONArray()
        for (index in 0 until categoryArray.length()) {
            val category = categoryArray.optString(index)
            if (category.isNotBlank()) categories += category
        }
        if ("All" !in categories) categories.add(0, "All")

        val tasks = mutableListOf<TaskItem>()
        val taskArray = root.optJSONArray("tasks") ?: JSONArray()
        for (index in 0 until taskArray.length()) {
            val taskObj = taskArray.optJSONObject(index) ?: continue
            tasks += decodeTask(taskObj)
        }
        return StoredState(tasks = tasks, categories = categories)
    }

    private fun encodeTask(task: TaskItem): JSONObject {
        return JSONObject().apply {
            put("id", task.id)
            put("title", task.title)
            put("description", task.description)
            put("category", task.category)
            put("dueDate", task.dueDate?.toString())
            put("completedDate", task.completedDate?.toString())
            put("completed", task.completed)
            put("priority", task.priority)
            put(
                "subtasks",
                JSONArray(task.subtasks.map { sub ->
                    JSONObject().apply {
                        put("id", sub.id)
                        put("title", sub.title)
                        put("completed", sub.completed)
                    }
                }),
            )
        }
    }

    private fun decodeTask(obj: JSONObject): TaskItem {
        val subtasks = mutableListOf<SubTask>()
        val subtasksArray = obj.optJSONArray("subtasks") ?: JSONArray()
        for (subIndex in 0 until subtasksArray.length()) {
            val subObj = subtasksArray.optJSONObject(subIndex) ?: continue
            subtasks += SubTask(
                id = subObj.optInt("id", subIndex + 1),
                title = subObj.optString("title"),
                completed = subObj.optBoolean("completed", false),
            )
        }
        return TaskItem(
            id = obj.optInt("id"),
            title = obj.optString("title"),
            description = obj.optString("description"),
            category = obj.optString("category", "Work"),
            dueDate = parseDate(obj.optString("dueDate")),
            completedDate = parseDate(obj.optString("completedDate")),
            completed = obj.optBoolean("completed", false),
            priority = obj.optBoolean("priority", false),
            subtasks = subtasks,
        )
    }

    private fun parseDate(value: String?): LocalDate? {
        if (value.isNullOrBlank() || value == "null") return null
        return runCatching { LocalDate.parse(value) }.getOrNull()
    }

    private fun defaultState(): StoredState {
        return StoredState(
            tasks = SampleData.tasks(),
            categories = SampleData.baseCategories + listOf("Health"),
        )
    }
}
