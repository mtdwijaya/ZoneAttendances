package com.example.zonaabsensi.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.zonaabsensi.R
import com.example.zonaabsensi.data.prefs.UserPreferences
import com.example.zonaabsensi.ui.absen.AbsenScreen
import com.example.zonaabsensi.ui.izin.IzinScreen
import com.example.zonaabsensi.ui.login.LoginScreen
import com.example.zonaabsensi.ui.profil.ProfilScreen
import com.example.zonaabsensi.ui.riwayat.DetailAbsensiScreen
import com.example.zonaabsensi.ui.riwayat.DetailIzinScreen
import com.example.zonaabsensi.ui.riwayat.RiwayatScreen

private object Routes {
    const val Login = "login"
    const val Absen = "absen"
    const val Riwayat = "riwayat"
    const val Profil = "profil"
    const val Izin = "izin"
    const val Detail = "detail/{id}"
    const val DetailIzin = "detail-izin/{id}"

    fun detail(id: Long) = "detail/$id"
    fun detailIzin(id: Long) = "detail-izin/$id"
}

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector
)

@Composable
fun AbsenKuNav(userPreferences: UserPreferences) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val profile by userPreferences.profile.collectAsStateWithLifecycle(
        initialValue = com.example.zonaabsensi.data.prefs.UserProfile()
    )

    val destinations = listOf(
        TopLevelDestination(Routes.Absen, R.string.tab_absen, Icons.Filled.Place),
        TopLevelDestination(Routes.Riwayat, R.string.tab_riwayat, Icons.Filled.History),
        TopLevelDestination(Routes.Profil, R.string.tab_profil, Icons.Filled.Person)
    )

    val showBottomBar = currentRoute in destinations.map { it.route }

    LaunchedEffect(profile.isLoggedIn, currentRoute) {
        when {
            profile.isLoggedIn && currentRoute == Routes.Login -> {
                navController.navigate(Routes.Absen) {
                    popUpTo(Routes.Login) { inclusive = true }
                }
            }
            !profile.isLoggedIn && currentRoute != null && currentRoute != Routes.Login -> {
                navController.navigate(Routes.Login) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    destinations.forEach { destination ->
                        NavigationBarItem(
                            selected = currentRoute == destination.route,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = stringResource(destination.labelRes)
                                )
                            },
                            label = { Text(stringResource(destination.labelRes)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (profile.isLoggedIn) Routes.Absen else Routes.Login,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.Login) {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate(Routes.Absen) {
                            popUpTo(Routes.Login) { inclusive = true }
                        }
                    }
                )
            }
            composable(Routes.Absen) {
                AbsenScreen(
                    onAjukanIzin = { navController.navigate(Routes.Izin) }
                )
            }
            composable(Routes.Izin) {
                IzinScreen(
                    onBack = { navController.popBackStack() },
                    onSubmitted = {
                        navController.navigate(Routes.Riwayat) {
                            popUpTo(Routes.Absen)
                        }
                    }
                )
            }
            composable(Routes.Riwayat) {
                RiwayatScreen(
                    onOpenAbsensiDetail = { id ->
                        navController.navigate(Routes.detail(id))
                    },
                    onOpenIzinDetail = { id ->
                        navController.navigate(Routes.detailIzin(id))
                    }
                )
            }
            composable(Routes.Profil) {
                ProfilScreen(
                    onLoggedOut = {
                        navController.navigate(Routes.Login) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            composable(
                route = Routes.Detail,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: return@composable
                DetailAbsensiScreen(
                    absensiId = id,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Routes.DetailIzin,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: return@composable
                DetailIzinScreen(
                    izinId = id,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
