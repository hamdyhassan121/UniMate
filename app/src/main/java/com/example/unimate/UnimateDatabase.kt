package com.example.unimate

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Course::class, Assignment::class], version = 1)
abstract class UniMateDatabase : RoomDatabase() {
    abstract fun courseDao(): CourseDao
    abstract fun assignmentDao(): AssignmentDao
    companion object {
        @Volatile
        private var INSTANCE: UniMateDatabase? = null

        fun getDatabase(context: Context): UniMateDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    UniMateDatabase::class.java,
                    "unimate_pro_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}