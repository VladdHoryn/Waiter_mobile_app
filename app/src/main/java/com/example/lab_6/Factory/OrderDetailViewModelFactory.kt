package com.example.lab_6.Factory

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.lab_6.ViewModel.OrderDetailViewModel

class OrderDetailViewModelFactory(
    private val application: Application,
    private val orderId: Int
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return OrderDetailViewModel(application, orderId) as T
    }
}