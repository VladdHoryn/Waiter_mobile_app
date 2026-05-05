package com.example.lab_6

import android.app.Application
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.*
import androidx.navigation.compose.*
import com.example.lab_6.Factory.OrderDetailViewModelFactory
import com.example.lab_6.ViewModel.*
import com.example.lab_6.ui.theme.Lab_6Theme
import androidx.compose.material3.IconButton
import androidx.compose.material3.windowsizeclass.*
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.DpSize
import com.example.lab_6.Model.OrderEntity
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.KeyboardActions
import kotlinx.coroutines.launch
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.ui.draw.rotate
import kotlinx.coroutines.delay
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
//import androidx.compose.material3.DismissDirection
import androidx.compose.foundation.background
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.animation.AnimatedVisibility


class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            val windowSizeClass = calculateWindowSizeClass(this)

            val vm: SettingsViewModel = viewModel()
            val isDarkTheme by vm.darkMode.collectAsStateWithLifecycle()

            Lab_6Theme(darkTheme = isDarkTheme) {
                App(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = { vm.setDarkMode(!isDarkTheme) },
                    windowSizeClass = windowSizeClass
                )
            }
        }
    }
}

@Composable
fun App(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    windowSizeClass: WindowSizeClass
) {
    val navController = rememberNavController()
//    val userName = remember { mutableStateOf("") }

    val vm: SettingsViewModel = viewModel()
    val userName by vm.userName.collectAsStateWithLifecycle()

    val startDestination = if (userName.isEmpty()) "onboarding" else "list"
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        // ONBOARDING
        composable("onboarding") {
            OnboardingScreen(navController, userName)
        }

        composable("enter_name") {
            EnterNameScreen(navController, vm)
        }

        // MAIN SCREENS
        composable("list") {
            MainScaffold(navController, isDarkTheme, onToggleTheme) {
                ScreenContainer("Список замовлень", "Переглядай всі замовлення") {
                    ListTab(
                        windowSizeClass = windowSizeClass,
                        onItemClick = { navController.navigate("details/$it") }
                    )
                }
            }
        }

        composable("grid") {
            MainScaffold(navController, isDarkTheme, onToggleTheme) {
                ScreenContainer("Плитка", "Зручний перегляд у вигляді карточок") {
                    GridTab(
                        windowSizeClass = windowSizeClass,
                        onItemClick = { navController.navigate("details/$it") }
                    )
                }
            }
        }

        composable("profile") {
            MainScaffold(navController, isDarkTheme, onToggleTheme) {
                ProfileTab(vm)
            }
        }

        composable(
            "details/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0

            MainScaffold(navController, isDarkTheme, onToggleTheme) {
                DetailScreen(
                    orderId = id,
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable("add") {
            AddOrderScreen(navController, windowSizeClass = windowSizeClass)
        }
    }
}

@Composable
fun MainScaffold(
    navController: NavHostController,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        topBar = {
            TopBar(navController, isDarkTheme, onToggleTheme)
        },
        bottomBar = {
            BottomBar(navController)
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            content(padding)
        }
    }
}

@Composable
fun OnboardingScreen(navController: NavHostController, userName: String) {
    val isNameEntered = userName.isNotEmpty()
    var greeting by remember { mutableStateOf("Розпочати") }

    LaunchedEffect(userName) {
        val greeting = if (userName.isNotEmpty())
            "Привіт, $userName! Розпочати"
        else
            "Розпочати"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = "Logo",
            modifier = Modifier.size(150.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text("Мій Застосунок", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))

        Button(onClick = { navController.navigate("enter_name") }) {
            Text("Ввести ім'я")
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                navController.navigate("list") {
                    popUpTo("onboarding") { inclusive = true }
                }
            },
            enabled = !isNameEntered
        ) {
            Text(greeting)
        }
    }
}

@Composable
fun EnterNameScreen(navController: NavHostController, vm: SettingsViewModel) {
//    val vm: SettingsViewModel = viewModel()
    var nameInput by remember { mutableStateOf(TextFieldValue("")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Введіть ваше ім'я", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = nameInput,
            onValueChange = { nameInput = it },
            label = { Text("Ім'я") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = {
            vm.saveName(nameInput.text)

            navController.navigate("list") {
                popUpTo("onboarding") { inclusive = true }
            }
        }, enabled = nameInput.text.isNotEmpty()) {
            Text("Зберегти")
        }
    }
}

@Composable
fun ScreenContainer(
    title: String,
    description: String,
    content: @Composable () -> Unit
) {
    Column(Modifier.padding(16.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Text(description, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(12.dp))
        content()
    }
}

@Composable
fun StatusChip(status: String) {
    val color = when (status) {
        "Active" -> MaterialTheme.colorScheme.primary
        "Done" -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.secondary
    }

    AssistChip(
        onClick = {},
        label = { Text(status) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = color.copy(alpha = 0.15f),
            labelColor = color
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    navController: NavHostController,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val route = navController.currentBackStackEntryAsState().value?.destination?.route ?: ""

    val title = when {
        route.startsWith("list") -> "Замовлення"
        route.startsWith("grid") -> "Плитка"
        route.startsWith("profile") -> "Профіль"
        route.startsWith("details") -> "Деталі"
        else -> "App"
    }

    CenterAlignedTopAppBar(
        title = {
            Text(title, style = MaterialTheme.typography.titleLarge)
        },
        actions = {
            IconButton(onClick = { navController.navigate("add") }) {
                Icon(Icons.Default.Menu, contentDescription = "Add")
            }

            IconButton(onClick = onToggleTheme) {
                Icon(
                    imageVector = if (isDarkTheme)
                        Icons.Default.Done
                    else
                        Icons.Default.Clear,
                    contentDescription = "Toggle Theme"
                )
            }
        }
    )
}

@Composable
fun BottomBar(navController: NavHostController) {
    val current = navController.currentBackStackEntryAsState().value?.destination?.route

    val items = listOf(
        "list" to Icons.AutoMirrored.Filled.List,
        "grid" to Icons.Default.Menu,
        "profile" to Icons.Default.Person
    )

    NavigationBar {
        items.forEach { (route, icon) ->
            NavigationBarItem(
                icon = { Icon(icon, null) },
                selected = current == route,
                onClick = {
                    navController.navigate(route) {
                        popUpTo("list") { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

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

            // 🔥 ГОЛОВНА РІЗНИЦЯ
            if (windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded) {

                // 🧠 TABLET (two-pane)
                Row(Modifier.fillMaxSize()) {

                    // 📋 LEFT — список
                    PullToRefreshBox(
                        isRefreshing = isLoading,
                        onRefresh = { if (!isLoading) viewModel.refresh() },
                        state = pullState,
                        modifier = Modifier.weight(1f)
                    ) {
                    LazyColumn {
                        items(
                            items = orders,
                            key = { it.id } // 👈 важливо для анімації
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
                                                delay(500) // анімація зникнення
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
                    }}

                    // 📄 RIGHT — деталі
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

                // 📱 PHONE (як було)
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
                                            delay(500) // анімація зникнення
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
                }}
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

                        // 🔥 HEADER
                        Surface(
                            tonalElevation = 4.dp,
                            color = if (expanded)
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            else
                                MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expanded = !expanded }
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

                        // 🔥 Анімований контент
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

                                    // 🔥 ДОДАТКОВІ ПОЛЯ (вимога ЛР)
                                    Text("Пріоритет: ${order.priority ?: "—"}")
                                    Text("На виніс: ${if (order.isTakeaway == true) "Так" else "Ні"}")
                                    Text("Код: ${order.orderCode ?: "—"}")

                                    Spacer(Modifier.height(8.dp))

                                    // бонус (виглядає крутіше)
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

@Composable
fun ProfileTab(
    viewModel: SettingsViewModel = viewModel()
) {
    val name by viewModel.userName.collectAsStateWithLifecycle()
    val sortMode by viewModel.sortMode.collectAsStateWithLifecycle()
    val darkMode by viewModel.darkMode.collectAsStateWithLifecycle()

    Column(Modifier.padding(16.dp)) {
        Text("Профіль", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { viewModel.saveName(it) },
            label = { Text("Ім'я") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        // СОРТУВАННЯ
        Text("Фільтр за замовчуванням")
        Row {
            listOf("All", "Active", "Done").forEach {
                AssistChip(
                    onClick = { viewModel.setSortMode(it) },
                    label = { Text(it) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // ТЕМНА ТЕМА
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Темна тема")
            Switch(
                checked = darkMode,
                onCheckedChange = { viewModel.setDarkMode(it) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOrderScreen(
    navController: NavHostController,
    windowSizeClass: WindowSizeClass,
    viewModel: OrdersViewModel = viewModel()
) {

    // 🔹 STATE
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

    // 🔹 FOCUS STATES
    var tableTouched by remember { mutableStateOf(false) }
    var dishTouched by remember { mutableStateOf(false) }
    var statusTouched by remember { mutableStateOf(false) }
    var codeTouched by remember { mutableStateOf(false) }

    // 🔹 VALIDATION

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


            // 🔥 SECTION 1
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

            // 🔥 SECTION 2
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

            // 🔥 SECTION 3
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

/* ================= PREVIEWS ================= */
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Preview(showBackground = true, widthDp = 360)
@Composable
fun PhonePreview() {
    ListTab(
        windowSizeClass = WindowSizeClass.calculateFromSize(DpSize(360.dp, 800.dp)),
        onItemClick = {}
    )
}

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Preview(showBackground = true, widthDp = 840)
@Composable
fun TabletPreview() {
    ListTab(
        windowSizeClass = WindowSizeClass.calculateFromSize(DpSize(840.dp, 800.dp)),
        onItemClick = {}
    )
}

@Preview(showBackground = true)
@Composable
fun ProfileLightPreview() {
    Lab_6Theme(false) { ProfileTab() }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun ProfileDarkPreview() {
    Lab_6Theme(true) { ProfileTab() }
}