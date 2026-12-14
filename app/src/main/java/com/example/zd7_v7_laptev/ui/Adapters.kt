package com.example.zd7_v7_laptev.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.zd7_v7_laptev.R
import com.example.zd7_v7_laptev.data.StudentEntity
import com.example.zd7_v7_laptev.data.TeacherEntity
import com.squareup.picasso.Picasso

class StudentAdapter(
    private var items: List<StudentEntity>,
    private val canEdit: Boolean,
    private val onEdit: (StudentEntity) -> Unit,
    private val onDelete: (StudentEntity) -> Unit
) : RecyclerView.Adapter<StudentAdapter.Holder>() {

    class Holder(v: View) : RecyclerView.ViewHolder(v) {
        val ivPhoto: ImageView = v.findViewById(R.id.ivStudentPhoto)
        val tvName: TextView = v.findViewById(R.id.tvStudentName)
        val tvInfo: TextView = v.findViewById(R.id.tvStudentInfo)
        val tvExtra: TextView = v.findViewById(R.id.tvStudentExtra)
        val actions: View = v.findViewById(R.id.layoutStudentActions)
        val btnEdit: Button = v.findViewById(R.id.btnEditStudent)
        val btnDelete: Button = v.findViewById(R.id.btnDeleteStudent)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_student, parent, false)
        return Holder(v)
    }

    //вывод студента и загрузка фото picasso
    override fun onBindViewHolder(h: Holder, pos: Int) {
        val item = items[pos]
        h.tvName.text = "№${item.studentId} ${item.fullName}"
        val budgetStr = if (item.isBudget) "Бюджет" else "Внебюджет"
        val specStr = if (item.extraSpecialtyCode.isNotBlank()) {
            "${item.specialtyCode}, ${item.extraSpecialtyCode} (внебюдж.)"
        } else {
            item.specialtyCode
        }
        h.tvInfo.text = "Гр. ${item.groupName}, ${item.course} курс • $specStr"
        h.tvExtra.text = "Д.р. ${item.birthDate} • $budgetStr"

        if (item.photoUrl.isNotBlank()) {
            Picasso.get()
                .load(item.photoUrl)
                .placeholder(R.drawable.ic_student_placeholder)
                .error(R.drawable.ic_student_placeholder)
                .into(h.ivPhoto)
        } else {
            h.ivPhoto.setImageResource(R.drawable.ic_student_placeholder)
        }

        h.actions.visibility = if (canEdit) View.VISIBLE else View.GONE
        h.btnEdit.setOnClickListener { onEdit(item) }
        h.btnDelete.setOnClickListener { onDelete(item) }
    }

    override fun getItemCount(): Int = items.size

    fun update(newItems: List<StudentEntity>) {
        items = newItems
        notifyDataSetChanged()
    }
}

class TeacherAdapter(
    private var items: List<TeacherEntity>,
    private val canEdit: Boolean,
    private val onEdit: (TeacherEntity) -> Unit,
    private val onDelete: (TeacherEntity) -> Unit
) : RecyclerView.Adapter<TeacherAdapter.Holder>() {

    class Holder(v: View) : RecyclerView.ViewHolder(v) {
        val ivPhoto: ImageView = v.findViewById(R.id.ivTeacherPhoto)
        val tvName: TextView = v.findViewById(R.id.tvTeacherName)
        val tvSpec: TextView = v.findViewById(R.id.tvTeacherSpec)
        val tvLoad: TextView = v.findViewById(R.id.tvTeacherLoad)
        val actions: View = v.findViewById(R.id.layoutTeacherActions)
        val btnEdit: Button = v.findViewById(R.id.btnEditTeacher)
        val btnDelete: Button = v.findViewById(R.id.btnDeleteTeacher)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_teacher, parent, false)
        return Holder(v)
    }

    //вывод преподавателя и премии
    override fun onBindViewHolder(h: Holder, pos: Int) {
        val item = items[pos]
        h.tvName.text = item.fullName
        h.tvSpec.text = "Спец.: ${item.specialties}"
        val bonusNote = if (item.hoursPerYear > 1440) {
            " • Премия +${item.bonus}₽ (>1440 ч)"
        } else {
            " • Норма"
        }
        h.tvLoad.text = "${item.hoursPerYear} ч/год • Оклад ${item.baseSalary}₽$bonusNote"

        if (item.photoUrl.isNotBlank()) {
            Picasso.get()
                .load(item.photoUrl)
                .placeholder(R.drawable.ic_student_placeholder)
                .error(R.drawable.ic_student_placeholder)
                .into(h.ivPhoto)
        } else {
            h.ivPhoto.setImageResource(R.drawable.ic_student_placeholder)
        }

        h.actions.visibility = if (canEdit) View.VISIBLE else View.GONE
        h.btnEdit.setOnClickListener { onEdit(item) }
        h.btnDelete.setOnClickListener { onDelete(item) }
    }

    override fun getItemCount(): Int = items.size

    fun update(newItems: List<TeacherEntity>) {
        items = newItems
        notifyDataSetChanged()
    }
}
