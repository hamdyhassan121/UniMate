package com.example.unimate

object GPACalculator {

    fun calculateGPA(courses: List<Course>): Double {
        if (courses.isEmpty()) return 0.0

        var totalPoints = 0.0
        val totalCourses = courses.size

        for (course in courses) {
            val gradePoint = when (course.priority) {
                "High" -> 4.0
                "Medium" -> 3.0
                else -> 2.0
            }
            totalPoints += gradePoint
        }

        return totalPoints / totalCourses
    }
}