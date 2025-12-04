package com.cabanillastylos.ecommerce.domain.model

data class Category(
    val id: String = "",
    val name: String = "",
    val image: String = "",
    val description: String = "",
    val productCount: Int = 0
)