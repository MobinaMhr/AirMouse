package com.example.airmouse.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.airmouse.calibration.CalibrationStatus

@Composable
fun CalibrationPanel(
    status: CalibrationStatus,
    message: String
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

//        Text(
//            text = "Calibration",
//            color = Color.White
//        )
//
//        Spacer(
//            Modifier.height(8.dp)
//        )

        Text(
            text = status.name,
            color = Color.Green
        )

        Spacer(
            Modifier.height(4.dp)
        )

        Text(
            text = message,
            color = Color.White
        )
    }
}