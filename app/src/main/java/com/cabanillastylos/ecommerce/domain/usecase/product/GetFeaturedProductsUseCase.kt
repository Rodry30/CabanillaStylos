package com.cabanillastylos.ecommerce.domain.usecase.product

import com.cabanillastylos.ecommerce.data.repository.ProductRepository
import com.cabanillastylos.ecommerce.domain.model.Product
import javax.inject.Inject

class GetFeaturedProductsUseCase @Inject constructor(
    private val productRepository: ProductRepository
) {
    suspend operator fun invoke(): List<Product> {
        return productRepository.getFeaturedProducts()
    }
}