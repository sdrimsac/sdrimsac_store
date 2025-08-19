package com.example.sdrimsac_app.ViewModel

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
