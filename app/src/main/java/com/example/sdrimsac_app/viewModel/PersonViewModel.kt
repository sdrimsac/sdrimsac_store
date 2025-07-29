package com.example.sdrimsac_app.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.models.Persons
import kotlinx.coroutines.launch
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import android.util.Log
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.sdrimsac_app.ui.components.BasePagingSource
import kotlinx.coroutines.flow.Flow


class PersonViewModel : ViewModel() {
    private val _clientes = MutableLiveData<List<Persons>>()
    val clientes: LiveData<List<Persons>> get() = _clientes
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    fun RecordsClients(token: String, fqdn: String) {
        Log.d("PersonViewModel", "Token recibido: $token")
        Log.d("PersonViewModel", "Subdominio usado: $fqdn")
        _isLoading.value = true
        _error.value = null
        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
        viewModelScope.launch {
            try {
                //val response = apiService.getCustomers("Bearer $token")
                val response = apiService.getCustomers("Bearer $token", "customers")
                if (response.isSuccessful) {
                    _clientes.value = response.body()?.data ?: emptyList()
                    Log.d("PersonViewModel", "Respuesta exitosa: ${response.body()}")
                } else {
                    _error.value = "Error al cargar clientes: ${response.code()}"
                    Log.e("PersonViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                _error.value = "Error de conexion: ${e.message}"
                Log.e("PersonViewModel", "Excepción al llamar API: ${e.message}", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun RecordsClientes(token: String, fqdn: String, searchText: String): Flow<PagingData<Persons>> {
        return Pager(
            config = PagingConfig(pageSize = 10),
            pagingSourceFactory = {
                BasePagingSource<Persons>(
                    fetchData = { page: Int, size: Int ->
                        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
                        val response = apiService.getCustomerss("Bearer $token", "customers", page, searchText)
                        response.body()?.data ?: emptyList<Persons>()
                    },
                    onLoadingChanged = { isLoading -> _isLoading.postValue(isLoading) },
                    onError = { error -> _error.postValue(error) }
                )
            }
        ).flow.cachedIn(viewModelScope)
    }
}
