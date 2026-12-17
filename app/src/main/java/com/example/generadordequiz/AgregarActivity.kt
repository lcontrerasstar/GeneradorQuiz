package com.example.generadordequiz

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class AgregarActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_agregar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // Agregar apunte: abre el formulario que guarda en Firestore.
    fun onClickNuevoApunte(view: View) {
        val intent = Intent(this, NuevoApunteActivity::class.java)
        startActivity(intent)
    }

    // Cancelar: vuelve a la Lista.
    fun onClickCancelar(view: View) {
        finish()
    }

    // Guardar: valida el título y muestra lo escrito con la categoría del Spinner.
    fun onClickGuardar(view: View) {
        val edtTitulo = findViewById<EditText>(R.id.edtTituloQuiz)
        val spnCategoria = findViewById<Spinner>(R.id.spnCategoria)
        val titulo = edtTitulo.text.toString().trim()

        if (titulo.isEmpty()) {
            edtTitulo.error = getString(R.string.err_titulo_vacio)
            edtTitulo.requestFocus()
            return
        }

        val categoria = spnCategoria.selectedItem.toString()
        Toast.makeText(this, getString(R.string.msg_quiz_guardado, titulo, categoria), Toast.LENGTH_LONG).show()
        finish()
    }
}
