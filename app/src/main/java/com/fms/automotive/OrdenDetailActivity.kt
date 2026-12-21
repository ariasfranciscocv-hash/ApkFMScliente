package com.fms.automotive

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class OrdenDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val folio = intent.getStringExtra("FOLIO") ?: intent.data?.lastPathSegment ?: "DESCONOCIDO"
        val tv = TextView(this).apply {
            text = "Detalle de Orden / Expediente\nFolio: $folio"
            textSize = 20f
            setPadding(32, 32, 32, 32)
        }
        setContentView(tv)
    }
}
