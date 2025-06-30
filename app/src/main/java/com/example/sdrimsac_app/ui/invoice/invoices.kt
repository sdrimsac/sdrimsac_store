package com.example.sdrimsac_app.ui.invoice

import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.compose.material3.Card
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.sdrimsac_app.ViewModel.DocumentViewModel
import com.example.sdrimsac_app.getSavedFqdn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Whatsapp
import com.example.sdrimsac_app.models.Documents
import androidx.compose.material3.CardDefaults
import java.io.File
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun InvoiceScreen(navController: NavHostController, DocumentViewModel: DocumentViewModel) {

    var searchText by remember { mutableStateOf("") }
    val context = LocalContext.current
    var openForm by remember { mutableStateOf(false) }
    var formKey by remember { mutableStateOf(0) }
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", null)

    val pdfResponse by DocumentViewModel.pdfResponse.observeAsState()
    var showPdfDialog by remember { mutableStateOf(false) }
    var pdfFilePath by remember { mutableStateOf<String?>(null) }

    val documents by DocumentViewModel.documents.observeAsState(emptyList())

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        Log.d("documents", "Token obtenido en LaunchedEffect: $token")
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            DocumentViewModel.RecordDocuments(token, fqdn)
        } else {
            Log.e("PersonsScreen", "Token o FQDN no encontrado o vacío en LaunchedEffect")
        }
    }

    LaunchedEffect(pdfResponse) {
        pdfResponse?.let { body ->
            //val context = LocalContext.current
            val file = File(context.cacheDir, "temp.pdf")
            file.outputStream().use { output -> body.byteStream().copyTo(output) }
            pdfFilePath = file.absolutePath
            showPdfDialog = true
        }
    }

    if (showPdfDialog && pdfFilePath != null) {
        PdfTicketDialog(
            pdfFilePath = pdfFilePath!!,
            onDismiss = { showPdfDialog = false }
        )
    }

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
                .padding(24.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            //Spacer(modifier = Modifier.height(48.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFEEEEF5))
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("CP", "NV", "COT", "GR", "GT").forEach { tab ->
                    Text(
                        text = tab,
                        modifier = Modifier
                            .padding(8.dp)
                            .background(Color.White, shape = RoundedCornerShape(20.dp))
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            val fqdn = getSavedFqdn(context) ?: ""
            LazyColumn {
                items(documents) { doc ->
                    DocumentCard(doc, DocumentViewModel, fqdn, token)
                }
            }


        }
    }
}

@Composable
fun InvoiceOption(icon: ImageVector, text: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(120.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Contenedor circular para el icono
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
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

@Composable
fun DocumentCard(doc: Documents, DocumentViewModel: DocumentViewModel, fqdn: String, token: String? = null) {

    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(text = doc.customer_name ?: "", fontWeight = FontWeight.Bold)
                    Text(text = "RUC: ${doc.customer_number ?: ""}")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(text = " ${doc.date_of_issue ?: ""}")
                        Text(text = " ${doc.time_of_issue ?: ""}")
                    }
                    Text(text = "Total: S/ ${doc.total ?: ""}", fontWeight = FontWeight.Bold)
                    Text(text = "Vend.: ${doc.user_name}")
                    Text(text = "Tipo de pago: ${doc.paymentType ?: "Efectivo"}")
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = doc.full_number, color = Color.Red, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.PictureAsPdf,
                            contentDescription = "PDF",
                            tint = Color.Red,
                            modifier = Modifier
                                .clickable {
                                    // Aquí lanzas la petición para obtener el PDF
                                    // Por ejemplo:
                                     DocumentViewModel.obtenerPdf(token ?: "", fqdn, doc.external_id)
                                }
                        )
                        Icon(Icons.Default.Share, contentDescription = "Compartir")
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Email, contentDescription = "Email", tint = Color.Yellow)
                        Icon(Icons.Default.Whatsapp, contentDescription = "WhatsApp", tint = Color.Green)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Print, contentDescription = "Print")
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = when (doc.state_type_description ?: "") {
                            "Aceptado" -> Color(0xFF4CAF50)
                            "Rechazado" -> Color.Black
                            else -> Color.Gray
                        },
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = doc.state_type_description ?: "Estado Desconocido",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}