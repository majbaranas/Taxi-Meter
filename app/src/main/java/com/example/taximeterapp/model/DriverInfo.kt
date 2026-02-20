package com.example.taximeterapp.model

data class DriverInfo(
    val name: String,
    val surname: String,
    val age: Int,
    val licenseType: String,
    val id: String
) {
    fun toQRString(): String {
        return """
            Driver Information:
            Name: $name $surname
            Age: $age
            License: $licenseType
            ID: $id
        """.trimIndent()
    }
}