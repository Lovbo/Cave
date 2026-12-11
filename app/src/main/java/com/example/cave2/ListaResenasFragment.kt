package com.example.cave2

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cave2.databinding.FragmentListaResenasBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ListaResenasFragment : Fragment(R.layout.fragment_lista_resenas) {
    private var binding: FragmentListaResenasBinding? = null
    private lateinit var db: ResenasDataBaseHelper
    private lateinit var adaptador: AdaptadorResenas
    private var resenas = emptyList<Resena>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val vistas = FragmentListaResenasBinding.bind(view)
        binding = vistas
        db = ResenasDataBaseHelper(requireContext())
        adaptador = AdaptadorResenas(
            editar = { resena ->
                startActivity(ActualizarResenaActivity.crearIntent(requireContext(), resena))
            },
            eliminar = { resena -> confirmarEliminacion(resena) }
        )
        vistas.recycler.layoutManager = LinearLayoutManager(requireContext())
        vistas.recycler.adapter = adaptador
        vistas.filtroCategoria.adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_item,
            listOf(getString(R.string.todas_categorias)) + Categoria.entries.map { getString(it.etiqueta) }
        ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        // Volvemos a filtrar al cambiar la categoría o al escribir en la búsqueda.
        vistas.filtroCategoria.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                aplicarFiltros()
            }

            override fun onNothingSelected(parent: AdapterView<*>) = Unit
        }
        vistas.buscar.doAfterTextChanged { aplicarFiltros() }
        vistas.agregar.setOnClickListener {
            (requireActivity() as MainActivity).mostrarFormulario()
        }
    }

    override fun onResume() {
        super.onResume()
        cargarResenas()
    }

    private fun cargarResenas() {
        resenas = db.consultarResenas()
        aplicarFiltros()
    }

    private fun aplicarFiltros() {
        val vistas = binding ?: return
        // La posición cero es «Todas las categorías». El resto coincide con el enum al restar uno.
        val categoria = Categoria.entries.getOrNull(vistas.filtroCategoria.selectedItemPosition - 1)
        val titulo = vistas.buscar.text.toString().trim()
        // Partimos siempre de la lista completa. Una reseña pasa si cumple ambos criterios.
        val resultado = resenas.filter { resena ->
            val coincideCategoria = categoria == null || resena.categoria == categoria
            // contains acepta coincidencias parciales y el texto vacío coincide con cualquier título.
            val coincideTitulo = resena.titulo.contains(titulo, ignoreCase = true)
            coincideCategoria && coincideTitulo
        }
        // Solo cambiamos las tarjetas visibles. El filtro no modifica lo guardado en SQLite.
        adaptador.refrescarLista(resultado)
        vistas.vacio.isVisible = resultado.isEmpty()
        vistas.vacio.setText(
            if (titulo.isNotEmpty() || categoria != null) R.string.sin_resultados else R.string.sin_resenas
        )
    }

    private fun confirmarEliminacion(resena: Resena) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.eliminar_resena)
            .setMessage(getString(R.string.confirmar_eliminar, resena.titulo))
            .setNegativeButton(R.string.cancelar, null)
            .setPositiveButton(R.string.eliminar) { _, _ -> actualizarLista(db.eliminar(resena)) }
            .show()
    }

    private fun actualizarLista(exito: Boolean) {
        if (exito) cargarResenas()
        else Toast.makeText(requireContext(), R.string.error_operacion, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        binding?.recycler?.adapter = null
        binding = null
        db.close()
        super.onDestroyView()
    }
}
