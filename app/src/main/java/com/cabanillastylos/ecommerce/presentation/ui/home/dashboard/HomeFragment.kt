package com.cabanillastylos.ecommerce.presentation.ui.home.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.cabanillastylos.ecommerce.R
import com.cabanillastylos.ecommerce.databinding.FragmentHomeBinding
import com.cabanillastylos.ecommerce.domain.model.Product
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
    
    @Inject
    lateinit var cartManager: CartManager

    private lateinit var categoriesAdapter: CategoryAdapter
    private lateinit var featuredProductsAdapter: FeaturedProductsAdapter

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
        setupObservers()
        setupClickListeners()

        viewModel.loadData()
    }

    private fun setupRecyclerViews() {
        // Categories
        categoriesAdapter = CategoryAdapter { category ->
            val action = HomeFragmentDirections.actionHomeFragmentToProductListFragment(
                categoryId = category.id,
                categoryName = category.name
            )
            findNavController().navigate(action)
        }
        binding.rvCategories.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = categoriesAdapter
        }

        // Featured Products
        featuredProductsAdapter = FeaturedProductsAdapter(
            onProductClick = { product ->
                val action = HomeFragmentDirections.actionHomeFragmentToProductDetailFragment(product.id)
                findNavController().navigate(action)
            },
            onAddToCartClick = { product ->
                cartManager.addToCart(product)
                Toast.makeText(requireContext(), "Producto añadido al carrito", Toast.LENGTH_SHORT).show()
            }
        )
        binding.rvFeaturedProducts.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = featuredProductsAdapter
        }
    }

    private fun setupObservers() {
        viewModel.state.observe(viewLifecycleOwner) { state ->
            binding.progressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE
            
            state.categories?.let {
                categoriesAdapter.submitList(it)
            }
            
            state.featuredProducts?.let {
                featuredProductsAdapter.submitList(it)
            }
            
            state.error?.let {
                Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            }
        }
        
        // Cart Badge Observer
        viewLifecycleOwner.lifecycleScope.launch {
            cartManager.cartCount.collect { count ->
                if (count > 0) {
                    binding.tvCartBadge.text = count.toString()
                    binding.tvCartBadge.visibility = View.VISIBLE
                } else {
                    binding.tvCartBadge.visibility = View.GONE
                }
            }
        }
    }

    private fun setupClickListeners() {
        binding.ivMenu.setOnClickListener {
            (activity as? com.cabanillastylos.ecommerce.MainActivity)?.openDrawer()
        }

        binding.ivSearch.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_searchFragment)
        }
        
        binding.fabWhatsApp.setOnClickListener {
            // WhatsApp intent logic would go here
            Toast.makeText(context, "Abriendo WhatsApp...", Toast.LENGTH_SHORT).show()
        }
        
        binding.fabCart.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_cartFragment)
        }

        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.refreshData()
            binding.swipeRefreshLayout.isRefreshing = false
        }
    }

    // setupDrawer removed as it is now handled in MainActivity

    private fun navigateToCategory(id: String, name: String) {
        val action = HomeFragmentDirections.actionHomeFragmentToProductListFragment(
            categoryId = id,
            categoryName = name
        )
        findNavController().navigate(action)
    }

    fun scrollToFooter() {
        binding.scrollView.post {
            binding.scrollView.fullScroll(View.FOCUS_DOWN)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
