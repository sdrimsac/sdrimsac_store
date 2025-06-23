package com.example.sdrimsac_app.ui.items.product.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sdrimsac_app.models.Affectation_igv_types
import com.example.sdrimsac_app.models.ItemsForm
import com.example.sdrimsac_app.ui.items.product.TextFieldWithLabel
import com.example.sdrimsac_app.ui.items.product.TextFieldWithLabelNumber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurchasesTab(state: ItemsForm,
                 onStateChange: (ItemsForm) -> Unit,
                 affectation_igv_types: List<Affectation_igv_types>
                 ) {
    // Estados para los campos
    var purchase_affectation_igv_type_id by remember { mutableStateOf(state.purchase_affectation_igv_type_id) }
    var purchase_unit_price by remember { mutableStateOf(state.purchase_unit_price) }
    var percentage_of_profit by remember { mutableStateOf(state.percentage_of_profit) }
    var suggestedSalePrice by remember { mutableStateOf("0.00") }

    var expandedAffectationPurchase by remember { mutableStateOf(false) }

    val selectedAffectationPurchase = affectation_igv_types.find { it.id == purchase_affectation_igv_type_id }

    // Actualizar estado global cuando cambien los valores
    LaunchedEffect(purchase_affectation_igv_type_id, purchase_unit_price, percentage_of_profit) {
        onStateChange(state.copy(
            purchase_affectation_igv_type_id = purchase_affectation_igv_type_id,
            purchase_unit_price = purchase_unit_price,
            percentage_of_profit = percentage_of_profit
        ))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Cabecera mejorada
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFF5F5F5)
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 0.dp
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF003366)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = "Información de Compras",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Text(
                        text = "Configure los datos de compra del producto",
                        color = Color.Gray,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        // Campo: Tipo de afectación (compra)
        ExposedDropdownMenuBox(
            expanded = expandedAffectationPurchase,
            onExpandedChange = { expandedAffectationPurchase = !expandedAffectationPurchase }
        ) {
            OutlinedTextField(
                value = selectedAffectationPurchase?.description ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Affectacion") },
                placeholder = { Text("Seleccione Afectacion igv") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedAffectationPurchase) },
                modifier = Modifier.menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expandedAffectationPurchase,
                onDismissRequest = { expandedAffectationPurchase = false }
            ) {
                affectation_igv_types.forEach { affectation_igv_types ->
                    DropdownMenuItem(
                        text = { Text(affectation_igv_types.description) },
                        onClick = {
                            //warehouse_id = warehouse.id.toString()
                            purchase_affectation_igv_type_id = affectation_igv_types.id
                            expandedAffectationPurchase = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Fila: Precio unitario (compra) y Porcentaje de ganancia
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Precio unitario (compra)
            TextFieldWithLabel(
                value = purchase_unit_price,
                onValueChange = {
                    purchase_unit_price = it
                    updateSuggestedPrice(purchase_unit_price, percentage_of_profit) { suggested ->
                        suggestedSalePrice = suggested
                    }
                },
                label = "Precio unitario (compra)",
                placeholder = "0.00",
                modifier = Modifier.weight(1f)
            )

            // Porcentaje de ganancia
            TextFieldWithLabel(
                value = percentage_of_profit,
                onValueChange = {
                    percentage_of_profit = it
                    updateSuggestedPrice(purchase_unit_price, percentage_of_profit) { suggested ->
                        suggestedSalePrice = suggested
                    }
                },
                label = "Porcentaje de ganancia",
                placeholder = "0",
                modifier = Modifier.weight(1f)
            )
        }

        // Mostrar precio calculado si hay valores válidos

        // Precio de venta sugerido
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Text(
                text = "Precio de venta sugerido",
                color = Color.Black,
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(Color.LightGray)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "S/. $suggestedSalePrice",
                    color = Color.Black,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// Función para calcular el precio de venta sugerido
private fun updateSuggestedPrice(
    purchasePrice: String,
    profitPercentage: String,
    onCalculated: (String) -> Unit
) {
    val purchase = purchasePrice.toDoubleOrNull() ?: 0.0
    val percentage = profitPercentage.toDoubleOrNull() ?: 0.0

    if (purchase > 0 && percentage >= 0) {
        val salePrice = purchase * (1 + percentage / 100)
        onCalculated("%.2f".format(salePrice))
    } else {
        onCalculated("0.00")
    }
}