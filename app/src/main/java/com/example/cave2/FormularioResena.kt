package com.example.cave2

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.view.isVisible
import com.example.cave2.databinding.FormularioResenaBinding
import java.io.ByteArrayOutputStream
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FormularioResena(private val binding: FormularioResenaBinding) {
    private val contexto = binding.root.context

    var imagen: ByteArray? = null
        private set

    init {
        binding.quitarImagen.setOnClickListener { mostrarImagen(null) }
        binding.categoria.adapter = ArrayAdapter(
            contexto, android.R.layout.simple_spinner_item,
            Categoria.entries.map { contexto.getString(it.etiqueta) }
        ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
    }

    fun cargar(titulo: String?, categoria: Categoria, calificacion: Int, comentario: String?) {
        binding.titulo.setText(titulo)
        binding.categoria.setSelection(categoria.ordinal)
        binding.calificacion.rating = calificacion.toFloat()
        binding.comentario.setText(comentario)
    }

    fun seleccionarImagen(alAbrirGaleria: () -> Unit) {
        binding.elegirImagen.setOnClickListener { alAbrirGaleria() }
    }

    fun importarImagen(uri: Uri, scope: CoroutineScope) {
        // Mientras se lee la imagen, evitamos guardar la reseña con la foto anterior por error.
        binding.guardar.isEnabled = false
        binding.elegirImagen.isEnabled = false
        binding.quitarImagen.isEnabled = false
        scope.launch {
            try {
                // El selector entrega un URI temporal. Copiamos la imagen fuera del hilo de la interfaz.
                val bytes = withContext(Dispatchers.IO) {
                    leerImagen(contexto.contentResolver, uri)
                }
                if (bytes != null) {
                    mostrarImagen(bytes)
                } else {
                    Toast.makeText(contexto, R.string.error_imagen, Toast.LENGTH_SHORT).show()
                }
            } finally {
                binding.guardar.isEnabled = true
                binding.elegirImagen.isEnabled = true
                binding.quitarImagen.isEnabled = true
            }
        }
    }

    fun mostrarImagen(bytes: ByteArray?) {
        // Estos bytes son la copia que se verá en la vista previa y se guardará con la reseña.
        imagen = bytes
        binding.imagenPrevia.setImageBitmap(bytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size) })
        binding.imagenPrevia.isVisible = bytes != null
        binding.quitarImagen.isVisible = bytes != null
        binding.elegirImagen.setText(if (bytes == null) R.string.elegir_imagen else R.string.cambiar_imagen)
    }

    fun leer(id: Long = 0): Resena? {
        val nombre = binding.titulo.text.toString().trim()
        val texto = binding.comentario.text.toString().trim()
        val estrellas = binding.calificacion.rating.toInt()

        if (nombre.isEmpty()) {
            binding.titulo.error = contexto.getString(R.string.titulo_requerido)
            binding.titulo.requestFocus()
            return null
        }
        if (texto.isEmpty()) {
            binding.comentario.error = contexto.getString(R.string.comentario_requerido)
            binding.comentario.requestFocus()
            return null
        }
        if (estrellas !in 1..5) {
            Toast.makeText(contexto, R.string.calificacion_requerida, Toast.LENGTH_SHORT).show()
            return null
        }
        val tipo = Categoria.entries.getOrNull(binding.categoria.selectedItemPosition) ?: return null
        return Resena(nombre, tipo, estrellas, texto, id, imagen)
    }
}

private const val LADO_MAXIMO = 640
private const val BYTES_MAXIMOS = 128 * 1024

private fun leerImagen(resolver: ContentResolver, uri: Uri): ByteArray? {
    val bitmap = try {
        if (Build.VERSION.SDK_INT >= 28) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, uri)) { decoder, info, _ ->
                // Reducimos la imagen al decodificarla para evitar cargar la foto original en memoria.
                val lado = maxOf(info.size.width, info.size.height)
                if (lado > LADO_MAXIMO) {
                    val escala = LADO_MAXIMO.toFloat() / lado
                    decoder.setTargetSize(
                        (info.size.width * escala).toInt().coerceAtLeast(1),
                        (info.size.height * escala).toInt().coerceAtLeast(1)
                    )
                }
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            leerConBitmapFactory(resolver, uri)
        }
    } catch (_: IOException) {
        null
    } catch (_: SecurityException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    } ?: return null

    // Limitamos el peso de la imagen que se guarda en SQLite y en el estado del formulario.
    return ByteArrayOutputStream().use { salida ->
        for (calidad in 85 downTo 25 step 15) {
            salida.reset()
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, calidad, salida)) return null
            if (salida.size() <= BYTES_MAXIMOS) return salida.toByteArray()
        }
        null
    }
}

private fun leerConBitmapFactory(resolver: ContentResolver, uri: Uri): Bitmap? {
    // Android 8 todavía no tiene ImageDecoder. Primero se leen las dimensiones y después los píxeles.
    val opciones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }
    if (opciones.outWidth <= 0 || opciones.outHeight <= 0) return null

    opciones.inSampleSize = 1
    val lado = maxOf(opciones.outWidth, opciones.outHeight)
    while (lado / opciones.inSampleSize > LADO_MAXIMO) opciones.inSampleSize *= 2
    opciones.inJustDecodeBounds = false
    return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }
}
