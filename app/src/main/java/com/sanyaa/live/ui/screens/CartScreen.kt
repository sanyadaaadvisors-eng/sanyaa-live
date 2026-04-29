package com.sanyaa.live.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.sanyaa.live.data.model.CartItem
import com.sanyaa.live.ui.theme.*
import com.sanyaa.live.viewmodel.CartViewModel

@Composable
fun CartScreen(
    onBack: () -> Unit,
    onCheckout: () -> Unit,
    viewModel: CartViewModel = hiltViewModel()
) {
    val cartItems by viewModel.cartItems.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Cart", style = MaterialTheme.typography.headlineMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IvoryWhite)
            )
        },
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                Surface(shadowElevation = 12.dp) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal", style = MaterialTheme.typography.bodyLarge)
                            Text("₹${viewModel.getTotal().toInt()}", style = MaterialTheme.typography.titleLarge)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Delivery", style = MaterialTheme.typography.bodyLarge, color = GrayMedium)
                            Text(
                                if (viewModel.getTotal() >= 499) "FREE" else "₹49",
                                style = MaterialTheme.typography.titleMedium,
                                color = SuccessGreen
                            )
                        }
                        Divider(modifier = Modifier.padding(vertical = 8.dp), color = DividerColor)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "₹${(viewModel.getTotal() + if (viewModel.getTotal() >= 499) 0 else 49).toInt()}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = RosePrimary
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = onCheckout,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                        ) {
                            Text("Proceed to Pay", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 6.dp))
                        }
                    }
                }
            }
        },
        containerColor = IvoryWhite
    ) { padding ->
        if (cartItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ShoppingCartCheckout, contentDescription = null, modifier = Modifier.size(80.dp), tint = RoseLight)
                    Spacer(Modifier.height(16.dp))
                    Text("Your cart is empty", style = MaterialTheme.typography.headlineMedium, color = GrayMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("Add some beautiful items!", style = MaterialTheme.typography.bodyLarge, color = GrayMedium)
                    Spacer(Modifier.height(24.dp))
                    Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)) {
                        Text("Start Shopping")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Coupon hint
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = RoseSoft)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocalOffer, contentDescription = null, tint = RoseDeep, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Apply code LIVEEXCLUSIVE15 at payment for extra 15% off!", style = MaterialTheme.typography.bodyMedium, color = RoseDeep)
                        }
                    }
                }
                items(cartItems, key = { it.product.id }) { item ->
                    CartItemCard(
                        item = item,
                        onRemove = { viewModel.removeItem(item.product.id) },
                        onIncrement = { viewModel.updateQty(item.product.id, item.quantity + 1) },
                        onDecrement = { viewModel.updateQty(item.product.id, item.quantity - 1) }
                    )
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
private fun CartItemCard(
    item: CartItem,
    onRemove: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            AsyncImage(
                model = item.product.imageUrls.firstOrNull(),
                contentDescription = item.product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(90.dp).clip(RoundedCornerShape(10.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(item.product.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Remove", tint = GrayMedium, modifier = Modifier.size(16.dp))
                    }
                }
                if (item.selectedSize.isNotEmpty()) {
                    Text("Size: ${item.selectedSize}", style = MaterialTheme.typography.bodyMedium, color = GrayMedium)
                }
                Spacer(Modifier.height(4.dp))
                Text("₹${item.product.price.toInt()}", style = MaterialTheme.typography.titleLarge, color = RosePrimary)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = GraySoft
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onDecrement, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                            }
                            Text("${item.quantity}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 8.dp))
                            IconButton(onClick = onIncrement, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text("₹${(item.product.price * item.quantity).toInt()}", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}
