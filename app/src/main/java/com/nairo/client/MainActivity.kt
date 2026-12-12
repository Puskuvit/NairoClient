package com.nairo.client

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("nairo_prefs", Context.MODE_PRIVATE)
        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etVersion = findViewById<EditText>(R.id.etVersion)
        val etRam = findViewById<EditText>(R.id.etRam)
        val cbFabric = findViewById<CheckBox>(R.id.cbFabric)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnTest = findViewById<Button>(R.id.btnTest)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)

        etUsername.setText(prefs.getString("username", ""))
        etVersion.setText(prefs.getString("version", "26.3"))
        etRam.setText(prefs.getInt("ram", 2048).toString())
        cbFabric.isChecked = prefs.getBoolean("fabric", true)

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

            tvStatus.text = "Kaydedildi -> Kullanıcı: ${user.ifEmpty { "(boş)" }} | Sürüm: $ver | RAM: ${ram}MB | Fabric: $fabric"
        }

        btnTest.setOnClickListener {
            val user = etUsername.text.toString().trim()
            val ver = etVersion.text.toString().trim().ifEmpty { "26.3" }
            val ram = etRam.text.toString().trim().toIntOrNull() ?: 2048
            tvStatus.text = "Test başarılı: Nairo Client arayüzü çalışıyor (${user.ifEmpty { "Misafir" }}, $ver, ${ram}MB)."
        }
    }
}
