package com.cabanillastylos.ecommerce.presentation.ui.home.featured

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.cabanillastylos.ecommerce.databinding.ItemFeaturedProductBinding
import com.cabanillastylos.ecommerce.domain.model.Product
import java.text.NumberFormat
import java.util.Locale

class FeaturedProductsAdapter(
    private val onProductClick: (Product) -> Unit
) : ListAdapter<Product, FeaturedProductsAdapter.ProductViewHolder>(ProductDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemFeaturedProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProductViewHolder(binding, onProductClick)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ProductViewHolder(
        private val binding: ItemFeaturedProductBinding,
        private val onProductClick: (Product) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) {
            binding.apply {
                tvProductName.text = product.name
                tvProductDescription.text = product.description

                val formatter = NumberFormat.getCurrencyInstance(Locale("es", "PE"))
                tvProductPrice.text = formatter.format(product.basePrice)

                ratingBar.rating = product.rating
                tvReviewCount.text = "(${product.reviewCount})"

                if (product.images.isNotEmpty()) {
                    Glide.with(itemView.context)
                        .load(product.images.first())
                        .transform(RoundedCorners(16))
                        .into(ivProductImage)
                }

                root.setOnClickListener {
                    onProductClick(product)
                }
            }
        }
    }

    private class ProductDiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem == newItem
        }
    }
}