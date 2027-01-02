package com.homemadefood.app

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.homemadefood.app.ui.auth.AccountNoticeScreen
import com.homemadefood.app.ui.auth.MANAGEMENT_WEB_NOTICE
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AccountNoticeInstrumentedTest {
    @get:Rule val compose = createComposeRule()

    @Test fun adminSeesWebManagementNoticeAndCanLogOut() {
        var logoutRequested = false
        compose.setContent {
            AccountNoticeScreen(onLogoutClick = { logoutRequested = true })
        }

        compose.onNodeWithText(MANAGEMENT_WEB_NOTICE).assertExists()
        compose.onNodeWithText("Çıkış yap").performClick()
        compose.runOnIdle { assertTrue(logoutRequested) }
    }
}
