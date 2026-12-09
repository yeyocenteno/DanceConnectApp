package com.example.danceconnectapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

private val emailFormat = Regex("""[^\s@]+@[^\s@.]+(?:\.[^\s@.]+)+""")

internal data class RegistrationErrors(val name: String?, val email: String?, val password: String?) {
    val isValid: Boolean get() = name == null && email == null && password == null
}

internal fun validateRegistration(name: String, email: String, password: String): RegistrationErrors =
    RegistrationErrors(
        name = "Escribe entre 2 y 120 caracteres.".takeIf { name.trim().length !in 2..120 },
        email = "Escribe un correo válido.".takeIf {
            val address = email.trim()
            address.length > 254 || !emailFormat.matches(address)
        },
        password = "Usa entre 8 y 128 caracteres.".takeIf { password.isBlank() || password.length !in 8..128 }
    )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EmailRegistrationScreen(onBack: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showErrors by rememberSaveable { mutableStateOf(false) }
    var formValidated by remember { mutableStateOf(false) }
    val errors = if (showErrors) validateRegistration(name, email, password) else null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registro por correo") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).imePadding()
                .verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "El registro por correo aún no está disponible. Por ahora puedes crear tu cuenta con Google.",
                style = MaterialTheme.typography.bodyMedium
            )
            TextButton(onClick = onBack) { Text("Volver al acceso con Google") }
            RegistrationField("Nombre", name, { name = it; formValidated = false }, errors?.name, KeyboardType.Text)
            RegistrationField("Correo", email, { email = it; formValidated = false }, errors?.email, KeyboardType.Email)
            RegistrationField(
                "Contraseña",
                password,
                { password = it; formValidated = false },
                errors?.password,
                KeyboardType.Password
            )
            OutlinedButton(onClick = {
                if (validateRegistration(name, email, password).isValid) {
                    showErrors = false
                    formValidated = true
                    password = ""
                } else {
                    showErrors = true
                }
            }) {
                Text("Validar datos")
            }
            if (formValidated) {
                Text("El formato de los datos es válido. Aún falta habilitar el registro por correo en el servidor.")
            }
        }
    }
}

@Composable
private fun RegistrationField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    keyboardType: KeyboardType
) {
    val isPassword = keyboardType == KeyboardType.Password
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        supportingText = error?.let { message -> { Text(message) } },
        isError = error != null,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = if (isPassword) ImeAction.Done else ImeAction.Next
        ),
        visualTransformation = if (isPassword) PasswordVisualTransformation()
        else VisualTransformation.None,
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}
