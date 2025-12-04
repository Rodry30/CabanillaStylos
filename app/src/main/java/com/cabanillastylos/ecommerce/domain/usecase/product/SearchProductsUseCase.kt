package com.cabanillastylos.ecommerce.domain.usecase.product

import com.cabanillastylos.ecommerce.data.repository.ProductRepository
import com.cabanillastylos.ecommerce.domain.model.Product
import javax.inject.Inject

class SearchProductsUseCase @Inject constructor(
    private val productRepository: ProductRepository
) {
    suspend operator fun invoke(query: String): List<Product> {
        return if (query.isBlank()) {
            emptyList()
        } else {
            productRepository.searchProducts(query)
        }
    }
}