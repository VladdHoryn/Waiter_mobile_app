package com.example.lab_6

import android.app.Application
import com.example.lab_6.Model.AppDatabase
import com.example.lab_6.Model.AppRepository
import com.example.lab_6.Model.OrderDao
import com.example.lab_6.Model.OrderEntity
import com.example.lab_6.ViewModel.OrdersViewModel
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OrdersViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var application: Application
    private lateinit var database: AppDatabase
    private lateinit var dao: OrderDao

    @Before
    fun setUp() {
        // Підміняємо Main dispatcher для тестування корутин
        Dispatchers.setMain(testDispatcher)

        // Arrange (спільний для всіх тестів): Мокаємо Application, Database та Dao
        application = mockk(relaxed = true)
        database = mockk(relaxed = true)
        dao = mockk(relaxed = true)

        // Мокаємо статичний метод getDatabase
        mockkObject(AppDatabase.Companion)
        every { AppDatabase.getDatabase(application) } returns database
        every { database.orderDao() } returns dao

        // Мокаємо конструктор AppRepository, оскільки він викликається у ViewModel
        mockkConstructor(AppRepository::class)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll() // Очищаємо всі моки після кожного тесту
    }

    @Test
    fun `positive scenario - load data successfully and filter Active orders`() = runTest {
        // 1. ARRANGE
        val mockOrders = listOf(
            OrderEntity(id = 1, tableNumber = 1, dishName = "Pizza", status = "Active", isTakeaway = false, priority = 1, orderCode = "ORDER-001"),
            OrderEntity(id = 2, tableNumber = 2, dishName = "Burger", status = "Done", isTakeaway = true, priority = 2, orderCode = "ORDER-002")
        )
        // Налаштовуємо поведінку замоканого репозиторію
        coEvery { anyConstructed<AppRepository>().isEmpty() } returns true
        coEvery { anyConstructed<AppRepository>().getAllOrdersFromApi() } returns mockOrders

        // 2. ACT
        val viewModel = OrdersViewModel(application)
        advanceUntilIdle() // Чекаємо, поки корутини в init блоці завершать роботу

        viewModel.setFilter("Active")
        advanceUntilIdle() // Чекаємо на оновлення StateFlow

        // 3. ASSERT
        val currentOrders = viewModel.orders.value
        assertEquals(1, currentOrders.size)
        assertEquals("Active", currentOrders.first().status)
        assertEquals("Pizza", currentOrders.first().dishName)
        assertEquals(false, viewModel.isLoading.value) // Завантаження має завершитись
    }

    @Test
    fun `negative scenario - handle network error gracefully`() = runTest {
        // 1. ARRANGE
        coEvery { anyConstructed<AppRepository>().isEmpty() } returns true
        // Імітуємо викидання винятку під час завантаження даних
        coEvery { anyConstructed<AppRepository>().getAllOrdersFromApi() } throws Exception("Network timeout")

        // 2. ACT
        val viewModel = OrdersViewModel(application)
        advanceUntilIdle()

        // 3. ASSERT
        // При помилці список залишається порожнім, програма не крашиться (через блок catch у ViewModel)
        assertEquals(0, viewModel.orders.value.size)
        // Прапорець завантаження має бути false завдяки блоку finally
        assertEquals(false, viewModel.isLoading.value)
    }

    @Test
    fun `edge case - handle empty response from API and default filter`() = runTest {
        // 1. ARRANGE
        coEvery { anyConstructed<AppRepository>().isEmpty() } returns true
        // Сервер повертає порожній масив
        coEvery { anyConstructed<AppRepository>().getAllOrdersFromApi() } returns emptyList()

        // 2. ACT
        val viewModel = OrdersViewModel(application)
        advanceUntilIdle()

        // Спробуємо застосувати фільтр до порожнього списку
        viewModel.setFilter("Done")
        advanceUntilIdle()

        // 3. ASSERT
        val currentOrders = viewModel.orders.value
        assertEquals(0, currentOrders.size) // Список має коректно залишатись порожнім
        assertEquals(false, viewModel.isLoading.value)
    }
}