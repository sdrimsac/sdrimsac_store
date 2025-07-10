package com.example.sdrimsac_app.models


data class Purchases (
    val supplier_name: String,
    val supplier_number: String,
    val date_of_issue: String,
    val time_of_issue: String,
    val number: String,
    val external_id: String,
    val number_full: String,
    val total_taxed: String,
    val total_igv: String,
    val user_name: String,
    val state_type_payment_description: String,
    val total : String,
)