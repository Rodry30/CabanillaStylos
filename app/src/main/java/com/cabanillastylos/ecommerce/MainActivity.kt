package com.cabanillastylos.ecommerce

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.navigation.NavigationView
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        drawerLayout = findViewById(R.id.drawerLayout)
        val navView: NavigationView = findViewById(R.id.navView)

        // Configurar Navigation Component
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        // Configurar NavigationView con NavController
        // Nota: Esto requiere que los IDs del menú coincidan con los IDs del grafo de navegación
        // Si no coinciden, manejaremos los clics manualmente como en HomeFragment
        setupDrawerNavigation(navView)

        // Listener para bloquear/desbloquear el drawer según el destino
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.cartFragment, R.id.paymentFragment -> { // Asumiendo que paymentFragment es el ID
                    drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)
                }
                else -> {
                    drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED)
                }
            }
        }
    }

    private fun setupDrawerNavigation(navView: NavigationView) {
        navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> navController.navigate(R.id.homeFragment)
                // Para categorías, podríamos necesitar una lógica especial si queremos pasar argumentos
                // Por ahora, si los IDs del menú no coinciden con destinos directos,
                // podemos manejar la navegación manualmente aquí.
                // Sin embargo, para mantener la consistencia con lo que tenía el usuario:
                R.id.nav_dining -> navigateToCategory("comedores", "Comedores")
                R.id.nav_chairs -> navigateToCategory("sillas", "Sillas")
                R.id.nav_sofas -> navigateToCategory("sofas", "Sofás")
                R.id.nav_contact -> handleContactNavigation()
            }
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
    }

    private fun navigateToCategory(id: String, name: String) {
        // Navegar al fragmento de lista de productos
        // Necesitamos asegurarnos de que estamos en el grafo correcto o usar una acción global
        // Si usamos una acción global en nav_graph.xml sería ideal.
        // Si no, intentamos navegar directamente al destino.
        val bundle = Bundle().apply {
            putString("categoryId", id)
            putString("categoryName", name)
        }
        navController.navigate(R.id.productListFragment, bundle)
    }

    private fun handleContactNavigation() {
        // If we're already on HomeFragment, scroll to footer
        if (navController.currentDestination?.id == R.id.homeFragment) {
            val navHostFragment = supportFragmentManager
                .findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
            val currentFragment = navHostFragment?.childFragmentManager?.fragments?.firstOrNull()
            if (currentFragment is com.cabanillastylos.ecommerce.presentation.ui.home.dashboard.HomeFragment) {
                currentFragment.scrollToFooter()
            }
        } else {
            // Navigate to home first, then scroll
            navController.navigate(R.id.homeFragment)
            // Post a delayed scroll to ensure the fragment is fully loaded
            drawerLayout.postDelayed({
                val navHostFragment = supportFragmentManager
                    .findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
                val currentFragment = navHostFragment?.childFragmentManager?.fragments?.firstOrNull()
                if (currentFragment is com.cabanillastylos.ecommerce.presentation.ui.home.dashboard.HomeFragment) {
                    currentFragment.scrollToFooter()
                }
            }, 300)
        }
    }

    fun openDrawer() {
        if (::drawerLayout.isInitialized) {
            drawerLayout.openDrawer(GravityCompat.START)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
    
    override fun onBackPressed() {
        if (::drawerLayout.isInitialized && drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}