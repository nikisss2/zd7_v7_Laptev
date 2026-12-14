package com.example.zd7_v7_laptev.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SpecialtyEntity::class, StudentEntity::class, TeacherEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CollegeDatabase : RoomDatabase() {
    abstract fun collegeDao(): CollegeDao

    companion object {
        @Volatile
        private var INSTANCE: CollegeDatabase? = null

        //подключение готовой базы из assets
        fun get(context: Context): CollegeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CollegeDatabase::class.java,
                    "college.db"
                ).createFromAsset("college.db")
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
