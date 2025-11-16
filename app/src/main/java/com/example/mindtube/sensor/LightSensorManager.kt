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

private const val LOW_LIGHT_THRESHOLD = 20f // lux - threshold for low light environment

@Composable
fun rememberLightSensorState(): Boolean {
    val context = LocalContext.current
    var isLowLight by remember { mutableStateOf(false) }
    
    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(android.content.Context.SENSOR_SERVICE) as? SensorManager
        val lightSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_LIGHT)
        
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event?.sensor?.type == Sensor.TYPE_LIGHT) {
                    val lightLevel = event.values[0]
                    isLowLight = lightLevel < LOW_LIGHT_THRESHOLD
                }
            }
            
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                // Not needed for light sensor
            }
        }
        
        if (lightSensor != null && sensorManager != null) {
            sensorManager.registerListener(
                listener,
                lightSensor,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }
        
        onDispose {
            if (lightSensor != null && sensorManager != null) {
                sensorManager.unregisterListener(listener)
            }
        }
    }
    
    return isLowLight
}

