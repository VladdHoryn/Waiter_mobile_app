package com.example.lab_6.Network.mapper

import com.example.lab_6.Model.OrderEntity
import com.example.lab_6.Network.dto.OrderDto

fun OrderDto.toEntity(): OrderEntity {
    return OrderEntity(
//        id = this.id ?: 0,
        tableNumber = this.tableNumber ?: 0,
        dishName = this.dishName ?: "",
        status = this.status ?: "Active"
    )
}

fun OrderEntity.toDto(): OrderDto {
    return OrderDto(
//        id = this.id,
        tableNumber = this.tableNumber,
        dishName = this.dishName,
        status = this.status
    )
}