package com.example.sdrimsac_app.ui.documents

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.sdrimsac_app.R
import com.example.sdrimsac_app.ui.components.CustomOptions

@Composable
fun DocumentsScreen(navController: NavController) {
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
                    text = "DOCUMENTOS",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp)) // Espacio reducido entre texto e icono
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = "Caja",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        // Contenido principal
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Fila superior
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = ImageVector.vectorResource(id = R.drawable.credits),
                        text = "Nota de Crédito/Débito - otros",
                        onClick = { navController.navigate("creditDebitNote") }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = ImageVector.vectorResource(id = R.drawable.detractions),
                        text = "Detracciones",
                        onClick = { navController.navigate("detractions") }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.Email,
                        text = "No enviados a SUNAT",
                        onClick = { navController.navigate("noSent") }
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
                        icon = Icons.Default.Assignment,
                        text = "Resumen de SUNAT",
                        onClick = { navController.navigate("summary") }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))

                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.RestoreFromTrash,
                        text = "Anulados SUNAT",
                        onClick = { navController.navigate("voided") }
                    )
                }
                Spacer(modifier = Modifier.weight(0.05f))
            }
        }
    }
}