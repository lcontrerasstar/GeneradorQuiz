package com.example.generadordequiz

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    // Conexión con Firebase Authentication.
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = FirebaseAuth.getInstance()

        // Si ya hay una sesión abierta, va directo a la Lista y cierra el Login.
        if (auth.currentUser != null) {
            abrirLista()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // Texto "¿No tienes cuenta? Regístrate": abre el Registro.
    fun onClickRegistro(view: View) {
        val intent = Intent(this, RegistroActivity::class.java)
        startActivity(intent)
    }

    // Botón Ingresar: valida los campos y después consulta a Firebase.
    fun onClickIngresar(view: View) {
        val edtCorreo = findViewById<EditText>(R.id.edtCorreo)
        val edtClave = findViewById<EditText>(R.id.edtClave)
        val correo = edtCorreo.text.toString().trim()
        val clave = edtClave.text.toString()

        if (correo.isEmpty()) {
            edtCorreo.error = getString(R.string.err_correo_vacio)
            edtCorreo.requestFocus()
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            edtCorreo.error = getString(R.string.err_correo_invalido)
            edtCorreo.requestFocus()
            return
        }
        if (clave.length < 6) {
            edtClave.error = getString(R.string.err_clave_corta)
            edtClave.requestFocus()
            return
        }

        // Evita tocar Ingresar dos veces mientras Firebase responde.
        view.isEnabled = false
        auth.signInWithEmailAndPassword(correo, clave)
            .addOnCompleteListener(this) { tarea ->
                view.isEnabled = true
                if (tarea.isSuccessful) {
                    Toast.makeText(this, getString(R.string.msg_bienvenida, correo), Toast.LENGTH_LONG).show()
                    abrirLista()
                } else {
                    // Clave incorrecta o cuenta inexistente: se queda en el Login.
                    Toast.makeText(this, R.string.msg_login_error, Toast.LENGTH_LONG).show()
                }
            }
    }

    // Abre la Lista y cierra el Login, para que el botón atrás no vuelva aquí.
    private fun abrirLista() {
        val intent = Intent(this, ListaActivity::class.java)
        startActivity(intent)
        finish()
    }
}
