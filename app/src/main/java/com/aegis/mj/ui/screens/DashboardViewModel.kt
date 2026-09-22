package com.aegis.mj.ui.screens

import androidx.lifecycle.ViewModel
import com.aegis.mj.core.AssistantState
import com.aegis.mj.core.Capability
import com.aegis.mj.core.CapabilityRegistry
import com.aegis.mj.diagnostics.DeviceInfoService
import com.aegis.mj.diagnostics.DeviceSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class DashboardUiState(
    val assistantState: AssistantState,
    val device: DeviceSnapshot,
    val capabilities: List<Capability>,
)

class DashboardViewModel : ViewModel() {

    private val deviceInfoService = DeviceInfoService()
    private val capabilityRegistry = CapabilityRegistry()

    private val _uiState = MutableStateFlow(
        DashboardUiState(
            // No voice pipeline exists yet, so MJ reports IDLE rather than implying it is listening.
            assistantState = AssistantState.IDLE,
            device = deviceInfoService.snapshot(),
            capabilities = capabilityRegistry.all(),
        )
    )
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    fun refresh() {
        _uiState.update {
            it.copy(
                device = deviceInfoService.snapshot(),
                capabilities = capabilityRegistry.all(),
            )
        }
    }
}
