package com.cabanillastylos.ecommerce.presentation.ui.products.search

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.cabanillastylos.ecommerce.databinding.FragmentSearchBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SearchViewModel by viewModels()
    private lateinit var searchAdapter: SearchResultsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearchBar()
        setupClickListeners()
        observeViewModel()
        
        // Auto-focus search field
        binding.etSearch.requestFocus()
    }

    private fun setupRecyclerView() {
        searchAdapter = SearchResultsAdapter { product ->
            val action = SearchFragmentDirections.actionSearchFragmentToProductDetailFragment(product.id)
            findNavController().navigate(action)
        }

        binding.rvSearchResults.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = searchAdapter
        }
    }

    private fun setupSearchBar() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString() ?: ""
                
                // Show/hide clear button
                binding.ivClear.visibility = if (query.isNotEmpty()) View.VISIBLE else View.GONE
                
                // Search
                viewModel.searchProducts(query)
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupClickListeners() {
        binding.ivBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.ivClear.setOnClickListener {
            binding.etSearch.text.clear()
            viewModel.clearSearch()
        }
    }

    private fun observeViewModel() {
        viewModel.searchResults.observe(viewLifecycleOwner) { results ->
            searchAdapter.submitList(results)
            
            // Update UI states
            when {
                results.isEmpty() && binding.etSearch.text.isNotEmpty() -> {
                    // No results found
                    binding.rvSearchResults.visibility = View.GONE
                    binding.layoutEmptyState.visibility = View.GONE
                    binding.layoutNoResults.visibility = View.VISIBLE
                }
                results.isNotEmpty() -> {
                    // Show results
                    binding.rvSearchResults.visibility = View.VISIBLE
                    binding.layoutEmptyState.visibility = View.GONE
                    binding.layoutNoResults.visibility = View.GONE
                }
                else -> {
                    // Empty search
                    binding.rvSearchResults.visibility = View.GONE
                    binding.layoutEmptyState.visibility = View.VISIBLE
                    binding.layoutNoResults.visibility = View.GONE
                }
            }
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
