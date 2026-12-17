package com.example.generadordequiz

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

// Adaptador: toma la lista de apuntes leída de Firestore y arma una fila (item_apunte.xml) por cada uno.
class ApunteAdapter(private val apuntes: List<Apunte>) :
    RecyclerView.Adapter<ApunteAdapter.ApunteViewHolder>() {

    // ViewHolder: guarda los componentes de una fila para no buscarlos cada vez.
    class ApunteViewHolder(fila: View) : RecyclerView.ViewHolder(fila) {
        val txtTitulo: TextView = fila.findViewById(R.id.txtTituloFila)
        val txtRamo: TextView = fila.findViewById(R.id.txtRamoFila)
        val txtVeces: TextView = fila.findViewById(R.id.txtVecesFila)
        val btnMasUno: Button = fila.findViewById(R.id.btnMasUnoFila)
    }

    // Crea una fila nueva a partir del XML item_apunte.
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ApunteViewHolder {
        val fila = LayoutInflater.from(parent.context).inflate(R.layout.item_apunte, parent, false)
        return ApunteViewHolder(fila)
    }

    // Cuántas filas tiene la lista.
    override fun getItemCount(): Int = apuntes.size

    // Llena la fila de la posición indicada con los datos de su apunte.
    override fun onBindViewHolder(holder: ApunteViewHolder, position: Int) {
        val apunte = apuntes[position]
        val contexto = holder.itemView.context
        holder.txtTitulo.text = apunte.titulo
        holder.txtRamo.text = apunte.ramo
        holder.txtVeces.text = contexto.getString(R.string.fmt_veces_repasado, apunte.vecesRepasado)

        // Botón +1: cambia el número en pantalla y lo guarda en Firestore con update.
        holder.btnMasUno.setOnClickListener {
            apunte.vecesRepasado = apunte.vecesRepasado + 1
            holder.txtVeces.text = contexto.getString(R.string.fmt_veces_repasado, apunte.vecesRepasado)

            val uid = FirebaseAuth.getInstance().currentUser!!.uid
            val db = FirebaseFirestore.getInstance()
            db.collection("usuarios").document(uid).collection("apuntes")
                .document(apunte.id)
                .update("vecesRepasado", apunte.vecesRepasado)
        }

        // Tocar la fila: abre el Detalle y le envía el id y los datos de este apunte.
        holder.itemView.setOnClickListener {
            val intent = Intent(contexto, DetalleActivity::class.java)
            intent.putExtra("id", apunte.id)
            intent.putExtra("titulo", apunte.titulo)
            intent.putExtra("ramo", apunte.ramo)
            intent.putExtra("vecesRepasado", apunte.vecesRepasado)
            contexto.startActivity(intent)
        }
    }
}
