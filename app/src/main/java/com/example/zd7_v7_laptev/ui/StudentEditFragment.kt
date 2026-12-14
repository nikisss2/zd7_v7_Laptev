package com.example.zd7_v7_laptev.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.zd7_v7_laptev.R
import com.example.zd7_v7_laptev.data.CollegeDatabase
import com.example.zd7_v7_laptev.data.StudentEntity
import com.squareup.picasso.Picasso
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

class StudentEditFragment : Fragment() {

    private var editId: Int = -1
    private var selectedDate: String = "15.05.2007"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_student_edit, container, false)

    //добавление и редактирование студента
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        editId = arguments?.getInt("studentId", -1) ?: -1

        val tvNum = view.findViewById<TextView>(R.id.tvStudentNumber)
        val ivPhoto = view.findViewById<ImageView>(R.id.ivEditPhoto)
        val etPhotoUrl = view.findViewById<EditText>(R.id.etPhotoUrl)
        val btnLoadApi = view.findViewById<Button>(R.id.btnLoadApiPhoto)
        val etName = view.findViewById<EditText>(R.id.etFullName)
        val etGroup = view.findViewById<EditText>(R.id.etGroupName)
        val etCourse = view.findViewById<EditText>(R.id.etCourse)
        val btnDate = view.findViewById<Button>(R.id.btnBirthDate)
        val spMain = view.findViewById<Spinner>(R.id.spMainSpec)
        val cbBudget = view.findViewById<CheckBox>(R.id.cbBudget)
        val spExtra = view.findViewById<Spinner>(R.id.spExtraSpec)
        val cbExtraBudget = view.findViewById<CheckBox>(R.id.cbExtraBudget)
        val btnSave = view.findViewById<Button>(R.id.btnSaveStudent)

        val specs = resources.getStringArray(R.array.specialties_list).toList()
        val extraSpecs = listOf("Нет") + specs

        spMain.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, specs).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        spExtra.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, extraSpecs).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        val dao = CollegeDatabase.get(requireContext()).collegeDao()
        viewLifecycleOwner.lifecycleScope.launch {
            if (editId > 0) {
                val st = dao.getStudentById(editId)
                if (st != null) {
                    tvNum.text = "Студент №${st.studentId}"
                    etName.setText(st.fullName)
                    etGroup.setText(st.groupName)
                    etCourse.setText(st.course.toString())
                    etPhotoUrl.setText(st.photoUrl)
                    selectedDate = st.birthDate
                    btnDate.text = "Дата: $selectedDate"
                    cbBudget.isChecked = st.isBudget
                    spMain.setSelection(specs.indexOf(st.specialtyCode).coerceAtLeast(0))
                    val extraIdx = extraSpecs.indexOf(st.extraSpecialtyCode)
                    spExtra.setSelection(if (extraIdx >= 0) extraIdx else 0)
                    loadPreview(st.photoUrl, ivPhoto)
                }
            } else {
                val nextId = dao.getMaxStudentId() + 1
                tvNum.text = "Студент №$nextId"
                btnDate.text = "Дата: $selectedDate"
            }
        }

        btnLoadApi.setOnClickListener {
            fetchPhotoFromApi(etPhotoUrl, ivPhoto)
        }

        btnDate.setOnClickListener {
            showRestrictedDatePicker(btnDate)
        }

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val group = etGroup.text.toString().trim()
            val course = etCourse.text.toString().toIntOrNull() ?: 1
            val url = etPhotoUrl.text.toString().trim()
            val mainSpec = spMain.selectedItem.toString()
            val extraRaw = spExtra.selectedItem.toString()
            val extraSpec = if (extraRaw == "Нет") "" else extraRaw

            if (name.isEmpty() || group.isEmpty()) {
                Toast.makeText(requireContext(), "Заполните ФИО и группу", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (cbBudget.isChecked && extraSpec.isNotEmpty() && cbExtraBudget.isChecked) {
                Toast.makeText(
                    requireContext(),
                    "Только 1 специальность может быть бюджетной!",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            val student = StudentEntity(
                studentId = if (editId > 0) editId else 0,
                fullName = name,
                photoUrl = url,
                groupName = group,
                course = course.coerceIn(1, 4),
                specialtyCode = mainSpec,
                extraSpecialtyCode = extraSpec,
                birthDate = selectedDate,
                isBudget = cbBudget.isChecked
            )

            viewLifecycleOwner.lifecycleScope.launch {
                if (editId > 0) dao.updateStudent(student) else dao.insertStudent(student)
                Toast.makeText(requireContext(), "Сохранено в базу", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }
    }

    //загрузка фото через api и picasso
    private fun fetchPhotoFromApi(etUrl: EditText, iv: ImageView) {
        val queue = Volley.newRequestQueue(requireContext())
        val req = StringRequest(
            Request.Method.GET,
            "https://randomuser.me/api/?inc=picture",
            { resp ->
                try {
                    val obj = JSONObject(resp)
                    val url = obj.getJSONArray("results")
                        .getJSONObject(0)
                        .getJSONObject("picture")
                        .getString("large")
                    etUrl.setText(url)
                    loadPreview(url, iv)
                } catch (_: Exception) {
                    Toast.makeText(requireContext(), "Ошибка разбора фото API", Toast.LENGTH_SHORT).show()
                }
            },
            {
                Toast.makeText(requireContext(), "Нет сети для загрузки фото", Toast.LENGTH_SHORT).show()
            }
        )
        queue.add(req)
    }

    private fun loadPreview(url: String, iv: ImageView) {
        if (url.isNotBlank()) {
            Picasso.get()
                .load(url)
                .placeholder(R.drawable.ic_student_placeholder)
                .error(R.drawable.ic_student_placeholder)
                .into(iv)
        }
    }

    //выбор даты рождения с ограничением возраста
    private fun showRestrictedDatePicker(btnDate: Button) {
        val minCal = Calendar.getInstance().apply { add(Calendar.YEAR, -60) }
        val maxCal = Calendar.getInstance().apply { add(Calendar.YEAR, -15) }
        val dlg = DatePickerDialog(
            requireContext(),
            { _, y, m, d ->
                selectedDate = String.format(Locale.US, "%02d.%02d.%04d", d, m + 1, y)
                btnDate.text = "Дата: $selectedDate"
            },
            2007, 4, 15
        )
        dlg.datePicker.minDate = minCal.timeInMillis
        dlg.datePicker.maxDate = maxCal.timeInMillis
        dlg.show()
    }
}
