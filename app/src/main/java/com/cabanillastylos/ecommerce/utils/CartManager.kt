package com.cabanillastylos.ecommerce.utils

import com.cabanillastylos.ecommerce.domain.model.CartItem
import com.cabanillastylos.ecommerce.domain.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CartManager @Inject constructor() {
    
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()
    
    private val _cartCount = MutableStateFlow(0)
    val cartCount: StateFlow<Int> = _cartCount.asStateFlow()
    
    fun addToCart(product: Product) {
        val currentItems = _cartItems.value.toMutableList()
        val existingItemIndex = currentItems.indexOfFirst { it.product.id == product.id }
        
        if (existingItemIndex != -1) {
            val existingItem = currentItems[existingItemIndex]
            currentItems[existingItemIndex] = existingItem.copy(quantity = existingItem.quantity + 1)
        } else {
            currentItems.add(CartItem(product, 1))
        }
        
        _cartItems.value = currentItems
        updateCartCount()
        
        android.util.Log.d("CartManager", "Added ${product.name} to cart. Total items: ${_cartCount.value}")
    }
    
    fun removeFromCart(productId: String) {
        val currentItems = _cartItems.value.toMutableList()
        currentItems.removeAll { it.product.id == productId }
        _cartItems.value = currentItems
        updateCartCount()
    }
    
    fun updateQuantity(productId: String, quantity: Int) {
        val currentItems = _cartItems.value.toMutableList()
        val index = currentItems.indexOfFirst { it.product.id == productId }
        
        if (index != -1) {
            currentItems[index] = currentItems[index].copy(quantity = quantity)
            _cartItems.value = currentItems
            updateCartCount()
        }
    }
    
    fun clearCart() {
        _cartItems.value = emptyList()
        _cartCount.value = 0
    }
    
    private fun updateCartCount() {
        _cartCount.value = _cartItems.value.sumOf { it.quantity }
    }
    
    fun getTotal(): Double {
        return _cartItems.value.sumOf { it.product.basePrice * it.quantity }
    }
}
