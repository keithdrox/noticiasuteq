package com.example.noticiasuteq.model

import kotlinx.serialization.Serializable

/**
 * Modelo de la tabla public.revistas.
 *
 * anio y mes son `integer` en Postgres (mes tiene CHECK 1..12), por eso se
 * modelan como Int? con valor por defecto null.
 */
@Serializable
data class Revista(
    val id: Long = 0L,
    val titulo: String? = null,
    val anio: Int? = null,
    val mes: Int? = null,
    val url: String? = null,
    val imagen: String? = null
)
