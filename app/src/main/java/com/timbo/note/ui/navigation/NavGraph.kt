package com.timbo.note.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.timbo.note.TimboApplication
import com.timbo.note.domain.LocalUser
import com.timbo.note.ui.folder.FolderScreen
import com.timbo.note.ui.folder.FolderViewModel
import com.timbo.note.ui.home.HomeScreen
import com.timbo.note.ui.home.HomeViewModel
import com.timbo.note.ui.splash.SplashScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    appController: TimboApplication,
    openTimboId: String? = null
) {
    androidx.compose.runtime.LaunchedEffect(openTimboId) {
        if (openTimboId != null) {
            navController.navigate("timbo/$openTimboId") {
                popUpTo("home") { inclusive = false }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = "splash",
        enterTransition = { androidx.compose.animation.fadeIn() },
        exitTransition = { androidx.compose.animation.fadeOut() },
        popEnterTransition = { androidx.compose.animation.fadeIn() },
        popExitTransition = { androidx.compose.animation.fadeOut() }
    ) {
        composable("splash") {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate("home") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }

        composable("home") {
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.Factory(
                    appController.profileRepository,
                    appController.folderRepository,
                    appController.timboRepository,
                    appController.contentBlockRepository,
                    appController.aiChatRepository
                )
            )
            HomeScreen(
                viewModel = homeViewModel,
                onNavigateToFolder = { folderId ->
                    navController.navigate("folder/$folderId")
                },
                onNavigateToSearch = { navController.navigate("search") },
                onNavigateToProfile = { navController.navigate("profile") },
                onNavigateToTimbo = { timboId ->
                    navController.navigate("timbo/$timboId")
                },
                onNavigateToGlobalChat = { navController.navigate("ai_chat?timboId=") }
            )
        }

        composable(
            route = "folder/{folderId}",
            arguments = listOf(navArgument("folderId") { type = NavType.StringType }),
            enterTransition = { androidx.compose.animation.slideInHorizontally(initialOffsetX = { it }) },
            exitTransition = { androidx.compose.animation.slideOutHorizontally(targetOffsetX = { -it }) },
            popEnterTransition = { androidx.compose.animation.slideInHorizontally(initialOffsetX = { -it }) },
            popExitTransition = { androidx.compose.animation.slideOutHorizontally(targetOffsetX = { it }) }
        ) { backStackEntry ->
            val folderId = backStackEntry.arguments?.getString("folderId") ?: return@composable
            val folderViewModel: FolderViewModel = viewModel(
                factory = FolderViewModel.Factory(
                    folderId,
                    appController.folderRepository,
                    appController.timboRepository,
                    appController.contentBlockRepository,
                    appController.alarmScheduler
                )
            )
            FolderScreen(
                viewModel = folderViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToTimbo = { timboId ->
                    navController.navigate("timbo/$timboId")
                }
            )
        }

        composable(
            route = "timbo/{timboId}",
            enterTransition = { androidx.compose.animation.slideInHorizontally(initialOffsetX = { it }) },
            exitTransition = { androidx.compose.animation.slideOutHorizontally(targetOffsetX = { -it }) },
            popEnterTransition = { androidx.compose.animation.slideInHorizontally(initialOffsetX = { -it }) },
            popExitTransition = { androidx.compose.animation.slideOutHorizontally(targetOffsetX = { it }) }
        ) { backStackEntry ->
            val timboId = backStackEntry.arguments?.getString("timboId") ?: return@composable
            val timboViewModel: com.timbo.note.ui.timbo.TimboViewModel = viewModel(
                factory = com.timbo.note.ui.timbo.TimboViewModel.Factory(
                    timboId,
                    appController.timboRepository,
                    appController.contentBlockRepository,
                    appController.alarmScheduler
                )
            )
            com.timbo.note.ui.timbo.TimboScreen(
                viewModel = timboViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToGlobalChat = { navController.navigate("ai_chat?timboId=$timboId") }
            )
        }

        composable("search") {
            val searchViewModel: com.timbo.note.ui.search.SearchViewModel = viewModel(
                factory = com.timbo.note.ui.search.SearchViewModel.Factory(
                    appController.timboRepository,
                    appController.folderRepository,
                    LocalUser.ID
                )
            )
            com.timbo.note.ui.search.SearchScreen(
                viewModel = searchViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToTimbo = { timboId ->
                    navController.navigate("timbo/$timboId")
                }
            )
        }

        composable("profile") {
            val profileViewModel: com.timbo.note.ui.profile.ProfileViewModel = viewModel(
                factory = com.timbo.note.ui.profile.ProfileViewModel.Factory(
                    appController.profileRepository,
                    appController.settingsRepository,
                    appController.database
                )
            )
            com.timbo.note.ui.profile.ProfileScreen(
                viewModel = profileViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "ai_chat?timboId={timboId}",
            arguments = listOf(navArgument("timboId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }),
            enterTransition = { androidx.compose.animation.slideInVertically(initialOffsetY = { it }) },
            exitTransition = { androidx.compose.animation.fadeOut() },
            popEnterTransition = { androidx.compose.animation.fadeIn() },
            popExitTransition = { androidx.compose.animation.slideOutVertically(targetOffsetY = { it }) }
        ) { backStackEntry ->
            val timboId = backStackEntry.arguments?.getString("timboId")

            val aiChatViewModel: com.timbo.note.ui.chat.AIChatViewModel = viewModel(
                factory = com.timbo.note.ui.chat.AIChatViewModel.Factory(
                    appController.aiChatRepository,
                    LocalUser.ID,
                    timboId
                )
            )

            com.timbo.note.ui.chat.AIChatScreen(
                viewModel = aiChatViewModel,
                timboTitle = "Chat",
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun PlaceholderScreen(title: String, onClickUrl: (() -> Unit)? = null) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = title, fontSize = androidx.compose.ui.unit.TextUnit(24f, androidx.compose.ui.unit.TextUnitType.Sp))
            if (onClickUrl != null) {
                Spacer(modifier = Modifier.height(16.dp))
                androidx.compose.material3.Button(onClick = onClickUrl) {
                    Text("Action Placeholder")
                }
            }
        }
    }
}
