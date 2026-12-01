package com.example.noticiasuteq.ui.videos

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
import com.example.noticiasuteq.model.Video

/**
 * Adaptador PERSONALIZADO para la lista de videos (ArrayAdapter + ViewHolder + convertView).
 * El clic sobre la miniatura y sobre el enlace abren el video en YouTube o, si no
 * está instalado, en el navegador.
 */
class VideoAdapter(context: Context) : ArrayAdapter<Video>(context, 0) {

    private val placeholder: ColorDrawable =
        ColorDrawable(ContextCompat.getColor(context, R.color.fondo_placeholder))

    fun actualizar(nuevos: List<Video>) {
        clear()
        addAll(nuevos)
        notifyDataSetChanged()
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View
        val holder: ViewHolder

        if (convertView == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_video, parent, false)
            holder = ViewHolder(view)
            view.tag = holder
        } else {
            view = convertView
            holder = convertView.tag as ViewHolder
        }

        val video = getItem(position) ?: return view

        holder.titulo.text = video.titulo.orEmpty()

        holder.fecha.text = context.getString(
            R.string.video_publicado,
            fechaCorta(video.fechaPublicacion)
        )

        val url = video.url
        holder.enlace.text = url.orEmpty()
        holder.enlace.paintFlags = holder.enlace.paintFlags or Paint.UNDERLINE_TEXT_FLAG

        // Clic en el enlace y clic en la portada: ambos abren el video
        val click = View.OnClickListener {
            if (!url.isNullOrBlank()) abrirVideo(url)
        }
        holder.enlace.setOnClickListener(click)
        holder.miniatura.setOnClickListener(click)

        val imagen = video.imagen
        if (imagen.isNullOrBlank()) {
            holder.miniatura.setImageDrawable(placeholder)
        } else {
            Glide.with(context)
                .load(imagen)
                .placeholder(placeholder)
                .error(placeholder)
                .centerCrop()
                .into(holder.miniatura)
        }

        return view
    }

    private fun fechaCorta(fecha: String?): String {
        val limpia = fecha?.trim().orEmpty()
        return if (limpia.length > 10) limpia.substring(0, 10) else limpia
    }

    /** YouTube con paquete explícito; si no está instalado, navegador. */
    private fun abrirVideo(url: String) {
        val uri = Uri.parse(url)
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, uri).setPackage(PAQUETE_YOUTUBE)
            )
        } catch (e: ActivityNotFoundException) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
            } catch (e2: ActivityNotFoundException) {
                Toast.makeText(context, R.string.error_enlace, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private class ViewHolder(view: View) {
        val titulo: TextView = view.findViewById(R.id.txtTituloVideo)
        val miniatura: ImageView = view.findViewById(R.id.imgMiniatura)
        val fecha: TextView = view.findViewById(R.id.txtFechaVideo)
        val enlace: TextView = view.findViewById(R.id.txtEnlaceVideo)
    }

    private companion object {
        const val PAQUETE_YOUTUBE = "com.google.android.youtube"
    }
}
