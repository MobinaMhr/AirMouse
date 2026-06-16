package com.example.airmouse.calibration

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.airmouse.ui.Vector3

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



    private var latestAccel = Vector3()

    private var accelXPos: Vector3? = null
    private var accelXNeg: Vector3? = null

    private var accelYPos: Vector3? = null
    private var accelYNeg: Vector3? = null

    private var accelZPos: Vector3? = null
    private var accelZNeg: Vector3? = null

    var gyroCalibration: GyroscopeCalibration? = null

    var accelerometerCalibration:
            AccelerometerCalibration? = null

    var magnetometerCalibration:
            MagnetometerCalibration? = null


    private fun captureCurrentPose() {

        when(currentStep) {

            CalibrationStep.ACCEL_X_POS ->
                accelXPos = latestAccel.copy()

            CalibrationStep.ACCEL_X_NEG ->
                accelXNeg = latestAccel.copy()

            CalibrationStep.ACCEL_Y_POS ->
                accelYPos = latestAccel.copy()

            CalibrationStep.ACCEL_Y_NEG ->
                accelYNeg = latestAccel.copy()

            CalibrationStep.ACCEL_Z_POS ->
                accelZPos = latestAccel.copy()

            CalibrationStep.ACCEL_Z_NEG ->
                accelZNeg = latestAccel.copy()

            else -> {}
        }
    }

    fun shouldShowNextButton(): Boolean {

        return when(currentStep) {

            CalibrationStep.ACCEL_X_POS,
            CalibrationStep.ACCEL_X_NEG,

            CalibrationStep.ACCEL_Y_POS,
            CalibrationStep.ACCEL_Y_NEG,

            CalibrationStep.ACCEL_Z_POS,
            CalibrationStep.ACCEL_Z_NEG -> true

            else -> false
        }
    }
    private fun printAccelerometerSamples() {

        println("X+ = $accelXPos")
        println("X- = $accelXNeg")

        println("Y+ = $accelYPos")
        println("Y- = $accelYNeg")

        println("Z+ = $accelZPos")
        println("Z- = $accelZNeg")
    }
    fun onNextPressed() {

        captureCurrentPose()

        when(currentStep) {

            CalibrationStep.ACCEL_X_POS -> {

                currentStep =
                    CalibrationStep.ACCEL_X_NEG

                instructionText =
                    "Place phone with -X upward and press NEXT."
            }

            CalibrationStep.ACCEL_X_NEG -> {

                currentStep =
                    CalibrationStep.ACCEL_Y_POS

                instructionText =
                    "Place phone with +Y upward and press NEXT."
            }

            CalibrationStep.ACCEL_Y_POS -> {

                currentStep =
                    CalibrationStep.ACCEL_Y_NEG

                instructionText =
                    "Place phone with -Y upward and press NEXT."
            }

            CalibrationStep.ACCEL_Y_NEG -> {

                currentStep =
                    CalibrationStep.ACCEL_Z_POS

                instructionText =
                    "Place phone with +Z upward and press NEXT."
            }

            CalibrationStep.ACCEL_Z_POS -> {

                currentStep =
                    CalibrationStep.ACCEL_Z_NEG

                instructionText =
                    "Place phone with -Z upward and press NEXT."
            }

            CalibrationStep.ACCEL_Z_NEG -> {

                printAccelerometerSamples()

                currentStep =
                    CalibrationStep.MAGNETOMETER_COLLECTING

                instructionText =
                    "Rotate phone in all directions."
            }

            else -> {}
        }
    }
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
        latestAccel.x = x
        latestAccel.y = y
        latestAccel.z = z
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