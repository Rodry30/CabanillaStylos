package com.cabanillastylos.ecommerce.presentation.ui.cart

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cabanillastylos.ecommerce.databinding.ItemCartBinding
import com.cabanillastylos.ecommerce.domain.model.CartItem
import java.text.NumberFormat
import java.util.Locale

class CartAdapter(
    private val onIncreaseClick: (CartItem) -> Unit,
    private val onDecreaseClick: (CartItem) -> Unit,
    private val onRemoveClick: (CartItem) -> Unit
) : ListAdapter<CartItem, CartAdapter.CartViewHolder>(CartItemDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CartViewHolder(binding, onIncreaseClick, onDecreaseClick, onRemoveClick)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class CartViewHolder(
        private val binding: ItemCartBinding,
        private val onIncreaseClick: (CartItem) -> Unit,
        private val onDecreaseClick: (CartItem) -> Unit,
        private val onRemoveClick: (CartItem) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(cartItem: CartItem) {
            val product = cartItem.product
            
            binding.apply {
                tvProductName.text = product.name
                tvQuantity.text = cartItem.quantity.toString()
                
                val formatter = NumberFormat.getCurrencyInstance(Locale("es", "PE"))
                tvPrice.text = formatter.format(product.basePrice * cartItem.quantity)
                
                // Fake original price and savings for demo
                val originalPrice = (product.basePrice * 1.2) * cartItem.quantity
                tvOriginalPrice.text = formatter.format(originalPrice)
                tvOriginalPrice.paintFlags = tvOriginalPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                
                // Calculate savings percentage
                tvSavings.text = "Save 20%"

                if (product.images.isNotEmpty()) {
                    Glide.with(itemView.context)
                        .load(product.images.first())
                        .into(ivProduct)
                }

                btnIncrease.setOnClickListener { onIncreaseClick(cartItem) }
                btnDecrease.setOnClickListener { onDecreaseClick(cartItem) }
                ivRemove.setOnClickListener { onRemoveClick(cartItem) }
            }
        }
    }

    private class CartItemDiffCallback : DiffUtil.ItemCallback<CartItem>() {
        override fun areItemsTheSame(oldItem: CartItem, newItem: CartItem): Boolean = 
            oldItem.product.id == newItem.product.id
            
        override fun areContentsTheSame(oldItem: CartItem, newItem: CartItem): Boolean = 
            oldItem == newItem
    }
}
