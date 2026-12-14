package com.example.zd7_v7_laptev.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.zd7_v7_laptev.MainActivity
import com.example.zd7_v7_laptev.R
import com.example.zd7_v7_laptev.data.CollegeDatabase
import kotlinx.coroutines.launch

class StudentsFragment : Fragment() {

    private lateinit var adapter: StudentAdapter
    private lateinit var spGroup: Spinner
    private lateinit var tvSummary: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_students, container, false)

    //список студентов и группировки
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val btnAll = view.findViewById<Button>(R.id.btnShowAll)
        val btnGroup = view.findViewById<Button>(R.id.btnByGroup)
        val btnSpec = view.findViewById<Button>(R.id.btnBySpec)
        val btnAdd = view.findViewById<Button>(R.id.btnAddStudent)
        spGroup = view.findViewById(R.id.spGroupFilter)
        tvSummary = view.findViewById(R.id.tvSpecSummary)
        val rv = view.findViewById<RecyclerView>(R.id.rvStudents)

        val role = (activity as? MainActivity)?.getCurrentRole() ?: "Студент"
        val canEdit = role == "Приемная комиссия"
        btnAdd.visibility = if (canEdit) View.VISIBLE else View.GONE

        adapter = StudentAdapter(
            items = emptyList(),
            canEdit = canEdit,
            onEdit = { s ->
                val b = Bundle().apply { putInt("studentId", s.studentId) }
                findNavController().navigate(R.id.action_students_to_edit, b)
            },
            onDelete = { s ->
                viewLifecycleOwner.lifecycleScope.launch {
                    CollegeDatabase.get(requireContext()).collegeDao().deleteStudent(s)
                    showAll()
                }
            }
        )
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        btnAdd.setOnClickListener {
            findNavController().navigate(R.id.action_students_to_edit)
        }

        btnAll.setOnClickListener { showAll() }
        btnGroup.setOnClickListener { showByGroup() }
        btnSpec.setOnClickListener { showBySpecialty() }

        showAll()
    }

    //вывод всех студентов
    private fun showAll() {
        spGroup.visibility = View.GONE
        tvSummary.visibility = View.GONE
        viewLifecycleOwner.lifecycleScope.launch {
            val list = CollegeDatabase.get(requireContext()).collegeDao().getAllStudents()
            adapter.update(list)
        }
    }

    //группировка по наименованию группы
    private fun showByGroup() {
        tvSummary.visibility = View.GONE
        spGroup.visibility = View.VISIBLE
        val dao = CollegeDatabase.get(requireContext()).collegeDao()
        viewLifecycleOwner.lifecycleScope.launch {
            val groups = dao.getGroupNames()
            if (groups.isEmpty()) return@launch
            val spAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, groups)
            spAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spGroup.adapter = spAdapter
            spGroup.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                    val selected = groups[pos]
                    viewLifecycleOwner.lifecycleScope.launch {
                        adapter.update(dao.getStudentsByGroup(selected))
                    }
                }
                override fun onNothingSelected(p: AdapterView<*>?) {}
            }
        }
    }

    //группировка по специальности с количеством
    private fun showBySpecialty() {
        spGroup.visibility = View.GONE
        tvSummary.visibility = View.VISIBLE
        val dao = CollegeDatabase.get(requireContext()).collegeDao()
        viewLifecycleOwner.lifecycleScope.launch {
            val students = dao.getAllStudents()
            val specs = dao.getAllSpecialties()
            val counts = mutableMapOf<String, Int>()
            for (s in students) {
                counts[s.specialtyCode] = (counts[s.specialtyCode] ?: 0) + 1
                if (s.extraSpecialtyCode.isNotBlank() && s.extraSpecialtyCode != s.specialtyCode) {
                    counts[s.extraSpecialtyCode] = (counts[s.extraSpecialtyCode] ?: 0) + 1
                }
            }
            val sb = StringBuilder("Количество студентов на специальностях:\n")
            for (sp in specs) {
                sb.append("• ${sp.code} (${sp.name}): ${counts[sp.code] ?: 0} чел.\n")
            }
            tvSummary.text = sb.toString().trim()
            adapter.update(students)
        }
    }
}
