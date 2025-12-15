package com.example.unimate

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CourseAdapter(
    private var items: List<CourseItem> = emptyList(),
    private val onCourseClick: (Course) -> Unit,
    private val onCourseLongClick: (Course) -> Unit
) : RecyclerView.Adapter<CourseAdapter.CourseViewHolder>() {

    class CourseViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvCourseName)
        val tvProf: TextView = view.findViewById(R.id.tvProfessor)

        val priorityIndicator: View = view.findViewById(R.id.viewPriorityIndicator)

        val progressBar: ProgressBar = view.findViewById(R.id.progressBar)
        val tvProgressText: TextView = view.findViewById(R.id.tvProgressText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CourseViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_course, parent, false)
        return CourseViewHolder(view)
    }

    override fun onBindViewHolder(holder: CourseViewHolder, position: Int) {
        val item = items[position]
        val course = item.course
        val progress = item.progress

        holder.tvName.text = course.name
        holder.tvProf.text = "Prof: ${course.professor}"


        val colorCode = when (course.priority) {
            "High" -> "#F44336"
            "Medium" -> "#FF9800"
            else -> "#4CAF50"
        }

        holder.priorityIndicator.backgroundTintList = ColorStateList.valueOf(Color.parseColor(colorCode))
        holder.progressBar.progress = progress
        holder.tvProgressText.text = "$progress% Completed"

        holder.itemView.setOnClickListener { onCourseClick(course) }
        holder.itemView.setOnLongClickListener {
            onCourseLongClick(course)
            true
        }
    }

    override fun getItemCount() = items.size

    fun updateList(newItems: List<CourseItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}