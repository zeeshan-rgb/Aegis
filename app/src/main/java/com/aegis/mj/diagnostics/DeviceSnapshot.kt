package com.aegis.mj.diagnostics

data class DeviceField(val label: String, val value: String)

data class DeviceSnapshot(
    val manufacturer: String,
    val brand: String,
    val model: String,
    val device: String,
    val androidRelease: String,
    val sdkInt: Int,
    val securityPatch: String,
    val buildId: String,
    val buildDisplay: String,
    val hardware: String,
    val abis: List<String>,
    /** OEM skin (Funtouch OS / OriginOS) parsed from the build string, or null if not identifiable. */
    val oemSkin: String?,
) {
    val summary: String get() = "$manufacturer $model"

    fun asFields(): List<DeviceField> = listOf(
        DeviceField("Manufacturer", manufacturer),
        DeviceField("Brand", brand),
        DeviceField("Model", model),
        DeviceField("Device", device),
        DeviceField("Android", "$androidRelease (API $sdkInt)"),
        DeviceField("Security patch", securityPatch),
        DeviceField("OEM skin", oemSkin ?: "Not identifiable from build string"),
        DeviceField("Build ID", buildId),
        DeviceField("Build display", buildDisplay),
        DeviceField("Hardware", hardware),
        DeviceField("ABIs", abis.joinToString(", ")),
    )
}
