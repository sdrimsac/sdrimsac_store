package com.example.sdrimsac_app.ViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import retrofit2.Response
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.PersonForm


class PersonFormViewModel : ViewModel() {

    private var apiService: ApiService? = null
    private var isApiInitialized = false

    fun initializeApiService(fqdn: String) {
        if (!isApiInitialized) {
            apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
            isApiInitialized = true
        }
    }

    fun savePerson(
        token: String,
        number: String,
        name: String,
        identityDocumentTypeId: Int,
        countryId: String,
        departmentId: Int,
        provinceId: Int,
        districtId: Int,
        address: String,
        onResult: (Boolean) -> Unit
    ) {
        Log.d("PersonFormViewModel", "savePerson llamado con: number=$number, name=$name, identityDocumentTypeId=$identityDocumentTypeId, countryId=$countryId, departmentId=$departmentId, provinceId=$provinceId, districtId=$districtId, address=$address")
        viewModelScope.launch {
            val personForm = PersonForm(
                number = number,
                name = name,
                identity_document_type_id = identityDocumentTypeId.toString(),
                country_id = countryId.toString(),
                department_id = departmentId.toString(),
                province_id = provinceId.toString(),
                district_id = districtId.toString(),
                address = address,
                type = "CUSTOMERS"
            )
            Log.d("PersonFormViewModel", "Objeto personForm creado: $personForm")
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