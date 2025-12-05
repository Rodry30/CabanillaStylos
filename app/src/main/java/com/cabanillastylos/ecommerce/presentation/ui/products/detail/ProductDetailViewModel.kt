package com.cabanillastylos.ecommerce.presentation.ui.products.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cabanillastylos.ecommerce.data.repository.ProductRepository
import com.cabanillastylos.ecommerce.domain.model.Product
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _product = MutableLiveData<Product?>()
    val product: LiveData<Product?> = _product

    private val _relatedProducts = MutableLiveData<List<Product>>()
    val relatedProducts: LiveData<List<Product>> = _relatedProducts

    private val _quantity = MutableLiveData(1)
    val quantity: LiveData<Int> = _quantity

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadProduct(productId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = productRepository.getProductById(productId)
                _product.value = result
                
                // Load related products if product found
                result?.let { prod ->
                    loadRelatedProducts(prod.category, prod.id)
                }
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun loadRelatedProducts(categoryId: String, currentProductId: String) {
        viewModelScope.launch {
            try {
                val products = productRepository.getProductsByCategory(categoryId)
                // Filter out current product and limit to 4-6 items
                val related = products
                    .filter { it.id != currentProductId }
                    .take(6)
                _relatedProducts.value = related
            } catch (e: Exception) {
                _relatedProducts.value = emptyList()
            }
        }
    }

    fun incrementQuantity() {
        _quantity.value = (_quantity.value ?: 1) + 1
    }

    fun decrementQuantity() {
        val current = _quantity.value ?: 1
        if (current > 1) {
            _quantity.value = current - 1
        }
    }

    fun setQuantity(qty: Int) {
        if (qty > 0) {
            _quantity.value = qty
        }
    }
}
