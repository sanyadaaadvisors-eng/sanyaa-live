package com.sanyaa.live.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.sanyaa.live.data.model.Product
import com.sanyaa.live.ui.theme.*
import com.sanyaa.live.viewmodel.LiveViewModel

@Composable
fun LiveScreen(
    onBack: () -> Unit,
    onProductClick: (String) -> Unit,
    viewModel: LiveViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val session = uiState.session ?: return

    // Pulse animation for LIVE indicator
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 1.3f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "pulse"
    )

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF0D0108))
    ) {
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(Modifier.width(4.dp))
            AsyncImage(
                model = session.hostAvatar,
                contentDescription = session.hostName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(36.dp).clip(CircleShape)
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(session.hostName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text("${session.viewerCount} watching", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(0.7f))
            }
            // LIVE badge
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = LiveRed
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier.size(8.dp).scale(pulseScale).background(Color.White, CircleShape)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("LIVE", style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
            }
        }

        // Video player area - Facebook Live deep link
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(Color(0xFF1A0A0F))
        ) {
            // Thumbnail / preview
            AsyncImage(
                model = "https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=800",
                contentDescription = "Live preview",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(0.4f)))

            // Watch on Facebook CTA
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF1877F2),
                    modifier = Modifier.size(64.dp).clickable {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(session.facebookLiveUrl))
                        context.startActivity(intent)
                    }
                ) {
                    Icon(
                        Icons.Default.PlayArrow,
                        contentDescription = "Watch Live",
                        tint = Color.White,
                        modifier = Modifier.padding(12.dp).fillMaxSize()
                    )
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(session.facebookLiveUrl))
                        context.startActivity(intent)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1877F2)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Watch Live on Facebook", style = MaterialTheme.typography.labelLarge)
                }
            }

            // Title overlay
            Box(
                modifier = Modifier.align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(0.8f))))
                    .padding(16.dp)
            ) {
                Text(session.title, style = MaterialTheme.typography.headlineMedium, color = Color.White)
            }
        }

        // Scrollable bottom content
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(IvoryWhite),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // Offer banner
            session.offer?.let { offer ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = RoseDeep)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocalOffer, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("🔥 LIVE EXCLUSIVE OFFER", style = MaterialTheme.typography.labelLarge, color = GoldLight)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(offer.description, style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, GoldLight)
                                ) {
                                    Text(
                                        offer.code,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GoldLight,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                if (uiState.offerTimeLeft.isNotEmpty()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Timer, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Ends in ${uiState.offerTimeLeft}", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Currently featured product
            uiState.liveSync?.let { sync ->
                item {
                    Spacer(Modifier.height(4.dp))
                    Text("🎯 On Screen Now", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(horizontal = 16.dp))
                    Spacer(Modifier.height(8.dp))
                    uiState.currentProduct?.let { product ->
                        LiveProductCard(
                            product = product,
                            stockLeft = sync.stockLeft,
                            flashPrice = sync.flashPrice,
                            onBuyNow = { onProductClick(product.id) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }

            // All featured products
            if (uiState.featuredProducts.size > 1) {
                item {
                    Text("Featured in this Live", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(horizontal = 16.dp))
                    Spacer(Modifier.height(8.dp))
                }
                items(uiState.featuredProducts) { product ->
                    LiveProductListItem(
                        product = product,
                        isHighlighted = product.id == uiState.liveSync?.productId,
                        onClick = { onProductClick(product.id) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveProductCard(
    product: Product,
    stockLeft: Int,
    flashPrice: Double?,
    onBuyNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "highlight")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
        label = "alpha"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.dp, RosePrimary.copy(alpha = alpha)),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            AsyncImage(
                model = product.imageUrls.firstOrNull(),
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(100.dp).clip(RoundedCornerShape(12.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Row {
                    Text(
                        "₹${(flashPrice ?: product.price).toInt()}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = RosePrimary
                    )
                    if (flashPrice != null) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "₹${product.price.toInt()}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = GrayMedium,
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                if (stockLeft <= 10) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Only $stockLeft left!", style = MaterialTheme.typography.labelMedium, color = WarningAmber)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onBuyNow,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Buy Now", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun LiveProductListItem(
    product: Product,
    isHighlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        border = if (isHighlighted) BorderStroke(1.5.dp, RosePrimary) else null,
        colors = CardDefaults.cardColors(containerColor = if (isHighlighted) RoseSoft else SurfaceWhite)
    ) {
        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = product.imageUrls.firstOrNull(),
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(60.dp).clip(RoundedCornerShape(8.dp))
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("₹${product.price.toInt()}", style = MaterialTheme.typography.titleLarge, color = RosePrimary)
            }
            if (isHighlighted) {
                Surface(shape = RoundedCornerShape(6.dp), color = RosePrimary) {
                    Text("NOW", style = MaterialTheme.typography.labelMedium, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                }
            } else {
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = GrayMedium)
            }
        }
    }
}
