package com.example.cave2

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.lifecycleScope
import com.example.cave2.databinding.ActivityActualizarResenaBinding

class ActualizarResenaActivity : AppCompatActivity() {
    private lateinit var formulario: FormularioResena

    // En edición usamos el mismo selector y la misma vista previa que en el alta.
    private val galeria = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null && ::formulario.isInitialized) formulario.importarImagen(uri, lifecycleScope)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getLongExtra(EXTRA_ID, 0)
        val categoria = Categoria.entries.firstOrNull { it.name == intent.getStringExtra(EXTRA_CATEGORIA) }
        if (id <= 0 || categoria == null) {
            finish()
            return
        }

        enableEdgeToEdge()
        val binding = ActivityActualizarResenaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val area = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout() or WindowInsetsCompat.Type.ime()
            )
            view.updatePadding(area.left, area.top, area.right, area.bottom)
            WindowInsetsCompat.CONSUMED
        }

        formulario = FormularioResena(binding.formulario)
        formulario.seleccionarImagen { galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
        // Si se giró la pantalla, restauramos la selección del borrador, incluso si se quitó la foto.
        formulario.mostrarImagen(
            if (savedInstanceState == null) intent.getByteArrayExtra(EXTRA_IMAGEN)
            else savedInstanceState.getByteArray(ESTADO_IMAGEN)
        )
        if (savedInstanceState == null) {
            formulario.cargar(
                titulo = intent.getStringExtra(EXTRA_TITULO),
                categoria = categoria,
                calificacion = intent.getIntExtra(EXTRA_CALIFICACION, 1),
                comentario = intent.getStringExtra(EXTRA_COMENTARIO)
            )
        }

        binding.volver.setOnClickListener { finish() }
        binding.formulario.guardar.setOnClickListener {
            val resena = formulario.leer(id) ?: return@setOnClickListener
            val guardada = ResenasDataBaseHelper(this).use { it.guardar(resena) }
            Toast.makeText(
                this,
                if (guardada) R.string.resena_guardada else R.string.error_operacion,
                Toast.LENGTH_SHORT
            ).show()
            if (guardada) finish()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (::formulario.isInitialized) outState.putByteArray(ESTADO_IMAGEN, formulario.imagen)
    }

    companion object {
        private const val ESTADO_IMAGEN = "imagen_borrador"
        private const val EXTRA_IMAGEN = "imagen"
        private const val EXTRA_ID = "id"
        private const val EXTRA_TITULO = "titulo"
        private const val EXTRA_CATEGORIA = "categoria"
        private const val EXTRA_CALIFICACION = "calificacion"
        private const val EXTRA_COMENTARIO = "comentario"

        fun crearIntent(context: Context, resena: Resena): Intent {
            return Intent(context, ActualizarResenaActivity::class.java)
                .putExtra(EXTRA_ID, resena.id)
                .putExtra(EXTRA_TITULO, resena.titulo)
                .putExtra(EXTRA_CATEGORIA, resena.categoria.name)
                .putExtra(EXTRA_CALIFICACION, resena.calificacion)
                .putExtra(EXTRA_COMENTARIO, resena.comentario)
                .putExtra(EXTRA_IMAGEN, resena.imagen)
        }
    }
}
