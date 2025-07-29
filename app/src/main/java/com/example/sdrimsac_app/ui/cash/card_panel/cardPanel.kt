package com.example.sdrimsac_app.ui.cash.card_panel

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.sdrimsac_app.ViewModel.ConfigurationViewModel
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.models.ItemCash
import com.google.zxing.client.android.Intents
import com.journeyapps.barcodescanner.CaptureActivity
import kotlinx.coroutines.launch
import com.example.sdrimsac_app.ViewModel.ItemSearchViewModel
import com.example.sdrimsac_app.ViewModel.ItemCashViewModel
import kotlinx.coroutines.flow.*



@Composable
fun CartPanel(
    isVisible: Boolean,
    onClose: () -> Unit,
    onProductSelected: (ItemCash) -> Unit,
    ItemCashViewModel: ItemCashViewModel = viewModel(),
    configurationViewModel: ConfigurationViewModel = viewModel()

) {
    var searchText by remember { mutableStateOf("") }
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    val items by ItemCashViewModel.items.observeAsState(emptyList())
    val configurations by configurationViewModel.configurations
    var snackbarHostState = remember { SnackbarHostState() } // Estado para el Snackbar
    val scope = rememberCoroutineScope() // CoroutineScope para el Snackbar

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        Log.d("category", "Token obtenido en LaunchedEffect: $token")
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            ItemCashViewModel.RecordCashTables(token, fqdn)
        } else {
            Log.e("CardPanel", "Token o FQDN no encontrado o vacío en LaunchedEffect")
        }
    }

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)

        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            configurationViewModel.fetchConfigurations(token, fqdn)
        }
    }


    val filteredItems = items.filter {
        it.description?.contains(searchText, ignoreCase = true) == true ||
                it.internal_id?.contains(searchText, ignoreCase = true) == true
    }

    if (isVisible) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(400.dp)
                .background(
                    Color.White,
                    shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp)
                )
        ) {
            Scaffold(
                snackbarHost = {
                    // Snackbar personalizado con diseño moderno
                    // Dentro de Scaffold en CartPanel
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        val isStockError = data.visuals.message == "No disponible por falta de stock"
                        Snackbar(
                            modifier = Modifier.padding(16.dp),
                            shape = RoundedCornerShape(12.dp),
                            containerColor = if (isStockError) Color(0xFFDC3545) else Color(0xFF003366), // Rojo si es error de stock
                            contentColor = Color.White,
                            content = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = if (isStockError) Icons.Default.Error else Icons.Default.CheckCircle,
                                            contentDescription = if (isStockError) "Error" else "Éxito",
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = data.visuals.message,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    IconButton(
                                        onClick = { data.dismiss() },
                                        modifier = Modifier
                                            .size(24.dp)
                                            .align(Alignment.CenterVertically)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Cerrar",
                                            tint = Color.White
                                        )
                                    }
                                }
                            }
                        )
                    }
                },
                containerColor = Color.Transparent
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    // Encabezado del panel con gradiente
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Color(0xFF003366),
                                shape = RoundedCornerShape(topStart = 16.dp)
                            )
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = "Carrito",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Productos",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            IconButton(
                                onClick = onClose,
                                modifier = Modifier
                                    .background(
                                        Color.White.copy(alpha = 0.2f),
                                        CircleShape
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Cerrar",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    // Campo de búsqueda
                    SearchProduct(
                        searchText = searchText,
                        onSearchTextChange = { searchText = it },
                        onScanBarcode = { barcode ->
                            searchText = barcode
                        },
                        items = items,
                        onProductSelected = { item ->
                            onProductSelected(item)
                            scope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(
                                    message = "${
                                        item.description?.take(30)?.let {
                                            if (it.length == 30) "$it..." else it
                                        } ?: "Producto"
                                    } agregado ✓",
                                    duration = SnackbarDuration.Short,
                                    withDismissAction = false
                                )
                            }
                        }
                    )

                    // Lista de productos con scroll (MODIFICACIÓN PRINCIPAL)
                    Box(
                        modifier = Modifier
                            .weight(1f)  // Ocupa todo el espacio restante
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        ProductList(
                            items = filteredItems,
                            onProductSelected = onProductSelected,
                            snackbarHostState = snackbarHostState
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SearchProduct(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    onScanBarcode: (String) -> Unit,
    items: List<ItemCash>,
    onProductSelected: (ItemCash) -> Unit,
    viewModel: ItemSearchViewModel = viewModel()
) {
    val context = LocalContext.current
    val items by viewModel.items.collectAsState()
    //val isLoading by viewModel.isLoading.collectAsState()
    val searchItems by viewModel.items.collectAsState() // Resultados de búsqueda
    val isLoading by viewModel.isLoading.collectAsState()
    //var internalSearchText by remember { mutableStateOf(searchText) }

    // Estado interno editable
    var internalSearchText by remember { mutableStateOf("") }


    // Inicializar API
    LaunchedEffect(Unit) {
        val fqdn = getSavedFqdn(context)
        if (!fqdn.isNullOrEmpty()) {
            viewModel.initializeApiService(fqdn)
        }
    }

    LaunchedEffect(Unit) {

        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)  // Obtiene el token de las preferencias

        snapshotFlow { internalSearchText }
            .debounce(500)
            .distinctUntilChanged()
            .collect { query ->
                if (query.length >= 3 && !token.isNullOrEmpty()) {
                    viewModel.searchItems(token, query)
                } else {
                    viewModel.clearItems()
                }
            }
    }

    val barcodeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val barcode = result.data?.getStringExtra(Intents.Scan.RESULT)
            barcode?.let {
                onSearchTextChange(it)
                val product = items.find { item ->
                    item.internal_id.equals(it, ignoreCase = true)
                }

                product?.let(onProductSelected) ?: run {
                    Toast.makeText(context, "Producto no encontrado", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            Toast.makeText(context, "Escaneo cancelado", Toast.LENGTH_SHORT).show()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchBarcodeScanner(context, barcodeLauncher)
        } else {
            Toast.makeText(context, "Se requiere permiso de cámara", Toast.LENGTH_SHORT).show()
        }
    }
    // UI del buscador
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = internalSearchText,
            onValueChange = {
                internalSearchText = it
                onSearchTextChange(it)
            },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            placeholder = { Text("Buscar producto...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Buscar",
                    tint = Color(0xFF003366)
                )
            },
            trailingIcon = {
                if (internalSearchText.isNotEmpty()) {
                    IconButton(onClick = {
                        internalSearchText = ""
                        onSearchTextChange("")
                    }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Limpiar",
                            tint = Color(0xFF003366)
                        )
                    }
                }
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = Color(0xFF003366),
                unfocusedIndicatorColor = Color.Gray,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                cursorColor = Color(0xFF003366),
                focusedPlaceholderColor = Color.Gray,
                unfocusedPlaceholderColor = Color.Gray
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = { /* Acción al presionar buscar */ }
            )
        )

        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF003366))
                .clickable {
                    when {
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED -> {
                            launchBarcodeScanner(context, barcodeLauncher)
                        }
                        else -> {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.QrCodeScanner,
                contentDescription = "Escanear código de barras",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
    if (searchItems.isNotEmpty()) {
        ProductList(
            items = searchItems, // Usar los resultados de búsqueda
            onProductSelected = onProductSelected,
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}


// Función para iniciar el escáner
private fun launchBarcodeScanner(
    context: Context,
    launcher: androidx.activity.result.ActivityResultLauncher<Intent>
) {
    val intent = Intent(context, CaptureActivity::class.java).apply {
        putExtra(Intents.Scan.PROMPT_MESSAGE, "Enfoca un código de barras o QR")
        putExtra(Intents.Scan.MODE, Intents.Scan.QR_CODE_MODE) // Modo para QR
        putExtra(
            Intents.Scan.FORMATS,
            "QR_CODE,CODE_128,CODE_39,EAN_13,UPC_A"
        ) // Formatos soportados
    }
    launcher.launch(intent)
}

@Composable
fun ProductList(
    items: List<ItemCash>,
    onProductSelected: (ItemCash) -> Unit, // Nuevo parámetro
    snackbarHostState: SnackbarHostState,
    configurationViewModel: ConfigurationViewModel = viewModel()
) {
    val configurations by configurationViewModel.configurations
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(items) { item ->
            ProductListItem(
                item = item,
                onProductSelected = {
                    val canAddProduct = configurations?.let { config ->
                        if (config.sales_stock) {
                            item.stock.toDouble() > 0
                        } else {
                            true
                        }
                    } ?: true

                    if (canAddProduct) {
                        onProductSelected(item)
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(
                                message = "${
                                    item.description?.take(30)?.let {
                                        if (it.length == 30) "$it..." else it
                                    } ?: "Producto"
                                } agregado ✓",
                                duration = SnackbarDuration.Short,
                                withDismissAction = false
                            )
                        }
                    } else {
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(
                                message = "No disponible por falta de stock",
                                duration = SnackbarDuration.Short,
                                withDismissAction = false
                            )
                        }
                    }
                }
            )
        }

        // Mensaje si no hay productos
        if (items.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF8F9FA)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = "Sin resultados",
                            tint = Color.Gray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No se encontraron productos",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Intenta con otros términos de búsqueda",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProductListItem(
    item: ItemCash,
    onProductSelected: (ItemCash) -> Unit,
    configurationViewModel: ConfigurationViewModel = viewModel()
) {

    val configurations by configurationViewModel.configurations

    val canAddProduct = configurations?.let { config ->
        if (config.sales_stock) {
            item.stock.toDouble() > 0
        } else {
            true
        }
    } ?: true

    Card(
        modifier = Modifier
            .fillMaxWidth()
//            .let { baseModifier ->
//                if (canAddProduct) {
//                    baseModifier.clickable { onProductSelected(item) }
//                } else {
//                    baseModifier
//                }
//            },
            .clickable { onProductSelected(item) }, // SIEMPRE clickable
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Imagen del producto mejorada
            Card(
                modifier = Modifier.size(80.dp),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF8F9FA)),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.image_url != null) {
                        AsyncImage(
                            model = item.image_url,
                            contentDescription = "Imagen de ${item.description}",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = "Sin imagen",
                            tint = Color.Gray,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(16.dp))

            // Información del producto
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Tag,
                        contentDescription = "Código",
                        tint = Color.Gray,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = item.internal_id,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Fila que contiene precio y stock
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Precio
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF003366).copy(alpha = 0.1f)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        val formattedPrice = "S/ %.2f".format(item.sale_unit_price)
                        Text(
                            text = formattedPrice,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF003366),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    // Stock
                    val stockText = if (item.stock.toDouble().toInt() > 0) {
                        "Stock: ${item.stock.toDouble().toInt()}"
                    } else {
                        "Agotado"
                    }

                    Text(
                        text = stockText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (item.stock.toDouble().toInt() > 0) Color(0xFF28A745) else Color(0xFFDC3545),
                        fontWeight = FontWeight.Medium
                    )
                }

//                if (!canAddProduct) {
//                    Spacer(modifier = Modifier.height(4.dp))
//                    Box(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .background(Color(0xFFDC3545).copy(alpha = 0.1f))
//                            .padding(8.dp)
//                    ) {
//                        Text(
//                            text = "No disponible por falta de stock",
//                            color = Color(0xFFDC3545),
//                            style = MaterialTheme.typography.bodySmall,
//                            textAlign = TextAlign.Center,
//                            modifier = Modifier.fillMaxWidth()
//                        )
//                    }
//                }
            }
        }
    }
}