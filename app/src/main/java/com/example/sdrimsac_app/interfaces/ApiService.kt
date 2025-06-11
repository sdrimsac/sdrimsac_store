package com.example.sdrimsac_app.interfaces


import com.example.sdrimsac_app.models.CustomersResponse
import com.example.sdrimsac_app.models.Hostnames
import com.example.sdrimsac_app.models.Persons
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.GET
import retrofit2.Response
import retrofit2.http.Header
import retrofit2.http.Query

interface ApiService {

    @GET("getVerificateDominan")
    suspend fun verificarSubdominio(@Query("fqdn") fqdn: String): Response<Hostnames>

    @POST("login-app")
    suspend fun login(@Body body: Map<String, String>): Response<Map<String, Any>>

    @GET("persons/customers/records")
    suspend fun getCustomers(@Header("Authorization") token: String): Response<CustomersResponse>


}
