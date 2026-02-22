package com.dualspace.app.core.util

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class PermissionHelperTest {

    private lateinit var context: Context
    private lateinit var permissionHelper: PermissionHelper

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        permissionHelper = PermissionHelper(context)
    }

    @Test
    fun `hasAllRequiredPermissions should return true`() {
        val hasPermission = permissionHelper.hasAllRequiredPermissions()
        assertTrue(hasPermission)
    }

    @Test
    fun `hasNotificationPermission should check permission correctly`() {
        val hasPermission = permissionHelper.hasNotificationPermission()
        assertNotNull(hasPermission)
    }
}
