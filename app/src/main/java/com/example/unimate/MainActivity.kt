package com.example.unimate

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var db: UniMateDatabase
    private lateinit var adapter: CourseAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var layoutEmptyState: LinearLayout
    private lateinit var tvSummary: TextView
    private lateinit var fabAdd: FloatingActionButton

    // Firebase instance
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()
        val user = auth.currentUser

        // 1. Set Welcome Message using Firebase Email
        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        val email = user?.email ?: "Student"
        tvWelcome.text = "Hello, $email! 👋"

        // 2. LOGOUT LOGIC
        val btnLogout = findViewById<ImageView>(R.id.btnLogout)
        btnLogout.setOnClickListener {
            auth.signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        db = UniMateDatabase.getDatabase(this)
        recyclerView = findViewById(R.id.recyclerView)
        layoutEmptyState = findViewById(R.id.layoutEmptyState)
        tvSummary = findViewById(R.id.tvSummary)
        fabAdd = findViewById(R.id.fabAdd)

        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = CourseAdapter(
            emptyList(),
            onCourseClick = { selectedCourse ->
                val intent = Intent(this, CourseDetailActivity::class.java)
                intent.putExtra("course_id", selectedCourse.id)
                startActivity(intent)
            },
            onCourseLongClick = { courseToDelete ->
                showDeleteDialog(courseToDelete)
            }
        )
        recyclerView.adapter = adapter

        loadCourses()

        fabAdd.setOnClickListener { showAddCourseDialog() }
    }

    private fun showAddCourseDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_course, null)
        val etName = dialogView.findViewById<EditText>(R.id.etCourseNameInput)
        val etProf = dialogView.findViewById<EditText>(R.id.etProfessorInput)
        val radioGroup = dialogView.findViewById<RadioGroup>(R.id.radioGroupPriority)

        AlertDialog.Builder(this)
            .setTitle("Add New Course")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val name = etName.text.toString()
                val professor = etProf.text.toString()
                val selectedId = radioGroup.checkedRadioButtonId
                val priority = when (selectedId) {
                    R.id.rbHigh -> "High"
                    R.id.rbMedium -> "Medium"
                    else -> "Low"
                }

                if (name.isNotEmpty() && professor.isNotEmpty()) {
                    saveCourseToDatabase(name, professor, priority)
                } else {
                    Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun saveCourseToDatabase(name: String, professor: String, priority: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            val newCourse = Course(name = name, professor = professor, priority = priority)
            db.courseDao().insert(newCourse)
            loadCourses()
        }
    }

    private fun showDeleteDialog(course: Course) {
        AlertDialog.Builder(this)
            .setTitle("Delete Course?")
            .setMessage("Delete ${course.name}?")
            .setPositiveButton("Yes") { _, _ ->
                lifecycleScope.launch(Dispatchers.IO) {
                    db.courseDao().delete(course)
                    loadCourses()
                }
                Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun loadCourses() {
        lifecycleScope.launch(Dispatchers.IO) {
            val courses = db.courseDao().getAllCourses()
            val itemsWithProgress = courses.map { course ->
                val assignments = db.assignmentDao().getAssignmentsForCourse(course.id)
                val total = assignments.size
                val completed = assignments.count { it.isCompleted }
                val percentage = if (total > 0) (completed * 100 / total) else 0
                CourseItem(course, percentage)
            }

            withContext(Dispatchers.Main) {
                adapter.updateList(itemsWithProgress)
                tvSummary.text = "You have ${courses.size} active courses."

                if (courses.isEmpty()) {
                    recyclerView.visibility = View.GONE
                    layoutEmptyState.visibility = View.VISIBLE
                } else {
                    recyclerView.visibility = View.VISIBLE
                    layoutEmptyState.visibility = View.GONE
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadCourses()
    }
}