package com.example.sdrimsac_app.ui.configurations

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Boy
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Church
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Person2
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.StackedBarChart
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.sdrimsac_app.ui.documents.DocumentsOption
import com.example.sdrimsac_app.ui.maintenance.MaintenceOption

@Composable
fun ConfigurationScreen(navController: NavHostController) {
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
                    ConfigurationOption(
                        icon = Icons.Default.AccountBalance,
                        text = "Empresa",
                        onClick = { /* Acción aquí */ }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    ConfigurationOption(
                        icon = Icons.Default.Settings,
                        text = "Personalización Avanzada",
                        onClick = { /* Acción aquí */ }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    ConfigurationOption(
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
                    ConfigurationOption(
                        icon = Icons.Default.CalendarMonth,
                        text = "Tareas Programadas",
                        onClick = { /* Acción aquí */ }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    ConfigurationOption(
                        icon = Icons.Default.PictureAsPdf,
                        text = "Plantillas CPE",
                        onClick = { /* Acción aquí */ }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    ConfigurationOption(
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
                    ConfigurationOption(
                        icon = Icons.Default.Person2,
                        text = "Usuarios",
                        onClick = { navController.navigate("documents") }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    ConfigurationOption(
                        icon = Icons.Default.Boy,
                        text = "Tipo de Usuario",
                        onClick = { /* Acción aquí */ }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    ConfigurationOption(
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
                    ConfigurationOption(
                        icon = Icons.Default.StackedBarChart,
                        text = "Herramientas de Prueba",
                        onClick = { /* Acción aquí */ }
                    )
                }
                Spacer(modifier = Modifier.weight(0.05f))
                Box(modifier = Modifier.weight(0.3f)) {
                    ConfigurationOption(
                        icon = Icons.Default.Print,
                        text = "Impresora",
                        onClick = { navController.navigate("print") }
                    )
                }
            }
        }
    }
}

@Composable
fun ConfigurationOption(icon: ImageVector, text: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(120.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Contenedor circular para el icono
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = Color(0xFF003366),
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF003366),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}