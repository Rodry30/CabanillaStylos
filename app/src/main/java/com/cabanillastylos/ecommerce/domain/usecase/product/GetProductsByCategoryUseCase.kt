package com.cabanillastylos.ecommerce.domain.usecase.product

import com.cabanillastylos.ecommerce.data.repository.ProductRepository
import com.cabanillastylos.ecommerce.domain.model.Product
import javax.inject.Inject

class GetProductsByCategoryUseCase @Inject constructor(
    private val productRepository: ProductRepository
) {
    suspend operator fun invoke(categoryId: String): List<Product> {
        return productRepository.getProductsByCategory(categoryId)
    }
}