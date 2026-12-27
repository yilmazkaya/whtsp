package com.example.onlinetakip

import android.app.Activity
import android.os.Bundle
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("online_takip", MODE_PRIVATE) }
    private var events = mutableListOf<Event>()
    private lateinit var statusText: TextView
    private lateinit var summaryText: TextView
    private lateinit var listLayout: LinearLayout
    private lateinit var startButton: Button
    private lateinit var stopButton: Button

    data class Event(val state: String, val time: Long)

    private val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale("tr", "TR"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadEvents()
        buildScreen()
        refresh()
    }

    private fun buildScreen() {
        val scroll = ScrollView(this)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 32, 36, 32)
            setBackgroundColor(0xFFF5F7FA.toInt())
        }
        scroll.addView(page)
        setContentView(scroll)

        val title = TextView(this).apply {
            text = "Online Takip"
            textSize = 28f
            setTextColor(0xFF172B4D.toInt())
            typeface = Typeface.DEFAULT_BOLD
        }
        page.addView(title)
        page.addView(TextView(this).apply {
            text = "Kendi durumunu veya açık rızayla paylaşılan durumu manuel olarak kaydet."
            textSize = 14f
            setTextColor(0xFF52606D.toInt())
            setPadding(0, 8, 0, 20)
        })

        statusText = TextView(this).apply {
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFF172B4D.toInt())
            setPadding(0, 12, 0, 12)
        }
        page.addView(statusText)

        startButton = Button(this).apply {
            text = "ÇEVRİMİÇİ OLARAK KAYDET"
            setOnClickListener { addEvent("Çevrimiçi") }
        }
        page.addView(startButton)

        stopButton = Button(this).apply {
            text = "ÇEVRİMDIŞI OLARAK KAYDET"
            setOnClickListener { addEvent("Çevrimdışı") }
        }
        page.addView(stopButton)

        summaryText = TextView(this).apply {
            textSize = 16f
            setTextColor(0xFF172B4D.toInt())
            setPadding(0, 24, 0, 20)
        }
        page.addView(summaryText)

        page.addView(TextView(this).apply {
            text = "KAYIT GEÇMİŞİ"
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFF172B4D.toInt())
            setPadding(0, 8, 0, 12)
        })
        listLayout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        page.addView(listLayout)

        val clear = Button(this).apply {
            text = "TÜM KAYITLARI SİL"
            setOnClickListener {
                events.clear()
                saveEvents()
                refresh()
            }
        }
        page.addView(clear)
        page.addView(TextView(this).apply {
            text = "Not: Bu sürüm WhatsApp'a bağlanmaz ve başka kişileri otomatik izlemez. Kayıtlar bu telefonda tutulur."
            textSize = 12f
            setTextColor(0xFF687684.toInt())
            setPadding(0, 18, 0, 8)
        })
    }

    private fun addEvent(state: String) {
        if (events.firstOrNull()?.state == state) {
            Toast.makeText(this, "Bu durum zaten son kayıt olarak görünüyor.", Toast.LENGTH_SHORT).show()
            return
        }
        events.add(0, Event(state, System.currentTimeMillis()))
        saveEvents()
        refresh()
    }

    private fun refresh() {
        val current = events.firstOrNull()?.state ?: "Henüz kayıt yok"
        statusText.text = "Son durum: $current"
        val total = calculateOnlineMillis()
        summaryText.text = "Bugünkü kayıt sayısı: ${events.count { isToday(it.time) }}\n" +
            "Kaydedilmiş çevrimiçi süre: ${formatDuration(total)}\n\n" +
            "Süre, çevrimiçi/çevrimdışı düğmelerine bastığın zamanlara göre hesaplanır."
        listLayout.removeAllViews()
        if (events.isEmpty()) {
            listLayout.addView(TextView(this).apply {
                text = "Henüz kayıt oluşturulmadı."
                textSize = 14f
                setPadding(0, 8, 0, 8)
            })
        } else {
            events.take(200).forEach { event ->
                val row = TextView(this).apply {
                    text = "${event.state}  •  ${dateFormat.format(Date(event.time))}"
                    textSize = 15f
                    setTextColor(if (event.state == "Çevrimiçi") 0xFF16804A.toInt() else 0xFF52606D.toInt())
                    setPadding(0, 12, 0, 12)
                }
                listLayout.addView(row)
                val line = View(this).apply { setBackgroundColor(0xFFE1E7ED.toInt()) }
                listLayout.addView(line, LinearLayout.LayoutParams(-1, 1))
            }
        }
        startButton.isEnabled = current != "Çevrimiçi"
        stopButton.isEnabled = current == "Çevrimiçi"
    }

    private fun calculateOnlineMillis(): Long {
        val ordered = events.sortedBy { it.time }
        var started: Long? = null
        var total = 0L
        val now = System.currentTimeMillis()
        for (e in ordered) {
            if (e.state == "Çevrimiçi") started = e.time
            else if (started != null) {
                total += (e.time - started!!).coerceAtLeast(0)
                started = null
            }
        }
        if (started != null) total += (now - started!!).coerceAtLeast(0)
        return total
    }

    private fun isToday(time: Long): Boolean {
        val fmt = SimpleDateFormat("yyyyMMdd", Locale.US)
        return fmt.format(Date(time)) == fmt.format(Date())
    }

    private fun formatDuration(ms: Long): String {
        val seconds = ms / 1000
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        return "${hours} saat ${minutes} dakika"
    }

    private fun saveEvents() {
        val array = JSONArray()
        events.forEach {
            array.put(JSONObject().put("state", it.state).put("time", it.time))
        }
        prefs.edit().putString("events", array.toString()).apply()
    }

    private fun loadEvents() {
        events.clear()
        val raw = prefs.getString("events", "[]") ?: "[]"
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                events.add(Event(obj.getString("state"), obj.getLong("time")))
            }
        } catch (_: Exception) {
            events.clear()
        }
    }
}
