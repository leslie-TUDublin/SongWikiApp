package com.example.songwiki.ui

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

// "Seismograph" class that listens to the phone's accelerometer and detects a shake gesture
class ShakeDetector(private val onShake: () -> Unit) : SensorEventListener {

    // Minimum acceleration force required to trigger a shake (2.7G feels natural, avoids accidental triggers)
    private val shakeThresholdGravity = 2.7f

    // Minimum time between two shakes (1 second) so it doesn't open 10 screens at once
    private val shakeSlopTimeMs = 1000
    private var lastShakeTimestamp: Long = 0

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        // Raw acceleration values along X, Y, and Z axes
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        // Normalize values relative to Earth's gravity
        val gX = x / SensorManager.GRAVITY_EARTH
        val gY = y / SensorManager.GRAVITY_EARTH
        val gZ = z / SensorManager.GRAVITY_EARTH

        // Calculate total G-force vector
        val gForce = sqrt(gX * gX + gY * gY + gZ * gZ)

        if (gForce > shakeThresholdGravity) {
            val now = System.currentTimeMillis()
            // Ignore shakes that happen too close to each other
            if (lastShakeTimestamp + shakeSlopTimeMs > now) {
                return
            }
            lastShakeTimestamp = now
            // Trigger the callback action!
            onShake()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not needed for basic shake detection
    }
}