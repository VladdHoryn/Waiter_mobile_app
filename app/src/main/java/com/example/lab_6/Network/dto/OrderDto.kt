package com.example.lab_6.Network.dto

import com.google.gson.annotations.SerializedName
data class OrderDto(
    val id: Int? = null,

    val tableNumber: Int? = null,

    val dishName: String? = null,

    val status: String? = null
)
