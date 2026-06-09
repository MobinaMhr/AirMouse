package com.example.airmouse

data class Point(
    var x: Float = 0f,
    var y: Float = 0f,
    var z: Float = 0f
) {
    operator fun minus(other: Point): Point {
        return Point(
            x - other.x,
            y - other.y,
            z - other.z
        )
    }
}