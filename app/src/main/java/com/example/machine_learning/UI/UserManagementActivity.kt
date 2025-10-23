package com.example.machine_learning.UI

import android.graphics.BitmapFactory
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.machine_learning.DAO.UserDao
import com.example.machine_learning.DATABASE.AppDatabase
import com.example.machine_learning.ENTIDADES.UserEntity
import com.example.machine_learning.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Date

class UserManagementActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase
    private lateinit var userDao: UserDao
    private lateinit var recyclerView: RecyclerView
    private lateinit var searchEditText: EditText
    private lateinit var userAdapter: UserAdapter
    private lateinit var currentUser: UserEntity
    private var isAdmin = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_management)

        // Inicialización
        database = AppDatabase.getDatabase(this)
        userDao = database.userDao()
        recyclerView = findViewById(R.id.user_recycler_view)
        searchEditText = findViewById(R.id.search_edit_text)

        recyclerView.layoutManager = LinearLayoutManager(this)

        // Obtener usuario actual
        val userId = intent.getStringExtra("USER_ID") ?: getSharedPreferences("prefs", MODE_PRIVATE).getString("userId", null)
        if (userId == null) {
            Toast.makeText(this, "Error: No se encontró el usuario actual", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        lifecycleScope.launch {
            currentUser = withContext(Dispatchers.IO) { userDao.getUserById(userId)!! }
            isAdmin = currentUser.userType == "admin"

            if (!isAdmin) {
                Toast.makeText(
                    this@UserManagementActivity,
                    "Solo los administradores pueden acceder a esta pantalla",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
                return@launch
            }

            loadUsers()
        }

        // Configurar búsqueda
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                userAdapter.filter(s.toString())
            }
        })

        // Botón eliminar por correo
        findViewById<Button>(R.id.delete_button)?.setOnClickListener {
            if (isAdmin) {
                val email = searchEditText.text.toString().trim()
                if (email.isNotEmpty()) {
                    searchAndDeleteUser(email)
                } else {
                    Toast.makeText(this, "Ingresa un correo para eliminar", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun loadUsers() {
        lifecycleScope.launch {
            try {
                val users = withContext(Dispatchers.IO) { userDao.getAllUsers() }
                if (::userAdapter.isInitialized) {
                    userAdapter.updateUsers(users)
                } else {
                    userAdapter = UserAdapter(users, isAdmin) { user ->
                        if (isAdmin) showUserDialog(user)
                    }
                    recyclerView.adapter = userAdapter
                }
            } catch (e: Exception) {
                Toast.makeText(this@UserManagementActivity, "Error al cargar usuarios", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
        }
    }

    private fun showUserDialog(user: UserEntity) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_user_detail, null)
        val dialog = AlertDialog.Builder(this).setView(dialogView).create()

        val editCorreo = dialogView.findViewById<EditText>(R.id.editCorreoDialog)
        val editNombre = dialogView.findViewById<EditText>(R.id.editNombreDialog)
        val imgProfile = dialogView.findViewById<ImageView>(R.id.imgProfileDialog)
        val spinnerRol = dialogView.findViewById<Spinner>(R.id.spinnerRolDialog)
        val chkActivo = dialogView.findViewById<CheckBox>(R.id.chkActivoDialog)
        val btnActualizar = dialogView.findViewById<Button>(R.id.btnActualizarDialog)
        val btnEliminar = dialogView.findViewById<Button>(R.id.btnEliminarDialog)

        // Configurar valores iniciales
        editCorreo.setText(user.email)
        editNombre.setText("${user.firstName} ${user.lastName}")
        chkActivo.isChecked = user.isActive

        // Cargar la imagen de perfil desde el path
        user.profilePicturePath?.let { path ->
            try {
                val bitmap = BitmapFactory.decodeFile(path)
                imgProfile.setImageBitmap(bitmap)
            } catch (e: Exception) {
                imgProfile.setImageResource(R.drawable.ic_launcher_foreground)
                Toast.makeText(this, "Error al cargar la imagen", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
        } ?: run {
            imgProfile.setImageResource(R.drawable.ic_launcher_foreground)
        }

        // Configurar roles
        val roles = arrayOf("admin", "client")
        spinnerRol.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, roles)
        spinnerRol.setSelection(if (user.userType == "admin") 0 else 1)

        // Actualizar usuario
        btnActualizar.setOnClickListener {
            // Validar campos
            val email = editCorreo.text.toString().trim()
            val nombreCompleto = editNombre.text.toString().trim()
            if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Por favor, ingresa un correo válido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (nombreCompleto.isEmpty()) {
                Toast.makeText(this, "Por favor, ingresa un nombre completo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Separar nombre y apellido (asumiendo que el nombre completo es "Nombre Apellido")
            val nombreParts = nombreCompleto.split(" ")
            val firstName = nombreParts.getOrNull(0) ?: ""
            val lastName = nombreParts.drop(1).joinToString(" ")

            lifecycleScope.launch {
                try {
                    val updatedUser = user.copy(
                        email = email,
                        firstName = firstName,
                        lastName = lastName,
                        userType = spinnerRol.selectedItem.toString(),
                        isActive = chkActivo.isChecked,
                        updatedAt = Date()
                    )
                    withContext(Dispatchers.IO) { userDao.updateUser(updatedUser) }
                    Toast.makeText(this@UserManagementActivity, "Usuario actualizado", Toast.LENGTH_SHORT).show()
                    loadUsers()
                    dialog.dismiss()
                } catch (e: Exception) {
                    Toast.makeText(this@UserManagementActivity, "Error al actualizar", Toast.LENGTH_SHORT).show()
                    e.printStackTrace()
                }
            }
        }

        // Desactivar usuario
        btnEliminar.setOnClickListener {
            lifecycleScope.launch {
                try {
                    val updatedUser = user.copy(isActive = false, updatedAt = Date())
                    withContext(Dispatchers.IO) { userDao.updateUser(updatedUser) }
                    Toast.makeText(this@UserManagementActivity, "Usuario desactivado", Toast.LENGTH_SHORT).show()
                    loadUsers()
                    dialog.dismiss()
                } catch (e: Exception) {
                    Toast.makeText(this@UserManagementActivity, "Error al desactivar usuario", Toast.LENGTH_SHORT).show()
                    e.printStackTrace()
                }
            }
        }

        dialog.show()
    }

    private fun searchAndDeleteUser(email: String) {
        lifecycleScope.launch {
            try {
                val user = withContext(Dispatchers.IO) { userDao.getUserByEmail(email) }
                if (user != null) {
                    withContext(Dispatchers.IO) { userDao.deleteUserById(user.userId) }
                    Toast.makeText(this@UserManagementActivity, "Usuario eliminado", Toast.LENGTH_SHORT).show()
                    loadUsers()
                } else {
                    Toast.makeText(this@UserManagementActivity, "Usuario no encontrado", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@UserManagementActivity, "Error al buscar usuario", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
        }
    }
}