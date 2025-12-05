package com.cabanillastylos.ecommerce.presentation.ui.home.dashboard

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.cabanillastylos.ecommerce.databinding.FragmentHomeBinding
import com.cabanillastylos.ecommerce.presentation.ui.home.category.CategoryAdapter
import com.cabanillastylos.ecommerce.presentation.ui.home.featured.FeaturedProductsAdapter
import com.cabanillastylos.ecommerce.utils.CartManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()

    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var featuredAdapter: FeaturedProductsAdapter
    
    @Inject
    lateinit var cartManager: CartManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerViews()
        setupClickListeners()
        observeViewModel()
        observeCart()
    }

    private fun setupRecyclerViews() {
        // Categories RecyclerView (horizontal)
        categoryAdapter = CategoryAdapter { category ->
            // Navigate to product list
            val action = HomeFragmentDirections
                .actionHomeFragmentToProductListFragment(
                    categoryId = category.id,
                    categoryName = category.name
                )
            findNavController().navigate(action)
        }

        binding.rvCategories.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = categoryAdapter
        }

        // Featured Products RecyclerView (Grid 2 columns)
        featuredAdapter = FeaturedProductsAdapter(
            onProductClick = { product ->
                val action = HomeFragmentDirections.actionHomeFragmentToProductDetailFragment(product.id)
                findNavController().navigate(action)
            },
            onAddToCartClick = { product ->
                cartManager.addToCart(product)
                android.widget.Toast.makeText(
                    requireContext(),
                    "Producto agregado al carrito",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        )

        binding.rvFeaturedProducts.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = featuredAdapter
        }
    }

    private fun setupClickListeners() {
        // Search button
        binding.ivSearch.setOnClickListener {
            findNavController().navigate(
                HomeFragmentDirections.actionHomeFragmentToSearchFragment()
            )
        }
        
        // WhatsApp button
        binding.fabWhatsApp.setOnClickListener {
            openWhatsApp()
        }
        
        // Cart button
        binding.fabCart.setOnClickListener {
            // TODO: Navigate to cart screen
            android.widget.Toast.makeText(
                requireContext(),
                "Carrito: ${cartManager.cartCount.value} productos",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun observeViewModel() {
        viewModel.categories.observe(viewLifecycleOwner) { categories ->
            android.util.Log.d("HomeFragment", "Categories received: ${categories.size}")
            categoryAdapter.submitList(categories)
        }

        viewModel.featuredProducts.observe(viewLifecycleOwner) { products ->
            android.util.Log.d("HomeFragment", "Featured products received: ${products.size}")
            featuredAdapter.submitList(products)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            android.util.Log.d("HomeFragment", "Loading state: $isLoading")
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
        
        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                android.util.Log.e("HomeFragment", "Error: $it")
                android.widget.Toast.makeText(requireContext(), it, android.widget.Toast.LENGTH_LONG).show()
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
    
    private fun openWhatsApp() {
        val phoneNumber = "51956740622" // Reemplaza con tu número de WhatsApp
        val message = "Hola, estoy interesado en sus productos"
        
        try {
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse("https://wa.me/$phoneNumber?text=${Uri.encode(message)}")
            startActivity(intent)
        } catch (e: Exception) {
            android.widget.Toast.makeText(
                requireContext(),
                "No se pudo abrir WhatsApp",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
