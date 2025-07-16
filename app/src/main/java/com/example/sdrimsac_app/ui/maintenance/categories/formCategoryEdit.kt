package com.example.sdrimsac_app.ui.maintenance.categories

import android.content.Context
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.ViewModel.CategoryFormEditViewModel
import com.example.sdrimsac_app.ViewModel.FormCategoryViewModel
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.models.CategoryForm
import com.example.sdrimsac_app.ui.components.ErrorView
import com.example.sdrimsac_app.ui.components.LoadingDataCard
import com.example.sdrimsac_app.ui.components.LoadingView
import com.example.sdrimsac_app.ui.components.StyledTextFieldWithCounter
import com.example.sdrimsac_app.ui.components.SuccessDialog
import com.example.sdrimsac_app.ui.components.WarningDialog

@Composable
fun FormCategoryEdit(
    categoryId: String,
    context: Context,
    categoryEditViewModel: CategoryFormEditViewModel,
    onCancel: () -> Unit,
    onSave: (CategoryForm) -> Unit = {},
    onRecargar: () -> Unit = {},
) {
    // Observar los datos de la categoría seleccionada
    val selectedCategory by categoryEditViewModel.selectedCategory.observeAsState()
    val isLoading by categoryEditViewModel.isLoading.observeAsState(false)
    val error by categoryEditViewModel.error.observeAsState()

    // Estados locales
    var name by remember { mutableStateOf("") }
    var icono by remember { mutableStateOf("") }

    // Estado para los diálogos
    var showAlertDialog by remember { mutableStateOf(false) }
    var successDialog by remember { mutableStateOf(false) }

    // Variable para controlar si ya se inicializaron los datos
    var dataInitialized by remember { mutableStateOf(false) }

    val formCategoryViewModel: FormCategoryViewModel = viewModel()

    // Obtener token
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", "") ?: ""

    // Cargar datos de la categoría
    LaunchedEffect(categoryId) {
        if (categoryId.isNotEmpty() && selectedCategory == null) {
            val fqdn = getSavedFqdn(context)
            Log.d("FormCategoryEdit", "Cargando categoría ID: $categoryId")

            if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
                categoryEditViewModel.EditCategory(token, fqdn, categoryId)
            } else {
                Log.e("FormCategoryEdit", "Token o FQDN no encontrado")
            }
        }
    }

    // Inicializar el servicio API para guardar
    LaunchedEffect(Unit) {
        val fqdn = getSavedFqdn(context)
        if (!fqdn.isNullOrEmpty()) {
            formCategoryViewModel.initializeApiService(fqdn)
        }
    }

    // Inicializar los estados locales cuando se cargan los datos
    LaunchedEffect(selectedCategory) {
        selectedCategory?.let { category ->
            if (!dataInitialized) {
                Log.d("FormCategoryEdit", "Inicializando datos del formulario: $category")

                name = category.name ?: ""
                icono = category.icono ?: ""

                dataInitialized = true
            }
        }
    }
    // Limpiar al salir
    DisposableEffect(Unit) {
        onDispose {
            categoryEditViewModel.clearSelectedCategory()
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
                                text = "Editar Categoría",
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
                            LoadingDataCard()
                        }
                        error != null -> {
                            ErrorView(
                                errorMessage = error,
                                onAction = onCancel
                            )
                        }
                        selectedCategory != null && dataInitialized -> {
                            val scrollState = rememberScrollState()
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(scrollState)
                                    .padding(24.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                StyledTextFieldWithCounter(
                                        value = name,
                                        onValueChange = { name = it },
                                        label = "Nombre de la Categoría",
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
                                            if (!formCategoryViewModel.isApiInitialized) {
                                                Log.e("FormCategory", "API no inicializada")
                                                return@Button
                                            }
                                            // Validar campos antes de guardar
                                            if (name.isEmpty()) {
                                                showAlertDialog = true
                                            } else {
                                                val categoryId = selectedCategory?.id ?: 0
                                                formCategoryViewModel.saveCategory(
                                                    token = token,
                                                    name = name,
                                                    icono = icono,
                                                    id = categoryId
                                                ) { success ->
                                                    if (success == true) {
                                                        successDialog = true
                                                        onRecargar()
                                                        Log.d("FormCategory", "Categoría actualizada exitosamente")
                                                    } else {
                                                        Log.e("FormCategory", "Error al actualizar la categoría")
                                                    }
                                                }
                                                Log.d("FormCategory", "Token: $token")
                                                Log.d("FormCategory", "categoryId: $categoryId")
                                                Log.d("FormCategory", "name: $name")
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
                            LoadingView()
                        }
                    }
                }
            }
        }
        WarningDialog(
            visible = showAlertDialog,
            title = "Campos incompletos",
            message = "Por favor complete todos los campos requeridos.",
            onDismiss = { showAlertDialog = false }
        )
        SuccessDialog(
            visible = successDialog,
            title = "Categoría modificado",
            message = "La categoría se ha modificado exitosamente.",
            onDismiss = {
                successDialog = false
                onCancel()
            }
        )
    }
}