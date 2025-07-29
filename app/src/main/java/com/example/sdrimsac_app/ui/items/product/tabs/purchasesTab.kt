package com.example.sdrimsac_app.ui.items.product.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sdrimsac_app.models.Affectation_igv_types
import com.example.sdrimsac_app.models.ItemsForm
import com.example.sdrimsac_app.ui.components.SelectorTarjeta
import com.example.sdrimsac_app.ui.components.TextFieldTarjeta

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurchasesTab(state: ItemsForm,
                 onStateChange: (ItemsForm) -> Unit,
                 affectation_igv_types: List<Affectation_igv_types>
                 ) {
    // Estados para los campos
    var purchase_affectation_igv_type_id by remember { mutableStateOf(if (state.purchase_affectation_igv_type_id.isNullOrEmpty()) "10" else state.purchase_affectation_igv_type_id) }
    var purchase_unit_price by remember { mutableStateOf(if (state.purchase_unit_price.isNullOrEmpty()) "0" else state.purchase_unit_price) }
    var percentage_of_profit by remember { mutableStateOf(state.percentage_of_profit) }
    var suggestedSalePrice by remember { mutableStateOf("0.00") }

    val selectedAffectationPurchase = affectation_igv_types.find { it.id == purchase_affectation_igv_type_id }

    // Actualizar estado global cuando cambien los valores
    LaunchedEffect(purchase_affectation_igv_type_id, purchase_unit_price, percentage_of_profit) {
        onStateChange(state.copy(
            purchase_affectation_igv_type_id = purchase_affectation_igv_type_id,
            purchase_unit_price = purchase_unit_price,
            percentage_of_profit = percentage_of_profit
        ))
    }

    // Sincronizar con cambios externos del estado
    LaunchedEffect(state.purchase_unit_price) {
        if (!state.purchase_unit_price.isNullOrEmpty() && state.purchase_unit_price != purchase_unit_price) {
            purchase_unit_price = state.purchase_unit_price
        }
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
                Column {
                    Text(
                        text = "Información de Compras",
                        color = Color(0xFF003366),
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

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SelectorTarjeta(
                label = "Affectacion",
                valorSeleccionado = selectedAffectationPurchase?.description ?: "Seleccione Afectacion igv",
                opciones = affectation_igv_types.map { it.description },
                onValorSeleccionado = { selectedDescription ->
                    affectation_igv_types.firstOrNull { it.description == selectedDescription }?.let { affectation ->
                        purchase_affectation_igv_type_id = affectation.id
                    }
                },
                icono = Icons.Default.Receipt, // Icono de recibo/ticket
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Fila: Precio unitario (compra) y Porcentaje de ganancia
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {

            TextFieldTarjeta(
                value = purchase_unit_price,
                onValueChange = { newValue ->
                    purchase_unit_price = if (newValue.isEmpty()) "0" else newValue
                },
                label = "Precio U.",
                placeholder = "0.00",
                modifier = Modifier.weight(1f) .padding(end = 8.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
            )

            TextFieldTarjeta(
                value = percentage_of_profit,
                onValueChange = {
                    percentage_of_profit = it
                    updateSuggestedPrice(purchase_unit_price, percentage_of_profit) { suggested ->
                        suggestedSalePrice = suggested
                    }
                },
                label = "Porcentaje",
                placeholder = "0",
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
            )
        }

        // Precio de venta sugerido
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Text(
                text = "Precio de venta sugerido",
                color = Color(0xFF003366),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(Color(0xFF003366).copy(alpha = 0.1f), shape = RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "S/. $suggestedSalePrice",
                    color = Color(0xFF003366),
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