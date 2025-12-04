package cl.gallardo.luminapro.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.gallardo.luminapro.viewmodel.UsuarioVM

@Composable
fun PerfilScreen(vm: UsuarioVM) {
    val usuario = vm.usuario.collectAsState().value
    var nombre by remember { mutableStateOf("") }
    var especialidad by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }

    Column(Modifier.padding(16.dp)) {
        Text("Perfil", style = MaterialTheme.typography.headlineSmall)

        Spacer(Modifier.height(12.dp))
        Button(onClick = { vm.sync() }, Modifier.fillMaxWidth()) { Text("Sincronizar usuario remoto") }
        if (usuario != null) {
            Spacer(Modifier.height(8.dp))
            Text("Nombre: ${usuario.nombre}")
            if (usuario.especialidad != null) Text("Especialidad: ${usuario.especialidad}")
            if (usuario.bio != null) Text("Bio: ${usuario.bio}")
        }

        Spacer(Modifier.height(16.dp))
        Text("Crear usuario en remoto", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") })
        OutlinedTextField(especialidad, { especialidad = it }, label = { Text("Especialidad") })
        OutlinedTextField(bio, { bio = it }, label = { Text("Bio") })
        Spacer(Modifier.height(8.dp))
        Button(onClick = { vm.createRemoteUser(nombre, if (especialidad.isBlank()) null else especialidad, if (bio.isBlank()) null else bio) }, Modifier.fillMaxWidth()) { Text("Guardar usuario en MongoDB") }
    }
}
