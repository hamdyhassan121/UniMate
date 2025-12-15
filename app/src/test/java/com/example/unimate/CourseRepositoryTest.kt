package com.example.unimate

import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.never

class CourseRepositoryTest {

    private val mockDao = mock(CourseDao::class.java)


    private val repository = CourseRepository(mockDao)

    @Test
    fun `addCourse calls insert when name is valid`() = runBlocking {

        val validCourse = Course(name = "Java", professor = "Dr. Ali", priority = "High")


        repository.addCourse(validCourse)

        verify(mockDao).insert(validCourse)
    }

    @Test
    fun `addCourse DOES NOT call insert when name is empty`() = runBlocking {

        val invalidCourse = Course(name = "", professor = "Dr. Ali", priority = "High")

        repository.addCourse(invalidCourse)


        verify(mockDao, never()).insert(invalidCourse)
    }
}