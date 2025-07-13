package com.example.sdrimsac_app.ui.maintenance.brands

import android.content.Context
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.ViewModel.BrandFormEditviewModel
import com.example.sdrimsac_app.ViewModel.FormBrandViewModel
import com.example.sdrimsac_app.ViewModel.FormCategoryViewModel
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.models.BrandForm
import com.example.sdrimsac_app.ui.maintenance.categories.StyledTextField
import kotlinx.coroutines.delay

@Composable
fun FormBrandEdit(
    brandId: String,
    context: Context,
    brandEditViewModel: BrandFormEditviewModel,
    onCancel: () -> Unit,
    onSave: (BrandForm) -> Unit = {},
    onRecargar: () -> Unit = {},
    onCancelarWithReset: () -> Unit = {},
) {
    // Observar los datos de la marca seleccionada
    val selectedBrand by brandEditViewModel.selectedBrand.observeAsState()
    val isLoading by brandEditViewModel.isLoading.observeAsState(false)
    val error by brandEditViewModel.error.observeAsState()

    // Estados locales
    var name by remember { mutableStateOf("") }

    // Estado para los diálogos
    var showAlertDialog by remember { mutableStateOf(false) }
    var successDialog by remember { mutableStateOf(false) }

    // Variable para controlar si ya se inicializaron los datos
    var dataInitialized by remember { mutableStateOf(false) }

    val formBrandViewModel: FormBrandViewModel = viewModel()

    // Obtener token
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", "") ?: ""

    // Cargar datos de la marca
    LaunchedEffect(brandId) {
        if (brandId.isNotEmpty() && selectedBrand == null) {
            val fqdn = getSavedFqdn(context)
            Log.d("FormBrandEdit", "Cargando marca ID: $brandId")

            if (token.isNotEmpty() && fqdn != null) {
                brandEditViewModel.loadBrand(token, fqdn, brandId)
            } else {
                Log.e("FormBrandEdit", "Token o FQDN no encontrado")
            }
        }
    }

    // Inicializar el servicio API para guardar
    LaunchedEffect(Unit) {
        val fqdn = getSavedFqdn(context)
        if (fqdn != null) {
            formBrandViewModel.initializeApiService(fqdn)
        }
    }

    // Inicializar los estados locales cuando se cargan los datos
    LaunchedEffect(selectedBrand) {
        selectedBrand?.let { brand ->
            if (!dataInitialized) {
                Log.d("FormBrandEdit", "Inicializando datos del formulario: $brand")
                name = brand.name ?: ""
                dataInitialized = true
            }
        }
    }

    // Limpiar al salir
    DisposableEffect(Unit) {
        onDispose {
            brandEditViewModel.clearSelectedBrand()
            dataInitialized = false
        }
    }

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.35f),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .background(
                            Color(0xFF073f68),
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                        )
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Editar Marca",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(
                            onClick = onCancel
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cerrar",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                // Contenido
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    when {
                        isLoading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = Color(0xFF073f68),
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "Cargando datos de la marca...",
                                        fontSize = 16.sp,
                                        color = Color(0xFF4A5568)
                                    )
                                }
                            }
                        }

                        error != null -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Error,
                                        contentDescription = null,
                                        tint = Color.Red,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "Error al cargar los datos",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Red
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = error ?: "",
                                        fontSize = 14.sp,
                                        color = Color(0xFF073f68),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(24.dp))

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Button(
                                            onClick = onCancel,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF073f68)
                                            )
                                        ) {
                                            Text("Cerrar")
                                        }
                                    }
                                }
                            }
                        }

                        selectedBrand != null && dataInitialized -> {
                            val scrollState = rememberScrollState()
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(scrollState)
                                    .padding(24.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                    StyledTextField(
                                        value = name,
                                        onValueChange = { name = it },
                                        label = "Nombre de la Marca",
                                        icon = Icons.Default.Category,
                                        maxLength = 20
                                    )

                                Spacer(modifier = Modifier.height(8.dp))

                                // Botones de acción
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onCancel,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(56.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(2.dp, Color(0xFF073f68)),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = Color(0xFF073f68)
                                        )
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Cancel,
                                                contentDescription = null,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Cancelar",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            if (!formBrandViewModel.isApiInitialized) {
                                                Log.e("FormBrand", "API no inicializada")
                                                return@Button
                                            }

                                            // Validar campos antes de guardar
                                            if (name.isEmpty()) {
                                                showAlertDialog = true
                                            } else {
                                                val brandId = selectedBrand?.id ?: 0
                                                formBrandViewModel.saveBrand(
                                                    token = token,
                                                    name = name,
                                                    id = brandId
                                                ) { success ->
                                                    if (success == true) {
                                                        successDialog = true
                                                        onRecargar()
                                                        Log.d("FormBrand", "Marca actualizada exitosamente")
                                                    } else {
                                                        Log.e("FormBrand", "Error al actualizar la marca")
                                                    }
                                                }
                                                Log.d("FormBrand", "Token: $token")
                                                Log.d("FormBrand", "brandId: $brandId")
                                                Log.d("FormBrand", "name: $name")
                                            }
                                        },
                                        enabled = name.isNotBlank(),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(56.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF073f68),
                                            disabledContainerColor = Color.Gray
                                        ),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Save,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Guardar",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(
                                        color = Color(0xFF073f68),
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "Preparando formulario...",
                                        fontSize = 16.sp,
                                        color = Color(0xFF4A5568)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // AlertDialog estilizado para campos vacíos
        if (showAlertDialog) {
            LaunchedEffect(showAlertDialog) {
                delay(2000)
                showAlertDialog = false
            }

            Dialog(
                onDismissRequest = { showAlertDialog = false },
                properties = DialogProperties(
                    dismissOnBackPress = false,
                    dismissOnClickOutside = false
                )
            ) {
                Surface(
                    modifier = Modifier
                        .width(300.dp)
                        .wrapContentHeight(),
                    shape = MaterialTheme.shapes.extraLarge,
                    tonalElevation = 24.dp,
                    shadowElevation = 8.dp,
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(48.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Campos incompletos",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Por favor complete todos los campos requeridos.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // AlertDialog estilizado para éxito
        if (successDialog) {
            LaunchedEffect(successDialog) {
                delay(2000)
                successDialog = false
                onCancel()
            }

            Dialog(
                onDismissRequest = {
                    successDialog = false
                    onCancel()
                },
                properties = DialogProperties(
                    dismissOnBackPress = false,
                    dismissOnClickOutside = false
                )
            ) {
                Surface(
                    modifier = Modifier
                        .width(300.dp)
                        .wrapContentHeight(),
                    shape = MaterialTheme.shapes.extraLarge,
                    tonalElevation = 24.dp,
                    shadowElevation = 8.dp,
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Marca modificada",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "La marca se ha modificado exitosamente.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}