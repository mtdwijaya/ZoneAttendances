package com.example.zonaabsensi.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.zonaabsensi.R
import com.example.zonaabsensi.ui.absen.AbsenScreen
import com.example.zonaabsensi.ui.profil.ProfilScreen
import com.example.zonaabsensi.ui.riwayat.DetailAbsensiScreen
import com.example.zonaabsensi.ui.riwayat.RiwayatScreen

private object Routes {
    const val Absen = "absen"
    const val Riwayat = "riwayat"
    const val Profil = "profil"
    const val Detail = "detail/{id}"

    fun detail(id: Long) = "detail/$id"
}

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector
)

@Composable
fun AbsenKuNav() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val destinations = listOf(
        TopLevelDestination(Routes.Absen, R.string.tab_absen, Icons.Filled.Place),
        TopLevelDestination(Routes.Riwayat, R.string.tab_riwayat, Icons.Filled.History),
        TopLevelDestination(Routes.Profil, R.string.tab_profil, Icons.Filled.Person)
    )

    val showBottomBar = currentRoute in destinations.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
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
                            label = { Text(stringResource(destination.labelRes)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.Absen,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.Absen) {
                AbsenScreen()
            }
            composable(Routes.Riwayat) {
                RiwayatScreen(
                    onOpenDetail = { id ->
                        navController.navigate(Routes.detail(id))
                    }
                )
            }
            composable(Routes.Profil) {
                ProfilScreen()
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
        }
    }
}
