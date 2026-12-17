package com.example.generadordequiz

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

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
        val ramo = intent.getStringExtra("ramo") ?: ""
        val vecesRepasado = intent.getIntExtra("vecesRepasado", 0)

        // Los muestra en pantalla.
        findViewById<TextView>(R.id.txtTituloDetalle).text = titulo
        findViewById<TextView>(R.id.txtRamoDetalle).text = getString(R.string.fmt_ramo, ramo)
        findViewById<TextView>(R.id.txtVecesDetalle).text = getString(R.string.fmt_veces_repasado, vecesRepasado)
    }

    // Generar pregunta con IA: abre la pantalla de IA.
    fun onClickJugar(view: View) {
        val intent = Intent(this, IAActivity::class.java)
        startActivity(intent)
    }

    // Editar: abre el formulario con los datos de este apunte.
    // Se cierra el Detalle para que, al guardar, se vuelva a la Lista ya actualizada.
    fun onClickEditar(view: View) {
        val editar = Intent(this, NuevoApunteActivity::class.java)
        editar.putExtra("id", intent.getStringExtra("id"))
        editar.putExtra("ramo", intent.getStringExtra("ramo"))
        editar.putExtra("titulo", titulo)
        startActivity(editar)
        finish()
    }

    // Eliminar: borra el documento de Firestore usando su ID y vuelve a la Lista.
    fun onClickEliminar(view: View) {
        val id = intent.getStringExtra("id")!!
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        // Evita borrar dos veces (y juntar varios Toast) si se toca rápido mientras Firestore responde.
        view.isEnabled = false
        val db = FirebaseFirestore.getInstance()
        db.collection("usuarios").document(uid).collection("apuntes")
            .document(id)
            .delete()
            .addOnCompleteListener(this) { entregado ->
                view.isEnabled = true
                if (entregado.isSuccessful) {
                    Toast.makeText(this, getString(R.string.msg_eliminado, titulo), Toast.LENGTH_LONG).show()
                    finish()
                } else {
                    Toast.makeText(this, getString(R.string.msg_eliminar_error, entregado.exception?.message), Toast.LENGTH_LONG).show()
                }
            }
    }
}
