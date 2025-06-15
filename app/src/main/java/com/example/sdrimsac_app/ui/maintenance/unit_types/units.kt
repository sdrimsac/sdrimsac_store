package com.example.sdrimsac_app.ui.maintenance.unit_types

import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.ViewModel.UnitViewModel
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.ui.maintenance.brands.BrandsForm


@Composable
fun unitsScreen(navController: NavHostController, UnitViewModel: UnitViewModel = viewModel()) {

    val context = LocalContext.current
    var searchText by remember { mutableStateOf("") }
    var openForm by remember { mutableStateOf(false) }
    var formKey by remember { mutableStateOf(0) }
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", null)

    fun recargarUnit() {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            UnitViewModel.RecordUnit(token, fqdn)
        }
    }
    val unit_types by UnitViewModel.unit_types.observeAsState(emptyList())

    val filteredUnit = unit_types.filter {
        it.symbol?.contains(searchText, ignoreCase = true) == true

    }

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        Log.d("category", "Token obtenido en LaunchedEffect: $token")
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            UnitViewModel.RecordUnit(token, fqdn)
        } else {
            Log.e("PersonsScreen", "Token o FQDN no encontrado o vacío en LaunchedEffect")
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

            Text(
                text = "CATEGORÍAS",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Fila de búsqueda y botón
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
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

            //Button(
            //    onClick = { formKey++; openForm = true },
            //    modifier = Modifier
            //        .size(50.dp)
            //        .clip(RoundedCornerShape(10.dp))
            //        .background(Color(0xFFAA88D8))

            //) {
            //    if (openForm ) {
            //        BrandsForm(
            //            id = "",
            //            description = "",
            //            symbol = "",
            //            token = token ?: "",
            //            SaveBrands = { newBrands ->
            //                openForm = false
            //            },
            //            onCancelar = { openForm = false },
            //            formKey = formKey,
            //            onRecargar = { recargarUnit() }
            //        )
            //    } else {
            //        Button(
            //            onClick = { openForm = true },
            //            modifier = Modifier
            //                .width(80.dp)
            //                .height(30.dp)
            //        ) {
            //            Text("Nuevo Cliente", fontSize = 10.sp)
            //        }
            //    }
            //}
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Lista de proveedores
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredUnit) { unit ->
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
                            Text(unit.id ?: "", fontSize = 14.sp)
                            Text(unit.symbol ?: "", fontSize = 12.sp)
                            Text(unit.description ?: "", fontSize = 12.sp)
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
