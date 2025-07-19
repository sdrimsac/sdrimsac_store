package com.example.sdrimsac_app.ui.dispatches

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.viewModel.PersonTablesViewModel
import com.example.sdrimsac_app.models.IdentityDocumentType
import com.example.sdrimsac_app.ui.components.SimpleDropdown
import com.example.sdrimsac_app.ui.components.StyledTextField
import com.example.sdrimsac_app.ui.components.StyledTextFieldWithCounter

@Composable
fun FormDriver(
    onCancel: () -> Unit,
    token: String,
    identityDocumentTypes: List<IdentityDocumentType>,
) {
    // Mantenemos DNI como único tipo permitido (ID "1")
    val dniOnlyList = identityDocumentTypes.filter { it.id == "1" }
    val identityDocumentTypeId = "1" // Valor fijo

    // Resto de estados
    var number by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var license by remember { mutableStateOf("") }
    var telephone by remember { mutableStateOf("") }
    var is_default by remember { mutableStateOf(false) } // Nuevo estado para el toggle

    // ViewModel
    val personViewModel: PersonTablesViewModel = viewModel()
    val apiName by personViewModel.personName.observeAsState("")
    LaunchedEffect(apiName) {
        if (apiName.isNotEmpty()) {
            name = apiName
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .background(Color(0xFF003366), shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Conductor",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = onCancel) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp))
                    }
                }
            }
        }

        // Contenido del formulario
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Campo: Tipo de documento (solo DNI)
            SimpleDropdown(
                items = dniOnlyList,
                selectedId = identityDocumentTypeId,
                label = "Tipo de documento",
                getItemLabel = { it.description },
                getItemId = { it.id },
                onItemSelected = { /* No acción */ },
                icon = Icons.Default.Description,
                enabled = false
            )

            // Campo: Número de documento (DNI)
            StyledTextFieldWithCounter(
                value = number,
                onValueChange = { newValue ->
                    if (newValue.all { char -> char.isDigit() } && newValue.length <= 8) {
                        number = newValue
                        if (number.length == 8) {
                            personViewModel.searchPerson(token, "1", number)
                        }
                    }
                },
                label = "Número de documento",
                icon = Icons.Default.Numbers,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                enabled = true,
                maxLength = 8
            )

            // Resto de campos
            StyledTextField(
                value = name,
                onValueChange = { name = it },
                label = "Nombre completo",
                icon = Icons.Default.Person,
                enabled = true
            )

            StyledTextField(
                value = license,
                onValueChange = { license = it },
                label = "Licencia",
                icon = Icons.Default.DirectionsCar
            )

            StyledTextField(
                value = telephone,
                onValueChange = { telephone = it },
                label = "Teléfono",
                icon = Icons.Default.Phone,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )

            // FILA AGREGADA: Predeterminado + Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Predeterminado",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF333333)
                )

                Switch(
                    checked = is_default,
                    onCheckedChange = { is_default = it }
                )
            }
            // Botón de guardar
            Button(
                onClick = {
                    // Aquí iría la lógica para guardar el conductor
                    // incluyendo el estado de is_default
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF003366)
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
                        modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Guardar Conductor",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}