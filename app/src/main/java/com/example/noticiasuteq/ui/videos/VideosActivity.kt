package com.example.noticiasuteq.ui.videos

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
import com.example.noticiasuteq.model.Video
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * Pantalla 2: últimos 10 videos (resúmenes semanales) ordenados por fecha descendente.
 */
class VideosActivity : AppCompatActivity() {

    private lateinit var adapter: VideoAdapter
    private lateinit var progress: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_videos)

        progress = findViewById(R.id.progressVideos)
        adapter = VideoAdapter(this)
        findViewById<ListView>(R.id.lvVideos).adapter = adapter

        cargarVideos()
    }

    private fun cargarVideos() {
        if (!SupabaseManager.isConfigured) {
            Toast.makeText(this, R.string.error_config, Toast.LENGTH_LONG).show()
            return
        }

        lifecycleScope.launch {
            progress.isVisible = true
            try {
                val videos: List<Video> = SupabaseManager.client
                    .from("videos_youtube")
                    .select {
                        order("fecha_publicacion", Order.DESCENDING)
                        limit(10)
                    }
                    .decodeList<Video>()

                adapter.actualizar(videos)

                if (videos.isEmpty()) {
                    Toast.makeText(this@VideosActivity, R.string.sin_registros, Toast.LENGTH_SHORT).show()
                }
            } catch (e: RestException) {
                SupabaseErrorHandler.show(this@VideosActivity, e)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Toast.makeText(this@VideosActivity, R.string.error_red, Toast.LENGTH_LONG).show()
            } finally {
                progress.isVisible = false
            }
        }
    }
}
