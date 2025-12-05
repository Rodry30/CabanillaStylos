package com.cabanillastylos.ecommerce.domain.model

import com.google.firebase.firestore.PropertyName

data class Category(
    val id: String = "",
    val name: String = "",
    val image: String = "",
    val description: String = "",
    val productCount: Int = 0
)