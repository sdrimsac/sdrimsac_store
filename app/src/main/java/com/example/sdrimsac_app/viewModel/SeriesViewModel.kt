package com.example.sdrimsac_app.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.LastNumberDocumentsRequest
import com.example.sdrimsac_app.models.Serie
import kotlinx.coroutines.launch


class SeriesViewModel : ViewModel() {
    private val _series = MutableLiveData<List<Serie>>()
    val series: LiveData<List<Serie>> get() = _series

    fun RecordSeries(token: String, fqdn: String) {
        Log.d("SeriesViewModel", "Token recibido para series: $token")
        Log.d("SeriesViewModel", "Subdominio usado para series: $fqdn")//
        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
        viewModelScope.launch {
            try {
                val response = apiService.getSeries("Bearer $token")
                if (response.isSuccessful) {
                    val seriesList = response.body()?.series ?: emptyList()
                    _series.value = seriesList
                    enviarOrdenConSerie(token, fqdn, null, seriesList)
                }
                else {
                    Log.e("PersonViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("PersonViewModel", "Excepción al llamar API: ${e.message}", e)
            }
        }
    }

    private val _seriesNumeration = MutableLiveData<Map<String, Int>>()
    val seriesNumeration: LiveData<Map<String, Int>> get() = _seriesNumeration

    // En SeriesViewModel.kt
    fun enviarOrdenConSerie(token: String, fqdn: String, ordenId: Int?, series: List<Serie>) {
        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
        viewModelScope.launch {
            try {
                val body = LastNumberDocumentsRequest(ordenId, series)
                val response = apiService.getLastNumberDocuments("Bearer $token", body)
                if (response.isSuccessful) {
                    val json = response.body()
                    val result = json?.getAsJsonObject("result")
                    val map = mutableMapOf<String, Int>()
                    result?.entrySet()?.forEach { entry ->
                        map[entry.key] = entry.value.asInt
                    }
                    _seriesNumeration.value = map
                    Log.d("obteniedo numeracion del las series", "Orden enviada correctamente: $map")
                } else {
                    Log.e("numeracion de las series", "Error al enviar orden: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("series y mumeracion", "Excepción al enviar orden: ${e.message}", e)
            }
        }
    }
}