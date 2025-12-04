package cl.gallardo.luminapro.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Proyecto(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val clienteId: Int,
    val fecha: Long,
    val hora: Int = 0,
    val minutos: Int = 0,
    val estado: String,
    val notas: String = "",
    val fotoUri: String? = null,
    val remoteId: String? = null
)

@Entity
data class Cliente(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val telefono: String? = null,
    val correo: String? = null,
    val fotoUri: String? = null,
    val remoteId: String? = null
)

@Entity
data class Usuario(
    @PrimaryKey val id: Int = 1,
    val nombre: String,
    val especialidad: String? = null,
    val bio: String? = null
)

