package com.example.sdrimsac_app.ui.maintenance.unit_types

import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.R
import com.example.sdrimsac_app.ViewModel.UnitViewModel
import com.example.sdrimsac_app.getSavedFqdn
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.pointer.pointerInput
import com.example.sdrimsac_app.ui.components.AppHeader
import com.example.sdrimsac_app.ui.components.EmptyListMessage
import com.example.sdrimsac_app.ui.components.ErrorViewSin
import com.example.sdrimsac_app.ui.components.LoadingDataCard


@Composable
fun UnitsScreen(navController: NavHostController, unitViewModel: UnitViewModel = viewModel()) {
    val context = LocalContext.current
    var searchText by remember { mutableStateOf("") }
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", null)
    fun recargarUnit() {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            unitViewModel.RecordUnit(token, fqdn)
        }
    }
    val unitTypes by unitViewModel.unitType.observeAsState(emptyList())
    val isLoadings by unitViewModel.isLoading.observeAsState(false)
    val error by unitViewModel.error.observeAsState()

    val filteredUnit = unitTypes.filter {
        it.symbol.contains(searchText, ignoreCase = true) == true

    }
    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        Log.d("category", "Token obtenido en LaunchedEffect: $token")
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            unitViewModel.RecordUnit(token, fqdn)
        } else {
            Log.e("PersonsScreen", "Token o FQDN no encontrado o vacío en LaunchedEffect")
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9))
    ) {
        // Encabezado reutilizable
        AppHeader(
            title = "Unidad de Medida",
            icon = ImageVector.vectorResource(id = R.drawable.ruler),
            navController = navController
        )
        Spacer(modifier = Modifier.height(10.dp))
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
                    Text("Buscar Unidad de Medida...", color = Color.Gray,
                        fontSize = 14.sp)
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
            //Spacer(modifier = Modifier.width(8.dp))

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
        Spacer(modifier = Modifier.height(10.dp))
        when {
            isLoadings -> {
                LoadingDataCard()
            }
            error != null -> {
                ErrorViewSin(errorMessage = error)
            }
            filteredUnit.isEmpty() -> {
                EmptyListMessage(itemName = "Unidad de Medida")
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(filteredUnit) { unit ->
                        var isPressed by remember { mutableStateOf(false) }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .scale(if (isPressed) 0.95f else 1f)
                                .alpha(if (isPressed) 0.8f else 1f)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { /* Acción al hacer clic */ }
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onPress = {
                                            isPressed = true
                                            tryAwaitRelease()
                                            isPressed = false
                                        }
                                    )
                                },
                            shape = RoundedCornerShape(20.dp),
                            color = if (isPressed) Color(0xFFF8F9FA) else Color.White,
                            shadowElevation = if (isPressed) 2.dp else 8.dp,
                            tonalElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Icon container with full ID
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(
                                                brush = Brush.linearGradient(
                                                    colors = listOf(
                                                        Color(0xFF003366),
                                                        Color(0xFF004080)
                                                    )
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = unit.id ?: "",
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    // Content with symbol and description
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = unit.description ?: "",
                                            fontSize = 17.sp,
                                            color = Color(0xFF003366),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            lineHeight = 18.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )

                                        // Symbol with badge style
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFF003366).copy(alpha = 0.1f),
                                            modifier = Modifier.wrapContentWidth()
                                        ) {
                                            Text(
                                                text = unit.symbol ?: "",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF003366),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}