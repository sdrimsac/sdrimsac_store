package com.example.sdrimsac_app.viewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.Actions
import com.example.sdrimsac_app.models.QuotationItem
import com.example.sdrimsac_app.models.QuotationRequest
import com.google.gson.GsonBuilder
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout


class sendPaymentQotationViewModel : ViewModel() {

    private var apiService: ApiService? = null
    internal var isApiInitialized = false

    fun initializeApiService(fqdn: String) {
        if (!isApiInitialized) {
            try {
                apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
                isApiInitialized = true
                Log.d("PersonFormViewModel", "API inicializada correctamente")
            } catch (e: Exception) {
                Log.e("PersonFormViewModel", "Error al inicializar API: ${e.message}")
            }
        }
    }

    fun saveQotation(
        token: String,
        account_number: String? = null,
        actions: Actions,
        active_terms_condition: Boolean = false,
        additional_information: String? = null,
        attributes: List<Any> = emptyList(),
        charges: List<Any> = emptyList(),
        currency_type_id: String,
        customer_id: Int,
        date_of_due: String? = null,
        date_of_issue: String,
        delivery_date: String? = null,
        description: String? = null,
        discounts: List<Any> = emptyList(),
        establishment_id: Int,
        exchange_rate_sale: Double,
        guides: List<Any> = emptyList(),
        items: List<QuotationItem>,
        operation_type_id: String? = null,
        payment_method_type_id: String,
        payments: List<Any> = emptyList(),
        prefix: String,
        purchase_order: String? = null,
        sale_opportunity_id: String? = null,
        shipping_address: String? = null,
        terms_condition: String? = null,
        time_of_issue: String,
        total: Double,
        total_base_isc: Double,
        total_base_other_taxes: Double,
        total_charge: Double,
        total_discount: Double,
        total_exonerated: Double,
        total_exportation: Double,
        total_free: Double,
        total_igv: Double,
        total_isc: Double,
        total_other_taxes: Double,
        total_prepayment: Double,
        total_taxed: Double,
        total_taxes: Double,
        total_unaffected: Double,
        total_value: Double,
        onResult: (Boolean) -> Unit
    ) {
        //Log.d("PersonFormViewModel", "savePerson llamado con: number=$number, name=$name, identityDocumentTypeId=$identityDocumentTypeId, countryId=$countryId, departmentId=$departmentId, provinceId=$provinceId, districtId=$districtId, address=$address")
        if (apiService == null) {
            Log.e("PaymentViewModel", "Error: apiService no está inicializado")
            onResult(false)
            return
        }
        viewModelScope.launch {
            try {
                withTimeout(15000) {

                    val QuotationRequest = QuotationRequest(
                        account_number = account_number,
                        actions = actions,
                        active_terms_condition = active_terms_condition,
                        additional_information = additional_information,
                        attributes = attributes,
                        charges = charges,
                        currency_type_id = currency_type_id,
                        customer_id = customer_id,
                        date_of_due = date_of_due,
                        date_of_issue = date_of_issue,
                        delivery_date = delivery_date,
                        description = description,
                        discounts = discounts,
                        establishment_id = establishment_id,
                        exchange_rate_sale = exchange_rate_sale,
                        guides = guides,
                        items = items,
                        operation_type_id = operation_type_id,
                        payment_method_type_id = payment_method_type_id,
                        payments = payments,
                        prefix = prefix,
                        purchase_order = purchase_order,
                        sale_opportunity_id = sale_opportunity_id,
                        shipping_address = shipping_address,
                        terms_condition = terms_condition,
                        time_of_issue = time_of_issue,
                        total = total,
                        total_base_isc = total_base_isc,
                        total_base_other_taxes = total_base_other_taxes,
                        total_charge = total_charge,
                        total_discount = total_discount,
                        total_exonerated = total_exonerated,
                        total_exportation = total_exportation,
                        total_free = total_free,
                        total_igv = total_igv,
                        total_isc = total_isc,
                        total_other_taxes = total_other_taxes,
                        total_prepayment = total_prepayment,
                        total_taxed = total_taxed,
                        total_taxes = total_taxes,
                        total_unaffected = total_unaffected,
                        total_value = total_value,


                        )
                    Log.d("PaymentViewModel", "SaleNoteRequest enviado: ${QuotationRequest}")
                    val gsonDebug = GsonBuilder().serializeNulls().setPrettyPrinting().create()
                    val response = apiService?.SaveQotations("Bearer $token", QuotationRequest)
                    if (response != null) {
                        if (response.isSuccessful) {
                            Log.d(
                                "PersonFormViewModel",
                                "Registro exitoso: ${response.body()?.string()}"
                            )
                            onResult(true)
                        } else {
                            val errorBody =
                                response.errorBody()?.string() ?: response.body()?.string()
                            Log.e("PersonFormViewModel", "Error en registro: $errorBody")
                            onResult(false)
                        }
                    }
                }

            } catch (e: TimeoutCancellationException) {
                Log.e("PersonFormViewModel", "Error en la llamada a la API: ${e.message}")
                onResult(false)
            } catch (e: Exception) {
                Log.e("PersonFormViewModel", "Error en la llamada a la API: ${e.message}", e)
                onResult(false)
            }
        }
    }
}