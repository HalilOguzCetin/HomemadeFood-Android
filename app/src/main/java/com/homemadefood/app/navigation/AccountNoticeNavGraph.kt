package com.homemadefood.app.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.homemadefood.app.ui.auth.AccountNoticeScreen

fun NavGraphBuilder.accountNoticeNavGraph(
    onLogoutClick: () -> Unit
) {
    navigation(
        route = AppGraph.ACCOUNT_NOTICE,
        startDestination = AppDestination.AccountNotice.route
    ) {
        composable(AppDestination.AccountNotice.route) {
            AccountNoticeScreen(onLogoutClick = onLogoutClick)
        }
    }
}
