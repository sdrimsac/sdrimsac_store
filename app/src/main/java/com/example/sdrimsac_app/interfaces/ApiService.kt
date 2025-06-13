package com.example.sdrimsac_app.interfaces


import com.example.sdrimsac_app.models.CustomersResponse
import com.example.sdrimsac_app.models.DniResponse
import com.example.sdrimsac_app.models.Hostnames
import com.example.sdrimsac_app.models.PersonTables
import com.example.sdrimsac_app.models.RucResponse
import com.google.gson.JsonObject
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.GET
import retrofit2.Response
import retrofit2.http.Header
import retrofit2.http.Query
import retrofit2.http.Path
import com.example.sdrimsac_app.models.PersonForm

interface ApiService {

    @GET("getVerificateDominan")
    suspend fun verificarSubdominio(@Query("fqdn") fqdn: String): Response<Hostnames>

    @POST("login-app")
    suspend fun login(@Body body: Map<String, String>): Response<Map<String, Any>>

    @GET("persons/customers/records")
    suspend fun getCustomers(@Header("Authorization") token: String): Response<CustomersResponse>

    @GET("persons/tablesMobile")
    suspend fun getTables(@Header("Authorization") token: String): Response<PersonTables>


    @GET("service/{type}/{number}")
    suspend fun searchDocument(@Header("Authorization") token: String, @Path("type") type: String, @Path("number") number: String): Response<JsonObject>


    @POST("persons")
    suspend fun SavePerson(@Header("Authorization") token: String, @Body person: PersonForm): Response<Void>



}
