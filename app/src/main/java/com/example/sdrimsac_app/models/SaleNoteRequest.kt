package com.example.sdrimsac_app.models

data class SaleNoteRequest (

    val promotion_id: Int? = null,
    val boxes: List<PaymentBox>,
    val id: Int? = null,
    val afectar_caja: Boolean,
    val restaurant: Boolean,
    val series_id: Int,
    val generate: Boolean,
    val prefix: String,
    val month: Int,
    val establishment_id: Int,
    val date_of_issue: String,
    val time_of_issue: String,
    val customer_id: Int,
    val currency_type_id: String,
    val purchase_order: String? = null,
    val exchange_rate_sale: Double,
    val advances: Int = 0,
    val total_balance: Double,
    val total_advances: Double,
    val total_prepayment: Double,
    val total_charge: Double,
    val total_discount: Double,
    val total_exportation: Double,
    val total_free: Double,
    val total_taxed: Double,
    val total_unaffected: Double,
    val total_exonerated: Double,
    val total_igv: Double,
    val total_base_isc: Double,
    val total_isc: Double,
    val total_base_other_taxes: Double,
    val total_other_taxes: Double,
    val total_taxes: Double,
    val total_value: Double,
    val total: Double,
    val total_rounded: Double,
    val total_payment: Double,
    val tasadefault: Double,
    val operation_type_id: String? = null,
    val items: List<SaleItem>,
    val charges: List<Any> = emptyList(),
    val discounts: List<Any> = emptyList(),
    val attributes: List<Any> = emptyList(),
    val guides: List<Any> = emptyList(),
    val payments: List<Any> = emptyList(),
    val additional_information: String? = null,
    val actions: Actions,
    val apply_concurrency: Boolean,
    val type_period: String? = null,
    val quantity_period: Int,
    val automatic_date_of_issue: String? = null,
    val enabled_concurrency: Boolean,
    val license_plate: String? = null,
    val paid: Boolean,
    val user_id: Int,
    val observation: String? = null,
    val difference: Double,
    val type_payment: String,
    val num_cuota: Int,
    val amount: Double,
    val method_pay: String
)

data class PaymentBox(
    val id: Int? = null,
    val document_id: Int? = null,
    val date_of_payment: String,
    val method: String,
    val reference: String? = null,
    val cash_id: Int? = 2,
    val amount: Double,
    val payment: Double
)

data class Actions(
    val format_pdf: String = "A4"
)


data class SaleItem(
    val item_id: Int,
    val item: ItemInfo,
    val currency_type_id: String,
    val quantity: Double,
    val unit_value: Double,
    val affectation_igv_type_id: String,
    val affectation_igv_type: AffectationIgvType,
    val total_base_igv: Double,
    val percentage_igv: Double,
    val total_igv: Double,
    val system_isc_type_id: String? = null,
    val total_base_isc: Double,
    val percentage_isc: Double,
    val total_isc: Double,
    val total_base_other_taxes: Double,
    val percentage_other_taxes: Double,
    val total_other_taxes: Double,
    val total_plastic_bag_taxes: Double,
    val total_taxes: Double,
    val price_type_id: String,
    val unit_price: Double,
    val input_unit_price_value: Double,
    val total_value: Double,
    val total_discount: Double,
    val total_charge: Double,
    val total: Double,
    val attributes: List<Any>,
    val charges: List<Any>,
    val discounts: List<Any>,
    val warehouse_id: Int,
    val name_product_pdf: String? = null,
    val record_id: String? = null,
    val total_value_without_rounding: Double,
    val total_base_igv_without_rounding: Double,
    val total_igv_without_rounding: Double,
    val total_taxes_without_rounding: Double,
    val total_without_rounding: Double,
    val purchase_unit_price: String,
    val purchase_has_igv: Boolean,
    val data_item_lot_group: Any? = null,
    val IdLoteSelected: Any? = null
)

data class ItemInfo(
    val max_quantity: Double?,
    val max_quantity_description: String?,
    val id: Int,
    val full_description: String,
    val brand: String?,
    val category: String,
    val stock: String,
    val internal_id: String,
    val description: String,
    val currency_type_id: String,
    val currency_type_symbol: String,
    val sale_unit_price: Double,
    val purchase_unit_price: String,
    val unit_type_id: String,
    val sale_affectation_igv_type_id: String,
    val purchase_affectation_igv_type_id: String,
    val calculate_quantity: Boolean,
    val has_igv: Boolean,
    val is_set: Boolean,
    val is_stock: String,
    val amount_plastic_bag_taxes: String,
    val item_unit_types: List<Any>,
    val warehouses: List<WarehouseStock>,
    val attributes: List<Any>,
    val lots_group: List<Any>,
    val lots: List<Any>,
    val lots_enabled: Boolean,
    val series_enabled: Boolean,
    val origin: String?,
    val unit_price: Double,
    val presentation: Any
)

data class WarehouseStock(
    val warehouse_description: String,
    val stock: String,
    val warehouse_id: Int,
    val checked: Boolean
)

data class AffectationIgvType(
    val id: String,
    val active: Int,
    val exportation: Int,
    val free: Int,
    val description: String
)





