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



    private var gyroCount = 0
    private var gyroSumX = 0f
    private var gyroSumY = 0f
    private var gyroSumZ = 0f

    var gyroCalibration: GyroscopeCalibration? = null

    var accelerometerCalibration:
            AccelerometerCalibration? = null

    var magnetometerCalibration:
            MagnetometerCalibration? = null


    fun onGyroscopeSample(
        x: Float,
        y: Float,
        z: Float
    ) {
        if (
            currentStep !=
            CalibrationStep.GYRO_COLLECTING
        ) return
        gyroSumX += x
        gyroSumY += y
        gyroSumZ += z

        gyroCount++
        if (gyroCount >= 500) {
            finishGyroCalibration()
        }
    }

    private fun finishGyroCalibration()
    {
        val biasX = gyroSumX / gyroCount
        val biasY = gyroSumY / gyroCount
        val biasZ = gyroSumZ / gyroCount
        gyroCalibration =
            GyroscopeCalibration(
                biasX,
                biasY,
                biasZ
            )
        currentStep =
            CalibrationStep.ACCEL_X_POS

        instructionText =
            "Place phone with +X upward."
    }

    fun onAccelerometerSample(
        x: Float,
        y: Float,
        z: Float
    ) {
        // TODO
    }

    fun onMagnetometerSample(
        x: Float,
        y: Float,
        z: Float
    ) {
        // TODO
    }


    fun startCalibration() {

        status = CalibrationStatus.CALIBRATING

        currentStep = CalibrationStep.GYRO_COLLECTING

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