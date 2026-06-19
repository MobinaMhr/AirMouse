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
import com.example.airmouse.fusion.ComplementaryFilter
import com.example.airmouse.ui.Vector3
import com.example.airmouse.ui.components.AirMouseScreen
import com.example.airmouse.ui.theme.AirMouseTheme
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.sqrt
import java.util.concurrent.LinkedBlockingDeque
import kotlin.math.sin

class MainActivity : ComponentActivity(), SensorEventListener {


    private val complementaryFilter = ComplementaryFilter()

    private var serverIp = "192.168.1.101"
    private val serverPort = 8765

    private val calibrationManager = CalibrationManager()
    private lateinit var sensorManager: SensorManager
    private var gyroscope: Sensor? = null
    private var accelerometer: Sensor? = null
    private var magnetometer: Sensor? = null
    private var a = Vector3();
    private var g = Vector3();
    private var m = Vector3();
    private var cursorX by mutableFloatStateOf(0f)
    private var cursorY by mutableFloatStateOf(0f)
    private var clicked by mutableStateOf(false)
    private var scrollText by mutableStateOf("Scroll: none")

    private var lastScrollTime = 0L

    private val sensitivity = 500f

    private val clickThreshold = 0.5f

    private val scrollThreshold = 2.0f

    private val scrollCooldownMs = 1000L

    private var previousTheta = Vector3()

    private val udpQueue = LinkedBlockingDeque<String>()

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
        startUdpSender()

        enableEdgeToEdge()
        setContent {
            AirMouseTheme {
                AirMouseScreen(
                    cursorX = cursorX,
                    cursorY = cursorY,
                    clicked = clicked,
                    scrollText = scrollText,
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
                    gyroSample = g,
                    onIpChange = { ip ->
                        serverIp = ip
                    }
                )
            }
        }
    }

    private fun startUdpSender() {
        thread(start = true) {
            try {
                val socket = DatagramSocket()

                while (true) {
                    val address = InetAddress.getByName(serverIp)

                    val message = udpQueue.takeFirst()

                    val data = message.toByteArray()

                    val packet = DatagramPacket(
                        data,
                        data.size,
                        address,
                        serverPort
                    )

                    socket.send(packet)
                }

            } catch (e: Exception) {
                e.printStackTrace()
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

        val theta = complementaryFilter.update(event.timestamp, a, m, g)

        val deltaTheta = theta - previousTheta
        previousTheta = theta

        val deltaYaw = deltaTheta.x
        val deltaPitch = deltaTheta.z

        val threshold = 0.05f
        val magnitude = sqrt(deltaPitch * deltaPitch + deltaYaw * deltaYaw)

        if (magnitude < threshold) {
            cursorX -= deltaPitch * sensitivity
            cursorY -= deltaYaw * sensitivity

            sendCursorPosition()
        }

        detectClick(theta.y)
        detectScroll(a.y, theta.x)
    }

    private var lastSendTime = 0L
    private val sendInterval = 128L

    private fun sendCursorPosition() {
        val now = System.currentTimeMillis()

        if (now - lastSendTime < sendInterval) {
            return
        }

        lastSendTime = now

        val json = JSONObject().apply {
            put("action", "move")
            put("x", cursorX)
            put("y", cursorY)
        }

        sendUdp(json.toString())
    }
    private fun sendUdp(message: String) {
        udpQueue.offerLast(message)
    }

    private fun sendUdpHighPriority(message: String) {
        udpQueue.offerFirst(message)
    }



    private fun detectClick(correctedY: Float) {
        if (correctedY < -clickThreshold) {
            if  (!clicked) {
                clicked = true
                val json = JSONObject().apply {
                    put("action", "click")
                }
                sendUdpHighPriority(json.toString())
            }
        } else {
            clicked = false
        }
    }

    private fun detectScroll(accelY: Float, thetaX: Float) {
        val now = System.currentTimeMillis()

        val gravityY = 9.81f * sin(thetaX)

        val linearAccelY = accelY - gravityY

//        Log.d("linearAccelY", "$linearAccelY")

        if (abs(linearAccelY) > scrollThreshold &&
            (now - lastScrollTime > scrollCooldownMs)
        ) {
            lastScrollTime = now

            if (linearAccelY > 0) {
                val json = JSONObject().apply {
                    put("action", "scroll-up")
                }
                sendUdp(json.toString())
                scrollText = "Scroll: UP"
            } else {
                val json = JSONObject().apply {
                    put("action", "scroll-down")
                }
                sendUdp(json.toString())
                scrollText = "Scroll: DOWN"
            }

        } else if (now - lastScrollTime > scrollCooldownMs) {
            scrollText = "Scroll: none"
        }
    }


    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}