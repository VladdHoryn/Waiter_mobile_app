package com.example.lab_6.Network.dto

import com.google.gson.annotations.SerializedName
data class OrderDto(

    @SerializedName("id")
    val id: Int? = null,

    @SerializedName("table_number")
    val tableNumber: Int? = null,

    @SerializedName("dish_name")
    val dishName: String? = null,

    @SerializedName("status")
    val status: String? = null
)
