package com.example.zd7_v7_laptev.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

data class SpecialtyCount(
    val specialtyCode: String,
    val total: Int
)

@Dao
interface CollegeDao {

    //получение всех студентов
    @Query("SELECT * FROM students ORDER BY studentId ASC")
    suspend fun getAllStudents(): List<StudentEntity>

    //поиск по группе или фио
    @Query("SELECT * FROM students WHERE groupName LIKE '%' || :q || '%' OR fullName LIKE '%' || :q || '%' ORDER BY studentId ASC")
    suspend fun searchStudents(q: String): List<StudentEntity>

    //студенты выбранной группы
    @Query("SELECT * FROM students WHERE groupName = :groupName ORDER BY fullName ASC")
    suspend fun getStudentsByGroup(groupName: String): List<StudentEntity>

    //уникальные названия групп
    @Query("SELECT DISTINCT groupName FROM students ORDER BY groupName ASC")
    suspend fun getGroupNames(): List<String>

    //количество студентов на специальности
    @Query("SELECT specialtyCode, COUNT(*) AS total FROM students GROUP BY specialtyCode")
    suspend fun getSpecialtyCounts(): List<SpecialtyCount>

    //поиск студента по номеру
    @Query("SELECT * FROM students WHERE studentId = :id LIMIT 1")
    suspend fun getStudentById(id: Int): StudentEntity?

    //максимальный номер студента
    @Query("SELECT IFNULL(MAX(studentId), 0) FROM students")
    suspend fun getMaxStudentId(): Int

    //добавление студента
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity)

    //обновление студента
    @Update
    suspend fun updateStudent(student: StudentEntity)

    //удаление студента
    @Delete
    suspend fun deleteStudent(student: StudentEntity)

    //получение всех преподавателей
    @Query("SELECT * FROM teachers ORDER BY teacherId ASC")
    suspend fun getAllTeachers(): List<TeacherEntity>

    //добавление преподавателя
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacher(teacher: TeacherEntity)

    //обновление преподавателя
    @Update
    suspend fun updateTeacher(teacher: TeacherEntity)

    //удаление преподавателя
    @Delete
    suspend fun deleteTeacher(teacher: TeacherEntity)

    //список специальностей
    @Query("SELECT * FROM specialties ORDER BY code ASC")
    suspend fun getAllSpecialties(): List<SpecialtyEntity>
}
