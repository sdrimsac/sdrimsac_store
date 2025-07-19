package com.example.sdrimsac_app.viewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.PersonForm
import kotlinx.coroutines.launch
import retrofit2.Response


class SupliersFormViewModel : ViewModel() {

    private var apiService: ApiService? = null
    internal var isApiInitialized = false

//    fun initializeApiService(fqdn: String) {
//        if (!isApiInitialized) {
//            apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
//            isApiInitialized = true
//        }
//    }

    fun initializeApiService(fqdn: String) {
        if (!isApiInitialized) {
            try {
                apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
                isApiInitialized = true
                Log.d("SupliersFormViewModel", "API inicializada correctamente")
            } catch (e: Exception) {
                Log.e("SupliersFormViewModel", "Error al inicializar API: ${e.message}")
            }
        }
    }

    fun saveSuplier(
        token: String,
        number: String,
        name: String,
        identityDocumentTypeId: Int,
        countryId: String,
        departmentId: Int,
        provinceId: Int,
        districtId: Int,
        address: String,
        type: String,
        id: Int, // Asumiendo que el ID es 0 para una nueva persona
        onResult: (Boolean) -> Unit
    ) {
        //Log.d("SUPLIERSFormViewModel", "SUPLLIER llamado con: number=$number, name=$name, identityDocumentTypeId=$identityDocumentTypeId, countryId=$countryId, departmentId=$departmentId, provinceId=$provinceId, districtId=$districtId, address=$address")
        if (apiService == null) {
            Log.e("SupliersFormViewModel", "Error: apiService no está inicializado")
            onResult(false)
            return
        }
        viewModelScope.launch {
            val personForm = PersonForm(
                id = id, // Asumiendo que el ID es 0 para una nueva persona
                number = number,
                name = name,
                identity_document_type_id = identityDocumentTypeId.toString(),
                country_id = countryId.toString(),
                department_id = departmentId.toString(),
                province_id = provinceId.toString(),
                district_id = districtId.toString(),
                address = address,
                type = type
            )
            Log.d("SUPLIERSFormViewModel", "Objeto SupliersForm creado: $personForm")
            val response: Response<Void>? = apiService?.SavePerson("Bearer $token", personForm)
            if (response == null) {
                Log.e("PersonFormViewModel", "Error: error al llamar a la API, respuesta nula")
                onResult(false)
            }
            Log.d("PersonFormViewModel", "Respuesta de la API: ${response?.isSuccessful}")
            onResult(response?.isSuccessful == true)
        }
    }
}