package com.example.fitnessfirebase.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
fun LanguageSelectionScreen(onLanguageSelected: () -> Unit) {
    val context = LocalContext.current
    val orangeColor = Color(0xFFFF5722)

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Select Language", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("अपनी भाषा चुनें / તમારી ભાષા પસંદ કરો", color = Color.Gray, fontSize = 14.sp)

        Spacer(modifier = Modifier.height(32.dp))

        val languages = listOf(
            "English" to "en",
            "Hindi (हिन्दी)" to "hi",
            "Gujarati (ગુજરાતી)" to "gu"
        )

        languages.forEach { (name, code) ->
            Button(
                onClick = {
                    setLocale(context, code)
                    // Language save hone ke baad logic batao ki selection ho gaya
                    onLanguageSelected()

                    // Sabse important: Activity ko restart karna taaki language apply ho jaye
                    val activity = context as? Activity
                    activity?.let {
                        val intent = it.intent
                        it.finish()
                        it.startActivity(intent)
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = orangeColor)
            ) {
                Text(name, fontSize = 18.sp, color = Color.White)
            }
        }
    }
}

fun setLocale(context: Context, langCode: String) {
    val locale = Locale(langCode)
    Locale.setDefault(locale)
    val config = context.resources.configuration
    config.setLocale(locale)

    // Update resources
    context.resources.updateConfiguration(config, context.resources.displayMetrics)

    // SharedPreferences mein save karein (Key aur Pref name wahi hai jo MainActivity mein hai)
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    prefs.edit()
        .putString("selected_lang", langCode)
        .putBoolean("lang_selected", true)
        .apply()
}