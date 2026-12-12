package com.nairo.client

import android.Manifest
import android.content.Context
import android.content.Intent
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
    private lateinit var tvSummaryBadge: TextView

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val grantedCount = results.values.count { it }
        tvStatus.text = "İzinler hazır ($grantedCount/${results.size} verildi)."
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
        tvSummaryBadge = findViewById(R.id.tvSummaryBadge)

        val savedUser = prefs.getString("username", "Blitzz_") ?: "Blitzz_"
        val savedVer = prefs.getString("version", "1.21.11") ?: "1.21.11"
        val savedRam = prefs.getInt("ram", 2048)
        val savedFabric = prefs.getBoolean("fabric", true)

        etUsername.setText(savedUser)
        etVersion.setText(savedVer)
        etRam.setText(savedRam.toString())
        cbFabric.isChecked = savedFabric
        updateBadge(savedUser, savedVer, savedRam, savedFabric)

        requestInitialPermissions()

        btnSave.setOnClickListener {
            val user = etUsername.text.toString().trim().ifEmpty { "Blitzz_" }
            val ver = etVersion.text.toString().trim().ifEmpty { "1.21.11" }
            val ram = etRam.text.toString().trim().toIntOrNull() ?: 2048
            val fabric = cbFabric.isChecked

            prefs.edit()
                .putString("username", user)
                .putString("version", ver)
                .putInt("ram", ram)
                .putBoolean("fabric", fabric)
                .apply()

            updateBadge(user, ver, ram, fabric)
            tvStatus.text = "Profil kaydedildi: $user ($ver • ${ram} MB)"
        }

        btnPlay.setOnClickListener {
            val user = etUsername.text.toString().trim().ifEmpty { "Blitzz_" }
            val ver = etVersion.text.toString().trim().ifEmpty { "1.21.11" }
            val ram = etRam.text.toString().trim().toIntOrNull() ?: 2048
            val fabric = cbFabric.isChecked

            prefs.edit()
                .putString("username", user)
                .putString("version", ver)
                .putInt("ram", ram)
                .putBoolean("fabric", fabric)
                .apply()

            val intent = Intent(this, GameLaunchActivity::class.java).apply {
                putExtra("username", user)
                putExtra("version", ver)
                putExtra("ram", ram)
                putExtra("fabric", fabric)
            }
            startActivity(intent)
        }
    }

    private fun updateBadge(user: String, ver: String, ram: Int, fabric: Boolean) {
        val mode = if (fabric) "FABRIC" else "VANILLA"
        tvSummaryBadge.text = "$user  •  $ver  •  ${ram} MB  •  $mode"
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
