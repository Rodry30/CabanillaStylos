package com.cabanillastylos.ecommerce.data.repository

import com.cabanillastylos.ecommerce.domain.model.Category
import com.cabanillastylos.ecommerce.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val categoriesCollection = firestore.collection(Constants.CATEGORIES_COLLECTION)

    suspend fun getAllCategories(): List<Category> = try {
        val snapshot = categoriesCollection
            .orderBy("name")
            .get()
            .await()
        snapshot.toObjects(Category::class.java)
    } catch (e: Exception) {
        emptyList()
    }

    suspend fun getCategoryById(categoryId: String): Category? = try {
        val snapshot = categoriesCollection
            .document(categoryId)
            .get()
            .await()
        snapshot.toObject(Category::class.java)
    } catch (e: Exception) {
        null
    }
}
