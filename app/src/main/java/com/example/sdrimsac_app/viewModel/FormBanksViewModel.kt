package com.example.sdrimsac_app.ViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.BanksForm
import kotlinx.coroutines.launch
import retrofit2.Response

class FormBanksViewModel : ViewModel() {

    private var apiService: ApiService? = null
    internal var isApiInitialized = false

    fun initializeApiService(fqdn: String) {
        if (!isApiInitialized) {
            apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
            isApiInitialized = true
        }
    }

    fun saveBanks(
        token: String,
        description: String,
        id: Int,
        onResult: (Boolean) -> Unit
    ) {
        Log.d("BanksFormViewModel", "Banks llamao con: description:$description")
        viewModelScope.launch {
            val BanksForm = BanksForm(
                id = id,
                description = description,
            )
            Log.d("BanksFormViewModel", "Objeto BanksForm creado: $BanksForm")
            val response: Response<Void>? = apiService?.SaveBanks("Bearer $token", BanksForm)
            if (response == null) {
                Log.e("BanksFormViewModel", "Error: error al llamar a la API, respuesta null")
                onResult(false)
            }
            Log.d("BanksFormViewModel", "Respuesta de la API: ${response?.isSuccessful}")
            onResult(response?.isSuccessful == true)
        }
    }
}