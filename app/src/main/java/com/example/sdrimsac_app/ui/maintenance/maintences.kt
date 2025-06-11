package com.example.sdrimsac_app.ui.maintenance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.compose.foundation.clickable

@Composable
fun MaintencesScreen(navController: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9))
            .padding(16.dp)
    ) {
        // Encabezado
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF003366))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.PointOfSale, // Icono tipo caja registradora
                contentDescription = "Manatenimiento",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "MANTENIMIENTO",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Fila superior: Apertura/Cierre, Ingresos, Gastos
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            //MaintenceOption(icon = Icons.Default.Inbox, text = "Clientes")
            MaintenceOption(
                icon = Icons.Default.Inbox,
                text = "Clientes",
                onClick = { navController.navigate("persons") }
            )
            MaintenceOption(icon = Icons.Default.ArrowDownward, text = "Proveedores")
            MaintenceOption(icon = Icons.Default.ArrowUpward, text = "Categorias")
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Fila inferior: Historial, Comprobantes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            MaintenceOption(icon = Icons.Default.History, text = "Marca")
            MaintenceOption(icon = Icons.Default.Description, text = "Unidad de Medida")
        }
    }
}

@Composable
fun MaintenceOption(
    icon: ImageVector,
    text: String,
    onClick: (() -> Unit)? = null
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = if (onClick != null) Modifier.clickable { onClick() } else Modifier
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            tint = Color.DarkGray,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.DarkGray
        )
    }
}



