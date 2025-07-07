package com.example.sdrimsac_app.ui.dispatches

import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.sdrimsac_app.R
import com.example.sdrimsac_app.ViewModel.DispatchesViewModel
import com.example.sdrimsac_app.ViewModel.QotationsViewModel
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.models.Dispatches
import com.example.sdrimsac_app.models.Qotations
import com.example.sdrimsac_app.ui.cash.ActionButton
import com.example.sdrimsac_app.ui.documents.DocumentsOption
import com.example.sdrimsac_app.ui.invoice.AutoScrollingTextSimple


@Composable
fun DispatchesScreen(navController: NavHostController, DispatchesViewModel: DispatchesViewModel) {

    var searchText by remember { mutableStateOf("") }
    val context = LocalContext.current
    var openForm by remember { mutableStateOf(false) }
    var formKey by remember { mutableStateOf(0) }
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", null)

    //val pdfResponse by DocumentViewModel.pdfResponse.observeAsState()
    var showPdfDialog by remember { mutableStateOf(false) }
    var pdfFilePath by remember { mutableStateOf<String?>(null) }
    var printAfterDownload by remember { mutableStateOf(false) }

    val dispatches by DispatchesViewModel.dispatches.observeAsState(emptyList())

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        Log.d("cotizacion", "Token obtenido en LaunchedEffect: $token")
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            DispatchesViewModel.RecordDispatches(token, fqdn)
        } else {
            Log.e("PersonsScreen", "Token o FQDN no encontrado o vacío en LaunchedEffect")
        }
    }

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
                    text = "GUIAS DE REMISION",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.ShoppingBasket,
                    contentDescription = "guias de remision",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // Card decorativo o para Tabs (opcional)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 0.dp, vertical = 0.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF003366)),
            shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
        ) {
            // puedes colocar tabs o filtros aquí si deseas
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Lista de cotizaciones
        val fqdn = getSavedFqdn(context) ?: ""
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp)
        ) {
            items(dispatches) { doc ->
                DispatchesCard(
                    doc = doc,
                    DispatchesViewModel = DispatchesViewModel,
                    fqdn = fqdn,
                    token = token,
                )
            }
        }
    }

}

@Composable
fun DispatchesCard(
    doc: Dispatches,
    DispatchesViewModel: DispatchesViewModel,
    fqdn: String,
    token: String? = null,
) {

    var showOptionsDialog by remember { mutableStateOf(false) }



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
            // Header con estado y número de document
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusChip(status = doc.state_type_description ?: "Desconocido")

                Text(
                    text = doc.number,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Row principal: Información a la izquierda, Iconos a la derecha
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Información completa (lado izquierdo)
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    // Información del cliente
                    CustomerInfoSection(doc = doc)

                    Spacer(modifier = Modifier.height(10.dp))

                    // Información del documento
                    DocumentInfoSection(doc = doc)
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Acciones (lado derecho)
                ActionButtonsSection(
                    onPdfClick = {
                        DispatchesViewModel.obtenerPdf(token ?: "", fqdn, doc.external_id)
                    },
                    onOptionsClick  = { showOptionsDialog = true },
                    onWhatsAppClick = { /* Implementar */ },
                    onPrintClick = {
                        // Aquí puedes implementar la lógica para imprimir
                        Log.d("DispatchesCard", "Imprimir documento: ${doc.external_id}")
                    }

                )
            }
        }
    }
}


@Composable
private fun CustomerInfoSection(doc: Dispatches) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFFf0f6ff),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            AutoScrollingTextSimple(
                text = doc.customer_name ?: "Cliente no especificado",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
        }

        if (!doc.customer_number.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Badge,
                    contentDescription = null,
                    tint = Color(0xFF6a6a6a),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${doc.customer_number}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF6a6a6a), // Color azul oscuro
                )
            }
        }
    }
}

@Composable
private fun DocumentInfoSection(doc: Dispatches) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFFf8fbff),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp)
    ) {
        // Total y Fecha en la misma fila
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = doc.number,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Total (lado izquierdo)
            /*InfoItem(
                icon = ImageVector.vectorResource(id = R.drawable.sol), // Asegúrate de tener este icono en tu proyecto
                label = "Total",
                value = "${doc.total ?: "0.00"} ",
                isHighlighted = true
            )*/

            // Fecha (lado derecho)
            InfoItem(
                icon = Icons.Default.Schedule,
                label = "Fecha",
                value = "${doc.date_of_issue ?: ""}"
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Vendedor (fila separada)
        /*InfoItem(
            icon = Icons.Default.Person,
            label = "Usuario",
            value = doc.user_name ?: "No especificado"
        )*/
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
                fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal,
                color = if (isHighlighted) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun StatusChip(status: String) {
    val (backgroundColor, textColor) = when (status) {
        "Aceptado" -> Pair(Color(0xFF4CAF50), Color.White)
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
private fun ActionButtonsSection(
    onPdfClick: () -> Unit,
    onOptionsClick : () -> Unit,
    onWhatsAppClick: () -> Unit,
    onPrintClick: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ActionButton(
            icon = Icons.Default.PictureAsPdf,
            contentDescription = "PDF",
            tint = Color(0xFFE53E3E),
            onClick = onPdfClick
        )

        ActionButton(
            icon = ImageVector.vectorResource(id = R.drawable.whatsapp), // Asegúrate de tener este icono en tu proyecto
            contentDescription = "WhatsApp",
            tint = Color(0xFF25D366),
            onClick = onWhatsAppClick
        )

        ActionButton(
            icon = Icons.Default.Print,
            contentDescription = "Imprimir",
            tint = Color(0xFF848484),
            onClick = onPrintClick // Usar el callback aquí
        )

        ActionButton(
            icon = ImageVector.vectorResource(id = R.drawable.puntos), // Asegúrate de tener este icono en tu proyecto
            contentDescription = "Puntos",
            tint = Color(0xFF003366),
            onClick = onOptionsClick
        )
    }
}

@Composable
private fun ActionButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = tint.copy(alpha = 0.1f),
        modifier = Modifier
            .size(44.dp)
            .clickable { onClick() }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

