package com.example.sdrimsac_app.ui.cash

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.compose.foundation.background
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.example.sdrimsac_app.ui.cash.card_panel.CartPanel
import com.example.sdrimsac_app.R
import com.example.sdrimsac_app.models.LocalOrden
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.text.input.KeyboardType
import kotlinx.coroutines.delay
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.RemoveShoppingCart
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import com.example.sdrimsac_app.ViewModel.CashViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.ViewModel.ShopViewModel
import androidx.activity.ComponentActivity


@Composable
fun CajaScreen(navController: NavHostController) {
    var isPanelVisible by remember { mutableStateOf(false) }
    var isCategoryVisible by remember { mutableStateOf(false) } // Mover el estado aquí
    val cajaViewModel: CashViewModel = viewModel()
    val localOrden = cajaViewModel.localOrden
    val total = cajaViewModel.total

    var showEmptyListDialog by remember { mutableStateOf(false) } // Nuevo estado para el diálogo
    var showClearConfirmationDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current

    val shopViewModel: ShopViewModel = viewModel(LocalContext.current as ComponentActivity)
    shopViewModel.setProducts(cajaViewModel.localOrden)


    // Añade este efecto para actualizar el total cuando cambie la orden
    LaunchedEffect(localOrden.size) {
        cajaViewModel.updateTotal()
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFC4C3B9))) {
        // Contenido principal
        Column(
            modifier = Modifier.fillMaxSize()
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
                        text = "CAJA",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.PointOfSale,
                        contentDescription = "Caja",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // CORRECCIÓN: Separar en dos filas
            // Fila principal con botones de acción
            CategoryToggleRow(
                isCategoryVisible = isCategoryVisible,
                onToggleCategory = { isCategoryVisible = !isCategoryVisible }
            )
            // Fila de categorías con animación (separada)
            AnimatedVisibility(
                visible = isCategoryVisible,
                enter = slideInVertically(
                    initialOffsetY = { -it },
                    animationSpec = tween(300, easing = EaseInOut)
                ) + fadeIn(animationSpec = tween(300)),
                exit = slideOutVertically(
                    targetOffsetY = { -it },
                    animationSpec = tween(300, easing = EaseInOut)
                ) + fadeOut(animationSpec = tween(300))
            ) {
                CategoryButtonsRow()
            }


            // Resto del contenido de la pantalla
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .background(Color(0xFF003366),shape = RoundedCornerShape(12.dp)),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                )  {
                    // Header con título y total
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(15.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Título "Venta Directa"
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Venta Directa",
                                color = Color.White,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        // Total
                        Column(
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "Total",
                                color = Color.White.copy(alpha = 0.8f),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            // En el encabezado de "Venta Directa"
                            Text(
                                text = "S/ ${"%.2f".format(total)}", // Mostrar el total actualizado
                                color = Color.White,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    // Fila de botones horizontales
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 15.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Botón 1 - Cliente
                        ActionButton(
                            icon = ImageVector.vectorResource(id = R.drawable.bill_money),
                            label = "Pagar",
                            onClick = {
                                if (localOrden.isEmpty()) {
                                    showEmptyListDialog = true // Mostrar diálogo en lugar de Toast
                                } else {
                                    navController.navigate("payment")
                                }
                            }
                        )

                        // Botón 2 - Limpiar
                        ActionButton(
                            icon = Icons.Default.Delete,
                            label = "Limpiar",
                            onClick = {
                                if (localOrden.isNotEmpty()) {
                                    showClearConfirmationDialog = true
                                }
                            }
                        )
                    }

                    // Línea divisoria
                    Divider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = Color.White.copy(alpha = 0.3f),
                        thickness = 1.dp
                    )
                    // CORRECCIÓN: Cambiar el Box por LazyColumn con items
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp)
                            .background(Color.White, shape = RoundedCornerShape(5.dp))
                    ) {
                        items(localOrden.size) { index ->
                            val selectedProduct = localOrden[index]
                            SelectedProductItem(
                                selectedProduct = selectedProduct,
                                onQuantityChange = { newQuantity ->
                                    if (newQuantity > 0) {
                                        cajaViewModel.updateProduct(
                                            index,
                                            selectedProduct.copy(quantity = newQuantity)
                                        )
                                    } else {
                                        cajaViewModel.removeProduct(index)
                                    }
                                },
                                onPriceChange = { newPrice ->
                                    // Actualizar el precio en el producto
                                    val updatedProduct = selectedProduct.product.copy(sale_unit_price = newPrice)
                                    cajaViewModel.updateProduct(
                                        index,
                                        selectedProduct.copy(product = updatedProduct)
                                    )
                                }
                            )
                        }

                        if (localOrden.isEmpty()) {
                            item {
                                val infiniteTransition = rememberInfiniteTransition(label = "empty_animation")
                                val alpha by infiniteTransition.animateFloat(
                                    initialValue = 0.3f,
                                    targetValue = 0.7f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(2000, easing = EaseInOut),
                                        repeatMode = RepeatMode.Reverse
                                    ),
                                    label = "alpha_animation"
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .padding(20.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.alpha(alpha)
                                    ) {
                                        // Icono con fondo circular
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .background(
                                                    Color(0xFF003366).copy(alpha = 0.1f),
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ShoppingBag,
                                                contentDescription = "Lista vacía",
                                                tint = Color(0xFF003366).copy(alpha = 0.6f),
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Text(
                                            text = "Lista vacía",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF1A1A1A)
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Text(
                                            text = "Toca el carrito para agregar productos",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.Gray,
                                            textAlign = TextAlign.Center,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Overlay de oscurecimiento con animación
        AnimatedVisibility(
            visible = isPanelVisible,
            enter = fadeIn(
                animationSpec = tween(
                    durationMillis = 300,
                    easing = EaseInOut
                )
            ),
            exit = fadeOut(
                animationSpec = tween(
                    durationMillis = 300,
                    easing = EaseInOut
                )
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable { isPanelVisible = false } // Cerrar al tocar el fondo
            )
        }

        // Panel lateral del carrito (componente separado)
        Box(
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            CartPanel(
                isVisible = isPanelVisible,
                onClose = { isPanelVisible = false },
                onProductSelected = { product ->
                    cajaViewModel.addProduct(product) // Usa el método del ViewModel
                }
            )
        }

        // Botón flotante con animación
        AnimatedVisibility(
            visible = !isPanelVisible,
            enter = slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(
                    durationMillis = 300,
                    easing = EaseInOut
                )
            ) + fadeIn(
                animationSpec = tween(
                    durationMillis = 300,
                    easing = EaseInOut
                )
            ),
            exit = slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(
                    durationMillis = 300,
                    easing = EaseInOut
                )
            ) + fadeOut(
                animationSpec = tween(
                    durationMillis = 300,
                    easing = EaseInOut
                )
            ),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(16.dp)
        ) {
            FloatingActionButton(
                onClick = { isPanelVisible = true },
                containerColor = Color(0xFF003366),
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 8.dp,
                    pressedElevation = 12.dp
                )
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = "Carrito de compras",
                    tint = Color.White
                )
            }
        }

        // Diálogo para lista vacía
        if (showEmptyListDialog) {
            AlertDialog(
                onDismissRequest = { showEmptyListDialog = false },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ShoppingCart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "Lista vacía",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.RemoveShoppingCart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "No hay productos en la lista para procesar el pago.",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 20.sp
                        )
                        Text(
                            text = "Agrega algunos productos antes de continuar.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.outline,
                            fontStyle = FontStyle.Italic
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { showEmptyListDialog = false },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            text = "Entendido",
                            fontWeight = FontWeight.Medium
                        )
                    }
                },
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth()
            )

            // Cerrar automáticamente después de 3 segundos si no se interactúa
            LaunchedEffect(showEmptyListDialog) {
                if (showEmptyListDialog) {
                    delay(3000)
                    showEmptyListDialog = false
                }
            }
        }

        // Diálogo de confirmación para limpiar
        if (showClearConfirmationDialog) {
            AlertDialog(
                onDismissRequest = { showClearConfirmationDialog = false },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "Cancelar pedido",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "¿Estás seguro de que deseas cancelar este pedido?",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Se perderán todos los productos agregados y no se podrá deshacer esta acción.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    lineHeight = 18.sp
                                )
                            }
                        }

                        // Botones en fila
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // Botón Cancelar
                            OutlinedButton(
                                onClick = {
                                    showClearConfirmationDialog = false
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline
                                ),
                                contentPadding = PaddingValues(
                                    horizontal = 4.dp,
                                    vertical = 8.dp
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Cancelar",
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            // Botón Confirmar
                            Button(
                                onClick = {
                                    showClearConfirmationDialog = false
                                    localOrden.clear()
                                    cajaViewModel.clearAll()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError
                                ),
                                contentPadding = PaddingValues(
                                    horizontal = 4.dp,
                                    vertical = 8.dp
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteForever,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Confirmar",
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                },
                confirmButton = { }, // Vacío porque los botones están en el text
                dismissButton = { }, // Vacío porque los botones están en el text
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .padding(0.dp)
                    .fillMaxWidth()
            )
        }
    }
}

@Composable
fun CategoryToggleRow(
    isCategoryVisible: Boolean,
    onToggleCategory: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Botón desplegable de categorías
        CategoryToggleButton(
            isVisible = isCategoryVisible,
            onClick = onToggleCategory
        )

        // Botón 1
        QuickActionButton(
            icon = ImageVector.vectorResource(id = R.drawable.dolly),
            label = "Mercaderia",
            onClick = {
                println("Buscar clicked")
            }
        )

        // Botón 2
        QuickActionButton(
            icon = Icons.Default.PointOfSale,
            label = "Actualizar",
            onClick = {
                println("Actualizar clicked")
            }
        )

        // Botón 3
        QuickActionButton(
            icon = ImageVector.vectorResource(id = R.drawable.bill_money),
            label = "Configurar",
            onClick = {
                println("Configurar clicked")
            }
        )
    }
}

@Composable
fun QuickActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.size(45.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color(0xFF003366),
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun CategoryToggleButton(
    isVisible: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.size(45.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF003366)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isVisible) Icons.Default.ExpandLess else Icons.Default.FormatListNumbered,
                contentDescription = if (isVisible) "Ocultar categorías" else "Mostrar categorías",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun CategoryButtonsRow() {
    // Lista de botones con sus iconos y etiquetas como pares
    val buttons = listOf(
        Pair(Icons.Default.Description, "Comprobantes"),
        Pair(Icons.Default.Group, "Clientes"),
        Pair(Icons.Default.Timelapse, "Venta del día"),
        Pair(Icons.Default.AccessTime, "Historial"),
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            buttons.forEach { (icon, label) ->
                CategoryButton(
                    icon = icon,
                    label = label,
                    onClick = {
                        println("Clicked: $label")
                    }
                )
            }
        }
    }
}

@Composable
fun CategoryButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(73.dp)
            .height(65.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF8F9FA)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color(0xFF003366),
                modifier = Modifier.size(26.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Texto con scroll automático
            AutoScrollingTextSimple(
                text = label,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun AutoScrollingTextSimple(
    text: String,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    LaunchedEffect(text) {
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

    Box(
        modifier = modifier.clipToBounds()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF003366),
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Visible,
            modifier = Modifier.horizontalScroll(scrollState, enabled = false)
        )
    }
}


@Composable
fun ActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(60.dp)
            .height(55.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF8F9FA)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color(0xFF003366),
                modifier = Modifier.size(22.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF003366),
                textAlign = TextAlign.Center,
                fontSize = 11.sp,
                maxLines = 1
            )
        }
    }
}

//fun FacturaItem() {
//    Column(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(16.dp)
//            .border(1.dp, Color.Gray)
//            .padding(16.dp)
//    ) {
//        // Descripción del producto
//        Row(
//            modifier = Modifier.fillMaxWidth(),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Column(modifier = Modifier.weight(3f)) {
//                Text(
//                    text = "CABLE UTP CAT 5E DE METRO",
//                    fontSize = 16.sp,
//                    fontWeight = FontWeight.Bold
//                )
//                Text(
//                    text = "Código: cable-utp",
//                    fontSize = 14.sp,
//                    color = Color.Gray
//                )
//            }
//        }
//
//        Spacer(modifier = Modifier.height(16.dp))
//
//        // Precios y cantidades
//        Row(
//            modifier = Modifier.fillMaxWidth(),
//            horizontalArrangement = Arrangement.SpaceBetween
//        ) {
//            Column {
//                Text("Precio Unitario", fontSize = 14.sp)
//                Text("S/", fontSize = 14.sp)
//                Text("1,00", fontSize = 16.sp, fontWeight = FontWeight.Bold)
//            }
//
//            Column(horizontalAlignment = Alignment.CenterHorizontally) {
//                Text("Cantidad", fontSize = 14.sp)
//                Text("1", fontSize = 16.sp, fontWeight = FontWeight.Bold)
//            }
//
//            Column(horizontalAlignment = Alignment.End) {
//                Text("Subtotal", fontSize = 14.sp)
//                Text("S/ 1,00", fontSize = 16.sp, fontWeight = FontWeight.Bold)
//            }
//        }
//    }
//}

@Composable
fun SelectedProductItem(
    selectedProduct: LocalOrden,
    onQuantityChange: (Int) -> Unit,
    onPriceChange: ((Double) -> Unit)? = null // Nuevo callback para cambio de precio
) {
    val product = selectedProduct.product
    var quantity by remember(selectedProduct) { mutableStateOf(selectedProduct.quantity) }
    var unitPrice by remember(selectedProduct) { mutableStateOf(product.sale_unit_price ?: 0.0)}
    var isEditingPrice by remember { mutableStateOf(false) }
    //var priceText by remember { mutableStateOf(String.format("%.2f", unitPrice)) }
    var priceText by remember {
        mutableStateOf(
            (unitPrice as? Number)?.toDouble()?.let {
                "%.2f".format(it)
            } ?: "-"
        )
    }

    val unitPriceString = unitPrice as? String
    val subtotal = quantity.toDouble() * (unitPriceString?.toDoubleOrNull() ?: 0.0)


    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            // Fila superior: Información del producto y botón eliminar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = product.description ?: "Sin descripción",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = Color(0xFF1A1A1A),
                        fontSize = 14.sp
                    )

                    Text(
                        text = "Código: ${product.internal_id ?: "N/A"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }

                IconButton(
                    onClick = { onQuantityChange(0) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar producto",
                        tint = Color.Red,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Fila de controles: Precio, Cantidad y Subtotal
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Precio unitario editable
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Precio Unit.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    if (isEditingPrice) {
                        // Campo de texto para editar precio
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { newValue ->
                                // Permitir solo números y punto decimal
                                val filteredValue = newValue.filter { it.isDigit() || it == '.' }
                                if (filteredValue.count { it == '.' } <= 1) {
                                    priceText = filteredValue
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            prefix = {
                                Text(
                                    "S/",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color(0xFF003366),
                                        fontSize = 12.sp
                                    )
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF003366),
                                unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f),
                                cursorColor = Color(0xFF003366)
                            ),
                            shape = RoundedCornerShape(6.dp),
                        )

                        // Botones para confirmar o cancelar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // Botón Cancelar
                            TextButton(
                                onClick = {
                                    //priceText = String.format("%.2f", unitPrice)
                                    priceText = (unitPrice as? Number)?.toDouble()?.let {
                                        "%.2f".format(it)
                                    } ?: "-"

                                    isEditingPrice = false
                                },
                                modifier = Modifier.weight(1f).height(32.dp),
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = Color.Gray
                                )
                            ) {
                                Text(
                                    "Cancelar",
                                    fontSize = 10.sp
                                )
                            }

                            // Botón Confirmar
                            TextButton(
                                onClick = {
                                    val newPrice = priceText.toDoubleOrNull()
                                    if (newPrice != null && newPrice >= 0) {
                                        unitPrice = newPrice
                                        onPriceChange?.invoke(newPrice)
                                    } else {
                                        //priceText = String.format("%.2f", unitPrice)
                                        priceText = (unitPrice as? Number)?.toDouble()?.let {
                                            "%.2f".format(it)
                                        } ?: "-"

                                    }
                                    isEditingPrice = false
                                },
                                modifier = Modifier.weight(1f).height(32.dp),
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = Color(0xFF003366)
                                )
                            ) {
                                Text(
                                    "OK",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        // Mostrar precio como texto clickeable
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFF8F9FA)
                            ),
                            shape = RoundedCornerShape(6.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier.clickable {
                                isEditingPrice = true
                                //priceText = String.format("%.2f", unitPrice)
                                priceText = (unitPrice as? Number)?.toDouble()?.let {
                                    "%.2f".format(it)
                                } ?: "-"

                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    //text = "S/ ${"%.2f".format(unitPrice)}",
                                    text = (unitPrice as? Number)?.toDouble()?.let {
                                        "%.2f".format(it)
                                    } ?: "-",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF003366),
                                    fontSize = 12.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Editar precio",
                                    tint = Color(0xFF003366).copy(alpha = 0.6f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Control de cantidad (más compacto)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Cantidad",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFF8F9FA)
                        ),
                        shape = RoundedCornerShape(6.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(2.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    if (quantity > 1) {
                                        quantity -= 1
                                        onQuantityChange(quantity)
                                    }
                                },
                                modifier = Modifier.size(28.dp),
                                enabled = quantity > 1
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Disminuir",
                                    tint = if (quantity > 1) Color(0xFF003366) else Color.LightGray,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            // Cantidad como texto simple (más legible)
                            Text(
                                text = quantity.toString(),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF003366),
                                modifier = Modifier
                                    .widthIn(min = 32.dp)
                                    .padding(horizontal = 4.dp),
                                textAlign = TextAlign.Center,
                                fontSize = 14.sp
                            )

                            IconButton(
                                onClick = {
                                    quantity += 1
                                    onQuantityChange(quantity)
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Aumentar",
                                    tint = Color(0xFF003366),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Subtotal
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "Subtotal",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF003366).copy(alpha = 0.1f)
                        ),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "S/ ${"%.2f".format(subtotal)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF003366),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
