package com.cabanillastylos.ecommerce.presentation.ui.products.search

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.cabanillastylos.ecommerce.databinding.ItemSearchResultBinding
import com.cabanillastylos.ecommerce.domain.model.Product
import java.text.NumberFormat
import java.util.Locale

class SearchResultsAdapter(
    private val onProductClick: (Product) -> Unit
) : ListAdapter<Product, SearchResultsAdapter.SearchResultViewHolder>(ProductDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchResultViewHolder {
        val binding = ItemSearchResultBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SearchResultViewHolder(binding, onProductClick)
    }

    override fun onBindViewHolder(holder: SearchResultViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class SearchResultViewHolder(
        private val binding: ItemSearchResultBinding,
        private val onProductClick: (Product) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) {
            binding.apply {
                tvProductName.text = product.name

                val formatter = NumberFormat.getCurrencyInstance(Locale("es", "PE"))
                tvProductPrice.text = formatter.format(product.basePrice)

                if (product.images.isNotEmpty()) {
                    Glide.with(itemView.context)
                        .load(product.images.first())
                        .transform(RoundedCorners(8))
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
