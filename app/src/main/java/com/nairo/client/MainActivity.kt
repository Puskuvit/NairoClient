package com.nairo.client

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    inner class NairoBridge {

        @JavascriptInterface
        fun launchGame(version: String, renderer: String, ram: Int, username: String): String {
            runOnUiThread {
                val baseDir = getExternalFilesDir(null) ?: filesDir
                val sessionFile = File(baseDir, "nairo_session.log")
                sessionFile.appendText("LAUNCH user=$username ver=$version renderer=$renderer ram=${ram}MB\n")

                val intent = Intent(this@MainActivity, GameLaunchActivity::class.java).apply {
                    putExtra("version", version)
                    putExtra("renderer", renderer)
                    putExtra("ram", ram)
                    putExtra("username", username)
                }
                startActivity(intent)
            }
            return "Oturum başlatıldı ($version - $renderer)"
        }

        @JavascriptInterface
        fun stopGame(version: String): String {
            runOnUiThread {
                val baseDir = getExternalFilesDir(null) ?: filesDir
                File(baseDir, "nairo_session.log").appendText("STOP ver=$version\n")
            }
            return "Durduruldu ($version)"
        }

        @JavascriptInterface
        fun downloadContent(
            title: String,
            contentType: String,
            version: String,
            projectIdOrSlug: String
        ): String {
            return try {
                val baseDir = getExternalFilesDir(null) ?: filesDir
                val folderName = when (contentType) {
                    "mod" -> "mods"
                    "modpack" -> "modpacks"
                    "resourcepack" -> "resourcepacks"
                    "shader" -> "shaderpacks"
                    "world" -> "saves"
                    else -> "downloads"
                }
                val targetDir = File(baseDir, "game_instances/$version/$folderName")
                if (!targetDir.exists()) targetDir.mkdirs()

                val safeSlug = projectIdOrSlug.trim()
                var downloadedName = "${title.replace(Regex("[^a-zA-Z0-9._-]"), "_")}.json"
                var fileSaved = false

                if (safeSlug.isNotEmpty() && contentType != "world") {
                    val apiUrl = URL("https://api.modrinth.com/v2/project/$safeSlug/version")
                    val conn = (apiUrl.openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 8000
                        readTimeout = 8000
                        setRequestProperty("User-Agent", "NairoClient-Android/0.9.2")
                    }
                    if (conn.responseCode in 200..299) {
                        val rawJson = conn.inputStream.bufferedReader().use { it.readText() }
                        val fileUrlMatch = Regex("\"url\"\\s*:\\s*\"(https://cdn\\.modrinth\\.com/[^\"]+)\"").find(rawJson)
                        val fileNameMatch = Regex("\"filename\"\\s*:\\s*\"([^\"]+)\"").find(rawJson)
                        if (fileNameMatch != null) {
                            downloadedName = fileNameMatch.groupValues[1]
                        }
                        if (fileUrlMatch != null) {
                            val binConn = (URL(fileUrlMatch.groupValues[1]).openConnection() as HttpURLConnection).apply {
                                requestMethod = "GET"
                                connectTimeout = 10000
                                readTimeout = 15000
                                setRequestProperty("User-Agent", "NairoClient-Android/0.9.2")
                            }
                            if (binConn.responseCode in 200..299) {
                                val outFile = File(targetDir, downloadedName)
                                binConn.inputStream.use { input ->
                                    outFile.outputStream().use { output ->
                                        input.copyTo(output)
                                    }
                                }
                                fileSaved = outFile.exists() && outFile.length() > 0
                            }
                            binConn.disconnect()
                        }
                    }
                    conn.disconnect()
                }

                if (!fileSaved) {
                    val metaFile = File(targetDir, downloadedName)
                    metaFile.writeText(
                        """{"title":"$title","type":"$contentType","version":"$version","slug":"$safeSlug"}"""
                    )
                }

                "OK:${targetDir.absolutePath}/$downloadedName"
            } catch (e: Exception) {
                "ERR:${e.message ?: "İndirme hatası"}"
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webViewLauncher)
        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        settings.cacheMode = WebSettings.LOAD_DEFAULT

        webView.addJavascriptInterface(NairoBridge(), "NairoBridge")

        webView.webChromeClient = object : WebChromeClient() {
            override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                return true
            }
        }

        webView.webViewClient = object : WebViewClient() {}
        webView.loadUrl("file:///android_asset/launcher_ui.html")
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            @Suppress("DEPRECATION")
            super.onBackPressed()
        }
    }
}
