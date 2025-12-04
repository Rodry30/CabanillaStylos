package com.cabanillastylos.ecommerce.domain.usecase.product

import com.cabanillastylos.ecommerce.data.repository.CategoryRepository
import com.cabanillastylos.ecommerce.domain.model.Category
import javax.inject.Inject

class GetCategoriesUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository
) {
    suspend operator fun invoke(): List<Category> {
        return categoryRepository.getAllCategories()
    }
}