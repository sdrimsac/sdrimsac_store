package com.example.sdrimsac_app.ui.configurations

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.sdrimsac_app.ui.components.CustomOptions

@Composable
fun ConfigurationScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9))
    ) {
        // Encabezado
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF003366))
                .padding(vertical = 16.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Regresar",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Contenedor para título e icono juntos
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "CONFIGURACIÓN",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp)) // Espacio reducido entre texto e icono
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Configuración",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        // Contenido principal
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Fila superior
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.AccountBalance,
                        text = "Empresa",
                        onClick = { /* Acción aquí */ }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.Settings,
                        text = "Personalización Avanzada",
                        onClick = { /* Acción aquí */ }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.Download,
                        text = "Descargar CPE",
                        onClick = { /* Acción aquí */ }
                    )
                }

            }

            Spacer(modifier = Modifier.height(48.dp))

            // Fila inferior
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.CalendarMonth,
                        text = "Tareas Programadas",
                        onClick = { /* Acción aquí */ }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.PictureAsPdf,
                        text = "Plantillas CPE",
                        onClick = { /* Acción aquí */ }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.FormatListNumbered,
                        text = "Numeración de CPE",
                        onClick = { /* Acción aquí */ }
                    )
                }

            }

            Spacer(modifier = Modifier.height(48.dp))

            Row (
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.Person2,
                        text = "Usuarios",
                        onClick = { navController.navigate("documents") }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.Boy,
                        text = "Tipo de Usuario",
                        onClick = { /* Acción aquí */ }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.Category,
                        text = "Área de Trabajo",
                        onClick = { /* Acción aquí */ }
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {// Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.StackedBarChart,
                        text = "Herramientas de Prueba",
                        onClick = { /* Acción aquí */ }
                    )
                }
                Spacer(modifier = Modifier.weight(0.05f))
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.Print,
                        text = "Impresora",
                        onClick = { navController.navigate("print") }
                    )
                }
            }
        }
    }
}