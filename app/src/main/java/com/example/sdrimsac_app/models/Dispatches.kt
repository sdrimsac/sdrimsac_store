package com.example.sdrimsac_app.models


data class Dispatches (
    val customer_name: String,
    val customer_number: String,
    val date_of_issue: String,
    val number: String,
    val external_id: String,
    val user_name: String,
    val date_of_shipping: String,
    val state_type_description: String,
    val created_at: String,
)