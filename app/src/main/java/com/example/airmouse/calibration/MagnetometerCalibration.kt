package com.example.airmouse.calibration

data class MagnetometerCalibration(
    val offsetX: Float,
    val offsetY: Float,
    val offsetZ: Float,

    val scaleX: Float,
    val scaleY: Float,
    val scaleZ: Float
)
