package com.example.fitnessfirebase.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitnessfirebase.FitnessRepository
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import com.example.fitnessfirebase.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BMIScreen(email: String, repository: FitnessRepository, onComplete: () -> Unit) {
    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }

    // Yahan Male/Female logic stringResource se match karne ke liye change kiya hai
    val maleLabel = stringResource(R.string.male)
    val femaleLabel = stringResource(R.string.female)
    var selectedGender by remember { mutableStateOf("Male") }

    val orangeColor = Color(0xFFFF5722)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(stringResource(R.string.personal_details), fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.tell_us_more), color = Color.Gray)

        Spacer(modifier = Modifier.height(32.dp))

        // --- GENDER SELECTION ---
        Text(stringResource(R.string.gender), fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GenderButton(maleLabel, selectedGender == "Male", modifier = Modifier.weight(1f)) { selectedGender = "Male" }
            GenderButton(femaleLabel, selectedGender == "Female", modifier = Modifier.weight(1f)) { selectedGender = "Female" }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- AGE FIELD ---
        OutlinedTextField(
            value = age,
            onValueChange = { age = it },
            label = { Text(stringResource(R.string.age)) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- WEIGHT & HEIGHT ---
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it },
                label = { Text(stringResource(R.string.weight_kg)) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
            )
            OutlinedTextField(
                value = height,
                onValueChange = { height = it },
                label = { Text(stringResource(R.string.height_cm)) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        // --- CALCULATE & SAVE BUTTON ---
        Button(
            onClick = {
                val w = weight.toFloatOrNull() ?: 0f
                val h = height.toFloatOrNull() ?: 1f
                val bmiValue = if (h > 0) w / ((h / 100) * (h / 100)) else 0f

                repository.saveUserProfile(
                    email = email,
                    username = email.substringBefore("@"),
                    weight = weight,
                    height = height,
                    age = age,
                    gender = selectedGender,
                    bmi = String.format("%.2f", bmiValue)
                ) { success ->
                    if (success) onComplete()
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(stringResource(R.string.calculate_start), fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun GenderButton(text: String, isSelected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val backgroundColor = if (isSelected) Color(0xFFFF5722) else Color(0xFFF5F5F5)
    val contentColor = if (isSelected) Color.White else Color.Black

    Box(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = contentColor, fontWeight = FontWeight.Bold)
    }
}