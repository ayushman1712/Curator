package com.todo.curator.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.todo.curator.data.TaskItem
import com.todo.curator.ui.theme.Primary
import com.todo.curator.ui.theme.SecondaryContainer
import com.todo.curator.ui.theme.SurfaceLow
import com.todo.curator.ui.theme.SurfaceLowest
import com.todo.curator.ui.theme.Tertiary
import java.time.LocalDate

@Composable
fun MineScreen(tasks: List<TaskItem>) {
    val completed = tasks.count { it.completed }
    val pending = tasks.count { !it.completed }
    val last7Days = (6 downTo 0).map { LocalDate.now().minusDays(it.toLong()) }
    val completionMap = last7Days.associateWith { day -> tasks.count { it.completedDate == day } }
    val pendingByCategory = tasks.filter { !it.completed }.groupingBy { it.category }.eachCount()

    LazyColumn(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item {
            Text("Statistics", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    value = completed.toString(),
                    label = "Completed Tasks",
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    value = pending.toString(),
                    label = "Pending Tasks",
                    highlighted = false,
                )
            }
        }
        item {
            Card {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceLowest)
                        .padding(18.dp),
                ) {
                    Text("Daily Task Completion", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        last7Days.forEach { day ->
                            val value = completionMap.getValue(day)
                            val max = (completionMap.values.maxOrNull() ?: 1).coerceAtLeast(1)
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height((30 + (120 * (value.toFloat() / max))).dp)
                                        .background(if (day == LocalDate.now()) Primary else SecondaryContainer, MaterialTheme.shapes.medium),
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(day.dayOfWeek.name.take(1), style = MaterialTheme.typography.labelMedium)
                            }
                        }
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
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text("Pending Tasks by Category", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            PieChart(pendingByCategory = pendingByCategory)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(pending.toString(), style = MaterialTheme.typography.headlineMedium)
                                Text("Total", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            val palette = listOf(Primary, Tertiary, SecondaryContainer, Color(0xFF8B80F9))
                            pendingByCategory.entries.sortedByDescending { it.value }.forEachIndexed { index, entry ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(SurfaceLow, MaterialTheme.shapes.medium)
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .height(10.dp)
                                                .fillMaxWidth(0.08f)
                                                .background(palette[index % palette.size], MaterialTheme.shapes.small),
                                        )
                                        Text(entry.key)
                                    }
                                    Text(entry.value.toString(), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(88.dp)) }
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    highlighted: Boolean = true,
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (highlighted) SurfaceLowest else SurfaceLow)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(value, style = MaterialTheme.typography.headlineLarge)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PieChart(pendingByCategory: Map<String, Int>) {
    val palette = listOf(Primary, Tertiary, SecondaryContainer, Color(0xFF8B80F9))
    val total = pendingByCategory.values.sum().coerceAtLeast(1)
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
    ) {
        var startAngle = -90f
        val diameter = size.minDimension
        pendingByCategory.entries.sortedByDescending { it.value }.forEachIndexed { index, entry ->
            val sweep = (entry.value / total.toFloat()) * 360f
            drawArc(
                color = palette[index % palette.size],
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                style = Stroke(width = 34f, cap = StrokeCap.Butt),
                size = Size(diameter, diameter),
            )
            startAngle += sweep
        }
    }
}
