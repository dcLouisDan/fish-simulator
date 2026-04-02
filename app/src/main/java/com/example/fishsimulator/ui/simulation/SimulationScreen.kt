package com.example.fishsimulator.ui.simulation

import android.app.Activity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fishsimulator.simulation.SimulationViewModel
import kotlin.math.sin

@Composable
fun SimulationScreen(
    viewModel: SimulationViewModel,
    onOpenConfig: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var isFullScreen by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val density = LocalDensity.current

    // Update screen metrics for ViewModel
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val widthPx = constraints.maxWidth
        val heightPx = constraints.maxHeight
        val densityDpi = (density.density * 160).toInt()
        
        LaunchedEffect(widthPx, heightPx, densityDpi) {
            viewModel.updateScreenMetrics(widthPx, heightPx, densityDpi)
        }

        // Handle Screen Brightness
        LaunchedEffect(isFullScreen) {
            val activity = context as? Activity
            activity?.window?.attributes = activity?.window?.attributes?.apply {
                screenBrightness = if (isFullScreen) 1.0f else -1.0f 
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black) 
        ) {
            // 1. Simulation Canvas
            SimulationCanvas(
                fishList = state.fishList,
                pipeWidthPercent = state.config.pipeWidthPercent,
                modifier = Modifier.fillMaxSize()
            )

            // 2. Stats Bar
            StatsBar(
                totalCount = state.totalCount,
                currentOnScreen = state.fishList.count { it.y in 0f..1f },
                elapsedTimeMillis = state.elapsedTimeMillis,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 16.dp)
            )

            // 3. UI Controls
            if (!isFullScreen) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 32.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = { if (state.isRunning && !state.isPaused) viewModel.pauseSimulation() else viewModel.startSimulation() },
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(if (state.isRunning && !state.isPaused) "Pause" else "Start")
                    }
                    
                    Button(
                        onClick = onOpenConfig,
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Config")
                    }

                    IconButton(
                        onClick = { isFullScreen = true },
                        colors = IconButtonDefaults.filledIconButtonColors()
                    ) {
                        Icon(Icons.Default.Fullscreen, contentDescription = "Full Screen")
                    }
                }
            } else {
                IconButton(
                    onClick = { isFullScreen = false },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(16.dp),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = Color.Black.copy(alpha = 0.3f),
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.FullscreenExit, contentDescription = "Exit Full Screen")
                }
            }
        }
    }
}

@Composable
fun SimulationCanvas(
    fishList: List<com.example.fishsimulator.simulation.Fish>,
    pipeWidthPercent: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        
        val pipeWidth = canvasWidth * pipeWidthPercent
        val pipeLeft = (canvasWidth - pipeWidth) / 2f
        
        drawRect(
            color = Color.White,
            topLeft = Offset(pipeLeft, 0f),
            size = Size(pipeWidth, canvasHeight)
        )

        // Draw Threshold Line (Visual Guide)
        drawLine(
            color = Color.Red.copy(alpha = 0.3f),
            start = Offset(pipeLeft, canvasHeight * 0.75f),
            end = Offset(pipeLeft + pipeWidth, canvasHeight * 0.75f),
            strokeWidth = 2.dp.toPx()
        )

        fishList.forEach { fish ->
            val fishWidth = fish.width * canvasWidth
            val fishHeight = fish.height * canvasHeight
            val fishX = fish.x * canvasWidth
            val fishY = fish.y * canvasHeight

            val rotationDegrees = sin(fish.wobblePhase) * 15f

            rotate(degrees = rotationDegrees, pivot = Offset(fishX, fishY)) {
                drawOval(
                    color = Color(0xFF1A1A1A),
                    topLeft = Offset(fishX - fishWidth / 2f, fishY - fishHeight / 2f),
                    size = Size(fishWidth, fishHeight)
                )
            }
        }
    }
}

@Composable
fun StatsBar(
    totalCount: Int,
    currentOnScreen: Int,
    elapsedTimeMillis: Long,
    modifier: Modifier = Modifier
) {
    val minutes = (elapsedTimeMillis / 1000) / 60
    val seconds = (elapsedTimeMillis / 1000) % 60
    val timeString = "%02d:%02d".format(minutes, seconds)

    Surface(
        modifier = modifier,
        color = Color.Black.copy(alpha = 0.5f),
        shape = MaterialTheme.shapes.medium,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatItem(label = "COUNT", value = totalCount.toString())
            StatItem(label = "SCREEN", value = currentOnScreen.toString())
            StatItem(label = "TIME", value = timeString)
        }
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Text(
            text = value,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
