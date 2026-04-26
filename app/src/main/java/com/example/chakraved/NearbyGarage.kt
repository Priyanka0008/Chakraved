package com.example.chakraved

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NearbyGarage : AppCompatActivity() {

    private lateinit var btnFind: Button
    private lateinit var listView: ListView

    private val API_KEY = "AIzaSyA_Ms_C9hRtvSmRjIOnOCls-BsRrZy18OQ"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nearbygarage)

        btnFind = findViewById(R.id.btnFind)
        listView = findViewById(R.id.listView)

        val model = GenerativeModel(
            modelName = "gemini-2.5-flash",
            apiKey = API_KEY
        )

        btnFind.setOnClickListener {

            btnFind.text = "Finding garages... ⏳"

            lifecycleScope.launch(Dispatchers.IO) {
                try {

                    val prompt = """
List 5 garages in Shegaon, Maharashtra.

STRICT RULES:
- No introduction text
- No explanations
- No symbols like ** or bullets
- Only plain text

Format EXACTLY like:

Name: ...
Address: ...
Phone: ...
Owner: ...
Open Hours: ...

Repeat for 5 garages.
""".trimIndent()

                    val response = model.generateContent(prompt)
                    val rawText = response.text ?: "No data"
                    val text = rawText
                        .replace(Regex("(?i)here are.*?:\\n"), "") // remove intro
                        .replace("**", "") // remove stars
                        .trim()

                    val garageList = parseGarages(text)

                    withContext(Dispatchers.Main) {

                        val adapter = ArrayAdapter(
                            this@NearbyGarage,
                            android.R.layout.simple_list_item_1,
                            garageList
                        )

                        listView.adapter = adapter
                        btnFind.text = "Find Nearby Garage"
                    }

                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        btnFind.text = "Error ❌"
                    }
                }
            }
        }
    }

    private fun parseGarages(text: String): List<String> {

        val list = mutableListOf<String>()

        val items = text.split("Name:")

        for (item in items) {
            if (item.trim().isEmpty()) continue

            val lines = item.split("\n")

            val name = lines.getOrNull(0)?.trim() ?: ""
            val address = lines.find { it.contains("Address") }?.replace("Address:", "")?.trim() ?: ""
            val phone = lines.find { it.contains("Phone") }?.replace("Phone:", "")?.trim() ?: ""
            val owner = lines.find { it.contains("Owner") }?.replace("Owner:", "")?.trim() ?: ""
            val hours = lines.find { it.contains("Open") }?.replace("Open Hours:", "")?.trim() ?: ""

            val formatted = """
🔧 $name

📍 $address
📞 $phone
👤 $owner
⏰ $hours
""".trimIndent()

            list.add(formatted)
        }

        return list.take(5)
    }
}