package com.electromind.ai

import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.electromind.ai.ui.ElectroMindViewModel
import com.electromind.ai.ui.screens.AboutScreen
import com.electromind.ai.ui.screens.CalculatorsScreen
import com.electromind.ai.ui.screens.ChatScreen
import com.electromind.ai.ui.screens.HistoryScreen
import com.electromind.ai.ui.screens.HomeScreen
import com.electromind.ai.ui.screens.KnowledgeBaseScreen
import com.electromind.ai.ui.screens.SettingsScreen
import com.electromind.ai.ui.theme.ElectroColors
import com.electromind.ai.ui.theme.ElectroMindTheme

sealed class ScreenRoute(val route: String, val labelRes: Int, val icon: ImageVector) {
    data object Home : ScreenRoute("home", R.string.nav_home, Icons.Rounded.Home)
    data object Chat : ScreenRoute("chat", R.string.nav_chat, Icons.Rounded.Chat)
    data object Library : ScreenRoute("library", R.string.nav_library, Icons.Rounded.MenuBook)
    data object Calculators : ScreenRoute("calculators", R.string.nav_calculators, Icons.Rounded.Calculate)
    data object History : ScreenRoute("history", R.string.nav_history, Icons.Rounded.History)
    data object Settings : ScreenRoute("settings", R.string.nav_settings, Icons.Rounded.Settings)
    data object About : ScreenRoute("about", R.string.nav_about, Icons.Rounded.Info)
}

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ElectroMindTheme {
                ElectroMindRoot()
            }
        }
    }
}

@Composable
fun ElectroMindRoot(vm: ElectroMindViewModel = viewModel()) {
    val settings by vm.settings.collectAsState()
    val layoutDirection = if (settings.languageCode == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr

    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: ScreenRoute.Home.route

    val modelPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            vm.importModelFromUri(uri)
        }
    }

    val packPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            vm.importKnowledgePackFromUri(uri)
        }
    }

    val navigateTo: (String) -> Unit = { target ->
        navController.navigate(target) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val bottomTabs = listOf(
        ScreenRoute.Home,
        ScreenRoute.Chat,
        ScreenRoute.Library,
        ScreenRoute.Calculators,
        ScreenRoute.History
    )

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(ElectroColors.Background),
            containerColor = ElectroColors.Background,
            bottomBar = {
                NavigationBar(
                    containerColor = ElectroColors.Surface,
                    contentColor = ElectroColors.TextPrimary
                ) {
                    bottomTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTo(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                            label = {
                                Text(
                                    text = stringResource(tab.labelRes),
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ElectroColors.ElectricBlue,
                                selectedTextColor = ElectroColors.ElectricBlue,
                                indicatorColor = ElectroColors.DeepBlue.copy(alpha = 0.25f),
                                unselectedIconColor = ElectroColors.TextSecondary,
                                unselectedTextColor = ElectroColors.TextSecondary
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = ScreenRoute.Home.route
                ) {
                    composable(ScreenRoute.Home.route) {
                        HomeScreen(
                            vm = vm,
                            onNavigate = navigateTo,
                            onPickModel = { modelPickerLauncher.launch(arrayOf("*/*")) }
                        )
                    }
                    composable(ScreenRoute.Chat.route) {
                        ChatScreen(
                            vm = vm,
                            onOpenSettings = { navigateTo(ScreenRoute.Settings.route) }
                        )
                    }
                    composable(ScreenRoute.Library.route) {
                        KnowledgeBaseScreen(
                            vm = vm,
                            onAskAi = { prompt ->
                                vm.startNewChat()
                                navigateTo(ScreenRoute.Chat.route)
                                vm.sendChatMessage(prompt)
                            },
                            onPickKnowledgePack = {
                                packPickerLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            }
                        )
                    }
                    composable(ScreenRoute.Calculators.route) {
                        CalculatorsScreen(vm = vm)
                    }
                    composable(ScreenRoute.History.route) {
                        HistoryScreen(
                            vm = vm,
                            onOpenSession = { sessionId ->
                                vm.openSession(sessionId)
                                navigateTo(ScreenRoute.Chat.route)
                            }
                        )
                    }
                    composable(ScreenRoute.Settings.route) {
                        SettingsScreen(
                            vm = vm,
                            onBack = { navController.popBackStack() },
                            onPickModel = { modelPickerLauncher.launch(arrayOf("*/*")) },
                            onPickKnowledgePack = {
                                packPickerLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            },
                            onOpenAbout = { navigateTo(ScreenRoute.About.route) }
                        )
                    }
                    composable(ScreenRoute.About.route) {
                        AboutScreen(
                            vm = vm,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
