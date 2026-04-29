package com.sanyaa.live.data.repository

import com.sanyaa.live.data.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WishlistRepository @Inject constructor() {

    private val _wishlisted = MutableStateFlow<Set<String>>(emptySet())
    val wishlisted: StateFlow<Set<String>> = _wishlisted.asStateFlow()

    fun toggle(productId: String) {
        val current = _wishlisted.value
        _wishlisted.value = if (productId in current) current - productId else current + productId
    }

    fun isWishlisted(productId: String): Boolean = productId in _wishlisted.value
}
