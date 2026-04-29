package com.sanyaa.live.ui.components

import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.sanyaa.live.data.model.Product
import com.sanyaa.live.ui.theme.*

@Composable
fun ProductCard(
    product: Product,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false
) {
    var isWishlisted by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(if (isHighlighted) 8.dp else 2.dp),
        border = if (isHighlighted) BorderStroke(2.dp, RosePrimary) else null,
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Box {
            Column {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                    AsyncImage(
                        model = product.imageUrls.firstOrNull(),
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    )
                    // Gradient overlay
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .align(Alignment.BottomCenter)
                            .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.3f))))
                    )
                    // Discount badge
                    if (product.discountPercent > 0) {
                        Surface(
                            modifier = Modifier.padding(8.dp).align(Alignment.TopStart),
                            shape = RoundedCornerShape(6.dp),
                            color = RosePrimary
                        ) {
                            Text(
                                text = "${product.discountPercent}% OFF",
                                style = MaterialTheme.typography.labelMedium,
                                color = SurfaceWhite,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    // New badge
                    if (product.isNew) {
                        Surface(
                            modifier = Modifier.padding(8.dp).align(Alignment.TopStart),
                            shape = RoundedCornerShape(6.dp),
                            color = GoldPrimary
                        ) {
                            Text(
                                text = "NEW",
                                style = MaterialTheme.typography.labelMedium,
                                color = SurfaceWhite,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    // Live highlight pulse
                    if (isHighlighted) {
                        Surface(
                            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                            shape = RoundedCornerShape(6.dp),
                            color = LiveRed
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(6.dp)
                                        .background(SurfaceWhite, CircleShape)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("LIVE", style = MaterialTheme.typography.labelMedium, color = SurfaceWhite)
                            }
                        }
                    }
                    // Wishlist button
                    IconButton(
                        onClick = { isWishlisted = !isWishlisted },
                        modifier = Modifier.align(Alignment.BottomEnd)
                    ) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = if (isWishlisted) RosePrimary else SurfaceWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = product.brand,
                        style = MaterialTheme.typography.labelMedium,
                        color = GrayMedium
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = CharcoalDark,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "${product.rating} (${product.reviewCount})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = GrayMedium
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "₹${product.price.toInt()}",
                            style = MaterialTheme.typography.titleLarge,
                            color = RosePrimary
                        )
                        if (product.originalPrice > product.price) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "₹${product.originalPrice.toInt()}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GrayMedium,
                                textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        FilledIconButton(
                            onClick = onAddToCart,
                            modifier = Modifier.size(32.dp),
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = RosePrimary)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add to cart", tint = SurfaceWhite, modifier = Modifier.size(18.dp))
                        }
                    }
                    if (product.stock <= 5 && product.stock > 0) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Only ${product.stock} left!",
                            style = MaterialTheme.typography.labelMedium,
                            color = WarningAmber
                        )
                    }
                }
            }
        }
    }
}
