package com.example.chakraved;

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val gifImageView = findViewById<ImageView?>(R.id.gifImageView)
        Glide.with(this).asGif().load(R.drawable.bg3).into(gifImageView)

        val button1 = findViewById<ImageButton?>(R.id.button1)
        val button2 = findViewById<ImageButton?>(R.id.button2)
        val button3 = findViewById<ImageButton?>(R.id.button3)
        val button4 = findViewById<ImageButton?>(R.id.button4)
        val button5 = findViewById<ImageButton?>(R.id.button5)
        val button6 = findViewById<ImageButton?>(R.id.button6)


        button1.setOnClickListener(View.OnClickListener { v: View? ->
            val intent = Intent(this@MainActivity, Predictor::class.java)
            startActivity(intent)
        })

        button2.setOnClickListener(View.OnClickListener { v: View? ->
            val intent: Intent = Intent(this@MainActivity, Analyzer::class.java)
            startActivity(intent)
        })

        button3.setOnClickListener(View.OnClickListener { v: View? ->
            val intent: Intent = Intent(this@MainActivity, TyreCycle::class.java)
            startActivity(intent)
        })

        button4.setOnClickListener(View.OnClickListener { v: View? ->
            val intent: Intent = Intent(this@MainActivity, AirChecker::class.java)
            startActivity(intent)
        })

        button5.setOnClickListener(View.OnClickListener { v: View? ->
            val intent: Intent = Intent(this@MainActivity, NearbyGarage::class.java)
            startActivity(intent)
        })

        button6.setOnClickListener(View.OnClickListener { v: View? ->
            val intent: Intent = Intent(this@MainActivity, SafetyAlert::class.java)
            startActivity(intent)
        })


    }
}