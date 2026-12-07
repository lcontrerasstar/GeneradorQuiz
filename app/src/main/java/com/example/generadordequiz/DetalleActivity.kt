package com.example.generadordequiz

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class DetalleActivity : AppCompatActivity() {

    private var titulo = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detalle)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Recibe los datos de la fila tocada en la Lista.
        titulo = intent.getStringExtra("titulo") ?: ""
        val categoria = intent.getStringExtra("categoria") ?: ""
        val dificultad = intent.getStringExtra("dificultad") ?: ""
        val preguntas = intent.getIntExtra("preguntas", 0)
        val vecesJugado = intent.getIntExtra("vecesJugado", 0)

        // Los muestra en pantalla.
        findViewById<TextView>(R.id.txtTituloDetalle).text = titulo
        findViewById<TextView>(R.id.txtCategoriaDetalle).text = getString(R.string.fmt_categoria, categoria)
        findViewById<TextView>(R.id.txtDificultadDetalle).text = getString(R.string.fmt_dificultad, dificultad)
        findViewById<TextView>(R.id.txtPreguntasDetalle).text = getString(R.string.fmt_preguntas, preguntas)
        findViewById<TextView>(R.id.txtPuntajeDetalle).text = getString(R.string.fmt_veces_jugado, vecesJugado)
    }

    fun onClickJugar(view: View) {
        Toast.makeText(this, R.string.msg_jugar, Toast.LENGTH_SHORT).show()
    }

    fun onClickEditar(view: View) {
        Toast.makeText(this, getString(R.string.msg_editar, titulo), Toast.LENGTH_SHORT).show()
    }

    // Eliminar: avisa y vuelve a la Lista.
    fun onClickEliminar(view: View) {
        Toast.makeText(this, getString(R.string.msg_eliminado, titulo), Toast.LENGTH_SHORT).show()
        finish()
    }
}
