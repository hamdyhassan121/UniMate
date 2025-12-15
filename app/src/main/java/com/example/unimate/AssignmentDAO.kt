package com.example.unimate

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.unimate.Assignment
import androidx.room.Delete


@Dao
interface AssignmentDao {
    @Insert
    suspend fun insert(assignment: Assignment)

    @Update
    suspend fun update(assignment: Assignment)

    @Query("SELECT * FROM assignments WHERE courseId = :courseId")
    suspend fun getAssignmentsForCourse(courseId: Int): List<Assignment>
    @Delete
    suspend fun delete(assignment: Assignment)

    @Query("SELECT COUNT(*) FROM assignments WHERE isCompleted = 0")
    suspend fun getPendingAssignmentsCount(): Int
}