package com.example.fitnessfirebase.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitnessfirebase.FitnessRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import androidx.compose.ui.res.stringResource
import com.example.fitnessfirebase.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(repository: FitnessRepository, onAuthSuccess: (String, Boolean) -> Unit) {
    var isLoginMode by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }

    var isOtpSent by remember { mutableStateOf(false) }
    var isOtpVerified by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val orangeColor = Color(0xFFFF5722)
    val auth = FirebaseAuth.getInstance()

    // Strings for Toasts
    val enterEmailMsg = stringResource(R.string.enter_email_first)
    val invalidOtpMsg = stringResource(R.string.invalid_otp)
    val passReqMsg = stringResource(R.string.pass_requirement)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (isLoginMode) stringResource(R.string.welcome_back) else stringResource(R.string.create_account),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Email Field
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(R.string.email_address)) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            enabled = !isOtpSent || isLoginMode,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = orangeColor, focusedLabelColor = orangeColor)
        )

        if (!isLoginMode) {
            // --- SIGNUP FLOW ---
            if (!isOtpSent) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if(email.isNotEmpty()) {
                            scope.launch { repository.sendEmailOtp(email) { if (it) isOtpSent = true } }
                        } else {
                            Toast.makeText(context, enterEmailMsg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = orangeColor)
                ) { Text(stringResource(R.string.verify_email_otp)) }
            } else if (isOtpSent && !isOtpVerified) {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = otpInput,
                    onValueChange = { otpInput = it },
                    label = { Text(stringResource(R.string.enter_otp)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = orangeColor, focusedLabelColor = orangeColor)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (repository.verifyOtp(otpInput)) {
                            isOtpVerified = true
                        } else {
                            Toast.makeText(context, invalidOtpMsg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = orangeColor)
                ) { Text(stringResource(R.string.verify_otp)) }
            } else if (isOtpVerified) {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text(stringResource(R.string.username)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = orangeColor, focusedLabelColor = orangeColor)
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(stringResource(R.string.password)) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = orangeColor, focusedLabelColor = orangeColor)
                )
                Spacer(modifier = Modifier.height(24.dp))

                if (isLoading) {
                    CircularProgressIndicator(color = orangeColor)
                } else {
                    Button(
                        onClick = {
                            if (password.length >= 6 && username.isNotEmpty()) {
                                isLoading = true
                                auth.createUserWithEmailAndPassword(email, password)
                                    .addOnSuccessListener {
                                        repository.saveUserProfile(email, username, "70", "175", "22.9",
                                            gender = "Male", bmi = "22.9"
                                        ) {
                                            isLoading = false
                                            onAuthSuccess(email, true)
                                        }
                                    }
                                    .addOnFailureListener {
                                        isLoading = false
                                        Toast.makeText(context, context.getString(R.string.error_msg, it.message), Toast.LENGTH_LONG).show()
                                    }
                            } else {
                                Toast.makeText(context, passReqMsg, Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = orangeColor)
                    ) { Text(stringResource(R.string.finish_signup)) }
                }
            }
        } else {
            // --- LOGIN FLOW ---
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(stringResource(R.string.password)) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = orangeColor, focusedLabelColor = orangeColor)
            )
            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading) {
                CircularProgressIndicator(color = orangeColor)
            } else {
                Button(
                    onClick = {
                        if (email.isNotEmpty() && password.isNotEmpty()) {
                            isLoading = true
                            auth.signInWithEmailAndPassword(email, password)
                                .addOnSuccessListener {
                                    isLoading = false
                                    onAuthSuccess(email, false)
                                }
                                .addOnFailureListener {
                                    isLoading = false
                                    Toast.makeText(context, context.getString(R.string.login_failed, it.message), Toast.LENGTH_SHORT).show()
                                }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = orangeColor)
                ) { Text(stringResource(R.string.login)) }
            }
        }

        TextButton(onClick = { isLoginMode = !isLoginMode; isOtpSent = false; isOtpVerified = false }) {
            Text(
                text = if (isLoginMode) stringResource(R.string.new_user_create) else stringResource(R.string.already_account_login),
                color = orangeColor
            )
        }
    }
}