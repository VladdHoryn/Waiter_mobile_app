package com.example.lab_6.Network.dto

data class OrderDto(
    val id: Int? = null,

    val tableNumber: Int? = null,

    val dishName: String? = null,

    val status: String? = null,

    val isTakeaway: Boolean? = null,
    val priority: Int? = null,
    val orderCode: String?
)
