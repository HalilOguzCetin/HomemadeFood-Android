package com.homemadefood.app

import com.homemadefood.app.data.model.AppMode
import com.homemadefood.app.navigation.AppGraph
import com.homemadefood.app.navigation.resolveStartDestination
import org.junit.Assert.assertEquals
import org.junit.Test

class NavigationRoleTest {
    @Test fun adminUsesOnlyTheAccountNoticeGraph() {
        assertEquals(
            AppGraph.ACCOUNT_NOTICE,
            resolveStartDestination(true, "Admin", true, AppMode.PRODUCER)
        )
        assertEquals(
            AppGraph.ACCOUNT_NOTICE,
            resolveStartDestination(true, "admin", false, AppMode.CUSTOMER)
        )
    }

    @Test fun customerAndProducerNavigationStayIntact() {
        assertEquals(AppGraph.CUSTOMER, resolveStartDestination(true, "Customer", false, null))
        assertEquals(AppGraph.CUSTOMER, resolveStartDestination(true, "Customer", true, AppMode.CUSTOMER))
        assertEquals(AppGraph.PRODUCER, resolveStartDestination(true, "Customer", true, AppMode.PRODUCER))
        assertEquals(AppGraph.AUTH, resolveStartDestination(false, "Admin", false, null))
        assertEquals(AppGraph.AUTH, resolveStartDestination(true, "Courier", false, null))
    }
}
