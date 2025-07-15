package com.example.sdrimsac_app.ui.purchases

import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.sdrimsac_app.R
import com.example.sdrimsac_app.ViewModel.PurchaseViewModel
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.models.Purchases
import com.example.sdrimsac_app.ui.components.AutoScrollingTextSimple
import com.example.sdrimsac_app.ui.components.EmptyListMessage
import com.example.sdrimsac_app.ui.components.LoadingDataCard
import com.example.sdrimsac_app.ui.components.LoadingTimeoutCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull


@Composable
fun PurchasesScreen(navController: NavController, PurchaseViewModel: PurchaseViewModel) {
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
                    text = "COMPRAS",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp)) // Espacio reducido entre texto e icono
                Icon(
                    imageVector = Icons.Default.PointOfSale,
                    contentDescription = "Caja",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
            // Icono a la derecha
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(Color.White)
                    .weight(0.2f)
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = {
                        navController.navigate("createPurchases") // Navegar a la pantalla de creación de guías de remisión
                    },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "purchase",
                        tint = Color(0xFF003366),
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }

        // Contenido principal
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            PurcharseCardScreen(PurcharseViewModel = PurchaseViewModel)
        }
    }
}

@Composable
fun PurcharseCardScreen (
    PurcharseViewModel: PurchaseViewModel
) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", null)

    val purchases by PurcharseViewModel.purchases.observeAsState(emptyList())

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        Log.d("PurchasesScreen", "Token obtenido en LaunchedEffect: $token")
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            PurcharseViewModel.RecordPurchases(token, fqdn)
        } else {
            Log.e("PurchasesScreen", "Token o fqdn no disponibles")
        }
    }

    val fqdn = getSavedFqdn(context) ?: ""

    // Nuevo estado para controlar el tiempo de carga
    var isLoading by remember { mutableStateOf(true) }
    var isDataLoaded by remember { mutableStateOf(false) }
    var retryTrigger by remember { mutableStateOf(0) }

    // Efecto para manejar la carga y reintentos
    LaunchedEffect(retryTrigger) {
        isLoading = true
        isDataLoaded = false

        try {
            token?.let { t ->
                PurcharseViewModel.RecordPurchases(t, fqdn)
            }

            // Esperar mientras la lista esté vacía (hasta 3 segundos)
            withTimeoutOrNull(3000) {
                while(purchases.isEmpty()) {
                    delay(100)
                }
            }

            // Marcar como cargado INDEPENDIENTEMENTE de si hay datos o no
            isDataLoaded = true
        } catch (e: Exception) {
            Log.e("PurchasesScreen", "Error al cargar datos: ${e.message}")
        } finally {
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9)),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        if (isLoading) {
            LoadingDataCard()
        } else {
            when {
                // 1. Si hay datos: mostrar lista
                purchases.isNotEmpty() -> {
                    LazyColumn {
                        items(purchases) { doc ->
                            PurcharseCard(
                                doc = doc,
                                PurcharseViewModel = PurcharseViewModel,
                                fqdn = fqdn,
                                token = token,
                            )
                        }
                    }
                }
                // 2. Si no hay datos PERO la carga fue exitosa: mostrar mensaje vacío
                isDataLoaded && purchases.isEmpty() -> {
                    EmptyListMessage(itemName = "Compra")
                }
                // 3. Si hugo error o timeout: mostrar opción de reintento
                else -> {
                    LoadingTimeoutCard(onRetry = { retryTrigger++ })
                }
            }
        }
    }
}

@Composable
fun PurcharseCard(
    doc: Purchases,
    PurcharseViewModel: PurchaseViewModel,
    fqdn: String,
    token: String? = null
) {
    var showOptionsDialog by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .padding(vertical = 8.dp, horizontal = 8.dp)
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Row principal: Información a la izquierda, Iconos a la derecha
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                StatusChip(status = doc.state_type_payment_description ?: "Desconocido")

                Text(
                    text = doc.number,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Información de la compra a la izquierda, Iconos a la derecha
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Información de la compra
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    // Información del proveedor
                    CustomerInfoSection(doc = doc)

                    Spacer(modifier = Modifier.height(10.dp))

                    // Información de la compra
                    PurchaseInfoSection(doc = doc)
                }
            }
        }
    }
}

@Composable
private fun StatusChip(status: String) {
    val (backgroundColor, textColor) = when (status) {
        "Pagado" -> Pair(Color(0xFF4CAF50), Color.White)
        "Rechazado" -> Pair(Color(0xFFE53E3E), Color.White)
        "Enviado" -> Pair(Color(0xFFEAD638), Color.Black)
        "Por anular" -> Pair(Color(0xFFEAD638), Color.Black)
        "Anulado" -> Pair(Color(0xFFE53E3E), Color.White)
        else -> Pair(Color(0xFF848484), Color.White)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = backgroundColor,
        modifier = Modifier.padding(0.dp)
    ) {
        Text(
            text = status,
            color = textColor,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold
            ),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun CustomerInfoSection(doc: Purchases) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFF003366).copy(alpha = 0.16f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = Color(0xFF003366),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            AutoScrollingTextSimple(
                text = doc.supplier_name ?: "Proveedor no disponible",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
        }
        if (!doc.supplier_number.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Badge,
                    contentDescription = null,
                    tint = Color(0xFF003366),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${doc.supplier_number}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF003366),
                )
            }
        }
    }
}

@Composable
private fun PurchaseInfoSection(doc: Purchases) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFF003366).copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            InfoItem(
                icon = ImageVector.vectorResource(id = R.drawable.sol),
                label = "Total",
                value = doc.total ?: "0.00",
//                isHighlighted = true
            )
            InfoItem(
                icon = Icons.Default.Schedule,
                label = "Fecha de emisión",
                value = "${doc.date_of_issue ?: ""} ${(doc.time_of_issue ?: "").take(5)}"
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            InfoItem(
                icon = Icons.Default.Person,
                label = "Usuario",
                value = doc.user_name ?: "Desconocido",
            )
        }
    }
}

@Composable
private fun InfoItem(
    icon: ImageVector,
    label: String,
    value: String,
    isHighlighted: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isHighlighted) MaterialTheme.colorScheme.primary
            else Color(0xFF6a6a6a),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF6a6a6a), // Color gris oscuro
            )
            AutoScrollingTextSimple(
                text = value,
                fontSize = if (isHighlighted) 16.sp else 14.sp,
                fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.SemiBold,
                color = if (isHighlighted) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}