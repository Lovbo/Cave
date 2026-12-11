package com.example.cave2

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.cave2.databinding.ItemResenaBinding

class AdaptadorResenas(
    private val editar: (Resena) -> Unit,
    private val eliminar: (Resena) -> Unit
) : RecyclerView.Adapter<AdaptadorResenas.ResenaViewHolder>() {

    private var resenas = emptyList<Resena>()

    class ResenaViewHolder(val binding: ItemResenaBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResenaViewHolder {
        return ResenaViewHolder(ItemResenaBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount() = resenas.size

    override fun onBindViewHolder(holder: ResenaViewHolder, position: Int) {
        val resena = resenas[position]
        val binding = holder.binding
        val contexto = binding.root.context
        binding.titulo.text = resena.titulo
        binding.categoria.text = contexto.getString(resena.categoria.etiqueta)
        aplicarEstiloCategoria(binding, resena.categoria)
        binding.calificacion.text = contexto.getString(R.string.calificacion_valor, resena.calificacion)
        binding.comentario.text = resena.comentario

        // El RecyclerView reutiliza tarjetas. Si esta reseña no tiene foto, se limpia la imagen anterior.
        val imagen = resena.imagen?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }
        binding.imagen.setImageBitmap(imagen)
        binding.imagen.isVisible = imagen != null
        binding.imagen.contentDescription = contexto.getString(R.string.imagen_de_resena, resena.titulo)
        binding.opciones.contentDescription = contexto.getString(R.string.opciones_resena, resena.titulo)
        binding.opciones.setOnClickListener { vista ->
            PopupMenu(contexto, vista).apply {
                menu.add(R.string.editar).setOnMenuItemClickListener { editar(resena); true }
                menu.add(R.string.eliminar).setOnMenuItemClickListener { eliminar(resena); true }
                show()
            }
        }
    }

    private fun aplicarEstiloCategoria(binding: ItemResenaBinding, categoria: Categoria) {
        val (icono, fondo, texto) = when (categoria) {
            Categoria.VIDEOJUEGO -> Triple(R.drawable.ic_cave_game, R.color.md_theme_primaryContainer, R.color.md_theme_onPrimaryContainer)
            Categoria.ANIME -> Triple(R.drawable.ic_cave_anime, R.color.md_theme_secondaryContainer, R.color.md_theme_onSecondaryContainer)
            Categoria.COMIC -> Triple(R.drawable.ic_cave_comic, R.color.md_theme_tertiaryContainer, R.color.md_theme_onTertiaryContainer)
        }
        val contexto = binding.root.context
        binding.acentoCategoria.setBackgroundResource(fondo)
        binding.categoria.backgroundTintList = ContextCompat.getColorStateList(contexto, fondo)
        binding.categoria.setTextColor(ContextCompat.getColor(contexto, texto))
        val iconoTintado = ContextCompat.getDrawable(contexto, icono)?.mutate()
        iconoTintado?.setTint(ContextCompat.getColor(contexto, texto))
        binding.categoria.setCompoundDrawablesRelativeWithIntrinsicBounds(iconoTintado, null, null, null)
    }

    fun refrescarLista(nuevasResenas: List<Resena>) {
        resenas = nuevasResenas
        notifyDataSetChanged()
    }
}
