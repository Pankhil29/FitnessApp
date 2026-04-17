package com.example.fitnessfirebase.ui.screens

import android.app.Activity
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitnessfirebase.FitnessRepository
import com.example.fitnessfirebase.ui.theme.*
import java.util.Locale
import androidx.compose.foundation.border
import androidx.compose.ui.res.stringResource
import com.example.fitnessfirebase.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    email: String,
    repository: FitnessRepository,
    onLogout: () -> Unit,
    onBack: () -> Unit,
    onComplete: () -> Unit
) {
    val context = LocalContext.current
    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var selectedGender by remember { mutableStateOf("Male") }
    var bmi by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("User") }

    LaunchedEffect(email) {
        if (email.isNotEmpty()) {
            repository.fetchUserProfile(email) { name, w, h, b ,a->
                if (name.isNotEmpty()) displayName = name
                weight = w
                height = h
                bmi = b
                age = a ?: ""
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.personal_info), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundLight)
            )
        },
        containerColor = BackgroundLight
    ) { paddingValues ->
        Column(
            modifier = modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(PrimaryVibrant.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Person, contentDescription = null, tint = PrimaryVibrant, modifier = Modifier.size(50.dp))
            }

            Text(email, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = TextSecondary)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GenderOption("Male", selectedGender == "Male", Modifier.weight(1f)) { selectedGender = "Male" }
                GenderOption("Female", selectedGender == "Female", Modifier.weight(1f)) { selectedGender = "Female" }
            }
            // Age TextField ke upar ya niche ye username ke liye dalo
            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it }, // User jo type karega wo yahan save hoga
                label = { Text("Username") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
            OutlinedTextField(
                value = age,
                onValueChange = { age = it.filter { it.isDigit() } },
                label = { Text("Age") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = weight,
                onValueChange = { newValue ->
                    weight = newValue.filter { it.isDigit() }
                    calculateBMI(weight, height) { bmi = it }
                },
                label = { Text("Weight (kg)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = height,
                onValueChange = { newValue ->
                    height = newValue.filter { it.isDigit() }
                    calculateBMI(weight, height) { bmi = it }
                },
                label = { Text("Height (cm)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = bmi,
                onValueChange = {},
                label = { Text("BMI Index") },
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.LightGray.copy(0.1f))
            )

            // --- NAYA LANGUAGE SELECTOR CARD (Logic Chheda Nahi Hai) ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.select_language), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LanguageButton("EN", Modifier.weight(1f)) { changeLanguage(context, "en") }
                        LanguageButton("HI", Modifier.weight(1f)) { changeLanguage(context, "hi") }
                        LanguageButton("GU", Modifier.weight(1f)) { changeLanguage(context, "gu") }
                    }
                }
            }

            // Save Button
            Button(
                onClick = {
                    if (weight.isNotEmpty() && height.isNotEmpty() && age.isNotEmpty()) {
                        repository.saveUserProfile(
                            email = email,
                            username = displayName,
                            weight = weight,
                            height = height,
                            age = age,
                            gender = selectedGender,
                            bmi = bmi
                        ) { success ->
                            if (success) {
                                Toast.makeText(context, "Profile Updated!", Toast.LENGTH_SHORT).show()
                                onComplete()
                            } else {
                                Toast.makeText(context, "Update Failed", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        Toast.makeText(context, "Please fill all details", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryVibrant)
            ) {
                Icon(Icons.Filled.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.save_profile), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            // Logout Button
            TextButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
            ) {
                Icon(Icons.Filled.ExitToApp, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.logout), fontWeight = FontWeight.Bold)
            }
        }
    }
}

// Language Change Logic (Activity Restart Zaroori Hai)
fun changeLanguage(context: Context, langCode: String) {
    val sharedPref = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    sharedPref.edit().putString("selected_lang", langCode)
        .putBoolean("lang_selected", true).apply()

    // Activity restart taaki naya language apply ho sake
    (context as? Activity)?.recreate()
}

@Composable
fun LanguageButton(label: String, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(label, fontSize = 12.sp)
    }
}

fun calculateBMI(w: String, h: String, onResult: (String) -> Unit) {
    val weightVal = w.toFloatOrNull()
    val heightVal = h.toFloatOrNull()
    if (weightVal != null && heightVal != null && heightVal > 0) {
        val bmi = weightVal / ((heightVal / 100) * (heightVal / 100))
        onResult(String.format(Locale.US, "%.1f", bmi))
    }
}

@Composable
fun GenderOption(label: String, isSelected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) PrimaryVibrant else Color.White)
            .border(1.dp, if (isSelected) PrimaryVibrant else Color.LightGray, RoundedCornerShape(12.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (isSelected) Color.White else Color.Black, fontWeight = FontWeight.Bold)
    }
}