package com.cauaalves.agenthub.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cauaalves.agenthub.presentation.detail.AgentDetailScreen
import com.cauaalves.agenthub.presentation.home.HomeScreen

object Routes {
    const val HOME = "home"
    const val AGENT_DETAIL = "agent/{agentId}"
    fun agentDetail(agentId: String) = "agent/$agentId"
}

@Composable
fun AgentHubNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onAgentClick = { agentId ->
                    navController.navigate(Routes.agentDetail(agentId))
                }
            )
        }
        composable(
            Routes.AGENT_DETAIL,
            arguments = listOf(navArgument("agentId") { type = NavType.StringType })
        ) { backStackEntry ->
            val agentId = backStackEntry.arguments?.getString("agentId") ?: ""
            AgentDetailScreen(
                agentId = agentId,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
