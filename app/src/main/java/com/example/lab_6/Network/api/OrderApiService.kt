package com.example.lab_6.Network.api

import com.example.lab_6.Network.dto.OrderDto
import retrofit2.http.*

interface OrderApiService {

    @GET("orders")
    suspend fun getAllOrders(): List<OrderDto>

    @GET("orders/{id}")
    suspend fun getOrderById(
        @Path("id") id: Int
    ): OrderDto

    @POST("orders")
    suspend fun createOrder(
        @Body order: OrderDto
    ): OrderDto

    @DELETE("orders/{id}")
    suspend fun deleteOrder(
        @Path("id") id: Int
    )
}