package com.example.sdrimsac_app.ui.items.product.tabs

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.sdrimsac_app.ui.items.product.ProductFormState
import com.example.sdrimsac_app.ui.items.product.TextFieldWithLabel
import com.example.sdrimsac_app.ui.items.product.TextFieldWithLabelNumber
import com.example.sdrimsac_app.ui.items.product.TextFieldWithScanner
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

// Constante para la API Key (mejor guardarla en un lugar seguro)
private const val REMOVE_BG_API_KEY = "ANGQYQoNmN4nKVXYBxKtruVB"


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
    // Estados para el menú de opciones de imagen
    var showImageOptionsMenu by remember { mutableStateOf(false) }

    // Estados para el procesamiento de imagen
    var processedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isProcessingImage by remember { mutableStateOf(false) }
    var showBackgroundRemoved by remember { mutableStateOf(false) }
    var originalImageUri by remember { mutableStateOf<Uri?>(null) }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Cliente HTTP
    val okHttpClient = remember {
        OkHttpClient.Builder()
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .build()
    }

    // Función para guardar imagen procesada
    fun saveProcessedImage(bitmap: Bitmap): Uri? {
        return try {
            val file = File(
                context.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES),
                "processed_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.png"
            )

            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }

            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        } catch (e: Exception) {
            null
        }
    }

    // Función para procesar imagen con Remove.bg
    fun processImageWithRemoveBg(uri: Uri) {
        coroutineScope.launch {
            isProcessingImage = true
            originalImageUri = uri

            try {
                // Convertir URI a File
                val inputStream = context.contentResolver.openInputStream(uri)
                val tempFile = File(context.cacheDir, "temp_image_${System.currentTimeMillis()}.jpg")

                withContext(Dispatchers.IO) {
                    FileOutputStream(tempFile).use { output ->
                        inputStream?.copyTo(output)
                    }
                }

                // Crear la petición para Remove.bg
                val requestBody = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart(
                        "image_file",
                        tempFile.name,
                        tempFile.asRequestBody("image/jpeg".toMediaType())
                    )
                    .addFormDataPart("size", "auto") // auto, preview, small, regular, medium, hd, 4k
                    .addFormDataPart("type", "auto") // auto, person, product, car
                    .build()

                val request = Request.Builder()
                    .url("https://api.remove.bg/v1.0/removebg")
                    .addHeader("X-Api-Key", REMOVE_BG_API_KEY)
                    .post(requestBody)
                    .build()

                withContext(Dispatchers.IO) {
                    val response = okHttpClient.newCall(request).execute()

                    if (response.isSuccessful) {
                        response.body?.let { responseBody ->
                            val bytes = responseBody.bytes()
                            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)

                            withContext(Dispatchers.Main) {
                                processedBitmap = bitmap
                                showBackgroundRemoved = true

                                // Guardar la imagen procesada
                                val processedUri = saveProcessedImage(bitmap)
                                processedUri?.let {
                                    imageUri = it
                                }
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                context,
                                "Error: ${response.code} - ${response.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                    tempFile.delete()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        "Error al procesar imagen: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } finally {
                isProcessingImage = false
            }
        }
    }

    // Crear archivo temporal para la foto
    val photoFile = remember {
        File(
            context.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES),
            "photo_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.jpg"
        )
    }

    val photoUri = remember {
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            photoFile
        )
    }

    // Lanzadores existentes...
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            imageUri = it
            showImageOptionsMenu = false
            showBackgroundRemoved = false
            processedBitmap = null
            originalImageUri = null
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            imageUri = photoUri
            showImageOptionsMenu = false
            showBackgroundRemoved = false
            processedBitmap = null
            originalImageUri = null
        }
    }

    // Lanzador para solicitar permisos de cámara
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch(photoUri)
        } else {
            Toast.makeText(context, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
        }
    }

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

    // Función para tomar foto
    fun takePhoto() {
        when {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                cameraLauncher.launch(photoUri)
            }
            else -> {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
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
    /*val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { imageUri = it }
    }*/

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Campo con scanner
                    TextFieldWithScanner(
                        value = internalCode,
                        onValueChange = { internalCode = it },
                        label = "Código Interno",
                        placeholder = "Ej: POL-001",
                        onScanClick = { startBarcodeScanner(true) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Campo con scanner
                    TextFieldWithScanner(
                        value = externalCode,
                        onValueChange = { externalCode = it },
                        label = "Código Externo",
                        placeholder = "Ej: POL-001",
                        onScanClick = { startBarcodeScanner(false) },
                        modifier = Modifier.weight(1f)
                    )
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
                        .background(Color.White)
                        .clickable { showImageOptionsMenu = true },
                    contentAlignment = Alignment.Center
                ) {
                    if (imageUri != null) {
                        // Mostrar la imagen seleccionada con un botón de cambiar
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            // Mostrar imagen procesada si está disponible, si no la original
                            if (showBackgroundRemoved && processedBitmap != null) {
                                Image(
                                    bitmap = processedBitmap!!.asImageBitmap(),
                                    contentDescription = "Imagen del producto sin fondo",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Fit
                                )
                            } else {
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
                            }

                            // Indicador de procesamiento
                            if (isProcessingImage) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.7f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            modifier = Modifier.size(48.dp)
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(
                                            text = "Quitando fondo...",
                                            color = Color.White,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }

                            // Botones flotantes
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp)
                            ) {
                                // Botón para quitar/restaurar fondo
                                if (!isProcessingImage) {
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (showBackgroundRemoved)
                                                    Color(0xFF4CAF50).copy(alpha = 0.9f)
                                                else
                                                    Color.Black.copy(alpha = 0.6f),
                                                RoundedCornerShape(50)
                                            )
                                            .clickable {
                                                if (showBackgroundRemoved) {
                                                    // Restaurar imagen original
                                                    imageUri = originalImageUri
                                                    showBackgroundRemoved = false
                                                    processedBitmap = null
                                                } else {
                                                    // Procesar para quitar fondo
                                                    imageUri?.let { uri ->
                                                        processImageWithRemoveBg(uri)
                                                    }
                                                }
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (showBackgroundRemoved)
                                                    Icons.Default.RestoreFromTrash
                                                else
                                                    Icons.Default.AutoFixHigh,
                                                contentDescription = if (showBackgroundRemoved)
                                                    "Restaurar original"
                                                else
                                                    "Quitar fondo",
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            if (showBackgroundRemoved) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                // Botón para cambiar imagen
                                Box(
                                    modifier = Modifier
                                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(50))
                                ) {
                                    IconButton(
                                        onClick = { showImageOptionsMenu = true },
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
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddAPhoto,
                                contentDescription = "Añadir imagen",
                                tint = Color.Gray,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Toca para añadir",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // Indicador de estado mejorado
                if (imageUri != null && !isProcessingImage) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (showBackgroundRemoved)
                                Color(0xFFE8F5E9)
                            else
                                Color(0xFFF5F5F5)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (showBackgroundRemoved) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF4CAF50),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Fondo eliminado",
                                    fontSize = 12.sp,
                                    color = Color(0xFF4CAF50),
                                    fontWeight = FontWeight.Medium
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Toca la varita para quitar fondo",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }

                // Menú de opciones para imagen
                DropdownMenu(
                    modifier = Modifier.background(Color(0xFFe5edf5)),
                    expanded = showImageOptionsMenu,
                    onDismissRequest = { showImageOptionsMenu = false }
                ) {
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoCamera,
                                    contentDescription = null,
                                    tint = Color(0xFF003366),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Tomar foto")
                            }
                        },
                        onClick = {
                            showImageOptionsMenu = false
                            takePhoto()
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoLibrary,
                                    contentDescription = null,
                                    tint = Color(0xFF003366),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Seleccionar de galería")
                            }
                        },
                        onClick = {
                            showImageOptionsMenu = false
                            galleryLauncher.launch("image/*")
                        }
                    )
                    if (imageUri != null) {
                        Divider()
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = Color.Red,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("Eliminar imagen", color = Color.Red)
                                }
                            },
                            onClick = {
                                imageUri = null
                                processedBitmap = null
                                showBackgroundRemoved = false
                                originalImageUri = null
                                showImageOptionsMenu = false
                            }
                        )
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
                TextFieldWithLabelNumber(
                    value = salePrice,
                    onValueChange = { newValue ->
                        salePrice = filterDecimalInput(salePrice, newValue)
                    },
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
                TextFieldWithLabelNumber(
                    value = addDelivery,
                    onValueChange = { newValue ->
                        addDelivery = filterDecimalInput(addDelivery, newValue)
                    },
                    label = "Add Delivery",
                    placeholder = "0.00"
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                TextFieldWithLabelNumber(
                    value = commission,
                    onValueChange = { newValue ->
                        commission = filterDecimalInput(commission, newValue)
                    },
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
                TextFieldWithLabelNumber(
                    value = minStock,
                    onValueChange = { newValue ->
                        minStock = filterIntegerInput(newValue)
                    },
                    label = "Stock Mínimo",
                    placeholder = "0"
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                TextFieldWithLabelNumber(
                    value = maxStock,
                    onValueChange = { mewValue ->
                        maxStock = filterIntegerInput(mewValue)
                    },
                    label = "Stock Máximo",
                    placeholder = "0"
                )
            }
        }

        // Espacio final para permitir desplazamiento
        Spacer(modifier = Modifier.height(32.dp))
    }
}

// Función para validar números con decimales
fun filterDecimalInput(currentValue: String, newValue: String): String {
    return newValue.filter { char ->
        char.isDigit() || (char == '.' && !currentValue.contains('.'))
    }
}
// Función para validar solo números enteros
fun filterIntegerInput(newValue: String): String {
    return newValue.filter { it.isDigit() }
}
