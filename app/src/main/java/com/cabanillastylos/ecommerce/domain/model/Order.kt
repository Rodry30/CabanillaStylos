package com.cabanillastylos.ecommerce.domain.model

data class Order(
    val id: String = "",
    val userId: String = "", // Optional, if we have auth
    val customer: CustomerInfo = CustomerInfo(),
    val items: List<OrderItem> = emptyList(),
    val shippingMethod: String = "",
    val paymentMethod: String = "",
    val subtotal: Double = 0.0,
    val shippingCost: Double = 0.0,
    val total: Double = 0.0,
    val status: String = "PENDING", // PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED
    val createdAt: Long = System.currentTimeMillis()
)

data class CustomerInfo(
    val name: String = "",
    val lastName: String = "",
    val dni: String = "",
    val ruc: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val district: String = "",
    val province: String = ""
)

data class OrderItem(
    val productId: String = "",
    val productName: String = "",
    val productImage: String = "",
    val quantity: Int = 0,
    val unitPrice: Double = 0.0,
    val totalPrice: Double = 0.0
)
