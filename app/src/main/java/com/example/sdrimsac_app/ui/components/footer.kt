package com.example.sdrimsac_app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.DpOffset
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.sdrimsac_app.getSavedFqdn
import java.util.Calendar

@Composable
fun AppFooter(
    navController: NavController,  // Añadimos navController como parámetro
    modifier: Modifier = Modifier,
    text: String = "Copyright ©"
) {
    val currentYear = Calendar.getInstance().get(Calendar.YEAR).toString()
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val fullDomain = getSavedFqdn(context) // "demo.sdrclientes.site"
    val baseDomain = extractBaseDomain(fullDomain) // "sdrclientes.site"
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Texto de copyright (izquierda)
        Text(
            text = "$text $currentYear Sdrimsac Solutions.",
            fontSize = 12.sp,
            color = Color.White,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .weight(1f)
                .padding(start = 16.dp)
        )

        // Imagen del sistema (derecha)
        Box(
            modifier = Modifier
                .padding(end = 16.dp)
                .clickable { expanded = true }
                .width(90.dp)
                .background(Color(0xFF003366).copy(alpha = 1.5f), shape = RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.CenterEnd
        ) {
            val aspectRatio = 700f / 300f // 700:300

            AsyncImage(
                model = "https://${baseDomain}/acorn/img/profile/store.png",
                contentDescription = "Logo Sistema",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspectRatio),
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .width(240.dp)
                    .background(
                        color = MaterialTheme.colorScheme.background,
                        shape = RoundedCornerShape(8.dp) // Bordes más redondeados
                    )
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp) // Bordes redondeados consistentes
                    )
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(8.dp),
                        ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                    ),
                offset = DpOffset(x = (-16).dp, y = 8.dp)
            ) {
                // Elemento del menú con diseño mejorado
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    text = "Volver a verificador",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    },
                    onClick = {
                        expanded = false
                        navController.navigate("mainScreen") { popUpTo(0) }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .clip(RoundedCornerShape(8.dp)) // Bordes redondeados para el item
                        .background(
                            color = if (isSystemInDarkTheme())
                                MaterialTheme.colorScheme.background
                            else
                                Color.Transparent
                        )
                )

                // Divider con bordes redondeados
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(1.dp)
                        .background(
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                            RoundedCornerShape(50.dp)
                        )
                )

                // Puedes agregar más elementos aquí con el mismo estilo
            }
        }
    }
}

fun extractBaseDomain(fullDomain: String?): String {
    return fullDomain?.let {
        // Dividir el dominio en partes usando el punto como separador
        val parts = it.split(".")

        // Tomar las últimas 2 o 3 partes dependiendo del dominio
        when {
            parts.size >= 3 -> parts.takeLast(2).joinToString(".")
            parts.size == 2 -> parts.joinToString(".")
            else -> it // Devolver el original si no cumple
        }
    } ?: "sdrclientes.site" // Valor por defecto si es nulo
}