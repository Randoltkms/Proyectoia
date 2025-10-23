package com.example.machine_learning.UI

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.machine_learning.ENTIDADES.UserEntity
import com.example.machine_learning.R
import java.util.Locale

class UserAdapter(
    private var users: List<UserEntity>,
    private val isAdmin: Boolean,
    private val onUserClick: (UserEntity) -> Unit
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    private var filteredUsers = users.toMutableList()

    class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imgUsuario: ImageView = itemView.findViewById(R.id.imgUsuario)
        private val txtNombreUsuario: TextView = itemView.findViewById(R.id.txtNombreUsuario)
        private val txtCorreoUsuario: TextView = itemView.findViewById(R.id.txtCorreoUsuario)
        private val txtRolUsuario: TextView = itemView.findViewById(R.id.txtRolUsuario)

        fun bind(user: UserEntity) {
            txtNombreUsuario.text = "${user.firstName} ${user.lastName}"
            txtCorreoUsuario.text = user.email
            txtRolUsuario.text = user.userType.uppercase(Locale.getDefault())

            // Cargar la imagen de perfil desde el path
            user.profilePicturePath?.let { path ->
                try {
                    val bitmap = BitmapFactory.decodeFile(path)
                    imgUsuario.setImageBitmap(bitmap)
                } catch (e: Exception) {
                    imgUsuario.setImageResource(R.drawable.ic_launcher_foreground) // Fallback
                    e.printStackTrace()
                }
            } ?: run {
                imgUsuario.setImageResource(R.drawable.ic_launcher_foreground) // Fallback si null
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_usuario, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = filteredUsers[position]
        holder.bind(user)
        if (isAdmin) {
            holder.itemView.setOnClickListener { onUserClick(user) }
        } else {
            holder.itemView.setOnClickListener(null)
        }
    }

    override fun getItemCount(): Int = filteredUsers.size

    fun filter(query: String) {
        filteredUsers = if (query.isEmpty()) {
            users.toMutableList()
        } else {
            users.filter {
                it.email.contains(query, ignoreCase = true) ||
                        "${it.firstName} ${it.lastName}".contains(query, ignoreCase = true)
            }.toMutableList()
        }
        notifyDataSetChanged()
    }

    fun updateUsers(newUsers: List<UserEntity>) {
        users = newUsers
        filteredUsers = newUsers.toMutableList()
        notifyDataSetChanged()
    }
}