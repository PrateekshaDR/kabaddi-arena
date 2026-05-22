package com.kabaddiarena.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kabaddiarena.app.ui.screens.HomeScreen
import com.kabaddiarena.app.ui.screens.LiveLoggerScreen
import com.kabaddiarena.app.ui.screens.MatchSummaryScreen
import com.kabaddiarena.app.ui.viewmodels.MatchViewModel

@Composable
fun AppNavigation(
    viewModel: MatchViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val matches by viewModel.allMatches.collectAsState()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                matches = matches,
                onStartMatch = { opponent, date ->
                    viewModel.startMatch(opponent, date) { matchId ->
                        navController.navigate("logger/$matchId")
                    }
                },
                onViewMatch = { matchId ->
                    navController.navigate("summary/$matchId")
                },
                onDeleteMatch = { match ->
                    viewModel.deleteMatch(match)
                }
            )
        }
        composable(
            route = "logger/{matchId}",
            arguments = listOf(navArgument("matchId") { type = NavType.LongType })
        ) { backStackEntry ->
            val matchId = backStackEntry.arguments?.getLong("matchId") ?: return@composable
            val matchWithActions by viewModel.getMatchWithActions(matchId).collectAsState(initial = null)

            LiveLoggerScreen(
                matchWithActions = matchWithActions,
                onLogRaid = { id, outcome, x, y ->
                    viewModel.logRaid(id, outcome, x, y)
                },
                onLogTackle = { id, outcome ->
                    viewModel.logTackle(id, outcome)
                },
                onUndo = { id ->
                    viewModel.undoLastAction(id)
                },
                onFinish = {
                    navController.navigate("summary/$matchId") {
                        popUpTo("home")
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable(
            route = "summary/{matchId}",
            arguments = listOf(navArgument("matchId") { type = NavType.LongType })
        ) { backStackEntry ->
            val matchId = backStackEntry.arguments?.getLong("matchId") ?: return@composable
            val matchWithActions by viewModel.getMatchWithActions(matchId).collectAsState(initial = null)

            MatchSummaryScreen(
                matchWithActions = matchWithActions,
                onSaveVideoLink = { id, videoLink ->
                    viewModel.updateBestRaidVideo(id, videoLink)
                },
                onNavigateBack = {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
    }
}
