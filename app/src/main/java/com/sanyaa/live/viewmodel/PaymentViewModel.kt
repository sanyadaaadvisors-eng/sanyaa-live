package com.sanyaa.live.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sanyaa.live.data.model.CartItem
import com.sanyaa.live.data.model.Order
import com.sanyaa.live.data.model.OrderStatus
import com.sanyaa.live.data.repository.CartRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

enum class UpiApp(val label: String, val packageName: String, val iconRes: String) {
    GPAY("Google Pay", "com.google.android.apps.nbu.paisa.user", "gpay"),
    PHONEPE("PhonePe", "com.phonepe.app", "phonepe"),
    PAYTM("Paytm", "net.one97.paytm", "paytm"),
    BHIM("BHIM", "in.org.npci.upiapp", "bhim")
}

data class PaymentUiState(
    val cartItems: List<CartItem> = emptyList(),
    val subtotal: Double = 0.0,
    val deliveryFee: Double = 49.0,
    val discount: Double = 0.0,
    val total: Double = 0.0,
    val upiId: String = "sanyaalive@upi",
    val merchantName: String = "Sanyaa Live Fashion",
    val upiCode: String = "",
    val orderId: String = "",
    val isProcessing: Boolean = false,
    val paymentSuccess: Boolean = false,
    val selectedUpiApp: UpiApp? = null,
    val appliedCoupon: String = "",
    val couponError: String = ""
)

@HiltViewModel
class PaymentViewModel @Inject constructor(
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaymentUiState())
    val uiState: StateFlow<PaymentUiState> = _uiState.asStateFlow()

    init {
        loadCart()
    }

    private fun loadCart() {
        val items = cartRepository.cartItems.value
        val subtotal = cartRepository.getTotal()
        val total = subtotal + _uiState.value.deliveryFee - _uiState.value.discount
        val orderId = "SAL${System.currentTimeMillis() % 100000}"
        _uiState.value = _uiState.value.copy(
            cartItems = items,
            subtotal = subtotal,
            total = total,
            orderId = orderId,
            upiCode = buildUpiCode(total, orderId)
        )
    }

    private fun buildUpiCode(amount: Double, orderId: String): String {
        return "upi://pay?pa=${_uiState.value.upiId}" +
               "&pn=${_uiState.value.merchantName.replace(" ", "%20")}" +
               "&am=${"%.2f".format(amount)}" +
               "&tn=Order%20$orderId" +
               "&cu=INR"
    }

    fun applyCoupon(code: String) {
        val discount = when (code.uppercase()) {
            "LIVEEXCLUSIVE15" -> _uiState.value.subtotal * 0.15
            "SANYAA10" -> _uiState.value.subtotal * 0.10
            "FIRSTBUY" -> 200.0
            else -> {
                _uiState.value = _uiState.value.copy(couponError = "Invalid coupon code")
                return
            }
        }
        val newTotal = (_uiState.value.subtotal + _uiState.value.deliveryFee - discount).coerceAtLeast(0.0)
        _uiState.value = _uiState.value.copy(
            appliedCoupon = code.uppercase(),
            discount = discount,
            total = newTotal,
            couponError = "",
            upiCode = buildUpiCode(newTotal, _uiState.value.orderId)
        )
    }

    fun selectUpiApp(app: UpiApp) {
        _uiState.value = _uiState.value.copy(selectedUpiApp = app)
    }

    fun buildUpiPaymentUri(app: UpiApp): String = _uiState.value.upiCode

    fun simulatePaymentSuccess() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isProcessing = true)
            delay(2000)
            _uiState.value = _uiState.value.copy(isProcessing = false, paymentSuccess = true)
            cartRepository.clearCart()
        }
    }

    fun refreshCart() = loadCart()
}
