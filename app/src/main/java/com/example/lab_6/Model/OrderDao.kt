package com.example.lab_6.Model

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {

    @Query("SELECT * FROM orders")
    fun getAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :id")
    fun getOrderById(id: Int): Flow<OrderEntity?>

    @Insert
    suspend fun insert(order: OrderEntity)

    @Delete
    suspend fun delete(order: OrderEntity)

    @Insert
    suspend fun insertAll(orders: List<OrderEntity>)

    @Query("SELECT COUNT(*) FROM orders")
    suspend fun count(): Int
}