package com.dualspace.app.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.dualspace.app.data.local.database.DualSpaceDatabase
import com.dualspace.app.data.model.SupportLevel
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class AppRepositoryTest {

    private lateinit var database: DualSpaceDatabase
    private lateinit var context: Context
    private lateinit var repository: AppRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(
            context,
            DualSpaceDatabase::class.java
        ).allowMainThreadQueries().build()
        repository = AppRepository(context, database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `checkAppSupport should return correct support level`() = runTest {
        // Test supported app
        val supportedLevel = repository.checkAppSupport("com.whatsapp")
        assertTrue(supportedLevel == SupportLevel.LIMITED || supportedLevel == SupportLevel.SUPPORTED)
        
        // Test unsupported app
        val unsupportedLevel = repository.checkAppSupport("com.android.settings")
        assertEquals(SupportLevel.NOT_SUPPORTED, unsupportedLevel)
    }

    @Test
    fun `getInstalledApps should filter system apps`() = runTest {
        val apps = repository.getInstalledApps()
        
        // Should not contain system apps
        assertFalse(apps.any { it.packageName == "com.android.settings" })
        assertFalse(apps.any { it.packageName == "com.google.android.gms" })
    }
}
