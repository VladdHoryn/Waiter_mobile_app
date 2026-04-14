package com.example.lab_6.Factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.lab_6.ViewModel.OrderDetailViewModel

class OrderDetailViewModelFactory(
    private val orderId: Int
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return OrderDetailViewModel(orderId) as T
    }
}