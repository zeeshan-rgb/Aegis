package com.aegis.mj.core

/**
 * The single source of truth for what MJ is doing right now. Every subsystem that can
 * take MJ's attention (wake word, speaker verification, planner, executor) reports
 * through this so the dashboard and the voice layer never disagree.
 */
enum class AssistantState(val label: String, val detail: String) {
    IDLE("IDLE", "Waiting for the wake word."),
    LISTENING("LISTENING", "Capturing speech."),
    VERIFYING("VERIFYING", "Checking who is speaking."),
    PROCESSING("PROCESSING", "Interpreting the command."),
    EXECUTING("EXECUTING", "Carrying out the action."),
    WAITING_FOR_USER("WAITING", "Needs confirmation or clarification."),
    LOCKED("LOCKED", "Device is locked; private actions are unavailable."),
    SECURITY_LOCK("SECURITY LOCK", "Too many failed voice checks. Device authentication required."),
}
