package cl.gallardo.luminapro.data

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

data class ProjectDto(
    val id: String,
    val title: String,
    val client: String,
    val date: String,
    val location: String,
    val description: String,
    val photos: List<String>,
    val tags: List<String>
)

fun ProjectDto.toProyecto(): Proyecto {
    val localDate = runCatching {
        val instant = Instant.parse(date)
        LocalDateTime.ofInstant(instant, ZoneId.systemDefault()).toLocalDate()
    }.getOrElse {
        LocalDate.parse(date)
    }
    return Proyecto(
        id = 0,
        nombre = title,
        clienteId = 0,
        fecha = localDate.toEpochDay(),
        hora = 0,
        minutos = 0,
        estado = "Pendiente",
        notas = description,
        fotoUri = photos.firstOrNull(),
        remoteId = id
    )
}

data class ProjectCreateDto(
    val clientId: String?,
    val title: String,
    val client: String,
    val date: String,
    val location: String,
    val description: String,
    val photos: List<String>,
    val tags: List<String>
)

data class UserDto(
    val id: String,
    val nombre: String,
    val especialidad: String?,
    val bio: String?
)

fun UserDto.toUsuario(): Usuario {
    return Usuario(
        id = 1,
        nombre = nombre,
        especialidad = especialidad,
        bio = bio
    )
}

data class UserCreateDto(
    val nombre: String,
    val especialidad: String?,
    val bio: String?
)

data class ClientDto(
    val id: String,
    val nombre: String,
    val telefono: String?,
    val correo: String?,
    val fotoUri: String?
)

data class ClientCreateDto(
    val nombre: String,
    val telefono: String?,
    val correo: String?,
    val fotoUri: String?
)

fun ClientDto.toCliente(): Cliente {
    return Cliente(
        id = 0,
        nombre = nombre,
        telefono = telefono,
        correo = correo,
        fotoUri = fotoUri
    )
}

data class HealthDto(
    val mongo: String?,
    val proyectos_count: Int?,
    val error: String?
)
