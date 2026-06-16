package com.example.airmouse.calibration

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class CalibrationManager {

    var status by mutableStateOf(
        CalibrationStatus.IDLE
    )
        private set

    var currentStep by mutableStateOf(
        CalibrationStep.NONE
    )
        private set

    var instructionText by mutableStateOf(
        "Press CALIBRATE to begin."
    )
        private set

    fun startCalibration() {

        status = CalibrationStatus.CALIBRATING

        currentStep = CalibrationStep.GYROSCOPE

        instructionText =
            "Keep the phone completely still on a flat surface."
    }

    fun nextStep() {
        // TODO
    }

    fun finishCalibration() {

        status = CalibrationStatus.COMPLETED

        currentStep = CalibrationStep.FINISHED

        instructionText =
            "Calibration completed."
    }

    fun reset() {

        status = CalibrationStatus.IDLE

        currentStep = CalibrationStep.NONE

        instructionText =
            "Press CALIBRATE to begin."
    }
}