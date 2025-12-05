package com.cabanillastylos.ecommerce.presentation.ui.payment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.cabanillastylos.ecommerce.R
import com.cabanillastylos.ecommerce.databinding.FragmentPaymentBinding
import com.cabanillastylos.ecommerce.domain.model.CustomerInfo
import com.cabanillastylos.ecommerce.domain.model.Order
import com.cabanillastylos.ecommerce.domain.model.OrderItem
import com.cabanillastylos.ecommerce.domain.repository.OrderRepository
import com.cabanillastylos.ecommerce.utils.CartManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class PaymentFragment : Fragment() {

    private var _binding: FragmentPaymentBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var cartManager: CartManager

    @Inject
    lateinit var orderRepository: OrderRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPaymentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        setupOrderSummary()
        setupClickListeners()
    }

    private fun setupUI() {
        // Setup District Dropdown
        val districts = listOf("Miraflores", "San Isidro", "Surco", "La Molina", "San Borja", "Lima", "Barranco", "San Miguel", "Magdalena", "Jesús María", "Lince", "Pueblo Libre")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, districts)
        binding.actvDistrict.setAdapter(adapter)

        // Setup Province Dropdown (Fixed to Lima Metropolitana for now as per mockup)
        val provinces = listOf("Lima Metropolitana")
        val provinceAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, provinces)
        binding.actvProvince.setAdapter(provinceAdapter)
    }

    private fun setupOrderSummary() {
        viewLifecycleOwner.lifecycleScope.launch {
            cartManager.cartItems.collect { items ->
                binding.llOrderItems.removeAllViews()
                
                items.forEach { item ->
                    val itemView = LayoutInflater.from(requireContext()).inflate(R.layout.item_checkout_product, binding.llOrderItems, false)
                    
                    val tvName = itemView.findViewById<TextView>(R.id.tvProductName)
                    val tvPrice = itemView.findViewById<TextView>(R.id.tvProductPrice)
                    
                    tvName.text = "${item.product.name} x ${item.quantity}"
                    
                    val itemTotal = item.product.basePrice * item.quantity
                    tvPrice.text = formatPrice(itemTotal)
                    
                    binding.llOrderItems.addView(itemView)
                }
                
                val subtotal = cartManager.getTotal()
                binding.tvOrderSubtotal.text = formatPrice(subtotal)
                binding.tvOrderTotal.text = formatPrice(subtotal) // Initial total (assuming free shipping or updated later)
            }
        }
    }

    private fun setupClickListeners() {
        binding.ivBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnPlaceOrder.setOnClickListener {
            if (validateForm()) {
                processOrder()
            }
        }
    }

    private fun validateForm(): Boolean {
        var isValid = true

        if (binding.etName.text.isNullOrBlank()) {
            binding.etName.error = "Campo requerido"
            isValid = false
        }
        if (binding.etLastName.text.isNullOrBlank()) {
            binding.etLastName.error = "Campo requerido"
            isValid = false
        }
        if (binding.etAddress.text.isNullOrBlank()) {
            binding.etAddress.error = "Campo requerido"
            isValid = false
        }
        if (binding.etDni.text.isNullOrBlank() || binding.etDni.text?.length != 8) {
            binding.etDni.error = "DNI inválido (8 dígitos)"
            isValid = false
        }
        // RUC is optional or validated only if entered? User removed validation in previous step, so I will keep it optional/unvalidated for now or check if not empty.
        // User removed the RUC validation block in the diff. I will respect that.
        
        if (binding.etPhone.text.isNullOrBlank()) {
            binding.etPhone.error = "Campo requerido"
            isValid = false
        }
        if (binding.etEmail.text.isNullOrBlank()) {
            binding.etEmail.error = "Campo requerido"
            isValid = false
        }
        
        if (!isValid) {
            Toast.makeText(requireContext(), "Por favor, complete todos los campos requeridos", Toast.LENGTH_SHORT).show()
        }

        return isValid
    }

    private fun processOrder() {
        binding.loadingOverlay.visibility = View.VISIBLE
        
        viewLifecycleOwner.lifecycleScope.launch {
            val cartItems = cartManager.cartItems.value
            val subtotal = cartManager.getTotal()
            val shippingCost = 0.0 // Logic for shipping cost can be added here
            val total = subtotal + shippingCost

            val customerInfo = CustomerInfo(
                name = binding.etName.text.toString(),
                lastName = binding.etLastName.text.toString(),
                dni = binding.etDni.text.toString(),
                ruc = "", // Optional or removed from UI
                phone = binding.etPhone.text.toString(),
                email = binding.etEmail.text.toString(),
                address = binding.etAddress.text.toString(),
                district = binding.actvDistrict.text.toString(),
                province = binding.actvProvince.text.toString()
            )

            val orderItems = cartItems.map { 
                OrderItem(
                    productId = it.product.id,
                    productName = it.product.name,
                    productImage = it.product.images.firstOrNull() ?: "",
                    quantity = it.quantity,
                    unitPrice = it.product.basePrice,
                    totalPrice = it.product.basePrice * it.quantity
                )
            }

            val order = Order(
                customer = customerInfo,
                items = orderItems,
                shippingMethod = if (binding.rbHomeDelivery.isChecked) "Envío a Domicilio" else "Recojo en Fábrica",
                paymentMethod = if (binding.rbCulqi.isChecked) "Culqi" else "Transferencia Bancaria",
                subtotal = subtotal,
                shippingCost = shippingCost,
                total = total,
                status = "PENDING"
            )

            val result = orderRepository.createOrder(order)
            
            binding.loadingOverlay.visibility = View.GONE
            
            if (result.isSuccess) {
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("¡Pedido Realizado!")
                    .setMessage("Tu pedido ha sido procesado exitosamente. ID: ${result.getOrNull()}")
                    .setPositiveButton("Aceptar") { _, _ ->
                        cartManager.clearCart()
                        findNavController().navigate(R.id.action_paymentFragment_to_homeFragment)
                    }
                    .setCancelable(false)
                    .show()
            } else {
                Toast.makeText(requireContext(), "Error al procesar el pedido: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun formatPrice(price: Double): String {
        val format = NumberFormat.getCurrencyInstance(Locale("es", "PE"))
        return format.format(price)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
