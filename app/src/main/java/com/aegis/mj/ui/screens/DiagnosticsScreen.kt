package com.aegis.mj.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aegis.mj.ui.components.DataRow
import com.aegis.mj.ui.components.MJCard
import com.aegis.mj.ui.components.SectionLabel
import com.aegis.mj.ui.theme.MJOnSurfaceMuted

@Composable
fun DiagnosticsScreen(
    onBack: () -> Unit,
    viewModel: DashboardViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(32.dp))
        Text(
            text = "Diagnostics",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "Read directly from the running device.",
            style = MaterialTheme.typography.bodySmall,
            color = MJOnSurfaceMuted,
        )

        Spacer(Modifier.height(20.dp))

        MJCard {
            SectionLabel("Device identity")
            Spacer(Modifier.height(10.dp))
            state.device.asFields().forEach { DataRow(it.label, it.value) }
        }

        Spacer(Modifier.height(14.dp))

        MJCard {
            SectionLabel("Not yet measured")
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Assistant role, dialer role, accessibility, device admin, device owner, " +
                    "biometrics, notification access and battery optimisation are reported in " +
                    "Phase 2. They are omitted here rather than shown as unknown placeholders.",
                style = MaterialTheme.typography.bodySmall,
                color = MJOnSurfaceMuted,
            )
        }

        Spacer(Modifier.height(20.dp))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back")
        }
        Spacer(Modifier.height(32.dp))
    }
}
