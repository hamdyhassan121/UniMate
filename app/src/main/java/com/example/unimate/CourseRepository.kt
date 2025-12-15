package com.example.unimate

class CourseRepository(private val courseDao: CourseDao) {

    suspend fun addCourse(course: Course) {

        if (course.name.isNotBlank()) {
            courseDao.insert(course)
        }
    }
}