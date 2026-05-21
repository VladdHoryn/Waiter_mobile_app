package com.example.lab_6

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.*
import androidx.navigation.compose.*
import com.example.lab_6.ViewModel.*
import com.example.lab_6.ui.theme.Lab_6Theme
import androidx.compose.material3.IconButton
import androidx.compose.material3.windowsizeclass.*
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.DpSize
import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext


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
                ProfileTab(navController, vm)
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
        composable("permissions") {
            MainScaffold(navController, isDarkTheme, onToggleTheme) {
                LocationPermissionScreen()
            }
        }
        composable("location") {

            MainScaffold(
                navController,
                isDarkTheme,
                onToggleTheme
            ) {
                LocationScreen()
            }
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
        "profile" to Icons.Default.Person,
        "location" to Icons.Default.Done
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
fun LocationScreen(
    vm: LocationViewModel = viewModel()
) {

    val context = LocalContext.current

    val state by vm.state.collectAsStateWithLifecycle()

    var permissionGranted by remember {
        mutableStateOf(vm.hasLocationPermission())
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->

        permissionGranted = granted

        if (granted) {
            vm.loadLocation()
        }
    }

    LaunchedEffect(Unit) {
        if (permissionGranted) {
            vm.loadLocation()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            "Геолокація",
            style = MaterialTheme.typography.headlineSmall
        )

        if (!permissionGranted) {

            Text("Доступ до геолокації відхилено")

            Button(
                onClick = {

                    launcher.launch(
                        Manifest.permission.ACCESS_FINE_LOCATION
                    )
                }
            ) {
                Text("Надати доступ")
            }

            OutlinedButton(
                onClick = {

                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts(
                            "package",
                            context.packageName,
                            null
                        )
                    )

                    context.startActivity(intent)
                }
            ) {
                Text("Перейти в налаштування")
            }

        } else {

            if (state.isLoading) {

                CircularProgressIndicator()

            } else if (state.error != null) {

                Text(
                    state.error ?: "",
                    color = MaterialTheme.colorScheme.error
                )

            } else {

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Text("Latitude: ${state.latitude}")
                        Text("Longitude: ${state.longitude}")

                        Text(
                            "Accuracy: ${
                                state.accuracy?.toInt()
                            } м"
                        )

                        Text(
                            "Останнє оновлення: ${
                                state.lastUpdate
                            }"
                        )

                        Text(
                            "Відстань до ресторану: ${
                                state.distanceToRestaurant?.toInt()
                            } м"
                        )
                    }
                }

                Button(
                    onClick = {
                        vm.loadLocation()
                    }
                ) {
                    Text("Оновити локацію")
                }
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

//@Preview(showBackground = true)
//@Composable
//fun ProfileLightPreview() {
//    Lab_6Theme(false) { ProfileTab() }
//}
//
//@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
//@Composable
//fun ProfileDarkPreview() {
//    Lab_6Theme(true) { ProfileTab() }
//}