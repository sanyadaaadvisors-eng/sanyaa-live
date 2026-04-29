package com.sanyaa.live.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sanyaa.live.data.model.Product
import com.sanyaa.live.data.repository.ProductRepository
import com.sanyaa.live.data.repository.WishlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WishlistUiState(
    val products: List<Product> = emptyList(),
    val wishlisted: Set<String> = emptySet()
)

@HiltViewModel
class WishlistViewModel @Inject constructor(
    private val wishlistRepository: WishlistRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WishlistUiState())
    val uiState: StateFlow<WishlistUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                wishlistRepository.wishlisted,
                productRepository.products
            ) { ids, allProducts ->
                _uiState.value = WishlistUiState(
                    products = allProducts.filter { it.id in ids },
                    wishlisted = ids
                )
            }.collect()
        }
    }

    fun toggle(productId: String) {
        wishlistRepository.toggle(productId)
    }

    fun isWishlisted(productId: String): Boolean = wishlistRepository.isWishlisted(productId)
}
