package com.example.fitnessfirebase.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitnessfirebase.FitnessRepository
import com.example.fitnessfirebase.ui.theme.*
import androidx.compose.foundation.clickable

@Composable
fun DashboardScreen(modifier: Modifier = Modifier, email: String, steps: Int, repository: FitnessRepository, onProfileClick: () -> Unit) {
    var waterCount by remember { mutableStateOf(0) }
    val stepGoal = 10000
    val waterGoal = 8

    LaunchedEffect(Unit) {
        repository.fetchWater(email) { glasses ->
            waterCount = glasses
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        HeaderSection(email, onProfileClick)
        ActivityRingsSection(steps, stepGoal)
        QuickStatsSection(
            waterCount = waterCount, 
            waterGoal = waterGoal,
            onAddWater = {
                val newCount = waterCount + 1
                waterCount = newCount
                repository.updateWater(email, newCount)
            }
        )
        DailyTasksSection()
    }
}

@Composable
fun HeaderSection(email: String, onProfileClick: () -> Unit) {
    val username = email.substringBefore("@").replaceFirstChar { it.uppercase() }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = "Hello, $username \uD83D\uDC4B", style = Typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(text = "Keep up the momentum!", style = Typography.bodyMedium, color = TextSecondary)
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(PrimaryVibrant.copy(alpha = 0.2f))
                .clickable { onProfileClick() },
            contentAlignment = Alignment.Center
        ) {
            Text(username.take(1), style = Typography.titleMedium, color = PrimaryVibrant)
        }
    }
}

@Composable
fun ActivityRingsSection(steps: Int, stepGoal: Int) {
    val calories = (steps * 0.05).toInt() // Dummy conversion
    val calorieGoal = 600
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(24.dp), spotColor = Color.Black.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                LegendItem("Calories", "$calories / $calorieGoal kcal", PrimaryVibrant)
                LegendItem("Steps", "$steps / $stepGoal", SuccessGreen)
                LegendItem("Sleep", "7 / 8 hrs", StandingPurple)
            }

            Box(modifier = Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                ActivityRing(
                    progress = calories.toFloat() / calorieGoal.toFloat(),
                    color = PrimaryVibrant,
                    radius = 50.dp,
                    strokeWidth = 10.dp
                )
                ActivityRing(
                    progress = steps.toFloat() / stepGoal.toFloat(),
                    color = SuccessGreen,
                    radius = 35.dp,
                    strokeWidth = 10.dp
                )
                ActivityRing(
                    progress = 7f / 8f, // Sleep hours
                    color = StandingPurple,
                    radius = 20.dp,
                    strokeWidth = 10.dp
                )
            }
        }
    }
}

@Composable
fun LegendItem(title: String, value: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(text = title, fontSize = 12.sp, color = TextSecondary)
            Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
    }
}

@Composable
fun ActivityRing(progress: Float, color: Color, radius: androidx.compose.ui.unit.Dp, strokeWidth: androidx.compose.ui.unit.Dp) {
    Canvas(modifier = Modifier.size(radius * 2)) {
        drawArc(
            color = color.copy(alpha = 0.2f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
        )
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360f * progress.coerceIn(0f, 1f),
            useCenter = false,
            style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun QuickStatsSection(waterCount: Int, waterGoal: Int, onAddWater: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        WaterCard(
            modifier = Modifier.weight(1f),
            waterCount = waterCount,
            waterGoal = waterGoal,
            onAddWater = onAddWater
        )
        StatCard(
            modifier = Modifier.weight(1f),
            title = "Streak",
            value = "14 Days",
            subtitle = "Keep it going!",
            iconColor = PrimaryVibrant,
            bgColor = PrimaryVibrant.copy(alpha = 0.1f)
        )
    }
}

@Composable
fun WaterCard(modifier: Modifier = Modifier, waterCount: Int, waterGoal: Int, onAddWater: () -> Unit) {
    Card(
        modifier = modifier.shadow(6.dp, RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(WaterBlue.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = WaterBlue)
                }
                IconButton(onClick = onAddWater, modifier = Modifier.size(32.dp).background(WaterBlue.copy(alpha = 0.1f), RoundedCornerShape(8.dp))) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Water", tint = WaterBlue, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "Water", fontSize = 14.sp, color = TextSecondary)
            Text(text = "$waterCount / ${waterGoal}G", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(text = if(waterCount >= waterGoal) "Goal Met!" else "${waterGoal - waterCount} glasses left", fontSize = 12.sp, color = TextSecondary)
        }
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String,
    iconColor: Color,
    bgColor: Color
) {
    Card(
        modifier = modifier.shadow(6.dp, RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = iconColor)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = title, fontSize = 14.sp, color = TextSecondary)
            Text(text = value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(text = subtitle, fontSize = 12.sp, color = TextSecondary)
        }
    }
}



@Composable
fun DailyTasksSection() {
    var taskInput by remember { mutableStateOf("") }
    var tasks by remember { mutableStateOf(listOf("Morning Run", "Drink 3L Water", "Yoga Session")) }
    var completedTasks by remember { mutableStateOf(setOf("Morning Run")) }

    Card(
        modifier = Modifier.fillMaxWidth().shadow(6.dp, RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Daily Tasks", style = Typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(modifier = Modifier.height(12.dp))
            
            // Task List
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                tasks.forEach { task ->
                    val isDone = completedTasks.contains(task)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Checkbox(
                            checked = isDone,
                            onCheckedChange = { checked ->
                                if (checked) completedTasks = completedTasks + task
                                else completedTasks = completedTasks - task
                            },
                            colors = CheckboxDefaults.colors(checkedColor = PrimaryVibrant)
                        )
                        Text(
                            text = task,
                            fontSize = 14.sp,
                            color = if (isDone) TextSecondary else TextPrimary,
                            textDecoration = if (isDone) androidx.compose.ui.text.style.TextDecoration.LineThrough else null,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { 
                            tasks = tasks - task
                            completedTasks = completedTasks - task 
                        }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Remove task", tint = TextSecondary, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Add Task input
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = taskInput,
                    onValueChange = { taskInput = it },
                    placeholder = { Text("New task...", fontSize = 14.sp) },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryVibrant,
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.3f)
                    )
                )
                Spacer(modifier = Modifier.width(12.dp))
                IconButton(
                    onClick = {
                        if (taskInput.isNotBlank()) {
                            tasks = tasks + taskInput
                            taskInput = ""
                        }
                    },
                    modifier = Modifier.size(50.dp).background(PrimaryVibrant, RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Task", tint = Color.White)
                }
            }
        }
    }
}

