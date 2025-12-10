package com.example.myapplication2

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class NoteActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(android.graphics.Color.WHITE, android.graphics.Color.WHITE))
        setContent { DuoNoteScreen(onBack = { finish() }) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuoNoteScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var notes by remember { mutableStateOf(listOf<String>()) }
    var showDialog by remember { mutableStateOf(false) }
    val user = FirebaseAuth.getInstance().currentUser

    LaunchedEffect(Unit) {
        if (user != null) {
            val db = FirebaseDatabase.getInstance().getReference("Notes").child(user.uid)
            db.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<String>()
                    for (snap in snapshot.children) {
                        val note = snap.value.toString()
                        if (note.isNotBlank()) list.add(note)
                    }
                    notes = list.reversed()
                }
                override fun onCancelled(error: DatabaseError) {}
            })
        }
    }

    Scaffold(
        containerColor = DWhite,
        modifier = Modifier.statusBarsPadding(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("My Notes", fontWeight = FontWeight.Black, fontSize = 24.sp, color = DText) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = DGrayShadow, modifier = Modifier.size(32.dp)) } },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = DWhite)
            )
        },
        floatingActionButton = { DuoFAB(onClick = { showDialog = true }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
            if (notes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.Description, null, tint = DGray, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No notes yet", color = Color.Gray, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            } else {
                LazyVerticalStaggeredGrid(columns = StaggeredGridCells.Fixed(2), verticalItemSpacing = 16.dp, horizontalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(bottom = 100.dp, top = 16.dp)) {
                    items(notes) { note -> DuoNoteCard(note) }
                }
            }
        }
    }

    if (showDialog) {
        DuoAddNoteDialog(onDismiss = { showDialog = false }, onSave = { noteText ->
            if (noteText.isNotBlank() && user != null) {
                val db = FirebaseDatabase.getInstance().getReference("Notes").child(user.uid)
                val key = db.push().key
                if (key != null) { db.child(key).setValue(noteText); Toast.makeText(context, "Note Added!", Toast.LENGTH_SHORT).show() }
                showDialog = false
            }
        })
    }
}

@Composable
fun DuoNoteCard(note: String) {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Surface(modifier = Modifier.matchParentSize().padding(top = 4.dp), color = DGrayShadow, shape = RoundedCornerShape(16.dp)) {}
        Surface(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp).border(2.dp, DGray, RoundedCornerShape(16.dp)), color = DWhite, shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = note, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = DText, lineHeight = 24.sp)
            }
        }
    }
}

@Composable
fun DuoAddNoteDialog(onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("New Note", fontWeight = FontWeight.Black, color = DText) },
        text = { Column { DuoTextField(value = text, onValueChange = { text = it }, placeholder = "Write something...", modifier = Modifier.fillMaxWidth().height(150.dp)) } },
        confirmButton = { Button(onClick = { onSave(text) }, colors = ButtonDefaults.buttonColors(containerColor = DBlue), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("SAVE NOTE", fontWeight = FontWeight.Black) } },
        dismissButton = { TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("CANCEL", fontWeight = FontWeight.Bold, color = Color.Gray) } }, containerColor = DWhite, shape = RoundedCornerShape(20.dp))
}