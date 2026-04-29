package com.sanyaa.live.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sanyaa.live.data.model.*
import com.sanyaa.live.data.repository.CartRepository
import com.sanyaa.live.data.repository.MockData
import com.sanyaa.live.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val banners: List<Banner> = emptyList(),
    val categories: List<Category> = emptyList(),
    val trendingProducts: List<Product> = emptyList(),
    val newArrivals: List<Product> = emptyList(),
    val allProducts: List<Product> = emptyList(),
    val liveSession: LiveSession? = null,
    val cartCount: Int = 0,
    val selectedCategory: String = "all",
    val searchQuery: String = "",
    val isSearchActive: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                productRepository.products,
                productRepository.liveSession,
                cartRepository.cartItems
            ) { products, liveSession, cartItems ->
                _uiState.value = _uiState.value.copy(
                    banners = MockData.banners,
                    categories = MockData.categories,
                    trendingProducts = products.filter { it.isTrending },
                    newArrivals = products.filter { it.isNew },
                    allProducts = products,
                    liveSession = liveSession,
                    cartCount = cartItems.sumOf { it.quantity }
                )
            }.collect()
        }
    }

    fun selectCategory(categoryId: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = categoryId)
    }

    fun setSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun toggleSearch(active: Boolean) {
        _uiState.value = _uiState.value.copy(isSearchActive = active)
    }

    fun getFilteredProducts(): List<Product> {
        val state = _uiState.value
        val base = if (state.searchQuery.isNotBlank()) {
            state.allProducts.filter { p ->
                p.name.contains(state.searchQuery, ignoreCase = true) ||
                p.category.contains(state.searchQuery, ignoreCase = true) ||
                p.tags.any { it.contains(state.searchQuery, ignoreCase = true) }
            }
        } else if (state.selectedCategory == "all") {
            state.allProducts
        } else {
            state.allProducts.filter { it.category == state.selectedCategory }
        }
        return base
    }
}
