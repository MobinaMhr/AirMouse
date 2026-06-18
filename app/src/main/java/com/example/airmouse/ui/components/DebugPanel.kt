package com.example.airmouse.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.airmouse.calibration.AccelerometerCalibrationLogger
import com.example.airmouse.ui.theme.BackgroundColor
import kotlin.math.roundToInt

@Composable
fun DebugPanel(accelerometerSamples : AccelerometerCalibrationLogger,
               cursorX: Float,
               cursorY: Float) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BackgroundColor, RoundedCornerShape(6.dp))
            .padding(16.dp)
    ) {
        Text(text = "Mouse position: ${cursorX.roundToInt()} ${cursorY.roundToInt()}",
            color = Color.Gray)
        Text(text = "position : ${accelerometerSamples.posState}", color = Color.Gray)
        Text(text = "acceleration along x-axis : ${accelerometerSamples.x}", color = Color.Gray)
        Text(text = "acceleration along y-axis : ${accelerometerSamples.y}", color = Color.Gray)
        Text(text = "acceleration along z-axis : ${accelerometerSamples.z}", color = Color.Gray)
    }
}