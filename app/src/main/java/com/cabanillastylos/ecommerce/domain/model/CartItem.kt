package com.cabanillastylos.ecommerce.domain.model

data class CartItem(
    val product: Product,
    var quantity: Int = 1
)
