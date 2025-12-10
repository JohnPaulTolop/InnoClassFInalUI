package com.example.myapplication2

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.google.firebase.auth.FirebaseAuth

class AdminLoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT))
        setContent {
            LoginScreen(
                onBack = {
                    startActivity(Intent(this, LandingActivity::class.java))
                    finish()
                },
                onNavigateSignUp = { startActivity(Intent(this, AdminSignUpActivity::class.java)) },
                onLoginSuccess = { uid ->
                    val intent = Intent(this, AdminActivity::class.java)
                    intent.putExtra("adminId", FirebaseAuth.getInstance().currentUser?.uid)
                    startActivity(intent)
                    finish()
                }
            )
        }
    }
}