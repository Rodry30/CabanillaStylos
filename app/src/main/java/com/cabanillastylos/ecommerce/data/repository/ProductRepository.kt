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
        android.util.Log.d("ProductRepository", "Fetching ALL products...")
        val snapshot = productsCollection
            .get()
            .await()

        android.util.Log.d("ProductRepository", "Total documents found in DB: ${snapshot.documents.size}")

        snapshot.documents.mapNotNull { document ->
            try {
                val product = document.toObject(Product::class.java)?.copy(
                    id = document.id
                )
                if (product == null) {
                    android.util.Log.e("ProductRepository", "Failed to parse document: ${document.id}")
                } else {
                    android.util.Log.d("ProductRepository", "Loaded: ${product.name} (Featured: ${product.isFeatured}, Category: ${product.category})")
                }
                product
            } catch (e: Exception) {
                android.util.Log.e("ProductRepository", "Error parsing document ${document.id}", e)
                null
            }
        }
    } catch (e: Exception) {
        android.util.Log.e("ProductRepository", "Error loading all products", e)
        emptyList()
    }

    suspend fun getProductsByCategory(categoryId: String): List<Product> = try {
        android.util.Log.d("ProductRepository", "Fetching products for category: $categoryId")

        val snapshot = productsCollection
            .whereEqualTo("category", categoryId)
            .get()
            .await()

        android.util.Log.d("ProductRepository", "Found ${snapshot.documents.size} products for category $categoryId")

        val products = snapshot.documents.mapNotNull { document ->
            try {
                document.toObject(Product::class.java)?.copy(
                    id = document.id
                )
            } catch (e: Exception) {
                android.util.Log.e("ProductRepository", "Error parsing product in category", e)
                null
            }
        }

        android.util.Log.d("ProductRepository", "Mapped ${products.size} products")
        products
    } catch (e: Exception) {
        android.util.Log.e("ProductRepository", "Error loading products for category $categoryId", e)
        emptyList()
    }

    suspend fun getFeaturedProducts(): List<Product> = try {
        android.util.Log.d("ProductRepository", "Fetching featured products...")
        val snapshot = productsCollection
            .whereEqualTo("isFeatured", true)
            .limit(10)
            .get()
            .await()

        android.util.Log.d("ProductRepository", "Featured documents found: ${snapshot.documents.size}")

        snapshot.documents.mapNotNull { document ->
            try {
                val product = document.toObject(Product::class.java)?.copy(
                    id = document.id
                )
                if (product == null) android.util.Log.e("ProductRepository", "Failed to parse featured product: ${document.id}")
                product
            } catch (e: Exception) {
                android.util.Log.e("ProductRepository", "Error parsing featured product ${document.id}", e)
                null
            }
        }
    } catch (e: Exception) {
        android.util.Log.e("ProductRepository", "Error loading featured products", e)
        emptyList()
    }

    suspend fun searchProducts(query: String): List<Product> = try {
        android.util.Log.d("ProductRepository", "Searching for: $query")

        // Firestore no soporta búsquedas parciales ('contains') nativamente.
        // Estrategia: Obtener productos y filtrar localmente (eficiente para catálogos < 1000 items)
        val snapshot = productsCollection
            .get()
            .await()

        val allProducts = snapshot.documents.mapNotNull { document ->
            document.toObject(Product::class.java)?.copy(
                id = document.id
            )
        }

        // Filtrado flexible: busca la query dentro del nombre o descripción, ignorando mayúsculas
        val normalizedQuery = query.trim().lowercase()

        val filteredList = allProducts.filter { product ->
            val name = product.name.lowercase()
            val description = product.description.lowercase()

            name.contains(normalizedQuery) || description.contains(normalizedQuery)
        }

        android.util.Log.d("ProductRepository", "Found ${filteredList.size} matches for '$query'")
        filteredList
    } catch (e: Exception) {
        android.util.Log.e("ProductRepository", "Error searching products", e)
        emptyList()
    }

    suspend fun getProductById(productId: String): Product? = try {
        val snapshot = productsCollection
            .document(productId)
            .get()
            .await()

        snapshot.toObject(Product::class.java)?.copy(
            id = snapshot.id
        )
    } catch (e: Exception) {
        android.util.Log.e("ProductRepository", "Error loading product $productId", e)
        null
    }
}