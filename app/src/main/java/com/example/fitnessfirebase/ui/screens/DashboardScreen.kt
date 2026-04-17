package com.example.fitnessfirebase.ui.screens

import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.res.stringResource
import com.example.fitnessfirebase.R
import java.util.Locale
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers


@Composable
fun DashboardScreen(modifier: Modifier = Modifier, email: String, steps: Int, repository: FitnessRepository, onProfileClick: () -> Unit) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // States
    var waterCount by remember { mutableStateOf(0) }
    var waterGoal by remember { mutableStateOf(8) }
    var displayName by remember { mutableStateOf("") }
    var consumedCalories by remember { mutableStateOf(0) }
    var calorieGoal by remember { mutableStateOf(2000) }
    var weatherMessage by remember { mutableStateOf("") }
    var showWaterTargetDialog by remember { mutableStateOf(false) }

    val stepGoal = 10000

    // Data Fetching Logic (Merged Weather + Nutrition)
    LaunchedEffect(email) {
        if (email.isNotEmpty()) {
            // 1. Water aur User Profile Fetch
            repository.fetchWater(email) { waterCount = it }
            repository.fetchUserProfile(email) { name, _, _, _, _ ->
                if (name.isNotEmpty()) displayName = name
            }

            // 2. Nutrition Logs (Calories) Fetch
            repository.fetchFoodLogs(email) { logs ->
                consumedCalories = logs.sumOf { it.calories }
            }

            // 3. Nutrition Goals Fetch
            repository.fetchNutritionGoals(email) { goal, _, _, _ ->
                calorieGoal = goal
            }

            // 4. Smart Water Logic + Weather Fetch
            repository.fetchWaterTarget(email) { baseGoal ->
                coroutineScope.launch(Dispatchers.Main) {
                    val cityName = "Ahmedabad"
                    val smartGoal = repository.getSmartWaterGoal(cityName, baseGoal)
                    waterGoal = smartGoal

                    // Weather Message set karna
                    weatherMessage = if (smartGoal > baseGoal) {
                        context.getString(R.string.weather_hot_msg, cityName)
                    } else {
                        context.getString(R.string.weather_normal_msg)
                    }
                }
            }
        }
    }

    // Progress Calculations (For Rings)
    val stepProgress = (steps.toFloat() / stepGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val waterProgress = (waterCount.toFloat() / waterGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val calorieProgress = (consumedCalories.toFloat() / calorieGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val totalProgressPercent = ((stepProgress + waterProgress + calorieProgress) / 3f * 100).toInt()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // 1. Header Section
        HeaderSection(
            name = if (displayName.isEmpty()) email.substringBefore("@") else displayName,
            onProfileClick = onProfileClick
        )

        // 2. Smart Weather Buddy Card
        if (weatherMessage.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = Color(0xFF1976D2))
                    Spacer(Modifier.width(12.dp))
                    Text(text = weatherMessage, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1565C0))
                }
            }
        }

        // 3. Activity Rings (Nutrition data added back)
        ActivityRingsSection(
            steps = steps,
            stepGoal = stepGoal,
            waterCount = waterCount,
            waterGoal = waterGoal,
            consumedCalories = consumedCalories,
            calorieGoal = calorieGoal,
            totalPercent = totalProgressPercent
        )

        // 4. Quick Stats
        QuickStatsSection(
            waterCount = waterCount,
            waterGoal = waterGoal,
            onAddWater = {
                val newCount = waterCount + 1
                waterCount = newCount
                repository.updateWater(email, newCount)
            },
            onWaterGoalClick = { showWaterTargetDialog = true }
        )

        // 5. Daily Tasks
        DailyTasksSection(email, repository)
    }

    // Water Goal Update Dialog
    if (showWaterTargetDialog) {
        var tempGoal by remember { mutableStateOf(waterGoal.toString()) }
        AlertDialog(
            onDismissRequest = { showWaterTargetDialog = false },
            title = { Text("Daily Water Goal") },
            text = {
                OutlinedTextField(
                    value = tempGoal,
                    onValueChange = { tempGoal = it },
                    label = { Text("Enter glasses") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                    )
                )
            },
            confirmButton = {
                Button(onClick = {
                    val newGoal = tempGoal.toIntOrNull() ?: waterGoal
                    waterGoal = newGoal
                    repository.updateWaterTarget(email, newGoal)
                    showWaterTargetDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showWaterTargetDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun HeaderSection(name: String, onProfileClick: () -> Unit) {
    val displayFriendlyName = if (name.isNotEmpty()) {
        name.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
    } else {
        "User"
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = stringResource(R.string.hello_user, displayFriendlyName), style = Typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(text = stringResource(R.string.keep_momentum), style = Typography.bodyMedium, color = TextSecondary)
        }
        Box(
            modifier = Modifier.size(48.dp).clip(CircleShape).background(PrimaryVibrant.copy(alpha = 0.2f)).clickable { onProfileClick() },
            contentAlignment = Alignment.Center
        ) {
            Text(name.take(1).uppercase(), style = Typography.titleMedium, color = PrimaryVibrant)
        }
    }

}

@Composable
fun ActivityRingsSection(
    steps: Int,
    stepGoal: Int,
    waterCount: Int,
    waterGoal: Int,
    consumedCalories: Int,
    calorieGoal: Int,
    totalPercent: Int
) {
    val calorieProgress = (consumedCalories.toFloat() / calorieGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val stepProgress = (steps.toFloat() / stepGoal.coerceIn(1, 100000)).coerceIn(0f, 1f)
    val waterProgress = (waterCount.toFloat() / waterGoal.coerceAtLeast(1)).coerceIn(0f, 1f)

    Card(
        modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LegendItem(stringResource(R.string.calories), "$consumedCalories / $calorieGoal", PrimaryVibrant)
                LegendItem(stringResource(R.string.steps), "$steps / $stepGoal", SuccessGreen)
                LegendItem(stringResource(R.string.water), "$waterCount / ${waterGoal}G", StandingPurple)
            }

            Box(modifier = Modifier.size(150.dp), contentAlignment = Alignment.Center) {
                ActivityRing(progress = calorieProgress, color = PrimaryVibrant, radius = 65.dp, strokeWidth = 10.dp)
                ActivityRing(progress = stepProgress, color = SuccessGreen, radius = 48.dp, strokeWidth = 10.dp)
                ActivityRing(progress = waterProgress, color = StandingPurple, radius = 31.dp, strokeWidth = 10.dp)
                Text(text = "$totalPercent%", fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = TextPrimary)
            }
        }
    }
}

@Composable
fun QuickStatsSection(waterCount: Int, waterGoal: Int, onAddWater: () -> Unit, onWaterGoalClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        WaterCard(
            modifier = Modifier.weight(1f).clickable { onWaterGoalClick() },
            waterCount = waterCount,
            waterGoal = waterGoal,
            onAddWater = onAddWater
        )
        StatCard(
            modifier = Modifier.weight(1f),
            title = stringResource(R.string.streak),
            value = "14 " + stringResource(R.string.days),
            subtitle = stringResource(R.string.keep_it_going),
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
                Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(WaterBlue.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = WaterBlue)
                }
                IconButton(onClick = onAddWater, modifier = Modifier.size(32.dp).background(WaterBlue.copy(alpha = 0.1f), RoundedCornerShape(8.dp))) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Water", tint = WaterBlue, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = stringResource(R.string.water), fontSize = 14.sp, color = TextSecondary)
            Text(text = "$waterCount / ${waterGoal}G", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(
                text = if(waterCount >= waterGoal) stringResource(R.string.goal_met)
                else stringResource(R.string.glasses_left, waterGoal - waterCount),
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun StatCard(modifier: Modifier = Modifier, title: String, value: String, subtitle: String, iconColor: Color, bgColor: Color) {
    Card(
        modifier = modifier.shadow(6.dp, RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(bgColor), contentAlignment = Alignment.Center) {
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
fun DailyTasksSection(email: String, repository: FitnessRepository) {
    var taskInput by remember { mutableStateOf("") }
    var tasks by remember { mutableStateOf(listOf<String>()) }
    var completedTasks by remember { mutableStateOf(setOf<String>()) }

    LaunchedEffect(Unit) {
        repository.fetchTasks(email) { fetchedTasks ->
            tasks = fetchedTasks.map { it.first }
            completedTasks = fetchedTasks.filter { it.second }.map { it.first }.toSet()
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth().shadow(6.dp, RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(stringResource(R.string.daily_tasks), style = Typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                tasks.forEach { task ->
                    val isDone = completedTasks.contains(task)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Checkbox(
                            checked = isDone,
                            onCheckedChange = { checked ->
                                if (checked) completedTasks = completedTasks + task
                                else completedTasks = completedTasks - task
                                repository.updateTaskStatus(email, task, checked)
                            },
                            colors = CheckboxDefaults.colors(checkedColor = PrimaryVibrant)
                        )
                        Text(text = task, fontSize = 14.sp, color = if (isDone) TextSecondary else TextPrimary, textDecoration = if (isDone) androidx.compose.ui.text.style.TextDecoration.LineThrough else null, modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            repository.deleteTask(email, task)
                            tasks = tasks - task
                            completedTasks = completedTasks - task
                        }) {
                            Icon(Icons.Filled.Delete, contentDescription = null, tint = Color.Red.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = taskInput,
                    onValueChange = { taskInput = it },
                    placeholder = { Text(stringResource(R.string.new_task), fontSize = 14.sp) },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(12.dp))
                IconButton(
                    onClick = {
                        if (taskInput.isNotBlank()) {
                            val newTask = taskInput
                            repository.addTask(email, newTask) { success ->
                                if (success) {
                                    tasks = tasks + newTask
                                    taskInput = ""
                                }
                            }
                        }
                    },
                    modifier = Modifier.size(50.dp).background(PrimaryVibrant, RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White)
                }
            }
        }
    }
}

// LegendItem aur ActivityRing as it is rahenge
@Composable
fun LegendItem(title: String, value: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(12.dp).clip(RoundedCornerShape(6.dp)).background(color))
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
        drawArc(color = color.copy(alpha = 0.2f), startAngle = 0f, sweepAngle = 360f, useCenter = false, style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round))
        drawArc(color = color, startAngle = -90f, sweepAngle = 360f * progress.coerceIn(0f, 1f), useCenter = false, style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round))
    }
}