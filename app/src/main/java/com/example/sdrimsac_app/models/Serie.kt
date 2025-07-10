package com.example.sdrimsac_app.models

data class Serie(
    val id: Int,
    val establishment_id: Int,
    val document_type_id: String,
    val number: String,
    val contingency: Int,
    val created_at: String?,
    val updated_at: String?
)