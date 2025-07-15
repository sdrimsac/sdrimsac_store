package com.example.sdrimsac_app.ui.items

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
fun ItemsScreen(navController: NavController) {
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
                    text = "INVENTARIO",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp)) // Espacio reducido entre texto e icono
                Icon(
                    imageVector = Icons.Default.Inventory,
                    contentDescription = "Inventario",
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
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.AllInbox,
                        text = "Lista de Productos",
                        onClick = { navController.navigate("listProduct")}
                    )
                }
                Spacer(modifier = Modifier.weight(0.05f))
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.AddBox,
                        text = "Crear Producto",
                        onClick = { navController.navigate("createProduct") }
                    )
                }
                Spacer(modifier = Modifier.weight(0.05f))
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.BusinessCenter,
                        text = "Productos Compuestos",
                        onClick = { navController.navigate("composite") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Fila inferior
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.CloseFullscreen,
                        text = "Ingreso y Salida",
                        onClick = { navController.navigate("incomeExit") }
                    )
                }
                Spacer(modifier = Modifier.weight(0.05f))
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.CompareArrows,
                        text = "Transformación",
                        onClick = { navController.navigate("transformation") }
                    )
                }
                Spacer(modifier = Modifier.weight(0.05f))
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.LocalShipping,
                        text = "Guía de Remisión",
                        onClick = { navController.navigate("dispatches") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Fila inferior
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.DirectionsBus,
                        text = "Traslados",
                        onClick = { navController.navigate("transfers") }
                    )
                }
                Spacer(modifier = Modifier.weight(0.05f))
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.Beenhere,
                        text = "Garantías",
                        onClick = { navController.navigate("warranty") }
                    )
                }
                Spacer(modifier = Modifier.weight(0.05f))
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.BarChart,
                        text = "Series",
                        onClick = { navController.navigate("series") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Fila inferior
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.Receipt,
                        text = "Lotes",
                        onClick = { navController.navigate("lots") }
                    )
                }
                Spacer(modifier = Modifier.weight(0.05f))
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.Palette,
                        text = "Color & Talla",
                        onClick = { navController.navigate("colorSize") }
                    )
                }
                Spacer(modifier = Modifier.weight(0.05f))
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.BrightnessAuto,
                        text = "Promoción por Puntos",
                        onClick = { navController.navigate("promotionPoints") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Fila inferior
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.MenuBook,
                        text = "Crear Catálogo",
                        onClick = { navController.navigate("catalog") }
                    )
                }
                Spacer(modifier = Modifier.weight(0.05f))
                Box(modifier = Modifier.weight(0.3f)) {
                    CustomOptions(
                        icon = Icons.Default.LocalOffer,
                        text = "Etiquetas",
                        onClick = { navController.navigate("tag") }
                    )
                }
                Spacer(modifier = Modifier.weight(0.05f))
            }
        }
    }
}