package com.sanyaa.live.data.repository

import com.sanyaa.live.data.model.Product
import com.sanyaa.live.data.model.LiveSession
import com.sanyaa.live.data.model.LiveProductSync
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepository @Inject constructor() {

    private val _products = MutableStateFlow(MockData.products)
    val products: Flow<List<Product>> = _products.asStateFlow()

    private val _liveSession = MutableStateFlow(MockData.liveSessions.firstOrNull())
    val liveSession: Flow<LiveSession?> = _liveSession.asStateFlow()

    private val _liveSync = MutableStateFlow(
        LiveProductSync(productId = "p1", highlightedAt = System.currentTimeMillis(), stockLeft = 12)
    )
    val liveSync: Flow<LiveProductSync> = _liveSync.asStateFlow()

    fun getProductById(id: String): Product? = _products.value.find { it.id == id }

    fun getProductsByCategory(category: String): Flow<List<Product>> =
        _products.map { list -> list.filter { it.category == category } }

    fun getTrendingProducts(): Flow<List<Product>> =
        _products.map { list -> list.filter { it.isTrending } }

    fun getNewArrivals(): Flow<List<Product>> =
        _products.map { list -> list.filter { it.isNew } }

    fun searchProducts(query: String): Flow<List<Product>> =
        _products.map { list ->
            list.filter { p ->
                p.name.contains(query, ignoreCase = true) ||
                p.category.contains(query, ignoreCase = true) ||
                p.tags.any { it.contains(query, ignoreCase = true) }
            }
        }

    fun syncLiveProduct(productId: String, stock: Int) {
        _liveSync.value = LiveProductSync(
            productId = productId,
            highlightedAt = System.currentTimeMillis(),
            stockLeft = stock
        )
    }
}
