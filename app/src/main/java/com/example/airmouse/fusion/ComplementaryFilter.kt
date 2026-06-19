package com.example.airmouse.fusion

import com.example.airmouse.ui.Vector3
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class ComplementaryFilter {
    private val alpha = 0.98f
    private var lastTimestamp = 0L
    private var thetaA = Vector3();
    private var thetaW = Vector3();
    private var theta = Vector3();
    private var previousTheta = Vector3();

    fun update(timestamp: Long, a: Vector3, m: Vector3, g: Vector3) {
        val dt = if (lastTimestamp == 0L) {
            0.01f
        } else {
            (timestamp - lastTimestamp) * 1e-9f
        }

        lastTimestamp = timestamp

        thetaA.x = atan2(a.y, a.z)
        thetaA.y = atan2(-a.x,sqrt(a.y * a.y + a.z * a.z))

        val bx =
            m.x * cos(thetaA.x) +
                    m.y * sin(thetaA.x) * sin(thetaA.y) +
                    m.z * sin(thetaA.x) * cos(thetaA.y)

        val by =
            m.y * cos(thetaA.y) -
                    m.z * sin(thetaA.y)

        thetaA.z = atan2(-by, bx)

        thetaW += g * dt

        previousTheta = theta
        theta = thetaW * alpha +  thetaA * (1f - alpha)
    }

    fun getDeltaTheta(): Vector3 {
        return theta - previousTheta
    }
}