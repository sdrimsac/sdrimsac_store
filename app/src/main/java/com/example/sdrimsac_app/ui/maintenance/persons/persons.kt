package com.example.sdrimsac_app.ui.maintenance.persons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.OutlinedTextField
import androidx.navigation.NavHostController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.viewModel.PersonViewModel
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.*
import android.content.Context
import androidx.compose.runtime.livedata.observeAsState
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import com.example.sdrimsac_app.getSavedFqdn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.example.sdrimsac_app.viewModel.PersonTablesViewModel
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.sdrimsac_app.ui.components.AppHeader
import com.example.sdrimsac_app.ViewModel.PersonFormEditViewModel
import com.example.sdrimsac_app.ui.components.EmptyListMessage
import com.example.sdrimsac_app.ui.components.ErrorViewSin
import com.example.sdrimsac_app.ui.components.LoadingDataCard
import kotlinx.coroutines.flow.flowOf

@Composable
fun PersonsScreen(navController: NavHostController, personViewModel: PersonViewModel = viewModel()) {
    var showEditModal by remember { mutableStateOf(false) }
    var selectedClientId by remember { mutableStateOf("") }
    val personEditViewModel = viewModel<PersonFormEditViewModel>()

    val context = LocalContext.current
    val personTablesViewModel = viewModel<PersonTablesViewModel>()
    val tables by personTablesViewModel.personTables.observeAsState()
    var searchText by remember { mutableStateOf("") }
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", null)
    val fqdn = getSavedFqdn(context)
    var openForm by remember { mutableStateOf(false) }
    var formKey by remember { mutableIntStateOf(0) }

    val countries = tables?.countries ?: emptyList()
    val departments = tables?.departments ?: emptyList()
    val provinces = tables?.provinces ?: emptyList()
    val districts = tables?.districts ?: emptyList()
    val identityDocumentTypes = tables?.identity_document_types ?: emptyList()

    fun recargarClientes() {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            personViewModel.RecordsClientes(token, fqdn, "")
        }
    }
//    LaunchedEffect(Unit) {
//        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
//        val token = prefs.getString("token", null)
//        val fqdn = getSavedFqdn(context)
//        Log.d("PersonsScreen", "Token obtenido en LaunchedEffect: $token")
//        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
//            personViewModel.RecordsClients(token, fqdn)
//            personTablesViewModel.RecordsTables(token, fqdn)
//        } else {
//            Log.e("PersonsScreen", "Token o FQDN no encontrado o vacío en LaunchedEffect")
//        }
//    }
//
//    val filteredClientes = clientes.filter {
//        it.name.contains(searchText, ignoreCase = true) == true ||
//                it.number.contains(searchText, ignoreCase = true) == true
//    }
    val clients = remember(token, fqdn, searchText) {
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            personTablesViewModel.RecordsTables(token, fqdn)
            if (searchText.isNotEmpty()) {
                personViewModel.RecordsClientes(token, fqdn, searchText.trim())
            } else {
                personViewModel.RecordsClientes(token, fqdn, "")
            }
        } else {
            flowOf(PagingData.empty())
        }
    }.collectAsLazyPagingItems()

    val isLoading by personViewModel.isLoading.observeAsState(false)
    val error by personViewModel.error.observeAsState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9))
    ) {
        AppHeader(
            title = "Clientes",
            icon = Icons.Default.Groups,
            navController = navController
        )
        Spacer(modifier = Modifier.height(16.dp))
        // Search bar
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
                        "Buscar cliente...",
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // En tu LazyColumn, antes de items():
            if (isLoading && clients.itemCount == 0) {
                item {
                    LoadingDataCard()
                }
            }

            error?.let { errorMessage ->
                item {
                    ErrorViewSin(errorMessage = errorMessage)
                }
            }

            if (!isLoading && clients.itemCount == 0 && error == null) {
                item {
                    EmptyListMessage(itemName = "Clientes")
                }
            }
            items(clients.itemCount) { cliente ->
                val client = clients[cliente]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            // CORRECCIÓN: Solo cambiar los estados aquí
                            selectedClientId = client?.id.toString()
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
                                text = client?.name ?: "",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF073f68),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                letterSpacing = 0.5.sp
                            )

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
                                    text = "ID: ${client?.number ?: "N/A"}",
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
                                    text = client?.address ?: "Sin dirección",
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
                                text = client?.name?.firstOrNull()?.uppercase() ?: "?",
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

    // CORRECCIÓN: Mover los modales FUERA del LazyColumn y al final del Composable

    // Modal de nuevo cliente
    if (openForm && tables != null) {
        FormPerson(
            countries = countries,
            departments = departments,
            provinces = provinces,
            districts = districts,
            identityDocumentTypes = identityDocumentTypes,
            token = token ?: "",
            SavePerson = { newPerson ->
                openForm = false
            },
            onCancelar = { openForm = false },
            formKey = formKey,
            onRecargar = { recargarClientes() }
        )
    }

    // Modal de edición
    if (showEditModal) {
        FormPersonEdit(
            clienteId = selectedClientId,
            countries = countries,
            departments = departments,
            provinces = provinces,
            districts = districts,
            identityDocumentTypes = identityDocumentTypes,
            context = context,
            personEditViewModel = personEditViewModel,
            onCancel = {
                showEditModal = false
                selectedClientId = ""
            },
            onSave = { updatedClient ->
                Log.d("PersonsScreen", "Cliente actualizado: $updatedClient")
                // Aquí puedes implementar la lógica para enviar la actualización al servidor
                showEditModal = false
                selectedClientId = ""
                recargarClientes() // Recargar la lista después de guardar
            },
            onRecargar = { recargarClientes() }, // <-- Agregado
            onCancelarWithReset = {
                showEditModal = false
                selectedClientId = ""
            }
        )
    }
}