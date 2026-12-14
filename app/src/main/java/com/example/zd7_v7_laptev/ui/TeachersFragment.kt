package com.example.zd7_v7_laptev.ui

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.zd7_v7_laptev.MainActivity
import com.example.zd7_v7_laptev.R
import com.example.zd7_v7_laptev.data.CollegeDatabase
import com.example.zd7_v7_laptev.data.TeacherEntity
import kotlinx.coroutines.launch

class TeachersFragment : Fragment() {

    private lateinit var adapter: TeacherAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_teachers, container, false)

    //список преподавателей и нагрузка
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val btnAdd = view.findViewById<Button>(R.id.btnAddTeacher)
        val rv = view.findViewById<RecyclerView>(R.id.rvTeachers)

        val role = (activity as? MainActivity)?.getCurrentRole() ?: "Студент"
        val canEdit = role == "Приемная комиссия"
        btnAdd.visibility = if (canEdit) View.VISIBLE else View.GONE

        adapter = TeacherAdapter(
            items = emptyList(),
            canEdit = canEdit,
            onEdit = { t -> showTeacherDialog(t) },
            onDelete = { t ->
                viewLifecycleOwner.lifecycleScope.launch {
                    CollegeDatabase.get(requireContext()).collegeDao().deleteTeacher(t)
                    loadTeachers()
                }
            }
        )
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        btnAdd.setOnClickListener { showTeacherDialog(null) }
        loadTeachers()
    }

    private fun loadTeachers() {
        viewLifecycleOwner.lifecycleScope.launch {
            val list = CollegeDatabase.get(requireContext()).collegeDao().getAllTeachers()
            adapter.update(list)
        }
    }

    //окно добавления или правки преподавателя
    private fun showTeacherDialog(existing: TeacherEntity?) {
        val box = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 20, 36, 10)
        }
        val etName = EditText(requireContext()).apply {
            hint = "ФИО"
            setTextColor(Color.BLACK)
            setHintTextColor(Color.BLACK)
        }
        val etSpecs = EditText(requireContext()).apply {
            hint = "Специальности"
            setTextColor(Color.BLACK)
            setHintTextColor(Color.BLACK)
        }
        val etHours = EditText(requireContext()).apply {
            hint = "Часы в год"
            inputType = InputType.TYPE_CLASS_NUMBER
            setTextColor(Color.BLACK)
            setHintTextColor(Color.BLACK)
        }
        val etSalary = EditText(requireContext()).apply {
            hint = "Оклад"
            inputType = InputType.TYPE_CLASS_NUMBER
            setTextColor(Color.BLACK)
            setHintTextColor(Color.BLACK)
        }
        val etPhotoUrl = EditText(requireContext()).apply {
            hint = "URL фото"
            inputType = InputType.TYPE_TEXT_VARIATION_URI
            setTextColor(Color.BLACK)
            setHintTextColor(Color.BLACK)
        }

        if (existing != null) {
            etName.setText(existing.fullName)
            etSpecs.setText(existing.specialties)
            etHours.setText(existing.hoursPerYear.toString())
            etSalary.setText(existing.baseSalary.toString())
            etPhotoUrl.setText(existing.photoUrl)
        }

        box.addView(etName)
        box.addView(etSpecs)
        box.addView(etHours)
        box.addView(etSalary)
        box.addView(etPhotoUrl)

        AlertDialog.Builder(requireContext())
            .setTitle(if (existing == null) "Преподаватель" else "Редактировать")
            .setView(box)
            .setPositiveButton("Сохранить") { _, _ ->
                val name = etName.text.toString().trim()
                val specs = etSpecs.text.toString().trim().ifEmpty { "09.02.07" }
                val hours = etHours.text.toString().toIntOrNull() ?: 720
                val salary = etSalary.text.toString().toIntOrNull() ?: 45000
                val photoUrl = etPhotoUrl.text.toString().trim()
                if (name.isEmpty()) return@setPositiveButton

                val bonus = if (hours > 1440) (hours - 1440) * 500 else 0
                if (bonus > 0) {
                    Toast.makeText(
                        requireContext(),
                        "Нагрузка > 1440 ч! Премия +${bonus}₽",
                        Toast.LENGTH_LONG
                    ).show()
                }

                val item = TeacherEntity(
                    teacherId = existing?.teacherId ?: 0,
                    fullName = name,
                    specialties = specs,
                    hoursPerYear = hours,
                    baseSalary = salary,
                    bonus = bonus,
                    photoUrl = photoUrl
                )
                viewLifecycleOwner.lifecycleScope.launch {
                    val dao = CollegeDatabase.get(requireContext()).collegeDao()
                    if (existing == null) dao.insertTeacher(item) else dao.updateTeacher(item)
                    loadTeachers()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}
