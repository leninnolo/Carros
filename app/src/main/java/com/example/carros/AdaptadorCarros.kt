package com.example.carros

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class AdaptadorCarros(
    private var carros: List<Carro>,
    private val activity: MainActivity
) : RecyclerView.Adapter<AdaptadorCarros.CarroViewHolder>() {

    private val db = CarrosDataBaseHelper(activity)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CarroViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_carro, parent, false)
        return CarroViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: CarroViewHolder,
        position: Int
    ) {
        val carro = carros[position]
        holder.itemMarca.text = carro.marca
        holder.itemModelo.text = carro.modelo
        holder.itemAnio.text = carro.anio
        holder.itemDescripcion.text = carro.descripcion

        val esVisible = carro.visible == 1
        holder.itemOcultar.setImageResource(if (esVisible) R.drawable.ic_visibility_off else R.drawable.ic_visibility)
        holder.itemOcultar.contentDescription = holder.itemView.context.getString(
            if (esVisible) R.string.txt_ocultar else R.string.txt_mostrar
        )

        holder.itemEditar.setOnClickListener {
            val intent = Intent(
                holder.itemView.context,
                ActualizarCarroActivity::class.java
            ).apply {
                putExtra("id_carro", carro.id)
            }
            holder.itemView.context.startActivity(intent)
        }

        holder.itemOcultar.setOnClickListener {
            val nuevoEstado = if (esVisible) 0 else 1
            db.cambiarVisibilidad(carro.id, nuevoEstado)
            activity.cargarCarros()
            val mensaje = if (esVisible) R.string.txt_carro_ocultado else R.string.txt_carro_mostrado
            Toast.makeText(holder.itemView.context, mensaje, Toast.LENGTH_SHORT).show()
        }

        holder.itemEliminar.setOnClickListener {
            MaterialAlertDialogBuilder(holder.itemView.context)
                .setTitle(R.string.txt_confirmar_eliminar)
                .setMessage(R.string.txt_confirmar_eliminar_msg)
                .setNegativeButton(R.string.txt_cancelar, null)
                .setPositiveButton(R.string.txt_eliminar) { _, _ ->
                    db.borrarCarro(carro.id)
                    activity.cargarCarros()
                    Toast.makeText(
                        holder.itemView.context,
                        R.string.txt_carro_eliminado,
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .show()
        }
    }

    override fun getItemCount(): Int {
        return carros.size
    }

    class CarroViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val itemMarca: TextView = itemView.findViewById(R.id.tvMarca)
        val itemModelo: TextView = itemView.findViewById(R.id.tvModelo)
        val itemAnio: TextView = itemView.findViewById(R.id.tvAnio)
        val itemDescripcion: TextView = itemView.findViewById(R.id.tvDescripcion)
        val itemEditar: ImageView = itemView.findViewById(R.id.ivEditar)
        val itemOcultar: ImageView = itemView.findViewById(R.id.ivOcultar)
        val itemEliminar: ImageView = itemView.findViewById(R.id.ivEliminar)
    }

    fun refrescarLista(nuevosCarros: List<Carro>) {
        carros = nuevosCarros
        notifyDataSetChanged()
    }
}
