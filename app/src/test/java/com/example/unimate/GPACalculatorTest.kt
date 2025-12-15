package com.example.unimate

import org.junit.Assert.assertEquals
import org.junit.Test

class GPACalculatorTest {

    @Test
    fun calculateGPA_returnsCorrectAverage() {

        val courses = listOf(
            Course(name = "Math", professor = "Ali", priority = "High"),
            Course(name = "History", professor = "Sara", priority = "Medium"),
            Course(name = "Physics", professor = "John", priority = "Low")
        )


        val result = GPACalculator.calculateGPA(courses)


        assertEquals(3.0, result, 0.01)
    }

    @Test
    fun calculateGPA_emptyList_returnsZero() {

        val courses = emptyList<Course>()
        val result = GPACalculator.calculateGPA(courses)


        assertEquals(0.0, result, 0.0)
    }
}