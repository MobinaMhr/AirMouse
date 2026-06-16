package com.example.airmouse.calibration

enum class CalibrationStep {
    NONE,
    GYRO_COLLECTING,

    ACCEL_X_POS,
    ACCEL_X_NEG,

    ACCEL_Y_POS,
    ACCEL_Y_NEG,

    ACCEL_Z_POS,
    ACCEL_Z_NEG,

    MAGNETOMETER_COLLECTING,
    FINISHED
}