package com.example.sdrimsac_app.interfaces

import com.example.sdrimsac_app.models.BanksForm
import com.example.sdrimsac_app.models.BanksResponse
import com.example.sdrimsac_app.models.BrandForm
import com.example.sdrimsac_app.models.BrandFormEdit
import com.example.sdrimsac_app.models.BrandsResponse
import com.example.sdrimsac_app.models.CategoriesResponse
import com.example.sdrimsac_app.models.CategoryForm
import com.example.sdrimsac_app.models.ConfigurationsResponse
import com.example.sdrimsac_app.models.CustomerSearchResponse
import com.example.sdrimsac_app.models.CompaniesResponse
import com.example.sdrimsac_app.models.CustomersResponse
import com.example.sdrimsac_app.models.DispatchesResponse
import com.example.sdrimsac_app.models.DocumentResponse
import com.example.sdrimsac_app.models.EditBanksResponse
import com.example.sdrimsac_app.models.EditCategoryResponse
import com.example.sdrimsac_app.models.EditCustomersResponse
import com.example.sdrimsac_app.models.Hostnames
import com.example.sdrimsac_app.models.ItemSearchResponse
import com.example.sdrimsac_app.models.Items
import com.example.sdrimsac_app.models.ItemsResponse
import com.example.sdrimsac_app.models.ItemsTables
import com.example.sdrimsac_app.models.ItemsForm
import com.example.sdrimsac_app.models.LastNumberDocumentsRequest
import com.example.sdrimsac_app.models.PersonTables
import com.google.gson.JsonObject
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.GET
import retrofit2.Response
import retrofit2.http.Header
import retrofit2.http.Query
import retrofit2.http.Path
import retrofit2.http.Headers
import com.example.sdrimsac_app.models.PersonForm
import com.example.sdrimsac_app.models.PurchaseResponse
import com.example.sdrimsac_app.models.QotationsResponse
import com.example.sdrimsac_app.models.QuotationRequest
import com.example.sdrimsac_app.models.ResponseItemsTables
import com.example.sdrimsac_app.models.SaleDocumentRequest
import com.example.sdrimsac_app.models.SaleNoteRequest
import com.example.sdrimsac_app.models.SaleNoteResponse
import com.example.sdrimsac_app.models.SeriesResponse
import com.example.sdrimsac_app.models.UnitForm
import com.example.sdrimsac_app.models.UnitResponse
import okhttp3.ResponseBody

interface ApiService {

    @GET("getVerificateDominan")
    suspend fun verificarSubdominio(@Query("fqdn") fqdn: String): Response<Hostnames>

    @POST("login-app")
    suspend fun login(@Body body: Map<String, String>): Response<Map<String, Any>>

    @GET("persons/{type}/records")
    suspend fun getCustomers(
        @Header("Authorization") token: String,
        @Path("type") type: String,
    ): Response<CustomersResponse>

    @GET("persons/{type}/recordsMobile")
    suspend fun getCustomerss(
        @Header("Authorization") token: String,
        @Path("type") type: String,
        @Query("page") page: Int,
        @Query("value") value: String,
    ): Response<CustomersResponse>

    @GET("persons/record/{person}")
    suspend fun getPersonEdit(@Header("Authorization") token: String, @Path("person") person: String): Response<EditCustomersResponse>

    // para obtener datos de pais departemento y provincia
    @GET("persons/tablesMobile")
    suspend fun getTables(@Header("Authorization") token: String): Response<PersonTables>

    // para obtener datos de dni y ruc
    @GET("service/{type}/{number}")
    suspend fun searchDocument(@Header("Authorization") token: String, @Path("type") type: String, @Path("number") number: String): Response<JsonObject>

    // para registrar un nuevo cliente
    @POST("persons")
    suspend fun SavePerson(@Header("Authorization") token: String, @Body person: PersonForm): Response<Void>

    @GET("categories/records")
    suspend fun getCategories(@Header("Authorization") token: String): Response<CategoriesResponse>

    @POST("categories")
    suspend fun SaveCategory(@Header("Authorization") token: String, @Body category: CategoryForm): Response<Void>

    @GET("categories/record/{category}")
    suspend fun getCategoryEdit(@Header("Authorization") token: String, @Path("category") category: String): Response<EditCategoryResponse>

    @GET("brands/records")
    suspend fun getBrands(@Header("Authorization") token: String): Response<BrandsResponse>

    @POST("brands")
    suspend fun SaveBrand(@Header("Authorization") token: String, @Body brand: BrandForm): Response<Void>

    @GET("brands/record/{brand}")
    suspend fun getBrandEdit(@Header("Authorization") token: String, @Path("brand") brand: String): Response<BrandFormEdit>

    @GET("unit_types/records")
    suspend fun getUnitTypes(@Header("Authorization") token: String): Response<UnitResponse>

    @POST("unit_types")
    suspend fun SaveUnitType(@Header("Authorization") token: String, @Body unitType: UnitForm): Response<Void>

    // para obtener los items
    //@GET("items/recordsMobile")
    //suspend fun getItems(@Header("Authorization") token: String): Response<ItemsResponse>

    @GET("items/recordsMobile")
    suspend fun getItems(
        @Header("Authorization") token: String,
        @Query("page") page: Int,
        @Query("value") value: String,
    ): Response<ItemsResponse>


    @GET("items/tables")
    suspend fun getItemTables(@Header("Authorization") token: String): Response<ItemsTables>

    @GET("configurations")
    suspend fun getConfiguration(@Header("Authorization") token: String): Response<ConfigurationsResponse>

    @Headers("Accept: application/json")
    @POST("items") suspend fun SaveItems(@Header("Authorization") token: String, @Body item: ItemsForm): Response<ResponseBody>

    @GET("documents/records")
    suspend fun getDocumentss(
        @Header("Authorization") token: String,
        @Query("page") page: Int,
        @Query("state_type_id") stateTypeId: String? = null,
        @Query("number") number: String? = null
    ): Response<DocumentResponse>

    @GET("quotations/recordsMobile")
    suspend fun getQotations(@Header("Authorization") token: String): Response<QotationsResponse>

    @GET("quotations/recordsMobile")
    suspend fun getQotationss(
        @Header("Authorization") token: String,
        @Query("page") page: Int,
        @Query("value") value: String? = null
    ): Response<QotationsResponse>

    @GET("sale-notes/recordsMobile")
    suspend fun getSaleNotess(
        @Header("Authorization") token: String,
        @Query("page") page: Int,
        @Query("state_type_id") stateTypeId: String? = null,
        @Query("number") number: String? = null
    ): Response<SaleNoteResponse>

    @GET("dispatches/records")
    suspend fun getDispatches(@Header("Authorization") token: String): Response<DispatchesResponse>

    @GET("dispatches/records")
    suspend fun getDispatchess(
        @Header("Authorization") token: String,
        @Query("page") page: Int,
        @Query("number") number: String? = null
    ): Response<DispatchesResponse>

    @GET("purchases/recordsMobile")
    suspend fun getPurchases(@Header("Authorization") token: String): Response<PurchaseResponse>

    @GET("caja/pos/series")
    suspend fun getSeries(@Header("Authorization") token: String): Response<SeriesResponse>

    @GET("banks/records")
    suspend fun getBanks(@Header("Authorization") token: String): Response<BanksResponse>

    @POST("banks")
    suspend fun SaveBanks(@Header("Authorization") token: String, @Body bank: BanksForm): Response<Void>

    @GET("banks/record/{bank}")
    suspend fun getBanksEdit(@Header("Authorization") token: String, @Path("bank") banks: String): Response<EditBanksResponse>

    @GET("companies/record")
    suspend fun getCompany(@Header("Authorization") token: String): Response<CompaniesResponse>

    @POST("caja/worker/pos/last_number_documents")
    suspend fun getLastNumberDocuments(@Header("Authorization") token: String, @Body body: LastNumberDocumentsRequest): Response<JsonObject>

    @Headers("Accept: application/json")
    @POST("sale-note")
    suspend fun SavePayment(@Header("Authorization") token: String, @Body SaleNote: SaleNoteRequest): Response<ResponseBody>

    @Headers("Accept: application/json")
    @POST("documents")
    suspend fun SaveDocument(@Header("Authorization") token: String, @Body SaleDocument: SaleDocumentRequest): Response<ResponseBody>

    @GET("document/tables")
    suspend fun getDocumentTables(@Header("Authorization") token: String): Response<ResponseItemsTables>


    @GET("downloads/{model}/{type}/{external_id}/{format}")
    suspend fun downloadFile(
        @Header("Authorization") token: String,
        @Path("model") model: String,
        @Path("type") type: String,
        @Path("external_id") externalId: String,
        @Path("format") format: String
    ): Response<ResponseBody>

    @GET("quotations/download/{external_id}/{format}")
    suspend fun downloadFileQo(
        @Header("Authorization") token: String,
        @Path("external_id") externalId: String,
        @Path("format") format: String
    ): Response<ResponseBody>

    @GET("sale-note/print/{external_id}/{format}")
    suspend fun downloadFileSN(
        @Header("Authorization") token: String,
        @Path("external_id") externalId: String,
        @Path("format") format: String
    ): Response<ResponseBody>

    @GET("document/search-customers")
    suspend fun searchCustomers(
        @Header("Authorization") token: String,
        @Query("input") input: String
    ): Response<CustomerSearchResponse>


    @GET("document/search-items")
    suspend fun searchItems(
        @Header("Authorization") token: String,
        @Query("input") input: String
    ): Response<ItemSearchResponse>


    @Headers("Accept: application/json")
    @POST("quotations")
    suspend fun SaveQotations(@Header("Authorization") token: String, @Body Qotations: QuotationRequest): Response<ResponseBody>
}
