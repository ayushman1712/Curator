package com.todo.curator.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.todo.curator.data.TaskItem
import com.todo.curator.ui.theme.Primary
import com.todo.curator.ui.theme.SurfaceLowest
import com.todo.curator.ui.theme.Tertiary
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CalendarScreen(
    tasks: List<TaskItem>,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
) {
    var visibleMonth by remember(selectedDate) { mutableStateOf(YearMonth.from(selectedDate)) }
    val completedByDay = tasks.filter { it.completed && it.completedDate != null }.groupBy { it.completedDate!! }
    val monthDays = remember(visibleMonth) { buildCalendarCells(visibleMonth) }
    val dayTasks = tasks.filter { it.dueDate == selectedDate || it.completedDate == selectedDate }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = visibleMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                    style = MaterialTheme.typography.headlineMedium,
                )
                Row {
                    IconButton(onClick = { visibleMonth = visibleMonth.minusMonths(1) }) {
                        Icon(Icons.Rounded.ChevronLeft, null)
                    }
                    IconButton(onClick = { visibleMonth = visibleMonth.plusMonths(1) }) {
                        Icon(Icons.Rounded.ChevronRight, null)
                    }
                }
            }
        }
        item {
            Card {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceLowest)
                        .padding(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        DayOfWeek.values().forEach {
                            Text(
                                text = it.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    monthDays.chunked(7).forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            week.forEach { date ->
                                CalendarDayCell(
                                    date = date,
                                    isCurrentMonth = date.month == visibleMonth.month,
                                    isSelected = date == selectedDate,
                                    completionCount = completedByDay[date].orEmpty().size,
                                    onClick = { onDateSelected(date) },
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = selectedDate.format(DateTimeFormatter.ofPattern("EEEE, MMM d")),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${dayTasks.size} Tasks",
                    style = MaterialTheme.typography.labelMedium,
                    color = Primary,
                )
            }
        }
        items(dayTasks, key = { it.id }) { task ->
            TaskTimelineCard(task = task)
        }
        item { Spacer(Modifier.height(88.dp)) }
    }
}

@Composable
private fun CalendarDayCell(
    date: LocalDate,
    isCurrentMonth: Boolean,
    isSelected: Boolean,
    completionCount: Int,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .aspectRatio(1f)
            .clickable(onClick = onClick)
            .padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .background(
                    if (isSelected) Primary else Color.Transparent,
                    shape = MaterialTheme.shapes.extraLarge,
                )
                .padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                color = when {
                    isSelected -> Color.White
                    isCurrentMonth -> MaterialTheme.colorScheme.onSurface
                    else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                },
            )
        }
        if (completionCount > 0 && !isSelected) {
            Canvas(modifier = Modifier.padding(top = 4.dp).height(6.dp).fillMaxWidth(0.4f)) {
                val dots = completionCount.coerceAtMost(3)
                repeat(dots) { index ->
                    drawCircle(
                        color = if (index % 2 == 0) Tertiary else Primary,
                        radius = 4f,
                        center = Offset((size.width / (dots + 1)) * (index + 1), size.height / 2),
                    )
                }
            }
        } else {
            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun TaskTimelineCard(task: TaskItem) {
    Card {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (task.priority) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f) else SurfaceLowest)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(task.title, style = MaterialTheme.typography.titleMedium)
            if (task.description.isNotBlank()) {
                Text(task.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                text = buildString {
                    append(task.category)
                    if (task.completed) append(" - Completed")
                    task.dueDate?.let { append(" - due $it") }
                },
                style = MaterialTheme.typography.labelMedium,
                color = if (task.priority) Primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun buildCalendarCells(month: YearMonth): List<LocalDate> {
    val firstDay = month.atDay(1)
    val startOffset = firstDay.dayOfWeek.value % 7
    val startDate = firstDay.minusDays(startOffset.toLong())
    return List(42) { startDate.plusDays(it.toLong()) }
}
