package com.aegis.mj.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aegis.mj.core.AssistantState
import com.aegis.mj.core.Capability
import com.aegis.mj.core.CapabilityStatus
import com.aegis.mj.core.actionRequired
import com.aegis.mj.ui.components.DataRow
import com.aegis.mj.ui.components.MJCard
import com.aegis.mj.ui.components.SectionLabel
import com.aegis.mj.ui.components.StatusChip
import com.aegis.mj.ui.theme.MJAmber
import com.aegis.mj.ui.theme.MJDanger
import com.aegis.mj.ui.theme.MJOnSurfaceMuted
import com.aegis.mj.ui.theme.MJPrimary
import com.aegis.mj.ui.theme.MJSecondary

@Composable
fun DashboardScreen(
    onOpenDiagnostics: () -> Unit,
    viewModel: DashboardViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(32.dp))

        Text(
            text = "MJ",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "Aegis · personal assistant",
            style = MaterialTheme.typography.labelSmall,
            color = MJOnSurfaceMuted,
        )

        Spacer(Modifier.height(28.dp))
        StatusRing(state.assistantState)
        Spacer(Modifier.height(16.dp))

        Text(
            text = state.assistantState.label,
            style = MaterialTheme.typography.titleMedium,
            color = colorFor(state.assistantState),
        )
        Text(
            text = state.assistantState.detail,
            style = MaterialTheme.typography.bodySmall,
            color = MJOnSurfaceMuted,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(28.dp))

        MJCard {
            SectionLabel("Build status")
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Phase 1 — foundation only.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Voice capture, speaker verification, calling and app automation " +
                    "are not built yet. Nothing on this screen is simulated: every value " +
                    "below is read from the device, and every capability reports its real state.",
                style = MaterialTheme.typography.bodySmall,
                color = MJOnSurfaceMuted,
            )
        }

        Spacer(Modifier.height(14.dp))

        MJCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SectionLabel("Device")
                StatusChip("Live", MJPrimary)
            }
            Spacer(Modifier.height(10.dp))
            DataRow("Device", state.device.summary)
            DataRow("Android", "${state.device.androidRelease} (API ${state.device.sdkInt})")
            DataRow("OEM skin", state.device.oemSkin ?: "Not identifiable")
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onOpenDiagnostics, modifier = Modifier.fillMaxWidth()) {
                Text("Full diagnostics")
            }
        }

        Spacer(Modifier.height(14.dp))

        MJCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SectionLabel("Capabilities")
                Text(
                    text = "${state.capabilities.count { it.status == CapabilityStatus.READY }}" +
                        " / ${state.capabilities.size} ready",
                    style = MaterialTheme.typography.labelSmall,
                    color = MJOnSurfaceMuted,
                )
            }
            Spacer(Modifier.height(6.dp))
            state.capabilities.forEach { CapabilityRow(it) }
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun CapabilityRow(capability: Capability) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = capability.displayName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            StatusChip(capability.status.label, colorFor(capability.status))
        }
        capability.status.actionRequired()?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MJOnSurfaceMuted,
            )
        }
    }
}

@Composable
private fun StatusRing(state: AssistantState) {
    val transition = rememberInfiniteTransition(label = "statusRing")
    val pulse by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )
    val color = colorFor(state)

    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(150.dp)) {
            val inset = 14f
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            drawCircle(
                color = color.copy(alpha = 0.10f),
                radius = size.minDimension / 2 - inset,
                style = Stroke(width = 10f),
            )
            drawArc(
                color = color.copy(alpha = pulse),
                startAngle = -90f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = 4f),
            )
        }
    }
}

private fun colorFor(state: AssistantState): Color = when (state) {
    AssistantState.IDLE -> MJOnSurfaceMuted
    AssistantState.LISTENING -> MJPrimary
    AssistantState.VERIFYING -> MJAmber
    AssistantState.PROCESSING -> MJSecondary
    AssistantState.EXECUTING -> MJPrimary
    AssistantState.WAITING_FOR_USER -> MJAmber
    AssistantState.LOCKED -> MJOnSurfaceMuted
    AssistantState.SECURITY_LOCK -> MJDanger
}

private fun colorFor(status: CapabilityStatus): Color = when (status) {
    CapabilityStatus.READY -> MJPrimary
    CapabilityStatus.NEEDS_PERMISSION -> MJAmber
    CapabilityStatus.NEEDS_CONFIGURATION -> MJAmber
    CapabilityStatus.TEMPORARILY_UNAVAILABLE -> MJSecondary
    CapabilityStatus.NOT_SUPPORTED -> MJDanger
    CapabilityStatus.NOT_IMPLEMENTED -> MJOnSurfaceMuted
}
