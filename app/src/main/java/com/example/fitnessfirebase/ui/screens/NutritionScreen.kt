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
import com.example.fitnessfirebase.FitnessRepository
import com.example.fitnessfirebase.ui.theme.*
import com.example.fitnessfirebase.FoodLog
import androidx.compose.ui.res.stringResource
import com.example.fitnessfirebase.R

@Composable
fun NutritionScreen(
    modifier: Modifier = Modifier,
    email: String,
    repository: FitnessRepository
) {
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

    LaunchedEffect(email) {
        if (email.isNotEmpty()) {
            repository.fetchFoodLogs(email) { fetchedLogs ->
                logs = fetchedLogs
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
        MacroBreakdownSection(
            remCals = remCals,
            cPro = curPro, mPro = proGoal,
            cCarb = curCarb, mCarb = carbGoal,
            cFat = curFat, mFat = fatGoal,
            onEditGoal = { showGoalDialog = true }
        )

        DietPreferenceToggle(isVeg = isVeg, onToggle = { isVeg = it })

        AiSuggestionCard(isVeg)

        FoodLogSection(
            logs = logs,
            onAddLog = { showDialog = true },
            onRemoveLog = { log ->
                logs = logs - log
                repository.deleteFoodLog(email, log)
            }
        )
    }

    if (showDialog) {
        AddFoodDialog(
            onDismiss = { showDialog = false },
            onSave = { dish ->
                logs = logs + dish
                repository.addFoodLog(email, dish)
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
fun MacroBreakdownSection(remCals: Int, cPro: Int, mPro: Int, cCarb: Int, mCarb: Int, cFat: Int, mFat: Int, onEditGoal: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.calories_remaining), style = Typography.titleMedium)
                    IconButton(onClick = onEditGoal) { Icon(Icons.Filled.Edit, null, tint = PrimaryVibrant, modifier = Modifier.size(16.dp)) }
                }
                Text("$remCals kcal", style = Typography.titleLarge, fontWeight = FontWeight.Bold, color = PrimaryVibrant)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MacroBar(Modifier.weight(1f), stringResource(R.string.protein), "$cPro/${mPro}g", if (mPro > 0) cPro.toFloat() / mPro else 0f, StandingPurple)
                MacroBar(Modifier.weight(1f), stringResource(R.string.carbs), "$cCarb/${mCarb}g", if (mCarb > 0) cCarb.toFloat() / mCarb else 0f, WaterBlue)
                MacroBar(Modifier.weight(1f), stringResource(R.string.fats), "$cFat/${mFat}g", if (mFat > 0) cFat.toFloat() / mFat else 0f, PrimaryVariant)
            }
        }
    }
}

@Composable
fun AddFoodDialog(onDismiss: () -> Unit, onSave: (FoodLog) -> Unit) {
    var name by remember { mutableStateOf("") }
    var cals by remember { mutableStateOf("") }
    var pro by remember { mutableStateOf("") }
    var carb by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_food_item), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(stringResource(R.string.item_name)) })
                OutlinedTextField(value = cals, onValueChange = { cals = it }, label = { Text(stringResource(R.string.calories)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = pro, onValueChange = { pro = it }, label = { Text(stringResource(R.string.prot_label)) }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = carb, onValueChange = { carb = it }, label = { Text(stringResource(R.string.carb_label)) }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = fat, onValueChange = { fat = it }, label = { Text(stringResource(R.string.fat_label)) }, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(FoodLog(name, "Meal", cals.toIntOrNull() ?: 0, pro.toIntOrNull() ?: 0, carb.toIntOrNull() ?: 0, fat.toIntOrNull() ?: 0))
            }) { Text(stringResource(R.string.add)) }
        }
    )
}

@Composable
fun DietPreferenceToggle(isVeg: Boolean, onToggle: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().background(SurfaceWhite, RoundedCornerShape(12.dp)).padding(4.dp)) {
        Button(onClick = { onToggle(true) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (isVeg) PrimaryVibrant else Color.Transparent)) {
            Text(stringResource(R.string.veg), color = if (isVeg) Color.White else TextSecondary)
        }
        Button(onClick = { onToggle(false) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (!isVeg) PrimaryVibrant else Color.Transparent)) {
            Text(stringResource(R.string.non_veg), color = if (!isVeg) Color.White else TextSecondary)
        }
    }
}

@Composable
fun AiSuggestionCard(isVeg: Boolean) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = PrimaryVibrant.copy(alpha = 0.05f))) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Star, null, tint = PrimaryVibrant)
            Spacer(Modifier.width(12.dp))
            Text(if (isVeg) stringResource(R.string.suggestion_veg) else stringResource(R.string.suggestion_non_veg), fontSize = 14.sp)
        }
    }
}

@Composable
fun FoodLogSection(logs: List<FoodLog>, onAddLog: () -> Unit, onRemoveLog: (FoodLog) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.todays_log), style = Typography.titleLarge)
            IconButton(onClick = onAddLog, modifier = Modifier.background(SurfaceWhite, RoundedCornerShape(8.dp))) {
                Icon(Icons.Filled.Add, null, tint = PrimaryVibrant)
            }
        }
        logs.forEach { log ->
            FoodItem(log.name, log.type, "${log.calories} kcal", onRemove = { onRemoveLog(log) })
        }
    }
}

@Composable
fun EditGoalDialog(currentGoal: Int, currentPro: Int, currentCarb: Int, currentFat: Int, onDismiss: () -> Unit, onSave: (Int, Int, Int, Int) -> Unit) {
    var g by remember { mutableStateOf(currentGoal.toString()) }
    var p by remember { mutableStateOf(currentPro.toString()) }
    var c by remember { mutableStateOf(currentCarb.toString()) }
    var f by remember { mutableStateOf(currentFat.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.update_macro_goals)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = g, onValueChange = { g = it }, label = { Text(stringResource(R.string.daily_calories)) })
                OutlinedTextField(value = p, onValueChange = { p = it }, label = { Text(stringResource(R.string.protein_g)) })
                OutlinedTextField(value = c, onValueChange = { c = it }, label = { Text(stringResource(R.string.carbs_g)) })
                OutlinedTextField(value = f, onValueChange = { f = it }, label = { Text(stringResource(R.string.fats_g)) })
            }
        },
        confirmButton = { Button(onClick = { onSave(g.toIntOrNull()?:2000, p.toIntOrNull()?:150, c.toIntOrNull()?:200, f.toIntOrNull()?:60) }) { Text(stringResource(R.string.save)) } }
    )
}

// MacroBar aur FoodItem UI code waisa hi rahega
@Composable
fun MacroBar(modifier: Modifier = Modifier, title: String, value: String, progress: Float, color: Color) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, fontSize = 11.sp, color = TextSecondary)
            Text(value, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.2f)
        )
    }
}

@Composable
fun FoodItem(name: String, mealType: String, calories: String, onRemove: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = SurfaceWhite)) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.Bold)
                Text(mealType, fontSize = 12.sp, color = TextSecondary)
            }
            Text(calories, color = PrimaryVibrant, fontWeight = FontWeight.Bold)
            IconButton(onClick = onRemove) { Icon(Icons.Filled.Delete, null, tint = Color.Gray) }
        }
    }
}