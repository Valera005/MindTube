package com.example.mindtube.sensor

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

private const val FACE_DOWN_THRESHOLD = -8f // m/s² - threshold for face down detection

@Composable
fun rememberAccelerometerState(): Boolean {
    val context = LocalContext.current
    var isFaceDown by remember { mutableStateOf(false) }
    
    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(android.content.Context.SENSOR_SERVICE) as? SensorManager
        val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
                    // Z-axis: negative when face down, positive when face up
                    val zAxis = event.values[2]
                    isFaceDown = zAxis < FACE_DOWN_THRESHOLD
                }
            }
            
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                // Not needed for accelerometer
            }
        }
        
        if (accelerometer != null && sensorManager != null) {
            sensorManager.registerListener(
                listener,
                accelerometer,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }
        
        onDispose {
            if (accelerometer != null && sensorManager != null) {
                sensorManager.unregisterListener(listener)
            }
        }
    }
    
    return isFaceDown
}

