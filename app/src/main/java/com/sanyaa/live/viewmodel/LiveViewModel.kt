package com.sanyaa.live.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sanyaa.live.data.model.*
import com.sanyaa.live.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LiveUiState(
    val session: LiveSession? = null,
    val currentProduct: Product? = null,
    val featuredProducts: List<Product> = emptyList(),
    val liveSync: LiveProductSync? = null,
    val viewerCount: Int = 0,
    val timeLeft: Long = 0L,
    val offerTimeLeft: String = ""
)

@HiltViewModel
class LiveViewModel @Inject constructor(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LiveUiState())
    val uiState: StateFlow<LiveUiState> = _uiState.asStateFlow()

    init {
        loadLiveSession()
        simulateLiveSync()
    }

    private fun loadLiveSession() {
        viewModelScope.launch {
            combine(
                productRepository.liveSession,
                productRepository.liveSync
            ) { session, sync ->
                val current = session?.currentProductId?.let { productRepository.getProductById(it) }
                val featured = session?.featuredProductIds?.mapNotNull { productRepository.getProductById(it) } ?: emptyList()
                _uiState.value = _uiState.value.copy(
                    session = session,
                    currentProduct = current,
                    featuredProducts = featured,
                    liveSync = sync,
                    viewerCount = session?.viewerCount ?: 0
                )
            }.collect()
        }
    }

    private fun simulateLiveSync() {
        viewModelScope.launch {
            val productCycle = listOf("p1", "p5", "p2", "p4")
            val stockCycle = listOf(12, 5, 8, 35)
            var index = 0
            while (true) {
                delay(15000)
                productRepository.syncLiveProduct(productCycle[index % productCycle.size], stockCycle[index % stockCycle.size])
                index++
            }
        }
        // Countdown timer
        viewModelScope.launch {
            while (true) {
                val session = _uiState.value.session
                val offer = session?.offer
                if (offer != null) {
                    val remaining = (offer.expiresAt - System.currentTimeMillis()) / 1000
                    if (remaining > 0) {
                        val h = remaining / 3600
                        val m = (remaining % 3600) / 60
                        val s = remaining % 60
                        _uiState.value = _uiState.value.copy(
                            offerTimeLeft = if (h > 0) "%02d:%02d:%02d".format(h, m, s)
                                           else "%02d:%02d".format(m, s)
                        )
                    }
                }
                delay(1000)
            }
        }
    }
}
