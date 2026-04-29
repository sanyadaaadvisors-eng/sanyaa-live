package com.sanyaa.live.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.google.accompanist.pager.*
import com.sanyaa.live.data.model.Category
import com.sanyaa.live.data.model.LiveSession
import com.sanyaa.live.data.model.Product
import com.sanyaa.live.ui.components.ProductCard
import com.sanyaa.live.ui.theme.*
import com.sanyaa.live.viewmodel.HomeViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalPagerApi::class)
@Composable
fun HomeScreen(
    onProductClick: (String) -> Unit,
    onLiveClick: () -> Unit,
    onCartClick: () -> Unit,
    onSearchClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val pagerState = rememberPagerState()
    var searchActive by remember { mutableStateOf(false) }

    LaunchedEffect(pagerState) {
        while (true) {
            delay(4000)
            val next = (pagerState.currentPage + 1) % uiState.banners.size.coerceAtLeast(1)
            pagerState.animateScrollToPage(next)
        }
    }

    Scaffold(
        topBar = {
            if (searchActive) {
                TopAppBar(
                    title = {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = { viewModel.setSearchQuery(it) },
                            placeholder = { Text("Search kurtas, sarees...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RosePrimary,
                                unfocusedBorderColor = GrayLight
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            searchActive = false
                            viewModel.setSearchQuery("")
                        }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Close search")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = IvoryWhite)
                )
            } else {
                TopAppBar(
                    title = {
                        Column {
                            Text("Sanyaa", style = MaterialTheme.typography.headlineMedium, color = RosePrimary)
                            Text("Live Fashion", style = MaterialTheme.typography.labelMedium, color = GrayMedium)
                        }
                    },
                    actions = {
                        IconButton(onClick = { searchActive = true }) {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = CharcoalDark)
                        }
                        IconButton(onClick = onCartClick) {
                            BadgedBox(badge = {
                                if (uiState.cartCount > 0) Badge { Text("${uiState.cartCount}") }
                            }) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = "Cart", tint = CharcoalDark)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = IvoryWhite)
                )
            }
        },
        containerColor = IvoryWhite
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            // Live Banner (if active)
            uiState.liveSession?.let { session ->
                if (session.isActive) {
                    item { LiveBanner(session = session, onJoin = onLiveClick) }
                }
            }

            // Hero carousel
            if (uiState.banners.isNotEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(220.dp)) {
                        HorizontalPager(
                            count = uiState.banners.size,
                            state = pagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            val banner = uiState.banners[page]
                            Box(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp).clip(RoundedCornerShape(20.dp))) {
                                AsyncImage(
                                    model = banner.imageUrl,
                                    contentDescription = banner.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(modifier = Modifier.fillMaxSize().background(
                                    Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(0.6f)))
                                ))
                                Column(
                                    modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
                                ) {
                                    Text(banner.title, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                                    Text(banner.subtitle, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(0.85f))
                                    Spacer(Modifier.height(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = RosePrimary,
                                        modifier = Modifier.clickable { }
                                    ) {
                                        Text(
                                            banner.actionLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                        HorizontalPagerIndicator(
                            pagerState = pagerState,
                            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
                            activeColor = RosePrimary,
                            inactiveColor = Color.White.copy(0.5f),
                            indicatorWidth = 6.dp,
                            indicatorHeight = 6.dp
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }

            // Categories
            item {
                Text(
                    "Shop by Category",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(12.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    item {
                        CategoryChip(
                            category = Category("all", "All", "🛍️"),
                            isSelected = uiState.selectedCategory == "all",
                            onClick = { viewModel.selectCategory("all") }
                        )
                    }
                    items(uiState.categories) { cat ->
                        CategoryChip(
                            category = cat,
                            isSelected = uiState.selectedCategory == cat.id,
                            onClick = { viewModel.selectCategory(cat.id) }
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            // Trending section
            if (uiState.trendingProducts.isNotEmpty() && uiState.selectedCategory == "all") {
                item {
                    SectionHeader(title = "Trending Now 🔥", onSeeAll = {})
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        items(uiState.trendingProducts) { product ->
                            ProductCard(
                                product = product,
                                onClick = { onProductClick(product.id) },
                                onAddToCart = { onProductClick(product.id) },
                                modifier = Modifier.width(180.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }

            // New Arrivals
            if (uiState.newArrivals.isNotEmpty() && uiState.selectedCategory == "all") {
                item {
                    SectionHeader(title = "New Arrivals ✨", onSeeAll = {})
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        items(uiState.newArrivals) { product ->
                            ProductCard(
                                product = product,
                                onClick = { onProductClick(product.id) },
                                onAddToCart = { onProductClick(product.id) },
                                modifier = Modifier.width(180.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }

            // All / filtered products grid
            item {
                SectionHeader(
                    title = if (uiState.selectedCategory == "all") "All Products" else
                        uiState.categories.find { it.id == uiState.selectedCategory }?.name ?: "Products",
                    onSeeAll = null
                )
                Spacer(Modifier.height(8.dp))
            }
            val filtered = viewModel.getFilteredProducts()
            items(filtered.chunked(2)) { row ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { product ->
                        ProductCard(
                            product = product,
                            onClick = { onProductClick(product.id) },
                            onAddToCart = { onProductClick(product.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun LiveBanner(session: LiveSession, onJoin: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).clickable(onClick = onJoin),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A0A0F))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                AsyncImage(
                    model = session.hostAvatar,
                    contentDescription = session.hostName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(50.dp).clip(CircleShape)
                )
                Surface(
                    modifier = Modifier.align(Alignment.BottomEnd),
                    shape = CircleShape,
                    color = LiveRed
                ) {
                    Text("LIVE", style = MaterialTheme.typography.labelMedium, color = Color.White,
                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(session.title, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${session.viewerCount} watching · ${session.hostName}", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(0.7f))
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onJoin,
                colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text("Join", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun CategoryChip(category: Category, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = if (isSelected) RosePrimary else SurfaceWhite,
        border = if (!isSelected) BorderStroke(1.dp, GrayLight) else null,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(category.emoji, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.width(4.dp))
            Text(
                category.name,
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) SurfaceWhite else CharcoalDark
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String, onSeeAll: (() -> Unit)?) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        if (onSeeAll != null) {
            TextButton(onClick = onSeeAll) {
                Text("See All", style = MaterialTheme.typography.labelLarge, color = RosePrimary)
            }
        }
    }
}
