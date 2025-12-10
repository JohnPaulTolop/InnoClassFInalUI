package com.example.myapplication2

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Ensure status bar is transparent with dark icons
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT))
        setContent {
            LoginScreen(
                onBack = {
                    startActivity(Intent(this, LandingActivity::class.java))
                    finish()
                },
                onNavigateSignUp = { startActivity(Intent(this, SignUpActivity::class.java)) },
                onLoginSuccess = { role ->
                    getSharedPreferences("USER_ROLE", MODE_PRIVATE).edit().putString("role", role).apply()
                    val intent = if (role == "admin") Intent(this, AdminActivity::class.java) else Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            )
        }
    }
}

@Composable
fun LoginScreen(onBack: () -> Unit, onNavigateSignUp: () -> Unit, onLoginSuccess: (String) -> Unit) {
    var idNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DWhite)
            .padding(24.dp)
            .statusBarsPadding() // Avoid overlap with status bar
    ) {
        // Back Button
        IconButton(onClick = onBack, modifier = Modifier.padding(top = 8.dp)) {
            Icon(Icons.Default.ArrowBack, "Back", tint = DGrayShadow, modifier = Modifier.size(32.dp))
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- Engaging Header Section ---
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Icon Container
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(DBlue.copy(alpha = 0.1f))
            ) {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = null,
                    tint = DBlue,
                    modifier = Modifier.size(50.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Title
            Text(
                text = "Welcome back!",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = DText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle
            Text(
                text = "Let's get you back to learning.",
                fontSize = 16.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        // --- Input Fields ---
        DuoTextField(
            value = idNumber,
            onValueChange = { idNumber = it },
            placeholder = "ID Number / Email",
            keyboardType = KeyboardType.Text
        )

        Spacer(modifier = Modifier.height(16.dp))

        DuoTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = "Password",
            isPassword = true
        )

        Spacer(modifier = Modifier.height(32.dp))

        // --- Action Button ---
        DuoButton(
            text = if (isLoading) "LOADING..." else "LOG IN",
            backgroundColor = DBlue,
            shadowColor = DBlueShadow,
            textColor = DWhite,
            onClick = {
                if (idNumber.isNotEmpty() && password.isNotEmpty()) {
                    isLoading = true
                    val isEmail = idNumber.contains("@")
                    val dbRef = if (isEmail) {
                        FirebaseDatabase.getInstance().getReference("admins")
                    } else {
                        FirebaseDatabase.getInstance().getReference("users")
                    }
                    val queryKey = if (isEmail) "email" else "idNumber"

                    dbRef.orderByChild(queryKey).equalTo(idNumber)
                        .addListenerForSingleValueEvent(object : ValueEventListener {
                            override fun onDataChange(snapshot: DataSnapshot) {
                                isLoading = false
                                if (snapshot.exists()) {
                                    var found = false
                                    for (child in snapshot.children) {
                                        val pass = child.child("password").value.toString()
                                        val role = child.child("role").value?.toString() ?: (if(isEmail) "admin" else "student")

                                        if (pass == password) {
                                            found = true
                                            Toast.makeText(context, "Login Successful", Toast.LENGTH_SHORT).show()
                                            onLoginSuccess(role)
                                            break
                                        }
                                    }
                                    if (!found) Toast.makeText(context, "Incorrect password", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "User not found", Toast.LENGTH_SHORT).show()
                                }
                            }
                            override fun onCancelled(error: DatabaseError) {
                                isLoading = false
                                Toast.makeText(context, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                            }
                        })
                } else {
                    Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                }
            }
        )

        Spacer(modifier = Modifier.weight(1f))

        // --- Footer Link ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "DON'T HAVE AN ACCOUNT?",
                fontWeight = FontWeight.Bold,
                color = DText, // Dark Grey
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "SIGN UP",
                fontWeight = FontWeight.ExtraBold,
                color = DBlue, // Blue Link
                fontSize = 13.sp,
                modifier = Modifier.clickable { onNavigateSignUp() }
            )
        }
    }
}