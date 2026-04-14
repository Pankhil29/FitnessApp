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
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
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

@Composable
fun WorkoutHubScreen(modifier: Modifier = Modifier) {
    var isRunning by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var seconds by remember { mutableStateOf(0) }
    
    // Exercise state
    var exerciseType by remember { mutableStateOf("Running") }
    var exerciseGoalMins by remember { mutableStateOf("") }
    var exerciseGoalSecs by remember { mutableStateOf("") }
    var exerciseGoalDist by remember { mutableStateOf("") }

    LaunchedEffect(isRunning) {
        if (isRunning) {
            while(true) {
                delay(1000L)
                seconds++
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        WorkoutHeader()
        
        QuickStartDashboard(onExerciseSelect = { selectedType ->
            exerciseType = selectedType
            showGoalDialog = true
        })

        CategoriesSection(onCategorySelect = { selectedCategory = it })
    }

    if (showGoalDialog) {
        ExerciseGoalDialog(
            type = exerciseType,
            onDismiss = { showGoalDialog = false },
            onStart = { mins, secs, dist ->
                exerciseGoalMins = mins
                exerciseGoalSecs = secs
                exerciseGoalDist = dist
                seconds = 0
                isRunning = true
                showGoalDialog = false
            }
        )
    }

    if (isRunning) {
        Dialog(
            onDismissRequest = {},
            properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = false)
        ) {
            FullScreenWorkout(
                exerciseType = exerciseType,
                goalMins = exerciseGoalMins,
                goalSecs = exerciseGoalSecs,
                goalDistance = exerciseGoalDist,
                seconds = seconds,
                onStop = { isRunning = false }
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Quick Start", style = Typography.titleLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
        }
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            QuickStartWidget("Running", Icons.Filled.LocationOn, Color(0xFFE3F2FD), Color(0xFF1E88E5), onExerciseSelect)
            QuickStartWidget("Cycling", Icons.Filled.PlayArrow, Color(0xFFFBE9E7), Color(0xFFF4511E), onExerciseSelect)
            QuickStartWidget("Yoga", Icons.Filled.CheckCircle, Color(0xFFE8F5E9), Color(0xFF43A047), onExerciseSelect)
            QuickStartWidget("Walking", Icons.AutoMirrored.Filled.List, Color(0xFFF3E5F5), Color(0xFF8E24AA), onExerciseSelect)
            Spacer(modifier = Modifier.width(4.dp)) // padding at end
        }
    }
}

@Composable
fun QuickStartWidget(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, bgColor: Color, iconColor: Color, onClick: (String) -> Unit) {
    Card(
        modifier = Modifier
            .width(130.dp)
            .height(140.dp)
            .shadow(6.dp, RoundedCornerShape(24.dp), spotColor = iconColor.copy(alpha = 0.2f))
            .clickable { onClick(title) },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = iconColor, modifier = Modifier.size(26.dp))
            }
            Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = iconColor)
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
                    Text("Start $type", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Time to sweat!", fontSize = 13.sp, color = TextSecondary)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 12.dp)) {
                Text("Set Time Goal", fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = goalMins,
                        onValueChange = { goalMins = it },
                        label = { Text("Mins") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryVibrant,
                            unfocusedBorderColor = TextSecondary.copy(alpha = 0.3f)
                        )
                    )
                    OutlinedTextField(
                        value = goalSecs,
                        onValueChange = { goalSecs = it },
                        label = { Text("Secs") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryVibrant,
                            unfocusedBorderColor = TextSecondary.copy(alpha = 0.3f)
                        )
                    )
                }
                
                if (type != "Yoga") {
                    Text("Set Distance Goal", fontWeight = FontWeight.SemiBold, color = TextPrimary, modifier = Modifier.padding(top = 8.dp))
                    OutlinedTextField(
                        value = goalDist,
                        onValueChange = { goalDist = it },
                        label = { Text("Distance (km)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryVibrant,
                            unfocusedBorderColor = TextSecondary.copy(alpha = 0.3f)
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onStart(goalMins, goalSecs, goalDist) }, 
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryVibrant),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Start Now")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        },
        containerColor = SurfaceWhite
    )
}

@Composable
fun FullScreenWorkout(exerciseType: String, goalMins: String, goalSecs: String, goalDistance: String, seconds: Int, onStop: () -> Unit) {
    val durationString = String.format("%02d:%02d:%02d", seconds / 3600, (seconds % 3600) / 60, seconds % 60)
    val distanceKmFloat = seconds * 0.002f
    val distanceKm = String.format("%.2f", distanceKmFloat)
    val paceString = if (seconds > 0) "5'30\"" else "0'00\""

    val targetMins = goalMins.toIntOrNull() ?: 0
    val targetSecs = goalSecs.toIntOrNull() ?: 0
    val totalTargetSeconds = targetMins * 60 + targetSecs
    val goalKm = goalDistance.toFloatOrNull()
    
    var showCongrats by remember { mutableStateOf(false) }
    var congratulationDismissed by remember { mutableStateOf(false) }

    LaunchedEffect(seconds) {
        val reachedTime = totalTargetSeconds > 0 && seconds == totalTargetSeconds
        val reachedDist = goalKm != null && goalKm > 0f && distanceKmFloat >= goalKm && (distanceKmFloat - 0.002f) < goalKm // close enough to newly crossed
        if ((reachedTime || reachedDist) && !congratulationDismissed && !showCongrats) {
            showCongrats = true
        }
    }

    if (showCongrats) {
        val goalText = mutableListOf<String>()
        if (targetMins > 0) goalText.add("$targetMins min")
        if (targetSecs > 0) goalText.add("$targetSecs sec")
        if (goalKm != null && goalKm > 0f) goalText.add("$goalKm km")
        val niceGoalString = goalText.joinToString(" and ")

        AlertDialog(
            onDismissRequest = { 
                showCongrats = false 
                congratulationDismissed = true 
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFFD700), modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Goal Reached!", fontWeight = FontWeight.Bold, color = PrimaryVibrant)
                }
            },
            text = { Text("Congratulations! You've successfully completed your $niceGoalString target for $exerciseType. Keep up the great work!", fontSize = 16.sp) },
            confirmButton = {
                Button(onClick = { 
                    showCongrats = false 
                    congratulationDismissed = true 
                }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryVibrant)) {
                    Text("Keep Going")
                }
            },
            dismissButton = {
                TextButton(onClick = { 
                    showCongrats = false 
                    congratulationDismissed = true 
                    onStop() 
                }) { 
                    Text("Finish Workout", color = TextSecondary) 
                }
            },
            containerColor = SurfaceWhite
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryVibrant)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Active $exerciseType",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            
            val goalTexts = mutableListOf<String>()
            if (targetMins > 0 || targetSecs > 0) {
                var timeStr = ""
                if (targetMins > 0) timeStr += "${targetMins}m "
                if (targetSecs > 0) timeStr += "${targetSecs}s"
                goalTexts.add(timeStr.trim())
            }
            if (goalKm != null && goalKm > 0f) goalTexts.add("${goalKm}km")
            
            if (goalTexts.isNotEmpty()) {
                Text(
                    text = "Goal: ${goalTexts.joinToString(" • ")}",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 16.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(40.dp))
            
            Text(
                text = durationString,
                color = Color.White,
                fontSize = 64.sp,
                fontWeight = FontWeight.Black
            )
            
            Spacer(modifier = Modifier.height(40.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MetricColumn(title = "Distance", value = "$distanceKm km")
                MetricColumn(title = "Pace", value = paceString)
            }
            
            Spacer(modifier = Modifier.height(60.dp))
            
            Button(
                onClick = onStop,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                shape = RoundedCornerShape(32.dp),
                modifier = Modifier.fillMaxWidth(0.7f).height(64.dp)
            ) {
                Text("Stop Workout", color = PrimaryVibrant, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MetricColumn(title: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(title, color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
    }
}

@Composable
fun ExerciseDialog(category: String, onDismiss: () -> Unit) {
    val exercises = when (category) {
        "Chest" -> listOf("Bench Press", "Push-ups", "Dumbbell Flys", "Incline Press")
        "Back" -> listOf("Pull-ups", "Barbell Rows", "Lat Pulldowns", "Deadlifts")
        "Legs" -> listOf("Squats", "Leg Press", "Lunges", "Calf Raises")
        "Core" -> listOf("Plank", "Crunches", "Leg Raises", "Russian Twists")
        "Arms" -> listOf("Bicep Curls", "Tricep Dips", "Hammer Curls", "Skull Crushers")
        "Shoulders" -> listOf("Overhead Press", "Lateral Raises", "Front Raises", "Shrugs")
        else -> listOf("Custom Exercise 1", "Custom Exercise 2")
    }

    val exerciseImages = mapOf(
        "Bench Press" to "https://images.unsplash.com/photo-1571019614242-c5c5dee9f50b?auto=format&fit=crop&q=80&w=400",
        "Push-ups" to "https://images.unsplash.com/photo-1598971639058-fab3c3109a00?auto=format&fit=crop&q=80&w=400",
        "Squats" to "https://images.unsplash.com/photo-1534438327276-14e5300c3a48?auto=format&fit=crop&q=80&w=400",
        "Plank" to "https://images.unsplash.com/photo-1566241440091-ec10de8db2e1?auto=format&fit=crop&q=80&w=400",
        "Pull-ups" to "https://images.unsplash.com/photo-1598971639058-fab3c3109a00?auto=format&fit=crop&q=80&w=400"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "$category Exercises", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                exercises.forEach { exercise ->
                    Card(
                        modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(8.dp)),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                    ) {
                        Column {
                            val imgUrl = exerciseImages[exercise] ?: "https://images.unsplash.com/photo-1517836357463-d25dfeac3438?auto=format&fit=crop&q=80&w=400"
                            AsyncImage(
                                model = imgUrl,
                                contentDescription = exercise,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(120.dp)
                            )
                            Text(exercise, modifier = Modifier.padding(16.dp), color = TextPrimary)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = PrimaryVibrant, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = BackgroundLight
    )
}

@Composable
fun WorkoutHeader() {
    Text("Workout Hub", style = Typography.displayLarge, color = TextPrimary)
}

@Composable
fun CategoriesSection(onCategorySelect: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Target Muscles", style = Typography.titleLarge, color = TextPrimary)

        val categories = listOf("Chest", "Back", "Legs", "Core", "Arms", "Shoulders")
        
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categories) { category ->
                CategoryCard(category, onCategorySelect)
            }
        }
    }
}

@Composable
fun CategoryCard(title: String, onCategorySelect: (String) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .shadow(4.dp, RoundedCornerShape(16.dp), spotColor = Color.Black.copy(alpha = 0.05f))
            .clickable { onCategorySelect(title) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(PrimaryVibrant.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = null, tint = PrimaryVibrant, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
            }
        }
    }
}
