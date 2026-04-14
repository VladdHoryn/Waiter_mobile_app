package com.example.lab_6.Model

data class OrderItem(
    val id: Int,
    val tableNumber: Int,
    val dishName: String,
    val status: String // "Активне", "Готове"
)

class AppRepository {

    private val orders = List(20) {
        OrderItem(
            id = it,
            tableNumber = (1..10).random(),
            dishName = "Страва $it",
            status = if (it % 2 == 0) "Активне" else "Готове"
        )
    }

    fun getOrders(): List<OrderItem> = orders

    fun getOrderById(id: Int): OrderItem? =
        orders.find { it.id == id }

    fun getStatuses(): List<String> =
        listOf("Всі", "Активне", "Готове")
}