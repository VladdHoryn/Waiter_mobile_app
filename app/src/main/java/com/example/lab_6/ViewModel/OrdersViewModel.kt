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

    private val _filter = MutableStateFlow("Всі")

    val isLoading = MutableStateFlow(true)

    val orders: StateFlow<List<OrderEntity>>

    init {
        val dao = AppDatabase.getDatabase(application).orderDao()
        repository = AppRepository(dao)

        orders = combine(
            repository.orders,
            _filter
        ) { list, filter ->
            isLoading.value = false

            when (filter) {
                "Активне" -> list.filter { it.status == "Активне" }
                "Готове" -> list.filter { it.status == "Готове" }
                else -> list
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            emptyList()
        )
    }

    fun setFilter(status: String) {
        _filter.value = status
    }

    // 🔥 Додатково (для тесту / UI)
    fun addOrder(order: OrderEntity) {
        viewModelScope.launch {
            repository.insert(order)
        }
    }

    fun deleteOrder(order: OrderEntity) {
        viewModelScope.launch {
            repository.delete(order)
        }
    }
}