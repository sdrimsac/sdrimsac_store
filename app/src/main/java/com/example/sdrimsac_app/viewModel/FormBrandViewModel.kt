package com.example.sdrimsac_app.ViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.BrandForm
import kotlinx.coroutines.launch
import retrofit2.Response


class FormBrandViewModel : ViewModel() {

    private var apiService: ApiService? = null
    internal var isApiInitialized = false

    fun initializeApiService(fqdn: String) {
        if (!isApiInitialized) {
            apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
            isApiInitialized = true
        }
    }

    fun saveBrand(
        token: String,
        name: String,
        id: Int,
        onResult: (Boolean) -> Unit
    ) {
        Log.d("SUPLIERSFormViewModel", "SUPLLIER llamado con: name=$name")
        viewModelScope.launch {
            val BrandForm = BrandForm(
                id = id,
                name = name,
            )
            Log.d("SUPLIERSFormViewModel", "Objeto SupliersForm creado: $BrandForm")
            val response: Response<Void>? = apiService?.SaveBrand("Bearer $token", BrandForm)
            if (response == null) {
                Log.e("PersonFormViewModel", "Error: error al llamar a la API, respuesta nula")
                onResult(false)
            }
            Log.d("PersonFormViewModel", "Respuesta de la API: ${response?.isSuccessful}")
            onResult(response?.isSuccessful == true)
        }
    }
}