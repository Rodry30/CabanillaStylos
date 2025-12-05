package com.cabanillastylos.ecommerce.presentation.ui.products.detail

import android.content.Intent
import android.graphics.Paint
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.cabanillastylos.ecommerce.databinding.FragmentProductDetailBinding
import com.cabanillastylos.ecommerce.domain.model.Product
import com.cabanillastylos.ecommerce.presentation.ui.products.detail.adapter.GalleryAdapter
import com.cabanillastylos.ecommerce.presentation.ui.products.list.ProductListAdapter
import com.cabanillastylos.ecommerce.utils.CartManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class ProductDetailFragment : Fragment() {

    private var _binding: FragmentProductDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProductDetailViewModel by viewModels()
    private val args: ProductDetailFragmentArgs by navArgs()
    
    @Inject
    lateinit var cartManager: CartManager

    private lateinit var galleryAdapter: GalleryAdapter
    private lateinit var relatedProductsAdapter: ProductListAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerViews()
        setupClickListeners()
        observeViewModel()
        observeCart()

        viewModel.loadProduct(args.productId)
    }

    private fun setupRecyclerViews() {
        // Gallery
        galleryAdapter = GalleryAdapter { imageUrl ->
            // Update main image when thumbnail clicked
            Glide.with(this)
                .load(imageUrl)
                .into(binding.ivProductImage)
        }
        binding.rvGallery.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = galleryAdapter
        }

        // Related Products
        relatedProductsAdapter = ProductListAdapter(
            onProductClick = { product ->
                // Navigate to detail of related product
                val action = ProductDetailFragmentDirections.actionProductDetailFragmentSelf(product.id)
                findNavController().navigate(action)
            },
            onAddToCartClick = { product ->
                cartManager.addToCart(product)
                android.widget.Toast.makeText(requireContext(), "Agregado al carrito", android.widget.Toast.LENGTH_SHORT).show()
            }
        )
        binding.rvRelatedProducts.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = relatedProductsAdapter
        }
    }

    private fun setupClickListeners() {
        binding.ivBack.setOnClickListener {
            findNavController().navigateUp()
        }
        
        binding.ivSearch.setOnClickListener {
            // Navigate to search
             findNavController().navigate(
                ProductDetailFragmentDirections.actionProductDetailFragmentToSearchFragment()
            )
        }

        binding.btnAddToCart.setOnClickListener {
            viewModel.product.value?.let { product ->
                val quantity = viewModel.quantity.value ?: 1
                // Add quantity times
                repeat(quantity) {
                    cartManager.addToCart(product)
                }
                android.widget.Toast.makeText(requireContext(), "Agregado al carrito", android.widget.Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnWhatsAppBuy.setOnClickListener {
            openWhatsApp()
        }
        
        // Quantity controls (custom implementation since we don't have separate buttons in layout yet, 
        // assuming user clicks the quantity text to cycle or we add buttons later. 
        // For now, let's make the quantity container clickable to increment)
        binding.tvQuantity.setOnClickListener {
            viewModel.incrementQuantity()
        }
        
        // Floating buttons
        binding.fabWhatsApp.setOnClickListener { openWhatsApp() }
        binding.fabCart.setOnClickListener { 
             android.widget.Toast.makeText(requireContext(), "Carrito: ${cartManager.cartCount.value}", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        viewModel.product.observe(viewLifecycleOwner) { product ->
            product?.let { updateUI(it) }
        }

        viewModel.relatedProducts.observe(viewLifecycleOwner) { products ->
            relatedProductsAdapter.submitList(products)
            binding.rvRelatedProducts.visibility = if (products.isNotEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.quantity.observe(viewLifecycleOwner) { qty ->
            binding.tvQuantity.text = qty.toString()
        }
    }
    
    private fun observeCart() {
        viewLifecycleOwner.lifecycleScope.launch {
            cartManager.cartCount.collect { count ->
                if (count > 0) {
                    binding.tvCartBadge.visibility = View.VISIBLE
                    binding.tvCartBadge.text = count.toString()
                } else {
                    binding.tvCartBadge.visibility = View.GONE
                }
            }
        }
    }

    private fun updateUI(product: Product) {
        binding.apply {
            tvProductName.text = product.name
            tvProductNameInfo.text = product.name
            tvDescription.text = product.description
            
            // Categories
            tvCategories.text = "CATEGORÍA: ${product.category.uppercase()}"

            val formatter = NumberFormat.getCurrencyInstance(Locale("es", "PE"))
            tvPrice.text = formatter.format(product.basePrice)
            
            // Fake original price (20% more) for demo purposes if not in model
            val originalPrice = product.basePrice * 1.2
            tvOriginalPrice.text = formatter.format(originalPrice)
            tvOriginalPrice.paintFlags = tvOriginalPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

            // Images
            if (product.images.isNotEmpty()) {
                Glide.with(requireContext())
                    .load(product.images.first())
                    .into(ivProductImage)
                
                galleryAdapter.submitList(product.images)
            }
        }
    }

    private fun openWhatsApp() {
        val phoneNumber = "51956740622" 
        val product = viewModel.product.value
        val message = "Hola, estoy interesado en: ${product?.name}"
        
        try {
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse("https://wa.me/$phoneNumber?text=${Uri.encode(message)}")
            startActivity(intent)
        } catch (e: Exception) {
            // Handle error
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
