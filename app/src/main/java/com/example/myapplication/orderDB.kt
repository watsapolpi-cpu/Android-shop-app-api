package com.example.myapplication

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CartItem(
    val product: Products,
    val quantity: Int
)

data class Order(
    val orderId: String,
    val date: String,
    val items: List<CartItem>,
    val totalPrice: Double
)

class CartViewModel : ViewModel() {
    private val _cartItems = MutableLiveData<List<CartItem>>(emptyList())
    val cartItems: LiveData<List<CartItem>> = _cartItems

    fun addToCart(product: Products, quantity: Int) {
        val currentItems = _cartItems.value.orEmpty().toMutableList()
        val existingItemIndex = currentItems.indexOfFirst { it.product.id == product.id }

        if (existingItemIndex != -1) {
            val existingItem = currentItems[existingItemIndex]
            currentItems[existingItemIndex] = existingItem.copy(
                quantity = existingItem.quantity + quantity
            )
        } else {
            currentItems.add(CartItem(product, quantity))
        }

        _cartItems.value = currentItems
    }

    fun updateQuantity(productId: Int, newQuantity: Int) {
        val currentItems = _cartItems.value.orEmpty().toMutableList()
        val itemIndex = currentItems.indexOfFirst { it.product.id == productId }

        if (itemIndex != -1 && newQuantity > 0) {
            currentItems[itemIndex] = currentItems[itemIndex].copy(quantity = newQuantity)
            _cartItems.value = currentItems
        }
    }

    fun removeFromCart(productId: Int) {
        val currentItems = _cartItems.value.orEmpty().toMutableList()
        currentItems.removeAll { it.product.id == productId }
        _cartItems.value = currentItems
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }
}

class OrderHistoryViewModel : ViewModel() {
    private val _orders = MutableLiveData<List<Order>>(emptyList())
    val orders: LiveData<List<Order>> = _orders

    private var orderCounter = 1

    fun addOrder(items: List<CartItem>, totalPrice: Double) {
        val currentOrders = _orders.value.orEmpty().toMutableList()

        val orderId = String.format("%06d", orderCounter++)

        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val currentDate = dateFormat.format(Date())

        val newOrder = Order(
            orderId = orderId,
            date = currentDate,
            items = items.toList(),
            totalPrice = totalPrice
        )

        currentOrders.add(0, newOrder)

        _orders.value = currentOrders
    }

    fun clearHistory() {
        _orders.value = emptyList()
        orderCounter = 1
    }
}