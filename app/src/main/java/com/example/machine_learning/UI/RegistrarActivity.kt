package com.example.machine_learning.UI

import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Patterns
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.machine_learning.DATABASE.AppDatabase
import com.example.machine_learning.ENTIDADES.UserEntity
import com.example.machine_learning.UTILS.SecurityUtils
import com.example.machine_learning.databinding.ActivityRegistrarBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Date
import java.util.UUID

class RegistrarActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegistrarBinding
    private lateinit var database: AppDatabase
    private var profilePicturePath: String? = null // Cambiado de ByteArray? a String?

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            try {
                // Obtener el Bitmap desde el URI
                val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, uri)
                // Guardar la imagen en el almacenamiento interno y obtener el path
                profilePicturePath = saveImageToInternalStorage(bitmap, UUID.randomUUID().toString())
                // Mostrar la imagen en el ImageView
                binding.ivProfilePic.setImageBitmap(bitmap)
            } catch (e: Exception) {
                Toast.makeText(this, "Error al procesar la imagen", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegistrarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Inicializar la base de datos
        database = AppDatabase.getDatabase(this)

        // Configurar el botón de registro
        binding.btnRegistrar.setOnClickListener {
            registerUser()
        }

        // Configurar el enlace para ir a la pantalla de login
        binding.tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        // Configurar el ImageView para seleccionar una imagen
        binding.ivProfilePic.setOnClickListener {
            pickImage.launch("image/*") // Abre la galería
        }
    }

    private fun saveImageToInternalStorage(bitmap: Bitmap, fileName: String): String? {
        return try {
            val file = File(filesDir, "$fileName.png")
            FileOutputStream(file).use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 80, outputStream) // Comprimir al 80%
            }
            file.absolutePath
        } catch (e: Exception) {
            Toast.makeText(this, "Error al guardar la imagen", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
            null
        }
    }

    private fun registerUser() {
        val email = binding.etCorreo.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val firstName = binding.etNombre.text.toString().trim()
        val lastName = binding.etApellido.text.toString().trim()

        // Validar campos
        if (email.isEmpty() || password.isEmpty() || firstName.isEmpty() || lastName.isEmpty()) {
            Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        // Validar formato de correo
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Correo electrónico inválido", Toast.LENGTH_SHORT).show()
            return
        }

        // Verificar si el correo ya está registrado
        lifecycleScope.launch {
            try {
                val existingUserCount = withContext(Dispatchers.IO) {
                    database.userDao().countUserByEmail(email)
                }
                if (existingUserCount > 0) {
                    Toast.makeText(this@RegistrarActivity, "El correo ya está registrado", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                // Validar versión de Android para hasheo de contraseña
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                    Toast.makeText(this@RegistrarActivity, "Esta función requiere Android 8.0 o superior", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                // Crear nuevo usuario
                val user = UserEntity(
                    userId = UUID.randomUUID().toString(),
                    email = email,
                    passwordHash = SecurityUtils.hashPassword(password),
                    firstName = firstName,
                    lastName = lastName,
                    userType = "client",
                    profilePicturePath = profilePicturePath, // Usar el path de la imagen
                    createdAt = Date(),
                    updatedAt = Date(),
                    isActive = true
                )

                // Guardar usuario en la base de datos
                withContext(Dispatchers.IO) {
                    database.userDao().insertUser(user)
                }

                Toast.makeText(this@RegistrarActivity, "Usuario registrado exitosamente", Toast.LENGTH_SHORT).show()

                // Redirigir a la pantalla de login
                startActivity(Intent(this@RegistrarActivity, LoginActivity::class.java))
                finish()
            } catch (e: android.database.sqlite.SQLiteConstraintException) {
                Toast.makeText(this@RegistrarActivity, "El correo ya está registrado", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@RegistrarActivity, "Error al registrar usuario: ${e.message}", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
        }
    }
}