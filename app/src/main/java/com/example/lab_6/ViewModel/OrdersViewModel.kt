package com.example.lab_6.ViewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab_6.Model.AppDatabase
import com.example.lab_6.Model.AppRepository
import com.example.lab_6.Model.OrderEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OrdersViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository: AppRepository

    private val _orders = MutableStateFlow<List<OrderEntity>>(emptyList())
    private val _filter = MutableStateFlow("Всі")

    val isProcessing = MutableStateFlow(false)

    val isLoading = MutableStateFlow(true)

    val orders: StateFlow<List<OrderEntity>>

    init {
        val dao = AppDatabase.getDatabase(application).orderDao()
        repository = AppRepository(dao)

        if(repository.isEmpty())
            loadOrdersFromApi()

        orders = combine(_orders, _filter) { list, filter ->
            when (filter) {
                "Active" -> list.filter { it.status == "Active" }
                "Done" -> list.filter { it.status == "Done" }
                else -> list
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            emptyList()
        )
    }

    private fun loadOrdersFromApi() {
        viewModelScope.launch {
            try {
                isLoading.value = true
                val data = repository.getAllOrdersFromApi()
                _orders.value = data
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading.value = false
            }
        }
    }

    fun setFilter(status: String) {
        _filter.value = status
    }

    fun refresh() {
        viewModelScope.launch {
            isLoading.value = true

            delay(1000)
            loadOrdersFromApi()

            isLoading.value = false
        }
        loadOrdersFromApi()
    }

    fun addOrder(order: OrderEntity) {
        viewModelScope.launch {
            try {
                isProcessing.value = true
                repository.insert(order)
                refresh()
            } finally {
                isProcessing.value = false
            }
        }
    }

    fun deleteOrder(order: OrderEntity) {
        viewModelScope.launch {
            try {
                isProcessing.value = true
                repository.delete(order)
                refresh()
            } finally {
                isProcessing.value = false
            }
        }
    }

    fun togglePriority(order: OrderEntity) {
        viewModelScope.launch {
            try {
                isProcessing.value = true

                val updated = order.copy(
                    priority = if (order.priority == 5) 1 else 5
                )

                repository.update(updated)
                refresh()

            } finally {
                isProcessing.value = false
            }
        }
    }
}