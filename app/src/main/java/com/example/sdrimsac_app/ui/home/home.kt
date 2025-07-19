package com.example.sdrimsac_app.ui.home

import android.content.Context
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.sdrimsac_app.R
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import kotlinx.coroutines.delay
import com.example.sdrimsac_app.ui.components.AppFooter
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.viewModel.CompaniesViewModel
import java.net.InetAddress
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(username: String = "Juan", navController: NavController, companiesViewModel: CompaniesViewModel = viewModel()) {
    val menuItems = listOf(
        // Usando recursos XML personalizados para algunos íconos
        MenuItem("Caja", iconVector = Icons.Default.PointOfSale),
        MenuItem("Comprobantes", iconType = IconType.DrawableResource(R.drawable.cpe)),
        MenuItem("Listado CPE", iconVector = Icons.Default.List),
        MenuItem("Créditos", iconVector = Icons.Default.CreditCard),
        MenuItem("Compras", iconVector = Icons.Default.ShoppingBag),
        MenuItem("Guía de Remisión", iconVector = Icons.Default.LocalShipping),
        MenuItem("Contabilidad", iconVector = Icons.Default.Calculate),
        MenuItem("Reportes", iconVector = Icons.Default.BarChart),
        MenuItem("Inventario", iconVector = Icons.Default.Inventory),
        MenuItem("Mantenimiento", iconVector = Icons.Default.Build),
        MenuItem("Impresora", iconVector = Icons.Default.Print),
        MenuItem("Cerrar Sesión", iconVector = Icons.Default.PowerSettingsNew, isLogout = true)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9)) // color similar al fondo de la imagen
    ) {
        HeaderSection(username = username, companiesViewModel = companiesViewModel)
        Spacer(modifier = Modifier.height(12.dp))
        MenuGrid(menuItems, navController, Modifier.weight(1f))
        AppFooter(navController = navController)
    }
}

@Composable
fun HeaderSection(username: String, companiesViewModel: CompaniesViewModel) {
    val context = LocalContext.current
    val company by companiesViewModel.company.observeAsState()
    val saveDomin = getSavedFqdn(context)
    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        Log.d("HeaderSection", "Token obtenido en LaunchedEffect: $token")
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            companiesViewModel.recordCompanies(token, fqdn)
        } else {
            Log.e("HeaderSection", "Token o fqdn no encontrado o vacío en LaunchedEffect")
        }
    }

    var pingResult by remember { mutableStateOf<Pair<Int?, String>?>(null) }
    val handler = remember { Handler(Looper.getMainLooper()) }
    val pingRunnable = remember { object : Runnable {
        override fun run() {
            CoroutineScope(Dispatchers.IO).launch {
                val result = pingServer("8.8.8.8")
                handler.post {
                    pingResult = result
                }
            }
            handler.postDelayed(this, 5000) // Actualizar cada 5 segundos
        }
    }}
    LaunchedEffect(Unit) {
        handler.post(pingRunnable)
    }
    DisposableEffect(Unit) {
        onDispose {
            handler.removeCallbacks(pingRunnable)
        }
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Barra de título con conexión
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Dentro del Row:
            val aspectRatio = 700f / 300f // Relación 700:300
            // Imagen izquierda con relación de aspecto y bordes redondeados
            Box(
                modifier = Modifier
                    .weight(0.6f)
                    .padding(start = 8.dp)
            ) {
                AsyncImage(
                    model = "https://${saveDomin}/storage/uploads/logos/${company?.logo}",
                    contentDescription = "Logo Empresa",
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(aspectRatio) // Aplicar relación de aspecto
                        .clip(RoundedCornerShape(8.dp))
                )
                Log.d("HeaderSection", "Logo URL: https://${saveDomin}/storage/uploads/logos/${company?.logo}")
            }
            Spacer(modifier = Modifier.width(8.dp))

            // Texto simple al lado de la imagen
            Text(
                text = company?.trade_name ?: "Cargando...",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis, // Puntos suspensivos si es muy largo
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(vertical = 12.dp)
        ) {
            // Contenido izquierdo - Icono + Texto
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 24.dp)
            ) {
                // Icono de usuario con fondo circular
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                            shape = CircleShape
                        )
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Usuario",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "$username - Administrador",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            // Indicador de conexión en la derecha
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 24.dp)
            ) {
                PingIndicator(pingResult)
            }
        }
    }
}

@Composable
fun PingIndicator(pingResult: Pair<Int?, String>?, modifier: Modifier = Modifier) {
    val (pingTime, _) = pingResult ?: (null to "Verificando...")

    // Determinar color e ícono
    val (iconColor, icon) = when {
        pingTime == null -> Pair(Color.Gray, Icons.Default.SignalWifiOff)
        pingTime < 100 -> Pair(Color(0xFF4CAF50), Icons.Default.SignalWifi4Bar)
        pingTime < 200 -> Pair(Color(0xFFFFC107), Icons.Default.NetworkWifi3Bar)
        else -> Pair(Color(0xFFF44336), Icons.Default.SignalWifiBad)
    }

    // Determinar texto
    val connectionText = when {
        pingTime == null -> "Sin conexión"
        else -> "$pingTime ms"
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = "Estado de conexión",
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = connectionText,
                color = if (pingTime == null) Color.Gray else Color.Black,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// Función para realizar el ping
private fun pingServer(ipAddress: String): Pair<Int?, String> {
    return try {
        val startTime = System.currentTimeMillis()
        val address = InetAddress.getByName(ipAddress)
        if (address.isReachable(2000)) {
            val pingTime = System.currentTimeMillis() - startTime
            Pair(pingTime.toInt(), "Conectado")
        } else {
            Pair(null, "Sin conexión")
        }
    } catch (e: Exception) {
        Pair(null, "Error de red ${e.message}")
    }
}

@Composable
fun MenuGrid(menuItems: List<MenuItem>, navController: NavController, modifier: Modifier = Modifier) {
    val selectedItemTitleState = remember { mutableStateOf<String?>(null) }
    // Reacciona a cambios en la selección
    LaunchedEffect(selectedItemTitleState.value) {
        selectedItemTitleState.value?.let { title ->
            // Pequeño delay para la animación
            delay(150)
            when (title) {
                "Caja" -> navController.navigate("cashes")
                "Comprobantes" -> navController.navigate("documents")
                "Listado CPE" -> navController.navigate("invoices")
                "Créditos" -> navController.navigate("credits")
                "Compras" -> navController.navigate("purchases")
                "Guía de Remisión" -> navController.navigate("dispatches")
                "Contabilidad" -> navController.navigate("acountings")
                "Reportes" -> navController.navigate("reports")
                "Inventario" -> navController.navigate("items")
                "Mantenimiento" -> navController.navigate("maintences")
                "Impresora" -> navController.navigate("print")
                "Cerrar Sesión" -> navController.navigate("loginScreen") { popUpTo(0) }
            }
            // Resetear después de navegar
            selectedItemTitleState.value = null
        }
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(8.dp),
        modifier = modifier.fillMaxSize()
    ) {
        items(menuItems) { item ->
            MenuItemCard(
                item = item,
                isSelected = selectedItemTitleState.value == item.title,
                onClick = {
                    // Solo actualiza el estado aquí
                    selectedItemTitleState.value = item.title
                }
            )
        }
    }
}

@Composable
fun MenuItemCard(item: MenuItem, isSelected: Boolean = false, onClick: () -> Unit) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.White
    )

    val iconColor by animateColorAsState(
        targetValue = when {
            isSelected -> Color.White
            item.isLogout -> Color.Red
            else -> MaterialTheme.colorScheme.primary
        }
    )

    Column(
        modifier = Modifier
            .padding(8.dp)
            .clickable { onClick() }
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(backgroundColor)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                item.iconType != null && item.iconType is IconType.DrawableResource -> {
                    Icon(
                        painter = painterResource(id = item.iconType.resId),
                        contentDescription = item.title,
                        tint = iconColor,
                        modifier = Modifier.size(32.dp)
                    )
                }
                item.iconVector != null -> {
                    Icon(
                        imageVector = item.iconVector,
                        contentDescription = item.title,
                        tint = iconColor,
                        modifier = Modifier.size(32.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Texto con desplazamiento automático y centrado
        AutoScrollingTextSimple(
            text = item.title,
            color = if (item.isLogout) Color.Red else MaterialTheme.colorScheme.onBackground,
            fontSize = 14.sp,
            modifier = Modifier
                .fillMaxWidth()
                .height(25.dp) // Altura fija para evitar saltos
        )
    }
}

@Composable
fun AutoScrollingTextSimple(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 11.sp
) {
    val scrollState = rememberScrollState()
    var textWidth by remember { mutableIntStateOf(0) }
    var containerWidth by remember { mutableIntStateOf(0) }
    val needScroll = remember { derivedStateOf { textWidth > containerWidth } }

    LaunchedEffect(text, needScroll.value) {
        if (needScroll.value) {
            while (true) {
                // Scroll hacia la derecha
                scrollState.animateScrollTo(
                    scrollState.maxValue,
                    animationSpec = tween(durationMillis = 4000, easing = LinearEasing)
                )
                delay(500) // Pausa al final

                // Volver al inicio
                scrollState.animateScrollTo(
                    0,
                    animationSpec = tween(durationMillis = 500, easing = LinearEasing)
                )
                delay(500) // Pausa al inicio
            }
        }
    }

    Box(
        modifier = modifier
            .clipToBounds()
            .onSizeChanged { containerWidth = it.width }
    ) {
        Text(
            text = text,
            color = color,
            fontSize = fontSize,
            maxLines = 1,
            overflow = TextOverflow.Visible,
            onTextLayout = { textLayoutResult ->
                textWidth = textLayoutResult.size.width
            },
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentWidth(Alignment.CenterHorizontally)
                .horizontalScroll(scrollState, enabled = needScroll.value)
        )
    }
}

// Tipos de iconos soportados
sealed class IconType {
    data class DrawableResource(@androidx.annotation.DrawableRes val resId: Int) : IconType()
}

data class MenuItem(
    val title: String,
    val iconVector: ImageVector? = null,
    val iconType: IconType? = null,
    val isLogout: Boolean = false
) {
    init {
        // Validar que solo un tipo de icono esté presente
        require(!(iconVector != null && iconType != null)) {
            "MenuItem solo puede tener un tipo de icono: vector o drawable"
        }
        require(iconVector != null || iconType != null) {
            "MenuItem debe tener al menos un tipo de icono"
        }
    }
}
