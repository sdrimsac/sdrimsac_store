package com.example.sdrimsac_app.models

data class BankAccounts (
    val id: Int,
    val bank_description: String,
    val balance: Double,
    val currency_type_description: String,
    val number: String,
    val user_name: String,
)