package com.dualspace.app.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.dualspace.app.data.local.database.DualSpaceDatabase
import com.dualspace.app.data.model.Instance
import com.dualspace.app.data.model.RuntimeState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class InstanceRepositoryTest {

    private lateinit var database: DualSpaceDatabase
    private lateinit var repository: InstanceRepository

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            DualSpaceDatabase::class.java
        ).allowMainThreadQueries().build()
        repository = InstanceRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `insertInstance should save instance to database`() = runTest {
        val instance = Instance(
            id = "test-1",
            packageName = "com.test.app",
            instanceName = "Test Instance",
            runtimeState = RuntimeState.RUNNING,
            createdAt = System.currentTimeMillis(),
            lastOpenedAt = null,
            label = null
        )
        repository.insertInstance(instance)
        val result = repository.getInstanceById("test-1")
        assertNotNull(result)
        assertEquals(instance.id, result?.id)
        assertEquals(instance.packageName, result?.packageName)
        assertEquals(instance.instanceName, result?.instanceName)
        assertEquals(instance.runtimeState, result?.runtimeState)
    }

    @Test
    fun `getAllInstances should return all instances`() = runTest {
        val instance1 = Instance(
            id = "test-1",
            packageName = "com.test.app",
            instanceName = "Instance 1",
            runtimeState = RuntimeState.RUNNING,
            createdAt = System.currentTimeMillis(),
            lastOpenedAt = null,
            label = null
        )
        val instance2 = Instance(
            id = "test-2",
            packageName = "com.test.app",
            instanceName = "Instance 2",
            runtimeState = RuntimeState.STOPPED,
            createdAt = System.currentTimeMillis(),
            lastOpenedAt = null,
            label = null
        )
        repository.insertInstance(instance1)
        repository.insertInstance(instance2)
        val result = repository.getAllInstances().first()
        assertEquals(2, result.size)
    }

    @Test
    fun `updateRuntimeState should update state correctly`() = runTest {
        val instance = Instance(
            id = "test-1",
            packageName = "com.test.app",
            instanceName = "Test Instance",
            runtimeState = RuntimeState.RUNNING,
            createdAt = System.currentTimeMillis(),
            lastOpenedAt = null,
            label = null
        )
        repository.insertInstance(instance)
        repository.updateRuntimeState("test-1", RuntimeState.STOPPED)
        val result = repository.getInstanceById("test-1")
        assertEquals(RuntimeState.STOPPED, result?.runtimeState)
    }

    @Test
    fun `getTotalInstanceCount should return correct count`() = runTest {
        val instance1 = Instance(
            id = "test-1",
            packageName = "com.test.app",
            instanceName = "Instance 1",
            runtimeState = RuntimeState.RUNNING,
            createdAt = System.currentTimeMillis(),
            lastOpenedAt = null,
            label = null
        )
        val instance2 = Instance(
            id = "test-2",
            packageName = "com.test.app2",
            instanceName = "Instance 2",
            runtimeState = RuntimeState.STOPPED,
            createdAt = System.currentTimeMillis(),
            lastOpenedAt = null,
            label = null
        )
        repository.insertInstance(instance1)
        repository.insertInstance(instance2)
        val count = repository.getTotalInstanceCount()
        assertEquals(2, count)
    }
}
