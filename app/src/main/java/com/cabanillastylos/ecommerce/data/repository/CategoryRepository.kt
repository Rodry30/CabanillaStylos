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
        android.util.Log.d("CategoryRepository", "Fetching categories from Firestore...")
        
        // Removido orderBy para evitar problemas de índice
        val snapshot = categoriesCollection
            .get()
            .await()
        
        android.util.Log.d("CategoryRepository", "Snapshot received. Document count: ${snapshot.documents.size}")
        
        // Mapear manualmente el ID del documento a cada categoría
        val categories = snapshot.documents.mapNotNull { document ->
            android.util.Log.d("CategoryRepository", "Processing document: ${document.id}")
            android.util.Log.d("CategoryRepository", "Document data: ${document.data}")
            
            val category = document.toObject(Category::class.java)?.copy(
                id = document.id
            )
            
            // Fallback si el nombre está vacío
            val finalCategory = if (category != null && category.name.isEmpty()) {
                category.copy(name = document.id.replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() })
            } else {
                category
            }
            
            if (finalCategory != null) {
                android.util.Log.d("CategoryRepository", "Mapped category: ${finalCategory.name} (${finalCategory.id})")
            } else {
                android.util.Log.w("CategoryRepository", "Failed to map document ${document.id}")
            }
            
            finalCategory
        }
        
        android.util.Log.d("CategoryRepository", "Total categories mapped: ${categories.size}")
        categories
    } catch (e: Exception) {
        android.util.Log.e("CategoryRepository", "Error loading categories", e)
        emptyList()
    }

    suspend fun getCategoryById(categoryId: String): Category? = try {
        val snapshot = categoriesCollection
            .document(categoryId)
            .get()
            .await()
        
        // Mapear manualmente el ID del documento
        snapshot.toObject(Category::class.java)?.copy(
            id = snapshot.id
        )
    } catch (e: Exception) {
        android.util.Log.e("CategoryRepository", "Error loading category $categoryId", e)
        null
    }
}
