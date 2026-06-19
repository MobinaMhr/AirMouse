package com.example.airmouse.ui.components

import IpInput
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.airmouse.calibration.AccelerometerCalibrationLogger
import com.example.airmouse.calibration.CalibrationStatus
import com.example.airmouse.ui.Vector3
import com.example.airmouse.ui.theme.PrimaryColor
import com.example.airmouse.ui.theme.SecondaryColor

@Composable
fun AirMouseScreen(
    cursorX: Float,
    cursorY: Float,
    clicked: Boolean,
    scrollText : String,
    calibrationStatus : CalibrationStatus,
    calibrationInstruction: String,
    showNextButton: Boolean,
    barProgress: Float,
    onCalibrateClicked: () -> Unit,
    onStartClicked: () -> Unit,
    onNextClicked: () -> Unit,
    accelerometerSample : Vector3,
    gyroSample: Vector3,
    onIpChange: (String) -> Unit = {}
){
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Header()
            
            Spacer(Modifier.height(15.dp))

            CursorBox(cursorX, cursorY)

            Spacer(Modifier.height(15.dp))
            
            ClickStatusBadge(clicked)

            Spacer(Modifier.height(15.dp))

            ScrollStatusBadge(scrollText)

            CalibrationPanel(
                status = calibrationStatus,
                message = calibrationInstruction
            )

            Spacer(Modifier.height(25.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                Button(
                    onStartClicked,
                    "START MOUSE",
                    PrimaryColor,
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onCalibrateClicked,
                    "CALIBRATE",
                    SecondaryColor,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(20.dp))


            if (showNextButton) {

                Button(
                    onNextClicked,
                    "NEXT",
                    SecondaryColor
                )
            } else {
                ProgressBar(barProgress)
            }
            Spacer(Modifier.height(25.dp))

            DebugPanel(
                gyroSample,
                accelerometerSample,
                cursorX,
                cursorY
            )

            IpInput(onIpChange)
        }
    }
}
