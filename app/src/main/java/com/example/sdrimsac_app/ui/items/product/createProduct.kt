package com.example.sdrimsac_app.ui.items.product


import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavController
import androidx.compose.runtime.remember
import androidx.compose.material3.TextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import com.example.sdrimsac_app.ui.items.product.tabs.*

// Estados para todas las pestañas
data class ProductFormState(
    // General
    val internalCode: String = "",
    val externalCode: String = "",
    val productName: String = "",
    val secondaryName: String = "",
    val warehouse: String = "",
    val category: String = "",
    val brand: String = "",
    val model: String = "",
    val quality: String = "",
    val affectation: String = "",
    val currency: String = "",
    val salePrice: String = "",
    val addDelivery: String = "",
    val commission: String = "",
    val zone: String = "",
    val location: String = "",
    val unitMeasure: String = "",
    val minStock: String = "",
    val maxStock: String = "",
    val container: String = "",
    val imageUri: Uri? = null,

    // Almacenes
    val warehouses: List<Warehouse> = listOf(
        Warehouse(1, "Almacén Principal"),
        Warehouse(2, "Almacén Secundario"),
        Warehouse(3, "Bodega Norte"),
        Warehouse(4, "Bodega Sur"),
        Warehouse(5, "Depósito Central")
    ),

    // Lista de Precios
    val priceListItems: List<PriceListItem> = emptyList(),

    // Compras
    val purchaseAffectation: String = "",
    val purchaseUnitPrice: String = "",
    val profitPercentage: String = "",

    // Rango de Cantidad-Precio
    val priceQuantityRanges: List<PriceQuantityRange> = emptyList()
)

@Composable
fun CreateProductScreen(navController: NavController) {
    // Estado global que contiene todos los datos
    val formState = remember {
        mutableStateOf(
            ProductFormState(
                warehouses = listOf(
                    Warehouse(1, "Almacén Principal"),
                    Warehouse(2, "Almacén Secundario"),
                    Warehouse(3, "Bodega Norte"),
                    Warehouse(4, "Bodega Sur"),
                    Warehouse(5, "Depósito Central")
                )
            )
        )
    }

    var selectedTab by remember { mutableStateOf("General") }

    // Determina las pestañas a mostrar dinámicamente
    val tabs = remember(formState.value) {
        val baseTabs = listOf(
            "General",
            "Almacenes",
            "Lista de Precios",
            "Rangos",
            "Compras"
        )

        if (formState.value.priceListItems.isNotEmpty()) {
            baseTabs + "Precios por Política"
        } else {
            baseTabs
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9))
    ) {
        CreateProductHeader(navController)
        ProductCreationTabs(
            tabs = tabs,
            selectedTab = selectedTab,
            onTabSelected = { tab -> selectedTab = tab }
        )

        // Contenido de las pestañas (con scroll)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (selectedTab) {
                "General" -> GeneralTab(state = formState.value,
                    onStateChange = { newState -> formState.value = newState })
                "Almacenes" -> WarehouseTab(state = formState.value,
                    onStateChange = { newState -> formState.value = newState })
                "Lista de Precios" -> PriceListTab(state = formState.value,
                    onStateChange = { newState -> formState.value = newState })
                "Compras" -> PurchasesTab(state = formState.value,
                    onStateChange = { newState -> formState.value = newState })
                "Rangos" -> PriceQuantityRangeTab(
                    state = formState.value,
                    onStateChange = { newState -> formState.value = newState }
                )
                "Precios por Política" -> PricesRangePricePolicyTab(
                    state = formState.value,
                    onStateChange = { newState -> formState.value = newState }
                )
            }
        }

        // Botón de Guardar fuera de las pestañas (fijo en la parte inferior)
        Button(
            onClick = { /* Acción de guardar */ },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(8.dp)),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF003366)
            )
        ) {
            Text("Guardar Producto", color = Color.White)
        }
    }

}

@Composable
fun CreateProductHeader(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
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
                    text = "Crear",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp)) // Espacio reducido entre texto e icono
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Inventario",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@Composable
fun ProductCreationTabs(tabs: List<String>, selectedTab: String, onTabSelected: (String) -> Unit) {
    val scrollState = rememberScrollState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF003366))
            .horizontalScroll(scrollState),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tabs.forEach { tab ->
            TabButton(
                text = tab,
                isSelected = tab == selectedTab,
                onClick = { onTabSelected(tab) }
            )
        }
    }
}

@Composable
fun TabButton(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val backgroundColor = if (isSelected) Color.White else Color.Transparent
    val textColor = if (isSelected) Color(0xFF003366) else Color.White

    Box(
        modifier = Modifier
            .padding(vertical = 8.dp, horizontal = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

// Componente reutilizable para campos de texto con etiqueta
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextFieldWithLabel(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            placeholder = {
                Text(placeholder, color = Color.Gray)
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.LightGray,
                unfocusedContainerColor = Color.LightGray,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            ),
            shape = RoundedCornerShape(8.dp),
            singleLine = true
        )
    }
}