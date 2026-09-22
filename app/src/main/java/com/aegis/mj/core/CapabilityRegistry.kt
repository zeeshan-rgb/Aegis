package com.aegis.mj.core

/**
 * The authoritative list of what MJ can do, and the honest state of each entry.
 *
 * Later phases replace the hardcoded statuses with live runtime detection (role checks,
 * permission checks, package lookups). Until a capability is genuinely wired up it stays
 * [CapabilityStatus.NOT_IMPLEMENTED] rather than being omitted, so the dashboard shows
 * the real gap instead of an empty list.
 */
class CapabilityRegistry {

    fun all(): List<Capability> = listOf(
        Capability(
            id = "DEVICE_DIAGNOSTICS",
            displayName = "Device diagnostics",
            risk = RiskLevel.LOW,
            lockRequirement = LockRequirement.LOCK_SCREEN_SAFE,
            status = CapabilityStatus.READY,
        ),
        Capability(
            id = "WAKE_WORD",
            displayName = "Wake word (\"Hey MJ\")",
            risk = RiskLevel.LOW,
            lockRequirement = LockRequirement.LOCK_SCREEN_SAFE,
            status = CapabilityStatus.NOT_IMPLEMENTED,
        ),
        Capability(
            id = "SPEAKER_VERIFICATION",
            displayName = "Speaker verification",
            risk = RiskLevel.MEDIUM,
            lockRequirement = LockRequirement.LOCK_SCREEN_SAFE,
            status = CapabilityStatus.NOT_IMPLEMENTED,
        ),
        Capability(
            id = "OPEN_APP",
            displayName = "Open an app",
            risk = RiskLevel.LOW,
            lockRequirement = LockRequirement.REQUIRES_UNLOCK,
            status = CapabilityStatus.NOT_IMPLEMENTED,
        ),
        Capability(
            id = "CALL_CONTACT",
            displayName = "Call a contact",
            risk = RiskLevel.MEDIUM,
            lockRequirement = LockRequirement.LOCK_SCREEN_SAFE,
            status = CapabilityStatus.NOT_IMPLEMENTED,
        ),
        Capability(
            id = "CHANGE_CALL_ENDPOINT",
            displayName = "Speaker / Bluetooth routing",
            risk = RiskLevel.LOW,
            lockRequirement = LockRequirement.LOCK_SCREEN_SAFE,
            status = CapabilityStatus.NOT_IMPLEMENTED,
        ),
        Capability(
            id = "SEND_MESSAGE",
            displayName = "Send a message",
            risk = RiskLevel.MEDIUM,
            lockRequirement = LockRequirement.REQUIRES_UNLOCK,
            status = CapabilityStatus.NOT_IMPLEMENTED,
        ),
        Capability(
            id = "DELETE_CONVERSATION",
            displayName = "Delete a conversation",
            risk = RiskLevel.HIGH,
            lockRequirement = LockRequirement.DANGEROUS,
            status = CapabilityStatus.NOT_IMPLEMENTED,
        ),
        Capability(
            id = "LOCK_DEVICE",
            displayName = "Lock the device",
            risk = RiskLevel.MEDIUM,
            lockRequirement = LockRequirement.LOCK_SCREEN_SAFE,
            status = CapabilityStatus.NOT_IMPLEMENTED,
        ),
        Capability(
            id = "FACTORY_RESET",
            displayName = "Factory reset",
            risk = RiskLevel.CRITICAL,
            lockRequirement = LockRequirement.DANGEROUS,
            status = CapabilityStatus.NOT_IMPLEMENTED,
        ),
    )

    fun readyCount(): Int = all().count { it.status.isUsable }
}
