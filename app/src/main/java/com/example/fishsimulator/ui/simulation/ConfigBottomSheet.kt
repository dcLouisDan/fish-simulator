package com.example.fishsimulator.ui.simulation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fishsimulator.simulation.GroundTruthEvent
import com.example.fishsimulator.simulation.SimulationViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigBottomSheet(
    viewModel: SimulationViewModel,
    onDismiss: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 48.dp)
                .heightIn(max = 600.dp)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                    Text("Config", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold)
                }
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                    Text("Logs (${state.groundTruthLogs.size})", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(16.dp))

            if (selectedTab == 0) {
                ConfigContent(viewModel = viewModel, state = state)
            } else {
                LogContent(logs = state.groundTruthLogs)
            }
        }
    }
}

@Composable
fun ConfigContent(
    viewModel: SimulationViewModel,
    state: com.example.fishsimulator.simulation.SimulationState
) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        SectionHeader("Engine Controls")
        PlaybackControls(
            isRunning = state.isRunning,
            isPaused = state.isPaused,
            onStart = { viewModel.startSimulation() },
            onPause = { viewModel.pauseSimulation() },
            onStop = { viewModel.stopSimulation() },
            onManualSpawn = { viewModel.spawnFishManual() },
            onReset = { viewModel.resetSimulation() }
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        SectionHeader("Physical Parameters")
        
        ConfigSlider(
            label = "Flow Speed",
            value = state.config.flowSpeed,
            onValueChange = { viewModel.updateConfig(state.config.copy(flowSpeed = it)) },
            valueRange = 0.1f..2.0f,
            icon = Icons.Default.Speed,
            valueFormat = "%.1f m/s"
        )

        ConfigRangeSlider(
            label = "Fish Length (inches)",
            value = state.config.minLengthInches..state.config.maxLengthInches,
            onValueChange = { viewModel.updateConfig(state.config.copy(minLengthInches = it.start, maxLengthInches = it.endInclusive)) },
            valueRange = 0.5f..12.0f,
            icon = Icons.Default.Straighten
        )

        ConfigSlider(
            label = "Spawn Interval",
            value = state.config.spawnIntervalMillis / 1000f,
            onValueChange = { viewModel.updateConfig(state.config.copy(spawnIntervalMillis = (it * 1000).toLong())) },
            valueRange = 0.1f..10.0f,
            icon = Icons.Default.Timer,
            valueFormat = "%.1f s"
        )

        ConfigSlider(
            label = "Pipe Width",
            value = state.config.pipeWidthPercent * 100f,
            onValueChange = { viewModel.updateConfig(state.config.copy(pipeWidthPercent = it / 100f)) },
            valueRange = 10f..100f,
            icon = Icons.Default.ViewColumn,
            valueFormat = "%.0f%%"
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        SectionHeader("Logic & Determinism")
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = if (state.config.maxFishCount == 0) "" else state.config.maxFishCount.toString(),
                onValueChange = { 
                    val count = it.toIntOrNull() ?: 0
                    viewModel.updateConfig(state.config.copy(maxFishCount = count))
                },
                label = { Text("Total Fish (0=∞)") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = MaterialTheme.shapes.medium,
                leadingIcon = { Icon(Icons.Default.Numbers, contentDescription = null) }
            )

            OutlinedTextField(
                value = state.config.seed.toString(),
                onValueChange = { 
                    val seed = it.toLongOrNull() ?: 0L
                    viewModel.updateConfig(state.config.copy(seed = seed))
                },
                label = { Text("RNG Seed") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = MaterialTheme.shapes.medium,
                leadingIcon = { Icon(Icons.Default.Casino, contentDescription = null) }
            )
        }
    }
}

@Composable
fun LogContent(logs: List<GroundTruthEvent>) {
    if (logs.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No ground truth events yet.", style = MaterialTheme.typography.bodyMedium)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(logs.reversed()) { event ->
                LogItem(event)
            }
        }
    }
}

@Composable
fun LogItem(event: GroundTruthEvent) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.History, 
                contentDescription = null, 
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Fish ID: ${event.fishId.take(8)}...",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Time: ${event.timestampMillis}ms | X: %.2f".format(event.xPosition),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "CROSSED",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}

@Composable
fun PlaybackControls(
    isRunning: Boolean,
    isPaused: Boolean,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onStop: () -> Unit,
    onManualSpawn: () -> Unit,
    onReset: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!isRunning || isPaused) {
                LargeFloatingActionButton(
                    onClick = onStart,
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Start / Resume")
                    }
                }
            } else {
                LargeFloatingActionButton(
                    onClick = onPause,
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Pause, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Pause Engine")
                    }
                }
            }

            IconButton(
                onClick = onStop,
                modifier = Modifier
                    .size(96.dp)
                    .align(Alignment.CenterVertically),
                enabled = isRunning,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            ) {
                Icon(Icons.Default.Stop, contentDescription = "Stop", modifier = Modifier.size(32.dp))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = onManualSpawn,
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Spawn Fish")
            }

            OutlinedButton(
                onClick = onReset,
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Reset All")
            }
        }
    }
}

@Composable
fun ConfigSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    valueFormat: String
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    icon, 
                    contentDescription = null, 
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    label, 
                    style = MaterialTheme.typography.titleSmall, 
                    modifier = Modifier.weight(1f)
                )
                Text(
                    valueFormat.format(value), 
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun ConfigRangeSlider(
    label: String,
    value: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    icon, 
                    contentDescription = null, 
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    label, 
                    style = MaterialTheme.typography.titleSmall, 
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "%.1f\" - %.1f\"".format(value.start, value.endInclusive), 
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            RangeSlider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
