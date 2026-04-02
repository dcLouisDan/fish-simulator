package com.example.fishsimulator.simulation

import java.util.UUID

/**
 * Represents a ground truth crossing event.
 */
data class GroundTruthEvent(
    val fishId: String,
    val timestampMillis: Long,
    val xPosition: Float
)

/**
 * Represents a single fish in the simulation.
 */
data class Fish(
    val id: String = UUID.randomUUID().toString(),
    val baseX: Float, // The anchor horizontal position (0.0 to 1.0)
    val x: Float, // The current horizontal position (baseX + wobble)
    val y: Float, // Vertical position in normalized coordinates
    val width: Float, // width in normalized coordinates
    val height: Float, // height in normalized coordinates
    val lengthInches: Float,
    val speed: Float,
    val wobblePhase: Float,
    val wobbleAmplitude: Float,
    val crossedThreshold: Boolean = false
)

/**
 * Configuration parameters for the simulation engine.
 */
data class SimulationConfig(
    val flowSpeed: Float = 0.3f, 
    val minLengthInches: Float = 2.0f,
    val maxLengthInches: Float = 4.0f,
    val spawnIntervalMillis: Long = 1500L,
    val seed: Long = 42L,
    val pipeWidthPercent: Float = 0.8f, 
    val wobbleIntensity: Float = 1.0f,
    val maxFishCount: Int = 0 
)

/**
 * Current state of the simulation.
 */
data class SimulationState(
    val fishList: List<Fish> = emptyList(),
    val totalCount: Int = 0,
    val releasedCount: Int = 0,
    val elapsedTimeMillis: Long = 0,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val config: SimulationConfig = SimulationConfig(),
    val groundTruthLogs: List<GroundTruthEvent> = emptyList(),
    val screenWidthPx: Int = 0,
    val screenHeightPx: Int = 0,
    val densityDpi: Int = 0
)
