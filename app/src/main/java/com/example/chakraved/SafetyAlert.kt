package com.example.chakraved

import android.content.Intent
import android.hardware.*
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.sqrt
import java.net.URLEncoder

class SafetyAlert : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    private lateinit var btnStart: Button
    private lateinit var statusText: TextView
    private lateinit var etPhone: EditText

    private var isMonitoring = false

    private val THRESHOLD = 20f // 🔥 sensitivity

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_safety_alert)

        btnStart = findViewById(R.id.btnStart)
        statusText = findViewById(R.id.statusText)
        etPhone = findViewById(R.id.etPhone)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        btnStart.setOnClickListener {
            if (!isMonitoring) {
                startMonitoring()
            } else {
                stopMonitoring()
            }
        }
    }

    private fun startMonitoring() {
        isMonitoring = true
        statusText.text = "Monitoring started 🚗"
        btnStart.text = "Stop Monitoring"

        accelerometer?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    private fun stopMonitoring() {
        isMonitoring = false
        statusText.text = "Monitoring stopped"
        btnStart.text = "Start Monitoring"

        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {

        if (!isMonitoring) return

        val x = event!!.values[0]
        val y = event.values[1]
        val z = event.values[2]

        val acceleration = sqrt(x * x + y * y + z * z)

        if (acceleration > THRESHOLD) {
            statusText.text = "⚠ Sudden Impact Detected!"

            sendEmergencyAlert()
            stopMonitoring()
        }
    }

    // 🔥 MAIN ALERT FUNCTION (WHATSAPP + SMS FALLBACK)
    private fun sendEmergencyAlert() {

        val phone = etPhone.text.toString().trim()

        if (phone.isEmpty()) {
            Toast.makeText(this, "Enter phone number", Toast.LENGTH_SHORT).show()
            return
        }

        val message = "🚨 Emergency Alert!\nPossible accident detected.\nPlease check immediately."

        // Try WhatsApp first
        try {
            val formattedNumber = if (phone.startsWith("+")) {
                phone.substring(1)
            } else phone

            val url = "https://wa.me/$formattedNumber?text=${URLEncoder.encode(message, "UTF-8")}"

            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse(url)

            startActivity(intent)

            Toast.makeText(this, "Opening WhatsApp...", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            // Fallback to SMS app
            sendSMSFallback(phone, message)
        }
    }

    // 🔥 SMS FALLBACK (opens SMS app)
    private fun sendSMSFallback(phone: String, message: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse("sms:$phone")
            intent.putExtra("sms_body", message)

            startActivity(intent)

            Toast.makeText(this, "Opening SMS app...", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            Toast.makeText(this, "No app available to send message", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}