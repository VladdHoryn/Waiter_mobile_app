package com.example.lab_6.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab_6.Model.AppRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class OrderDetailViewModel(
    private val orderId: Int,
    private val repository: AppRepository = AppRepository()
) : ViewModel() {

    private val _state = MutableStateFlow<OrderDetailState>(OrderDetailState.Loading)
    val state: StateFlow<OrderDetailState> = _state

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            delay(500)
            val order = repository.getOrderById(orderId)
            _state.value = order?.let {
                OrderDetailState.Success(it)
            } ?: OrderDetailState.Error("Замовлення не знайдено")
        }
    }
}