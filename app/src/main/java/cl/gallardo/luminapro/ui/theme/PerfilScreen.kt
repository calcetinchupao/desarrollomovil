package cl.gallardo.luminapro.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PerfilScreen() {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(Modifier.padding(16.dp)) {
        Text("Iniciar sesión", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(email, { email = it }, label = { Text("Correo electrónico") })
        OutlinedTextField(password, { password = it }, label = { Text("Contraseña") })

        Spacer(Modifier.height(12.dp))
        Button(onClick = { /* Simulado */ }, Modifier.fillMaxWidth()) { Text("Ingresar") }

        Divider(Modifier.padding(8.dp))
        Button(onClick = { /* Simulado login Google */ }, Modifier.fillMaxWidth()) {
            Text("Continuar con Google")
        }
    }
}