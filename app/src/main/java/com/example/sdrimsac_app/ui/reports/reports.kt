package com.example.sdrimsac_app.ui.reports

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import com.example.sdrimsac_app.R

@Composable
fun ReportsScreen(navController: NavHostController) {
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
                    text = "REPORTES",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp)) // Espacio reducido entre texto e icono
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = "Reporte",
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
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    ReportsOption(
                        icon = ImageVector.vectorResource(id = R.drawable.excel),
                        text = "Reporte Contable",
                        onClick = { navController.navigate("acountings") }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    ReportsOption(
                        icon = Icons.Default.CreditCard,
                        text = "Reporte Métodos de Pago",
                        onClick = { navController.navigate("methodReport") }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    ReportsOption(
                        icon = Icons.Default.MonetizationOn,
                        text = "Reporte Créditos",
                        onClick = { navController.navigate("creditsReport") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Fila inferior
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    ReportsOption(
                        icon = Icons.Default.CalendarMonth,
                        text = "Reporte Diario - Crédito",
                        onClick = { navController.navigate("dailyCredits") }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    ReportsOption(
                        icon = Icons.Default.House,
                        text = "Consolidado Créditos",
                        onClick = { navController.navigate("consolidateCredits") }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    ReportsOption(
                        icon = Icons.Default.AttachMoney,
                        text = "Ganancias Hogar / Efectivo",
                        onClick = { navController.navigate("earningsHomeCash") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Fila inferior
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    ReportsOption(
                        icon = Icons.Default.TrendingUp,
                        text = "Reporte Ganancias",
                        onClick = { navController.navigate("earnings") }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    ReportsOption(
                        icon = Icons.Default.TrendingUp,
                        text = "Reporte Ganancias Exportable",
                        onClick = { navController.navigate("exportableProfits") }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    ReportsOption(
                        icon = Icons.Default.Money,
                        text = "Stock Valorizado de Productos",
                        onClick = { navController.navigate("valuedStockProducts") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    ReportsOption(
                        icon = ImageVector.vectorResource(id = R.drawable.users),
                        text = "Reporte Productos x Clientes",
                        onClick = { navController.navigate("productsCustomers") }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    ReportsOption(
                        icon = ImageVector.vectorResource(id = R.drawable.box_open),
                        text = "Stock Mínimo",
                        onClick = { navController.navigate("minimumStock") }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    ReportsOption(
                        icon = ImageVector.vectorResource(id = R.drawable.box_open),
                        text = "Stock de Productos",
                        onClick = { navController.navigate("stockProducts") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    ReportsOption(
                        icon = ImageVector.vectorResource(id = R.drawable.kardex),
                        text = "Kardex",
                        onClick = { navController.navigate("kardex") }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    ReportsOption(
                        icon = ImageVector.vectorResource(id = R.drawable.barcode),
                        text = "Venta de Series",
                        onClick = { navController.navigate("seriesSale") }
                    )
                }
                // Espaciador (5%)
                Spacer(modifier = Modifier.weight(0.05f))
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    ReportsOption(
                        icon = Icons.Default.Description,
                        text = "Productos Vendidos Boleta y Factura",
                        onClick = { navController.navigate("productsSoldReceiptInvoice") }
                    )
                }

            }

            Spacer(modifier = Modifier.height(48.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Primer elemento (30%)
                Box(modifier = Modifier.weight(0.3f)) {
                    ReportsOption(
                        icon = Icons.Default.Description,
                        text = "Productos Vendidos Nota de venta",
                        onClick = { navController.navigate("productsSoldSalesNote") }
                    )
                }
            }
        }
    }
}

@Composable
fun ReportsOption(icon: ImageVector, text: String, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = tween(100),
        label = "buttonScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(
                    bounded = true,
                    radius = 100.dp,
                    color = Color(0x66003366)
                ),
                onClick = onClick
            )
            .scale(scale)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = text,
                    tint = Color(0xFF003366),
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF003366),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}