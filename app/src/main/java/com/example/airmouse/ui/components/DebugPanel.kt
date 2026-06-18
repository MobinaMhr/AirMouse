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
import com.example.airmouse.ui.Vector3
import com.example.airmouse.ui.theme.BackgroundColor
import kotlin.math.roundToInt

@Composable
fun DebugPanel(
    gyroSample: Vector3,
    accelerometerSamples : AccelerometerCalibrationLogger,
    cursorX: Float,
    cursorY: Float
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BackgroundColor, RoundedCornerShape(6.dp))
            .padding(16.dp)
    ) {
        Text(text = "Mouse position: ${cursorX.roundToInt()} ${cursorY.roundToInt()}",
            color = Color.Gray)
        Text(text = "position : ${accelerometerSamples.posState}", color = Color.Gray)
        Text(text = "Gyro(x, y, z): % .2f, % .2f, % .2f".format(gyroSample.x, gyroSample.y, gyroSample.z), color = Color.Gray)
        Text(text = "Accel(x, y, z): % .2f, % .2f, % .2f".format(accelerometerSamples.x, accelerometerSamples.y, accelerometerSamples.z), color = Color.Gray)
    }
}