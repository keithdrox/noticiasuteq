package com.example.noticiasuteq.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Modelo de la tabla public.videos_youtube.
 *
 * fecha_publicacion es `date` en Postgres; PostgREST la entrega como texto
 * "YYYY-MM-DD" (con algún registro raro tipo "0026-11-17", por eso es String
 * y no LocalDate: así la app nunca falla al decodificar).
 */
@Serializable
data class Video(
    val id: Long = 0L,
    val titulo: String? = null,
    @SerialName("fecha_publicacion") val fechaPublicacion: String? = null,
    val url: String? = null,
    val imagen: String? = null
)
