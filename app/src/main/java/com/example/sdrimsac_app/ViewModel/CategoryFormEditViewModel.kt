package com.example.sdrimsac_app.ViewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.CategoryFormEdit
import kotlinx.coroutines.launch

class CategoryFormEditViewModel : ViewModel() {
    private val _categorias = MutableLiveData<List<CategoryFormEdit>>()
    val categorias: LiveData<List<CategoryFormEdit>> get() = _categorias
    private val _selectedCategory = MutableLiveData<CategoryFormEdit?>()
    val selectedCategory: LiveData<CategoryFormEdit?> get() = _selectedCategory
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error
    fun EditCategory(token: String, fqdn: String, categoryId: String) {
        Log.d("PersonFormEditViewModel", "Token recibido: $token")
        Log.d("PersonFormEditViewModel", "Subdominio usado: $fqdn")
        // IMPORTANTE: Inicializar el estado de loading
        _isLoading.value = true
        _error.value = null
        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
        viewModelScope.launch {
            try {
                val response = apiService.getCategoryEdit("Bearer $token", categoryId)
                Log.d("CategoryFormEditViewModel", "Respuesta de la API: $response")
                if (response.isSuccessful) {
                    val categoryData = response.body()?.data
                    Log.d("CategoryFormEditViewModel", "Datos de categoría: $categoryData")
                    if (categoryData != null) {
                        _categorias.value = listOf(categoryData)
                        _selectedCategory.value = categoryData // IMPORTANTE: Establecer la categoría seleccionada
                        Log.d("CategoryFormEditViewModel", "Categoría cargada: $categoryData")
                    } else {
                        _error.value = "No se encontraron datos de la categoría"
                        Log.e("CategoryFormEditViewModel", "Datos de la categoría nulos")
                    }
                } else {
                    _error.value = "Error al cargar categoría: ${response.code()}"
                    Log.e(
                        "CategoryFormEditViewModel",
                        "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}"
                    )
                }
            } catch (e: Exception) {
                _error.value = "Error de conexión: ${e.message}"
                Log.e("PersonFormEditViewModel", "Excepción al llamar API: ${e.message}", e)
            } finally {
                // IMPORTANTE: Finalizar el estado de loading
                _isLoading.value = false
            }
        }
    }

    fun clearSelectedCategory() {
        _selectedCategory.value = null
        Log.d("CategoryFormEditViewModel", "Categoría seleccionada limpiada")
    }
}