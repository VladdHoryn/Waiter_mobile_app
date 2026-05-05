package com.example.lab_6.Model

import androidx.room.Entity
import androidx.room.PrimaryKey
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.lab_6.Network.RetrofitClient
import com.example.lab_6.Network.mapper.toDto
import com.example.lab_6.Network.mapper.toEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val tableNumber: Int,
    val dishName: String,
    val status: String,
    val isTakeaway: Boolean?,
    val priority: Int?,
    val orderCode: String?
)

class AppRepository(private val dao: OrderDao) {

    private val api = RetrofitClient.api
    suspend fun getAllOrdersFromApi(): List<OrderEntity> {
        return api.getAllOrders().map { it.toEntity() }
    }

    suspend fun getOrderByIdFromApi(id: Int): OrderEntity {
        return api.getOrderById(id).toEntity()
    }

    suspend fun insert(order: OrderEntity) {
        dao.insert(order)
        api.createOrder(order.toDto())
    }

    suspend fun delete(order: OrderEntity) {
        dao.delete(order)
        api.deleteOrder(order.id)
    }

    suspend fun update(order: OrderEntity){
    }

    suspend fun fetchOrdersFromApi() {
        val remoteOrders = api.getAllOrders()
        val entities = remoteOrders.map { it.toEntity() }

        dao.insertAll(entities)
    }

    fun isEmpty(): Boolean{
        return true
    }
}

@Database(entities = [OrderEntity::class], version = 3)
abstract class AppDatabase : RoomDatabase() {

    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "orders_db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)

                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.orderDao()?.let { dao ->
//                                    prepopulate(dao)
                                }
                            }
                        }
                    })
                    .build()

                INSTANCE = instance
                instance
            }
        }

//        private suspend fun prepopulate(dao: OrderDao) {
//            val initialData = listOf(
//                OrderEntity(tableNumber = 1, dishName = "Борщ", status = "Active"),
//                OrderEntity(tableNumber = 2, dishName = "Піца", status = "Done"),
//                OrderEntity(tableNumber = 3, dishName = "Суші", status = "Active"),
//                OrderEntity(tableNumber = 4, dishName = "Паста", status = "Done"),
//                OrderEntity(tableNumber = 5, dishName = "Салат", status = "Active")
//            )
//
//            if (dao.count() == 0) {
//                dao.insertAll(initialData)
//            }
//        }
    }
}