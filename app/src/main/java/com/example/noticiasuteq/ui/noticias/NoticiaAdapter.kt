package com.example.noticiasuteq.ui.noticias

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
import com.example.noticiasuteq.model.Noticia
import java.text.Normalizer

/**
 * Adaptador PERSONALIZADO para la lista de noticias.
 *
 * Extiende ArrayAdapter y aplica el patrón ViewHolder:
 *  - `convertView` reutiliza la vista ya inflada al hacer scroll (evita inflar en cada fila).
 *  - `ViewHolder` guarda las referencias a los TextView/ImageView en el `tag` de la vista,
 *    para no llamar findViewById en cada reutilización.
 *
 * Nota: la guía del laboratorio usaba SimpleAdapter; aquí se pide un adaptador propio.
 */
class NoticiaAdapter(context: Context) : ArrayAdapter<Noticia>(context, 0) {

    private val placeholder: ColorDrawable =
        ColorDrawable(ContextCompat.getColor(context, R.color.fondo_placeholder))

    /** Reemplaza el contenido de la lista y refresca el ListView. */
    fun actualizar(nuevas: List<Noticia>) {
        clear()
        addAll(nuevas)
        notifyDataSetChanged()
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View
        val holder: ViewHolder

        if (convertView == null) {
            // Primera vez para esta fila: inflar y memorizar las referencias
            view = LayoutInflater.from(context).inflate(R.layout.item_noticia, parent, false)
            holder = ViewHolder(view)
            view.tag = holder
        } else {
            // Fila reciclada: reutilizar vista y holder
            view = convertView
            holder = convertView.tag as ViewHolder
        }

        val noticia = getItem(position) ?: return view

        holder.categoria.text = noticia.categoria.orEmpty()
        holder.categoria.setTextColor(
            ContextCompat.getColor(context, colorDeCategoria(noticia.categoria))
        )

        holder.titulo.text = noticia.titulo.orEmpty()
        holder.titulo.maxLines = 3

        holder.fecha.text = context.getString(
            R.string.noticia_publicada,
            fechaCorta(noticia.fechaPublicacion)
        )

        val url = noticia.url
        holder.enlace.text = url.orEmpty()
        holder.enlace.paintFlags = holder.enlace.paintFlags or Paint.UNDERLINE_TEXT_FLAG
        holder.enlace.setOnClickListener {
            if (!url.isNullOrBlank()) abrirEnlace(url)
        }

        // Glide con placeholder/error; si no hay URL se queda el placeholder sin fallar.
        val imagen = noticia.imagen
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

    /** "2026-08-06T00:00:00" -> "2026-08-06" */
    private fun fechaCorta(fecha: String?): String {
        val limpia = fecha?.trim().orEmpty()
        return if (limpia.length > 10) limpia.substring(0, 10) else limpia
    }

    /** Color institucional por categoría (sin tildes ni mayúsculas). */
    private fun colorDeCategoria(categoria: String?): Int {
        val normalizada = Normalizer.normalize(categoria.orEmpty(), Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .trim()
            .lowercase()

        return when {
            normalizada.startsWith("institucional") -> R.color.uteq_green
            normalizada.startsWith("academica") -> R.color.uteq_yellow
            normalizada.startsWith("investigacion") -> R.color.uteq_investigacion
            else -> R.color.uteq_blue
        }
    }

    private fun abrirEnlace(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, R.string.error_enlace, Toast.LENGTH_SHORT).show()
        }
    }

    private class ViewHolder(view: View) {
        val categoria: TextView = view.findViewById(R.id.txtCategoria)
        val titulo: TextView = view.findViewById(R.id.txtTitulo)
        val portada: ImageView = view.findViewById(R.id.imgPortada)
        val fecha: TextView = view.findViewById(R.id.txtFecha)
        val enlace: TextView = view.findViewById(R.id.txtEnlace)
    }
}
