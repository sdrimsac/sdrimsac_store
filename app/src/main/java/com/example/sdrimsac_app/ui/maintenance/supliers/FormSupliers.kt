package com.example.sdrimsac_app.ui.maintenance.supliers

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.ViewModel.PersonTablesViewModel
import com.example.sdrimsac_app.ViewModel.SupliersFormViewModel
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.models.Country
import com.example.sdrimsac_app.models.Department
import com.example.sdrimsac_app.models.District
import com.example.sdrimsac_app.models.IdentityDocumentType
import com.example.sdrimsac_app.models.PersonForm
import com.example.sdrimsac_app.models.Province
import com.example.sdrimsac_app.models.SuplierForm
import java.text.Normalizer


fun String.normalizeText(): String {
    return Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
        .lowercase()
}

@Composable
fun FormSupplier(
    countries: List<Country>,
    departments: List<Department>,
    provinces: List<Province>,
    districts: List<District>,
    identityDocumentTypes: List<IdentityDocumentType>,
    saveSuplier: (PersonForm) -> Unit,
    onCancelar: () -> Unit,
    token: String,
    formKey: Int,
    onRecargar: () -> Unit
) {
    key(formKey) {
        Dialog(onDismissRequest = onCancelar) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                tonalElevation = 8.dp,
            ) {
                val scrollScope = rememberScrollState()
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(scrollScope)
                        .widthIn(max = 400.dp)
                ) {
                    val supliersFormViewModel: SupliersFormViewModel = viewModel()

                    var number by remember { mutableStateOf("") }
                    var name by remember { mutableStateOf("") }
                    var address by remember { mutableStateOf("") }
                    var identityDocumentTypeId by remember { mutableStateOf("") }
                    var countryId by remember { mutableStateOf("PE") }
                    var departamentId by remember { mutableStateOf("") }
                    var provinceId by remember { mutableStateOf("") }
                    var districtId by remember { mutableStateOf("") }
                    var type by remember { mutableStateOf("SUPPLIERS") }


                    val SupliersViewModel: PersonTablesViewModel = viewModel()
                    //val supliersFormViewModel: SupliersFormViewModel = viewModel()

                    val apiName by SupliersViewModel.personName.observeAsState("")
                    val apiDirection by SupliersViewModel.direccion.observeAsState("")
                    val apiDepartment by SupliersViewModel.departamento.observeAsState("")
                    val apiProvince by SupliersViewModel.provincia.observeAsState("")
                    val apiDistrict by SupliersViewModel.distrito.observeAsState("")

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
                        supliersFormViewModel.initializeApiService(fqdn)
                    }
                    // Tipo de documento
                    SimpleDropdown(
                        items = identityDocumentTypes,
                        selectedId = identityDocumentTypeId,
                        label = "Tipo de documento",
                        getItemLabel = { it.description },
                        getItemId = { it.id },
                        onItemSelected = { identityDocumentTypeId = it }
                    )

                    OutlinedTextField(
                        value = number,
                        onValueChange = {
                            number = it

                            if (it.all { char -> char.isDigit() }) {
                                val isDni = identityDocumentTypeId == "1" && it.length == 8
                                val isRuc = identityDocumentTypeId == "6" && it.length == 11

                                if (isDni || isRuc) {
                                    SupliersViewModel.searchPerson(token, identityDocumentTypeId, number)
                                }
                            }
                        },

                        label = { Text("Número de documento") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())


                    SimpleDropdown(
                        items = countries,
                        selectedId = countryId,
                        label = "País",
                        getItemLabel = { it.description },
                        getItemId = { it.id },
                        onItemSelected = { countryId = it }
                    )

                    DropdownSelector(
                        label = "Departamento",
                        options = departments,
                        selected = selectedDepartment,
                        onSelected = {selectedDepartment = it },
                        displayText = { it.description }
                    )

                    DropdownSelector(
                        label = "Provincia",
                        options = filteredProvinces,
                        selected = selectedProvince,
                        onSelected = { selectedProvince = it },
                        displayText = { it.description }

                    )

                    DropdownSelector(
                        label = "Distrito",
                        options = filteredDistricts,
                        selected = selectedDistrict,
                        onSelected = { selectedDistrict = it },
                        displayText = { it.description }
                    )

                    // Dirección
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Dirección") }, modifier = Modifier.fillMaxWidth())

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(onClick = {
                        val SuplierForm = SuplierForm(
                            number = number,
                            name = name,
                            identity_document_type_id = identityDocumentTypeId,
                            country_id = "PE",
                            department_id = departamentId,
                            province_id = provinceId,
                            district_id = districtId,
                            address = address,
                            type = "SUPPLIERS"
                        )
                        supliersFormViewModel.saveSuplier(
                            token,
                            number,
                            name,
                            identityDocumentTypeId.toIntOrNull() ?: 0,
                            countryId,
                            departamentId.toIntOrNull() ?: 0,
                            provinceId.toIntOrNull() ?: 0,
                            districtId.toIntOrNull() ?: 0,
                            address,
                            type

                        ) { success ->
                            if (success == true) {
                                onRecargar()
                                Log.d("FormPerson", "PROVEEDOR guardada exitosamente")
                            } else {
                                Log.e("FormPerson", "Error al guardar la persona")
                            }
                            onCancelar()
                        }
                    }) {
                        Text("Guardar")
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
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
    onItemSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = items.find { getItemId(it) == selectedId }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            readOnly = true,
            value = selected?.let(getItemLabel) ?: "",
            onValueChange = {},
            label = { Text(label) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(getItemLabel(item)) },
                    onClick = {
                        onItemSelected(getItemId(item))
                        expanded = false
                    }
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
    displayText: (T) -> String
) where T : Any {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selected?.toString() ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded)
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(displayText(option)) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

fun getMaxLengthByDocumentType(typeId: String): Int {
    return when (typeId) {
        "01" -> 8
        "06" -> 11
        else -> 20
    }
}