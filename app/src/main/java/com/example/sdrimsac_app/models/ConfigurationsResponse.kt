package com.example.sdrimsac_app.models


data class ConfigurationsResponse(
    val configurations: Configurations
)

data class Configurations(
    val id: Int,
    val send_auto: Int,
    val formats: String?,
    val cron: Int,
    val rates: String?,
    val stock: Int,
    val edit_price_sales: Int,
    val search_type: Int,
    val sunat_alternate_server: Int,
    val limit_documents: Int,
    val enable_whatsapp: Int,
    val phone_whatsapp: String?,
    val quotation: Boolean,
    val show_stock_cash: Boolean,
    val sales_stock: Boolean,
    val plan: Plan?,
    val visual: Visual?,
    val config_etiquetas: List<EtiquetaConfig>?
)

data class Plan(
    val id: Int,
    val name: String,
    val locked: Int,
    val pricing: Int,
    val sales_unlimited: Boolean,
    val plan_documents: Map<String, Int>
)

data class Visual(
    val bg: String,
    val header: String,
    val navbar: String,
    val sidebars: String,
    val sidebar_theme: String
)

data class EtiquetaConfig(
    val density: Int,
    val margins: Margins,
    val QSticker: Int,
    val modelType: Int,
    val paperType: Int,
    val orientation: String,
    val scaleContent: Boolean
)

data class Margins(
    val top: Int,
    val left: Int,
    val right: Int,
    val bottom: Int
)