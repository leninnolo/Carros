package com.example.carros

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.carros.databinding.ActivityMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: CarrosDataBaseHelper
    private lateinit var adaptadorCarros: AdaptadorCarros
    private var mostrandoOcultos = false
    private var filtroActual = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.topAppBar)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            binding.fbAgregar.translationY = -systemBars.bottom.toFloat()
            insets
        }

        db = CarrosDataBaseHelper(this)
        adaptadorCarros = AdaptadorCarros(emptyList(), this)
        binding.rvCarros.layoutManager = LinearLayoutManager(this)
        binding.rvCarros.adapter = adaptadorCarros

        binding.fbAgregar.setOnClickListener {
            startActivity(Intent(this, ActivityAgregar::class.java))
        }

        mostrarDialogoBienvenidaSiCorresponde()
    }

    override fun onResume() {
        super.onResume()
        cargarCarros()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        val searchItem = menu.findItem(R.id.action_buscar)
        val searchView = searchItem.actionView as SearchView
        searchView.queryHint = getString(R.string.txt_filtro_marca)
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                filtroActual = newText.orEmpty()
                cargarCarros()
                return true
            }
        })
        searchItem.setOnActionExpandListener(object : MenuItem.OnActionExpandListener {
            override fun onMenuItemActionExpand(item: MenuItem): Boolean = true
            override fun onMenuItemActionCollapse(item: MenuItem): Boolean {
                filtroActual = ""
                cargarCarros()
                return true
            }
        })
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        val itemOcultos = menu.findItem(R.id.action_ocultos)
        itemOcultos?.title = if (mostrandoOcultos) {
            getString(R.string.txt_ver_activos)
        } else {
            getString(R.string.txt_ver_ocultos)
        }
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_ocultos -> {
                mostrandoOcultos = !mostrandoOcultos
                binding.tvSubtitulo.text = if (mostrandoOcultos) {
                    getString(R.string.txt_ver_ocultos)
                } else {
                    getString(R.string.txt_inicio)
                }
                invalidateOptionsMenu()
                cargarCarros()
                true
            }
            R.id.action_nosotros -> {
                startActivity(Intent(this, NosotrosActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    fun cargarCarros() {
        val lista = db.consultarCarros(soloVisibles = !mostrandoOcultos, filtro = filtroActual)
        adaptadorCarros.refrescarLista(lista)
        val sinDatos = lista.isEmpty()
        binding.tvVacio.visibility = if (sinDatos) View.VISIBLE else View.GONE
        binding.rvCarros.visibility = if (sinDatos) View.GONE else View.VISIBLE
        binding.tvVacio.text = if (filtroActual.isNotBlank()) {
            getString(R.string.txt_sin_resultados)
        } else {
            getString(R.string.txt_lista_vacia)
        }
    }

    private fun mostrarDialogoBienvenidaSiCorresponde() {
        val prefs = getSharedPreferences("carros_prefs", MODE_PRIVATE)
        val yaMostrado = prefs.getBoolean("bienvenida_mostrada", false)
        if (!yaMostrado) {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.txt_dialogo_info_titulo)
                .setMessage(R.string.txt_dialogo_info_msg)
                .setPositiveButton(R.string.txt_aceptar, null)
                .show()
            prefs.edit().putBoolean("bienvenida_mostrada", true).apply()
        }
    }
}
