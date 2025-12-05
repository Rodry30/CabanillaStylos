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

    private val _state = MutableLiveData<HomeUiState>()
    val state: LiveData<HomeUiState> = _state

    init {
        _state.value = HomeUiState(isLoading = true)
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _state.value = _state.value?.copy(isLoading = true, error = null)
            try {
                val categories = getCategoriesUseCase()
                val products = getFeaturedProductsUseCase()
                
                _state.value = _state.value?.copy(
                    isLoading = false,
                    categories = categories,
                    featuredProducts = products
                )
            } catch (e: Exception) {
                _state.value = _state.value?.copy(
                    isLoading = false,
                    error = "Error al cargar datos: ${e.message}"
                )
            }
        }
    }

    fun refreshData() {
        loadData()
    }
}

data class HomeUiState(
    val isLoading: Boolean = false,
    val categories: List<Category>? = null,
    val featuredProducts: List<Product>? = null,
    val error: String? = null
)
