package com.example.noticiasuteq.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Modelo de la tabla public.noticias.
 *
 * - Todos los campos son nullable con valor por defecto: si una columna llega nula,
 *   el decodificador no revienta (mismo criterio que la guía de laboratorio).
 * - `datos_api` (jsonb) se omite a propósito: supabase-kt ignora las claves
 *   desconocidas del JSON, así que no hace falta traerla.
 * - fecha_publicacion es de tipo `date` en Postgres y PostgREST la entrega como
 *   texto "YYYY-MM-DD" (a veces con hora), por eso se modela como String.
 */
@Serializable
data class Noticia(
    val id: Long = 0L,
    val titulo: String? = null,
    val categoria: String? = null,
    @SerialName("fecha_publicacion") val fechaPublicacion: String? = null,
    val url: String? = null,
    val imagen: String? = null
)
