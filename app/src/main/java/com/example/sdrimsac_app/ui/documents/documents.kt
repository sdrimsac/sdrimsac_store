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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.sdrimsac_app.R
import com.example.sdrimsac_app.ui.components.AppHeader
import com.example.sdrimsac_app.ui.components.CustomOptions

@Composable
fun DocumentsScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9))
    ) {
        AppHeader(
            title = "Documento",
            icon = Icons.Default.Description,
            navController = navController
        )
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