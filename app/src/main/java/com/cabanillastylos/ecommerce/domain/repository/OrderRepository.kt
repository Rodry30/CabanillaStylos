package com.cabanillastylos.ecommerce.domain.repository

import com.cabanillastylos.ecommerce.domain.model.Order

interface OrderRepository {
    suspend fun createOrder(order: Order): Result<String>
}
