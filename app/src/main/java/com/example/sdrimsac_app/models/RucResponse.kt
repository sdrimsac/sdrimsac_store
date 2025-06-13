package com.example.sdrimsac_app.models

import com.google.gson.JsonObject

data class RucResponse (
    val success: Boolean,
    val message: String,
    val data: JsonObject?

)
/*data class DniData (
    val direccion: String?,
    val direccion_completa: String?,
    val ruc: String?,
    val nombre_o_razon_social: String?,
    val estado: String?,
    val condicion: String?,
    val departamento: String?,
    val provincia: String?,
    val distrito: String?,
    val ubigeo_sunat: String?,
    val ubigeo: List<String>?,
    val es_agente_de_retencion: String?,
    val es_agente_de_percepcion: String?,
    val es_agente_de_percepcion_combustible: String?,
    val es_buen_contribuyente: String?
)*/

/*data class RucData(
   val numero: String,
    val nombre_completo: String,
    val nombres: String,
    val apellido_paterno: String,
    val apellido_materno: String,
    val codigo_verificacion: Int,
    val fecha_nacimiento: String,
    val sexo: String,
    val estado_civil: String,
    val departamento: String,
    val provincia: String,
    val distrito: String,
    val direccion: String,
    val direccion_completa: String,
    val ubigeo_reniec: String,
    val ubigeo_sunat: String,
    val ubigeo: List<String>
)*/
