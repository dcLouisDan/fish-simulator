# Project Plan

FishSimulator - A fish counting test simulator for computer vision validation. Features a vertical white channel with dark oval fish flowing downward. Includes a simulation engine with delta-time movement, sinusoidal wobble, and configurable parameters (speed, size, interval, seed, channel width). Two UI modes: Full-screen (max brightness) and Config mode (bottom sheet controls). Stats bar for tracking counts and time. Ground truth logging when fish cross a 75% height line. Architecture: Single Activity, ViewModel, SimulationState, Jetpack Compose, Material 3.

## Project Brief

# Project Brief: FishSimulator

FishSimulator is a specialized Android application designed to facilitate the validation of computer vision algorithms. By simulating a controlled environment of fish flowing through a channel, it provides a consistent and configurable "ground truth" for testing counting and tracking software.

## Features

*   **Dynamic Simulation Engine**: Implements smooth, frame-independent movement using delta-time. Fish are rendered as dark ovals flowing down a high-contrast white channel, featuring sinusoidal "wobble" to mimic realistic swimming behavior.
*   **Real-Time Configuration**: A Material 3 Bottom Sheet provides interactive controls to adjust simulation parameters on the fly, including flow speed, fish size, spawn intervals, and channel width.
*   **Dual UI Modes**: Includes a "Full-screen Mode" which maximizes screen brightness and removes UI clutter for optimal CV camera capture, and a "Config Mode" for adjusting simulation settings.
*   **Ground Truth Tracking & Logging**: Features a persistent stats bar for monitoring counts and elapsed time. The system automatically logs "ground truth" events the moment a fish crosses a 75% height threshold.


## High-Level Tech Stack

*   **Kotlin**: The core language for robust and expressive application logic.
*   **Jetpack Compose**: Used for both the administrative UI and the high-performance simulation canvas.
*   **Material 3**: Implementation of the latest Android design system for a vibrant and energetic user experience.
*   **Kotlin Coroutines**: Powers the simulation loop and asynchronous state updates to ensure a smooth 60 FPS experience.
*   **State Management**: Architecture based on ViewModel and SimulationState to maintain a single source of truth for the engine and UI.
*   **KSP (Kotlin Symbol Processing)**: Employed for efficient, modern code generation.

## Implementation Steps

### Task_1_Core_Simulation: Implement the SimulationState, ViewModel, and core engine logic using Coroutines. This includes fish data models, movement with delta-time, sinusoidal wobble, and spawning logic.
- **Status:** COMPLETED
- **Updates:** Implemented `SimulationModels.kt` containing `Fish`, `SimulationConfig`, and `SimulationState`. Developed `SimulationViewModel.kt` with a Coroutine-based game loop using delta-time. Implemented fish movement with sinusoidal wobble, deterministic spawning with random seeds, and ground truth tracking at the 75% height threshold. Added logic for removal of off-screen fish and state management for starting/stopping/pausing/resetting the simulation. Verified with a successful debug build.
- **Acceptance Criteria:**
  - SimulationState manages fish positions and stats
  - Coroutines-based game loop updates state correctly
  - Fish spawning logic is implemented

### Task_2_Simulation_UI_Canvas: Create the simulation UI using Jetpack Compose Canvas. Render fish as dark ovals on a white background. Implement the stats bar and a full-screen mode that maximizes brightness and hides UI.
- **Status:** COMPLETED
- **Updates:** Implemented the simulation UI using Jetpack Compose Canvas in `SimulationScreen.kt`. Rendered fish as dark gray ellipses with sinusoidal rotation for a wobble effect on a centered white channel. Created a stats bar showing released count, current on-screen count, and elapsed time (mm:ss). Implemented a full-screen mode toggle that maximizes screen brightness and hides configuration UI. Integrated a Material 3 Bottom Sheet in `ConfigBottomSheet.kt` for real-time parameter adjustments (speed, size, interval, channel width). Verified with a successful debug build.
- **Acceptance Criteria:**
  - Fish are rendered on Canvas
  - Stats bar displays count and elapsed time
  - Full-screen mode maximizes brightness and removes UI clutter

### Task_3_Config_Controls: Implement a Material 3 Bottom Sheet containing interactive controls (sliders/inputs) for simulation parameters: speed, size, interval, and channel width.
- **Status:** COMPLETED
- **Updates:** Implemented a Material 3 Bottom Sheet in `ConfigBottomSheet.kt` with comprehensive controls: flow speed, fish scale, spawn interval, and channel width sliders. Added a text field for deterministic seed input and a "max fish count" setting. Integrated simulation lifecycle controls (Start, Pause, Resume, Stop, Reset) and a manual "Spawn Fish" button. Refined the `SimulationViewModel` to handle real-time parameter updates and deterministic replay logic. Verified with a successful debug build. All planned tasks are now complete.
- **Acceptance Criteria:**
  - Bottom Sheet contains all required controls
  - Adjusting parameters updates the simulation in real-time
  - UI follows Material 3 design guidelines

### Task_4_Ground_Truth_Polish: Implement ground truth logging when fish cross the 75% height line. Apply Material 3 theme, full edge-to-edge support, and create an adaptive app icon. Run and verify the application.
- **Status:** COMPLETED
- **Updates:** Implemented ground truth logging for fish crossing the 75% height threshold, capturing fish ID, millisecond timestamp, and x-position. Applied a vibrant Material 3 theme with a custom color palette in `Theme.kt` and `Color.kt`. Integrated full edge-to-edge support with `enableEdgeToEdge()` and proper padding. Created a professional-grade adaptive app icon representing the simulation channel. Refined the `ConfigBottomSheet` with a tabbed layout to view configuration and ground truth logs. Verified the application with a successful debug build. All tasks are now complete.
- **Acceptance Criteria:**
  - Fish crossing 75% height triggers a log event
  - M3 theme and edge-to-edge display implemented
  - Adaptive app icon created
  - App builds and runs without crashes
  - Existing tests pass

### Task_5_Simulation_Refinement: Refine simulation parameters based on user feedback: rename 'Channel Width' to 'Pipe Width', add a 'Size Variance' parameter to the simulation and UI, and verify the accuracy of 'Spawn Interval' and 'Pipe Width' logic. Perform a final run to ensure stability and alignment with requirements.
- **Status:** COMPLETED
- **Updates:** Refined simulation parameters based on user feedback. Renamed 'Channel Width' to 'Pipe Width' in the UI and internally. Added 'Size Variance' (0.0 to 1.0) to `SimulationConfig` and implemented it in `SimulationViewModel.createRandomFish`. Added a 'Size Variance' slider to the `ConfigBottomSheet` and updated the 'Spawn Interval' slider range to 0.1s to 10.0s. Verified the fixes with a successful build and a manual test run to ensure stability and accuracy. All tasks are complete.
- **Acceptance Criteria:**
  - 'Pipe Width' setting is renamed and functional
  - 'Size Variance' is added to SimulationConfig and implemented in fish spawning logic
  - UI includes a slider for Size Variance
  - Final verification: app is stable (no crashes), all existing tests pass, and it meets requirements.
- **Duration:** N/A

