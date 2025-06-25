package com.example.sdrimsac_app.models

data class SuplierForm (
    val id: Int,
    val name: String,
    val number: String,
    val address: String,
    val country_id: String,
    val department_id: String,
    val province_id: String,
    val district_id: String,
    val identity_document_type_id: String,
    val type: String
)

