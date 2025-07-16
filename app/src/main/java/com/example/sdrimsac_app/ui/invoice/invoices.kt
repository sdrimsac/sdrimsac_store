package com.example.sdrimsac_app.ui.invoice

import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesomeMotion
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.compose.material3.Card
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.sdrimsac_app.ViewModel.DocumentViewModel
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.draw.scale
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import com.example.sdrimsac_app.ViewModel.DispatchesViewModel
import com.example.sdrimsac_app.ViewModel.QotationsViewModel
import com.example.sdrimsac_app.ViewModel.SaleNoteViewModel
import com.example.sdrimsac_app.ui.dispatches.DispatchesCardScreen
import com.example.sdrimsac_app.ui.invoice.receipts_invoices.InvoicesReceiptsScreen
import com.example.sdrimsac_app.ui.invoice.sales_note.SalesNoteCardScreen
import com.example.sdrimsac_app.ui.qotations.QotationsCardScreen

@Composable
fun InvoiceScreen(navController: NavHostController, DocumentViewModel: DocumentViewModel, QotationsViewModel: QotationsViewModel, DispatchesViewModel: DispatchesViewModel, SaleNoteViewModel: SaleNoteViewModel) {

    // Estado para la pestaña seleccionada
    var selectedTab by remember { mutableStateOf("CP") }

    // Definir las pantallas para cada pestaña
    val tabScreens = mapOf(
        "CP" to @Composable {
            InvoicesReceiptsScreen(
                DocumentViewModel = DocumentViewModel, navController = navController,
            )
        },
        "NV" to @Composable {
            SalesNoteCardScreen(SaleNoteViewModel = SaleNoteViewModel, navController = navController)
        },
        "COT" to @Composable{
            QotationsCardScreen(
                QotationsViewModel = QotationsViewModel, navController = navController,
            )
        },
        "GR" to @Composable {
            DispatchesCardScreen(
                DispatchesViewModel = DispatchesViewModel, navController = navController,
            )
        },
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9)) // Espacio alrededor del contenido principal
    ) {
        // Encabezado mejorado
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF003366))
                .padding(vertical = 16.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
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
                    text = "LISTADO CPE",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp)) // Espacio reducido entre texto e icono
                Icon(
                    imageVector = Icons.Default.AutoAwesomeMotion,
                    contentDescription = "Listado CPE",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // Contenido principal
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 0.dp, horizontal = 0.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header con tabs mejorado
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 0.dp, vertical = 0.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF003366)),
                shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
            ) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    items(listOf("CP", "NV", "COT", "GR", "GT")) { tab ->
                        ModernTabButton(
                            text = tab,
                            isSelected = tab == selectedTab,
                            onClick = { selectedTab = tab }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Mostrar la pantalla correspondiente a la pestaña seleccionada
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                tabScreens[selectedTab]?.invoke()
            }
        }
    }
}

@Composable
fun ModernTabButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedElevation by animateDpAsState(
        targetValue = if (isSelected) 8.dp else 4.dp,
        animationSpec = tween(300),
        label = "elevation"
    )

    val animatedScale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )

    Card(
        modifier = modifier
            .scale(animatedScale)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = animatedElevation),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFF4A90E2) else Color.White
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .defaultMinSize(minWidth = 48.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = if (isSelected) Color.White else Color(0xFF003366),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}