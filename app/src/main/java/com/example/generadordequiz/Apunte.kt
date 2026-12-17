package com.example.generadordequiz

// data class: los datos de un apunte guardado en Firestore.
// id es el ID automático del documento: lo usan el botón +1 (update) y Eliminar (delete).
// vecesRepasado es var porque el botón +1 lo cambia.
data class Apunte(
    val id: String,
    val ramo: String,
    val titulo: String,
    var vecesRepasado: Int
)
