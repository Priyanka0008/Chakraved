package com.example.chakraved

import android.os.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.launch

class TyreCycle : AppCompatActivity() {

    private lateinit var etSize: EditText
    private lateinit var etCount: EditText
    private lateinit var etPurpose: EditText
    private lateinit var btnGenerate: Button
    private lateinit var tvResult: TextView
    private lateinit var viewPager: ViewPager2

    private val API_KEY = "AIzaSyAtANd2pycFdq9ulz18xCs7zI-TtDdxgoE"

    // ✅ Image list
    private val imageList = mutableListOf<Int>()

    // ✅ Auto-slide
    private val handler = Handler(Looper.getMainLooper())
    private var runnable: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tyrerecycle)

        etSize = findViewById(R.id.etSize)
        etCount = findViewById(R.id.etCount)
        etPurpose = findViewById(R.id.etPurpose)
        btnGenerate = findViewById(R.id.btnGenerate)
        tvResult = findViewById(R.id.tvResult)
        viewPager = findViewById(R.id.viewPager)

        loadRecycleImages()

        // ✅ Set adapter
        val adapter = ImageSliderAdapter(imageList)
        viewPager.adapter = adapter

        val model = GenerativeModel(
            modelName = "gemini-2.5-flash",
            apiKey = API_KEY
        )

        btnGenerate.setOnClickListener {

            val size = etSize.text.toString().trim()
            val count = etCount.text.toString().trim()
            val purpose = etPurpose.text.toString().trim()

            if (size.isEmpty() || count.isEmpty() || purpose.isEmpty()) {
                tvResult.text = "⚠ Fill all fields"
                return@setOnClickListener
            }

            tvResult.text = "Generating idea... ⏳"

            val prompt = """
Generate ONLY one tyre recycling idea.

Format:
Headline: <max 5 words>

No explanation.
""".trimIndent()

            lifecycleScope.launch {
                try {
                    val response = model.generateContent(prompt)
                    val text = response.text ?: "No response"

                    val headline = text.replace("Headline:", "").trim()
                    tvResult.text = headline

                    // ✅ Start auto slider
                    startAutoSlide()

                } catch (e: Exception) {
                    tvResult.text = "❌ ${e.message}"
                }
            }
        }
    }

    // ✅ Load images
    private fun loadRecycleImages() {

        imageList.clear()

        imageList.add(R.drawable.recycle_1)
        imageList.add(R.drawable.recycle_2)
        imageList.add(R.drawable.recycle_3)
        imageList.add(R.drawable.recycle_4)
        imageList.add(R.drawable.recycle_5)
        imageList.add(R.drawable.recycle_6)
        imageList.add(R.drawable.recycle_7)
        imageList.add(R.drawable.recycle_8)
        imageList.add(R.drawable.recycle_9)
        imageList.add(R.drawable.recycle_10)
        imageList.add(R.drawable.recycle_11)
        imageList.add(R.drawable.recycle_12)

        imageList.shuffle()
    }

    // ✅ Auto slide logic
    private fun startAutoSlide() {

        stopAutoSlide()

        runnable = object : Runnable {
            override fun run() {

                val nextItem = (viewPager.currentItem + 1) % imageList.size
                viewPager.currentItem = nextItem

                handler.postDelayed(this, 500) // 2 sec
            }
        }

        handler.postDelayed(runnable!!, 500)
    }

    private fun stopAutoSlide() {
        runnable?.let { handler.removeCallbacks(it) }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAutoSlide()
    }
}