package com.example.lab_6

import android.app.Application
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lab_6.Factory.OrderDetailViewModelFactory
import com.example.lab_6.ViewModel.OrderDetailState
import com.example.lab_6.ViewModel.OrderDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    orderId: Int,
    onBack: () -> Unit
) {

    val context = LocalContext.current.applicationContext as Application

    val vm: OrderDetailViewModel = viewModel(
        factory = OrderDetailViewModelFactory(context, orderId)
    )

    val state by vm.state.collectAsStateWithLifecycle()

    var expanded by remember { mutableStateOf(false) }

    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(300),
        label = ""
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Деталі замовлення") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {

            when (state) {

                is OrderDetailState.Loading -> {
                    CircularProgressIndicator()
                }

                is OrderDetailState.Success -> {

                    val order = (state as OrderDetailState.Success).order

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {

                        Surface(
                            tonalElevation = 4.dp,
                            color = if (expanded)
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            else
                                MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(role = Role.Button) { expanded = !expanded }
                                .semantics(mergeDescendants = true) {
                                    stateDescription = if (expanded) "Розгорнуто" else "Згорнуто"
                                }
                        ) {

                            Row(
                                Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Text(
                                    "Замовлення №${order.id}",
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f)
                                )

                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    modifier = Modifier.rotate(rotation)
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = expanded,
                            enter = expandVertically(
                                animationSpec = tween(300)
                            ) + fadeIn(
                                animationSpec = tween(300)
                            ),
                            exit = shrinkVertically(
                                animationSpec = tween(300)
                            ) + fadeOut(
                                animationSpec = tween(300)
                            )
                        ) {

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {

                                Column(Modifier.padding(16.dp)) {

                                    Text("Стіл: ${order.tableNumber}")
                                    Text("Страва: ${order.dishName}")

                                    Spacer(Modifier.height(8.dp))

                                    StatusChip(order.status)

                                    Spacer(Modifier.height(8.dp))

                                    Text("Пріоритет: ${order.priority ?: "—"}")
                                    Text("На виніс: ${if (order.isTakeaway == true) "Так" else "Ні"}")
                                    Text("Код: ${order.orderCode ?: "—"}")

                                    Spacer(Modifier.height(8.dp))

                                    Text(
                                        text = "Додаткова інформація про замовлення",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                is OrderDetailState.Error -> {
                    Text(
                        (state as OrderDetailState.Error).message,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}