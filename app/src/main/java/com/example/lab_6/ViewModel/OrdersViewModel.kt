package com.example.lab_6.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab_6.Model.AppRepository
import com.example.lab_6.Model.OrderItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class OrdersViewModel(
    private val repository: AppRepository = AppRepository()
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _orders = MutableStateFlow<List<OrderItem>>(emptyList())
    val orders: StateFlow<List<OrderItem>> = _orders

    private val _filter = MutableStateFlow("Всі")

    init {
        loadOrders()
    }

    private fun loadOrders() {
        viewModelScope.launch {
            delay(1000)
            _orders.value = repository.getOrders()
            _isLoading.value = false
        }
    }

    fun setFilter(status: String) {
        _filter.value = status
        applyFilter()
    }

    private fun applyFilter() {
        val all = repository.getOrders()
        _orders.value = if (_filter.value == "Всі") {
            all
        } else {
            all.filter { it.status == _filter.value }
        }
    }
}