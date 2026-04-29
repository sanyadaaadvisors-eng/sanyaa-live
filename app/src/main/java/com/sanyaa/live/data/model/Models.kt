package com.sanyaa.live.data.model

data class Product(
    val id: String = "",
    val name: String = "",
    val brand: String = "",
    val price: Double = 0.0,
    val originalPrice: Double = 0.0,
    val imageUrls: List<String> = emptyList(),
    val category: String = "",
    val sizes: List<String> = emptyList(),
    val colors: List<String> = emptyList(),
    val description: String = "",
    val stock: Int = 0,
    val rating: Float = 0f,
    val reviewCount: Int = 0,
    val isNew: Boolean = false,
    val isTrending: Boolean = false,
    val tags: List<String> = emptyList()
) {
    val discountPercent: Int
        get() = if (originalPrice > 0) ((originalPrice - price) / originalPrice * 100).toInt() else 0
}

data class CartItem(
    val product: Product,
    val quantity: Int = 1,
    val selectedSize: String = "",
    val selectedColor: String = ""
)

data class LiveSession(
    val id: String = "",
    val title: String = "",
    val hostName: String = "",
    val hostAvatar: String = "",
    val facebookLiveUrl: String = "",
    val viewerCount: Int = 0,
    val isActive: Boolean = false,
    val currentProductId: String = "",
    val featuredProductIds: List<String> = emptyList(),
    val startedAt: Long = 0L,
    val offer: LiveOffer? = null
)

data class LiveOffer(
    val description: String = "",
    val discountPercent: Int = 0,
    val expiresAt: Long = 0L,
    val code: String = ""
)

data class LiveProductSync(
    val productId: String = "",
    val highlightedAt: Long = 0L,
    val stockLeft: Int = 0,
    val flashPrice: Double? = null
)

data class Order(
    val id: String = "",
    val items: List<CartItem> = emptyList(),
    val totalAmount: Double = 0.0,
    val upiId: String = "",
    val upiRef: String = "",
    val status: OrderStatus = OrderStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis()
)

enum class OrderStatus { PENDING, PAID, SHIPPED, DELIVERED, CANCELLED }

data class Category(
    val id: String,
    val name: String,
    val emoji: String,
    val imageUrl: String = ""
)

data class Banner(
    val id: String,
    val imageUrl: String,
    val title: String,
    val subtitle: String,
    val actionLabel: String = "Shop Now"
)
