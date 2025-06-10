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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(username: String = "Juan", navController: NavController) {
    val menuItems = listOf(
        // Usando recursos XML personalizados para algunos íconos
        MenuItem("Caja", iconVector = Icons.Default.PointOfSale),
        MenuItem("Comprobantes", iconType = IconType.DrawableResource(R.drawable.cpe)),
        MenuItem("Listado CPE", iconVector = Icons.Default.List),
        MenuItem("Créditos", iconVector = Icons.Default.CreditCard),
        MenuItem("Cotización", iconVector = Icons.Default.Group),
        MenuItem("Compras", iconVector = Icons.Default.ShoppingBag),
        MenuItem("Guía de Remisión", iconVector = Icons.Default.LocalShipping),
        MenuItem("Contabilidad", iconVector = Icons.Default.Calculate),
        MenuItem("Reportes", iconVector = Icons.Default.BarChart),
        MenuItem("Inventario", iconVector = Icons.Default.Inventory),
        MenuItem("Mantenimiento", iconVector = Icons.Default.Build),
        MenuItem("Configuración", iconVector = Icons.Default.Settings),
        MenuItem("Soporte",  iconType = IconType.DrawableResource(R.drawable.whatsapp)),
        MenuItem("Cerrar Sesión", iconVector = Icons.Default.PowerSettingsNew, isLogout = true)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background) // color similar al fondo de la imagen
            .padding(16.dp)
    ) {
        HeaderSection(username = username)
        Spacer(modifier = Modifier.height(12.dp))
        MenuGrid(menuItems, navController)
    }
}

@Composable
fun HeaderSection(username: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "TU NEGOCIO",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Usuario: $username - Administrador",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun MenuGrid(menuItems: List<MenuItem>, navController: NavController) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(menuItems) { item ->
            MenuItemCard(item = item, onClick = {
                when (item.title) {
                    "Caja" -> navController.navigate("cashes")
                    "Comprobantes" -> navController.navigate("documents")
                    "Listado CPE" -> navController.navigate("invoices")
                    "Créditos" -> navController.navigate("credits")
                    "Cotización" -> navController.navigate("qotations")
                    "Compras" -> navController.navigate("purchases")
                    "Guía de Remisión" -> navController.navigate("dispatches")
                    "Contabilidad" -> navController.navigate("acountings")
                    "Reportes" -> navController.navigate("reports")
                    "Inventario" -> navController.navigate("items")
                    "Mantenimiento" -> navController.navigate("maintences")
                    "Configuración" -> navController.navigate("configurations")
                }
            })
        }
    }
}

@Composable
fun MenuItemCard(item: MenuItem, onClick: () -> Unit) {
    val tintColor = if (item.isLogout) Color.Red else MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .padding(8.dp)
            .clickable { onClick() }
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Contenedor blanco redondeado para el icono
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            // Renderizar el icono según su tipo
            when {
                item.iconType != null && item.iconType is IconType.DrawableResource -> {
                    Icon(
                        painter = painterResource(id = (item.iconType as IconType.DrawableResource).resId),
                        contentDescription = item.title,
                        tint = tintColor,
                        modifier = Modifier.size(32.dp)
                    )
                }
                item.iconVector != null -> {
                    Icon(
                        imageVector = item.iconVector,
                        contentDescription = item.title,
                        tint = tintColor,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = item.title,
            fontSize = 14.sp,
            color = if (item.isLogout) Color.Red else MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium
        )
    }
}

// Tipos de iconos soportados
sealed class IconType {
    data class DrawableResource(@androidx.annotation.DrawableRes val resId: Int) : IconType()
}

data class MenuItem(
    val title: String,
    val iconVector: ImageVector? = null,
    val iconType: IconType? = null,
    val isLogout: Boolean = false
) {
    init {
        // Validar que solo un tipo de icono esté presente
        require(!(iconVector != null && iconType != null)) {
            "MenuItem solo puede tener un tipo de icono: vector o drawable"
        }
        require(iconVector != null || iconType != null) {
            "MenuItem debe tener al menos un tipo de icono"
        }
    }
}
