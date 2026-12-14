package com.mafe.tarjetapresentacion

import android.os.Bundle
import android.widget.TextView
import androidx.activity.ComponentActivity

class SegundaActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val nombre = intent.getStringExtra("NOMBRE") ?: "Aprendiz"

        val texto = TextView(this).apply {
            text = "¡Hola, $nombre!"
            textSize = 28f
            setPadding(40, 100, 40, 40)
        }

        setContentView(texto)
    }
}
