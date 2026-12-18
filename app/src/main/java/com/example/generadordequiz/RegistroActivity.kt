package com.example.generadordequiz

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException

class RegistroActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        auth = FirebaseAuth.getInstance()
    }

    // Link "Leer términos y condiciones": abre la pantalla de Términos.
    fun onClickVerTerminos(view: View) {
        val intent = Intent(this, TerminosActivity::class.java)
        startActivity(intent)
    }

    // Texto "¿Ya tienes cuenta? Ingresa": cierra el Registro y vuelve al Login.
    fun onClickIngresa(view: View) {
        finish()
    }

    // Botón Crear cuenta: valida todo y recién ahí crea la cuenta en Firebase.
    fun onClickCrearCuenta(view: View) {
        val edtNombre = findViewById<EditText>(R.id.edtNombreRegistro)
        val edtCorreo = findViewById<EditText>(R.id.edtCorreoRegistro)
        val edtClave = findViewById<EditText>(R.id.edtClaveRegistro)
        val edtRepetir = findViewById<EditText>(R.id.edtRepetirClaveRegistro)
        val rgUso = findViewById<RadioGroup>(R.id.rgUsoQuiz)
        val chkTerminos = findViewById<CheckBox>(R.id.chkTerminosRegistro)

        val nombre = edtNombre.text.toString().trim()
        val correo = edtCorreo.text.toString().trim()
        val clave = edtClave.text.toString()
        val repetir = edtRepetir.text.toString()

        if (nombre.isEmpty()) {
            edtNombre.error = getString(R.string.err_nombre_vacio)
            edtNombre.requestFocus()
            return
        }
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
        if (clave != repetir) {
            edtRepetir.error = getString(R.string.err_claves_distintas)
            edtRepetir.requestFocus()
            return
        }
        if (!chkTerminos.isChecked) {
            Toast.makeText(this, R.string.err_terminos, Toast.LENGTH_LONG).show()
            return
        }

        // Lee la opción elegida en el RadioGroup.
        val rbElegido = findViewById<RadioButton>(rgUso.checkedRadioButtonId)
        val uso = rbElegido?.text?.toString() ?: ""

        view.isEnabled = false
        auth.createUserWithEmailAndPassword(correo, clave)
            .addOnCompleteListener(this) { tarea ->
                view.isEnabled = true
                if (tarea.isSuccessful) {
                    Toast.makeText(this, getString(R.string.msg_cuenta_creada, nombre, uso), Toast.LENGTH_LONG).show()
                    // Firebase deja la sesión abierta al crear la cuenta: se cierra para que ingrese en el Login.
                    auth.signOut()
                    finish()
                } else if (tarea.exception is FirebaseAuthUserCollisionException) {
                    // El correo ya existe en Firebase.
                    edtCorreo.error = getString(R.string.err_correo_existe)
                    edtCorreo.requestFocus()
                } else {
                    Toast.makeText(this, getString(R.string.msg_registro_error, tarea.exception?.localizedMessage), Toast.LENGTH_LONG).show()
                }
            }
    }
}
