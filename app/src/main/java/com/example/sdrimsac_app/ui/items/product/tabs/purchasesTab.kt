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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sdrimsac_app.ui.items.product.ProductFormState
import com.example.sdrimsac_app.ui.items.product.TextFieldWithLabel
import com.example.sdrimsac_app.ui.items.product.TextFieldWithLabelNumber

@Composable
fun PurchasesTab(
    state: ProductFormState,
    onStateChange: (ProductFormState) -> Unit
) {
    // Estados para los campos
    var affectationType by remember { mutableStateOf(state.purchaseAffectation) }
    var purchaseUnitPrice by remember { mutableStateOf(state.purchaseUnitPrice) }
    var profitPercentage by remember { mutableStateOf(state.profitPercentage) }

    // Calcular precio sugerido
    val suggestedPrice = remember(purchaseUnitPrice, profitPercentage) {
        val purchase = purchaseUnitPrice.toDoubleOrNull() ?: 0.0
        val percentage = profitPercentage.toDoubleOrNull() ?: 0.0
        if (purchase > 0 && percentage >= 0) {
            purchase * (1 + percentage / 100)
        } else {
            0.0
        }
    }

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
        TextFieldWithLabel(
            value = affectationType,
            onValueChange = { affectationType = it },
            label = "Tipo de afectación (compra)",
            placeholder = "Seleccione tipo de afectación",
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Tarjeta para campos numéricos
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Cálculo de Precios",
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    color = Color(0xFF003366),
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Precio unitario (compra) - Solo números con decimales
                    Column(modifier = Modifier.weight(1f)) {
                        TextFieldWithLabelNumber(
                            value = purchaseUnitPrice,
                            onValueChange = { newValue ->
                                // Filtrar solo números y un punto decimal
                                val filtered = newValue.filter { char ->
                                    char.isDigit() || (char == '.' && !purchaseUnitPrice.contains('.'))
                                }
                                purchaseUnitPrice = filtered
                            },
                            label = "Precio unitario (compra)",
                            placeholder = "0.00",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Porcentaje de ganancia - Solo números enteros
                    Column(modifier = Modifier.weight(1f)) {
                        TextFieldWithLabelNumber(
                            value = profitPercentage,
                            onValueChange = { newValue ->
                                // Filtrar solo números
                                val filtered = newValue.filter { it.isDigit() }
                                profitPercentage = filtered
                            },
                            label = "Porcentaje de ganancia (%)",
                            placeholder = "0",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Mostrar precio calculado si hay valores válidos
        if (suggestedPrice > 0) {
            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE8F5E9)
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 0.dp
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Precio de venta sugerido",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                            Text(
                                text = "S/. ${"%.2f".format(suggestedPrice)}",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Desglose del cálculo
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Color.White.copy(alpha = 0.5f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Precio de compra:",
                                fontSize = 13.sp,
                                color = Color(0xFF555555)
                            )
                            Text(
                                "S/. ${purchaseUnitPrice}",
                                fontSize = 13.sp,
                                color = Color(0xFF555555)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Ganancia (${profitPercentage}%):",
                                fontSize = 13.sp,
                                color = Color(0xFF555555)
                            )
                            Text(
                                "S/. ${"%.2f".format(suggestedPrice - (purchaseUnitPrice.toDoubleOrNull() ?: 0.0))}",
                                fontSize = 13.sp,
                                color = Color(0xFF555555)
                            )
                        }
                    }
                }
            }
        }

        // Sección de resumen
        Spacer(modifier = Modifier.height(24.dp))

    }
}
