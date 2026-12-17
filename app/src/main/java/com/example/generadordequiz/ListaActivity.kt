package com.example.generadordequiz

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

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

        // Las filas se ordenan una debajo de otra.
        val rvApuntes = findViewById<RecyclerView>(R.id.rvApuntes)
        rvApuntes.layoutManager = LinearLayoutManager(this)
    }

    // onResume se ejecuta cada vez que la Lista vuelve a verse:
    // así, al volver del formulario o del Detalle, la lista se lee de nuevo.
    override fun onResume() {
        super.onResume()
        cargarApuntes()
    }

    // Lee los apuntes de la cuenta en Firestore, ordenados por título, y arma la lista.
    fun cargarApuntes() {
        mostrarCarga(true)
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        val db = FirebaseFirestore.getInstance()
        db.collection("usuarios").document(uid).collection("apuntes")
            .orderBy("titulo")
            .get()
            .addOnCompleteListener(this) { entregado ->
                mostrarCarga(false)
                if (entregado.isSuccessful) {
                    val apuntes = mutableListOf<Apunte>()
                    for (documento in entregado.result) {
                        val apunte = Apunte(
                            documento.id,
                            documento.getString("ramo") ?: "",
                            documento.getString("titulo") ?: "",
                            (documento.getLong("vecesRepasado") ?: 0L).toInt()
                        )
                        apuntes.add(apunte)
                    }
                    val rvApuntes = findViewById<RecyclerView>(R.id.rvApuntes)
                    rvApuntes.adapter = ApunteAdapter(apuntes)
                } else {
                    Toast.makeText(this, getString(R.string.msg_lista_error, entregado.exception?.message), Toast.LENGTH_LONG).show()
                }
            }
    }

    // Mientras carga: muestra el indicador, oculta la lista y desactiva los botones de la barra,
    // para que no se pueda tocar nada hasta que Firestore responda.
    fun mostrarCarga(cargando: Boolean) {
        val layCargando = findViewById<LinearLayout>(R.id.layCargando)
        val rvApuntes = findViewById<RecyclerView>(R.id.rvApuntes)
        if (cargando) {
            layCargando.visibility = View.VISIBLE
            rvApuntes.visibility = View.INVISIBLE
        } else {
            layCargando.visibility = View.GONE
            rvApuntes.visibility = View.VISIBLE
        }
        val botones = listOf(R.id.btnIA, R.id.btnAgregar, R.id.btnSalir)
        for (id in botones) {
            val boton = findViewById<ImageButton>(id)
            boton.isEnabled = !cargando
            boton.alpha = if (cargando) 0.4f else 1f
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
