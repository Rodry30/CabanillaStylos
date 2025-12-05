package com.cabanillastylos.ecommerce.presentation.ui.products.detail

import android.content.Intent
import android.graphics.Paint
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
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
        setupQuantityInput()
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

        binding.ivMenu.setOnClickListener {
            (activity as? com.cabanillastylos.ecommerce.MainActivity)?.openDrawer()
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
        
        // Quantity controls
        binding.btnIncrease.setOnClickListener {
            viewModel.incrementQuantity()
        }
        
        binding.btnDecrease.setOnClickListener {
            viewModel.decrementQuantity()
        }
        
        // Floating buttons
        binding.fabWhatsApp.setOnClickListener { openWhatsApp() }
        binding.fabCart.setOnClickListener { 
             // Navigate to Cart Fragment
             findNavController().navigate(
                 ProductDetailFragmentDirections.actionProductDetailFragmentToCartFragment()
             )
        }
    }
    
    private fun setupQuantityInput() {
        binding.etQuantity.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                binding.etQuantity.clearFocus()
                true
            } else {
                false
            }
        }

        binding.etQuantity.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (s.isNullOrEmpty()) return
                
                try {
                    val qty = s.toString().toInt()
                    if (qty > 0 && qty != viewModel.quantity.value) {
                        viewModel.setQuantity(qty)
                    }
                } catch (e: NumberFormatException) {
                    // Ignore invalid input
                }
            }
        })
        
        // Handle focus loss to reset if empty
        binding.etQuantity.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                val text = binding.etQuantity.text.toString()
                if (text.isEmpty() || text == "0") {
                    binding.etQuantity.setText((viewModel.quantity.value ?: 1).toString())
                }
            }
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
            // Only update text if it's different to avoid loops/cursor jumps while typing
            if (binding.etQuantity.text.toString() != qty.toString()) {
                binding.etQuantity.setText(qty.toString())
                binding.etQuantity.setSelection(binding.etQuantity.text.length)
            }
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
