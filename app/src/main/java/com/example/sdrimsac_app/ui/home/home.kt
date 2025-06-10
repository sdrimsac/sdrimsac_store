package com.example.sdrimsac_app.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.sdrimsac_app.R
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Icon



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(username: String = "Juan", navController: NavController) {
    val menuItems = listOf(
        MenuItem("Caja", Icons.Default.PointOfSale ),
        MenuItem("Comprobantes", Icons.Default.ReceiptLong),
        MenuItem("Listado CPE", Icons.Default.List),
        MenuItem("Créditos", Icons.Default.CreditCard),
        MenuItem("Cotización", Icons.Default.Group),
        MenuItem("Compras", Icons.Default.ShoppingBag),
        MenuItem("Guía de Remisión", Icons.Default.LocalShipping),
        MenuItem("Contabilidad", Icons.Default.Calculate),
        MenuItem("Reportes", Icons.Default.BarChart),
        MenuItem("Inventario", Icons.Default.Inventory),
        MenuItem("Mantenimiento", Icons.Default.Build),
        MenuItem("Configuración", Icons.Default.Settings),
        MenuItem("Soporte", Icons.Default.AccountBox),
        MenuItem("Cerrar Sesión", Icons.Default.PowerSettingsNew, isLogout = true)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFD3D3BD)) // color similar al fondo de la imagen
            .padding(16.dp)
    ) {
        HeaderSection(username = username)
        Spacer(modifier = Modifier.height(12.dp))
        MenuGrid(menuItems, navController)
    }
}

@Composable
fun HeaderSection(username: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("TU NEGOCIO", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Usuario: $username - Administrador", fontSize = 16.sp)
    }
}

@Composable
fun MenuGrid(menuItems: List<MenuItem>, navController: NavController) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(menuItems.size) { index ->
            MenuItemCard(menuItems[index], onClick = {
                when (menuItems[index].title) {
                    "Caja" -> navController.navigate("cashes")
                }
            })
        }
    }
}

@Composable
fun MenuItemCard(item: MenuItem, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .padding(8.dp)
            .clickable { onClick() }
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.title,
            tint = if (item.isLogout) Color.Red else Color.DarkGray,
            modifier = Modifier.size(40.dp)
        )
        Text(
            text = item.title,
            fontSize = 14.sp,
            color = if (item.isLogout) Color.Red else Color.Black,
            textAlign = TextAlign.Center
        )
    }
}

data class MenuItem(
    val title: String,
    val icon: ImageVector,
    val isLogout: Boolean = false
)
