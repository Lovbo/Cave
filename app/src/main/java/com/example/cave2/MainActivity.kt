package com.example.cave2

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import com.example.cave2.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val teclado = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.updatePadding(barras.left, barras.top, barras.right, maxOf(barras.bottom, teclado.bottom))
            insets.inset(barras.left, barras.top, barras.right, maxOf(barras.bottom, teclado.bottom))
        }

        binding.bottomNavigation.setOnItemSelectedListener { elemento ->
            cambiarFragment(
                when (elemento.itemId) {
                    R.id.nav_resenas -> ListaResenasFragment()
                    R.id.nav_agregar -> AgregarResenaFragment()
                    R.id.nav_nosotros -> Fragment(R.layout.fragment_nosotros)
                    else -> return@setOnItemSelectedListener false
                }
            )
            true
        }
        binding.bottomNavigation.setOnItemReselectedListener { }
        if (savedInstanceState == null) cambiarFragment(ListaResenasFragment())
    }

    fun mostrarFormulario() {
        binding.bottomNavigation.selectedItemId = R.id.nav_agregar
    }

    fun mostrarResenas() {
        binding.bottomNavigation.selectedItemId = R.id.nav_resenas
    }

    private fun cambiarFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}
