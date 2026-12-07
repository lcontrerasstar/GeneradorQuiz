package com.example.generadordequiz

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth

class ListaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lista)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Datos de ejemplo escritos en el código.
        val quizzes = mutableListOf(
            Quiz(getString(R.string.quiz1_titulo), "Historia", "Fácil", 10, 3),
            Quiz(getString(R.string.quiz2_titulo), "Geografía", "Intermedio", 15, 1),
            Quiz(getString(R.string.quiz3_titulo), "Programación", "Difícil", 8, 5),
            Quiz(getString(R.string.quiz4_titulo), "Ciencias", "Fácil", 12, 0),
            Quiz(getString(R.string.quiz5_titulo), "Ciencias", "Intermedio", 20, 2),
            Quiz(getString(R.string.quiz6_titulo), "Geografía", "Fácil", 12, 4)
        )

        // El RecyclerView muestra las filas una debajo de otra con el adaptador.
        val rvQuizzes = findViewById<RecyclerView>(R.id.rvQuizzes)
        rvQuizzes.layoutManager = LinearLayoutManager(this)
        rvQuizzes.adapter = QuizAdapter(quizzes) { quiz ->
            // Al tocar una fila, envía sus datos al Detalle.
            val intent = Intent(this, DetalleActivity::class.java)
            intent.putExtra("titulo", quiz.titulo)
            intent.putExtra("categoria", quiz.categoria)
            intent.putExtra("dificultad", quiz.dificultad)
            intent.putExtra("preguntas", quiz.preguntas)
            intent.putExtra("vecesJugado", quiz.vecesJugado)
            startActivity(intent)
        }
    }

    // Botón estrella: abre la pantalla de IA.
    fun onClickIA(view: View) {
        val intent = Intent(this, IAActivity::class.java)
        startActivity(intent)
    }

    // Botón +: abre Agregar.
    fun onClickAgregar(view: View) {
        val intent = Intent(this, AgregarActivity::class.java)
        startActivity(intent)
    }

    // Botón X: cierra la sesión en Firebase y vuelve al Login.
    fun onClickSalir(view: View) {
        FirebaseAuth.getInstance().signOut()
        Toast.makeText(this, R.string.msg_sesion_cerrada, Toast.LENGTH_SHORT).show()
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
