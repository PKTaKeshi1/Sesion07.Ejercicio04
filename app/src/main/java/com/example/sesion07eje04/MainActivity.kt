package com.example.sesion07eje04

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.sesion07eje04.data.AppDatabase
import com.example.sesion07eje04.data.Articulo
import com.example.sesion07eje04.data.ArticuloRepository
import com.example.sesion07eje04.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

// ─────────────────────────────────────────────────────────────────
// EJERCICIO 32 — Activity usando el Repository (no el DAO directo)
// ─────────────────────────────────────────────────────────────────

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var repository: ArticuloRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // La Activity crea el Repository pasándole el DAO
        val dao = AppDatabase.getInstance(this).articuloDao()
        repository = ArticuloRepository(dao)

        binding.btnRegistrar.setOnClickListener { registrar() }
        binding.btnBuscar.setOnClickListener { buscar() }
        binding.btnModificar.setOnClickListener { modificar() }
        binding.btnEliminar.setOnClickListener { eliminar() }

        observarArticulos()
    }

    private fun observarArticulos() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                repository.todosLosArticulos.collect { lista ->
                    binding.tvTotal.text = "Total de artículos: ${lista.size}"
                }
            }
        }
    }

    private fun toast(mensaje: String) =
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()

    private fun limpiarCampos() {
        binding.txtCodigo.setText("")
        binding.txtDescripcion.setText("")
        binding.txtPrecio.setText("")
    }

    private fun registrar() {
        val codigo = binding.txtCodigo.text.toString()
        val descripcion = binding.txtDescripcion.text.toString()
        val precio = binding.txtPrecio.text.toString()
        if (codigo.isEmpty() || descripcion.isEmpty() || precio.isEmpty()) {
            toast("Debe llenar todos los campos"); return
        }
        val articulo = Articulo(codigo.toInt(), descripcion, precio.toDouble())
        lifecycleScope.launch {
            try { repository.insertar(articulo); limpiarCampos(); toast("Registro exitoso") }
            catch (e: Exception) { toast("Error: ${e.message}") }
        }
    }

    private fun buscar() {
        val codigo = binding.txtCodigo.text.toString()
        if (codigo.isEmpty()) { toast("Ingrese el código"); return }
        lifecycleScope.launch {
            val articulo = repository.buscarPorCodigo(codigo.toInt())
            if (articulo != null) {
                binding.txtDescripcion.setText(articulo.descripcion)
                binding.txtPrecio.setText(articulo.precio.toString())
            } else toast("No existe el artículo")
        }
    }

    private fun modificar() {
        val codigo = binding.txtCodigo.text.toString()
        val descripcion = binding.txtDescripcion.text.toString()
        val precio = binding.txtPrecio.text.toString()
        if (codigo.isEmpty() || descripcion.isEmpty() || precio.isEmpty()) {
            toast("Debe llenar todos los campos"); return
        }
        val articulo = Articulo(codigo.toInt(), descripcion, precio.toDouble())
        lifecycleScope.launch {
            val filas = repository.actualizar(articulo)
            if (filas == 1) toast("Artículo modificado") else toast("El artículo no existe")
        }
    }

    private fun eliminar() {
        val codigo = binding.txtCodigo.text.toString()
        if (codigo.isEmpty()) { toast("Ingrese el código"); return }
        lifecycleScope.launch {
            val filas = repository.eliminarPorCodigo(codigo.toInt())
            limpiarCampos()
            if (filas == 1) toast("Artículo eliminado") else toast("El artículo no existe")
        }
    }
}