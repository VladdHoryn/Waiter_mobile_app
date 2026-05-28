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
        Dispatchers.setMain(testDispatcher)

        application = mockk(relaxed = true)
        database = mockk(relaxed = true)
        dao = mockk(relaxed = true)

        mockkObject(AppDatabase.Companion)
        every { AppDatabase.getDatabase(application) } returns database
        every { database.orderDao() } returns dao

        mockkConstructor(AppRepository::class)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `positive scenario - load data successfully and filter Active orders`() = runTest {
        val mockOrders = listOf(
            OrderEntity(id = 1, tableNumber = 1, dishName = "Pizza", status = "Active", isTakeaway = false, priority = 1, orderCode = "ORDER-001"),
            OrderEntity(id = 2, tableNumber = 2, dishName = "Burger", status = "Done", isTakeaway = true, priority = 2, orderCode = "ORDER-002")
        )

        coEvery { anyConstructed<AppRepository>().isEmpty() } returns true
        coEvery { anyConstructed<AppRepository>().getAllOrdersFromApi() } returns mockOrders

        val viewModel = OrdersViewModel(application)
        advanceUntilIdle()

        viewModel.setFilter("Active")
        advanceUntilIdle()

        val currentOrders = viewModel.orders.value
        assertEquals(1, currentOrders.size)
        assertEquals("Active", currentOrders.first().status)
        assertEquals("Pizza", currentOrders.first().dishName)
        assertEquals(false, viewModel.isLoading.value)
    }

    @Test
    fun `negative scenario - handle network error gracefully`() = runTest {

        coEvery { anyConstructed<AppRepository>().isEmpty() } returns true

        coEvery { anyConstructed<AppRepository>().getAllOrdersFromApi() } throws Exception("Network timeout")


        val viewModel = OrdersViewModel(application)
        advanceUntilIdle()

        assertEquals(0, viewModel.orders.value.size)

        assertEquals(false, viewModel.isLoading.value)
    }

    @Test
    fun `edge case - handle empty response from API and default filter`() = runTest {

        coEvery { anyConstructed<AppRepository>().isEmpty() } returns true
        coEvery { anyConstructed<AppRepository>().getAllOrdersFromApi() } returns emptyList()

        val viewModel = OrdersViewModel(application)
        advanceUntilIdle()

        viewModel.setFilter("Done")
        advanceUntilIdle()

        val currentOrders = viewModel.orders.value
        assertEquals(0, currentOrders.size)
        assertEquals(false, viewModel.isLoading.value)
    }
}