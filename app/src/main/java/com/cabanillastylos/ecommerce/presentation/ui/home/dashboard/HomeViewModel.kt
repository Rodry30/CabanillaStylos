package com.cabanillastylos.ecommerce.presentation.ui.home.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cabanillastylos.ecommerce.domain.model.Category
import com.cabanillastylos.ecommerce.domain.model.Product
import com.cabanillastylos.ecommerce.domain.usecase.product.GetCategoriesUseCase
import com.cabanillastylos.ecommerce.domain.usecase.product.GetFeaturedProductsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val getFeaturedProductsUseCase: GetFeaturedProductsUseCase
) : ViewModel() {

    private val _categories = MutableLiveData<List<Category>>()
    val categories: LiveData<List<Category>> = _categories

    private val _featuredProducts = MutableLiveData<List<Product>>()
    val featuredProducts: LiveData<List<Product>> = _featuredProducts

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                android.util.Log.d("HomeViewModel", "Starting to load categories...")
                val categories = getCategoriesUseCase()
                android.util.Log.d("HomeViewModel", "Categories loaded: ${categories.size} items")
                
                categories.forEach { 
                    android.util.Log.d("HomeViewModel", "Category: ${it.name} (ID: ${it.id})")
                }
                _categories.value = categories
                
                android.util.Log.d("HomeViewModel", "Starting to load featured products...")
                val products = getFeaturedProductsUseCase()
                android.util.Log.d("HomeViewModel", "Featured products loaded: ${products.size} items")
                _featuredProducts.value = products
            } catch (e: Exception) {
                android.util.Log.e("HomeViewModel", "Error loading data", e)
                _error.value = "Error al cargar datos: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun refreshData() {
        loadHomeData()
    }
}
