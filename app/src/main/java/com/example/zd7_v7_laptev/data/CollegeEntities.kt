package com.example.zd7_v7_laptev.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "specialties")
data class SpecialtyEntity(
    @PrimaryKey val code: String,
    val name: String
)

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val studentId: Int = 0,
    val fullName: String,
    val photoUrl: String,
    val groupName: String,
    val course: Int,
    val specialtyCode: String,
    val extraSpecialtyCode: String,
    val birthDate: String,
    val isBudget: Boolean
)

@Entity(tableName = "teachers")
data class TeacherEntity(
    @PrimaryKey(autoGenerate = true) val teacherId: Int = 0,
    val fullName: String,
    val specialties: String,
    val hoursPerYear: Int,
    val baseSalary: Int,
    val bonus: Int,
    val photoUrl: String
)
