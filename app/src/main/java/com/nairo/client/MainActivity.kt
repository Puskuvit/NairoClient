package com.nairo.client

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val grantedCount = results.values.count { it }
        tvStatus.text = "İzin kontrolü tamamlandı ($grantedCount/${results.size} verildi)."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("nairo_prefs", Context.MODE_PRIVATE)
        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etVersion = findViewById<EditText>(R.id.etVersion)
        val etRam = findViewById<EditText>(R.id.etRam)
        val cbFabric = findViewById<CheckBox>(R.id.cbFabric)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnPlay = findViewById<Button>(R.id.btnPlay)
        tvStatus = findViewById(R.id.tvStatus)

        etUsername.setText(prefs.getString("username", ""))
        etVersion.setText(prefs.getString("version", "26.3"))
        etRam.setText(prefs.getInt("ram", 2048).toString())
        cbFabric.isChecked = prefs.getBoolean("fabric", true)

        requestInitialPermissions()

        btnSave.setOnClickListener {
            val user = etUsername.text.toString().trim()
            val ver = etVersion.text.toString().trim().ifEmpty { "26.3" }
            val ram = etRam.text.toString().trim().toIntOrNull() ?: 2048
            val fabric = cbFabric.isChecked

            prefs.edit()
                .putString("username", user)
                .putString("version", ver)
                .putInt("ram", ram)
                .putBoolean("fabric", fabric)
                .apply()

            tvStatus.text = "Kaydedildi -> Kullanıcı: ${user.ifEmpty { "Misafir" }} | Sürüm: $ver | RAM: ${ram}MB | Fabric: $fabric"
        }

        btnPlay.setOnClickListener {
            val user = etUsername.text.toString().trim().ifEmpty { "Misafir" }
            val ver = etVersion.text.toString().trim().ifEmpty { "26.3" }
            val ram = etRam.text.toString().trim().toIntOrNull() ?: 2048

            val launchIntent = packageManager.getLaunchIntentForPackage("net.kdt.pojavlaunch")
            if (launchIntent != null) {
                launchIntent.putExtra("username", user)
                launchIntent.putExtra("version", ver)
                launchIntent.putExtra("ram", ram)
                startActivity(launchIntent)
            } else {
                tvStatus.text = "Oyun motoru bulunamadı ($user, $ver, ${ram}MB). Hedef oyun/web ekranını bağlamamız gerekiyor."
            }
        }
    }

    private fun requestInitialPermissions() {
        val needed = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            needed += Manifest.permission.READ_MEDIA_IMAGES
            needed += Manifest.permission.READ_MEDIA_VIDEO
            needed += Manifest.permission.READ_MEDIA_AUDIO
            needed += Manifest.permission.POST_NOTIFICATIONS
        } else {
            needed += Manifest.permission.READ_EXTERNAL_STORAGE
            needed += Manifest.permission.WRITE_EXTERNAL_STORAGE
        }

        val missing = needed.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            permissionLauncher.launch(missing.toTypedArray())
        }
    }
}
