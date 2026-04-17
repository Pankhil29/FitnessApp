package com.example.fitnessfirebase

import com.example.fitnessfirebase.ui.theme.FitnessFirebaseTheme
import com.example.fitnessfirebase.ui.components.AppNavigation

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import android.Manifest
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip

import androidx.compose.ui.graphics.vector.ImageVector

import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.material.icons.filled.Add

import androidx.compose.ui.draw.shadow
import com.example.fitnessfirebase.ui.screens.AuthScreen

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface

import androidx.core.view.WindowCompat
import com.example.fitnessfirebase.ui.screens.BMIScreen
// --- NEW IMPORTS FOR LOCALIZATION ---
import androidx.compose.ui.res.stringResource
import android.content.res.Configuration
import java.util.Locale
import com.example.fitnessfirebase.ui.screens.LanguageSelectionScreen

// Theme Colors
val PrimaryGreen = Color(0xFF10B981) // Emerald Green
val SoftBackground = Color(0xFFF9FAFB)
object AppSpacing {
    val small = 8.dp
    val medium = 16.dp
    val large = 24.dp
}

object AppShapes {
    val card = RoundedCornerShape(24.dp)
    val button = RoundedCornerShape(12.dp)
}
class MainActivity : ComponentActivity() {
    private val repository = FitnessRepository()
    private var _totalSteps by mutableStateOf(0f)

    override fun attachBaseContext(newBase: Context) {
        // SharedPreferences ka naam aur key LanguageSelectionScreen se match kar raha hai
        val sharedPref = newBase.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val language = sharedPref.getString("selected_lang", "en") ?: "en"

        val locale = Locale(language)
        Locale.setDefault(locale)
        val config = Configuration(newBase.resources.configuration)
        config.setLocale(locale)

        // Naya context return kar rahe hain naye configuration ke saath
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val auth = FirebaseAuth.getInstance()
            val context = LocalContext.current
            val prefs = remember { context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE) }

            // State management
            var currentScreen by remember { mutableStateOf("splash") }
            var userEmail by remember { mutableStateOf(auth.currentUser?.email ?: "") }
            var isLanguageSelected by remember { mutableStateOf(prefs.getBoolean("lang_selected", false)) }

            // --- APP START LOGIC ---
            LaunchedEffect(Unit) {
                delay(2000) // Splash delay

                if (!isLanguageSelected) {
                    // 1. Agar language select nahi hui toh wahan bhejo
                    currentScreen = "language_selection"
                } else {
                    // 2. Agar language select hai, toh Login check karo
                    val user = auth.currentUser
                    if (user != null && user.email != null) {
                        userEmail = user.email!!
                        currentScreen = "dashboard"
                    } else {
                        currentScreen = "login"
                    }
                }
            }

            Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF7F7F7)) {
                when (currentScreen) {
                    "splash" -> SplashScreen()

                    "language_selection" -> LanguageSelectionScreen(
                        onLanguageSelected = {
                            isLanguageSelected = true
                            // Language select hone ke baad login par bhejo
                            currentScreen = "login"
                        }
                    )

                    "login" -> AuthScreen(
                        repository = repository,
                        onAuthSuccess = { email, isNewUser ->
                            userEmail = email
                            if (isNewUser) {
                                currentScreen = "bmi_setup"
                            } else {
                                currentScreen = "dashboard"
                            }
                        }
                    )

                    "bmi_setup" -> BMIScreen(
                        email = userEmail,
                        repository = repository,
                        onComplete = { currentScreen = "dashboard" }
                    )

                    "dashboard" -> FitnessFirebaseTheme {
                        AppNavigation(
                            email = userEmail,
                            steps = _totalSteps.toInt(),
                            repository = repository,
                            onLogout = {
                                auth.signOut()
                                currentScreen = "login"
                            }
                        )
                    }
                }
            }
        }
    }
}
@Composable
fun SplashScreen() {
    Box(modifier = Modifier.fillMaxSize().background(PrimaryGreen), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(100.dp))
            Text("FITNESS PRO", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

//@Composable
//fun AuthScreen(isLogin: Boolean, onSuccess: (String) -> Unit, onToggle: () -> Unit) {
//    var email by remember { mutableStateOf("") }
//    var password by remember { mutableStateOf("") }
//    var username by remember { mutableStateOf("") }
//    var confirmPass by remember { mutableStateOf("") }
//
//    // OTP Specific State
//    var isOtpPhase by remember { mutableStateOf(false) }
//    var expectedOtp by remember { mutableStateOf("") }
//    var enteredOtp by remember { mutableStateOf(List(6) { "" }) }
//    val focusRequesters = remember { List(6) { FocusRequester() } }
//
//    val auth = FirebaseAuth.getInstance()
//    val context = LocalContext.current
//
//    // Password Checks
//    val hasMinLength = password.length >= 8
//    val hasUpper = password.any { it.isUpperCase() }
//    val hasLower = password.any { it.isLowerCase() }
//    val hasSpecial = password.any { !it.isLetterOrDigit() }
//    val isPasswordValid = hasMinLength && hasUpper && hasLower && hasSpecial
//
//    Column(modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
//        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
//
//        Box(modifier = Modifier.size(80.dp).background(PrimaryGreen.copy(alpha = 0.1f), CircleShape), contentAlignment = Alignment.Center) {
//            Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(40.dp))
//        }
//
//        Text(if(isOtpPhase) "Verify Email" else if(isLogin) "Welcome Back" else "Create Account", fontSize = 26.sp, fontWeight = FontWeight.Bold)
//        Spacer(modifier = Modifier.height(30.dp))
//
//        if (!isOtpPhase) {
//            if(!isLogin) OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
//            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email Address") }, modifier = Modifier.fillMaxWidth())
//            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
//
//            // Live Password Validation
//            if (!isLogin && password.isNotEmpty() && !isPasswordValid) {
//                Column(modifier = Modifier.fillMaxWidth().padding(top = 4.dp, start = 4.dp)) {
//                    if (!hasMinLength) Text("• 8+ characters required", fontSize = 12.sp, color = Color.Red)
//                    if (!hasUpper) Text("• Uppercase letter required", fontSize = 12.sp, color = Color.Red)
//                    if (!hasLower) Text("• Lowercase letter required", fontSize = 12.sp, color = Color.Red)
//                    if (!hasSpecial) Text("• Special character required", fontSize = 12.sp, color = Color.Red)
//                }
//            }
//
//            if(!isLogin) OutlinedTextField(value = confirmPass, onValueChange = { confirmPass = it }, label = { Text("Confirm Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
//
//            Spacer(modifier = Modifier.height(24.dp))
//
//            Button(onClick = {
//                if(isLogin) {
//                    auth.signInWithEmailAndPassword(email, password).addOnCompleteListener {
//                        if(it.isSuccessful) onSuccess(email) else Toast.makeText(context, "Login Failed", Toast.LENGTH_SHORT).show()
//                    }
//                } else {
//                    if (isPasswordValid) {
//                        if(password == confirmPass) {
//                            expectedOtp = (100000..999999).random().toString()
//                            isOtpPhase = true
//                            Toast.makeText(context, "Mock OTP Sent: $expectedOtp", Toast.LENGTH_LONG).show()
//                        } else { Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show() }
//                    } else {
//                        Toast.makeText(context, "Please meet password requirements", Toast.LENGTH_SHORT).show()
//                    }
//                }
//            }, modifier = Modifier.fillMaxWidth().height(55.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)) {
//                Text(if(isLogin) "Login" else "Sign Up", fontSize = 18.sp)
//            }
//
//            Text(if(isLogin) "New user? Sign Up" else "Have an account? Login",
//                modifier = Modifier.padding(top = 16.dp).clickable { onToggle() }, color = PrimaryGreen, fontWeight = FontWeight.Medium)
//        } else {
//            // OTP PHASE UI
//            Text("Enter the 6-digit code sent to your email", fontSize = 14.sp, color = Color.Gray, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
//            Spacer(modifier = Modifier.height(24.dp))
//
//            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
//                for (i in 0 until 6) {
//                    OutlinedTextField(
//                        value = enteredOtp[i],
//                        onValueChange = { newValue ->
//                            if (newValue.length <= 1) {
//                                val list = enteredOtp.toMutableList()
//                                list[i] = newValue
//                                enteredOtp = list
//                                if (newValue.isNotEmpty() && i < 5) {
//                                    focusRequesters[i+1].requestFocus()
//                                } else if (newValue.isEmpty() && i > 0) {
//                                    focusRequesters[i-1].requestFocus()
//                                }
//                            }
//                        },
//                        modifier = Modifier.weight(1f).aspectRatio(0.8f).focusRequester(focusRequesters[i]),
//                        textStyle = TextStyle(textAlign = TextAlign.Center, fontSize = 20.sp, fontWeight = FontWeight.Bold),
//                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
//                        singleLine = true
//                    )
//                }
//            }
//
//            Spacer(modifier = Modifier.height(30.dp))
//
//            Button(onClick = {
//                val inputOtp = enteredOtp.joinToString("")
//                if (inputOtp == expectedOtp) {
//                    auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener {
//                        if(it.isSuccessful) onSuccess(email) else Toast.makeText(context, "Signup Failed", Toast.LENGTH_SHORT).show()
//                    }
//                } else {
//                    Toast.makeText(context, "Incorrect OTP", Toast.LENGTH_SHORT).show()
//                }
//            }, modifier = Modifier.fillMaxWidth().height(55.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)) {
//                Text("Verify & Create Account", fontSize = 18.sp)
//            }
//
//            Text("Cancel", modifier = Modifier.padding(top = 16.dp).clickable { isOtpPhase = false }, color = Color.Gray, fontWeight = FontWeight.Medium)
//        }
//    }
//}

//@Composable
//fun SectionTitle(title: String, modifier: Modifier = Modifier) {
//    Text(
//        text = title,
//        fontSize = 20.sp,
//        fontWeight = FontWeight.Bold,
//        modifier = modifier.padding(vertical = AppSpacing.small)
//    )
//}
//
//// Note: DashboardStructure, HomeScreen, etc. mein hardcoded strings replace ho gaye hain
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun DashboardStructure(email: String, steps: Int, repository: FitnessRepository, onLogout: () -> Unit) {
//    var selectedTab by remember { mutableStateOf("Home") }
//
//    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = {
//                    Row(
//                        verticalAlignment = Alignment.CenterVertically,
//                        modifier = Modifier.padding(vertical = 8.dp)
//                    ) {
//                        Box(
//                            modifier = Modifier
//                                .size(42.dp)
//                                .background(PrimaryGreen.copy(alpha = 0.1f), CircleShape)
//                                .padding(2.dp),
//                            contentAlignment = Alignment.Center
//                        ) {
//                            Icon(Icons.Default.Person, null, tint = PrimaryGreen, modifier = Modifier.size(24.dp))
//                        }
//
//                        Spacer(Modifier.width(12.dp))
//
//                        Column {
//                            // Using stringResource with argument for name
//                            Text(
//                                text = stringResource(R.string.hello_user, email.split("@")[0].uppercase()),
//                                fontSize = 18.sp,
//                                fontWeight = FontWeight.Bold,
//                                color = Color.Black
//                            )
//                            Text(
//                                text = "65% of daily goal reached", // Isko baad mein string file se link karenge
//                                fontSize = 11.sp,
//                                color = Color.Gray,
//                                fontWeight = FontWeight.Medium
//                            )
//                        }
//                    }
//                },
//                actions = {
//                    IconButton(onClick = { onLogout() }) {
//                        Icon(Icons.Default.ExitToApp, null, tint = Color.Red.copy(alpha = 0.7f))
//                    }
//                },
//                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
//            )
//        },
//        bottomBar = {
//            NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
//                // Labels localized using strings
//                val items = listOf(
//                    "Home" to Icons.Default.Home,
//                    "Workouts" to Icons.Default.PlayArrow,
//                    "Nutrition" to Icons.Default.List,
//                    "Goals" to Icons.Default.Star,
//                    "Profile" to Icons.Default.Person
//                )
//                items.forEach { (label, icon) ->
//                    NavigationBarItem(
//                        selected = selectedTab == label,
//                        onClick = { selectedTab = label },
//                        icon = { Icon(icon, label) },
//                        label = { Text(label, fontSize = 10.sp) }
//                    )
//                }
//            }
//        }
//    ) { paddingValues ->
//        when (selectedTab) {
//            "Home" -> HomeScreen(paddingValues, steps, email, repository)
//            "Workouts" -> WorkoutScreen(paddingValues)
//            "Nutrition" -> NutritionScreen(paddingValues)
//            "Goals" -> GoalsScreen(paddingValues)
//            "Profile" -> ProfileScreen(paddingValues, onLogout)
//            else -> Box(modifier = Modifier.padding(paddingValues).fillMaxSize(), contentAlignment = Alignment.Center) {
//                Text("$selectedTab Screen Coming Soon", color = Color.Gray)
//            }
//        }
//    }
//}
//
//@Composable
//fun HomeScreen(
//    paddingValues: PaddingValues,
//    steps: Int,
//    email: String,
//    repository: FitnessRepository
//) {
//    var userWeight by remember { mutableStateOf("70") }
//    var waterCount by remember { mutableStateOf(0) }
//    var displaySteps by remember { mutableStateOf(0) }
//    val stepGoal = 10000f
//    val waterGoal = 8f
//    val userName = email.split("@")[0].uppercase()
//
//    // 1. Fetch Data on Start
//    LaunchedEffect(email) {
//        repository.fetchWater(email) { glasses -> waterCount = glasses }
//        repository.fetchUserProfile(email) { name, weight, height, bmi ->
//            userWeight = weight
//        }
//    }
//
//    // 2. Sync Steps Logic
//    LaunchedEffect(steps) {
//        repository.syncSteps(email, steps) { actualSteps ->
//            displaySteps = actualSteps
//        }
//    }
//
//    val stepProgress by animateFloatAsState(targetValue = (displaySteps / stepGoal).coerceIn(0f, 1f))
//    val waterProgress by animateFloatAsState(targetValue = (waterCount / waterGoal).coerceIn(0f, 1f))
//
//    Column(
//        modifier = Modifier
//            .padding(paddingValues)
//            .fillMaxSize()
//            .verticalScroll(rememberScrollState())
//            .background(Color(0xFFF8F9FA))
//    ) {
//        // --- HEADER SECTION ---
//        Box(
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(180.dp)
//                .background(
//                    brush = Brush.verticalGradient(
//                        colors = listOf(Color(0xFF10B981), Color(0xFF059669))
//                    ),
//                    shape = RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp)
//                )
//                .padding(horizontal = 24.dp, vertical = 20.dp)
//        ) {
//            Text(
//                // Localization: Yahan hum Quote ko bhi string resource bana sakte hain
//                text = stringResource(R.string.keep_momentum),
//                color = Color.White.copy(alpha = 0.7f),
//                fontSize = 14.sp,
//                fontStyle = FontStyle.Italic,
//                modifier = Modifier.padding(top = 10.dp)
//            )
//        }
//
//        Column(
//            modifier = Modifier
//                .padding(horizontal = 20.dp)
//                .offset(y = (-50).dp)
//        ) {
//            MainProgressCard(stepProgress, waterProgress, displaySteps, waterCount)
//
//            Spacer(Modifier.height(16.dp))
//
//            // Text badal kar stringResource use kiya
//            SectionTitle(stringResource(R.string.todays_plan))
//            PlanCard("Full Body Burn", "45 mins • 350 kcal", Icons.Default.PlayArrow)
//
//            Spacer(Modifier.height(20.dp))
//
//            SectionTitle(stringResource(R.string.quick_actions))
//            Row(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .horizontalScroll(rememberScrollState()),
//                horizontalArrangement = Arrangement.spacedBy(12.dp)
//            ) {
//                ActionChip(stringResource(R.string.log_workout), Icons.Default.Add)
//                ActionChip(stringResource(R.string.add_meal), Icons.Default.ShoppingCart)
//                ActionChip(stringResource(R.string.weight), Icons.Default.Info)
//                ActionChip(stringResource(R.string.set_goal), Icons.Default.Star)
//            }
//
//            Spacer(Modifier.height(24.dp))
//
//            SectionTitle(stringResource(R.string.weekly_activity))
//            WeeklyChartCard()
//
//            Spacer(Modifier.height(24.dp))
//
//            SectionTitle(stringResource(R.string.nutrition))
//            NutritionSnapshotCard()
//
//            Spacer(Modifier.height(20.dp))
//
//            Row(modifier = Modifier.fillMaxWidth()) {
//                StatSmallCard(stringResource(R.string.weight), "$userWeight kg", "-0.4 kg", Modifier.weight(1f))
//                Spacer(Modifier.width(12.dp))
//                StatSmallCard(stringResource(R.string.streak), "12 Days", "Personal Best!", Modifier.weight(1f), isStreak = true)
//            }
//
//            Spacer(Modifier.height(24.dp))
//
//            SectionTitle(stringResource(R.string.water))
//            WaterIntakeCardRefined(waterCount, waterGoal.toInt()) { addedValue ->
//                waterCount += addedValue
//                repository.updateWater(email, waterCount)
//            }
//
//            Spacer(Modifier.height(24.dp))
//
//            DailySummaryCard()
//
//            Spacer(Modifier.height(40.dp))
//        }
//    }
//}
//@Composable
//fun WaterIntakeCardRefined(current: Int, goal: Int, onAdd: (Int) -> Unit) {
//    val progress = (current.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
//    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
//        Column(modifier = Modifier.padding(18.dp)) {
//            Text(stringResource(R.string.water), fontWeight = FontWeight.Bold)
//            Spacer(Modifier.height(14.dp))
//            LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape), color = Color(0xFF3B82F6))
//            Spacer(Modifier.height(16.dp))
//            Button(onClick = { onAdd(1) }, modifier = Modifier.fillMaxWidth()) {
//                Text("+1 Glass")
//            }
//        }
//    }
//}
//@Composable
//fun SmallMetric(value: String, label: String, color: Color) {
//    Column(horizontalAlignment = Alignment.CenterHorizontally) {
//        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold)
//        Text(label, fontSize = 11.sp, color = Color.Gray)
//        Box(modifier = Modifier.padding(top = 4.dp).width(20.dp).height(3.dp).background(color, CircleShape))
//    }


//@Composable
//fun QuickStatItem(value: String, label: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
//    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.width(100.dp)) {
//        Column(modifier = Modifier.padding(AppSpacing.small), horizontalAlignment = Alignment.CenterHorizontally) {
//            Icon(icon, null, tint = PrimaryGreen, modifier = Modifier.size(18.dp))
//            Text(value, fontWeight = FontWeight.Bold)
//            Text(label, fontSize = 10.sp, color = Color.Gray)
//        }
//    }
//}
//
//@Composable
//fun ProfileScreen(paddingValues: PaddingValues, onLogout: () -> Unit) {
//    Column(modifier = Modifier.padding(paddingValues).fillMaxSize().padding(AppSpacing.medium).verticalScroll(rememberScrollState())) {
//        // Header
//        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
//            Box(modifier = Modifier.size(100.dp).background(PrimaryGreen.copy(0.1f), CircleShape), contentAlignment = Alignment.Center) {
//                Icon(Icons.Default.Person, null, modifier = Modifier.size(50.dp), tint = PrimaryGreen)
//            }
//            Spacer(modifier = Modifier.height(AppSpacing.small))
//            Text("User Settings", fontSize = 22.sp, fontWeight = FontWeight.Bold)
//        }
//
//        Spacer(modifier = Modifier.height(AppSpacing.large))
//
//        // BMI Card
//        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = PrimaryGreen)) {
//            Row(modifier = Modifier.padding(AppSpacing.medium), verticalAlignment = Alignment.CenterVertically) {
//                Column(modifier = Modifier.weight(1f)) {
//                    Text("Your BMI is 22.5", color = Color.White, fontWeight = FontWeight.Bold)
//                    Text("Healthy weight", color = Color.White.copy(0.8f), fontSize = 12.sp)
//                }
//                Icon(Icons.Default.Star, null, tint = Color.White)
//            }
//        }
//
//        Spacer(modifier = Modifier.height(AppSpacing.medium))
//        SectionTitle("Personal Details")
//
//        ProfileSettingCard("Gender", "Male", Icons.Default.Face)
//        ProfileSettingCard("Weight", "53.4 kg", Icons.Default.Info)
//        ProfileSettingCard("Height", "5'2\"", Icons.Default.Menu)
//
//        Spacer(modifier = Modifier.height(AppSpacing.large))
//        Button(onClick = onLogout, modifier = Modifier.fillMaxWidth().height(55.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFEBEE), contentColor = Color.Red), shape = AppShapes.button) {
//            Text("Logout Account")
//        }
//    }
//}
//
//@Composable
//fun ProfileSettingCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
//    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
//        Row(modifier = Modifier.padding(AppSpacing.medium), verticalAlignment = Alignment.CenterVertically) {
//            Icon(icon, null, tint = Color.Gray, modifier = Modifier.size(20.dp))
//            Spacer(modifier = Modifier.width(AppSpacing.medium))
//            Text(label, modifier = Modifier.weight(1f))
//            Text(value, fontWeight = FontWeight.Bold, color = PrimaryGreen)
//        }
//    }
//}
//
//@Composable
//fun ActivityGridCard(title: String, value: String, icon: String, color: Color, modifier: Modifier) {
//    Card(modifier = modifier.padding(8.dp).height(120.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
//        Column(modifier = Modifier.padding(12.dp)) {
//            Row {
//                Text(title, fontWeight = FontWeight.Bold)
//                Spacer(modifier = Modifier.weight(1f))
//                Text(icon)
//            }
//            Spacer(modifier = Modifier.height(10.dp))
//            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color)
//        }
//    }
//}
//
//@Composable
//fun StatItem(value: String, label: String) {
//    Column(horizontalAlignment = Alignment.CenterHorizontally) {
//        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1976D2))
//        Text(label, fontSize = 14.sp, color = Color.Gray)
//    }
//}

//@Composable
//fun FitnessDataCard(title: String, value: String, progress: Float, color: Color) {
//    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(4.dp)) {
//        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
//            Box(contentAlignment = Alignment.Center) {
//                CircularProgressIndicator(progress = progress, modifier = Modifier.size(60.dp), color = color, strokeWidth = 6.dp, trackColor = color.copy(alpha = 0.2f))
//                Text("${(progress * 100).toInt()}%", fontWeight = FontWeight.Bold, fontSize = 12.sp)
//            }
//            Spacer(modifier = Modifier.width(20.dp))
//            Column {
//                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
//                Text(value, fontSize = 14.sp, color = Color.Gray)
//            }
//        }
//    }
//}

//
//@Composable
//fun WorkoutSummaryCard() {
//    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
//        Column(modifier = Modifier.padding(16.dp)) {
//            Text("Next Workout", fontWeight = FontWeight.Bold, color = PrimaryGreen)
//            Text("Upper Body - 30 mins", fontSize = 18.sp, fontWeight = FontWeight.Bold)
//            Spacer(modifier = Modifier.height(8.dp))
//            Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)) { Text("Start Now") }
//        }
//    }
//}
//@Composable
//fun SliderCard(title: String, subtitle: String, bgColor: Color) {
//    Card(
//        modifier = Modifier.width(300.dp).fillMaxHeight().padding(end = 16.dp),
//        shape = RoundedCornerShape(24.dp),
//        colors = CardDefaults.cardColors(containerColor = bgColor)
//    ) {
//        Column(modifier = Modifier.padding(20.dp).fillMaxHeight(), verticalArrangement = Arrangement.Center) {
//            Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
//            Text(subtitle, fontSize = 14.sp, color = Color.Gray)
//            Spacer(modifier = Modifier.height(12.dp))
//            Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)) {
//                Text("View More")
//            }
//        }
//    }
//}
//
//@Composable
//fun IndicatorItem(label: String, color: Color) {
//    Row(verticalAlignment = Alignment.CenterVertically) {
//        Box(modifier = Modifier.size(12.dp).background(color, CircleShape))
//        Spacer(modifier = Modifier.width(8.dp))
//        Text(label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
//    }
//}
//
//@Composable
//fun NutritionScreen(paddingValues: PaddingValues) {
//    Column(modifier = Modifier.padding(paddingValues).fillMaxSize().verticalScroll(rememberScrollState())) {
//        // Calorie Summary
//        Card(modifier = Modifier.padding(AppSpacing.medium).fillMaxWidth(), shape = AppShapes.card, colors = CardDefaults.cardColors(containerColor = Color.White)) {
//            Column(modifier = Modifier.padding(AppSpacing.medium)) {
//                Text("Daily Calories", fontWeight = FontWeight.Bold)
//                LinearProgressIndicator(progress = 0.6f, modifier = Modifier.fillMaxWidth().height(12.dp).padding(vertical = 8.dp), color = PrimaryGreen, strokeCap = StrokeCap.Round)
//                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
//                    MacroItem("Protein", "45g", Color.Red)
//                    MacroItem("Carbs", "120g", Color.Yellow)
//                    MacroItem("Fats", "30g", Color.Blue)
//                }
//            }
//        }
//
//        SectionTitle("Meal Plan", modifier = Modifier.padding(horizontal = AppSpacing.medium))
//        // Meal list continues...
//    }
//}
//
//@Composable
//fun MacroItem(label: String, value: String, color: Color) {
//    Column {
//        Text(label, fontSize = 10.sp, color = Color.Gray)
//        Box(modifier = Modifier.width(40.dp).height(4.dp).background(color, CircleShape))
//        Text(value, fontWeight = FontWeight.Bold, fontSize = 12.sp)
//    }
//}
//
//@Composable
//fun GoalsScreen(paddingValues: PaddingValues) {
//    Column(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
//        Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.33f)) {
//            Row(modifier = Modifier.horizontalScroll(rememberScrollState()).padding(16.dp)) {
//                SliderCard("Weight Loss Goal", "Lose 5kg in 1 month", Color(0xFFFCE4EC))
//                SliderCard("Marathon Prep", "Run your first 5k", Color(0xFFEFEBE9))
//            }
//        }
//
//        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
//            Text("Active Goals", fontSize = 20.sp, fontWeight = FontWeight.Bold)
//            // Goal progress cards
//            FitnessDataCard("Step Goal", "75,000 / 100,000 this week", 0.75f, PrimaryGreen)
//            Spacer(modifier = Modifier.height(12.dp))
//            FitnessDataCard("Water Goal", "50 / 60 glasses this week", 0.83f, Color(0xFF2196F3))
//            Spacer(modifier = Modifier.height(12.dp))
//            FitnessDataCard("Workout Goal", "4 / 5 days completed", 0.8f, Color(0xFFFF5722))
//        }
//    }
//}
//
//@Composable
//fun PlanCard(title: String, subtitle: String, icon: ImageVector) {
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(20.dp),
//        colors = CardDefaults.cardColors(containerColor = Color.White),
//        elevation = CardDefaults.cardElevation(4.dp)
//    ) {
//        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
//            Box(modifier = Modifier.size(45.dp).background(Color(0xFF10B981).copy(0.1f), CircleShape), contentAlignment = Alignment.Center) {
//                Icon(icon, null, tint = Color(0xFF10B981))
//            }
//            Spacer(Modifier.width(16.dp))
//            Column(modifier = Modifier.weight(1f)) {
//                Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
//                Text(subtitle, fontSize = 12.sp, color = Color.Gray)
//            }
//            Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)), shape = RoundedCornerShape(10.dp)) {
//                Text("Start")
//            }
//        }
//    }
//}
//
//@Composable
//fun WeeklyChartCard() {
//    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
//        Column(modifier = Modifier.padding(20.dp)) {
//            Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.height(80.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
//                listOf(0.4f, 0.7f, 0.5f, 0.9f, 0.6f, 0.8f, 0.4f).forEach { height ->
//                    Box(modifier = Modifier.width(12.dp).fillMaxHeight(height).background(Color(0xFF10B981), CircleShape))
//                }
//            }
//            Spacer(Modifier.height(8.dp))
//            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
//                listOf("M", "T", "W", "T", "F", "S", "S").forEach { day ->
//                    Text(day, fontSize = 10.sp, color = Color.Gray)
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun NutritionSnapshotCard() {
//    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
//        Column(modifier = Modifier.padding(20.dp)) {
//            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
//                Text("Calories consumed", fontSize = 14.sp, color = Color.Gray)
//                Text("1,240 / 2,000 kcal", fontWeight = FontWeight.Bold)
//            }
//            Spacer(Modifier.height(12.dp))
//            LinearProgressIndicator(progress = 0.6f, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape), color = Color(0xFFF59E0B), trackColor = Color(0xFFFEF3C7))
//            Spacer(Modifier.height(8.dp))
//            Text("Protein: 45g / 80g", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color(0xFF10B981))
//        }
//    }
//}
//
//@Composable
//fun ActionChip(label: String, icon: ImageVector) {
//    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Color(0xFFEDF2F7))) {
//        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
//            Icon(icon, null, modifier = Modifier.size(16.dp), tint = Color(0xFF10B981))
//            Spacer(Modifier.width(8.dp))
//            Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium)
//        }
//    }
//}
//
//    @Composable
//    fun StatSmallCard(title: String, value: String, change: String, modifier: Modifier, isStreak: Boolean = false) {
//        Card(modifier = modifier, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
//            Column(modifier = Modifier.padding(16.dp)) {
//                Text(title, fontSize = 12.sp, color = Color.Gray)
//                Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if(isStreak) Color(0xFFF59E0B) else Color.Black)
//                Text(change, fontSize = 10.sp, color = Color(0xFF10B981))
//            }
//        }
//    }
//
//@Composable
//fun DailySummaryCard() {
//    Box(modifier = Modifier.fillMaxWidth().background(Color(0xFF10B981).copy(0.05f), RoundedCornerShape(20.dp)).padding(20.dp), contentAlignment = Alignment.Center) {
//        Column(horizontalAlignment = Alignment.CenterHorizontally) {
//            Text("🎉 You're doing great!", fontWeight = FontWeight.Bold, color = Color(0xFF059669))
//            Text("You've completed 80% of your daily goals.", fontSize = 12.sp, color = Color.Gray)
//        }
//    }
//}
//
//@Composable
//fun MainProgressCard(stepProgress: Float, waterProgress: Float, steps: Int, waterCount: Int) {
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(28.dp),
//        colors = CardDefaults.cardColors(containerColor = Color.White),
//        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
//    ) {
//        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
//            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(200.dp)) {
//                CircularProgressIndicator(progress = 1f, modifier = Modifier.fillMaxSize(), color = Color(0xFFE2E8F0), strokeWidth = 14.dp, strokeCap = StrokeCap.Round)
//                CircularProgressIndicator(progress = stepProgress, modifier = Modifier.fillMaxSize(), color = Color(0xFF10B981), strokeWidth = 14.dp, strokeCap = StrokeCap.Round)
//                CircularProgressIndicator(progress = waterProgress, modifier = Modifier.size(150.dp), color = Color(0xFF3B82F6), strokeWidth = 12.dp, strokeCap = StrokeCap.Round)
//
//                Column(horizontalAlignment = Alignment.CenterHorizontally) {
//                    Text("${(stepProgress * 100).toInt()}%", fontSize = 28.sp, fontWeight = FontWeight.Black)
//                    Text("GOAL", fontSize = 10.sp, color = Color.Gray)
//                }
//            }
//            Spacer(Modifier.height(24.dp))
//            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
//                SmallMetric(steps.toString(), stringResource(R.string.steps), Color(0xFF10B981))
//                SmallMetric(waterCount.toString(), stringResource(R.string.water), Color(0xFF3B82F6))
//                SmallMetric("420", stringResource(R.string.calories), Color(0xFFF59E0B))
//            }
//        }
//    }
//}
//
////# Workout Cart
//@Composable
//fun WorkoutScreen(paddingValues: PaddingValues) {
//    val scrollState = rememberScrollState()
//
//    Scaffold(
//        floatingActionButton = {
//            FloatingActionButton(
//                onClick = { /* Create Workout */ },
//                containerColor = PrimaryGreen,
//                contentColor = Color.White,
//                shape = CircleShape
//            ) {
//                Icon(Icons.Default.Add, contentDescription = "Create")
//            }
//        },
//        containerColor = Color(0xFFF8F9FA) // Home Screen wala background
//    ) { innerPadding ->
//        Column(
//            modifier = Modifier
//                .padding(paddingValues)
//                .padding(innerPadding)
//                .fillMaxSize()
//                .verticalScroll(scrollState)
//                .background(Color(0xFFF8F9FA))
//        ) {
//            // --- 1. WEEKLY CALENDAR (Light Version) ---
//            WorkoutCalendarHeaderLight()
//
//            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
//
//                // --- 2. TODAY'S WORKOUT HERO CARD (White & Green) ---
//                SectionTitle("Today's Workout")
//                HeroWorkoutCardLight()
//
//                Spacer(Modifier.height(24.dp))
//
//                // --- 3. QUICK STATS ROW ---
//                Row(
//                    modifier = Modifier.fillMaxWidth(),
//                    horizontalArrangement = Arrangement.spacedBy(10.dp)
//                ) {
//                    WorkoutStatCardLight("Workouts", "12", Modifier.weight(1f))
//                    WorkoutStatCardLight("Time", "420m", Modifier.weight(1f))
//                    WorkoutStatCardLight("Streak", "5🔥", Modifier.weight(1f))
//                    WorkoutStatCardLight("Kcal", "2.4k", Modifier.weight(1f))
//                }
//
//                Spacer(Modifier.height(24.dp))
//
//                // --- 4. CATEGORIES (Light Chips) ---
//                SectionTitle("Categories")
//                WorkoutCategoriesLight()
//
//                Spacer(Modifier.height(24.dp))
//
//                // --- 5. ACTIVE PROGRAM PROGRESS ---
//                SectionTitle("Current Program")
//                ProgramProgressCardLight()
//
//                Spacer(Modifier.height(24.dp))
//
//                // --- 6. EXERCISE LIBRARY ---
//                SectionTitle("Exercise Library")
//                SearchBarLight()
//                Spacer(Modifier.height(12.dp))
//                ExerciseItemLight("Diamond Push Ups", "Chest • Hard", Icons.Default.Favorite)
//                ExerciseItemLight("Bulgarian Split Squats", "Legs • Medium", Icons.Default.Star)
//
//                Spacer(Modifier.height(80.dp))
//            }
//        }
//    }
//}
//
//// --- LIGHT THEME REUSABLE COMPONENTS ---
//
//@Composable
//fun WorkoutCalendarHeaderLight() {
//    Column(
//        modifier = Modifier
//            .fillMaxWidth()
//            .background(Color.White, RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
//            .padding(20.dp)
//            .shadow(2.dp, RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
//    ) {
//        Text("February 2026", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 18.sp)
//        Spacer(Modifier.height(16.dp))
//        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
//            val days = listOf("M", "T", "W", "T", "F", "S", "S")
//            val dates = listOf("16", "17", "18", "19", "20", "21", "22")
//            days.zip(dates).forEach { (day, date) ->
//                val isToday = date == "20"
//                Column(
//                    horizontalAlignment = Alignment.CenterHorizontally,
//                    modifier = Modifier
//                        .background(if (isToday) PrimaryGreen else Color.Transparent, RoundedCornerShape(12.dp))
//                        .padding(8.dp)
//                ) {
//                    Text(day, color = if (isToday) Color.White else Color.Gray, fontSize = 12.sp)
//                    Text(date, color = if (isToday) Color.White else Color.Black, fontWeight = FontWeight.Bold)
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun HeroWorkoutCardLight() {
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(24.dp),
//        colors = CardDefaults.cardColors(containerColor = Color.White),
//        elevation = CardDefaults.cardElevation(4.dp)
//    ) {
//        Column(modifier = Modifier.padding(20.dp)) {
//            Text("FULL BODY BLAST", color = PrimaryGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
//            Text("Morning Shred", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
//            Spacer(Modifier.height(8.dp))
//            Text("45 Mins • 12 Exercises", color = Color.Gray, fontSize = 13.sp)
//            Spacer(Modifier.height(16.dp))
//            LinearProgressIndicator(
//                progress = 0.4f,
//                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
//                color = PrimaryGreen,
//                trackColor = Color(0xFFE2E8F0)
//            )
//            Spacer(Modifier.height(16.dp))
//            Button(
//                onClick = { },
//                modifier = Modifier.fillMaxWidth(),
//                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
//                shape = RoundedCornerShape(12.dp)
//            ) {
//                Text("START WORKOUT", fontWeight = FontWeight.Bold)
//            }
//        }
//    }
//}
//
//@Composable
//fun WorkoutStatCardLight(label: String, value: String, modifier: Modifier) {
//    Card(
//        modifier = modifier,
//        colors = CardDefaults.cardColors(containerColor = Color.White),
//        shape = RoundedCornerShape(16.dp),
//        border = BorderStroke(1.dp, Color(0xFFEDF2F7))
//    ) {
//        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
//            Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
//            Text(label, color = Color.Gray, fontSize = 10.sp)
//        }
//    }
//}
//
//@Composable
//fun ExerciseItemLight(name: String, details: String, icon: ImageVector) {
//    Card(
//        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
//        shape = RoundedCornerShape(16.dp),
//        colors = CardDefaults.cardColors(containerColor = Color.White),
//        border = BorderStroke(1.dp, Color(0xFFEDF2F7))
//    ) {
//        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
//            Box(modifier = Modifier.size(48.dp).background(PrimaryGreen.copy(0.1f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
//                Icon(icon, null, tint = PrimaryGreen)
//            }
//            Spacer(Modifier.width(16.dp))
//            Column(modifier = Modifier.weight(1f)) {
//                Text(name, fontWeight = FontWeight.Bold)
//                Text(details, color = Color.Gray, fontSize = 12.sp)
//            }
//            Icon(Icons.Default.KeyboardArrowRight, null, tint = Color.LightGray)
//        }
//    }
//}
//
//@Composable
//fun ProgramProgressCardLight() {
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        colors = CardDefaults.cardColors(containerColor = Color.White),
//        border = BorderStroke(1.dp, Color(0xFFEDF2F7)),
//        shape = RoundedCornerShape(20.dp)
//    ) {
//        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
//            Column(modifier = Modifier.weight(1f)) {
//                Text("Summer Lean Challenge", fontWeight = FontWeight.Bold)
//                Text("Day 12 of 30", color = Color.Gray, fontSize = 12.sp)
//                Spacer(Modifier.height(8.dp))
//                LinearProgressIndicator(0.4f, color = PrimaryGreen, trackColor = Color(0xFFE2E8F0), modifier = Modifier.clip(CircleShape))
//            }
//            IconButton(onClick = {}) { Icon(Icons.Default.PlayArrow, null, tint = PrimaryGreen) }
//        }
//    }
//}
//
//@Composable
//fun WorkoutCategoriesLight() {
//    val cats = listOf("All", "Strength", "HIIT", "Yoga", "Cardio")
//    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
//        cats.forEach { cat ->
//            Surface(
//                color = if(cat == "All") PrimaryGreen else Color.White,
//                shape = CircleShape,
//                border = if(cat == "All") null else BorderStroke(1.dp, Color(0xFFEDF2F7)),
//                modifier = Modifier.clickable { }
//            ) {
//                Text(cat, color = if(cat == "All") Color.White else Color.Gray, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp), fontSize = 12.sp, fontWeight = FontWeight.Medium)
//            }
//        }
//    }
//}
//
//@Composable
//fun SearchBarLight() {
//    OutlinedTextField(
//        value = "", onValueChange = {},
//        placeholder = { Text("Search exercises...", fontSize = 14.sp) },
//        modifier = Modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(16.dp),
//        leadingIcon = { Icon(Icons.Default.Search, null) },
//        colors = OutlinedTextFieldDefaults.colors(
//            unfocusedContainerColor = Color.White,
//            focusedContainerColor = Color.White,
//            unfocusedBorderColor = Color(0xFFEDF2F7)
//        )
//    )
// }