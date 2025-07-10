package com.example.sdrimsac_app.ui.maintenance.persons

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.ViewModel.PersonFormViewModel
import com.example.sdrimsac_app.ViewModel.PersonTablesViewModel
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.models.*
import kotlinx.coroutines.delay
import java.text.Normalizer

fun String.normalizeText(): String {
    return Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
        .lowercase()
}

@Composable
fun FormPerson(
    countries: List<Country>,
    departments: List<Department>,
    provinces: List<Province>,
    districts: List<District>,
    identityDocumentTypes: List<IdentityDocumentType>,
    SavePerson: (PersonForm) -> Unit,
    onCancelar: () -> Unit,
    token: String,
    formKey: Int,
    onRecargar: () -> Unit,
    onClientCreated: (Persons) -> Unit = {}, // Nuevo parámetro
    tipoComprobante: String? = null, // Nuevo parámetro
) {
    key(formKey) {
        // Estados iniciales vacíos
        val initialNumber = ""
        val initialName = ""
        val initialAddress = ""
        val initialIdentityDocumentTypeId = ""
        val initialCountryId = "PE"
        val initialDepartamentId = ""
        val initialProvinceId = ""
        val initialDistrictId = ""

        // Declarar los estados aquí en el nivel superior
        var number by remember { mutableStateOf(initialNumber) }
        var name by remember { mutableStateOf(initialName) }
        var address by remember { mutableStateOf(initialAddress) }

        // Determinar si estamos en modo factura (solo RUC)
        val esFactura = tipoComprobante == "01"
        // Estado para el tipo de documento - inicializar como RUC si es factura
        var identityDocumentTypeId by remember {
            mutableStateOf(if (esFactura) "6" else initialIdentityDocumentTypeId)
        }
        var countryId by remember { mutableStateOf(initialCountryId) }
        var departamentId by remember { mutableStateOf(initialDepartamentId) }
        var provinceId by remember { mutableStateOf(initialProvinceId) }
        var districtId by remember { mutableStateOf(initialDistrictId) }

        // Deshabilitar el dropdown si es factura
        val dropdownHabilitado = !esFactura

        // Estado para el AlertDialog
        var showAlertDialog by remember { mutableStateOf(false) }
        var successDialog by remember { mutableStateOf(false) }

        val personViewModel: PersonTablesViewModel = viewModel()
        val personFormViewModel: PersonFormViewModel = viewModel()

        // Función de reset
        val onCancelarWithReset: () -> Unit = {
            number = initialNumber
            name = initialName
            address = initialAddress
            identityDocumentTypeId = initialIdentityDocumentTypeId
            countryId = initialCountryId
            departamentId = initialDepartamentId
            provinceId = initialProvinceId
            districtId = initialDistrictId
            personViewModel.clearFormData()
            onCancelar()
        }

        // Función para buscar el cliente recién creado
        fun findNewClient(clientes: List<Persons>, number: String): Persons? {
            return clientes.find { it.number == number }
        }

        Dialog(
            onDismissRequest = onCancelarWithReset,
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
                    // Header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .background(Color(0xFF073f68), shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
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
                                    imageVector = Icons.Default.PersonAdd,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Registrar Persona",
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            IconButton(
                                onClick = onCancelarWithReset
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
                    val scrollScope = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollScope)
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        var selectedDepartment by remember { mutableStateOf<Department?>(null) }
                        var selectedProvince by remember { mutableStateOf<Province?>(null) }
                        var selectedDistrict by remember { mutableStateOf<District?>(null) }

                        val filteredProvinces = remember(selectedDepartment) {
                            provinces.filter { it.department_id == selectedDepartment?.id }
                        }
                        val context = LocalContext.current

                        val filteredDistricts = remember(selectedProvince) {
                            districts.filter { it.province_id == selectedProvince?.id }
                        }

                        // LaunchedEffects (mantener la lógica original)
                        val apiName by personViewModel.personName.observeAsState("")
                        val apiDirection by personViewModel.direccion.observeAsState("")
                        val apiDepartment by personViewModel.departamento.observeAsState("")
                        val apiProvince by personViewModel.provincia.observeAsState("")
                        val apiDistrict by personViewModel.distrito.observeAsState("")

                        LaunchedEffect(apiName) {
                            if (apiName.isNotEmpty()) name = apiName
                        }
                        LaunchedEffect(apiDirection) {
                            if (apiDirection.isNotEmpty()) address = apiDirection
                        }
                        LaunchedEffect(apiDepartment, departments) {
                            if (apiDepartment.isNotEmpty() && departments.isNotEmpty()) {
                                selectedDepartment = departments.find {
                                    it.description.trim().normalizeText() == apiDepartment.trim().normalizeText()
                                }
                            } else {
                                selectedDepartment = null
                            }
                        }
                        LaunchedEffect(apiProvince, filteredProvinces) {
                            if (apiProvince.isNotEmpty() && filteredProvinces.isNotEmpty()) {
                                selectedProvince = filteredProvinces.find {
                                    it.description.trim().normalizeText() == apiProvince.trim().normalizeText()
                                }
                            } else {
                                selectedProvince = null
                            }
                        }
                        LaunchedEffect(apiDistrict, filteredDistricts) {
                            if (apiDistrict.isNotEmpty() && filteredDistricts.isNotEmpty()) {
                                selectedDistrict = filteredDistricts.find {
                                    it.description.trim().normalizeText() == apiDistrict.trim().normalizeText()
                                }
                            } else {
                                selectedDistrict = null
                            }
                        }
                        LaunchedEffect(selectedDepartment) {
                            departamentId = selectedDepartment?.id ?: ""
                        }
                        LaunchedEffect(selectedProvince) {
                            provinceId = selectedProvince?.id ?: ""
                        }
                        LaunchedEffect(selectedDistrict) {
                            districtId = selectedDistrict?.id ?: ""
                        }
                        LaunchedEffect(Unit) {
                            val fqdn = getSavedFqdn(context) ?: ""
                            personFormViewModel.initializeApiService(fqdn)
                        }

                        // Sección de Identificación
                        FormSection(
                            title = "Identificación",
                            icon = Icons.Default.Badge
                        ) {
                            SimpleDropdown(
                                items = identityDocumentTypes,
                                selectedId = identityDocumentTypeId,
                                label = "Tipo de documento",
                                getItemLabel = { it.description },
                                getItemId = { it.id },
                                onItemSelected = { identityDocumentTypeId = it },
                                icon = Icons.Default.Description,
                                enabled = dropdownHabilitado // Deshabilitar si es factura
                            )

                            // Reemplaza el StyledTextField del número de documento con:
                            val maxDocLength = getMaxLengthByDocumentType(identityDocumentTypeId)

                            StyledTextFieldWithCounter(
                                value = number,
                                onValueChange = { newValue ->
                                    if (newValue.all { char -> char.isDigit() } && newValue.length <= maxDocLength) {
                                        number = newValue
                                        // Realizar búsqueda cuando se completa la longitud
                                        if ((identityDocumentTypeId == "1" && newValue.length == 8) ||
                                            (identityDocumentTypeId == "6" && newValue.length == 11)) {
                                            personViewModel.searchPerson(token, identityDocumentTypeId, number)
                                        }
                                    }
                                },
                                label = "Número de documento",
                                icon = Icons.Default.Numbers,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                enabled = identityDocumentTypeId.isNotEmpty(),
                                maxLength = maxDocLength
                            )

                            StyledTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = "Nombre completo",
                                icon = Icons.Default.Person,
                                enabled = identityDocumentTypeId.isNotEmpty()
                            )
                        }

                        // Sección de Ubicación
                        FormSection(
                            title = "Ubicación",
                            icon = Icons.Default.LocationOn
                        ) {
                            SimpleDropdown(
                                items = countries,
                                selectedId = countryId,
                                label = "País",
                                getItemLabel = { it.description },
                                getItemId = { it.id },
                                onItemSelected = { countryId = it },
                                icon = Icons.Default.Public,
                                enabled = identityDocumentTypeId.isNotEmpty()
                            )

                            DropdownSelector(
                                label = "Departamento",
                                options = departments,
                                selected = selectedDepartment,
                                onSelected = { selectedDepartment = it },
                                displayText = { it.description },
                                icon = Icons.Default.Map,
                                enabled = identityDocumentTypeId.isNotEmpty()
                            )

                            DropdownSelector(
                                label = "Provincia",
                                options = filteredProvinces,
                                selected = selectedProvince,
                                onSelected = { selectedProvince = it },
                                displayText = { it.description },
                                icon = Icons.Default.Place,
                                enabled = identityDocumentTypeId.isNotEmpty()
                            )

                            DropdownSelector(
                                label = "Distrito",
                                options = filteredDistricts,
                                selected = selectedDistrict,
                                onSelected = { selectedDistrict = it },
                                displayText = { it.description },
                                icon = Icons.Default.LocationCity,
                                enabled = identityDocumentTypeId.isNotEmpty()
                            )

                            StyledTextField(
                                value = address,
                                onValueChange = { address = it },
                                label = "Dirección completa",
                                icon = Icons.Default.Home,
                                enabled = identityDocumentTypeId.isNotEmpty()
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Botón de guardar mejorado
                        Button(
                            onClick = {
                                // Validar campos antes de guardar
                                if (number.isEmpty() || name.isEmpty() || address.isEmpty() || identityDocumentTypeId.isEmpty() ||
                                    departamentId.isEmpty() || provinceId.isEmpty() || districtId.isEmpty()) {
                                    showAlertDialog = true // Mostrar alerta si hay campos vacíos
                                } else {
                                    val personForm = PersonForm(
                                        id = 0,
                                        number = number,
                                        name = name,
                                        identity_document_type_id = identityDocumentTypeId,
                                        country_id = "PE",
                                        department_id = departamentId,
                                        province_id = provinceId,
                                        district_id = districtId,
                                        address = address,
                                        type = "CUSTOMERS"
                                    )
                                    personFormViewModel.savePerson(
                                        token,
                                        number,
                                        name,
                                        identityDocumentTypeId.toIntOrNull() ?: 0,
                                        countryId,
                                        departamentId.toIntOrNull() ?: 0,
                                        provinceId.toIntOrNull() ?: 0,
                                        districtId.toIntOrNull() ?: 0,
                                        address,
                                        id = 0, // Asumiendo que el ID es 0 para una nueva persona
                                    ) { success ->
                                        if (success == true) {
                                            successDialog = true // Mostrar alerta de éxito
                                            onRecargar()
                                            // Buscar el cliente recién creado
                                            val newClient = Persons(
                                                id = 0, // Esto debería ser actualizado por el servidor
                                                number = number,
                                                name = name,
                                                telephone = "", // Ajustar según tus datos
                                                address = address,
                                                identity_document_type_id = (identityDocumentTypeId.toIntOrNull() ?: 0).toString(),


                                            )
                                            onClientCreated(newClient)
                                            Log.d("FormPerson", "Persona guardada exitosamente")
                                            // NO llamar onCancelarWithReset() aquí

                                        } else {
                                            Log.e("FormPerson", "Error al guardar la persona")
                                            onCancelarWithReset() // Solo cerrar si hay error
                                        }
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF073f68)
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
                                    text = "Guardar Persona",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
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
                            text = "Cliente agregado",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "El cliente se ha registrado exitosamente.",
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
fun FormSection(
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
fun StyledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    enabled: Boolean = true // Agregar este parámetro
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
        enabled = enabled, // Usar el parámetro enabled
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
fun StyledTextFieldWithCounter(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    enabled: Boolean = true,
    maxLength: Int = 20 // Valor por defecto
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
                    text = "${value.length}/$maxLength",
                    color = if (value.length == maxLength) Color.Red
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

        // Muestra mensaje cuando se alcanza el límite
        if (value.length == maxLength) {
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
fun <T> SimpleDropdown(
    items: List<T>,
    selectedId: String,
    label: String,
    getItemLabel: (T) -> String,
    getItemId: (T) -> String,
    onItemSelected: (String) -> Unit,
    icon: ImageVector,
    enabled: Boolean = true // Agregar este parámetro
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = items.find { getItemId(it) == selectedId }

    ExposedDropdownMenuBox(
        expanded = expanded && enabled,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            readOnly = true,
            value = selected?.let(getItemLabel) ?: "",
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
            enabled = enabled, // Usar el parámetro enabled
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
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.White)
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = getItemLabel(item),
                            color = Color(0xFF2C3E50)
                        )
                    },
                    onClick = {
                        onItemSelected(getItemId(item))
                        expanded = false
                    },
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> DropdownSelector(
    label: String,
    options: List<T>,
    selected: T?,
    onSelected: (T) -> Unit,
    displayText: (T) -> String,
    icon: ImageVector,
    enabled: Boolean = true // Agregar este parámetro
) where T : Any {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded && enabled,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selected?.let(displayText) ?: "",
            onValueChange = {},
            readOnly = true,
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
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                }
            },
            enabled = enabled, // Usar el parámetro enabled
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF073f68),
                focusedLabelColor = Color(0xFF073f68)
            )
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.White)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = displayText(option),
                            color = Color(0xFF2C3E50)
                        )
                    },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    },
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }
    }
}

fun getMaxLengthByDocumentType(typeId: String): Int {
    return when (typeId) {
        "1" -> 8  // DNI
        "6" -> 11 // RUC
        else -> 20  // Cuando no hay tipo seleccionado, mostrar 0
    }
}