package com.example.sdrimsac_app.ui.maintenance.brands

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
import androidx.compose.runtime.Composable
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
import com.example.sdrimsac_app.ViewModel.CategoryViewModel
import com.example.sdrimsac_app.ViewModel.FormBrandViewModel
import com.example.sdrimsac_app.ViewModel.FormCategoryViewModel
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.models.BrandForm
import com.example.sdrimsac_app.models.CategoryForm


@Composable
fun BrandsForm(
    name: String,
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
                    val formBrandViewModel: FormBrandViewModel = viewModel()

                    var name by remember { mutableStateOf("") }

                    val brandViewModel: BrandViewModel = viewModel()
                    val context = LocalContext.current


                    LaunchedEffect(Unit) {
                        //val context = LocalContext.current
                        val fqdn = getSavedFqdn(context) ?: ""
                        formBrandViewModel.initializeApiService(fqdn)
                    }



                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
                    //OutlinedTextField(value = icono, onValueChange = { icono = it }, label = { Text("icono") }, modifier = Modifier.fillMaxWidth())

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(onClick = {
                        val CategoryForm = CategoryForm(
                            name = name
                        )
                        formBrandViewModel.saveBrand(
                            token,
                            name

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