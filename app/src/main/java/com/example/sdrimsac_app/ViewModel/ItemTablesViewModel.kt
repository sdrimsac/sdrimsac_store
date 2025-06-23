package com.example.sdrimsac_app.ViewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.ItemsTables
import com.google.gson.Gson
import kotlinx.coroutines.launch

class ItemTablesViewModel : ViewModel() {

    private val _itemTables = MutableLiveData<ItemsTables>()
    val itemTables: LiveData<ItemsTables> get() = _itemTables

    private lateinit var apiService: ApiService
    private var isApiInitialized = false

    private val _personName = MutableLiveData<String>()
    val personName: LiveData<String> get() = _personName

    private val gson = Gson()

    private var errorMessage: String = ""

    private val _personData = MutableLiveData<Pair<String, String>>()
    val personData: LiveData<Pair<String, String>> get() = _personData

    fun initializeApiService(fqdn: String) {
        if (!isApiInitialized) {
            apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
            isApiInitialized = true
        }
    }

    fun RecordsItemsTables(token: String, fqdn: String) {
        Log.d("PersonTablesViewModel", "Token recibido: $token")
        Log.d("PersonTablesViewModel", "Subdominio usado: $fqdn")

        initializeApiService(fqdn)

        viewModelScope.launch {
            try {
                val response = apiService.getItemTables("Bearer $token")
                if (response.isSuccessful) {
                    _itemTables.value = response.body()
                    Log.d("PersonTablesViewModel", "Respuesta exitosa: ${response.body()}")
                } else {
                    Log.e("PersonTablesViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("PersonTablesViewModel", "Excepción al llamar API: ${e.message}", e)
            }
        }
    }
}