package com.example.noticiasuteq.data

import com.example.noticiasuteq.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.serializer.KotlinXSerializer
import kotlinx.serialization.json.Json

/**
 * Cliente único de Supabase (patrón del objeto singleton, igual que en la guía de laboratorio).
 *
 * La URL y la clave publicable NO están escritas aquí: se inyectan desde local.properties
 * en tiempo de compilación mediante `buildConfigField` (ver app/build.gradle.kts).
 *
 * `client` es `lazy` para que un error de configuración no tumbe la app al arrancar: las
 * pantallas consultan [isConfigured] antes de usarlo.
 */
object SupabaseManager {

    private val supabaseUrl: String = BuildConfig.SUPABASE_URL
    private val supabaseKey: String = BuildConfig.SUPABASE_ANON_KEY

    /** true cuando local.properties tiene URL y clave publicable. */
    val isConfigured: Boolean
        get() = supabaseUrl.isNotBlank() && supabaseKey.isNotBlank()

    val client: SupabaseClient by lazy {
        check(isConfigured) {
            "Configura SUPABASE_URL y SUPABASE_ANON_KEY en local.properties"
        }
        createSupabaseClient(
            supabaseUrl = supabaseUrl,
            supabaseKey = supabaseKey
        ) {
            // Las tablas traen columnas que no usamos (datos_api): ignorar claves desconocidas.
            defaultSerializer = KotlinXSerializer(
                Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                }
            )
            install(Postgrest)
        }
    }
}
