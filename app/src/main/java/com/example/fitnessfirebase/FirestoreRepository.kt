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

    // Water data fetch karne ke liye
    fun fetchWater(email: String, onResult: (Int) -> Unit) {
        if (email.isEmpty()) return
        val docRef = db.collection("users").document(email).collection("dailyStats").document(today)
        docRef.get().addOnSuccessListener { doc ->
            if (doc.exists()) {
                val glasses = doc.getLong("waterIntake")?.toInt() ?: 0
                onResult(glasses)
            } else {
                onResult(0)
            }
        }.addOnFailureListener {
            onResult(0)
        }
    }

    fun saveUserProfile(email: String, weight: String, height: String, bmi: String, onComplete: (Boolean) -> Unit = {}) {
        if (email.isEmpty()) {
            onComplete(false)
            return
        }
        val data = hashMapOf("weight" to weight, "height" to height, "bmi" to bmi)
        db.collection("users").document(email).set(data, com.google.firebase.firestore.SetOptions.merge())
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun fetchUserProfile(email: String, onResult: (String, String, String) -> Unit) {
        if (email.isEmpty()) return
        db.collection("users").document(email).get().addOnSuccessListener { doc ->
            if (doc.exists()) {
                val weight = doc.get("weight")?.toString() ?: "70"
                val height = doc.get("height")?.toString() ?: "175"
                val bmi = doc.get("bmi")?.toString() ?: "22.9"
                onResult(weight, height, bmi)
            } else {
                onResult("70", "175", "22.9")
            }
        }.addOnFailureListener {
            onResult("70", "175", "22.9")
        }
    }
}