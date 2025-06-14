package com.example.sdrimsac_app.ui.items.product.tabs

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.sdrimsac_app.ui.items.product.ProductFormState
import com.example.sdrimsac_app.ui.items.product.TextFieldWithLabel
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneralTab(state: ProductFormState,
               onStateChange: (ProductFormState) -> Unit) {
    // Estados para los campos de texto
    var internalCode by remember { mutableStateOf(state.internalCode) }
    var externalCode by remember { mutableStateOf(state.externalCode) }
    var productName by remember { mutableStateOf(state.productName) }
    var secondaryName by remember { mutableStateOf(state.secondaryName) }
    var warehouse by remember { mutableStateOf(state.warehouse) }
    var category by remember { mutableStateOf(state.category) }
    var brand by remember { mutableStateOf(state.brand) }
    var model by remember { mutableStateOf(state.model) }
    var quality by remember { mutableStateOf(state.quality) }
    var affectation by remember { mutableStateOf(state.affectation) }
    var currency by remember { mutableStateOf(state.currency) }
    var salePrice by remember { mutableStateOf(state.salePrice) }
    var addDelivery by remember { mutableStateOf(state.addDelivery) }
    var commission by remember { mutableStateOf(state.commission) }
    var zone by remember { mutableStateOf(state.zone) }
    var location by remember { mutableStateOf(state.location) }
    var unitMeasure by remember { mutableStateOf(state.unitMeasure) }
    var minStock by remember { mutableStateOf(state.minStock) }
    var maxStock by remember { mutableStateOf(state.maxStock) }
    var container by remember { mutableStateOf(state.container) }
    var imageUri by remember { mutableStateOf<Uri?>(state.imageUri) }
    var scanningForInternal by remember { mutableStateOf(false) } // Variable para saber qué campo se está escaneando

    // Lanzador para escanear códigos de barras
    val barcodeLauncher = rememberLauncherForActivityResult(
        contract = ScanContract()
    ) { result ->
        if (result.contents != null) {
            // Asignar el código escaneado al campo correspondiente
            if (scanningForInternal) {
                internalCode = result.contents
            } else {
                externalCode = result.contents
            }
        }
    }

    // Función para iniciar el escáner
    fun startBarcodeScanner(isInternal: Boolean) {
        scanningForInternal = isInternal // Actualiza la variable para saber qué campo se está escaneando
        val options = ScanOptions().apply {
            setDesiredBarcodeFormats(ScanOptions.ALL_CODE_TYPES)
            setPrompt("Escanea el código de barras o qr del producto")
            setCameraId(0) // Usar cámara trasera
            setBeepEnabled(true)
            setBarcodeImageEnabled(true)
            setOrientationLocked(false)
        }
        barcodeLauncher.launch(options)
    }

    // Sincronizar con estado global cuando cambien los valores
    LaunchedEffect(
        internalCode, externalCode, productName, secondaryName, warehouse,
        category, brand, model, quality, affectation, currency, salePrice,
        addDelivery, commission, zone, location, unitMeasure, minStock,
        maxStock, container, imageUri
    ) {
        onStateChange(state.copy(
            internalCode = internalCode,
            externalCode = externalCode,
            productName = productName,
            secondaryName = secondaryName,
            warehouse = warehouse,
            category = category,
            brand = brand,
            model = model,
            quality = quality,
            affectation = affectation,
            currency = currency,
            salePrice = salePrice,
            addDelivery = addDelivery,
            commission = commission,
            zone = zone,
            location = location,
            unitMeasure = unitMeasure,
            minStock = minStock,
            maxStock = maxStock,
            container = container,
            imageUri = imageUri
        ))
    }

    // Lanzador para seleccionar imagen
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { imageUri = it }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()) // HABILITAR SCROLL VERTICAL
    ) {
        // Fila principal que contiene los campos de código y la imagen
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            // Columna para los códigos (ocupa 60% del espacio)
            Column(
                modifier = Modifier
                    .weight(0.6f)
                    .padding(end = 16.dp)
            ) {
                // Campo Código Interno con botón de escáner
                Text(
                    text = "Código Interno",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = internalCode,
                        onValueChange = { internalCode = it },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        placeholder = {
                            Text("Introduce código interno", color = Color.Gray)
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.LightGray,
                            unfocusedContainerColor = Color.LightGray,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )
                    // Botón para escanear código de barras
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(
                                Color(0xFF003366),
                                RoundedCornerShape(8.dp)
                            )
                            .clickable {
                                startBarcodeScanner(true) // Indica que es para el código interno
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

                Spacer(modifier = Modifier.height(16.dp))

                // Campo Código Externo con botón de escáner
                Text(
                    text = "Código Externo",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = externalCode,
                        onValueChange = { externalCode = it },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        placeholder = {
                            Text("Introduce código externo", color = Color.Gray)
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.LightGray,
                            unfocusedContainerColor = Color.LightGray,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )
                    // Botón para escanear código de barras
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(
                                Color(0xFF003366),
                                RoundedCornerShape(8.dp)
                            )
                            .clickable {
                                startBarcodeScanner(false) // Indica que es para el código externo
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
            }

            // Recuadro para la imagen (ocupa 40% del espacio)
            Column(
                modifier = Modifier.weight(0.4f)
            ) {
                Text(
                    text = "Imagen del Producto",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.LightGray)
                        .clickable { launcher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (imageUri != null) {
                        // Mostrar la imagen seleccionada con un botón de cambiar
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = rememberAsyncImagePainter(
                                    ImageRequest
                                        .Builder(LocalContext.current)
                                        .data(imageUri)
                                        .build()
                                ),
                                contentDescription = "Imagen del producto",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )

                            // Botón flotante para cambiar imagen
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp)
                                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(50))
                            ) {
                                IconButton(
                                    onClick = { launcher.launch("image/*") },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Cambiar imagen",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    } else {
                        IconButton(
                            onClick = { launcher.launch("image/*") },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Añadir imagen",
                                tint = Color.Gray
                            )
                        }
                    }
                }
            }
        }

        // SECCIÓN 1: Campos básicos
        TextFieldWithLabel(
            value = productName,
            onValueChange = { productName = it },
            label = "Nombre del Producto",
            placeholder = "Introduce el nombre del producto"
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextFieldWithLabel(
            value = secondaryName,
            onValueChange = { secondaryName = it },
            label = "Nombre Secundario",
            placeholder = "Introduce nombre secundario"
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextFieldWithLabel(
            value = warehouse,
            onValueChange = { warehouse = it },
            label = "Almacén",
            placeholder = "Selecciona almacén"
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextFieldWithLabel(
            value = category,
            onValueChange = { category = it },
            label = "Categoría",
            placeholder = "Selecciona categoría"
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextFieldWithLabel(
            value = brand,
            onValueChange = { brand = it },
            label = "Marca",
            placeholder = "Selecciona marca"
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextFieldWithLabel(
            value = model,
            onValueChange = { model = it },
            label = "Modelo",
            placeholder = "Introduce modelo"
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextFieldWithLabel(
            value = quality,
            onValueChange = { quality = it },
            label = "Calidad",
            placeholder = "Selecciona calidad"
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextFieldWithLabel(
            value = affectation,
            onValueChange = { affectation = it },
            label = "Afectación",
            placeholder = "Selecciona afectación"
        )

        Spacer(modifier = Modifier.height(16.dp))

        // SECCIÓN 4: Moneda y Precio de Venta
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                TextFieldWithLabel(
                    value = currency,
                    onValueChange = { currency = it },
                    label = "Moneda",
                    placeholder = "Selecciona moneda"
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                TextFieldWithLabel(
                    value = salePrice,
                    onValueChange = { salePrice = it },
                    label = "Precio de Venta",
                    placeholder = "0.00"
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // SECCIÓN 5: Add Delivery y Comisión
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                TextFieldWithLabel(
                    value = addDelivery,
                    onValueChange = { addDelivery = it },
                    label = "Add Delivery",
                    placeholder = "0.00"
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                TextFieldWithLabel(
                    value = commission,
                    onValueChange = { commission = it },
                    label = "Comisión por Producto",
                    placeholder = "0.00"
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // SECCIÓN 6: Zona y Ubicación
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                TextFieldWithLabel(
                    value = zone,
                    onValueChange = { zone = it },
                    label = "Zona",
                    placeholder = "Selecciona zona"
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                TextFieldWithLabel(
                    value = location,
                    onValueChange = { location = it },
                    label = "Ubicación",
                    placeholder = "Selecciona ubicación"
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // SECCIÓN 7: Unidad de Medida y Contenedor
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                TextFieldWithLabel(
                    value = unitMeasure,
                    onValueChange = { unitMeasure = it },
                    label = "Unidad de Medida",
                    placeholder = "Selecciona unidad"
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                TextFieldWithLabel(
                    value = container,
                    onValueChange = { container = it },
                    label = "Contenedor",
                    placeholder = "Selecciona contenedor"
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // SECCIÓN 8: Stock Mínimo y Máximo
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                TextFieldWithLabel(
                    value = minStock,
                    onValueChange = { minStock = it },
                    label = "Stock Mínimo",
                    placeholder = "0"
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                TextFieldWithLabel(
                    value = maxStock,
                    onValueChange = { maxStock = it },
                    label = "Stock Máximo",
                    placeholder = "0"
                )
            }
        }

        // Espacio final para permitir desplazamiento
        Spacer(modifier = Modifier.height(32.dp))
    }
}