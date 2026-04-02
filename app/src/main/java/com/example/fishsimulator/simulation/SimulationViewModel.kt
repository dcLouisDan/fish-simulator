package com.example.fishsimulator.simulation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Random
import kotlin.math.PI
import kotlin.math.sin

class SimulationViewModel : ViewModel() {

    private val _state = MutableStateFlow(SimulationState())
    val state: StateFlow<SimulationState> = _state.asStateFlow()

    private var simulationJob: Job? = null
    private var lastFrameTimeNanos: Long = 0L
    private var random = Random()
    private var lastSpawnTimeMillis: Long = 0L

    fun updateScreenMetrics(widthPx: Int, heightPx: Int, densityDpi: Int) {
        _state.update { it.copy(
            screenWidthPx = widthPx,
            screenHeightPx = heightPx,
            densityDpi = densityDpi
        ) }
    }

    fun startSimulation() {
        if (_state.value.isRunning && !_state.value.isPaused) return

        _state.update { it.copy(isRunning = true, isPaused = false) }
        
        if (_state.value.elapsedTimeMillis == 0L) {
            random = Random(_state.value.config.seed)
            lastSpawnTimeMillis = 0L
        }
        
        lastFrameTimeNanos = System.nanoTime()

        if (simulationJob?.isActive != true) {
            simulationJob = viewModelScope.launch {
                while (isActive) {
                    if (!_state.value.isPaused) {
                        val currentTimeNanos = System.nanoTime()
                        val deltaTimeNanos = currentTimeNanos - lastFrameTimeNanos
                        val deltaTimeSeconds = deltaTimeNanos / 1_000_000_000f
                        lastFrameTimeNanos = currentTimeNanos

                        updateSimulation(deltaTimeSeconds)
                    } else {
                        lastFrameTimeNanos = System.nanoTime()
                    }
                    delay(16)
                }
            }
        }
    }

    fun pauseSimulation() {
        _state.update { it.copy(isPaused = true) }
    }

    fun stopSimulation() {
        simulationJob?.cancel()
        _state.update { it.copy(isRunning = false, isPaused = false) }
    }

    fun resetSimulation() {
        stopSimulation()
        _state.update { 
            SimulationState(
                config = it.config,
                screenWidthPx = it.screenWidthPx,
                screenHeightPx = it.screenHeightPx,
                densityDpi = it.densityDpi
            ) 
        }
        random = Random(_state.value.config.seed)
        lastSpawnTimeMillis = 0L
    }

    fun updateConfig(newConfig: SimulationConfig) {
        _state.update { it.copy(config = newConfig) }
    }

    fun spawnFishManual() {
        _state.update { currentState ->
            currentState.copy(
                fishList = currentState.fishList + createRandomFish(currentState.config),
                releasedCount = currentState.releasedCount + 1
            )
        }
    }

    private fun updateSimulation(deltaTime: Float) {
        _state.update { currentState ->
            val config = currentState.config
            val newElapsedTime = currentState.elapsedTimeMillis + (deltaTime * 1000).toLong()
            
            val canSpawn = config.maxFishCount == 0 || currentState.releasedCount < config.maxFishCount
            val shouldSpawn = canSpawn && (newElapsedTime - lastSpawnTimeMillis) >= config.spawnIntervalMillis
            
            var addedFish: Fish? = null
            if (shouldSpawn) {
                lastSpawnTimeMillis = newElapsedTime
                addedFish = createRandomFish(config)
            }

            var newTotalCount = currentState.totalCount
            val newEvents = mutableListOf<GroundTruthEvent>()
            
            val updatedFishList = currentState.fishList.mapNotNull { fish ->
                val newY = fish.y + (fish.speed * deltaTime)
                
                if (newY > 1.2f) return@mapNotNull null

                var crossed = fish.crossedThreshold
                if (!crossed && newY >= 0.75f) {
                    crossed = true
                    newTotalCount++
                    newEvents.add(
                        GroundTruthEvent(
                            fishId = fish.id,
                            timestampMillis = newElapsedTime,
                            xPosition = fish.x
                        )
                    )
                }

                val newWobblePhase = fish.wobblePhase + deltaTime * 5f
                val currentWobbleX = sin(newWobblePhase) * fish.wobbleAmplitude
                
                fish.copy(
                    x = fish.baseX + currentWobbleX,
                    y = newY,
                    wobblePhase = newWobblePhase,
                    crossedThreshold = crossed
                )
            }

            val finalFishList = if (addedFish != null) updatedFishList + addedFish else updatedFishList
            val newReleasedCount = if (addedFish != null) currentState.releasedCount + 1 else currentState.releasedCount

            currentState.copy(
                fishList = finalFishList,
                totalCount = newTotalCount,
                releasedCount = newReleasedCount,
                elapsedTimeMillis = newElapsedTime,
                groundTruthLogs = currentState.groundTruthLogs + newEvents
            )
        }
    }

    private fun createRandomFish(config: SimulationConfig): Fish {
        val pipeWidth = config.pipeWidthPercent
        val halfPipeWidth = pipeWidth / 2f
        
        // Pick random length in inches within range
        val lengthInches = config.minLengthInches + random.nextFloat() * (config.maxLengthInches - config.minLengthInches)
        
        // Convert inches to pixels (using densityDpi)
        // normalizedWidth = (lengthInches * densityDpi / 160f) / screenWidth
        // But for simplicity in normalized coords, let's assume a fixed reference or use screenWidth
        val density = _state.value.densityDpi / 160f
        val lengthPx = lengthInches * 160f * density // This is simplified, usually lengthInches * densityDpi
        
        // Actually, lengthPx = lengthInches * densityDpi
        val actualLengthPx = lengthInches * _state.value.densityDpi
        val normalizedHeight = if (_state.value.screenHeightPx > 0) actualLengthPx / _state.value.screenHeightPx.toFloat() else 0.1f
        val normalizedWidth = if (_state.value.screenWidthPx > 0) (actualLengthPx / 2f) / _state.value.screenWidthPx.toFloat() else 0.05f
        
        val wobbleAmplitude = 0.02f * config.wobbleIntensity
        
        val totalHorizontalSpan = wobbleAmplitude + (normalizedWidth / 2f)
        val minBaseX = (0.5f - halfPipeWidth) + totalHorizontalSpan
        val maxBaseX = (0.5f + halfPipeWidth) - totalHorizontalSpan
        
        val finalMinX = minOf(minBaseX, 0.5f)
        val finalMaxX = maxOf(maxBaseX, 0.5f)
        
        val randomBaseX = finalMinX + random.nextFloat() * (finalMaxX - finalMinX)
        val initialWobblePhase = random.nextFloat() * 2f * PI.toFloat()
        
        return Fish(
            baseX = randomBaseX,
            x = randomBaseX + sin(initialWobblePhase) * wobbleAmplitude,
            y = -0.1f,
            width = normalizedWidth,
            height = normalizedHeight,
            lengthInches = lengthInches,
            speed = config.flowSpeed * (0.9f + random.nextFloat() * 0.2f),
            wobblePhase = initialWobblePhase,
            wobbleAmplitude = wobbleAmplitude
        )
    }
}
