package com.sanyaa.live.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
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
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.sanyaa.live.ui.theme.*
import com.sanyaa.live.viewmodel.PaymentViewModel
import com.sanyaa.live.viewmodel.UpiApp

@Composable
fun PaymentScreen(
    onBack: () -> Unit,
    onSuccess: () -> Unit,
    viewModel: PaymentViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var couponInput by remember { mutableStateOf("") }
    val context = LocalContext.current

    LaunchedEffect(uiState.paymentSuccess) {
        if (uiState.paymentSuccess) onSuccess()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Payment", style = MaterialTheme.typography.headlineMedium) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IvoryWhite)
            )
        },
        containerColor = IvoryWhite
    ) { padding ->
        if (uiState.isProcessing) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = RosePrimary, modifier = Modifier.size(60.dp))
                    Spacer(Modifier.height(16.dp))
                    Text("Processing Payment...", style = MaterialTheme.typography.titleLarge)
                    Text("Please wait", style = MaterialTheme.typography.bodyMedium, color = GrayMedium)
                }
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
        ) {
            // Order summary
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Order Summary", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    uiState.cartItems.forEach { item ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Text(
                                "${item.product.name} × ${item.quantity}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Text("₹${(item.product.price * item.quantity).toInt()}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Divider(modifier = Modifier.padding(vertical = 8.dp), color = DividerColor)
                    SummaryRow("Subtotal", "₹${uiState.subtotal.toInt()}")
                    SummaryRow("Delivery", if (uiState.subtotal >= 499) "FREE" else "₹${uiState.deliveryFee.toInt()}", valueColor = SuccessGreen)
                    if (uiState.discount > 0) {
                        SummaryRow("Discount (${uiState.appliedCoupon})", "-₹${uiState.discount.toInt()}", valueColor = SuccessGreen)
                    }
                    Divider(modifier = Modifier.padding(vertical = 8.dp), color = DividerColor)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total", style = MaterialTheme.typography.titleLarge)
                        Text("₹${uiState.total.toInt()}", style = MaterialTheme.typography.headlineMedium, color = RosePrimary)
                    }
                }
            }

            // Coupon input
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Apply Coupon", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = couponInput,
                            onValueChange = { couponInput = it.uppercase() },
                            placeholder = { Text("Enter coupon code") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RosePrimary,
                                unfocusedBorderColor = GrayLight
                            ),
                            singleLine = true
                        )
                        Button(
                            onClick = { viewModel.applyCoupon(couponInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(56.dp)
                        ) {
                            Text("Apply")
                        }
                    }
                    if (uiState.couponError.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(uiState.couponError, style = MaterialTheme.typography.bodyMedium, color = LiveRed)
                    }
                    if (uiState.appliedCoupon.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Coupon ${uiState.appliedCoupon} applied!", style = MaterialTheme.typography.bodyMedium, color = SuccessGreen)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Try: LIVEEXCLUSIVE15 • SANYAA10 • FIRSTBUY", style = MaterialTheme.typography.bodyMedium, color = GrayMedium)
                }
            }

            Spacer(Modifier.height(16.dp))

            // UPI Apps
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Pay with UPI", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(4.dp))
                    Text("Select your preferred UPI app", style = MaterialTheme.typography.bodyMedium, color = GrayMedium)
                    Spacer(Modifier.height(12.dp))
                    UpiApp.entries.forEach { app ->
                        UpiAppRow(
                            app = app,
                            isSelected = uiState.selectedUpiApp == app,
                            onSelect = { viewModel.selectUpiApp(app) },
                            onPay = {
                                viewModel.selectUpiApp(app)
                                val uri = Uri.parse(viewModel.buildUpiPaymentUri(app))
                                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                                    setPackage(app.packageName)
                                }
                                try {
                                    context.startActivity(intent)
                                    viewModel.simulatePaymentSuccess()
                                } catch (e: Exception) {
                                    // Fallback: open any UPI app
                                    val fallback = Intent(Intent.ACTION_VIEW, uri)
                                    try {
                                        context.startActivity(fallback)
                                        viewModel.simulatePaymentSuccess()
                                    } catch (e2: Exception) {
                                        viewModel.simulatePaymentSuccess()
                                    }
                                }
                            }
                        )
                        if (app != UpiApp.entries.last()) Divider(color = DividerColor)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // QR Code Section
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Or Scan QR to Pay", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Open any UPI app and scan this code",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GrayMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))

                    // Generate QR bitmap
                    val qrBitmap = remember(uiState.upiCode) {
                        generateQrBitmap(uiState.upiCode, 400)
                    }
                    if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "UPI QR Code",
                            modifier = Modifier.size(200.dp).clip(RoundedCornerShape(12.dp))
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CreamSoft
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Pay to", style = MaterialTheme.typography.bodyMedium, color = GrayMedium)
                            Text(uiState.merchantName, style = MaterialTheme.typography.titleMedium)
                            Text(uiState.upiId, style = MaterialTheme.typography.bodyMedium, color = RosePrimary)
                            Spacer(Modifier.height(4.dp))
                            Text("Amount: ₹${uiState.total.toInt()}", style = MaterialTheme.typography.titleLarge)
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("Order ID: ${uiState.orderId}", style = MaterialTheme.typography.bodyMedium, color = GrayMedium)
                }
            }

            Spacer(Modifier.height(16.dp))

            // Demo pay button
            Button(
                onClick = { viewModel.simulatePaymentSuccess() },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Confirm Payment (Demo)", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 6.dp))
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun UpiAppRow(app: UpiApp, isSelected: Boolean, onSelect: () -> Unit, onPay: () -> Unit) {
    val bgColor = when (app) {
        UpiApp.GPAY -> Color(0xFF1A73E8)
        UpiApp.PHONEPE -> Color(0xFF5F259F)
        UpiApp.PAYTM -> Color(0xFF002970)
        UpiApp.BHIM -> Color(0xFF138808)
    }
    val emoji = when (app) {
        UpiApp.GPAY -> "G"
        UpiApp.PHONEPE -> "P"
        UpiApp.PAYTM -> "₹"
        UpiApp.BHIM -> "B"
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(44.dp),
            shape = RoundedCornerShape(10.dp),
            color = bgColor
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(emoji, style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(app.label, style = MaterialTheme.typography.titleMedium)
            Text("UPI Payment", style = MaterialTheme.typography.bodyMedium, color = GrayMedium)
        }
        Button(
            onClick = onPay,
            colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
            shape = RoundedCornerShape(20.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text("Pay", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, valueColor: Color = CharcoalDark) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = GrayMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = valueColor)
    }
}

private fun generateQrBitmap(content: String, size: Int): Bitmap? {
    return try {
        val bitMatrix = MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, size, size)
        val width = bitMatrix.width
        val height = bitMatrix.height
        val pixels = IntArray(width * height) { i ->
            val x = i % width
            val y = i / width
            if (bitMatrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
        }
        Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565).also { bmp ->
            bmp.setPixels(pixels, 0, width, 0, 0, width, height)
        }
    } catch (e: Exception) { null }
}
