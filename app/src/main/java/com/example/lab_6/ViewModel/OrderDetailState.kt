package com.example.lab_6.ViewModel

import com.example.lab_6.Model.OrderEntity

sealed interface OrderDetailState {
    object Loading : OrderDetailState
    data class Success(val order: OrderEntity) : OrderDetailState
    data class Error(val message: String) : OrderDetailState
}