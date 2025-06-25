package com.example.sdrimsac_app.ViewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.PersonFormEdit
import kotlinx.coroutines.launch

class SupliersFormEditViewModel : ViewModel() {
    private val _suppliers = MutableLiveData<List<PersonFormEdit>>()
    val suppliers: LiveData<List<PersonFormEdit>> get() = _suppliers

    private val _selectedSupplier = MutableLiveData<PersonFormEdit?>()
    val selectedSupplier: LiveData<PersonFormEdit?> get() = _selectedSupplier

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    fun EditSuppliers(token: String, fqdn: String, supplierId: String) {
        Log.d("SupliersFormEditViewModel", "Token recibido: $token")
        Log.d("SupliersFormEditViewModel", "Subdominio usado: $fqdn")

        _isLoading.value = true
        _error.value = null

        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)

        viewModelScope.launch {
            try {
                val response = apiService.getPersonEdit("Bearer $token", supplierId)
                if (response.isSuccessful) {
                    val supplierData = response.body()?.data
                    if (supplierData != null) {
                        _suppliers.value = listOf(supplierData)
                        _selectedSupplier.value = supplierData
                        Log.d("SupliersFormEditViewModel", "Proveedor cargado: $supplierData")
                    } else {
                        _error.value = "No se encontraron datos del proveedor"
                        Log.e("SupliersFormEditViewModel", "Datos del proveedor nulos")
                    }
                } else {
                    _error.value = "Error al cargar proveedor: ${response.code()}"
                    Log.e(
                        "SupliersFormEditViewModel",
                        "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}"
                    )
                }
            } catch (e: Exception) {
                _error.value = "Error de conexión: ${e.message}"
                Log.e("SupliersFormEditViewModel", "Excepción al llamar API: ${e.message}", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearSelectedSupplier() {
        _selectedSupplier.value = null
        _suppliers.value = emptyList()
        _error.value = null
        _isLoading.value = false
    }
}