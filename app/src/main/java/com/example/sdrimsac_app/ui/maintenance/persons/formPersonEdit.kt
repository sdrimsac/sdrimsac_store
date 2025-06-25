package com.example.sdrimsac_app.ui.maintenance.persons

import android.content.Context
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.ViewModel.PersonFormEditViewModel
import com.example.sdrimsac_app.ViewModel.PersonFormViewModel
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.models.*
import kotlinx.coroutines.delay

@Composable
fun FormPersonEdit(
    clienteId: String,
    countries: List<Country>,
    departments: List<Department>,
    provinces: List<Province>,
    districts: List<District>,
    identityDocumentTypes: List<IdentityDocumentType>,
    context: Context,
    personEditViewModel: PersonFormEditViewModel,
    onCancel: () -> Unit,
    onSave: (PersonForm) -> Unit = {},
    onRecargar: () -> Unit = {}, // <-- Agregado
    onCancelarWithReset: () -> Unit = {} // <-- Agregado
) {
    // Observar los datos del cliente seleccionado
    val selectedClient by personEditViewModel.selectedClient.observeAsState()
    val isLoading by personEditViewModel.isLoading.observeAsState(false)
    val error by personEditViewModel.error.observeAsState()

    //val personFormViewModel: PersonFormViewModel = viewModel()

    // Estado para el AlertDialog
    var showAlertDialog by remember { mutableStateOf(false) }
    var successDialog by remember { mutableStateOf(false) }

    // Estados locales para manejar los cambios del formulario
    var selectedDocumentType by remember { mutableStateOf("") }
    var documentNumber by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var selectedCountry by remember { mutableStateOf("") }
    var selectedDepartment by remember { mutableStateOf("") }
    var selectedProvince by remember { mutableStateOf("") }
    var selectedDistrict by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", "") ?: ""

    // Variable para controlar si ya se inicializaron los datos
    var dataInitialized by remember { mutableStateOf(false) }

    val personFormViewModel: PersonFormViewModel = viewModel()

    // Estado para el ID del tipo de documento
    var selectedDocumentTypeId by remember { mutableStateOf("") }

    // Cargar datos del cliente cuando se abre el modal
    LaunchedEffect(clienteId) {
        if (clienteId.isNotEmpty() && selectedClient == null) {
            val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
            val token = prefs.getString("token", null)
            val fqdn = getSavedFqdn(context)

            Log.d("FormPersonEdit", "Cargando cliente ID: $clienteId")
            Log.d("FormPersonEdit", "Token: $token")
            Log.d("FormPersonEdit", "FQDN: $fqdn")

            if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
                personEditViewModel.EditClients(token, fqdn, clienteId)
            } else {
                Log.e("FormPersonEdit", "Token o FQDN no encontrado")
            }
        }
    }

    LaunchedEffect(Unit) {
        val fqdn = getSavedFqdn(context)
        if (!fqdn.isNullOrEmpty()) {
            Log.d("FormPersonEdit", "Inicializando API con FQDN: $fqdn")
            personFormViewModel.initializeApiService(fqdn)
        } else {
            Log.e("FormPersonEdit", "FQDN es nulo o vacío")
        }
    }

    // Inicializar los estados locales cuando se cargan los datos del cliente
    LaunchedEffect(selectedClient) {
        selectedClient?.let { client ->
            if (!dataInitialized) {
                Log.d("FormPersonEdit", "Inicializando datos del formulario: $client")

                selectedDocumentTypeId = client.identity_document_type_id ?: ""

                selectedDocumentType = identityDocumentTypes.find {
                    it.id.toString() == client.identity_document_type_id
                }?.description ?: ""

                documentNumber = client.number ?: ""
                fullName = client.name ?: ""

                selectedCountry = countries.find {
                    it.id.toString() == client.country_id
                }?.description ?: ""

                selectedDepartment = departments.find {
                    it.id.toString() == client.department_id
                }?.description ?: ""

                selectedProvince = provinces.find {
                    it.id.toString() == client.province_id
                }?.description ?: ""

                selectedDistrict = districts.find {
                    it.id.toString() == client.district_id
                }?.description ?: ""

                address = client.address ?: ""

                dataInitialized = true
            }
        }
    }

    // Limpiar datos cuando se cierre el modal
    DisposableEffect(Unit) {
        onDispose {
            personEditViewModel.clearSelectedClient()
            // Resetear el flag de inicialización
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
                .fillMaxHeight(0.9f),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Header (mantener igual)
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
                                text = "Editar Cliente",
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

                // Contenido del formulario
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    when {
                        isLoading -> {
                            // Mostrar loading (mantener igual)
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
                                        text = "Cargando datos del cliente...",
                                        fontSize = 16.sp,
                                        color = Color(0xFF4A5568)
                                    )
                                }
                            }
                        }

                        error != null -> {
                            // Mostrar error (mantener igual)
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

                        selectedClient != null && dataInitialized -> {
                            // Mostrar formulario con los estados locales editables
                            val scrollScope = rememberScrollState()
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(scrollScope)
                                    .padding(24.dp),
                                verticalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                // Sección de Identificación
                                EditFormSection(
                                    title = "Identificación",
                                    icon = Icons.Default.Badge
                                ) {
                                    EditStyledDropdown(
                                        label = "Tipo de documento",
                                        value = selectedDocumentType,
                                        icon = Icons.Default.Description,
                                        options = identityDocumentTypes.map { it.description },
                                        onValueChange = { selectedDocumentType = it }
                                    )

                                    val maxDocLength = getMaxLengthByDocumentType(selectedDocumentTypeId)

                                    EditStyledTextFieldWithCounter(
                                        value = documentNumber,
                                        onValueChange = {
                                            if (it.length <= maxDocLength) {
                                                documentNumber = it
                                            }
                                        },
                                        label = "Número de documento",
                                        icon = Icons.Default.Numbers,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        maxLength = maxDocLength,
                                        count = "${documentNumber.length}/$maxDocLength"
                                    )

                                    EditStyledTextField(
                                        value = fullName,
                                        onValueChange = { fullName = it },
                                        label = "Nombre completo",
                                        icon = Icons.Default.Person
                                    )
                                }

                                // Sección de Ubicación
                                EditFormSection(
                                    title = "Ubicación",
                                    icon = Icons.Default.LocationOn
                                ) {
                                    EditStyledDropdown(
                                        label = "País",
                                        value = selectedCountry,
                                        icon = Icons.Default.Public,
                                        options = countries.map { it.description },
                                        onValueChange = { selectedCountry = it }
                                    )

                                    EditStyledDropdown(
                                        label = "Departamento",
                                        value = selectedDepartment,
                                        icon = Icons.Default.Map,
                                        options = departments.map { it.description },
                                        onValueChange = { selectedDepartment = it }
                                    )

                                    EditStyledDropdown(
                                        label = "Provincia",
                                        value = selectedProvince,
                                        icon = Icons.Default.Place,
                                        options = provinces.map { it.description },
                                        onValueChange = { selectedProvince = it }
                                    )

                                    EditStyledDropdown(
                                        label = "Distrito",
                                        value = selectedDistrict,
                                        icon = Icons.Default.LocationCity,
                                        options = districts.map { it.description },
                                        onValueChange = { selectedDistrict = it }
                                    )

                                    EditStyledTextField(
                                        value = address,
                                        onValueChange = { address = it },
                                        label = "Dirección completa",
                                        icon = Icons.Default.Home
                                    )
                                }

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
                                            if (!personFormViewModel.isApiInitialized) {
                                                Log.e("FormPerson", "API no inicializada")
                                                return@Button
                                            }

                                            // Validar campos antes de guardar
                                            if (documentNumber.isEmpty() || fullName.isEmpty() || address.isEmpty() || selectedDocumentType.isEmpty() ||
                                                selectedDepartment.isEmpty() || selectedProvince.isEmpty() || selectedDistrict.isEmpty()) {
                                                showAlertDialog = true // Mostrar alerta si hay campos vacíos
                                            } else {
                                                val clientId = selectedClient?.id ?: 0
                                                personFormViewModel.savePerson(
                                                    token = token,
                                                    id = clientId,
                                                    number = documentNumber,
                                                    name = fullName,
                                                    identityDocumentTypeId = identityDocumentTypes.find { it.description == selectedDocumentType }?.id?.toIntOrNull() ?: 0,
                                                    countryId = countries.find { it.description == selectedCountry }?.id ?: "",
                                                    departmentId = departments.find { it.description == selectedDepartment }?.id?.toIntOrNull() ?: 0,
                                                    provinceId = provinces.find { it.description == selectedProvince }?.id?.toIntOrNull() ?: 0,
                                                    districtId = districts.find { it.description == selectedDistrict }?.id?.toIntOrNull() ?: 0,
                                                    address = address
                                                ) { success ->
                                                    if (success == true) {
                                                        successDialog = true
                                                        onRecargar()
                                                        Log.d("FormPerson", "Persona guardada exitosamente")
                                                        // NO llamar onCancelarWithReset() aquí
                                                    } else {
                                                        Log.e("FormPerson", "Error al guardar la persona")
                                                        onCancelarWithReset() // Solo cerrar si hay error
                                                    }
                                                }
                                                Log.d("FormPerson", "Token: $token")
                                                Log.d("FormPerson", "idcliente: $clientId")
                                                Log.d("FormPerson", "Datos enviados:")
                                                Log.d("FormPerson", "number: $documentNumber")
                                                Log.d("FormPerson", "name: $fullName")
                                                Log.d("FormPerson", "identityDocumentTypeId: ${identityDocumentTypes.find { it.description == selectedDocumentType }?.id?.toIntOrNull() ?: 0}")
                                                Log.d("FormPerson", "countryId: ${countries.find { it.description == selectedCountry }?.id ?: ""}")
                                                Log.d("FormPerson", "departmentId: ${departments.find { it.description == selectedDepartment }?.id?.toIntOrNull() ?: 0}")
                                                Log.d("FormPerson", "provinceId: ${provinces.find { it.description == selectedProvince }?.id?.toIntOrNull() ?: 0}")
                                                Log.d("FormPerson", "districtId: ${districts.find { it.description == selectedDistrict }?.id?.toIntOrNull() ?: 0}")
                                                Log.d("FormPerson", "address: $address")
                                            }
                                        },
                                        enabled = fullName.isNotBlank() && documentNumber.isNotBlank(),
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
                            // Estado inicial o sin datos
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
                onCancelarWithReset()
            }

            Dialog(
                onDismissRequest = {
                    successDialog = false
                    onCancelarWithReset()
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
                            text = "Cliente modificado",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "El cliente se ha modificado exitosamente.",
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


@Composable
fun EditFormSection(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFB)),
        border = BorderStroke(1.dp, Color(0xFFE8EDF2))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            Color(0xFF073f68).copy(alpha = 0.1f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color(0xFF073f68),
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF073f68)
                )
            }

            content()
        }
    }
}

@Composable
fun EditStyledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF073f68).copy(alpha = 0.7f),
                modifier = Modifier.size(20.dp)
            )
        },
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = keyboardOptions,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF073f68),
            focusedLabelColor = Color(0xFF073f68),
            cursorColor = Color(0xFF073f68),
            unfocusedBorderColor = Color(0xFF073f68),
            unfocusedLabelColor = Color(0xFF073f68)
        )
    )
}

@Composable
fun EditStyledTextFieldWithCounter(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    enabled: Boolean = true,
    maxLength: Int = 20,
    count: String
) {
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            leadingIcon = {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFF073f68).copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                Text(
                    text = count,
                    color = if (count.startsWith("$maxLength/")) Color.Red
                    else Color(0xFF073f68).copy(alpha = 0.7f),
                    style = MaterialTheme.typography.labelSmall
                )
            },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = keyboardOptions,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF073f68),
                focusedLabelColor = Color(0xFF073f68),
                cursorColor = Color(0xFF073f68),
                unfocusedBorderColor = Color(0xFF073f68),
                unfocusedLabelColor = Color(0xFF073f68)
            ),
            singleLine = true
        )

        if (count.startsWith("$maxLength/")) {
            Text(
                text = "Máximo de caracteres alcanzado",
                color = Color.Red,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = 8.dp, top = 4.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditStyledDropdown(
    label: String,
    value: String,
    icon: ImageVector,
    options: List<String>,
    onValueChange: (String) -> Unit,
    enabled: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded && enabled,
        onExpandedChange = { expanded = !expanded && enabled }
    ) {
        OutlinedTextField(
            readOnly = true,
            value = value,
            onValueChange = {},
            label = { Text(label) },
            leadingIcon = {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFF073f68).copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                if (enabled) {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                }
            },
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF073f68),
                focusedLabelColor = Color(0xFF073f68),
                unfocusedBorderColor = Color(0xFF073f68),
                unfocusedLabelColor = Color(0xFF073f68),
                disabledBorderColor = Color(0xFF073f68),
                disabledLabelColor = Color(0xFF073f68)
            )
        )

        if (options.isNotEmpty()) {
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .background(Color.White)
                    .exposedDropdownSize()
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option,
                                fontSize = 14.sp
                            )
                        },
                        onClick = {
                            onValueChange(option)
                            expanded = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

