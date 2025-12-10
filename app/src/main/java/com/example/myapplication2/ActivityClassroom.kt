package com.example.myapplication2

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FolderOff
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.launch

// --- Mock Colors ---
val StudentWhite = Color(0xFFFFFFFF)
val StudentText = Color(0xFF333333)
val StudentGray = Color(0xFFCCCCCC)
val StudentFieldBg = Color(0xFFF5F5F5)

class ActivityClassroom : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT))

        val subjectCode = intent.getStringExtra("subjectCode") ?: ""
        val subjectId = intent.getStringExtra("subjectId") ?: ""
        val adminId = intent.getStringExtra("adminId") ?: ""
        val subjectColorHex = intent.getStringExtra("subjectColor") ?: "#1CB0F6"
        val subjectDescription = intent.getStringExtra("subjectDescription") ?: "Course View"

        setContent {
            DuoStudentClassroom(
                subjectCode = subjectCode,
                subjectId = subjectId,
                adminId = adminId,
                colorHex = subjectColorHex,
                description = subjectDescription,
                onBack = { finish() }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DuoStudentClassroom(
    subjectCode: String,
    subjectId: String,
    adminId: String,
    colorHex: String,
    description: String,
    onBack: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 4 })
    val scope = rememberCoroutineScope()
    val tabs = listOf("Home", "Work", "Files", "Chat")
    val context = LocalContext.current
    var showUnenrollDialog by remember { mutableStateOf(false) }

    // Parse color safely
    val subjectColor = try { Color(android.graphics.Color.parseColor(colorHex)) } catch(e: Exception) { Color(0xFF1CB0F6) }

    Column(modifier = Modifier.fillMaxSize().background(StudentWhite)) {

        // --- Header ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(subjectColor)
                .padding(bottom = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp)
            ) {
                // Top Row (Back & Unenroll)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.Black.copy(0.1f), RoundedCornerShape(12.dp))
                    ) {
                        Icon(Icons.Default.ArrowBack, null, tint = StudentWhite)
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Unenroll Button
                    IconButton(
                        onClick = { showUnenrollDialog = true },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.Black.copy(0.1f), RoundedCornerShape(12.dp))
                    ) {
                        Icon(Icons.Outlined.Delete, "Unenroll", tint = StudentWhite)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = subjectCode,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    color = StudentWhite
                )
                Text(
                    text = description.uppercase(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = StudentWhite.copy(alpha = 0.8f),
                    letterSpacing = 1.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // --- Custom Tab Bar ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { index, title ->
                val selected = pagerState.currentPage == index
                val bgColor = if (selected) subjectColor else StudentWhite
                val textColor = if (selected) StudentWhite else StudentText
                val border = if (selected) subjectColor else StudentGray

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .border(2.dp, border, RoundedCornerShape(12.dp))
                        .clickable { scope.launch { pagerState.animateScrollToPage(index) } },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = title, fontWeight = FontWeight.Bold, color = textColor, fontSize = 12.sp)
                }
            }
        }

        // --- Pager Content ---
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.Top
        ) { page ->
            when (page) {
                0 -> StudentAnnouncementTab(subjectCode, adminId, subjectColor)
                1 -> StudentClassworkTab(subjectCode, adminId, subjectColor)
                2 -> StudentFilesTab(subjectCode, adminId, subjectColor)
                3 -> QATab(subjectCode, subjectColor)
            }
        }
    }

    // --- Unenroll Dialog (UPDATED LOGIC) ---
    if (showUnenrollDialog) {
        AlertDialog(
            onDismissRequest = { showUnenrollDialog = false },
            title = { Text("Unenroll Course?", fontWeight = FontWeight.Black, color = StudentText) },
            text = { Text("Are you sure you want to remove $subjectCode from your list? You will lose access to materials.", color = Color.Gray) },
            confirmButton = {
                Button(
                    onClick = {
                        val userId = FirebaseAuth.getInstance().currentUser?.uid
                        if (userId != null && subjectId.isNotEmpty()) {
                            // 1. Remove from User's personal list
                            val userRef = FirebaseDatabase.getInstance().getReference("Users")
                                .child(userId).child("enrolledSubjects").child(subjectId)

                            // 2. Remove from Class Enrollment list (So Admin doesn't see them anymore)
                            val enrollRef = FirebaseDatabase.getInstance().getReference("Enrollments")
                                .child(subjectCode).child(userId)

                            userRef.removeValue().addOnSuccessListener {
                                enrollRef.removeValue() // Remove from admin view too
                                Toast.makeText(context, "Unenrolled successfully", Toast.LENGTH_SHORT).show()
                                showUnenrollDialog = false
                                onBack() // Close activity
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("UNENROLL", fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnenrollDialog = false }) {
                    Text("CANCEL", color = Color.Gray, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = StudentWhite,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

// --- Tab 1: Announcements ---
@Composable
fun StudentAnnouncementTab(subjectCode: String, adminId: String, themeColor: Color) {
    var announcements by remember { mutableStateOf(listOf<Pair<String, String>>()) }

    LaunchedEffect(Unit) {
        if (adminId.isNotEmpty()) {
            val db = FirebaseDatabase.getInstance().getReference("Announcements")
                .child(adminId).child(subjectCode)

            db.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<Pair<String, String>>()
                    for (snap in snapshot.children) {
                        val title = snap.child("title").value.toString()
                        val body = snap.child("body").value.toString()
                        list.add(title to body)
                    }
                    announcements = list.reversed()
                }
                override fun onCancelled(error: DatabaseError) {}
            })
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (announcements.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillParentMaxSize().height(400.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.NotificationsOff, null, tint = StudentGray, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No announcements yet", color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            items(announcements) { (title, body) ->
                DuoGenericCard(title = title, subtitle = body, icon = Icons.Default.Campaign, iconTint = themeColor)
            }
        }
    }
}

// --- Tab 2: Classwork (UPDATED TO FETCH DATA) ---
@Composable
fun StudentClassworkTab(subjectCode: String, adminId: String, themeColor: Color) {
    // Stores (Title, Description, Type)
    var classworks by remember { mutableStateOf(listOf<Triple<String, String, String>>()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        if (adminId.isNotEmpty()) {
            val db = FirebaseDatabase.getInstance().getReference("Classworks")
                .child(adminId).child(subjectCode)

            db.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<Triple<String, String, String>>()
                    // Structure: Classworks -> AdminID -> SubjectCode -> [Type] -> [PushID] -> Data
                    for (typeSnap in snapshot.children) {
                        val typeName = typeSnap.key ?: "Work"
                        for (itemSnap in typeSnap.children) {
                            val title = itemSnap.child("title").value.toString()
                            val desc = itemSnap.child("description").value.toString()
                            list.add(Triple(title, desc, typeName))
                        }
                    }
                    classworks = list.reversed() // Newest first
                    isLoading = false
                }
                override fun onCancelled(error: DatabaseError) { isLoading = false }
            })
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (isLoading) {
            item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = themeColor) }
        } else if (classworks.isEmpty()) {
            item {
                Box(modifier = Modifier.fillParentMaxSize().height(400.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.Assignment, null, tint = StudentGray, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No classwork assigned", color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            items(classworks) { (title, desc, type) ->
                DuoGenericCard(
                    title = title,
                    subtitle = "$type • $desc",
                    icon = Icons.Default.Description,
                    iconTint = themeColor
                )
            }
        }
    }
}

// --- Tab 3: Files (UPDATED TO FETCH DATA) ---
@Composable
fun StudentFilesTab(subjectCode: String, adminId: String, themeColor: Color) {
    val context = LocalContext.current
    // Stores (Title, Link, Category)
    var files by remember { mutableStateOf(listOf<Triple<String, String, String>>()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        if (adminId.isNotEmpty()) {
            val db = FirebaseDatabase.getInstance().getReference("Files")
                .child(adminId).child(subjectCode)

            db.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<Triple<String, String, String>>()
                    // Structure: Files -> AdminID -> SubjectCode -> [Category] -> [PushID] -> Data
                    for (catSnap in snapshot.children) {
                        val catName = catSnap.key ?: "File"
                        for (itemSnap in catSnap.children) {
                            val title = itemSnap.child("title").value.toString()
                            val link = itemSnap.child("link").value.toString()
                            list.add(Triple(title, link, catName))
                        }
                    }
                    files = list.reversed()
                    isLoading = false
                }
                override fun onCancelled(error: DatabaseError) { isLoading = false }
            })
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (isLoading) {
            item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = themeColor) }
        } else if (files.isEmpty()) {
            item {
                Box(modifier = Modifier.fillParentMaxSize().height(400.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.FolderOff, null, tint = StudentGray, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No resources uploaded", color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            items(files) { (title, link, category) ->
                DuoGenericCard(
                    title = title,
                    subtitle = "$category • Click to Open",
                    icon = Icons.Default.Folder,
                    iconTint = themeColor,
                    onClick = {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link))
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Cannot open link", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }
    }
}

// --- Tab 4: Chat (Q&A) ---
@Composable
fun QATab(subjectCode: String, primaryColor: Color) {
    val user = FirebaseAuth.getInstance().currentUser
    var messages by remember { mutableStateOf(listOf<MessageModel>()) }
    var inputText by remember { mutableStateOf("") }
    val dbRef = FirebaseDatabase.getInstance().getReference("CONVO").child(subjectCode)

    LaunchedEffect(subjectCode) {
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<MessageModel>()
                for (snap in snapshot.children) {
                    val msg = snap.getValue(MessageModel::class.java)
                    if (msg != null) list.add(msg)
                }
                messages = list
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    Column(modifier = Modifier.fillMaxSize().background(StudentFieldBg)) {
        LazyColumn(
            modifier = Modifier.weight(1f).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillParentMaxWidth().padding(top = 100.dp), contentAlignment = Alignment.Center) {
                        Text("No messages yet. Say hi!", color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                }
            }
            items(messages) { msg ->
                val isMe = msg.senderId == user?.uid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .background(
                                color = if (isMe) primaryColor else StudentWhite,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            text = msg.message,
                            color = if (isMe) Color.White else StudentText,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Chat Input Area
        Surface(color = StudentWhite, shadowElevation = 8.dp) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier
                        .weight(1f)
                        .background(StudentFieldBg, RoundedCornerShape(20.dp)),
                    placeholder = { Text("Type a message...") },
                    shape = RoundedCornerShape(20.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = primaryColor
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (inputText.isNotBlank() && user != null) {
                            val key = dbRef.push().key ?: return@IconButton
                            val msg = MessageModel(key, user.uid, inputText, System.currentTimeMillis())
                            dbRef.child(key).setValue(msg)
                            inputText = ""
                        }
                    },
                    modifier = Modifier.background(primaryColor, CircleShape)
                ) {
                    Icon(Icons.Default.Send, "Send", tint = Color.White)
                }
            }
        }
    }
}