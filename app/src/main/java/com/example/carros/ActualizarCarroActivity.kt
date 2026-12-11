package com.example.carros

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.carros.databinding.ActivityActualizarCarroBinding

class ActualizarCarroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityActualizarCarroBinding
    private lateinit var db: CarrosDataBaseHelper
    private var idCarro: Int = -1
    private var visibleActual: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityActualizarCarroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = CarrosDataBaseHelper(this)

        idCarro = intent.getIntExtra("id_carro", -1)
        if (idCarro == -1) {
            finish()
            return
        }

        val carro = db.consultarCarroPorId(idCarro)
        visibleActual = carro.visible
        binding.etMarca.setText(carro.marca)
        binding.etModelo.setText(carro.modelo)
        binding.etAnio.setText(carro.anio)
        binding.etDescripcion.setText(carro.descripcion)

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
                val carroActualizado = Carro(idCarro, marca, modelo, anio, descripcion, visibleActual)
                db.actualizarCarro(carroActualizado)
                Toast.makeText(applicationContext, getString(R.string.txt_carro_actualizado), Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
