package com.aegis.mj.diagnostics

import android.os.Build

/**
 * Reads device identity from public [Build] fields only.
 *
 * Deliberately avoids hidden-API reflection (`SystemProperties`) for the OEM skin: it is
 * blocked on modern Android, and a capability report that MJ cannot trust is worse than
 * one that admits it does not know.
 */
class DeviceInfoService {

    fun snapshot(): DeviceSnapshot = DeviceSnapshot(
        manufacturer = Build.MANUFACTURER.orUnknown(),
        brand = Build.BRAND.orUnknown(),
        model = Build.MODEL.orUnknown(),
        device = Build.DEVICE.orUnknown(),
        androidRelease = Build.VERSION.RELEASE.orUnknown(),
        sdkInt = Build.VERSION.SDK_INT,
        securityPatch = Build.VERSION.SECURITY_PATCH.orUnknown(),
        buildId = Build.ID.orUnknown(),
        buildDisplay = Build.DISPLAY.orUnknown(),
        hardware = Build.HARDWARE.orUnknown(),
        abis = Build.SUPPORTED_ABIS?.toList().orEmpty(),
        oemSkin = detectOemSkin(Build.DISPLAY, Build.VERSION.INCREMENTAL),
    )

    private fun String?.orUnknown(): String = this?.takeIf { it.isNotBlank() } ?: "Unknown"

    companion object {
        /**
         * vivo and iQOO devices carry the skin name inside the build display string
         * (e.g. `PD2343F_A_14.0.13.6.W10`, `Funtouch OS_14`, `OriginOS_4`). Pure and
         * public so the parsing rules can be tested off-device.
         */
        fun detectOemSkin(display: String?, incremental: String?): String? {
            val haystack = listOfNotNull(display, incremental).joinToString(" ")
            if (haystack.isBlank()) return null
            val normalized = haystack.replace('_', ' ')
            return when {
                normalized.contains("OriginOS", ignoreCase = true) -> "OriginOS"
                normalized.contains("Funtouch", ignoreCase = true) -> "Funtouch OS"
                else -> null
            }
        }
    }
}
