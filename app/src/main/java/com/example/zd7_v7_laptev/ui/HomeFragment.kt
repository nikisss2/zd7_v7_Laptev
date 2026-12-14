package com.example.zd7_v7_laptev.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.constraintlayout.helper.widget.Carousel
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.zd7_v7_laptev.MainActivity
import com.example.zd7_v7_laptev.R
import com.example.zd7_v7_laptev.data.CollegeDatabase
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private lateinit var adapter: StudentAdapter
    private val carouselTitles = listOf("Студенты", "Специальности", "Преподаватели")
    private var currentCarouselIndex = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_home, container, false)

    //карусель разделов и поиск
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val tvRole = view.findViewById<TextView>(R.id.tvActiveRole)
        val carousel = view.findViewById<Carousel>(R.id.carousel)
        val cardCenter = view.findViewById<TextView>(R.id.carouselCard1)
        val etSearch = view.findViewById<EditText>(R.id.etSearch)
        val btnSearch = view.findViewById<Button>(R.id.btnSearch)
        val tvSearchInfo = view.findViewById<TextView>(R.id.tvSearchInfo)
        val rvHome = view.findViewById<RecyclerView>(R.id.rvHomeStudents)

        val role = (activity as? MainActivity)?.getCurrentRole() ?: "Студент"
        tvRole.text = "Роль: $role"
        val canEdit = role == "Приемная комиссия"

        carousel.setAdapter(object : Carousel.Adapter {
            override fun count(): Int = carouselTitles.size
            override fun populate(v: View, index: Int) {
                (v as? TextView)?.text = carouselTitles[index]
            }
            override fun onNewItem(index: Int) {
                currentCarouselIndex = index
            }
        })

        cardCenter.setOnClickListener {
            when (currentCarouselIndex) {
                2 -> findNavController().navigate(R.id.action_home_to_teachers)
                else -> findNavController().navigate(R.id.action_home_to_students)
            }
        }

        adapter = StudentAdapter(
            items = emptyList(),
            canEdit = canEdit,
            onEdit = { s ->
                val b = Bundle().apply { putInt("studentId", s.studentId) }
                findNavController().navigate(R.id.action_home_to_edit, b)
            },
            onDelete = { s ->
                lifecycleScope.launch {
                    CollegeDatabase.get(requireContext()).collegeDao().deleteStudent(s)
                    loadStudents(etSearch.text.toString().trim(), tvSearchInfo)
                }
            }
        )
        rvHome.layoutManager = LinearLayoutManager(requireContext())
        rvHome.adapter = adapter

        btnSearch.setOnClickListener {
            loadStudents(etSearch.text.toString().trim(), tvSearchInfo)
        }

        loadStudents("", tvSearchInfo)
    }

    //поиск по группе или фио
    private fun loadStudents(query: String, infoView: TextView) {
        val dao = CollegeDatabase.get(requireContext()).collegeDao()
        viewLifecycleOwner.lifecycleScope.launch {
            val list = if (query.isEmpty()) dao.getAllStudents() else dao.searchStudents(query)
            adapter.update(list)
            infoView.text = if (query.isEmpty()) {
                "Студентов: ${list.size}"
            } else {
                "Найдено: ${list.size}"
            }
        }
    }
}
