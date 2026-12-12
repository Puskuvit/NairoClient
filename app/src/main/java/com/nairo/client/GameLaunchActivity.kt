package com.nairo.client

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class GameLaunchActivity : AppCompatActivity() {

    private var customizeMode = false
    private var mouseMode = false
    private var lastEventText = "Hazır"
    private var jvmOutputText = ""

    private var version = "1.21.4"
    private var renderer = "Vulkan / Angle"
    private var ram = 3584
    private var username = "NairoPlayer"

    private lateinit var rootLayout: FrameLayout
    private lateinit var cursorView: View
    private lateinit var tvEngineInfo: TextView

    private val customizableButtons = mutableListOf<Button>()

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_launch)

        version = intent.getStringExtra("version") ?: "1.21.4"
        renderer = intent.getStringExtra("renderer") ?: "Vulkan / Angle"
        ram = intent.getIntExtra("ram", 3584)
        username = intent.getStringExtra("username") ?: "NairoPlayer"

        rootLayout = findViewById(R.id.pojavRoot)
        cursorView = findViewById(R.id.virtualCursor)
        tvEngineInfo = findViewById(R.id.tvEngineInfo)

        val btnCogwheel = findViewById<Button>(R.id.btnCogwheel)
        val btnMouseMode = findViewById<Button>(R.id.btnMouseMode)
        val btnLaunchMc = findViewById<Button>(R.id.btnLaunchMc)
        val btnPrepareEnv = findViewById<Button>(R.id.btnPrepareEnv)

        val keyMappings = mapOf(
            R.id.btnDebug to "F3 (DEBUG)",
            R.id.btnChat to "T (CHAT)",
            R.id.btnKeyboa to "KEYBOA",
            R.id.btnTab to "TAB",
            R.id.btn3rd to "F5 (3RD)",
            R.id.btnPri to "SOL TIK (PRI)",
            R.id.btnSec to "SAĞ TIK (SEC)",
            R.id.btnUp to "W (İLERİ)",
            R.id.btnLeft to "A (SOL)",
            R.id.btnCenter to "SPACE (ZIPLA)",
            R.id.btnRight to "D (SAĞ)",
            R.id.btnInv to "E (INV)",
            R.id.btnRightPad to "SHIFT / AKSİYON"
        )

        keyMappings.forEach { (id, label) ->
            val btn = findViewById<Button>(id)
            btn.tag = label
            customizableButtons.add(btn)
            setupButtonBehavior(btn)
        }

        btnCogwheel.setOnClickListener { openCogwheelMenu() }

        btnMouseMode.setOnClickListener {
            mouseMode = !mouseMode
            cursorView.visibility = if (mouseMode) View.VISIBLE else View.GONE
            btnMouseMode.text = if (mouseMode) "MOUSE: ON" else "MOUSE"
            lastEventText = if (mouseMode) "Sanal Mouse aktif" else "Sanal Mouse kapalı"
            refreshInfo()
        }

        btnPrepareEnv.setOnClickListener {
            prepareMinecraftDirs()
        }

        btnLaunchMc.setOnClickListener {
            tryStartMinecraft()
        }

        rootLayout.setOnTouchListener { _, event ->
            if (mouseMode) {
                cursorView.translationX = event.x - (cursorView.width / 2f)
                cursorView.translationY = event.y - (cursorView.height / 2f)
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> lastEventText = "Mouse Sol Tık @ (${event.x.toInt()}, ${event.y.toInt()})"
                    MotionEvent.ACTION_MOVE -> lastEventText = "Mouse Hareket @ (${event.x.toInt()}, ${event.y.toInt()})"
                }
                refreshInfo()
            }
            false
        }

        refreshInfo()
    }

    private fun prepareMinecraftDirs() {
        val extDir = getExternalFilesDir(null) ?: filesDir
        val mcDir = File(extDir, "minecraft")
        val verDir = File(mcDir, "versions/$version")
        val nativesDir = File(mcDir, "natives/$version")
        val modsDir = File(mcDir, "mods")
        verDir.mkdirs()
        nativesDir.mkdirs()
        modsDir.mkdirs()

        val profileFile = File(mcDir, "nairo_profile.json")
        profileFile.writeText(
            """{"username":"$username","version":"$version","renderer":"$renderer","ram":$ram}"""
        )

        lastEventText = "Dizinler oluşturuldu: ${mcDir.absolutePath}"
        refreshInfo()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupButtonBehavior(btn: Button) {
        var dragStartX = 0f
        var dragStartY = 0f
        var originTx = 0f
        var originTy = 0f

        btn.setOnTouchListener { v, event ->
            if (customizeMode) {
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        dragStartX = event.rawX
                        dragStartY = event.rawY
                        originTx = v.translationX
                        originTy = v.translationY
                    }
                    MotionEvent.ACTION_MOVE -> {
                        v.translationX = originTx + (event.rawX - dragStartX)
                        v.translationY = originTy + (event.rawY - dragStartY)
                    }
                    MotionEvent.ACTION_UP -> openButtonCustomizeDialog(v as Button)
                }
                true
            } else {
                false
            }
        }

        btn.setOnClickListener {
            if (!customizeMode) {
                lastEventText = "Tuş: ${btn.tag}"
                refreshInfo()
            }
        }
    }

    private fun openCogwheelMenu() {
        val options = arrayOf(
            if (customizeMode) "Özelleştirme Modunu Kapat" else "Özelleştirme Modunu Aç (Sürükle/Düzenle)",
            "Tüm Tuşları Gizle / Göster",
            "Tuş Konum ve Boyutlarını Sıfırla",
            "Launcher Menüsüne Dön"
        )
        AlertDialog.Builder(this)
            .setTitle("⚙ Pojav Kontrol Ayarları")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        customizeMode = !customizeMode
                        lastEventText = if (customizeMode) "Özelleştirme AÇIK" else "Özelleştirme KAPALI"
                        refreshInfo()
                    }
                    1 -> {
                        val anyVisible = customizableButtons.any { it.visibility == View.VISIBLE }
                        val targetVis = if (anyVisible) View.GONE else View.VISIBLE
                        customizableButtons.forEach { it.visibility = targetVis }
                        lastEventText = if (targetVis == View.GONE) "Tuşlar gizlendi." else "Tuşlar gösterildi."
                        refreshInfo()
                    }
                    2 -> {
                        customizableButtons.forEach { b ->
                            b.translationX = 0f
                            b.translationY = 0f
                            b.scaleX = 1f
                            b.scaleY = 1f
                            b.visibility = View.VISIBLE
                        }
                        lastEventText = "Tüm tuşlar sıfırlandı."
                        refreshInfo()
                    }
                    3 -> finish()
                }
            }
            .show()
    }

    private fun openButtonCustomizeDialog(btn: Button) {
        val actions = arrayOf(
            "Büyüt (+15%)",
            "Küçült (-15%)",
            "Keybind Değiştir (F3 / E / TAB / SOL / SAĞ)",
            "Tuşu Gizle"
        )
        AlertDialog.Builder(this)
            .setTitle("Tuş Düzenle: ${btn.text}")
            .setItems(actions) { _, which ->
                when (which) {
                    0 -> {
                        btn.scaleX = (btn.scaleX * 1.15f).coerceAtMost(2.0f)
                        btn.scaleY = (btn.scaleY * 1.15f).coerceAtMost(2.0f)
                    }
                    1 -> {
                        btn.scaleX = (btn.scaleX * 0.85f).coerceAtLeast(0.5f)
                        btn.scaleY = (btn.scaleY * 0.85f).coerceAtLeast(0.5f)
                    }
                    2 -> {
                        val keyChoices = arrayOf("F3 (DEBUG)", "E (INV)", "TAB", "SOL TIK (PRI)", "SAĞ TIK (SEC)", "F5 (3RD)")
                        AlertDialog.Builder(this)
                            .setTitle("Yeni Keybind Seç")
                            .setItems(keyChoices) { _, kIdx ->
                                val chosen = keyChoices[kIdx]
                                btn.tag = chosen
                                btn.text = chosen.substringBefore(" ")
                                lastEventText = "Keybind -> $chosen"
                                refreshInfo()
                            }
                            .show()
                    }
                    3 -> btn.visibility = View.GONE
                }
            }
            .show()
    }

    private fun findJavaBinary(): File? {
        val ext = getExternalFilesDir(null)
        val candidates = listOf(
            "/data/data/com.termux/files/usr/bin/java",
            "/data/data/com.termux/files/usr/lib/jvm/java-21-openjdk/bin/java",
            "/data/data/com.termux/files/usr/lib/jvm/java-17-openjdk/bin/java",
            File(ext, "jre/bin/java").absolutePath,
            "/sdcard/NairoClient/jre/bin/java"
        )
        return candidates.map { File(it) }.firstOrNull { it.exists() && it.canExecute() }
    }

    private fun tryStartMinecraft() {
        val javaBin = findJavaBinary()
        val extDir = getExternalFilesDir(null) ?: filesDir
        val mcDir = File(extDir, "minecraft")
        val verJar = File(mcDir, "versions/$version/$version.jar")

        if (javaBin == null) {
            lastEventText = "JRE bulunamadı! Termux'ta 'pkg install openjdk-21' kurabilir veya JRE'yi ${File(extDir, "jre/bin/java").absolutePath} yoluna koyabilirsin."
            refreshInfo()
            return
        }

        if (!verJar.exists()) {
            lastEventText = "Sürüm JAR eksik! Önce HAZIRLA'ya bas, sonra ${verJar.absolutePath} konumuna $version client.jar dosyasını koy."
            refreshInfo()
            return
        }

        try {
            val pb = ProcessBuilder(
                javaBin.absolutePath,
                "-Xms512M",
                "-Xmx${ram}M",
                "-Djava.library.path=${File(mcDir, "natives/$version").absolutePath}",
                "-cp",
                verJar.absolutePath,
                "net.minecraft.client.main.Main",
                "--username", username,
                "--version", version,
                "--gameDir", mcDir.absolutePath
            )
            pb.redirectErrorStream(true)
            val proc = pb.start()
            lastEventText = "Minecraft Java süreci başlatıldı ($version - $username)"
            Thread {
                val out = proc.inputStream.bufferedReader().use { it.readText() }.takeLast(600)
                runOnUiThread {
                    jvmOutputText = out.trim()
                    refreshInfo()
                }
            }.start()
        } catch (e: Exception) {
            lastEventText = "JVM Hatası: ${e.message}"
        }
        refreshInfo()
    }

    private fun refreshInfo() {
        val javaBin = findJavaBinary()
        val extDir = getExternalFilesDir(null) ?: filesDir
        val verJar = File(extDir, "minecraft/versions/$version/$version.jar")
        tvEngineInfo.text = buildString {
            appendLine("NAIRO CLIENT • MINECRAFT JAVA BAŞLATICI")
            appendLine("Oyuncu      : $username | Sürüm: $version | RAM: ${ram}MB")
            appendLine("İşleyici    : $renderer")
            appendLine("Java (JRE)  : ${javaBin?.absolutePath ?: "Eksik (JRE gerekli)"}")
            appendLine("Version JAR : ${if (verJar.exists()) "Hazır (${verJar.absolutePath})" else "Eksik (${verJar.absolutePath})"}")
            appendLine("Durum       : $lastEventText")
            if (jvmOutputText.isNotBlank()) {
                appendLine("--- JVM Çıktısı ---")
                appendLine(jvmOutputText)
            }
        }
    }
}
