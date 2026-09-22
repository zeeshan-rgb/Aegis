package com.aegis.mj.diagnostics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeviceInfoServiceTest {

    @Test
    fun `detects OriginOS from the build display string`() {
        assertEquals(
            "OriginOS",
            DeviceInfoService.detectOemSkin("PD2343F_A_14.0.13.6.W10_OriginOS_4", null),
        )
    }

    @Test
    fun `detects Funtouch OS from the incremental string`() {
        assertEquals(
            "Funtouch OS",
            DeviceInfoService.detectOemSkin(null, "Funtouch_OS_14"),
        )
    }

    @Test
    fun `returns null rather than guessing on an unrecognised build`() {
        assertNull(DeviceInfoService.detectOemSkin("UP1A.231005.007", "9302419"))
        assertNull(DeviceInfoService.detectOemSkin(null, null))
        assertNull(DeviceInfoService.detectOemSkin("", "  "))
    }
}
