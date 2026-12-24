package com.factory.innerlogaimoodjournal.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShouldRelockTest {

    private val backgroundedAt = 1_000_000L

    @Test
    fun `lock disabled never relocks`() {
        assertFalse(shouldRelock(backgroundedAt + 120_000L, backgroundedAt, lockEnabled = false))
    }

    @Test
    fun `no background timestamp does not relock`() {
        assertFalse(shouldRelock(backgroundedAt + 120_000L, null, lockEnabled = true))
    }

    @Test
    fun `return inside grace period does not relock`() {
        assertFalse(shouldRelock(backgroundedAt + 5_000L, backgroundedAt, lockEnabled = true))
        assertFalse(shouldRelock(backgroundedAt + 30_000L, backgroundedAt, lockEnabled = true))
    }

    @Test
    fun `return after grace period relocks`() {
        assertTrue(shouldRelock(backgroundedAt + 30_001L, backgroundedAt, lockEnabled = true))
        assertTrue(shouldRelock(backgroundedAt + 600_000L, backgroundedAt, lockEnabled = true))
    }

    @Test
    fun `fresh process relocks even without a background timestamp`() {
        assertTrue(shouldRelock(backgroundedAt, null, lockEnabled = true, freshProcess = true))
    }

    @Test
    fun `fresh process with lock disabled does not relock`() {
        assertFalse(shouldRelock(backgroundedAt, null, lockEnabled = false, freshProcess = true))
    }

    @Test
    fun `custom grace period is respected`() {
        assertTrue(shouldRelock(backgroundedAt + 2_000L, backgroundedAt, lockEnabled = true, graceMillis = 1_000L))
    }
}
