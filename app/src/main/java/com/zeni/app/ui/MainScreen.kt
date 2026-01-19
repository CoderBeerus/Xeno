package com.zeni.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.zeni.app.ui.detail.DetailScreen
import com.zeni.app.ui.downloads.DownloadsScreen
import com.zeni.app.ui.home.HomeScreen
import com.zeni.app.ui.mylist.MyListScreen
import com.zeni.app.ui.player.PlayerScreen
import com.zeni.app.ui.screens.SeeAllScreen
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Composable
fun MainScreen() {
    val navController = rememberNavController()

    val items = listOf("Home", "My List", "Downloads")
    val icons = listOf(Icons.Default.Home, Icons.Default.Favorite, Icons.Default.Download)

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            // Hide bottom bar on Player and Detail and SeeAll
            val showBottomBar = currentDestination?.route in items

            if (showBottomBar) {
                NavigationBar {
                    items.forEachIndexed { index, screen ->
                        NavigationBarItem(
                            icon = { Icon(icons[index], contentDescription = screen) },
                            label = { Text(screen) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen } == true,
                            onClick = {
                                navController.navigate(screen) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "Home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("Home") {
                HomeScreen(
                    onAnimeClick = { id -> navController.navigate("Detail/$id") },
                    onSeeAllClick = { title -> navController.navigate("SeeAll/$title") }
                )
            }
            composable("My List") {
                MyListScreen(
                    onAnimeClick = { id -> navController.navigate("Detail/$id") }
                )
            }
            composable("Downloads") {
                DownloadsScreen(
                    onPlayClick = { url ->
                        val encodedUrl = URLEncoder.encode(url, StandardCharsets.UTF_8.toString())
                        navController.navigate("Player/0/offline/$encodedUrl")
                    }
                )
            }
            composable(
                "SeeAll/{title}",
                arguments = listOf(navArgument("title") { type = NavType.StringType })
            ) { backStackEntry ->
                val title = backStackEntry.arguments?.getString("title") ?: "Anime"
                SeeAllScreen(
                    title = title,
                    onBackClick = { navController.popBackStack() },
                    onAnimeClick = { id -> navController.navigate("Detail/$id") }
                )
            }
            composable(
                "Detail/{animeId}",
                arguments = listOf(navArgument("animeId") { type = NavType.IntType })
            ) { backStackEntry ->
                val animeId = backStackEntry.arguments?.getInt("animeId") ?: 0
                DetailScreen(
                    onPlayEpisode = { url, episodeId ->
                        val encodedUrl = URLEncoder.encode(url, StandardCharsets.UTF_8.toString())
                        val encodedEpisodeId = URLEncoder.encode(episodeId, StandardCharsets.UTF_8.toString())
                        navController.navigate("Player/$animeId/$encodedEpisodeId/$encodedUrl")
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(
                "Player/{animeId}/{episodeId}/{url}",
                arguments = listOf(
                    navArgument("animeId") { type = NavType.IntType },
                    navArgument("episodeId") { type = NavType.StringType },
                    navArgument("url") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val animeId = backStackEntry.arguments?.getInt("animeId") ?: 0
                val episodeId = backStackEntry.arguments?.getString("episodeId") ?: ""
                val url = backStackEntry.arguments?.getString("url") ?: ""

                PlayerScreen(
                    animeId = animeId,
                    episodeId = episodeId,
                    streamUrl = url,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
