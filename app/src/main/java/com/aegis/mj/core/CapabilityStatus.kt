package com.aegis.mj.core

/**
 * Whether a capability can actually run right now.
 *
 * MJ must never imply an action is available when Android would refuse it, so the
 * planner reads this before building a plan and the UI reports it verbatim.
 */
enum class CapabilityStatus(val label: String) {
    /** Built, permitted, and usable right now. */
    READY("Ready"),

    /** The platform supports it and MJ implements it, but a runtime permission is missing. */
    NEEDS_PERMISSION("Needs permission"),

    /** Requires a role, provisioning step or system setting the user must grant. */
    NEEDS_CONFIGURATION("Needs setup"),

    /** Normally available, blocked by transient state (no network, app not running, call ended). */
    TEMPORARILY_UNAVAILABLE("Unavailable right now"),

    /** This device or Android version cannot do it at all. */
    NOT_SUPPORTED("Not supported on this device"),

    /** Android allows it, but MJ has not built it yet. Kept distinct so the UI never overstates. */
    NOT_IMPLEMENTED("Not built yet"),
}

/**
 * What the user has to do about a capability, if anything. Pure so it can be tested
 * without an Android runtime.
 */
fun CapabilityStatus.actionRequired(): String? = when (this) {
    CapabilityStatus.READY -> null
    CapabilityStatus.NEEDS_PERMISSION -> "Grant the permission in Setup."
    CapabilityStatus.NEEDS_CONFIGURATION -> "Complete the setup step for this capability."
    CapabilityStatus.TEMPORARILY_UNAVAILABLE -> "Retry once the blocking condition clears."
    CapabilityStatus.NOT_SUPPORTED -> "No action available; this device cannot do it."
    CapabilityStatus.NOT_IMPLEMENTED -> "Scheduled for a later build phase."
}

/** True only when MJ may attempt the action. Everything else must be reported, not attempted. */
val CapabilityStatus.isUsable: Boolean get() = this == CapabilityStatus.READY
