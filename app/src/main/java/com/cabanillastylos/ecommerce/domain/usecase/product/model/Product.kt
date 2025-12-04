package com.cabanillastylos.ecommerce.domain.model

data class Product(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val category: String = "",
    val basePrice: Double = 0.0,
    val images: List<String> = emptyList(),
    val stock: Int = 0,
    val customizable: Boolean = false,
    val rating: Float = 0f,
    val reviewCount: Int = 0,
    val isFeatured: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)