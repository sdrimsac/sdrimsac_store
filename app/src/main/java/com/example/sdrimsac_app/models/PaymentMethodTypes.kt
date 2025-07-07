package com.example.sdrimsac_app.models

data class PaymentMethodTypes (
    val active: Boolean,
    val charge: String,
    val description: String,
    val has_card: Boolean,
    val id: String,
    val number_days: Int,
)