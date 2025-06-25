package com.example.sdrimsac_app.models

data class Foods (
    val weight: String,
    val color_size: List<ColorSize>,
    val id: Int,
    val description: String,
    val code: String,
    val category: Category,
    val image: String,
    val stock: String,
    val item: FoodsItem,
    val price: Double,
    val area_id: Double,
    val active: Boolean,
    val types: List<Types>,
    val series: List<Series>,
    val second_name: String,
    val currency_type: String,
    val currency: String,
    val item_codes: List<ItemCode>,
    val item_price_ranges: List<ItemPriceRange>
)

data class ItemPriceRange(
    val id: Int,
    val description: String
)

data class ItemCode(
    val id: Int,
    val description: String
)

data class Series(
    val id: Int,
    val description: String
)

data class Types(
    val id: Int,
    val description: String,
    val unit_type_id: String,
    val quantity_unit: String,
    val price1: String,
    val price2: String,
    val price3: String,
    val price_default: Int,
    val warehouse_id: Int,
    val total: String,
    val has_promotion: Boolean,
    val qty_min: String,
    val qty_max: String,
    val qty_free: String,
    val unique_code: String,
    val unit_type: UnitType,
    val item_unit_type_price_ranges: List<ItemUnitTypePriceRange>
)

data class ItemUnitTypePriceRange(
    val id: Int,
    val description: String
)

data class ColorSize (
   val  id: Int,
    val description: String

)
data class FoodsItem (
    val id: Int,
    val name: String,
    val second_name: String,
    val description: String,
    val item_type_id: String,
    val internal_id: String,
    val barcode: String,
    val barcode_type: String,
    val item_code: String,
    val date_of_due: String,
    val account_id: String,
    val item_code_gs1: String,
    val unit_type_id: String,
    val currency_type_id: String,
    val sale_unit_price: String,
    val has_igv: Double,
    val purchase_unit_price: String,
    val has_isc: Double,
    val commission_amount: String,
    val commission_type: String,
    val amount_plastic_bag_taxes: String,
    val system_isc_type_id: String,
    val percentage_isc: String,
    val suggested_price: String,
    val sale_affectation_igv_type_id: String,
    val purchase_affectation_igv_type_id: String,
    val calculate_quantity: Double,
    val sale_unit_price_set: String,
    val is_set: Double,
    val is_manufactured: Double,
    val category_id: Int,
    val brand_id: Int,
    val image: String,
    val image_medium: String,
    val image_small: String,
    val is_stock: String,
    val stock: String,
    val stock_min: String,
    val lot_code: String,
    val lots_enabled: Boolean,
    val series_enabled: Boolean,
    val percentage_of_profit: String,
    val has_perception: Double,
    val percentage_perception: String,
    val attributes: List<Attribute>,
    val active: Boolean,
    val location: String,
    val created_at: String,
    val updated_at: String,
    val warehouse_id: Int,
    val status: Boolean,
    val apply_store: Double,
    val max_quantity: String,
    val max_quantity_description: String,
    val has_orden_compra: Int,
    val is_promotion: Double,
    val promotion_count: Int,
    val delivery_cost: String,
    val has_commercial_treatment: Boolean,
    val has_color_size: Boolean,
    val subject_to_detraction: Boolean,
    val weight: String,
    val model: String,
    val quality: String,
    val origin: String,
    val points_value: String,
    val has_warranty: Boolean,
    val month_day: String,
    val init_report: Boolean,
    val commission: String,
    val item_warehouse_prices: List<ItemWarehousePrice>,
    val item_type: ItemType,
    val unit_type: UnitType,
    val currency_type: CurrencyType,
    val warehouses: List<Warehouses>,
    val item_unit_types: List<ItemUnitTypes>,
    val category: Category,
    val lots_group: List<LotsGroup>,
    val brand: Brand,
    val color_size: List<ColorSize>,
    val categoria_madera: List<CategoriaMadera>,
    val item_codes: List<ItemCodes>,
    val item_price_ranges: List<ItemPriceRanges>
)

data class Attribute (
    val id: Int,
    val description: String,
)

data class ItemWarehousePrice (
    val id: Int,
    val item_id: Int,
    val warehouse_id: Int,
    val price: Double,
)

data class ItemType(
    val id: Int,
    val description: String,
)

data class UnitType(
    val id: String,
    val active: Boolean,
    val symbol: String,
    val description: String,
    val created_at: String,
    val updated_at: String
)

data class CurrencyType(
    val id: String,
    val active: Boolean,
    val symbol: String,
    val description: String
)

data class Warehouses (
    val id: Int,
    val item_id: Int,
    val warehouse_id: Int,
    val stock: String,
    val created_at: String,
    val updated_at: String,
    val active: Boolean,
    val warehouse: Warehouse
)

data class LotsGroup(
    val id: Int,
    val description: String
)

data class CategoriaMadera(
    val id: Int,
    val description: String
)

data class ItemCodes(
    val id: Int,
    val description: String
)