package com.example.sdrimsac_app.models


data class CustomerSearchResponse (
    val success: Boolean,
    val data: CustomersData
)

data class CustomersData(
    val customers: List<Persons>
)

data class Customer(
    val id: Int,
    val description: String,
    val name: String,
    val number: String,
    val identity_document_type_id: String,
    val identity_document_type_code: String?,
    val address: String?,
    val telephone: String?,
    val email: String?,
    val country_id: String?,
    val district_id: String?,
    val selected: Boolean
)