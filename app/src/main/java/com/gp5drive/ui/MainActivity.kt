package com.gp5drive.ui

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : Activity(), LocationListener {
    private val orange = Color.rgb(255, 119, 0)
    private val white = Color.WHITE
    private val muted = Color.rgb(165, 165, 165)
    private lateinit var clock: TextView
    private lateinit var date: TextView
    private lateinit var gpsStatus: TextView
    private lateinit var locationManager: LocationManager
    private var night = true
    private var speedKmh = 0f
    private var gauge: SpeedGauge? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        buildDashboard()
        updateClock()
        window.decorView.post(object : Runnable {
            override fun run() {
                updateClock()
                window.decorView.postDelayed(this, 30_000)
            }
        })
    }

    override fun onResume() {
        super.onResume()
        startGps()
    }

    override fun onPause() {
        super.onPause()
        try { locationManager.removeUpdates(this) } catch (_: Exception) {}
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun label(text: String, size: Float, color: Int, bold: Boolean = false): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(Typeface.DEFAULT, Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
        }

    private fun panel(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(12), dp(8), dp(12), dp(8))
        background = android.graphics.drawable.GradientDrawable().apply {
            setColor(Color.rgb(17, 17, 19))
            setStroke(dp(2), orange)
            cornerRadius = dp(18).toFloat()
        }
    }

    private fun buildDashboard() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(7), dp(12), dp(7))
            setBackgroundColor(Color.rgb(5, 5, 7))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(label("⌂   GP5 DRIVE UI", 19f, white, true),
            LinearLayout.LayoutParams(0, dp(45), 1f))
        clock = label("", 25f, white, true)
        header.addView(clock)
        date = label("", 12f, muted).apply { setPadding(dp(12), 0, dp(8), 0) }
        header.addView(date)
        val nightButton = Button(this).apply {
            text = "☾ NIGHT"
            textSize = 11f
            setTextColor(orange)
            setOnClickListener {
                night = !night
                text = if (night) "☾ NIGHT" else "☀ DAY"
                page.setBackgroundColor(if (night) Color.rgb(5, 5, 7) else Color.rgb(35, 35, 38))
            }
        }
        header.addView(nightButton, LinearLayout.LayoutParams(dp(94), dp(39)))
        page.addView(header)
        page.addView(divider())

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(7), 0, dp(7))
        }

        // LEFT: actual GPS speed and honest OBD placeholders.
        val left = panel()
        left.addView(label("GPS SPEED", 14f, orange, true))
        gauge = SpeedGauge(this)
        left.addView(gauge, LinearLayout.LayoutParams(-1, 0, 1f))
        gpsStatus = label("GPS: WAITING", 10f, muted)
        left.addView(gpsStatus)
        left.addView(divider())
        left.addView(label("FUEL          --", 12f, white, true))
        left.addView(label("ENGINE TEMP   --", 12f, white, true))
        left.addView(label("GEAR          --", 12f, white, true))
        left.addView(label("OBD-II DATA NOT CONNECTED", 9f, orange))
        content.addView(left, LinearLayout.LayoutParams(0, -1, 1.08f).apply {
            marginEnd = dp(8)
        })

        // CENTER: supplied white Honda Fit GP5 photo.
        val center = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(5), dp(5), dp(5))
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.rgb(8, 8, 10))
                setStroke(dp(1), Color.rgb(90, 55, 30))
                cornerRadius = dp(15).toFloat()
            }
        }
        center.addView(label("HONDA  •  FIT GP5", 17f, white, true).apply {
            gravity = Gravity.CENTER
        })
        val carPhoto = ImageView(this).apply {
            setImageResource(R.drawable.gp5_car_scene)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "White Honda Fit GP5"
        }
        center.addView(carPhoto, LinearLayout.LayoutParams(-1, 0, 1f))
        center.addView(label("DRIVE YOUR STYLE", 11f, orange, true).apply {
            gravity = Gravity.CENTER
        })
        content.addView(center, LinearLayout.LayoutParams(0, -1, 1.55f).apply {
            marginEnd = dp(8)
        })

        // RIGHT: keep the existing music and navigation theme/panels.
        val right = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val music = panel()
        music.addView(label("♫   MUSIC", 16f, orange, true))
        music.addView(label("Open your music player", 17f, white, true))
        music.addView(label("Use the buttons below to launch music", 10f, muted))
        val musicButtons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        musicButtons.addView(actionButton("PREVIOUS") { launchMusic() },
            LinearLayout.LayoutParams(0, dp(39), 1f))
        musicButtons.addView(actionButton("PLAY / PAUSE") { launchMusic() },
            LinearLayout.LayoutParams(0, dp(39), 1f))
        musicButtons.addView(actionButton("NEXT") { launchMusic() },
            LinearLayout.LayoutParams(0, dp(39), 1f))
        music.addView(musicButtons)
        right.addView(music, LinearLayout.LayoutParams(-1, 0, 0.95f).apply {
            bottomMargin = dp(7)
        })

        val nav = panel()
        nav.addView(label("NEXT TURN", 14f, orange, true))
        nav.addView(label("➜   NAVIGATION", 21f, white, true))
        nav.addView(label("Open your navigation app", 10f, muted))
        nav.addView(actionButton("OPEN MAPS") { launchMaps() },
            LinearLayout.LayoutParams(-1, dp(39)))
        nav.addView(label("GPS speed updates when location is available.", 9f, muted))
        right.addView(nav, LinearLayout.LayoutParams(-1, 0, 1.05f))
        content.addView(right, LinearLayout.LayoutParams(0, -1, 1.05f))
        page.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.rgb(16, 16, 18))
                setStroke(dp(1), orange)
                cornerRadius = dp(16).toFloat()
            }
            setPadding(dp(4), dp(3), dp(4), dp(3))
        }
        val items = listOf(
            "⌖\nNAV" to { launchMaps() },
            "♫\nMUSIC" to { launchMusic() },
            "▣\nVIDEO" to { launchByIntent(Intent(Intent.ACTION_VIEW)) },
            "☎\nPHONE" to { launchPhone() },
            "▶\nYOUTUBE" to { launchYouTube() },
            "◉\nRADIO" to { launchRadio() },
            "♫\nBT MUSIC" to { launchBluetoothMusic() },
            "⚙\nSETTINGS" to { launchSettings() },
            "▦\nAPPS" to { showApps() }
        )
        items.forEachIndexed { index, item ->
            val button = Button(this).apply {
                text = item.first
                textSize = 11f
                isAllCaps = false
                setTextColor(if (index == 0) orange else white)
                setBackgroundColor(Color.TRANSPARENT)
                setOnClickListener { item.second() }
            }
            bottom.addView(button, LinearLayout.LayoutParams(0, dp(58), 1f))
        }
        page.addView(bottom)
        setContentView(page)
    }

    private inner class SpeedGauge(context: Context) : View(context) {
        private val arcPaint = Paint(3).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(9).toFloat()
            strokeCap = Paint.Cap.ROUND
        }
        private val tickPaint = Paint(3).apply {
            color = Color.LTGRAY
            strokeWidth = dp(2).toFloat()
        }
        private val valuePaint = Paint(3).apply {
            color = white
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }
        private val smallPaint = Paint(3).apply {
            color = muted
            textAlign = Paint.Align.CENTER
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = width / 2f
            val cy = height * 0.56f
            val radius = minOf(width * 0.38f, height * 0.39f)
            val bounds = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
            arcPaint.color = Color.rgb(66, 66, 70)
            canvas.drawArc(bounds, 135f, 270f, false, arcPaint)
            arcPaint.color = orange
            canvas.drawArc(bounds, 135f,
                (speedKmh.coerceIn(0f, 180f) / 180f) * 270f, false, arcPaint)

            for (i in 0..18) {
                val angle = Math.toRadians((135 + i * 15).toDouble())
                val r1 = radius - dp(11)
                val r2 = radius + dp(1)
                canvas.drawLine(
                    cx + cos(angle).toFloat() * r1,
                    cy + sin(angle).toFloat() * r1,
                    cx + cos(angle).toFloat() * r2,
                    cy + sin(angle).toFloat() * r2,
                    tickPaint
                )
            }

            val hasGps = gpsStatusOrWaiting() == "GPS: CONNECTED"
            valuePaint.textSize = dp(37).toFloat()
            canvas.drawText(
                if (hasGps) String.format(Locale.US, "%.0f", speedKmh) else "--",
                cx, cy + dp(10), valuePaint
            )
            smallPaint.textSize = dp(11).toFloat()
            canvas.drawText("KM/H", cx, cy + dp(30), smallPaint)
            smallPaint.textSize = dp(9).toFloat()
            canvas.drawText("0       90       180", cx, height - dp(4).toFloat(), smallPaint)
        }
    }

    private fun gpsStatusOrWaiting() =
        if (::gpsStatus.isInitialized) gpsStatus.text.toString() else "GPS: WAITING"

    private fun startGps() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                GPS_PERMISSION_REQUEST
            )
            return
        }
        try {
            if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                gpsStatus.text = "GPS: SWITCH ON"
                gauge?.invalidate()
                return
            }
            locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER, 1000L, 0f, this, Looper.getMainLooper()
            )
            gpsStatus.text = "GPS: SEARCHING"
            gauge?.invalidate()
        } catch (_: SecurityException) {
            gpsStatus.text = "GPS: PERMISSION NEEDED"
        } catch (_: Exception) {
            gpsStatus.text = "GPS: UNAVAILABLE"
        }
    }

    override fun onLocationChanged(location: Location) {
        speedKmh = if (location.hasSpeed()) location.speed * 3.6f else 0f
        gpsStatus.text = "GPS: CONNECTED"
        gauge?.invalidate()
    }

    override fun onProviderEnabled(provider: String) {
        if (provider == LocationManager.GPS_PROVIDER) {
            gpsStatus.text = "GPS: SEARCHING"
            gauge?.invalidate()
        }
    }

    override fun onProviderDisabled(provider: String) {
        if (provider == LocationManager.GPS_PROVIDER) {
            gpsStatus.text = "GPS: SWITCH ON"
            gauge?.invalidate()
        }
    }

    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == GPS_PERMISSION_REQUEST) {
            if (grantResults.any { it == PackageManager.PERMISSION_GRANTED }) startGps()
            else {
                gpsStatus.text = "GPS: PERMISSION DENIED"
                gauge?.invalidate()
            }
        }
    }

    private fun divider(): View = View(this).apply {
        setBackgroundColor(Color.rgb(75, 75, 75))
        layoutParams = LinearLayout.LayoutParams(-1, dp(1)).apply {
            topMargin = dp(4)
            bottomMargin = dp(4)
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
        val intent = packageManager.getLaunchIntentForPackage("com.google.android.music")
            ?: packageManager.getLaunchIntentForPackage("com.android.music")
            ?: packageManager.getLaunchIntentForPackage("com.spotify.music")
        if (intent != null) startActivity(intent) else toast("No compatible music app found.")
    }

    private fun launchMaps() {
        val intent = packageManager.getLaunchIntentForPackage("com.google.android.apps.maps")
        if (intent != null) startActivity(intent) else toast("Install or enable a navigation app first.")
    }

    private fun launchYouTube() {
        val intent = packageManager.getLaunchIntentForPackage("com.google.android.youtube")
        if (intent != null) {
            launchByIntent(intent)
        } else {
            launchByIntent(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.youtube.com")))
        }
    }

    private fun launchRadio() {
        // Factory radio apps use manufacturer-specific package names, so show a safe fallback.
        val radioApp = packageManager.getInstalledApplications(0).firstOrNull {
            val appName = packageManager.getApplicationLabel(it).toString().lowercase(Locale.ROOT)
            appName.contains("radio") && packageManager.getLaunchIntentForPackage(it.packageName) != null
        }
        val intent = radioApp?.let { packageManager.getLaunchIntentForPackage(it.packageName) }
        if (intent != null) launchByIntent(intent)
        else toast("Use the player's physical RADIO app/key to open FM Radio.")
    }

    private fun launchBluetoothMusic() {
        val apps = packageManager.getInstalledApplications(0)
        val btMusicApp = apps.firstOrNull {
            val appName = packageManager.getApplicationLabel(it).toString().lowercase(Locale.ROOT)
            (appName.contains("bluetooth") || appName.contains("bt")) &&
                (appName.contains("music") || appName.contains("audio")) &&
                packageManager.getLaunchIntentForPackage(it.packageName) != null
        }
        val intent = btMusicApp?.let { packageManager.getLaunchIntentForPackage(it.packageName) }
        if (intent != null) launchByIntent(intent) else openBluetooth()
    }

    private fun launchPhone() = launchByIntent(Intent(Intent.ACTION_DIAL))
    private fun launchSettings() = launchByIntent(Intent(Settings.ACTION_SETTINGS))
    private fun openBluetooth() = launchByIntent(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))

    private fun launchByIntent(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: Exception) {
            toast("App is not available on this player.")
        }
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

    private fun toast(message: String) =
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

    companion object {
        private const val GPS_PERMISSION_REQUEST = 44
    }
}
