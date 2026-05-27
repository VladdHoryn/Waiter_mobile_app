package com.example.lab_6

import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lab_6.Model.OrderEntity
import com.example.lab_6.ViewModel.OrdersViewModel
import com.example.lab_6.ViewModel.SettingsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.collections.set

@Composable
fun ListTab(
    windowSizeClass: WindowSizeClass,
    viewModel: OrdersViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel(),
    onItemClick: (Int) -> Unit
) {

    val scope = rememberCoroutineScope()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val isProcessing by viewModel.isProcessing.collectAsStateWithLifecycle()

    val sortMode by settingsViewModel.sortMode.collectAsStateWithLifecycle()

    var selectedId by remember { mutableStateOf<Int?>(null) }

    val visibleIds = remember { mutableStateMapOf<Int, Boolean>() }

    val pullState = rememberPullToRefreshState()

    var longPressedOrder by remember { mutableStateOf<OrderEntity?>(null) }

    LaunchedEffect(sortMode) {
        visibleIds.clear()
        viewModel.setFilter(sortMode)
    }

    LaunchedEffect(orders) {
        orders.forEach {
            if (visibleIds[it.id] == null) {
                visibleIds[it.id] = true
            }
        }
    }

    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf("All", "Active", "Done").forEach { mode ->
                AssistChip(
                    onClick = {
                        settingsViewModel.setSortMode(mode)
                    },
                    label = { Text(mode) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (mode == sortMode)
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                        else
                            MaterialTheme.colorScheme.surface
                    )
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        if (isLoading) {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            if (windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded) {

                Row(Modifier.fillMaxSize()) {

                    // список
                    PullToRefreshBox(
                        isRefreshing = isLoading,
                        onRefresh = { if (!isLoading) viewModel.refresh() },
                        state = pullState,
                        modifier = Modifier.weight(1f)
                    ) {
                        LazyColumn {
                            items(
                                items = orders,
                                key = { it.id }
                            ) { order ->

                                val visible = visibleIds[order.id] == true

                                androidx.compose.animation.AnimatedVisibility(
                                    visible = visible,
                                    enter = fadeIn(tween(300)) +
                                            expandVertically(tween(300)) +
                                            slideInVertically { it / 2 },

                                    exit = fadeOut(tween(500)) +
                                            shrinkVertically(tween(500)) +
                                            slideOutVertically { it / 2 }
                                ) {

                                    val dismissState = rememberSwipeToDismissBoxState(
                                        confirmValueChange = { value ->
                                            if (value == SwipeToDismissBoxValue.EndToStart) {

                                                visibleIds[order.id] = false

                                                scope.launch {
                                                    delay(500)
                                                    viewModel.deleteOrder(order)
                                                    visibleIds.remove(order.id)
                                                }

                                                true
                                            } else false
                                        }
                                    )

                                    SwipeToDismissBox(
                                        state = dismissState,
                                        enableDismissFromStartToEnd = false,
                                        backgroundContent = {

                                            val color = MaterialTheme.colorScheme.errorContainer

                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(color)
                                                    .padding(horizontal = 20.dp),
                                                contentAlignment = Alignment.CenterEnd
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Clear,
                                                    contentDescription = "Delete",
                                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                                )
                                            }
                                        }
                                    ) {

                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(4.dp)
                                                .semantics(mergeDescendants = true) {}
                                        ) {
                                            Row(
                                                Modifier
                                                    .padding(16.dp)
                                                    .fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {

                                                Column(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .pointerInput(Unit) {
                                                            detectTapGestures(
                                                                onTap = {
                                                                    if (windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded) {
                                                                        selectedId = order.id
                                                                    } else {
                                                                        onItemClick(order.id)
                                                                    }
                                                                },
                                                                onLongPress = {
                                                                    longPressedOrder = order
                                                                }
                                                            )
                                                        }
                                                ) {
                                                    Text("Стіл ${order.tableNumber}")
                                                    Text(order.dishName)
                                                    StatusChip(order.status)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        selectedId?.let {
                            DetailScreen(
                                orderId = it,
                                onBack = { selectedId = null }
                            )
                        } ?: Text("Оберіть замовлення")
                    }
                }

            } else {

                // PHONE
                PullToRefreshBox(
                    isRefreshing = isLoading,
                    onRefresh = { if (!isLoading) viewModel.refresh() },
                    state = pullState
                ) {
                    LazyColumn {
                        items(
                            items = orders,
                            key = { it.id }
                        ) { order ->

                            val visible = visibleIds[order.id] == true

                            androidx.compose.animation.AnimatedVisibility(
                                visible = visible,
                                enter = fadeIn(tween(300)) +
                                        expandVertically(tween(300)) +
                                        slideInVertically { it / 2 },

                                exit = fadeOut(tween(500)) +
                                        shrinkVertically(tween(500)) +
                                        slideOutVertically { it / 2 }
                            ) {

                                val dismissState = rememberSwipeToDismissBoxState(
                                    confirmValueChange = { value ->
                                        if (value == SwipeToDismissBoxValue.EndToStart) {

                                            visibleIds[order.id] = false

                                            scope.launch {
                                                delay(500)
                                                viewModel.deleteOrder(order)
                                                visibleIds.remove(order.id)
                                            }

                                            true
                                        } else false
                                    }
                                )

                                SwipeToDismissBox(
                                    state = dismissState,
                                    enableDismissFromStartToEnd = false,
                                    backgroundContent = {

                                        val color = MaterialTheme.colorScheme.errorContainer

                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(color)
                                                .padding(horizontal = 20.dp),
                                            contentAlignment = Alignment.CenterEnd
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Clear,
                                                contentDescription = "Delete",
                                                tint = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                    }
                                ) {

                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(4.dp),
                                    ) {
                                        Row(
                                            Modifier
                                                .padding(16.dp)
                                                .fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {

                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .pointerInput(Unit) {
                                                        detectTapGestures(
                                                            onTap = {
                                                                if (windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded) {
                                                                    selectedId = order.id
                                                                } else {
                                                                    onItemClick(order.id)
                                                                }
                                                            },
                                                            onLongPress = {
                                                                longPressedOrder = order
                                                            }
                                                        )
                                                    }
                                            ) {
                                                Text("Стіл ${order.tableNumber}")
                                                Text(order.dishName)
                                                StatusChip(order.status)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    longPressedOrder?.let { order ->

        AlertDialog(
            onDismissRequest = { longPressedOrder = null },
            title = { Text("Дії з замовленням") },
            text = { Text("Оберіть дію") },

            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteOrder(order)
                    longPressedOrder = null
                }) {
                    Text("Видалити")
                }
            },

            dismissButton = {
                TextButton(onClick = {
                    viewModel.togglePriority(order)
                    longPressedOrder = null
                }) {
                    Text("Змінити пріоритет")
                }
            }
        )
    }
}