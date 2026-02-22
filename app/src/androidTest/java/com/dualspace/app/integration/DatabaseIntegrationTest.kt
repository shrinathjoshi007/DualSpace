package com.dualspace.app.integration

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dualspace.app.data.local.database.DualSpaceDatabase
import com.dualspace.app.data.local.database.entity.InstanceEntity
import com.dualspace.app.data.model.RuntimeState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseIntegrationTest {

    private lateinit var database: DualSpaceDatabase

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            DualSpaceDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun testInstanceDaoInsertAndRetrieve() = runTest {
        val entity = InstanceEntity(
            id = "test-1",
            packageName = "com.test.app",
            instanceName = "Test Instance",
            runtimeState = RuntimeState.STOPPED,
            createdAt = System.currentTimeMillis(),
            lastOpenedAt = null,
            label = null
        )
        database.instanceDao().insertInstance(entity)
        val result = database.instanceDao().getInstanceById("test-1")
        assertNotNull(result)
        assertEquals(entity.id, result?.id)
        assertEquals(entity.packageName, result?.packageName)
    }

    @Test
    fun testInstanceDaoUpdateRuntimeState() = runTest {
        val entity = InstanceEntity(
            id = "test-1",
            packageName = "com.test.app",
            instanceName = "Test Instance",
            runtimeState = RuntimeState.RUNNING,
            createdAt = System.currentTimeMillis(),
            lastOpenedAt = null,
            label = null
        )
        database.instanceDao().insertInstance(entity)
        database.instanceDao().updateRuntimeState("test-1", RuntimeState.STOPPED)
        val result = database.instanceDao().getInstanceById("test-1")
        assertEquals(RuntimeState.STOPPED, result?.runtimeState)
    }

    @Test
    fun testInstanceDaoGetAllInstancesFlow() = runTest {
        val entity1 = InstanceEntity(
            id = "test-1",
            packageName = "com.test.app",
            instanceName = "Instance 1",
            runtimeState = RuntimeState.RUNNING,
            createdAt = System.currentTimeMillis(),
            lastOpenedAt = null,
            label = null
        )
        val entity2 = InstanceEntity(
            id = "test-2",
            packageName = "com.test.app",
            instanceName = "Instance 2",
            runtimeState = RuntimeState.STOPPED,
            createdAt = System.currentTimeMillis(),
            lastOpenedAt = null,
            label = null
        )
        database.instanceDao().insertInstance(entity1)
        database.instanceDao().insertInstance(entity2)
        val result = database.instanceDao().getAllInstances().first()
        assertEquals(2, result.size)
    }

    @Test
    fun testInstanceDaoGetCounts() = runTest {
        val entity1 = InstanceEntity(
            id = "test-1",
            packageName = "com.test.app",
            instanceName = "Instance 1",
            runtimeState = RuntimeState.RUNNING,
            createdAt = System.currentTimeMillis(),
            lastOpenedAt = null,
            label = null
        )
        val entity2 = InstanceEntity(
            id = "test-2",
            packageName = "com.test.app2",
            instanceName = "Instance 2",
            runtimeState = RuntimeState.STOPPED,
            createdAt = System.currentTimeMillis(),
            lastOpenedAt = null,
            label = null
        )
        database.instanceDao().insertInstance(entity1)
        database.instanceDao().insertInstance(entity2)
        val totalCount = database.instanceDao().getTotalInstanceCount()
        val activeAppCount = database.instanceDao().getActiveAppCount()
        val runningCount = database.instanceDao().getInstanceCountByRuntimeState(RuntimeState.RUNNING)
        assertEquals(2, totalCount)
        assertEquals(2, activeAppCount)
        assertEquals(1, runningCount)
    }
}
