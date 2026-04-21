package com.example.lab_6

import android.app.Application
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.TextFieldValue
import com.example.lab_6.Model.OrderEntity


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            val vm: SettingsViewModel = viewModel()
            val isDarkTheme by vm.darkMode.collectAsStateWithLifecycle()

            Lab_6Theme(darkTheme = isDarkTheme) {
                App(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = { vm.setDarkMode(!isDarkTheme) }
                )
            }
        }
    }
}

@Composable
fun App(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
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
                    ListTab { navController.navigate("details/$it") }
                }
            }
        }

        composable("grid") {
            MainScaffold(navController, isDarkTheme, onToggleTheme) {
                ScreenContainer("Плитка", "Зручний перегляд у вигляді карточок") {
                    GridTab { navController.navigate("details/$it") }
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
            MainScaffold(navController, isDarkTheme, onToggleTheme) {
                DetailScreen(backStackEntry.arguments?.getInt("id") ?: 0)
            }
        }
        composable("add") {
            AddOrderScreen(navController)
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
        "Активне" -> MaterialTheme.colorScheme.primary
        "Готове" -> MaterialTheme.colorScheme.tertiary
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
    viewModel: OrdersViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel(),
    onItemClick: (Int) -> Unit
) {
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    val sortMode by settingsViewModel.sortMode.collectAsStateWithLifecycle()

    LaunchedEffect(sortMode) {
        viewModel.setFilter(sortMode)
    }

    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf("Всі", "Активне", "Готове").forEach { mode ->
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
            LazyColumn {
                items(orders) { order ->
                    val isProcessing by viewModel.isProcessing.collectAsStateWithLifecycle()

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
                                    .clickable { onItemClick(order.id) }
                            ) {
                                Text("Стіл ${order.tableNumber}")
                                Text(order.dishName)
                                StatusChip(order.status)
                            }

                            IconButton(
                                onClick = { viewModel.deleteOrder(order) },
                                enabled = !isProcessing
                            ) {
                                Icon(Icons.Default.Clear, contentDescription = "Delete")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GridTab(
    viewModel: OrdersViewModel = viewModel(),
    onItemClick: (Int) -> Unit
) {
    val orders by viewModel.orders.collectAsStateWithLifecycle()

    LazyVerticalGrid(columns = GridCells.Fixed(2)) {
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
                    Text("Стіл ${order.tableNumber}", style = MaterialTheme.typography.titleMedium)
                    Text(order.dishName, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    StatusChip(order.status)
                }
            }
        }
    }
}

@Composable
fun DetailScreen(orderId: Int) {
    val context = LocalContext.current.applicationContext as Application

    val vm: OrderDetailViewModel = viewModel(
        factory = OrderDetailViewModelFactory(context, orderId)
    )

    val state by vm.state.collectAsStateWithLifecycle()

    Box(Modifier.fillMaxSize(), Alignment.Center) {
        when (state) {
            is OrderDetailState.Loading -> CircularProgressIndicator()

            is OrderDetailState.Success -> {
                val order = (state as OrderDetailState.Success).order

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            "Стіл ${order.tableNumber}",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(order.dishName, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(12.dp))
                        StatusChip(order.status)
                    }
                }
            }

            is OrderDetailState.Error -> Text(
                (state as OrderDetailState.Error).message,
                color = MaterialTheme.colorScheme.error
            )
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
            listOf("Всі", "Активне", "Готове").forEach {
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

@Composable
fun AddOrderScreen(
    navController: NavHostController,
    viewModel: OrdersViewModel = viewModel()
) {
    var table by remember { mutableStateOf("") }
    var dish by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Активне") }

    val isProcessing by viewModel.isProcessing.collectAsStateWithLifecycle()

    Column(Modifier.padding(16.dp)) {

        Text("Нове замовлення", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = table,
            onValueChange = { table = it },
            label = { Text("Номер столу") }
        )

        OutlinedTextField(
            value = dish,
            onValueChange = { dish = it },
            label = { Text("Страва") }
        )

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                viewModel.addOrder(
                    OrderEntity(
                        tableNumber = table.toIntOrNull() ?: 0,
                        dishName = dish,
                        status = status
                    )
                )
                navController.popBackStack()
            },
            enabled = !isProcessing
        ) {
            Text("Зберегти")
        }
    }
}

/* ================= PREVIEWS ================= */

@Preview(showBackground = true)
@Composable
fun ListLightPreview() {
    Lab_6Theme(false) { ListTab {} }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun ListDarkPreview() {
    Lab_6Theme(true) { ListTab {} }
}

@Preview(showBackground = true)
@Composable
fun GridLightPreview() {
    Lab_6Theme(false) { GridTab {} }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun GridDarkPreview() {
    Lab_6Theme(true) { GridTab {} }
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