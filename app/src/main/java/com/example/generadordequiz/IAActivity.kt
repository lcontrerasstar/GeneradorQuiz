package com.example.generadordequiz

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class IAActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_iaactivity)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // X: vuelve a la Lista.
    fun onClickVolver(view: View) {
        finish()
    }

    // Generar quiz: no pregunta con el tema vacío; con tema, escribe una respuesta de ejemplo.
    fun onClickGenerar(view: View) {
        val edtTema = findViewById<EditText>(R.id.edtTemaIA)
        val spnCantidad = findViewById<Spinner>(R.id.spnCantidadIA)
        val txtRespuesta = findViewById<TextView>(R.id.txtRespuestaIA)
        val tema = edtTema.text.toString().trim()

        if (tema.isEmpty()) {
            edtTema.error = getString(R.string.err_tema_vacio)
            edtTema.requestFocus()
            return
        }

        val cantidad = spnCantidad.selectedItem.toString()
        txtRespuesta.text = getString(R.string.fmt_respuesta_ia, tema, cantidad)
    }
}
