package com.example.carros

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.carros.databinding.ActivityAgregarBinding

class ActivityAgregar : AppCompatActivity() {

    private lateinit var binding: ActivityAgregarBinding
    private lateinit var db: CarrosDataBaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityAgregarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = CarrosDataBaseHelper(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.topAppBar.setNavigationOnClickListener {
            finish()
        }

        binding.btnGuardar.setOnClickListener {
            val marca = binding.etMarca.text.toString().trim()
            val modelo = binding.etModelo.text.toString().trim()
            val anio = binding.etAnio.text.toString().trim()
            val descripcion = binding.etDescripcion.text.toString().trim()

            if (marca.isEmpty() || modelo.isEmpty() || anio.isEmpty() || descripcion.isEmpty()) {
                Toast.makeText(this, getString(R.string.txt_campos_vacios), Toast.LENGTH_SHORT).show()
            } else {
                val carro = Carro(0, marca, modelo, anio, descripcion, 1)
                db.guardarCarro(carro)
                Toast.makeText(applicationContext, getString(R.string.txt_carro_guardado), Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
