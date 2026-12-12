package com.nairo.client

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class GameLaunchActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_launch)

        val user = intent.getStringExtra("username") ?: "Blitzz_"
        val ver = intent.getStringExtra("version") ?: "1.21.11"
        val ram = intent.getIntExtra("ram", 2048)
        val fabric = intent.getBooleanExtra("fabric", true)

        val tvInfo = findViewById<TextView>(R.id.tvLaunchInfo)
        val tvLog = findViewById<TextView>(R.id.tvLaunchLog)
        val btnBack = findViewById<Button>(R.id.btnBackToMenu)

        tvInfo.text = "Oyuncu: $user  •  Sürüm: $ver  •  RAM: ${ram} MB  •  Fabric: ${if (fabric) "Açık" else "Kapalı"}"

        val steps = listOf(
            "[+] Nairo Client profili yüklendi ($user)",
            "[+] Sürüm hazırlandı: $ver ${if (fabric) "+ Fabric" else "(Vanilla)"}",
            "[+] Ayrılan bellek: ${ram} MB",
            "[✓] Oyun oturumu aktif."
        )

        val sb = StringBuilder()
        steps.forEachIndexed { index, line ->
            handler.postDelayed({
                sb.append(line).append("\n")
                tvLog.text = sb.toString()
            }, index * 300L)
        }

        btnBack.setOnClickListener {
            finish()
        }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
