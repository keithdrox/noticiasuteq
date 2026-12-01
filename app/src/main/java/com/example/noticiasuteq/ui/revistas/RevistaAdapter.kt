package com.example.noticiasuteq.ui.revistas

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.example.noticiasuteq.R
import com.example.noticiasuteq.model.Revista

/**
 * Adaptador PERSONALIZADO para la lista de revistas.
 * Fila horizontal: portada 3:4 a la izquierda, título/año-mes/enlace PDF a la derecha.
 */
class RevistaAdapter(context: Context) : ArrayAdapter<Revista>(context, 0) {

    private val placeholder: ColorDrawable =
        ColorDrawable(ContextCompat.getColor(context, R.color.fondo_placeholder))

    fun actualizar(nuevas: List<Revista>) {
        clear()
        addAll(nuevas)
        notifyDataSetChanged()
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View
        val holder: ViewHolder

        if (convertView == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_revista, parent, false)
            holder = ViewHolder(view)
            view.tag = holder
        } else {
            view = convertView
            holder = convertView.tag as ViewHolder
        }

        val revista = getItem(position) ?: return view

        holder.titulo.text = revista.titulo
            ?.takeIf { it.isNotBlank() }
            ?: context.getString(R.string.revista_titulo_defecto)

        holder.anioMes.text = context.getString(
            R.string.revista_anio_mes,
            revista.anio?.toString() ?: "-",
            revista.mes?.toString() ?: "-"
        )

        val url = revista.url
        holder.enlace.text = url.orEmpty()
        holder.enlace.paintFlags = holder.enlace.paintFlags or Paint.UNDERLINE_TEXT_FLAG
        holder.enlace.setOnClickListener {
            if (!url.isNullOrBlank()) abrirPdf(url)
        }

        val imagen = revista.imagen
        if (imagen.isNullOrBlank()) {
            holder.portada.setImageDrawable(placeholder)
        } else {
            Glide.with(context)
                .load(imagen)
                .placeholder(placeholder)
                .error(placeholder)
                .centerCrop()
                .into(holder.portada)
        }

        return view
    }

    private fun abrirPdf(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, R.string.error_enlace, Toast.LENGTH_SHORT).show()
        }
    }

    private class ViewHolder(view: View) {
        val portada: ImageView = view.findViewById(R.id.imgPortadaRevista)
        val titulo: TextView = view.findViewById(R.id.txtTituloRevista)
        val anioMes: TextView = view.findViewById(R.id.txtAnioMes)
        val enlace: TextView = view.findViewById(R.id.txtEnlaceRevista)
    }
}
