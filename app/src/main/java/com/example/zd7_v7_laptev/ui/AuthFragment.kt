package com.example.zd7_v7_laptev.ui

import android.content.Context
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.zd7_v7_laptev.R

class AuthFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_auth, container, false)

    //проверка входа и сохранение роли
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val etEmail = view.findViewById<EditText>(R.id.etEmail)
        val etLogin = view.findViewById<EditText>(R.id.etLogin)
        val etPassword = view.findViewById<EditText>(R.id.etPassword)
        val spRole = view.findViewById<Spinner>(R.id.spRole)
        val btnLogin = view.findViewById<Button>(R.id.btnLogin)

        val roleAdapter = ArrayAdapter.createFromResource(
            requireContext(),
            R.array.roles,
            android.R.layout.simple_spinner_item
        )
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spRole.adapter = roleAdapter

        val prefs = requireActivity().getSharedPreferences("college_prefs", Context.MODE_PRIVATE)
        etEmail.setText(prefs.getString("email", ""))
        etLogin.setText(prefs.getString("login", ""))

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val login = etLogin.text.toString().trim()
            val pass = etPassword.text.toString().trim()
            val role = spRole.selectedItem.toString()

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(requireContext(), "Введите корректную почту", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (login.length < 3 || pass.length < 4) {
                Toast.makeText(requireContext(), "Логин от 3, пароль от 4 символов", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val savedLogin = prefs.getString("login", null)
            val savedPass = prefs.getString("password", null)
            val savedEmail = prefs.getString("email", null)

            if (savedLogin == null || savedPass == null || savedEmail == null) {
                prefs.edit()
                    .putString("email", email)
                    .putString("login", login)
                    .putString("password", pass)
                    .putString("role", role)
                    .apply()
                findNavController().navigate(R.id.action_auth_to_home)
            } else if (email == savedEmail && login == savedLogin && pass == savedPass) {
                prefs.edit().putString("role", role).apply()
                findNavController().navigate(R.id.action_auth_to_home)
            } else {
                Toast.makeText(requireContext(), "Неверная почта, логин или пароль", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
