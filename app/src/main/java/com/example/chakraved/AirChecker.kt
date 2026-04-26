package com.example.chakraved

import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AirChecker : AppCompatActivity() {

    private lateinit var selectImageBtn: Button
    private lateinit var checkBtn: Button
    private lateinit var imageView: ImageView
    private lateinit var resultText: TextView

    private var selectedImageUri: Uri? = null

    private val API_KEY = "AIzaSyCEEop4nn-Clffg6tI-LROlmC_9H-wqE9U"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_airchecker)

        selectImageBtn = findViewById(R.id.selectImageBtn)
        checkBtn = findViewById(R.id.checkBtn)
        imageView = findViewById(R.id.imageView)
        resultText = findViewById(R.id.resultText)

        val model = GenerativeModel(
            modelName = "gemini-2.5-flash",
            apiKey = API_KEY
        )

        // 📸 Image picker
        val launcher = registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            uri?.let {
                selectedImageUri = it
                imageView.setImageURI(it)
            }
        }

        selectImageBtn.setOnClickListener {
            launcher.launch("image/*")
        }

        checkBtn.setOnClickListener {

            if (selectedImageUri == null) {
                resultText.text = "⚠ Select tyre image"
                return@setOnClickListener
            }

            resultText.text = "Checking air... ⏳"

            lifecycleScope.launch(Dispatchers.IO) {
                try {

                    val bitmap: Bitmap = MediaStore.Images.Media.getBitmap(
                        contentResolver,
                        selectedImageUri
                    )

                    // ✅ Prompt (MOVED ABOVE)
                    val prompt = """
Analyze this tyre image.

Estimate air pressure level visually.

Return ONLY:
Air: <percentage>%

Example:
Air: 72%

No explanation.
""".trimIndent()

                    // ✅ Correct Gemini call
                    val response = model.generateContent(
                        com.google.ai.client.generativeai.type.content {
                            text(prompt)
                            image(bitmap)
                        }
                    )

                    val text = response.text ?: "No response"

                    // ✅ Extract only percentage
                    val clean = Regex("\\d+%").find(text)?.value ?: "N/A"

                    withContext(Dispatchers.Main) {
                        resultText.text = clean
                    }

                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        resultText.text = "❌ Error: ${e.message}"
                    }
                }
            }
        }
    }
}