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
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.RoundedCornerShape
import android.content.Intent
import android.media.MediaPlayer
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.ui.components.extractBaseDomain
import com.example.sdrimsac_app.viewModel.CompaniesViewModel
import android.media.SoundPool
import android.media.AudioAttributes

@Composable
fun LoginScreen(navController: NavController, companiesViewModel: CompaniesViewModel = viewModel()) {
    val pinState = remember { mutableStateOf("") }
    val contexto = LocalContext.current
    val resultado = remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    // Estados para controlar los diálogos
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val company by companiesViewModel.company.observeAsState()
    // Efecto de sonido
    val soundPool = remember {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        SoundPool.Builder()
            .setMaxStreams(10) // Permite hasta 10 reproducciones simultáneas
            .setAudioAttributes(audioAttributes)
            .build()
    }

    val soundId = remember {
        soundPool.load(contexto, R.raw.clic, 1)
    }

    LaunchedEffect(Unit) {
        val prefs = contexto.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(contexto)
        Log.d("Companies", "Token recuperado: $token")
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            companiesViewModel.recordCompanies(token, fqdn)
        } else {
            Log.e("LoginScreen", "Token o subdominio no configurados")
        }
    }

    val saveDomin = getSavedFqdn(contexto)
    val baseDomain = extractBaseDomain(saveDomin)
    // Efecto para cerrar automáticamente los diálogos
    LaunchedEffect(showErrorDialog) {
        if (showErrorDialog) {
            delay(1500)
            showErrorDialog = false
        }
    }

    // Función para verificar el PIN
    fun verifyPin() {
        when {
            pinState.value.length < 4 -> {
                errorMessage = "Ingresa un PIN válido"
                showErrorDialog = true
            }
            else -> {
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
                                val user = response.body()?.get("user") as? Map<*, *>
                                val token = user?.get("api_token") as? String
                                if (token != null) {
                                    Log.d("API", "Token recibido y listo para guardar: $token")
                                    val editor = prefs.edit()
                                    editor.putString("token", token)
                                    editor.apply()
                                }

                                navController.navigate("homeScreen")
                            } else {
                                errorMessage = "PIN incorrecto"
                                showErrorDialog = true
                                resultado.value = "PIN incorrecto"
                                pinState.value = ""
                            }

                        } else {
                            resultado.value = "No hay subdominio guardado"
                            errorMessage = "No hay subdominio configurado"
                            showErrorDialog = true
                        }
                    } catch (e: Exception) {
                        resultado.value = "Error de conexión"
                        errorMessage = "Error de conexión: ${e.message}"
                        showErrorDialog = true
                        pinState.value = ""
                    }
                }
            }
        }
    }

    // Verificar automáticamente cuando se llegue a 6 dígitos
    LaunchedEffect(pinState.value) {
        if (pinState.value.length == 6) {
            verifyPin()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF003366),  // Azul oscuro
                        Color(0xFF0066CC),  // Azul medio
                    ),
                    startY = 0f,
                    endY = Float.POSITIVE_INFINITY
                )
            )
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
                // Dentro del Box principal
                val imageUrl = remember(company) {
                    "https://${saveDomin}/storage/uploads/logos/${company?.logo}"
                }
                val fallbackUrl = remember {
                    "https://${baseDomain}/acorn/img/profile/favicon.png"
                }

                var showFallbackImage by remember { mutableStateOf(false) }

                // Resetear estado cuando cambia la compañía
                LaunchedEffect(company) {
                    showFallbackImage = false
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .aspectRatio(700f / 300f)
                        .background(Color.Transparent, RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (showFallbackImage) {
                        // Imagen de respaldo
                        AsyncImage(
                            model = fallbackUrl,
                            contentDescription = "Logo de respaldo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        // Imagen principal
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = "Logo de la empresa",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit,
                            onError = {
                                // Si falla la imagen principal, mostrar la de respaldo
                                showFallbackImage = true
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Nombre de la empresa
                Text(
                    text = company?.trade_name ?: "Completar Vinculación",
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
                        .fillMaxWidth(0.83f)
                        .padding(vertical = 16.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        // Indicadores de PIN
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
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
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            // Fila 1: 1, 2, 3
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                for (i in 1..3) {
                                    PinButton(
                                        number = i.toString(),
                                        backgroundColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        onPinButtonClick = {
                                            playButtonSoundPool(soundPool, soundId)
                                            if (pinState.value.length < 6) {
                                                pinState.value += i
                                            }
                                        },
                                    )
                                }
                            }

                            // Fila 2: 4, 5, 6
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                for (i in 4..6) {
                                    PinButton(
                                        number = i.toString(),
                                        backgroundColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        onPinButtonClick = {
                                            playButtonSoundPool(soundPool, soundId)
                                            if (pinState.value.length < 6) {
                                                pinState.value += i
                                            }
                                        },
                                    )
                                }
                            }

                            // Fila 3: 7, 8, 9
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                for (i in 7..9) {
                                    PinButton(
                                        number = i.toString(),
                                        backgroundColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        onPinButtonClick = {
                                            playButtonSoundPool(soundPool, soundId)
                                            if (pinState.value.length < 6) {
                                                pinState.value += i
                                            }
                                        },
                                    )
                                }
                            }

                            // Fila 4: Borrar, 0, Confirmar
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                // Botón de borrar (rojo)
                                PinButton(
                                    icon = R.drawable.ic_backspace,
                                    backgroundColor = Color(0xFFFF5252), // Rojo
                                    contentColor = Color.White,
                                    onPinButtonClick = {
                                        playButtonSoundPool(soundPool, soundId)
                                        if (pinState.value.isNotEmpty()) {
                                            pinState.value = pinState.value.dropLast(1)
                                        }
                                    },
                                )

                                // Botón 0
                                PinButton(
                                    number = "0",
                                    backgroundColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    onPinButtonClick = {
                                        playButtonSoundPool(soundPool, soundId)
                                        if (pinState.value.length < 6) {
                                            pinState.value += "0"
                                        }
                                    },
                                )
                                PinButton(
                                    icon = R.drawable.ic_check,
                                    backgroundColor = if (pinState.value.length == 6) Color.Gray else Color(0xFF4CAF50), // Gris si está bloqueado
                                    contentColor = Color.White,
                                    onPinButtonClick = {
                                        if (pinState.value.length < 6) { // Solo permite si no está bloqueado
                                            playButtonSoundPool(soundPool, soundId)
                                            verifyPin()
                                        }
                                    },
                                )
                            }
                        }
                        // Fila de iconos en la parte inferior
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            // Icono WhatsApp
                            IconButton(
                                onClick = {
                                    playButtonSoundPool(soundPool, soundId)
                                    // Abrir enlace whatsapp
                                    val intent = Intent(Intent.ACTION_VIEW,
                                        "https://wa.me/51995764963".toUri())
                                    contexto.startActivity(intent)
                                },
                                modifier = Modifier.background(Color.White, CircleShape)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.whatsapp), // Reemplaza con tu recurso
                                    contentDescription = "WhatsApp",
                                    modifier = Modifier.size(30.dp),
                                    tint = Color(0xFF49C958)
                                )
                            }

                            // Icono Facebook
                            IconButton(
                                onClick = {
                                    playButtonSoundPool(soundPool, soundId)
                                    // Abrir enlace facebook
                                    val intent = Intent(Intent.ACTION_VIEW,
                                        "https://www.facebook.com/sdrimsac".toUri())
                                    contexto.startActivity(intent)
                                },
                                modifier = Modifier.background(Color.White, CircleShape)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.facebook), // Reemplaza con tu recurso
                                    contentDescription = "WhatsApp",
                                    modifier = Modifier.size(30.dp),
                                    tint = Color(0xFF0266FF)
                                )
                            }

                            // Icono Instagram
                            IconButton(
                                onClick = {
                                    playButtonSoundPool(soundPool, soundId)
                                    // Abrir enlace instagram
                                    val intent = Intent(Intent.ACTION_VIEW,
                                        "https://www.instagram.com/sdrimsac".toUri())
                                    contexto.startActivity(intent)
                                },
                                modifier = Modifier.background(Color.White, CircleShape)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.instagram), // Reemplaza con tu recurso
                                    contentDescription = "WhatsApp",
                                    modifier = Modifier.size(30.dp),
                                    tint = Color(0xFFCC4C4C)
                                )
                            }

                            // Icono Web
                            IconButton(
                                onClick = {
                                    playButtonSoundPool(soundPool, soundId)
                                    // Abrir enlace web
                                    val intent = Intent(Intent.ACTION_VIEW,
                                        "https://www.sdrimsac.com".toUri())
                                    contexto.startActivity(intent)
                                },
                                modifier = Modifier.background(Color.White, CircleShape)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.globe), // Reemplaza con tu recurso
                                    contentDescription = "WhatsApp",
                                    modifier = Modifier.size(30.dp),
                                    tint = Color(0xFF0084C8)
                                )
                            }
                        }
                    }
                    // Diálogo de error
                    if (showErrorDialog) {
                        AlertDialog(
                            onDismissRequest = { showErrorDialog = false },
                            containerColor = MaterialTheme.colorScheme.background,
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Error,
                                        contentDescription = null,
                                        tint = Color(0xFFD32F2F), // Rojo
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Error", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                }
                            },
                            text = {
                                Text(errorMessage, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
                            },
                            confirmButton = { },
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }
            }
        }
    }
    // Liberar recursos de MediaPlayer cuando el composable se desmonte
    DisposableEffect(Unit) {
        onDispose {
            soundPool.release()
        }
    }
}

// Función para reproducir sonido de clic
private fun playButtonSoundPool(soundPool: SoundPool, soundId: Int) {
    soundPool.play(soundId, 1.0f, 1.0f, 1, 0, 1.0f)
}

@Composable
fun PinButton(
    number: String? = null,
    icon: Int? = null,
    backgroundColor: Color,
    contentColor: Color,
    onPinButtonClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        if (isPressed) 0.85f else 1f,
        label = "buttonScaleAnimation"
    )
    val buttonSize = 65.dp

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(buttonSize)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null,
                onClick = {
                    isPressed = true
                    onPinButtonClick()
                    // Resetear el estado después de un breve retraso
                    scope.launch {
                        delay(100)
                        isPressed = false
                    }
                }
            )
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