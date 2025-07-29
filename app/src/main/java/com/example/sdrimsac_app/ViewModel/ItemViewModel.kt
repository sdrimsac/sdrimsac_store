package com.example.sdrimsac_app.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.Items
import com.example.sdrimsac_app.ui.components.BasePagingSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch


/*class ItemViewModel : ViewModel() {
    private val _items = MutableLiveData<List<Items>>()
    val items: LiveData<List<Items>> get() = _items

    fun RecordItems(token: String, fqdn: String) {
        Log.d("ItemsViewModel", "Token recibido: $token")
        Log.d("ItemsViewModel", "Subdominio usado: $fqdn")
        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
        viewModelScope.launch {
            try {
                val response = apiService.getItems("Bearer $token")
                if (response.isSuccessful) {
                    //_items.value = response.body()?.data ?: emptyList()
                    //_items.value = response.body() ?: emptyList()
                    //_items.value = response.body()?.let { listOf(it) } ?: emptyList()
                    _items.value = response.body()?.data ?: emptyList()
                    Log.d("ItemsViewModel", "Respuesta exitosa: ${response.body()}")
                } else {
                    Log.e("ItemsViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("ItemsViewModel", "Excepción al llamar API: ${e.message}", e)
            }
        }
    }
}*/


class ItemViewModel : ViewModel() {

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    fun RecordItems(token: String, fqdn: String, searchText: String): Flow<PagingData<Items>> {
        return Pager(
            config = PagingConfig(pageSize = 10),
            pagingSourceFactory = {
                BasePagingSource<Items>(
                    fetchData = { page: Int, size: Int ->
                        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
                        val response = apiService.getItems("Bearer $token", page, searchText)
                        response.body()?.data ?: emptyList<Items>()
                    },
                    onLoadingChanged = { isLoading -> _isLoading.postValue(isLoading) },
                    onError = { error -> _error.postValue(error) }
                )
            }
        ).flow.cachedIn(viewModelScope)
    }
}
