package com.cabanillastylos.ecommerce.presentation.ui.cart

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.cabanillastylos.ecommerce.databinding.FragmentCartBinding
import com.cabanillastylos.ecommerce.utils.CartManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var cartManager: CartManager

    private lateinit var cartAdapter: CartAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupClickListeners()
        observeCart()
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(
            onIncreaseClick = { item ->
                cartManager.updateQuantity(item.product.id, item.quantity + 1)
            },
            onDecreaseClick = { item ->
                if (item.quantity > 1) {
                    cartManager.updateQuantity(item.product.id, item.quantity - 1)
                } else {
                    // Optional: Ask to remove if quantity becomes 0, or just keep at 1
                    // For now, let's keep at 1 minimum via decrease button
                }
            },
            onRemoveClick = { item ->
                cartManager.removeFromCart(item.product.id)
            }
        )

        binding.rvCartItems.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = cartAdapter
        }
    }

    private fun setupClickListeners() {
        binding.ivClose.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnCheckout.setOnClickListener {
            findNavController().navigate(CartFragmentDirections.actionCartFragmentToPaymentFragment())
        }
    }

    private fun observeCart() {
        viewLifecycleOwner.lifecycleScope.launch {
            cartManager.cartItems.collect { items ->
                cartAdapter.submitList(items)
                
                // Update title count
                val totalItems = items.sumOf { it.quantity }
                binding.tvCartTitle.text = "Revisar tu carrito de compras ($totalItems)"
                
                // Update empty state
                if (items.isEmpty()) {
                    binding.layoutEmptyCart.visibility = View.VISIBLE
                    binding.rvCartItems.visibility = View.GONE
                    binding.footerLayout.visibility = View.GONE
                } else {
                    binding.layoutEmptyCart.visibility = View.GONE
                    binding.rvCartItems.visibility = View.VISIBLE
                    binding.footerLayout.visibility = View.VISIBLE
                }
                
                // Update subtotal
                val total = cartManager.getTotal()
                val formatter = NumberFormat.getCurrencyInstance(Locale("es", "PE"))
                binding.tvSubtotal.text = formatter.format(total)
            }
        }
    }

    private fun openWhatsAppCheckout() {
        val items = cartManager.cartItems.value
        if (items.isEmpty()) return

        val phoneNumber = "51956740622"
        val formatter = NumberFormat.getCurrencyInstance(Locale("es", "PE"))
        
        val messageBuilder = StringBuilder()
        messageBuilder.append("Hola, quiero finalizar mi compra:\n\n")
        
        items.forEach { item ->
            messageBuilder.append("- ${item.quantity}x ${item.product.name}\n")
        }
        
        messageBuilder.append("\nTotal: ${formatter.format(cartManager.getTotal())}")
        
        try {
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse("https://wa.me/$phoneNumber?text=${Uri.encode(messageBuilder.toString())}")
            startActivity(intent)
        } catch (e: Exception) {
            android.widget.Toast.makeText(requireContext(), "No se pudo abrir WhatsApp", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
