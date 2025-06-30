package com.example.sdrimsac_app.ui.items.product.tabs

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.sdrimsac_app.ui.items.product.TextFieldWithLabel
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.launch
import okhttp3.*
import java.util.*
import com.example.sdrimsac_app.models.ItemsForm
import com.example.sdrimsac_app.models.Affectation_igv_types
import com.example.sdrimsac_app.models.All_commercial_treatment
import com.example.sdrimsac_app.models.Area
import com.example.sdrimsac_app.models.Brand
import com.example.sdrimsac_app.models.Categories
import com.example.sdrimsac_app.models.Currency_types
import com.example.sdrimsac_app.models.Unit_types
import com.example.sdrimsac_app.models.Warehouse
import com.example.sdrimsac_app.models.Attribute_type
import com.example.sdrimsac_app.models.Configuration
import android.graphics.Bitmap
import android.net.Uri
import java.io.File
import java.text.SimpleDateFormat
import java.io.FileOutputStream
import androidx.core.content.FileProvider
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.MediaType.Companion.toMediaType
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts

const val REMOVE_BG_API_KEY = "ANGQYQoNmN4nKVXYBxKtruVB"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneralTab(state: ItemsForm,
               onStateChange: (ItemsForm) -> Unit,
               affectation_igv_types: List<Affectation_igv_types>,
               attribute_types: List<Attribute_type>,
               brands: List<Brand>,
               categories: List<Categories>,
               currency_types: List<Currency_types>,
               unit_types: List<Unit_types>,
               warehouses: List<Warehouse>,
               all_commercial_treatments: List<All_commercial_treatment>,
               configuration: Configuration,
               areas : List<Area>,
               ) {

    //private const val REMOVE_BG_API_KEY = "ANGQYQoNmN4nKVXYBxKtruVB"
    var internal_id by remember { mutableStateOf(state.internal_id) }
    var barcode by remember { mutableStateOf(state.barcode) }
    var description by remember { mutableStateOf(state.description) }
    var second_name by remember { mutableStateOf(state.second_name) }
    var category_id by remember { mutableStateOf(state.category_id) }
    var brand_id by remember { mutableStateOf(state.brand_id) }
    var model by remember { mutableStateOf(state.model) }
    //var area_id by remember { mutableStateOf(state.area_id) }
    var quality by remember { mutableStateOf(state.quality) }
    //var sale_affectation_igv_type_id by remember { mutableStateOf(state.sale_affectation_igv_type_id) }
    var purchase_affectation_igv_type_id by remember { mutableStateOf(state.purchase_affectation_igv_type_id) }
    var currency_type_id by remember { mutableStateOf(state.currency_type_id) }
    var sale_unit_price by remember { mutableStateOf(state.sale_unit_price) }
    var stock by remember { mutableStateOf(state.stock) }
    var stock_min by remember { mutableStateOf(state.stock_min) }
    var max_quantity by remember { mutableStateOf(state.max_quantity) }
    var location by remember { mutableStateOf(state.location) }
    //var warehouse_id by remember { mutableStateOf(state.warehouse_id) }
    //var warehouse_id by remember { mutableStateOf(if (state.warehouse_id.isNullOrEmpty()) "1" else state.warehouse_id) }
    val warehouse_id = remember { mutableStateOf(if (state.warehouse_id == null || state.warehouse_id == "") "1" else state.warehouse_id) }
    var sale_affectation_igv_type_id by remember { mutableStateOf(if (state.sale_affectation_igv_type_id.isNullOrEmpty()) "10" else state.sale_affectation_igv_type_id) }
    //var unitMeasure by remember { mutableStateOf(state.unitMeasure) }
    var unit_type_id by remember { mutableStateOf(if (state.unit_type_id.isNullOrEmpty()) "NIU" else state.unit_type_id) }
    //var area_id by remember { mutableStateOf(if (state.area_id.isNullOrEmpty()) "2" else state.area_id) }
    //val area_id = remember { mutableStateOf(if (state.area_id == null || state.area_id.toString() == "2") "2" else state.area_id.toString()) }
    //val area_id = remember { mutableStateOf(if (state.area_id == null || state.area_id.toString().isEmpty()) "2" else state.area_id.toString()) }
    //val selectedArea = areas.find { it.id == area_id.value.toIntOrNull() }
    val defaultAreaId = areas.find { it.id == 2 }?.id?.toString() ?: "2"
    val area_id = remember { mutableStateOf(if (state.area_id == null || state.area_id.toString().isEmpty()) defaultAreaId else state.area_id.toString()) }
    var image by remember { mutableStateOf(state.image) }
    var delivery_cost by remember { mutableStateOf(state.delivery_cost) }
    var image_url by remember { mutableStateOf(state.image_url) }
    var temp_path by remember { mutableStateOf(state.temp_path) }
    var scanningForInternal by remember { mutableStateOf(false) }
    //var item_type_id by remember { mutableStateOf(state.item_type_id) }

    //var expanded by remember { mutableStateOf(false) }
    var expandedWarehouse by remember { mutableStateOf(false) }
    var expandedCategory by remember { mutableStateOf(false) }
    var expandedBrand by remember { mutableStateOf(false) }
    var expandedAffectation by remember { mutableStateOf(false) }
    var expandedCurrency by remember { mutableStateOf(false) }
    var expandedArea by remember { mutableStateOf(false) }
    var expandedUnitType by remember { mutableStateOf(false) }

    //val selectedWarehouse = warehouses.find { it.id == warehouse_id.toIntOrNull() }
    val selectedWarehouse = warehouses.find { it.id == warehouse_id.value.toIntOrNull() }
    val selectedCategories = categories.find { it.id == category_id.toIntOrNull() }
    val selectedBrands = brands.find { it.id == brand_id.toIntOrNull() }
    val selectedAffectation = affectation_igv_types.find { it.id == sale_affectation_igv_type_id }
    val selectedCurrency = currency_types.find { it.id == currency_type_id }
    //val selectedArea = areas.find { it.id == area_id.toIntOrNull() }
    val selectedArea = areas.find { it.id == area_id.value.toIntOrNull() }
    val selectedUnitType = unit_types.find { it.id == unit_type_id }

    var showImageOptionsMenu by remember { mutableStateOf(false) }
    var showBackgroundRemoved by remember { mutableStateOf(false) }
    var isProcessingImage by remember { mutableStateOf(false) }
    var processedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    //var has_igv by remember { mutableStateOf(state.has_igv) }
    var has_igv by remember { mutableStateOf(state.has_igv ?: false) }

    //var image_url by remember { mutableStateOf(null) }
    //var originalImageUri by remember { mutableStateOf<Uri?>(null) }
    //var processedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var originalImageUri by remember { mutableStateOf<Uri?>(null) }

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
                internal_id = result.contents
            } else {
                barcode = result.contents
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
        internal_id, barcode, description, second_name, category_id,
        brand_id, sale_affectation_igv_type_id, model, quality, purchase_affectation_igv_type_id, currency_type_id, sale_unit_price,
        stock, stock_min, image, location, image_url, area_id, warehouse_id, temp_path, delivery_cost, unit_type_id, has_igv, max_quantity
    ) {
        onStateChange(state.copy(
            internal_id = internal_id,
            barcode = barcode,
            description = description,
            second_name = second_name,
            //warehouse_id = warehouse_id,
            warehouse_id = warehouse_id.value,
            category_id = category_id,
            brand_id = brand_id,
            model = model,
            quality = quality,
            sale_affectation_igv_type_id = sale_affectation_igv_type_id,
            currency_type_id = currency_type_id,
            sale_unit_price = sale_unit_price,
            //addDelivery = addDelivery,
            //commission = commission,
            //area_id = area_id.value,
            area_id = area_id.value.toIntOrNull() ?: 0,
            location = location,
            stock = stock,
            stock_min = stock_min,
            image = image,
            image_url = image_url,
            unit_type_id = unit_type_id,
            delivery_cost = delivery_cost,
            has_igv = has_igv,
            max_quantity = max_quantity
        ))
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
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
                        value = internal_id,
                        onValueChange = { internal_id = it },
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
                        value = barcode,
                        onValueChange = { barcode = it },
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
            value = description,
            onValueChange = { description = it },
            label = "Nombre del Producto",
            placeholder = "Introduce el nombre del producto"
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (configuration != null && configuration.show_second_name_external_code == true) {
            TextFieldWithLabel(
                value = second_name,
                onValueChange = { second_name = it },
                label = "Nombre Secundario",
                placeholder = "Introduce nombre secundario"
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        ExposedDropdownMenuBox(
            expanded = expandedWarehouse,
            onExpandedChange = { expandedWarehouse = !expandedWarehouse }
        ) {
            OutlinedTextField(
                value = selectedWarehouse?.description ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Almacén") },
                placeholder = { Text("Selecciona almacén") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedWarehouse) },
                modifier = Modifier.menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expandedWarehouse,
                onDismissRequest = { expandedWarehouse = false }
            ) {
                warehouses.forEach { warehouse ->
                    DropdownMenuItem(
                        text = { Text(warehouse.description) },
                        onClick = {
                            //warehouse_id = warehouse.id.toString()
                            //warehouse_id = warehouse.id.toString()
                            warehouse_id.value = warehouse.id.toString()
                            expandedWarehouse = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        ExposedDropdownMenuBox(
            expanded = expandedCategory,
            onExpandedChange = { expandedCategory = !expandedCategory }
        ) {
            OutlinedTextField(
                value = selectedCategories?.name ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Categoria") },
                placeholder = { Text("Selecciona categoria") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategory) },
                modifier = Modifier.menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expandedCategory,
                onDismissRequest = { expandedCategory = false }
            ) {
                categories.forEach { categories ->
                    DropdownMenuItem(
                        text = { Text(categories.name) },
                        onClick = {
                            //warehouse_id = warehouse.id.toString()
                            category_id = categories.id.toString()
                            expandedCategory = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        ExposedDropdownMenuBox(
            expanded = expandedBrand,
            onExpandedChange = { expandedBrand = !expandedBrand }
        ) {
            OutlinedTextField(
                value = selectedBrands?.name ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Marca") },
                placeholder = { Text("Seleccione marca") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedBrand) },
                modifier = Modifier.menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expandedBrand,
                onDismissRequest = { expandedBrand = false }
            ) {
                brands.forEach { brands ->
                    DropdownMenuItem(
                        text = { Text(brands.name) },
                        onClick = {
                            //warehouse_id = warehouse.id.toString()
                            brand_id = brands.id.toString()
                            expandedBrand = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextFieldWithLabel(
            value = model,
            onValueChange = { model = it },
            label = "Modelo",
            placeholder = "Introduce modelo"
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (unit_type_id != "ZZ") {

            TextFieldWithLabel(
                value = quality,
                onValueChange = { quality = it },
                label = "Calidad",
                placeholder = "Selecciona calidad"
            )

        }

        Spacer(modifier = Modifier.height(16.dp))

        ExposedDropdownMenuBox(
            expanded = expandedAffectation,
            onExpandedChange = { expandedAffectation = !expandedAffectation }
        ) {
            OutlinedTextField(
                value = selectedAffectation?.description ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Afectacion") },
                placeholder = { Text("Seleccione Afectacion igv") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedAffectation) },
                modifier = Modifier.menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expandedAffectation,
                onDismissRequest = { expandedAffectation = false }
            ) {
                affectation_igv_types.forEach { affectation_igv_types ->
                    DropdownMenuItem(
                        text = { Text(affectation_igv_types.description) },
                        onClick = {
                            //warehouse_id = warehouse.id.toString()
                            sale_affectation_igv_type_id = affectation_igv_types.id
                            expandedAffectation = false
                        }
                    )
                }
            }
        }

        //Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)
        ) {
            Checkbox(
                checked = has_igv,
                onCheckedChange = { has_igv = it }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Incluye IGV")
        }


        Spacer(modifier = Modifier.height(16.dp))

        // SECCIÓN 4: Moneda y Precio de Venta
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {

                ExposedDropdownMenuBox(
                    expanded = expandedCurrency,
                    onExpandedChange = { expandedCurrency = !expandedCurrency }
                ) {
                    OutlinedTextField(
                        value = selectedCurrency?.description ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("moneda") },
                        placeholder = { Text("Seleccione moneda") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCurrency) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedCurrency,
                        onDismissRequest = { expandedCurrency = false }
                    ) {
                        currency_types.forEach { currency_types ->
                            DropdownMenuItem(
                                text = { Text(currency_types.description) },
                                onClick = {
                                    currency_type_id = currency_types.id
                                    expandedCurrency = false
                                }
                            )
                        }
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                TextFieldWithLabel(
                    value = sale_unit_price,
                    onValueChange = { sale_unit_price = it },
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

                if (unit_type_id != "ZZ") {
                    TextFieldWithLabel(
                        value = delivery_cost,
                        onValueChange = { delivery_cost = it },
                        label = "Add Delivery",
                        placeholder = "0.00"
                    )
                }
            }
            //Column(modifier = Modifier.weight(1f)) {
            //    TextFieldWithLabel(
            //        value = commission,
            //        onValueChange = { commission = it },
            //        label = "Comisión por Producto",
            //        placeholder = "0.00"
            //    )
            //}
        }

        Spacer(modifier = Modifier.height(16.dp))

        // SECCIÓN 6: Zona y Ubicación
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {

                ExposedDropdownMenuBox(
                    expanded = expandedArea,
                    onExpandedChange = { expandedArea = !expandedArea }
                ) {
                    OutlinedTextField(
                        value = selectedArea?.description ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("zona") },
                        placeholder = { Text("Seleccione zona") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedArea) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedArea,
                        onDismissRequest = { expandedArea = false }
                    ) {
                        areas.forEach { areas ->
                            DropdownMenuItem(
                                text = { Text(areas.description) },
                                onClick = {
                                    //area_id = areas.id.toString()
                                    area_id.value = areas.id.toString()
                                    expandedArea = false
                                }
                            )
                        }
                    }
                }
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

                ExposedDropdownMenuBox(
                    expanded = expandedUnitType,
                    onExpandedChange = { expandedUnitType = !expandedUnitType }
                ) {
                    OutlinedTextField(
                        value = selectedUnitType?.description ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Unidad de medida") },
                        placeholder = { Text("Seleccione unidad de medida") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedUnitType) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedUnitType,
                        onDismissRequest = { expandedUnitType = false }
                    ) {
                        unit_types.forEach { unit_types ->
                            DropdownMenuItem(
                                text = { Text(unit_types.description) },
                                onClick = {
                                    unit_type_id = unit_types.id
                                    expandedUnitType = false
                                }
                            )
                        }
                    }
                }
            }
            //Column(modifier = Modifier.weight(1f)) {
            //    TextFieldWithLabel(
            //        value = container,
            //        onValueChange = { container = it },
            //        label = "Contenedor",
            //        placeholder = "Selecciona contenedor"
            //    )
            //}
        }

        Spacer(modifier = Modifier.height(16.dp))

        // SECCIÓN 8: Stock Mínimo y Máximo
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {

                if (unit_type_id != "ZZ"){
                    TextFieldWithLabel(
                        value = stock_min,
                        onValueChange = { stock_min = it },
                        label = "Stock Mínimo",
                        placeholder = "0"
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                TextFieldWithLabel(
                    value = max_quantity,
                    onValueChange = { max_quantity = it },
                    label = "Cantidad Maxima",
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
