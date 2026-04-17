package com.example.fitnessfirebase

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.time.LocalDate
import retrofit2.http.GET
import retrofit2.http.Query

// --- Models ---
data class FoodLog(
    val name: String,
    val type: String,
    val calories: Int,
    val prot: Int,
    val carb: Int,
    val fat: Int
)

data class EmailPayload(
    val service_id: String,
    val template_id: String,
    val user_id: String,
    val accessToken: String,
    val template_params: Map<String, String>
)

data class WeatherResponse(val current: Current)
data class Current(val temp_c: Float)

interface EmailApi {
    @POST("email/send")
    suspend fun sendEmail(@Body payload: EmailPayload): retrofit2.Response<Unit>
}
interface WeatherApi {
    @GET("current.json")
    suspend fun getWeather(
        @Query("key") apiKey: String,
        @Query("q") city: String
    ): WeatherResponse
}

// --- Repository ---
class FitnessRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private fun getTodayDate(): String = LocalDate.now().toString()

    private var generatedOtp: String? = null
    private val SERVICE_ID = "service_zsbslfo"
    private val TEMPLATE_ID = "template_wy6cdeu"
    private val PUBLIC_KEY = "KWYLmPPhvvIlcwyiW"
    private val PRIVATE_KEY = "AkseEvsXSq1nbpIaPLPQI"

    // 1. Email OTP Logic
    suspend fun sendEmailOtp(email: String, onResult: (Boolean) -> Unit) {
        withContext(Dispatchers.IO) {
            val otp = (100000..999999).random().toString()
            generatedOtp = otp
            val retrofit = Retrofit.Builder()
                .baseUrl("https://api.emailjs.com/api/v1.0/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            val api = retrofit.create(EmailApi::class.java)
            val payload = EmailPayload(
                SERVICE_ID, TEMPLATE_ID, PUBLIC_KEY, PRIVATE_KEY,
                mapOf("to_email" to email, "otp_code" to otp)
            )
            try {
                val response = api.sendEmail(payload)
                withContext(Dispatchers.Main) { onResult(response.isSuccessful) }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { onResult(false) }
            }
        }
    }

    fun verifyOtp(userEnteredOtp: String): Boolean = userEnteredOtp == generatedOtp

    // 2. Profile Logic
    fun saveUserProfile(email: String, username: String, weight: String, height: String, age: String,
                        gender: String, bmi: String, onComplete: (Boolean) -> Unit = {}) {
        if (email.isEmpty()) return
        val data = hashMapOf(
            "username" to username,
            "weight" to weight,
            "height" to height,
            "bmi" to bmi,
            "age" to age,
            "gender" to gender,
            "email" to email
        )
        db.collection("users").document(email).set(data, SetOptions.merge())
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun fetchUserProfile(email: String, onResult: (String, String, String, String, String) -> Unit) {
        if (email.isEmpty()) return

        db.collection("users").document(email).get().addOnSuccessListener { doc ->
            if (doc.exists()) {
                val name = doc.getString("username") ?: "User"
                val w = doc.getString("weight") ?: "70"
                val h = doc.getString("height") ?: "175"
                val b = doc.getString("bmi") ?: "22.9"

                // FIX 1: Firestore se data nikalne ka sahi tarika (snapshot.child nahi chalega)
                val age = doc.getString("age") ?: ""

                onResult(name, w, h, b, age)
            } else {
                // FIX 2: Yahan bhi 5 parameters dene honge varna error aayegi
                onResult("User", "70", "175", "22.9", "")
            }
        }
    }

    // 3. Daily Stats (Steps & Water)
    fun syncSteps(email: String, sensorValue: Int, onResult: (Int) -> Unit) {
        if (email.isEmpty()) return
        val docRef = db.collection("users").document(email).collection("dailyStats").document(getTodayDate())
        docRef.get().addOnSuccessListener { doc ->
            if (!doc.exists()) {
                val data = hashMapOf("baseSteps" to sensorValue, "todaySteps" to 0)
                docRef.set(data)
                onResult(0)
            } else {
                val base = doc.getLong("baseSteps")?.toInt() ?: sensorValue
                val actualSteps = sensorValue - base
                docRef.update("todaySteps", actualSteps)
                onResult(actualSteps)
            }
        }
    }

    fun updateWater(email: String, currentGlasses: Int) {
        if (email.isEmpty()) return
        val data = hashMapOf("waterIntake" to currentGlasses)
        db.collection("users").document(email).collection("dailyStats").document(getTodayDate())
            .set(data, SetOptions.merge())
    }

    fun fetchWater(email: String, onResult: (Int) -> Unit) {
        if (email.isEmpty()) return
        db.collection("users").document(email).collection("dailyStats").document(getTodayDate())
            .get().addOnSuccessListener { doc ->
                onResult(doc.getLong("waterIntake")?.toInt() ?: 0)
            }
    }

    // 4. Tasks
    fun addTask(email: String, taskName: String, onComplete: (Boolean) -> Unit) {
        val taskData = hashMapOf("name" to taskName, "isCompleted" to false)
        db.collection("users").document(email).collection("tasks").document(taskName)
            .set(taskData).addOnCompleteListener { onComplete(it.isSuccessful) }
    }

    fun updateTaskStatus(email: String, taskName: String, isDone: Boolean) {
        db.collection("users").document(email).collection("tasks").document(taskName)
            .update("isCompleted", isDone)
    }

    fun fetchTasks(email: String, onResult: (List<Pair<String, Boolean>>) -> Unit) {
        db.collection("users").document(email).collection("tasks").get().addOnSuccessListener { res ->
            val list = res.map { (it.getString("name") ?: "") to (it.getBoolean("isCompleted") ?: false) }
            onResult(list)
        }
    }

    // 5. Nutrition
    fun addFoodLog(email: String, food: FoodLog) {
        db.collection("users").document(email).collection("dailyStats").document(getTodayDate())
            .collection("foodLogs").add(food)
    }

    fun fetchFoodLogs(email: String, onResult: (List<FoodLog>) -> Unit) {
        db.collection("users").document(email).collection("dailyStats").document(getTodayDate())
            .collection("foodLogs").get().addOnSuccessListener { res ->
                val logs = res.map { doc ->
                    FoodLog(
                        doc.getString("name") ?: "", doc.getString("type") ?: "Snack",
                        doc.getLong("calories")?.toInt() ?: 0, doc.getLong("prot")?.toInt() ?: 0,
                        doc.getLong("carb")?.toInt() ?: 0, doc.getLong("fat")?.toInt() ?: 0
                    )
                }
                onResult(logs)
            }
    }

    fun deleteFoodLog(email: String, log: FoodLog) {
        if (email.isEmpty()) return
        // Path fix: foodLogs dailyStats ke andar hai
        db.collection("users").document(email)
            .collection("dailyStats").document(getTodayDate())
            .collection("foodLogs")
            .whereEqualTo("name", log.name)
            .get()
            .addOnSuccessListener { snapshot ->
                for (document in snapshot.documents) {
                    document.reference.delete()
                }
            }
    }

    fun deleteTask(email: String, taskName: String) {
        if (email.isEmpty()) return
        db.collection("users").document(email).collection("tasks").document(taskName).delete()
    }

    fun saveWorkoutSession(email: String, type: String, durationInSeconds: Int, distance: String) {
        if (email.isEmpty()) return
        val workoutData = hashMapOf(
            "type" to type,
            "duration" to durationInSeconds,
            "distance" to distance,
            "timestamp" to com.google.firebase.Timestamp.now()
        )
        db.collection("users").document(email).collection("workoutHistory").add(workoutData)
    }

    fun updateWaterTarget(email: String, target: Int) {
        if (email.isEmpty()) return
        val data = hashMapOf("waterTarget" to target)
        db.collection("users").document(email).set(data, SetOptions.merge())
    }

    fun fetchWaterTarget(email: String, onResult: (Int) -> Unit) {
        if (email.isEmpty()) return
        db.collection("users").document(email).get().addOnSuccessListener { doc ->
            val target = doc.getLong("waterTarget")?.toInt() ?: 8
            onResult(target)
        }
    }

    fun fetchNutritionGoals(email: String, onResult: (Int, Int, Int, Int) -> Unit) {
        db.collection("users").document(email).get().addOnSuccessListener { doc ->
            val cal = doc.getLong("dailyCalorieGoal")?.toInt() ?: 2000
            val pro = doc.getLong("proteinGoal")?.toInt() ?: 150
            val carb = doc.getLong("carbGoal")?.toInt() ?: 200
            val fat = doc.getLong("fatGoal")?.toInt() ?: 60
            onResult(cal, pro, carb, fat)
        }
    }
    suspend fun getSmartWaterGoal(city: String, baseGoal: Int): Int {
        return withContext(Dispatchers.IO) {
            try {
                val API_KEY = "e5cc84700b42441ab43153053261704" // WeatherAPI.com se lo
                val retrofit = Retrofit.Builder()
                    .baseUrl("https://api.weatherapi.org/v1/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()

                val api = retrofit.create(WeatherApi::class.java)
                val response = api.getWeather(API_KEY, city)
                val temp = response.current.temp_c

                // Yahan smartGoal ko define karein
                val calculatedGoal = if (temp > 35f) {
                    baseGoal + 3
                } else if (temp > 30f) {
                    baseGoal + 1
                } else {
                    baseGoal
                }

                // Logcat ke liye (Optional)
                android.util.Log.d("WATER_BUDDY", "Temp: $temp, Goal: $calculatedGoal")

                // Return statement
                calculatedGoal

            } catch (e: Exception) {
                android.util.Log.e("WATER_BUDDY", "Error: ${e.message}")
                baseGoal + 2 // Forced Update for testing
            }

        }
    }
}