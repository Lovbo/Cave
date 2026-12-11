package com.example.cave2

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.cave2.databinding.FragmentAgregarResenaBinding

class AgregarResenaFragment : Fragment(R.layout.fragment_agregar_resena) {
    private var formulario: FormularioResena? = null

    // PickVisualMedia abre la galería del sistema y devuelve solo la imagen que el usuario elige.
    private val galeria = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) formulario?.importarImagen(uri, viewLifecycleOwner.lifecycleScope)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentAgregarResenaBinding.bind(view)
        val formulario = FormularioResena(binding.formulario)
        this.formulario = formulario
        formulario.seleccionarImagen { galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
        formulario.mostrarImagen(savedInstanceState?.getByteArray(ESTADO_IMAGEN))
        binding.formulario.guardar.setOnClickListener {
            val resena = formulario.leer() ?: return@setOnClickListener
            val guardada = ResenasDataBaseHelper(requireContext()).use { it.guardar(resena) }
            if (guardada) {
                Toast.makeText(requireContext(), R.string.resena_guardada, Toast.LENGTH_SHORT).show()
                (requireActivity() as MainActivity).mostrarResenas()
            } else {
                Toast.makeText(requireContext(), R.string.error_operacion, Toast.LENGTH_SHORT).show()
            }
        }
    }
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putByteArray(ESTADO_IMAGEN, formulario?.imagen)
    }

    override fun onDestroyView() {
        formulario = null
        super.onDestroyView()
    }

    companion object {
        private const val ESTADO_IMAGEN = "imagen_borrador"
    }
}
