package com.example.machine_learning.UI

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.example.machine_learning.R
import com.example.machine_learning.databinding.ActivityHomeBinding
import com.google.android.material.navigation.NavigationView

class HomeActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var drawerLayout: DrawerLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val toolbar = binding.topAppBar
        setSupportActionBar(toolbar)

        drawerLayout = binding.drawerLayout
        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        val navigationView: NavigationView = binding.navView
        navigationView.setNavigationItemSelectedListener(this)

        // Obtener el nombre del usuario desde el Intent
        val userId = intent.getStringExtra("USER_ID")
        binding.tvBienvenida.text = "¡Bienvenido, $userId!" // Ajustar según el nombre real

        binding.btnCerrarSesion.setOnClickListener {
            // Limpiar sesión (por ejemplo, SharedPreferences)
            getSharedPreferences("prefs", MODE_PRIVATE).edit().clear().apply()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        android.util.Log.d("HomeActivity", "Item seleccionado: ${item.title}")
        when (item.itemId) {
            R.id.nav_inicio -> {
                binding.tvBienvenida.text = "¡Bienvenido, Randol!"
            }
            R.id.nav_perfil -> {
                binding.tvBienvenida.text = "Estás en Perfil"
            }
            R.id.nav_usuarios -> {
                try {
                    startActivity(Intent(this, UserManagementActivity::class.java).apply {
                        putExtra("USER_ID", intent.getStringExtra("USER_ID"))
                    })
                    android.util.Log.d("HomeActivity", "Navegando a UserManagementActivity")
                } catch (e: Exception) {
                    Toast.makeText(this, "Error al navegar a Usuarios: ${e.message}", Toast.LENGTH_SHORT).show()
                    android.util.Log.e("HomeActivity", "Error en navegación", e)
                }
            }
            R.id.nav_ajustes -> {
                binding.tvBienvenida.text = "Estás en Ajustes"
            }
            R.id.nav_logout -> {
                getSharedPreferences("prefs", MODE_PRIVATE).edit().clear().apply()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
        }
        drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}