package com.example.myapplication2

import android.content.Intent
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.launch

// Simple model for displaying people (students/instructors)
data class PersonModel(val uid: String, val name: String, val email: String, val role: String)

class ActivityAdminClassroom : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT))

        val subjectCode = intent.getStringExtra("subjectCode") ?: ""
        val subjectColorHex = intent.getStringExtra("subjectColor") ?: "#1CB0F6"

        setContent {
            DuoAdminClassroomScreen(
                subjectCode = subjectCode,
                colorHex = subjectColorHex,
                onBack = { finish() }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DuoAdminClassroomScreen(subjectCode: String, colorHex: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(pageCount = { 4 })
    val scope = rememberCoroutineScope()
    val tabs = listOf("Home", "Work", "Files", "Chat")
    val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    // --- STATES FOR MENUS & DIALOGS ---
    var showMenu by remember { mutableStateOf(false) }
    var showEnrolleesDialog by remember { mutableStateOf(false) }
    var showUnenrollConfirm by remember { mutableStateOf(false) }
    var showInstructorDialog by remember { mutableStateOf(false) }

    val subjectColor = try { Color(android.graphics.Color.parseColor(colorHex)) } catch(e: Exception) { DBlue }

    Column(modifier = Modifier.fillMaxSize().background(DWhite)) {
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.Black.copy(0.1f), RoundedCornerShape(12.dp))
                    ) {
                        Icon(Icons.Default.ArrowBack, null, tint = DWhite)
                    }
                    Spacer(modifier = Modifier.weight(1f))

                    // --- SETTINGS MENU ---
                    Box {
                        IconButton(onClick = { showMenu = !showMenu }) {
                            Icon(Icons.Default.Settings, null, tint = DWhite.copy(0.7f))
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            containerColor = DWhite,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            // 1. View Enrollees
                            DropdownMenuItem(
                                text = { Text("View Enrollees", fontWeight = FontWeight.Bold, color = DText) },
                                leadingIcon = { Icon(Icons.Default.Groups, null, tint = subjectColor) },
                                onClick = {
                                    showMenu = false
                                    showEnrolleesDialog = true
                                }
                            )

                            // 2. Un-enroll (Delete) Subject
                            DropdownMenuItem(
                                text = { Text("Un-enroll subject", fontWeight = FontWeight.Bold, color = DText) },
                                leadingIcon = { Icon(Icons.Default.DeleteForever, null, tint = DRed) },
                                onClick = {
                                    showMenu = false
                                    showUnenrollConfirm = true
                                }
                            )

                            // 3. View Instructor
                            DropdownMenuItem(
                                text = { Text("View instructor", fontWeight = FontWeight.Bold, color = DText) },
                                leadingIcon = { Icon(Icons.Default.Person, null, tint = subjectColor) },
                                onClick = {
                                    showMenu = false
                                    showInstructorDialog = true
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = subjectCode,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    color = DWhite
                )
                Text(
                    text = "INSTRUCTOR VIEW",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DWhite.copy(alpha = 0.8f),
                    letterSpacing = 1.sp
                )
            }
        }

        // --- Tabs ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { index, title ->
                val selected = pagerState.currentPage == index
                val bgColor = if (selected) subjectColor else DWhite
                val textColor = if (selected) DWhite else DText
                val border = if (selected) subjectColor else DGray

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

        // --- Pager ---
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f), verticalAlignment = Alignment.Top) { page ->
            when (page) {
                0 -> AdminAnnouncementTab(subjectCode, subjectColor)
                1 -> AdminClassworkTab(subjectCode, subjectColor)
                2 -> AdminFilesTab(subjectCode, subjectColor)
                3 -> AdminChatTab(subjectCode, subjectColor)
            }
        }
    }

    // --- DIALOGS IMPLEMENTATION ---

    // 1. Enrollees Dialog
    if (showEnrolleesDialog) {
        EnrolleesListDialog(
            subjectCode = subjectCode,
            themeColor = subjectColor,
            onDismiss = { showEnrolleesDialog = false }
        )
    }

    // 2. Un-enroll (Delete) Confirmation
    if (showUnenrollConfirm) {
        AlertDialog(
            onDismissRequest = { showUnenrollConfirm = false },
            title = { Text("Un-enroll Subject?", fontWeight = FontWeight.Bold, color = DRed) },
            text = { Text("This will remove this subject from your dashboard. This action cannot be undone.", color = DText) },
            containerColor = DWhite,
            confirmButton = {
                TextButton(onClick = {
                    // Firebase Delete Logic
                    FirebaseDatabase.getInstance().getReference("Subjects")
                        .child(userId).child(subjectCode).removeValue()
                        .addOnSuccessListener {
                            Toast.makeText(context, "Subject un-enrolled", Toast.LENGTH_SHORT).show()
                            onBack() // Close activity
                        }
                    showUnenrollConfirm = false
                }) {
                    Text("UN-ENROLL", color = DRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnenrollConfirm = false }) {
                    Text("CANCEL", color = Color.Gray, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // 3. Instructor Dialog
    if (showInstructorDialog) {
        InstructorInfoDialog(
            adminId = userId, // In Admin view, the current user is the instructor
            themeColor = subjectColor,
            onDismiss = { showInstructorDialog = false }
        )
    }
}

// ==========================================
// NEW COMPOSABLES FOR DIALOGS
// ==========================================

@Composable
fun EnrolleesListDialog(subjectCode: String, themeColor: Color, onDismiss: () -> Unit) {
    var enrollees by remember { mutableStateOf(listOf<PersonModel>()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(subjectCode) {
        val enrollmentsRef = FirebaseDatabase.getInstance().getReference("Enrollments").child(subjectCode)
        // 1. Point to the correct lowercase "users" node
        val usersRef = FirebaseDatabase.getInstance().getReference("users")

        enrollmentsRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val tempList = mutableListOf<PersonModel>()
                val totalCount = snapshot.childrenCount
                var processedCount = 0L

                if (totalCount == 0L) {
                    isLoading = false
                    return
                }

                for (studentSnap in snapshot.children) {
                    val studentId = studentSnap.key ?: continue

                    // 2. Fetch data using your User class
                    usersRef.child(studentId).addListenerForSingleValueEvent(object : ValueEventListener {
                        override fun onDataChange(userSnap: DataSnapshot) {
                            // Automatically maps database fields to your User data class
                            val userObj = userSnap.getValue(User::class.java)

                            val displayName = userObj?.fullName ?: "Unknown Student"
                            val displayEmail = userObj?.email ?: "No Email"
                            val displayRole = userObj?.role ?: "Student"

                            tempList.add(PersonModel(studentId, displayName, displayEmail, displayRole))

                            processedCount++
                            if (processedCount == totalCount) {
                                enrollees = tempList
                                isLoading = false
                            }
                        }
                        override fun onCancelled(error: DatabaseError) {
                            processedCount++
                            if (processedCount == totalCount) isLoading = false
                        }
                    })
                }
            }
            override fun onCancelled(error: DatabaseError) { isLoading = false }
        })
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth().height(500.dp),
            shape = RoundedCornerShape(20.dp),
            color = DWhite
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Enrolled Students", fontWeight = FontWeight.Black, fontSize = 22.sp, color = DText)
                Spacer(modifier = Modifier.height(16.dp))

                if (isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = themeColor)
                    }
                } else if (enrollees.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No students enrolled yet.", color = Color.Gray)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(enrollees) { student ->
                            DuoGenericCard(
                                title = student.name, // Will now show "Paul" (from fullName)
                                subtitle = student.email,
                                icon = Icons.Default.Person,
                                iconTint = themeColor
                            )
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun InstructorInfoDialog(adminId: String, themeColor: Color, onDismiss: () -> Unit) {
    var instructor by remember { mutableStateOf<PersonModel?>(null) }

    LaunchedEffect(adminId) {
        val db = FirebaseDatabase.getInstance().getReference("Users").child(adminId)
        db.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val fname = snapshot.child("firstName").value.toString()
                val lname = snapshot.child("lastName").value.toString()
                val email = snapshot.child("email").value.toString()
                val role = snapshot.child("role").value.toString()
                instructor = PersonModel(adminId, "$fname $lname", email, role)
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            shape = RoundedCornerShape(20.dp),
            color = DWhite
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    tint = themeColor
                )
                Spacer(modifier = Modifier.height(16.dp))

                if (instructor != null) {
                    Text(instructor!!.name.replace("null", ""), fontWeight = FontWeight.Black, fontSize = 24.sp, color = DText)
                    Text(instructor!!.role, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = themeColor)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(instructor!!.email, color = Color.Gray, fontSize = 14.sp)
                } else {
                    CircularProgressIndicator(color = themeColor)
                }

                Spacer(modifier = Modifier.height(24.dp))
                DuoButton(text = "CLOSE", backgroundColor = themeColor, shadowColor = themeColor, textColor = DWhite, onClick = onDismiss)
            }
        }
    }
}

// ==========================================
// PREVIOUS TABS (Announcements, Classwork, Files, Chat)
// ==========================================

// --- Tab 1: Announcements ---
@Composable
fun AdminAnnouncementTab(subjectCode: String, themeColor: Color) {
    val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
    var announcements by remember { mutableStateOf(listOf<Pair<String, String>>()) }
    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(subjectCode) {
        val db = FirebaseDatabase.getInstance().getReference("Announcements")
            .child(userId).child(subjectCode)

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

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (announcements.isEmpty()) {
                item {
                    Text("No announcements yet", color = Color.Gray, fontWeight = FontWeight.Bold)
                }
            }
            items(announcements) { (title, body) ->
                DuoGenericCard(title = title, subtitle = body, icon = Icons.Default.Campaign, iconTint = themeColor)
            }
        }

        Box(modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)) {
            CustomColoredFAB(color = themeColor, onClick = { showDialog = true })
        }
    }

    if (showDialog) {
        DuoPostDialog(
            title = "New Announcement",
            themeColor = themeColor,
            onDismiss = { showDialog = false },
            onPost = { title, body, _ ->
                val db = FirebaseDatabase.getInstance().getReference("Announcements")
                    .child(userId).child(subjectCode)
                db.push().setValue(mapOf("title" to title, "body" to body))
                showDialog = false
            }
        )
    }
}

// --- Tab 2: Classwork ---
@Composable
fun AdminClassworkTab(subjectCode: String, themeColor: Color) {
    val context = LocalContext.current
    val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val types = listOf("Assignment", "Project", "Summative Test", "Exam")
    var showDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("MANAGE CLASSWORK", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 12.sp)
            }
            items(types) { type ->
                DuoGenericCard(
                    title = type,
                    subtitle = "Manage $type tasks",
                    icon = Icons.Default.Assignment,
                    iconTint = themeColor,
                    onClick = { }
                )
            }
        }

        Box(modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)) {
            CustomColoredFAB(color = themeColor, onClick = { showDialog = true })
        }
    }

    if (showDialog) {
        DuoPostDialog(
            title = "New Classwork",
            themeColor = themeColor,
            showExtraField = true,
            extraPlaceholder = "Type (Assignment, Quiz...)",
            onDismiss = { showDialog = false },
            onPost = { title, desc, type ->
                val finalType = if(type.isBlank()) "Assignment" else type
                val db = FirebaseDatabase.getInstance().getReference("Classworks")
                    .child(userId).child(subjectCode).child(finalType)
                db.push().setValue(mapOf("title" to title, "description" to desc, "dueDate" to "TBA"))
                showDialog = false
            }
        )
    }
}

// --- Tab 3: Files ---
@Composable
fun AdminFilesTab(subjectCode: String, themeColor: Color) {
    val context = LocalContext.current
    val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val cats = listOf("Learning Packets", "Submitted Files", "Media", "Links")
    var showDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("MANAGE RESOURCES", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 12.sp)
            }
            items(cats) { cat ->
                DuoGenericCard(
                    title = cat,
                    subtitle = "Upload or view files",
                    icon = Icons.Default.FolderOpen,
                    iconTint = themeColor,
                    onClick = { }
                )
            }
        }

        Box(modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)) {
            CustomColoredFAB(color = themeColor, onClick = { showDialog = true })
        }
    }

    if (showDialog) {
        DuoPostDialog(
            title = "Add Resource",
            themeColor = themeColor,
            showExtraField = true,
            extraPlaceholder = "Category (Media, Links...)",
            onDismiss = { showDialog = false },
            onPost = { title, link, category ->
                val finalCat = if(category.isBlank()) "Links" else category
                val db = FirebaseDatabase.getInstance().getReference("Files")
                    .child(userId).child(subjectCode).child(finalCat)
                db.push().setValue(mapOf("title" to title, "link" to link))
                showDialog = false
            }
        )
    }
}

// --- Tab 4: Chat ---
@Composable
fun AdminChatTab(subjectCode: String, primaryColor: Color) {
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

    Column(modifier = Modifier.fillMaxSize().background(DFieldBg)) {
        LazyColumn(
            modifier = Modifier.weight(1f).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { msg ->
                val isMe = msg.senderId == user?.uid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isMe) primaryColor else DWhite,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Text(text = msg.message, color = if (isMe) DWhite else DText)
                    }
                }
            }
        }

        Surface(color = DWhite, shadowElevation = 16.dp) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier.weight(1f).background(DFieldBg, RoundedCornerShape(20.dp)),
                    placeholder = { Text("Reply...") },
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
                    Icon(Icons.Default.Send, null, tint = DWhite)
                }
            }
        }
    }
}

// --- Local Color-Aware Components ---

@Composable
fun CustomColoredFAB(color: Color, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val offset = if (isPressed) 4.dp else 0.dp

    Box(
        modifier = Modifier
            .size(64.dp)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        contentAlignment = Alignment.TopCenter
    ) {
        Surface(
            modifier = Modifier.fillMaxSize().padding(top = 6.dp),
            color = color.copy(alpha = 0.6f),
            shape = CircleShape
        ) {}
        Surface(
            modifier = Modifier.fillMaxSize().padding(bottom = 6.dp)
                .offset(y = offset),
            color = color,
            shape = CircleShape
        ) {
            Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Add, null, tint = DWhite, modifier = Modifier.size(32.dp)) }
        }
    }
}

@Composable
fun DuoPostDialog(
    title: String,
    themeColor: Color,
    showExtraField: Boolean = false,
    extraPlaceholder: String = "",
    onDismiss: () -> Unit,
    onPost: (String, String, String) -> Unit
) {
    var t by remember { mutableStateOf("") }
    var b by remember { mutableStateOf("") }
    var extra by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Black, color = DText) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DuoTextField(value = t, onValueChange = { t = it }, placeholder = "Title")
                DuoTextField(value = b, onValueChange = { b = it }, placeholder = "Details / Link", modifier = Modifier.fillMaxWidth().height(100.dp))
                if (showExtraField) {
                    DuoTextField(value = extra, onValueChange = { extra = it }, placeholder = extraPlaceholder)
                }
            }
        },
        confirmButton = {
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clickable(interactionSource = interactionSource, indication = null, onClick = { if(t.isNotEmpty()) onPost(t, b, extra) }),
                contentAlignment = Alignment.TopCenter
            ) {
                Surface(modifier = Modifier.fillMaxSize().padding(top = 4.dp), color = themeColor.copy(alpha = 0.6f), shape = RoundedCornerShape(12.dp)) {}
                Surface(
                    modifier = Modifier.fillMaxWidth().height(50.dp).offset(y = if (isPressed) 4.dp else 0.dp),
                    color = themeColor, shape = RoundedCornerShape(12.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) { Text("POST", color = DWhite, fontWeight = FontWeight.Black) }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("CANCEL", color = Color.Gray, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = DWhite,
        shape = RoundedCornerShape(20.dp)
    )
}