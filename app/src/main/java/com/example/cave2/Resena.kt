package com.example.cave2

import androidx.annotation.StringRes

enum class Categoria(@get:StringRes val etiqueta: Int) {
    VIDEOJUEGO(R.string.videojuego),
    ANIME(R.string.anime),
    COMIC(R.string.comic)
}

data class Resena(
    val titulo: String,
    val categoria: Categoria,
    val calificacion: Int,
    val comentario: String,
    val id: Long = 0,
    val imagen: ByteArray? = null
)
