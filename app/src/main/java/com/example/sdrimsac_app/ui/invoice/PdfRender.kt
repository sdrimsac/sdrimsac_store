package com.example.sdrimsac_app.ui.invoice

import androidx.compose.material3.AlertDialog
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import java.io.File
import android.os.Environment
import java.io.FileInputStream
import java.io.FileOutputStream
import android.widget.Toast
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth

@Composable
fun PdfTicketDialog(pdfFilePath: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(pdfFilePath) {
        val file = File(pdfFilePath)
        val fileDescriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        val renderer = PdfRenderer(fileDescriptor)
        val page = renderer.openPage(0)
        val bmp = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
        page.close()
        renderer.close()
        fileDescriptor.close()
        bitmap = bmp
    }

    fun copiarPdfADescargas() {
        try {
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val destino = File(downloadsDir, "ticket.pdf")
            val origen = File(pdfFilePath)
            FileInputStream(origen).use { input ->
                FileOutputStream(destino).use { output ->
                    input.copyTo(output)
                }
            }
            Toast.makeText(context, "PDF guardado en Descargas", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Error al guardar PDF", Toast.LENGTH_SHORT).show()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Visualizar Ticket PDF") },
        text = {
            bitmap?.let {
                val ratio = it.width.toFloat() / it.height
                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = "PDF Ticket",
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(ratio)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        },
        dismissButton = {
            TextButton(onClick = { copiarPdfADescargas() }) { Text("Descargar") }
        }
    )
}