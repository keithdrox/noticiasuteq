package com.example.noticiasuteq.data

import android.content.Context
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import io.github.jan.supabase.exceptions.RestException

/**
 * Manejador de errores de PostgREST, tomado tal cual de la guía práctica
 * (MaterialAlertDialogBuilder + RestException).
 */
object SupabaseErrorHandler {

    fun show(context: Context, e: RestException) {
        MaterialAlertDialogBuilder(context)
            .setTitle(e.error)
            .setMessage(e.description)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }
}
