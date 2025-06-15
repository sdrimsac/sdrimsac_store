package com.example.sdrimsac_app.ui.maintenance.unit_types

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.ViewModel.BrandViewModel
import com.example.sdrimsac_app.ViewModel.FormBrandViewModel
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.models.BrandForm
import com.example.sdrimsac_app.models.CategoryForm
import androidx.compose.runtime.Composable
import com.example.sdrimsac_app.ViewModel.FormUnitViewModel
import com.example.sdrimsac_app.ViewModel.UnitViewModel
import com.example.sdrimsac_app.models.UnitForm


@Composable
fun  BrandsForm(
    symbol : String,
    description : String,
    id : String,
    SaveBrands: (BrandForm) -> Unit,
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
                    val formUnitViewModel: FormUnitViewModel = viewModel()

                    var id by remember { mutableStateOf("") }
                    var description by remember { mutableStateOf("") }
                    var symbol by remember { mutableStateOf("") }

                    val unitViewModel: UnitViewModel = viewModel()
                    val context = LocalContext.current


                    LaunchedEffect(Unit) {
                        //val context = LocalContext.current
                        val fqdn = getSavedFqdn(context) ?: ""
                        formUnitViewModel.initializeApiService(fqdn)
                    }

                    OutlinedTextField(value = id, onValueChange = { id = it }, label = { Text("CODIGO") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("DESCRIPCION") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = symbol, onValueChange = { symbol = it }, label = { Text("SIMBOLO") }, modifier = Modifier.fillMaxWidth())

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(onClick = {
                        val UnitForm = UnitForm(
                            id = id,
                            description = description,
                            symbol = symbol
                        )
                        formUnitViewModel.saveUnit(
                            token,
                            id,
                            description,
                            symbol
                        ) { success ->
                            if (success == true) {
                                onRecargar()
                                Log.d("FormPerson", "Persona guardada exitosamente")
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