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

    fun getBarProgress(): Float {
        if (currentStep == CalibrationStep.GYRO_COLLECTING) {
            return gyroCount / 500f;
        }
        if (currentStep == CalibrationStep.MAGNETOMETER_COLLECTING) {
            return magSampleCount / 2000f;
        }
        return 0f;
    }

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




    private var magMinX = Float.MAX_VALUE
    private var magMinY = Float.MAX_VALUE
    private var magMinZ = Float.MAX_VALUE

    private var magMaxX = Float.MIN_VALUE
    private var magMaxY = Float.MIN_VALUE
    private var magMaxZ = Float.MIN_VALUE
    private var magSampleCount = 0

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

    fun printAccelerometerSamples(): AccelerometerCalibrationLogger {
        var posState : String  = ""
        val accel = latestAccel.copy()
        when(currentStep) {

            CalibrationStep.ACCEL_X_POS ->
                posState = "X_POS"

            CalibrationStep.ACCEL_X_NEG ->
                posState = "X_NEG"

            CalibrationStep.ACCEL_Y_POS ->
                posState = "Y_POS"

            CalibrationStep.ACCEL_Y_NEG ->
                posState = "Y_NEG"

            CalibrationStep.ACCEL_Z_POS ->
                posState = "Z_POS"

            CalibrationStep.ACCEL_Z_NEG ->
                posState = "Z_NEG"

            else -> {}
        }
        return AccelerometerCalibrationLogger(
            posState,
            accel.x,
            accel.y,
            accel.z
        )
    }

    fun onNextPressed() {

        captureCurrentPose()

        when(currentStep) {

            CalibrationStep.ACCEL_X_POS -> {

                currentStep =
                    CalibrationStep.ACCEL_X_NEG

                instructionText =
                    "Place phone on its -X-axis and press NEXT"
            }

            CalibrationStep.ACCEL_X_NEG -> {

                currentStep =
                    CalibrationStep.ACCEL_Y_POS

                instructionText =
                    "Place phone on its +Y-axis and press NEXT."
            }

            CalibrationStep.ACCEL_Y_POS -> {

                currentStep =
                    CalibrationStep.ACCEL_Y_NEG

                instructionText =
                    "Place phone on its -Y-axis and press NEXT."
            }

            CalibrationStep.ACCEL_Y_NEG -> {

                currentStep =
                    CalibrationStep.ACCEL_Z_POS

                instructionText =
                    "Place phone on its +Z-axis and press NEXT."
            }

            CalibrationStep.ACCEL_Z_POS -> {

                currentStep =
                    CalibrationStep.ACCEL_Z_NEG

                instructionText =
                    "Place phone on its -Z-axis and press NEXT."
            }

            CalibrationStep.ACCEL_Z_NEG -> {

                computeAccelerometerCalibration()
                currentStep =
                    CalibrationStep.MAGNETOMETER_COLLECTING

                startMagnetometerCalibration()
                instructionText =
                    "Rotate phone in all directions."
            }

            else -> {}
        }
    }

    fun correctAccelerometer(
        raw: Vector3
    ): Vector3 {

        val cal =
            accelerometerCalibration
                ?: return raw

        return Vector3(
            x =
                ((raw.x - cal.offsetX)
                        / cal.scaleX) * 9.81f,

            y =
                ((raw.y - cal.offsetY)
                        / cal.scaleY) * 9.81f,

            z =
                ((raw.z - cal.offsetZ)
                        / cal.scaleZ) * 9.81f
        )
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
            "Place phone on its +X-axis and press NEXT."
    }

    fun correctGyroscope(
        raw: Vector3
    ): Vector3 {

        val cal = gyroCalibration ?: return raw

        return Vector3(
            x = raw.x - cal.biasX,
            y = raw.y - cal.biasY,
            z = raw.z - cal.biasZ
        )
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

    private fun computeAccelerometerCalibration() {

        if (
            accelXPos == null ||
            accelXNeg == null ||
            accelYPos == null ||
            accelYNeg == null ||
            accelZPos == null ||
            accelZNeg == null
        ) {
            return
        }

        val maxX = accelXPos!!.x
        val minX = accelXNeg!!.x

        val maxY = accelYPos!!.y
        val minY = accelYNeg!!.y

        val maxZ = accelZPos!!.z
        val minZ = accelZNeg!!.z

        val offsetX = (maxX + minX) / 2f
        val offsetY = (maxY + minY) / 2f
        val offsetZ = (maxZ + minZ) / 2f

        val scaleX = (maxX - minX) / 2f
        val scaleY = (maxY - minY) / 2f
        val scaleZ = (maxZ - minZ) / 2f

        accelerometerCalibration =
            AccelerometerCalibration(
                offsetX,
                offsetY,
                offsetZ,
                scaleX,
                scaleY,
                scaleZ
            )
    }

    private fun startMagnetometerCalibration() {

        magMinX = Float.MAX_VALUE
        magMinY = Float.MAX_VALUE
        magMinZ = Float.MAX_VALUE

        magMaxX = -Float.MAX_VALUE
        magMaxY = -Float.MAX_VALUE
        magMaxZ = -Float.MAX_VALUE

        magSampleCount = 0

        instructionText =
            """
        Rotate the phone slowly.

        Cover all orientations.
        Draw figure-eight motions.
        """.trimIndent()
    }
    fun onMagnetometerSample(
        x: Float,
        y: Float,
        z: Float
    ) {

        if (
            currentStep !=
            CalibrationStep.MAGNETOMETER_COLLECTING
        ) {
            return
        }

        magMinX = minOf(magMinX, x)
        magMinY = minOf(magMinY, y)
        magMinZ = minOf(magMinZ, z)

        magMaxX = maxOf(magMaxX, x)
        magMaxY = maxOf(magMaxY, y)
        magMaxZ = maxOf(magMaxZ, z)

        magSampleCount++


        if (magSampleCount >= 2000) {
            finishMagnetometerCalibration()
        }
    }

    private fun finishMagnetometerCalibration() {

        val offsetX =
            (magMaxX + magMinX) / 2f

        val offsetY =
            (magMaxY + magMinY) / 2f

        val offsetZ =
            (magMaxZ + magMinZ) / 2f

        val scaleX =
            (magMaxX - magMinX) / 2f

        val scaleY =
            (magMaxY - magMinY) / 2f

        val scaleZ =
            (magMaxZ - magMinZ) / 2f

        magnetometerCalibration =
            MagnetometerCalibration(
                offsetX,
                offsetY,
                offsetZ,

                scaleX,
                scaleY,
                scaleZ
            )


        currentStep =
            CalibrationStep.FINISHED

        finishCalibration()
        instructionText =
            "Calibration completed."
    }
    fun startCalibration() {

        status = CalibrationStatus.CALIBRATING

        currentStep = CalibrationStep.GYRO_COLLECTING

        instructionText =
            "Keep the phone completely still on a flat surface."
    }

    fun correctMagnetometer(
        raw: Vector3
    ): Vector3 {

        val cal =
            magnetometerCalibration
                ?: return raw

        return Vector3(
            x =
                (raw.x - cal.offsetX)
                        / cal.scaleX,

            y =
                (raw.y - cal.offsetY)
                        / cal.scaleY,

            z =
                (raw.z - cal.offsetZ)
                        / cal.scaleZ
        )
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