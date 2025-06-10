package com.example.sdrimsac_app.ui.login

import android.content.Context
import android.util.Log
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import kotlinx.coroutines.launch
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect



@Composable
fun LoginScreen(navController: NavController) {

    val pinState = remember { mutableStateOf("") }
    val contexto = LocalContext.current
    val resultado = remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    if (resultado.value != null) {
        LaunchedEffect(resultado.value) {
            snackbarHostState.showSnackbar(resultado.value!!)
            resultado.value = null
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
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
                // Logo de la empresa con colores originales
                Icon(
                    painter = painterResource(id = R.drawable.logo_empresa),
                    contentDescription = "Logo de la empresa",
                    modifier = Modifier.size(120.dp),
                    tint = Color.Unspecified
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Nombre de la empresa
                Text(
                    text = "SDRIMSAC",
                    style = TextStyle(
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )

                Spacer(modifier = Modifier.height(48.dp))

                // Indicadores de PIN
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 0 until 6) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(
                                    color = if (i < pinState.value.length) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        Color.Transparent
                                    }
                                )
                                .border(
                                    width = 2.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = CircleShape
                                )

                        )


                    }
                }


                Spacer(modifier = Modifier.height(48.dp))

                // Teclado numérico
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Fila 1: 1, 2, 3
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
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
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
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
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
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
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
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
                            backgroundColor = Color(0xFF4CAF50),
                            contentColor = Color.White,
                            onPinButtonClick = {
                                if (pinState.value.length == 6) {
                                    scope.launch {
                                        try {
                                            val prefs = contexto.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                                            val fqdn = prefs.getString("fqdn", null)
                                            Log.d("API", "Subdominio recuperando: $fqdn")
                                            if (fqdn != null) {
                                                val retrofit = DynamicRetrofit.getInstance(fqdn)
                                                val api = retrofit.create(ApiService::class.java)
                                                val response = api.login(mapOf("pin" to pinState.value))
                                                Log.d("API", "Respuesta del login: ${response.body()}")
                                                if (response.isSuccessful && (response.body()?.get("success") as? Boolean == true)) {
                                                    val token = response.body()?.get("token") as? String
                                                    if (token != null) {
                                                        val prefs = contexto.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                                                        prefs.edit().putString("token", token).apply()
                                                    }
                                                    navController.navigate("homeScreen")
                                                } else {
                                                    resultado.value = "PIN incorrecto"
                                                    pinState.value = ""
                                                }

                                            } else {
                                                resultado.value = "No hay subdominio guardado"
                                            }
                                        } catch (e: Exception) {
                                            resultado.value = "Error de conexión"
                                        }
                                    }
                                } else{
                                    resultado.value = "Debes ingresar 6 dígitos"
                                }
                            }
                        )

                    }
                }
            }

            // Fila de iconos en la parte inferior
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Icono 1
                IconButton(onClick = { /* Acción para este icono */ }) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_check),
                        contentDescription = "Icono 1",
                        modifier = Modifier.size(36.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                // Icono 2
                IconButton(onClick = { /* Acción para este icono */ }) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_check),
                        contentDescription = "Icono 1",
                        modifier = Modifier.size(36.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                // Icono 3
                IconButton(onClick = { /* Acción para este icono */ }) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_check),
                        contentDescription = "Icono 1",
                        modifier = Modifier.size(36.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                // Icono 4
                IconButton(onClick = { /* Acción para este icono */ }) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_check),
                        contentDescription = "Icono 1",
                        modifier = Modifier.size(36.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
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