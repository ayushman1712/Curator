package com.todo.curator.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.todo.curator.data.DraftTask
import com.todo.curator.data.SortOption
import com.todo.curator.data.SubTask
import com.todo.curator.data.TaskItem
import com.todo.curator.data.TaskStorage
import com.todo.curator.ui.screens.CalendarScreen
import com.todo.curator.ui.screens.MineScreen
import com.todo.curator.ui.screens.TasksScreen
import com.todo.curator.ui.theme.Primary
import com.todo.curator.ui.theme.PrimaryContainer
import com.todo.curator.ui.theme.Surface
import com.todo.curator.ui.theme.SurfaceLowest
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private enum class AppTab(val title: String) {
    Tasks("Tasks"),
    Calendar("Calendar"),
    Mine("Mine"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CuratorApp() {
    val context = LocalContext.current
    val loadedState = remember { TaskStorage.load(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableStateOf(AppTab.Tasks) }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var sortOption by rememberSaveable { mutableStateOf(SortOption.DEADLINE) }
    var taskInputOpen by rememberSaveable { mutableStateOf(false) }
    var categoryDialogOpen by rememberSaveable { mutableStateOf(false) }
    var selectedCalendarDate by remember { mutableStateOf(LocalDate.now()) }
    var categories by remember { mutableStateOf(loadedState.categories) }
    var tasks by remember { mutableStateOf(loadedState.tasks) }
    var editingTaskId by remember { mutableStateOf<Int?>(null) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(tasks, categories) {
        TaskStorage.save(context, tasks, categories)
    }

    fun upsertTask(draft: DraftTask, editingId: Int?) {
        if (draft.title.isBlank()) return
        val normalizedCategory = draft.category.ifBlank { "Work" }
        val mappedSubtasks = draft.subtasks
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .mapIndexed { idx, value -> SubTask(id = idx + 1, title = value) }

        if (editingId != null) {
            tasks = tasks.map { existing ->
                if (existing.id == editingId) {
                    existing.copy(
                        title = draft.title.trim(),
                        description = draft.description.trim(),
                        category = normalizedCategory,
                        dueDate = draft.dueDate,
                        priority = draft.priority,
                        subtasks = mappedSubtasks,
                    )
                } else {
                    existing
                }
            }
        } else {
            val newTask = TaskItem(
                id = (tasks.maxOfOrNull { it.id } ?: 0) + 1,
                title = draft.title.trim(),
                description = draft.description.trim(),
                category = normalizedCategory,
                dueDate = draft.dueDate,
                priority = draft.priority,
                subtasks = mappedSubtasks,
            )
            tasks = listOf(newTask) + tasks
        }

        if (normalizedCategory !in categories) {
            categories = categories + normalizedCategory
        }
    }

    val sortedTasks = remember(tasks, sortOption) {
        when (sortOption) {
            SortOption.NEWEST -> tasks.sortedByDescending { it.id }
            SortOption.DEADLINE -> tasks.sortedBy { it.dueDate ?: LocalDate.MAX }
            SortOption.CATEGORY -> tasks.sortedBy { it.category }
        }
    }
    val filteredTasks = remember(sortedTasks, selectedCategory, searchQuery) {
        sortedTasks.filter { task ->
            (selectedCategory == "All" || task.category == selectedCategory) &&
                (searchQuery.isBlank() || task.title.contains(searchQuery, ignoreCase = true))
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(
                color = Surface.copy(alpha = 0.88f),
                tonalElevation = 0.dp,
                modifier = Modifier.statusBarsPadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "The Curator",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = when (selectedTab) {
                                AppTab.Tasks -> "Today\'s focus"
                                AppTab.Calendar -> "Monthly rhythm"
                                AppTab.Mine -> "Personal insights"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OverflowMenu(
                        searchOpen = searchOpen,
                        sortOption = sortOption,
                        onManageCategories = { categoryDialogOpen = true },
                        onToggleSearch = { searchOpen = !searchOpen },
                        onSortSelected = { sortOption = it },
                        onPrint = {
                            scope.launch {
                                snackbarHostState.showSnackbar("Print export can be connected next.")
                            }
                        },
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTaskId = null
                    taskInputOpen = true
                },
                containerColor = Primary,
                contentColor = Color.White,
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add task")
            }
        },
        bottomBar = {
            NavigationBar(containerColor = Surface.copy(alpha = 0.9f)) {
                listOf(
                    AppTab.Tasks to Icons.Rounded.CheckCircle,
                    AppTab.Calendar to Icons.Rounded.CalendarMonth,
                    AppTab.Mine to Icons.Rounded.Person,
                ).forEach { (tab, icon) ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(icon, contentDescription = tab.title) },
                        label = { Text(tab.title) },
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
        ) {
            if (selectedTab == AppTab.Tasks) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    categories.forEach { category ->
                        AssistChip(
                            onClick = { selectedCategory = category },
                            label = { Text(category) },
                            leadingIcon = if (selectedCategory == category) {
                                { Icon(Icons.Rounded.Check, null) }
                            } else {
                                null
                            },
                        )
                    }
                }
                AnimatedVisibility(visible = searchOpen) {
                    Column {
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search tasks") },
                            singleLine = true,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            when (selectedTab) {
                AppTab.Tasks -> TasksScreen(
                    tasks = filteredTasks,
                    today = LocalDate.now(),
                    onToggleTask = { task ->
                        tasks = tasks.map {
                            if (it.id == task.id) {
                                it.copy(
                                    completed = !it.completed,
                                    completedDate = if (!it.completed) LocalDate.now() else null,
                                )
                            } else {
                                it
                            }
                        }
                    },
                    onEditTask = { task ->
                        editingTaskId = task.id
                        taskInputOpen = true
                    },
                    onDeleteTask = { task ->
                        tasks = tasks.filterNot { it.id == task.id }
                        scope.launch { snackbarHostState.showSnackbar("Task deleted") }
                    },
                )

                AppTab.Calendar -> CalendarScreen(
                    tasks = tasks,
                    selectedDate = selectedCalendarDate,
                    onDateSelected = { selectedCalendarDate = it },
                )

                AppTab.Mine -> MineScreen(tasks = tasks)
            }
        }
    }

    if (categoryDialogOpen) {
        ManageCategoriesDialog(
            categories = categories,
            onDismiss = { categoryDialogOpen = false },
            onAddCategory = { newCategory ->
                if (newCategory.isNotBlank() && newCategory !in categories) {
                    categories = categories + newCategory
                }
            },
            onRemoveCategory = { category ->
                val usedCount = tasks.count { it.category == category }
                if (usedCount > 0) {
                    scope.launch {
                        snackbarHostState.showSnackbar("Can\'t remove category with existing tasks")
                    }
                } else {
                    categories = categories.filterNot { it == category }
                    if (selectedCategory == category) {
                        selectedCategory = "All"
                    }
                }
            },
        )
    }

    if (taskInputOpen) {
        val editingTask = tasks.firstOrNull { it.id == editingTaskId }
        ModalBottomSheet(
            onDismissRequest = {
                taskInputOpen = false
                editingTaskId = null
            },
            sheetState = sheetState,
            containerColor = SurfaceLowest,
        ) {
            AddTaskSheet(
                categories = categories.filterNot { it == "All" },
                initialDraft = editingTask?.toDraft() ?: DraftTask(
                    category = categories.firstOrNull { it != "All" } ?: "Work",
                ),
                submitLabel = if (editingTask == null) "Create" else "Update",
                onClose = {
                    taskInputOpen = false
                    editingTaskId = null
                },
                onCreate = { draft ->
                    upsertTask(draft, editingTaskId)
                    taskInputOpen = false
                    editingTaskId = null
                    scope.launch {
                        snackbarHostState.showSnackbar(if (editingTask == null) "Task created" else "Task updated")
                    }
                },
            )
        }
    }
}

@Composable
private fun OverflowMenu(
    searchOpen: Boolean,
    sortOption: SortOption,
    onManageCategories: () -> Unit,
    onToggleSearch: () -> Unit,
    onSortSelected: (SortOption) -> Unit,
    onPrint: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    var sortMenuOpen by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { menuOpen = true }) {
            Icon(Icons.Rounded.MoreHoriz, contentDescription = "More")
        }
        DropdownMenu(
            expanded = menuOpen,
            onDismissRequest = {
                menuOpen = false
                sortMenuOpen = false
            },
        ) {
            DropdownMenuItem(
                text = { Text("Manage categories") },
                leadingIcon = { Icon(Icons.Rounded.Settings, null) },
                onClick = {
                    menuOpen = false
                    onManageCategories()
                },
            )
            DropdownMenuItem(
                text = { Text(if (searchOpen) "Hide search" else "Search") },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                onClick = {
                    menuOpen = false
                    onToggleSearch()
                },
            )
            DropdownMenuItem(
                text = { Text("Sort by: ${sortOption.label}") },
                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Sort, null) },
                onClick = { sortMenuOpen = !sortMenuOpen },
            )
            if (sortMenuOpen) {
                SortOption.entries.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.label) },
                        leadingIcon = {
                            if (sortOption == option) {
                                Icon(Icons.Rounded.Check, null)
                            }
                        },
                        onClick = {
                            menuOpen = false
                            sortMenuOpen = false
                            onSortSelected(option)
                        },
                    )
                }
            }
            DropdownMenuItem(
                text = { Text("Print") },
                leadingIcon = { Icon(Icons.Rounded.Print, null) },
                onClick = {
                    menuOpen = false
                    onPrint()
                },
            )
        }
    }
}

@Composable
private fun ManageCategoriesDialog(
    categories: List<String>,
    onDismiss: () -> Unit,
    onAddCategory: (String) -> Unit,
    onRemoveCategory: (String) -> Unit,
) {
    var newCategory by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    onAddCategory(newCategory.trim())
                    newCategory = ""
                },
            ) {
                Text("Add")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        title = { Text("Manage categories") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.filterNot { it == "All" }.forEach { category ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(category)
                        IconButton(onClick = { onRemoveCategory(category) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete category")
                        }
                    }
                }
                OutlinedTextField(
                    value = newCategory,
                    onValueChange = { newCategory = it },
                    placeholder = { Text("New category") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTaskSheet(
    categories: List<String>,
    initialDraft: DraftTask,
    submitLabel: String,
    onClose: () -> Unit,
    onCreate: (DraftTask) -> Unit,
) {
    var draft by remember(initialDraft) { mutableStateOf(initialDraft) }
    var showCategoryMenu by remember { mutableStateOf(false) }
    var showSubtaskField by remember { mutableStateOf(false) }
    var newSubtask by remember { mutableStateOf("") }
    var openDateDialog by remember { mutableStateOf(false) }

    val keyboardController = LocalSoftwareKeyboardController.current
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = draft.dueDate
            ?.atStartOfDay(ZoneId.systemDefault())
            ?.toInstant()
            ?.toEpochMilli(),
    )

    if (openDateDialog) {
        DatePickerDialog(
            onDismissRequest = { openDateDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis
                        draft = draft.copy(
                            dueDate = millis?.let {
                                Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
                            },
                        )
                        openDateDialog = false
                    },
                ) {
                    Text("Set")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        draft = draft.copy(dueDate = null)
                        openDateDialog = false
                    }) {
                        Text("Clear")
                    }
                    TextButton(onClick = { openDateDialog = false }) {
                        Text("Cancel")
                    }
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(52.dp)
                .height(4.dp)
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), MaterialTheme.shapes.large),
        )
        OutlinedTextField(
            value = draft.title,
            onValueChange = { draft = draft.copy(title = it) },
            placeholder = { Text("Input new task here") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = draft.description,
            onValueChange = { draft = draft.copy(description = it) },
            placeholder = { Text("Description (optional)") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 3,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box {
                SheetActionChip(
                    label = draft.category,
                    icon = Icons.Rounded.CheckCircle,
                    onClick = { showCategoryMenu = true },
                )
                DropdownMenu(expanded = showCategoryMenu, onDismissRequest = { showCategoryMenu = false }) {
                    categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category) },
                            onClick = {
                                draft = draft.copy(category = category)
                                showCategoryMenu = false
                            },
                        )
                    }
                }
            }
            SheetActionChip(
                label = draft.dueDate?.toString() ?: "Deadline",
                icon = Icons.Rounded.CalendarMonth,
                onClick = { openDateDialog = true },
            )
            SheetActionChip(
                label = "Subtasks",
                icon = Icons.Rounded.AccountTree,
                onClick = { showSubtaskField = !showSubtaskField },
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Priority", modifier = Modifier.weight(1f))
            Switch(
                checked = draft.priority,
                onCheckedChange = { draft = draft.copy(priority = it) },
            )
        }

        AnimatedVisibility(showSubtaskField) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        modifier = Modifier.weight(1f),
                        value = newSubtask,
                        onValueChange = { newSubtask = it },
                        placeholder = { Text("Add subtask") },
                        singleLine = true,
                    )
                    TextButton(
                        onClick = {
                            if (newSubtask.isNotBlank()) {
                                draft = draft.copy(subtasks = draft.subtasks + newSubtask.trim())
                                newSubtask = ""
                            }
                        },
                    ) {
                        Text("Add")
                    }
                }
                draft.subtasks.forEachIndexed { idx, subtask ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${idx + 1}. $subtask",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        IconButton(onClick = {
                            draft = draft.copy(subtasks = draft.subtasks.filterIndexed { i, _ -> i != idx })
                        }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove subtask")
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(onClick = onClose) {
                Text("Cancel")
            }
            Spacer(Modifier.width(8.dp))
            TextButton(
                onClick = {
                    keyboardController?.hide()
                    onCreate(draft)
                },
                modifier = Modifier.background(
                    brush = Brush.linearGradient(listOf(Primary, PrimaryContainer)),
                    shape = MaterialTheme.shapes.extraLarge,
                ),
            ) {
                Icon(Icons.Rounded.Check, null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text(submitLabel, color = Color.White)
            }
        }
    }
}

@Composable
private fun SheetActionChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    OutlinedButton(onClick = onClick) {
        Icon(icon, null)
        Spacer(Modifier.width(8.dp))
        Text(label)
    }
}

private fun TaskItem.toDraft(): DraftTask {
    return DraftTask(
        title = title,
        description = description,
        category = category,
        dueDate = dueDate,
        priority = priority,
        subtasks = subtasks.map { it.title },
    )
}
