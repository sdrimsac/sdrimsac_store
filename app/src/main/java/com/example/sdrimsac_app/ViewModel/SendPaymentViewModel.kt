package com.example.sdrimsac_app.ViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.Actions
import com.example.sdrimsac_app.models.ItemCash
import com.example.sdrimsac_app.models.PaymentBox
import com.example.sdrimsac_app.models.SaleItem
import com.example.sdrimsac_app.models.SaleNoteRequest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.TimeoutCancellationException


class SendPaymentViewModel : ViewModel() {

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

    fun savePayment(
        token: String,
        actions: Actions,
        additional_information: String? = null,
        afectar_caja: Boolean,
        attributes: List<Any>,
        boxes: List<PaymentBox>,
        charges: List<Any>,
        currency_type_id: String,
        customer_id: Int,
        date_of_issue: String,
        difference: Double,
        discounts: List<Any>,
        establishment_id: Int,
        exchange_rate_sale: Double,
        guides: List<Any>,
        items: List<SaleItem>,
        //items: List<Map<String, Any?>>,
        method_pay: String,
        operation_type_id: String,
        observation: String? = null,
        payments: List<Any>,
        prefix: String,
        promotion_id: Int? = null,
        purchase_order: String? = null,
        restaurant: Boolean,
        series_id: Int,
        time_of_issue: String,
        total: Double,
        total_advances: Double,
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
        total_payment: Double,
        total_prepayment: Double,
        total_rounded: Double,
        total_taxed: Double,
        total_taxes: Double,
        total_unaffected: Double,
        total_value: Double,
        generate: Boolean,
        total_balance: Double,
        tasadefault: Double,
        apply_concurrency: Boolean = false,
        quantity_period: Int = 0,
        month: Int,
        user_id: Int,
        paid: Boolean = false,
        type_payment: String = "Efectivo",
        enabled_concurrency: Boolean = false,
        num_cuota: Int = 0,
        amount: Double = 0.0,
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

                    val SaleNoteRequest = SaleNoteRequest(
                        actions = actions,
                        additional_information = additional_information,
                        //advances = advances,
                        afectar_caja = afectar_caja,
                        attributes = attributes,
                        boxes = boxes,
                        charges = charges,
                        currency_type_id = currency_type_id,
                        customer_id = customer_id,
                        date_of_issue = date_of_issue,
                        difference = difference,
                        discounts = discounts,
                        establishment_id = establishment_id,
                        exchange_rate_sale = exchange_rate_sale,
                        guides = guides,
                        items = items,
                        method_pay = method_pay,
                        operation_type_id = operation_type_id,
                        payments = payments,
                        observation = observation,
                        prefix = prefix,
                        promotion_id = promotion_id,
                        purchase_order = purchase_order,
                        restaurant = restaurant,
                        series_id = series_id,
                        time_of_issue = time_of_issue,
                        total = total,
                        total_advances = total_advances,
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
                        total_payment = total_payment,
                        total_prepayment = total_prepayment,
                        total_rounded = total_rounded,
                        total_taxed = total_taxed,
                        total_taxes = total_taxes,
                        total_unaffected = total_unaffected,
                        total_value = total_value,
                        generate = generate,
                        total_balance = total_balance,
                        month = month,
                        tasadefault = tasadefault,
                        apply_concurrency = apply_concurrency,
                        quantity_period = quantity_period,
                        enabled_concurrency = enabled_concurrency,
                        paid = paid,
                        type_payment = type_payment,
                        num_cuota = num_cuota,
                        amount = amount,
                        user_id = user_id,
                    )
                    Log.d("PaymentViewModel", "SaleNoteRequest enviado: $SaleNoteRequest")
                    val response = apiService?.SavePayment("Bearer $token", SaleNoteRequest)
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
                //Log.d("PersonFormViewModel", "Código de respuesta: ${response.code()}")
                //onResult(response.isSuccessful)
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
