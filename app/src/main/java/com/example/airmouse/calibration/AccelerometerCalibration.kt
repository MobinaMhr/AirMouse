package com.example.airmouse.calibration

data class AccelerometerCalibration(
    val offsetX: Float,
    val offsetY: Float,
    val offsetZ: Float,

    val scaleX: Float,
    val scaleY: Float,
    val scaleZ: Float
)
