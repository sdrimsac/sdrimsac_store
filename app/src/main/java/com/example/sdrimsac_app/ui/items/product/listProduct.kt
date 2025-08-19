package com.example.sdrimsac_app.ui.items.product

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AllInbox
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.zxing.client.android.Intents
import com.journeyapps.barcodescanner.CaptureActivity
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.filled.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import coil.compose.AsyncImage
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.ViewModel.ItemViewModel
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.models.Items
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import kotlinx.coroutines.flow.flowOf
import com.example.sdrimsac_app.ui.components.LoadingDataCard
import com.example.sdrimsac_app.ui.components.ErrorViewSin
import com.example.sdrimsac_app.ui.components.EmptyListMessage



@Composable
fun ListProductScreen(navController: NavController, ItemViewModel: ItemViewModel = viewModel()) {
    var searchText by remember { mutableStateOf("") }
    val context = LocalContext.current
    var openForm by remember { mutableStateOf(false) }
    var formKey by remember { mutableIntStateOf(0) }
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", null)
    val fqdn = getSavedFqdn(context)
    val searchFlow = remember { mutableIntStateOf(0) }



    /*fun recargarItems() {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            ItemViewModel.RecordItems(token, fqdn)
        }
    }*/

    /*val items = remember(token, fqdn) {
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            ItemViewModel.RecordItems(token, fqdn, searchText)
        } else {
            flowOf(PagingData.empty())
        }
    }.collectAsLazyPagingItems()*/


    // Añade un nuevo remember para searchText
    val items = remember(token, fqdn, searchText) {
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            // Si hay texto de búsqueda, aplicamos el filtro
            if (searchText.isNotEmpty()) {
                ItemViewModel.RecordItems(token, fqdn, searchText.trim())
            } else {
                // Si no hay texto de búsqueda, traemos todos los productos
                ItemViewModel.RecordItems(token, fqdn, "")
            }
        } else {
            flowOf(PagingData.empty())
        }
    }.collectAsLazyPagingItems()

    val isLoading by ItemViewModel.isLoading.observeAsState(false)
    val error by ItemViewModel.error.observeAsState()

    //val items = ItemViewModel.RecordItems(token, fqdn).collectAsLazyPagingItems()


    /*LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        Log.d("category", "Token obtenido en LaunchedEffect: $token")
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            ItemViewModel.RecordItems(token, fqdn)
        } else {
            Log.e("PersonsScreen", "Token o FQDN no encontrado o vacío en LaunchedEffect")
        }
    }*/

    /*val filteredItems = items.itemSnapshotList.items.filter {
        it.description.contains(searchText, ignoreCase = true) == true ||
                it.internal_id.contains(searchText, ignoreCase = true) == true
    }*/

    Column (
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9))
    ) {
        // Encabezado
        ListProductHeader(navController)
        // Campo de búsqueda
        SearchProduct(
            searchText = searchText,
            onSearchTextChange = { searchText = it },
            onScanBarcode = { barcode ->
                searchText = barcode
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
                items = items,
                onProductClick = { productId ->
                    navController.navigate("productDetail/$productId")
                },
                isLoading = isLoading,
                error = error
            )
        }
    }
}

@Composable
fun ListProductHeader(navController: NavController, token: String? = null) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFC4C3B9))
    ) {
        // Encabezado
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF003366))
                .padding(vertical = 16.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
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
                    text = "Lista",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp)) // Espacio reducido entre texto e icono
                Icon(
                    imageVector = Icons.Default.AllInbox,
                    contentDescription = "Inventario",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
            // Espacio para alinear el icono a la derecha
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(Color.White)
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = {
                        navController.navigate("createProduct?token=$token") // Navegar a la pantalla de creación de producto
                    },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Inventario",
                        tint = Color(0xFF003366),
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SearchProduct(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    onScanBarcode: (String) -> Unit
) {
    val context = LocalContext.current

    // Lanzador para el escáner
    val barcodeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val barcode = result.data?.getStringExtra(Intents.Scan.RESULT)
            barcode?.let {
                onScanBarcode(it)
            }
        } else if (result.resultCode == Activity.RESULT_CANCELED) {
            Toast.makeText(context, "Escaneo cancelado", Toast.LENGTH_SHORT).show()
        }
    }

    // Lanzador para permisos de cámara
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchBarcodeScanner(context, barcodeLauncher)
        } else {
            Toast.makeText(context, "Se requiere permiso de cámara", Toast.LENGTH_SHORT).show()
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = searchText,
            onValueChange = { onSearchTextChange(it) },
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
                if (searchText.isNotEmpty()) {
                    IconButton(onClick = { onSearchTextChange("") }) {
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

        // Botón de escáner de código de barras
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
                imageVector = Icons.Default.CameraAlt,
                contentDescription = "Escanear código de barras",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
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
        putExtra(Intents.Scan.FORMATS, "QR_CODE,CODE_128,CODE_39,EAN_13,UPC_A") // Formatos soportados
    }
    launcher.launch(intent)
}

@Composable
fun ProductList(
    items: LazyPagingItems<Items>,
    onProductClick: (String) -> Unit,
    isLoading: Boolean = false,
    error: String? = null
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 0.dp)
    ) {
        // Estados de carga y error
        if (isLoading && items.itemCount == 0) {
            item {
                LoadingDataCard()
            }
        }
        error?.let { errorMessage ->
            item {
                ErrorViewSin(errorMessage = errorMessage)
            }
        }

        if (!isLoading && items.itemCount == 0 && error == null) {
            item {
                EmptyListMessage(itemName = "Productos")
            }
        }
        items(items.itemCount) { index ->
            val item = items[index]
            item?.let {
                ProductListItem(
                    item = it,
                    onClick = { onProductClick(item.id) }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun ProductListItem(
    item: Items,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(Color.White, shape = RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Imagen del producto
        Box(
            modifier = Modifier
                .size(70.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.LightGray),
            contentAlignment = Alignment.Center
        ) {
            if (item.image_url != null) {
                // Usar Coil para cargar imágenes desde URL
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
                    modifier = Modifier.size(30.dp)
                )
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
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Código: ${item.internal_id}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "S/ ${"%.2f".format(item.sale_unit_price)}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF003366)
            )
        }
    }
}
