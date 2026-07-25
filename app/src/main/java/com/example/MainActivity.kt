package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.ArticleEntity
import com.example.ui.screens.*
import com.example.ui.theme.NexusHealthTheme
import com.example.ui.viewmodel.HealthViewModel
import com.example.worker.OutbreakWorker
import androidx.work.*
import java.util.concurrent.TimeUnit

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Chat : Screen("chat", "AI Chat", Icons.Default.SmartToy)
    object Triage : Screen("triage", "Triage", Icons.Default.MedicalServices)
    object Tools : Screen("tools", "Health Suite", Icons.Default.BuildCircle)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    object Outbreak : Screen("outbreak", "Outbreaks", Icons.Default.Radar)
    object Journal : Screen("journal", "Journal", Icons.Default.Book)
    object Login : Screen("login", "Login", Icons.Default.Lock)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Schedule 4-hour background WorkManager for regional disease outbreak alerts & case spikes
        val outbreakRequest = PeriodicWorkRequestBuilder<OutbreakWorker>(4, TimeUnit.HOURS)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()

        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "OutbreakCheck",
            ExistingPeriodicWorkPolicy.KEEP,
            outbreakRequest
        )

        setContent {
            NexusHealthTheme {
                NexusHealthApp()
            }
        }
    }
}

@Composable
fun NexusHealthApp() {
    val navController = rememberNavController()
    val viewModel: HealthViewModel = viewModel()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    var selectedArticle by remember { mutableStateOf<ArticleEntity?>(null) }

    val bottomNavItems = listOf(
        Screen.Home,
        Screen.Chat,
        Screen.Triage,
        Screen.Tools,
        Screen.Profile
    )

    val showBottomBar = currentRoute in bottomNavItems.map { it.route }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.testTag("main_bottom_navigation")
                ) {
                    bottomNavItems.forEach { screen ->
                        val isSelected = currentRoute == screen.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = screen.title
                                )
                            },
                            label = { Text(screen.title) },
                            modifier = Modifier.testTag("nav_item_${screen.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToTriage = { navController.navigate(Screen.Triage.route) },
                    onNavigateToChat = { navController.navigate(Screen.Chat.route) },
                    onNavigateToOutbreakMap = { navController.navigate(Screen.Outbreak.route) },
                    onArticleClick = { article ->
                        selectedArticle = article
                        navController.navigate("article_detail")
                    }
                )
            }

            composable(Screen.Chat.route) {
                ChatScreen(viewModel = viewModel)
            }

            composable(Screen.Triage.route) {
                TriageScreen(
                    viewModel = viewModel,
                    onNavigateToChat = { navController.navigate(Screen.Chat.route) }
                )
            }

            composable(Screen.Tools.route) {
                ToolsScreen(viewModel = viewModel)
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    viewModel = viewModel,
                    onNavigateToChat = { navController.navigate(Screen.Chat.route) }
                )
            }

            composable(Screen.Outbreak.route) {
                OutbreakMapScreen(viewModel = viewModel)
            }

            composable(Screen.Journal.route) {
                JournalScreen(
                    viewModel = viewModel,
                    onNavigateToTriage = { navController.navigate(Screen.Triage.route) }
                )
            }

            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = viewModel,
                    onLoginSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }

            composable("article_detail") {
                val article = selectedArticle
                if (article != null) {
                    ArticleDetailScreen(
                        article = article,
                        onBackClick = { navController.popBackStack() },
                        onConsultAIClick = {
                            viewModel.sendMessageToAI("Tell me more about ${article.title} and prevention steps.")
                            navController.navigate(Screen.Chat.route)
                        }
                    )
                }
            }
        }
    }
}
