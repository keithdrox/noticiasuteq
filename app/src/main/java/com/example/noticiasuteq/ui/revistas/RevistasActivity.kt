package com.example.noticiasuteq.ui.revistas

import android.os.Bundle
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.noticiasuteq.R
import com.example.noticiasuteq.data.SupabaseErrorHandler
import com.example.noticiasuteq.data.SupabaseManager
import com.example.noticiasuteq.model.Revista
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * Pantalla 3: últimas 10 ediciones de la revista, ordenadas por año y mes descendente.
 */
class RevistasActivity : AppCompatActivity() {

    private lateinit var adapter: RevistaAdapter
    private lateinit var progress: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_revistas)

        progress = findViewById(R.id.progressRevistas)
        adapter = RevistaAdapter(this)
        findViewById<ListView>(R.id.lvRevistas).adapter = adapter

        cargarRevistas()
    }

    private fun cargarRevistas() {
        if (!SupabaseManager.isConfigured) {
            Toast.makeText(this, R.string.error_config, Toast.LENGTH_LONG).show()
            return
        }

        lifecycleScope.launch {
            progress.isVisible = true
            try {
                val revistas: List<Revista> = SupabaseManager.client
                    .from("revistas")
                    .select {
                        order("anio", Order.DESCENDING)
                        order("mes", Order.DESCENDING)
                        limit(10)
                    }
                    .decodeList<Revista>()

                adapter.actualizar(revistas)

                if (revistas.isEmpty()) {
                    Toast.makeText(this@RevistasActivity, R.string.sin_registros, Toast.LENGTH_SHORT).show()
                }
            } catch (e: RestException) {
                SupabaseErrorHandler.show(this@RevistasActivity, e)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Toast.makeText(this@RevistasActivity, R.string.error_red, Toast.LENGTH_LONG).show()
            } finally {
                progress.isVisible = false
            }
        }
    }
}
