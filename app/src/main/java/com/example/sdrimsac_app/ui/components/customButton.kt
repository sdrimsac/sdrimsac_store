package com.example.sdrimsac_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.example.sdrimsac_app.R

@Composable
fun ActionButtonsSection(
    onPdfClick: () -> Unit,
    onOptionsClick : () -> Unit,
    onWhatsAppClick: () -> Unit,
    onPrintClick: () -> Unit
) {
    // Calculamos la altura máxima para mostrar 3 botones
    val maxHeight = (46.dp * 3) + (8.dp * 2) // 108dp + 16dp = 124dp

    Box(
        modifier = Modifier
            .height(maxHeight) // Altura fija máxima
            .verticalScroll(rememberScrollState())
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ActionButton(
                icon = Icons.Default.PictureAsPdf,
                contentDescription = "PDF",
                tint = Color(0xFFE53E3E),
                onClick = onPdfClick
            )

            ActionButton(
                icon = ImageVector.vectorResource(id = R.drawable.whatsapp),
                contentDescription = "WhatsApp",
                tint = Color(0xFF25D366),
                onClick = onWhatsAppClick
            )

            ActionButton(
                icon = Icons.Default.Print,
                contentDescription = "Imprimir",
                tint = Color(0xFF848484),
                onClick = onPrintClick
            )

            ActionButton(
                icon = ImageVector.vectorResource(id = R.drawable.puntos),
                contentDescription = "Opciones",
                tint = Color(0xFF003366),
                onClick = onOptionsClick
            )
        }
    }
}

@Composable
fun ActionButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .background(color = tint.copy(alpha = 0.1f), shape = CircleShape)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier
                .size(30.dp)
                .clickable { onClick() }
        )
    }
}