package com.example.fitnessfirebase.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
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
import com.example.fitnessfirebase.ui.theme.*

data class FoodLog(val name: String, val type: String, val calories: Int, val prot: Int, val carb: Int, val fat: Int)

@Composable
fun NutritionScreen(modifier: Modifier = Modifier) {
    var dailyGoal by remember { mutableStateOf(2000) }
    var proGoal by remember { mutableStateOf(150) }
    var carbGoal by remember { mutableStateOf(200) }
    var fatGoal by remember { mutableStateOf(60) }
    var isVeg by remember { mutableStateOf(true) }

    var logs by remember { mutableStateOf(emptyList<FoodLog>()) }

    var showDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }

    val consumedCals = logs.sumOf { it.calories }
    val remCals = (dailyGoal - consumedCals).coerceAtLeast(0)
    val curPro = logs.sumOf { it.prot }
    val curCarb = logs.sumOf { it.carb }
    val curFat = logs.sumOf { it.fat }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        MacroBreakdownSection(remCals, curPro, proGoal, curCarb, carbGoal, curFat, fatGoal, onEditGoal = { showGoalDialog = true })
        DietPreferenceToggle(isVeg = isVeg, onToggle = { isVeg = it })
        AiSuggestionCard(isVeg)
        FoodLogSection(logs = logs, onAddLog = { showDialog = true }, onRemoveLog = { logs = logs - it })
    }

    if (showDialog) {
        AddFoodDialog(
            onDismiss = { showDialog = false },
            onSave = { dish ->
                logs = logs + dish
                showDialog = false
            }
        )
    }

    if (showGoalDialog) {
        EditGoalDialog(
            currentGoal = dailyGoal,
            currentPro = proGoal,
            currentCarb = carbGoal,
            currentFat = fatGoal,
            onDismiss = { showGoalDialog = false },
            onSave = { newGoal, newPro, newCarb, newFat ->
                dailyGoal = newGoal
                proGoal = newPro
                carbGoal = newCarb
                fatGoal = newFat
                showGoalDialog = false
            }
        )
    }
}

@Composable
fun DietPreferenceToggle(isVeg: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().background(SurfaceWhite, RoundedCornerShape(12.dp)).padding(4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Button(
            onClick = { onToggle(true) },
            colors = ButtonDefaults.buttonColors(containerColor = if (isVeg) PrimaryVibrant else Color.Transparent),
            modifier = Modifier.weight(1f),
            elevation = if (isVeg) ButtonDefaults.buttonElevation(4.dp) else null
        ) {
            Text("Veg", color = if (isVeg) Color.White else TextSecondary)
        }
        Button(
            onClick = { onToggle(false) },
            colors = ButtonDefaults.buttonColors(containerColor = if (!isVeg) PrimaryVibrant else Color.Transparent),
            modifier = Modifier.weight(1f),
            elevation = if (!isVeg) ButtonDefaults.buttonElevation(4.dp) else null
        ) {
            Text("Non-Veg", color = if (!isVeg) Color.White else TextSecondary)
        }
    }
}

@Composable
fun EditGoalDialog(
    currentGoal: Int,
    currentPro: Int,
    currentCarb: Int,
    currentFat: Int,
    onDismiss: () -> Unit,
    onSave: (Int, Int, Int, Int) -> Unit
) {
    var goalInput by remember { mutableStateOf(currentGoal.toString()) }
    var proInput by remember { mutableStateOf(currentPro.toString()) }
    var carbInput by remember { mutableStateOf(currentCarb.toString()) }
    var fatInput by remember { mutableStateOf(currentFat.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Daily Goals", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = goalInput,
                    onValueChange = { goalInput = it },
                    label = { Text("Daily Calories Goal") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = proInput,
                    onValueChange = { proInput = it },
                    label = { Text("Protein Goal (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = carbInput,
                    onValueChange = { carbInput = it },
                    label = { Text("Carbs Goal (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fatInput,
                    onValueChange = { fatInput = it },
                    label = { Text("Fats Goal (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { 
                    onSave(
                        goalInput.toIntOrNull() ?: currentGoal,
                        proInput.toIntOrNull() ?: currentPro,
                        carbInput.toIntOrNull() ?: currentCarb,
                        fatInput.toIntOrNull() ?: currentFat
                    ) 
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryVibrant)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        },
        containerColor = SurfaceWhite
    )
}

@Composable
fun AddFoodDialog(onDismiss: () -> Unit, onSave: (FoodLog) -> Unit) {
    var name by remember { mutableStateOf("") }
    var cals by remember { mutableStateOf("") }
    var proc by remember { mutableStateOf("") }
    var carbc by remember { mutableStateOf("") }
    var fatc by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Custom Food", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Dish Name") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cals, onValueChange = { cals = it }, label = { Text("Calories") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = proc, onValueChange = { proc = it }, label = { Text("Protein (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = carbc, onValueChange = { carbc = it }, label = { Text("Carbs (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = fatc, onValueChange = { fatc = it }, label = { Text("Fats (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val dish = FoodLog(
                        name = name.ifEmpty { "Custom Entry" },
                        type = "Snack",
                        calories = cals.toIntOrNull() ?: 0,
                        prot = proc.toIntOrNull() ?: 0,
                        carb = carbc.toIntOrNull() ?: 0,
                        fat = fatc.toIntOrNull() ?: 0
                    )
                    onSave(dish)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryVibrant)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        },
        containerColor = SurfaceWhite
    )
}

@Composable
fun MacroBreakdownSection(remCals: Int, cPro: Int, mPro: Int, cCarb: Int, mCarb: Int, cFat: Int, mFat: Int, onEditGoal: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(24.dp), spotColor = Color.Black.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Calories Remaining", style = Typography.titleMedium, color = TextPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onEditGoal, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit Goal", tint = PrimaryVibrant, modifier = Modifier.size(16.dp))
                    }
                }
                Text("$remCals kcal", style = Typography.titleLarge, fontWeight = FontWeight.Bold, color = PrimaryVibrant)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MacroBar(modifier = Modifier.weight(1f), title = "Protein", value = "$cPro/${mPro}g", progress = if (mPro > 0) cPro.toFloat() / mPro else 0f, color = StandingPurple)
                MacroBar(modifier = Modifier.weight(1f), title = "Carbs", value = "$cCarb/${mCarb}g", progress = if (mCarb > 0) cCarb.toFloat() / mCarb else 0f, color = WaterBlue)
                MacroBar(modifier = Modifier.weight(1f), title = "Fats", value = "$cFat/${mFat}g", progress = if (mFat > 0) cFat.toFloat() / mFat else 0f, color = PrimaryVariant)
            }
        }
    }
}

@Composable
fun MacroBar(modifier: Modifier = Modifier, title: String, value: String, progress: Float, color: Color) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, fontSize = 12.sp, color = TextSecondary)
            Text(value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.2f)
        )
    }
}

@Composable
fun AiSuggestionCard(isVeg: Boolean) {
    val suggestion = if (isVeg) {
        "Try a Mixed Bean Salad with Tofu for lunch to hit your protein goal."
    } else {
        "Try a Grilled Chicken Salad for lunch to hit your protein goal."
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(16.dp), spotColor = PrimaryVibrant.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PrimaryVibrant.copy(alpha = 0.05f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Star, contentDescription = "AI", tint = PrimaryVibrant)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Smart Suggestion", fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(suggestion, fontSize = 13.sp, color = TextSecondary)
            }
        }
    }
}

@Composable
fun FoodLogSection(logs: List<FoodLog>, onAddLog: () -> Unit, onRemoveLog: (FoodLog) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Today's Log", style = Typography.titleLarge, color = TextPrimary)
            IconButton(onClick = onAddLog, modifier = Modifier.background(SurfaceWhite, RoundedCornerShape(8.dp)).shadow(2.dp, RoundedCornerShape(8.dp))) {
                Icon(Icons.Filled.Add, contentDescription = "Add Food", tint = PrimaryVibrant)
            }
        }

        logs.forEach { log ->
            FoodItem(log.name, log.type, "${log.calories} kcal", onRemove = { onRemoveLog(log) })
        }
    }
}

@Composable
fun FoodItem(name: String, mealType: String, calories: String, onRemove: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
            .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Text(mealType, fontSize = 13.sp, color = TextSecondary)
            }
            Text(calories, fontWeight = FontWeight.Bold, color = PrimaryVibrant)
            Spacer(modifier = Modifier.width(16.dp))
            IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Filled.Delete, contentDescription = "Remove", tint = TextSecondary, modifier = Modifier.size(20.dp))
            }
        }
    }
}
