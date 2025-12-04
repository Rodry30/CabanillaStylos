package com.cabanillastylos.ecommerce.presentation.ui.products.list

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cabanillastylos.ecommerce.domain.model.Product
import com.cabanillastylos.ecommerce.domain.usecase.product.GetProductsByCategoryUseCase
import com.cabanillastylos.ecommerce.domain.usecase.product.GetProductsUseCase
import com.cabanillastylos.ecommerce.data.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductListViewModel @Inject constructor(
    private val getProductsUseCase: GetProductsUseCase,
    private val getProductsByCategoryUseCase: GetProductsByCategoryUseCase,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _products = MutableLiveData<List<Product>>()
    val products: LiveData<List<Product>> = _products

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _categoryName = MutableLiveData<String>()
    val categoryName: LiveData<String> = _categoryName

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun loadProductsByCategory(categoryId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Load category name
                val category = categoryRepository.getCategoryById(categoryId)
                _categoryName.value = category?.name ?: "Productos"

                // Load products
                _products.value = getProductsByCategoryUseCase(categoryId)
            } catch (e: Exception) {
                _error.value = "Error al cargar productos: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadAllProducts() {
        viewModelScope.launch {
            _isLoading.value = true
            _categoryName.value = "Todos los productos"
            try {
                _products.value = getProductsUseCase()
            } catch (e: Exception) {
                _error.value = "Error al cargar productos: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}