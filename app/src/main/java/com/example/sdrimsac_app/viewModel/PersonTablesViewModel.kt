package com.example.sdrimsac_app.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.PersonTables
import com.google.gson.Gson
import kotlinx.coroutines.launch

class PersonTablesViewModel : ViewModel() {

    private val _personTables = MutableLiveData<PersonTables>()
    val personTables: LiveData<PersonTables> get() = _personTables

    private lateinit var apiService: ApiService
    private var isApiInitialized = false

    private val _personName = MutableLiveData<String>()
    val personName: LiveData<String> get() = _personName

    private val _direccion = MutableLiveData<String>()
    val direccion: LiveData<String> get() = _direccion

    private val _departamento = MutableLiveData<String>()
    val departamento: LiveData<String> get() = _departamento

    private val _provincia = MutableLiveData<String>()
    val provincia: LiveData<String> get() = _provincia

    private val _distrito = MutableLiveData<String>()
    val distrito: LiveData<String> get() = _distrito

    private val gson = Gson()

    private var errorMessage: String = ""
    private var razonSocial: String = ""
    private var ruc: String = ""

    private val _personData = MutableLiveData<Pair<String, String>>()
    val personData: LiveData<Pair<String, String>> get() = _personData

    fun initializeApiService(fqdn: String) {
        if (!isApiInitialized) {
            apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
            isApiInitialized = true
        }
    }

    fun RecordsTables(token: String, fqdn: String) {
        Log.d("PersonTablesViewModel", "Token recibido: $token")
        Log.d("PersonTablesViewModel", "Subdominio usado: $fqdn")

        initializeApiService(fqdn)

        viewModelScope.launch {
            try {
                val response = apiService.getTables("Bearer $token")
                if (response.isSuccessful) {
                    _personTables.value = response.body()
                    Log.d("PersonTablesViewModel", "Respuesta exitosa: ${response.body()}")
                } else {
                    Log.e("PersonTablesViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("PersonTablesViewModel", "Excepción al llamar API: ${e.message}", e)
            }
        }
    }

    fun searchPerson(token: String, documentTypeId: String, number: String) {
        val type = when (documentTypeId) {
            "1" -> "dni"
            "6" -> "ruc"
            else -> return
        }

        viewModelScope.launch {
            try {

                val response = apiService.searchDocument("Bearer $token", type, number)

                if (response.isSuccessful) {
                    val body = response.body()
                    val dataJson = body?.getAsJsonObject("data")

                    if (type == "dni") {
                        val dniData = gson.fromJson(dataJson, DniData::class.java)
                        _personName.value = dniData.nombre_completo
                        _departamento.value = dniData.departamento
                        _provincia.value = dniData.provincia
                        _distrito.value = dniData.distrito
                        _direccion.value = dniData.direccion

                        Log.d("departamento", dniData.departamento)
                        Log.d("provincia", dniData.provincia)
                        Log.d("distrito", dniData.distrito)
                        Log.d("DNI", dniData.nombre_completo)
                    } else {
                        val rucData = gson.fromJson(dataJson, RucData::class.java)
                        _personName.value = rucData.nombre_o_razon_social ?: ""
                        razonSocial = rucData.nombre_o_razon_social ?: ""
                        ruc = rucData.ruc ?: ""
                        _departamento.value = rucData.departamento ?: ""
                        _provincia.value = rucData.provincia ?: ""
                        _distrito.value = rucData.distrito ?: ""
                        _direccion.value = rucData.direccion ?: ""
                        Log.d("RUC", rucData.departamento ?: "")
                        Log.d("RUC", rucData.provincia ?: "")
                        Log.d("RUC", rucData.distrito ?: "")

                    }
                } else {
                    errorMessage = "Error de respuesta: ${response.code()}"
                }
            } catch (e: Exception) {
                errorMessage = "Excepción: ${e.message}"
            }
        }
    }

    fun clearFormData() {
        _personName.value = ""
        _direccion.value = ""
        _departamento.value = ""
        _provincia.value = ""
        _distrito.value = ""
    }
}

data class RucData (
    val direccion: String?,
    val direccion_completa: String?,
    val ruc: String?,
    val nombre_o_razon_social: String?,
    val estado: String?,
    val condicion: String?,
    val departamento: String?,
    val provincia: String?,
    val distrito: String?,
    val ubigeo_sunat: String?,
    val ubigeo: List<String>?,
    val es_agente_de_retencion: String?,
    val es_agente_de_percepcion: String?,
    val es_agente_de_percepcion_combustible: String?,
    val es_buen_contribuyente: String?
)

data class DniData(
    val numero: String,
    val nombre_completo: String,
    val nombres: String,
    val apellido_paterno: String,
    val apellido_materno: String,
    val codigo_verificacion: Int,
    val fecha_nacimiento: String,
    val sexo: String,
    val estado_civil: String,
    val departamento: String,
    val provincia: String,
    val distrito: String,
    val direccion: String,
    val direccion_completa: String,
    val ubigeo_reniec: String,
    val ubigeo_sunat: String,
    val ubigeo: List<String>
)


