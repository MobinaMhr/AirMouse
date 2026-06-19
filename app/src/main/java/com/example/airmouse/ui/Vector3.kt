package com.example.airmouse.ui

data class Vector3 (
    var x: Float = 0f,
    var y: Float = 0f,
    var z: Float = 0f
) {
    operator fun plus(other: Vector3): Vector3 {
        return Vector3(
            x + other.x,
            y + other.y,
            z + other.z
        )
    }

    operator fun minus(other: Vector3): Vector3 {
        return Vector3(
            x - other.x,
            y - other.y,
            z - other.z
        )
    }

    operator fun times(scalar: Float): Vector3 {
        return Vector3(
            x * scalar,
            y * scalar,
            z * scalar
        )
    }
}