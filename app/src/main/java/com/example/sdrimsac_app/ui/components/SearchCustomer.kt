package com.example.sdrimsac_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.ViewModel.SearchCustomerViewModel
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.models.Persons

@Composable
fun SearchableDropdownClientes(
    token: String,
    clientes : List<Persons>,
    selectedCliente: Persons?,
    onClienteSelected: (Persons?) -> Unit,
    viewModel: SearchCustomerViewModel = viewModel()
) {
    var expanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val clientes by viewModel.clientes.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val context = LocalContext.current

    // Inicializar API
    LaunchedEffect(Unit) {
        val fqdn = getSavedFqdn(context)
        if (!fqdn.isNullOrEmpty()) {
            viewModel.initializeApiService(fqdn)
        }
    }

    // Buscar en el servidor cuando cambia el texto
    LaunchedEffect(searchQuery) {
        if (searchQuery.length >= 3) {
            viewModel.searchClientes(token, searchQuery)
            expanded = true
        } else {
            viewModel.clearClientes()
        }
    }

    // Autoselección si hay 1 resultado exacto
    LaunchedEffect(clientes) {
        if (clientes.size == 1 && searchQuery.length >= 3) {
            val unico = clientes.first()
            if (searchQuery == unico.number || searchQuery.equals(unico.name, ignoreCase = true)) {
                onClienteSelected(unico)
                searchQuery = "${unico.number} - ${unico.name}"
                expanded = false
                viewModel.clearClientes()
            }
        }
    }

    Box {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
                if (it.isBlank()) {
                    onClienteSelected(null)
                    viewModel.clearClientes()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Buscar cliente") },
            trailingIcon = {
                Row {
                    if (searchQuery.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Limpiar",
                            modifier = Modifier
                                .clickable {
                                    searchQuery = ""
                                    onClienteSelected(null)
                                    viewModel.clearClientes()
                                    expanded = false
                                }
                                .padding(end = 4.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Abrir",
                        modifier = Modifier.clickable {
                            if (clientes.isNotEmpty()) expanded = !expanded
                        }
                    )
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(8.dp)
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 250.dp)
                .background(Color.White)
        ) {
            when {
                isLoading -> {
                    DropdownMenuItem(
                        text = { Text("Buscando...") },
                        onClick = {},
                        enabled = false
                    )
                }

                clientes.isEmpty() && searchQuery.length >= 3 -> {
                    DropdownMenuItem(
                        text = { Text("Sin resultados") },
                        onClick = {},
                        enabled = false
                    )
                }

                else -> {
                    clientes.take(5).forEach { cliente ->
                        DropdownMenuItem(
                            text = { Text("${cliente.number} - ${cliente.name}") },
                            onClick = {
                                onClienteSelected(cliente)
                                searchQuery = "${cliente.number} - ${cliente.name}"
                                expanded = false
                                viewModel.clearClientes()
                            }
                        )
                    }
                }
            }
        }
    }
}