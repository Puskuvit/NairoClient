package com.nairo.client

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class GameLaunchActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_launch)

        val tvLaunchInfo = findViewById<TextView>(R.id.tvLaunchInfo)
        val tvLaunchLog = findViewById<TextView>(R.id.tvLaunchLog)
        val btnBackToMenu = findViewById<Button>(R.id.btnBackToMenu)

        val source = intent.getStringExtra("source") ?: "NairoClient"
        tvLaunchInfo.text = "Kaynak: $source  •  Oturum Aktif"
        tvLaunchLog.text = buildString {
            appendLine("[NairoClient] Oturum başlatma ekranı açıldı.")
            appendLine("[NairoClient] Arayüz: launcher_menu_ui (Kırmızı Seri)")
            appendLine("[NairoClient] Dizinler ve oturum günlükleri hazır.")
        }

        btnBackToMenu.setOnClickListener {
            finish()
        }
    }
}
