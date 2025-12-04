package com.cabanillastylos.ecommerce.presentation.ui.home.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.cabanillastylos.ecommerce.databinding.FragmentHomeBinding
import com.cabanillastylos.ecommerce.presentation.ui.home.category.CategoryAdapter
import com.cabanillastylos.ecommerce.presentation.ui.home.featured.FeaturedProductsAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()

    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var featuredAdapter: FeaturedProductsAdapter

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
        observeViewModel()
    }

    private fun setupRecyclerViews() {
        // Categories RecyclerView (horizontal)
        categoryAdapter = CategoryAdapter { category ->
            // Navigate to product list
            // findNavController().navigate(...)
        }

        binding.rvCategories.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = categoryAdapter
        }

        // Featured Products RecyclerView (vertical)
        featuredAdapter = FeaturedProductsAdapter { product ->
            // Navigate to product detail
            // findNavController().navigate(...)
        }

        binding.rvFeaturedProducts.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = featuredAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.categories.observe(viewLifecycleOwner) { categories ->
            categoryAdapter.submitList(categories)
        }

        viewModel.featuredProducts.observe(viewLifecycleOwner) { products ->
            featuredAdapter.submitList(products)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
