package com.example.sdrimsac_app.ViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.CategoryForm
import com.example.sdrimsac_app.models.PersonForm
import kotlinx.coroutines.launch
import retrofit2.Response

class FormCategoryViewModel : ViewModel() {

    private var apiService: ApiService? = null
    internal var isApiInitialized = false

    fun initializeApiService(fqdn: String) {
        if (!isApiInitialized) {
            apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
            isApiInitialized = true
        }
    }

    fun saveCategory(
        token: String,
        name: String,
        icono: String,
        id: Int,
        onResult: (Boolean) -> Unit
    ) {
        Log.d("SUPLIERSFormViewModel", "SUPLLIER llamado con: number=$icono, name=$name")
        viewModelScope.launch {
            val CategoryForm = CategoryForm(
                name = name,
                icono = icono,
                id = id,
            )
            Log.d("SUPLIERSFormViewModel", "Objeto SupliersForm creado: $CategoryForm")
            val response: Response<Void>? = apiService?.SaveCategory("Bearer $token", CategoryForm)
            if (response == null) {
                Log.e("PersonFormViewModel", "Error: error al llamar a la API, respuesta nula")
                onResult(false)
            }
            Log.d("PersonFormViewModel", "Respuesta de la API: ${response?.isSuccessful}")
            onResult(response?.isSuccessful == true)
        }
    }
}