package com.example.lab_6

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.lab_6.Model.OrderEntity
import com.example.lab_6.ViewModel.OrdersViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOrderScreen(
    navController: NavHostController,
    windowSizeClass: WindowSizeClass,
    viewModel: OrdersViewModel = viewModel()
) {

    //STATE
    var table by remember { mutableStateOf("") }
    var dish by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") } // ❗ без дефолту
    var isTakeaway by remember { mutableStateOf(false) }
    var priority by remember { mutableStateOf(1f) }
    var orderCode by remember { mutableStateOf("") }

    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    val tableFocus = remember { FocusRequester() }
    val dishFocus = remember { FocusRequester() }
    val codeFocus = remember { FocusRequester() }

    val tableBring = remember { BringIntoViewRequester() }
    val dishBring = remember { BringIntoViewRequester() }
    val codeBring = remember { BringIntoViewRequester() }

    val isProcessing by viewModel.isProcessing.collectAsStateWithLifecycle()

    //FOCUS STATES
    var tableTouched by remember { mutableStateOf(false) }
    var dishTouched by remember { mutableStateOf(false) }
    var statusTouched by remember { mutableStateOf(false) }
    var codeTouched by remember { mutableStateOf(false) }

    //VALIDATION

    val tableNumber = table.toIntOrNull()
    val tableError = tableTouched && (tableNumber == null || tableNumber !in 1..20)

    val dishError = dishTouched && (dish.length < 3)

    val statusError = statusTouched && status.isEmpty()

    val codeRegex = Regex("^ORDER-\\d{3}$")
    val codeError = codeTouched && !codeRegex.matches(orderCode)

    val isTablet =
        windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded

    val isFormValid =
        !tableError &&
                !dishError &&
                !statusError &&
                !codeError &&
                table.isNotBlank() &&
                dish.isNotBlank() &&
                status.isNotBlank() &&
                orderCode.isNotBlank()

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        Column(
            modifier = Modifier
                .then(
                    if (isTablet)
                        Modifier
                            .width(600.dp)
                            .align(Alignment.TopCenter)
                    else
                        Modifier.fillMaxWidth()
                )
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .pointerInput(Unit) {
                    detectTapGestures {
                        focusManager.clearFocus()
                    }
                }
        ) {

            Text("Основна інформація", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = table,
                onValueChange = { table = it },
                label = { Text("Номер столу (1-20)") },
                isError = tableError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { dishFocus.requestFocus() }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(tableFocus)
                    .bringIntoViewRequester(tableBring)
                    .onFocusChanged {
                        if (it.isFocused) scope.launch { tableBring.bringIntoView() }
                        if (!it.isFocused) tableTouched = true
                    }
            )

            if (tableError) {
                Text("Число від 1 до 20", color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = dish,
                onValueChange = { dish = it },
                label = { Text("Страва") },
                isError = dishError,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { codeFocus.requestFocus() }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(dishFocus)
                    .bringIntoViewRequester(dishBring)
                    .onFocusChanged {
                        if (it.isFocused) scope.launch { dishBring.bringIntoView() }
                        if (!it.isFocused) dishTouched = true
                    }
            )

            if (dishError) {
                Text("Мінімум 3 символи", color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = orderCode,
                onValueChange = { orderCode = it },
                label = { Text("Код (ORDER-123)") },
                isError = codeError,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(codeFocus)
                    .bringIntoViewRequester(codeBring)
                    .onFocusChanged {
                        if (it.isFocused) scope.launch { codeBring.bringIntoView() }
                        if (!it.isFocused) codeTouched = true
                    }
            )

            if (codeError) {
                Text("Формат: ORDER-123", color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(16.dp))

            Text("Статус", style = MaterialTheme.typography.titleMedium)

            var expanded by remember { mutableStateOf(false) }

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = {
                    expanded = it
                    statusTouched = true
                }
            ) {
                OutlinedTextField(
                    value = status,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Оберіть статус") },
                    isError = statusError,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    listOf("Active", "Done").forEach {
                        DropdownMenuItem(
                            text = { Text(it) },
                            onClick = {
                                status = it
                                expanded = false
                            }
                        )
                    }
                }
            }

            if (statusError) {
                Text("Оберіть значення", color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(16.dp))

            Text("Додатково", style = MaterialTheme.typography.titleMedium)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("На виніс")
                Spacer(Modifier.weight(1f))
                Switch(
                    checked = isTakeaway,
                    onCheckedChange = { isTakeaway = it }
                )
            }

            Spacer(Modifier.height(8.dp))

            Text("Пріоритет: ${priority.toInt()}")

            Slider(
                value = priority,
                onValueChange = { priority = it },
                valueRange = 1f..5f,
                steps = 3
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    viewModel.addOrder(
                        OrderEntity(
                            tableNumber = tableNumber!!,
                            dishName = dish,
                            status = status,
                            isTakeaway = isTakeaway,
                            priority = priority.toInt(),
                            orderCode = orderCode
                        )
                    )
                    navController.popBackStack()
                },
                enabled = isFormValid && !isProcessing,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Зберегти")
            }
        }
    }
}