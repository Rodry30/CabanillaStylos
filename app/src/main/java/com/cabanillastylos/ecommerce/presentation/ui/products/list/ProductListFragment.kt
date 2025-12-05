package com.cabanillastylos.ecommerce.presentation.ui.products.list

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
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.GridLayoutManager
import com.cabanillastylos.ecommerce.databinding.FragmentProductListBinding
import com.cabanillastylos.ecommerce.utils.CartManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ProductListFragment : Fragment() {

    private var _binding: FragmentProductListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProductListViewModel by viewModels()
    private lateinit var productAdapter: ProductListAdapter
    
    @Inject
    lateinit var cartManager: CartManager
    
    private val args: ProductListFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
        observeCart()

        // Load products using Safe Args
        viewModel.loadProductsByCategory(args.categoryId)
    }

    private fun setupRecyclerView() {
        productAdapter = ProductListAdapter(
            onProductClick = { product ->
                val action = ProductListFragmentDirections.actionProductListFragmentToProductDetailFragment(product.id)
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

        binding.rvProducts.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = productAdapter
        }
    }

    private fun setupClickListeners() {
        binding.ivBack.setOnClickListener {
            requireActivity().onBackPressed()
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
        // Set category name from args
        binding.tvCategoryTitle.text = args.categoryName
        
        viewModel.products.observe(viewLifecycleOwner) { products ->
            productAdapter.submitList(products)
            binding.layoutEmptyState.visibility =
                if (products.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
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