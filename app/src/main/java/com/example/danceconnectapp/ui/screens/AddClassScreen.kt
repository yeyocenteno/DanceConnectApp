package com.example.danceconnectapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddClassScreen(
    onSaveClick: (title: String, style: String) -> Unit = { _, _ -> }
) {
    var title by remember { mutableStateOf(TextFieldValue("")) }
    var style by remember { mutableStateOf(TextFieldValue("")) }
    var imageUrl by remember { mutableStateOf("https://placekitten.com/200/200") } // placeholder

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agregar Clase") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF5F5F5)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Imagen de clase
            Image(
                painter = rememberAsyncImagePainter(imageUrl),
                contentDescription = "Imagen de la clase",
                modifier = Modifier
                    .size(150.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        // Aquí podrías abrir selector de imágenes
                    },
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(24.dp))

            // TextField para título
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Título de la clase") },
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .padding(vertical = 8.dp)
            )

            // TextField para estilo
            OutlinedTextField(
                value = style,
                onValueChange = { style = it },
                label = { Text("Estilo de la clase") },
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .padding(vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Botón de guardar
            Button(
                onClick = { onSaveClick(title.text, style.text) },
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(50.dp)
            ) {
                Text("Guardar Clase")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddClassScreenPreview() {
    AddClassScreen()
}
