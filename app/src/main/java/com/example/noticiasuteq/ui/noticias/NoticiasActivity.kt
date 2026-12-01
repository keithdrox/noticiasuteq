package com.example.noticiasuteq.ui.noticias

import android.os.Bundle
import android.view.View
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.noticiasuteq.R
import com.example.noticiasuteq.data.SupabaseErrorHandler
import com.example.noticiasuteq.data.SupabaseManager
import com.example.noticiasuteq.model.Noticia
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * Pantalla 1: últimas 10 noticias ordenadas por fecha de publicación descendente.
 */
class NoticiasActivity : AppCompatActivity() {

    private lateinit var adapter: NoticiaAdapter
    private lateinit var progress: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_noticias)

        progress = findViewById(R.id.progressNoticias)
        adapter = NoticiaAdapter(this)
        findViewById<ListView>(R.id.lvNoticias).adapter = adapter

        cargarNoticias()
    }

    private fun cargarNoticias() {
        if (!SupabaseManager.isConfigured) {
            Toast.makeText(this, R.string.error_config, Toast.LENGTH_LONG).show()
            return
        }

        lifecycleScope.launch {
            progress.isVisible = true
            try {
                val noticias: List<Noticia> = SupabaseManager.client
                    .from("noticias")
                    .select {
                        order("fecha_publicacion", Order.DESCENDING)
                        limit(10)
                    }
                    .decodeList<Noticia>()

                adapter.actualizar(noticias)

                if (noticias.isEmpty()) {
                    Toast.makeText(this@NoticiasActivity, R.string.sin_registros, Toast.LENGTH_SHORT).show()
                }
            } catch (e: RestException) {
                // Error devuelto por PostgREST (permisos, SQL, etc.)
                SupabaseErrorHandler.show(this@NoticiasActivity, e)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Errores de red / timeout / DNS
                Toast.makeText(this@NoticiasActivity, R.string.error_red, Toast.LENGTH_LONG).show()
            } finally {
                progress.isVisible = false
            }
        }
    }
}
