package com.example.sdrimsac_app.ViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.BrandForm
import com.example.sdrimsac_app.models.UnitForm
import kotlinx.coroutines.launch
import retrofit2.Response


class FormUnitViewModel : ViewModel() {

    private var apiService: ApiService? = null
    private var isApiInitialized = false

    fun initializeApiService(fqdn: String) {
        if (!isApiInitialized) {
            apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
            isApiInitialized = true
        }
    }

    fun saveUnit(
        token: String,
        description: String,
        symbol : String,
        id : String,
        onResult: (Boolean) -> Unit
    ) {
        Log.d("SUPLIERSFormViewModel", "SUPLLIER llamado con: name=$description")
        viewModelScope.launch {
            val UnitForm = UnitForm(
                description = description
                , symbol = symbol
                , id = id

                )
            Log.d("SUPLIERSFormViewModel", "Objeto SupliersForm creado: $UnitForm")
            val response: Response<Void>? = apiService?.SaveUnitType("Bearer $token", UnitForm)
            if (response == null) {
                Log.e("PersonFormViewModel", "Error: error al llamar a la API, respuesta nula")
                onResult(false)
            }
            Log.d("PersonFormViewModel", "Respuesta de la API: ${response?.isSuccessful}")
            onResult(response?.isSuccessful == true)
        }
    }
}