package com.example.lab_6.ViewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab_6.Model.AppDatabase
import com.example.lab_6.Model.AppRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class OrderDetailViewModel(
    application: Application,
    private val orderId: Int
) : AndroidViewModel(application) {

    private val repository: AppRepository

    private val _state = MutableStateFlow<OrderDetailState>(OrderDetailState.Loading)
    val state: StateFlow<OrderDetailState> = _state

    init {
        val dao = AppDatabase.getDatabase(application).orderDao()
        repository = AppRepository(dao)

        loadOrderFromApi()
    }

    private fun loadOrderFromApi() {
        viewModelScope.launch {
            try {
                _state.value = OrderDetailState.Loading

                val order = repository.getOrderByIdFromApi(orderId)

                _state.value = OrderDetailState.Success(order)

            } catch (e: Exception) {
                _state.value = OrderDetailState.Error(
                    e.message ?: "Помилка завантаження"
                )
            }
        }
    }
}