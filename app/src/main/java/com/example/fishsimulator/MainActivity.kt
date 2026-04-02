package com.example.fishsimulator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.fishsimulator.simulation.SimulationViewModel
import com.example.fishsimulator.ui.simulation.ConfigBottomSheet
import com.example.fishsimulator.ui.simulation.SimulationScreen
import com.example.fishsimulator.ui.theme.FishSimulatorTheme

class MainActivity : ComponentActivity() {
    private val viewModel: SimulationViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FishSimulatorTheme {
                var showConfig by remember { mutableStateOf(false) }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SimulationScreen(
                        viewModel = viewModel,
                        onOpenConfig = { showConfig = true }
                    )

                    if (showConfig) {
                        ConfigBottomSheet(
                            viewModel = viewModel,
                            onDismiss = { showConfig = false }
                        )
                    }
                }
            }
        }
    }
}
