package com.sanyaa.live.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.google.accompanist.pager.*
import com.sanyaa.live.data.model.Product
import com.sanyaa.live.data.repository.ProductRepository
import com.sanyaa.live.ui.theme.*
import com.sanyaa.live.viewmodel.CartViewModel
import com.sanyaa.live.viewmodel.WishlistViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.ViewModel
import androidx.lifecycle.SavedStateHandle

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    val productId: String = savedStateHandle["productId"] ?: ""
    val product: Product? = productRepository.getProductById(productId)
}

@OptIn(ExperimentalPagerApi::class)
@Composable
fun ProductDetailScreen(
    productId: String,
    onBack: () -> Unit,
    onBuyNow: () -> Unit,
    cartViewModel: CartViewModel = hiltViewModel(),
    detailViewModel: ProductDetailViewModel = hiltViewModel(),
    wishlistViewModel: WishlistViewModel = hiltViewModel()
) {
    val product = detailViewModel.product ?: return
    var selectedSize by remember { mutableStateOf(product.sizes.firstOrNull() ?: "") }
    var selectedColor by remember { mutableStateOf(product.colors.firstOrNull() ?: "") }
    var quantity by remember { mutableIntStateOf(1) }
    var addedToCart by remember { mutableStateOf(false) }
    val pagerState = rememberPagerState()
    val wishlistState by wishlistViewModel.uiState.collectAsState()
    val isWishlisted = product.id in wishlistState.wishlisted

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { wishlistViewModel.toggle(product.id) }) {
                        Icon(
                            if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = if (isWishlisted) RosePrimary else CharcoalDark
                        )
                    }
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IvoryWhite)
            )
        },
        bottomBar = {
            Surface(shadowElevation = 12.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            cartViewModel.addToCart(product, selectedSize, selectedColor)
                            addedToCart = true
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, RosePrimary)
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = RosePrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (addedToCart) "Added!" else "Add to Cart", color = RosePrimary)
                    }
                    Button(
                        onClick = {
                            cartViewModel.addToCart(product, selectedSize, selectedColor)
                            onBuyNow()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                    ) {
                        Text("Buy Now", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        },
        containerColor = IvoryWhite
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
        ) {
            // Image carousel
            Box(modifier = Modifier.fillMaxWidth().height(380.dp)) {
                HorizontalPager(
                    count = product.imageUrls.size.coerceAtLeast(1),
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    AsyncImage(
                        model = product.imageUrls.getOrNull(page),
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                if (product.imageUrls.size > 1) {
                    HorizontalPagerIndicator(
                        pagerState = pagerState,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp),
                        activeColor = RosePrimary,
                        inactiveColor = Color.White.copy(0.6f)
                    )
                }
                if (product.discountPercent > 0) {
                    Surface(
                        modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = RosePrimary
                    ) {
                        Text("${product.discountPercent}% OFF", style = MaterialTheme.typography.labelLarge, color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                }
            }

            Column(modifier = Modifier.padding(20.dp)) {
                // Brand & name
                Text(product.brand, style = MaterialTheme.typography.labelLarge, color = GrayMedium)
                Spacer(Modifier.height(4.dp))
                Text(product.name, style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(8.dp))

                // Rating
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(5) { i ->
                        Icon(
                            if (i < product.rating.toInt()) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = null,
                            tint = GoldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("${product.rating} · ${product.reviewCount} reviews", style = MaterialTheme.typography.bodyMedium, color = GrayMedium)
                }
                Spacer(Modifier.height(12.dp))

                // Price
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("₹${product.price.toInt()}", style = MaterialTheme.typography.displayMedium, color = RosePrimary)
                    if (product.originalPrice > product.price) {
                        Spacer(Modifier.width(12.dp))
                        Text("₹${product.originalPrice.toInt()}", style = MaterialTheme.typography.headlineMedium, color = GrayMedium, textDecoration = TextDecoration.LineThrough)
                        Spacer(Modifier.width(8.dp))
                        Surface(shape = RoundedCornerShape(6.dp), color = RoseSoft) {
                            Text("${product.discountPercent}% off", style = MaterialTheme.typography.labelLarge, color = RoseDeep,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                }

                if (product.stock <= 5 && product.stock > 0) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Hurry! Only ${product.stock} left in stock", style = MaterialTheme.typography.bodyMedium, color = WarningAmber)
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 16.dp), color = DividerColor)

                // Size selector
                if (product.sizes.isNotEmpty()) {
                    Text("Select Size", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        product.sizes.forEach { size ->
                            val isSelected = selectedSize == size
                            Surface(
                                modifier = Modifier.clickable { selectedSize = size }.size(44.dp),
                                shape = CircleShape,
                                color = if (isSelected) RosePrimary else SurfaceWhite,
                                border = BorderStroke(1.5.dp, if (isSelected) RosePrimary else GrayLight)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(size, style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) Color.White else CharcoalDark)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }

                // Color selector
                if (product.colors.isNotEmpty()) {
                    Text("Select Color", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        product.colors.forEach { colorHex ->
                            val color = try { Color(android.graphics.Color.parseColor(colorHex)) } catch (e: Exception) { GrayLight }
                            val isSelected = selectedColor == colorHex
                            Box(
                                modifier = Modifier.size(36.dp).clip(CircleShape)
                                    .background(color)
                                    .border(if (isSelected) 3.dp else 0.dp, RosePrimary, CircleShape)
                                    .clickable { selectedColor = colorHex }
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }

                Divider(color = DividerColor)
                Spacer(Modifier.height(16.dp))

                // Description
                Text("About this Product", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text(product.description, style = MaterialTheme.typography.bodyLarge, color = CharcoalMid)

                Spacer(Modifier.height(16.dp))

                // Delivery info
                Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = CreamSoft)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DeliveryRow(icon = Icons.Default.LocalShipping, text = "Free delivery on orders above ₹499")
                        DeliveryRow(icon = Icons.Default.Replay, text = "Easy 7-day returns")
                        DeliveryRow(icon = Icons.Default.Security, text = "100% authentic products")
                    }
                }

                Spacer(Modifier.height(100.dp))
            }
        }
    }
}

@Composable
private fun DeliveryRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = CharcoalMid)
    }
}
