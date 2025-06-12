package com.example.sdrimsac_app.ui.items.product.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sdrimsac_app.ui.items.product.ProductFormState
import com.example.sdrimsac_app.ui.items.product.TextFieldWithLabel

@Composable
fun PurchasesTab(state: ProductFormState,
                 onStateChange: (ProductFormState) -> Unit) {
    // Estados para los campos
    var affectationType by remember { mutableStateOf(state.purchaseAffectation) }
    var purchaseUnitPrice by remember { mutableStateOf(state.purchaseUnitPrice) }
    var profitPercentage by remember { mutableStateOf(state.profitPercentage) }
    var suggestedSalePrice by remember { mutableStateOf("0.00") }

    // Actualizar estado global cuando cambien los valores
    LaunchedEffect(affectationType, purchaseUnitPrice, profitPercentage) {
        onStateChange(state.copy(
            purchaseAffectation = affectationType,
            purchaseUnitPrice = purchaseUnitPrice,
            profitPercentage = profitPercentage
        ))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Título de la sección
        Text(
            text = "Información de Compras",
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Campo: Tipo de afectación (compra)
        TextFieldWithLabel(
            value = affectationType,
            onValueChange = { affectationType = it },
            label = "Tipo de afectación (compra)",
            placeholder = "Seleccione tipo de afectación"
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Fila: Precio unitario (compra) y Porcentaje de ganancia
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Precio unitario (compra)
            TextFieldWithLabel(
                value = purchaseUnitPrice,
                onValueChange = {
                    purchaseUnitPrice = it
                    updateSuggestedPrice(purchaseUnitPrice, profitPercentage) { suggested ->
                        suggestedSalePrice = suggested
                    }
                },
                label = "Precio unitario (compra)",
                placeholder = "0.00",
                modifier = Modifier.weight(1f)
            )

            // Porcentaje de ganancia
            TextFieldWithLabel(
                value = profitPercentage,
                onValueChange = {
                    profitPercentage = it
                    updateSuggestedPrice(purchaseUnitPrice, profitPercentage) { suggested ->
                        suggestedSalePrice = suggested
                    }
                },
                label = "Porcentaje de ganancia",
                placeholder = "0",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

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