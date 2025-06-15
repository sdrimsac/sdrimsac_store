package com.example.sdrimsac_app.ui.home

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Icon
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.delay
import com.example.sdrimsac_app.ui.components.AppFooter // Importa el nuevo componente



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
            .background(Color(0xFFC4C3B9)) // color similar al fondo de la imagen
    ) {
        HeaderSection(username = username)
        Spacer(modifier = Modifier.height(12.dp))
        MenuGrid(menuItems, navController, Modifier.weight(1f))
        AppFooter()
    }
}

@Composable
fun HeaderSection(username: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Fila para las imágenes
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Imagen izquierda
            Image(
                painter = painterResource(id = R.drawable.logo_empresa),
                contentDescription = "Logo Empresa",
                modifier = Modifier
                    .size(60.dp)
                    .weight(1f),
                alignment = Alignment.CenterStart
            )

            // Espacio central (para mantener el texto centrado)
            Spacer(modifier = Modifier.weight(1f))

            // Imagen derecha
            Image(
                painter = painterResource(id = R.drawable.logo_sistema),
                contentDescription = "Logo Sistema",
                modifier = Modifier
                    .size(60.dp)
                    .weight(1f),
                alignment = Alignment.CenterEnd
            )
        }

        // Texto con fondo de color primario
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "TU NEGOCIO",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White, // Texto blanco para contraste
                textAlign = TextAlign.Center
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Usuario: $username - Administrador",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
fun MenuGrid(menuItems: List<MenuItem>, navController: NavController, modifier: Modifier = Modifier) {
    val selectedItemTitleState = remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope() // Añade este scope

    // Reacciona a cambios en la selección
    LaunchedEffect(selectedItemTitleState.value) {
        selectedItemTitleState.value?.let { title ->
            // Pequeño delay para la animación
            delay(150)
            when (title) {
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
                "Cerrar Sesión" -> navController.navigate("loginScreen") { popUpTo(0) }
            }
            // Resetear después de navegar
            selectedItemTitleState.value = null
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(8.dp),
        modifier = modifier.fillMaxSize()
    ) {
        items(menuItems) { item ->
            MenuItemCard(
                item = item,
                isSelected = selectedItemTitleState.value == item.title,
                onClick = {
                    // Solo actualiza el estado aquí
                    selectedItemTitleState.value = item.title
                }
            )
        }
    }
}

@Composable
fun MenuItemCard(item: MenuItem, isSelected: Boolean = false, onClick: () -> Unit) {
    //val tintColor = if (item.isLogout) Color.Red else MaterialTheme.colorScheme.primary
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.White
    )

    val iconColor by animateColorAsState(
        targetValue = when {
            isSelected -> Color.White
            item.isLogout -> Color.Red
            else -> MaterialTheme.colorScheme.primary
        }
    )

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
                .background(backgroundColor)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            // Renderizar el icono según su tipo
            when {
                item.iconType != null && item.iconType is IconType.DrawableResource -> {
                    Icon(
                        painter = painterResource(id = (item.iconType as IconType.DrawableResource).resId),
                        contentDescription = item.title,
                        tint = iconColor,
                        modifier = Modifier.size(32.dp)
                    )
                }
                item.iconVector != null -> {
                    Icon(
                        imageVector = item.iconVector,
                        contentDescription = item.title,
                        tint = iconColor,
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
