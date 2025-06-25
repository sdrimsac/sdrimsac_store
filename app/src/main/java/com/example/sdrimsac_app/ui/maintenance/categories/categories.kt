package com.example.sdrimsac_app.ui.maintenance.categories

import android.content.Context
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.ViewModel.CategoryViewModel
import androidx.compose.ui.platform.LocalContext
import com.example.sdrimsac_app.getSavedFqdn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import coil.compose.rememberImagePainter
import kotlinx.coroutines.delay


@Composable
fun CategoryScreen(navController: NavHostController, CategoryViewModel: CategoryViewModel = viewModel()) {

    val context = LocalContext.current
    var searchText by remember { mutableStateOf("") }
    var openForm by remember { mutableStateOf(false) }
    var formKey by remember { mutableStateOf(0) }
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", null)

    // Estado para controlar la carga
    var isLoading by remember { mutableStateOf(true) }

    fun recargarCategory() {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            CategoryViewModel.RecordCategories(token, fqdn)
        }
    }

    val categories by CategoryViewModel.categories.observeAsState(emptyList())

    LaunchedEffect(Unit) {
        isLoading = true // Inicia el estado de carga
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        Log.d("category", "Token obtenido en LaunchedEffect: $token")
        isLoading = true // Inicia el estado de carga
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            CategoryViewModel.RecordCategories(token, fqdn)
            delay(800)
            isLoading = false // Cambia el estado de carga a falso después de cargar
        } else {
            Log.e("PersonsScreen", "Token o FQDN no encontrado o vacío en LaunchedEffect")
            isLoading = false // Asegúrate de cambiar a false incluso si hay un error
        }
    }

    val filteredCategory = categories.filter {
        it.name?.contains(searchText, ignoreCase = true) == true ||
                it.icono?.contains(searchText, ignoreCase = true) == true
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

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Categorias",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.Category,
                    contentDescription = "Category",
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
                    Text("Buscar Categoría...", color = Color.Gray,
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
                    contentDescription = "Nuevo categoria",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mostrar indicador de carga si isLoading es verdadero
        if (isLoading == true) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.9f)), // Fondo semitransparente
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Spinner circular con animación
                    CircularProgressIndicator(
                        modifier = Modifier.size(48.dp),
                        color = Color(0xFF003366),
                        strokeWidth = 4.dp
                    )

                    // Texto con efecto de gradiente
                    Text(
                        text = "Cargando categorías...",
                        style = TextStyle(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Medium,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF003366),
                                    Color(0xFF5A8FB0)
                                )
                            ),
                            shadow = Shadow(
                                color = Color(0xFF003366).copy(alpha = 0.3f),
                                offset = Offset(1f, 1f),
                                blurRadius = 4f
                            )
                        )
                    )

                    // Texto secundario
                    Text(
                        text = "Por favor espere",
                        color = Color(0xFF003366).copy(alpha = 0.7f),
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(filteredCategory) { category ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp)
                            .clickable { /* Acción */ },
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        shadowElevation = 3.dp,
                        border = BorderStroke(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF003366).copy(alpha = 0.1f),
                                    Color(0xFF003366).copy(alpha = 0.3f)
                                )
                            )
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Ícono con degradado más sofisticado
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                Color(0xFF4A90B8),      // Centro más claro
                                                Color(0xFF2E6B8A),      // Medio
                                                Color(0xFF1A4A6B),      // Más oscuro
                                                Color(0xFF003366)       // Tu color principal en el borde
                                            ),
                                            radius = 60f,
                                            center = Offset(0.3f, 0.3f)
                                        )
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = Color(0xFF003366).copy(alpha = 0.3f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                // Aquí se muestra la imagen en lugar del texto
//                                if (category.icono != null) {
//                                    Image(
//                                        painter = rememberImagePainter(category.icono),
//                                        contentDescription = null,
//                                        modifier = Modifier.size(24.dp), // Ajusta el tamaño según sea necesario
//                                        contentScale = ContentScale.Crop // Ajusta la escala de la imagen
//                                    )
//                                }
                                Text(
                                    text = category.name?.firstOrNull()?.uppercase() ?: "?",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    style = TextStyle(
                                        shadow = Shadow(
                                            color = Color.Black.copy(alpha = 0.3f),
                                            offset = Offset(1f, 1f),
                                            blurRadius = 2f
                                        )
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            // Contenido de texto
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = category.name ?: "Sin nombre",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF003366),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                //Text(category.icono ?: "", fontSize = 12.sp)

                                Text(
                                    text = "Toca para explorar",
                                    fontSize = 12.sp,
                                    color = Color(0xFF003366).copy(alpha = 0.7f),
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }

                            // Flecha más estilizada
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF003366).copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowRight,
                                    contentDescription = "Ver más",
                                    tint = Color(0xFF003366),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (openForm ) {
        CategoryForm(
            name = "",
            token = token ?: "",
            SaveCategory = { newCategory ->
                openForm = false
            },
            onCancelar = { openForm = false },
            formKey = formKey,
            onRecargar = { recargarCategory() }
        )
    }
}