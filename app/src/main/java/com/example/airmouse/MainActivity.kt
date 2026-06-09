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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.airmouse.ui.theme.AirMouseTheme
import kotlin.math.abs

class MainActivity : ComponentActivity(), SensorEventListener {

    private var smoothX = 0f
    private var smoothZ = 0f

//    private val smoothingFactor = 0.2f
//     private val smoothingFactor = 0.35f
     private val strongDeadZone = 0.12f
//    private val strongDeadZone = 0.08f


    private val serverIp = "192.168.1.5"
    private val serverPort = 5005


    private lateinit var sensorManager: SensorManager
    private var gyroscope: Sensor? = null

    private var cursorX by mutableStateOf(500f)
    private var cursorY by mutableStateOf(500f)

    private var gyroText by mutableStateOf("Gyroscope: waiting...")
    private var calibrationText by mutableStateOf("Calibration: not set")
    private var clickText by mutableStateOf("Click: not detected")
    private var scrollText by mutableStateOf("Scroll: none")

    private var biasX = 0f
    private var biasY = 0f
    private var biasZ = 0f

    private var lastX = 0f
    private var lastY = 0f
    private var lastZ = 0f

    private var lastClickTime = 0L
    private var lastScrollTime = 0L

    private val sensitivity = 40f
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

        enableEdgeToEdge()
        setContent {
            AirMouseTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .padding(innerPadding)
                            .padding(16.dp)
                            .fillMaxSize()
                    ) {
                        Text("AirMouse Cursor + Click + Scroll Test")
                        Text(gyroText)
                        Text(calibrationText)
                        Text(clickText)
                        Text(scrollText)

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                biasX = lastPoint.x
                                biasY = lastPoint.y
                                biasZ = lastPoint.z
                                calibrationText =
                                    "Calibration set:\nBiasX=$biasX\nBiasY=$biasY\nBiasZ=$biasZ"
                            }
                        ) {
                            Text("Calibrate")
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            cursorX = cursorX.coerceIn(0f, size.width)
                            cursorY = cursorY.coerceIn(0f, size.height)

                            drawCircle(
                                color = Color.Red,
                                radius = 18f,
                                center = Offset(cursorX, cursorY)
                            )
                        }
                    }
                }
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
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        if (event.sensor.type == Sensor.TYPE_GYROSCOPE) {
            lastPoint.x = event.values[0]
            lastPoint.y = event.values[1]
            lastPoint.z = event.values[2]

            val correctedX = lastPoint.x - biasX
            val correctedY = lastPoint.y - biasY
            val correctedZ = lastPoint.z - biasZ

            gyroText =
                "Gyroscope corrected:\nX=$correctedX\nY=$correctedY\nZ=$correctedZ"

            smoothZ = smoothingFactor * correctedZ + (1 - smoothingFactor) * smoothZ
            smoothX = smoothingFactor * correctedX + (1 - smoothingFactor) * smoothX

            if (abs(smoothZ) > strongDeadZone) {
                cursorX += smoothZ * sensitivity
                sendUdp("MOVE_X:$smoothZ")
            }

            if (abs(smoothX) > strongDeadZone) {
                cursorY += smoothX * sensitivity
                sendUdp("MOVE_Y:$smoothX")
            }

//            if (abs(correctedZ) > deadZone) {
//                cursorX += correctedZ * sensitivity
//                sendUdp("MOVE_X:$correctedZ")
//            }
//
//            if (abs(correctedX) > deadZone) {
//                cursorY += correctedX * sensitivity
//                sendUdp("MOVE_Y:$correctedX")
//            }

            detectClick(correctedY)
            detectScroll(correctedY)
        }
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
            clickText = "Click detected!"
            sendUdp("CLICK")
        } else if (now - lastClickTime > clickCooldownMs) {
            clickText = "Click: not detected"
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