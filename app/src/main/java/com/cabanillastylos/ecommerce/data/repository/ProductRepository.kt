package com.cabanillastylos.ecommerce.data.repository

import com.cabanillastylos.ecommerce.domain.model.Product
import com.cabanillastylos.ecommerce.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val productsCollection = firestore.collection(Constants.PRODUCTS_COLLECTION)

    suspend fun getAllProducts(): List<Product> = try {
        val snapshot = productsCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()
        snapshot.toObjects(Product::class.java)
    } catch (e: Exception) {
        emptyList()
    }

    suspend fun getProductsByCategory(categoryId: String): List<Product> = try {
        val snapshot = productsCollection
            .whereEqualTo("category", categoryId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()
        snapshot.toObjects(Product::class.java)
    } catch (e: Exception) {
        emptyList()
    }

    suspend fun getFeaturedProducts(): List<Product> = try {
        val snapshot = productsCollection
            .whereEqualTo("isFeatured", true)
            .limit(10)
            .get()
            .await()
        snapshot.toObjects(Product::class.java)
    } catch (e: Exception) {
        emptyList()
    }

    suspend fun searchProducts(query: String): List<Product> = try {
        val snapshot = productsCollection
            .orderBy("name")
            .startAt(query)
            .endAt(query + "\uf8ff")
            .get()
            .await()
        snapshot.toObjects(Product::class.java)
    } catch (e: Exception) {
        emptyList()
    }

    suspend fun getProductById(productId: String): Product? = try {
        val snapshot = productsCollection
            .document(productId)
            .get()
            .await()
        snapshot.toObject(Product::class.java)
    } catch (e: Exception) {
        null
    }
}