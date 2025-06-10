package com.example.sdrimsac_app.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sdrimsac_app.R
import androidx.compose.foundation.clickable
import androidx.compose.material3.IconButton
import androidx.navigation.NavController
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.layout.ContentScale
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext

@Composable
fun LoginScreen(navController: NavController) {
    val pinState = remember { mutableStateOf("") }
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {
        // Imagen de fondo
        Image(
            painter = painterResource(id = R.drawable.fondo_inicio), // Reemplaza con tu recurso de fondo
            contentDescription = "Fondo de pantalla",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Transparent // Hacemos el Surface transparente
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Contenido principal centrado verticalmente
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Logo de la empresa con fondo blanco y tamaño ajustado
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.8f) // Ocupa 80% del ancho disponible
                            .aspectRatio(700f / 300f) // Mantiene relación de aspecto original (700:300 = 7:3)
                            .background(Color.Transparent, RoundedCornerShape(8.dp)) // Fondo blanco con esquinas redondeadas
                            .padding(8.dp), // Espacio interior
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_empresa),
                            contentDescription = "Logo de la empresa",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit // Ajusta la imagen manteniendo relación
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Nombre de la empresa
                    Text(
                        text = "SDRIMSAC",
                        style = TextStyle(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        color = Color.White,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            // Indicadores de PIN
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (i in 0 until 6) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(
                                                color = if (i < pinState.value.length) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    Color.Transparent
                                                }
                                            )
                                            .border(
                                                width = 1.5.dp,
                                                color = MaterialTheme.colorScheme.primary,
                                                shape = CircleShape
                                            )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Teclado numérico
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Fila 1: 1, 2, 3
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    for (i in 1..3) {
                                        PinButton(
                                            number = i.toString(),
                                            backgroundColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary,
                                            onPinButtonClick = {
                                                if (pinState.value.length < 6) {
                                                    pinState.value += i
                                                }
                                            }
                                        )
                                    }
                                }

                                // Fila 2: 4, 5, 6
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    for (i in 4..6) {
                                        PinButton(
                                            number = i.toString(),
                                            backgroundColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary,
                                            onPinButtonClick = {
                                                if (pinState.value.length < 6) {
                                                    pinState.value += i
                                                }
                                            }
                                        )
                                    }
                                }

                                // Fila 3: 7, 8, 9
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    for (i in 7..9) {
                                        PinButton(
                                            number = i.toString(),
                                            backgroundColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary,
                                            onPinButtonClick = {
                                                if (pinState.value.length < 6) {
                                                    pinState.value += i
                                                }
                                            }
                                        )
                                    }
                                }

                                // Fila 4: Borrar, 0, Confirmar
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    // Botón de borrar (rojo)
                                    PinButton(
                                        icon = R.drawable.ic_backspace,
                                        backgroundColor = Color(0xFFFF5252), // Rojo
                                        contentColor = Color.White,
                                        onPinButtonClick = {
                                            if (pinState.value.isNotEmpty()) {
                                                pinState.value = pinState.value.dropLast(1)
                                            }
                                        }
                                    )

                                    // Botón 0
                                    PinButton(
                                        number = "0",
                                        backgroundColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        onPinButtonClick = {
                                            if (pinState.value.length < 6) {
                                                pinState.value += "0"
                                            }
                                        }
                                    )

                                    PinButton(
                                        icon = R.drawable.ic_check,
                                        backgroundColor = Color(0xFF4CAF50), // Verde
                                        contentColor = Color.White,
                                        onPinButtonClick = {
                                            navController.navigate("homeScreen") // Navegar a la pantalla de inicio
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                // Fila de iconos en la parte inferior
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Icono WhatsApp
                    IconButton(
                        onClick = { /* Acción para WhatsApp */ },
                        modifier = Modifier.background(Color.White, CircleShape)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.whatsapp), // Reemplaza con tu recurso
                            contentDescription = "WhatsApp",
                            modifier = Modifier.size(30.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }


                    // Icono Facebook
                    IconButton(
                        onClick = { /* Acción para WhatsApp */ },
                        modifier = Modifier.background(Color.White, CircleShape)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.facebook), // Reemplaza con tu recurso
                            contentDescription = "WhatsApp",
                            modifier = Modifier.size(30.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Icono Instagram
                    IconButton(
                        onClick = { /* Acción para WhatsApp */ },
                        modifier = Modifier.background(Color.White, CircleShape)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.instagram), // Reemplaza con tu recurso
                            contentDescription = "WhatsApp",
                            modifier = Modifier.size(30.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Icono Web
                    IconButton(
                        onClick = {
                            // Abrir enlace web
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.sdrimsac.com"))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.background(Color.White, CircleShape)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.globe), // Reemplaza con tu recurso
                            contentDescription = "WhatsApp",
                            modifier = Modifier.size(30.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PinButton(
    number: String? = null,
    icon: Int? = null,
    backgroundColor: Color,
    contentColor: Color,
    onPinButtonClick: () -> Unit
) {
    val buttonSize = 70.dp

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(buttonSize)
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable { onPinButtonClick() }
    ) {
        if (number != null) {
            Text(
                text = number,
                style = TextStyle(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
            )
        } else if (icon != null) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = if (icon == R.drawable.ic_backspace) "Borrar" else "Confirmar",
                modifier = Modifier.size(30.dp),
                tint = contentColor
            )
        }
    }
}