package com.example.generadordequiz

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class NuevoApunteActivity : AppCompatActivity() {

    // Si llega un ID desde el Detalle, el formulario edita ese apunte en vez de crear uno nuevo.
    private var idApunte: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_nuevo_apunte)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Modo editar: cambia el título y rellena los campos con los datos actuales.
        idApunte = intent.getStringExtra("id")
        if (idApunte != null) {
            findViewById<TextView>(R.id.txtTituloNuevoApunte).setText(R.string.titulo_editar_apunte)
            findViewById<EditText>(R.id.edtRamoNuevo).setText(intent.getStringExtra("ramo"))
            findViewById<EditText>(R.id.edtTituloNuevo).setText(intent.getStringExtra("titulo"))
        }
    }

    // Guardar: valida cada campo y recién con datos válidos guarda en Firestore.
    fun onClickGuardar(view: View) {
        val edtRamo = findViewById<EditText>(R.id.edtRamoNuevo)
        val edtTitulo = findViewById<EditText>(R.id.edtTituloNuevo)
        val ramo = edtRamo.text.toString().trim()
        val titulo = edtTitulo.text.toString().trim()

        if (ramo.isEmpty()) {
            edtRamo.error = getString(R.string.err_ramo_vacio)
            edtRamo.requestFocus()
            return
        }
        if (titulo.isEmpty()) {
            edtTitulo.error = getString(R.string.err_titulo_apunte_vacio)
            edtTitulo.requestFocus()
            return
        }

        // Cada cuenta guarda en su propia ruta: usuarios / UID / apuntes / ID automático.
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        val db = FirebaseFirestore.getInstance()
        val apuntes = db.collection("usuarios").document(uid).collection("apuntes")

        // Evita guardar dos veces si se toca rápido mientras Firestore responde.
        view.isEnabled = false

        val id = idApunte
        if (id == null) {
            // Crear: documento nuevo con ID automático y contador en 0.
            val datos = hashMapOf(
                "ramo" to ramo,
                "titulo" to titulo,
                "vecesRepasado" to 0
            )
            apuntes.add(datos)
                .addOnCompleteListener(this) { entregado ->
                    view.isEnabled = true
                    if (entregado.isSuccessful) {
                        // Solo se cierra cuando Firestore confirma el guardado.
                        Toast.makeText(this, R.string.msg_apunte_guardado, Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        // Si falla, el formulario sigue abierto con lo escrito.
                        Toast.makeText(this, getString(R.string.msg_apunte_error, entregado.exception?.message), Toast.LENGTH_LONG).show()
                    }
                }
        } else {
            // Editar: actualiza solo ramo y título; las veces repasado se mantienen.
            apuntes.document(id)
                .update("ramo", ramo, "titulo", titulo)
                .addOnCompleteListener(this) { entregado ->
                    view.isEnabled = true
                    if (entregado.isSuccessful) {
                        Toast.makeText(this, R.string.msg_apunte_actualizado, Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this, getString(R.string.msg_apunte_error, entregado.exception?.message), Toast.LENGTH_LONG).show()
                    }
                }
        }
    }

    // Cancelar: vuelve sin guardar.
    fun onClickCancelar(view: View) {
        finish()
    }
}
