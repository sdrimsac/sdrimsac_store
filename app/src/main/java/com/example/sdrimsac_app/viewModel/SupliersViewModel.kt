package com.example.sdrimsac_app.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.Persons
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModel
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.sdrimsac_app.ui.components.BasePagingSource
import kotlinx.coroutines.flow.Flow

class SupliersViewModel : ViewModel() {

    private val _persons = MutableLiveData<List<Persons>>()
    val persons: LiveData<List<Persons>> get() = _persons
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    fun RecordsSupliers(token: String, fqdn: String) {
        Log.d("SupliersViewModel", "Token recibido: $token")
        Log.d("SupliersViewModel", "Subdominio usado: $fqdn")
        _isLoading.value = true
        _error.value = null
        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
        viewModelScope.launch {
            try {
                //val response = apiService.getCustomers("Bearer $token")
                val response = apiService.getCustomers("Bearer $token", "suppliers")
                if (response.isSuccessful) {
                    _persons.value = response.body()?.data ?: emptyList()
                    Log.d("SupliersViewModel", "Respuesta exitosa: ${response.body()}")
                } else {
                    _error.value = "Error al cargar notas de ventas: ${response.code()}"
                    Log.e("SupliersViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                _error.value = "Error de conexion: ${e.message}"
                Log.e("SuplieresViewModel", "Excepción al llamar API: ${e.message}", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun RecordsSuplier(token: String, fqdn: String, searchText: String): Flow<PagingData<Persons>> {
        return Pager(
            config = PagingConfig(pageSize = 10),
            pagingSourceFactory = {
                BasePagingSource(
                    fetchData = { page, size ->
                        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
                        val response = apiService.getCustomerss("Bearer $token", "suppliers", page, searchText)
                        response.body()?.data ?: emptyList()
                    },
                    onLoadingChanged = { isLoading -> _isLoading.postValue(isLoading) },
                    onError = { error -> _error.postValue(error) }
                )
            }
        ).flow.cachedIn(viewModelScope)
    }
}