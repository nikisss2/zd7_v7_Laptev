package com.example.zd7_v7_laptev

import android.content.Context
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var navController: NavController
    private lateinit var toolbar: Toolbar
    private lateinit var bottomNav: BottomNavigationView

    //настройка навигации и меню ролей
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        toolbar = findViewById(R.id.toolbar)
        bottomNav = findViewById(R.id.bottomNav)
        setSupportActionBar(toolbar)

        val host = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = host.navController
        bottomNav.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, dest, _ ->
            val isAuth = dest.id == R.id.authFragment
            toolbar.visibility = if (isAuth) View.GONE else View.VISIBLE
            bottomNav.visibility = if (isAuth || dest.id == R.id.studentEditFragment) View.GONE else View.VISIBLE
            toolbar.title = "${dest.label} • ${getCurrentRole()}"
        }
    }

    //текущая роль из настроек
    fun getCurrentRole(): String {
        val prefs = getSharedPreferences("college_prefs", Context.MODE_PRIVATE)
        return prefs.getString("role", "Приемная комиссия") ?: "Приемная комиссия"
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.role_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val prefs = getSharedPreferences("college_prefs", Context.MODE_PRIVATE)
        val newRole = when (item.itemId) {
            R.id.role_commission -> "Приемная комиссия"
            R.id.role_teacher -> "Преподаватель"
            R.id.role_student -> "Студент"
            R.id.action_logout -> {
                navController.navigate(R.id.authFragment)
                return true
            }
            else -> return super.onOptionsItemSelected(item)
        }
        prefs.edit().putString("role", newRole).apply()
        toolbar.title = "${navController.currentDestination?.label ?: "Колледж"} • $newRole"
        Toast.makeText(this, "Режим: $newRole", Toast.LENGTH_SHORT).show()
        navController.currentDestination?.id?.let { id ->
            navController.popBackStack(id, true)
            navController.navigate(id)
        }
        return true
    }
}
