package com.example.fitnessfirebase

import com.google.firebase.firestore.FirebaseFirestore
import java.time.LocalDate

class FitnessRepository {
    private val db = FirebaseFirestore.getInstance()
    private val today = LocalDate.now().toString()

    // Aaj ke actual steps calculate karne ke liye
    fun syncSteps(email: String, sensorValue: Int, onResult: (Int) -> Unit) {
        if (email.isEmpty()) return
        val docRef = db.collection("users").document(email).collection("dailyStats").document(today)

        docRef.get().addOnSuccessListener { doc ->
            if (!doc.exists()) {
                // Pehli baar: Sensor value ko 'Base' maan kar 0 dikhao
                val data = hashMapOf("baseSteps" to sensorValue, "todaySteps" to 0)
                docRef.set(data)
                onResult(0)
            } else {
                // Difference nikalo: Current Sensor - Subah wali Value
                val base = doc.getLong("baseSteps")?.toInt() ?: sensorValue
                val actualTodaySteps = sensorValue - base
                docRef.update("todaySteps", actualTodaySteps)
                onResult(actualTodaySteps)
            }
        }
    }

    // Water update karne ke liye
    // Water update karne ke liye (Sahi Tarika)
    fun updateWater(email: String, currentGlasses: Int) {
        if (email.isEmpty()) {
            println("DEBUG: Email is empty!")
            return
        }

        val docRef = db.collection("users").document(email)
            .collection("dailyStats").document(today)

        // update() ki jagah set() with Merge use karein
        val data = hashMapOf("waterIntake" to currentGlasses)

        docRef.set(data, com.google.firebase.firestore.SetOptions.merge())
            .addOnSuccessListener { println("DEBUG: Firebase Success!") }
            .addOnFailureListener { e -> println("DEBUG: Firebase Error: ${e.message}") }
    }
}