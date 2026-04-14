package com.example.lab_6.ViewModel

import com.example.lab_6.Model.OrderItem

sealed interface OrderDetailState {
    object Loading : OrderDetailState
    data class Success(val order: OrderItem) : OrderDetailState
    data class Error(val message: String) : OrderDetailState
}