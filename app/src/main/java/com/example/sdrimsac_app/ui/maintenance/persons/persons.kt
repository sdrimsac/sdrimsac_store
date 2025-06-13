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
import androidx.compose.foundation.border
import androidx.navigation.NavHostController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.ViewModel.PersonViewModel
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.*
import android.content.Context
import androidx.compose.runtime.livedata.observeAsState
import android.util.Log
import com.example.sdrimsac_app.getSavedFqdn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.sdrimsac_app.ViewModel.PersonTablesViewModel


@Composable
fun PersonsScreen(navController: NavHostController, personViewModel: PersonViewModel = viewModel()) {

    val context = LocalContext.current
    val clientes by personViewModel.clientes.observeAsState(emptyList())
    val PersonTablesViewModel = viewModel<PersonTablesViewModel>()
    val tables by PersonTablesViewModel.personTables.observeAsState()
    var searchText by remember { mutableStateOf("") }
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", null)
    val fqdn = getSavedFqdn(context)
    var openForm by remember { mutableStateOf(false) }
    //var showDialog by remember { mutableStateOf(false) }
    var formKey by remember { mutableStateOf(0) }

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
            personViewModel.RecordsClients(token, fqdn)
        }
    }



    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        Log.d("PersonsScreen", "Token obtenido en LaunchedEffect: $token")
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            personViewModel.RecordsClients(token, fqdn)
            PersonTablesViewModel.RecordsTables(token, fqdn)
        } else {
            Log.e("PersonsScreen", "Token o FQDN no encontrado o vacío en LaunchedEffect")
        }
    }

    val filteredClientes = clientes.filter {
        it.name?.contains(searchText, ignoreCase = true) == true ||
                it.number?.contains(searchText, ignoreCase = true) == true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Search bar y botón morado
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                placeholder = { Text("Buscar") },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(25.dp),
            )

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = { formKey++; openForm = true },
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFAA88D8))

            ) {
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
                } else {
                    Button(
                        onClick = { openForm = true },
                        modifier = Modifier
                            .width(80.dp)
                            .height(30.dp)
                    ) {
                        Text("Nuevo Cliente", fontSize = 10.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Tarjeta blanca con borde negro
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredClientes) { cliente ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .border(1.dp, Color.Black, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(cliente.name ?: "", fontSize = 14.sp)
                            Text(cliente.number ?: "", fontSize = 12.sp)
                            Text(cliente.telephone ?: "", fontSize = 12.sp)
                            Text(cliente.address ?: "", fontSize = 12.sp)
                        }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFD6D6))
                        )
                    }
                }
            }
        }
    }
}


