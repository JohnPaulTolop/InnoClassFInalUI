package com.example.myapplication2

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// --- GLOBAL SHARED DATA MODELS ---
data class SubjectItem(val code: String, val subjectId: String, val adminId: String, val colorHex: String, val description: String)
data class AdminSubject(val code: String, val id: String, val adminId: String, val colorHex: String, val description: String)
data class MessageModel(val id: String = "", val senderId: String = "", val message: String = "", val timestamp: Long = 0) {
    constructor() : this("", "", "", 0)
}
data class NotificationItem(val title: String, val body: String, val color: Color, val icon: ImageVector)

// --- GLOBAL COLORS ---
val DBlue = Color(0xFF2196F3) // UPDATED COLOR
val DBlueShadow = Color(0xFF1976D2) // Darker shade for shadow
val DGreen = Color(0xFF58CC02)
val DWhite = Color.White
val DText = Color(0xFF4B4B4B)
val DGray = Color(0xFFE5E5E5)
val DGrayShadow = Color(0xFFCECECE)
val DFieldBg = Color(0xFFF7F7F7)
val DFieldBorder = Color(0xFFE5E5E5)
val DYellow = Color(0xFFFFC800)
val DRed = Color(0xFFFF4B4B)

// --- SHARED 3D BUTTON ---
@Composable
fun DuoButton(
    text: String,
    backgroundColor: Color,
    shadowColor: Color,
    textColor: Color,
    borderColor: Color? = null,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Logic: Face sits at 0dp normally. When pressed, it moves DOWN (+4dp) to cover the shadow.
    val faceOffset = if (isPressed) 4.dp else 0.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp) // Total height = Face Height (50) + Shadow Height (4)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        contentAlignment = Alignment.TopCenter
    ) {
        // 1. Shadow Layer (Fixed at the bottom)
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 4.dp), // Pushed down to create depth
            color = shadowColor,
            shape = RoundedCornerShape(16.dp),
        ) {}

        // 2. Face Layer (Moves up and down)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp) // Slightly shorter than container to leave room for shadow
                .offset(y = faceOffset) // Moves down when pressed
                .let { if (borderColor != null) it.border(2.dp, borderColor, RoundedCornerShape(16.dp)) else it },
            color = backgroundColor,
            shape = RoundedCornerShape(16.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = text,
                    color = textColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

// --- SHARED 3D FAB ---
@Composable
fun DuoFAB(onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Logic: Face sits at 0dp normally. When pressed, it moves DOWN (+6dp).
    val faceOffset = if (isPressed) 6.dp else 0.dp

    Box(
        modifier = Modifier
            .size(64.dp) // Total size
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        contentAlignment = Alignment.TopCenter
    ) {
        // 1. Shadow Layer
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 6.dp), // Shadow visible at bottom
            color = DBlueShadow,
            shape = CircleShape
        ) {}

        // 2. Face Layer
        Surface(
            modifier = Modifier
                .size(64.dp) // Fill width
                .padding(bottom = 6.dp) // Reduce height to reveal shadow below
                .offset(y = faceOffset), // Move down on press
            color = DBlue,
            shape = CircleShape
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Add, null, tint = DWhite, modifier = Modifier.size(32.dp))
            }
        }
    }
}

// --- SHARED GENERIC 3D CARD ---
@Composable
fun DuoGenericCard(
    title: String,
    subtitle: String,
    icon: ImageVector?,
    iconTint: Color = DBlue,
    onClick: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Logic: Face sits at 0dp normally. When pressed, it moves DOWN (+4dp).
    val faceOffset = if (isPressed) 4.dp else 0.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp) // Increased height slightly for better touch target
            .let { if (onClick != null) it.clickable(interactionSource = interactionSource, indication = null, onClick = onClick) else it },
        contentAlignment = Alignment.TopCenter
    ) {
        // 1. Shadow Layer
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 4.dp),
            color = DGrayShadow,
            shape = RoundedCornerShape(16.dp)
        ) {}

        // 2. Face Layer
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp) // Face height
                .offset(y = faceOffset) // Move down on press
                .border(2.dp, DGray, RoundedCornerShape(16.dp)),
            color = DWhite,
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (icon != null) {
                    Icon(icon, null, tint = iconTint, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                }
                Column {
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = DText)
                    Text(subtitle, fontSize = 13.sp, color = Color.Gray)
                }
            }
        }
    }
}

// --- SHARED TEXT FIELD ---
@Composable
fun DuoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    modifier: Modifier = Modifier.fillMaxWidth().height(60.dp)
) {
    var passwordVisible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = Color.Gray, fontWeight = FontWeight.Bold) },
        modifier = modifier
            .background(DFieldBg, RoundedCornerShape(16.dp))
            .border(2.dp, DFieldBorder, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = DFieldBg,
            unfocusedContainerColor = DFieldBg,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = DBlue,
            focusedTextColor = DText,
            unfocusedTextColor = DText
        ),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        singleLine = true,
        textStyle = androidx.compose.ui.text.TextStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp),
        trailingIcon = {
            if (isPassword) {
                val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                val description = if (passwordVisible) "Hide password" else "Show password"
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(imageVector = image, contentDescription = description, tint = Color.Gray)
                }
            }
        }
    )
}