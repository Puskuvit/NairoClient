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
import kotlin.math.abs

class GameLaunchActivity : AppCompatActivity() {

    private var customizeMode = false
    private var mouseMode = false
    private var gameStarted = false
    private var lastEventText = "Hazır — BAŞLAT ile oyunu aç"
    private var posX = 40f
    private var posY = 40f

    private var version = "1.21.4"
    private var renderer = "Vulkan / Angle"
    private var ram = 3584
    private var username = "NairoPlayer"

    private lateinit var rootLayout: FrameLayout
    private lateinit var cursorView: View
    private lateinit var playerMarker: View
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
        playerMarker = findViewById(R.id.playerMarker)
        tvEngineInfo = findViewById(R.id.tvEngineInfo)

        val btnCogwheel = findViewById<Button>(R.id.btnCogwheel)
        val btnMouseMode = findViewById<Button>(R.id.btnMouseMode)
        val btnLaunchMc = findViewById<Button>(R.id.btnLaunchMc)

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
            R.id.btnSpace to "SPACE (ZIPLA)",
            R.id.btnRight to "D (SAĞ)",
            R.id.btnShift to "SHIFT (EĞİL)",
            R.id.btnInv to "E (INV)",
            R.id.btnRightPad to "AKSİYON"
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

        btnLaunchMc.setOnClickListener {
            startGameSession()
        }

        rootLayout.setOnTouchListener { _, event ->
            if (mouseMode) {
                cursorView.translationX = event.x - (cursorView.width / 2f)
                cursorView.translationY = event.y - (cursorView.height / 2f)
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> lastEventText = "Mouse Tık @ (${event.x.toInt()}, ${event.y.toInt()})"
                    MotionEvent.ACTION_MOVE -> lastEventText = "Mouse @ (${event.x.toInt()}, ${event.y.toInt()})"
                }
                refreshInfo()
            }
            false
        }

        refreshInfo()
    }

    private fun startGameSession() {
        val extDir = getExternalFilesDir(null) ?: filesDir
        val mcDir = File(extDir, "minecraft")
        val verDir = File(mcDir, "versions/$version")
        verDir.mkdirs()
        File(mcDir, "nairo_launch_config.json").writeText(
            """{"username":"$username","version":"$version","renderer":"$renderer","ram":$ram}"""
        )

        gameStarted = true
        lastEventText = "Oyun oturumu açıldı ($version • $renderer • ${ram}MB)."
        refreshInfo()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupButtonBehavior(btn: Button) {
        var dragStartX = 0f
        var dragStartY = 0f
        var originTx = 0f
        var originTy = 0f
        var moved = false

        btn.setOnTouchListener { v, event ->
            if (!customizeMode) return@setOnTouchListener false
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    dragStartX = event.rawX
                    dragStartY = event.rawY
                    originTx = v.translationX
                    originTy = v.translationY
                    moved = false
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - dragStartX
                    val dy = event.rawY - dragStartY
                    if (abs(dx) > 8f || abs(dy) > 8f) moved = true
                    v.translationX = originTx + dx
                    v.translationY = originTy + dy
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        openButtonCustomizeDialog(v as Button)
                    } else {
                        lastEventText = "Tuş taşındı: ${v.text}"
                        refreshInfo()
                    }
                }
            }
            true
        }

        btn.setOnClickListener {
            if (!customizeMode) {
                when (btn.id) {
                    R.id.btnUp -> posY -= 16f
                    R.id.btnLeft -> posX -= 16f
                    R.id.btnRight -> posX += 16f
                    R.id.btnSpace -> posY -= 24f
                    R.id.btnShift -> posY += 12f
                }
                playerMarker.translationX = posX
                playerMarker.translationY = posY
                lastEventText = "Tuş: ${btn.tag}"
                refreshInfo()
            }
        }
    }

    private fun openCogwheelMenu() {
        val options = arrayOf(
            if (customizeMode) "Özelleştirme Modunu Kapat" else "Özelleştirme Modunu Aç (Sürükle / Dokun)",
            "Tuş Konum ve Boyutlarını Sıfırla",
            "Launcher Menüsüne Dön"
        )
        AlertDialog.Builder(this)
            .setTitle("⚙ Kontrol Özelleştirme")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        customizeMode = !customizeMode
                        lastEventText = if (customizeMode) {
                            "Özelleştirme AÇIK: Tuşu sürükle veya düzenlemek için dokun."
                        } else {
                            "Özelleştirme KAPALI."
                        }
                        refreshInfo()
                    }
                    1 -> {
                        customizableButtons.forEach { b ->
                            b.translationX = 0f
                            b.translationY = 0f
                            b.scaleX = 1f
                            b.scaleY = 1f
                            b.visibility = View.VISIBLE
                        }
                        lastEventText = "Tuşlar sıfırlandı."
                        refreshInfo()
                    }
                    2 -> finish()
                }
            }
            .show()
    }

    private fun openButtonCustomizeDialog(btn: Button) {
        val actions = arrayOf(
            "Büyüt (+15%)",
            "Küçült (-15%)",
            "Keybind Değiştir (SPACE / SHIFT / E / F3 / PRI / SEC)",
            "Tuşu Gizle"
        )
        AlertDialog.Builder(this)
            .setTitle("Düzenle: ${btn.text}")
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
                        val keyChoices = arrayOf(
                            "SPACE (ZIPLA)",
                            "SHIFT (EĞİL)",
                            "E (INV)",
                            "F3 (DEBUG)",
                            "SOL TIK (PRI)",
                            "SAĞ TIK (SEC)"
                        )
                        AlertDialog.Builder(this)
                            .setTitle("Keybind Seç")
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

    private fun refreshInfo() {
        tvEngineInfo.text = buildString {
            appendLine("NAIRO CLIENT • ${if (gameStarted) "OYUN OTURUMU AÇIK" else "HAZIR"}")
            appendLine("Oyuncu      : $username | Sürüm: $version | RAM: ${ram}MB")
            appendLine("İşleyici    : $renderer")
            appendLine("Düzenleme   : ${if (customizeMode) "AÇIK (Sürükle/Dokun)" else "KAPALI"}")
            appendLine("Durum       : $lastEventText")
        }
    }
}
