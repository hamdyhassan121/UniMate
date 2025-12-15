package com.example.unimate

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.unimate.Assignment
import com.example.unimate.Course
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CourseDetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val courseId = intent.getIntExtra("course_id", -1)
        val db = UniMateDatabase.getDatabase(this)

        setContent {
            CourseDetailScreen(courseId, db)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseDetailScreen(courseId: Int, db: UniMateDatabase) {
    val context = LocalContext.current
    val activity = (context as? Activity)
    val scope = rememberCoroutineScope()
    var course by remember { mutableStateOf<Course?>(null) }
    var assignments by remember { mutableStateOf(listOf<Assignment>()) }
    var showDialog by remember { mutableStateOf(false) }
    var newAssignmentTitle by remember { mutableStateOf("") }
    LaunchedEffect(courseId) {
        withContext(Dispatchers.IO) {
            course = db.courseDao().getCourseById(courseId)
            assignments = db.assignmentDao().getAssignmentsForCourse(courseId)
        }
    }

    fun addAssignment() {
        if (newAssignmentTitle.isNotEmpty()) {
            scope.launch(Dispatchers.IO) {
                val newAssign = Assignment(title = newAssignmentTitle, courseId = courseId)
                db.assignmentDao().insert(newAssign)
                assignments = db.assignmentDao().getAssignmentsForCourse(courseId)
            }
            newAssignmentTitle = newAssignmentTitle.trim()
            showDialog = false
            Toast.makeText(context, "Added!", Toast.LENGTH_SHORT).show()
        }
    }

    fun toggleAssignment(assignment: Assignment) {
        scope.launch(Dispatchers.IO) {
            val updated = assignment.copy(isCompleted = !assignment.isCompleted)
            db.assignmentDao().update(updated)
            assignments = db.assignmentDao().getAssignmentsForCourse(courseId)
        }
    }

    fun deleteAssignment(assignment: Assignment) {
        scope.launch(Dispatchers.IO) {
            db.assignmentDao().delete(assignment)
            assignments = db.assignmentDao().getAssignmentsForCourse(courseId)
        }
        Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show()
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Course Details") },
                navigationIcon = {
                    IconButton(onClick = {
                        activity?.finish()
                    }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF5F5F5)
                )
            )
        },
        floatingActionButtonPosition = FabPosition.Start,
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            if (course != null) {
                Text(text = course!!.name, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                Text(text = "Prof: ${course!!.professor}", fontSize = 18.sp, color = Color.Gray)

                Spacer(modifier = Modifier.height(20.dp))
                Divider()
                Spacer(modifier = Modifier.height(10.dp))

                Text(text = "Assignments", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }

            LazyColumn(modifier = Modifier.padding(top = 8.dp)) {
                items(assignments) { assignment ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { toggleAssignment(assignment) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (assignment.isCompleted) Color(0xFFE0E0E0) else Color.White
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = assignment.isCompleted,
                                onCheckedChange = { toggleAssignment(assignment) }
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = assignment.title,
                                fontSize = 18.sp,
                                color = Color.Black,
                                modifier = Modifier.weight(1f),
                                textDecoration = if (assignment.isCompleted) TextDecoration.LineThrough else null
                            )

                            IconButton(onClick = { deleteAssignment(assignment) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = Color.Red
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("New Assignment", color = Color.Black) },
                text = {
                    OutlinedTextField(
                        value = newAssignmentTitle,
                        onValueChange = { newAssignmentTitle = it },
                        label = { Text("Title") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            cursorColor = Color.Black
                        )
                    )
                },
                confirmButton = {
                    Button(onClick = { addAssignment() }) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}