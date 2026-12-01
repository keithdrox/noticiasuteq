package com.example.noticiasuteq

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.noticiasuteq.ui.noticias.NoticiasActivity
import com.example.noticiasuteq.ui.revistas.RevistasActivity
import com.example.noticiasuteq.ui.videos.VideosActivity
import com.google.android.material.button.MaterialButton

/**
 * Menú principal: tres botones Material que abren cada pantalla.
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<MaterialButton>(R.id.btnNoticias).setOnClickListener {
            startActivity(Intent(this, NoticiasActivity::class.java))
        }

        findViewById<MaterialButton>(R.id.btnVideos).setOnClickListener {
            startActivity(Intent(this, VideosActivity::class.java))
        }

        findViewById<MaterialButton>(R.id.btnRevistas).setOnClickListener {
            startActivity(Intent(this, RevistasActivity::class.java))
        }
    }
}
