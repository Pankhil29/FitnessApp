package com.example.fitnessfirebase.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.fitnessfirebase.ui.theme.*
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.delay
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.example.fitnessfirebase.FitnessRepository
import androidx.compose.ui.res.stringResource
import com.example.fitnessfirebase.R

@Composable
fun WorkoutHubScreen(
    modifier: Modifier = Modifier,
    email: String,
    repository: FitnessRepository
) {
    var isRunning by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var seconds by remember { mutableStateOf(0) }

    var exerciseType by remember { mutableStateOf("Running") }
    var exerciseGoalMins by remember { mutableStateOf("") }
    var exerciseGoalSecs by remember { mutableStateOf("") }
    var exerciseGoalDist by remember { mutableStateOf("") }

    LaunchedEffect(isRunning) {
        if (isRunning) {
            while (isRunning) {
                delay(1000L)
                seconds++
            }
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
        Text(stringResource(R.string.workout_hub), style = Typography.displayLarge, color = TextPrimary)

        QuickStartDashboard(onExerciseSelect = { selectedType ->
            exerciseType = selectedType
            showGoalDialog = true
        })

        Text(stringResource(R.string.target_muscles), style = Typography.titleLarge, color = TextPrimary, fontWeight = FontWeight.Bold)

        val categories = listOf("Chest", "Back", "Legs", "Core", "Arms", "Shoulders")
        Box(modifier = Modifier.height(400.dp)) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(categories) { category ->
                    CategoryCard(category) { selectedCategory = it }
                }
            }
        }
    }

    if (showGoalDialog) {
        ExerciseGoalDialog(type = exerciseType, onDismiss = { showGoalDialog = false },
            onStart = { mins, secs, dist ->
                exerciseGoalMins = mins; exerciseGoalSecs = secs; exerciseGoalDist = dist
                seconds = 0; isRunning = true; showGoalDialog = false
            }
        )
    }

    if (isRunning) {
        Dialog(onDismissRequest = {}, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            FullScreenWorkout(
                exerciseType = exerciseType,
                goalMins = exerciseGoalMins,
                goalSecs = exerciseGoalSecs,
                goalDistance = exerciseGoalDist,
                seconds = seconds,
                onStop = {
                    val distanceReached = String.format("%.2f", seconds * 0.002f)
                    val caloriesBurned = (seconds * 0.1).toInt()
                    repository.saveWorkoutSession(email, exerciseType, seconds, distanceReached)
                    repository.addFoodLog(email, com.example.fitnessfirebase.FoodLog(
                        name = "Workout: $exerciseType",
                        type = "Exercise",
                        calories = -caloriesBurned,
                        prot = 0, carb = 0, fat = 0
                    ))
                    isRunning = false
                }
            )
        }
    }

    if (selectedCategory != null) {
        ExerciseDialog(category = selectedCategory!!, onDismiss = { selectedCategory = null })
    }
}

@Composable
fun QuickStartDashboard(onExerciseSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(stringResource(R.string.quick_start), style = Typography.titleLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            QuickStartWidget("Running", Icons.Filled.LocationOn, Color(0xFFE3F2FD), Color(0xFF1E88E5), onExerciseSelect)
            QuickStartWidget("Cycling", Icons.Filled.PlayArrow, Color(0xFFFBE9E7), Color(0xFFF4511E), onExerciseSelect)
            QuickStartWidget("Yoga", Icons.Filled.Face, Color(0xFFE8F5E9), Color(0xFF43A047), onExerciseSelect)
            QuickStartWidget("Walking", Icons.AutoMirrored.Filled.List, Color(0xFFF3E5F5), Color(0xFF8E24AA), onExerciseSelect)
        }
    }
}

@Composable
fun ExerciseGoalDialog(type: String, onDismiss: () -> Unit, onStart: (String, String, String) -> Unit) {
    var goalMins by remember { mutableStateOf("") }
    var goalSecs by remember { mutableStateOf("") }
    var goalDist by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(32.dp).background(PrimaryVibrant.copy(alpha=0.1f), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = PrimaryVibrant, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(stringResource(R.string.start_workout, type), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(stringResource(R.string.time_to_sweat), fontSize = 13.sp, color = TextSecondary)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 12.dp)) {
                Text(stringResource(R.string.set_time_goal), fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = goalMins, onValueChange = { goalMins = it },
                        label = { Text(stringResource(R.string.mins)) },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = goalSecs, onValueChange = { goalSecs = it },
                        label = { Text(stringResource(R.string.secs)) },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                if (type != "Yoga") {
                    Text(stringResource(R.string.set_dist_goal), fontWeight = FontWeight.SemiBold, color = TextPrimary, modifier = Modifier.padding(top = 8.dp))
                    OutlinedTextField(
                        value = goalDist, onValueChange = { goalDist = it },
                        label = { Text(stringResource(R.string.dist_km)) },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onStart(goalMins, goalSecs, goalDist) }, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryVibrant)) {
                Text(stringResource(R.string.start_now))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel), color = TextSecondary) }
        }
    )
}

@Composable
fun FullScreenWorkout(exerciseType: String, goalMins: String, goalSecs: String, goalDistance: String, seconds: Int, onStop: () -> Unit) {
    val durationString = String.format("%02d:%02d:%02d", seconds / 3600, (seconds % 3600) / 60, seconds % 60)
    val distanceKmFloat = seconds * 0.0015f
    val distanceKm = String.format("%.2f", distanceKmFloat)

    val paceString = if (distanceKmFloat > 0) {
        val totalMinutes = seconds / 60f
        val paceDecimal = totalMinutes / distanceKmFloat
        val pMins = paceDecimal.toInt()
        val pSecs = ((paceDecimal - pMins) * 60).toInt()
        String.format("%d'%02d\"", pMins, pSecs)
    } else "0'00\""

    val targetMins = goalMins.toIntOrNull() ?: 0
    val targetSecs = goalSecs.toIntOrNull() ?: 0
    val totalTargetSeconds = targetMins * 60 + targetSecs
    val goalKm = goalDistance.toFloatOrNull()

    var showCongrats by remember { mutableStateOf(false) }
    var congratulationDismissed by remember { mutableStateOf(false) }

    LaunchedEffect(seconds) {
        val reachedTime = totalTargetSeconds > 0 && seconds == totalTargetSeconds
        val reachedDist = goalKm != null && goalKm > 0f && distanceKmFloat >= goalKm && (distanceKmFloat - 0.0015f) < goalKm
        if ((reachedTime || reachedDist) && !congratulationDismissed && !showCongrats) {
            showCongrats = true
        }
    }

    if (showCongrats) {
        AlertDialog(
            onDismissRequest = { showCongrats = false; congratulationDismissed = true },
            title = { Text(stringResource(R.string.goal_reached), fontWeight = FontWeight.Bold, color = PrimaryVibrant) },
            text = { Text(stringResource(R.string.congrats_msg, exerciseType)) },
            confirmButton = {
                Button(onClick = { showCongrats = false; congratulationDismissed = true }) {
                    Text(stringResource(R.string.keep_going))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCongrats = false; congratulationDismissed = true; onStop() }) {
                    Text(stringResource(R.string.finish_workout))
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(PrimaryVibrant).padding(24.dp)) {
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(20.dp)) {
                Text(text = exerciseType.uppercase(), color = Color.White, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp), fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(text = durationString, color = Color.White, fontSize = 72.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(40.dp))
            Row(modifier = Modifier.fillMaxWidth().background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp)).padding(vertical = 24.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                MetricColumn(title = stringResource(R.string.distance), value = distanceKm, unit = "KM")
                MetricColumn(title = stringResource(R.string.avg_pace), value = paceString, unit = "/KM")
            }
            Spacer(modifier = Modifier.height(60.dp))
            Button(onClick = onStop, colors = ButtonDefaults.buttonColors(containerColor = Color.White), shape = RoundedCornerShape(50)) {
                Icon(Icons.Filled.Close, null, tint = PrimaryVibrant)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.finish), color = PrimaryVibrant, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
fun ExerciseDialog(category: String, onDismiss: () -> Unit) {
    val exercises = when (category) {
        "Chest" -> listOf("Bench Press", "Push-ups", "Dumbbell Flys")
        "Back" -> listOf("Pull-ups", "Deadlifts", "Lat Pulldowns")
        "Legs" -> listOf("Squats", "Leg Press", "Lunges")
        else -> listOf("Plank", "Bicep Curls", "Shoulder Press")
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.routine_title, category), fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                exercises.forEach { exercise ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            AsyncImage(model = "https://images.unsplash.com/photo-1517836357463-d25dfeac3438?w=500&q=80", contentDescription = null, modifier = Modifier.fillMaxWidth().height(120.dp), contentScale = ContentScale.Crop)
                            Text(exercise, modifier = Modifier.padding(12.dp), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        },
        confirmButton = { Button(onClick = onDismiss) { Text(stringResource(R.string.got_it)) } }
    )
}

// QuickStartWidget, MetricColumn, CategoryCard as it is logic-wise
@Composable
fun QuickStartWidget(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, bgColor: Color, iconColor: Color, onClick: (String) -> Unit) {
    Card(
        modifier = Modifier.width(130.dp).height(140.dp).shadow(6.dp, RoundedCornerShape(24.dp)).clickable { onClick(title) },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Column(modifier = Modifier.padding(16.dp).fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Box(modifier = Modifier.size(40.dp).background(Color.White.copy(alpha = 0.8f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = iconColor, modifier = Modifier.size(24.dp))
            }
            Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = iconColor)
        }
    }
}

@Composable
fun MetricColumn(title: String, value: String, unit: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(4.dp))
            Text(unit, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp))
        }
        Text(title.uppercase(), color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun CategoryCard(title: String, onCategorySelect: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().height(100.dp).clickable { onCategorySelect(title) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Row(modifier = Modifier.fillMaxSize().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).background(PrimaryVibrant.copy(0.1f), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Build, null, tint = PrimaryVibrant)
            }
            Spacer(Modifier.width(12.dp))
            Text(title, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
    }
}