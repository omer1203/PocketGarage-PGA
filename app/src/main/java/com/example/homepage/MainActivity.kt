package com.example.homepage

import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.homepage.ui.theme.HomePageTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.time.LocalDate


class MainActivity : ComponentActivity() {
    private lateinit var databaseHelper: DatabaseHelper
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        databaseHelper = DatabaseHelper(this)
        val sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        val savedUserId = sharedPref.getString("userId", null)

        setContent {
            HomePageTheme {
                var showSplash by remember { mutableStateOf(true) }
                if (showSplash) {
                    SplashScreen {
                        showSplash = false
                    }
                } else {
                    AppNavigation(databaseHelper, savedUserId)
                }
            }
        }
    }

    @Composable
    fun AppNavigation(databaseHelper: DatabaseHelper, savedUserId: String?) {
        val navController = rememberNavController()
        val drawerState = rememberDrawerState(DrawerValue.Closed)
        val scope = rememberCoroutineScope()

        val startDestination = if (savedUserId != null) "home/${savedUserId}" else "login"

        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            composable("login") {
                LoginScreen(navController, databaseHelper)
            }
            composable("registration") {
                RegistrationScreen(
                    navController = navController,
                    databaseHelper = databaseHelper
                )
            }
            composable(
                route = "home/{userId}",
                arguments = listOf(navArgument("userId") { type = NavType.StringType })
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId") ?: ""
                MainContent(navController, drawerState, scope, databaseHelper, userId)
            }
            composable(
                "RecommendedShops/{userId}",
                arguments = listOf(navArgument("userId") { type = NavType.StringType })
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId") ?: ""
                MainContent(navController, drawerState, scope, databaseHelper, userId) {
                    RecommendedShops()
                }
            }
            composable(
                route = "Market/{userId}",
                arguments = listOf(navArgument("userId") { type = NavType.StringType })
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId") ?: ""
                MainContent(navController, drawerState, scope, databaseHelper, userId) {
                    VehicleComparisonScreen(
                        fetchMarketValues = ::fetchMarketValues,
                        fetchOwnershipCost = ::fetchOwnershipCost
                    )
                }
            }
            composable(
                route = "AnnualMaintenance/{userId}",
                arguments = listOf(navArgument("userId") { type = NavType.StringType })
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId") ?: ""
                MainContent(navController, drawerState, scope, databaseHelper, userId) {
                    AnnualMaintenanceScreen(databaseHelper = databaseHelper)
                }
            }
            composable(
                route = "addVehicles/{userId}",
                arguments = listOf(navArgument("userId") { type = NavType.StringType })
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId") ?: ""
                MainContent(navController, drawerState, scope, databaseHelper, userId) {
                    AddVehiclesScreen(
                        navController = navController,
                        databaseHelper = databaseHelper
                    )
                }
            }
            composable(
                route = "profile/{userId}",
                arguments = listOf(navArgument("userId") { type = NavType.StringType })
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId") ?: ""
                ProfileScreen(
                    navController = navController,
                    databaseHelper = databaseHelper,
                    userId = userId
                )
            }
            composable(
                route = "myVehicles/{userId}",
                arguments = listOf(navArgument("userId") { type = NavType.StringType })
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId") ?: ""
                val vehicles = databaseHelper.getAllVehicles()
                MainContent(navController, drawerState, scope, databaseHelper, userId) {
                    MyVehiclesScreen(
                        navController = navController,
                        databaseHelper = databaseHelper,
                        userId = userId,
                        vehicles = vehicles
                    )
                }
            }
            composable(
                route = "editVehicles/{vehicleId}",
                arguments = listOf(navArgument("vehicleId") { type = NavType.StringType })
            ) { backStackEntry ->
                val vehicleId = backStackEntry.arguments?.getString("vehicleId") ?: ""
                val userId = backStackEntry.arguments?.getString("userId") ?: ""
                MainContent(navController, drawerState, scope, databaseHelper, userId) {
                    EditVehicleScreen(
                        navController = navController,
                        databaseHelper = databaseHelper,
                        vehicleId = vehicleId
                    )
                }
            }
        }
    }

    @Composable
    fun MainContent(
        navController: NavController,
        drawerState: DrawerState,
        scope: CoroutineScope,
        databaseHelper: DatabaseHelper,
        userId: String,
        content: @Composable () -> Unit = {
            ScreenContent(
                navController,
                databaseHelper
            )
        } // Pass databaseHelper
    ) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    DrawerContent(navController, userId)
                }
            }
        ) {
            Scaffold(
                topBar = {
                    TopBar(
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        navController,
                        userId
                    )
                }
            ) { padding ->
                Box(modifier = Modifier.padding(padding))
                {
                    content()
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun TopBar(
        onOpenDrawer: () -> Unit, // Return type should be Unit, not Job
        navController: NavController,
        userId: String
    ) {
        var isDropdownExpanded by remember { mutableStateOf(false) } // State for dropdown
        val context = LocalContext.current

        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF812928)
            ),
            navigationIcon = {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Menu",
                    modifier = Modifier
                        .padding(start = 16.dp, end = 8.dp)
                        .size(28.dp)
                        .clickable { onOpenDrawer() }
                )
            },
            title = {
                Text(text = "Menu", color = Color.White, fontWeight = FontWeight.Bold)
            },
            actions = {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = "Account",
                    modifier = Modifier
                        .padding(start = 8.dp, end = 16.dp)
                        .size(28.dp)
                        .clickable { isDropdownExpanded = true }
                )
                DropdownMenu(
                    expanded = isDropdownExpanded,
                    onDismissRequest = { isDropdownExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Profile") },
                        onClick = {
                            isDropdownExpanded = false
                            navController.navigate("profile/$userId")
                        }
                    )

                    DropdownMenuItem(
                        text = { Text("Logout") },
                        onClick = {
                            isDropdownExpanded = false
                            val sharedPref =
                                context.getSharedPreferences("UserSession", Context.MODE_PRIVATE)
                            with(sharedPref.edit()) {
                                clear()
                                apply()
                            }
                            navController.navigate("login") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    )
                }
            }
        )
    }


    @Composable
    fun DrawerContent(navController: NavController, userId: String, modifier: Modifier = Modifier) {
        Column(modifier = modifier.fillMaxSize().background(color = Color.White).padding(16.dp)) {
            Text(
                text = "Pocket Garage",
                fontSize = 24.sp,
                modifier = Modifier.padding(bottom = 16.dp),
                color = Color(0xFFB13D3D),
                fontWeight = FontWeight.Bold
            )
            Divider(color = Color.Gray, thickness = 1.dp)
            Spacer(modifier = Modifier.height(16.dp))

            NavigationDrawerItem(
                icon = {
                    Icon(
                        Icons.Filled.Home,
                        contentDescription = "Home",
                        modifier = Modifier.size(27.dp)
                    )
                },
                label = {
                    Text(
                        "Home",
                        fontSize = 17.sp,
                        color = Color(0xFFB13D3D),
                        fontWeight = FontWeight.Bold
                    )
                },
                selected = false,
                onClick = { navController.navigate("home/$userId") }
            )

            Spacer(modifier = Modifier.height(4.dp))
            NavigationDrawerItem(
                icon = {
                    Icon(
                        imageVector = Icons.Filled.AccountCircle,
                        contentDescription = "My Vehicles",
                        modifier = Modifier.size(27.dp)
                    )
                },
                label = {
                    Text(
                        text = "My Vehicles",
                        fontSize = 17.sp,
                        color = Color(0xFFB13D3D),
                        fontWeight = FontWeight.Bold
                    )
                },
                selected = false,
                onClick = {
                    // Ensure the userId is passed in the route
                    navController.navigate("myVehicles/$userId")
                }
            )
            Spacer(modifier = Modifier.height(4.dp))
            NavigationDrawerItem(
                icon = {
                    Icon(
                        Icons.Filled.Info,
                        contentDescription = "Annual Maintenance",
                        modifier = Modifier.size(27.dp)
                    )
                },
                label = {
                    Text(
                        "Annual Maintenance",
                        fontSize = 17.sp,
                        color = Color(0xFFB13D3D),
                        fontWeight = FontWeight.Bold
                    )
                },
                selected = false,
                onClick = { navController.navigate("AnnualMaintenance/$userId") }
            )
            Spacer(modifier = Modifier.height(4.dp))


            NavigationDrawerItem(
                icon = {
                    Icon(
                        Icons.Filled.Build,
                        contentDescription = "Recommended Shops",
                        modifier = Modifier.size(27.dp)
                    )
                },
                label = {
                    Text(
                        "Recommended Shops",
                        fontSize = 17.sp,
                        color = Color(0xFFB13D3D),
                        fontWeight = FontWeight.Bold
                    )
                },
                selected = false,
                onClick = { navController.navigate("RecommendedShops/$userId") }
            )

            Spacer(modifier = Modifier.height(4.dp))

            NavigationDrawerItem(
                icon = {
                    Icon(
                        Icons.Filled.DateRange,
                        contentDescription = "Market Value",
                        modifier = Modifier.size(27.dp)
                    )
                },
                label = {
                    Text(
                        "Market Value",
                        fontSize = 17.sp,
                        color = Color(0xFFB13D3D),
                        fontWeight = FontWeight.Bold
                    )
                },
                selected = false,
                onClick = { navController.navigate("Market/$userId") }
            )


        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun MainteanceCard(
        maintenanceTask: String,
        dueDate: String,
        onTaskCompleted: () -> Unit
    ) {
        var isChecked by remember { mutableStateOf(false) }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = maintenanceTask, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "Due: $dueDate",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (dueDate == "Not Available") Color.Gray else Color.Black
                    )
                }
                Checkbox(
                    checked = isChecked,
                    onCheckedChange = {
                        isChecked = it
                        if (it) onTaskCompleted()
                    }
                )
            }
        }
    }


    @OptIn(ExperimentalMaterial3Api::class)
    @RequiresApi(Build.VERSION_CODES.O)
    @Composable
    fun ScreenContent(navController: NavController, databaseHelper: DatabaseHelper) {
        val vehicles = remember { mutableStateListOf<Vehicle>() }
        var selectedVehicle by remember { mutableStateOf<Vehicle?>(null) }
        var isDropdownExpanded by remember { mutableStateOf(false) }
        var upcomingMaintenance by remember { mutableStateOf(emptyList<Pair<String, String>>()) }

        // Load vehicles and set default
        LaunchedEffect(Unit) {
            vehicles.addAll(databaseHelper.getAllVehicles())
            selectedVehicle = vehicles.firstOrNull()
        }

        // Refresh maintenance when the selected vehicle changes
        LaunchedEffect(selectedVehicle) {
            selectedVehicle?.let { vehicle ->
                upcomingMaintenance = databaseHelper.getUpcomingMaintenance(vehicle.id)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Dropdown for car selection
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Select a Vehicle: ${selectedVehicle?.detail ?: "None"}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clickable { isDropdownExpanded = true }
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(0.6f))
                        .padding(12.dp),
                    style = MaterialTheme.typography.bodyLarge
                )

                DropdownMenu(
                    expanded = isDropdownExpanded,
                    onDismissRequest = { isDropdownExpanded = false }
                ) {
                    vehicles.forEach { vehicle ->
                        DropdownMenuItem(
                            text = { Text(text = vehicle.detail) },
                            onClick = {
                                selectedVehicle = vehicle
                                isDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            // Maintenance List for the Selected Car
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(upcomingMaintenance) { task ->
                    MainteanceCard(
                        maintenanceTask = task.first,
                        dueDate = task.second,
                        onTaskCompleted = {
                            selectedVehicle?.let { vehicle ->
                                val (columnName, intervalMonths) = when (task.first) {
                                    "Oil Change" -> "lastOilChange" to 6
                                    "ATF Change" -> "lastATFChange" to 24
                                    "Air Filter Change" -> "lastAirFilterChange" to 12
                                    "Brake Inspection" -> "lastBrakeInspection" to 12
                                    "Tire Rotation" -> "lastTireRotation" to 6
                                    "Annual Inspection" -> "lastAnnualInspection" to 12
                                    else -> throw IllegalArgumentException("Unknown maintenance task: ${task.first}")
                                }
                                databaseHelper.markMaintenanceAsCompleted(
                                    vehicle.id,
                                    columnName,
                                    intervalMonths
                                )
                                upcomingMaintenance =
                                    databaseHelper.getUpcomingMaintenance(vehicle.id)
                            }
                        }
                    )
                }
            }


        }
    }


    @Composable
    fun SplashScreen(onSplashFinished: () -> Unit) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            // Replace "app_icon" with the actual name of your drawable resource
            Image(
                painter = painterResource(id = R.drawable.appicon),
                contentDescription = "App Logo",
                modifier = Modifier.size(150.dp) // Adjust size as needed
            )
        }

        // Simulate a delay for the splash screen
        LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(2000L) // 2 seconds delay
            onSplashFinished()
        }
    }


}
