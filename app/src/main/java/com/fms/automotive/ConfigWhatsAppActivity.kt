package com.fms.automotive

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ConfigWhatsAppActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = TextView(this).apply {
            text = "Configuración WhatsApp Taller"
            textSize = 20f
            setPadding(32, 32, 32, 32)
        }
        setContentView(tv)
    }
}
