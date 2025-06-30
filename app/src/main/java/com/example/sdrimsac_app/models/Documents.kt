package com.example.sdrimsac_app.models


data class Documents (
    val customer_name: String,
    val customer_number: String,
    val date_of_issue: String,
    val time_of_issue: String,
    val full_number: String,
    val external_id: String,
    val total: String,
    val total_taxed: String,
    val total_igv: String,
    val user_name: String,
    val paymentType: String = "Efectivo",
    val state_type_description: String,
)