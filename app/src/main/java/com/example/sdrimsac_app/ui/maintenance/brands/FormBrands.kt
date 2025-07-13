package com.example.sdrimsac_app.ui.maintenance.brands

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.ViewModel.BrandViewModel
import com.example.sdrimsac_app.ViewModel.CategoryViewModel
import com.example.sdrimsac_app.ViewModel.FormBrandViewModel
import com.example.sdrimsac_app.ViewModel.FormCategoryViewModel
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.models.BrandForm
import com.example.sdrimsac_app.models.CategoryForm
import kotlinx.coroutines.delay


@Composable
fun BrandsForm(
    name: String,
    SaveBrands: (BrandForm) -> Unit,
    onCancelar: () -> Unit,
    token: String,
    formKey: Int,
    onRecargar: () -> Unit
) {

    // State to manage the success dialog visibility
    var successDialog by remember { mutableStateOf(false) }
    var showAlertDialog by remember { mutableStateOf(false) }

    key(formKey) {
        Dialog(
            onDismissRequest = onCancelar,
            properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .fillMaxHeight(0.35f),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                val scrollScope = rememberScrollState()
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val formBrandViewModel: FormBrandViewModel = viewModel()

                    var name by remember { mutableStateOf("") }

                    val brandViewModel: BrandViewModel = viewModel()
                    val context = LocalContext.current


                    LaunchedEffect(Unit) {
                        //val context = LocalContext.current
                        val fqdn = getSavedFqdn(context) ?: ""
                        formBrandViewModel.initializeApiService(fqdn)
                    }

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
                                    imageVector = Icons.Default.Bookmark,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Registrar Marca",
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            IconButton(
                                onClick = onCancelar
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

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollScope)
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(15.dp)
                    ) {
                        StyledTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = "Nombre de la Marca",
                            icon = Icons.Default.Bookmark,
                            maxLength = 20
                        )

                        //OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
                        //OutlinedTextField(value = icono, onValueChange = { icono = it }, label = { Text("icono") }, modifier = Modifier.fillMaxWidth())

                        Button(
                            onClick = {
                                if (name.isBlank()) {
                                    showAlertDialog = true
                                } else {
                                    val CategoryForm = CategoryForm(
                                        name = name,
                                        id = 0
                                    )
                                    formBrandViewModel.saveBrand(
                                        token,
                                        name,
                                        id = 0, // Asumiendo que el ID es 0 para una nueva marca
                                    ) { success ->
                                        if (success == true) {
                                            successDialog = true
                                            onRecargar()
                                            Log.d("FormPerson", "Persona guardada exitosamente")
                                        } else {
                                            Log.e("FormPerson", "Error al guardar la persona")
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
                                    text = "Guardar Marca",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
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
                        onCancelar()
                    }

                    Dialog(
                        onDismissRequest = {
                            successDialog = false
                            onCancelar()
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
                                    text = "Marca agregada",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "La marca se ha registrado exitosamente.",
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
    }
}

@Composable
fun StyledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    maxLength: Int = Int.MAX_VALUE
) {
    OutlinedTextField(
        value = value,
        onValueChange = {
            if (it.length <= maxLength) onValueChange(it)
        },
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
    if (value.length == maxLength) {
        Text(
            text = "¡Has alcanzado el máximo de 20 caracteres!",
            color = Color.Red,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 4.dp, top = 2.dp)
        )
    }
}