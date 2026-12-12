package com.gp5drive.ui

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val orange = Color.rgb(255, 119, 0)
    private val white = Color.WHITE
    private val muted = Color.rgb(165, 165, 165)
    private lateinit var clock: TextView
    private lateinit var date: TextView
    private var night = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        buildDashboard()
        updateClock()
        window.decorView.post(object : Runnable {
            override fun run() {
                updateClock()
                window.decorView.postDelayed(this, 30_000)
            }
        })
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun label(text: String, size: Float, color: Int, bold: Boolean = false): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(Typeface.DEFAULT, Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
        }
    }

    private fun panel(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14), dp(10), dp(14), dp(10))
        background = android.graphics.drawable.GradientDrawable().apply {
            setColor(Color.rgb(17, 17, 19))
            setStroke(dp(2), orange)
            cornerRadius = dp(18).toFloat()
        }
    }

    private fun buildDashboard() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setBackgroundColor(Color.rgb(5, 5, 7))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(label("⌂   GP5 DRIVE UI", 19f, white, true),
            LinearLayout.LayoutParams(0, dp(48), 1f))
        clock = label("", 27f, white, true)
        header.addView(clock)
        date = label("", 12f, muted)
        header.addView(date.apply { setPadding(dp(12), 0, dp(8), 0) })
        val nightBtn = Button(this).apply {
            text = "☾ NIGHT"
            setTextColor(orange)
            setOnClickListener {
                night = !night
                text = if (night) "☾ NIGHT" else "☀ DAY"
                page.setBackgroundColor(if (night) Color.rgb(5,5,7) else Color.rgb(35,35,38))
            }
        }
        header.addView(nightBtn, LinearLayout.LayoutParams(dp(100), dp(42)))
        page.addView(header)
        page.addView(divider())

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(8), 0, dp(8))
        }

        val speed = panel()
        speed.addView(label("SPEED", 14f, muted, true))
        val speedValue = label("60", 54f, white, true).apply { gravity = Gravity.CENTER }
        speed.addView(speedValue, LinearLayout.LayoutParams(-1, 0, 1f))
        speed.addView(label("KM/H     •     DEMO DISPLAY", 11f, orange).apply { gravity = Gravity.CENTER })
        speed.addView(divider())
        speed.addView(label("TRIP       0.9 km       DRIVE   1 min", 12f, white))
        content.addView(speed, LinearLayout.LayoutParams(0, 0, 1.05f).apply {
            height = 0
            weight = 1.05f
            marginEnd = dp(8)
        })

        val center = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        val music = panel()
        music.addView(label("♫   MUSIC", 16f, orange, true))
        music.addView(label("Open your music player", 18f, white, true))
        music.addView(label("Use the button below to launch music", 11f, muted))
        val musicButtons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        musicButtons.addView(actionButton("PREVIOUS") { launchMusic() }, LinearLayout.LayoutParams(0, dp(42), 1f))
        musicButtons.addView(actionButton("PLAY / PAUSE") { launchMusic() }, LinearLayout.LayoutParams(0, dp(42), 1f))
        musicButtons.addView(actionButton("NEXT") { launchMusic() }, LinearLayout.LayoutParams(0, dp(42), 1f))
        music.addView(musicButtons)
        center.addView(music)

        val car = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(0, dp(6), 0, dp(4))
        }
        car.addView(label("HONDA", 22f, white, true).apply { gravity = Gravity.CENTER })
        car.addView(label("FIT   GP5", 38f, orange, true).apply { gravity = Gravity.CENTER })
        car.addView(label("DRIVE YOUR STYLE", 12f, muted).apply { gravity = Gravity.CENTER })
        center.addView(car, LinearLayout.LayoutParams(-1, 0, 1f))
        content.addView(center, LinearLayout.LayoutParams(0, -1, 1.55f).apply {
            marginEnd = dp(8)
        })

        val nav = panel()
        nav.addView(label("NEXT TURN", 14f, orange, true))
        nav.addView(label("➜   NAVIGATION", 22f, white, true))
        nav.addView(label("Open your navigation app", 11f, muted))
        nav.addView(actionButton("OPEN MAPS") { launchMaps() })
        content.addView(nav, LinearLayout.LayoutParams(0, -1, 1f))
        page.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.rgb(16,16,18)); setStroke(dp(1), orange); cornerRadius = dp(16).toFloat()
            }
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }
        val items = listOf(
            "⌖\nNAV" to { launchMaps() },
            "♫\nMUSIC" to { launchMusic() },
            "▣\nVIDEO" to { launchByIntent(Intent("android.intent.action.VIEW")) },
            "☎\nPHONE" to { launchPhone() },
            "◉\nRADIO" to { toast("Open the factory Radio app from the player.") },
            "◎\nBT" to { openBluetooth() },
            "⚙\nSETTINGS" to { launchSettings() },
            "▦\nAPPS" to { showApps() }
        )
        items.forEachIndexed { index, item ->
            val b = Button(this).apply {
                text = item.first
                textSize = 12f
                isAllCaps = false
                setTextColor(if (index == 0) orange else white)
                setBackgroundColor(Color.TRANSPARENT)
                setOnClickListener { item.second() }
            }
            bottom.addView(b, LinearLayout.LayoutParams(0, dp(58), 1f))
        }
        page.addView(bottom)
        setContentView(page)
    }

    private fun divider(): View = View(this).apply {
        setBackgroundColor(Color.rgb(75,75,75))
        layoutParams = LinearLayout.LayoutParams(-1, dp(1)).apply {
            topMargin = dp(5); bottomMargin = dp(5)
        }
    }

    private fun actionButton(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text
        textSize = 10f
        setTextColor(orange)
        setOnClickListener { action() }
    }

    private fun updateClock() {
        val now = Date()
        clock.text = SimpleDateFormat("h:mm a", Locale.getDefault()).format(now)
        date.text = SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(now)
    }

    private fun launchMusic() {
        val i = packageManager.getLaunchIntentForPackage("com.google.android.music")
            ?: packageManager.getLaunchIntentForPackage("com.android.music")
        if (i != null) startActivity(i) else toast("No compatible music app found.")
    }

    private fun launchMaps() {
        val i = packageManager.getLaunchIntentForPackage("com.google.android.apps.maps")
        if (i != null) startActivity(i) else toast("Install or enable a navigation app first.")
    }

    private fun launchPhone() = launchByIntent(Intent(Intent.ACTION_DIAL))
    private fun launchSettings() = launchByIntent(Intent(android.provider.Settings.ACTION_SETTINGS))
    private fun openBluetooth() = launchByIntent(Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS))

    private fun launchByIntent(intent: Intent) {
        try { startActivity(intent) } catch (_: Exception) { toast("App is not available on this player.") }
    }

    private fun showApps() {
        val apps = packageManager.getInstalledApplications(0)
            .filter { packageManager.getLaunchIntentForPackage(it.packageName) != null }
            .sortedBy { packageManager.getApplicationLabel(it).toString().lowercase() }
        val names = apps.map { packageManager.getApplicationLabel(it).toString() }
        AlertDialog.Builder(this).setTitle("Installed Apps")
            .setItems(names.toTypedArray()) { _, which ->
                packageManager.getLaunchIntentForPackage(apps[which].packageName)?.let { startActivity(it) }
            }.setNegativeButton("CLOSE", null).show()
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
