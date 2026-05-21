package com.example.lab_6

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lab_6.ViewModel.OrdersViewModel

@Composable
fun GridTab(
    windowSizeClass: WindowSizeClass,
    viewModel: OrdersViewModel = viewModel(),
    onItemClick: (Int) -> Unit
) {
    val orders by viewModel.orders.collectAsStateWithLifecycle()

    val columns = when (windowSizeClass.widthSizeClass) {
        WindowWidthSizeClass.Compact -> 2
        WindowWidthSizeClass.Medium -> 3
        WindowWidthSizeClass.Expanded -> 4
        else -> 2
    }

    LazyVerticalGrid(columns = GridCells.Fixed(columns)) {
        items(orders.size) { i ->
            val order = orders[i]

            Card(
                modifier = Modifier
                    .padding(8.dp)
                    .clickable { onItemClick(order.id) },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Стіл ${order.tableNumber}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(order.dishName, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    StatusChip(order.status)
                }
            }
        }
    }
}