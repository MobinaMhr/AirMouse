package com.example.airmouse

import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import kotlin.concurrent.thread

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.example.airmouse.calibration.CalibrationManager
import com.example.airmouse.ui.Vector3
import com.example.airmouse.ui.components.AirMouseScreen
import com.example.airmouse.ui.theme.AirMouseTheme
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class MainActivity : ComponentActivity(), SensorEventListener {

    private var smoothX = 0f
    private var smoothZ = 0f

    private val smoothingFactor = 0.2f
//     private val smoothingFactor = 0.35f
     private val strongDeadZone = 0.12f
//    private val strongDeadZone = 0.08f


    private val serverIp = "192.168.1.5"
    private val serverPort = 5005

    private val calibrationManager = CalibrationManager()
    private lateinit var sensorManager: SensorManager
    private var gyroscope: Sensor? = null
    private var accelerometer: Sensor? = null
    private var magnetometer: Sensor? = null


    private var cursorX by mutableStateOf(0f)
    private var cursorY by mutableStateOf(0f)

    private var gyroText by mutableStateOf("Gyroscope: waiting...")
    private var calibrationText by mutableStateOf("Calibration: not set")
    private var clicked by mutableStateOf(false)
    private var scrollText by mutableStateOf("Scroll: none")

    private var lastClickTime = 0L
    private var lastScrollTime = 0L

    private val sensitivity = 500f
    private val deadZone = 0.03f

    private val clickThreshold = 3.0f
    private val clickCooldownMs = 700L

    private val scrollThreshold = 0.7f
//    private val scrollThreshold = 1.0f
//    private val scrollThreshold = 0.4f
    private val scrollCooldownMs = 120L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

        accelerometer = sensorManager.getDefaultSensor(
            Sensor.TYPE_ACCELEROMETER
        )

        magnetometer = sensorManager.getDefaultSensor(
            Sensor.TYPE_MAGNETIC_FIELD
        )
        enableEdgeToEdge()
        setContent {
            AirMouseTheme {
                AirMouseScreen(
                    cursorX = cursorX,
                    cursorY = cursorY,
                    clicked = clicked,
                    calibrationStatus = calibrationManager.status,
                    calibrationInstruction =
                        calibrationManager.instructionText,
                    showNextButton = calibrationManager.shouldShowNextButton(),
                    barProgress = calibrationManager.getBarProgress(),
                    onCalibrateClicked = {
                        calibrationManager.startCalibration()
                    },
                    onStartClicked =  {
                        cursorX = 0f
                        cursorY = 0f
                    },
                    onNextClicked = {
                        calibrationManager.onNextPressed()
                    },
                    accelerometerSample = a,
                    gyroSample = g
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        gyroscope?.also {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_GAME
            )
        }

        accelerometer?.also {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_GAME
            )
        }

        magnetometer?.also {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_GAME
            )
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }


    private val alpha = 0.98f

    private var lastTimestamp = 0L
    private var previousYaw = 0f
    private var previousPitch = 0f

    private var a = Vector3();
    private var g = Vector3();
    private var m = Vector3();

    private var thetaA = Vector3();
    private var thetaW = Vector3();
    private var theta = Vector3();

    private fun updateComplementary(timestamp: Long) {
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

        theta = thetaW * alpha +  thetaA * (1f - alpha)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        when (event.sensor.type) {

            Sensor.TYPE_ACCELEROMETER -> {
                calibrationManager.onAccelerometerSample(
                    event.values[0],
                    event.values[1],
                    event.values[2]
                )
                a = calibrationManager
                    .correctAccelerometer(
                        Vector3(
                            x = event.values[0],
                            y = event.values[1],
                            z = event.values[2],
                        )
                    )
//                a.x = event.values[0]
//                a.y = event.values[1]
//                a.z = event.values[2]
            }

            Sensor.TYPE_GYROSCOPE -> {

                calibrationManager.onGyroscopeSample(
                    event.values[0],
                    event.values[1],
                    event.values[2]
                )
                g = calibrationManager.correctGyroscope(
                    Vector3(
                        x = event.values[0],
                        y = event.values[1],
                        z = event.values[2]
                    )
                )

//                g.x = event.values[0]
//                g.y = event.values[1]
//                g.z = event.values[2]
            }

            Sensor.TYPE_MAGNETIC_FIELD -> {
                calibrationManager.onMagnetometerSample(
                    event.values[0],
                    event.values[1],
                    event.values[2]
                )
                m =
                    calibrationManager
                        .correctMagnetometer(
                            Vector3(
                                x = event.values[0],
                                y = event.values[1],
                                z = event.values[2]
                            )
                        )
//                m.x = event.values[0]
//                m.y = event.values[1]
//                m.z = event.values[2]
            }
        }

        updateComplementary(event.timestamp)

        val deltaYaw = theta.x - previousYaw
        val deltaPitch = theta.z - previousPitch

        previousYaw = theta.x
        previousPitch = theta.z

        val threshold = 0.05f
        val magnitude = sqrt(deltaPitch * deltaPitch + deltaYaw * deltaYaw)

        if (magnitude < threshold) {
            cursorX -= deltaPitch * sensitivity
            cursorY -= deltaYaw * sensitivity
        }

        detectClick(theta.y)
    }

    private fun sendUdp(message: String) {
        thread {
            try {
                val socket = DatagramSocket()
                val address = InetAddress.getByName(serverIp)

                val data = message.toByteArray()

                val packet = DatagramPacket(
                    data,
                    data.size,
                    address,
                    serverPort
                )

                socket.send(packet)
                socket.close()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun detectClick(correctedY: Float) {
        val now = System.currentTimeMillis()

        if (abs(correctedY) > clickThreshold && now - lastClickTime > clickCooldownMs) {
            lastClickTime = now
            clicked = true
            sendUdp("CLICK")
        } else if (now - lastClickTime > clickCooldownMs) {
            clicked = false
        }
    }

    private fun detectScroll(correctedY: Float) {
        val now = System.currentTimeMillis()

        if (
            abs(correctedY) > scrollThreshold &&
            abs(correctedY) < clickThreshold &&
            now - lastScrollTime > scrollCooldownMs
        ) {
            lastScrollTime = now

            scrollText = if (correctedY > 0) {
                sendUdp("SCROLL_UP")
                "Scroll: UP"
            } else {
                sendUdp("SCROLL_DOWN")
                "Scroll: DOWN"
            }
        } else if (now - lastScrollTime > 500L) {
            scrollText = "Scroll: none"
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}