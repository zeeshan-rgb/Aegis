package com.aegis.mj.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CapabilityStatusTest {

    @Test
    fun `only READY is usable`() {
        assertTrue(CapabilityStatus.READY.isUsable)
        CapabilityStatus.entries.filter { it != CapabilityStatus.READY }.forEach {
            assertFalse("$it must not be usable", it.isUsable)
        }
    }

    @Test
    fun `every non-ready status explains what to do`() {
        assertNull(CapabilityStatus.READY.actionRequired())
        CapabilityStatus.entries.filter { it != CapabilityStatus.READY }.forEach {
            assertNotNull("$it must tell the user what to do", it.actionRequired())
        }
    }

    @Test
    fun `registry reports unbuilt capabilities rather than hiding them`() {
        val capabilities = CapabilityRegistry().all()
        assertTrue(capabilities.any { it.status == CapabilityStatus.NOT_IMPLEMENTED })
        assertEquals(capabilities.count { it.status.isUsable }, CapabilityRegistry().readyCount())
    }

    @Test
    fun `factory reset is critical and never lock-screen safe`() {
        val reset = CapabilityRegistry().all().single { it.id == "FACTORY_RESET" }
        assertEquals(RiskLevel.CRITICAL, reset.risk)
        assertEquals(LockRequirement.DANGEROUS, reset.lockRequirement)
    }
}
