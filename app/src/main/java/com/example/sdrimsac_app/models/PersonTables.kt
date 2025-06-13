package com.example.sdrimsac_app.models

data class PersonTables (
    val countries: List<Country>,
    val departments: List<Department>,
    val provinces: List<Province>,
    val districts: List<District>,
    val identity_document_types: List<IdentityDocumentType>,
)
data class Country(
    val id: String,
    val description: String
)

data class Department(
    val id: String,
    val description: String
) {
    override fun toString(): String = description
}
data class Province(
    val id: String,
    val description: String,
    val department_id: String
) {
    override fun toString(): String = description
}
data class District(
    val id: String,
    val description: String,
    val province_id: String
)
{
    override fun toString(): String = description
}
data class IdentityDocumentType(
    val id: String,
    val description: String
)
