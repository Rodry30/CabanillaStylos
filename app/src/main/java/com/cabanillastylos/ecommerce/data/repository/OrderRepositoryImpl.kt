package com.cabanillastylos.ecommerce.data.repository

import com.cabanillastylos.ecommerce.domain.model.Order
import com.cabanillastylos.ecommerce.domain.repository.OrderRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class OrderRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : OrderRepository {

    override suspend fun createOrder(order: Order): Result<String> {
        return try {
            val documentRef = firestore.collection("orders").document()
            val orderWithId = order.copy(id = documentRef.id)
            documentRef.set(orderWithId).await()
            Result.success(documentRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
