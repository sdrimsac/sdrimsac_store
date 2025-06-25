package com.example.sdrimsac_app.models

data class PersonFormEdit (
    val id: Int? = null, // Agregar ID si no lo tienes
    val name: String? = null,
    val number: String? = null,
    val address: String? = null,
    val country_id: String? = null,
    val department_id: String? = null,
    val province_id: String? = null,
    val district_id: String? = null,
    val identity_document_type_id: String? = null,
    val type: String? = null
)