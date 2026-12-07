package com.miestante.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.miestante.app.ui.theme.*
import com.miestante.app.ui.viewmodel.DailyBarData
import com.miestante.app.ui.viewmodel.StatsUiState
import kotlin.math.max

@Composable
fun StatsScreen(
    stats: StatsUiState,
    onChangeWeek: (Int) -> Unit,
    onUpdateGoals: (Int, Int) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showGoalsDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Estadísticas y Metas", style = MaterialTheme.typography.headlineMedium)
                    Text("Tu ritmo semanal y mensual", style = MaterialTheme.typography.bodyMedium)
                }
                IconButton(onClick = { showBackupDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Respaldo",
                        tint = TextSecondary
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = OrangeAccent,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Racha", style = MaterialTheme.typography.bodyMedium)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${stats.streakDays} días",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Completados", style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${stats.completedBooksCount} libros",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = SuccessGreen
                        )
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Tus Metas de Lectura", style = MaterialTheme.typography.titleMedium)
                        IconButton(onClick = { showGoalsDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar metas", tint = OrangeAccent)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    GoalProgressRow(
                        label = "Meta semanal",
                        current = stats.weeklyPagesRead,
                        goal = stats.weeklyGoal
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    GoalProgressRow(
                        label = "Meta mensual",
                        current = stats.monthlyPagesRead,
                        goal = stats.monthlyGoal
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (stats.weekOffset == 0) "Esta semana" else "Hace ${-stats.weekOffset} sem.",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Row {
                            IconButton(onClick = { onChangeWeek(-1) }) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Anterior", tint = TextPrimary)
                            }
                            IconButton(
                                onClick = { onChangeWeek(1) },
                                enabled = stats.weekOffset < 0
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Siguiente",
                                    tint = if (stats.weekOffset < 0) TextPrimary else DarkBorder
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    WeeklyBarChart(bars = stats.weeklyBars)
                }
            }
        }
    }

    if (showGoalsDialog) {
        EditGoalsDialog(
            currentWeekly = stats.weeklyGoal,
            currentMonthly = stats.monthlyGoal,
            onDismiss = { showGoalsDialog = false },
            onSave = { w, m ->
                onUpdateGoals(w, m)
                showGoalsDialog = false
            }
        )
    }

    if (showBackupDialog) {
        AlertDialog(
            onDismissRequest = { showBackupDialog = false },
            containerColor = DarkSurface,
            title = { Text("Respaldo local", color = TextPrimary) },
            text = {
                Text(
                    "Exporta tus libros, notas y sesiones a un archivo JSON o restaura una copia anterior.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showBackupDialog = false
                        onExportBackup()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent)
                ) {
                    Text("Exportar JSON", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showBackupDialog = false
                        onImportBackup()
                    }
                ) {
                    Text("Importar JSON", color = OrangeSoft)
                }
            }
        )
    }
}

@Composable
private fun GoalProgressRow(label: String, current: Int, goal: Int) {
    val ratio = (current.toFloat() / goal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val percent = ((current.toFloat() / goal.coerceAtLeast(1)) * 100).toInt()
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = TextPrimary, fontWeight = FontWeight.Medium)
            Text(
                text = "$current / $goal págs ($percent%)",
                color = if (current >= goal) SuccessGreen else OrangeSoft,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { ratio },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = if (current >= goal) SuccessGreen else OrangeAccent,
            trackColor = DarkSurfaceElevated
        )
    }
}

@Composable
private fun WeeklyBarChart(bars: List<DailyBarData>) {
    val maxPages = max(bars.maxOfOrNull { it.pages } ?: 1, 10)
    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            val count = bars.size.coerceAtLeast(1)
            val slotWidth = size.width / count
            val barWidth = slotWidth * 0.48f

            bars.forEachIndexed { index, bar ->
                val ratio = bar.pages.toFloat() / maxPages
                val barHeight = (size.height * 0.88f) * ratio
                val left = index * slotWidth + (slotWidth - barWidth) / 2f
                val top = size.height - barHeight

                drawRoundRect(
                    color = DarkSurfaceElevated,
                    topLeft = Offset(left, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                if (bar.pages > 0) {
                    drawRoundRect(
                        color = OrangeAccent,
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barHeight.coerceAtLeast(8f)),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            bars.forEach { bar ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (bar.pages > 0) "${bar.pages}" else "-",
                        fontSize = 11.sp,
                        color = if (bar.pages > 0) OrangeSoft else TextSecondary
                    )
                    Text(
                        text = bar.label,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun EditGoalsDialog(
    currentWeekly: Int,
    currentMonthly: Int,
    onDismiss: () -> Unit,
    onSave: (Int, Int) -> Unit
) {
    var weeklyText by remember { mutableStateOf(currentWeekly.toString()) }
    var monthlyText by remember { mutableStateOf(currentMonthly.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = { Text("Configurar metas", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = weeklyText,
                    onValueChange = { if (it.all { c -> c.isDigit() }) weeklyText = it },
                    label = { Text("Meta semanal (páginas)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OrangeAccent,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                OutlinedTextField(
                    value = monthlyText,
                    onValueChange = { if (it.all { c -> c.isDigit() }) monthlyText = it },
                    label = { Text("Meta mensual (páginas)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OrangeAccent,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = weeklyText.toIntOrNull() ?: currentWeekly
                    val m = monthlyText.toIntOrNull() ?: currentMonthly
                    onSave(w, m)
                },
                colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent)
            ) {
                Text("Guardar", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TextSecondary)
            }
        }
    )
}
