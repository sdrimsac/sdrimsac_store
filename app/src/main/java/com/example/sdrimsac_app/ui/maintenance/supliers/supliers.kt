package com.example.sdrimsac_app.ui.maintenance.supliers

import android.content.Context
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.sdrimsac_app.ViewModel.SupliersViewModel
import com.example.sdrimsac_app.ui.maintenance.persons.FormPerson
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.ViewModel.PersonTablesViewModel
import com.example.sdrimsac_app.getSavedFqdn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import com.example.sdrimsac_app.ViewModel.SupliersFormEditViewModel
import com.example.sdrimsac_app.ui.components.EmptyListMessage
import com.example.sdrimsac_app.ui.components.LoadingDataCard
import com.example.sdrimsac_app.ui.components.LoadingTimeoutCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull


@Composable
fun SuplierScreen(navController: NavHostController, supliersViewModel: SupliersViewModel = viewModel()) {

    var showEditModal by remember { mutableStateOf(false) }
    var selectedSuplierId by remember { mutableStateOf("") }
    val supliersEditViewModel = viewModel<SupliersFormEditViewModel>()

    val context = LocalContext.current
    val clientes by supliersViewModel.persons.observeAsState(emptyList())
    val PersonTablesViewModel = viewModel<PersonTablesViewModel>()
    val tables by PersonTablesViewModel.personTables.observeAsState()
    var searchText by remember { mutableStateOf("") }
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", null)
    val fqdn = getSavedFqdn(context) ?: ""
    var openForm by remember { mutableStateOf(false) }
    var formKey by remember { mutableStateOf(0) }

    val countries = tables?.countries ?: emptyList()
    val departments = tables?.departments ?: emptyList()
    val provinces = tables?.provinces ?: emptyList()
    val districts = tables?.districts ?: emptyList()
    val identityDocumentTypes = tables?.identity_document_types ?: emptyList()

    fun recargarSupliers() {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            supliersViewModel.RecordsSupliers(token, fqdn)
        }
    }

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        Log.d("PersonsScreen", "Token obtenido en LaunchedEffect: $token")
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            supliersViewModel.RecordsSupliers(token, fqdn)
            PersonTablesViewModel.RecordsTables(token, fqdn)
        } else {
            Log.e("PersonsScreen", "Token o FQDN no encontrado o vacío en LaunchedEffect")
        }
    }

    val filteredClientes = clientes.filter {
        it.name?.contains(searchText, ignoreCase = true) == true ||
                it.number?.contains(searchText, ignoreCase = true) == true
    }

    // Nuevo estado para controlar el tiempo de carga
    var isloading by remember { mutableStateOf(true) }
    var isDataLoaded by remember { mutableStateOf(false) }
    var retryTrigger by remember { mutableStateOf(0) }

    // Efecto para manejar la carga y reintentos
    LaunchedEffect(retryTrigger) {
        isloading = true
        isDataLoaded = false

        try {
            token?.let { t ->
                supliersViewModel.RecordsSupliers(t, fqdn)
            }

            // Esperar mientras la lista esté vacía (hasta 3 segundos)
            withTimeoutOrNull(3000) {
                while(filteredClientes.isEmpty()) {
                    delay(100)
                }
            }

            // Marcar como cargado INDEPENDIENTEMENTE de si hay datos o no
            isDataLoaded = true
        } catch (e: Exception) {
            Log.e("SuplierScreen", "Error: ${e.message}")
        } finally {
            isloading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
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
                    text = "Proveedores",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp)) // Espacio reducido entre texto e icono
                Icon(
                    imageVector = Icons.Default.Group,
                    contentDescription = "Cliente",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Fila de búsqueda y botón
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                placeholder = {
                    Text(
                        "Buscar proveedor...",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                              },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Buscar",
                        tint = Color(0xFF003366)
                    )
                },
                trailingIcon = {
                    if (searchText.isNotEmpty()) {
                        IconButton(onClick = { searchText = "" }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Limpiar",
                                tint = Color(0xFF003366)
                            )
                        }
                    }
                },
                // CORRECCIÓN: Usando OutlinedTextFieldDefaults.colors()
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF003366),
                    unfocusedBorderColor = Color(0xFFCCCCCC),
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    cursorColor = Color(0xFF003366),
                    focusedLeadingIconColor = Color(0xFF003366),
                    unfocusedLeadingIconColor = Color(0xFF666666),
                    focusedTrailingIconColor = Color(0xFF003366),
                    unfocusedTrailingIconColor = Color(0xFF666666),
                    // Para el fondo
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    disabledContainerColor = Color.White
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = { /* Acción al presionar buscar */ }
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF003366))
                    .clickable { formKey++; openForm = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Nuevo cliente",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }


        // Formulario si se abre
        if (openForm && tables != null) {
            FormSupplier (
                countries = countries,
                departments = departments,
                provinces = provinces,
                districts = districts,
                identityDocumentTypes = identityDocumentTypes,
                token = token ?: "",
                saveSuplier = { openForm = false },
                onCancelar = { openForm = false },
                formKey = formKey,
                onRecargar = { recargarSupliers() }
            )
        }

        if (isloading) {
            LoadingDataCard()
        } else {
            when {
                // 1. Si hay datos: mostrar lista
                filteredClientes.isNotEmpty() -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 16.dp)
                    ) {
                        items(filteredClientes) { cliente ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedSuplierId = cliente.id.toString()
                                        showEditModal = true
                                    },
                                shape = RoundedCornerShape(20.dp),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 6.dp,
                                    pressedElevation = 8.dp
                                ),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(0.5.dp, Color(0xFFE8EDF2))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(20.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = cliente.name ?: "",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF073f68),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            letterSpacing = 0.5.sp
                                        )
//                                Text(cliente.name ?: "", fontSize = 14.sp)
//                                Text(cliente.number ?: "", fontSize = 12.sp)
//                                Text(cliente.telephone ?: "", fontSize = 12.sp)
//                                Text(cliente.address ?: "", fontSize = 12.sp)
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(vertical = 2.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .background(
                                                        Color(0xFF073f68).copy(alpha = 0.1f),
                                                        CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Person,
                                                    contentDescription = null,
                                                    tint = Color(0xFF073f68),
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "ID: ${cliente.number ?: "N/A"}",
                                                fontSize = 13.sp,
                                                color = Color(0xFF4A5568),
                                                fontWeight = FontWeight.Medium
                                            )
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(vertical = 2.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .background(
                                                        Color(0xFF073f68).copy(alpha = 0.1f),
                                                        CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.LocationOn,
                                                    contentDescription = null,
                                                    tint = Color(0xFF073f68),
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = cliente.address ?: "Sin dirección",
                                                fontSize = 13.sp,
                                                color = Color(0xFF4A5568),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(16.dp))

                                    Box(
                                        modifier = Modifier
                                            .size(60.dp)
                                            .shadow(
                                                elevation = 8.dp,
                                                shape = CircleShape,
                                                spotColor = Color(0xFF2E6B8A).copy(alpha = 0.6f),
                                                ambientColor = Color(0xFF073f68).copy(alpha = 0.3f)
                                            )
                                            .background(
                                                brush = Brush.radialGradient(
                                                    colors = listOf(
                                                        Color(0xFF2E6B8A),
                                                        Color(0xFF0A4D7A),
                                                        Color(0xFF073f68)
                                                    ),
                                                    center = Offset.Unspecified,
                                                    radius = 90f
                                                ),
                                                shape = CircleShape
                                            )
                                            .border(
                                                width = 1.dp,
                                                brush = Brush.linearGradient(
                                                    colors = listOf(
                                                        Color.White.copy(alpha = 0.4f),
                                                        Color.Transparent
                                                    )
                                                ),
                                                shape = CircleShape
                                            )
                                            .clip(CircleShape)
                                            .padding(4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = cliente.name?.firstOrNull()?.uppercase() ?: "?",
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            letterSpacing = 0.5.sp,
                                            style = TextStyle(
                                                shadow = Shadow(
                                                    color = Color.Black.copy(alpha = 0.3f),
                                                    offset = Offset(1f, 1f),
                                                    blurRadius = 2f
                                                )
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                // 2. Si no hay datos PERO la carga fue exitosa: mostrar mensaje vacío
                isDataLoaded && filteredClientes.isEmpty() -> {
                    EmptyListMessage(itemName = "Proveedor")
                }

                // 3. Si hubo error o timeout: mostrar opción de reintento
                else -> {
                    LoadingTimeoutCard(onRetry = { retryTrigger++ })
                }
            }
        }
    }

    if(showEditModal) {
        FormSupliersEdit(
            supliersId = selectedSuplierId,
            countries = countries,
            departments = departments,
            provinces = provinces,
            districts = districts,
            identityDocumentTypes = identityDocumentTypes,
            context = context,
            supliersEditViewModel = supliersEditViewModel,
            onCancel = {
                showEditModal = false
                       selectedSuplierId = ""},
            onSave = {
                updatedSuplier ->
                Log.d("PersonsScreen", "Cliente actualizado: $updatedSuplier")
                showEditModal = false
                selectedSuplierId = ""
                recargarSupliers() // Recargar la lista después de guardar
            },
            onRecargar = { recargarSupliers() },
            onCancelarWithReset = {
                showEditModal = false
                selectedSuplierId = ""
            }
        )
    }

}
