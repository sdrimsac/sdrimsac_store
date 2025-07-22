package com.example.sdrimsac_app.viewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.ItemPriceRanges
import com.example.sdrimsac_app.models.ItemUnitTypes
import com.example.sdrimsac_app.models.ItemsForm
import com.google.gson.JsonObject
import kotlinx.coroutines.launch

class ItemsSaveViewModel : ViewModel() {

    private var apiService: ApiService? = null
    private var isApiInitialized = false

    fun initializeApiService(fqdn: String) {
        if (!isApiInitialized) {
            apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
            isApiInitialized = true
        }
    }

    fun saveItems(
        token: String,
        account_id: String? = null,
        all_establishment: String? = null,
        area_id: Int,
        attributes: List<JsonObject> = emptyList(),
        brand_id: String = "",
        barcode : String = "",
        calculate_quantity: String = "",
        category_id: String = "",
        color_sizes: List<JsonObject> = emptyList(),
        commercial_treatments: List<JsonObject> = emptyList(),
        commission: Double? = null,
        currency_type_id: String = "PEN",
        date_of_due: String = "",
        description: String = "",
        has_igv: Boolean? = null,
        has_isc: String? = null,
        has_perception: String? = null,
        image: String? = null,
        image_url: String = "",
        init_report: String? = null,
        internal_id: String = "",
        is_manufactured: String = "",
        is_set: String? = null,
        item_code: String? = null,
        item_code_gs1: String? = null,
        item_codes: List<JsonObject> = emptyList(),
        item_price_ranges: List<ItemPriceRanges>,
        item_type_id: String = "",
        item_unit_types: List<ItemUnitTypes>,
        //item_warehouses: List<ItemWarehosues>,
        //warehouse_prices: List<WarehousePrices>,
        location: String = "",
        lot_code: String? = null,
        lots: List<JsonObject> = emptyList(),
        lots_enabled: Boolean = false,
        model: String = "",
        month_day: String? = null,
        name: String? = "",
        origin: String? = null,
        percentage_isc: Double? = null,
        percentage_of_profit: String = "",
        percentage_perception: Double? = null,
        purchase_affectation_igv_type_id: String = "",
        purchase_unit_price: String = "",
        quality: String = "",
        sale_affectation_igv_type_id: String = "",
        sale_unit_price: String = "",
        second_name: String = "",
        series_enabled: String? = null,
        stock: String = 0.toString(),
        stock_min: String = "",
        subject_to_detraction: String? = null,
        suggested_price: Double? = null,
        system_isc_type_id: String? = null,
        temp_path: String? = null,
        unit_type_id: String? = "",
        warehouse_id: String = "",
        delivery_cost : String = "",
        categoria_madera: List<JsonObject> = emptyList(),



        onResult: (Boolean) -> Unit
    ) {
        Log.d("ItemsFormViewModel", "Items creado llamado con: number=$internal_id, name=$description")
        viewModelScope.launch {
            val itemForm = ItemsForm(
                description = description,
                name = name,
                account_id = account_id,
                all_establishment = all_establishment,
                area_id = area_id,
                attributes = attributes,
                brand_id = brand_id,
                barcode = barcode,
                calculate_quantity = calculate_quantity,
                category_id = category_id,
                color_sizes = color_sizes,
                commercial_treatments = commercial_treatments,
                commission = commission,
                currency_type_id = currency_type_id,
                date_of_due = date_of_due,
                has_igv = has_igv,
                has_isc = has_isc,
                has_perception = has_perception,
                image = image,
                image_url = image_url,
                init_report = init_report,
                internal_id = internal_id,
                is_manufactured = is_manufactured,
                is_set = is_set,
                item_code = item_code,
                item_code_gs1 = item_code_gs1,
                item_codes = item_codes,
                item_price_ranges = item_price_ranges,
                item_type_id = item_type_id,
                item_unit_types = item_unit_types,
                location = location,
                lot_code = lot_code,
                lots = lots,
                lots_enabled = lots_enabled,
                model = model,
                month_day = month_day,
                origin = origin,
                percentage_isc = percentage_isc,
                percentage_of_profit = percentage_of_profit,
                percentage_perception = percentage_perception,
                purchase_affectation_igv_type_id = purchase_affectation_igv_type_id,
                purchase_unit_price = purchase_unit_price,
                quality = quality,
                sale_affectation_igv_type_id = sale_affectation_igv_type_id,
                sale_unit_price = sale_unit_price,
                second_name = second_name,
                series_enabled = series_enabled,
                stock = stock,
                stock_min = stock_min,
                subject_to_detraction = subject_to_detraction,
                suggested_price = suggested_price,
                system_isc_type_id = system_isc_type_id,
                temp_path = temp_path,
                unit_type_id = unit_type_id,
                warehouse_id = warehouse_id,
                delivery_cost = delivery_cost,
                categoria_madera = categoria_madera
            )

            //val gson = Gson()
            //val json = gson.toJson(itemForm)
            //Log.d("ItemFormViewModel", "JSON enviado al backend: $json")
            if (token.isNullOrBlank()) {
                Log.e("ItemsFormViewModel", "Error: el token es null o está vacío")
                onResult(false)
                return@launch
            }
            Log.d("ItemFormViewModel", "Token recibido para crear producto: $token")

            Log.d("ItemFormViewModel", "Objeto ItemForm creado: $itemForm")

            //val response = apiService?.SaveItems("Bearer $token", itemForm)
            //if (response == null) {
            //    Log.e("ItemFormViewModel", "Error: respuesta nula")
            //    onResult(false)
            //    return@launch
            //}

            val response = apiService?.SaveItems("Bearer $token", itemForm)
            if (response == null) {
                Log.e("ItemFormViewModel", "Error: respuesta nula")
                onResult(false)
                return@launch
            }

            if (response.isSuccessful) {
                val bodyString = response.body()?.string()
                Log.d("ItemFormViewModel", "Body: $bodyString")
                onResult(true)
            } else {
                Log.e("ItemFormViewModel", "Error body: ${response.errorBody()?.string()}")
                onResult(false)
            }



            //val response: Response<Void>? = apiService?.SaveItems("Bearer $token", itemForm)
            //val response = apiService?.SaveItems("Bearer $token", itemForm)?.execute()
            //val response = apiService?.SaveItems("Bearer $token", itemForm)
            //if (response == null) {
            //    Log.e("ItemFormViewModel", "Error: error al llamar a la API, respuesta nula")
            //    onResult(false)
            //}
            //Log.d("ItemFormViewModel", "Respuesta de la API: ${response?.isSuccessful}")
            //onResult(response?.isSuccessful == true)
        }
    }
}