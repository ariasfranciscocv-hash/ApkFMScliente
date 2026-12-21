package com.fms.automotive

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class SolicitudModel(
    val folio: String = "",
    val tipo: String = "",
    val cliente: String = "",
    val vehiculo: String = "",
    val fecha: String = "",
    val timestamp: Long = 0L
)

class SolicitudAdapter(
    private var list: List<SolicitudModel>,
    private val onClick: (SolicitudModel) -> Unit
) : RecyclerView.Adapter<SolicitudAdapter.ViewHolder>() {

    fun updateList(newList: List<SolicitudModel>) {
        list = newList
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val viewStatusIndicator: View = view.findViewById(R.id.viewStatusIndicator)
        val textFolio: TextView = view.findViewById(R.id.textFolio)
        val textFecha: TextView = view.findViewById(R.id.textFecha)
        val textCliente: TextView = view.findViewById(R.id.textCliente)
        val textVehiculo: TextView = view.findViewById(R.id.textVehiculo)
        val textTipo: TextView = view.findViewById(R.id.textTipo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_solicitud, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.textFolio.text = item.folio
        holder.textFecha.text = item.fecha
        holder.textCliente.text = item.cliente
        holder.textVehiculo.text = item.vehiculo
        holder.textTipo.text = item.tipo.uppercase()

        if (item.tipo.contains("diagnostico", ignoreCase = true)) {
            holder.viewStatusIndicator.setBackgroundColor(Color.parseColor("#111111"))
        } else {
            holder.viewStatusIndicator.setBackgroundColor(Color.parseColor("#FF6600"))
        }

        holder.itemView.setOnClickListener {
            onClick(item)
        }
    }
}
