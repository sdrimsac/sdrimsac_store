package com.example.sdrimsac_app.ViewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.Category
import kotlinx.coroutines.launch

class CategoryViewModel : ViewModel() {
    private val _categories = MutableLiveData<List<Category>>()
    val categories: LiveData<List<Category>> get() = _categories

    fun RecordCategories(token: String, fqdn: String) {
        Log.d("CategoryViewModel", "Token recibido: $token")
        Log.d("CategoryViewModel", "Subdominio usado: $fqdn")//
        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
        viewModelScope.launch {
            try {
                val response = apiService.getCategories("Bearer $token")
                if (response.isSuccessful) {
                    //_categories.value = response.body()?.let { listOf(it) } ?: emptyList()
                    _categories.value = response.body()?.data ?: emptyList()
                    Log.d("PersonViewModel", "Respuesta exitosa: ${response.body()}")
                } else {
                    Log.e("PersonViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("PersonViewModel", "Excepción al llamar API: ${e.message}", e)
            }
        }
    }
}