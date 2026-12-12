package com.nairo.client

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.max
import kotlin.math.min

class GameLaunchActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private var isRunning = true
    private var stepSpeed = 18f
    private var tokenSizePx = 68f
    private var posX = 80f
    private var posY = 80f
    private var dx = 0f
    private var dy = 0f
    private var actionCount = 0
    private var worldLabel = "Aktif Dünya"

    private lateinit var gameStage: FrameLayout
    private lateinit var playerToken: android.view.View
    private lateinit var tvStageHud: TextView

    private val gameLoop = object : Runnable {
        override fun run() {
            if (isRunning) {
                val maxX = max(0f, gameStage.width - tokenSizePx)
                val maxY = max(0f, gameStage.height - tokenSizePx)
                posX = min(maxX, max(0f, posX + dx))
                posY = min(maxY, max(0f, posY + dy))
                playerToken.translationX = posX
                playerToken.translationY = posY
                updateHud()
            }
            handler.postDelayed(this, 30L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_launch)

        val version = intent.getStringExtra("version") ?: "1.21.4"
        val renderer = intent.getStringExtra("renderer") ?: "Vulkan / Angle"
        val ram = intent.getIntExtra("ram", 3584)
        val username = intent.getStringExtra("username") ?: "NairoPlayer"

        val tvLaunchInfo = findViewById<TextView>(R.id.tvLaunchInfo)
        val btnPauseResume = findViewById<Button>(R.id.btnPauseResume)
        val btnBackToMenu = findViewById<Button>(R.id.btnBackToMenu)
        val etWorldLabel = findViewById<EditText>(R.id.etWorldLabel)
        val seekSpeed = findViewById<SeekBar>(R.id.seekSpeed)
        val tvSpeedLabel = findViewById<TextView>(R.id.tvSpeedLabel)
        val seekScale = findViewById<SeekBar>(R.id.seekScale)
        val tvScaleLabel = findViewById<TextView>(R.id.tvScaleLabel)

        gameStage = findViewById(R.id.gameStage)
        playerToken = findViewById(R.id.playerToken)
        tvStageHud = findViewById(R.id.tvStageHud)

        tvLaunchInfo.text = "$username • $version • $renderer • ${ram}MB"
        etWorldLabel.setText(worldLabel)

        btnPauseResume.setOnClickListener {
            isRunning = !isRunning
            btnPauseResume.text = if (isRunning) "Duraklat" else "Devam"
            updateHud()
        }

        btnBackToMenu.setOnClickListener {
            isRunning = false
            finish()
        }

        findViewById<Button>(R.id.btnLeft).setOnClickListener {
            dx = -stepSpeed
            dy = 0f
            posX = max(0f, posX - stepSpeed)
            playerToken.translationX = posX
        }
        findViewById<Button>(R.id.btnRight).setOnClickListener {
            dx = stepSpeed
            dy = 0f
            val maxX = max(0f, gameStage.width - tokenSizePx)
            posX = min(maxX, posX + stepSpeed)
            playerToken.translationX = posX
        }
        findViewById<Button>(R.id.btnUp).setOnClickListener {
            dy = -stepSpeed
            dx = 0f
            posY = max(0f, posY - stepSpeed)
            playerToken.translationY = posY
        }
        findViewById<Button>(R.id.btnDown).setOnClickListener {
            dy = stepSpeed
            dx = 0f
            val maxY = max(0f, gameStage.height - tokenSizePx)
            posY = min(maxY, posY + stepSpeed)
            playerToken.translationY = posY
        }
        findViewById<Button>(R.id.btnAction).setOnClickListener {
            actionCount += 1
            dx = 0f
            dy = 0f
            playerToken.animate().scaleX(1.22f).scaleY(1.22f).setDuration(90).withEndAction {
                playerToken.animate().scaleX(1f).scaleY(1f).setDuration(90).start()
            }.start()
            updateHud()
        }

        etWorldLabel.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                worldLabel = s?.toString()?.ifBlank { "Aktif Dünya" } ?: "Aktif Dünya"
                updateHud()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        seekSpeed.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                stepSpeed = max(4f, progress.toFloat())
                tvSpeedLabel.text = "Hız: ${stepSpeed.toInt()}"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        seekScale.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val dp = 24 + progress
                tokenSizePx = dp * resources.displayMetrics.density
                val lp = playerToken.layoutParams
                lp.width = tokenSizePx.toInt()
                lp.height = tokenSizePx.toInt()
                playerToken.layoutParams = lp
                tvScaleLabel.text = "Boyut: ${dp}dp"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        findViewById<Button>(R.id.btnColorRed).setOnClickListener {
            playerToken.setBackgroundColor(Color.parseColor("#EF4444"))
        }
        findViewById<Button>(R.id.btnColorGold).setOnClickListener {
            playerToken.setBackgroundColor(Color.parseColor("#F59E0B"))
        }
        findViewById<Button>(R.id.btnColorCyan).setOnClickListener {
            playerToken.setBackgroundColor(Color.parseColor("#0EA5E9"))
        }
        findViewById<Button>(R.id.btnResetGame).setOnClickListener {
            dx = 0f
            dy = 0f
            posX = max(0f, (gameStage.width - tokenSizePx) / 2f)
            posY = max(0f, (gameStage.height - tokenSizePx) / 2f)
            playerToken.translationX = posX
            playerToken.translationY = posY
            updateHud()
        }

        gameStage.post {
            posX = max(0f, (gameStage.width - tokenSizePx) / 2f)
            posY = max(0f, (gameStage.height - tokenSizePx) / 2f)
            playerToken.translationX = posX
            playerToken.translationY = posY
            updateHud()
        }
    }

    private fun updateHud() {
        val stateText = if (isRunning) "ÇALIŞIYOR" else "DURAKLADI"
        tvStageHud.text = "$worldLabel • $stateText • Hamle: $actionCount"
    }

    override fun onResume() {
        super.onResume()
        isRunning = true
        handler.post(gameLoop)
    }

    override fun onPause() {
        super.onPause()
        isRunning = false
        handler.removeCallbacks(gameLoop)
    }
}
