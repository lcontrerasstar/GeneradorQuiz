package com.example.generadordequiz

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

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

    // Generar pregunta: no consulta con el campo vacío; si hay texto, primero lee los apuntes.
    fun onClickGenerar(view: View) {
        val edtTema = findViewById<EditText>(R.id.edtTemaIA)
        val txtRespuesta = findViewById<TextView>(R.id.txtRespuestaIA)
        val tema = edtTema.text.toString().trim()

        if (tema.isEmpty()) {
            edtTema.error = getString(R.string.err_tema_vacio)
            edtTema.requestFocus()
            return
        }

        txtRespuesta.text = getString(R.string.ia_leyendo)
        leerApuntes(tema)
    }

    // Lee los apuntes de la cuenta en Firestore (cada vez que se toca el botón)
    // y arma un texto con una línea por apunte.
    fun leerApuntes(tema: String) {
        val txtRespuesta = findViewById<TextView>(R.id.txtRespuestaIA)
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        val db = FirebaseFirestore.getInstance()

        db.collection("usuarios").document(uid).collection("apuntes")
            .get()
            .addOnCompleteListener(this) { entregado ->
                if (entregado.isSuccessful) {
                    var lista = ""
                    for (documento in entregado.result) {
                        val ramo = documento.getString("ramo") ?: ""
                        val titulo = documento.getString("titulo") ?: ""
                        lista = lista + "- " + titulo + " (" + ramo + ")\n"
                    }
                    if (lista.isEmpty()) {
                        // Sin apuntes no se le pregunta a Gemini.
                        txtRespuesta.text = getString(R.string.ia_sin_apuntes)
                    } else {
                        pedirPregunta(tema, lista)
                    }
                } else {
                    txtRespuesta.text = getString(R.string.ia_error, entregado.exception?.message)
                }
            }
    }

    // Le pide a Gemini (Firebase AI Logic) una pregunta con 4 alternativas sobre los apuntes.
    fun pedirPregunta(tema: String, lista: String) {
        val txtRespuesta = findViewById<TextView>(R.id.txtRespuestaIA)
        txtRespuesta.text = getString(R.string.ia_pensando)

        val modelo = Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel(getString(R.string.ia_modelo))
        // La instrucción solo lleva lo que escribió la persona y sus apuntes: nada de correo ni UID.
        val instruccion = getString(R.string.ia_instruccion, tema, lista)

        // generateContent tarda: se ejecuta dentro de lifecycleScope.launch para no congelar la app.
        lifecycleScope.launch {
            try {
                val respuesta = modelo.generateContent(instruccion)
                txtRespuesta.text = respuesta.text
            } catch (e: Exception) {
                // Sin internet u otro error: se muestra en el área de respuesta y la app no se cierra.
                txtRespuesta.text = getString(R.string.ia_error, e.message)
            }
        }
    }
}
