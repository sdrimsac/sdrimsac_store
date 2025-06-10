package com.example.sdrimsac_app.interfaces

import android.content.Context


object ApiServiceProvider {
    fun getApi(context: Context): ApiService {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val fqdn = prefs.getString("fqdn", null) ?: "sdrimsac.xyz"
        return DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
    }
}