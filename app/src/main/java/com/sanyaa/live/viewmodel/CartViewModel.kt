package com.sanyaa.live.viewmodel

import androidx.lifecycle.ViewModel
import com.sanyaa.live.data.model.CartItem
import com.sanyaa.live.data.model.Product
import com.sanyaa.live.data.repository.CartRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository
) : ViewModel() {

    val cartItems: StateFlow<List<CartItem>> = cartRepository.cartItems

    fun addToCart(product: Product, size: String, color: String) {
        cartRepository.addToCart(product, size, color)
    }

    fun removeItem(productId: String) = cartRepository.removeFromCart(productId)

    fun updateQty(productId: String, qty: Int) = cartRepository.updateQuantity(productId, qty)

    fun getTotal(): Double = cartRepository.getTotal()

    fun getItemCount(): Int = cartRepository.getItemCount()

    fun clearCart() = cartRepository.clearCart()
}
