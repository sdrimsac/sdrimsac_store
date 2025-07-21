package com.example.sdrimsac_app.ViewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.Affectation_igv_types
import com.example.sdrimsac_app.models.ItemCash
import kotlinx.coroutines.launch


class ItemCashViewModel : ViewModel() {
    private val _items = MutableLiveData<List<ItemCash>>()
    val items: LiveData<List<ItemCash>> get() = _items

    private val _affectationTypes = MutableLiveData<List<Affectation_igv_types>>()
    val affectation_types: LiveData<List<Affectation_igv_types>> get() = _affectationTypes

    fun RecordCashTables(token: String, fqdn: String) {
        Log.d("ItemsCashViewModel", "Token recibido: $token")
        Log.d("ItemsCashViewModel", "Subdominio usado: $fqdn")
        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
        viewModelScope.launch {
            try {
                val response = apiService.getDocumentTables("Bearer $token")
                if (response.isSuccessful) {
                    _items.value = response.body()?.data?.items ?: emptyList()
                    _affectationTypes.value = response.body()?.data?.affectation_types ?: emptyList()
                    Log.d("ItemsViewModel", "Respuesta exitosa: ${response.body()}")
                } else {
                    Log.e("ItemsViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("ItemsViewModel", "Excepción al llamar API: ${e.message}", e)
            }
        }
    }
}

