package com.aegis.mj.core

/**
 * Risk drives how much authentication MJ demands before acting. Assigned per capability
 * and re-checked at execution time, never inferred by the planner.
 */
enum class RiskLevel(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    CRITICAL("Critical"),
}

/** What MJ is allowed to do while the device is locked. */
enum class LockRequirement(val label: String) {
    LOCK_SCREEN_SAFE("Works while locked"),
    REQUIRES_UNLOCK("Requires unlock"),
    DANGEROUS("Requires unlock and confirmation"),
}

data class Capability(
    val id: String,
    val displayName: String,
    val risk: RiskLevel,
    val lockRequirement: LockRequirement,
    val status: CapabilityStatus,
)
