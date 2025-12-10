package com.example.myapplication2

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.ArrowForwardIos
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.launch

class AdminActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // FORCE LIGHT STATUS BAR
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.WHITE
            )
        )
        val adminId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        setContent { DuoAdminApp(adminId) }
    }
}

@Composable
fun DuoAdminApp(adminId: String) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = DWhite) {
                Column(modifier = Modifier.padding(24.dp).statusBarsPadding()) {
                    Text("InnoClassroom", fontSize = 24.sp, fontWeight = FontWeight.Black, color = DBlue)
                    Text("INSTRUCTOR", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Spacer(modifier = Modifier.height(32.dp))
                    AdminDrawerMenuButton("DASHBOARD", Icons.Outlined.Dashboard, DText, DBlue) { scope.launch { drawerState.close() } }
                    Spacer(modifier = Modifier.weight(1f))
                    AdminDrawerMenuButton("LOGOUT", Icons.Outlined.Logout, Color.Red, Color.Red, Color.Red.copy(0.2f)) {
                        showLogoutDialog = true; scope.launch { drawerState.close() }
                    }
                }
            }
        }
    ) {
        DuoAdminScreen(adminId = adminId, onOpenDrawer = { scope.launch { drawerState.open() } }, onShowAddDialog = { showAddDialog = true })
    }

    if (showAddDialog) DuoCreateSubjectDialog(adminId, { showAddDialog = false }, {})
    if (showLogoutDialog) DuoAdminLogoutDialog({ showLogoutDialog = false }, {
        context.startActivity(Intent(context, LandingActivity::class.java)); (context as? ComponentActivity)?.finish()
    })
}

@Composable
fun AdminDrawerMenuButton(text: String, icon: ImageVector, textColor: Color, iconColor: Color, borderColor: Color = DGray, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().height(56.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp), border = BorderStroke(2.dp, borderColor), color = Color.Transparent
    ) {
        Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = iconColor)
            Spacer(modifier = Modifier.width(16.dp))
            Text(text, fontWeight = FontWeight.Bold, color = textColor, fontSize = 15.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuoAdminScreen(adminId: String, onOpenDrawer: () -> Unit, onShowAddDialog: () -> Unit) {
    val context = LocalContext.current
    var subjects by remember { mutableStateOf(listOf<AdminSubject>()) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    LaunchedEffect(Unit) {
        val db = FirebaseDatabase.getInstance().getReference("admins").child(adminId).child("subjects")
        db.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val list = mutableListOf<AdminSubject>()
                for (snap in snapshot.children) {
                    list.add(AdminSubject(snap.child("code").value.toString(), snap.key ?: "", adminId, snap.child("color").value?.toString() ?: "#1CB0F6", snap.child("description").value?.toString() ?: ""))
                }
                subjects = list
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
        })
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection).statusBarsPadding(), containerColor = DWhite,
        topBar = {
            LargeTopAppBar(
                title = { Text("Dashboard", fontWeight = FontWeight.Black, fontSize = 32.sp) },
                navigationIcon = { IconButton(onClick = onOpenDrawer) { Icon(Icons.Default.Menu, null, tint = DGrayShadow, modifier = Modifier.size(28.dp)) } },
                colors = TopAppBarDefaults.largeTopAppBarColors(containerColor = DWhite, scrolledContainerColor = DWhite, titleContentColor = DBlue, navigationIconContentColor = DGrayShadow),
                scrollBehavior = scrollBehavior
            )
        },
        floatingActionButton = { DuoFAB(onClick = onShowAddDialog) }
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item { Spacer(modifier = Modifier.height(8.dp)); Text("MANAGE COURSES", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = Color.Gray) }
            items(subjects) { subject ->
                DuoAdminSubjectCard(subject) {
                    val intent = Intent(context, ActivityAdminClassroom::class.java).apply {
                        putExtra("subjectCode", subject.code)
                        putExtra("subjectColor", subject.colorHex)
                    }
                    context.startActivity(intent)
                }
            }
            item { Spacer(modifier = Modifier.height(100.dp)) }
        }
    }
}

@Composable
fun DuoAdminSubjectCard(subject: AdminSubject, onClick: () -> Unit) {
    val cardColor = try { Color(android.graphics.Color.parseColor(subject.colorHex)) } catch(e: Exception) { DBlue }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val offset = if (isPressed) 4.dp else 0.dp

    Box(modifier = Modifier.fillMaxWidth().height(100.dp).clickable(interactionSource = interactionSource, indication = null, onClick = onClick), contentAlignment = Alignment.TopCenter) {
        Surface(modifier = Modifier.fillMaxSize().padding(top = 4.dp), color = DGrayShadow, shape = RoundedCornerShape(20.dp)) {}
        Surface(
            modifier = Modifier.fillMaxWidth().height(96.dp).offset(y = offset).border(2.dp, DGray, RoundedCornerShape(20.dp)),
            color = DWhite, shape = RoundedCornerShape(20.dp)
        ) {
            Row(modifier = Modifier.padding(horizontal = 20.dp).fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(cardColor), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Class, null, tint = DWhite, modifier = Modifier.size(24.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(subject.code, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DText)
                    Text(subject.description.ifEmpty { "Manage" }, fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                }
                Icon(Icons.Rounded.ArrowForwardIos, "Go", tint = DGrayShadow, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun ColorPickerRow(selectedHex: String, onSelect: (String) -> Unit) {
    val colors = listOf(Color(0xFF1CB0F6), Color(0xFF58CC02), Color(0xFFFFC800), Color(0xFFFF4B4B), Color(0xFFCE82FF), Color(0xFFFF9600), Color(0xFF00CD9C), Color(0xFFFA68C5), Color(0xFF4B4B4B))
    Column {
        Text("Theme Color", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(colors) { color ->
                val hex = String.format("#%06X", (0xFFFFFF and color.toArgb()))
                val isSelected = selectedHex.equals(hex, ignoreCase = true) || (selectedHex.isEmpty() && color == colors[0])
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(44.dp).clip(CircleShape).background(color).clickable { onSelect(hex) }.then(if (isSelected) Modifier.border(3.dp, DWhite, CircleShape).border(5.dp, DGrayShadow, CircleShape) else Modifier)) {
                    if (isSelected) Icon(Icons.Default.Check, null, tint = DWhite, modifier = Modifier.size(24.dp))
                }
            }
        }
    }
}

@Composable
fun DuoCreateSubjectDialog(adminId: String, onDismiss: () -> Unit, onSubjectCreated: () -> Unit) {
    var code by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var color by remember { mutableStateOf("#1CB0F6") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Create Course", fontWeight = FontWeight.Black, color = DText) },
        text = { Column(verticalArrangement = Arrangement.spacedBy(16.dp)) { DuoTextField(value = code, onValueChange = { code = it }, placeholder = "Course Code"); DuoTextField(value = desc, onValueChange = { desc = it }, placeholder = "Description"); ColorPickerRow(selectedHex = color, onSelect = { color = it }) } },
        confirmButton = { Button(onClick = { if (code.isNotEmpty()) { val db = FirebaseDatabase.getInstance().getReference("admins").child(adminId).child("subjects"); val key = db.push().key; if (key != null) db.child(key).setValue(mapOf("code" to code, "description" to desc, "color" to color)).addOnSuccessListener { onSubjectCreated(); onDismiss() } } }, colors = ButtonDefaults.buttonColors(containerColor = DBlue), shape = RoundedCornerShape(12.dp)) { Text("CREATE", fontWeight = FontWeight.Black) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL", fontWeight = FontWeight.Bold, color = Color.Gray) } }, containerColor = DWhite, shape = RoundedCornerShape(20.dp)
    )
}

@Composable
fun DuoAdminLogoutDialog(onDismiss: () -> Unit, onConfirmLogout: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Log out?", fontWeight = FontWeight.Black, color = DText) }, confirmButton = { DuoButton("CONFIRM", DBlue, DBlueShadow, DWhite, onClick = onConfirmLogout) }, dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL", color = Color.Gray) } }, containerColor = DWhite, shape = RoundedCornerShape(20.dp))
}