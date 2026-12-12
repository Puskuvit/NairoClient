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

        val version = intent.getStringExtra("version") ?: "1.21.4"
        val renderer = intent.getStringExtra("renderer") ?: "Vulkan / Angle"
        val ram = intent.getIntExtra("ram", 3584)
        val username = intent.getStringExtra("username") ?: "NairoPlayer"

        tvLaunchInfo.text = "Oyuncu: $username • Sürüm: $version • İşleyici: $renderer • RAM: ${ram}MB"
        tvLaunchLog.text = buildString {
            appendLine("[NairoClient] Oyun başlatma oturumu aktif.")
            appendLine("[NairoClient] Kullanıcı: $username")
            appendLine("[NairoClient] Sürüm: $version | İşleyici: $renderer | RAM: ${ram}MB")
            appendLine("[NairoClient] Başlatıcı köprüsü hazır.")
        }

        btnBackToMenu.setOnClickListener {
            finish()
        }
    }
}
